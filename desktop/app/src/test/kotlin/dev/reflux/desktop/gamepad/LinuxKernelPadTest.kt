package dev.reflux.desktop.gamepad

import dev.reflux.core.input.GamepadButton
import org.junit.Assume.assumeTrue
import org.junit.Before
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What Reflux hears of controllers the Linux kernel reports (B-293), through `/dev/input/js*` as in use. Runs where a virtual
 * controller can be made ([VirtualPad]); elsewhere it is skipped, and `GamepadTest` has the same rules without a kernel.
 */
class LinuxKernelPadTest {
    @Before
    fun aKernelThatTakesOne() = assumeTrue("needs a writable /dev/uinput", VirtualPad.available)

    private fun listening(environment: Map<String, String> = emptyMap(), block: (CopyOnWriteArrayList<GamepadButton>) -> Unit) {
        val presses = CopyOnWriteArrayList<GamepadButton>()
        GamepadInput(LinuxGamepads(environment = environment), active = { true }) { button, _ -> presses += button }.use {
            Thread.sleep(3_000) // found at the reader's next look
            block(presses)
        }
    }

    private fun xbox(name: String = "Microsoft X-Box 360 pad", vendor: Int = 0x045E, product: Int = 0x028E) = VirtualPad(name, vendor, product)

    @Test
    fun onePressIsOneStep() = xbox().use { pad ->
        listening { presses ->
            repeat(5) { pad.hat(VirtualPad.HAT_X, 1); Thread.sleep(200) }
            pad.tap(VirtualPad.A)
            Thread.sleep(200)
            assertEquals(List(5) { GamepadButton.DPAD_RIGHT } + GamepadButton.FACE_SOUTH, presses.toList())
        }
    }

    /** Steam Input's own pad says again what the real one says: both are there, and one press is still one step (AC-B293-2). */
    @Test
    fun aSecondPadThatRepeatsTheFirstAddsNothing() = xbox("Sony Interactive Entertainment DualSense", 0x054C, 0x0CE6).use { real ->
        xbox("Microsoft X-Box 360 pad 0", 0x28DE, 0x11FF).use { steam ->
            listening { presses ->
                repeat(5) {
                    real.axis(VirtualPad.HAT_X, 1)
                    Thread.sleep(12)
                    steam.axis(VirtualPad.HAT_X, 1)
                    Thread.sleep(60)
                    real.axis(VirtualPad.HAT_X, 0)
                    steam.axis(VirtualPad.HAT_X, 0)
                    Thread.sleep(200)
                }
                assertEquals(List(5) { GamepadButton.DPAD_RIGHT }, presses.toList())
            }
        }
    }

    /** Started from Steam, the real pad is on Steam's list of those to leave alone, and Steam's own is read. */
    @Test
    fun whatSteamAsksToLeaveAloneIsNotRead() = xbox("DualSense Wireless Controller", 0x054C, 0x0CE6).use { real ->
        xbox("Microsoft X-Box 360 pad 0", 0x28DE, 0x11FF).use { steam ->
            listening(mapOf("SDL_GAMECONTROLLER_IGNORE_DEVICES" to "0x045e/0x028e,0x054c/0x0ce6")) { presses ->
                real.tap(VirtualPad.X)
                Thread.sleep(200)
                steam.tap(VirtualPad.A)
                Thread.sleep(200)
                assertEquals(listOf(GamepadButton.FACE_SOUTH), presses.toList())
            }
        }
    }

    /** Many pads' sticks read 0 of 255 until they are first moved, which is hard left and up: that is not a push (AC-B293-3). */
    @Test
    fun aStickThatHasNotSpokenYetIsAtRest() = VirtualPad(
        "Generic USB Joystick", 0x0079, 0x0006, axes = mapOf(0 to 0..255, 1 to 0..255, 2 to 0..255, 5 to 0..255, VirtualPad.HAT_X to -1..1, VirtualPad.HAT_Y to -1..1),
    ).use { pad ->
        listening { presses ->
            Thread.sleep(2_000)
            assertEquals(emptyList(), presses.toList(), "untouched")
            pad.axis(0, 128)
            pad.axis(1, 128)
            Thread.sleep(100)
            pad.axis(0, 255)
            Thread.sleep(60)
            pad.axis(0, 128)
            Thread.sleep(200)
            assertEquals(listOf(GamepadButton.DPAD_RIGHT), presses.toList())
        }
    }
}
