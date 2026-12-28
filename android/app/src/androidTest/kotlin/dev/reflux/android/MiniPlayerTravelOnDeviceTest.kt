package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.util.Log
import android.view.Choreographer
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.core.model.MediaId
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.PlayerPresentation
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * B-370: what is playing on its way between the whole window and the mini-player, frame by frame: it goes one way, takes about the time it is
 * given, never stands still on the way, and the engine and its one surface do not notice. What each frame had is printed ("RefluxTravel").
 * Like [SurfaceHandoverOnDeviceTest] it plays in the application's own library, so it belongs to a scratch build.
 */
@RunWith(AndroidJUnit4::class)
class MiniPlayerTravelOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private lateinit var directory: File
    private lateinit var folder: DocumentTreeSource
    private lateinit var activity: Activity
    private lateinit var app: AppState
    private var red = MediaId("")

    @Before
    fun setUp() {
        directory = File(context.filesDir, "travel-${System.nanoTime()}").also { it.mkdirs() }
        for ((asset, path) in listOf("red.mp4" to "Red Film (2021)/Red.Film.2021.mp4")) {
            val file = File(directory, path).also { it.parentFile.mkdirs() }
            instrumentation.context.assets.open(asset).use { input -> file.outputStream().use(input::copyTo) }
        }
        folder = DocumentTreeSource(FolderTree(directory), "test://travel", "Travel")
        environment.library.addSource(folder, "test://travel")
        environment.registry.register(folder)
        runBlocking { environment.pipeline.refresh() }
        red = environment.library.movies().single { it.item.title == "Red Film" }.item.id
        activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(activity) as AppState
        instrumentation.runOnMainSync { app.onSignal(dev.reflux.core.input.InputSignal.Touch) }
    }

    @After
    fun tearDown() {
        runCatching {
            instrumentation.runOnMainSync { app.playback?.close() }
            until("the engine to be let go") { app.playback == null }
            instrumentation.runOnMainSync { activity.finish() }
        }
        environment.library.removeSource(folder.descriptor.id)
        directory.deleteRecursively()
    }

    private fun until(what: String, timeoutMs: Long = 20_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what")
            Thread.sleep(50)
        }
    }

    private fun surface(): SurfaceView {
        var found: SurfaceView? = null
        fun walk(view: View) {
            if (view is SurfaceView) found = view
            if (view is ViewGroup) for (i in 0 until view.childCount) walk(view.getChildAt(i))
        }
        instrumentation.runOnMainSync { walk(activity.window.decorView) }
        return found ?: throw AssertionError("no video surface")
    }

    private class Frame(val ms: Long, val width: Int, val top: Int)

    private fun travel(name: String, change: () -> Unit): List<Frame> {
        val view = surface()
        val frames = ArrayList<Frame>()
        // Where the picture is drawn, which the surface's own view does not know: it is laid out once.
        val shown = MainActivity::class.java.getDeclaredMethod("getPictureBounds").apply { isAccessible = true }
        var started = 0L
        instrumentation.runOnMainSync {
            started = System.nanoTime()
            Choreographer.getInstance().postFrameCallback(object : Choreographer.FrameCallback {
                override fun doFrame(now: Long) {
                    val at = shown.invoke(activity) as androidx.compose.ui.geometry.Rect
                    frames += Frame((System.nanoTime() - started) / 1_000_000, at.width.toInt(), at.top.toInt())
                    if (System.nanoTime() - started < 1_200_000_000L) Choreographer.getInstance().postFrameCallback(this)
                }
            })
            change()
        }
        Thread.sleep(1_500)
        assertSame(view, surface(), "the same surface")
        val moving = frames.zipWithNext().filter { (a, b) -> abs(a.width - b.width) > 1 || abs(a.top - b.top) > 1 }
        val first = moving.first().first.ms
        val last = moving.last().second.ms
        val gaps = frames.filter { it.ms in first..last }.zipWithNext { a, b -> b.ms - a.ms }
        val still = frames.filter { it.ms in first..last }.zipWithNext().count { (a, b) -> a.width == b.width && a.top == b.top }
        Log.i("RefluxTravel", "$name: starts $first ms, takes ${last - first} ms, ${gaps.size} frames, longest ${gaps.maxOrNull()} ms, still $still: " + frames.filter { it.ms in (first - 20)..(last + 20) }.joinToString(" ") { "${it.ms}:${it.width}@${it.top}" })
        // The display may be asked for the film's pace (five frames a second here), and then the whole application is held to a multiple of it.
        assertTrue(gaps.sorted()[gaps.size / 2] < 45, "$name: at the display's pace, not at the film's: ${gaps.sorted()}")
        return frames
    }

    @Test
    fun thePictureTravelsInOneMovementBothWays() {
        instrumentation.runOnMainSync { app.play(red) }
        until("the film to play") { app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 500 } == true }
        Thread.sleep(1_000)
        repeat(4) { round ->
            val away = travel("away $round") { app.playback!!.collapse() }
            assertEquals(PlayerPresentation.MINI, app.playback?.presentation)
            val back = travel("back $round") { app.playback!!.expand() }
            assertTrue(away.zipWithNext().all { (a, b) -> b.width <= a.width + 1 }, "one way into the dock")
            assertTrue(back.zipWithNext().all { (a, b) -> b.width >= a.width - 1 }, "and one way out of it")
            assertEquals(PlayerStatus.PLAYING, app.playback?.state?.value?.status)
        }
    }

    /** Left alone until the controls are gone and the display goes at the film's pace, which is when Android's own Back sets it off. */
    @Test
    fun itTravelsAsEvenlyOnceThePlayerHasBeenLeftAlone() {
        instrumentation.runOnMainSync { app.play(red) }
        repeat(3) { round ->
            until("the controls to go") { app.playback?.let { it.state.value.positionMs > 500 && !it.controlsShown } == true }
            Thread.sleep(1_500)
            travel("left alone, away $round") { app.playback!!.collapse() }
            travel("left alone, back $round") { app.playback!!.expand() }
        }
    }
}
