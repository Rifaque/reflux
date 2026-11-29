package dev.reflux.desktop.engine

import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaVersion
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.DisplayCapabilities
import dev.reflux.core.playback.SubtitleFormat
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoDecoderSupport
import dev.reflux.library.ConfigSeal
import dev.reflux.library.ConnectResult
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.library.SyncingWatchReporter
import dev.reflux.library.planPlayback
import dev.reflux.sources.jellyfin.JellyfinSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.nio.file.Files
import java.nio.file.Path
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Two installations of Reflux, each with a data folder of its own, and one account on a real Jellyfin server (B2-004): what is
 * watched on one is where the other continues, whether the other is running, is started afterwards, or only opens the work.
 * Each hop is looked at by itself and written down: what the first recorded, what the server stores, what the second has.
 *
 * Runs like [JellyfinLiveTest], and like it rewrites the test account's watch state of one film (twenty minutes or more) and,
 * where there is one, one episode, and leaves them unplayed.
 */
class JellyfinTwoInstallationsLiveTest {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lines = mutableListOf<String>()

    private fun note(line: String) {
        lines += line
        println("ledger: $line")
    }

    private class Home(val directory: Path) {
        val environment = DesktopEnvironment(directory, sealFor = { _, _ -> ConfigSeal.None })
        val library get() = environment.library
        val source: JellyfinSource get() = environment.registry.all().filterIsInstance<JellyfinSource>().single()

        fun itemAt(path: String): MediaId = version(path).itemId
        fun version(path: String): MediaVersion =
            (library.movies().map { it.item.id } + library.shows().flatMap { show -> library.showDetail(show.item.id)!!.seasons.flatMap { it.episodes }.map { it.item.id } })
                .flatMap { library.versions(it) }.single { it.version.location.path == path }.version

        fun position(path: String): Long = library.watchState(itemAt(path))?.positionMs ?: 0
    }

    private val device = DeviceCapabilities(
        videoDecoders = listOf(VideoDecoderSupport(VideoCodec.H264, 3840, 2160, 8, hardware = true), VideoDecoderSupport(VideoCodec.HEVC, 3840, 2160, 10, hardware = true)),
        audioDecoders = AudioCodec.entries.toSet(), display = DisplayCapabilities(3840, 2160), containers = Container.entries.toSet(), subtitleFormats = SubtitleFormat.entries.toSet(),
    )

    private suspend fun home(live: LiveJellyfin.Settings): Home = Home(Files.createTempDirectory("reflux-home").also { it.toFile().deleteOnExit() }).also { home ->
        val (result, signOut) = home.environment.connections.connecting(ConnectionKind.SERVER, ConnectionRequest(live.url, live.user, live.password))
        signOut.await()
        assertIs<ConnectResult.Connected>(result)
        home.environment.pipeline.refresh()
    }

    /** As the player reports: ten seconds at a time would take hours, so a few reports up to [positionMs], then a stop. */
    private suspend fun watch(home: Home, path: String, positionMs: Long, stop: Boolean = true) {
        val version = home.version(path)
        val reporter = SyncingWatchReporter(home.library, version, home.source, scope)
        for (share in listOf(0.2, 0.6, 1.0)) {
            reporter.progress(version.itemId, (positionMs * share).toLong(), version.stream.durationMs)
            delay(300)
        }
        if (stop) reporter.stopped(version.itemId, positionMs, version.stream.durationMs)
        delay(1_500)
    }

    private suspend fun eventually(withinMs: Long, condition: suspend () -> Boolean): Long? {
        val at = System.nanoTime()
        while ((System.nanoTime() - at) / 1_000_000 < withinMs) {
            if (condition()) return (System.nanoTime() - at) / 1_000_000
            delay(200)
        }
        return null
    }

    private fun near(a: Long, b: Long) = abs(a - b) <= 2_000

