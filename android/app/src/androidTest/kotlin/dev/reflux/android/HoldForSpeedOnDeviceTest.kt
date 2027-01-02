package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.util.Log
import android.view.InputDevice
import android.view.KeyEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.PlayerPresentation
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.Executors
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Double speed held by a key, a remote's OK and a controller's right trigger, on a real device (B-375). The keys are the system's
 * own events, sent to the window in front, with the repeats a held key makes; they are not a remote's radio. The controller is one
 * the kernel is made to believe in (Android's `uinput` tool), with a trigger that is an axis and no button, and it can be unplugged.
 */
@RunWith(AndroidJUnit4::class)
class HoldForSpeedOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private val television get() = context.packageManager.hasSystemFeature("android.software.leanback")
    private lateinit var directory: File
    private lateinit var folder: DocumentTreeSource
    private lateinit var app: AppState
    private var activity: Activity? = null

    /** Some phones answer for an event only after seconds: sent from a thread of its own, nothing here waits for that. */
    private val sending = Executors.newSingleThreadExecutor()

    @Before
    fun setUp() {
        directory = File(context.filesDir, "walk-hold-${System.nanoTime()}").also { it.mkdirs() }
        File(directory, "Long Hold (2001)/Long.Hold.2001.mp4").also { it.parentFile!!.mkdirs() }.outputStream().use { out ->
            instrumentation.context.assets.open("clip.mp4").use { it.copyTo(out) }
        }
        folder = DocumentTreeSource(FolderTree(directory), "test://walk-hold", "Hold walk")
        environment.library.addSource(folder, "test://walk-hold")
        environment.registry.register(folder)
        runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
        val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        activity = started
        app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
        until("Home") { app.navigator.current == Destination.Home && app.profileGate == null }
        val film = environment.library.movies().first { it.item.title == "Long Hold" }.item.id
        ui { app.play(film) }
        until("the film to play") { app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 500 } == true }
        // The last test's place in the same film is remembered: from there its end can come in the middle of this one.
        note("begins at ${state.positionMs} ms")
        ui { session.seekTo(0) }
        until("the beginning") { state.status == PlayerStatus.PLAYING && state.positionMs in 300..5_000 }
        // The first key after a finger only ends Android's touch mode, and no application hears of it.
        instrumentation.setInTouchMode(false)
    }

    @After
    fun tearDown() {
        sending.shutdownNow()
        runCatching { ui { app.playback?.close() } }
        runCatching { ui { activity?.finish() } }
        if (::folder.isInitialized) runCatching { environment.library.removeSource(folder.descriptor.id) }
        directory.deleteRecursively()
    }

    private fun ui(block: () -> Unit) = instrumentation.runOnMainSync(block)
    private val session get() = assertNotNull(app.playback)
    private val state get() = session.state.value
    private fun note(line: String) = Log.i("HoldWalk", line)

    private fun until(what: String, timeoutMs: Long = 20_000, condition: () -> Boolean): Long {
        val from = SystemClock.uptimeMillis()
        while (!condition()) {
            if (SystemClock.uptimeMillis() > from + timeoutMs) throw AssertionError("Timed out waiting for $what (${app.playback?.state?.value?.run { "$status at $speed" }}, held ${app.playback?.boosted})")
            Thread.sleep(5)
        }
        return SystemClock.uptimeMillis() - from
    }

    private fun send(action: Int, code: Int, down: Long, repeat: Int = 0) {
        val source = if (code == KeyEvent.KEYCODE_BUTTON_R2) InputDevice.SOURCE_GAMEPAD else InputDevice.SOURCE_KEYBOARD
        val event = KeyEvent(down, SystemClock.uptimeMillis(), action, code, repeat, 0, -1, 0, KeyEvent.FLAG_FROM_SYSTEM, source)
        sending.execute { instrumentation.uiAutomation.injectInputEvent(event, false) }
    }

    /** Holds [code] with the system's repeats while [meanwhile] runs, and lets it go. */
    private fun holding(code: Int, meanwhile: () -> Unit) {
        val down = SystemClock.uptimeMillis()
        send(KeyEvent.ACTION_DOWN, code, down)
        val repeats = kotlin.concurrent.thread {
            var count = 1
            try {
                Thread.sleep(400)
                while (true) { send(KeyEvent.ACTION_DOWN, code, down, count++); Thread.sleep(50) }
            } catch (_: InterruptedException) {
            }
        }
        try {
            meanwhile()
        } finally {
            repeats.interrupt()
            repeats.join()
            send(KeyEvent.ACTION_UP, code, down)
        }
    }

    private fun press(code: Int) = SystemClock.uptimeMillis().let { down -> send(KeyEvent.ACTION_DOWN, code, down); Thread.sleep(70); send(KeyEvent.ACTION_UP, code, down) }

    private fun setUp(speed: Double, playing: Boolean) {
        // A film that waits for data for a moment is neither: play or pause would be the wrong way round.
        until("it plays or is paused") { state.status == PlayerStatus.PLAYING || state.status == PlayerStatus.PAUSED }
        ui { session.setSpeed(speed); if (playing != (state.status == PlayerStatus.PLAYING)) session.handle(dev.reflux.core.input.SemanticAction.PLAY_PAUSE) }
        until("$speed, playing $playing") { state.speed == speed && state.status == (if (playing) PlayerStatus.PLAYING else PlayerStatus.PAUSED) }
        Thread.sleep(700)
    }

    /** The film's clock against the device's, from one report of its position to another: between two it stands still here. */
    private fun rate(): Double {
        fun reported(): Pair<Long, Long> = state.positionMs.let { before -> until("a position", 3_000) { state.positionMs != before }; state.positionMs to SystemClock.uptimeMillis() }
        Thread.sleep(500)
        val (at, since) = reported()
        Thread.sleep(2_500)
        val (then, now) = reported()
        return (then - at).toDouble() / (now - since)
    }

    /** Held at every speed and from a pause: twice the speed by the film's own clock, and then what there was. */
    private fun holdsAndGivesBack(name: String, hold: (meanwhile: () -> Unit) -> Unit) {
        for (playing in listOf(true, false)) for (speed in listOf(1.0, 1.25)) {
            setUp(speed, playing)
            var on = 0L
            hold {
                on = until("$name: double speed", 3_000) { session.boosted && state.speed == 2.0 && state.status == PlayerStatus.PLAYING }
                val rate = rate()
                note("$name from $speed, playing $playing: on after $on ms, went on at %.2f".format(java.util.Locale.ROOT, rate))
                assertTrue(rate in 1.7..2.3, "$name: twice the speed, not $rate")
                assertFalse(session.controlsShown, "$name: the controls are away")
            }
            val was = if (playing) PlayerStatus.PLAYING else PlayerStatus.PAUSED
            val off = until("$name: what there was", 3_000) { !session.boosted && state.speed == speed && state.status == was }
            note("$name let go: back after $off ms")
            Thread.sleep(700)
            assertEquals(was, state.status, "$name: letting go was no press")
            assertEquals(speed, state.speed, name)
        }
    }

    @Test
    fun aKeyIsPressedOrHeld() {
        for ((name, code) in listOf("OK" to KeyEvent.KEYCODE_DPAD_CENTER, "Space" to KeyEvent.KEYCODE_SPACE)) {
            setUp(1.0, true)
            press(code)
            until("$name pauses", 3_000) { state.status == PlayerStatus.PAUSED }
            Thread.sleep(500)
            press(code)
            until("$name plays", 3_000) { state.status == PlayerStatus.PLAYING }
            assertEquals(1.0, state.speed)
            holdsAndGivesBack(name) { holding(code, it) }
        }
    }

    /** Whether the timeline of a hold is on the screen: what a screen reader would be given of it. */
    private fun saysSo(): Boolean = "Playing at double speed" in said()

    private fun said(): List<String> {
        val found = mutableListOf<String>()
        fun walk(node: android.view.accessibility.AccessibilityNodeInfo?) {
            node ?: return
            node.contentDescription?.let { found += it.toString() }
            for (index in 0 until node.childCount) walk(node.getChild(index))
        }
        walk(instrumentation.uiAutomation.rootInActiveWindow)
        return found
    }

    private fun picture(name: String) {
        val shot = instrumentation.uiAutomation.takeScreenshot() ?: return
        File(context.getExternalFilesDir(null), "walks").also { it.mkdirs() }.resolve("$name.png").outputStream().use { shot.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, it) }
    }

    private fun finger(meanwhile: () -> Unit) {
        val down = SystemClock.uptimeMillis()
        val view = activity!!.window.decorView
        fun touch(action: Int) {
            // Said to be a finger: a touch of no kind is taken for a mouse.
            val finger = android.view.MotionEvent.PointerProperties().apply { id = 0; toolType = android.view.MotionEvent.TOOL_TYPE_FINGER }
            val at = android.view.MotionEvent.PointerCoords().apply { x = view.width * 0.4f; y = view.height * 0.4f; pressure = 1f; size = 1f }
            val event = android.view.MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, 1, arrayOf(finger), arrayOf(at), 0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0)
            sending.execute { instrumentation.uiAutomation.injectInputEvent(event, false) }
        }
        touch(android.view.MotionEvent.ACTION_DOWN)
        try {
            meanwhile()
        } finally {
            touch(android.view.MotionEvent.ACTION_UP)
        }
    }

    /** Held on, the timeline leaves the picture and the speed stays; what was up before is up again after (B-393). */
    @Test
    fun aLongHoldClearsThePicture() {
        val inputs = listOfNotNull<Pair<String, (() -> Unit) -> Unit>>(
            "OK" to { holding(KeyEvent.KEYCODE_DPAD_CENTER, it) }, "Space" to { holding(KeyEvent.KEYCODE_SPACE, it) }, "R2" to { holding(KeyEvent.KEYCODE_BUTTON_R2, it) },
            ("touch" to ::finger).takeIf { !television },
        )
        for ((name, hold) in inputs) for (controls in listOf(false, true)) {
            if (state.positionMs > 30_000) ui { session.seekTo(1_000) }
            setUp(1.0, true)
            if (controls) ui { session.touch() } else until("$name: the controls away", 8_000) { !session.controlsShown }
            Thread.sleep(300)
            assertEquals(controls, session.controlsShown, name)
            val seen = java.util.Collections.synchronizedList(ArrayList<String>())
            val from = SystemClock.uptimeMillis()
            val watch = kotlin.concurrent.thread {
                try {
                    while (true) { "${state.status} ${state.speed} held ${session.boosted} by ${app.input.modality}".let { if (seen.lastOrNull()?.substringAfter(": ") != it) seen += "${SystemClock.uptimeMillis() - from}: $it" }; Thread.sleep(2) }
                } catch (_: InterruptedException) {
                }
            }
            hold {
                runCatching { until("$name: double speed", 3_000) { session.boosted && state.speed == 2.0 } }
                    .onFailure { picture("hold-$name-nothing"); note("$name: by ${app.input.modality}, menu ${session.menu}, ${session.presentation}, $seen"); watch.interrupt(); throw it }
                watch.interrupt()
                val since = SystemClock.uptimeMillis()
                runCatching { until("$name: its timeline", 2_000) { saysSo() } }.onFailure { picture("hold-$name-missing"); note("$name says ${said()}"); throw it }
                if (!controls) picture("hold-$name-begins")
                until("$name: the bare picture", 5_000) { !saysSo() }
                val gone = SystemClock.uptimeMillis() - since
                assertTrue(gone in 2_000..3_900, "$name: for two to three seconds, not $gone ms")
                val rate = rate()
                if (!controls) picture("hold-$name-goes-on")
                assertTrue(session.boosted && state.speed == 2.0 && !saysSo() && !session.controlsShown, "$name: still held")
                assertTrue(rate in 1.7..2.3, "$name: twice the speed, not $rate")
                note("$name, controls $controls: timeline gone after $gone ms, went on at %.2f".format(java.util.Locale.ROOT, rate))
            }
            val off = until("$name: its own speed", 3_000) { !session.boosted && state.speed == 1.0 }
            Thread.sleep(400)
            assertEquals(controls, session.controlsShown, "$name: what was up, and nothing else")
            assertEquals(PlayerStatus.PLAYING, state.status, "$name: letting go was no press")
            note("$name let go: back after $off ms")
        }
    }

    /** A trigger that is a button, as many controllers report it. */
    @Test
    fun aTriggersButtonIsHeld() = holdsAndGivesBack("R2") { holding(KeyEvent.KEYCODE_BUTTON_R2, it) }

    @Test
    fun whatCutsAHoldShort() {
        val page = app.navigator.current
        // Into the mini-player with OK still down: the page takes neither its repeats nor its release.
        setUp(1.0, true)
        holding(KeyEvent.KEYCODE_DPAD_CENTER) {
            until("double speed", 3_000) { session.boosted }
            ui { session.collapse() }
            Thread.sleep(1_200)
        }
        Thread.sleep(700)
        if (session.presentation == PlayerPresentation.MINI) {
            assertEquals(page, app.navigator.current, "nothing was opened")
            assertEquals(null, app.quickView)
            assertEquals(1.0, state.speed)
            assertEquals(PlayerStatus.PLAYING, state.status)
            note("into the mini-player: nothing pressed")
            ui { session.expand() }
            until("the full player") { app.watching != null }
        }
        if (television) return
        // The system's own window takes the input, and the release never comes here.
        setUp(1.25, true)
        holding(KeyEvent.KEYCODE_SPACE) {
            until("double speed", 3_000) { session.boosted }
            shell("cmd statusbar expand-notifications")
            until("the focus lost: what there was", 5_000) { !session.boosted && state.speed == 1.25 }
        }
        shell("cmd statusbar collapse")
        until("the window back") { activity!!.hasWindowFocus() }
        Thread.sleep(700)
        assertEquals(1.25, state.speed)
        assertEquals(PlayerStatus.PLAYING, state.status)
        note("the notifications over it: over")
    }

    private fun shell(command: String) = ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command)).use { it.readBytes().decodeToString() }

    @Test
    fun anAnalogueTriggerIsPulledTremblesAndIsUnplugged() {
        assumeTrue("the kernel's virtual devices", Build.VERSION.SDK_INT >= 31 && shell("ls /system/bin/uinput").trim() == "/system/bin/uinput")
        val (says, asks) = instrumentation.uiAutomation.executeShellCommandRw("uinput -").let { it[0] to it[1] }
        val to = ParcelFileDescriptor.AutoCloseOutputStream(asks)
        fun say(line: String) = run { to.write((line + "\n").toByteArray()); to.flush() }
        fun axis(code: Int, from: Int, until: Int) = """{"code":$code,"info":{"value":${if (from < 0) 0 else from},"minimum":$from,"maximum":$until,"fuzz":0,"flat":0,"resolution":0}}"""
        // An Xbox controller over Bluetooth: its right trigger is the "gas" axis, and there is no button for it.
        say(
            """{"id":1,"command":"register","name":"Reflux test controller","vid":1118,"pid":765,"bus":"bluetooth","configuration":[{"type":100,"data":[1,3]},""" +
                """{"type":101,"data":[304,305,307,308,310,311,314,315,316,317,318]},{"type":103,"data":[0,1,2,5,9,10,16,17]}],"abs_info":[""" +
                listOf(axis(0, -32768, 32767), axis(1, -32768, 32767), axis(2, -32768, 32767), axis(5, -32768, 32767), axis(9, 0, 1023), axis(10, 0, 1023), axis(16, -1, 1), axis(17, -1, 1)).joinToString(",") + "]}",
        )
        fun pull(value: Int) = say("""{"id":1,"command":"inject","events":[3,9,$value,0,0,0]}""")
        fun there() = InputDevice.getDeviceIds().map { InputDevice.getDevice(it) }.firstOrNull { it?.name == "Reflux test controller" }
        try {
            until("the controller", 10_000) { there() != null }
            Thread.sleep(1_500)
            note("RT: a button for it ${there()!!.hasKeys(KeyEvent.KEYCODE_BUTTON_R2)[0]}, sources ${Integer.toHexString(there()!!.sources)}")
            holdsAndGivesBack("RT") { meanwhile -> pull(1_000); try { meanwhile() } finally { pull(0) } }

            // Touched and trembling about where it begins and ends: one hold.
            setUp(1.0, true)
            val changes = ArrayList<Boolean>()
            val watch = kotlin.concurrent.thread { try { while (true) { session.boosted.let { if (changes.lastOrNull() != it) changes += it }; Thread.sleep(2) } } catch (_: InterruptedException) { } }
            for (value in listOf(100, 300, 390, 380, 395)) { pull(value); Thread.sleep(120) }
            assertFalse(session.boosted, "touched, not pulled")
            repeat(12) { pull(415); Thread.sleep(60); pull(395); Thread.sleep(60) }
            assertTrue(session.boosted)
            repeat(12) { pull(262); Thread.sleep(60); pull(280); Thread.sleep(60) }
            assertTrue(session.boosted)
            pull(240)
            until("let go", 3_000) { !session.boosted }
            Thread.sleep(500)
            watch.interrupt(); watch.join()
            note("trembling: $changes")
            assertEquals(listOf(false, true, false), changes)

            // A flick is nothing.
            pull(1_000); Thread.sleep(60); pull(0)
            Thread.sleep(700)
            assertEquals(1.0, state.speed)
            assertEquals(PlayerStatus.PLAYING, state.status)

            // Unplugged while it is held.
            setUp(1.25, false)
            pull(1_000)
            until("double speed", 3_000) { session.boosted && state.status == PlayerStatus.PLAYING }
        } finally {
            to.close()
            ParcelFileDescriptor.AutoCloseInputStream(says).close()
        }
        until("the controller gone", 10_000) { there() == null }
        val off = until("what there was", 3_000) { !session.boosted && state.speed == 1.25 && state.status == PlayerStatus.PAUSED }
        note("unplugged while held: back after $off ms")
    }
}
