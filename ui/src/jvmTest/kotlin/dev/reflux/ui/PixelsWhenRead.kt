@file:OptIn(InternalComposeUiApi::class, ExperimentalTestApi::class, InternalTestApi::class)

package dev.reflux.ui

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.scene.ComposeScene
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.InternalTestApi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import org.jetbrains.skia.Rect
import java.lang.reflect.InvocationHandler
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import kotlin.coroutines.CoroutineContext

/** The first line of a test: its frames are painted where the test reads them ([PixelsWhenRead]). */
internal fun DesktopComposeUiTest.paintsWhenRead(work: BackgroundWork? = null) {
    scene = PixelsWhenRead.of(scene, work)
}

/**
 * [dispatcher], and how much it was given that has not run yet. The application reads its library here, in real time, while a test's
 * clock goes on by itself: painting each frame used to leave a read the time it takes, and a test's frames went by no faster than
 * the reads they show. A frame that is not painted waits for them instead ([PixelsWhenRead]), and only while there are any.
 */
internal class BackgroundWork(private val dispatcher: CoroutineDispatcher) : CoroutineDispatcher() {
    private val lock = Object()
    private var running = 0

    override fun isDispatchNeeded(context: CoroutineContext): Boolean = dispatcher.isDispatchNeeded(context)

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        synchronized(lock) { running++ }
        dispatcher.dispatch(context) {
            try {
                block.run()
            } finally {
                synchronized(lock) { if (--running == 0) lock.notifyAll() }
            }
        }
    }

    /** Waits until there is none, at most [ms]: a test may hold a read back on purpose, and look at the screen meanwhile. */
    fun settle(ms: Long) {
        val until = System.nanoTime() + ms * 1_000_000
        synchronized(lock) {
            while (running > 0) {
                val left = (until - System.nanoTime()) / 1_000_000
                if (left <= 0) return
                lock.wait(left)
            }
        }
    }
}

/**
 * A test's scene that fills in pixels only where they are read. The toolkit's test harness paints every frame in software, on one
 * core, and nine tenths of the suite's time went there, though only a capture ever looks at the result
 * (docs/engineering/CI-PERFORMANCE-AUDIT.md, section 14).
 *
 * Every frame is still composed, laid out and drawn, by the same code at the same moment of the test's clock, through a clip that
 * lets nothing onto the canvas. A frame that is captured is painted by the harness's own redraw, as before, and so is the last one of
 * every test. `-Preflux.paintEveryFrame=true` paints them all again.
 *
 * A proxy, since the toolkit lets no other module's class be a scene. Whatever is not named in [invoke] goes to the scene as it is.
 */
internal class PixelsWhenRead private constructor(private val scene: ComposeScene, private val work: BackgroundWork?) : InvocationHandler {
    /** The harness's own canvas, while what it holds is not the scene as it was last drawn. */
    private var unpainted: Canvas? = null

    private var frames = 0

    /** The test's own thread. The harness draws on the window's thread, for a test that is waiting for it. */
    private val test: Thread = Thread.currentThread()

    override fun invoke(proxy: Any, method: Method, args: Array<out Any?>?): Any? = when (method.name) {
        // Before a capture the harness waits until nothing is left to draw, and then reads: what was not painted is still to be.
        "getHasPendingDraw" -> scene.hasPendingDraw || (unpainted != null && beingCaptured())
        "draw" -> draw(args!!.single() as Canvas)
        "close" -> close()
        else -> try {
            method.invoke(scene, *args.orEmpty())
        } catch (e: InvocationTargetException) {
            throw e.targetException
        }
    }

    private fun draw(canvas: Canvas) {
        if (beingCaptured()) {
            unpainted = null
            scene.draw(canvas)
            return
        }
        unpainted = canvas
        // Never read, and unmistakable if it were: another colour every time, so that two of them are not the same picture either.
        frames++
        canvas.nativeCanvas.clear(0xFFFF00FF.toInt() xor (frames * 0x3B2F1D and 0xFFFFFF))
        val skia = canvas.nativeCanvas
        val kept = skia.save()
        try {
            skia.clipRect(Rect.makeWH(0f, 0f))
            scene.draw(canvas)
        } finally {
            skia.restoreToCount(kept)
        }
        work?.settle(FRAME_MS)
    }

    private fun close() {
        try {
            unpainted?.let { canvas ->
                scene.measureAndLayout()
                canvas.nativeCanvas.clear(0)
                scene.draw(canvas)
            }
        } finally {
            scene.close()
        }
    }

    private fun beingCaptured(): Boolean = capturing(Thread.currentThread()) || (test !== Thread.currentThread() && capturing(test))

    private fun capturing(thread: Thread): Boolean = thread.stackTrace.any { it.methodName == "captureToImage" }

    companion object {
        /** What painting a frame of a page took at the least, on the computer the suite was written on. */
        private const val FRAME_MS = 20L

        /** [scene] itself where every frame is to be painted. */
        fun of(scene: ComposeScene, work: BackgroundWork?): ComposeScene {
            if (System.getProperty("reflux.paintEveryFrame") == "true") return scene
            val type = ComposeScene::class.java
            return Proxy.newProxyInstance(type.classLoader, arrayOf(type), PixelsWhenRead(scene, work)) as ComposeScene
        }
    }
}
