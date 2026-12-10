package dev.reflux.desktop

import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.desktop.engine.KeychainSeal
import dev.reflux.desktop.engine.SecretStore
import dev.reflux.library.ConnectResult
import dev.reflux.playback.mpv.MpvPlayer
import dev.reflux.ui.state.PlaybackSession
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNotNull

/**
 * B-159, opt-in: plays the film `REFLUX_CAPTURE_FILM` through the real shell `REFLUX_CAPTURE_SESSIONS` times (default 10), each
 * a playback of its own, paused at `REFLUX_CAPTURE_AT_S` seconds (default 600; 0: not paused nor moved, read after 10 s of playing), and writes the integrated picture's frame texture,
 * read back from the GPU as libmpv left it, to `REFLUX_CAPTURE_OUT` as `session-NN.ppm`, with what decoded and drew it in
 * `report.txt`, and the window's own contents then (`window-NN.ppm`, FFmpeg's x11grab of that window alone). Run once with `REFLUX_RENDER_HWDEC=no` for the reference and once as it is: the frames are then compared outside
 * the test. Not a pass/fail test: evidence of what the picture holds, not what a person saw.
 *
 * Streamed instead of local (RC 1 Part 5, B-159's open question whether streaming matters): `REFLUX_CAPTURE_SERVER_TITLE` names
 * a film on the Jellyfin server given by `REFLUX_JELLYFIN_TEST`, `_USER` and `_PASSWORD` (or `~/.reflux-live/jellyfin.env`, as the
 * other live tests read it), and that film is played from the server; `REFLUX_CAPTURE_FILM` is then not needed. The connection is
 * kept in memory, never in the system's credential store.
 */
class IntegratedFrameCaptureTest {
    private val serverTitle: String? = System.getenv("REFLUX_CAPTURE_SERVER_TITLE")?.takeIf { it.isNotBlank() }
    private val film: File? = System.getenv("REFLUX_CAPTURE_FILM")?.let(::File)
    private val out: File? = System.getenv("REFLUX_CAPTURE_OUT")?.let(::File)
    private val sessions = System.getenv("REFLUX_CAPTURE_SESSIONS")?.toIntOrNull() ?: 10
    private val atMs = (System.getenv("REFLUX_CAPTURE_AT_S")?.toLongOrNull() ?: 600L) * 1_000

    /** A sustained run instead of one capture: `REFLUX_CAPTURE_HOLD_S` seconds, the window read every `REFLUX_CAPTURE_EVERY_S`. */
    private val holdS = System.getenv("REFLUX_CAPTURE_HOLD_S")?.toLongOrNull() ?: 0L
    private val everyS = System.getenv("REFLUX_CAPTURE_EVERY_S")?.toLongOrNull() ?: 300L
    private val full = System.getenv("REFLUX_CAPTURE_FULL") == "1"

    /** E8: the playing window moved to the next screen at every read of the window (`REFLUX_CAPTURE_MOVE=1`). */
    private val move = System.getenv("REFLUX_CAPTURE_MOVE") == "1"

    /** Files played for a few seconds each before every capture (`REFLUX_CAPTURE_WARMUP`, `;`-separated): a session's history. */
    private val warmup = System.getenv("REFLUX_CAPTURE_WARMUP").orEmpty().split(';').filter { it.isNotBlank() }.map(::File)

