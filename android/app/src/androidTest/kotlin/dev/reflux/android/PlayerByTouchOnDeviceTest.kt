package dev.reflux.android

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.media.AudioManager
import android.os.SystemClock
import android.util.Log
import android.view.InputDevice
import android.view.MotionEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The player by a finger on a real phone or tablet (PLAY-18, PLAY-20, PLAY-22, PLAY-23): the volume along the right half, the hold
 * for double speed, and a double tap's jump. The fingers are the system's own events, sent to the window in front. The media volume
 * is put back as it was found.
 */
@RunWith(AndroidJUnit4::class)
class PlayerByTouchOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private val audio by lazy { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    private lateinit var directory: File
    private lateinit var folder: DocumentTreeSource
    private lateinit var app: AppState
    private var activity: Activity? = null
    private var foundAt = 0
    private var foundMuted = false

    @Before
    fun setUp() {
        assumeFalse("a television has no touch", context.packageManager.hasSystemFeature("android.software.leanback"))
        foundAt = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        foundMuted = audio.isStreamMute(AudioManager.STREAM_MUSIC)
        directory = File(context.filesDir, "walk-touch-${System.nanoTime()}").also { it.mkdirs() }
        File(directory, "Long Blue (2001)/Long.Blue.2001.mp4").also { it.parentFile!!.mkdirs() }.outputStream().use { out ->
            instrumentation.context.assets.open("clip.mp4").use { it.copyTo(out) }
        }
        folder = DocumentTreeSource(FolderTree(directory), "test://walk-touch", "Touch walk")
        environment.library.addSource(folder, "test://walk-touch")
        environment.registry.register(folder)
        runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
    }

