package dev.reflux.android.download

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Keeps the process working while copies are made, as a foreground service of the data-sync kind: for Android below 14, and for the
 * televisions and Fire OS that take the older route. The copies are made by the engine; this shows the notification and ends when
 * there is nothing left to make.
 */
class DownloadService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var watching: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val downloads = BackgroundDownloads.of(this)
        downloads.hold(this)
        val notification = downloads.build()
        if (Build.VERSION.SDK_INT >= 29) startForeground(BackgroundDownloads.NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        else startForeground(BackgroundDownloads.NOTIFICATION_ID, notification)
        downloads.systemResumed()
        if (watching == null) {
            watching = scope.launch {
                downloads.offline.changes.collect {
                    if (downloads.keepAlive()) {
                        getSystemService(android.app.NotificationManager::class.java).notify(BackgroundDownloads.NOTIFICATION_ID, downloads.build())
                    } else {
                        // What the viewer paused stays on the notification, with Resume; nothing is left of it when nothing waits.
                        val notice = downloads.notice()
                        if (!notice.isOver) {
                            stopForeground(STOP_FOREGROUND_DETACH)
                            getSystemService(android.app.NotificationManager::class.java).notify(BackgroundDownloads.NOTIFICATION_ID, downloads.build(notice))
                        } else stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                }
            }
        }
        return START_NOT_STICKY
    }

    /** Android 15 ends a data-sync service after its daily time: what is being made is paused with that said, and continues when the service is started again. */
    override fun onTimeout(startId: Int, fgsType: Int) {
        BackgroundDownloads.of(this).systemStopped(this, "the service's time for today ran out")
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        BackgroundDownloads.of(this).release(this)
        scope.cancel()
        super.onDestroy()
    }
}
