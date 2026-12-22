package dev.reflux.desktop

import androidx.compose.runtime.tooling.ComposeToolingApi
import androidx.compose.ui.awt.ComposeDialog
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsOwner
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.desktop.gamepad.GamepadReader
import dev.reflux.playback.mpv.MpvPlayer
import dev.reflux.ui.state.AppState
import java.awt.Component
import java.awt.Container
import java.awt.GraphicsEnvironment
import java.awt.Point
import java.awt.KeyboardFocusManager
import java.awt.Robot
import java.awt.Window
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import java.awt.event.MouseEvent
import java.awt.event.MouseWheelEvent
import java.awt.event.WindowEvent
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.FileTime
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import javax.imageio.ImageIO
import javax.swing.SwingUtilities
import kotlin.concurrent.thread

/** Whether tests that open real windows were asked for (`-Preflux.windowTests=true`) and can run here. */
internal val windowTestsRequested: Boolean
    get() = System.getProperty("reflux.windowTests") == "true" && needs("a display for the window tests", !GraphicsEnvironment.isHeadless())

/**
 * Whether something a test depends on is [present]. Where the environment promises an engine and a display
 * (`REFLUX_REQUIRE_ENGINE_TESTS=true`, as in CI), its absence fails the test instead of letting it be skipped.
 */
internal fun needs(what: String, present: Boolean): Boolean {
    if (!present && System.getenv("REFLUX_REQUIRE_ENGINE_TESTS") == "true") throw AssertionError("Missing: $what")
    return present
}

internal val isWindows: Boolean = System.getProperty("os.name").startsWith("Windows")

/** How many turns of the wheel a test may take to bring something into view before it is called unreachable. */
private const val MAX_WHEEL_TURNS = 30

/**
 * The real desktop shell, running in its real window, for end-to-end tests.
 *
 * Tests find controls the way assistive technology does, through the window's semantics, and act on them
 * with pointer and key events delivered to the window's own event queue. That exercises the toolkit's and
 * Reflux's whole input path without moving the system pointer, so the tests can run on a machine someone
 * is using.
 */
@OptIn(ComposeToolingApi::class)
internal class Shell(environment: DesktopEnvironment, gamepads: GamepadReader? = null) : AutoCloseable {
    private val started = CompletableFuture<RunningReflux>()
    private val thread = thread(name = "reflux-shell") { runReflux(environment, exitProcess = false, gamepads = gamepads) { started.complete(it) } }
    private val running: RunningReflux = started.get(60, TimeUnit.SECONDS)
    private val screenshots: File? = System.getProperty("reflux.screenshots")?.takeIf { it.isNotBlank() }?.let(::File)

    val app: AppState get() = running.app
    val window: ComposeWindow get() = running.window

    /** Where the Linux integrated picture is (B-084, window pixels), while Compose draws it; null with a native video surface. */
    val integratedPicture: androidx.compose.ui.geometry.Rect? get() = running.integratedPicture()

    /** Frames the Linux integrated picture has rendered in this playback; null without it (B-084). */
    val integratedFrames: Int? get() = ui { running.integratedFrames() }

    /** The integrated picture's frame texture read back at its next draw (B-159): RGBA, top row first; null without it. */
    fun integratedFrame(timeoutMs: Long = 10_000): Triple<ByteArray, Int, Int>? {
        val got = CompletableFuture<Triple<ByteArray, Int, Int>>()
        if (!ui { running.integratedCapture { bytes, w, h -> got.complete(Triple(bytes, w, h)) } }) return null
        return got.get(timeoutMs, TimeUnit.MILLISECONDS)
    }

    /** The player's controls window, while something plays; none on Linux, where the controls are in [window] (B-084). */
    val overlay: ComposeDialog? get() = window.ownedWindows.filterIsInstance<ComposeDialog>().firstOrNull { it.isShowing }

    /** The size of what the controls cover: their own window's, or on Linux, where they are in [window], the video surface's. */
    fun controlsSize(): java.awt.Dimension? = ui {
        overlay?.size ?: integratedPicture?.let { java.awt.Dimension((it.width / scale()).toInt(), (it.height / scale()).toInt()) }
            ?: if (SHAPED_VIDEO) find(window) { it.name == VideoSurface.NAME && it.isShowing }?.size else null
    }

