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
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.MouseButton
import dev.reflux.ui.player.HOLD_MOUSE_MS
import dev.reflux.ui.player.HOLD_TOUCH_MS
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
    fun tapsAndDragsAreNoHoldAndLeavingEndsIt() = playing { playing ->
        picture().performTouchInput { click(Offset(180f, 180f)) }
        waitForIdle()
        assertEquals(1.0, playing.state.speed)
        picture().performTouchInput { down(Offset(620f, 260f)); moveBy(Offset(0f, -60f)) }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        assertEquals(1.0, playing.state.speed, "a finger on the volume that lies still is still on the volume")
        picture().performTouchInput { up() }
        picture().performTouchInput { down(Offset(180f, 180f)) }
        mainClock.advanceTimeBy(700)
        waitForIdle()
        assertEquals(2.0, playing.state.speed)
        runOnIdle { playing.session.collapse(); playing.session.close() }
        assertEquals(1.0, playing.state.speed, "leaving gives the speed back")
    }

    private fun DesktopComposeUiTest.hold(at: Offset = Offset(180f, 180f), ms: Long = HOLD_TOUCH_MS + 40) {
        picture().performTouchInput { down(at) }
        mainClock.advanceTimeBy(ms)
        waitForIdle()
    }

    private fun DesktopComposeUiTest.named(name: String) = onAllNodesWithContentDescription(name).fetchSemanticsNodes().isNotEmpty()

    /** B-365: as soon as it is no tap, and not before; and with nothing on the picture but the timeline and the sign on it. */
    @Test
    fun aHoldActsAtOnceAndLeavesOnlyTheTimeline() = playing { playing ->
        runOnIdle { playing.session.touch() }
        waitForIdle()
        val timeline = onNodeWithContentDescription("Timeline").fetchSemanticsNode().boundsInRoot
        assertTrue(named("Pause"))
        hold(ms = HOLD_TOUCH_MS - 60)
        assertEquals(1.0, playing.state.speed, "still a tap")
        mainClock.advanceTimeBy(100)
        waitForIdle()
        assertEquals(2.0, playing.state.speed)
        assertFalse(named("Pause") || named("Minimize player") || named("Playback speed"), "the controls are out of the way")
        val now = onNodeWithContentDescription("Timeline").fetchSemanticsNode().boundsInRoot
        assertEquals(timeline.center.y, now.center.y, 1f, "the timeline is where it was")
        val sign = onNodeWithTag(BOOST_SIGN).fetchSemanticsNode().boundsInRoot
        val place = now.left + now.width * playing.state.positionMs / playing.state.durationMs!!
        assertTrue(abs(sign.center.x - place) < sign.width && abs(sign.center.y - now.center.y) < 3f, "on the line at $place: $sign in $now")
        val before = sign.center.x
        playing.player.playTo(playing.state.durationMs!! / 2)
        waitForIdle()
        assertTrue(onNodeWithTag(BOOST_SIGN).fetchSemanticsNode().boundsInRoot.center.x > before + 100f, "it goes along with the picture")
        picture().performTouchInput { up() }
        waitForIdle()
        assertEquals(1.0, playing.state.speed)
        assertEquals(PlayerStatus.PLAYING, playing.state.status, "letting go is no tap")
        assertTrue(named("Pause"), "what was up is up again")
    }

    /** B-365: the timeline does not move as the controls leave it: upright, on its side, on a tablet, at a desk. */
    @Test
    fun theTimelineStaysWhereItIsInAHoldAtEverySize() {
        for ((name, width, height) in listOf(Triple("a phone", 390, 844), Triple("a phone on its side", 844, 390), Triple("a tablet", 960, 600), Triple("a large tablet", 1280, 800))) {
            playing(width = width, height = height) { playing ->
                picture().performTouchInput { down(Offset(width * 0.3f, height * 0.3f)); up() }
                waitForIdle()
                await("$name: the controls") { named("Timeline") && named("Pause") }
                mainClock.advanceTimeBy(600)
                val before = onNodeWithContentDescription("Timeline").fetchSemanticsNode().boundsInRoot
                hold(Offset(width * 0.3f, height * 0.3f))
                waitForIdle()
                assertTrue(playing.session.boosted, "$name: held")
                val now = onNodeWithContentDescription("Timeline").fetchSemanticsNode().boundsInRoot
                assertEquals(before.center.y, now.center.y, 1f, "$name: the timeline is where it was")
                picture().performTouchInput { up() }
            }
        }
    }

    /** B-365: a paused film plays while it is held and is paused again, where it got to, at the speed it had. */
    @Test
    fun aPausedFilmPlaysWhileHeldAndIsPausedAgain() = playing { playing ->
        runOnIdle { playing.session.setSpeed(1.25); playing.player.pause() }
        waitForIdle()
        repeat(3) {
            hold()
            assertEquals(PlayerStatus.PLAYING, playing.state.status)
            assertEquals(2.0, playing.state.speed)
            assertTrue(there(BOOST_SIGN))
            picture().performTouchInput { up() }
            waitForIdle()
            assertEquals(PlayerStatus.PAUSED, playing.state.status)
            assertEquals(1.25, playing.state.speed)
            assertFalse(there(BOOST_SIGN))
        }
    }

    /** B-365: the mouse's first button, and no click of it. */
    @Test
    fun aHeldMouseButtonIsTheSameAndAClickIsNot() = playing(FakePlatform(), 1280, 800) { playing ->
        val at = Offset(300f, 300f)
        picture().performMouseInput { moveTo(at); press() }
        mainClock.advanceTimeBy(HOLD_MOUSE_MS + 40)
        waitForIdle()
        assertEquals(2.0, playing.state.speed)
        assertFalse(named("Pause"))
        save("player-hold-mouse")
        picture().performMouseInput { moveTo(Offset(600f, 420f)) }
        waitForIdle()
        assertEquals(2.0, playing.state.speed, "a hand that moves meanwhile lets go of nothing")
        assertFalse(named("Pause"), "nor brings the controls up")
        picture().performMouseInput { release() }
        waitForIdle()
        assertEquals(1.0, playing.state.speed)
        assertEquals(PlayerStatus.PLAYING, playing.state.status, "it was no click")
        picture().performMouseInput { moveTo(at); click(at) }
        waitForIdle()
        assertEquals(PlayerStatus.PAUSED, playing.state.status)
        assertEquals(1.0, playing.state.speed)
        // The other button is not it.
        runOnIdle { playing.player.play() }
        picture().performMouseInput { press(MouseButton.Secondary) }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        assertEquals(1.0, playing.state.speed)
        picture().performMouseInput { release(MouseButton.Secondary) }
    }

    /** B-375: held by a key or a trigger the picture looks as it does under a finger, with one sign however many hold it. */
    @Test
    fun aKeyAndATriggerLookAsAFingerDoes() = playing(FakePlatform(), 1280, 800) { playing ->
        runOnIdle { playing.session.touch() }
        waitForIdle()
        assertTrue(named("Pause"))
        runOnIdle { playing.app.onKey(Key.SPACE); playing.app.onTriggerHold("pad", true) }
        mainClock.advanceTimeBy(300)
        await("double speed") { playing.session.boosted }
        waitForIdle()
        assertEquals(1, onAllNodesWithTag(BOOST_SIGN).fetchSemanticsNodes().size)
        assertTrue(named("Timeline"))
        assertFalse(named("Pause") || named("Minimize player"), "the controls are out of the way")
        save("player-hold-space")
        runOnIdle { playing.app.onKeyReleased(Key.SPACE) }
        waitForIdle()
        assertTrue(there(BOOST_SIGN), "the trigger still holds")
        runOnIdle { playing.app.onTriggerHold("pad", false) }
        waitForIdle()
        assertFalse(there(BOOST_SIGN))
        assertEquals(1.0, playing.state.speed)
        assertEquals(PlayerStatus.PLAYING, playing.state.status)
    }

    /** Every input that can hold, by how it is pressed and let go. */
    private fun DesktopComposeUiTest.holds(playing: Playing): List<Triple<String, () -> Unit, () -> Unit>> = listOf(
        Triple("a finger", { picture().performTouchInput { down(Offset(180f, 180f)) } }, { picture().performTouchInput { up() } }),
        Triple("Space", { runOnIdle { playing.app.onKey(Key.SPACE) } }, { runOnIdle { playing.app.onKeyReleased(Key.SPACE) } }),
        Triple("a remote's OK", { runOnIdle { playing.app.onKey(Key.DPAD_CENTER) } }, { runOnIdle { playing.app.onKeyReleased(Key.DPAD_CENTER) } }),
        Triple("a trigger", { runOnIdle { playing.app.onTriggerHold("pad", true) } }, { runOnIdle { playing.app.onTriggerHold("pad", false) } }),
    )

    private fun DesktopComposeUiTest.nothingOver(what: String) {
        assertFalse(named("Timeline") || there(BOOST_SIGN) || named("Pause") || named("Play") || onAllNodesWithText("Skip intro").fetchSemanticsNodes().isNotEmpty(), what)
    }

    /** Held on, the picture is all there is, for as long as it is held, at double speed; the next hold shows its timeline again. */
    @Test
    fun aLongHoldClearsThePictureAndGoesOnAtDoubleSpeed() = playing(FakePlatform(television = true, masterVolume = FakeSystemVolume(MasterVolume(40, false)))) { playing ->
        for ((name, press, letGo) in holds(playing)) for (controls in listOf(false, true)) {
            val what = "$name, controls $controls"
            mainClock.advanceTimeBy(8_000)
            waitForIdle()
            if (controls) runOnIdle { playing.session.touch() }
            waitForIdle()
            assertEquals(controls, named("Timeline"), what)
            press()
            mainClock.advanceTimeBy(HOLD_TOUCH_MS + 40)
            await(what) { playing.session.boosted }
            waitForIdle()
            assertTrue(named("Timeline") && there(BOOST_SIGN), "$what: first it says so")
            mainClock.advanceTimeBy(1_900)
            waitForIdle()
            assertTrue(there(BOOST_SIGN), "$what: for two seconds and more")
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            nothingOver(what)
            if (name == "a finger" && controls) save("player-hold-long")
            repeat(3) {
                mainClock.advanceTimeBy(20_000)
                waitForIdle()
                nothingOver("$what, $it")
                assertEquals(2.0, playing.state.speed, "$what: the timeline went, the speed stays")
                assertEquals(PlayerStatus.PLAYING, playing.state.status, what)
            }
            letGo()
            waitForIdle()
            assertEquals(1.0, playing.state.speed, what)
            assertEquals(PlayerStatus.PLAYING, playing.state.status, "$what: letting go is no press")
            assertEquals(controls, named("Timeline") && playing.session.controlsShown, "$what: what was up is up again, and nothing else")
            assertFalse(there(BOOST_SIGN), what)
        }
    }

    /** Several holds one after another each say so; a second hand on the same hold does not begin it anew. */
    @Test
    fun eachHoldShowsItsTimelineAndASecondHandDoesNot() = playing(FakePlatform(), 1280, 800) { playing ->
        repeat(3) {
            runOnIdle { playing.app.onTriggerHold("pad", true) }
            mainClock.advanceTimeBy(300)
            await("held") { playing.session.boosted }
            waitForIdle()
            assertTrue(there(BOOST_SIGN), "hold $it")
            mainClock.advanceTimeBy(3_500)
            waitForIdle()
            nothingOver("hold $it")
            runOnIdle { playing.app.onKey(Key.SPACE) }
            mainClock.advanceTimeBy(300)
            waitForIdle()
            nothingOver("a second hand")
            runOnIdle { playing.app.onTriggerHold("pad", false) }
            waitForIdle()
            assertEquals(2.0, playing.state.speed)
            nothingOver("the second holds on")
            runOnIdle { playing.app.onKeyReleased(Key.SPACE) }
            waitForIdle()
            assertEquals(1.0, playing.state.speed)
        }
    }

    /** What takes a hold away takes it away as well once the picture is bare; a paused film is paused again, with its controls. */
    @Test
    fun aLongHoldEndsAsAShortOneDoes() = playing { playing ->
        for ((what, end) in listOf<Pair<String, () -> Unit>>("the focus lost" to { playing.app.forgetHolds() }, "a command" to { playing.app.onKey(Key.ARROW_RIGHT); playing.app.onKeyReleased(Key.ARROW_RIGHT) }, "the session" to { playing.session.endBoost() })) {
            runOnIdle { playing.session.setSpeed(1.5); playing.app.onTriggerHold("pad", true) }
            mainClock.advanceTimeBy(300)
            await(what) { playing.session.boosted }
            mainClock.advanceTimeBy(6_000)
            waitForIdle()
            nothingOver(what)
            runOnIdle(end)
            waitForIdle()
            assertEquals(1.5, playing.state.speed, what)
            assertFalse(playing.session.boosted, what)
            runOnIdle { playing.app.onTriggerHold("pad", false) }
        }
        runOnIdle { playing.player.pause() }
        waitForIdle()
        hold(ms = 6_000)
        nothingOver("paused before")
        assertEquals(PlayerStatus.PLAYING, playing.state.status)
        picture().performTouchInput { up() }
        waitForIdle()
        assertEquals(PlayerStatus.PAUSED, playing.state.status)
        assertTrue(named("Play") && named("Timeline"), "a paused film has its controls")
    }

    /** B-365 (a gesture the system takes back is checked on a device: the desktop's test input does not deliver one): whatever takes the hold away takes the speed with it, and the finger that is still there starts nothing. */
    @Test
    fun everyWayOutOfAHoldGivesBackWhatThereWas() = playing(FakePlatform(docksVideo = true, systemVolume = true, masterVolume = FakeSystemVolume(MasterVolume(40, false)), fullscreenMode = FullscreenMode.LANDSCAPE)) { playing ->
        fun ended(what: String, end: () -> Unit) {
            runOnIdle { playing.session.setSpeed(1.5) }
            waitForIdle()
            hold()
            assertEquals(2.0, playing.state.speed, what)
            end()
            waitForIdle()
            assertEquals(1.5, playing.state.speed, what)
            assertFalse(there(BOOST_SIGN), what)
            picture().performTouchInput { up() }
            waitForIdle()
            assertEquals(1.5, playing.state.speed, what)
        }
        ended("the window's focus lost") { runOnIdle { playing.session.endBoost() } }
        ended("a command") { runOnIdle { playing.app.onKey(Key.ARROW_RIGHT); playing.app.onKeyReleased(Key.ARROW_RIGHT) } }
        ended("the mini-player") { runOnIdle { playing.session.collapse() } }
        runOnIdle { playing.session.expand() }
        waitForIdle()
        // A second finger while the first holds, and then the first is lifted.
        hold()
        picture().performTouchInput { down(1, Offset(500f, 180f)); up(1) }
        waitForIdle()
        assertEquals(2.0, playing.state.speed)
        picture().performTouchInput { up(0) }
        waitForIdle()
        assertEquals(1.5, playing.state.speed)
        // Two at once are no hold.
        picture().performTouchInput { down(0, Offset(180f, 180f)); down(1, Offset(500f, 180f)) }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        assertEquals(1.5, playing.state.speed)
        picture().performTouchInput { up(1); up(0) }
    }

    /** B-366: with the controls away the arrows show where the picture went and nothing else. */
    @Test
    fun aSeekKeyWithTheControlsAwayBringsTheTimelineAlone() = playing(FakePlatform(), 1280, 800) { playing ->
        runOnIdle { playing.session.touch() }
        waitForIdle()
        val timeline = onNodeWithContentDescription("Timeline").fetchSemanticsNode().boundsInRoot
        mainClock.advanceTimeBy(10_000)
        waitForIdle()
        assertFalse(named("Timeline"))
        mainClock.autoAdvance = false
        runOnIdle { playing.app.onKey(Key.ARROW_RIGHT); playing.app.onKeyReleased(Key.ARROW_RIGHT) }
        mainClock.advanceTimeBy(100)
        assertEquals("Forward 10 seconds", jump())
        assertFalse(named("Pause") || named("Fullscreen"))
        assertEquals(timeline.center.y, onNodeWithContentDescription("Timeline").fetchSemanticsNode().boundsInRoot.center.y, 1f)
        save("player-seek-timeline-alone")
        // It goes as it came: the controls are not seen on the way.
        repeat(40) {
            mainClock.advanceTimeBy(50)
            assertFalse(named("Pause"), "after ${it * 50} ms")
        }
        assertFalse(named("Timeline"))
        // Up, they stay up.
        runOnIdle { playing.session.touch() }
        mainClock.advanceTimeBy(100)
        runOnIdle { playing.app.onKey(Key.ARROW_RIGHT); playing.app.onKeyReleased(Key.ARROW_RIGHT) }
        mainClock.advanceTimeBy(100)
        assertTrue(named("Pause"))
    }

    /** B-364: the loader beside the controls, which go on working and stay for the whole wait; one loader, and the jump for its own time. */
    @Test
    fun aWaitForDataLeavesTheControlsWhereTheyAre() {
        for ((platform, width, height) in listOf(Triple(FakePlatform(), 1280, 800), Triple(handheld(), 800, 360))) playing(platform, width, height) { playing ->
            runOnIdle { playing.session.touch() }
            waitForIdle()
            runOnIdle { playing.app.onKey(Key.ARROW_RIGHT); playing.app.onKeyReleased(Key.ARROW_RIGHT); playing.player.buffer() }
            mainClock.advanceTimeBy(300)
            waitForIdle()
            assertEquals("Forward 10 seconds", jump())
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            assertEquals(1, onAllNodesWithContentDescription("Loading").fetchSemanticsNodes().size, "one loader")
            assertTrue(named("Pause") && named("Timeline"))
            save("player-buffering-${width}x$height")
            // Short of the half minute after which the player says that the source stopped.
            mainClock.advanceTimeBy(20_000)
            waitForIdle()
            assertTrue(named("Pause"), "a wait is not a reason to go")
            val loader = onNodeWithContentDescription("Loading").fetchSemanticsNode().boundsInRoot
            assertFalse(loader.overlaps(onNodeWithContentDescription("Pause").fetchSemanticsNode().boundsInRoot), "beside the button, not on it")
            onNodeWithContentDescription("Pause").performClick()
            waitForIdle()
            assertEquals(PlayerStatus.PAUSED, playing.state.status, "and they work")
        }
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
