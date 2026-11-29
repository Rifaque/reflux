package dev.reflux.desktop

import androidx.compose.ui.geometry.Rect
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.ui.state.PlayerPresentation
import dev.reflux.ui.state.VideoFrame
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import javax.imageio.ImageIO
import kotlin.io.path.createDirectories
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * What is seen over the Linux picture, by the pixels on the screen: what an icon says while the pointer rests on it (B2-006) and
 * the docked picture's rounded corners (B2-005, B-100), over a film of one colour nothing of Reflux's has. The screen is read by
 * FFmpeg, and **only a virtual display's or a virtual machine's** (`:99`, as CI's and tools/ci/desktop-window-tests.sh's): never a person's desktop.
 * Which renderer it ran on is in its output; on a display without OpenGL that is the fallback. `REFLUX_OVER_VIDEO` keeps the pictures.
 */
class LinuxOverVideoWindowTest {
    /** Where the screen is asked for, on a virtual machine whose host reads it: a `<name>.ask` is written, a `<name>.png` waited for. */
    private val host: File? = System.getenv("REFLUX_SCREEN_BY_HOST")?.let(::File)?.also { it.mkdirs() }
    private val kept: File? = System.getenv("REFLUX_OVER_VIDEO")?.let(::File)?.also { it.mkdirs() }

    private fun screen(name: String): BufferedImage {
        Thread.sleep(700)
        host?.let { folder ->
            File(folder, "$name.ask").writeText("")
            val done = File(folder, "$name.png.done")
            val until = System.currentTimeMillis() + 60_000
            while (!done.exists() && System.currentTimeMillis() < until) Thread.sleep(100)
            check(done.exists()) { "the host did not read the screen" }
            return ImageIO.read(File(folder, "$name.png"))
        }
        val file = kept?.let { File(it, "$name.png") } ?: File.createTempFile("reflux-screen", ".png").also { it.deleteOnExit() }
        val process = ProcessBuilder("ffmpeg", "-y", "-loglevel", "error", "-f", "x11grab", "-draw_mouse", "0", "-i", System.getenv("DISPLAY"), "-frames:v", "1", "-update", "1", file.path)
            .redirectErrorStream(true).start()
        val log = process.inputStream.bufferedReader().readText()
        check(process.waitFor(30, TimeUnit.SECONDS) && process.exitValue() == 0) { "the screen could not be read: $log" }
        return ImageIO.read(file)
    }

    /** The film's colour, as decoded: magenta, which the interface has nowhere. */
    private fun BufferedImage.film(x: Int, y: Int): Boolean = getRGB(x, y).let { c -> (c shr 16 and 255) > 150 && (c shr 8 and 255) < 90 && (c and 255) > 150 }

    private fun film(output: Path, picture: String = "color=c=magenta:size=1280x720:rate=10:duration=300") {
        output.parent.createDirectories()
        val process = ProcessBuilder(
            "ffmpeg", "-y", "-loglevel", "error", "-f", "lavfi", "-i", picture, "-f", "lavfi", "-i", "anullsrc=duration=300",
            "-c:v", "libx264", "-preset", "ultrafast", "-pix_fmt", "yuv420p", "-c:a", "aac", "-shortest", output.toString(),
        ).redirectErrorStream(true).start()
        val log = process.inputStream.bufferedReader().readText()
        check(process.waitFor(120, TimeUnit.SECONDS) && process.exitValue() == 0) { "ffmpeg failed: $log" }
    }