    val exited: Boolean get() = !thread.isAlive

    init {
        ui {
            window.isAlwaysOnTop = true
            window.toFront()
        }
    }

    fun <T> ui(action: () -> T): T {
        if (SwingUtilities.isEventDispatchThread()) return action()
        var result: Result<T>? = null
        SwingUtilities.invokeAndWait { result = runCatching(action) }
        return result!!.getOrThrow()
    }

    fun await(what: String, timeoutMs: Long = 20_000, state: () -> String = { "" }, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (ui(condition)) return
            Thread.sleep(80)
        }
        val message = "Timed out waiting for $what. ${ui(state)} On screen: ${ui { texts() }.take(40)}"
        // What the window showed when it did not happen, where pictures were asked for.
        if (screenshots != null) runCatching { capture("timeout") }
        error(message)
    }

    // Finding things ---------------------------------------------------------------------------------

    private class Located(val surface: Window, val bounds: Rect)

    private fun surfaces(): List<Pair<Window, Collection<SemanticsOwner>>> =
        listOfNotNull(overlay?.let { it to it.semanticsOwners }, window to window.semanticsOwners)

    private fun SemanticsNode.says(text: String, exact: Boolean): Boolean {
        val labels = config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
        return labels.any { if (exact) it == text else it.contains(text) }
    }

    /**
     * Must run on the UI thread. The player's controls are searched first: they are what is in front. With
     * [clickable], something that says [text] and can be clicked is preferred over text that only says it (a
     * card over a heading with the same title).
     */
    private fun locate(text: String, exact: Boolean, clickable: Boolean = false): Located? {
        for ((surface, owners) in surfaces()) {
            val visible = owners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }.filter { it.says(text, exact) && !it.boundsInWindow.isEmpty }
            val node = (if (clickable) visible.firstOrNull { it.config.contains(SemanticsActions.OnClick) } else null) ?: visible.firstOrNull() ?: continue
            return Located(surface, node.boundsInWindow)
        }
        return null
    }

    /**
     * Something that says [text] and is on the page, but scrolled out of the window: where it is, unclipped,
     * in the window's pixels. Must run on the UI thread.
     */
    private fun outOfView(text: String, exact: Boolean): Offset? = window.semanticsOwners
        .flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }
        .firstOrNull { it.says(text, exact) && it.boundsInWindow.isEmpty && it.size.height > 0 }
        ?.positionInWindow

    /**
     * Scrolls the page under the pointer with the wheel, as a person would, until [text] is in the window.
     * Each turn waits for the page to have moved, never for a fixed time.
     */
    private fun bringIntoView(text: String, exact: Boolean) {
        repeat(MAX_WHEEL_TURNS) {
            if (ui { locate(text, exact) } != null) return
            val (position, height) = ui { outOfView(text, exact) to content(window).height * window.graphicsConfiguration.defaultTransform.scaleX.toFloat() }
            position ?: return
            val notches = if (position.y >= height) 2 else -2
            ui {
                val pane = content(window)
                val scale = window.graphicsConfiguration.defaultTransform.scaleX.toFloat()
                mouse(window, MouseEvent.MOUSE_WHEEL, pane.width * scale / 2, pane.height * scale / 2, wheel = notches)
            }
            await("the page to scroll towards \"$text\"", timeoutMs = 5_000) { locate(text, exact) != null || outOfView(text, exact) != position }
        }
        error("\"$text\" stayed out of view after $MAX_WHEEL_TURNS turns of the wheel. ${ui { matches(text, exact) }}")
    }

    /**
     * Turns the wheel down the page until [text] is on it: what a lazy page has further down is not there to be found until it
     * is scrolled towards, and how far down that is, is the display's height (B-114).
     */
    fun scrollTo(text: String) {
        repeat(MAX_WHEEL_TURNS) {
            if (ui { locate(text, exact = true) != null || outOfView(text, exact = true) != null }) return
            ui {
                val pane = content(window)
                val scale = window.graphicsConfiguration.defaultTransform.scaleX.toFloat()
                mouse(window, MouseEvent.MOUSE_WHEEL, pane.width * scale / 2, pane.height * scale / 2, wheel = 2)
            }
            Thread.sleep(150)
        }
        error("\"$text\" is nowhere down the page. On screen: ${ui { texts() }.take(40)}")
    }

    /** Everything on screen that says something. Must run on the UI thread. */
    fun texts(): List<String> = surfaces().flatMap { (_, owners) ->
        owners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }.flatMap { node ->
            node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
        }
    }

    /** What has keyboard focus in the browsing window, as assistive technology would name it; null when nothing has. */
    fun focused(): String? = ui {
        window.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }
            .firstOrNull { it.config.getOrNull(SemanticsProperties.Focused) == true }
            ?.let { node -> (node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }).firstOrNull() }
    }

    /** Whether a control or text named [text] is on screen, in the browsing window or the player. */
    fun shows(text: String, exact: Boolean = true): Boolean = ui { locate(text, exact) != null }

    fun awaitShown(text: String, exact: Boolean = true) = await("\"$text\" to be shown", state = { matches(text, exact) }) { locate(text, exact) != null }

    /**
     * Every node that says [text], visible or not, for a failure message: a node that exists with nothing of it
     * inside the window (clipped by a scrolling parent, say) is not the same failure as no node at all.
     */
    private fun matches(text: String, exact: Boolean): String {
        val found = surfaces().flatMap { (surface, owners) ->
            owners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }.filter { it.says(text, exact) }.map { node ->
                "visible ${node.boundsInWindow}, whole ${node.boundsInRoot}, clickable ${node.config.contains(SemanticsActions.OnClick)}" +
                    " in a ${surface.javaClass.simpleName} of ${content(surface).width}x${content(surface).height} at scale ${surface.graphicsConfiguration.defaultTransform.scaleX}"
            }
        }
        return if (found.isEmpty()) "No node says \"$text\"." else "Nodes that say \"$text\": $found."
    }

    fun awaitGone(text: String) = await("\"$text\" to go away") { locate(text, exact = true) == null }

    /** Whether button prompts on screen say [text]. They are for the eye: tagged, and not in the tree as words. */
    fun prompted(text: String): Boolean = ui {
        surfaces().flatMap { (_, owners) -> owners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) } }
            .any { node -> node.config.getOrNull(SemanticsProperties.TestTag)?.let { it.startsWith("prompts:") && text in it } == true }
    }

    /** Where [text] is, in the coordinates of the surface that shows it. */
    fun boundsOf(text: String, exact: Boolean = true): Rect = ui { locate(text, exact)?.bounds ?: error("\"$text\" is not on screen: ${texts().take(40)}") }

    // Acting on them ---------------------------------------------------------------------------------

    private fun content(surface: Window): Container = (surface as? ComposeWindow)?.contentPane ?: (surface as ComposeDialog).contentPane

    /** Delivers a mouse event at ([x], [y]) in the pixel coordinates of [surface]'s content. Must run on the UI thread. */
    private fun mouse(surface: Window, id: Int, x: Float, y: Float, button: Int = MouseEvent.NOBUTTON, down: Boolean = false, wheel: Int = 0) {
        val scale = surface.graphicsConfiguration.defaultTransform.scaleX
        val pane = content(surface)
        val point = Point((x / scale).toInt(), (y / scale).toInt())
        val target = SwingUtilities.getDeepestComponentAt(pane, point.x, point.y) ?: pane
        val local = SwingUtilities.convertPoint(pane, point, target)
        val modifiers = if (down) InputEvent.BUTTON1_DOWN_MASK else 0
        val now = System.currentTimeMillis()
        val event = if (id == MouseEvent.MOUSE_WHEEL) {
            MouseWheelEvent(target, id, now, modifiers, local.x, local.y, 0, false, MouseWheelEvent.WHEEL_UNIT_SCROLL, 3, wheel)
        } else {
            MouseEvent(target, id, now, modifiers, local.x, local.y, if (button == MouseEvent.NOBUTTON) 0 else 1, false, button)
        }
        target.dispatchEvent(event)
    }

    /** One click, delivered in one piece so that nothing else in the event queue can come between its parts. */
    private fun clickAt(surface: Window, x: Float, y: Float) = ui {
        mouse(surface, MouseEvent.MOUSE_MOVED, x, y)
        mouse(surface, MouseEvent.MOUSE_PRESSED, x, y, MouseEvent.BUTTON1, down = true)
        mouse(surface, MouseEvent.MOUSE_RELEASED, x, y, MouseEvent.BUTTON1)
    }

    /**
     * Clicks [target], a control that only exists while the pointer is over [text] (or [belowDp] under it).
     * The machine's real pointer may move meanwhile and end the hover, so this hovers again until the click lands.
     */
    fun clickRevealedBy(text: String, belowDp: Float, target: String) {
        repeat(25) {
            hover(text, belowDp = belowDp)
            Thread.sleep(350)
            val clicked = ui {
                val located = locate(target, exact = true) ?: return@ui false
                clickAt(located.surface, located.bounds.center.x, located.bounds.center.y)
                true
            }
            if (clicked) return
        }
        error("\"$target\" did not appear while hovering \"$text\"")
    }

    /** Moves the pointer onto [text], or [belowDp] under its middle, without pressing anything. */
    fun hover(text: String, exact: Boolean = true, belowDp: Float = 0f) {
        awaitShown(text, exact)
        ui {
            locate(text, exact)?.let {
                val scale = it.surface.graphicsConfiguration.defaultTransform.scaleX.toFloat()
                mouse(it.surface, MouseEvent.MOUSE_MOVED, it.bounds.center.x, it.bounds.center.y + belowDp * scale)
            }
        }
    }

    /** Moves the pointer over the frontmost surface (the video, or the page), which brings hidden player controls back. */
    fun hoverSurface(fractionX: Float, fractionY: Float) = ui {
        // B-092: where the picture is and the pointer's move, in one pass of the UI thread: a frame between them may move the picture.
        val (surface, area) = pictureArea()
        mouse(surface, MouseEvent.MOUSE_MOVED, area.left + area.width * fractionX - 12f, area.top + area.height * fractionY)
        mouse(surface, MouseEvent.MOUSE_MOVED, area.left + area.width * fractionX, area.top + area.height * fractionY)
    }

    /**
     * Where the picture is, in the pixels of the window that takes its pointer input: the controls window over it, or on Linux
     * (B-084), where the controls are in the main window beneath the shaped surface, the video surface's own place in that window.
     */
    private fun scale(): Float = window.graphicsConfiguration.defaultTransform.scaleX.toFloat()

    private fun pictureArea(): Pair<Window, Rect> = ui {
        val over = overlay
        val drawn = integratedPicture
        if (drawn != null) {
            // Drawn by Compose in the window (B-084): Compose's own pixels, as the events are given in.
            window to drawn
        } else if (over != null || !SHAPED_VIDEO) {
            val surface = over ?: window
            val pane = content(surface)
            val scale = surface.graphicsConfiguration.defaultTransform.scaleX.toFloat()
            surface to Rect(0f, 0f, pane.width * scale, pane.height * scale)
        } else {
            val pane = content(window)
            val scale = window.graphicsConfiguration.defaultTransform.scaleX.toFloat()
            val video = find(window) { it.name == VideoSurface.NAME && it.isShowing }
            val at = video?.let { javax.swing.SwingUtilities.convertPoint(it.parent, it.location, pane) }
            if (video == null || at == null) window to Rect(0f, 0f, pane.width * scale, pane.height * scale)
            else window to Rect(at.x * scale, at.y * scale, (at.x + video.width) * scale, (at.y + video.height) * scale)
        }
    }

    /**
     * Where [text] is once it has stopped moving. Like a person, the tests act on what has settled, not on
     * a screen that is still sliding in or one that is on its way out.
     */
    private fun settled(text: String, exact: Boolean): Located {
        await("\"$text\" to be on the page", state = { matches(text, exact) }) { locate(text, exact) != null || outOfView(text, exact) != null }
        bringIntoView(text, exact)
        val deadline = System.currentTimeMillis() + 10_000
        var previous: Located? = null
        val seen = ArrayDeque<Rect?>()
        while (System.currentTimeMillis() < deadline) {
            val current = ui { locate(text, exact, clickable = true) }
            if (current != null && previous != null && current.surface === previous.surface && current.bounds == previous.bounds) return current
            previous = current
            seen += current?.bounds
            if (seen.size > 8) seen.removeFirst()
            Thread.sleep(120)
        }
        if (screenshots != null) runCatching { capture("never-at-rest") }
        error("\"$text\" never came to rest. Last seen at ${seen.joinToString()}. ${ui { matches(text, exact) }} On screen: ${ui { texts() }.take(60)}")
    }

    /** Clicks the control or text named [text], once it is on screen and at rest. */
    fun click(text: String, exact: Boolean = true) {
        val located = settled(text, exact)
        clickAt(located.surface, located.bounds.center.x, located.bounds.center.y)
    }

    /**
     * Opens a film's page from Movies, by its card [name]. For a library of one film: Home has no Recently Added for it, since that
     * row is shown only where the dates added differ (HomeRules.spread).
     */
    fun openFilm(name: String) {
        click("Movies")
        click(name)
        awaitShown("Version")
    }

    /** Clicks a point of the frontmost surface given as fractions of its size: the video, or the page. */
    fun clickSurface(fractionX: Float, fractionY: Float, times: Int = 1) = repeat(times) {
        // B-092: the picture is read where it is and clicked there in the same pass of the UI thread, as a person clicks what is
        // on screen. Read in one pass and clicked in the next, a frame between them could move the dock, and the click went to
        // where the picture had been.
        ui {
            val (surface, area) = pictureArea()
            clickAt(surface, area.left + area.width * fractionX, area.top + area.height * fractionY)
        }
    }

    /** Presses on [text] at [from] of its width, drags to [to], and releases. */
    fun drag(text: String, from: Float, to: Float) {
        val located = settled(text, exact = true)
        val y = located.bounds.center.y
        fun x(fraction: Float) = located.bounds.left + located.bounds.width * fraction
        ui { mouse(located.surface, MouseEvent.MOUSE_MOVED, x(from), y) }
        ui { mouse(located.surface, MouseEvent.MOUSE_PRESSED, x(from), y, MouseEvent.BUTTON1, down = true) }
        for (step in 1..6) ui { mouse(located.surface, MouseEvent.MOUSE_DRAGGED, x(from + (to - from) * step / 6f), y, down = true) }
        ui { mouse(located.surface, MouseEvent.MOUSE_RELEASED, x(to), y, MouseEvent.BUTTON1) }
    }

    /** Turns the wheel by [notches] (positive scrolls down) with the pointer over [text]. */
    fun wheel(text: String, notches: Int) {
        awaitShown(text)
        ui { locate(text, exact = true)?.let { mouse(it.surface, MouseEvent.MOUSE_WHEEL, it.bounds.center.x, it.bounds.center.y, wheel = notches) } }
    }

    /**
     * Presses a key the way a keyboard does: to the component that has the keyboard's focus (the toolkit
     * retargets a key it takes from its own queue there, but not one handed to a component directly). Reflux's
     * own key handling sees it either way; a key Reflux leaves to the toolkit (Enter on a focused control)
     * reaches the control only like this. With nothing focused, it goes to the window, which is where Reflux's
     * handling still takes it.
     */
    fun key(code: Int) = ui {
        val target = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner?.takeIf { SwingUtilities.getWindowAncestor(it) === window } ?: window
        for (id in listOf(KeyEvent.KEY_PRESSED, KeyEvent.KEY_RELEASED)) {
            target.dispatchEvent(KeyEvent(target, id, System.currentTimeMillis(), 0, code, KeyEvent.CHAR_UNDEFINED))
        }
    }

    /** Types [text] as a keyboard does, a character at a time, into what has the keyboard. */
    fun type(text: String) = text.forEach { char ->
        ui {
            val target = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner?.takeIf { SwingUtilities.getWindowAncestor(it) === window } ?: window
            target.dispatchEvent(KeyEvent(target, KeyEvent.KEY_TYPED, System.currentTimeMillis(), 0, KeyEvent.VK_UNDEFINED, char))
        }
    }

    /** Asks the window to close, as its close button does. */
    fun requestClose() = SwingUtilities.invokeLater { window.dispatchEvent(WindowEvent(window, WindowEvent.WINDOW_CLOSING)) }

    fun find(matches: (Component) -> Boolean): Component? = ui { find(window, matches) }

    private fun find(root: Component, matches: (Component) -> Boolean): Component? {
        if (matches(root)) return root
        return (root as? Container)?.components?.firstNotNullOfOrNull { find(it, matches) }
    }

    /**
     * Captures what the window shows on screen, saving it when screenshots were requested.
     *
     * Reading the screen is dependable on Windows. On X11 with a compositing manager it occasionally fails
     * in a way that ends the process, so there it is only done when screenshots were asked for, and null is
     * returned otherwise.
     */
    fun capture(name: String): BufferedImage? {
        if (!isWindows && screenshots == null) return null
        Thread.sleep(600) // let the compositor present the frame
        val visible = ui { window.bounds.intersection(window.graphicsConfiguration.bounds) }
        val image = Robot().createScreenCapture(visible)
        screenshots?.let {
            it.mkdirs()
            ImageIO.write(image, "png", File(it, "$name.png"))
        }
        return image
    }

    fun awaitExit(timeoutMs: Long = 20_000) {
        thread.join(timeoutMs)
        check(exited) { "The shell did not exit" }
    }

    override fun close() {
        if (!exited) runCatching { ui { running.exit() } }
        thread.join(15_000)
    }
}