    @Test
    fun capture() {
        assumeTrue("capture not requested", windowTestsRequested && (serverTitle != null || film?.isFile == true) && out != null)
        out!!.mkdirs()
        val root = Files.createTempDirectory("reflux-capture")
        root.resolve("Media").createDirectories()
        val captured = if (serverTitle != null) serverTitle else {
            val dir = root.resolve("Media").resolve("Capture (2020)").createDirectories()
            Files.createSymbolicLink(dir.resolve("Capture (2020).${film!!.extension}"), film.toPath())
            "Capture, 2020"
        }
        val warm = warmup.mapIndexed { i, f ->
            val title = "Warm ${'A' + i}"
            Files.createSymbolicLink(root.resolve("Media").resolve("$title (2020)").createDirectories().resolve("$title (2020).${f.extension}"), f.toPath())
            title
        }
        val environment = if (serverTitle != null) {
            DesktopEnvironment(root.resolve("data"), sealFor = { directory, _ -> KeychainSeal(Memory(), directory) })
        } else {
            DesktopEnvironment(root.resolve("data"))
        }
        environment.addLocalFolder(root.resolve("Media"))
        if (serverTitle != null) {
            val settings = assertNotNull(server(), "no Jellyfin server named (REFLUX_JELLYFIN_TEST or ~/.reflux-live/jellyfin.env)")
            val request = ConnectionRequest(settings.getValue("REFLUX_JELLYFIN_TEST"), settings["REFLUX_JELLYFIN_TEST_USER"], settings["REFLUX_JELLYFIN_TEST_PASSWORD"])
            assertIs<ConnectResult.Connected>(runBlocking { environment.connections.connect(ConnectionKind.SERVER, request) })
        }
        runBlocking { environment.pipeline.refresh() }
        val report = StringBuilder(
            "hwdec requested: ${System.getenv("REFLUX_RENDER_HWDEC") ?: "(Reflux's default)"}\n" +
                "source: ${if (serverTitle != null) "streamed from the Jellyfin server, \"$serverTitle\"" else "local file ${film!!.name}"}\n",
        )
        val serverFilm = serverTitle?.let { wanted ->
            val title = wanted.replace(Regex("""\s*\(\d{4}\)$"""), "")
            assertNotNull(environment.library.movies().firstOrNull { it.item.title == title }, "\"$title\" is not on the server").item.id
        }
        val shell = Shell(environment)
        if (serverFilm != null) shell.awaitShown("Home", exact = false)
        try {
            for (n in 1..sessions) {
                var dropsBeforeSeek: String? = null
                for (title in warm) {
                    shell.click("Movies")
                    shell.click("$title, 2020", exact = false)
                    shell.awaitShown("Version")
                    shell.click(if (shell.shows("Resume")) "Resume" else "Play")
                    shell.await("$title playing", timeoutMs = 30_000) { shell.app.playback?.state?.value?.let { it.positionMs > 500 } == true }
                    Thread.sleep(WARM_MS)
                    runCatching { shell.app.playback?.close() }
                    shell.await("$title closed") { shell.app.playback == null }
                }
                if (serverFilm != null) {
                    // As the server-backed window tests start a film (PlannedPlaybackWindowTest): from the start, as Play does.
                    shell.ui { shell.app.play(serverFilm, resume = false) }
                } else {
                    shell.click("Movies")
                    shell.click(captured, exact = false)
                    shell.awaitShown("Version")
                    shell.click(if (shell.shows("Resume")) "Resume" else "Play")
                }
                shell.await("playback $n") { shell.app.playback?.state?.value?.let { it.positionMs > 500 } == true }
                val session = shell.app.playback!!
                val mpv = engine(session)
                if (holdS > 0) {
                    // A sustained run (RC 1 Part 3, C2 after B-159's change): played untouched for holdS seconds, full screen when
                    // asked, the window read every everyS seconds; run with REFLUX_PLAYBACK_TIMING=1 for the timing log.
                    if (full) shell.ui { shell.app.platform.requestFullscreen(true) }
                    environment.diagnostics.record("CAPTURE HOLD START ${holdS} s ${if (full) "full screen" else "windowed"}")
                    val until = System.nanoTime() + holdS * 1_000_000_000L
                    var k = 0
                    while (System.nanoTime() < until) {
                        Thread.sleep(minOf(everyS * 1_000L, (until - System.nanoTime()) / 1_000_000).coerceAtLeast(0))
                        if (move) moveToNextScreen(shell, environment)
                        window(shell, File(out, "hold-%02d-%02d.ppm".format(n, ++k)))
                    }
                    val end = session.state.value
                    environment.diagnostics.record("CAPTURE HOLD END at ${end.positionMs} ms, ${end.status}, failure ${end.failure}")
                    if (full) shell.ui { shell.app.platform.requestFullscreen(false) }
                } else if (atMs == 0L) {
                    // As a viewer plays: no seek, the film goes on, and the picture is read while it plays.
                    Thread.sleep(PLAY_MS)
                } else {
                    mpv?.pause()
                    dropsBeforeSeek = mpv?.property("frame-drop-count")
                    session.seekTo(atMs)
                    if (STALL_MS > 0) {
                        // B-166 on demand: keep the event thread busy while libmpv decodes and announces the frame after the seek,
                        // so no draw comes within libmpv's wait and it lets that frame go unrendered (frame-drop-count rises).
                        shell.ui { Thread.sleep(STALL_MS) }
                    }
                    shell.await("the seek in playback $n", timeoutMs = 30_000) {
                        mpv?.property("time-pos")?.toDoubleOrNull()?.let { it * 1_000 >= atMs - 100 } == true &&
                            mpv.property("seeking") == "no"
                    }
                    Thread.sleep(2_500)
                }
                val (pixels, w, h) = shell.integratedFrame() ?: error("no integrated picture to read in playback $n")
                val name = "session-%02d.ppm".format(n)
                writePpm(File(out, name), pixels, w, h)
                // What the window holds after Skia drew that texture: the same frame through the rest of the path, read from the
                // X server for this window alone (never the screen: Java's Robot asks the desktop to share the whole screen).
                window(shell, File(out, "window-%02d.ppm".format(n)))
                if (LATE_S > 0 && atMs > 0L) {
                    // Read again, still paused, LATE_S seconds on: a picture missing at the first read is either not drawn yet
                    // (the wait above too short) or not drawn at all (what a person who seeks while paused would see).
                    Thread.sleep(LATE_S * 1_000L)
                    val (late, lw, lh) = shell.integratedFrame() ?: error("no integrated picture to read late in playback $n")
                    writePpm(File(out, "session-%02d-late.ppm".format(n)), late, lw, lh)
                    window(shell, File(out, "window-%02d-late.ppm".format(n)))
                }
                val p = { k: String -> mpv?.property(k) ?: "-" }
                report.append(
                    "$name: ${w}x$h at ${p("time-pos")} s; vo=${p("current-vo")} hwdec-current=${p("hwdec-current")} " +
                        "dec-format=${p("video-dec-params/pixelformat")} hw-format=${p("video-dec-params/hw-pixelformat")} " +
                        "output=${p("video-params/pixelformat")} opengl-pbo=${p("opengl-pbo")} " +
                        // Frames libmpv let go of unrendered (its render API waits only so long for a render after announcing one).
                        "frame-drop-count=${dropsBeforeSeek ?: "-"}->${p("frame-drop-count")}\n",
                )
                runCatching { session.close() }
                shell.await("playback $n closed") { shell.app.playback == null }
            }
        } finally {
            shell.close()
            runCatching { environment.diagnostics.file.toFile().copyTo(File(out, "diagnostics.log"), overwrite = true) }
            File(out, "report.txt").writeText(report.toString())
            root.toFile().deleteRecursively()
        }
    }

