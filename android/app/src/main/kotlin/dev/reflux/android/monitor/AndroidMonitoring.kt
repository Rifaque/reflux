package dev.reflux.android.monitor

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dev.reflux.ui.state.MonitoringPlatform
import java.util.concurrent.TimeUnit

/**
 * Background checks on Android (BG-02, D-30): the system's periodic work, hourly, on a network that is not metered unless the
 * viewer allowed it. Made when a profile turns notifications on and removed when the last one turns them off (AC-NOTIF-06-1). It asks
 * for no exact alarm, runs no service and never asks to be left out of battery limits; what Android may delay is said in [promise].
 */
internal class AndroidMonitoring(
    private val context: Context,
    private val television: Boolean,
    private val askForPermission: () -> Unit,
    private val openSettings: () -> Boolean,
) : MonitoringPlatform {
    private val news = AndroidNewsNotifications(context, televisionWithoutNotifications = MonitorWorker.withoutNotifications(context))

    override val promise: String = if (television) {
        "Checked about every hour while the television allows it. A television may show no notification at all; What's new in Reflux has everything."
    } else {
        "Checked about every hour while Android allows it: it may wait longer when the battery is low, the device is idle, or the maker limits background work."
    }

    override fun notificationsAllowed(): Boolean = news.allowed()
    override fun askForPermission() = askForPermission.invoke()
    override fun openSystemSettings(): Boolean = openSettings()

    override fun syncSchedule(wanted: Boolean, unmeteredOnly: Boolean) = schedule(context, wanted, unmeteredOnly)

    companion object {
        const val WORK = "reflux-monitor"
        const val INTERVAL_MINUTES = 60L

        fun schedule(context: Context, wanted: Boolean, unmeteredOnly: Boolean) {
            val work = WorkManager.getInstance(context)
            if (!wanted) {
                work.cancelUniqueWork(WORK)
                return
            }
            val request = PeriodicWorkRequestBuilder<MonitorWorker>(INTERVAL_MINUTES, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(if (unmeteredOnly) NetworkType.UNMETERED else NetworkType.CONNECTED).build())
                .build()
            work.enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.UPDATE, request)
        }
    }
}
