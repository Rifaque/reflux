package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.media.AudioManager
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.rules.ExternalResource

/**
 * Reflux in front of the device while a test plays with the engine alone, as it is whenever a viewer plays anything.
 *
 * Without it the launcher stays in front, and a Fire TV's plays trailers there: it takes the sound for good
 * (`requestAudioFocus … callingPack=com.amazon.tv.launcher req=1`), and Reflux pauses, as it must. That is what stopped the
 * engine's tests on the stick at a different place in each run (B-251; seen in its log on 2026-12-25).
 */
class InFront : ExternalResource() {
    private var activity: Activity? = null

    override fun before() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        shell("input keyevent KEYCODE_WAKEUP")
        activity = instrumentation.startActivitySync(LibraryNotOpenedActivity.saying(context, "Playback is being tested.").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        // What played behind it lets go of the sound a moment after it is covered.
        val audio = context.getSystemService(AudioManager::class.java)
        val deadline = System.currentTimeMillis() + 5_000
        while (audio.isMusicActive && System.currentTimeMillis() < deadline) Thread.sleep(100)
    }

    override fun after() {
        val shown = activity ?: return
        InstrumentationRegistry.getInstrumentation().runOnMainSync { shown.finish() }
        activity = null
    }
}

/** What [command] prints, run as the shell. */
internal fun shell(command: String): String = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
    .let { android.os.ParcelFileDescriptor.AutoCloseInputStream(it).bufferedReader().use { reader -> reader.readText().trim() } }
