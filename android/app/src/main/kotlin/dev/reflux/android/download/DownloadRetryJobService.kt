package dev.reflux.android.download

import android.app.job.JobParameters
import android.app.job.JobService

/** Runs when a download's scheduled retry is due and a network is there: it tries again what waited, then ends. */
class DownloadRetryJobService : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        BackgroundDownloads.of(this).retryDue()
        return false
    }

    override fun onStopJob(params: JobParameters): Boolean = true
}
