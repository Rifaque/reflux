package dev.reflux.android

import dev.reflux.android.download.AfterStop
import dev.reflux.android.download.DownloadNotices
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaLocation
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.VersionId
import dev.reflux.core.offline.Download
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.offline.WaitReason
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What the notification of the background downloads says, and what it never says (DOWN-01). */
class DownloadNoticeTest {
    private fun copy(
        id: String,
        state: DownloadState,
        done: Long = 0,
        total: Long = 100,
        waiting: WaitReason? = null,
        retryAt: Long? = null,
    ) = Download(
        id = id, itemId = MediaId("item-$id"), originVersionId = VersionId("v$id"), origin = MediaLocation(SourceId("s"), id), path = "$id.mkv",
        state = state, bytesDownloaded = done, totalBytes = total, createdAtEpochMs = 0, updatedAtEpochMs = 0, waiting = waiting, retryAtEpochMs = retryAt,
    )

    private val titles = mapOf("item-a" to "Heat", "item-b" to "Alien")

    @Test
    fun theNoticeNamesTheCopyUnderWayAndHowFarItIs() {
        val notice = DownloadNotices.of(listOf(copy("a", DownloadState.DOWNLOADING, done = 40), copy("b", DownloadState.QUEUED)), hidesTitles = false) { titles[it.itemId.value] }
        assertEquals("Heat", notice.title)
        assertEquals("1 of 2, 40%", notice.text)
        assertEquals(40, notice.percent)
        assertTrue(notice.canPause)
        assertTrue(notice.canCancel)
    }

    @Test
    fun aProfileWithAPinGetsNoTitleAndTheTitleIsNotEvenLookedUp() {
        val asked = ArrayList<String>()
        val notice = DownloadNotices.of(listOf(copy("a", DownloadState.DOWNLOADING, done = 10)), hidesTitles = true) { asked += it.id; titles[it.itemId.value] }
        assertEquals(DownloadNotices.GENERIC_TITLE, notice.title)
        assertFalse("Heat" in notice.text)
        assertTrue(asked.isEmpty())
    }

    @Test
    fun whatOnlyWaitsSaysForWhatAndWhatWasPausedOffersResume() {
        val waits = DownloadNotices.of(listOf(copy("a", DownloadState.QUEUED, waiting = WaitReason.METERED_NETWORK)), false) { null }
        assertEquals("Waiting for a network that isn't metered", waits.text)
        assertFalse(waits.canPause)

        val paused = DownloadNotices.of(listOf(copy("a", DownloadState.PAUSED, done = 5)), false) { null }
        assertEquals("Paused", paused.text)
        assertFalse(paused.canPause, "the action is Resume")
        assertTrue(paused.canCancel)

        val retry = DownloadNotices.of(listOf(copy("a", DownloadState.FAILED, retryAt = 1_000)), false) { null }
        assertEquals("Waiting to try again", retry.text)
    }

    @Test
    fun theNoticeIsOverWhenNothingIsLeftAndHasABarOnlyWhileSomethingIsMade() {
        fun of(vararg copies: Download) = DownloadNotices.of(copies.toList(), false) { null }
        assertTrue(of(copy("a", DownloadState.COMPLETED, done = 100)).isOver)
        assertTrue(of().isOver)
        val paused = of(copy("a", DownloadState.PAUSED, done = 5), copy("b", DownloadState.COMPLETED, done = 100))
        assertFalse(paused.isOver)
        assertFalse(paused.hasBar)
        assertFalse(of(copy("a", DownloadState.QUEUED, waiting = WaitReason.BATTERY_LOW)).run { isOver || hasBar })
        assertTrue(of(copy("a", DownloadState.DOWNLOADING, done = 5)).run { !isOver && hasBar })
        assertTrue(of(copy("a", DownloadState.QUEUED)).hasBar, "about to begin")
    }

    @Test
    fun whatIsPausedIsNamedAndNeverSaidToBeDownloading() {
        val one = listOf(copy("a", DownloadState.PAUSED, done = 5))
        assertEquals("Heat", DownloadNotices.of(one, false) { titles[it.itemId.value] }.title)
        assertEquals("Downloads", DownloadNotices.of(one, hidesTitles = true) { error("not asked with a PIN") }.title)
        assertEquals("Downloads", DownloadNotices.of(one + copy("b", DownloadState.PAUSED), false) { titles[it.itemId.value] }.title)
    }

    @Test
    fun whenTheSystemStoppedTheWorkTheReasonIsTheText() {
        val notice = DownloadNotices.of(listOf(copy("a", DownloadState.PAUSED, waiting = WaitReason.SYSTEM_STOPPED)), false) { null }
        assertEquals("Stopped by the system, continues where it was", notice.text)
        assertEquals("Stopped by the system, continues where it was", DownloadNotices.waitingText(WaitReason.SYSTEM_STOPPED))
        assertNull(notice.percent)
        assertEquals("Paused", DownloadNotices.of(listOf(copy("a", DownloadState.PAUSED)), false) { null }.text, "what the viewer paused is only paused")
    }
}

/** What becomes of the copy under way when the system ends the background work (B-310). */
class AfterStopTest {
    @Test
    fun inFrontTheCopyGoesOnAndOutOfSightItWaitsForTheSystem() {
        assertEquals(AfterStop.GOES_ON, AfterStop.of(inFront = true, byViewer = false))
        assertEquals(AfterStop.WAITS_FOR_THE_SYSTEM, AfterStop.of(inFront = false, byViewer = false))
    }

    @Test
    fun whatTheViewerEndedInTheSystemIsPausedLikeAnyPauseOfTheirs() {
        assertEquals(AfterStop.PAUSED, AfterStop.of(inFront = false, byViewer = true))
        assertEquals(AfterStop.PAUSED, AfterStop.of(inFront = true, byViewer = true))
    }
}

class NotificationAskTest {
    @Test
    fun theViewerIsAskedOnceAndOnlyWhereTheSystemAsks() {
        assertTrue(dev.reflux.android.download.NotificationAsk.shouldAsk(sdk = 34, granted = false, askedBefore = false))
        assertFalse(dev.reflux.android.download.NotificationAsk.shouldAsk(sdk = 34, granted = false, askedBefore = true), "once")
        assertFalse(dev.reflux.android.download.NotificationAsk.shouldAsk(sdk = 34, granted = true, askedBefore = false))
        assertFalse(dev.reflux.android.download.NotificationAsk.shouldAsk(sdk = 31, granted = false, askedBefore = false), "no permission below Android 13")
    }
}
