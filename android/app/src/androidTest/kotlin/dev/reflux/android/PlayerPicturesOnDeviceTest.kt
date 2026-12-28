package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.util.Log
import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.PlaybackSession
import dev.reflux.ui.state.PlayerMenu
import dev.reflux.ui.state.PlayerPresentation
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
 * The player as the device draws it, with as much in its lists as a film can bring: the bar, every list, a long one scrolled, the hold and
 * the mini-player, by touch where there is one and by the remote on a television. The pictures are the system's own, in
 * `/data/local/tmp/reflux-player-*.png`, to be looked at; what can be told without looking is asserted. The film is one of its own, removed
 * afterwards, and it plays without sound.
 */
@RunWith(AndroidJUnit4::class)
class PlayerPicturesOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private val television get() = context.packageManager.hasSystemFeature("android.software.leanback")
    private lateinit var directory: File
    private lateinit var folder: DocumentTreeSource
    private lateinit var activity: Activity
    private lateinit var app: AppState

    @Before
    fun setUp() {
        directory = File(context.filesDir, "pictures-${System.nanoTime()}").also { it.mkdirs() }
        File(directory, "Many Lists (2021)/Many.Lists.2021.mkv").also { it.parentFile!!.mkdirs() }.outputStream().use { out ->
            instrumentation.context.assets.open("many-lists.mkv").use { it.copyTo(out) }
        }
        folder = DocumentTreeSource(FolderTree(directory), "test://pictures", "Pictures")
        environment.library.addSource(folder, "test://pictures")
        environment.registry.register(folder)
        runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
        activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(activity) as AppState
    }

    @After
    fun tearDown() {
        runCatching {
            instrumentation.runOnMainSync { app.playback?.close() }
            until("the engine to be let go") { app.playback == null }
            instrumentation.runOnMainSync { activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED; activity.finish() }
        }
        environment.library.removeSource(folder.descriptor.id)
        directory.deleteRecursively()
    }

    private fun until(what: String, timeoutMs: Long = 20_000, condition: () -> Boolean) {
        val end = SystemClock.uptimeMillis() + timeoutMs
        while (!condition()) {
            if (SystemClock.uptimeMillis() > end) throw AssertionError("Timed out waiting for $what")
            Thread.sleep(40)
        }
    }

    private fun shot(name: String) {
        val output = instrumentation.uiAutomation.executeShellCommand("screencap -p /data/local/tmp/reflux-player-$name.png")
        ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
    }

    private fun touch(action: Int, x: Float, y: Float, down: Long) {
        val finger = arrayOf(MotionEvent.PointerProperties().apply { id = 0; toolType = MotionEvent.TOOL_TYPE_FINGER })
        val where = arrayOf(MotionEvent.PointerCoords().apply { this.x = x; this.y = y; pressure = 1f; size = 1f })
        val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, 1, finger, where, 0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0)
        instrumentation.uiAutomation.injectInputEvent(event, true)
        event.recycle()
    }

    private fun swipeUp(x: Float, from: Float, to: Float) {
        val down = SystemClock.uptimeMillis()
        touch(MotionEvent.ACTION_DOWN, x, from, down)
        for (step in 1..12) { touch(MotionEvent.ACTION_MOVE, x, from + (to - from) * step / 12, down); Thread.sleep(16) }
        touch(MotionEvent.ACTION_UP, x, to, down)
    }

    private fun key(action: Int, code: Int, at: Long) {
        instrumentation.uiAutomation.injectInputEvent(
            KeyEvent(at, SystemClock.uptimeMillis(), action, code, 0, 0, KeyCharacterMap.VIRTUAL_KEYBOARD, 0, 0, InputDevice.SOURCE_KEYBOARD), true,
        )
    }

    private fun press(code: Int) {
        val at = SystemClock.uptimeMillis()
        key(KeyEvent.ACTION_DOWN, code, at)
        key(KeyEvent.ACTION_UP, code, at)
        Thread.sleep(250)
    }

    private fun play(): PlaybackSession {
        until("Home") { app.profileGate == null && app.revision > 0 }
        val film = environment.library.movies().first { it.item.title == "Many Lists" }.item.id
        instrumentation.runOnMainSync { app.play(film) }
        until("the film to play") { app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 500 } == true }
        return assertNotNull(app.playback).also { session ->
            // The engine alone: the player's own Mute is the device's on a phone, and would outlast this.
            val engine = PlaybackSession::class.java.getDeclaredField("player").apply { isAccessible = true }.get(session) as dev.reflux.core.playback.Player
            instrumentation.runOnMainSync { engine.setMuted(true) }
            assertEquals(40, session.state.value.chapters.size, "chapters")
        }
    }

    private fun wide(sideways: Boolean) {
        instrumentation.runOnMainSync { activity.requestedOrientation = if (sideways) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
        until("the screen to turn") { activity.window.decorView.let { (it.width > it.height) == sideways } }
        Thread.sleep(900)
    }

    @Test
    fun byTouch() {
        if (television) return
        val session = play()
        for (sideways in listOf(true, false)) {
            wide(sideways)
            val name = if (sideways) "wide" else "tall"
            val view = activity.window.decorView
            instrumentation.runOnMainSync { app.onSignal(dev.reflux.core.input.InputSignal.Touch); session.touch() }
            Thread.sleep(600)
            shot("$name-bar")
            for (menu in listOf(PlayerMenu.CHAPTERS, PlayerMenu.SUBTITLES, PlayerMenu.SPEED, PlayerMenu.ADVANCED)) {
                instrumentation.runOnMainSync { if (session.menu != menu) session.toggleMenu(menu) }
                Thread.sleep(600)
                shot("$name-${menu.name.lowercase()}")
                if (menu == PlayerMenu.CHAPTERS) {
                    val before = session.state.value.positionMs
                    val density = view.resources.displayMetrics.density
                    // Inside the panel, which stands at the right above the bar.
                    val x = view.width - 150 * density
                    swipeUp(x, view.height - 190 * density, view.height - 290 * density)
                    Thread.sleep(700)
                    shot("$name-chapters-scrolled")
                    assertEquals(PlayerMenu.CHAPTERS, session.menu, "a list that is scrolled changes no tab and stays open")
                    assertTrue(session.state.value.positionMs - before in 0..4_000, "and goes to no chapter")
                }
            }
            instrumentation.runOnMainSync { session.closeMenu() }
            Thread.sleep(300)
            val down = SystemClock.uptimeMillis()
            touch(MotionEvent.ACTION_DOWN, view.width * 0.25f, view.height * 0.4f, down)
            Thread.sleep(1_100)
            shot("$name-hold")
            assertTrue(session.boosted && session.state.value.speed == 2.0, "held, it plays at double speed")
            touch(MotionEvent.ACTION_UP, view.width * 0.25f, view.height * 0.4f, down)
            until("the speed to come back", 3_000) { !session.boosted && session.state.value.speed == 1.0 }
        }
        instrumentation.runOnMainSync { session.collapse() }
        Thread.sleep(900)
        shot("mini")
        assertEquals(PlayerPresentation.MINI, session.presentation)
    }

    @Test
    fun byTheRemote() {
        if (!television) return
        val session = play()
        press(KeyEvent.KEYCODE_DPAD_UP)
        Thread.sleep(400)
        shot("tv-bar")
        press(KeyEvent.KEYCODE_DPAD_DOWN)
        until("a list") { session.menu != null }
        // The tabs do not go round: from the first of them.
        repeat(6) { press(KeyEvent.KEYCODE_DPAD_LEFT) }
        val seen = mutableListOf<PlayerMenu>()
        while (session.menu !in seen) {
            val menu = assertNotNull(session.menu)
            seen += menu
            Thread.sleep(400)
            shot("tv-${menu.name.lowercase()}")
            if (menu == PlayerMenu.CHAPTERS) {
                val before = session.state.value.positionMs
                repeat(14) { press(KeyEvent.KEYCODE_DPAD_DOWN) }
                Thread.sleep(400)
                shot("tv-chapters-scrolled")
                assertEquals(PlayerMenu.CHAPTERS, session.menu)
                assertTrue(session.state.value.positionMs - before < 12_000, "walking down a list goes nowhere in the film")
                instrumentation.runOnMainSync { if (session.menu != PlayerMenu.CHAPTERS) session.toggleMenu(PlayerMenu.CHAPTERS) }
                repeat(16) { press(KeyEvent.KEYCODE_DPAD_UP) }
            }
            if (session.menu == null) press(KeyEvent.KEYCODE_DPAD_DOWN)
            press(KeyEvent.KEYCODE_DPAD_RIGHT)
            Log.i("PlayerPictures", "after $menu comes ${session.menu}")
        }
        Log.i("PlayerPictures", "lists by the remote: $seen")
        assertTrue(seen.containsAll(listOf(PlayerMenu.CHAPTERS, PlayerMenu.SUBTITLES, PlayerMenu.SPEED, PlayerMenu.ADVANCED)), "every list: $seen")
        press(KeyEvent.KEYCODE_BACK)
        assertEquals(null, session.menu)
        val at = SystemClock.uptimeMillis()
        key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_CENTER, at)
        Thread.sleep(1_100)
        shot("tv-hold")
        assertTrue(session.boosted, "OK held is double speed")
        key(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_CENTER, at)
        until("the speed to come back", 3_000) { !session.boosted && session.state.value.speed == 1.0 }
    }
}
