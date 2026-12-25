package dev.reflux.android

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.AudioManager
import android.os.SystemClock
import android.util.Log
import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.PlayerMenu
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The player by a remote alone on a real television (PLAY-21, PLAY-23, PLAY-24): a jump shown on the timeline, and the volume
 * through the lists. The media volume is put back as it was found.
 */
@RunWith(AndroidJUnit4::class)
class PlayerControlsOnTelevisionTest {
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
        assumeTrue("only on a television", context.packageManager.hasSystemFeature("android.software.leanback"))
        foundAt = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        foundMuted = audio.isStreamMute(AudioManager.STREAM_MUSIC)
        directory = File(context.filesDir, "walk-player-${System.nanoTime()}").also { it.mkdirs() }
        File(directory, "Long Red (2001)/Long.Red.2001.mp4").also { it.parentFile!!.mkdirs() }.outputStream().use { out ->
            instrumentation.context.assets.open("clip.mp4").use { it.copyTo(out) }
        }
        folder = DocumentTreeSource(FolderTree(directory), "test://walk-player", "Player walk")
        environment.library.addSource(folder, "test://walk-player")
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

    private fun key(code: Int, settle: Long = 450) {
        val at = SystemClock.uptimeMillis()
        for (action in intArrayOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) {
            instrumentation.uiAutomation.injectInputEvent(
                KeyEvent(at, SystemClock.uptimeMillis(), action, code, 0, 0, KeyCharacterMap.VIRTUAL_KEYBOARD, 0, 0, InputDevice.SOURCE_KEYBOARD), true,
            )
        }
        Thread.sleep(settle)
    }

    private fun shot(name: String) {
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return
        File(File(context.filesDir, "walks").also { it.mkdirs() }, "player-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun note(line: String) = Log.i("PlayerWalk", line)

    @Test
    fun aRemoteReachesTheVolumeAndAJumpIsShownWhereItLands() {
        val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        activity = started
        app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
        until("Home") { app.navigator.current == Destination.Home && app.profileGate == null }
        val film = environment.library.movies().first { it.item.title == "Long Red" }.item.id
        instrumentation.runOnMainSync { app.play(film) }
        until("the film to play") { app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 500 } == true }
        val session = assertNotNull(app.playback)

        val before = session.state.value.positionMs
        key(KeyEvent.KEYCODE_DPAD_RIGHT, 200)
        key(KeyEvent.KEYCODE_DPAD_RIGHT, 200)
        val jump = assertNotNull(session.seekJump, "a jump is shown")
        shot("jump")
        note("two presses of Right: ${jump.amountMs} ms, from $before to ${session.state.value.positionMs}")
        assertTrue(abs(jump.amountMs - 20_000) < 600, "two presses are twenty seconds: ${jump.amountMs}")
        until("where it was sent") { session.state.value.positionMs >= before + 19_000 }
        until("what it moved by to go", 3_000) { session.seekJump == null }

        val level = { audio.getStreamVolume(AudioManager.STREAM_MUSIC) }
        note("the volume: fixed ${audio.isVolumeFixed}, ${level()} of ${audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)}, muted ${audio.isStreamMute(AudioManager.STREAM_MUSIC)}")
        key(KeyEvent.KEYCODE_DPAD_DOWN)
        assertNotNull(session.menu, "Down opens the lists")
        if (PlayerMenu.VOLUME !in session.menus()) {
            // Not offered: then the device must really ignore a change, as one on HDMI does.
            val was = level()
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, if (was > 0) was - 1 else 1, 0)
            note("no Volume list: asked for a change from $was, the device is at ${level()}")
            shot("lists")
            assertEquals(was, level(), "a volume that can be changed is offered")
            key(KeyEvent.KEYCODE_BACK)
            return
        }
        for (step in 1..6) if (session.menu != PlayerMenu.VOLUME) key(KeyEvent.KEYCODE_DPAD_RIGHT)
        assertEquals(PlayerMenu.VOLUME, session.menu)
        shot("volume")
        key(KeyEvent.KEYCODE_DPAD_DOWN)
        val loud = level()
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        val quieter = level()
        note("Quieter: $loud to $quieter")
        assertTrue(quieter < loud || loud == 0, "quieter: $loud to $quieter")
        key(KeyEvent.KEYCODE_DPAD_UP)
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        note("Louder: $quieter to ${level()}")
        assertTrue(level() > quieter, "louder: $quieter to ${level()}")
        key(KeyEvent.KEYCODE_DPAD_DOWN)
        key(KeyEvent.KEYCODE_DPAD_DOWN)
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        note("Mute: ${audio.isStreamMute(AudioManager.STREAM_MUSIC)}")
        assertTrue(audio.isStreamMute(AudioManager.STREAM_MUSIC), "muted")
        shot("muted")
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        assertTrue(!audio.isStreamMute(AudioManager.STREAM_MUSIC), "and back")
        key(KeyEvent.KEYCODE_BACK)
        assertNull(session.menu)
        assertEquals(PlayerStatus.PLAYING, session.state.value.status, "the film never stopped")
    }
}
