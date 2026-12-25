package dev.reflux.android.playback

import kotlin.test.Test
import kotlin.test.assertEquals

/** B-251: a sound output's place, as a Fire TV gave it after a jump on 2026-12-25, and as others give it. */
class SteadyHeadTest {
    private val head = SteadyHead(48_000)

    @Test
    fun theOutputBeforesPlaceIsNotTakenForThisOnes() {
        assertEquals(0, head.of(96_095, 40), "two seconds, forty milliseconds in")
        assertEquals(0, head.of(0, 70))
        assertEquals(863, head.of(863, 250))
        assertEquals(2_399, head.of(2_399, 280))
    }

    @Test
    fun itNeverGoesBack() {
        assertEquals(2_000, head.of(2_000, 50))
        assertEquals(2_000, head.of(0, 80))
        assertEquals(2_000, head.of(1_536, 110))
        assertEquals(3_072, head.of(3_072, 140))
    }

    @Test
    fun aRealNewBeginningOfTheCounterIsPassedOn() {
        assertEquals(Int.MAX_VALUE - 10, head.of(Int.MAX_VALUE - 10, 44_000_000))
        assertEquals(Int.MIN_VALUE + 1_000, head.of(Int.MIN_VALUE + 1_000, 44_000_100))
        assertEquals(-500, head.of(-500, 88_000_000))
        assertEquals(1_000, head.of(1_000, 89_000_000), "past 4,294,967,296 frames")
    }

    @Test
    fun anOutputThatCountsInItsOwnTimeIsBelievedAfterItsBeginning() {
        assertEquals(400_000, head.of(400_000, 1_200))
    }

    @Test
    fun emptiedItCountsFromNothing() {
        head.of(480_000, 10_000)
        head.reset()
        assertEquals(0, head.of(480_000, 20))
        assertEquals(1_536, head.of(1_536, 60))
    }
}
