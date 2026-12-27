package dev.reflux.android.download

import android.app.job.JobParameters
import android.app.job.JobService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Runs when a download's scheduled retry is due and a network is there, and tries again what waited. Out of sight Android lets Reflux
 * start neither the transfer job nor the foreground service, so this job stays and the copy is made in its own time (B-310). Android gives
 * it minutes, not hours; what is left then waits and goes on when Android runs it again, or when Reflux is opened.
 */
class DownloadRetryJobService : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var watching: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        val downloads = BackgroundDownloads.of(this)
        // The transfer job or the service runs, or was asked for: the copy is made in it.
        if (downloads.isHeld) {
            downloads.retryDue()
            return false
        }
        downloads.hold(this)
        watching = scope.launch {
            downloads.retryDue()
            downloads.offline.resumeSystemStopped()
            downloads.offline.changes.first { !downloads.keepAlive() }
            downloads.release(this@DownloadRetryJobService)
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        watching?.cancel()
        BackgroundDownloads.of(this).systemStopped(this, BackgroundDownloads.reasonOf(params))
        return true
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
