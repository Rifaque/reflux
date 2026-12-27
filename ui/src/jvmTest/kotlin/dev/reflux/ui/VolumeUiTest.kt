package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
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
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import dev.reflux.core.input.Key
import dev.reflux.core.playback.MasterVolume
import dev.reflux.ui.player.SUBTITLE_BAND
import dev.reflux.ui.player.VOLUME_INDICATOR
import dev.reflux.ui.player.VOLUME_LEVEL
import dev.reflux.ui.player.VOLUME_UNAVAILABLE
import dev.reflux.ui.player.speakerIcon
import dev.reflux.ui.state.AppState
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The desktop player's volume (D-58, D-59; B-207, PLAY-19): a speaker in the bar, its level beside it, and a small indicator for a
 * change made while the controls are away, which never brings them up.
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
        width: Int = size.width,
        height: Int = size.height,
        block: DesktopComposeUiTest.(Playing) -> Unit,
    ) = screen(populated(), platform, width, height, size.density) { app ->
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

    /** B-316, B-317: a controller's step over a bare picture is the same bar, and neither the controls nor a list come up. */
    @Test
    fun aControllersStepsOverABarePictureShowTheBarAlone() = player { playing ->
        hideControls(playing)
        fun step(button: dev.reflux.core.input.GamepadButton) {
            runOnIdle { playing.app.onGamepadButton(button, dev.reflux.core.input.ControllerFamily.PLAYSTATION) }
            mainClock.advanceTimeBy(50)
        }
        repeat(3) { step(dev.reflux.core.input.GamepadButton.DPAD_UP) }
        assertEquals(1, indicators())
        assertEquals(1, onAllNodesWithText("Volume 75 percent").fetchSemanticsNodes().size)
        repeat(20) { step(dev.reflux.core.input.GamepadButton.DPAD_DOWN) }
        assertEquals(1, indicators(), "at the end too")
        assertFalse(shown())
        assertEquals(null, playing.app.playback!!.menu)
        mainClock.advanceTimeBy(2_000)
        assertEquals(0, indicators())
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
    fun theSpeakerOpensItsLevelForAFingerAndBackClosesItFirst() = player { playing ->
        val master = playing.platform.masterVolume as FakeSystemVolume
        playing.platform.requestFullscreen(true)
        waitForIdle()
        // A finger already in use: its first touch after a pointer rearranges the bar for thumbs.
        repeat(2) {
            onAllNodes(isRoot()).onFirst().performTouchInput { click(Offset(300f, 300f)) }
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
        }
        onNodeWithContentDescription("Volume, 60 percent").performTouchInput { click() }
        waitForIdle()
        onNodeWithTag(VOLUME_LEVEL).assertExists()
        onNodeWithContentDescription("Volume, 60 percent").fetchSemanticsNode().config[SemanticsProperties.StateDescription].let { assertEquals("Open", it) }

        runOnIdle { playing.app.onKey(Key.ESCAPE) }
        waitForIdle()
        assertTrue(onAllNodesWithTag(VOLUME_LEVEL).fetchSemanticsNodes().isEmpty(), "Escape closes the level")
        assertTrue(playing.platform.fullscreen, "and not the fullscreen")
        assertEquals(dev.reflux.ui.state.PlayerPresentation.FULL, playing.app.playback?.presentation)
        assertEquals(emptyList(), master.writes)

        onNodeWithContentDescription("Volume, 60 percent").performTouchInput { click() }
        waitForIdle()
        onNodeWithTag(VOLUME_LEVEL).assertExists()
        // A click elsewhere closes it and does nothing more.
        val state = playing.state.status
        onRoot().performMouseInput { click(Offset(300f, 300f)) }
        waitForIdle()
        assertTrue(onAllNodesWithTag(VOLUME_LEVEL).fetchSemanticsNodes().isEmpty())
        assertEquals(state, playing.state.status, "the click did not also play or pause")
    }

    @Test
    fun theLevelAndTheSpeakerSetTheSystemsVolumeAndTheEngineStaysFull() = player { playing ->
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

        // With the level in sight the speaker mutes.
        onNodeWithContentDescription("Volume, 80 percent").performClick()
        waitForIdle()
        assertEquals("muted true", master.writes.last())
        onNodeWithContentDescription("Volume, muted").assertExists()
        assertEquals(100, playing.state.volume)
        assertFalse(playing.state.muted, "the engine is never muted while the system's volume is")
        onNodeWithContentDescription("Volume, muted").performClick()
        waitForIdle()
        assertEquals("muted false", master.writes.last())
    }

    @Test
    fun withoutTheSystemsVolumeTheLevelSaysItIsRefluxsOwn() = player { playing ->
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

    /** AC-PLAY-19-4: the level opens in the bar, in the room between the two groups, and nothing it opens beside moves or is covered. */
    @Test
    fun theLevelOpensInTheBarAndMovesAndCoversNothingAtEverySize() {
        val found = mutableListOf<String>()
        for (size in ReviewSize.entries) {
            player(size = size) { playing ->
                val button = onAllNodesWithContentDescription("Volume, 60 percent").fetchSemanticsNodes()
                if (size.form == dev.reflux.design.FormFactor.PHONE || size.television) {
                    if (button.isNotEmpty()) found += "$size: a ${size.form} has no speaker of its own"
                    return@player
                }
                if (button.size != 1) return@player run { found += "$size: ${button.size} speakers" }
                fun controls() = onAllNodes(hasClickAction()).fetchSemanticsNodes().associate { node ->
                    (node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull() ?: node.id.toString()) to node.boundsInRoot
                }
                val before = controls()
                val volume = button.single().boundsInRoot
                onNodeWithContentDescription("Volume, 60 percent").performClick()
                waitForIdle()
                val level = onNodeWithTag(VOLUME_LEVEL).fetchSemanticsNode().boundsInRoot
                if (level.left < volume.right - 0.5f) found += "$size: the level ($level) is not beside the speaker ($volume)"
                if (abs(level.center.y - volume.center.y) > 2f) found += "$size: the level is not in the speaker's row"
                if (level.right > size.width) found += "$size: the level leaves the window: $level"
                for ((name, box) in controls()) {
                    before[name]?.let { was -> if (abs(was.center.x - box.center.x) > 0.5f) found += "$size: $name moved from ${was.left} to ${box.left}" }
                    val overlap = box.intersect(level)
                    if (overlap.width > 1f && overlap.height > 1f && box.width < size.width * 0.9f) found += "$size: the level covers $name at $box"
                }
                save("volume-level-${size.name.lowercase()}")
            }
        }
        assertTrue(found.isEmpty(), found.joinToString("; "))
    }

    /** AC-PLAY-19-4: a pointer over the speaker opens the level, and leaving closes it. */
    @Test
    fun aPointerOverTheSpeakerOpensItsLevelAndAClickMutes() = player { playing ->
        val master = playing.platform.masterVolume as FakeSystemVolume
        assertTrue(onAllNodesWithTag(VOLUME_LEVEL).fetchSemanticsNodes().isEmpty())
        onNodeWithContentDescription("Volume, 60 percent").performMouseInput { moveTo(center) }
        waitForIdle()
        onNodeWithTag(VOLUME_LEVEL).assertExists()
        onNodeWithContentDescription("Volume, 60 percent").performMouseInput { click(center) }
        waitForIdle()
        assertEquals(listOf("muted true"), master.writes)
        onNodeWithTag(VOLUME_LEVEL).assertExists()
        onAllNodes(isRoot()).onFirst().performMouseInput { moveTo(Offset(720f, 300f)) }
        mainClock.advanceTimeBy(3_000)
        waitForIdle()
        assertTrue(onAllNodesWithTag(VOLUME_LEVEL).fetchSemanticsNodes().isEmpty(), "and it closes behind the pointer")
    }

    /** AC-PLAY-19-3: with the controls up a change by any means opens the level beside the speaker for a moment. */
    @Test
    fun aChangeWithTheControlsUpShowsTheLevelBesideTheSpeaker() = player { playing ->
        mainClock.autoAdvance = false
        (playing.platform.masterVolume as FakeSystemVolume).outside(20)
        mainClock.advanceTimeBy(400)
        onNodeWithTag(VOLUME_LEVEL).assertExists()
        mainClock.advanceTimeBy(2_500)
        assertTrue(onAllNodesWithTag(VOLUME_LEVEL).fetchSemanticsNodes().isEmpty())
    }

    /** AC-PLAY-19-1. */
    @Test
    fun fourLevelsHaveFourSpeakers() {
        assertEquals(4, listOf(0, 20, 50, 90).map(::speakerIcon).toSet().size)
        assertEquals(speakerIcon(1), speakerIcon(33))
        assertEquals(speakerIcon(34), speakerIcon(66))
        assertEquals(speakerIcon(67), speakerIcon(100))
    }

    /** Windowed sizes (the six reviewed, and the two larger bar tiers); fullscreen is the same window with the flag set. */
    private val indicatorSizes = ReviewSize.entries.filter { it.form != dev.reflux.design.FormFactor.PHONE && !it.television }
        .map { Triple(it, it.width, it.height) } + listOf(Triple(ReviewSize.DESKTOP, 1920, 1080), Triple(ReviewSize.DESKTOP, 2560, 1440))

    @Test
    fun theIndicatorIsUprightAtTheRightInsideTheWindowAndClearOfSubtitlesAndTheOffer() {
        val found = mutableListOf<String>()
        for ((size, w, h) in indicatorSizes) for (fullscreen in listOf(false, true)) {
            player(size = size, width = w, height = h, platform = FakePlatform(masterVolume = FakeSystemVolume(MasterVolume(60, false)))) { playing ->
                val what = "${w}x$h${if (fullscreen) " fullscreen" else ""}"
                if (fullscreen) runOnIdle { playing.platform.requestFullscreen(true) }
                hideControls(playing)
                press(playing.app, Key.ARROW_UP)
                mainClock.advanceTimeBy(300)
                val box = onNodeWithTag(VOLUME_INDICATOR).fetchSemanticsNode().boundsInRoot
                if (box.left < w * 0.6f) found += "$what: not at the right: $box"
                if (box.right > w - 8f || box.bottom > h.toFloat() || box.left < 0f || box.top < 0f) found += "$what: clipped or outside the safe margin: $box"
                if (box.bottom > h * (1f - SUBTITLE_BAND) + 0.5f) found += "$what: inside the subtitles' band: $box"
                if (box.height < box.width * 3) found += "$what: not upright: $box"
                if (box.width > 40f * size.density || box.height > 180f * size.density) found += "$what: not small: $box"
                onAllNodesWithText("Skip intro").fetchSemanticsNodes().forEach {
                    if (it.boundsInRoot.overlaps(box)) found += "$what: over the offer to skip: ${it.boundsInRoot} $box"
                }
                // Subtitles the viewer lifted by 20% are cleared too.
                runOnIdle { playing.app.setSubtitleStyle(dev.reflux.core.playback.SubtitleStyle.DEFAULT.copy(position = 20)) }
                mainClock.advanceTimeBy(50)
                val lifted = onNodeWithTag(VOLUME_INDICATOR).fetchSemanticsNode().boundsInRoot
                if (lifted.bottom > h * (1f - SUBTITLE_BAND - 0.20f) + 0.5f) found += "$what: lifted subtitles overlap: $lifted"
                save("volume-indicator-${size.name.lowercase()}-${w}x$h${if (fullscreen) "-fullscreen" else ""}")
            }
        }
        assertTrue(found.isEmpty(), found.joinToString("; "))
    }

    @Test
    fun theIndicatorHasNoBackgroundOfAnyKind() = player { playing ->
        hideControls(playing)
        press(playing.app, Key.ARROW_UP)
        mainClock.advanceTimeBy(400)
        val box = onNodeWithTag(VOLUME_INDICATOR).fetchSemanticsNode().boundsInRoot
        val with = onRoot().captureToImage().toPixelMap()
        // The same picture a moment after it has gone: only what the indicator itself drew can differ.
        mainClock.advanceTimeBy(3_000)
        waitForIdle()
        assertEquals(0, indicators())
        val without = onRoot().captureToImage().toPixelMap()
        fun changed(x: Int, y: Int): Boolean {
            val a = with[x, y]
            val b = without[x, y]
            return abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue) > 0.03f
        }
        val x0 = box.left.toInt()
        val x1 = box.right.toInt()
        val y0 = box.top.toInt()
        val y1 = box.bottom.toInt()
        var count = 0
        for (x in x0 until x1) for (y in y0 until y1) if (changed(x, y)) count++
        val area = (x1 - x0) * (y1 - y0)
        assertTrue(count > 20, "the glyph and the bar are drawn: $count")
        assertTrue(count < area * 0.45, "a card or a tint would change nearly all of $area, and $count changed")
        // The corners of its bounds, where a glyph and a bar draw nothing, are the picture's own, and so is a ring round it.
        for ((cx, cy) in listOf(x0 to y0, x1 - 3 to y0, x0 to y1 - 3, x1 - 3 to y1 - 3)) {
            for (x in cx until cx + 3) for (y in cy until cy + 3) assertFalse(changed(x, y), "a corner of the indicator is untouched at $x,$y")
        }
        for (x in (x0 - 8) until (x1 + 8)) for (y in listOf(y0 - 6, y1 + 6)) assertFalse(changed(x, y), "nothing round it at $x,$y")
    }

    @Test
    fun theIndicatorLeavesAtOnceWhenTheControlsComeAndIsNotShownWithTheLevelOpen() = player { playing ->
        hideControls(playing)
        press(playing.app, Key.ARROW_UP)
        assertEquals(1, indicators())
        runOnIdle { playing.app.playback!!.touch() }
        mainClock.advanceTimeBy(20)
        assertEquals(0, indicators(), "it is not left to fade beside the controls")
        assertTrue(shown())

        onNodeWithContentDescription("Volume, 65 percent").performClick()
        mainClock.advanceTimeBy(100)
        onNodeWithTag(VOLUME_LEVEL).assertExists()
        runOnIdle { playing.app.onKey(Key.ARROW_UP) }
        mainClock.advanceTimeBy(50)
        assertEquals(0, indicators())
        assertTrue(onAllNodesWithText("Volume 70 percent").fetchSemanticsNodes().isEmpty(), "nor said")
        onNodeWithTag(VOLUME_LEVEL).assertExists()
    }

    @Test
    fun theWheelOverTheButtonTurnsTheSystemsVolumeByTwoANotchAndIsUsedUpThere() = player { playing ->
        val master = playing.platform.masterVolume as FakeSystemVolume
        val position = playing.state.positionMs
        val button = onNodeWithContentDescription("Volume, 60 percent")
        button.performMouseInput { moveTo(center); scroll(-1f) }
        waitForIdle()
        assertEquals(listOf("level 62"), master.writes, "one notch up is two percent, not the five of the wheel elsewhere")
        onNodeWithContentDescription("Volume, 62 percent").assertExists()
        onNodeWithContentDescription("Volume, 62 percent").performMouseInput { scroll(1f); scroll(1f) }
        waitForIdle()
        assertEquals(58, master.volume.value?.level)
        // A touchpad's small steps add up: four quarters are one notch of two.
        onNodeWithContentDescription("Volume, 58 percent").performMouseInput { repeat(4) { scroll(-0.25f) } }
        waitForIdle()
        assertEquals(60, master.volume.value?.level)
        assertEquals(position, playing.state.positionMs, "nothing underneath seeks")
        assertEquals(100, playing.state.volume)
        assertFalse(master.writes.any { it == "muted true" })
        onNodeWithContentDescription("Volume, 60 percent").performMouseInput { scroll(1000f) }
        waitForIdle()
        assertEquals(0, master.volume.value?.level, "clamped")
        assertTrue(shown(), "the controls stay")

        // Elsewhere the wheel is what it was: five a notch.
        master.outside(60)
        waitForIdle()
        onAllNodes(isRoot()).onFirst().performMouseInput { moveTo(Offset(720f, 300f)); scroll(-1f) }
        waitForIdle()
        assertEquals(65, master.volume.value?.level)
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
