package dev.reflux.android

import androidx.media3.extractor.SeekPoint
import dev.reflux.android.playback.LinesInProgress
import kotlin.test.Test
import kotlin.test.assertEquals

/** How far back a jump begins to read for a line in progress (B-371). */
class LinesInProgressTest {
    /** A key frame every two seconds, in a film of [bytesPerSecond]. */
    private fun film(bytesPerSecond: Long): (Long) -> SeekPoint = { timeUs -> (timeUs / 2_000_000 * 2).let { SeekPoint(it * 1_000_000, it * bytesPerSecond) } }

    @Test
    fun readingBeginsTenSecondsEarlierWhereThatIsCheap() =
        assertEquals(46_000_000L, LinesInProgress.ledFrom(57_000_000, budget = 20_000_000, film(1_000_000)).timeUs)

    @Test
    fun aLargerFilmIsReadLessFarBack() =
        assertEquals(50_000_000L, LinesInProgress.ledFrom(57_000_000, budget = 20_000_000, film(3_000_000)).timeUs)

    @Test
    fun andNotAtAllWhereTheConnectionIsTooSlow() =
        assertEquals(56_000_000L, LinesInProgress.ledFrom(57_000_000, budget = 100_000, film(3_000_000)).timeUs)

    @Test
    fun nothingIsReadBeforeTheBeginning() =
        assertEquals(0L, LinesInProgress.ledFrom(3_000_000, budget = 20_000_000, film(1_000_000)).timeUs)

    @Test
    fun aConnectionIsAskedForLessThanHalfASecond() {
        assertEquals(1_500_000L, LinesInProgress.budgetBytes(40_000_000, local = false))
        assertEquals(16L * 1024 * 1024, LinesInProgress.budgetBytes(2_000_000_000, local = false))
        assertEquals(16L * 1024 * 1024, LinesInProgress.budgetBytes(0, local = true))
    }
}