    /** Moves the window, keeping its size where it fits, onto the screen after the one it is on; recorded in the log. */
    private fun moveToNextScreen(shell: Shell, environment: DesktopEnvironment) {
        val screens = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().screenDevices.map { it.defaultConfiguration.bounds }
        if (screens.size < 2) return
        val to = shell.ui {
            val here = screens.indexOfFirst { it.contains(shell.window.bounds.location) }.coerceAtLeast(0)
            val target = screens[(here + 1) % screens.size]
            shell.window.setLocation(target.x + 40, target.y + 40)
            "screen ${(here + 1) % screens.size} at ${target.x},${target.y} ${target.width}x${target.height}"
        }
        environment.diagnostics.record("CAPTURE MOVED to $to")
        Thread.sleep(3_000)
    }

    /** This window's contents as the X server has them, by its window id, through FFmpeg; nothing outside the window. */
    private fun window(shell: Shell, file: File) {
        Thread.sleep(600)
        val id = shell.ui { com.sun.jna.Native.getComponentID(shell.window) }
        val p = ProcessBuilder(
            "ffmpeg", "-v", "error", "-y", "-f", "x11grab", "-window_id", "0x%x".format(id), "-i", System.getenv("DISPLAY") ?: ":0",
            "-frames:v", "1", "-draw_mouse", "0", "-pix_fmt", "rgb24", file.path,
        ).redirectErrorStream(true).start()
        val said = p.inputStream.bufferedReader().readText()
        check(p.waitFor() == 0) { "x11grab of the window failed: $said" }
    }

