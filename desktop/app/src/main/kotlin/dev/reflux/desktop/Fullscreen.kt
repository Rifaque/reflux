package dev.reflux.desktop

import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import kotlinx.coroutines.delay
import java.awt.Frame
import java.awt.Rectangle

/**
 * Switches the main window in and out of fullscreen without recreating it.
 *
 * The window's native handle must survive the switch, because the playing engine renders into a child of
 * it. On Windows the toolkit's own fullscreen keeps the title bar on a decorated window, so the frame is
 * removed and the window is stretched over its monitor instead (borderless fullscreen). Elsewhere the
 * toolkit's fullscreen is a real one and is used as is.
 */
internal class Fullscreen(private val window: ComposeWindow, private val state: WindowState) {
    private val borderless = if (System.getProperty("os.name").startsWith("Windows")) runCatching { Borderless(window) }.getOrNull() else null
    private var windowed = WindowPlacement.Floating
    private var bounds = Rectangle()
    private var active = false

    suspend fun set(fullscreen: Boolean) {
        if (fullscreen == active) return
        active = fullscreen
        if (borderless != null) {
            if (fullscreen) borderless.enter() else borderless.leave()
        } else if (fullscreen) {
            windowed = state.placement
            bounds = window.bounds
            state.placement = WindowPlacement.Fullscreen
            // B-167: where the toolkit keeps insets on a full-screen window (KWin through XWayland), its content is made to fill it.
            repeat(SETTLE_CHECKS) {
                delay(SETTLE_CHECK_MS)
                if (!active) return
                val screen = window.graphicsConfiguration.bounds
                fullscreenBoundsFor(window.bounds, screen, window.insets)?.let { window.bounds = it }
            }
        } else {
            state.placement = windowed
            // A window manager puts the frame back on its own schedule, and not always where it was
            // (X11 managers tend to drop it in a corner), so its place is restored once it has settled.
            if (windowed == WindowPlacement.Floating) {
                repeat(RESTORE_CHECKS) {
                    delay(RESTORE_CHECK_MS)
                    if (active) return
                    if (window.bounds != bounds) window.bounds = bounds
                }
            }
        }
    }

    private companion object {
        const val RESTORE_CHECKS = 6
        const val RESTORE_CHECK_MS = 80L
        const val SETTLE_CHECKS = 10
        const val SETTLE_CHECK_MS = 100L
    }
}

/**
 * B-167: the bounds that give a full-screen window a content area as large as its screen, or null when it has one.
 *
 * Under KDE Plasma on Wayland (through XWayland) KWin makes the window fill the screen and says it has no frame
 * (`_NET_FRAME_EXTENTS` 0, 0, 0, 0), but the toolkit keeps insets of its own (top 25, sides and bottom 5, which match
 * neither that nor the windowed frame, 28 at the top only), so the content is laid out in the window's bounds less those
 * insets: a strip is left at the right and bottom. The toolkit derives the content size from the bounds and the insets it
 * holds, so growing the bounds by exactly those insets makes the content fill the screen whichever insets are true. When
 * the insets are zero (GNOME), or the window is not at the screen's size, nothing is asked for.
 */
internal fun fullscreenBoundsFor(bounds: Rectangle, screen: Rectangle, insets: java.awt.Insets): Rectangle? {
    if (bounds != screen) return null
    if (insets.left <= 0 && insets.right <= 0 && insets.top <= 0 && insets.bottom <= 0) return null
    return Rectangle(
        screen.x - insets.left, screen.y - insets.top,
        screen.width + insets.left + insets.right, screen.height + insets.top + insets.bottom,
    )
}

private class Borderless(private val window: ComposeWindow) {
    @Suppress("FunctionName")
    private interface User32 : Library {
        fun GetWindowLongPtrW(window: Pointer, index: Int): Long
        fun SetWindowLongPtrW(window: Pointer, index: Int, value: Long): Long
        fun SetWindowPos(window: Pointer, insertAfter: Pointer?, x: Int, y: Int, width: Int, height: Int, flags: Int): Boolean
        fun MonitorFromWindow(window: Pointer, flags: Int): Pointer?
        fun GetMonitorInfoW(monitor: Pointer, info: Pointer): Boolean
    }

    private val user32 = Native.load("user32", User32::class.java)
    private var style = 0L
    private var bounds = Rectangle()
    private var maximized = false

    fun enter() {
        val handle = Native.getWindowPointer(window)
        maximized = window.extendedState and Frame.MAXIMIZED_BOTH == Frame.MAXIMIZED_BOTH
        if (maximized) window.extendedState = Frame.NORMAL
        bounds = window.bounds
        style = user32.GetWindowLongPtrW(handle, GWL_STYLE)
        val monitor = user32.MonitorFromWindow(handle, MONITOR_DEFAULTTONEAREST) ?: return
        val info = Memory(MONITORINFO_SIZE).apply { setInt(0, MONITORINFO_SIZE.toInt()) }
        if (!user32.GetMonitorInfoW(monitor, info)) return
        // rcMonitor: left, top, right, bottom in physical pixels.
        val left = info.getInt(4)
        val top = info.getInt(8)
        user32.SetWindowLongPtrW(handle, GWL_STYLE, style and (WS_CAPTION or WS_THICKFRAME).inv())
        user32.SetWindowPos(handle, null, left, top, info.getInt(12) - left, info.getInt(16) - top, SWP_NOZORDER or SWP_FRAMECHANGED)
    }

    fun leave() {
        val handle = Native.getWindowPointer(window)
        user32.SetWindowLongPtrW(handle, GWL_STYLE, style)
        user32.SetWindowPos(handle, null, 0, 0, 0, 0, SWP_NOMOVE or SWP_NOSIZE or SWP_NOZORDER or SWP_FRAMECHANGED)
        window.bounds = bounds
        if (maximized) window.extendedState = Frame.MAXIMIZED_BOTH
    }

    private companion object {
        const val GWL_STYLE = -16
        const val WS_CAPTION = 0x00C00000L
        const val WS_THICKFRAME = 0x00040000L
        const val SWP_NOSIZE = 0x0001
        const val SWP_NOMOVE = 0x0002
        const val SWP_NOZORDER = 0x0004
        const val SWP_FRAMECHANGED = 0x0020
        const val MONITOR_DEFAULTTONEAREST = 2
        const val MONITORINFO_SIZE = 40L
    }
}