    /**
     * B2-003: how sharp the picture is, by its edges. White and black bars, each edge of them in the file one pixel wide: on the
     * screen, at whatever size the picture is drawn, a step from a tenth to nine tenths of the way between them takes no more
     * pixels than the picture's own enlargement gives. The same bars blurred in the file are the control: they must be found blurred.
     */
    @Test
    fun thePictureIsSharp() {
        assumeTrue("window tests not requested", windowTestsRequested)
        assumeTrue("a Linux virtual display only", SHAPED_VIDEO && (System.getenv("DISPLAY") == ":99" || host != null))
        assumeTrue("libmpv and ffmpeg are needed", needs("libmpv and ffmpeg", SampleMedia.available))
        val root = Files.createTempDirectory("reflux-sharp")
        val bars = "color=c=black:size=1280x720:rate=10:duration=60,geq=lum='if(mod(floor(X/64),2),235,16)':cb=128:cr=128"
        film(root.resolve("Media/Bars (2020)/Bars.2020.mkv"), bars)
        film(root.resolve("Media/Smear (2021)/Smear.2021.mkv"), "$bars,gblur=sigma=5")
        val environment = DesktopEnvironment(root.resolve("data"))
        environment.addLocalFolder(root.resolve("Media"))
        runBlocking { environment.pipeline.refresh() }
        val shell = Shell(environment)
        try {
            shell.awaitShown("Recently Added")
            val sharp = edges(shell, "Bars, 2020", "bars")
            assertTrue(sharp.first.size >= 15, "the bars are there: ${sharp.first}")
            assertTrue(sharp.first.max() <= sharp.second, "every edge is sharp: $sharp")
            shell.ui { shell.app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
            shell.awaitShown("Recently Added")
            val smeared = edges(shell, "Smear, 2021", "smear")
            assertTrue(smeared.first.size >= 15 && smeared.first.all { it > smeared.second }, "a blurred picture is found blurred: $smeared")
        } finally {
            shell.close()
            root.toFile().deleteRecursively()
        }
    }

    /** How many pixels each of the bars' edges takes as [card] plays, and the most that a sharp one may. */
    private fun edges(shell: Shell, card: String, name: String): Pair<List<Int>, Int> {
        shell.click(card)
        shell.awaitShown("Version")
        shell.click("Play")
        shell.await("playback") { shell.app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 1_000 } == true }
        Thread.sleep(5_000)
        val image = screen(name)
        val origin = shell.ui { shell.window.contentPane.locationOnScreen }
        val size = shell.ui { shell.window.contentPane.size }
        val scale = shell.ui { shell.window.graphicsConfiguration.defaultTransform.scaleX }
        val y = ((origin.y + size.height / 2) * scale).roundToInt()
        val row = (((origin.x + 4) * scale).roundToInt() until ((origin.x + size.width - 4) * scale).roundToInt().coerceAtMost(image.width)).map { image.getRGB(it, y) and 255 }
        // Each change from one bar to the next: how many pixels lie between a tenth and nine tenths of the way.
        val widths = ArrayList<Int>()
        var between = 0
        var side = row.first() > 127
        for (v in row) {
            if (v in 40..215) between++
            else {
                if ((v > 127) != side) { widths += between; side = v > 127 }
                between = 0
            }
        }
        val enlarged = minOf(size.width * scale / 1280.0, size.height * scale / 720.0)
        println("over the picture: ${if (shell.integratedPicture != null) "integrated" else "fallback"} renderer, $name: edges $widths px wide, the picture drawn ${"%.2f".format(enlarged)} times its size")
        shell.ui { shell.app.playback?.close() }
        shell.await("the player to be gone") { shell.app.playback == null }
        return widths to 2 + enlarged.roundToInt()
    }

