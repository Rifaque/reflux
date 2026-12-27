package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import dev.reflux.core.input.Key
import dev.reflux.core.playback.MasterVolume
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.player.BOOST_SIGN
import dev.reflux.ui.player.SEEK_JUMP
import dev.reflux.ui.player.TAB_DIVIDER
import dev.reflux.ui.player.VOLUME_DRAG
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.FullscreenMode
import dev.reflux.ui.state.PlayerMenu
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** What the player answers with (PLAY-20 to PLAY-24): a finger on the volume, a held finger, the jump on the timeline, and the lists' tabs. */
@OptIn(ExperimentalTestApi::class)
class PlayerFeedbackTest {
    private class Playing(val app: AppState, val platform: FakePlatform) {
        val player get() = platform.players.last()
        val state get() = player.state.value
        val session get() = app.playback!!
        val master get() = platform.masterVolume as FakeSystemVolume
    }

    private fun handheld() = FakePlatform(systemVolume = true, masterVolume = FakeSystemVolume(MasterVolume(40, false)), fullscreenMode = FullscreenMode.LANDSCAPE)

    private fun television(master: FakeSystemVolume? = FakeSystemVolume(MasterVolume(40, false))) = FakePlatform(television = true, masterVolume = master)

    private fun playing(platform: FakePlatform = handheld(), width: Int = 800, height: Int = 360, density: Float = 1f, at: Long = 95_000, block: DesktopComposeUiTest.(Playing) -> Unit) =
        screen(populated(), platform, width, height, density) { app ->
            awaitText("Recently Added")
            runOnIdle { app.play(app.library.shows().first { it.item.title == "Breaking Bad" }.item.id) }
            await("the player") { platform.players.isNotEmpty() && platform.players.last().state.value.durationMs != null }
            platform.players.single().playTo(at)
            waitForIdle()
            block(Playing(app, platform))
        }

    private fun DesktopComposeUiTest.there(tag: String) = onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun DesktopComposeUiTest.picture() = onAllNodes(isRoot()).onFirst()

    /** AC-PLAY-20-1: up on the right half is louder, by what the finger moved; the level shows at that side and goes. */
    @Test
    fun aFingerOnTheRightHalfIsTheDevicesVolume() = playing { playing ->
        val status = playing.state.status
        picture().performTouchInput { down(Offset(620f, 260f)); moveBy(Offset(0f, -30f)); moveBy(Offset(0f, -63f)) }
        waitForIdle()
        // 63 of the 252 dp that are the whole of it: a quarter.
        assertEquals(65f, playing.master.volume.value!!.level.toFloat(), 3f)
        val level = onNodeWithTag(VOLUME_DRAG).fetchSemanticsNode().boundsInRoot
        assertTrue(level.left > 400f, "at the finger's side: $level")
        assertTrue(level.height > level.width * 3, "upright: $level")
        save("player-volume-drag")
        picture().performTouchInput { moveBy(Offset(0f, 200f)); up() }
        waitForIdle()
        assertEquals(0, playing.master.volume.value!!.level, "and down is quieter, as far as nothing")
        assertEquals(status, playing.state.status, "it was no tap")
        mainClock.advanceTimeBy(2_000)
        waitForIdle()
        assertFalse(there(VOLUME_DRAG), "it goes away by itself")
        assertEquals(100, playing.state.volume, "the engine's own volume is never the one that moves")
    }

    /** B-316: a controller's step on a device whose own keys do the volume, which has no level in its controls. */
    @Test
    fun aControllersStepShowsTheSameBarAndTheDevicesOwnKeysDoNot() = playing { playing ->
        runOnIdle { playing.app.onGamepadButton(dev.reflux.core.input.GamepadButton.DPAD_UP, dev.reflux.core.input.ControllerFamily.XBOX) }
        waitForIdle()
        assertEquals(45, playing.master.volume.value!!.level)
        assertTrue(there(VOLUME_DRAG))
        assertTrue(onAllNodesWithText("Skip intro").fetchSemanticsNodes().none { it.boundsInRoot.overlaps(onNodeWithTag(VOLUME_DRAG).fetchSemanticsNode().boundsInRoot) }, "nothing lies over it")
        save("player-volume-controller-handheld")
        mainClock.advanceTimeBy(2_000)
        waitForIdle()
        assertFalse(there(VOLUME_DRAG), "it goes away by itself")
        playing.master.outside(70)
        waitForIdle()
        assertFalse(there(VOLUME_DRAG), "the system shows its own")
    }

