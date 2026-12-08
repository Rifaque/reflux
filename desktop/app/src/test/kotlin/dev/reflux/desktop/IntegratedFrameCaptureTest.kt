package dev.reflux.desktop

import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.playback.mpv.MpvPlayer
import dev.reflux.ui.state.PlaybackSession
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.io.File
import java.nio.file.Files
import kotlin.io.path.createDirectories
import kotlin.test.Test

/**
 * B-159, opt-in: plays the film `REFLUX_CAPTURE_FILM` through the real shell `REFLUX_CAPTURE_SESSIONS` times (default 10), each
 * a playback of its own, paused at `REFLUX_CAPTURE_AT_S` seconds (default 600; 0: not paused nor moved, read after 10 s of playing), and writes the integrated picture's frame texture,
 * read back from the GPU as libmpv left it, to `REFLUX_CAPTURE_OUT` as `session-NN.ppm`, with what decoded and drew it in
 * `report.txt`, and the window's own contents then (`window-NN.ppm`, FFmpeg's x11grab of that window alone). Run once with `REFLUX_RENDER_HWDEC=no` for the reference and once as it is: the frames are then compared outside
 * the test. Not a pass/fail test: evidence of what the picture holds, not what a person saw.
 */
class IntegratedFrameCaptureTest {
    private val film: File? = System.getenv("REFLUX_CAPTURE_FILM")?.let(::File)
    private val out: File? = System.getenv("REFLUX_CAPTURE_OUT")?.let(::File)
    private val sessions = System.getenv("REFLUX_CAPTURE_SESSIONS")?.toIntOrNull() ?: 10
    private val atMs = (System.getenv("REFLUX_CAPTURE_AT_S")?.toLongOrNull() ?: 600L) * 1_000

    /** Files played for a few seconds each before every capture (`REFLUX_CAPTURE_WARMUP`, `;`-separated): a session's history. */
    private val warmup = System.getenv("REFLUX_CAPTURE_WARMUP").orEmpty().split(';').filter { it.isNotBlank() }.map(::File)

    @Test
    fun capture() {
        assumeTrue("capture not requested", windowTestsRequested && film?.isFile == true && out != null)
        out!!.mkdirs()
        val root = Files.createTempDirectory("reflux-capture")
        val dir = root.resolve("Media").resolve("Capture (2020)").createDirectories()
        Files.createSymbolicLink(dir.resolve("Capture (2020).${film!!.extension}"), film.toPath())
        val warm = warmup.mapIndexed { i, f ->
            val title = "Warm ${'A' + i}"
            Files.createSymbolicLink(root.resolve("Media").resolve("$title (2020)").createDirectories().resolve("$title (2020).${f.extension}"), f.toPath())
            title
        }
        val environment = DesktopEnvironment(root.resolve("data"))
        environment.addLocalFolder(root.resolve("Media"))
        runBlocking { environment.pipeline.refresh() }
        val report = StringBuilder("hwdec requested: ${System.getenv("REFLUX_RENDER_HWDEC") ?: "(Reflux's default)"}\n")
        val shell = Shell(environment)
        try {
            for (n in 1..sessions) {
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
                shell.click("Movies")
                shell.click("Capture, 2020", exact = false)
                shell.awaitShown("Version")
                shell.click(if (shell.shows("Resume")) "Resume" else "Play")
                shell.await("playback $n") { shell.app.playback?.state?.value?.let { it.positionMs > 500 } == true }
                val session = shell.app.playback!!
                val mpv = engine(session)
                if (atMs == 0L) {
                    // As a viewer plays: no seek, the film goes on, and the picture is read while it plays.
                    Thread.sleep(PLAY_MS)
                } else {
                    mpv?.pause()
                    session.seekTo(atMs)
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
                val p = { k: String -> mpv?.property(k) ?: "-" }
                report.append(
                    "$name: ${w}x$h at ${p("time-pos")} s; vo=${p("current-vo")} hwdec-current=${p("hwdec-current")} " +
                        "dec-format=${p("video-dec-params/pixelformat")} hw-format=${p("video-dec-params/hw-pixelformat")} " +
                        "output=${p("video-params/pixelformat")} opengl-pbo=${p("opengl-pbo")}\n",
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
        const val PLAY_MS = 10_000L
    }

    private fun engine(session: PlaybackSession): MpvPlayer? =
        runCatching { PlaybackSession::class.java.getDeclaredField("player").apply { isAccessible = true }.get(session) as? MpvPlayer }.getOrNull()
}
