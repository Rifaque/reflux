package dev.reflux.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.awt.SwingPanel
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import dev.reflux.core.diagnostics.StartTrace
import dev.reflux.core.input.SemanticAction
import dev.reflux.design.Palette
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.desktop.gamepad.GamepadInput
import dev.reflux.desktop.gamepad.GamepadReader
import dev.reflux.ui.RefluxApp
import dev.reflux.ui.player.MiniPlayerSurface
import dev.reflux.ui.player.PlayerOverlay
import dev.reflux.ui.player.VideoStage
import dev.reflux.ui.player.rememberVideoPlacement
import dev.reflux.ui.state.PlayerPresentation
import dev.reflux.ui.state.VideoFrame
import dev.reflux.ui.state.AppState
import dev.reflux.ui.theme.RefluxColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.awt.AWTEvent
import java.awt.Dimension
import java.awt.KeyEventDispatcher
import java.awt.KeyboardFocusManager
import java.awt.Point
import java.awt.Toolkit
import java.awt.event.AWTEventListener
import java.awt.event.KeyEvent
import java.awt.event.MouseEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.awt.image.BufferedImage
import javax.swing.SwingUtilities
import androidx.compose.runtime.CompositionLocalProvider
import dev.reflux.ui.state.syncMonitoringSchedule
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onGloballyPositioned
import dev.reflux.ui.player.LocalVideoCutouts
import dev.reflux.ui.player.VideoCutouts
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas

fun main(args: Array<String>) {
    // Reflux Setup for Linux (LINUX-04): it installs this Reflux and opens no library.
    if (dev.reflux.desktop.setup.SetupMain.wants(args)) kotlin.system.exitProcess(dev.reflux.desktop.setup.SetupMain.run(args))
    // An update of a Reflux from an archive: the new one puts itself in the place of the one that has just closed, and ends (PortableUpdate).
    if (PortableUpdate.ARGUMENT in args) kotlin.system.exitProcess(PortableUpdate.run(args))
    // A scheduled run (BG-03, BG-04): no window, no single-instance claim, and it ends when it has checked.
    if (dev.reflux.desktop.engine.monitor.BACKGROUND_CHECK_ARGUMENT in args) kotlin.system.exitProcess(runBackgroundCheck())
    StartupTrace.begin()
    StartTrace.mark("main")
    // Before any window, thread, or engine: libmpv needs the numeric locale to be C (B-031; NumericLocale).
    dev.reflux.playback.mpv.NumericLocale.prepareProcess()
    prepareToolkit()
    // Before the library is opened: a Reflux that is already open comes forward, and this one opens nothing (B-103).
    // SRC-08: a video named on the command line ("Open with"): read as hostile input, and handed to the Reflux that is already open.
    val opening = dev.reflux.core.intake.OpenRequests.fromArguments(args)
    val launched = SingleInstance.launch(dev.reflux.desktop.engine.AppDirectories.data(), open = opening)
    if (launched !is SingleInstance.Launch.Opens) return
    StartTrace.mark("alone")
    // A scheduled check that is reading the library ends its pass and lets go, within five seconds (AC-BG-01-4).
    runCatching { dev.reflux.library.FilePassLock(dev.reflux.desktop.engine.AppDirectories.data().toFile()).openApplication() }
    val environment = try {
        DesktopEnvironment().also { StartTrace.mark("environment") }
    } catch (e: dev.reflux.library.NewerLibraryException) {
        // A library from a newer Reflux is left exactly as it is; the person is told why this one will not open it.
        sayLibraryNotOpened(newerLibraryMessage(e)) { dialog -> launched.instance?.onAsked { bringForward(dialog) } }
        launched.instance?.close()
        return
    } catch (e: dev.reflux.library.LibraryBackupException) {
        // The library has to change its format and could not be copied first: it is left as it is, and nothing was begun.
        sayLibraryNotOpened(e.message!!) { dialog -> launched.instance?.onAsked { bringForward(dialog) } }
        launched.instance?.close()
        return
    }
    launched.why?.let(environment.diagnostics::record)
    runReflux(
        environment,
        onStarted = { running ->
            launched.instance?.onOpened = { target -> running.app.openFromOutside(target) }
            opening?.let(running.app::openFromOutside)
            launched.instance?.onAsked { bringForward(running.window) }
        },
        onLeaving = { launched.instance?.leaving() },
    )
}