    @Test
    fun whatIsOverThePictureIsSeenAndItsCornersAreRound() {
        assumeTrue("window tests not requested", windowTestsRequested)
        assumeTrue("a Linux virtual display only", SHAPED_VIDEO && (System.getenv("DISPLAY") == ":99" || host != null))
        assumeTrue("libmpv and ffmpeg are needed", needs("libmpv and ffmpeg", SampleMedia.available))
        val root = Files.createTempDirectory("reflux-over-video")
        film(root.resolve("Media/One Colour (2020)/One.Colour.2020.mkv"))
        val environment = DesktopEnvironment(root.resolve("data"))
        environment.addLocalFolder(root.resolve("Media"))
        runBlocking { environment.pipeline.refresh() }
        val shell = Shell(environment)
        try {
            shell.awaitShown("Recently Added")
            shell.click("One Colour, 2020")
            shell.awaitShown("Version")
            shell.click("Play")
            shell.await("playback") { shell.app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 1_000 } == true }
            val scale = shell.ui { shell.window.graphicsConfiguration.defaultTransform.scaleX }
            val origin = shell.ui { shell.window.contentPane.locationOnScreen }
            fun x(v: Float) = (origin.x * scale + v).roundToInt()
            fun y(v: Float) = (origin.y * scale + v).roundToInt()
            println("over the picture: ${if (shell.integratedPicture != null) "integrated" else "fallback"} renderer, scale $scale")

            // Every icon of the player's that says what it is, at the top and at the bottom.
            var looked = 0
            for (name in listOf("Minimize player", "Subtitles", "Audio", "Pause")) {
                shell.hoverSurface(0.5f, 0.5f)
                shell.hoverSurface(0.52f, 0.5f)
                if (!shell.shows(name, exact = false)) { println("over the picture: no \"$name\" here"); continue }
                val icon = shell.boundsOf(name, exact = false)
                val above = icon.top > shell.ui { shell.window.contentPane.height } * scale / 2
                // Where the label goes: above an icon at the foot, under one at the top; clear of the controls' own block at the top.
                val area = if (above) Rect(icon.center.x - 20f, icon.top - 30f, icon.center.x + 20f, icon.top - 10f) else Rect(icon.center.x - 20f, icon.bottom + 10f, icon.center.x + 20f, icon.bottom + 30f)
                val before = screen("label-$name-before")
                shell.hover(name, exact = false)
                Thread.sleep(900)
                val after = screen("label-$name")
                var changed = 0
                var film = 0
                var all = 0
                for (py in y(area.top) until y(area.bottom)) for (px in x(area.left) until x(area.right)) {
                    all++
                    if (after.film(px, py)) film++
                    if (after.getRGB(px, py) != before.getRGB(px, py)) changed++
                }
                println("over the picture: \"$name\" $icon label area $area: ${changed * 100 / all}% changed, ${film * 100 / all}% still the film")
                assertTrue(changed > all / 2 && film < all / 10, "\"$name\" says what it is above the picture: $changed of $all changed, $film still the film")
                looked++
            }
            assertTrue(looked >= 2, "only $looked of the player's icons were found")

            shell.hoverSurface(0.5f, 0.5f)
            shell.click("Minimize player")
            shell.await("the dock") { shell.app.playback?.presentation == PlayerPresentation.MINI && shell.app.videoFrame is VideoFrame.Docked }
            for (size in listOf(null, 1180 to 760, 1400 to 900)) {
                size?.let { (w, h) -> shell.ui { shell.window.setSize(w, h) } }
                Thread.sleep(1_500)
                shell.hoverSurface(-1.5f, -1.5f)
                val dock = assertNotNull(shell.ui { (shell.app.videoFrame as? VideoFrame.Docked)?.bounds })
                val image = screen("dock-${size?.first ?: "first"}")
                val (l, t, r, b) = listOf(x(dock.left), y(dock.top), x(dock.right) - 1, y(dock.bottom) - 1)
                assertTrue(image.film((l + r) / 2, (t + b) / 2), "the film is playing in the dock at $dock")
                // Along each corner's diagonal, the first pixel of the film: with a square corner the corner itself.
                val reach = listOf(Triple(l, t, 1 to 1), Triple(r, t, -1 to 1), Triple(l, b, 1 to -1), Triple(r, b, -1 to -1)).map { (cx, cy, way) ->
                    (0..20).first { image.film(cx + it * way.first, cy + it * way.second) }
                }
                println("over the picture: docked at $dock (${shell.window.width}x${shell.window.height}): the film starts $reach px along the corners' diagonals")
                assertTrue(reach.all { it >= 2 }, "no corner is square: $reach")
                assertTrue(reach.max() - reach.min() <= 2, "and all are alike: $reach")
                // The straight edges are the film's, so it is the corners and not the whole that is drawn smaller.
                assertEquals(listOf(true, true, true, true), listOf(image.film((l + r) / 2, t + 1), image.film((l + r) / 2, b - 1), image.film(l + 1, (t + b) / 2), image.film(r - 1, (t + b) / 2)), "the edges at $dock")
            }
            shell.ui { shell.app.playback?.close() }
            shell.await("the player to be gone") { shell.app.playback == null }
        } finally {
            shell.close()
            root.toFile().deleteRecursively()
        }
    }
}
