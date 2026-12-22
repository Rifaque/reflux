package dev.reflux.android

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.ui.state.AppState
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * A television's way to a folder is Reflux's own, over the device's storage, which needs the system's storage permission.
 * Denied, Reflux says what it needs and changes nothing; allowed, its folder view opens. Television only: a phone or a
 * tablet hands folders over through the system's picker and asks for nothing.
 */
@RunWith(AndroidJUnit4::class)
class StoragePermissionOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val television get() = context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    private val permission get() = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_VIDEO else Manifest.permission.READ_EXTERNAL_STORAGE
    private var activity: Activity? = null

    @After
    fun tearDown() {
        runCatching { instrumentation.runOnMainSync { activity?.finish() } }
    }

    private fun until(what: String, timeoutMs: Long = 15_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what (in front: ${foreground()})")
            Thread.sleep(100)
        }
    }

    private fun foreground(): String? = instrumentation.uiAutomation.rootInActiveWindow?.packageName?.toString()

    private fun nodes(): List<AccessibilityNodeInfo> {
        val out = ArrayList<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo?) {
            if (node == null) return
            out += node
            for (i in 0 until node.childCount) walk(node.getChild(i))
        }
        walk(instrumentation.uiAutomation.rootInActiveWindow)
        return out
    }

    @Test
    fun deniedRefluxSaysWhatItNeedsAndAllowedItsFoldersOpen() {
        assumeTrue(television)
        val ours = context.packageName
        // Taking a granted permission away ends the app, and this test with it: an installation that was allowed before is first
        // told otherwise from outside (adb shell pm revoke).
        assumeTrue("the permission is granted already", context.checkSelfPermission(permission) == PackageManager.PERMISSION_DENIED)
        // As on a first use: not yet allowed, and asking is still possible.
        runCatching { instrumentation.uiAutomation.revokeRuntimePermission(ours, permission) }
        runCatching { instrumentation.uiAutomation.executeShellCommand("pm clear-permission-flags $ours $permission user-set user-fixed").close() }
        val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        activity = started
        val app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
        until("Reflux") { foreground() == ours }
        Thread.sleep(1_000)

        // Denied: the system's question, answered no.
        instrumentation.runOnMainSync { app.addFolder() }
        until("the system's question") { foreground().let { it != null && it != ours } }
        val deny = Regex("(?i)^(deny|don.t allow)$")
        until("its Deny") { nodes().any { node -> (node.text ?: node.contentDescription)?.toString()?.trim()?.let(deny::matches) == true } }
        val button = nodes().first { node -> (node.text ?: node.contentDescription)?.toString()?.trim()?.let(deny::matches) == true }
        (generateSequence(button) { it.parent }.firstOrNull { it.isClickable } ?: button).performAction(AccessibilityNodeInfo.ACTION_CLICK)
        until("Reflux again") { foreground() == ours }
        until("Reflux to say what it needs") { app.notice?.contains("permission to read this device's storage") == true }
        assertNull(app.folderPicker, "no folder view without the permission")
        assertEquals(PackageManager.PERMISSION_DENIED, context.checkSelfPermission(permission))

        // Allowed: Reflux's own folder view opens on the device's storage.
        instrumentation.uiAutomation.grantRuntimePermission(ours, permission)
        instrumentation.runOnMainSync { app.addFolder() }
        until("the folder view") { app.folderPicker != null }
        assertNotNull(app.folderPicker)
    }
}
