package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * B-155: a controller drives the application after a finger has touched the screen, as a viewer who opened Reflux by touch
 * and then picked up a controller does. A controller's D-pad and left stick are joystick positions on Android (a hat and
 * axes), not keys; they are sent here through the whole input pipeline, as a controller's are, and so are its buttons.
 */
@RunWith(AndroidJUnit4::class)
class ControllerNavigationOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private val television get() = context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
    private lateinit var directory: File
    private lateinit var folder: DocumentTreeSource
    private var activity: Activity? = null
    private lateinit var app: AppState

    @Before
    fun setUp() {
        directory = File(context.filesDir, "pad-${System.nanoTime()}").also { it.mkdirs() }
        File(directory, "Pad Walk (2019)/Pad.Walk.2019.mp4").also { it.parentFile.mkdirs() }
            .outputStream().use { out -> instrumentation.context.assets.open("red.mp4").use { it.copyTo(out) } }
        folder = DocumentTreeSource(FolderTree(directory), "test://pad", "Pad walk")
        environment.library.addSource(folder, "test://pad")
        environment.registry.register(folder)
        runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
    }

    @After
    fun tearDown() {
        runCatching { instrumentation.runOnMainSync { activity?.finish() } }
        runCatching { environment.library.removeSource(folder.descriptor.id) }
        directory.deleteRecursively()
    }

    private fun start() {
        val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        activity = started
        app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
        until("Home") { app.profileGate == null && app.navigator.current == Destination.Home && nodes().any { it.isVisibleToUser && it.isClickable } }
        Thread.sleep(800)
    }

    /** As a finger leaves the window: in touch mode, where Android makes nothing focusable but what asks to be in it. */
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

    private fun inTouchMode(): Boolean {
        var touch = false
        instrumentation.runOnMainSync { touch = activity!!.window.decorView.isInTouchMode }
        return touch
    }

    private fun until(what: String, timeoutMs: Long = 20_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what")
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

    private fun left(node: AccessibilityNodeInfo): Int = android.graphics.Rect().also(node::getBoundsInScreen).left

    /** The left edge of what has focus. A lifted card reaches a little past the page's own. */
    private fun focusLeft(): Int = nodes().firstOrNull { it.isFocused && it.isVisibleToUser }?.let { left(it) + 48 } ?: Int.MAX_VALUE

    private fun focused(): String? = nodes().firstOrNull { it.isFocused && it.isVisibleToUser }?.let {
        val r = android.graphics.Rect().also(it::getBoundsInScreen)
        "${it.words().ifEmpty { "(unnamed)" }} at ${r.left},${r.top}"
    }

    private fun joystick(hatX: Float = 0f, hatY: Float = 0f, x: Float = 0f, y: Float = 0f) {
        val now = SystemClock.uptimeMillis()
        val properties = MotionEvent.PointerProperties().apply { id = 0; toolType = MotionEvent.TOOL_TYPE_UNKNOWN }
        val coords = MotionEvent.PointerCoords().apply {
            setAxisValue(MotionEvent.AXIS_HAT_X, hatX)
            setAxisValue(MotionEvent.AXIS_HAT_Y, hatY)
            setAxisValue(MotionEvent.AXIS_X, x)
            setAxisValue(MotionEvent.AXIS_Y, y)
        }
        val event = MotionEvent.obtain(now, now, MotionEvent.ACTION_MOVE, 1, arrayOf(properties), arrayOf(coords), 0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_JOYSTICK, 0)
        instrumentation.uiAutomation.injectInputEvent(event, true)
        event.recycle()
    }

    /** The D-pad pressed and let go, as a hat reports it. */
    private fun dpad(hatX: Float = 0f, hatY: Float = 0f) {
        joystick(hatX = hatX, hatY = hatY)
        Thread.sleep(80)
        joystick()
        Thread.sleep(350)
    }

    /** The left stick pushed and let go, reporting its way out and back as a real stick does (every 16 ms). */
    private fun flick(x: Float = 0f, y: Float = 0f) {
        for (f in listOf(0.3f, 0.6f, 0.85f, 1f, 1f, 1f, 1f, 1f, 0.6f, 0.2f, 0f)) {
            joystick(x = x * f, y = y * f)
            Thread.sleep(16)
        }
        Thread.sleep(350)
    }

    private fun button(keyCode: Int) {
        val now = SystemClock.uptimeMillis()
        for (action in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) {
            val event = KeyEvent(now, SystemClock.uptimeMillis(), action, keyCode, 0, 0, 0, 0, 0, InputDevice.SOURCE_GAMEPAD)
            instrumentation.uiAutomation.injectInputEvent(event, true)
        }
        Thread.sleep(500)
    }

    @Test
    fun afterATouchTheDpadTakesFocusAndMovesItAndAChooses() {
        org.junit.Assume.assumeFalse(television)
        start()
        touched()
        dpad(hatY = 1f)
        val first = focused()
        assertNotNull(first, "the D-pad after a touch gave something focus (touch mode now ${inTouchMode()})")
        val path = mutableListOf<String?>(first)
        dpad(hatX = 1f); path += focused()
        dpad(hatX = 1f); path += focused()
        val moved = focused()
        assertNotNull(moved, "focus kept: $path")
        // A chooses what has focus: from Home's cards or rows it goes somewhere.
        val before = app.navigator.current to app.quickView
        val trail = mutableListOf(focused())
        fun onTheFilm() = focused()?.contains("Pad Walk") == true
        // Down lands on the card nearest beneath, and the newest film begins its row (Recently Added has at least eight, HOME-13):
        // each row is gone along to its start before the next.
        val pageLeft = nodes().filter { it.isHeading && it.isVisibleToUser }.minOf { left(it) }
        for (row in 1..8) {
            for (step in 1..8) {
                if (onTheFilm()) break
                val at = focused()
                dpad(hatX = -1f); trail += focused()
                // Past the row's start is the navigation: back to the row.
                if (focusLeft() < pageLeft) { dpad(hatX = 1f); trail += focused(); break }
                if (focused() == at) break
            }
            if (onTheFilm()) break
            dpad(hatY = 1f); trail += focused()
        }
        assertTrue(focused()?.contains("Pad Walk") == true, "the D-pad reached the film; on the way: $trail")
        button(KeyEvent.KEYCODE_BUTTON_A)
        until("A to open the film", 5_000) { (app.navigator.current to app.quickView) != before }
        // B goes back.
        val chosen = focused()
        button(KeyEvent.KEYCODE_BUTTON_B)
        until("B back to Home", 5_000) { app.navigator.current == Destination.Home }
        // Back comes back to the film that was chosen, not to the navigation.
        val end = System.currentTimeMillis() + 5_000
        while (focused()?.contains("Pad Walk") != true && System.currentTimeMillis() < end) Thread.sleep(100)
        assertTrue(focused()?.contains("Pad Walk") == true, "B came back to the film: focus on ${focused()} (in the film's page it was on $chosen)")
    }

    @Test
    fun afterATouchTheLeftStickTakesFocusAndMovesIt() {
        org.junit.Assume.assumeFalse(television)
        start()
        touched()
        flick(y = 0.9f)
        val first = focused()
        assertNotNull(first, "the left stick after a touch gave something focus (touch mode now ${inTouchMode()})")
        flick(y = 0.9f)
        flick(x = 0.9f)
        assertNotNull(focused(), "focus kept")
    }

    @Test
    fun afterATouchTheControllerWalksSettings() {
        org.junit.Assume.assumeFalse(television)
        start()
        instrumentation.runOnMainSync { app.go(Destination.Settings) }
        until("Settings") { app.navigator.current == Destination.Settings }
        Thread.sleep(800)
        touched()
        dpad(hatY = 1f)
        val first = focused()
        assertNotNull(first, "the D-pad gave Settings focus (touch mode now ${inTouchMode()})")
        dpad(hatY = 1f)
        dpad(hatY = 1f)
        val later = focused()
        assertNotNull(later, "focus kept")
        assertTrue(first != later, "the D-pad moved through Settings: $first, then $later")
        assertEquals(Destination.Settings, app.navigator.current)
    }

    @Test
    fun afterATouchAShowsWhereFocusIsAndYGoesBetweenTheNavigationAndThePage() {
        org.junit.Assume.assumeFalse(television)
        start()
        touched()
        // A with no focus of the viewer's shows where they are, as a first direction does: the page's start. It chooses
        // nothing, whatever Android focused by itself on leaving touch mode (on a phone, the top bar's Profile button).
        button(KeyEvent.KEYCODE_BUTTON_A)
        val shown = focused()
        assertNotNull(shown, "A after a touch showed focus")
        assertTrue(!shown.startsWith("Profile"), "not on what Android chose by itself: $shown")
        assertEquals(Destination.Home, app.navigator.current, "and chose nothing")
        kotlin.test.assertNull(app.quickView, "nothing opened")
        // Y (F-P2) goes between a sidebar or rail and the page. A phone's bar has no such move: Y leaves focus where it is.
        if (context.resources.configuration.smallestScreenWidthDp < 600) {
            button(KeyEvent.KEYCODE_BUTTON_Y)
            assertEquals(shown, focused(), "on a phone Y moved nothing")
            assertEquals(Destination.Home, app.navigator.current)
            return
        }
        // Into the navigation, and back to the page.
        button(KeyEvent.KEYCODE_BUTTON_Y)
        val inPage = focused()
        assertTrue(inPage != null && inPage != shown, "Y went between the page and the navigation: $shown, then $inPage")
        button(KeyEvent.KEYCODE_BUTTON_Y)
        assertEquals(shown, focused(), "Y came back")
    }

    /** B-153 on the device: a held stick moves once, then repeats at Reflux's pace, and stops when it is let go. */
    @Test
    fun aHeldStickRepeatsAndStopsWhenLetGo() {
        org.junit.Assume.assumeFalse(television)
        start()
        instrumentation.runOnMainSync { app.go(Destination.Settings) }
        until("Settings") { app.navigator.current == Destination.Settings }
        Thread.sleep(800)
        touched()
        dpad(hatY = 1f)
        val first = assertNotNull(focused(), "Settings' first item")
        dpad(hatY = 1f)
        val second = assertNotNull(focused(), "the next")
        dpad(hatY = -1f)
        // Where it stands may be a pixel off as the lift settles.
        fun row(said: String?) = said?.substringBeforeLast(" at ")
        assertEquals(row(first), row(focused()), "back to the first")
        // Held for 900 ms: one move, then repeats from 420 ms, every 110 ms.
        val end = SystemClock.uptimeMillis() + 900
        while (SystemClock.uptimeMillis() < end) {
            joystick(y = 0.95f)
            Thread.sleep(16)
        }
        joystick()
        Thread.sleep(300)
        val atRelease = focused()
        assertTrue(row(atRelease) != row(first) && row(atRelease) != row(second), "a held stick repeated: from $first it is on $atRelease")
        Thread.sleep(1_000)
        assertEquals(atRelease, focused(), "let go, it moved no further")
    }

    /** Before, during and after playback, by controller after a touch: A on a film, A on Play, the player, B out and back. */
    @Test
    fun afterATouchAControllerPlaysAFilmAndComesBackToIt() {
        org.junit.Assume.assumeFalse(television)
        start()
        touched()
        dpad(hatY = 1f)
        var tries = 0
        while (focused()?.contains("Pad Walk") != true && tries++ < 12) dpad(hatY = 1f)
        assertTrue(focused()?.contains("Pad Walk") == true, "the D-pad reached the film; focus on ${focused()}")
        button(KeyEvent.KEYCODE_BUTTON_A)
        until("the film's page", 5_000) { app.navigator.current is Destination.Details }
        until("Play focused on arrival", 8_000) { focused()?.let { it.startsWith("Play") || it.startsWith("Resume") } == true }
        kotlin.test.assertNull(app.playback, "nothing plays on arrival")
        button(KeyEvent.KEYCODE_BUTTON_A)
        until("playing", 10_000) { app.playback?.state?.value?.status == dev.reflux.core.playback.PlayerStatus.PLAYING }
        Thread.sleep(1_500)
        // During: the D-pad shows the controls without stopping playback; B leaves the player.
        dpad(hatY = 1f)
        assertTrue(app.playback != null, "the D-pad in the player kept it playing")
        button(KeyEvent.KEYCODE_BUTTON_B)
        repeat(3) { if (app.navigator.current !is Destination.Details || app.watching != null) button(KeyEvent.KEYCODE_BUTTON_B) }
        runCatching { instrumentation.runOnMainSync { app.playback?.close() } }
        until("the film's page again", 8_000) { app.navigator.current is Destination.Details }
        // After: the D-pad still moves on the film's page, and B comes back to the film on Home.
        Thread.sleep(800)
        dpad(hatY = 1f)
        assertNotNull(focused(), "focus on the film's page after playback")
        button(KeyEvent.KEYCODE_BUTTON_B)
        until("Home", 5_000) { app.navigator.current == Destination.Home }
        val end = System.currentTimeMillis() + 5_000
        while (focused()?.contains("Pad Walk") != true && System.currentTimeMillis() < end) Thread.sleep(100)
        assertTrue(focused()?.contains("Pad Walk") == true, "B came back to the film: focus on ${focused()}")
    }

    /** Turning the tablet keeps the controller working: focus is kept or found again, and the D-pad still moves it. */
    @Test
    fun turningTheTabletKeepsTheControllerWorking() {
        org.junit.Assume.assumeFalse(television)
        start()
        instrumentation.runOnMainSync { app.go(Destination.Settings) }
        until("Settings") { app.navigator.current == Destination.Settings }
        Thread.sleep(800)
        touched()
        dpad(hatY = 1f)
        dpad(hatY = 1f)
        assertNotNull(focused(), "Settings has focus")
        try {
            for (orientation in listOf(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)) {
                instrumentation.runOnMainSync { activity!!.requestedOrientation = orientation }
                Thread.sleep(2_500)
                val before = focused()
                dpad(hatY = 1f)
                val after = focused()
                assertTrue(after != null && after != before, "after turning ($orientation) the D-pad moves: $before, then $after")
                assertEquals(Destination.Settings, app.navigator.current)
            }
        } finally {
            instrumentation.runOnMainSync { activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
        }
    }
}