/**
 * What the schedule starts (BG-03, BG-04): the library's check of every source, with this system's notifications, over the same library as the
 * application. A library it cannot open (a newer one, a copy that could not be made) is left as it is.
 */
internal fun runBackgroundCheck(): Int {
    System.setProperty("java.awt.headless", "true")
    dev.reflux.playback.mpv.NumericLocale.prepareProcess()
    val environment = try {
        // A locked keyring is passed over: only the application asks for it to be opened, as somebody is there to answer (B-264).
        DesktopEnvironment()
    } catch (ignored: dev.reflux.library.NewerLibraryException) {
        // A newer Reflux's library is left to it: a scheduled check that cannot read it has nothing to tell.
        return 0
    } catch (ignored: dev.reflux.library.LibraryBackupException) {
        // Its copy before a change could not be made, so nothing is changed: the next start of the application says why.
        return 0
    }
    return dev.reflux.desktop.engine.monitor.BackgroundCheck.run(environment)
}

/**
 * Settings the toolkit reads once, when it starts, so they are made before the first window.
 *
 * On Windows, Java2D's own Direct3D pipeline is turned off (an explicit `-Dsun.java2d.d3d` is respected). B-002: with it on,
 * the player's controls window (a transparent window over the video, VideoOverlay) was given its size unscaled on a display
 * whose scale differs from the primary's. Measured at 150% beside a 125% primary: 1010 x 1044 device pixels over a
 * 1514 x 1566 picture, so the title, the transport and the close button fell outside it. The toolkit's own record of the
 * window was right; only its native size was wrong, and only for a translucent window with this pipeline on (measured with
 * Compose's own dialog outside Reflux: an opaque one, or this pipeline off, is sized right on both displays). Compose draws
 * through Skia's own Direct3D, not Java2D's, so nothing Reflux shows is drawn differently; only the toolkit's few plain Swing
 * windows (a message box) are painted in software. Moving the window with its title bar is what the walk did.
 */
internal fun prepareToolkit(os: String = System.getProperty("os.name").orEmpty()) {
    if (os.startsWith("Windows") && System.getProperty(JAVA2D_D3D) == null) System.setProperty(JAVA2D_D3D, "false")
}

internal const val JAVA2D_D3D = "sun.java2d.d3d"

/**
 * Says, in a window of the system's own, why this library is not opened ([message]); then Reflux ends.
 * [shown] is given that window, so that launching Reflux again brings it forward instead of saying nothing (B-103).
 */
internal fun sayLibraryNotOpened(message: String, shown: (java.awt.Window) -> Unit = {}) {
    System.err.println(message)
    if (!java.awt.GraphicsEnvironment.isHeadless()) {
        runCatching {
            javax.swing.JOptionPane(message, javax.swing.JOptionPane.WARNING_MESSAGE).createDialog("Reflux").apply {
                shown(this)
                isVisible = true
                dispose()
            }
        }
    }
}

/** What the person is told: what happened, that nothing was changed, and what to do. */
internal fun newerLibraryMessage(e: dev.reflux.library.NewerLibraryException): String =
    "This library was created by a newer version of Reflux, and this version can't safely open it.\n\n" +
        "Nothing in it was changed. Install the latest Reflux to use it again.\n\n" +
        "Library: ${e.file}\n(library format ${e.found}; this version of Reflux understands up to ${e.supported})" +
        e.backup?.let { "\n\nA copy from before the change, which this version can open: $it" }.orEmpty()

/** A running desktop shell, for end-to-end tests that drive the real window. */
internal class RunningReflux(
    val app: AppState,
    val window: ComposeWindow,
    val exit: () -> Unit,
    /** Where the Linux integrated picture is drawn, in the window's pixels, while it is (B-084); null otherwise. For tests. */
    val integratedPicture: () -> androidx.compose.ui.geometry.Rect? = { null },
    /** Frames the Linux integrated picture has rendered in this playback (B-084); null without it. For tests. */
    val integratedFrames: () -> Int? = { null },
    /** Reads the Linux integrated picture's frame texture back at the next draw (B-159); false without it. For tests. */
    val integratedCapture: ((ByteArray, Int, Int) -> Unit) -> Boolean = { false },
)

/**
 * Runs the desktop shell on [environment] until its window is closed.
 *
 * @param exitProcess false keeps the JVM alive afterwards (tests).
 * @param gamepads where controllers are read from; null on platforms without a reader.
 * @param onStarted called on the UI thread once the window exists.
 */
