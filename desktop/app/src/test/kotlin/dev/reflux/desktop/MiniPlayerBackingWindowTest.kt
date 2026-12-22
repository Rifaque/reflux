package dev.reflux.desktop

import com.sun.jna.Native
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.PlayerPresentation
import dev.reflux.ui.state.VideoFrame
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.awt.Color
import java.awt.Component
import java.awt.Container
import java.awt.GraphicsEnvironment
import java.awt.Rectangle
import java.awt.Robot
import java.awt.event.KeyEvent
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import javax.imageio.ImageIO
import kotlin.io.path.createDirectories
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * B2-007: the corners cut from the mini-player's picture on Windows are the dock's own colour, whatever of the page is behind the
 * dock. The page is scrolled, bright and dark posters going by beneath, and at every step the pixels in the four corners cut from
 * the picture are read beside the dock's pixels next to them; the same at other window sizes and on every display there is.
 * Opens a window, so only on request (`-Preflux.windowTests=true`); reads only the part of the screen Reflux's dock is on.
 */
class MiniPlayerBackingWindowTest {
    private val root: Path = Files.createTempDirectory("reflux-backing")
    private lateinit var shell: Shell
    private val seen = mutableListOf<String>()
    private var worst = 0

    private fun surface(): Component? {
        fun walk(c: Component): Component? = if (c.name == VideoSurface.NAME && c.isShowing) c else (c as? Container)?.components?.firstNotNullOfOrNull(::walk)
        return walk(shell.window)
    }

    private fun docked() = shell.app.playback?.presentation == PlayerPresentation.MINI && shell.app.videoFrame is VideoFrame.Docked && shell.overlay != null && surface() != null

    /** How far each cut corner is from the dock beside it, in the brightest channel; top left, top right, bottom left, bottom right. */
    private fun look(step: String) {
        // The picture in the toolkit's units and in pixels; on every display its place on the grab is 16 units in, to a pixel.
        val window = EdgeRect()
        val (area, scale) = shell.ui {
            val surface = surface() ?: return@ui null
            BackingUser32.INSTANCE.GetWindowRect(Native.getComponentPointer(surface), window)
            val at = surface.locationOnScreen
            Rectangle(at.x - 16, at.y - 16, surface.width + 32, surface.height + 32) to shell.window.graphicsConfiguration.defaultTransform.scaleX
        } ?: return
        val grab = Robot().createMultiResolutionScreenCapture(area).resolutionVariants.last() as BufferedImage
        val inset = Math.round(16 * scale).toInt()
        val box = Rectangle(inset, inset, window.right - window.left, window.bottom - window.top)
        val left = box.x; val right = box.x + box.width; val top = box.y; val bottom = box.y + box.height
        fun at(x: Int, y: Int): IntArray? {
            if (x !in 0 until grab.width || y !in 0 until grab.height) return null
            return grab.getRGB(x, y).let { intArrayOf(it shr 16 and 255, it shr 8 and 255, it and 255) }
        }
        val apart = listOf(left to 1, right - 1 to -1).flatMap { (x, dx) ->
            // Beside the picture a little above or below its middle of the side is the dock; its own outer corners are not.
            listOf(top + 2 to top + 60, bottom - 3 to bottom - 60).map { (y, beside) ->
                val cut = at(x + 2 * dx, y); val dock = at(x - 4 * dx, beside)
                if (cut == null || dock == null) throw AssertionError("$step: $box is outside the grab, ${grab.width} x ${grab.height}") else (0..2).maxOf { kotlin.math.abs(cut[it] - dock[it]) }
            }
        }
        if (apart.any { it > worst }) {
            System.getenv("REFLUX_BACKING_OUT")?.let { File(it).mkdirs(); ImageIO.write(grab, "png", File(it, "$step.png")) }
        }
        worst = maxOf(worst, apart.max())
        seen += "$step scale=$scale apart=$apart"
    }

