package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.Window
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals

/**
 * B-153: a controller's left stick is read by Reflux alone. A joystick motion Reflux leaves unhandled is turned by the
 * system into directional key presses of its own, which repeat quickly while the stick is held: each push then moved
 * focus twice and a held stick raced. Here a held stick is sent through the whole input pipeline, as a controller's is,
 * and the window is watched for the system's directional keys.
 */
@RunWith(AndroidJUnit4::class)
class StickOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private var activity: Activity? = null

    @After
    fun tearDown() {
        runCatching { instrumentation.runOnMainSync { activity?.finish() } }
    }

    @Test
    fun aHeldStickIsReadByRefluxAloneNotAgainAsTheSystemsDirectionalKeys() {
        val context = instrumentation.targetContext
        val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        activity = started
        instrumentation.waitForIdleSync()
        Thread.sleep(1_500)
        val directional = mutableListOf<String>()
        instrumentation.runOnMainSync {
            val window = started.window
            val original = window.callback
            window.callback = object : Window.Callback by original {
                override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                    if (event.keyCode in KeyEvent.KEYCODE_DPAD_UP..KeyEvent.KEYCODE_DPAD_RIGHT) {
                        directional += "${KeyEvent.keyCodeToString(event.keyCode)} ${if (event.action == KeyEvent.ACTION_DOWN) "down" else "up"} repeat ${event.repeatCount}"
                    }
                    return original.dispatchKeyEvent(event)
                }
            }
        }
        // The stick pushed right and held for 1.5 s, reported every 16 ms with a little noise, as a real stick reports it;
        // then let go.
        val start = SystemClock.uptimeMillis()
        var step = 0
        while (SystemClock.uptimeMillis() - start < 1_500) {
            stick(x = 0.9f + (step % 3) * 0.02f)
            step++
            Thread.sleep(16)
        }
        stick(x = 0f)
        Thread.sleep(500)
        instrumentation.waitForIdleSync()
        assertEquals(emptyList(), directional, "the system's own directional keys reached Reflux for a held stick")
    }

    private fun stick(x: Float, y: Float = 0f) {
        val now = SystemClock.uptimeMillis()
        val properties = MotionEvent.PointerProperties().apply { id = 0; toolType = MotionEvent.TOOL_TYPE_UNKNOWN }
        val coords = MotionEvent.PointerCoords().apply {
            setAxisValue(MotionEvent.AXIS_X, x)
            setAxisValue(MotionEvent.AXIS_Y, y)
        }
        val event = MotionEvent.obtain(
            now, now, MotionEvent.ACTION_MOVE, 1, arrayOf(properties), arrayOf(coords),
            0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_JOYSTICK, 0,
        )
        instrumentation.uiAutomation.injectInputEvent(event, true)
        event.recycle()
    }
}