internal fun runReflux(
    environment: DesktopEnvironment,
    exitProcess: Boolean = true,
    gamepads: GamepadReader? = GamepadInput.platformReader(),
    /** Called once the viewer has asked to close, before what was playing is saved. */
    onLeaving: () -> Unit = {},
    onStarted: (RunningReflux) -> Unit = {},
) {
    val platform = DesktopPlatform(environment)
    // Which build wrote what follows (docs/release/VERSIONING.md).
    environment.diagnostics.record("Reflux ${platform.build.label} started")
    // B-063: the Linux desktop's scale Reflux applies itself, where the toolkit leaves it out.
    LinuxDisplayScale.extra.takeIf { it != 1f }?.let { environment.diagnostics.record("The desktop's scale is applied by Reflux: x$it over the toolkit's") }
    dev.reflux.playback.mpv.NumericLocale.adjustedFrom?.let { environment.diagnostics.record("The numeric locale was $it; it is C for libmpv (language and formats are unchanged)") }
    // CACHY-001: before the first window, so docks and desktop entries can tell Reflux's windows apart.
    if (System.getProperty("os.name").orEmpty().startsWith("Linux") && !nameTheWindowClass()) {
        environment.diagnostics.record("The window class could not be set; docks may not show Reflux's icon")
    }
    // B-168, B-291: before the first window, so the sizes KWin, niri and the like give it on Wayland reach Reflux's content.
    if (followCompositorResizes()) environment.diagnostics.record("Wayland: the toolkit takes the compositor's sizes (B-168, B-291)")
    // A dock finds Reflux's logo only through its desktop entry: a packaged Reflux keeps one (LinuxDesktopEntry).
    runCatching {
        LinuxDesktopEntry.keep(LinuxDesktopEntry.launcher(), LinuxDesktopEntry.dataHome(), environment.diagnostics.file.parent)
    }.getOrNull()?.let(environment.diagnostics::record)
    application(exitProcessOnExit = exitProcess) {
        // The last line of defence: a failure nobody handled is written down instead of ending the app.
        val scope = rememberCoroutineScope { CoroutineExceptionHandler { _, error -> platform.report("An unexpected error was not handled", error) } }
        StartTrace.mark("composition")
        val app = remember {
            AppState(environment.library, environment.pipeline, environment.registry::resolve, platform, scope).also { state ->
                state.start()
                // The schedule for background checks says what the profiles want, also for a library set up before this build (NOTIF-06).
                state.syncMonitoringSchedule()
                // Copies are made for as long as Reflux runs, whatever screen is open.
                environment.startOffline(scope)
                // B-174: a keyring unlocked after the start gives the sign-ins back without a restart.
                environment.startKeyringWatch(scope) { SwingUtilities.invokeLater { state.invalidate() } }
                // What is observed of the display and decoding changes what Best Version says; pages read it again.
                environment.capabilities.onChange = { SwingUtilities.invokeLater { state.invalidate() } }
                scope.launch(Dispatchers.IO) {
                    // Once the library's first refresh has had the machine to itself.
                    delay(DECODE_PROBE_DELAY_MS)
                    environment.probeDecoding()
                }
            }
        }
        // The window opens at the same size for the eye on a scaled Linux desktop (B-063), within the screen.
        val windowState = rememberWindowState(size = scaledWindowSize(1360f, 860f), position = WindowPosition.Aligned(Alignment.Center))

        // What was playing is saved, and its engine gone, before the process goes away.
        val leave: () -> Unit = {
            onLeaving()
            scope.launch {
                // Whatever becomes of ending it, Reflux closes: one that stayed would keep the next from opening (B-103).
                try {
                    if (withTimeoutOrNull(LEAVE_PATIENCE_MS) { app.finishPlayback() } == null) platform.report("The playback did not end in time as Reflux closed")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    platform.report("Ending the playback as Reflux closed failed", e)
                } finally {
                    exitApplication()
                }
            }
        }

        // An update that is ready is put in place once Reflux has closed, as its window is closed.
        platform.closeForUpdate = leave

        Window(
            onCloseRequest = {
                leave()
            },
            state = windowState,
            title = "Reflux",
            icon = AppIcon,
        ) {
            // Fullscreen is experience-layer state; the shell only carries it out.
            val fullscreen = remember(window) { Fullscreen(window, windowState) }
            LaunchedEffect(platform.fullscreen) { fullscreen.set(platform.fullscreen) }
            LaunchedEffect(Unit) {
                StartTrace.mark("window")
                androidx.compose.runtime.withFrameNanos { }
                StartTrace.mark("first frame")
            }
            LaunchedEffect(Unit) {
                LinuxDisplayScale.settle { environment.diagnostics.record("The desktop's scale is x$it over the toolkit's, now that a window is up") }
            }
            DisposableEffect(window, LinuxDisplayScale.extra) {
                window.minimumSize = (if (desktopTiles()) scaledWindowSize(TILED_MINIMUM.first, TILED_MINIMUM.second) else scaledWindowSize(900f, 600f)).let { Dimension(it.width.value.toInt(), it.height.value.toInt()) }
                onDispose { }
            }
            DisposableEffect(window) {
                platform.window = window
                GraphicsLoss.watch(window, environment.diagnostics::record)
                window.background = java.awt.Color(Palette.background.value.toInt(), true)
                // What shows where the toolkit cuts the native video window out of the page: the video is 401 physical pixels
                // wide where the toolkit works in whole units of 1.25, so its cut-out is a pixel wider than the video, and the
                // content pane's panel colour (light grey) was a bright column down the picture's edge (measured at physical
                // pixels). In the dock it is the dock's glass; across the whole window there is no room for it to show.
                window.contentPane.background = DockGlass
                darkTitleBar(window)
                // One input path for the whole app: keys reach Reflux whichever component has focus,
                // including the native video surface.
                // A held key is told from a key pressed again, and a let-go key is known (the held seek is one seek).
                val repeats = KeyRepeats(
                    schedule = { delay, action ->
                        val timer = javax.swing.Timer(delay.toInt()) { action() }.apply { isRepeats = false; start() }
                        timer::stop
                    },
                    onReleased = { app.onKeyReleased(it) },
                )
                val trace = KeyTrace.asked(environment.diagnostics::record)
                val echo = dev.reflux.desktop.gamepad.PressEcho()
                val keys = KeyEventDispatcher { event ->
                    trace?.key(event, watching = app.playback?.presentation == PlayerPresentation.FULL, ours = isReflux(event.component))
                    when (event.id) {
                        // The toolkit hands over the keys of every window of the process: what is typed in the folder chooser is the chooser's (B-112).
                        KeyEvent.KEY_PRESSED -> isReflux(event.component) && event.toRefluxKey()?.let { key ->
                            val repeat = repeats.pressed(key)
                            echo.isEcho(key, repeat, System.nanoTime() / 1_000_000) || app.onKey(key, repeat = repeat)
                        } == true
                        KeyEvent.KEY_RELEASED -> {
                            event.toRefluxKey()?.let(repeats::released)
                            false
                        }
                        else -> false
                    }
                }
                val focus = KeyboardFocusManager.getCurrentKeyboardFocusManager()
                focus.addKeyEventDispatcher(keys)
                // Another window has the keyboard: the releases of what is held go there, not here (B-192).
                val away = java.beans.PropertyChangeListener { change ->
                    trace?.window(isReflux(change.newValue as? java.awt.Window))
                    if (!isReflux(change.newValue as? java.awt.Window)) {
                        // Before the keys are taken as let go, which for Space would be a press. A mouse button let go over
                        // another window may never be heard of here either.
                        app.forgetHolds()
                        repeats.forget()
                    }
                }
                focus.addPropertyChangeListener("activeWindow", away)
                // The back button of a mouse is Back, like Escape.
                val mouse = AWTEventListener { event ->
                    if (event is MouseEvent && event.isBackButtonPress() && isReflux(event.component)) app.dispatch(SemanticAction.BACK)
                }
                Toolkit.getDefaultToolkit().addAWTEventListener(mouse, AWTEvent.MOUSE_EVENT_MASK)
                // Controllers are read system-wide, so they only act while a Reflux window is the active one.
                val stickLatest = java.util.concurrent.atomic.AtomicReference<Pair<Float?, dev.reflux.core.input.ControllerFamily>?>(null)
                val stickPending = java.util.concurrent.atomic.AtomicBoolean(false)
                val controllers = gamepads?.let { reader ->
                    GamepadInput(
                        reader, active = { isReflux(focus.activeWindow) }, repeats = app::repeatsWhileHeld,
                        waitsForRelease = { button, family -> button == dev.reflux.core.input.InputMapping.cancelButton(family) && app.backWaitsForRelease },
                        hold = { button, family -> SwingUtilities.invokeLater { app.onGamepadHold(button, family) } },
                        holding = { _, _, down -> SwingUtilities.invokeLater { app.backHold(down) } },
                        trigger = { id, down -> SwingUtilities.invokeLater { app.onTriggerHold(id, down) } },
                        // The right stick (B-029): reported many times a second while held, handed to the UI thread at most
                        // once per pass of its queue, with the latest value.
                        rightStick = { value, family ->
                            stickLatest.set(value to family)
                            if (stickPending.compareAndSet(false, true)) SwingUtilities.invokeLater {
                                stickPending.set(false)
                                stickLatest.get()?.let { (latest, from) -> app.onRightStick(latest, from) }
                            }
                        },
                    ) { button, family ->
                        SwingUtilities.invokeLater { if (!echo.isEcho(button, family, System.nanoTime() / 1_000_000)) app.onGamepadButton(button, family) }
                    }
                }
                platform.rumble = controllers
                val displays = DisplayWatcher(window, environment.capabilities)
                // A setting changed in the system's own window is seen when Reflux comes back to the front.
                platform.refreshAccessibility()
                val settings = object : WindowAdapter() {
                    override fun windowGainedFocus(event: WindowEvent) = platform.refreshAccessibility()
                }
                window.addWindowFocusListener(settings)
                val shown = java.awt.event.WindowStateListener { app.windowShown = it.newState and java.awt.Frame.ICONIFIED == 0 }
                window.addWindowStateListener(shown)
                onStarted(
                    RunningReflux(
                        app, window, leave,
                        integratedPicture = { platform.glVideo?.placed?.takeIf { platform.glPlaying } },
                        integratedFrames = { platform.glVideo?.renderedFrames?.takeIf { platform.glPlaying } },
                        integratedCapture = { onFrame -> platform.glVideo?.takeIf { platform.glPlaying }?.captureFrame(onFrame) != null },
                    ),
                )
                onDispose {
                    window.removeWindowFocusListener(settings)
                    window.removeWindowStateListener(shown)
                    displays.close()
                    controllers?.close()
                    platform.closeMasterVolume()
                    Toolkit.getDefaultToolkit().removeAWTEventListener(mouse)
                    focus.removeKeyEventDispatcher(keys)
                    focus.removePropertyChangeListener("activeWindow", away)
                    platform.window = null
                }
            }

            // Where the one video surface is: the whole window under the full player, or in the mini-player's dock
            // beside the page (docs/product/PLAYBACK.md, "One session, several presentations").
            // The surface is a native window, which cannot travel: on Windows a still of its picture crosses the page in its place
            // (B-370). On Linux it is put there in one move; the integrated renderer's picture could travel, which nobody has seen yet.
            val placement = rememberVideoPlacement(app, travels = false, still = platform::still.takeUnless { SHAPED_VIDEO })
            // B-084: on Linux the player is this one window: the controls are drawn here, beneath the video surface, which is
            // shaped around them (LinuxVideoShape). Elsewhere they are a window of their own over the surface (VideoOverlay).
            val cutouts = remember { if (SHAPED_VIDEO) VideoCutouts() else null }
            var surfaceBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
            // At the Linux desktop's own scale where Java's toolkit leaves it out (B-063); unchanged elsewhere.
            val glVideo = platform.glVideo
            val rendered = platform.glPlaying && glVideo != null
            // The native window's holes are only for the fallback; a picture Compose draws needs none.
            AtDisplayScale { CompositionLocalProvider(LocalVideoCutouts provides cutouts.takeUnless { rendered }) { Box(Modifier.fillMaxSize().background(RefluxColors.background)) {
                RefluxApp(app)
                if (rendered && glVideo != null) {
                    // B-084: the picture is part of this scene, drawn by Compose from libmpv's render API; the player's own
                    // controls, scrims and subtitles are composed over it as on Android, and the page never shows through.
                    val session = app.playback
                    VideoStage(placement, Modifier.fillMaxSize()) {
                        // Clipped to the picture's shape (the dock's rounded corners), so each frame is drawn inside it.
                        androidx.compose.foundation.Canvas(Modifier.fillMaxSize().pictureClip(placement.pictureRadius).background(Color.Black).onGloballyPositioned {
                            glVideo.placed = androidx.compose.ui.geometry.Rect(it.positionInWindow(), it.size.toSize())
                        }) {
                            // A new frame changes this, so only the picture is drawn again.
                            glVideo.frames
                            drawIntoCanvas { canvas -> glVideo.draw(canvas.nativeCanvas, size.width.toInt(), size.height.toInt()) }
                        }
                        if (session != null && app.videoFrame != VideoFrame.Hidden && !(session.presentation == PlayerPresentation.FULL && placement.full)) {
                            MiniPlayerSurface(app, session, Modifier.pictureRim(placement.pictureRadius), silent = false)
                        }
                    }
                    if (session != null && session.presentation == PlayerPresentation.FULL && placement.full) {
                        PlayerOverlay(app, session, hiddenCursor = HiddenCursor)
                    }
                }
                platform.video.canvas?.let { canvas ->
                    if (cutouts == null) {
                        VideoStage(placement, Modifier.fillMaxSize()) {
                            key(canvas) { SwingPanel(
                                factory = { canvas },
                                modifier = Modifier.fillMaxSize(),
                                // The toolkit's holder paints a light panel colour in the corners the picture's region cuts away
                                // (SurfaceCorners); there it paints what the dock's glass is instead.
                                update = { (it.parent as? javax.swing.JComponent)?.apply { isOpaque = true; background = DockGlass } },
                            ) }
                        }
                    } else {
                        // B-084: the stage only says where the picture goes. The surface is not a SwingPanel here: Compose keeps a
                        // SwingPanel's area clear of everything it draws, so the controls beneath could never be seen through the
                        // surface's holes. It is the window's own native child instead, put where the stage is.
                        VideoStage(placement, Modifier.fillMaxSize()) {
                            // Black beneath the picture, as a surface's own backing is: what a hole shows is the controls over
                            // black, never the page under the player.
                            Box(Modifier.fillMaxSize().pictureClip(placement.pictureRadius).background(if (app.videoFrame != VideoFrame.Hidden) Color.Black else Color.Transparent).onGloballyPositioned {
                                // Unclipped: out of sight the stage puts the picture beyond the window's edge, and the surface goes there too.
                                val placed = androidx.compose.ui.geometry.Rect(it.positionInWindow(), it.size.toSize())
                                // B-092: put in this layout pass, with the dock's own surface (MiniPlayerSurface, below), which the same
                                // stage places in the same pass. Waiting for the recomposition the state change brings left the picture
                                // a frame or more behind where its controls already were (after a resize, a move into the dock): a click
                                // on the picture one saw went to the page beneath. The state still reshapes the surface (below).
                                placeSurface(canvas, placed)
                                surfaceBounds = placed
                            })
                        }
                        DisposableEffect(canvas) {
                            val pane = window.layeredPane
                            pane.add(canvas, javax.swing.JLayeredPane.PALETTE_LAYER)
                            onDispose {
                                pane.remove(canvas)
                                pane.repaint()
                            }
                        }
                        val placed = surfaceBounds
                        SideEffect { placeSurface(canvas, placed) }
                    }
                    if (cutouts != null) {
                        // As Android lays its player out: the dock's own surface over the picture, the full player's controls over
                        // the window. Here they are beneath the native surface, and seen where it is cut away for them.
                        val session = app.playback
                        val shown = app.videoFrame != VideoFrame.Hidden
                        if (session != null && shown && !(session.presentation == PlayerPresentation.FULL && placement.full)) {
                            VideoStage(placement, Modifier.fillMaxSize()) {
                                MiniPlayerSurface(app, session, Modifier.pictureRim(placement.pictureRadius), silent = false)
                            }
                        }
                        if (session != null && shown && session.presentation == PlayerPresentation.FULL && placement.full) {
                            PlayerOverlay(app, session, hiddenCursor = HiddenCursor)
                        }
                        val shape = remember(canvas) { LinuxVideoShape(canvas) }
                        DisposableEffect(shape) { onDispose { shape.close() } }
                        // Read here, so that a change of what is drawn over the picture, or of where it is, reshapes the surface.
                        val holes = cutouts.rects
                        val bounds = surfaceBounds
                        // The dock's rounded corners (B-100), in the pixels the window is laid out in.
                        val radius = with(androidx.compose.ui.platform.LocalDensity.current) { placement.pictureRadius.toPx() }
                        SideEffect { shape.update(holes, bounds, radius) }
                    }
                }
            } } }

            // The controls window lives exactly as long as the video surface, not as long as the session:
            // it must not be torn down while the engine is being torn down (see X11ErrorGuard), and the
            // surface only goes away once the engine has.
            if (!SHAPED_VIDEO) platform.video.canvas?.let { canvas ->
                // The picture's corners follow the dock's: a region on the surface's window, and a rim over it (SurfaceCorners).
                val corners = remember(canvas) { SurfaceCorners(canvas, window) }
                DisposableEffect(corners) { onDispose { corners.close() } }
                // Read here, in the composition, so that a change of the radius recomposes this; an effect does not observe what it reads.
                val radius = placement.pictureRadius.value
                SideEffect { corners.radiusDp = radius }
                VideoOverlay(window, canvas, shown = app.videoFrame != VideoFrame.Hidden && !placement.hidden, whole = placement.carried != null) {
                    val session = app.playback ?: return@VideoOverlay
                    placement.carried?.let { still ->
                        CarriedPicture(still, placement, session.picture)
                        return@VideoOverlay
                    }
                    // An almost invisible fill keeps the whole overlay window hit-testable; fully transparent
                    // pixels would let pointer input fall through to the video surface.
                    Box(Modifier.fillMaxSize().background(Color(0x01000000))) {
                        // The full player's controls belong over a picture that is the whole window and at rest. In
                        // the dock, and on the way there and back, the picture is only the way back to the player.
                        if (session.presentation == PlayerPresentation.FULL && placement.full) {
                            PlayerOverlay(app, session, hiddenCursor = HiddenCursor)
                        } else {
                            MiniPlayerSurface(app, session, Modifier.pictureRim(placement.pictureRadius))
                        }
                    }
                }
            }
        }
    }
}

