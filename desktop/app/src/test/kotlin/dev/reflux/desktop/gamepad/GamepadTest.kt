package dev.reflux.desktop.gamepad

import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.Key
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GamepadTest {
    private val presses = mutableListOf<Pair<GamepadButton, ControllerFamily>>()
    private val translator = GamepadTranslator { button, family -> presses += button to family }

    private fun pad(vararg buttons: GamepadButton, x: Float = 0f, y: Float = 0f, id: String = "pad", family: ControllerFamily = ControllerFamily.PLAYSTATION) =
        listOf(GamepadState(id, family, buttons.toSet(), x, y))

    private fun pressed() = presses.map { it.first }.also { presses.clear() }

    /** Controllers are first seen at rest, as they are when the application starts. */
    init {
        translator.update(pad(), -1_000)
    }

    /** B-375: the right trigger says when it is pulled and when that is over, however it ends. */
    @Test
    fun theRightTriggerSaysWhenItIsLetGo() {
        val told = mutableListOf<Pair<String, Boolean>>()
        val one = GamepadTranslator(trigger = { id, down -> told += id to down }) { _, _ -> }
        fun said() = told.toList().also { told.clear() }
        one.update(pad() + pad(id = "other"), 0)
        one.update(pad(GamepadButton.TRIGGER_RIGHT) + pad(id = "other"), 1_000)
        one.update(pad(GamepadButton.TRIGGER_RIGHT) + pad(id = "other"), 1_500)
        assertEquals(listOf("pad" to true), said())
        one.update(pad() + pad(id = "other"), 1_600)
        assertEquals(listOf("pad" to false), said())
        one.update(pad() + pad(GamepadButton.TRIGGER_RIGHT, id = "other"), 3_000)
        one.update(pad(), 3_100)
        assertEquals(listOf("other" to true, "other" to false), said(), "unplugged while it was held")
        one.update(pad(GamepadButton.TRIGGER_RIGHT), 5_000, active = false)
        one.update(pad(GamepadButton.TRIGGER_RIGHT), 5_100)
        assertEquals(emptyList(), said(), "pulled in another program, it is not Reflux's")
    }

    /** B-375: a finger that trembles where a trigger begins or ends is one pull. */
    @Test
    fun aTremblingTriggerIsOnePull() {
        fun pulls(travels: List<Int>, read: (Int) -> Set<GamepadButton>) = travels.map { GamepadButton.TRIGGER_RIGHT in read(it) }
        var before = emptySet<GamepadButton>()
        assertEquals(
            listOf(false, false, false, true, true, true, true, true, false, false, false, false),
            pulls(listOf(0, 60, 98, 110, 98, 104, 255, 70, 60, 66, 98, 0)) { travel -> XInput.decode(0, 0, 0, travel.toByte(), 0, 0, before = before).buttons.also { before = it } },
            "Windows",
        )
        // Hat and triggers as an Xbox controller's driver gives them; an axis that has not reported stands in the middle, which is no pull.
        val pad = JoystickState("js", JoystickLayout(ControllerFamily.XBOX, listOf(0x130, 0x131, 0x133, 0x134, 0x13D, 0x13E), listOf(0, 1, 2, 3, 4, 5)))
        assertFalse(GamepadButton.TRIGGER_RIGHT in pad.snapshot().buttons)
        assertEquals(
            listOf(false, false, true, true, true, true, false, false, false),
            pulls(listOf(0, 100, 140, 120, 90, 70, 60, 100, 0)) { travel ->
                pad.apply((travel * 257 - 32768).toShort(), JoystickLayout.EVENT_AXIS, 5)
                pad.snapshot().buttons
            },
            "Linux",
        )
    }

    @Test
    fun aButtonIsPressedOnceHoweverLongItIsHeld() {
        translator.update(pad(GamepadButton.FACE_SOUTH), 0)
        translator.update(pad(GamepadButton.FACE_SOUTH), 16)
        translator.update(pad(GamepadButton.FACE_SOUTH), 2_000)
        assertEquals(listOf(GamepadButton.FACE_SOUTH to ControllerFamily.PLAYSTATION), presses.toList())
        translator.update(pad(), 2_016)
        translator.update(pad(GamepadButton.FACE_SOUTH), 2_032)
        assertEquals(2, presses.size)
    }

    @Test
    fun aHeldDirectionRepeatsAfterAPause() {
        translator.update(pad(GamepadButton.DPAD_RIGHT), 0)
        translator.update(pad(GamepadButton.DPAD_RIGHT), 400)
        assertEquals(1, presses.size, "a normal press moves once")
        translator.update(pad(GamepadButton.DPAD_RIGHT), 430)
        translator.update(pad(GamepadButton.DPAD_RIGHT), 500)
        translator.update(pad(GamepadButton.DPAD_RIGHT), 545)
        assertEquals(3, presses.size, "holding travels")
        translator.update(pad(), 560)
        translator.update(pad(GamepadButton.DPAD_RIGHT), 580)
        translator.update(pad(GamepadButton.DPAD_RIGHT), 700)
        assertEquals(4, presses.size, "a new press waits again before repeating")
    }

    @Test
    fun aButtonTheAppSaysRepeatsRepeatsLikeADirectionAndStopsWhenItNoLongerDoes() {
        // Holding X on the Reflux keyboard keeps erasing (the walk on Windows, 2026-11-19); A never repeats.
        var typing = true
        val held = mutableListOf<GamepadButton>()
        val keys = GamepadTranslator(repeats = { button, _ -> typing && button == GamepadButton.FACE_WEST }) { button, _ -> held += button }
        keys.update(pad(), -1_000)
        keys.update(pad(GamepadButton.FACE_WEST, GamepadButton.FACE_SOUTH), 0)
        for (t in listOf(430L, 545L, 660L)) keys.update(pad(GamepadButton.FACE_WEST, GamepadButton.FACE_SOUTH), t)
        assertEquals(4, held.count { it == GamepadButton.FACE_WEST }, "erased once, then again and again: $held")
        assertEquals(1, held.count { it == GamepadButton.FACE_SOUTH }, "A is pressed once however long it is held")
        typing = false
        keys.update(pad(GamepadButton.FACE_WEST), 780)
        keys.update(pad(GamepadButton.FACE_WEST), 900)
        assertEquals(4, held.count { it == GamepadButton.FACE_WEST }, "the keyboard closed: holding X does nothing more")
    }

    @Test
    fun aButtonThatWaitsForItsReleaseIsAPressWhenTappedAndAHoldWhenHeldNeverBoth() {
        // B-052: B with the mini-player up.
        val tapped = mutableListOf<GamepadButton>()
        val held = mutableListOf<GamepadButton>()
        val holding = mutableListOf<Boolean>()
        val keys = GamepadTranslator(waitsForRelease = { button, _ -> button == GamepadButton.FACE_EAST }, hold = { button, _ -> held += button }, holdMs = 700, holding = { _, _, down -> holding += down }) { button, _ -> tapped += button }
        keys.update(pad(), -1_000)
        keys.update(pad(GamepadButton.FACE_EAST), 0)
        keys.update(pad(GamepadButton.FACE_EAST), 300)
        assertTrue(tapped.isEmpty(), "nothing while it is still down")
        keys.update(pad(), 320)
        assertEquals(listOf(GamepadButton.FACE_EAST), tapped, "let go in time: a press")
        assertTrue(held.isEmpty())
        keys.update(pad(GamepadButton.FACE_EAST), 1_000)
        keys.update(pad(GamepadButton.FACE_EAST), 1_500)
        keys.update(pad(GamepadButton.FACE_EAST), 1_710)
        assertEquals(listOf(GamepadButton.FACE_EAST), held, "held long enough: a hold")
        keys.update(pad(GamepadButton.FACE_EAST), 2_500)
        keys.update(pad(), 2_600)
        assertEquals(1, tapped.size, "and not a press as well when let go")
        assertEquals(1, held.size, "once")
        assertEquals(listOf(true, false, true, false), holding, "the hold's start and end are said each time, for its ring")
        // Any other button is as it always was.
        keys.update(pad(GamepadButton.FACE_SOUTH), 3_000)
        assertEquals(GamepadButton.FACE_SOUTH, tapped.last())
    }

    @Test
    fun theStickNavigatesOnlyWhenClearlyDeflected() {
        translator.update(pad(x = 0.3f), 0)
        assertTrue(pressed().isEmpty(), "a stick resting off-center does nothing")
        translator.update(pad(x = 0.7f), 16)
        assertEquals(listOf(GamepadButton.DPAD_RIGHT), pressed())
        // Wobbling around the threshold is still the same push.
        translator.update(pad(x = 0.5f), 32)
        translator.update(pad(x = 0.62f), 48)
        assertTrue(pressed().isEmpty())
        translator.update(pad(x = 0.1f), 64)
        translator.update(pad(x = -0.9f, y = 0.5f), 80)
        assertEquals(listOf(GamepadButton.DPAD_LEFT), pressed(), "a diagonal push follows its stronger axis")
        translator.update(pad(), 96)
        translator.update(pad(y = 1f), 112)
        translator.update(pad(y = -1f), 128)
        assertEquals(listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_UP), pressed())
    }

    @Test
    fun whatASecondControllerRepeatsIsNotPressedAgain() {
        fun update(real: List<GamepadState>, steam: List<GamepadState>, at: Long) = translator.update(real + steam, at)
        fun real(vararg b: GamepadButton, x: Float = 0f) = pad(*b, x = x, id = "real")
        fun steam(vararg b: GamepadButton, x: Float = 0f) = pad(*b, x = x, id = "steam", family = ControllerFamily.XBOX)
        update(real(), steam(), 0)
        update(real(GamepadButton.DPAD_RIGHT), steam(), 1_000)
        update(real(GamepadButton.DPAD_RIGHT), steam(GamepadButton.DPAD_RIGHT), 1_016)
        assertEquals(listOf(GamepadButton.DPAD_RIGHT), pressed(), "one press, said by both")
        // Held, it repeats once at each step and not twice.
        update(real(GamepadButton.DPAD_RIGHT), steam(GamepadButton.DPAD_RIGHT), 1_440)
        update(real(GamepadButton.DPAD_RIGHT), steam(GamepadButton.DPAD_RIGHT), 1_460)
        assertEquals(listOf(GamepadButton.DPAD_RIGHT), pressed(), "one repeat")
        update(real(), steam(), 1_480)
        // A stick that passes the second pad's threshold later.
        update(real(x = 1f), steam(x = 0.5f), 2_000)
        update(real(x = 1f), steam(x = 0.8f), 2_160)
        assertEquals(listOf(GamepadButton.DPAD_RIGHT), pressed())
        update(real(), steam(), 2_200)
        // Nintendo's A, which Steam's pad calls its own A: one confirm.
        update(pad(GamepadButton.FACE_EAST, id = "real", family = ControllerFamily.NINTENDO), steam(), 2_500)
        update(pad(GamepadButton.FACE_EAST, id = "real", family = ControllerFamily.NINTENDO), steam(GamepadButton.FACE_SOUTH), 2_510)
        assertEquals(listOf(GamepadButton.FACE_EAST), pressed())
        update(real(), steam(), 2_600)
        // Two controllers in two people's hands still both act.
        update(real(GamepadButton.FACE_SOUTH), steam(), 3_000)
        update(real(), steam(), 3_050)
        update(real(), steam(GamepadButton.FACE_SOUTH), 3_300)
        assertEquals(listOf(GamepadButton.FACE_SOUTH, GamepadButton.FACE_SOUTH), pressed())
    }

    @Test
    fun aKeyThatRepeatsAControllersButtonIsItsEcho() {
        val echo = PressEcho()
        val family = ControllerFamily.XBOX
        // The key first, or the button first: the second is dropped, once.
        assertFalse(echo.isEcho(Key.ARROW_DOWN, false, 0))
        assertTrue(echo.isEcho(GamepadButton.DPAD_DOWN, family, 20))
        assertFalse(echo.isEcho(GamepadButton.FACE_SOUTH, family, 1_000))
        assertTrue(echo.isEcho(Key.ENTER, false, 1_030))
        assertFalse(echo.isEcho(Key.ENTER, false, 2_000), "a keyboard's own Enter")
        assertFalse(echo.isEcho(GamepadButton.DPAD_UP, family, 2_010), "another button")
        // What the keyboard repeats while the button is held.
        assertFalse(echo.isEcho(GamepadButton.DPAD_LEFT, family, 5_000))
        assertTrue(echo.isEcho(Key.ARROW_LEFT, true, 5_400))
        assertFalse(echo.isEcho(Key.ARROW_LEFT, true, 6_000))
        // Nintendo's B says Back where an Xbox controller's A would: it is the meaning that is compared.
        assertFalse(echo.isEcho(Key.ESCAPE, false, 8_000))
        assertTrue(echo.isEcho(GamepadButton.FACE_SOUTH, ControllerFamily.NINTENDO, 8_010))
    }

    @Test
    fun aLinuxStickIsAtRestWhereItWasFoundUntilItMoves() {
        val initial = JoystickLayout.EVENT_AXIS or JoystickLayout.EVENT_INIT
        val state = JoystickState("js:js0", layout(ControllerFamily.GENERIC, xboxKeys))
        state.apply(-32767, initial, 0)
        state.apply(-32767, initial, 1)
        assertEquals(0f to 0f, state.snapshot().let { it.stickX to it.stickY }, "not reported yet is not a push")
        state.apply(-32000, JoystickLayout.EVENT_AXIS, 0)
        assertEquals(0f, state.snapshot().stickX, "trembling where it was found")
        state.apply(0, JoystickLayout.EVENT_AXIS, 0)
        assertEquals(0f, state.snapshot().stickX)
        state.apply(-32767, JoystickLayout.EVENT_AXIS, 0)
        assertEquals(-1f, state.snapshot().stickX, "a push, now that it has moved")
    }

    @Test
    fun buttonsPressedWhileRefluxIsNotInUseDoNothing() {
        translator.update(pad(GamepadButton.FACE_SOUTH), 0, active = false)
        translator.update(pad(GamepadButton.FACE_SOUTH, GamepadButton.DPAD_DOWN), 600, active = false)
        translator.update(pad(GamepadButton.FACE_SOUTH), 700, active = true)
        assertTrue(presses.isEmpty(), "a button already held when Reflux comes back is not a press")
        translator.update(pad(), 716)
        translator.update(pad(GamepadButton.FACE_EAST), 732)
        assertEquals(listOf(GamepadButton.FACE_EAST), pressed())
    }

    @Test
    fun controllersAreTrackedSeparatelyAndForgottenWhenUnplugged() {
        translator.update(pad(id = "a") + pad(id = "b", family = ControllerFamily.XBOX), -16)
        translator.update(pad(GamepadButton.FACE_SOUTH, id = "a") + pad(id = "b", family = ControllerFamily.XBOX), 0)
        translator.update(pad(GamepadButton.FACE_SOUTH, id = "a") + pad(GamepadButton.FACE_SOUTH, id = "b", family = ControllerFamily.XBOX), 616)
        assertEquals(listOf(ControllerFamily.PLAYSTATION, ControllerFamily.XBOX), presses.map { it.second })
        translator.update(pad(GamepadButton.FACE_SOUTH, id = "a"), 632)
        translator.update(pad(GamepadButton.FACE_SOUTH, id = "a") + pad(GamepadButton.FACE_SOUTH, id = "b", family = ControllerFamily.XBOX), 648)
        assertEquals(2, presses.size, "a controller that comes back with a button held has not pressed it")
        translator.update(pad(GamepadButton.FACE_SOUTH, id = "a") + pad(id = "b", family = ControllerFamily.XBOX), 664)
        translator.update(pad(GamepadButton.FACE_SOUTH, id = "a") + pad(GamepadButton.FACE_SOUTH, id = "b", family = ControllerFamily.XBOX), 680)
        assertEquals(3, presses.size, "once released, it presses like any other")
    }

    @Test
    fun whateverIsHeldWhenAControllerAppearsIsNotAPress() {
        // Found on real hardware: a device whose resting state reads as "up" navigated upward forever.
        val stuck = pad(GamepadButton.DPAD_UP, GamepadButton.FACE_SOUTH, x = 1f, id = "new")
        translator.update(stuck, 0)
        translator.update(stuck, 500)
        translator.update(stuck, 5_000)
        assertTrue(presses.isEmpty(), "neither pressed nor repeated")
        translator.update(pad(GamepadButton.DPAD_UP, id = "new"), 5_016)
        translator.update(pad(GamepadButton.DPAD_UP, GamepadButton.FACE_EAST, id = "new"), 5_032)
        assertEquals(listOf(GamepadButton.FACE_EAST), pressed(), "what is pressed afterwards counts")
    }

    @Test
    fun xinputStatesAreReadByPosition() {
        val state = XInput.decode(slot = 1, buttons = 0x1000 or 0x0001 or 0x0020, leftTrigger = 20, rightTrigger = 200.toByte(), thumbX = 16384, thumbY = 32767)
        assertEquals("xinput:1", state.id)
        assertEquals(ControllerFamily.XBOX, state.family)
        assertEquals(setOf(GamepadButton.FACE_SOUTH, GamepadButton.DPAD_UP, GamepadButton.SELECT, GamepadButton.TRIGGER_RIGHT), state.buttons)
        assertEquals(0.5f, state.stickX, 0.01f)
        assertEquals(-1f, state.stickY, 0.01f, "up on the stick is up on screen")
        assertEquals(setOf(GamepadButton.FACE_EAST, GamepadButton.FACE_WEST, GamepadButton.FACE_NORTH), XInput.decode(0, 0xE000, 0, 0, 0, 0).buttons)
    }

    @Test
    fun hidControllersAreReadByTheirFamilysLayout() {
        // DualSense and DualShock 4 number their buttons Square, Cross, Circle, Triangle, L1, R1, L2, R2, Create, Options.
        val dualSense = Joysticks.decode(0, ControllerFamily.PLAYSTATION, buttons = 0b10_0000_0010, pov = 9000, x = 0f, y = 0f)
        assertEquals(setOf(GamepadButton.FACE_SOUTH, GamepadButton.START, GamepadButton.DPAD_RIGHT), dualSense.buttons)
        assertEquals(setOf(GamepadButton.FACE_WEST, GamepadButton.FACE_NORTH), Joysticks.decode(0, ControllerFamily.PLAYSTATION, 0b1001, 0xFFFF, 0f, 0f).buttons)
        // A Switch Pro controller starts with B, which is its south button.
        assertEquals(setOf(GamepadButton.FACE_SOUTH), Joysticks.decode(0, ControllerFamily.NINTENDO, 0b1, 0xFFFF, 0f, 0f).buttons)
        assertEquals(setOf(GamepadButton.FACE_EAST), Joysticks.decode(0, ControllerFamily.NINTENDO, 0b10, 0xFFFF, 0f, 0f).buttons)

        assertEquals(setOf(GamepadButton.DPAD_UP, GamepadButton.DPAD_LEFT), Joysticks.decode(0, ControllerFamily.GENERIC, 0, 31500, 0f, 0f).buttons)
        assertEquals(setOf(GamepadButton.DPAD_DOWN), Joysticks.decode(0, ControllerFamily.GENERIC, 0, 18000, 0f, 0f).buttons)
        assertEquals(setOf(GamepadButton.DPAD_UP), Joysticks.decode(0, ControllerFamily.GENERIC, 0, 0, 0f, 0f).buttons)
        // A device without a hat reports 0 for it, which is also the angle of "up".
        assertTrue(Joysticks.decode(0, ControllerFamily.GENERIC, 0, pov = null, 0f, 0f).buttons.isEmpty())
        // Windows lists other HID devices as joysticks with nothing on them; those are not controllers.
        assertFalse(Joysticks.isGameController(buttons = 0, axes = 0))
        assertFalse(Joysticks.isGameController(buttons = 2, axes = 3), "a flight-stick throttle is not something to browse with")
        assertTrue(Joysticks.isGameController(buttons = 14, axes = 6), "a DualSense")
        assertEquals(-1f, Joysticks.normalize(0, 0, 65535))
        assertEquals(1f, Joysticks.normalize(65535, 0, 65535))
        assertEquals(0f, Joysticks.normalize(5, 5, 5), "an axis without a range rests")
    }

    @Test
    fun familiesComeFromTheVendorOrTheName() {
        assertEquals(ControllerFamily.PLAYSTATION, ControllerFamilies.of(0x054C))
        assertEquals(ControllerFamily.XBOX, ControllerFamilies.of(0x045E))
        assertEquals(ControllerFamily.NINTENDO, ControllerFamilies.of(0x057E))
        assertEquals(ControllerFamily.XBOX, ControllerFamilies.of(0x24C6, "PowerA Xbox One Controller"))
        assertEquals(ControllerFamily.PLAYSTATION, ControllerFamilies.of(0x0F0D, "Wireless Controller"), "a clone that copies Sony's product string")
        assertEquals(ControllerFamily.PLAYSTATION, ControllerFamilies.of(0, "Sony Interactive Entertainment Wireless Controller"))
        assertEquals(ControllerFamily.PLAYSTATION, ControllerFamilies.of(0x0F0D, "HORI DualShock 4 Compatible Pad"))
        assertEquals(ControllerFamily.GENERIC, ControllerFamilies.of(0x046D, "Logitech Dual Action"))
    }

    /** 8BitDo's USB vendor. */
    private val EIGHTBITDO = 0x2DC8

    // B-127: an 8BitDo pad was shown with PlayStation shapes, and its X and Y did each other's actions.

    @Test
    fun aThirdPartyWirelessControllerIsNotAPlayStationController() {
        // The names 8BitDo's pads report, in their XInput (xpad) and DInput (HID) modes.
        for (name in listOf("8BitDo Ultimate Wireless Controller", "8BitDo Ultimate 2 Wireless Controller", "8BitDo Pro 2 Wired Controller", "8BitDo Ultimate Wired Controller")) {
            assertEquals(ControllerFamily.GENERIC, ControllerFamilies.of(EIGHTBITDO, name), name)
            assertEquals(ControllerFamily.GENERIC, ControllerFamilies.of(0, name), "$name, its vendor hidden by an adapter")
        }
        assertEquals(ControllerFamily.XBOX, ControllerFamilies.of(EIGHTBITDO, "8BitDo Xbox Wired Controller"))
    }

    @Test
    fun anXInputPadOnLinuxThatIsNotMicrosoftsKeepsXWestAndYNorth() {
        // xpad's key bits are the same for every XInput pad; the family now comes from the name, and is generic.
        val family = ControllerFamilies.of(EIGHTBITDO, "8BitDo Ultimate Wireless Controller")
        val pad = layout(family, xboxKeys)
        assertEquals(
            listOf(GamepadButton.FACE_SOUTH, GamepadButton.FACE_EAST, GamepadButton.FACE_WEST, GamepadButton.FACE_NORTH),
            (0..3).map { pad.button(it) },
            "A, B, X, Y where they are on the pad",
        )
        // The actions agree with the glyphs: X is the contextual action, Y the navigation, and both are labelled as letters.
        assertEquals(dev.reflux.core.input.SemanticAction.CONTEXT, dev.reflux.core.input.InputMapping.map(pad.button(2)!!, family, dev.reflux.core.input.InputContext.BROWSE))
        assertEquals(dev.reflux.core.input.SemanticAction.TOGGLE_NAVIGATION, dev.reflux.core.input.InputMapping.map(pad.button(3)!!, family, dev.reflux.core.input.InputContext.BROWSE))
        assertEquals("X", dev.reflux.core.input.InputMapping.glyph(pad.button(2)!!, family))
        assertEquals("Y", dev.reflux.core.input.InputMapping.glyph(pad.button(3)!!, family))
    }

    @Test
    fun anEightBitDoPadInDInputModeOnLinuxActsByItsLetters() {
        // hid-generic gives a HID gamepad's buttons 1 to 15 the codes BTN_A (0x130) to BTN_THUMBR (0x13E): A, B, C, X, Y, Z, ...
        val keys = (0x130..0x13E).toSet()
        val pad = JoystickLayout.of(ControllerFamilies.of(EIGHTBITDO, "8BitDo Ultimate Wireless Controller"), keys, setOf(0, 1, 2, 3, 4, 5, 0x10, 0x11))
        assertEquals(GamepadButton.FACE_SOUTH, pad.button(0), "A")
        assertEquals(GamepadButton.FACE_EAST, pad.button(1), "B")
        assertEquals(GamepadButton.FACE_WEST, pad.button(3), "X")
        assertEquals(GamepadButton.FACE_NORTH, pad.button(4), "Y")
    }

    @Test
    fun anEightBitDoPadThatOnlyNumbersItsButtonsOnLinuxActsAsItDoesOnWindows() {
        // A HID joystick collection: hid-input gives buttons 1 to 15 the codes BTN_TRIGGER (0x120) onward, numbers and nothing more.
        // Windows reads the same buttons with 8BitDo's gamepad order (A, B, C, X, Y, Z, ...); Linux now does too (RC 1 Part 2, I3).
        val keys = (0x120..0x12E).toSet()
        val axes = setOf(0, 1, 2, 3, 4, 5, 0x10, 0x11)
        val family = ControllerFamilies.of(EIGHTBITDO, "8BitDo Ultimate Wireless Controller")
        val pad = JoystickLayout.of(family, keys, axes, EIGHTBITDO)
        val windows = NumberedButtons.layoutOf(EIGHTBITDO, family)
        for (number in 0..14) assertEquals(NumberedButtons.position(number, windows), pad.button(number), "button ${number + 1} as on Windows")
        assertEquals(GamepadButton.FACE_SOUTH, pad.button(0), "A")
        assertEquals(GamepadButton.FACE_WEST, pad.button(3), "X")
        assertEquals(GamepadButton.FACE_NORTH, pad.button(4), "Y")
        assertNull(pad.button(2), "C, which the pad does not have")
        // Another vendor's driverless pad keeps the usual numbering: west, south, east, north.
        val other = JoystickLayout.of(ControllerFamilies.of(0x046D, "Logitech Dual Action"), keys, axes, 0x046D)
        assertEquals(listOf(GamepadButton.FACE_WEST, GamepadButton.FACE_SOUTH, GamepadButton.FACE_EAST, GamepadButton.FACE_NORTH), (0..3).map { other.button(it) })
    }

    @Test
    fun anEightBitDoPadOnLinuxIsReadFromItsSysfsDescriptionAndItsEvents() {
        // The whole path on Linux: the device's sysfs description (name, vendor, capabilities), then its joystick events.
        val root = java.nio.file.Files.createTempDirectory("reflux-js")
        val device = root.resolve("js0/device").also { java.nio.file.Files.createDirectories(it.resolve("id")); java.nio.file.Files.createDirectories(it.resolve("capabilities")) }
        java.nio.file.Files.writeString(device.resolve("name"), "8BitDo Ultimate Wireless Controller\n")
        java.nio.file.Files.writeString(device.resolve("id/vendor"), "2dc8\n")
        // Buttons 0x120 to 0x12E (a joystick collection) and the sticks, triggers and hat.
        java.nio.file.Files.writeString(device.resolve("capabilities/key"), "7fff00000000 0 0 0 0\n")
        java.nio.file.Files.writeString(device.resolve("capabilities/abs"), "3003f\n")
        val layout = assertNotNull(JoystickLayout.read(device))
        val state = JoystickState("js:js0", layout)
        // X pressed and released between two polls, then Y held: both are seen, as the pad's letters.
        state.apply(1, JoystickLayout.EVENT_BUTTON, 3)
        state.apply(0, JoystickLayout.EVENT_BUTTON, 3)
        assertEquals(setOf(GamepadButton.FACE_WEST), state.snapshot().buttons)
        state.apply(1, JoystickLayout.EVENT_BUTTON, 4)
        assertEquals(setOf(GamepadButton.FACE_NORTH), state.snapshot().buttons)
        assertEquals(setOf(GamepadButton.FACE_NORTH), state.snapshot().buttons, "still held")
        state.apply(0, JoystickLayout.EVENT_BUTTON, 4)
        assertTrue(state.snapshot().buttons.isEmpty())
        root.toFile().deleteRecursively()
    }

    @Test
    fun anEightBitDoPadInDInputModeOnWindowsActsByItsLetters() {
        val family = ControllerFamilies.of(NumberedButtons.EIGHTBITDO, "8BitDo Ultimate Wireless Controller")
        val layout = NumberedButtons.layoutOf(NumberedButtons.EIGHTBITDO, family)
        assertEquals(NumberedButtons.Layout.GAMEPAD_ORDER, layout)
        fun press(button: Int) = Joysticks.decode(0, family, layout, 1 shl button, null, 0f, 0f).buttons
        assertEquals(setOf(GamepadButton.FACE_SOUTH), press(0), "A")
        assertEquals(setOf(GamepadButton.FACE_EAST), press(1), "B")
        assertTrue(press(2).isEmpty(), "C, which the pad does not have")
        assertEquals(setOf(GamepadButton.FACE_WEST), press(3), "X")
        assertEquals(setOf(GamepadButton.FACE_NORTH), press(4), "Y")
        assertEquals(setOf(GamepadButton.SHOULDER_LEFT), press(6))
        assertEquals(setOf(GamepadButton.TRIGGER_RIGHT), press(9))
        assertEquals(setOf(GamepadButton.START), press(11))
        assertEquals(setOf(GamepadButton.STICK_RIGHT), press(14))
        // Every other controller numbers its buttons as before.
        assertEquals(NumberedButtons.Layout.STANDARD, NumberedButtons.layoutOf(0x054C, ControllerFamily.PLAYSTATION))
        assertEquals(NumberedButtons.Layout.STANDARD, NumberedButtons.layoutOf(0x046D, ControllerFamily.GENERIC))
        assertEquals(NumberedButtons.Layout.NINTENDO, NumberedButtons.layoutOf(0x057E, ControllerFamily.NINTENDO))
    }

    @Test
    fun xinputDevicesAreRecognizedSoTheyAreNotReadTwice() {
        assertEquals(0x045E to 0x02FF, Joysticks.xinputIds("""\\?\HID#VID_045E&PID_02FF&IG_00#8&1a2b3c4d&0&0000#{4d1e55b2-f16f-11cf-88cb-001111000030}"""))
        assertEquals(
            0x045E to 0x0B13,
            Joysticks.xinputIds("""\\?\HID#{00001812-0000-1000-8000-00805f9b34fb}_Dev_VID&02045e_PID&0b13_REV&0509_ac8ebd09b98e&IG_00#a&2336e19&3&0000#{4d1e55b2-f16f-11cf-88cb-001111000030}"""),
            "an Xbox controller connected over Bluetooth",
        )
        assertNull(Joysticks.xinputIds("""\\?\HID#VID_054C&PID_0CE6&MI_03#8&2f1e3a7&0&0000#{4d1e55b2-f16f-11cf-88cb-001111000030}"""), "a DualSense is not an XInput device")
    }

    // Linux ------------------------------------------------------------------------------------------

    /** Capabilities as the kernel prints them in sysfs for 64-bit words: an Xbox pad, a DualSense, a driverless pad. */
    private val xboxKeys = "7cdb000000000000 0 0 0 0"
    private val dualSenseKeys = "7fdb000000000000 0 0 0 0"
    private val numberedKeys = "fff00000000 0 0 0 0"
    private val sticksTriggersAndHat = "3003f"

    private fun layout(family: ControllerFamily, keys: String, abs: String = sticksTriggersAndHat) =
        JoystickLayout.of(family, JoystickLayout.bits(keys, 64), JoystickLayout.bits(abs, 64))

    @Test
    fun linuxButtonNumbersAreResolvedThroughTheDevicesCapabilities() {
        val dualSense = layout(ControllerFamily.PLAYSTATION, dualSenseKeys)
        assertEquals(
            listOf(GamepadButton.FACE_SOUTH, GamepadButton.FACE_EAST, GamepadButton.FACE_NORTH, GamepadButton.FACE_WEST, GamepadButton.SHOULDER_LEFT, GamepadButton.SHOULDER_RIGHT,
                GamepadButton.TRIGGER_LEFT, GamepadButton.TRIGGER_RIGHT, GamepadButton.SELECT, GamepadButton.START, GamepadButton.HOME, GamepadButton.STICK_LEFT, GamepadButton.STICK_RIGHT),
            (0..12).map { dualSense.button(it) },
        )
        assertNull(dualSense.button(13))

        // The Xbox driver has no trigger buttons, and names its X and Y after the positions they are not in.
        val xbox = layout(ControllerFamily.XBOX, xboxKeys)
        assertEquals(
            listOf(GamepadButton.FACE_SOUTH, GamepadButton.FACE_EAST, GamepadButton.FACE_WEST, GamepadButton.FACE_NORTH, GamepadButton.SHOULDER_LEFT, GamepadButton.SHOULDER_RIGHT,
                GamepadButton.SELECT, GamepadButton.START, GamepadButton.HOME, GamepadButton.STICK_LEFT, GamepadButton.STICK_RIGHT),
            (0..10).map { xbox.button(it) },
        )

        val numbered = layout(ControllerFamily.GENERIC, numberedKeys, abs = "30027")
        assertEquals(listOf(GamepadButton.FACE_WEST, GamepadButton.FACE_SOUTH, GamepadButton.FACE_EAST, GamepadButton.FACE_NORTH), (0..3).map { numbered.button(it) })
        assertEquals(GamepadButton.START, numbered.button(9))
    }

    @Test
    fun linuxEventsBecomeControllerState() {
        val state = JoystickState("js:js0", layout(ControllerFamily.XBOX, xboxKeys))
        fun button(number: Int, down: Boolean) = state.apply(if (down) 1 else 0, JoystickLayout.EVENT_BUTTON, number)
        fun axis(number: Int, value: Int) = state.apply(value.toShort(), JoystickLayout.EVENT_AXIS, number)

        // What a device reports when it is opened: everything at rest, flagged as initial state.
        state.apply(0, JoystickLayout.EVENT_BUTTON or JoystickLayout.EVENT_INIT, 0)
        state.apply(-32767, JoystickLayout.EVENT_AXIS or JoystickLayout.EVENT_INIT, 2)
        state.apply(-32767, JoystickLayout.EVENT_AXIS or JoystickLayout.EVENT_INIT, 5)
        assertTrue(state.snapshot().buttons.isEmpty(), "resting triggers are not pressed")

        button(0, down = true)
        axis(0, 16384)
        axis(1, -32767)
        axis(7, 32767) // the D-pad is a hat: axis 7 is its vertical
        axis(5, 20000) // right trigger pulled
        val snapshot = state.snapshot()
        assertEquals(setOf(GamepadButton.FACE_SOUTH, GamepadButton.DPAD_DOWN, GamepadButton.TRIGGER_RIGHT), snapshot.buttons)
        assertEquals(0.5f, snapshot.stickX, 0.01f)
        assertEquals(-1f, snapshot.stickY, 0.01f)
        assertEquals(ControllerFamily.XBOX, snapshot.family)

        // A tap that begins and ends between two polls is still seen once.
        button(0, down = false)
        button(1, down = true)
        button(1, down = false)
        assertTrue(GamepadButton.FACE_EAST in state.snapshot().buttons)
        assertTrue(GamepadButton.FACE_EAST !in state.snapshot().buttons)
    }

    @Test
    fun aControllersMotionSensorsAreNotAController() {
        // A DualSense also appears as a second joystick device that has axes (accelerometer, gyroscope) and no buttons.
        assertFalse(layout(ControllerFamily.PLAYSTATION, keys = "0", abs = "3f").isController)
        assertTrue(layout(ControllerFamily.PLAYSTATION, dualSenseKeys).isController)
        assertTrue(layout(ControllerFamily.GENERIC, numberedKeys, abs = "30027").isController)
    }

    @Test
    fun onAPadWithoutTriggersTheThirdAxesAreNotTriggers() {
        val state = JoystickState("js:js0", layout(ControllerFamily.GENERIC, numberedKeys, abs = "30027"))
        state.apply(32767, JoystickLayout.EVENT_AXIS, 2)
        state.apply(32767, JoystickLayout.EVENT_AXIS, 3)
        assertTrue(state.snapshot().buttons.isEmpty(), "that is its right stick")
    }

    /** B-050: the joystick API, which corrupted the heap when a pad came or went while it was asked, waits for the controllers to settle. */
    @Test
    fun theJoystickApiIsAskedOnlyForOtherPadsAndOnlyOnceTheControllersHaveSettled() {
        val xbox = """\\?\HID#VID_045E&PID_02FF&IG_00#8&1a2b3c4d&0&0000#{4d1e55b2-f16f-11cf-88cb-001111000030}"""
        val dualSense = """\\?\HID#VID_054C&PID_0CE6&MI_03#8&2f1e3a7&0&0000#{4d1e55b2-f16f-11cf-88cb-001111000030}"""
        val gate = JoystickGate(settleMs = 4_000)

        assertEquals(JoystickGate.Verdict.OnlyXInput, gate.check(emptySet(), now = 0))
        assertEquals(JoystickGate.Verdict.OnlyXInput, gate.check(setOf(xbox), now = 1_000), "an XInput pad is never read through the joystick API")
        assertEquals(JoystickGate.Verdict.OnlyXInput, gate.check(setOf(xbox), now = 60_000))

        // A DualSense is switched on: not asked until the list has stayed the same for 4 s.
        assertEquals(JoystickGate.Verdict.Wait(until = 64_000), gate.check(setOf(xbox, dualSense), now = 60_000))
        assertEquals(JoystickGate.Verdict.Wait(until = 64_000), gate.check(setOf(xbox, dualSense), now = 63_999))
        assertEquals(JoystickGate.Verdict.Ask, gate.check(setOf(xbox, dualSense), now = 64_000))
        assertEquals(JoystickGate.Verdict.Ask, gate.check(setOf(xbox, dualSense), now = 90_000))

        // Switched off and on again quickly: each change starts the wait again.
        assertEquals(JoystickGate.Verdict.OnlyXInput, gate.check(setOf(xbox), now = 91_000))
        assertEquals(JoystickGate.Verdict.Wait(until = 95_500), gate.check(setOf(xbox, dualSense), now = 91_500))
        assertEquals(JoystickGate.Verdict.Wait(until = 95_500), gate.check(setOf(xbox, dualSense), now = 93_000))
        assertEquals(JoystickGate.Verdict.Ask, gate.check(setOf(xbox, dualSense), now = 95_500))
    }

    @Test
    fun linuxControllersAreFoundAndReadFromDeviceNodes() {
        val root = Files.createTempDirectory("reflux-gamepads").also { it.toFile().deleteOnExit() }
        val devices = root.resolve("dev/input").createDirectories()
        val sysfs = root.resolve("sys/class/input").createDirectories()
        fun describe(node: String, name: String, vendor: String, keys: String) {
            val device = sysfs.resolve(node).resolve("device")
            device.resolve("id").createDirectories()
            device.resolve("capabilities").createDirectories()
            device.resolve("name").writeText("$name\n")
            device.resolve("id/vendor").writeText("$vendor\n")
            device.resolve("capabilities/key").writeText("$keys\n")
            device.resolve("capabilities/abs").writeText("$sticksTriggersAndHat\n")
        }
        fun events(vararg events: Triple<Int, Int, Int>): ByteArray {
            val buffer = ByteBuffer.allocate(events.size * JoystickLayout.EVENT_SIZE).order(ByteOrder.LITTLE_ENDIAN)
            events.forEach { (value, type, number) -> buffer.putInt(0).putShort(value.toShort()).put(type.toByte()).put(number.toByte()) }
            return buffer.array()
        }
        describe("js0", "DualSense Wireless Controller", "054c", dualSenseKeys)
        devices.resolve("js0").writeBytes(events(Triple(1, JoystickLayout.EVENT_BUTTON, 1), Triple(32767, JoystickLayout.EVENT_AXIS, 0)))
        describe("js1", "Microsoft X-Box One pad", "045e", xboxKeys)
        devices.resolve("js1").writeBytes(events(Triple(1, JoystickLayout.EVENT_BUTTON, 2)))
        devices.resolve("event5").writeBytes(ByteArray(24)) // not a joystick node
        sysfs.resolve("js2").createDirectories() // a node without a description is skipped
        devices.resolve("js2").writeBytes(ByteArray(0))
        describe("js3", "DualSense Wireless Controller Motion Sensors", "054c", "0") // axes only: not a controller
        devices.resolve("js3").writeBytes(events(Triple(32767, JoystickLayout.EVENT_AXIS, 0)))

        LinuxGamepads(devices, sysfs).use { reader ->
            var states = emptyList<GamepadState>()
            val deadline = System.currentTimeMillis() + 5_000
            while (System.currentTimeMillis() < deadline && states.count { it.buttons.isNotEmpty() } < 2) {
                Thread.sleep(20)
                val polled = reader.poll()
                // Taps are reported once, so keep the snapshot that carried them.
                states = polled.map { now -> states.firstOrNull { it.id == now.id && it.buttons.isNotEmpty() } ?: now }
            }
            assertEquals(listOf("js:js0", "js:js1"), states.map { it.id })
            val dualSense = assertNotNull(states.firstOrNull { it.id == "js:js0" })
            assertEquals(ControllerFamily.PLAYSTATION, dualSense.family)
            assertEquals(setOf(GamepadButton.FACE_EAST), dualSense.buttons, "Circle")
            assertEquals(ControllerFamily.XBOX, states[1].family)
            assertEquals(setOf(GamepadButton.FACE_WEST), states[1].buttons, "X")
        }
        assertTrue(LinuxGamepads(Path.of(root.toString(), "missing"), sysfs).poll().isEmpty(), "a machine without input devices has no controllers")
    }

    @Test
    fun thePlatformReaderLoadsAndReportsWhatIsConnected() {
        val reader = GamepadInput.platformReader() ?: return
        reader.use {
            // Whatever is plugged in, reading must work and controllers at rest must not navigate.
            val states = it.poll()
            println("Connected controllers: " + states.joinToString { state -> "${state.id} (${state.family})" }.ifEmpty { "none" })
            assertTrue(states.all { state -> state.id.isNotBlank() })
        }
    }
}