    /** AC-PLAY-20-2. */
    @Test
    fun nothingElseAFingerDoesChangesTheVolume() = playing { playing ->
        fun unchanged(what: String) {
            waitForIdle()
            assertEquals(emptyList(), playing.master.writes, what)
            mainClock.advanceTimeBy(1_000)
        }
        picture().performTouchInput { click(Offset(620f, 180f)) }
        unchanged("a tap")
        picture().performTouchInput { doubleClick(Offset(700f, 180f)) }
        unchanged("a double tap")
        picture().performTouchInput { swipe(Offset(500f, 180f), Offset(720f, 200f), 200) }
        unchanged("a sideways drag")
        picture().performTouchInput { swipe(Offset(620f, 180f), Offset(700f, 100f), 200) }
        unchanged("a slanted drag")
        picture().performTouchInput { swipe(Offset(620f, 4f), Offset(620f, 200f), 200) }
        unchanged("a drag from the top edge, which is the notifications'")
        picture().performTouchInput { swipe(Offset(620f, 356f), Offset(620f, 100f), 200) }
        unchanged("a drag from the bottom edge, which is the way home")
        picture().performTouchInput { swipe(Offset(200f, 260f), Offset(200f, 100f), 200) }
        unchanged("the left half: there is no brightness, and nothing else either")
        runOnIdle { playing.session.touch() }
        waitForIdle()
        val timeline = onNodeWithContentDescription("Timeline").fetchSemanticsNode().boundsInRoot
        picture().performTouchInput { swipe(Offset(timeline.left + 300f, timeline.center.y), Offset(timeline.left + 500f, timeline.center.y - 40f), 200) }
        unchanged("the timeline")
    }

    /** AC-PLAY-21-2: a device whose volume cannot be changed from here is offered no gesture. */
    @Test
    fun aDeviceWithAFixedVolumeHasNoGesture() = playing(FakePlatform(systemVolume = true, fullscreenMode = FullscreenMode.LANDSCAPE)) {
        picture().performTouchInput { down(Offset(620f, 260f)); moveBy(Offset(0f, -30f)); moveBy(Offset(0f, -63f)) }
        waitForIdle()
        assertFalse(there(VOLUME_DRAG))
        picture().performTouchInput { up() }
    }

    /** AC-PLAY-22-1. */
    @Test
    fun aHeldFingerIsDoubleSpeedAndLettingGoGivesBackWhatThereWas() = playing { playing ->
        for (speed in listOf(1.0, 1.5)) {
            runOnIdle { playing.session.setSpeed(speed) }
            picture().performTouchInput { down(Offset(180f, 180f)) }
            mainClock.advanceTimeBy(700)
            waitForIdle()
            assertEquals(2.0, playing.state.speed)
            assertTrue(there(BOOST_SIGN))
            if (speed == 1.0) save("player-hold-double-speed")
            picture().performTouchInput { up() }
            waitForIdle()
            assertEquals(speed, playing.state.speed)
            assertFalse(there(BOOST_SIGN))
            assertEquals(PlayerStatus.PLAYING, playing.state.status)
        }
    }

    /** AC-PLAY-22-2. */
    @Test
    fun tapsDragsAndAPausedFilmAreNoHoldAndLeavingEndsIt() = playing { playing ->
        picture().performTouchInput { click(Offset(180f, 180f)) }
        waitForIdle()
        picture().performTouchInput { down(Offset(620f, 260f)); moveBy(Offset(0f, -60f)) }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        assertEquals(1.0, playing.state.speed, "a finger on the volume that lies still is still on the volume")
        picture().performTouchInput { up() }
        runOnIdle { playing.player.pause() }
        picture().performTouchInput { down(Offset(180f, 180f)) }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        assertEquals(1.0, playing.state.speed)
        assertFalse(there(BOOST_SIGN))
        picture().performTouchInput { up() }

        runOnIdle { playing.player.play() }
        waitForIdle()
        picture().performTouchInput { down(Offset(180f, 180f)) }
        mainClock.advanceTimeBy(700)
        waitForIdle()
        assertEquals(2.0, playing.state.speed)
        runOnIdle { playing.session.collapse(); playing.session.close() }
        assertEquals(1.0, playing.state.speed, "leaving gives the speed back")
    }

    private fun DesktopComposeUiTest.jump(): String? =
        onAllNodesWithTag(SEEK_JUMP).fetchSemanticsNodes().firstOrNull()?.config?.get(SemanticsProperties.ContentDescription)?.first()