/**
 * Gives the films and shows under this folder (its direct children) times two hours apart, the first by name the newest, as in a
 * library that grew: made all at once they have one date, and Home then rightly has no Recently Added (AC-HOME-02-5).
 */
internal fun Path.addedOneAfterAnother() {
    val now = System.currentTimeMillis()
    val works = Files.list(this).use { it.sorted().toList() }
    works.forEachIndexed { index, work ->
        val time = FileTime.fromMillis(now - (index + 1) * 2 * 60 * 60_000L)
        Files.walk(work).use { files -> files.filter { Files.isRegularFile(it) }.toList() }.forEach { Files.setLastModifiedTime(it, time) }
    }
}

/** Generated media for end-to-end tests. Needs FFmpeg. */
internal object SampleMedia {
    val available: Boolean by lazy {
        MpvPlayer.isAvailable && runCatching { ProcessBuilder("ffmpeg", "-version").start().waitFor(10, TimeUnit.SECONDS) }.getOrDefault(false)
    }

    /**
     * Moving test video with English and Japanese audio, an English subtitle, and chapters: an "Intro" for
     * the first 8 seconds, then one chapter per remaining third.
     */
    fun video(output: Path, seconds: Int, size: String = "640x360", rate: Int = 15) {
        val directory = Files.createDirectories(output.parent)
        val subtitle = directory.resolve("embedded.srt")
        Files.writeString(subtitle, "1\n00:00:01,000 --> 00:00:30,000\nReflux subtitle rendering\n")
        val chapters = directory.resolve("chapters.txt")
        val second = 8 + (seconds - 8) / 2
        Files.writeString(
            chapters,
            ";FFMETADATA1\n" + listOf("Intro" to (0 to 8), "Chapter 1" to (8 to second), "Chapter 2" to (second to seconds))
                .joinToString("") { (title, span) -> "[CHAPTER]\nTIMEBASE=1/1\nSTART=${span.first}\nEND=${span.second}\ntitle=$title\n" },
        )
        val process = ProcessBuilder(
            "ffmpeg", "-y", "-loglevel", "error",
            "-f", "lavfi", "-i", "testsrc2=duration=$seconds:size=$size:rate=$rate",
            "-f", "lavfi", "-i", "sine=frequency=330:duration=$seconds",
            "-f", "lavfi", "-i", "sine=frequency=550:duration=$seconds",
            "-i", subtitle.toString(),
            "-i", chapters.toString(),
            "-map", "0:v", "-map", "1:a", "-map", "2:a", "-map", "3:s", "-map_chapters", "4",
            "-c:v", "libx264", "-preset", "ultrafast", "-g", rate.toString(), "-pix_fmt", "yuv420p", "-c:a", "aac", "-c:s", "srt",
            "-metadata:s:a:0", "language=eng", "-metadata:s:a:1", "language=jpn", "-metadata:s:s:0", "language=eng",
            output.toString(),
        ).redirectErrorStream(true).start()
        val log = process.inputStream.bufferedReader().readText()
        check(process.waitFor(180, TimeUnit.SECONDS) && process.exitValue() == 0) { "ffmpeg failed: $log" }
        Files.delete(subtitle)
        Files.delete(chapters)
    }
}
