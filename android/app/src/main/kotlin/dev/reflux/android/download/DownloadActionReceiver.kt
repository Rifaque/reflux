package dev.reflux.android.download

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** The notification's actions. Not exported: only the notification's own buttons reach it. */
class DownloadActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val downloads = BackgroundDownloads.of(context)
        when (intent.action) {
            PAUSE -> downloads.pause()
            RESUME -> downloads.resume()
            CANCEL -> downloads.cancel()
        }
    }

    companion object {
        const val PAUSE = "dev.reflux.android.download.PAUSE"
        const val RESUME = "dev.reflux.android.download.RESUME"
        const val CANCEL = "dev.reflux.android.download.CANCEL"
    }
}