/** The [still] on its way between the whole window and the dock, in the box the placement has it in, as the engine fits the film in it. */
@Composable
private fun CarriedPicture(still: androidx.compose.ui.graphics.ImageBitmap, placement: dev.reflux.ui.player.VideoPlacement, adjust: dev.reflux.core.playback.PictureAdjust) {
    // Nearly nothing over the rest, so that a click meanwhile does not reach a page that is still arriving.
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize().background(Color(0x01000000))) {
        val box = placement.boundsIn(size.width, size.height)
        val radius = androidx.compose.ui.geometry.CornerRadius(placement.pictureRadius.toPx())
        val shape = androidx.compose.ui.graphics.Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(box, radius)) }
        clipPath(shape) {
            drawRect(Color.Black, box.topLeft, box.size)
            val aspect = dev.reflux.core.playback.PictureLayout.aspect(still.width.toFloat() / still.height, adjust)
            val scale = dev.reflux.core.playback.PictureLayout.scale(aspect, box.width / box.height, adjust)
            val width = minOf(box.width, box.height * aspect) * scale
            val height = width / aspect
            drawImage(
                still, dstOffset = androidx.compose.ui.unit.IntOffset((box.center.x - width / 2).toInt(), (box.center.y - height / 2).toInt()),
                dstSize = androidx.compose.ui.unit.IntSize(width.toInt(), height.toInt()), filterQuality = androidx.compose.ui.graphics.FilterQuality.Medium,
            )
        }
    }
}