    /** AC-PLAY-23-1, AC-PLAY-23-2: by key, by button and by double tap, at the thumb's place, adding up, and honest at the ends. */
    @Test
    fun aJumpIsShownOnTheTimelineWhereItLands() = playing { playing ->
        mainClock.autoAdvance = false
        runOnIdle { playing.player.pause() }
        runOnIdle { playing.app.onKey(Key.ARROW_RIGHT); playing.app.onKeyReleased(Key.ARROW_RIGHT) }
        mainClock.advanceTimeBy(100)
        assertEquals("Forward 10 seconds", jump())
        runOnIdle { playing.app.onKey(Key.ARROW_RIGHT); playing.app.onKeyReleased(Key.ARROW_RIGHT) }
        mainClock.advanceTimeBy(100)
        assertEquals("Forward 20 seconds", jump())
        assertEquals(115_000, playing.state.positionMs)
        val timeline = onNodeWithContentDescription("Timeline").fetchSemanticsNode().boundsInRoot
        val pill = onNodeWithTag(SEEK_JUMP).fetchSemanticsNode().boundsInRoot
        val place = timeline.left + timeline.width * playing.state.positionMs / playing.state.durationMs!!
        assertTrue(abs(pill.center.x - place) < pill.width && abs(pill.center.y - timeline.center.y) < 3f, "on the line at $place: $pill in $timeline")
        save("player-jump")
        // The other way is another jump, not a smaller one.
        runOnIdle { playing.app.onKey(Key.ARROW_LEFT); playing.app.onKeyReleased(Key.ARROW_LEFT) }
        mainClock.advanceTimeBy(100)
        assertEquals("Back 10 seconds", jump())
    }

    @Test
    fun aDoubleTapShowsTheSame() = playing { playing ->
        runOnIdle { playing.player.pause() }
        picture().performTouchInput { doubleClick(Offset(700f, 180f)) }
        waitForIdle()
        assertEquals("Forward 10 seconds", jump())
    }

    @Test
    fun atTheStartAJumpSaysOnlyWhatItMoved() = playing(at = 4_000) { playing ->
        runOnIdle { playing.player.pause() }
        runOnIdle { playing.app.onKey(Key.ARROW_LEFT); playing.app.onKeyReleased(Key.ARROW_LEFT) }
        waitForIdle()
        assertEquals("Back 4 seconds", jump())
        assertEquals(0, playing.state.positionMs)
        runOnIdle { playing.app.onKey(Key.ARROW_LEFT); playing.app.onKeyReleased(Key.ARROW_LEFT) }
        waitForIdle()
        assertEquals("Back 4 seconds", jump(), "nothing more to move")
    }

    /** AC-PLAY-21-1: Down, along to Volume, and its three lines, with a remote on a television. */
    @Test
    fun aRemoteReachesTheVolumeChangesItMutesItAndLeaves() = playing(television(), 960, 540) { playing ->
        fun press(key: Key) = runOnIdle { playing.app.onKey(key) }.also { waitForIdle() }
        press(Key.ARROW_DOWN)
        for (step in 1..6) if (playing.session.menu != PlayerMenu.VOLUME) press(Key.ARROW_RIGHT)
        assertEquals(PlayerMenu.VOLUME, playing.session.menu)
        press(Key.DPAD_CENTER)
        press(Key.DPAD_CENTER)
        assertEquals(50, playing.master.volume.value!!.level)
        assertEquals(PlayerMenu.VOLUME, playing.session.menu, "the list stays for the next press")
        save("player-volume-television")
        press(Key.ARROW_DOWN)
        press(Key.DPAD_CENTER)
        assertEquals(45, playing.master.volume.value!!.level)
        press(Key.ARROW_DOWN)
        press(Key.DPAD_CENTER)
        assertTrue(playing.master.volume.value!!.muted)
        assertTrue(onAllNodesWithText("Unmute").fetchSemanticsNodes().isNotEmpty())
        press(Key.DPAD_CENTER)
        assertFalse(playing.master.volume.value!!.muted)
        press(Key.BACK)
        assertEquals(null, playing.session.menu)
        assertEquals(PlayerStatus.PLAYING, playing.state.status)
    }

    /** AC-PLAY-21-2: a television that leaves its volume to a receiver is offered none. */
    @Test
    fun aFixedVolumeIsNotAmongTheLists() = playing(television(master = null), 960, 540) { playing ->
        assertFalse(PlayerMenu.VOLUME in playing.session.menus())
    }

    /** AC-PLAY-24-1: whatever lists there are, a divider between each two, all alike. */
    @Test
    fun theTabsHaveTheSameDividerBetweenEachTwo() = playing(FakePlatform(), 1280, 800) { playing ->
        runOnIdle { playing.session.toggleMenu(PlayerMenu.SPEED) }
        waitForIdle()
        val tabs = playing.session.menus().map { menu -> onAllNodesWithText(menu.title).fetchSemanticsNodes().minBy { it.boundsInRoot.top }.boundsInRoot }
        val dividers = onAllNodesWithTag(TAB_DIVIDER).fetchSemanticsNodes().map { it.boundsInRoot }.sortedBy { it.left }
        assertEquals(tabs.size - 1, dividers.size)
        dividers.forEachIndexed { index, divider -> assertTrue(divider.left > tabs[index].right - 1f && divider.right < tabs[index + 1].left + 1f, "between ${tabs[index]} and ${tabs[index + 1]}: $divider") }
        assertEquals(1, dividers.map { it.width to it.height }.toSet().size)
        save("player-tabs")
    }
}
