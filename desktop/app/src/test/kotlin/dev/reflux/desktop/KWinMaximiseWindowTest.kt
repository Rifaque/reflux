package dev.reflux.desktop

import dev.reflux.desktop.engine.DesktopEnvironment
import org.junit.Assume.assumeTrue
import java.awt.Frame
import java.awt.GraphicsEnvironment
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * B-168, a window test for KDE Plasma on Wayland (it skips anywhere else): Reflux's window maximised by KWin, and restored,
 * with its content following both, three times over. KWin answers the request with a size of its own, which Java's toolkit dropped (the
 * window's frame filled the screen, the content kept its size) until it was told KWin does not reparent (`followCompositorResizes`,
 * which Reflux's start-up, and so [Shell], applies). Checked: the window's own bounds, the content's size within its insets,
 * and the size of what Compose lays out, at each step.
 */
class KWinMaximiseWindowTest {
    @Test
    fun aMaximiseAndARestoreByKWinReachTheContent() {
        assumeTrue("window tests not requested", windowTestsRequested)
        assumeTrue("not KWin on a Wayland session", kwinOnWayland())
        val root = Files.createTempDirectory("reflux-b168")
        val shell = Shell(DesktopEnvironment(root.resolve("data")))
        try {
            shell.ui { shell.window.isAlwaysOnTop = false }
            shell.await("the first window") { shell.window.isShowing && shell.window.width > 0 }
            Thread.sleep(1_000)
            val normal = shell.ui { shell.window.bounds }
            val area = shell.ui {
                val config = shell.window.graphicsConfiguration
                val insets = shell.window.toolkit.getScreenInsets(config)
                val b = config.bounds
                java.awt.Rectangle(b.x + insets.left, b.y + insets.top, b.width - insets.left - insets.right, b.height - insets.top - insets.bottom)
            }
            val sizes = { "window ${shell.window.bounds}, insets ${shell.window.insets}, content ${shell.window.contentPane.size}, work area $area" }

            // Three times: a second maximise must not be lost either.
            repeat(3) {
                shell.ui { shell.window.extendedState = Frame.MAXIMIZED_BOTH }
                shell.await("the window and its content to fill the work area", timeoutMs = 10_000, state = sizes) {
                    shell.window.width >= area.width - 2 && shell.window.height >= area.height - 2 && contentFollows(shell)
                }
                assertEquals(Frame.MAXIMIZED_BOTH, shell.ui { shell.window.extendedState } and Frame.MAXIMIZED_BOTH)

                shell.ui { shell.window.extendedState = Frame.NORMAL }
                shell.await("the window and its content back at ${normal.width} x ${normal.height}", timeoutMs = 10_000, state = sizes) {
                    shell.window.width == normal.width && shell.window.height == normal.height && contentFollows(shell)
                }
            }

            // A resize KWin makes that is not a maximise (as its keyboard resize does): asked of KWin through the root window
            // (`_NET_MOVERESIZE_WINDOW`, by wmctrl), never by Reflux. Skipped where wmctrl is not installed.
            if (runCatching { ProcessBuilder("wmctrl", "-m").start().waitFor() == 0 }.getOrDefault(false)) {
                val id = shell.ui { com.sun.jna.Native.getComponentID(shell.window) }
                val asked = ProcessBuilder("wmctrl", "-i", "-r", "0x%x".format(id), "-e", "0,60,60,1500,900").start().waitFor()
                assertEquals(0, asked, "wmctrl's request")
                shell.await("the window and its content at about 1500 x 900", timeoutMs = 10_000, state = sizes) {
                    kotlin.math.abs(shell.window.width - 1500) <= 60 && kotlin.math.abs(shell.window.height - 900) <= 60 && contentFollows(shell)
                }
            }
        } finally {
            shell.close()
            root.toFile().deleteRecursively()
        }
    }

    /** The content pane, which Compose lays out in, is the window less its insets. */
    private fun contentFollows(shell: Shell): Boolean {
        val w = shell.window
        val content = w.contentPane.size
        return content.width == w.width - w.insets.left - w.insets.right && content.height == w.height - w.insets.top - w.insets.bottom
    }

    private fun kwinOnWayland(): Boolean {
        if (GraphicsEnvironment.isHeadless() || !System.getProperty("os.name").orEmpty().startsWith("Linux")) return false
        val id = runCatching {
            java.awt.Toolkit.getDefaultToolkit()
            Class.forName("sun.awt.X11.XWM").getDeclaredMethod("getWMID").apply { isAccessible = true }.invoke(null) as Int
        }.getOrNull()
        val env = System.getenv()
        val wayland = env["XDG_SESSION_TYPE"].equals("wayland", ignoreCase = true) || !env["WAYLAND_DISPLAY"].isNullOrBlank()
        return wayland && id == TOOLKIT_KDE_WM
    }
}