/**
 * Puts the Linux video surface at [bounds] (the window's pixels, as Compose lays the stage out), in the toolkit's units. Out of
 * sight the stage puts it beyond the window's edge, as it does a SwingPanel's.
 */
private fun placeSurface(canvas: java.awt.Canvas, bounds: androidx.compose.ui.geometry.Rect?) {
    if (bounds == null) return
    val scale = canvas.graphicsConfiguration?.defaultTransform?.scaleX ?: 1.0
    val x = (bounds.left / scale).toInt()
    val y = (bounds.top / scale).toInt()
    val width = (bounds.width / scale).toInt().coerceAtLeast(1)
    val height = (bounds.height / scale).toInt().coerceAtLeast(1)
    if (canvas.x != x || canvas.y != y || canvas.width != width || canvas.height != height) canvas.setBounds(x, y, width, height)
}

/**
 * Whether the player is one window whose video surface is shaped around the controls drawn beneath it (Linux: B-084), rather
 * than the surface with a transparent controls window over it (Windows), which needs a compositor that keeps a window's alpha.
 */
internal val SHAPED_VIDEO: Boolean = System.getProperty("os.name").orEmpty().startsWith("Linux")

/** What the dock is where the picture is a native window, for the corners cut from it (B2-007). */
private val DockGlass: java.awt.Color = java.awt.Color(dev.reflux.ui.player.DockFlat.toArgb())

