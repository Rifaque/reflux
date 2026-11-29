package dev.reflux.android

import android.content.Intent
import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.model.MediaId
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.library.ConnectResult
import dev.reflux.library.activeProfile
import dev.reflux.library.createProfile
import dev.reflux.library.profiles
import dev.reflux.library.switchProfile
import dev.reflux.sources.jellyfin.JellyfinSource
import dev.reflux.ui.state.AppState
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertIs

/**
 * One device's part in two devices watching on one server (B2-004). A host runs it on two of them, each with the installed
 * application's own data and identity, and reads the server between the steps; every run is a new process of the application.
 * On request only (`-e refluxTwoDevices <step>`), since it writes to the installed application's library:
 *
 * - `connect`: signs in to `-e url`, as `-e user` (reflux, of tools/ci/jellyfin-test-server.sh).
 * - `play`: plays `-e title` in the application; `-e start` is `resume` or `beginning`, `-e seek` where to go then (s),
 *   `-e hold` how long to wait before Play (s), `-e seconds` how long to watch, `-e end` how it ends (`stop`, `close` of the application, `hold` for the host to kill it).
 * - `watch`: the application is open for `-e seconds`, playing nothing; what it has of `-e title` is said as it changes.
 * - `profile`: creates and switches to the profile `-e name`, or only switches.
 *
 * What it saw is in the instrumentation's status, as lines of `step key=value`.
 */
@RunWith(AndroidJUnit4::class)
class TwoDevicesOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val arguments get() = InstrumentationRegistry.getArguments()
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private val title get() = arguments.getString("title")!!
    private val seconds get() = arguments.getString("seconds")?.toLong() ?: 20

    private fun say(line: String) {
        android.util.Log.i("TwoDevices", line)
        instrumentation.sendStatus(0, Bundle().apply { putString("devices", "${System.currentTimeMillis()} $line") })
    }

    /** The film of this title, or the episode (`Show 1x02`). */
    private fun item(): MediaId {
        val library = environment.library
        library.movies().firstOrNull { it.item.title == title }?.let { return it.item.id }
        val (show, episode) = title.substringBeforeLast(' ') to title.substringAfterLast(' ').substringAfter('x').toInt()
        val detail = library.showDetail(library.shows().single { it.item.title == show }.item.id)!!
        return detail.seasons.flatMap { it.episodes }[episode - 1].item.id
    }

    private fun held(item: MediaId): String = environment.library.let { library ->
        val state = library.watchState(item)
        "position=${state?.positionMs ?: 0} completed=${state?.completed ?: false} continues=${library.continueWatching().any { it.item.id == item }}"
    }

    /** What the screen says of it: words of the page that is open, as a screen reader is given them. */
    private fun words(): List<String> {
        val found = ArrayList<String>()
        fun visit(node: android.view.accessibility.AccessibilityNodeInfo?) {
            if (node == null) return
            listOfNotNull(node.text, node.contentDescription).forEach { found += it.toString() }
            for (i in 0 until node.childCount) visit(node.getChild(i))
        }
        visit(instrumentation.uiAutomation.rootInActiveWindow)
        return found
    }

    private fun open(): Pair<MainActivity, AppState> {
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        val app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(activity) as AppState
        return activity to app
    }

    private fun until(what: String, timeoutMs: Long = 60_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what")
            Thread.sleep(50)
        }
    }

    @Test
    fun step() {
        val step = arguments.getString("refluxTwoDevices")
        assumeTrue("a host's step (-e refluxTwoDevices)", !step.isNullOrBlank())
        when (step) {
            "connect" -> connect()
            "profile" -> profile()
            "play" -> play()
            "watch" -> watch()
            else -> error("no step $step")
        }
    }

    private fun connect() = runBlocking {
        val user = arguments.getString("user") ?: "reflux"
        assertIs<ConnectResult.Connected>(environment.connections.connect(ConnectionKind.SERVER, ConnectionRequest(arguments.getString("url")!!, user, "reflux-test")))
        environment.pipeline.refresh()
        say("connected device=${environment.deviceId.take(8)} works=${environment.library.movies().size} servers=${environment.registry.all().filterIsInstance<JellyfinSource>().size} build=${environment.build.label}")
    }

    private fun profile() {
        val name = arguments.getString("name")!!
        val library = environment.library
        library.switchProfile(library.profiles().firstOrNull { it.name == name }?.id ?: library.createProfile(name))
        say("profile $name=${library.activeProfile() == library.profiles().single { it.name == name }.id}")
    }

    private fun play() {
        val (activity, app) = open()
        // As a person does, who sees the page first.
        until("the library") { runCatching { item() }.isSuccess }
        Thread.sleep(2_000)
        val item = item()
        say("before ${held(item)}")
        arguments.getString("hold")?.let { Thread.sleep(it.toLong() * 1_000) }
        say("asked")
        instrumentation.runOnMainSync { app.play(item, resume = arguments.getString("start") != "beginning") }
        until("$title to play") { app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 0 } == true }
        val session = app.playback!!
        say("started position=${session.state.value.positionMs}")
        arguments.getString("seek")?.let { to ->
            instrumentation.runOnMainSync { session.seekTo(to.toLong() * 1_000) }
            until("the seek") { session.state.value.let { it.status == PlayerStatus.PLAYING && it.positionMs >= to.toLong() * 1_000 } }
        }
        val end = System.currentTimeMillis() + seconds * 1_000
        while (System.currentTimeMillis() < end && app.playback === session) {
            say("playing position=${session.state.value.positionMs} ${held(item)}")
            Thread.sleep(2_000)
        }
        when (arguments.getString("end")) {
            "hold" -> {
                say("holding position=${session.state.value.positionMs}")
                Thread.sleep(60_000)
            }
            "close" -> {
                say("closing position=${session.state.value.positionMs}")
                instrumentation.runOnMainSync { activity.finish() }
            }
            "pause" -> {
                instrumentation.runOnMainSync { session.handle(SemanticAction.PLAY_PAUSE) }
                say("paused position=${session.state.value.positionMs}")
                Thread.sleep(12_000)
                instrumentation.runOnMainSync { session.close() }
            }
            else -> {
                say("stopping position=${session.state.value.positionMs}")
                instrumentation.runOnMainSync { app.playback?.close() }
            }
        }
        Thread.sleep(4_000)
        say("after ${held(item)}")
    }

    private fun watch() {
        open()
        until("the library") { runCatching { item() }.isSuccess }
        val item = item()
        var last = ""
        val end = System.currentTimeMillis() + seconds * 1_000
        while (System.currentTimeMillis() < end) {
            val now = held(item)
            val shown = words()
            val line = "$now homeContinues=${shown.any { it == "Continue Watching" }} homeLeft=${shown.firstOrNull { it.contains(" left") }}"
            if (line != last) say("has $line")
            last = line
            Thread.sleep(500)
        }
        say("has $last")
    }
}
