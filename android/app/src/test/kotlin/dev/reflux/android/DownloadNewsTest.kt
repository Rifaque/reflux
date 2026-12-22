package dev.reflux.android

import dev.reflux.android.download.DownloadNewsRules
import dev.reflux.android.launcher.WatchNextLink
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaLocation
import dev.reflux.core.model.ProfileId
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.VersionId
import dev.reflux.core.offline.Download
import dev.reflux.core.offline.DownloadFailure
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.Delivery
import dev.reflux.library.NewsEvent
import dev.reflux.library.NewsKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** NOTIF-03: when the end of a download is told, in what words, and what the notification's tap and Try again lead to. */
class DownloadNewsTest {
    private fun copy(
        state: DownloadState,
        failure: DownloadFailure? = null,
        retryAt: Long? = null,
        automatic: Boolean = false,
    ) = Download(
        id = "d1", itemId = MediaId("movie:heat"), originVersionId = VersionId("v"), origin = MediaLocation(SourceId("s"), "p"), path = "d1.mkv",
        state = state, failure = failure, createdAtEpochMs = 0, updatedAtEpochMs = 0, retryAtEpochMs = retryAt, automatic = automatic,
    )

    private fun event(kind: NewsKind, groupKey: String, itemId: String? = "movie:heat") = NewsEvent(
        id = "p:$groupKey", profile = ProfileId("p"), kind = kind, groupKey = groupKey, sourceId = "downloads", subject = "Heat", detail = "", season = null,
        firstNumber = null, lastNumber = null, count = 1, itemId = itemId, createdAt = 0, updatedAt = 0, delivery = Delivery.PENDING, deliveredAt = null, readAt = null,
    )

    @Test
    fun aCopyThatFinishesInTheBackgroundIsToldOnce() {
        val told = DownloadNewsRules.told(DownloadState.DOWNLOADING, copy(DownloadState.COMPLETED), inFront = false)
        assertEquals(DownloadNewsRules.Told("d1", completed = true, failure = null), told)
        assertNull(DownloadNewsRules.told(DownloadState.COMPLETED, copy(DownloadState.COMPLETED), inFront = false), "seeing it finished again tells nothing")
        assertNull(DownloadNewsRules.told(DownloadState.UNAVAILABLE, copy(DownloadState.COMPLETED), inFront = false), "a copy that came back was told when it first finished")
    }

    @Test
    fun withRefluxInFrontTheAppIsEnough() {
        assertNull(DownloadNewsRules.told(DownloadState.DOWNLOADING, copy(DownloadState.COMPLETED), inFront = true))
        assertNull(DownloadNewsRules.told(DownloadState.DOWNLOADING, copy(DownloadState.FAILED, DownloadFailure.INTERRUPTED), inFront = true))
    }

    @Test
    fun aCopyRefluxAskedForByItselfIsNotNews() {
        assertNull(DownloadNewsRules.told(DownloadState.DOWNLOADING, copy(DownloadState.COMPLETED, automatic = true), inFront = false))
    }

    @Test
    fun aFailureIsToldWhenRefluxHasStoppedTrying() {
        val failed = copy(DownloadState.FAILED, DownloadFailure.INSUFFICIENT_STORAGE)
        assertEquals(DownloadNewsRules.Told("d1", completed = false, failure = DownloadFailure.INSUFFICIENT_STORAGE), DownloadNewsRules.told(DownloadState.DOWNLOADING, failed, inFront = false))
        assertNull(DownloadNewsRules.told(DownloadState.DOWNLOADING, copy(DownloadState.FAILED, DownloadFailure.INTERRUPTED, retryAt = 1_000), inFront = false), "an automatic try is due: not over")
        assertNull(DownloadNewsRules.told(DownloadState.FAILED, failed, inFront = false), "not again for the same stop")
        assertEquals(DownloadFailure.UNKNOWN, DownloadNewsRules.told(null, copy(DownloadState.FAILED), inFront = false)?.failure)
    }

    @Test
    fun pausingAndCancellingTellNothing() {
        assertNull(DownloadNewsRules.told(DownloadState.DOWNLOADING, copy(DownloadState.PAUSED), inFront = false))
        assertNull(DownloadNewsRules.told(DownloadState.DOWNLOADING, copy(DownloadState.CANCELLED), inFront = false))
    }

    @Test
    fun everyReasonIsInWordsThatFinishAHeading() {
        for (failure in DownloadFailure.entries) {
            val words = DownloadNewsRules.reason(failure)
            assert(words.isNotBlank() && words[0].isLowerCase() && !words.endsWith(".")) { "$failure: $words" }
        }
        assertEquals("there isn't room on this device", DownloadNewsRules.reason(DownloadFailure.INSUFFICIENT_STORAGE))
    }

    @Test
    fun theNotificationOfAFailureNamesTheDownloadToTryAgain() {
        assertEquals("d1", DownloadNewsRules.downloadOf(event(NewsKind.DOWNLOAD_FAILED, "dl:d1:DOWNLOAD_FAILED")))
        assertEquals("a:b", DownloadNewsRules.downloadOf(event(NewsKind.DOWNLOAD_COMPLETED, "dl:a:b:DOWNLOAD_COMPLETED")))
        assertNull(DownloadNewsRules.downloadOf(event(NewsKind.EPISODE_ADDED, "dl:d1:DOWNLOAD_FAILED")))
        assertNull(DownloadNewsRules.downloadOf(event(NewsKind.DOWNLOAD_FAILED, "dl::DOWNLOAD_FAILED")))
        assertNull(DownloadNewsRules.downloadOf(event(NewsKind.DOWNLOAD_FAILED, "other")))
    }

    @Test
    fun theTapOnAFinishedCopyOpensItsFilmInTheProfileItWasToldTo() {
        val link = DownloadNewsRules.linkOf(event(NewsKind.DOWNLOAD_COMPLETED, "dl:d1:DOWNLOAD_COMPLETED"))
        assertEquals(WatchNextLink.Target(MediaId("movie:heat"), ProfileId("p")), WatchNextLink.target(link))
        assertNull(DownloadNewsRules.linkOf(event(NewsKind.DOWNLOAD_COMPLETED, "dl:d1:DOWNLOAD_COMPLETED", itemId = null)))
        assertNull(DownloadNewsRules.linkOf(event(NewsKind.DOWNLOAD_FAILED, "dl:d1:DOWNLOAD_FAILED")), "a failure opens Reflux, not the film")
    }
}