    @Test
    fun whatIsWatchedOnOneIsWhereTheOtherContinues() = runBlocking {
        val live = LiveJellyfin.settings()
        assumeTrue("no live Jellyfin server named (environment or ~/.reflux-live/jellyfin.env)", live != null)
        val a = home(live!!)
        val b = home(live)
        val stored = JellyfinSource(JellyfinSource.connect(live.url, live.user, live.password, a.environment.http, "reflux-live-observer", "Observer"), a.environment.http)
        suspend fun onServer(path: String) = stored.catalog().toList().single { entry -> entry.versions.any { it.path == path } }.userState!!

        val entries = stored.catalog().toList()
        fun works(kind: dev.reflux.core.identify.ParsedKind) = entries.filter { it.identity.kind == kind }.flatMap { it.versions }.filter { (it.stream.durationMs ?: 0) >= 20 * MINUTE }
        val film = assertNotNull(works(dev.reflux.core.identify.ParsedKind.MOVIE).maxByOrNull { it.stream.durationMs!! }, "a film of twenty minutes or more")
        val episode = works(dev.reflux.core.identify.ParsedKind.EPISODE).firstOrNull()
        val problems = mutableListOf<String>()
        fun expect(what: String, holds: Boolean) {
            note("${if (holds) "ok  " else "FAIL"} $what")
            if (!holds) problems += what
        }
        try {
            for ((name, copy) in listOfNotNull("film" to film, episode?.let { "episode" to it })) {
                val path = copy.path
                val running = copy.stream.durationMs!!
                stored.setPlayed(path, false)
                a.environment.pipeline.refresh()
                b.environment.pipeline.refresh()
                note("$name, ${running / MINUTE} min")
                // As the shell does: everything kept current in the background, faster here than in the app.
                val watching: Job = b.environment.pipeline.watch(scope, availabilityIntervalMs = 2_000)

                // A to B, B running all the while.
                val first = running / 4 / 1000 * 1000
                watch(a, path, first)
                expect("$name 1 recorded on A", near(a.position(path), first))
                expect("$name 2, 3 sent and stored by the server", near(onServer(path).positionMs, first))
                val arrived = eventually(30_000) { near(b.position(path), first) }
                expect("$name 4 B, running, has it (${arrived ?: "not within 30000"} ms)", arrived != null)
                expect("$name 5 B's Continue Watching shows it", b.library.continueWatching().any { it.item.id == b.itemAt(path) && near(it.watchState?.positionMs ?: 0, first) })

                // B to A, A not running: started afterwards, in the same data folder.
                val second = running / 2 / 1000 * 1000
                watch(b, path, second)
                expect("$name B to server", near(onServer(path).positionMs, second))
                val restarted = Home(a.directory)
                restarted.environment.pipeline.refresh()
                expect("$name A, started afterwards, has it", near(restarted.position(path), second))

                // A to B again, B told nothing: only the work being opened there. A is ended by force: no stop is sent.
                watching.cancel()
                val third = running * 3 / 5 / 1000 * 1000
                watch(restarted, path, third, stop = false)
                expect("$name stored without a stop", near(onServer(path).positionMs, third))
                val plan = b.library.planPlayback(b.itemAt(path), device, b.environment.registry::resolve)
                expect("$name B, opening it, continues there (${plan?.resume?.positionMs})", near(plan?.resume?.positionMs ?: 0, third))
                restarted.source.reportStopped(path, third)

                // Going back: an earlier place, newer, is where the viewer is now.
                val back = running / 5 / 1000 * 1000
                watch(b, path, back)
                restarted.environment.pipeline.refresh()
                expect("$name an earlier place set later wins", near(restarted.position(path), back) && near(onServer(path).positionMs, back))

                // Watched to the end.
                watch(b, path, running - 5_000)
                expect("$name finished: the server counts it watched", onServer(path).played)
                restarted.environment.pipeline.refresh()
                expect("$name finished: so does A", restarted.library.watchState(restarted.itemAt(path))?.completed == true)
                stored.setPlayed(path, false)
            }
            // The server's own rule, measured: five minutes of the longest film.
            stored.setPlayed(film.path, false)
            a.environment.pipeline.refresh()
            watch(a, film.path, 5 * MINUTE)
            note("five minutes of ${film.stream.durationMs!! / MINUTE} min (${"%.1f".format(500.0 * MINUTE / film.stream.durationMs!!)} %): A has ${a.position(film.path)}, the server stores ${onServer(film.path).positionMs}")
            expect("five minutes are kept on the server", near(onServer(film.path).positionMs, 5 * MINUTE))
            b.library.refreshWatchState(b.source)
            expect("five minutes: B has them (${b.position(film.path)})", near(b.position(film.path), 5 * MINUTE))
            // What the server would not keep is not lost where it was watched.
            a.environment.pipeline.refresh()
            a.library.refreshWatchState(a.source)
            expect("A keeps its five minutes (${a.position(film.path)})", near(a.position(film.path), 5 * MINUTE))
            stored.setPlayed(film.path, false)
        } finally {
            scope.cancel()
            Files.createDirectories(Path.of("build/live"))
            Files.writeString(Path.of("build/live/jellyfin-two-installations.txt"), lines.joinToString("\n"))
        }
        assertTrue(problems.isEmpty(), "failed: $problems")
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
