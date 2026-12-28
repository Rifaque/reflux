package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.core.model.MediaId
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.state.AppState
import androidx.compose.ui.semantics.getOrNull
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * B-363: subtitles stay. A film with three tracks in one language, through the application itself, judged by what is on the screen: each
 * step of a viewing is followed by lines of the track that is chosen, and by none of another's. Subtitles are off as it begins and a track
 * is chosen on the way, as in the report. B-365: the hold, given as the touches the system gives, and how soon the engine has its speed.
 * Like [SurfaceHandoverOnDeviceTest] it plays in the application's own library, so it belongs to a scratch build.
 */
@RunWith(AndroidJUnit4::class)
class SubtitlesStayOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private lateinit var directory: File
    private lateinit var folder: DocumentTreeSource
    private lateinit var activity: Activity
    private lateinit var app: AppState
    private var film = MediaId("")

    @Before
    fun setUp() {
        directory = File(context.filesDir, "voices-${System.nanoTime()}").also { it.mkdirs() }
        for ((asset, path) in listOf("three-subtitles.mkv" to "Three Voices (2020)/Three.Voices.2020.mkv")) {
            val file = File(directory, path).also { it.parentFile.mkdirs() }
            instrumentation.context.assets.open(asset).use { input -> file.outputStream().use(input::copyTo) }
        }
        folder = DocumentTreeSource(FolderTree(directory), "test://voices", "Voices")
        environment.library.addSource(folder, "test://voices")
        environment.registry.register(folder)
        runBlocking { environment.pipeline.refresh() }
        film = environment.library.movies().single { it.item.title == "Three Voices" }.item.id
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

    /**
     * What the application has drawn as words, from its own tree: what a screen reader is given leaves out what lies beneath the controls'
     * layer, and the lines do.
     */
    private fun words(): String {
        val out = StringBuilder()
        fun said(node: androidx.compose.ui.semantics.SemanticsNode) {
            node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.forEach { out.append(it.text).append('\n') }
            node.children.forEach(::said)
        }
        fun walk(view: android.view.View) {
            if (view is androidx.compose.ui.node.RootForTest) said(view.semanticsOwner.unmergedRootSemanticsNode)
            if (view is android.view.ViewGroup) for (i in 0 until view.childCount) walk(view.getChildAt(i))
        }
        instrumentation.runOnMainSync { walk(activity.window.decorView) }
        return out.toString()
    }

    private val session get() = app.playback ?: throw AssertionError("nothing plays")

    /** Reads the screen for a while: lines of [track], more than one, and of no other. */
    private fun says(track: Char, step: String, forMs: Long = 4_000) {
        until("$step: it plays") { session.state.value.status == PlayerStatus.PLAYING }
        // Whatever was up as the step was taken has gone.
        Thread.sleep(1_200)
        val seen = LinkedHashSet<String>()
        val end = System.currentTimeMillis() + forMs
        while (System.currentTimeMillis() < end) {
            LINE.findAll(words()).forEach { seen += it.groupValues[1] }
            Thread.sleep(60)
        }
        Log.i("RefluxVoices", "$step: $seen at ${session.state.value.positionMs}")
        assertTrue(seen.count { it[0] == track } >= 2, "$step: lines of $track go on, seen $seen at ${session.state.value.positionMs}, selected ${session.state.value.selectedSubtitleId}")
        assertTrue(seen.all { it[0] == track }, "$step: and of no other track: $seen")
    }

    private fun ui(block: () -> Unit) = instrumentation.runOnMainSync(block)

    private fun plays() {
        ui { app.play(film, resume = false) }
        until("the film to play") { app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 500 && it.subtitleTracks.size == 3 } == true }
    }

    @Test
    fun aTrackChosenOnTheWayGoesOnThroughAWholeViewing() {
        plays()
        ui { session.selectSubtitle(null) }
        Thread.sleep(6_000)
        assertTrue(LINE.find(words()) == null, "nothing is said while they are off")
        fun choose(index: Int) = ui { session.selectSubtitle(session.state.value.subtitleTracks[index].id) }
        choose(0); says('a', "chosen on the way")
        ui { session.seekTo(session.state.value.positionMs + 10_000) }; says('a', "ten seconds on")
        ui { session.seekTo(session.state.value.positionMs - 10_000) }; says('a', "ten seconds back")
        choose(1); says('b', "another track")
        ui { session.seekTo(120_000) }; says('b', "far on")
        ui { session.seekTo(30_000) }; says('b', "far back")
        ui { session.startBoost() }; Thread.sleep(3_000); ui { session.endBoost() }; says('b', "after twice the speed")
        ui { app.dispatch(dev.reflux.core.input.SemanticAction.PLAY_PAUSE) }; Thread.sleep(1_500); ui { app.dispatch(dev.reflux.core.input.SemanticAction.PLAY_PAUSE) }; says('b', "after a pause")
        if (app.miniPlayerAvailable) {
            ui { session.collapse() }; Thread.sleep(2_500); ui { session.expand() }; says('b', "back from the mini-player")
        }
        choose(2); says('c', "the third track")
        ui { session.selectSubtitle(null) }; Thread.sleep(2_000); choose(0); says('a', "off, and on again")
        says('a', "and left alone", forMs = 25_000)
    }

    private var sending: Thread? = null

    private fun touch(action: Int, downAt: Long, x: Float, y: Float) {
        val finger = arrayOf(android.view.MotionEvent.PointerProperties().apply { id = 0; toolType = android.view.MotionEvent.TOOL_TYPE_FINGER })
        val where = arrayOf(android.view.MotionEvent.PointerCoords().apply { this.x = x; this.y = y; pressure = 1f; size = 1f })
        val event = android.view.MotionEvent.obtain(downAt, android.os.SystemClock.uptimeMillis(), action, 1, finger, where, 0, 0, 1f, 1f, 0, 0, android.view.InputDevice.SOURCE_TOUCHSCREEN, 0)
        // On a thread of its own: a phone was seen to answer for each only after five seconds, long after it had arrived.
        sending?.join()
        sending = kotlin.concurrent.thread { instrumentation.uiAutomation.injectInputEvent(event, false) }
        event.recycle()
    }

    /** How long after [since] (uptime) what plays goes at more than one and a half times the clock, or null. */
    private fun fastAfter(since: Long, fast: Boolean): Long? {
        var at = android.os.SystemClock.uptimeMillis()
        val seen = ArrayList<Pair<Long, Long>>()
        while (at - since < 2_500) {
            ui { seen += android.os.SystemClock.uptimeMillis() to engine().currentPosition }
            at = seen.last().first
            val from = seen.lastOrNull { at - it.first >= 80 }
            if (from != null) {
                val rate = (seen.last().second - from.second).toDouble() / (at - from.first)
                if (from.first >= since && (rate > 1.5) == fast) return from.first - since
            }
            Thread.sleep(8)
        }
        return null
    }

    private fun engine(): androidx.media3.common.Player {
        val platform = MainActivity::class.java.declaredFields.first { it.name.startsWith("platform") }.apply { isAccessible = true }.get(activity)
        val player = (if (platform is Lazy<*>) platform.value else platform)!!.let { it.javaClass.getMethod("getPlayer").invoke(it) } as dev.reflux.android.playback.Media3Player
        return dev.reflux.android.playback.Media3Player::class.java.getDeclaredField("engine").apply { isAccessible = true }.get(player) as androidx.media3.common.Player
    }

    @Test
    fun aHoldIsTwiceTheSpeedAndEndsWithTheFingerOrTheSystem() {
        org.junit.Assume.assumeFalse("a television has no touch", app.platform.television)
        plays()
        Thread.sleep(4_500)
        val view = activity.window.decorView
        for ((where, x, y) in listOf(Triple("the middle", 0.5f, 0.5f), Triple("the left edge's side", 0.1f, 0.4f), Triple("low on the right", 0.85f, 0.7f))) {
            val down = android.os.SystemClock.uptimeMillis()
            touch(android.view.MotionEvent.ACTION_DOWN, down, view.width * x, view.height * y)
            until("$where: twice the speed", 3_000) { session.boosted }
            val told = android.os.SystemClock.uptimeMillis() - down
            val fast = fastAfter(down, fast = true)
            Thread.sleep(700)
            sending?.join()
            assertTrue(!session.controlsShown, "$where: the controls are away")
            val up = android.os.SystemClock.uptimeMillis()
            // The system takes the touch away (its own gesture, a call) as well as the finger leaving.
            touch(if (where == "the middle") android.view.MotionEvent.ACTION_CANCEL else android.view.MotionEvent.ACTION_UP, down, view.width * x, view.height * y)
            until("$where: its own speed again", 1_000) { !session.boosted }
            val slow = fastAfter(up, fast = false)
            Log.i("RefluxVoices", "hold at $where: known after $told ms, plays at twice the speed after $fast ms, at its own $slow ms after letting go")
            assertTrue(fast != null && fast < 700 && slow != null && slow < 400, "$where: heard and seen at once, not after what was waiting: $fast ms, $slow ms")
            assertEquals(1.0, session.state.value.speed)
            assertEquals(PlayerStatus.PLAYING, session.state.value.status)
            Thread.sleep(1_500)
        }
        // Paused: it plays while held, and is paused again.
        ui { app.dispatch(dev.reflux.core.input.SemanticAction.PLAY_PAUSE) }
        until("paused") { session.state.value.status == PlayerStatus.PAUSED }
        val before = session.state.value.positionMs
        val down = android.os.SystemClock.uptimeMillis()
        touch(android.view.MotionEvent.ACTION_DOWN, down, view.width * 0.5f, view.height * 0.3f)
        Log.i("RefluxVoices", "hold while paused: plays at twice the speed after ${fastAfter(down, fast = true)} ms")
        Thread.sleep(1_000)
        sending?.join()
        touch(android.view.MotionEvent.ACTION_UP, down, view.width * 0.5f, view.height * 0.3f)
        until("paused again", 2_000) { session.state.value.status == PlayerStatus.PAUSED && session.state.value.speed == 1.0 }
        assertTrue(session.state.value.positionMs > before + 800, "it went on while held: $before to ${session.state.value.positionMs}")
    }

    private companion object {
        val LINE = Regex("line ([abc]\\d+)")
    }
}
