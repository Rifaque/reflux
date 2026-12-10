package dev.reflux.desktop

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** B-168: the toolkit is told KWin does not reparent only on a Wayland session under KWin, and never over the user's own setting. */
class KWinResizeTest {
    private val wayland = mapOf("XDG_SESSION_TYPE" to "wayland", "WAYLAND_DISPLAY" to "wayland-0")

    @Test
    fun kwinOnWaylandNeedsIt() {
        assertTrue(kwinSettingNeeded(wayland, TOOLKIT_KDE_WM))
        assertTrue(kwinSettingNeeded(mapOf("WAYLAND_DISPLAY" to "wayland-1"), TOOLKIT_KDE_WM))
        assertTrue(kwinSettingNeeded(mapOf("XDG_SESSION_TYPE" to "Wayland"), TOOLKIT_KDE_WM))
        // Before the window manager is known, only the session is checked.
        assertTrue(kwinSettingNeeded(wayland, null))
    }

    @Test
    fun otherWindowManagersAreLeftAlone() {
        // Mutter (GNOME) reparents XWayland's windows; so do the others the toolkit knows.
        for (id in listOf(1, 2, 3, 11, 12, 15, 16)) assertFalse(kwinSettingNeeded(wayland, id), "window manager $id")
    }

    @Test
    fun kwinOnX11IsLeftAlone() {
        // KWin on X11 puts windows in frames of its own: the toolkit's default is right there.
        assertFalse(kwinSettingNeeded(mapOf("XDG_SESSION_TYPE" to "x11", "DISPLAY" to ":0"), TOOLKIT_KDE_WM))
        assertFalse(kwinSettingNeeded(emptyMap(), TOOLKIT_KDE_WM))
        assertFalse(kwinSettingNeeded(mapOf("WAYLAND_DISPLAY" to ""), TOOLKIT_KDE_WM))
    }

    @Test
    fun theUsersOwnSettingWins() {
        assertFalse(kwinSettingNeeded(wayland + ("_JAVA_AWT_WM_NONREPARENTING" to "1"), TOOLKIT_KDE_WM))
        assertFalse(kwinSettingNeeded(wayland + ("_JAVA_AWT_WM_NONREPARENTING" to ""), null))
        assertFalse(kwinSettingNeeded(wayland + ("REFLUX_KWIN_RESIZES" to "0"), TOOLKIT_KDE_WM))
        assertTrue(kwinSettingNeeded(wayland + ("REFLUX_KWIN_RESIZES" to "1"), TOOLKIT_KDE_WM))
    }

    @Test
    fun nothingHappensOffLinux() {
        assertFalse(followKWinResizes(wayland, "Windows 11"))
        assertFalse(followKWinResizes(wayland, "Mac OS X"))
    }
}
