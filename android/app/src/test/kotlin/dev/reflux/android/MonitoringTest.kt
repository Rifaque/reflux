package dev.reflux.android

import dev.reflux.android.monitor.AndroidMonitoring
import dev.reflux.android.monitor.AndroidNewsNotifications
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** BG-02 and NOTIF-01 on Android: what is decided without a device. The schedule and the channel are device checks (VERIFICATION). */
class MonitoringTest {
    @Test
    fun theNotificationPermissionOnlyExistsFromAndroid13() {
        assertTrue(AndroidNewsNotifications.permitted(sdk = 31, granted = false), "below Android 13 nothing is asked")
        assertFalse(AndroidNewsNotifications.permitted(sdk = 34, granted = false))
        assertTrue(AndroidNewsNotifications.permitted(sdk = 34, granted = true))
    }

    @Test
    fun theChecksAreHourlyAndTheWorkIsNamed() {
        assertEquals(60L, AndroidMonitoring.INTERVAL_MINUTES, "D-30: hourly, above the system's 15 minute floor")
        assertEquals("reflux-monitor", AndroidMonitoring.WORK)
    }
}
