package dev.reflux.desktop

import dev.reflux.core.playback.PlayerStatus
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.ui.state.PlayerPresentation
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.awt.Color
import java.awt.Point
import java.awt.Robot
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import javax.swing.JFrame
import javax.swing.JTextField
import kotlin.concurrent.thread
import kotlin.io.path.createDirectories
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A click on the picture while another program is the active one makes Reflux the active window, and is still the click it was
 * (B-294). The other program is a process of its own, and the pointer and the keys are the system's, through [Robot].
 *
 * It takes the pointer and the keyboard, so it is for a machine nobody is using: `-Preflux.windowTests=true` with
 * `REFLUX_POINTER_TESTS=1`.
 */
class ClickActivatesWindowTest {
    @Test
    fun aClickOnThePictureMakesRefluxTheActiveWindowAndStillPauses() {
        assumeTrue("not requested", windowTestsRequested && System.getenv("REFLUX_POINTER_TESTS") == "1")
        assumeTrue("libmpv and ffmpeg are needed", needs("libmpv and ffmpeg", SampleMedia.available))
        val root = Files.createTempDirectory("reflux-click")
        val media = root.resolve("Media")
        val film = media.resolve("Night Drive (2021)/Night.Drive.2021.720p.mkv").also { it.parent.createDirectories() }
        SampleMedia.video(film, seconds = 150)
        val environment = DesktopEnvironment(root.resolve("data"))
        environment.addLocalFolder(media)
        runBlocking { environment.pipeline.refresh() }
        val robot = Robot().apply { autoDelay = 40 }
        var other: Process? = null
        fun click(at: Point) {
            robot.mouseMove(at.x, at.y)
            Thread.sleep(150)
            robot.mousePress(InputEvent.BUTTON1_DOWN_MASK)
            robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK)
        }
        try {
            Shell(environment).use { shell ->
                shell.ui { shell.window.setBounds(20, 20, 1000, 640) }
                shell.await("the film on Home") { shell.shows("Night Drive") }
                shell.ui { shell.app.play(environment.library.movies().first().item.id) }
                shell.await("the film to play") { shell.app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 500 } == true }
                val session = assertNotNull(shell.ui { shell.app.playback })
                other = ProcessBuilder(
                    ProcessHandle.current().info().command().get(), "-cp", System.getProperty("java.class.path"), "dev.reflux.desktop.OtherProgram",
                ).redirectErrorStream(true).start()

                val otherIsActive = AtomicBoolean()
                other!!.inputStream.bufferedReader().let { said -> thread(isDaemon = true) { said.forEachLine { otherIsActive.set(it == OtherProgram.ACTIVE) } } }

                /** The other program becomes the active one: by a click on it, or by Alt+Tab where Reflux covers it. */
                fun away() {
                    val ends = System.nanoTime() + TimeUnit.SECONDS.toNanos(20)
                    while (!otherIsActive.get() && System.nanoTime() < ends) {
                        if (shell.ui { shell.window.bounds.contains(OtherProgram.MIDDLE) }) {
                            robot.keyPress(KeyEvent.VK_ALT)
                            robot.keyPress(KeyEvent.VK_TAB)
                            robot.keyRelease(KeyEvent.VK_TAB)
                            robot.keyRelease(KeyEvent.VK_ALT)
                        } else click(OtherProgram.MIDDLE)
                        Thread.sleep(800)
                    }
                    assertTrue(otherIsActive.get(), "the other program is the active one")
                    assertFalse(shell.ui { shell.window.isFocused }, "and Reflux is not")
                    Thread.sleep(600)
                    assertTrue(otherIsActive.get(), "Reflux does not take the focus back by itself")
                }

                /** A point on the picture that is no control's, whatever shape the player has. */
                fun picture() = shell.ui {
                    val surface = shell.find { it.name == VideoSurface.NAME && it.isShowing }
                    val at = surface?.locationOnScreen ?: shell.window.locationOnScreen
                    val size = surface?.size ?: shell.window.size
                    Point(at.x + size.width / 2, at.y + size.height / 3)
                }

                /** Away, over the picture without a click, and then a click on it: Reflux is the active window. */
                fun comesForward(where: String) {
                    away()
                    picture().let { robot.mouseMove(it.x - 30, it.y); Thread.sleep(500) }
                    assertFalse(shell.ui { shell.window.isFocused }, "$where: moving the pointer over Reflux takes nothing")
                    robot.mouseWheel(1)
                    Thread.sleep(400)
                    assertFalse(shell.ui { shell.window.isFocused }, "$where: nor does the wheel")
                    click(picture())
                    shell.await("$where: Reflux to be the active window") { shell.window.isFocused }
                }

                /** The same click pauses or plays, once, and the system's own key then goes to Reflux. */
                fun stillPauses(where: String) {
                    val was = session.state.value.status
                    comesForward(where)
                    val now = if (was == PlayerStatus.PLAYING) PlayerStatus.PAUSED else PlayerStatus.PLAYING
                    shell.await("$where: the click to do its work", state = { "${session.state.value.status}" }) { session.state.value.status == now }
                    Thread.sleep(700)
                    assertEquals(now, session.state.value.status, "$where: once, not twice")
                    val at = session.state.value.positionMs
                    robot.keyPress(KeyEvent.VK_RIGHT)
                    robot.keyRelease(KeyEvent.VK_RIGHT)
                    shell.await("$where: the arrow to seek", state = { "from $at to ${session.state.value.positionMs}" }) { session.state.value.positionMs >= at + 9_000 }
                    // So do the volume's keys: the system's own volume, where Reflux reaches it.
                    val loud = session.volumeReading()
                    robot.keyPress(KeyEvent.VK_DOWN)
                    robot.keyRelease(KeyEvent.VK_DOWN)
                    shell.await("$where: Down to be quieter", state = { "${session.volumeReading()} from $loud" }) { session.volumeReading().level < loud.level }
                    robot.keyPress(KeyEvent.VK_UP)
                    robot.keyRelease(KeyEvent.VK_UP)
                    shell.await("$where: Up to be as loud as before", state = { "${session.volumeReading()} from $loud" }) { session.volumeReading().level == loud.level }
                    println("CLICK $where: active, ${session.state.value.status}, the arrows seek and change the volume (${loud.level}, the system's: ${loud.system})")
                }

                for (round in 1..3) stillPauses("in a window, $round")
                shell.ui { shell.window.extendedState = JFrame.MAXIMIZED_BOTH }
                Thread.sleep(1_500)
                stillPauses("maximized")
                shell.ui { shell.window.extendedState = JFrame.NORMAL }
                Thread.sleep(1_000)
                shell.ui { shell.app.platform.requestFullscreen(true) }
                Thread.sleep(2_000)
                stillPauses("in fullscreen")
                assertTrue(shell.ui { shell.app.platform.fullscreen }, "still in fullscreen")
                shell.ui { shell.app.platform.requestFullscreen(false) }
                Thread.sleep(1_500)

                // Beside a page the picture is the way back to the player: the click opens it, and Reflux comes forward.
                shell.ui { session.collapse() }
                shell.await("the mini-player") { session.presentation == PlayerPresentation.MINI }
                Thread.sleep(1_500)
                if (shell.find { it.name == VideoSurface.NAME && it.isShowing } != null) {
                    comesForward("the mini-player")
                    shell.await("the click to open the player") { session.presentation == PlayerPresentation.FULL }
                    println("CLICK the mini-player: active, and the player is open")
                }
                assertTrue(shell.ui { shell.app.playback === session }, "one playback throughout")
            }
        } finally {
            other?.destroyForcibly()
        }
    }
}

/** Another program: a window with a text field, at the right of the screen. It says when it is the active one, and when no more. */
internal object OtherProgram {
    private const val LEFT = 1060
    val MIDDLE = Point(LEFT + 100, 160)
    const val ACTIVE = "active"

    @JvmStatic
    fun main(arguments: Array<String>) {
        JFrame("Other program").apply {
            defaultCloseOperation = JFrame.EXIT_ON_CLOSE
            contentPane.add(JTextField("keys").apply { background = Color.WHITE })
            setBounds(LEFT, 60, 200, 200)
            addWindowFocusListener(object : WindowAdapter() {
                override fun windowGainedFocus(event: WindowEvent) = println(ACTIVE)
                override fun windowLostFocus(event: WindowEvent) = println("not active")
            })
            isVisible = true
        }
    }
}
