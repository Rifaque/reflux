package dev.reflux.android.download

import dev.reflux.core.offline.Download
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.offline.WaitReason

/** What becomes of the copy under way when the system ends the background work. */
enum class AfterStop {
    /** Reflux is in view and needs nobody's leave to use the network: the copy goes on. */
    GOES_ON,

    /** Out of sight it cannot: the copy waits with the system as the reason, and continues when the work runs again or Reflux is opened. */
    WAITS_FOR_THE_SYSTEM,

    /** The viewer ended it in the system's task manager: a pause of theirs, which only they undo. */
    PAUSED;

    companion object {
        fun of(inFront: Boolean, byViewer: Boolean): AfterStop = when {
            byViewer -> PAUSED
            inFront -> GOES_ON
            else -> WAITS_FOR_THE_SYSTEM
        }
    }
}

/** What the notification of the background work says. Plain values, so that what it says is tested without a device. */
data class DownloadNotice(
    /** Named only when the profile has no PIN: a title is what someone looking at the screen should not learn. */
    val title: String,
    val text: String,
    /** 0 to 100 while the size is known, or null. */
    val percent: Int?,
    /** What the Pause action does: false when everything is already paused and the action is Resume. */
    val canPause: Boolean,
    val canCancel: Boolean,
) {
    /** Nothing is being made, waits or is paused: the notification has nothing left to say. That a copy finished is told apart ([DownloadNews]). */
    val isOver: Boolean get() = !canPause && !canCancel

    /** A bar only while something is made: beside "Paused" or "Waiting" it would move as if it were. */
    val hasBar: Boolean get() = canPause
}

object DownloadNotices {
    const val GENERIC_TITLE = "Downloading"

    /** While nothing is being made: "Downloading" over "Paused" would say two things. */
    const val STILL_TITLE = "Downloads"

    /**
     * The notice for [downloads] (the copies the profile sees). [titleOf] names a copy; it is not asked when [hidesTitles], which a
     * profile with a PIN sets.
     */
    fun of(downloads: List<Download>, hidesTitles: Boolean, titleOf: (Download) -> String?): DownloadNotice {
        val now = downloads.filter { it.state == DownloadState.PREPARING || it.state == DownloadState.DOWNLOADING }
        val queued = downloads.filter { it.state == DownloadState.QUEUED }
        val paused = downloads.filter { it.state == DownloadState.PAUSED }
        val retrying = downloads.filter { it.state == DownloadState.FAILED && it.retryAtEpochMs != null }
        val current = now.firstOrNull()
        val named = current ?: (paused + queued).singleOrNull()
        val title = named?.takeUnless { hidesTitles }?.let(titleOf) ?: if (now.isNotEmpty() || queued.any { it.waiting == null }) GENERIC_TITLE else STILL_TITLE
        val more = now.size - 1 + queued.count { it.waiting == null }
        val waiting = queued.firstOrNull { it.waiting != null }?.waiting
        val text = when {
            current != null -> buildString {
                append(if (more > 0) "1 of ${more + 1}" else "In progress")
                current.progress?.let { append(", ${(it * 100).toInt()}%") }
            }
            queued.any { it.waiting == null } -> "Starting"
            retrying.isNotEmpty() -> "Waiting to try again"
            waiting != null -> waitingText(waiting)
            // Paused by the system is not paused by the viewer: it continues without them (B-310).
            paused.isNotEmpty() -> paused.map { it.waiting }.distinct().singleOrNull()?.takeIf { it == WaitReason.SYSTEM_STOPPED }?.let(::waitingText) ?: "Paused"
            else -> "Finished"
        }
        return DownloadNotice(
            title = title,
            text = text,
            percent = current?.progress?.let { (it * 100).toInt() },
            canPause = now.isNotEmpty() || queued.any { it.waiting == null },
            canCancel = now.isNotEmpty() || queued.isNotEmpty() || paused.isNotEmpty(),
        )
    }

    fun waitingText(reason: WaitReason): String = when (reason) {
        WaitReason.METERED_NETWORK -> "Waiting for a network that isn't metered"
        WaitReason.BATTERY_LOW -> "Waiting for the battery to charge"
        WaitReason.OVER_LIMIT -> "Waiting: automatic downloads reached their limit"
        WaitReason.NOT_ENOUGH_SPACE -> "Waiting for room on this device"
        WaitReason.SYSTEM_STOPPED -> "Stopped by the system, continues where it was"
    }
}
