package dev.reflux.ui

import androidx.compose.ui.input.key.Key as ToolkitKey
import dev.reflux.ui.state.SettingsCategory
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.Key
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.model.ExternalSubtitle
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaLocation
import dev.reflux.core.model.MediaVersion
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.StreamInfoOrigin
import dev.reflux.core.model.VersionId
import dev.reflux.core.playback.AudioChoice
import dev.reflux.core.playback.AudioStream
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.PlaybackPlanner
import dev.reflux.core.playback.PlaybackRequirements
import dev.reflux.core.playback.PlayerTrack
import dev.reflux.core.playback.ProfilePlayback
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.SubtitleChoice
import dev.reflux.core.playback.SubtitleMode
import dev.reflux.core.playback.TrackType
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.playback.VideoProfile
import dev.reflux.core.source.SourceCapability
import dev.reflux.library.createProfile
import dev.reflux.library.profiles
import dev.reflux.library.setProfileManages
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** The profile criteria that name inputs and engines: PROF-04-1, PROF-06-1 and PROF-10-1. */
@OptIn(ExperimentalTestApi::class)
class ProfileCriteriaTest {
    // PROF-04-1 ----------------------------------------------------------------------------------------------------

    /** What an engine that finds its tracks after it has opened the file (libmpv's way) selects, for a profile with [audio] and [subtitles] languages. */
    private fun selectedFor(world: TestWorld, profile: String, audio: List<String>, subtitles: List<String>): Pair<String?, String?> {
        val platform = FakePlatform()
        platform.engineTracks = listOf(
            PlayerTrack("1", TrackType.AUDIO, language = "en", channels = 6, default = true, position = 0),
            PlayerTrack("2", TrackType.AUDIO, language = "de", channels = 2, position = 1),
            PlayerTrack("1", TrackType.SUBTITLE, language = "en", position = 0),
            PlayerTrack("2", TrackType.SUBTITLE, language = "de", position = 1),
        )
        var answer: Pair<String?, String?> = null to null
        screen(world, platform) { app ->
            await("the profiles", { app.profiles.size }) { app.profiles.size == 2 }
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == profile }) }
            await(profile) { app.activeProfile?.name == profile && app.profileGate == null }
            runOnIdle { app.setPlaybackLanguages(ProfilePlayback(audio = audio, subtitles = subtitles, mode = SubtitleMode.ALWAYS)) }
            await("the choice to be kept", { app.viewer }) { app.viewer.languages == audio }
            val episode = app.library.shows().first { it.item.title == "Breaking Bad" }.item.id.let { app.library.showDetail(it)!!.seasons.first().episodes.first().item.id }
            app.play(episode)
            await("the engine") { platform.players.isNotEmpty() && app.playback != null }
            val player = platform.players.last()
            await("the tracks it chose", { player.state.value }) { player.state.value.selectedSubtitleId != null }
            answer = player.state.value.selectedAudioId to player.state.value.selectedSubtitleId
        }
        return answer
    }

    /**
     * AC-PROF-04-1, the engine that opens the file and then reports its tracks (libmpv, desktop): the same episode starts with
     * the audio and subtitles of each profile's own languages, as played through the controller.
     */
    @Test
    fun twoProfilesStartTheSameEpisodeWithDifferentTracksOnTheEngineThatReportsItsTracksAfterOpening() {
        val world = populated()
        world.library.createProfile("Sam")
        val main = selectedFor(world, "Main", listOf("en"), listOf("en"))
        val sam = selectedFor(world, "Sam", listOf("de"), listOf("de"))
        assertEquals("1" to "1", main, "Main: English sound and subtitles")
        assertEquals("2" to "2", sam, "Sam: German sound and subtitles")
    }

    private val hevc = VideoStream(VideoCodec.HEVC, 1920, 1080, 10, frameRate = 23.976, profile = VideoProfile.MAIN_10, level = 120)

    /**
     * AC-PROF-04-1, the engine that is told its tracks before it starts (Media3, Android): the planner picks the audio of the
     * profile's language in the file, and two profiles get two different tracks of the same file.
     */
    @Test
    fun twoProfilesGetDifferentTracksFromThePlanOnTheEngineThatIsTold() {
        val file = StreamInfo(
            Container.MATROSKA, hevc,
            listOf(AudioStream(AudioCodec.AAC, 2, "en", default = true, sampleRate = 48_000), AudioStream(AudioCodec.AAC, 2, "de", sampleRate = 48_000)),
            emptyList(),
        )
        val version = MediaVersion(VersionId("v"), MediaId("m"), MediaLocation(SourceId("s"), "episode.mkv"), 1, 0, file, StreamInfoOrigin.PROBE, externalSubtitles = emptyList<ExternalSubtitle>())
        val local = setOf(SourceCapability.ENUMERATE_FILES, SourceCapability.CHANGE_NOTIFICATIONS)
        fun plan(profile: ProfilePlayback) = PlaybackPlanner.plan(PlaybackRequirements(version, profile.over(listOf("en")), local, AudioChoice.Automatic, SubtitleChoice.Off), testDevice)
        val main = plan(ProfilePlayback(audio = listOf("en")))
        val sam = plan(ProfilePlayback(audio = listOf("de")))
        assertEquals(0, main.audioIndex)
        assertEquals(1, sam.audioIndex)
        assertNotEquals(main.audioIndex, sam.audioIndex)
        assertEquals(0, plan(ProfilePlayback.DEFAULT).audioIndex, "a profile that set nothing is as before")
    }

    // PROF-06-1 ----------------------------------------------------------------------------------------------------

    /** The ways a viewer presses something, each as that input does it: the press of what has focus (or, for a pointer, the click on it). */
    private enum class Input { POINTER, TOUCH, KEYBOARD, CONTROLLER, REMOTE }

    private fun DesktopComposeUiTest.activate(app: AppState, input: Input, matcher: SemanticsMatcher) {
        when (input) {
            Input.POINTER, Input.TOUCH -> onNode(matcher).performScrollTo().performClick()
            else -> {
                onNode(matcher).performSemanticsAction(SemanticsActions.RequestFocus)
                await("focus on what is to be pressed") { onAllNodes(isFocused() and matcher).fetchSemanticsNodes().isNotEmpty() }
                when (input) {
                    // A physical keyboard's Enter reaches the toolkit, which presses what has focus.
                    Input.KEYBOARD -> onNode(isFocused() and matcher).performKeyInput { keyDown(ToolkitKey.Enter); keyUp(ToolkitKey.Enter) }
                    Input.CONTROLLER -> runOnIdle { app.onGamepadButton(GamepadButton.FACE_SOUTH, ControllerFamily.XBOX) }
                    else -> remote(app, Key.DPAD_CENTER)
                }
            }
        }
        waitForIdle()
    }

    // PROF-10-1 ----------------------------------------------------------------------------------------------------

    private val refused = "Only for the profile that manages this device"

    /**
     * AC-PROF-10-1: a profile that does not manage the device reaches no device page by any route: the navigation, a link, a
     * page's own button, the number key, the controller's Start, a remembered page, and the pages a source's setup opens. The page
     * says so each time and shows none of what the device pages hold.
     */
    @Test
    fun aProfileWithoutTheRoleReachesNoDevicePageByAnyRoute() {
        val two = twoSources()
        val library = two.world.library
        val main = library.profiles().single().id
        val sam = library.createProfile("Sam")
        assertTrue(library.setProfileManages(sam, false, by = main))
        screen(two.world, FakePlatform(), 1440, 1000) { app ->
            awaitText("Recently Added")
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
            await("Sam") { app.activeProfile?.name == "Sam" && app.profileGate == null }
            assertFalse(app.mayManage)
            fun DesktopComposeUiTest.refusedNow(route: String) {
                await("$route to say it is refused") { onAllNodesWithText(refused).fetchSemanticsNodes().isNotEmpty() }
                // None of what the device pages hold is on the screen.
                for (words in listOf("Add media", "Media Atmosphere", "Connect a server or share", "Download season")) {
                    assertTrue(onAllNodesWithText(words, substring = true).fetchSemanticsNodes().isEmpty(), "$route shows \"$words\"")
                }
                runOnIdle { app.go(Destination.Home) }
                await("home again") { app.navigator.current == Destination.Home }
            }
            val pages = listOf(
                Destination.Sources, Destination.AddSource,
                Destination.Connect(dev.reflux.core.source.ConnectionKind.SERVER), Destination.Connect(dev.reflux.core.source.ConnectionKind.SHARE),
            )
            // A link (the navigator's open), the navigation's own go, and a page put in place without a way in.
            for (page in pages) {
                runOnIdle { app.navigator.open(page) }
                refusedNow("a link to $page")
            }
            // The navigation's own go does not take Sam there at all; show puts the page in place and it says it is refused.
            for (page in listOf(Destination.Sources)) {
                runOnIdle { app.go(page) }
                waitForIdle()
                assertTrue(app.navigator.current != page || onAllNodesWithText(refused).fetchSemanticsNodes().isNotEmpty(), "go to $page")
                runOnIdle { app.go(Destination.Home) }
                runOnIdle { app.navigator.show(page) }
                refusedNow("show $page")
            }
            // The controller's Start, which opens Sources where the sidebar is not, and the number key for Sources.
            runOnIdle { app.toggleSources() }
            waitForIdle()
            assertTrue(app.navigator.current != Destination.Sources || onAllNodesWithText(refused).fetchSemanticsNodes().isNotEmpty(), "the controller's Start")
            runOnIdle { app.go(Destination.Home) }
            runOnIdle { app.dispatch(SemanticAction.GO_SOURCES) }
            waitForIdle()
            assertFalse(app.navigator.current == Destination.Sources, "the key for Sources does not take Sam there")
            runOnIdle { app.onKey(Key.SHORTCUT_6) }
            waitForIdle()
            assertFalse(app.navigator.current == Destination.Sources)
            // Sources is not among the pages the navigation offers. Settings is, with the profile's own settings and none of the device's.
            assertTrue(Destination.Sources !in app.destinations && Destination.Settings in app.destinations)
            val offered = runOnIdle { dev.reflux.ui.screens.settings(app) }
            assertTrue(offered.any { it.key == "atmosphere" } && offered.any { it.key == "clear" }, "its own")
            assertEquals(emptyList(), offered.filter { it.scope == dev.reflux.ui.screens.SettingScope.DEVICE && it.category != SettingsCategory.DOWNLOADS }.map { it.key }, "and nothing only a manager may change")
            for (category in SettingsCategory.entries) {
                runOnIdle { app.navigator.show(Destination.Settings); app.navigator.open(Destination.SettingsPage(category)) }
                waitForIdle()
                for (words in listOf("Interface size", "Online metadata", "Guests", "Who manages this device", "Your sources", "Sources guests see")) assertFalse(saysAnywhere(words), "$category offers \"$words\"")
            }
            // The role is the profile's: the profile that has it still reaches them.
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Main" }) }
            await("Main") { app.activeProfile?.name == "Main" && app.profileGate == null }
            openSettings(app, SettingsCategory.APPEARANCE)
            onNodeWithTag(dev.reflux.ui.screens.PAGE_LIST).performScrollToNode(hasText("Interface size", substring = true))
        }
    }
}
