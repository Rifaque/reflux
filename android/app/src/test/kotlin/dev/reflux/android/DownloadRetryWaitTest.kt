package dev.reflux.android

import dev.reflux.android.download.BackgroundDownloads
import dev.reflux.core.offline.RetryPlan
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** For which of its scheduled retries the running transfer job waits (B-287): only while it runs may Reflux use the network out of sight. */
class DownloadRetryWaitTest {
    private val now = 1_000_000L

    @Test
    fun theJobWaitsForTheFirstThreeRetriesAndNotForTheLongOnes() {
        val waits = RetryPlan.INTERVALS_MS.map { BackgroundDownloads.nearRetry(now + it, now) }
        waits.take(3).forEach { assertNotNull(it) }
        waits.drop(3).forEach { assertNull(it) }
    }

    @Test
    fun theRetryIsDueWhenTheWaitIsOver() {
        for (due in listOf(now + 30_000L, now, now - 5_000L)) {
            val wait = assertNotNull(BackgroundDownloads.nearRetry(due, now))
            assertEquals(true, RetryPlan.due(due, now + wait, networkReturned = false))
        }
    }

    @Test
    fun withoutARetryTheJobDoesNotWait() = assertNull(BackgroundDownloads.nearRetry(null, now))
}
