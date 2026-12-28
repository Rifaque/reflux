package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import dev.reflux.ui.state.AppState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The desktop player's controls grow with the room a window gives them, and only there: the same design, drawn larger on a
 * large window or fullscreen, the timeline easier to see and to grab, the arrangement unchanged (design/PlayerChrome.kt).
 */
@OptIn(ExperimentalTestApi::class)
class PlayerChromeLayoutTest {
    private class Measure(val pause: Float, val timelineHeight: Float, val timelineWidth: Float, val clockHeight: Float)

    /** Opens the first episode of Breaking Bad paused in its intro (the controls stay up) in a window of [width] x [height] dp. */
    private fun measured(width: Int, height: Int, television: Boolean = false, block: DesktopComposeUiTest.(AppState, Measure) -> Unit) {
        screen(populated(), FakePlatform(television = television), width, height) { app ->
            awaitText("Recently Added")
            runOnIdle { app.play(app.library.shows().first { it.item.title == "Breaking Bad" }.item.id) }
            awaitText("S1 · E1 · Pilot")
            val platform = app.platform as FakePlatform
            platform.players.single().apply { playTo(95_000) }.pause()
            waitForIdle()
            val pause = onNodeWithContentDescription(if (television) "Timeline" else "Play").fetchSemanticsNode().size
            val timeline = onNodeWithContentDescription("Timeline").fetchSemanticsNode().size
            block(app, Measure(pause.height.toFloat(), timeline.height.toFloat(), timeline.width.toFloat(), 0f))
        }
    }

    private fun sizes(width: Int, height: Int): Measure {
        var found: Measure? = null
        measured(width, height) { _, m -> found = m }
        return found!!
    }

    @Test
    fun theControlsAndTheTimelineGrowWithTheWindow() {
        val compact = sizes(1100, 700)
        val standard = sizes(1440, 900)
        val large = sizes(2560, 1440)
        assertTrue(compact.pause < standard.pause && standard.pause < large.pause, "play/pause: ${compact.pause} < ${standard.pause} < ${large.pause}")
        assertTrue(compact.timelineHeight < standard.timelineHeight && standard.timelineHeight < large.timelineHeight, "the timeline's target grows")
        // B-377: the largest window's are not far above the smallest's; a pointer aims as well in either.
        assertEquals(38f, compact.pause, 1f)
        assertEquals(48f, large.pause, 1f)
        assertEquals(30f, large.timelineHeight, 1f)
    }

    /** AC-PLAY-18-3: a wide window's timeline is as wide as the window, less its margins and the two clocks. */
    @Test
    fun theBarUsesTheWidthOfAWideWindow() {
        for ((w, h) in listOf(1280 to 800, 1920 to 1080, 2560 to 1440, 3840 to 2160)) {
            val timeline = sizes(w, h).timelineWidth
            assertTrue(timeline > w - 2 * 64 - 2 * 24 - 200, "$w wide: the timeline is $timeline")
        }
    }

    @Test
    fun aTelevisionsTimelineIsNotChangedByASmallerOrLargerWindow() {
        var small = 0f
        var big = 0f
        measured(1280, 720, television = true) { _, m -> small = m.timelineHeight }
        measured(3840, 2160, television = true) { _, m -> big = m.timelineHeight }
        assertEquals(small, big, "a television is sized by distance, not by pixels")
        assertEquals(28f, small / dev.reflux.ui.state.TV_ZOOM, 1f)
    }

