package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import dev.reflux.core.input.Key
import dev.reflux.core.playback.MasterVolume
import dev.reflux.ui.player.VOLUME_INDICATOR
import dev.reflux.ui.player.VOLUME_PANEL
import dev.reflux.ui.player.VOLUME_UNAVAILABLE
import dev.reflux.ui.state.AppState
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The desktop player's volume (D-58, D-59; B-207): a button in the bar, its overlay above it, and a vertical indicator at the left
 * for a change made while the controls are away, which never brings them up.
 */
@OptIn(ExperimentalTestApi::class)
class VolumeUiTest {
    private class Playing(val app: AppState, val platform: FakePlatform) {
        val player get() = platform.players.last()
        val state get() = player.state.value
    }

    /** The first episode of Breaking Bad, paused inside its intro (the controls stay up). */
    private fun player(
        master: FakeSystemVolume? = FakeSystemVolume(MasterVolume(60, false)),
        platform: FakePlatform = FakePlatform(masterVolume = master),
        size: ReviewSize = ReviewSize.DESKTOP,
        block: DesktopComposeUiTest.(Playing) -> Unit,
    ) = screen(populated(), platform, size.width, size.height, size.density) { app ->
        awaitText("Recently Added")
        runOnIdle { app.play(app.library.shows().first { it.item.title == "Breaking Bad" }.item.id) }
        awaitText("S1 · E1 · Pilot")
        platform.players.single().apply { playTo(95_000) }.pause()
        waitForIdle()
        block(Playing(app, platform))
    }

    private fun DesktopComposeUiTest.shown() = onAllNodesWithContentDescription("Timeline").fetchSemanticsNodes().isNotEmpty()

    /** Lets the controls go: playing, with nothing touched for longer than they stay. The clock is the test's own. */
    private fun DesktopComposeUiTest.hideControls(playing: Playing) {
        playing.player.play()
        waitForIdle()
        mainClock.autoAdvance = false
        mainClock.advanceTimeBy(6_000)
        waitForIdle()
        assertFalse(shown(), "the controls are away")
    }

    private fun DesktopComposeUiTest.indicators() = onAllNodesWithTag(VOLUME_INDICATOR).fetchSemanticsNodes().size

    private fun DesktopComposeUiTest.press(app: AppState, key: Key) {
        runOnIdle { app.onKey(key) }
        mainClock.advanceTimeBy(50)
    }

    @Test
    fun aVolumeKeyWithHiddenControlsShowsTheIndicatorAndNotTheControls() = player { playing ->
        val master = playing.platform.masterVolume as FakeSystemVolume
        val session = playing.app.playback!!
        hideControls(playing)
        val interactions = session.interactions
        val position = playing.state.positionMs

        press(playing.app, Key.ARROW_UP)
        assertEquals(1, indicators(), "the indicator is up")
        assertEquals(1, onAllNodesWithText("Volume 65 percent").fetchSemanticsNodes().size, "and says the level")
        assertFalse(shown(), "the controls stay away")
        assertTrue(onAllNodesWithContentDescription("Pause").fetchSemanticsNodes().isEmpty())
        assertEquals(interactions, session.interactions)
        assertEquals(position, playing.state.positionMs)
        assertEquals(listOf("level 65"), master.writes)

        // One indicator, moved by each change, that leaves a moment after the last.
        press(playing.app, Key.ARROW_UP)
        mainClock.advanceTimeBy(600)
        press(playing.app, Key.ARROW_DOWN)
        assertEquals(1, indicators())
        assertEquals(1, onAllNodesWithText("Volume 65 percent").fetchSemanticsNodes().size)
        mainClock.advanceTimeBy(700)
        assertEquals(1, indicators(), "the rest starts again with each change")
        mainClock.advanceTimeBy(1_000)
        assertEquals(0, indicators(), "and it leaves after it")
        assertTrue(onAllNodesWithText("Volume 65 percent").fetchSemanticsNodes().isEmpty())
        assertFalse(shown())
    }

    @Test
    fun theWheelAndMuteAreQuietToo() = player { playing ->
        hideControls(playing)
        runOnIdle { playing.app.onKey(Key.M) }
        mainClock.advanceTimeBy(50)
        assertEquals(1, indicators())
        assertEquals(1, onAllNodesWithText("Volume muted").fetchSemanticsNodes().size)
        onRoot().performMouseInput {
            moveTo(Offset(720f, 380f))
            mainClock.advanceTimeBy(0)
        }
        // The wheel does not move the pointer: only the wheel's own change is looked at, after the pointer has rested.
        mainClock.advanceTimeBy(6_000)
        waitForIdle()
        assertFalse(shown())
        onRoot().performMouseInput { scroll(-1f) }
        mainClock.advanceTimeBy(50)
        assertEquals(1, indicators())
        assertFalse(shown(), "the wheel turns the volume and the controls stay away")
    }

