package dev.reflux.ui

import androidx.compose.runtime.MonotonicFrameClock
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** L9: how long focus is waited for is time, at any display's rate, and enough frames on a slow device; and never without end. */
class FocusPatienceTest {
    /** A display of [hz], whose frames come as soon as they are asked for. */
    private class Display(private val hz: Int) : MonotonicFrameClock {
        var frames = 0
        override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R = onFrame(frames++ * 1_000_000_000L / hz)
        val elapsedMs get() = (frames - 1) * 1_000L / hz
    }

    private fun waited(hz: Int, thereAfterMs: Long = Long.MAX_VALUE): Display {
        val display = Display(hz)
        runTest { withContext(display) { withinFocusPatience { display.elapsedMs >= thereAfterMs } } }
        return display
    }

    @Test
    fun atAnyRateItIsTheSameTime() {
        for (hz in listOf(50, 60, 90, 120, 144, 240)) assertTrue(waited(hz).elapsedMs in 500..620, "$hz Hz: ${waited(hz).elapsedMs} ms")
    }

    @Test
    fun aSlowDeviceGetsItsFrames() {
        assertEquals(30, waited(10).frames)
        assertTrue(waited(10).elapsedMs >= 2_900)
    }

    @Test
    fun whatIsThereIsNotWaitedFor() {
        for (hz in listOf(60, 120)) {
            assertEquals(1, waited(hz, 0).frames, "at once")
            assertTrue(waited(hz, 200).elapsedMs in 200..220)
        }
        // At 120 Hz 30 frames are 250 ms: what came after them, and within the half second, was missed.
        assertTrue(waited(120, 400).elapsedMs in 400..420)
    }
}
