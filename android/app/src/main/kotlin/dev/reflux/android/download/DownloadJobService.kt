package dev.reflux.android.download

import android.app.job.JobParameters
import android.app.job.JobService
import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * The user-initiated data transfer job of Android 14 and later (DOWN-01): started because the viewer asked for a download, shown by the
 * system, with the notification of [BackgroundDownloads]. The engine makes the copies; when the system stops the job, what was being made
 * goes on while Reflux is in view, and is otherwise paused with that reason and continues where it was when the job runs again (B-310).
 * A connection that breaks (another network took over, a VPN was switched) does not end the job at once: only while it runs may Reflux
 * use the network out of sight, so it stays for the next tries.
 */
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class DownloadJobService : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var watching: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        val downloads = BackgroundDownloads.of(this)
        downloads.hold(this)
        setNotification(params, BackgroundDownloads.NOTIFICATION_ID, downloads.build(), JobService.JOB_END_NOTIFICATION_POLICY_DETACH)
        watching = scope.launch {
            downloads.offline.changes.collectLatest {
                // The job runs, so what the system paused goes on. Before anything else: it is no work until then, and a job without work ends.
                if (!downloads.keepAlive()) downloads.offline.resumeSystemStopped()
                val retryIn = if (downloads.keepAlive()) null else downloads.nearRetryIn()
                if (retryIn != null) {
                    setNotification(params, BackgroundDownloads.NOTIFICATION_ID, downloads.build(), JobService.JOB_END_NOTIFICATION_POLICY_DETACH)
                    delay(retryIn)
                    downloads.retryDue()
                }
                if (downloads.keepAlive()) {
                    setNotification(params, BackgroundDownloads.NOTIFICATION_ID, downloads.build(), JobService.JOB_END_NOTIFICATION_POLICY_DETACH)
                } else {
                    downloads.release(this@DownloadJobService)
                    // What the viewer paused stays on the notification, with Resume; nothing is left of it when nothing waits.
                    val notice = downloads.notice()
                    val after = if (notice.isOver) JobService.JOB_END_NOTIFICATION_POLICY_REMOVE else JobService.JOB_END_NOTIFICATION_POLICY_DETACH
                    setNotification(params, BackgroundDownloads.NOTIFICATION_ID, downloads.build(notice), after)
                    jobFinished(params, false)
                }
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        val downloads = BackgroundDownloads.of(this)
        watching?.cancel()
        val byViewer = params.stopReason == JobParameters.STOP_REASON_USER
        downloads.systemStopped(this, BackgroundDownloads.reasonOf(params), byViewer, keepsNotice = true)
        // When the viewer ended it in the system's task manager it is not run again by itself.
        return !byViewer
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
