package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.graphics.Rect
import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import org.junit.After
import org.junit.Assume.assumeFalse
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * B-155, the developer's walk of 2026-12-07: a fresh installation with nothing in it, opened by touch, then a controller.
 * Its D-pad reaches Home's two ways of adding media, A opens them (the system's folder picker; the server form), B comes
 * back, the shoulders change destination without taking focus from the page, and LT hides the hints. The controller's
 * D-pad is a hat, as a GameSir's is, sent through the whole input pipeline.
 *
 * Run on a cleared debug build (`pm clear dev.rsxdevelops.reflux.debug`); with a library it is skipped.
 */
@RunWith(AndroidJUnit4::class)
class FreshInstallControllerOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private val television get() = context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
    private var activity: Activity? = null
    private lateinit var app: AppState

    @After
    fun tearDown() {
        runCatching { instrumentation.runOnMainSync { activity?.finish() } }
    }

    private fun until(what: String, timeoutMs: Long = 15_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what (focus on ${focused()})")
            Thread.sleep(50)
        }
    }

    private fun nodes(): List<AccessibilityNodeInfo> {
        val out = ArrayList<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo?) {
            if (node == null) return
            out += node
            for (i in 0 until node.childCount) walk(node.getChild(i))
        }
        instrumentation.uiAutomation.forgetTree()
        walk(instrumentation.uiAutomation.rootInActiveWindow)
        return out
    }

    private fun AccessibilityNodeInfo.words(): String {
        val own = (text ?: contentDescription)?.toString().orEmpty()
        if (own.isNotEmpty()) return own
        for (i in 0 until childCount) getChild(i)?.words()?.takeIf { it.isNotEmpty() }?.let { return it }
        return ""
    }

    private fun focused(): String? = runCatching { nodes().firstOrNull { it.isFocused && it.isVisibleToUser }?.words() }.getOrNull()

    private fun inTouchMode(): Boolean {
        var touch = false
        instrumentation.runOnMainSync { touch = activity!!.window.decorView.isInTouchMode }
        return touch
    }

    private fun touched() {
        instrumentation.runOnMainSync { app.onSignal(dev.reflux.core.input.InputSignal.Touch) }
        val end = System.currentTimeMillis() + 5_000
        while (!inTouchMode() && System.currentTimeMillis() < end) {
            instrumentation.setInTouchMode(true)
            instrumentation.waitForIdleSync()
            Thread.sleep(200)
        }
        assertTrue(inTouchMode(), "the window is in touch mode")
        Thread.sleep(300)
    }

    private fun hat(x: Float = 0f, y: Float = 0f) {
        val now = SystemClock.uptimeMillis()
        val properties = MotionEvent.PointerProperties().apply { id = 0; toolType = MotionEvent.TOOL_TYPE_UNKNOWN }
        val coords = MotionEvent.PointerCoords().apply {
            setAxisValue(MotionEvent.AXIS_HAT_X, x)
            setAxisValue(MotionEvent.AXIS_HAT_Y, y)
        }
        val event = MotionEvent.obtain(now, now, MotionEvent.ACTION_MOVE, 1, arrayOf(properties), arrayOf(coords), 0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_JOYSTICK, 0)
        instrumentation.uiAutomation.injectInputEvent(event, true)
        event.recycle()
    }

    private fun dpad(x: Float = 0f, y: Float = 0f) {
        hat(x, y)
        Thread.sleep(80)
        hat()
        Thread.sleep(400)
    }

    private fun boundsOf(words: String): Rect =
        nodes().first { it.isFocusable && it.isVisibleToUser && it.words() == words }.let { node -> Rect().also(node::getBoundsInScreen) }

    /** One press from [from] toward [to]: the empty Home's two buttons stand side by side where there is room, and one under the other on a narrow phone. */
    private fun dpadFrom(from: String, to: String) {
        val here = boundsOf(from)
        val there = boundsOf(to)
        when {
            there.left >= here.right -> dpad(x = 1f)
            there.right <= here.left -> dpad(x = -1f)
            there.top >= here.bottom -> dpad(y = 1f)
            else -> dpad(y = -1f)
        }
    }

    private fun button(keyCode: Int) {
        val now = SystemClock.uptimeMillis()
        for (action in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) {
            instrumentation.uiAutomation.injectInputEvent(KeyEvent(now, SystemClock.uptimeMillis(), action, keyCode, 0, 0, 0, 0, 0, InputDevice.SOURCE_GAMEPAD), true)
        }
        Thread.sleep(600)
    }

    private fun foreground(): String? = instrumentation.uiAutomation.rootInActiveWindow?.packageName?.toString()

    @Test
    fun aFreshInstallationIsWalkedWithAControllerAfterATouch() {
        assumeFalse(television)
        assumeTrue("a cleared installation", environment.library.movies().isEmpty() && environment.library.shows().isEmpty())
        val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        activity = started
        app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
        until("the empty Home") { app.navigator.current == Destination.Home && nodes().any { it.words() == "Choose a folder" } }
        touched()

        // The D-pad's first press lands on the page's first action, and the next on the other.
        dpad(y = 1f)
        until("Choose a folder focused") { focused() == "Choose a folder" }
        dpadFrom("Choose a folder", "Connect a server or share")
        until("Connect a server or share focused") { focused() == "Connect a server or share" }

        // A opens the server form; B comes back to Home.
        button(KeyEvent.KEYCODE_BUTTON_A)
        until("the server form") { app.navigator.current == Destination.AddSource }
        Thread.sleep(500)
        val inForm = focused()
        dpad(y = 1f)
        val movedInForm = focused()
        assertTrue(movedInForm != null && movedInForm != inForm, "the D-pad moves in the server form: $inForm, then $movedInForm")
        button(KeyEvent.KEYCODE_BUTTON_B)
        until("back on Home") { app.navigator.current == Destination.Home }
        // Back comes back to what was chosen, not to the navigation.
        until("focus back on Connect a server or share (in the form: $inForm, then $movedInForm)") { focused() == "Connect a server or share" }

        // A on Choose a folder opens the system's folder picker; Back returns to Reflux.
        dpadFrom("Connect a server or share", "Choose a folder")
        until("Choose a folder focused again") { focused() == "Choose a folder" }
        button(KeyEvent.KEYCODE_BUTTON_A)
        until("the system's folder picker", 10_000) { foreground().let { it != null && it != context.packageName } }
        val picker = foreground()
        // The picker's own Back first goes up its folders; it is pressed until the picker gives up.
        var backs = 0
        while (foreground() != context.packageName && backs++ < 6) {
            instrumentation.uiAutomation.systemBack()
            Thread.sleep(1_200)
        }
        until("Reflux again after the picker ($picker)", 10_000) { foreground() == context.packageName }
        until("focus back on Choose a folder") { focused() == "Choose a folder" }
        assertEquals(Destination.Home, app.navigator.current)

        // The shoulders change destination; the D-pad still moves on the destination they reach.
        val before = app.navigator.current
        button(KeyEvent.KEYCODE_BUTTON_R1)
        until("RB to the next destination") { app.navigator.current != before }
        button(KeyEvent.KEYCODE_BUTTON_L1)
        until("LB back") { app.navigator.current == before }
        instrumentation.runOnMainSync { app.go(Destination.Settings) }
        until("Settings") { app.navigator.current == Destination.Settings }
        Thread.sleep(600)
        touched()
        dpad(y = 1f)
        val first = focused()
        dpad(y = 1f)
        val second = focused()
        assertTrue(first != null && second != null && first != second, "the D-pad moves through Settings: $first, then $second")

        // LT hides the hints, and shows them again.
        val hidden = app.hintsHidden
        button(KeyEvent.KEYCODE_BUTTON_L2)
        until("LT to hide the hints") { app.hintsHidden != hidden }
        button(KeyEvent.KEYCODE_BUTTON_L2)
        until("LT to show them again") { app.hintsHidden == hidden }
    }
}