    /** The page under the window's middle, by [notches] of the wheel. */
    private fun scroll(notches: Int) = shell.ui {
        val pane = shell.window.contentPane
        val x = pane.width / 2; val y = pane.height / 3
        val target = javax.swing.SwingUtilities.getDeepestComponentAt(pane, x, y) ?: pane
        val at = javax.swing.SwingUtilities.convertPoint(pane, x, y, target)
        target.dispatchEvent(java.awt.event.MouseWheelEvent(target, java.awt.event.MouseEvent.MOUSE_WHEEL, System.currentTimeMillis(), 0, at.x, at.y, 0, false, java.awt.event.MouseWheelEvent.WHEEL_UNIT_SCROLL, 3, notches))
    }

    @Test
    fun theCutCornersAreTheDocksColourWhateverIsBehind() {
        assumeTrue("window tests not requested", windowTestsRequested && isWindows)
        assumeTrue("libmpv and ffmpeg are needed", needs("libmpv and ffmpeg", SampleMedia.available))
        val media = root.resolve("Media").createDirectories()
        for (n in 1..40) {
            val folder = media.resolve("Film %02d (2001)".format(n)).createDirectories()
            val film = folder.resolve("Film.%02d.2001.mkv".format(n))
            if (n == 1) SampleMedia.video(film, seconds = 120) else Files.copy(media.resolve("Film 01 (2001)/Film.01.2001.mkv"), film)
            val poster = BufferedImage(300, 450, BufferedImage.TYPE_INT_RGB)
            poster.createGraphics().apply { color = if (n % 3 == 0) Color(20, 20, 24) else Color(250, 246, 235); fillRect(0, 0, 300, 450); dispose() }
            ImageIO.write(poster, "jpg", folder.resolve("poster.jpg").toFile())
        }
        val environment = DesktopEnvironment(root.resolve("data"))
        media.addedOneAfterAnother()
        environment.addLocalFolder(media)
        runBlocking { environment.pipeline.refresh() }
        shell = Shell(environment)
        try {
            shell.awaitShown("Recently Added")
            shell.ui { shell.app.go(Destination.Movies) }
            shell.awaitShown("Film 01, 2001")
            shell.click("Film 01, 2001")
            shell.awaitShown("Version")
            shell.click("Play")
            shell.await("playback") { shell.app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 800 } == true }
            shell.key(KeyEvent.VK_I)
            shell.await("the dock") { docked() }
            shell.ui { shell.app.go(Destination.Movies) }
            shell.awaitShown("Film 02, 2001")
            Thread.sleep(1_500)
            val home = shell.ui { shell.window.bounds }
            for ((d, display) in GraphicsEnvironment.getLocalGraphicsEnvironment().screenDevices.map { it.defaultConfiguration.bounds }.withIndex()) {
                for ((w, h) in listOf(1360 to 860, 1000 to 700)) {
                    if (w > display.width - 40 || h > display.height - 80) continue
                    shell.ui { shell.window.setBounds(display.x + 20, display.y + 20, w, h) }
                    shell.await("the window there, docked") { docked() && shell.window.graphicsConfiguration.bounds == display }
                    Thread.sleep(1_200)
                    for (way in listOf(1, -1)) repeat(14) { n ->
                        scroll(way)
                        // While it goes, and at rest.
                        look("d$d-${w}x$h-${if (way > 0) "down" else "up"}-%02d-moving".format(n))
                        Thread.sleep(350)
                        look("d$d-${w}x$h-${if (way > 0) "down" else "up"}-%02d-rest".format(n))
                    }
                }
            }
            shell.ui { shell.window.bounds = home }
        } finally {
            seen.filterIndexed { i, line -> i % 8 == 0 || line.substringAfter("apart=[").trimEnd(']').split(", ").any { (it.toIntOrNull() ?: 0) > 12 } }.take(160).forEach { println("BACKING $it") }
            println("BACKING looks ${seen.size}, worst $worst")
            shell.close()
            root.toFile().deleteRecursively()
        }
        assertTrue(seen.size >= 28, "only ${seen.size} looks")
        assertTrue(worst <= 12, "a cut corner is $worst from the dock beside it")
    }
}

private interface BackingUser32 : com.sun.jna.win32.StdCallLibrary {
    @Suppress("FunctionName")
    fun GetWindowRect(window: com.sun.jna.Pointer, rectangle: EdgeRect): Boolean

    companion object {
        val INSTANCE: BackingUser32 by lazy { Native.load("user32", BackingUser32::class.java) }
    }
}
