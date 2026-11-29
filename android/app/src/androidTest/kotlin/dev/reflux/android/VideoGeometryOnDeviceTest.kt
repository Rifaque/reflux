package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.model.MediaId
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.PlayerPresentation
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * B2-012: where the picture is on the screen, for films of many shapes, one after another through the application itself, judged by
 * the screen's own pixels. A film is boxed on two sides at most: its picture always reaches the screen's edges in one direction,
 * at its own shape. Only a film with bars in itself is black on all four sides, and that is told apart (`windowboxed`).
 *
 * The films are one green (`shape-*.mp4`, generated). Like [SurfaceHandoverOnDeviceTest] it plays in the application's own
 * library, so it belongs to a scratch build. What it measured is in the log under `Geometry`.
 */
@RunWith(AndroidJUnit4::class)
class VideoGeometryOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private lateinit var directory: File
    private lateinit var folder: DocumentTreeSource
    private lateinit var activity: Activity
    private lateinit var app: AppState

    /** Each film's shape as it is meant to be seen; the windowboxed one's is its content's, half the frame each way. */
    private val shapes = linkedMapOf(
        "wide" to 16f / 9f, "scope" to 1280f / 536f, "academy" to 4f / 3f, "portrait" to 9f / 16f, "small" to 16f / 9f,
        "anamorphic" to 720f * 64f / 45f / 576f, "rotated" to 9f / 16f, "windowboxed" to 16f / 9f,
    )
    private val items = HashMap<String, MediaId>()

    @Before
    fun setUp() {
        directory = File(context.filesDir, "geometry-${System.nanoTime()}").also { it.mkdirs() }
        for (name in shapes.keys + "changes") {
            val extension = if (name == "changes") "ts" else "mp4"
            val file = File(directory, "Shape ${name.replaceFirstChar(Char::uppercase)} (2020)/Shape.${name.replaceFirstChar(Char::uppercase)}.2020.$extension").also { it.parentFile!!.mkdirs() }
            instrumentation.context.assets.open("shape-$name.$extension").use { input -> file.outputStream().use(input::copyTo) }
        }
        folder = DocumentTreeSource(FolderTree(directory), "test://geometry", "Geometry")
        environment.library.addSource(folder, "test://geometry")
        environment.registry.register(folder)
        runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
        for (name in shapes.keys + "changes") items[name] = environment.library.movies().single { it.item.title.equals("Shape $name", ignoreCase = true) }.item.id
        activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(activity) as AppState
        instrumentation.runOnMainSync { app.onSignal(dev.reflux.core.input.InputSignal.Touch) }
    }

    @After
    fun tearDown() {
        runCatching {
            instrumentation.uiAutomation.setRotation(android.app.UiAutomation.ROTATION_UNFREEZE)
            instrumentation.runOnMainSync { app.playback?.close() }
            until("the engine to be let go") { app.playback == null }
            instrumentation.runOnMainSync { activity.finish() }
        }
        environment.library.removeSource(folder.descriptor.id)
        environment.registry.unregister(folder.descriptor.id)
        directory.deleteRecursively()
    }

    private fun until(what: String, timeoutMs: Long = 30_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what")
            Thread.sleep(50)
        }
    }

    private fun screen(): Bitmap = instrumentation.uiAutomation.takeScreenshot().copy(Bitmap.Config.ARGB_8888, false)

    /** Where the film's green is, or null where there is none: the widest run of it in any sampled row and column. */
    private fun picture(image: Bitmap): Rect? {
        fun green(x: Int, y: Int) = image.getPixel(x, y).let { c -> (c shr 8 and 255) > 110 && (c shr 16 and 255) < 90 && (c and 255) < 90 }
        var left = Int.MAX_VALUE; var top = Int.MAX_VALUE; var right = -1; var bottom = -1
        for (y in 0 until image.height step 3) for (x in 0 until image.width step 3) if (green(x, y)) {
            left = minOf(left, x); top = minOf(top, y); right = maxOf(right, x); bottom = maxOf(bottom, y)
        }
        return if (right < 0) null else Rect(left, top, right + 3, bottom + 3)
    }

    /** The picture once it has come to rest, the player's controls gone (they dim it, and are drawn over it). */
    private fun settled(step: String): Pair<Rect, Bitmap> {
        var last: Rect? = null
        val end = System.currentTimeMillis() + 15_000
        while (System.currentTimeMillis() < end) {
            Thread.sleep(700)
            val image = screen()
            val now = picture(image)
            if (now != null && now == last) return now to image
            last = now
        }
        throw AssertionError("$step: the picture did not come to rest, last $last")
    }

    private fun play(name: String) {
        instrumentation.runOnMainSync { app.play(items.getValue(name), resume = false) }
        until("$name to play") { app.playback?.let { it.entry?.item?.id == items[name] && it.state.value.status == PlayerStatus.PLAYING && it.state.value.positionMs > 400 } == true }
        Thread.sleep(4_500)
    }

    private fun check(name: String, shape: Float, windowboxed: Boolean, step: String) {
        val (seen, image) = settled(step)
        val (w, h) = image.width to image.height
        // A 16:9 frame fitted in the screen; of the windowboxed film, the half each way that is not its own bars.
        val fittedWidth = minOf(w.toFloat(), h * shape)
        val fittedHeight = fittedWidth / shape
        val part = if (windowboxed) 0.5f else 1f
        val expected = (fittedWidth * part).roundToInt() to (fittedHeight * part).roundToInt()
        android.util.Log.i("Geometry", "$step: on ${w}x$h seen ${seen.width()}x${seen.height()} at ${seen.left},${seen.top}, expected ${expected.first}x${expected.second}")
        val tolerance = 14
        assertTrue("$step ($name): seen $seen, expected ${expected.first}x${expected.second} on ${w}x$h", abs(seen.width() - expected.first) <= tolerance && abs(seen.height() - expected.second) <= tolerance)
        assertTrue("$step ($name): in the middle, $seen of ${w}x$h", abs(seen.centerX() - w / 2) <= tolerance && abs(seen.centerY() - h / 2) <= tolerance)
    }

    /** Every shape after every other kind, so that nothing of the last film's shape is left in the next one's. */
    @Test
    fun everyShapeAfterEveryOther() {
        assumeFalse("a television is not the report", app.platform.television)
        val order = listOf("wide", "scope", "portrait", "small", "anamorphic", "rotated", "academy", "windowboxed", "wide", "rotated", "small", "scope")
        for ((index, name) in order.withIndex()) {
            play(name)
            check(name, shapes.getValue(name), name == "windowboxed", "$index after ${order.getOrElse(index - 1) { "nothing" }}")
            instrumentation.runOnMainSync { app.playback!!.close() }
            until("closed") { app.playback == null }
        }
    }

    /** From the dock straight into the next film, and the dock and back. */
    @Test
    fun throughTheMiniPlayer() {
        assumeFalse("a television has no mini-player", app.platform.television)
        for (name in listOf("wide", "portrait", "scope", "small")) {
            play(name)
            instrumentation.runOnMainSync { app.playback!!.collapse() }
            until("the mini-player") { app.playback?.presentation == PlayerPresentation.MINI }
            Thread.sleep(1_200)
            instrumentation.runOnMainSync { app.playback!!.expand() }
            until("the whole player") { app.playback?.presentation == PlayerPresentation.FULL }
            Thread.sleep(4_500)
            check(name, shapes.getValue(name), false, "back from the dock")
            instrumentation.runOnMainSync { app.playback!!.collapse() }
            until("the mini-player") { app.playback?.presentation == PlayerPresentation.MINI }
        }
    }

    /** The screen turned while it plays, both ways, and the player's own fullscreen. */
    @Test
    fun asTheScreenTurns() {
        assumeFalse("a television does not turn", app.platform.television)
        for (name in listOf("wide", "portrait", "scope")) {
            play(name)
            check(name, shapes.getValue(name), false, "upright")
            instrumentation.runOnMainSync { app.dispatch(SemanticAction.FULLSCREEN) }
            Thread.sleep(5_500)
            check(name, shapes.getValue(name), false, "fullscreen")
            instrumentation.runOnMainSync { app.dispatch(SemanticAction.FULLSCREEN) }
            Thread.sleep(5_500)
            check(name, shapes.getValue(name), false, "upright again")
            instrumentation.runOnMainSync { app.playback!!.close() }
            until("closed") { app.playback == null }
        }
    }

    /** A picture that changes size on the way: each size fills the screen as the last did. */
    @Test
    fun aPictureThatChangesSize() {
        // The emulator's decoder never says that the size changed: it scales every frame into the first one's buffer.
        assumeFalse("an emulator's decoder", android.os.Build.HARDWARE in setOf("ranchu", "goldfish"))
        assumeFalse("a television is not the report", app.platform.television)
        play("changes")
        check("changes", 16f / 9f, false, "1280x720")
        until("the second size", 40_000) { (app.playback?.state?.value?.positionMs ?: 0) > 9_500 }
        check("changes", 16f / 9f, false, "640x360")
        until("the third size", 40_000) { (app.playback?.state?.value?.positionMs ?: 0) > 17_500 }
        check("changes", 4f / 3f, false, "960x720")
    }

    /** Choosing tracks says the film's tracks again: the shape stays what the decoder said it is. */
    @Test
    fun aRotatedFilmKeepsItsShapeWhenTracksAreChosen() {
        assumeFalse("a television is not the report", app.platform.television)
        play("rotated")
        check("rotated", shapes.getValue("rotated"), false, "before")
        val player = app.playback!!.javaClass.getDeclaredField("player").apply { isAccessible = true }.get(app.playback) as dev.reflux.core.playback.Player
        instrumentation.runOnMainSync { player.selectNoAudio() }
        Thread.sleep(6_000)
        check("rotated", shapes.getValue("rotated"), false, "after choosing tracks")
        assertEquals(PlayerStatus.PLAYING, app.playback?.state?.value?.status)
    }
}
