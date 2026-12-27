package dev.reflux.android.download

import android.app.Activity
import android.app.Application
import android.os.Bundle
import dev.reflux.android.launcher.WatchNextLink
import dev.reflux.core.model.MediaId
import dev.reflux.core.offline.Download
import dev.reflux.core.offline.DownloadFailure
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.Library
import dev.reflux.library.MonitorRunner
import dev.reflux.library.NewsEvent
import dev.reflux.library.NewsKind
import dev.reflux.library.RunConditions
import dev.reflux.library.activeProfile
import dev.reflux.library.download
import dev.reflux.library.downloads
import dev.reflux.library.recordDownloadNews
import dev.reflux.library.visibleDownloads
import dev.reflux.library.Offline
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicInteger

/** What a download's end tells outside Reflux (NOTIF-03): decided here from plain values, so that it is tested without a device. */
object DownloadNewsRules {
    /** What to record for one download: that it finished, or that it stopped for [failure]. */
    data class Told(val downloadId: String, val completed: Boolean, val failure: DownloadFailure?)

    private val BEFORE_FINISHING = setOf(DownloadState.QUEUED, DownloadState.PREPARING, DownloadState.DOWNLOADING, DownloadState.PAUSED, DownloadState.FAILED)

    /**
     * Whether the change of [after] from [before] (null: first seen after Reflux started) is to be told. Only the step into the end, so a
     * restart, a profile switch or a second look never tells again; and only when Reflux is out of sight, because in front the Downloads
     * page and its notices are enough. A copy Reflux asked for by itself is not news. A copy that waits for an automatic try is not over.
     */
    fun told(before: DownloadState?, after: Download, inFront: Boolean): Told? {
        if (inFront || after.automatic || before == after.state) return null
        return when {
            after.state == DownloadState.COMPLETED && (before == null || before in BEFORE_FINISHING) -> Told(after.id, completed = true, failure = null)
            after.state == DownloadState.FAILED && after.retryAtEpochMs == null && before != DownloadState.FAILED ->
                Told(after.id, completed = false, failure = after.failure ?: DownloadFailure.UNKNOWN)
            else -> null
        }
    }

    /** The reason a copy stopped, in words that finish "Heat - ", as the Downloads page says it elsewhere. */
    fun reason(failure: DownloadFailure): String = when (failure) {
        DownloadFailure.INSUFFICIENT_STORAGE -> "there isn't room on this device"
        DownloadFailure.SOURCE_UNAVAILABLE -> "its source isn't connected"
        DownloadFailure.INTERRUPTED -> "the connection was lost"
        DownloadFailure.STORAGE_UNAVAILABLE -> "the drive the copies are kept on isn't connected"
        DownloadFailure.MEDIA_GONE -> "its source no longer has the file"
        DownloadFailure.NOT_ALLOWED -> "its source didn't allow it"
        DownloadFailure.UNKNOWN -> "it didn't finish"
    }

    /** The download an event is about, read from the key it was written under ("dl:<id>:<kind>"), or null for any other event. */
    fun downloadOf(event: NewsEvent): String? {
        if (event.kind != NewsKind.DOWNLOAD_COMPLETED && event.kind != NewsKind.DOWNLOAD_FAILED) return null
        val key = event.groupKey
        if (!key.startsWith("dl:") || !key.endsWith(":" + event.kind.name)) return null
        return key.removePrefix("dl:").removeSuffix(":" + event.kind.name).takeIf { it.isNotEmpty() }
    }

    /** What a tap on the notice of a finished copy opens: the film, in the profile it was told to, by the same link as a Watch Next card. */
    fun linkOf(event: NewsEvent): String? {
        if (event.kind != NewsKind.DOWNLOAD_COMPLETED) return null
        return event.itemId?.let { WatchNextLink.of(MediaId(it), event.profile) }
    }
}

/** How many of Reflux's windows are in view, for what is told only when none is. */
class VisibleActivities : Application.ActivityLifecycleCallbacks {
    private val started = AtomicInteger()

    val inFront: Boolean get() = started.get() > 0

    /** Told when the first window comes into view. */
    @Volatile var onFront: () -> Unit = {}

    /** Told when a window may be about to leave, while Reflux may still ask the system for what only an application in view may. */
    @Volatile var onLeaving: () -> Unit = {}

    override fun onActivityStarted(activity: Activity) { if (started.incrementAndGet() == 1) onFront() }
    override fun onActivityStopped(activity: Activity) { started.updateAndGet { (it - 1).coerceAtLeast(0) } }
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = onLeaving()
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}

/**
 * Writes the end of a download into the news and tells it (NOTIF-03). Once for each download and kind: what it saw last is kept for
 * the life of the process, and the library keeps the key it wrote, so a retry or a restart does not tell it again. The telling
 * itself, with a profile's PIN, kinds, quiet hours and the system's permission, is the monitor's ([MonitorRunner.tellPending]).
 */
class DownloadNews(
    private val library: Library,
    private val offline: Offline,
    private val runner: MonitorRunner,
    private val scope: CoroutineScope,
    private val inFront: () -> Boolean,
    private val report: (String, Throwable?) -> Unit,
) {
    private var seen: Map<String, DownloadState> = emptyMap()
    private var started = false

    @Synchronized
    fun start() {
        if (started) return
        started = true
        seen = library.downloads().associate { it.id to it.state }
        scope.launch(Dispatchers.Default) { offline.changes.collect { look() } }
    }

    private suspend fun look() {
        try {
            val now = library.downloads()
            val before = seen
            seen = now.associate { it.id to it.state }
            val visible = library.visibleDownloads().mapTo(mutableSetOf()) { it.id }
            var wrote = false
            for (download in now) {
                val told = DownloadNewsRules.told(before[download.id], download, inFront()) ?: continue
                if (download.id !in visible) continue
                val title = library.item(download.itemId)?.title ?: "A download"
                library.recordDownloadNews(
                    library.activeProfile(), download.id, told.completed, title, told.failure?.let(DownloadNewsRules::reason).orEmpty(), download.itemId.value,
                )
                wrote = true
            }
            if (wrote) runner.tellPending(RunConditions(utcOffsetMs = TimeZone.getDefault().getOffset(System.currentTimeMillis()).toLong()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            report("The end of a download could not be told", e)
        }
    }

    /** Try again on a failed copy's notification. */
    fun retry(downloadId: String) = scope.launch(Dispatchers.IO) { if (library.download(downloadId) != null) offline.resume(downloadId) }
}
