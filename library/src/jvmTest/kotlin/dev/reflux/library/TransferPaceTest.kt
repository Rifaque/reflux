package dev.reflux.library

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** How long a download still takes, from what arrived lately, and when nothing is said of it (B-320). */
class TransferPaceTest {
    private val mb = 1024L * 1024
    private val total = 1_000 * mb

    /** Arrivals of [mbPerSecond] for [seconds] from [at], one a second; returns when and with how much it ended. */
    private fun TransferPace.arrive(at: Long, bytes: Long, mbPerSecond: Int, seconds: Int): Pair<Long, Long> {
        for (second in 1..seconds) arrived(at + second * 1_000L, bytes + second * mbPerSecond * mb)
        return at + seconds * 1_000L to bytes + seconds * mbPerSecond * mb
    }

    @Test
    fun nothingIsSaidUntilThereIsEnoughToSayItFrom() {
        val pace = TransferPace("a")
        assertNull(pace.leftMs(0, total))
        pace.arrived(0, 0)
        assertNull(pace.leftMs(1_000, total))
        val (at, bytes) = pace.arrive(0, 0, 5, 9)
        assertNull(pace.leftMs(at, total), "nine seconds are not enough")
        val (then, _) = pace.arrive(at, bytes, 5, 1)
        assertEquals(190_000L, pace.leftMs(then, total), "950 MB at 5 MB a second")
    }

    @Test
    fun itFollowsAConnectionThatChanges() {
        val pace = TransferPace("a").also { it.arrived(0, 0) }
        val (at, bytes) = pace.arrive(0, 0, 10, 30)
        assertEquals(70_000L, pace.leftMs(at, total))
        val (slower, less) = pace.arrive(at, bytes, 1, 60)
        val left = assertNotNull(pace.leftMs(slower, total))
        assertEquals((total - less) / mb * 1_000, left, "after the window only the pace of now counts")
    }

    @Test
    fun burstsDoNotSwingIt() {
        val pace = TransferPace("a").also { it.arrived(0, 0) }
        // Ten seconds at 8 MB a second, ten with nothing: 4 MB a second.
        var at = 0L
        var bytes = 0L
        val said = mutableListOf<Long>()
        repeat(5) {
            val (t, b) = pace.arrive(at, bytes, 8, 10)
            at = t + 10_000; bytes = b
            if (it >= 2) said += (total - bytes) / (assertNotNull(pace.leftMs(at, total)) / 1_000) / mb
        }
        assertTrue(said.all { it in 3..5 }, "MB a second: $said")
    }

    @Test
    fun aTransferThatStandsStillTakesLongerAndThenSaysNothing() {
        val pace = TransferPace("a").also { it.arrived(0, 0) }
        val (at, _) = pace.arrive(0, 0, 5, 20)
        val before = assertNotNull(pace.leftMs(at, total))
        assertTrue(assertNotNull(pace.leftMs(at + 15_000, total)) > before)
        assertNull(pace.leftMs(at + TransferPace.STALLED_MS + 1, total))
    }

    @Test
    fun aClockSetBackOrASourceThatStartsOverBeginsAgain() {
        val pace = TransferPace("a").also { it.arrived(100_000, 0) }
        pace.arrive(100_000, 0, 5, 20)
        pace.arrived(50_000, 101 * mb)
        assertNull(pace.leftMs(50_000, total))
        val (at, bytes) = pace.arrive(50_000, 101 * mb, 5, 12)
        assertNotNull(pace.leftMs(at, total))
        pace.arrived(at + 1_000, bytes / 2)
        assertNull(pace.leftMs(at + 1_000, total))
    }

    @Test
    fun aFastConnectionKeepsAFewMoments() {
        val pace = TransferPace("a").also { it.arrived(0, 0) }
        for (step in 1..20_000) pace.arrived(step * 10L, step * mb)
        assertEquals(10_000L, assertNotNull(pace.leftMs(200_000, 21_000 * mb)), "100 MB a second")
    }
}
