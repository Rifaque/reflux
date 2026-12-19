package dev.reflux.android.monitor

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.UserManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.reflux.android.RefluxApplication
import dev.reflux.library.FilePassLock
import dev.reflux.library.MonitorRunner
import dev.reflux.library.RunConditions
import java.util.TimeZone

/**
 * One background check (BG-02): the library's own [MonitorRunner], with Android's notifications and its lock beside the library. It
 * starts, checks and ends; nothing stays running. A locked device is left alone (its storage is not readable and no source can be
 * made), and so is a check that ends before it began: the system runs the next one at its own time, and what was missed is found
 * then (AC-BG-02-2). Never a foreground service, never an exact alarm.
 */
class MonitorWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val users = applicationContext.getSystemService(UserManager::class.java)
        if (users != null && !users.isUserUnlocked) return Result.success()
        val application = applicationContext as RefluxApplication
        val environment = try {
            application.environment
        } catch (e: Exception) {
            // A library this build cannot open (a newer one, a copy that could not be made) is left as it is.
            return Result.success()
        }
        val runner = MonitorRunner(
            library = environment.library,
            registry = environment.registry,
            sink = AndroidNewsNotifications(applicationContext, televisionWithoutNotifications = withoutNotifications(applicationContext)),
            lock = FilePassLock(applicationContext.filesDir),
            locked = { id -> environment.sourceLocked(id) },
            report = { problem, cause -> environment.report(problem, cause) },
        )
        val now = System.currentTimeMillis()
        val result = runner.runOnce(RunConditions(metered = metered(), utcOffsetMs = TimeZone.getDefault().getOffset(now).toLong()))
        // The launcher's Watch Next row follows what arrived (BG-05, Android TV).
        if (result.events > 0 && application.watchNext.supported) application.watchNext.publish()
        return Result.success()
    }

    private fun metered(): Boolean {
        val manager = applicationContext.getSystemService(ConnectivityManager::class.java) ?: return false
        val capabilities = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
        return !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }

    companion object {
        /** Fire TV shows no notification from an application it does not know (BG-05: nothing is promised there; What's new has the news). */
        fun withoutNotifications(context: Context): Boolean = context.packageManager.hasSystemFeature("amazon.hardware.fire_tv")
    }
}