    /** RGBA as read back (the frame's top row first: libmpv renders it unflipped), written as a binary PPM. */
    private fun writePpm(file: File, rgba: ByteArray, w: Int, h: Int) {
        file.outputStream().buffered().use { o ->
            o.write("P6\n$w $h\n255\n".toByteArray())
            val row = ByteArray(w * 3)
            for (y in 0 until h) {
                for (x in 0 until w) {
                    val i = (y * w + x) * 4
                    row[x * 3] = rgba[i]
                    row[x * 3 + 1] = rgba[i + 1]
                    row[x * 3 + 2] = rgba[i + 2]
                }
                o.write(row)
            }
        }
    }

    private companion object {
        const val WARM_MS = 6_000L
        val PLAY_MS = System.getenv("REFLUX_CAPTURE_PLAY_MS")?.toLongOrNull() ?: 10_000L

        /** With a pause (`REFLUX_CAPTURE_AT_S`), each picture is read again this many seconds later, still paused (0: not). */
        val LATE_S = System.getenv("REFLUX_CAPTURE_LATE_S")?.toLongOrNull() ?: 0L
        /** Milliseconds the event thread is held right after the seek (B-166's drop, forced); 0 leaves it free. */
        val STALL_MS = System.getenv("REFLUX_CAPTURE_STALL_MS")?.toLongOrNull() ?: 0L
    }

    /** The server's address and account: the environment's `REFLUX_JELLYFIN_TEST*`, or else `~/.reflux-live/jellyfin.env`. */
    private fun server(): Map<String, String>? {
        val keys = listOf("REFLUX_JELLYFIN_TEST", "REFLUX_JELLYFIN_TEST_USER", "REFLUX_JELLYFIN_TEST_PASSWORD")
        System.getenv("REFLUX_JELLYFIN_TEST")?.let { return keys.mapNotNull { k -> System.getenv(k)?.let { k to it } }.toMap() }
        val file = Path.of(System.getProperty("user.home"), ".reflux-live", "jellyfin.env")
        if (!Files.exists(file)) return null
        return Files.readAllLines(file).filter { "=" in it && !it.trimStart().startsWith("#") }.associate {
            it.substringBefore('=').trim() to it.substringAfter('=').trim().trim('"', '\'')
        }
    }

    private class Memory : SecretStore {
        private val entries = HashMap<String, String>()
        override fun write(name: String, secret: String) {
            entries[name] = secret
        }
        override fun read(name: String) = entries[name]
        override fun delete(name: String) {
            entries.remove(name)
        }
    }

    private fun engine(session: PlaybackSession): MpvPlayer? =
        runCatching { PlaybackSession::class.java.getDeclaredField("player").apply { isAccessible = true }.get(session) as? MpvPlayer }.getOrNull()
}
