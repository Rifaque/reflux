package dev.reflux.desktop

import java.awt.GraphicsEnvironment
import java.awt.Toolkit

/**
 * B-168: under KDE Plasma on Wayland, Reflux's window follows KWin's own resizes (maximise, restore, a keyboard resize).
 *
 * Java's X11 toolkit takes KWin, which it recognises by name, for a window manager that puts every window inside a frame
 * window of its own (reparenting), and until a window has been put in one it drops each size the window manager gives it
 * (`XDecoratedPeer.handleConfigureNotifyEvent`: "visible but not reparented, skipping"). KWin on Wayland manages XWayland's
 * windows without reparenting them, so that moment never comes: a maximised Reflux had KWin's frame fill the screen while
 * the toolkit, and everything Reflux lays out, kept the size before. It also kept insets of its own guessing (25, 5, 5, 5)
 * instead of KWin's frame (B-167's strip). Reproduced with a plain AWT frame and a Swing one under KWin 6.6.7 on Wayland
 * (RC 1 Part 6): no Reflux code is involved.
 *
 * The toolkit's switch for window managers that do not reparent (what `_JAVA_AWT_WM_NONREPARENTING` sets, read once) makes
 * it take every size and KWin's own frame extents; with it the same frame followed the maximise and the restore. It is set
 * only where that is the case: a Wayland session, Java's X11 toolkit, and KWin as the window manager. KWin on X11 does
 * reparent, and so do GNOME's and the others the toolkit knows; nothing changes there, nor where the variable is already set.
 * Needs `--add-opens java.desktop/sun.awt.X11=ALL-UNNAMED`, as [nameTheWindowClass] does; without it nothing changes.
 *
 * @return whether the switch was set.
 */
internal fun followKWinResizes(
    env: Map<String, String> = System.getenv(),
    os: String = System.getProperty("os.name").orEmpty(),
): Boolean {
    if (!os.startsWith("Linux") || GraphicsEnvironment.isHeadless()) return false
    if (!kwinSettingNeeded(env, null)) return false
    return runCatching {
        if (Toolkit.getDefaultToolkit().javaClass.name != "sun.awt.X11.XToolkit") return false
        val xwm = Class.forName("sun.awt.X11.XWM")
        val id = xwm.getDeclaredMethod("getWMID").apply { isAccessible = true }.invoke(null) as Int
        if (!kwinSettingNeeded(env, id)) return false
        xwm.getDeclaredField("awtWMNonReparenting").apply { isAccessible = true }.setInt(null, 1)
        true
    }.getOrDefault(false)
}

/**
 * Whether the toolkit must be told KWin does not reparent: a Wayland session, the variable not set by the user, and (once
 * known, [wmId] being the toolkit's own number for the window manager) KWin. Null [wmId]: not asked yet.
 */
internal fun kwinSettingNeeded(env: Map<String, String>, wmId: Int?): Boolean {
    val wayland = env["XDG_SESSION_TYPE"].equals("wayland", ignoreCase = true) || !env["WAYLAND_DISPLAY"].isNullOrBlank()
    // REFLUX_KWIN_RESIZES=0 leaves the toolkit as it was (a way back, and the comparison B-168's window test is checked by).
    if (!wayland || env.containsKey("_JAVA_AWT_WM_NONREPARENTING") || env["REFLUX_KWIN_RESIZES"] == "0") return false
    return wmId == null || wmId == TOOLKIT_KDE_WM
}

/** The toolkit's number for KWin (`sun.awt.X11.XWM.KDE2_WM`), stable since JDK 1.4. */
internal const val TOOLKIT_KDE_WM = 8