    @Test
    fun withTheControlsUpAChangeIsInTheButtonAndThereIsNoIndicator() = player { playing ->
        assertTrue(shown())
        onNodeWithContentDescription("Volume, 60 percent").assertExists()
        runOnIdle { playing.app.onKey(Key.ARROW_UP) }
        waitForIdle()
        onNodeWithContentDescription("Volume, 65 percent").assertExists()
        assertEquals(0, indicators(), "the button shows it")
        assertTrue(onAllNodesWithText("Volume 65 percent").fetchSemanticsNodes().isEmpty())
        assertTrue(shown())
    }

    @Test
    fun anOutsideChangeMovesTheButtonShowsTheIndicatorAndIsNeverWrittenBack() = player { playing ->
        val master = playing.platform.masterVolume as FakeSystemVolume
        master.outside(33)
        waitForIdle()
        onNodeWithContentDescription("Volume, 33 percent").assertExists()
        assertEquals(0, indicators())

        hideControls(playing)
        master.outside(20)
        mainClock.advanceTimeBy(100)
        assertEquals(1, indicators(), "an outside change is shown as a keyboard's is")
        assertEquals(1, onAllNodesWithText("Volume 20 percent").fetchSemanticsNodes().size)
        assertFalse(shown())
        master.outside(20, muted = true)
        mainClock.advanceTimeBy(100)
        assertEquals(1, onAllNodesWithText("Volume muted").fetchSemanticsNodes().size)
        assertEquals(emptyList(), master.writes)
    }

    @Test
    fun theButtonOpensTheOverlayAboveItAndBackClosesItFirst() = player { playing ->
        val master = playing.platform.masterVolume as FakeSystemVolume
        playing.platform.requestFullscreen(true)
        waitForIdle()
        onNodeWithContentDescription("Volume, 60 percent").performClick()
        waitForIdle()
        onNodeWithTag(VOLUME_PANEL).assertExists()
        onNodeWithContentDescription("Volume, 60 percent").fetchSemanticsNode().config[SemanticsProperties.StateDescription].let { assertEquals("Open", it) }

        runOnIdle { playing.app.onKey(Key.ESCAPE) }
        waitForIdle()
        assertTrue(onAllNodesWithTag(VOLUME_PANEL).fetchSemanticsNodes().isEmpty(), "Escape closes the overlay")
        assertTrue(playing.platform.fullscreen, "and not the fullscreen")
        assertEquals(dev.reflux.ui.state.PlayerPresentation.FULL, playing.app.playback?.presentation)
        assertEquals(emptyList(), master.writes)

        onNodeWithContentDescription("Volume, 60 percent").performClick()
        waitForIdle()
        onNodeWithTag(VOLUME_PANEL).assertExists()
        // A click elsewhere closes it and does nothing more.
        val state = playing.state.status
        onRoot().performMouseInput { click(Offset(300f, 300f)) }
        waitForIdle()
        assertTrue(onAllNodesWithTag(VOLUME_PANEL).fetchSemanticsNodes().isEmpty())
        assertEquals(state, playing.state.status, "the click did not also play or pause")
    }

