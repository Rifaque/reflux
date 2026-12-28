package dev.reflux.ui.state

import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.Key
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.FakePlatform
import dev.reflux.ui.TestWorld
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** B-375: Space, a remote's OK and a controller's right trigger held for double speed, alone, together and cut short. */
@OptIn(ExperimentalCoroutinesApi::class)
class SpeedHoldTest {
    private class Playing(val test: TestScope, val app: AppState, val platform: FakePlatform) {
        val session get() = app.playback!!
        val speed get() = platform.players.last().state.value.speed
        val status get() = platform.players.last().state.value.status

        fun pass(ms: Long) = run { test.advanceTimeBy(ms); test.runCurrent() }

        fun is2x(what: String) = run { assertEquals(2.0, speed, what); assertTrue(session.boosted, what); assertEquals(PlayerStatus.PLAYING, status, what) }

        fun isBack(what: String, at: Double, was: PlayerStatus) = run { assertEquals(at, speed, what); assertFalse(session.boosted, what); assertEquals(was, status, what) }
    }

    /** One way of holding, as the shells report it. */
    private class Way(val name: String, val taps: Boolean, val down: Playing.() -> Unit, val up: Playing.() -> Unit)

    private fun key(key: Key) = Way(key.name, taps = true, { assertTrue(app.onKey(key)) }, { assertTrue(app.onKeyReleased(key)) })
    private val space = key(Key.SPACE)
    private val ok = key(Key.DPAD_CENTER)
    private val trigger = Way("RT", taps = false, { app.onGamepadButton(GamepadButton.TRIGGER_RIGHT, ControllerFamily.XBOX); app.onTriggerHold("a", true) }, { app.onTriggerHold("a", false) })
    private val pointer = Way("a finger", taps = false, { session.startBoost() }, { session.endBoost(PlaybackSession.POINTER) })
    private val ways = listOf(space, ok, trigger)

    private fun playing(platform: FakePlatform = FakePlatform(docksVideo = true), block: Playing.() -> Unit) = runTest {
        val world = TestWorld().apply { populate() }
        val app = appState(world, platform)
        app.play(world.movie("Arrival").item.id)
        runCurrent()
        Playing(this, app, platform).block()
    }

    @Test
    fun aShortPressIsWhatItAlwaysWas() = playing {
        for (way in ways) for (was in listOf(PlayerStatus.PLAYING, PlayerStatus.PAUSED)) {
            if (status != was) platform.players.last().run { if (was == PlayerStatus.PAUSED) pause() else play() }
            way.down(this)
            pass(120)
            assertEquals(1.0, speed, way.name)
            assertEquals(was, status, "${way.name}: nothing until it is let go")
            way.up(this)
            val other = if (was == PlayerStatus.PLAYING) PlayerStatus.PAUSED else PlayerStatus.PLAYING
            assertEquals(if (way.taps) other else was, status, way.name)
            pass(1_000)
            assertEquals(1.0, speed, "${way.name}: and nothing comes of it later")
        }
    }

    @Test
    fun heldItIsDoubleSpeedAndLettingGoGivesBackWhatThereWas() = playing {
        for (way in ways) for (at in listOf(1.0, 1.25)) for (was in listOf(PlayerStatus.PLAYING, PlayerStatus.PAUSED)) {
            session.setSpeed(at)
            platform.players.last().run { if (was == PlayerStatus.PAUSED) pause() else play() }
            way.down(this)
            pass(250)
            is2x("${way.name} from $at, $was")
            way.up(this)
            isBack("${way.name} from $at, $was", at, was)
            pass(1_000)
            isBack("${way.name} from $at, $was, later", at, was)
        }
    }

    @Test
    fun aHeldKeysRepeatsAreOneHold() = playing {
        for (key in listOf(Key.SPACE, Key.DPAD_CENTER)) {
            app.onKey(key)
            repeat(30) { pass(33); assertTrue(app.onKey(key, repeat = true)) }
            is2x("$key")
            app.onKeyReleased(key)
            isBack("$key", 1.0, PlayerStatus.PLAYING)
        }
        // The other play keys are pressed once however long they are held.
        app.onKey(Key.K)
        repeat(9) { app.onKey(Key.K, repeat = true) }
        assertEquals(PlayerStatus.PAUSED, status)
    }

    @Test
    fun theLastToLetGoEndsIt() = playing {
        session.setSpeed(1.5)
        platform.players.last().pause()
        for (first in ways + pointer) for (second in ways + pointer) if (first !== second) {
            val what = "${first.name}, then ${second.name}"
            first.down(this)
            pass(250)
            second.down(this)
            pass(250)
            is2x(what)
            first.up(this)
            is2x("$what: one still holds")
            second.up(this)
            isBack(what, 1.5, PlayerStatus.PAUSED)
            pass(600)
        }
        // Two controllers, each with its own trigger.
        app.onTriggerHold("a", true)
        app.onTriggerHold("b", true)
        pass(250)
        app.onTriggerHold("a", false)
        is2x("the other controller")
        app.onTriggerHold("b", false)
        isBack("both", 1.5, PlayerStatus.PAUSED)
    }

