package dev.reflux.android

import android.app.Activity
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import dev.reflux.ui.state.MenuSound
import dev.reflux.ui.state.MenuSoundDesign
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** L8: an activity made again, as the system makes one, leaves no thread of menu sounds behind it. Nothing in the library is touched. */
@RunWith(AndroidJUnit4::class)
class MenuSoundsOnDeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    private fun threads() = Thread.getAllStackTraces().keys.count { it.name == "reflux-menu-sounds" && it.isAlive }

    private fun until(what: String, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + 10_000
        while (!condition()) { assertTrue(System.currentTimeMillis() < end, "timed out waiting for $what (${threads()} threads)"); Thread.sleep(50) }
    }

    private fun resumed(): Activity? {
        var found: Activity? = null
        instrumentation.runOnMainSync { found = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).firstOrNull() }
        return found
    }

    private fun play(activity: Activity) {
        val platform = MainActivity::class.java.getDeclaredField("platform").apply { isAccessible = true }.get(activity) as AndroidPlatform
        // Heard by nobody: what is asked is that the thread that plays it goes with its activity.
        platform.sounds.play(MenuSound.MOVE, MenuSoundDesign.pcm(MenuSound.MOVE), 0f)
    }

    @Test
    fun activitiesMadeAgainLeaveNoThreads() {
        val before = threads()
        var activity: Activity = instrumentation.startActivitySync(Intent(instrumentation.targetContext, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            repeat(6) {
                play(activity)
                until("its thread") { threads() == before + 1 }
                val last = activity
                instrumentation.runOnMainSync { last.recreate() }
                until("the last one to go") { last.isDestroyed }
                until("another in its place") { resumed().let { it != null && it !== last } }
                activity = resumed()!!
                until("the last one's thread to end") { threads() == before }
            }
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
        until("all of them to end") { threads() == before }
        assertEquals(before, threads())
    }
}
