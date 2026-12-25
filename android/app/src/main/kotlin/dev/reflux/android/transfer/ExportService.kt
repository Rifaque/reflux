package dev.reflux.android.transfer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import dev.reflux.android.MainActivity
import dev.reflux.android.RefluxApplication
import dev.reflux.library.transfer.Exporter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch

/**
 * Keeps an export going while Reflux is out of sight (DOWN-10): a foreground service of the data-sync kind, begun while the viewer is
 * looking and ended with the export. The copying is [Exporter]'s; this shows how far it is and offers to stop it. Titles are not in
 * the notification, which anyone can see.
 */
class ExportService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var watching: Job? = null
    private val exporter: Exporter get() = (application as RefluxApplication).environment.exporter

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= 29) startForeground(NOTIFICATION_ID, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC) else startForeground(NOTIFICATION_ID, notification())
        if (intent?.action == STOP) exporter.cancel()
        if (watching == null) watching = scope.launch {
            exporter.state.takeWhile { it?.running == true }.conflate().collect {
                getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification())
                delay(1_000)
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
        return START_NOT_STICKY
    }

    /** Android 15 ends a data-sync service after its daily time: the export stops cleanly, and what is missing can be copied again. */
    override fun onTimeout(startId: Int, fgsType: Int) {
        exporter.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun notification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "Exports", NotificationManager.IMPORTANCE_LOW))
        val batch = exporter.state.value
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this, 1, Intent(this, ExportService::class.java).setAction(STOP), PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setContentTitle("Exporting downloads")
            .setContentText(batch?.let { "${it.done} of ${it.lines.size} copied" })
            .setProgress(100, ((batch?.fraction ?: 0f) * 100).toInt(), batch?.fraction == null)
            .setOngoing(true).setOnlyAlertOnce(true).setContentIntent(open)
            .addAction(Notification.Action.Builder(null, "Cancel", stop).build())
            .build()
    }

    companion object {
        private const val CHANNEL = "exports"
        private const val NOTIFICATION_ID = 4_210
        private const val STOP = "dev.reflux.android.STOP_EXPORT"

        /** Starts the service whenever an export begins, which is while Reflux is in front. Called once, for the life of the process. */
        fun follow(context: Context, exporter: Exporter, scope: CoroutineScope, report: (String, Throwable?) -> Unit) = scope.launch {
            exporter.state.map { it?.running == true }.distinctUntilChanged().collect { running ->
                // Not allowed when the viewer left in between: the copying goes on as long as the process does.
                if (running) runCatching { context.startForegroundService(Intent(context, ExportService::class.java)) }
                    .onFailure { report("An export could not be kept going out of sight", it) }
            }
        }
    }
}