    @Test
    fun whateverCutsItShortGivesBackWhatThereWas() = playing {
        val cuts = mapOf<String, Playing.() -> Unit>(
            "the window's focus lost" to { app.forgetHolds() },
            "the device gone" to { app.onKeyLost(Key.SPACE); app.onKeyLost(Key.DPAD_CENTER); app.onTriggerHold("a", false) },
            "the mini-player" to { session.collapse() },
            "a list" to { app.onKey(Key.O) },
            "the right stick" to { app.onRightStick(1f, ControllerFamily.XBOX); app.onRightStick(null, ControllerFamily.XBOX) },
        )
        for (way in ways) for ((what, cut) in cuts) for (held in listOf(100L, 400L)) {
            // A flick of the stick before it is a hold, with the key still down after it, leaves the key a hold.
            if (what == "the right stick" && held < 200) continue
            session.setSpeed(1.25)
            way.down(this)
            pass(held)
            cut()
            assertEquals(1.25, speed, "${way.name}, $what after $held")
            pass(1_000)
            assertFalse(session.boosted, "${way.name}, $what after $held: it does not begin afterwards")
            app.onKey(Key.SPACE, repeat = true)
            way.up.let { up -> runCatching { up(this) } }
            isBack("${way.name}, $what after $held", 1.25, PlayerStatus.PLAYING)
            session.closeMenu()
            session.expand()
            pass(1_000)
        }
    }

    @Test
    fun whatIsHeldWhenThePlayerIsLeftDoesNothingToTheNextFilm() {
        for (held in listOf(100L, 400L)) for (way in ways) playing {
            val film = app.library.movies().first().item.id
            way.down(this)
            pass(held)
            session.close()
            pass(10)
            app.play(film)
            pass(500)
            isBack("${way.name} after $held", 1.0, PlayerStatus.PLAYING)
            app.onKey(Key.SPACE, repeat = true)
            runCatching { way.up(this) }
            isBack("${way.name} after $held, let go", 1.0, PlayerStatus.PLAYING)
        }
    }

    /** Browsing, the held key's repeats and its release are not a press of what has focus on the page. */
    @Test
    fun aKeyHeldIntoTheMiniPlayerPressesNothingOnThePage() = playing {
        app.onKey(Key.SPACE)
        pass(400)
        session.collapse()
        assertTrue(app.onKey(Key.SPACE, repeat = true), "not the page's")
        assertTrue(app.onKeyReleased(Key.SPACE), "nor is letting go")
        assertFalse(app.onKey(Key.SPACE), "the next press is")
        assertFalse(app.onKeyReleased(Key.SPACE))
        assertEquals(PlayerStatus.PLAYING, status)
    }

    @Test
    fun aSpeedChosenDuringTheHoldEndsItAndStays() = playing {
        space.down(this)
        pass(250)
        session.setSpeed(1.5)
        isBack("chosen", 1.5, PlayerStatus.PLAYING)
        space.up(this)
        isBack("and let go", 1.5, PlayerStatus.PLAYING)
        // A step is from the speed there was, not from the hold's.
        trigger.down(this)
        pass(250)
        app.onKey(Key.PERIOD)
        assertEquals(1.75, speed)
        trigger.up(this)
        isBack("a step", 1.75, PlayerStatus.PLAYING)
    }

    /** Another play key during a hold is about the film as it was before it. */
    @Test
    fun aPauseDuringTheHoldIsOfWhatThereWas() = playing {
        for (was in listOf(PlayerStatus.PLAYING, PlayerStatus.PAUSED)) {
            platform.players.last().run { if (was == PlayerStatus.PAUSED) pause() else play() }
            trigger.down(this)
            pass(250)
            app.onGamepadButton(GamepadButton.FACE_SOUTH, ControllerFamily.XBOX)
            val other = if (was == PlayerStatus.PLAYING) PlayerStatus.PAUSED else PlayerStatus.PLAYING
            isBack("$was", 1.0, other)
            trigger.up(this)
            isBack("$was, let go", 1.0, other)
        }
    }

    @Test
    fun thePressesOfAListAndOfTheMiniPlayerAreTheirOwn() = playing {
        app.onKey(Key.O)
        app.onKey(Key.DPAD_CENTER)
        pass(400)
        assertFalse(session.boosted, "OK chooses in a list, at once")
        session.closeMenu()
        app.onTriggerHold("a", true)
        session.collapse()
        pass(400)
        assertFalse(session.boosted)
        app.onTriggerHold("a", false)
        app.onGamepadButton(GamepadButton.TRIGGER_RIGHT, ControllerFamily.XBOX)
        test.runCurrent()
        assertEquals(null, app.playback, "RT still closes the mini-player")
    }

    /** Some remotes send Enter for OK; a desk's Enter pauses as it is pressed. */
    @Test
    fun enterIsOkOnATelevisionAlone() {
        playing(FakePlatform(television = true)) { app.onKey(Key.ENTER); pass(250); is2x("a remote"); app.onKeyReleased(Key.ENTER); isBack("a remote", 1.0, PlayerStatus.PLAYING) }
        playing { app.onKey(Key.ENTER); assertEquals(PlayerStatus.PAUSED, status) }
    }
}