    /**
     * AC-PLAY-18-1, AC-PLAY-18-2: at every size the timeline has a row of its own; beneath it playback and the volume are at the left and
     * the rest at the right, in one order; nothing overlaps, leaves the window or is smaller than its target.
     */
    @Test
    fun theTimelineHasItsOwnRowAndTheButtonsOneOrderAtEverySize() {
        val left = listOf("Previous", "Back 10 seconds", "Play", "Forward 10 seconds", "Next episode", "Volume, 100 percent")
        val right = listOf("Episodes", "Chapters", "Audio", "Subtitles", "Playback speed", "More options", "Fullscreen")
        val found = mutableListOf<String>()
        for ((w, h) in listOf(600 to 400, 800 to 500, 960 to 600, 1280 to 800, 1440 to 900, 1920 to 1080, 3840 to 2160)) {
            for (episode in listOf(true, false)) {
                screen(populated(), FakePlatform(), w, h) { app ->
                    awaitText("Recently Added")
                    runOnIdle {
                        val id = if (episode) app.library.shows().first { it.item.title == "Breaking Bad" }.item.id
                        else app.library.movies().first { it.item.title == "The Matrix" }.item.id
                        app.play(id)
                    }
                    if (episode) awaitText("S1 · E1 · Pilot")
                    await("the player") { (app.platform as FakePlatform).players.isNotEmpty() && onAllNodesWithContentDescription("Timeline").fetchSemanticsNodes().isNotEmpty() }
                    (app.platform as FakePlatform).players.single().apply { playTo(95_000) }.pause()
                    waitForIdle()
                    val what = "${if (episode) "an episode" else "a film"} at ${w}x$h"
                    val timeline = onNodeWithContentDescription("Timeline").fetchSemanticsNode().boundsInRoot
                    if (timeline.width < w * 0.6f) found += "$what: the timeline is ${timeline.width} dp wide"
                    if (episode && onAllNodesWithContentDescription("Next episode").fetchSemanticsNodes().isEmpty()) found += "$what: no Next episode"
                    fun shown(names: List<String>) = names.mapNotNull { name -> onAllNodesWithContentDescription(name).fetchSemanticsNodes().firstOrNull()?.let { name to it.boundsInRoot } }
                    // A window as small as a phone has a phone's transport, in the middle of the picture.
                    val playback = shown(left).filter { w >= 960 || it.first in listOf("Previous", "Next episode") }
                    val others = shown(right)
                    val all = playback + others
                    // Whatever has no button is behind the one that says so.
                    if (others.none { it.first == "Audio" || it.first == "Chapters" } && others.none { it.first == "More options" } && others.none { it.first == "Playback speed" }) found += "$what: lists with no way to them"
                    for ((name, box) in all) {
                        if (box.left < 0f || box.right > w + 0.5f || box.bottom > h + 0.5f) found += "$what: $name leaves the window: $box"
                        if (box.top < timeline.bottom - 0.5f) found += "$what: $name is not beneath the timeline"
                        if (box.height < 35.5f || (box.width < 35.5f)) found += "$what: $name is ${box.width} x ${box.height}"
                    }
                    // B-377: the bar is compact and at the window's foot, and as near to its sides.
                    val foot = h - all.maxOf { it.second.bottom }
                    if (foot > 12f) found += "$what: $foot dp are left beneath the buttons"
                    val line = h - timeline.center.y
                    if (line > 80f) found += "$what: the timeline is $line dp above the foot"
                    if (playback.isNotEmpty() && playback.first().second.left > 32f || w - all.maxOf { it.second.right } > 32f) found += "$what: the buttons are far from the sides"
                    all.zipWithNext { a, b -> if (b.second.left < a.second.right - 1f) found += "$what: ${b.first} is not after ${a.first}" }
                    if (w >= 960 && others.first().second.left - playback.last().second.right < 40f) found += "$what: the two groups are not apart"
                    onAllNodesWithText("Skip intro").fetchSemanticsNodes().firstOrNull()?.boundsInRoot?.let {
                        if (it.bottom > timeline.top + 6f || it.right > w - 8f) found += "$what: the offer to skip ($it) is on the bar"
                    }
                    save("player-bar-${if (episode) "episode" else "film"}-${w}x$h")
                }
            }
        }
        assertTrue(found.isEmpty(), found.joinToString("; "))
    }
}
