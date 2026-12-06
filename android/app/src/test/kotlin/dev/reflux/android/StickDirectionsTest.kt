package dev.reflux.android

import dev.reflux.core.input.GamepadButton
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** B-153: the left stick and the hat as directions, with the desktop's lines and repeats. */
class StickDirectionsTest {
    private fun StickDirections.stick(x: Float, y: Float = 0f, at: Long = 0L) = update(0f, x, 0f, y, at)

    @Test
    fun aPushIsOnePressAndAStickRestingNearTheLineDoesNotPressAgain() {
        val sticks = StickDirections()
        assertEquals(emptyList(), sticks.stick(0.55f))
        assertEquals(listOf(GamepadButton.DPAD_RIGHT), sticks.stick(0.62f))
        // Noise around the engaging line is no new press: it lets go only below 35%.
        for (x in listOf(0.58f, 0.63f, 0.5f, 0.61f, 0.4f, 0.65f)) assertEquals(emptyList(), sticks.stick(x), "at $x")
        assertEquals(emptyList(), sticks.stick(0.3f))
        assertEquals(listOf(GamepadButton.DPAD_RIGHT), sticks.stick(0.7f))
    }

    @Test
    fun theOtherWayIsANewPressAtOnce() {
        val sticks = StickDirections()
        assertEquals(listOf(GamepadButton.DPAD_RIGHT), sticks.stick(0.9f))
        assertEquals(listOf(GamepadButton.DPAD_LEFT), sticks.stick(-0.9f))
    }

    @Test
    fun aHeldDirectionRepeatsAfterADelayAtTheDesktopsPaceAndStopsWhenLetGo() {
        val sticks = StickDirections()
        sticks.stick(0.9f, at = 1_000)
        assertEquals(1_000 + StickDirections.REPEAT_DELAY_MS, sticks.nextRepeatAt)
        assertNull(sticks.repeat(1_000 + StickDirections.REPEAT_DELAY_MS - 1))
        // Further reports of the same held stick do not restart its delay.
        sticks.stick(0.92f, at = 1_200)
        assertEquals(GamepadButton.DPAD_RIGHT, sticks.repeat(1_000 + StickDirections.REPEAT_DELAY_MS))
        assertEquals(1_000 + StickDirections.REPEAT_DELAY_MS + StickDirections.REPEAT_INTERVAL_MS, sticks.nextRepeatAt)
        val second = 1_000 + StickDirections.REPEAT_DELAY_MS + StickDirections.REPEAT_INTERVAL_MS
        assertEquals(GamepadButton.DPAD_RIGHT, sticks.repeat(second))
        sticks.stick(0f, at = second + 10)
        assertNull(sticks.nextRepeatAt)
        assertNull(sticks.repeat(second + 1_000))
    }

    @Test
    fun theHatIsADpadAndResetForgetsWhatWasHeld() {
        val sticks = StickDirections()
        assertEquals(listOf(GamepadButton.DPAD_DOWN), sticks.update(0f, 0f, 1f, 0f, 0))
        assertEquals(GamepadButton.DPAD_DOWN, sticks.repeat(StickDirections.REPEAT_DELAY_MS))
        assertEquals(emptyList(), sticks.update(0f, 0f, 0f, 0f, 500))
        assertNull(sticks.nextRepeatAt)
        sticks.update(-1f, 0f, 0f, 0f, 600)
        sticks.reset()
        assertNull(sticks.nextRepeatAt)
        // After a reset the same push is a press again.
        assertEquals(listOf(GamepadButton.DPAD_LEFT), sticks.update(-1f, 0f, 0f, 0f, 700))
    }

    @Test
    fun aDiagonalLetGoOnOneAxisKeepsRepeatingTheOther() {
        val sticks = StickDirections()
        assertEquals(listOf(GamepadButton.DPAD_RIGHT, GamepadButton.DPAD_DOWN), sticks.stick(0.8f, 0.8f, at = 0))
        sticks.stick(0f, 0.8f, at = 100)
        assertEquals(GamepadButton.DPAD_DOWN, sticks.repeat(100 + StickDirections.REPEAT_DELAY_MS))
    }
}