    @Test
    fun theOverlaysBarAndMuteSetTheSystemsVolumeAndTheEngineStaysFull() = player { playing ->
        val master = playing.platform.masterVolume as FakeSystemVolume
        onNodeWithContentDescription("Volume, 60 percent").performClick()
        waitForIdle()
        val bar = onNode(hasContentDescription("Volume") and SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
        val range = bar.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(0f..100f, range.range, "a slider from 0 to 100")
        assertEquals(60f, range.current)
        bar.performMouseInput { click(Offset(width * 0.25f, height / 2f)) }
        waitForIdle()
        val written = master.writes.last().removePrefix("level ").toInt()
        assertTrue(abs(written - 25) <= 3, "a click at a quarter: $written")
        assertEquals(100, playing.state.volume)
        bar.performSemanticsAction(SemanticsActions.SetProgress) { it(80f) }
        waitForIdle()
        assertEquals(MasterVolume(80, false), master.volume.value, "a screen reader moves it, in fives")

        onNodeWithContentDescription("Mute").performClick()
        waitForIdle()
        assertEquals("muted true", master.writes.last())
        onNodeWithContentDescription("Volume, muted").assertExists()
        assertEquals(100, playing.state.volume)
        assertFalse(playing.state.muted, "the engine is never muted while the system's volume is")
        onNodeWithContentDescription("Unmute").performClick()
        waitForIdle()
        assertEquals("muted false", master.writes.last())
    }

    @Test
    fun withoutTheSystemsVolumeTheOverlaySaysItIsRefluxsOwn() = player { playing ->
        val master = playing.platform.masterVolume as FakeSystemVolume
        onNodeWithContentDescription("Volume, 60 percent").performClick()
        waitForIdle()
        assertTrue(onAllNodesWithText(VOLUME_UNAVAILABLE).fetchSemanticsNodes().isEmpty(), "the system's volume is the volume")
        master.unreachable()
        waitForIdle()
        onNodeWithText(VOLUME_UNAVAILABLE).assertExists()
        onNodeWithContentDescription("Volume, 100 percent").assertExists()
        master.reachable(10)
        waitForIdle()
        assertTrue(onAllNodesWithText(VOLUME_UNAVAILABLE).fetchSemanticsNodes().isEmpty())
        onNodeWithContentDescription("Volume, 10 percent").assertExists()
    }

    @Test
    fun aDesktopWithoutTheSystemsVolumeFallsBackAndSaysSo() = player(master = null) { playing ->
        onNodeWithContentDescription("Volume, 100 percent").performClick()
        waitForIdle()
        onNodeWithText(VOLUME_UNAVAILABLE).assertExists()
        val bar = onNode(hasContentDescription("Volume") and SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
        bar.performSemanticsAction(SemanticsActions.SetProgress) { it(40f) }
        waitForIdle()
        assertEquals(40, playing.state.volume, "Reflux's own volume is what it set")
    }

    @Test
    fun theOverlayIsAboveTheButtonAndCoversNoControlAtEverySize() {
        val found = mutableListOf<String>()
        for (size in ReviewSize.entries) {
            player(size = size) { playing ->
                val button = onAllNodesWithContentDescription("Volume, 60 percent").fetchSemanticsNodes()
                if (size.form == dev.reflux.design.FormFactor.PHONE || size.television) {
                    if (button.isNotEmpty()) found += "$size: a ${size.form} has no volume button of its own"
                    return@player
                }
                if (button.size != 1) return@player run { found += "$size: ${button.size} volume buttons" }
                onNodeWithContentDescription("Volume, 60 percent").performClick()
                waitForIdle()
                val panel = onNodeWithTag(VOLUME_PANEL).fetchSemanticsNode().boundsInRoot
                val volume = button.single().boundsInRoot
                if (panel.bottom > volume.top + 0.5f) found += "$size: the overlay ($panel) is not above the button ($volume)"
                if (panel.right < volume.left || panel.left > volume.right) found += "$size: the overlay is not over the button"
                if (panel.left < 0f || panel.right > size.width + 0.5f || panel.top < 0f) found += "$size: the overlay leaves the window: $panel"
                // Everything that can be pressed or moved, but the overlay's own.
                val controls = onAllNodes(hasClickAction() or SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).fetchSemanticsNodes()
                for (node in controls) {
                    val box = node.boundsInRoot
                    val inside = box.left >= panel.left - 0.5f && box.right <= panel.right + 0.5f && box.top >= panel.top - 0.5f && box.bottom <= panel.bottom + 0.5f
                    if (inside) continue
                    val overlap = box.intersect(panel)
                    if (overlap.width > 1f && overlap.height > 1f && box.width < size.width * 0.9f) {
                        found += "$size: the overlay covers a control at $box"
                    }
                }
                save("volume-overlay-${size.name.lowercase()}")
            }
        }
        assertTrue(found.isEmpty(), found.joinToString("; "))
    }

    @Test
    fun theIndicatorIsAtTheLeftAndClearOfWhatElseIsDrawnAtEverySize() {
        val found = mutableListOf<String>()
        for (size in ReviewSize.entries) {
            player(size = size, platform = FakePlatform(masterVolume = FakeSystemVolume(MasterVolume(60, false)))) { playing ->
                if (size.form == dev.reflux.design.FormFactor.PHONE || size.television) return@player
                hideControls(playing)
                press(playing.app, Key.ARROW_UP)
                val box = onNodeWithTag(VOLUME_INDICATOR).fetchSemanticsNode().boundsInRoot
                if (box.center.x > size.width / 4f) found += "$size: the indicator is not at the left: $box"
                if (kotlin.math.abs(box.center.y - size.height / 2f) > 2f) found += "$size: the indicator is not centred: $box"
                mainClock.advanceTimeBy(300)
                save("volume-indicator-${size.name.lowercase()}")
            }
        }
        assertTrue(found.isEmpty(), found.joinToString("; "))
    }

    @Test
    fun aDeviceWithItsOwnVolumeDrawsNoButtonNoOverlayAndNoIndicator() {
        val platform = FakePlatform(systemVolume = true, fullscreenMode = dev.reflux.ui.state.FullscreenMode.LANDSCAPE)
        player(master = null, platform = platform) { playing ->
            assertTrue(onAllNodesWithContentDescription("Volume", substring = true).fetchSemanticsNodes().isEmpty(), "no button")
            hideControls(playing)
            runOnIdle { playing.app.onKey(Key.M) }
            mainClock.advanceTimeBy(100)
            assertEquals(0, indicators())
            assertFalse(shown())
        }
    }
}
