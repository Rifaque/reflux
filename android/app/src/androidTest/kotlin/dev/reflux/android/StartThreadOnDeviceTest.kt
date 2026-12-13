package dev.reflux.android

import android.content.Intent
import android.os.Build
import android.os.Looper
import android.os.StrictMode
import android.os.strictmode.Violation
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.engine.KeystoreSeal
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import kotlin.test.assertEquals

/**
 * AC-PERF-05-4: from the launch to some seconds after it, the thread that draws reads neither the database nor a key. Run by
 * itself, in a process of its own: what is measured is the start, and there is one start in a process.
 */
@RunWith(AndroidJUnit4::class)
class StartThreadOnDeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val disk = CopyOnWriteArrayList<Violation>()
    private val keys = CopyOnWriteArrayList<Throwable>()

    @After
    fun putBack() {
        KeystoreSeal.used = null
        instrumentation.runOnMainSync { StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.LAX) }
    }

    @Test
    fun theStartReadsNoDatabaseAndNoKeyOnTheThreadThatDraws() {
        assumeTrue("StrictMode tells a listener from Android 9", Build.VERSION.SDK_INT >= 28)
        val application = instrumentation.targetContext.applicationContext as RefluxApplication
        assumeTrue("the library is open already: this is not a start", !application.opened)
        KeystoreSeal.used = { if (Looper.myLooper() == Looper.getMainLooper()) keys += Throwable("a key read on the main thread") }
        val listener = Executors.newSingleThreadExecutor()
        instrumentation.runOnMainSync {
            StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().penaltyListener(listener) { disk += it }.build())
        }
        val activity = instrumentation.startActivitySync(Intent(application, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        Thread.sleep(6_000)
        instrumentation.runOnMainSync { activity.finish() }
        listener.shutdown()
        val database = disk.filter { violation -> violation.stackTrace.any { "sqlite" in it.className.lowercase() } }
        assertEquals(emptyList(), database.map(::place).distinct(), "the database")
        assertEquals(emptyList(), keys.map(::place).distinct(), "a key")
    }

    /** Where in Reflux it was asked for. */
    private fun place(of: Throwable): String =
        of.stackTrace.filter { "dev.reflux" in it.className && "library.db" !in it.className }.take(4).joinToString(" < ") { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" }
}
