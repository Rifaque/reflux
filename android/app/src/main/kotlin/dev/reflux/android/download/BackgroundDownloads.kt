package dev.reflux.android.download

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import androidx.annotation.RequiresApi
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.Library
import dev.reflux.library.Offline
import dev.reflux.library.activeProfile
import dev.reflux.library.inQueueOrder
import dev.reflux.library.profile
import dev.reflux.library.visibleDownloads
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference

/**
 * Keeps downloads going when Reflux is out of sight (DOWN-01). The copies themselves are made by [Offline], in this process; what
 * this does is to ask the system to keep the process working while there is something to make, in the way the Android version offers:
 *
 *  - Android 14 and later: the user-initiated data transfer job ([DownloadJobService]), which the system shows in its task manager and
 *    may stop, and then tells why.
 *  - Below, and where the job cannot be scheduled (Android TV and Fire OS take the older route; so does a call made while not in front):
 *    a foreground service of the data-sync kind ([DownloadService]).
 *
 * Either one shows the same notification, with Pause and Cancel. Nothing is held while nothing can be made: a copy that waits for an
 * unmetered network or for the battery lets the work end.
 */
class BackgroundDownloads(
    private val application: Context,
    val offline: Offline,
    private val library: Library,
    private val scope: CoroutineScope,
    private val visible: () -> VisibleActivities,
    private val report: (String, Throwable?) -> Unit,
) {
    private val conditions = AndroidConditions(application)

    /**
     * Who keeps the process working: the job or the service that runs, [ASKED] while one was asked for, or null. Only the one that holds it
     * lets go of it, so one that ends late does not undo what took over from it.
     */
    private val held = AtomicReference<Any?>(null)
    private var started = false

    /** The conditions the rules read: a metered network, a low battery. */
    fun conditions() = conditions.current()

    /** Begins to watch the device and the queue, once. */
    @Synchronized
    fun start() {
        if (started) return
        started = true
        conditions.watch(
            onNetworkBack = { offline.retryWaiting(networkReturned = true) },
            onChange = { offline.conditionsChanged() },
        )
        scope.launch(Dispatchers.Default) {
            offline.changes.collect {
                if (keepAlive()) {
                    if (held.get() == null) request()
                } else {
                    // What went on in view is finished: the next copy asks for the work anew.
                    held.compareAndSet(ENDED_IN_VIEW, null)
                    scheduleRetry()
                }
            }
        }
        visible().onFront = { scope.launch(Dispatchers.IO) { cameToFront() } }
        visible().onLeaving = ::leaving
        if (visible().inFront) scope.launch(Dispatchers.IO) { cameToFront() }
    }

    /**
     * Whether the system should keep the process working: something can be made now. A copy that only waits for a scheduled retry does not
     * hold the foreground work (Android 15 limits what a data-sync service may run per day); [scheduleRetry] wakes it.
     */
    fun keepAlive(): Boolean = offline.hasWork()

    /** How long until the next scheduled retry when it is near enough for the running transfer job to wait for it, or null. */
    fun nearRetryIn(now: Long = System.currentTimeMillis()): Long? = nearRetry(offline.nextRetryAt(), now)

    /** Wakes Reflux when the next scheduled retry is due, or when a network is back, without a service running meanwhile. */
    fun scheduleRetry() {
        val due = offline.nextRetryAt() ?: return
        val scheduler = application.getSystemService(JobScheduler::class.java) ?: return
        val job = JobInfo.Builder(RETRY_JOB_ID, ComponentName(application, DownloadRetryJobService::class.java))
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setMinimumLatency((due - System.currentTimeMillis()).coerceAtLeast(0L))
            .build()
        runCatching { scheduler.schedule(job) }.onFailure { report("The retry of a download could not be scheduled", it) }
    }

    /** What the wake does: what waited for its time or the network is tried again, which starts the foreground work if a copy transfers. */
    fun retryDue() = offline.retryWaiting(networkReturned = false)

    /** The service or the job [holder] runs. */
    fun hold(holder: Any) = held.set(holder)

    /** [holder] ended. */
    fun release(holder: Any) { held.compareAndSet(holder, null) }

    /** Whether something already keeps the process working, or was asked to. */
    val isHeld: Boolean get() = held.get() != null

    /** Reflux is in view again: what the system paused, and a try that came due meanwhile, need nothing more to go on (B-310). */
    private fun cameToFront() {
        offline.resumeSystemStopped()
        retryDue()
    }

    /**
     * Reflux may be about to leave the screen with a copy under way that nothing keeps going, because the system ended the job while Reflux
     * was in view, or only the job of a retry runs. Asked for now, while it is still allowed.
     */
    private fun leaving() {
        val holder = held.get()
        if (holder is DownloadService || holder === ASKED || (Build.VERSION.SDK_INT >= 34 && holder is DownloadJobService)) return
        scope.launch(Dispatchers.Default) { if (keepAlive() && held.compareAndSet(holder, null)) request() }
    }

    /** Where the notice is drawn. */
    fun notice(): DownloadNotice {
        val hidesTitles = runCatching { library.profile(library.activeProfile())?.hasPin == true }.getOrDefault(true)
        return DownloadNotices.of(library.inQueueOrder(library.visibleDownloads()), hidesTitles) { library.item(it.itemId)?.title }
    }

    private fun request() {
        if (!held.compareAndSet(null, ASKED)) return
        try {
            if (Build.VERSION.SDK_INT >= 34 && scheduleJob()) return
            application.startForegroundService(Intent(application, DownloadService::class.java))
        } catch (e: Exception) {
            // Not allowed to start now (Reflux is not in front): the copies go on while the process lives, and ask again at the next change.
            held.compareAndSet(ASKED, null)
            report("Background downloads could not be started", e)
        }
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE) // a user-initiated job: called only from Android 14 on
    private fun scheduleJob(): Boolean {
        val scheduler = application.getSystemService(JobScheduler::class.java) ?: return false
        val bytes = library.visibleDownloads().filter { it.state != DownloadState.COMPLETED }.sumOf { it.remainingBytes }
        return try {
            scheduler.schedule(transferJob(application, bytes)) == JobScheduler.RESULT_SUCCESS
        } catch (e: SecurityException) {
            false // not allowed to start a user-initiated job from here
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    /** Pause on the notification: stops what is being made, to be continued from the same place. */
    fun pause() = scope.launch(Dispatchers.IO) { offline.pauseAll() }

    fun resume() = scope.launch(Dispatchers.IO) { offline.resumeAll(); offline.resumeSystemStopped(); offline.retryWaiting(networkReturned = true) }

    /** Cancel on the notification: gives up only the copy it names (the one being made), which leaves nothing behind; the others go on. */
    fun cancel() = scope.launch(Dispatchers.IO) {
        val copy = library.inQueueOrder(library.visibleDownloads()).firstOrNull { it.state == DownloadState.PREPARING || it.state == DownloadState.DOWNLOADING }
            ?: library.inQueueOrder(library.visibleDownloads()).firstOrNull { it.state == DownloadState.QUEUED || it.state == DownloadState.PAUSED }
        if (copy != null) offline.cancel(copy.id)
    }

    /**
     * The system ended the work of [holder], for [reason]. In view the copy goes on; out of sight it is kept paused with that said, from the
     * bytes it has ([AfterStop]). [keepsNotice]: a notification that stays says then that the copy is paused, and no longer how far it is coming.
     * The reason is kept for a support report: without it nobody can tell afterwards why a download stopped.
     */
    fun systemStopped(holder: Any, reason: String, byViewer: Boolean = false, keepsNotice: Boolean = false) {
        val after = AfterStop.of(visible().inFront, byViewer)
        report("The system ended the background downloads ($reason): $after", null)
        if (after == AfterStop.GOES_ON) {
            // Not asked for again at once: the system would only end it again. It runs the job again by itself, and [leaving] asks for it.
            held.compareAndSet(holder, ENDED_IN_VIEW)
            return
        }
        scope.launch(Dispatchers.IO) {
            if (after == AfterStop.PAUSED) offline.pauseAll()
            offline.systemStopped()
            // Only now: with the copy still under way, the next change would ask for the work the system has just ended.
            release(holder)
            val notice = notice()
            if (keepsNotice && !notice.isOver) application.getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, build(notice))
        }
    }

    /** The system lets the work run again: what it paused continues. */
    fun systemResumed() = scope.launch(Dispatchers.IO) { offline.resumeSystemStopped() }

    fun build(notice: DownloadNotice = notice()): Notification {
        val manager = application.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "Downloads", NotificationManager.IMPORTANCE_LOW).apply { setShowBadge(false) })
        val open = PendingIntent.getActivity(
            application, 0, application.packageManager.getLaunchIntentForPackage(application.packageName),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val builder = Notification.Builder(application, CHANNEL)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(notice.title)
            .setContentText(notice.text)
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            .setOngoing(notice.canPause)
            .setCategory(Notification.CATEGORY_PROGRESS)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
        if (notice.hasBar) builder.setProgress(100, notice.percent ?: 0, notice.percent == null)
        if (notice.canPause) builder.addAction(action("Pause", DownloadActionReceiver.PAUSE))
        else builder.addAction(action("Resume", DownloadActionReceiver.RESUME))
        if (notice.canCancel) builder.addAction(action("Cancel this download", DownloadActionReceiver.CANCEL))
        return builder.build()
    }

    private fun action(name: String, what: String): Notification.Action {
        val intent = Intent(what).setPackage(application.packageName).setClass(application, DownloadActionReceiver::class.java)
        val pending = PendingIntent.getBroadcast(application, what.hashCode(), intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Action.Builder(null, name, pending).build()
    }

    companion object {
        const val CHANNEL = "downloads"
        const val NOTIFICATION_ID = 4101
        const val JOB_ID = 4101
        const val RETRY_JOB_ID = 4102

        private val ASKED = Any()
        private val ENDED_IN_VIEW = Any()

        /** Why the system stopped a job, in the words of [JobParameters]. */
        internal fun reasonOf(params: JobParameters): String {
            if (Build.VERSION.SDK_INT < 31) return "not told"
            return when (val reason = params.stopReason) {
                JobParameters.STOP_REASON_CANCELLED_BY_APP -> "cancelled by Reflux"
                JobParameters.STOP_REASON_PREEMPT -> "another job came first"
                JobParameters.STOP_REASON_TIMEOUT -> "its time ran out"
                JobParameters.STOP_REASON_DEVICE_STATE -> "the device's state"
                JobParameters.STOP_REASON_CONSTRAINT_CONNECTIVITY -> "the network"
                JobParameters.STOP_REASON_QUOTA -> "quota"
                JobParameters.STOP_REASON_BACKGROUND_RESTRICTION -> "restricted in the background"
                JobParameters.STOP_REASON_APP_STANDBY -> "application standby"
                JobParameters.STOP_REASON_USER -> "the viewer"
                JobParameters.STOP_REASON_SYSTEM_PROCESSING -> "the system was busy"
                else -> "reason $reason"
            }
        }

        /** The first three waits of [dev.reflux.core.offline.RetryPlan] (30 seconds, 2 and 10 minutes) are spent in the job; the longer ones are not. */
        private const val NEAR_RETRY_MS = 11 * 60_000L

        /** A little after [due], so that the retry is due when it is asked for. */
        internal fun nearRetry(due: Long?, now: Long): Long? = due?.let { (it - now).coerceAtLeast(0L) + 100L }?.takeIf { it <= NEAR_RETRY_MS }

        /**
         * The transfer job for [bytes] still to come. Its network may be a VPN: a request leaves VPNs out unless told otherwise, and with one
         * on (a server at home reached over it) the job would never run, and Android stops the network of an application that is out of sight
         * without one (B-287).
         */
        @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
        internal fun transferJob(context: Context, bytes: Long): JobInfo =
            JobInfo.Builder(JOB_ID, ComponentName(context, DownloadJobService::class.java))
                .setUserInitiated(true)
                .setRequiredNetwork(
                    NetworkRequest.Builder()
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        .removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                        .build(),
                )
                .setEstimatedNetworkBytes(if (bytes > 0) bytes else JobInfo.NETWORK_BYTES_UNKNOWN.toLong(), 0L)
                .build()

        fun newsOf(context: Context): DownloadNews =
            (context.applicationContext as dev.reflux.android.RefluxApplication).environment.downloadNews

        fun of(context: Context): BackgroundDownloads =
            (context.applicationContext as dev.reflux.android.RefluxApplication).environment.backgroundDownloads
    }
}
