package dev.reflux.ui.state

import dev.reflux.core.input.SemanticAction
import dev.reflux.core.playback.PlayerTrack
import dev.reflux.core.playback.SubtitleColor
import dev.reflux.core.playback.SubtitleStyle
import dev.reflux.core.playback.TrackType
import dev.reflux.ui.FakePlatform
import dev.reflux.ui.TestWorld
import dev.reflux.library.createProfile
import dev.reflux.library.switchProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Subtitle appearance (RC 1 Part 2, J): a level below the Subtitles list, each line stepped with left and right (or chosen for
 * its next value), given to the engine at once, kept for the profile that is watching, and honest about a subtitle it cannot
 * change.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SubtitleAppearanceTest {
    private class Playing(val world: TestWorld, val platform: FakePlatform, val app: AppState) {
        val session: PlaybackSession get() = app.playback!!
        val player get() = platform.players.last()
    }

    private suspend fun TestScope.playing(platform: FakePlatform = FakePlatform(), world: TestWorld? = null): Playing {
        val world = world ?: TestWorld().apply { populate() }
        val app = appState(world, platform)
        app.play(world.movie("Heat").item.id)
        runCurrent()
        assertNotNull(app.playback)
        return Playing(world, platform, app)
    }

    private fun Playing.line(label: String) = session.options(PlayerMenu.SUBTITLE_STYLE).indexOfFirst { it.label == label }.also { assertTrue(it >= 0, "a line $label") }
    /** Moves the highlight to [label]'s line as a remote or a controller does. */
    private fun Playing.highlight(label: String) {
        val target = line(label)
        var presses = 0
        while (session.highlighted != target && presses++ < 20) session.handle(if (session.highlighted < target) SemanticAction.NAVIGATE_DOWN else SemanticAction.NAVIGATE_UP)
        assertEquals(target, session.highlighted, "the highlight reached $label")
    }

    private fun Playing.value(label: String) = session.options(PlayerMenu.SUBTITLE_STYLE)[line(label)].detail

    @Test
    fun theSubtitlesListEndsWithTheWayToTheirAppearanceAndBackLeadsThere() = runTest {
        val playing = playing()
        val session = playing.session
        val last = session.options(PlayerMenu.SUBTITLES).last()
        assertEquals(SUBTITLE_APPEARANCE, last.label)
        assertTrue(last.opens, "it leads to another list")
        session.toggleMenu(PlayerMenu.SUBTITLES)
        session.choose(PlayerMenu.SUBTITLES, session.options(PlayerMenu.SUBTITLES).lastIndex)
        assertEquals(PlayerMenu.SUBTITLE_STYLE, session.menu, "the list stays open, a level down")
        assertTrue(session.options(PlayerMenu.SUBTITLE_STYLE).map { it.label }.containsAll(listOf("Size", "Position", "Text colour", "Background", "Outline", "Shadow", "Styled subtitles", "Reset to default")))
        session.handle(SemanticAction.BACK)
        assertEquals(PlayerMenu.SUBTITLES, session.menu, "Back is a level up, not out of the player")
        // The track list itself is unchanged: choosing a track still closes it.
        session.choose(PlayerMenu.SUBTITLES, 1)
        runCurrent()
        assertEquals(null, session.menu)
        assertEquals("1", playing.player.state.value.selectedSubtitleId)
    }

    @Test
    fun leftAndRightStepAValueThatTheEngineTakesAtOnce() = runTest {
        val playing = playing()
        val session = playing.session
        session.toggleMenu(PlayerMenu.SUBTITLES)
        session.choose(PlayerMenu.SUBTITLES, session.options(PlayerMenu.SUBTITLES).lastIndex)
        assertEquals(SubtitleStyle.DEFAULT, playing.player.appliedStyle, "the profile's style was given at the start")
        assertEquals("100%", playing.value("Size"))
        playing.highlight("Size")
        session.handle(SemanticAction.NAVIGATE_RIGHT)
        session.handle(SemanticAction.NAVIGATE_RIGHT)
        assertEquals("130%", playing.value("Size"))
        assertEquals(130, playing.player.appliedStyle?.size)
        session.handle(SemanticAction.NAVIGATE_LEFT)
        assertEquals(115, playing.player.appliedStyle?.size)
        assertEquals(playing.line("Size"), session.highlighted, "the highlight stays on the line that changed")
        // Choosing a line steps it on; the background gains its opacity line only once there is one.
        assertTrue(session.options(PlayerMenu.SUBTITLE_STYLE).none { it.label == "Background opacity" })
        session.choose(PlayerMenu.SUBTITLE_STYLE, playing.line("Background"))
        assertEquals(SubtitleColor.BLACK, playing.player.appliedStyle?.background)
        assertEquals("60%", playing.value("Background opacity"))
        // Steps wrap round, never past the list's ends.
        playing.highlight("Position")
        session.handle(SemanticAction.NAVIGATE_LEFT)
        assertEquals(SubtitleStyle.POSITIONS.last(), playing.player.appliedStyle?.position)
        // Reset is the default, for the engine as for the list.
        session.choose(PlayerMenu.SUBTITLE_STYLE, playing.line("Reset to default"))
        assertEquals(SubtitleStyle.DEFAULT, playing.player.appliedStyle)
        assertEquals("In use", playing.value("Reset to default"))
        assertEquals(PlayerMenu.SUBTITLE_STYLE, session.menu, "nothing here closes the list")
    }

    @Test
    fun theStyleIsTheWatchingProfilesAndTheNextPlaybackStartsWithIt() = runTest {
        val world = TestWorld().apply { populate() }
        val first = playing(world = world)
        first.session.toggleMenu(PlayerMenu.SUBTITLES)
        first.session.choose(PlayerMenu.SUBTITLES, first.session.options(PlayerMenu.SUBTITLES).lastIndex)
        first.session.adjust(first.line("Text colour"), +1)
        runCurrent()
        assertEquals(SubtitleColor.YELLOW, first.app.subtitleStyle.text)
        first.session.close()
        runCurrent()
        // The same profile, a new playback (and a new app, as after a restart): yellow from the first line.
        val again = playing(world = world)
        assertEquals(SubtitleColor.YELLOW, again.player.appliedStyle?.text)
        again.session.close()
        runCurrent()
        // Another profile has its own, the default until it chooses.
        world.library.switchProfile(world.library.createProfile("Sam"))
        val sam = playing(world = world)
        assertEquals(SubtitleStyle.DEFAULT, sam.player.appliedStyle)
    }

    @Test
    fun aPictureSubtitleSaysWhatItTakesAndKeepsTheOtherChoices() = runTest {
        val platform = FakePlatform().also {
            it.engineTracks = listOf(
                PlayerTrack("1", TrackType.AUDIO, language = "en", default = true, position = 0),
                PlayerTrack("1", TrackType.SUBTITLE, language = "en", codec = "hdmv_pgs_subtitle"),
                PlayerTrack("2", TrackType.SUBTITLE, language = "fr", codec = "ass"),
            )
        }
        val playing = playing(platform)
        val session = playing.session
        session.toggleMenu(PlayerMenu.SUBTITLES)
        session.choose(PlayerMenu.SUBTITLES, 1)
        runCurrent()
        val picture = session.options(PlayerMenu.SUBTITLE_STYLE)
        assertTrue(picture.first().inert && "picture" in picture.first().label, picture.first().label)
        assertTrue(picture.first { it.label == "Text colour" }.detail!!.endsWith("not this subtitle"))
        assertEquals("100%", picture.first { it.label == "Size" }.detail, "size still applies")
        // A styled track keeps its own look unless asked, and then takes the colours too.
        session.toggleMenu(PlayerMenu.SUBTITLES)
        session.choose(PlayerMenu.SUBTITLES, 2)
        runCurrent()
        assertTrue("its own styles" in session.options(PlayerMenu.SUBTITLE_STYLE).first().label)
        session.adjust(playing.line("Styled subtitles"), +1)
        assertTrue(session.options(PlayerMenu.SUBTITLE_STYLE).none { it.inert }, "restyled, it says nothing more")
        assertEquals("White", playing.value("Text colour"))
    }
}