    @After
    fun tearDown() {
        if (!::folder.isInitialized) return
        runCatching { instrumentation.runOnMainSync { activity?.finish() } }
        runCatching { environment.library.removeSource(folder.descriptor.id) }
        directory.deleteRecursively()
        audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, if (foundMuted) AudioManager.ADJUST_MUTE else AudioManager.ADJUST_UNMUTE, 0)
        if (!foundMuted) audio.setStreamVolume(AudioManager.STREAM_MUSIC, foundAt, 0)
    }

    private fun until(what: String, timeoutMs: Long = 20_000, condition: () -> Boolean) {
        val end = SystemClock.uptimeMillis() + timeoutMs
        while (!condition()) {
            if (SystemClock.uptimeMillis() > end) {
                shot("timeout")
                throw AssertionError("Timed out waiting for $what")
            }
            Thread.sleep(40)
        }
    }

    private fun send(action: Int, x: Float, y: Float, down: Long) {
        // Said to be a finger: the short form of obtain() leaves that open, and the gestures are a finger's alone.
        val finger = arrayOf(MotionEvent.PointerProperties().apply { id = 0; toolType = MotionEvent.TOOL_TYPE_FINGER })
        val where = arrayOf(MotionEvent.PointerCoords().apply { this.x = x; this.y = y; pressure = 1f; size = 1f })
        val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, 1, finger, where, 0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0)
        instrumentation.uiAutomation.injectInputEvent(event, true)
        event.recycle()
    }

    /** A finger down at ([x], [y]), [then] while it is down, and lifted where it is. */
    private fun finger(x: Float, y: Float, then: (moveTo: (Float, Float) -> Unit) -> Unit) {
        val down = SystemClock.uptimeMillis()
        var atX = x
        var atY = y
        send(MotionEvent.ACTION_DOWN, x, y, down)
        try {
            then { toX, toY ->
                val fromX = atX
                val fromY = atY
                for (step in 1..12) {
                    atX = fromX + (toX - fromX) * step / 12
                    atY = fromY + (toY - fromY) * step / 12
                    send(MotionEvent.ACTION_MOVE, atX, atY, down)
                    Thread.sleep(16)
                }
            }
        } finally {
            send(MotionEvent.ACTION_UP, atX, atY, down)
        }
    }

    private fun tap(x: Float, y: Float) = finger(x, y) { Thread.sleep(30) }

    private fun shot(name: String) {
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return
        File(File(context.filesDir, "walks").also { it.mkdirs() }, "touch-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun note(line: String) = Log.i("TouchWalk", line)

    private fun play() = run {
        val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        activity = started
        app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
        until("Home") { app.navigator.current == Destination.Home && app.profileGate == null }
        val film = environment.library.movies().first { it.item.title == "Long Blue" }.item.id
        instrumentation.runOnMainSync { app.play(film) }
        until("the film to play") { app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 500 } == true }
        assertNotNull(app.playback)
    }

    @Test
    fun theVolumeTheHoldAndTheJumpByFinger() {
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC) / 3, 0)
        val session = play()
        val view = activity!!.window.decorView
        val width = view.width.toFloat()
        val height = view.height.toFloat()
        fun level() = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        fun status() = session.state.value.status
        val right = width * 0.75f
        Thread.sleep(1_000)
        shot("controls")

        // The volume: up on the right half, and down again; the picture goes on playing.
        val before = level()
        finger(right, height * 0.6f) { move -> move(right, height * 0.4f); shot("volume") }
        val louder = level()
        note("volume, up on the right: $before to $louder of ${audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)}")
        assertTrue(louder > before, "up is louder: $before to $louder")
        Thread.sleep(400)
        finger(right, height * 0.4f) { move -> move(right, height * 0.6f) }
        note("volume, down on the right: $louder to ${level()}")
        assertTrue(level() < louder, "down is quieter: $louder to ${level()}")
        assertEquals(PlayerStatus.PLAYING, status(), "a volume drag is no tap")

        // What is not the volume: the left half, sideways, from the top's edge, a tap.
        Thread.sleep(400)
        val still = level()
        finger(width * 0.25f, height * 0.6f) { move -> move(width * 0.25f, height * 0.4f) }
        finger(width * 0.6f, height * 0.5f) { move -> move(width * 0.85f, height * 0.5f) }
        finger(right, 6f) { move -> move(right, height * 0.12f) }
        tap(right, height * 0.45f)
        Thread.sleep(600)
        assertEquals(still, level(), "the left half, sideways, the top edge and a tap leave the volume")
        // The top edge is the system's: whatever it showed is put away before going on.
        shell("cmd statusbar collapse")
        Thread.sleep(700)

        // Held: twice the speed, measured by the film's own clock, and the speed there was afterwards.
        for (speed in listOf(1.0, 1.25)) {
            instrumentation.runOnMainSync { session.setSpeed(speed) }
            until("$speed") { session.state.value.speed == speed && status() == PlayerStatus.PLAYING }
            finger(width * 0.4f, height * 0.45f) {
                until("the hold", 2_000) { session.boosted && session.state.value.speed == 2.0 }
                Thread.sleep(500)
                val at = session.state.value.positionMs
                val since = SystemClock.uptimeMillis()
                Thread.sleep(3_000)
                val rate = (session.state.value.positionMs - at).toDouble() / (SystemClock.uptimeMillis() - since)
                note("held at $speed: the film went on at %.2f".format(java.util.Locale.ROOT, rate))
                shot("held-$speed")
                assertTrue(rate in 1.7..2.3, "twice the speed, not $rate")
            }
            until("the speed there was, $speed", 2_000) { !session.boosted && session.state.value.speed == speed }
            assertEquals(PlayerStatus.PLAYING, status(), "a hold is no tap")
        }
        instrumentation.runOnMainSync { session.setSpeed(1.0) }
        Thread.sleep(500)

        // A double tap at the right is ten seconds on, and says so.
        val from = session.state.value.positionMs
        tap(width * 0.85f, height * 0.45f)
        Thread.sleep(60)
        tap(width * 0.85f, height * 0.45f)
        until("the jump to be shown", 2_000) { session.seekJump != null }
        val jump = assertNotNull(session.seekJump)
        shot("jump")
        note("a double tap at the right: ${jump.amountMs} ms")
        assertTrue(abs(jump.amountMs - 10_000) < 600, "ten seconds: ${jump.amountMs}")
        until("where it was sent") { session.state.value.positionMs >= from + 9_000 }
        until("the sign to go", 3_000) { session.seekJump == null }
        assertEquals(still, level(), "and the volume is where it was")
    }

    @Test
    fun theControlsStandUprightAndOnTheirSide() {
        val session = play()
        try {
            for ((name, wanted) in listOf("upright" to ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, "on-its-side" to ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)) {
                val shown = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }
                instrumentation.runOnMainSync { activity!!.requestedOrientation = wanted }
                Thread.sleep(2_500)
                assertNotNull(shown.get(activity))
                val view = activity!!.window.decorView
                note("$name: ${view.width} x ${view.height}")
                tap(view.width * 0.3f, view.height * 0.4f)
                Thread.sleep(700)
                shot(name)
                Thread.sleep(400)
                assertTrue(session.state.value.status in setOf(PlayerStatus.PLAYING, PlayerStatus.PAUSED), "the film is still there, $name")
            }
        } finally {
            instrumentation.runOnMainSync { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
        }
    }
}