// Made when first used, not when this file's class loads: loading it starts the toolkit, and that must wait for prepareToolkit.
private val HiddenCursor by lazy {
    PointerIcon(Toolkit.getDefaultToolkit().createCustomCursor(BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB), Point(0, 0), "hidden"))
}

/**
 * The window and taskbar icon: the Reflux mark (design/brand) on a graphite tile lit from the top left, like the glass
 * materials. Neutral, like the interface; the same as the packaged icons and the Android launcher icon.
 */
internal object AppIcon : Painter() {
    override val intrinsicSize = Size(256f, 256f)

    /** The mark's outline in a 100-unit box, as tools/brand/make-brand-assets.py writes it. */
    private val mark: Path = PathParser().parsePathString(
        AppIcon::class.java.getResourceAsStream("/reflux-mark.path")!!.bufferedReader().use { it.readText() }.trim(),
    ).toPath().apply { fillType = PathFillType.EvenOdd }

    override fun DrawScope.onDraw() {
        val unit = size.minDimension
        drawRoundRect(
            Brush.linearGradient(listOf(Color(0xFF2C2C33), Color(0xFF0D0D10)), Offset.Zero, Offset(unit * 0.35f, unit)),
            cornerRadius = CornerRadius(unit * 0.22f),
        )
        translate(unit * 0.17f, unit * 0.17f) {
            scale(unit * 0.66f / 100f, pivot = Offset.Zero) { drawPath(mark, RefluxColors.contentPrimary) }
        }
    }
}

