package dev.reflux.desktop

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** B-168: the toolkit is told KWin does not reparent only on a Wayland session, under KWin or a manager it does not know (B-291), and never over the user's own setting. */
class KWinResizeTest {
    private val wayland = mapOf("XDG_SESSION_TYPE" to "wayland", "WAYLAND_DISPLAY" to "wayland-0")

    @Test
    fun kwinOnWaylandNeedsIt() {
        assertTrue(nonReparentingSettingNeeded(wayland, TOOLKIT_KDE_WM))
        assertTrue(nonReparentingSettingNeeded(mapOf("WAYLAND_DISPLAY" to "wayland-1"), TOOLKIT_KDE_WM))
        assertTrue(nonReparentingSettingNeeded(mapOf("XDG_SESSION_TYPE" to "Wayland"), TOOLKIT_KDE_WM))
        // Before the window manager is known, only the session is checked.
        assertTrue(nonReparentingSettingNeeded(wayland, null))
    }

    @Test
    fun otherWindowManagersAreLeftAlone() {
        // Mutter (GNOME) reparents XWayland's windows; so do the others the toolkit knows.
        for (id in listOf(1, 2, 11, 12, 15, 16)) assertFalse(nonReparentingSettingNeeded(wayland, id), "window manager $id")
    }

    /** B-291: niri, Sway, Hyprland and labwc, whose names the toolkit does not know, do not reparent XWayland's windows either. */
    @Test
    fun aTilingCompositorOnWaylandNeedsItAndAnUnknownManagerOnX11IsLeftAlone() {
        assertTrue(nonReparentingSettingNeeded(wayland, TOOLKIT_OTHER_WM))
        assertFalse(nonReparentingSettingNeeded(mapOf("XDG_SESSION_TYPE" to "x11", "DISPLAY" to ":0"), TOOLKIT_OTHER_WM))
        assertFalse(nonReparentingSettingNeeded(wayland + ("_JAVA_AWT_WM_NONREPARENTING" to "1"), TOOLKIT_OTHER_WM), "the user's own setting wins")
    }

    /** B-291: a third of a 1920 wide screen is a tile's ordinary width, and a window that refuses it hangs over its neighbour. */
    @Test
    fun aTiledWindowMayBeAsNarrowAsAThirdOfAScreen() {
        assertTrue(TILED_MINIMUM.first <= 618f && TILED_MINIMUM.second <= 480f)
        assertFalse(desktopTiles(wayland, "Windows 11"), "and only on Linux")
    }

    @Test
    fun kwinOnX11IsLeftAlone() {
        // KWin on X11 puts windows in frames of its own: the toolkit's default is right there.
        assertFalse(nonReparentingSettingNeeded(mapOf("XDG_SESSION_TYPE" to "x11", "DISPLAY" to ":0"), TOOLKIT_KDE_WM))
        assertFalse(nonReparentingSettingNeeded(emptyMap(), TOOLKIT_KDE_WM))
        assertFalse(nonReparentingSettingNeeded(mapOf("WAYLAND_DISPLAY" to ""), TOOLKIT_KDE_WM))
    }

    @Test
    fun theUsersOwnSettingWins() {
        assertFalse(nonReparentingSettingNeeded(wayland + ("_JAVA_AWT_WM_NONREPARENTING" to "1"), TOOLKIT_KDE_WM))
        assertFalse(nonReparentingSettingNeeded(wayland + ("_JAVA_AWT_WM_NONREPARENTING" to ""), null))
        assertFalse(nonReparentingSettingNeeded(wayland + ("REFLUX_KWIN_RESIZES" to "0"), TOOLKIT_KDE_WM))
        assertTrue(nonReparentingSettingNeeded(wayland + ("REFLUX_KWIN_RESIZES" to "1"), TOOLKIT_KDE_WM))
    }

    @Test
    fun nothingHappensOffLinux() {
        assertFalse(followCompositorResizes(wayland, "Windows 11"))
        assertFalse(followCompositorResizes(wayland, "Mac OS X"))
    }
}
