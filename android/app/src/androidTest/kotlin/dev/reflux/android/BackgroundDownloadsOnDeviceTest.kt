package dev.reflux.android

import android.content.ComponentName
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.download.AndroidConditions
import dev.reflux.android.download.DownloadActionReceiver
import dev.reflux.android.download.DownloadJobService
import dev.reflux.android.download.DownloadService
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

/**
 * What the installed package declares for background downloads, and what the device reports for the rules (DOWN-01, DOWN-10). Written to run
 * on a device; the long copy with the screen off (AC-DOWN-01-1) is a procedure in VERIFICATION.md, not this test.
 */
@RunWith(AndroidJUnit4::class)
class BackgroundDownloadsOnDeviceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun theServiceIsADataSyncServiceAndNothingHereIsExported() {
        val service = context.packageManager.getServiceInfo(ComponentName(context, DownloadService::class.java), 0)
        assertEquals(ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC, service.foregroundServiceType and ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        assertFalse(service.exported)
        assertFalse(context.packageManager.getServiceInfo(ComponentName(context, DownloadJobService::class.java), 0).exported)
        assertFalse(context.packageManager.getReceiverInfo(ComponentName(context, DownloadActionReceiver::class.java), 0).exported)
    }

    @Test
    fun theTransferJobIsBoundOnlyByTheSystemWhereItExists() {
        if (Build.VERSION.SDK_INT < 34) return
        val job = context.packageManager.getServiceInfo(ComponentName(context, DownloadJobService::class.java), PackageManager.GET_META_DATA)
        assertEquals("android.permission.BIND_JOB_SERVICE", job.permission)
    }

    @Test
    fun theDeviceSaysWhetherTheNetworkIsMeteredAndTheBatteryLowWithoutFailing() {
        val conditions = AndroidConditions(context).current()
        assertNotNull(conditions)
        // A device on a charger is never held back for its battery.
        if (conditions.charging) assertFalse(conditions.batteryLow)
    }
}