/** Asks Windows for a dark title bar, so the window frame matches the dark interface. */
private fun darkTitleBar(window: java.awt.Window) {
    if (!System.getProperty("os.name").startsWith("Windows")) return
    runCatching {
        val handle = Native.getWindowPointer(window)
        val enabled = IntByReference(1)
        Native.load("dwmapi", Dwm::class.java).DwmSetWindowAttribute(handle, DWMWA_USE_IMMERSIVE_DARK_MODE, enabled, 4)
    }
}

/** How long ending the playback is waited for as Reflux closes: longer than an engine that ends is given (5 s), and not for ever. */
private const val LEAVE_PATIENCE_MS = 8_000L

/** How long after start the engine is asked about hardware decoding (about two seconds of work, once). */
private const val DECODE_PROBE_DELAY_MS = 3_000L

private const val DWMWA_USE_IMMERSIVE_DARK_MODE = 20

@Suppress("FunctionName")
private interface Dwm : Library {
    fun DwmSetWindowAttribute(window: Pointer, attribute: Int, value: IntByReference, size: Int): Int
}

/** The least a tiled window is asked to be: a phone's width, for which Reflux has a layout, so a third of a screen is not refused (B-291). */
internal val TILED_MINIMUM = 480f to 360f

/** [width] x [height] at the desktop's scale where Reflux applies it itself (B-063), at most nine tenths of the screen. */
internal fun scaledWindowSize(width: Float, height: Float): DpSize {
    val screen = runCatching { java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds }.getOrNull()
    return windowSize(width, height, LinuxDisplayScale.extra, screen?.let { DpSize(it.width.dp, it.height.dp) })
}

/**
 * [width] x [height] times [extra], at most nine tenths of [screen] (the work area: the screen less the taskbar) on every
 * system. Unbounded, a window taller than the work area was cut to the screen by Windows and centred with its title bar
 * above the top edge (B-150: 860 of a 1366 x 768 screen at 100 %, or of 1920 x 1080 at 125 % and 150 %).
 */
internal fun windowSize(width: Float, height: Float, extra: Float, screen: DpSize?): DpSize {
    val w = (width * extra).let { if (screen != null) it.coerceAtMost(screen.width.value * 0.9f) else it }
    val h = (height * extra).let { if (screen != null) it.coerceAtMost(screen.height.value * 0.9f) else it }
    return DpSize(w.dp, h.dp)
}
