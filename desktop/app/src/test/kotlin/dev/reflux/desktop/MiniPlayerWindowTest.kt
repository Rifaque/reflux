package dev.reflux.desktop

import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.win32.StdCallLibrary
import dev.reflux.core.model.MediaId
import dev.reflux.core.playback.PlayerState
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.ui.state.PlaybackSession
import dev.reflux.ui.state.PlayerPresentation
import dev.reflux.ui.state.VideoFrame
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.awt.Component
import java.awt.GraphicsEnvironment
import java.awt.KeyboardFocusManager
import java.awt.Rectangle
import java.awt.event.KeyEvent
import java.nio.file.Files
import java.nio.file.Path
import javax.swing.SwingUtilities
import kotlin.io.path.createDirectories
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The desktop mini-player, in the real shell with a real engine: one playback session, shown across the whole window
 * or in the navigation's dock while the viewer browses, with libmpv rendering into the same native child window
 * throughout (docs/decisions/DECISIONS.md, 2026-11-12, "The desktop mini-player"). This is the feasibility trial that opened M9,
 * kept as the regression test of what it found.
 *
 * It opens a window, so it only runs on request: `./gradlew :desktop:app:test -Preflux.windowTests=true` on a machine
 * with a display, libmpv, and FFmpeg. What it measured is printed as lines that start with `TRIAL`.
 */
class MiniPlayerWindowTest {
    private val root: Path = Files.createTempDirectory("reflux-mini")
    private val media: Path = root.resolve("Media").createDirectories()
    private val first: Path = media.resolve("Night Drive (2021)/Night.Drive.2021.720p.mkv")
    private val second: Path = media.resolve("Harbour Lights (2019)/Harbour.Lights.2019.720p.mkv")

    private lateinit var environment: DesktopEnvironment
    private lateinit var shell: Shell

    private val state: PlayerState get() = shell.ui { shell.app.playback?.state?.value } ?: PlayerState()
    private val position: Long get() = state.positionMs

    private fun awaitPlayer(what: String, condition: (PlayerState) -> Boolean) =
        shell.await(what, state = { "Player: ${shell.app.playback?.state?.value}, ${describe()}" }) { shell.app.playback?.state?.value?.let(condition) == true }

    private fun note(line: String) = println("TRIAL $line")

    private companion object {
        const val COMPLEX_REGION = 3
    }

    @Test
    fun onePlaybackMovesBetweenTheWholeWindowAndTheDock() {
        assumeTrue("window tests not requested", windowTestsRequested)
        assumeTrue("libmpv and ffmpeg are needed", needs("libmpv and ffmpeg", SampleMedia.available))
        SampleMedia.video(first, seconds = 150)
        second.parent.createDirectories()
        Files.copy(first, second)

        environment = DesktopEnvironment(root.resolve("data"))
        media.addedOneAfterAnother()
        environment.addLocalFolder(media)
        runBlocking { environment.pipeline.refresh() }
        val movies = environment.library.movies().associate { it.item.title to it.item.id }
        val nightDrive = movies.getValue("Night Drive")
        val harbour = movies.getValue("Harbour Lights")

        shell = Shell(environment)
        try {
            shell.awaitShown("Recently Added")
            note("environment: ${System.getProperty("os.name")} ${System.getProperty("os.version")}, session ${System.getenv("XDG_SESSION_TYPE") ?: "n/a"}, screens ${screens().map { "${it.width}x${it.height}@${it.x},${it.y}" }}")
            val session = startsAcrossTheWholeWindow()
            val surface = stepsAsideIntoTheDock(session)
            theShellStaysTheViewers(session)
            nothingTakesFocusOrStaysOnTop(session)
            theDockOperatesTheSameSession(session)
            whatCoversThePageHidesThePicture(session)
            theDockFollowsTheWindow(session)
            anotherDisplay(session)
            comesBackToTheWholePlayer(session, surface)
            leavesFullscreenForTheDock(session, surface)
            anotherTitleReplacesTheSession(session, nightDrive, harbour)
            stoppingFromTheDockRecordsThePlace(harbour)
        } finally {
            shell.close()
            root.toFile().deleteRecursively()
        }
    }

    private class Seen(val ms: Long, val picture: Rectangle?, val surface: Rectangle, val overlay: Rectangle?)

    /**
     * B-370: a native surface cannot travel, so a still of its picture does, both ways: what the controls window draws goes in one direction,
     * is seen on the way, and is never there without the surface or the still under the viewer's eye.
     */
    @Test
    fun aStillOfThePictureCrossesThePageBothWays() = crossesBothWays("640x360", 15, 150)

    /** The same with a film as large as they come: its still is sixty times the size, and has to be there as soon. */
    @Test
    fun aLargeFilmsPictureCrossesThePageBothWaysToo() = crossesBothWays("3840x2160", 24, 60)

    private fun crossesBothWays(size: String, rate: Int, seconds: Int) {
        assumeTrue("window tests not requested", windowTestsRequested)
        assumeTrue("a still is Windows' way", isWindows)
        assumeTrue("libmpv and ffmpeg are needed", needs("libmpv and ffmpeg", SampleMedia.available))
        SampleMedia.video(first, seconds, size, rate)
        environment = DesktopEnvironment(root.resolve("data"))
        media.addedOneAfterAnother()
        environment.addLocalFolder(media)
        runBlocking { environment.pipeline.refresh() }
        shell = Shell(environment)
        try {
            shell.awaitShown("See all")
            val session = startsAcrossTheWholeWindow()
            repeat(5) {
                val started = System.nanoTime()
                val still = runBlocking { (shell.app.platform as DesktopPlatform).still() }
                note("still: ${still?.width}x${still?.height} in ${(System.nanoTime() - started) / 1_000_000} ms")
                assertNotNull(still, "the engine gives its picture")
            }
            repeat(3) { round ->
                val away = crossing("away $round") { session.collapse() }
                shell.await("the dock", state = ::describe) { docked() && covered() }
                val back = crossing("back $round") { session.expand() }
                shell.await("the whole window", state = ::describe) { fillsTheWindow() && covered() }
                val leaving = away.mapNotNull { it.picture?.width }
                // Until it is the whole window: after that the player's own controls are what that window draws.
                val coming = back.mapNotNull { it.picture?.width }.let { widths -> widths.take(widths.indexOfFirst { it >= widths.max() - 2 } + 1) }
                assertTrue(leaving.zipWithNext().all { (a, b) -> b <= a + 2 }, "one way into the dock: $leaving")
                assertTrue(coming.zipWithNext().all { (a, b) -> b >= a - 2 }, "one way out of it: $coming")
                assertTrue(leaving.distinct().size > 4 && coming.distinct().size > 4, "seen on the way: $leaving, $coming")
                assertEquals(PlayerStatus.PLAYING, state.status)
            }
        } finally {
            shell.close()
            root.toFile().deleteRecursively()
        }
    }

    /** What is seen while [change] is carried out: the still the controls window draws, and where the surface and that window are. */
    private fun crossing(name: String, change: () -> Unit): List<Seen> {
        val seen = ArrayList<Seen>()
        val started = System.nanoTime()
        shell.ui { change() }
        while (System.nanoTime() - started < 900_000_000L) {
            shell.ui {
                val content = shell.window.contentPane
                val overlay = shell.overlay?.takeIf { it.isShowing }
                val layer = overlay?.let(::skiaLayer)
                val shot = layer?.let { it.javaClass.getMethod("screenshot").invoke(it) as org.jetbrains.skia.Bitmap? }
                // The still is opaque from side to side, the player's controls are here and there, and the rest of that window is nearly nothing.
                val picture = shot?.takeIf { it.width > 0 }?.let { bitmap ->
                    val across = (0 until bitmap.width step 2).filter { x -> (bitmap.height / 8 until bitmap.height step (bitmap.height / 40).coerceAtLeast(1)).any { y -> bitmap.getColor(x, y) ushr 24 > 200 } }
                    if (across.size < 10 || across.size * 2 < (across.last() - across.first()) * 0.97) null else Rectangle(across.first(), 0, across.last() - across.first(), bitmap.height)
                }
                shot?.close()
                seen += Seen((System.nanoTime() - started) / 1_000_000, picture, surfaceInWindow(), overlay?.let { Rectangle(SwingUtilities.convertPoint(it, 0, 0, content), it.size) })
            }
            Thread.sleep(3)
        }
        note("$name: " + seen.fold(ArrayList<String>()) { said, it ->
            val line = "picture ${it.picture?.let { p -> "${p.x}+${p.width}" }} surface ${it.surface.x},${it.surface.y} ${it.surface.width}x${it.surface.height} overlay ${it.overlay?.let { o -> "${o.x},${o.y} ${o.width}x${o.height}" }}"
            if (said.lastOrNull()?.substringAfter(": ") != line) said += "${it.ms}: $line"
            said
        }.joinToString("\n  ", prefix = "\n  "))
        return seen
    }

    private fun skiaLayer(container: java.awt.Container): Component? = container.components.firstNotNullOfOrNull { child ->
        child.takeIf { generateSequence<Class<*>>(it.javaClass) { type -> type.superclass }.any { type -> type.name.endsWith("skiko.SkiaLayer") } } ?: (child as? java.awt.Container)?.let(::skiaLayer)
    }

    private fun startsAcrossTheWholeWindow(): PlaybackSession {
        shell.click("Night Drive, 2021")
        shell.awaitShown("Version")
        shell.click("Play")
        awaitPlayer("playback to start") { it.status == PlayerStatus.PLAYING && it.positionMs > 1_000 }
        val session = assertNotNull(shell.ui { shell.app.playback })
        assertEquals(PlayerPresentation.FULL, session.presentation)
        shell.await("the picture to be the whole window", state = ::describe) { fillsTheWindow() && covered() }
        return session
    }

    /** The first question of the trial: the engine's own native window, moved and resized under it while it plays. */
    private fun stepsAsideIntoTheDock(session: PlaybackSession): Component {
        val surface = surface()
        shell.hoverSurface(0.5f, 0.5f)
        shell.awaitShown("Minimize player")
        // Watched as it goes: every time the toolkit moves or resizes the surface on its way is one step of the journey.
        val steps = java.util.Collections.synchronizedList(ArrayList<Long>())
        val journey = object : java.awt.event.HierarchyBoundsAdapter() {
            override fun ancestorMoved(event: java.awt.event.HierarchyEvent) { steps += System.nanoTime() }
            override fun ancestorResized(event: java.awt.event.HierarchyEvent) { steps += System.nanoTime() }
        }
        shell.ui { surface.addHierarchyBoundsListener(journey) }
        shell.click("Minimize player")
        shell.await("the picture to be in the dock", state = ::describe) { docked() && covered() }
        shell.ui { surface.removeHierarchyBoundsListener(journey) }
        val times = steps.toList()
        if (times.size > 1) {
            val gaps = times.zipWithNext { earlier, later -> (later - earlier) / 1_000_000.0 }
            note("collapse: the surface was moved ${times.size} times over ${"%.0f".format((times.last() - times.first()) / 1_000_000.0)} ms; longest gap between two moves ${"%.0f".format(gaps.max())} ms, median ${"%.0f".format(gaps.sorted()[gaps.size / 2])} ms")
        } else {
            note("collapse: the surface was moved ${times.size} time(s): it went to the dock at once")
        }

        assertSame(session, shell.ui { shell.app.playback }, "the same session")
        assertSame(surface, surface(), "the same native surface: the engine was not given another")
        assertEquals(PlayerPresentation.MINI, session.presentation)
        val dock = shell.ui { surfaceInWindow() }
        val whole = shell.ui { wholeWindow() }
        assertTrue(dock.width < whole.width / 2 && dock.height < whole.height / 2, "the picture is small: $dock in $whole")
        assertTrue(dock.x > whole.width / 2 && dock.y > whole.height / 2, "and in the bottom corner: $dock in $whole")

        val before = position
        awaitPlayer("playback to go on in the dock") { it.status == PlayerStatus.PLAYING && it.positionMs > before + 1_500 }
        theCornersAreRound(true)
        noLightLineBesideThePicture()
        // The picture is on screen there, and the page is on screen around it.
        // The window region is a Windows (User32/Gdi32) diagnostic; elsewhere there is none to read.
        if (isWindows) note("region before capture: ${regionNow()}")
        // A desktop nobody is looking at is not composed: there the picture of it is one colour, and says nothing.
        shell.capture("mini-docked")?.takeIf { shot -> (0 until shot.width step 40).any { x -> (0 until shot.height step 40).any { y -> shot.getRGB(x, y) != shot.getRGB(0, 0) } } }?.let { image ->
            if (isWindows) note("region after capture: ${regionNow()}")
            val (inDock, onPage) = shell.ui {
                val scale = scale()
                val content = shell.window.contentPane
                val origin = SwingUtilities.convertPoint(content, 0, 0, shell.window)
                fun colors(area: Rectangle): Int {
                    val seen = HashSet<Int>()
                    for (x in area.x + 8 until area.x + area.width - 8 step 6) for (y in area.y + 8 until area.y + area.height - 8 step 6) {
                        val px = origin.x + (x / scale).toInt()
                        val py = origin.y + (y / scale).toInt()
                        if (px in 0 until image.width && py in 0 until image.height) seen += image.getRGB(px, py) and 0xF0F0F0
                    }
                    return seen.size
                }
                colors(dock) to colors(Rectangle(whole.width / 4, whole.height / 8, whole.width / 3, whole.height / 3))
            }
            note("screen: $inDock colors inside the dock's picture, $onPage on the page beside it")
            assertTrue(inDock > 8, "the video is visible in the dock ($inDock colors)")
            assertTrue(onPage > 2, "the page is visible around it ($onPage colors)")
        }
        return surface
    }

    /** The page is the viewer's while this plays: pointer and keyboard go to it, and the picture's own window to the picture. */
    private fun theShellStaysTheViewers(session: PlaybackSession) {
        shell.click("Back")
        shell.awaitShown("Recently Added")
        shell.click("Movies")
        shell.awaitShown("Harbour Lights, 2019")
        assertSame(session, shell.ui { shell.app.playback })
        // Escape is Back for the page, not the end of what is playing beside it.
        shell.click("Harbour Lights, 2019")
        shell.awaitShown("Version")
        shell.key(KeyEvent.VK_ESCAPE)
        shell.awaitShown("Harbour Lights, 2019")
        assertSame(session, shell.ui { shell.app.playback }, "Escape went back a page and left the playback alone")
        val before = position
        awaitPlayer("playback to go on while browsing") { it.status == PlayerStatus.PLAYING && it.positionMs > before + 800 }

        if (isWindows) {
            val overlay = assertNotNull(shell.overlay)
            val overPicture = shell.ui { HitTest.rootAt(overlay, 0.5, 0.5) }
            val overPage = shell.ui { HitTest.rootAt(shell.window, 0.5, 0.33) }
            assertEquals(Native.getWindowPointer(overlay), overPicture, "over the picture, the pointer reaches the mini-player's own surface")
            assertEquals(Native.getWindowPointer(shell.window), overPage, "over the page, the pointer reaches the page")
            note("pointer: the system sends input over the picture to the overlay window and input over the page to the main window")
        }
    }

    private fun nothingTakesFocusOrStaysOnTop(session: PlaybackSession) {
        // Linux (B-084): the mini-player is drawn in the Reflux window itself; there is no window of its own to check.
        if (SHAPED_VIDEO) {
            assertNull(shell.overlay)
            shell.ui {
                val active = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
                assertTrue(active == null || active === shell.window, "the active window is the page's, or another application's: ${active?.javaClass?.simpleName}")
            }
            assertSame(session, shell.ui { shell.app.playback })
            return
        }
        val overlay = assertNotNull(shell.overlay)
        shell.ui {
            // An owned window is on top exactly when its owner is (this harness puts its own window there to be seen):
            // the mini-player never asks for more than the Reflux window has.
            assertEquals(shell.window.isAlwaysOnTop, overlay.isAlwaysOnTop, "the mini-player is above the Reflux window and nothing else")
            assertFalse(overlay.focusableWindowState, "and never takes the keyboard from the page")
            assertSame(shell.window, overlay.owner, "it belongs to the Reflux window: it goes where that goes, and has no taskbar entry of its own")
            val active = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
            assertTrue(active == null || active === shell.window, "the active window is the page's, or another application's: ${active?.javaClass?.simpleName} ${active?.let(::whatItSays)}")
        }
        assertSame(session, shell.ui { shell.app.playback })
        note("windows: overlay owned by the main window, not always-on-top, not focusable; ${shell.ui { shell.window.ownedWindows.count { it.isShowing } }} owned window showing")
    }

    private fun theDockOperatesTheSameSession(session: PlaybackSession) {
        shell.click("Pause")
        awaitPlayer("the dock's button to pause") { it.status == PlayerStatus.PAUSED }
        shell.click("Play")
        awaitPlayer("the dock's button to play") { it.status == PlayerStatus.PLAYING }
        // The keyboard's way back to the player, and back out again.
        shell.key(KeyEvent.VK_I)
        shell.await("I to bring the player back", state = ::describe) { session.presentation == PlayerPresentation.FULL && fillsTheWindow() && covered() }
        shell.awaitShown("Minimize player")
        shell.key(KeyEvent.VK_I)
        shell.await("I to put it aside again", state = ::describe) { session.presentation == PlayerPresentation.MINI && docked() && covered() }
        assertSame(session, shell.ui { shell.app.playback })
        assertEquals(PlayerStatus.PLAYING, state.status)
    }

    /** A native surface is above everything Reflux draws in its window, so it is taken out of sight under what covers the page. */
    private fun whatCoversThePageHidesThePicture(session: PlaybackSession) {
        val surface = surface()
        shell.ui { shell.app.offlineOpen = true }
        shell.await("the picture to be out of sight under the sheet", state = ::describe) {
            shell.app.videoFrame == VideoFrame.Hidden && surfaceInWindow().let { it.x + it.width <= 0 } && shell.overlay == null
        }
        val before = position
        awaitPlayer("playback to go on unseen") { it.status == PlayerStatus.PLAYING && it.positionMs > before + 1_200 }
        shell.ui { shell.app.offlineOpen = false }
        shell.await("the picture to be back in the dock", state = ::describe) { docked() && covered() }
        assertSame(surface, surface())
        assertSame(session, shell.ui { shell.app.playback })
        note("covered: out of sight the surface is outside the window and its overlay hidden; playback went on and the same surface came back")
    }

    private fun theDockFollowsTheWindow(session: PlaybackSession) {
        val before = shell.ui { shell.window.bounds }
        // B-092: the dock's place itself must change and come back. A smaller window alone was not enough: right after the resize,
        // before Reflux had laid itself out again, the old dock and the old surface still agreed, and the walk went on while the
        // dock was still moving.
        val dock = shell.ui { (shell.app.videoFrame as VideoFrame.Docked).bounds }
        shell.ui { shell.window.setSize(before.width - 240, before.height - 160) }
        shell.await("the dock to follow a smaller window", state = ::describe) {
            shell.window.width < before.width - 150 && (shell.app.videoFrame as? VideoFrame.Docked)?.bounds.let { it != null && !near(it, dock) } && docked() && covered()
        }
        shell.ui { shell.window.bounds = before }
        shell.await("the dock to follow the window back", state = ::describe) {
            shell.window.width > before.width - 60 && (shell.app.videoFrame as? VideoFrame.Docked)?.bounds.let { it != null && near(it, dock) } && docked() && covered()
        }
        assertEquals(PlayerStatus.PLAYING, state.status)
        assertSame(session, shell.ui { shell.app.playback })
    }

    /** Another display, where there is one: the window is moved there and back, and the picture and its surface go with it. */
    private fun anotherDisplay(session: PlaybackSession) {
        val home = shell.ui { shell.window.bounds }
        val here = shell.ui { shell.window.graphicsConfiguration.bounds }
        val other = screens().firstOrNull { it != here }
        if (other == null) {
            note("displays: one display here; a move to another was not exercised")
            return
        }
        val width = minOf(home.width, other.width - 120)
        val height = minOf(home.height, other.height - 120)
        shell.ui { shell.window.setBounds(other.x + 60, other.y + 60, width, height) }
        shell.await("the window to be on the other display", state = ::describe) { shell.window.graphicsConfiguration.bounds == other && docked() && covered() }
        val before = position
        awaitPlayer("playback to go on there") { it.status == PlayerStatus.PLAYING && it.positionMs > before + 1_000 }
        val scaleThere = shell.ui { scale() }
        shell.ui { shell.window.bounds = home }
        shell.await("the window to be back", state = ::describe) { shell.window.graphicsConfiguration.bounds == here && docked() && covered() }
        assertSame(session, shell.ui { shell.app.playback })
        note("displays: moved to $other (scale $scaleThere) and back to $here (scale ${shell.ui { scale() }}); the picture stayed in its dock and kept playing")
    }

    private fun comesBackToTheWholePlayer(session: PlaybackSession, surface: Component) {
        val before = position
        // A click on the picture is the way back.
        shell.clickSurface(0.5f, 0.5f)
        shell.await("a click on the picture to bring the player back", state = ::describe) {
            session.presentation == PlayerPresentation.FULL && fillsTheWindow() && covered()
        }
        shell.awaitShown("Minimize player")
        theCornersAreRound(false)
        assertSame(session, shell.ui { shell.app.playback })
        assertSame(surface, surface())
        assertTrue(position >= before, "playback carried on from where it was: $before to $position")
        awaitPlayer("playback to go on in the whole window") { it.status == PlayerStatus.PLAYING && it.positionMs > before + 800 }
    }

    private fun leavesFullscreenForTheDock(session: PlaybackSession, surface: Component) {
        val windowed = shell.ui { shell.window.bounds }
        shell.hoverSurface(0.5f, 0.5f)
        shell.click("Fullscreen")
        shell.await("fullscreen", state = ::describe) {
            val screen = shell.window.graphicsConfiguration.bounds
            shell.app.platform.fullscreen && surface().width >= screen.width && surface().height >= screen.height && covered()
        }
        shell.key(KeyEvent.VK_I)
        shell.await("the window to be a window again, with the picture in its dock", state = ::describe) {
            !shell.app.platform.fullscreen && restored(shell.window.bounds, windowed) && docked() && covered()
        }
        theCornersAreRound(true)
        assertSame(session, shell.ui { shell.app.playback })
        assertSame(surface, surface())
        val before = position
        awaitPlayer("playback to go on after fullscreen") { it.status == PlayerStatus.PLAYING && it.positionMs > before + 800 }
        note("fullscreen: collapsing from fullscreen restored the window and docked the same surface")
    }

    /** Playing something else is one session giving way to the next, never two. */
    private fun anotherTitleReplacesTheSession(session: PlaybackSession, playing: MediaId, next: MediaId) {
        // A place worth keeping: the first minute of a film is not one (WatchRules).
        shell.ui { session.seekTo(70_000) }
        awaitPlayer("the seek, from the dock") { it.status == PlayerStatus.PLAYING && it.positionMs >= 70_000 }
        val left = position
        shell.click("Harbour Lights, 2019")
        shell.awaitShown("Version")
        shell.click("Play")
        shell.await("the other film to be what plays", state = ::describe) { shell.app.playback?.let { it !== session && it.title == "Harbour Lights" } == true }
        awaitPlayer("the other film to play") { it.status == PlayerStatus.PLAYING && it.positionMs > 500 }
        assertEquals(1, shell.ui { surfaces().size }, "one video surface: the first engine has gone")
        assertEquals(PlayerPresentation.FULL, shell.ui { shell.app.playback?.presentation }, "a playback the viewer just started has the screen")
        // It went on playing while the other film was found and chosen; its place is where it had got to by then.
        shell.await("the first film's place to be recorded", state = { "left at $left, recorded ${environment.library.watchState(playing)}" }) {
            environment.library.watchState(playing)?.positionMs?.let { it >= left - 1_500 && it <= left + 30_000 } == true
        }
        assertNull(environment.library.watchState(next)?.takeIf { it.completed })
    }

    private fun stoppingFromTheDockRecordsThePlace(playing: MediaId) {
        shell.key(KeyEvent.VK_I)
        shell.await("the picture to be in the dock", state = ::describe) { docked() && covered() }
        shell.ui { shell.app.playback?.seekTo(80_000) }
        awaitPlayer("the seek, from the dock") { it.status == PlayerStatus.PLAYING && it.positionMs >= 80_000 }
        val left = position
        shell.click("Stop playing")
        shell.await("the player to be gone") { shell.app.playback == null && surfaces().isEmpty() && shell.overlay == null }
        shell.await("its place to be recorded", state = { "left at $left, recorded ${environment.library.watchState(playing)}" }) {
            environment.library.watchState(playing)?.positionMs?.let { abs(it - left) < 4_000 } == true
        }
        shell.awaitGone("Stop playing")
    }

    // What the test reads off the real window --------------------------------------------------------------------

    /**
     * What a window says in its own words: the toolkit's error dialog (shown when something unhandled reaches the event
     * queue) carries the exception's text, which a failure message should not leave out.
     */
    private fun whatItSays(window: java.awt.Window): String {
        val found = ArrayList<String>()
        fun walk(component: Component) {
            when (component) {
                is javax.swing.text.JTextComponent -> component.text?.let(found::add)
                is javax.swing.JLabel -> component.text?.let(found::add)
            }
            (component as? java.awt.Container)?.components?.forEach(::walk)
        }
        walk(window)
        return found.joinToString(" | ").take(1500)
    }

    /**
     * The picture's corners are cut into its window as a region while it is in the dock, at the size it has there, in device
     * pixels and the radius of the display it is on; and there is none across the whole window. Skipped off Windows, where the
     * picture stays square.
     */
    private fun theCornersAreRound(inDock: Boolean) {
        if (!System.getProperty("os.name").startsWith("Windows")) return
        shell.await("the picture's corners to be ${if (inDock) "round" else "square"}", state = { regionNow().toString() }) {
            val (kind, box, client, dpi) = regionNow()
            if (inDock) {
                kind == COMPLEX_REGION && box == client && client.first > 0
            } else {
                kind != COMPLEX_REGION
            }
        }
        if (inDock) {
            val (_, _, client, dpi) = regionNow()
            val radius = cornerRegion(client.first, client.second, dpi, 16f)!!.radiusPx
            note("corners: region ${client.first}x${client.second} px at ${dpi} dpi, radius $radius px")
            assertEquals(Math.round(16f * dpi / 96f), radius, "the radius follows the display's scale")
        }
    }

    /**
     * Nothing light is drawn down the picture's edges. The toolkit works in whole units where the video is whole physical pixels
     * (321 units of 1.25 around 401 pixels), so its cut-out for the native window is a pixel wider than the video, and what shows
     * in that pixel is the content pane's colour: it was a bright column along the right edge (237 in all three channels,
     * found at physical pixels). Read from a native-resolution grab, the two columns beyond the picture and the one before
     * its first column are dark, whatever the display's scale. Skipped off Windows.
     */
    private fun noLightLineBesideThePicture() {
        if (!System.getProperty("os.name").startsWith("Windows")) return
        val handle = shell.ui { com.sun.jna.Native.getComponentPointer(surface()) }
        val box = EdgeRect()
        User32Probe.INSTANCE.GetWindowRect(handle, box)
        val scale = shell.ui { shell.window.graphicsConfiguration.defaultTransform.scaleX }
        val user = java.awt.Rectangle(((box.left - 20) / scale).toInt(), ((box.top - 10) / scale).toInt(), ((box.right - box.left + 40) / scale).toInt() + 2, ((box.bottom - box.top + 20) / scale).toInt() + 2)
        Thread.sleep(500)
        val grab = java.awt.Robot().createMultiResolutionScreenCapture(user).resolutionVariants.last() as java.awt.image.BufferedImage
        val originX = Math.round(user.x * scale).toInt()
        val originY = Math.round(user.y * scale).toInt()
        val midY = (box.top + box.bottom) / 2 - originY
        for (column in listOf(box.left - 1, box.right, box.right + 1)) {
            val pixel = grab.getRGB(column - originX, midY)
            val brightest = maxOf((pixel shr 16) and 0xFF, (pixel shr 8) and 0xFF, pixel and 0xFF)
            assertTrue(brightest < 100, "the column at $column beside the picture is dark, not light: $brightest (${box.left}..${box.right})")
        }
        note("edge: the columns beside the picture (${box.left - 1}, ${box.right}, ${box.right + 1}) are dark")
    }

    private data class Region(val kind: Int, val box: Pair<Int, Int>, val client: Pair<Int, Int>, val dpi: Int)

    private fun regionNow(): Region = shell.ui {
        val handle = com.sun.jna.Native.getComponentPointer(surface())
        val client = Rect().also { User32.INSTANCE.GetClientRect(handle, it) }
        val current = Gdi32.INSTANCE.CreateRectRgn(0, 0, 0, 0)
        val kind = User32.INSTANCE.GetWindowRgn(handle, current)
        val box = Rect().also { Gdi32.INSTANCE.GetRgnBox(current, it) }
        Gdi32.INSTANCE.DeleteObject(current)
        Region(kind, (box.right - box.left) to (box.bottom - box.top), (client.right - client.left) to (client.bottom - client.top), User32.INSTANCE.GetDpiForWindow(handle))
    }

    private fun screens(): List<Rectangle> = GraphicsEnvironment.getLocalGraphicsEnvironment().screenDevices.map { it.defaultConfiguration.bounds }

    /**
     * The Linux integrated picture (B-084) is drawn by Compose in the window, not a native surface: it stands here as one
     * component, the same for the whole test (as the picture is), placed where Compose last laid the picture out.
     */
    private val drawnPicture = object : Component() {}

    private fun surfaces(): List<Component> {
        shell.integratedPicture?.let { drawn ->
            val scale = scale()
            drawnPicture.setBounds((drawn.left / scale).toInt(), (drawn.top / scale).toInt(), Math.round(drawn.width / scale).toInt(), Math.round(drawn.height / scale).toInt())
            return listOf(drawnPicture)
        }
        val found = ArrayList<Component>()
        fun walk(component: Component) {
            if (component.name == VideoSurface.NAME && component.isShowing) found += component
            (component as? java.awt.Container)?.components?.forEach(::walk)
        }
        walk(shell.window)
        return found
    }

    private fun surface(): Component = shell.ui { surfaces().singleOrNull() ?: error("expected one video surface, found ${surfaces().size}") }

    private fun scale(): Double = shell.window.graphicsConfiguration.defaultTransform.scaleX

    /** Where the video surface is in the window's content, in the window's pixels. Must run on the UI thread. */
    private fun surfaceInWindow(): Rectangle {
        val surface = surfaces().singleOrNull() ?: return Rectangle()
        shell.integratedPicture?.let { return Rectangle(Math.round(it.left), Math.round(it.top), Math.round(it.width), Math.round(it.height)) }
        val origin = SwingUtilities.convertPoint(surface, 0, 0, shell.window.contentPane)
        val scale = scale()
        return Rectangle(Math.round(origin.x * scale).toInt(), Math.round(origin.y * scale).toInt(), Math.round(surface.width * scale).toInt(), Math.round(surface.height * scale).toInt())
    }

    private fun wholeWindow(): Rectangle {
        val content = shell.window.contentPane
        val scale = scale()
        return Rectangle(0, 0, Math.round(content.width * scale).toInt(), Math.round(content.height * scale).toInt())
    }

    /** Whether the surface is the whole of the window's content, to the pixel a fractional display scale rounds to. */
    private fun fillsTheWindow(): Boolean {
        val surface = surfaceInWindow()
        val whole = wholeWindow()
        val tolerance = (2 * scale()).toInt() + 2
        return abs(surface.x) <= tolerance && abs(surface.y) <= tolerance && abs(surface.width - whole.width) <= tolerance && abs(surface.height - whole.height) <= tolerance
    }

    /** Whether two places of the dock are the same, within what a window manager's own rounding moves it (as [docked]). */
    private fun near(a: androidx.compose.ui.geometry.Rect, b: androidx.compose.ui.geometry.Rect): Boolean {
        val tolerance = (2 * scale()).toFloat() + 2f
        return abs(a.left - b.left) <= tolerance && abs(a.top - b.top) <= tolerance && abs(a.width - b.width) <= tolerance && abs(a.height - b.height) <= tolerance
    }

    /** Whether the surface is where the dock's picture box is, at rest. Must run on the UI thread. */
    private fun docked(): Boolean {
        val frame = shell.app.videoFrame as? VideoFrame.Docked ?: return false
        val surface = surfaceInWindow()
        val tolerance = (2 * scale()).toInt() + 2
        return abs(surface.x - frame.bounds.left) <= tolerance && abs(surface.y - frame.bounds.top) <= tolerance &&
            abs(surface.width - frame.bounds.width) <= tolerance && abs(surface.height - frame.bounds.height) <= tolerance
    }

    /** Whether the overlay window is exactly over the surface. Must run on the UI thread. */
    private fun covered(): Boolean {
        val surface = surfaces().singleOrNull() ?: return false
        // Linux (B-084): the controls are in the window, over the picture; there is no other window to line up.
        if (surface === drawnPicture) return shell.overlay == null
        if (SHAPED_VIDEO) return surface.isShowing && shell.overlay == null
        val overlay = shell.overlay ?: return false
        return surface.locationOnScreen == overlay.locationOnScreen && surface.size == overlay.size
    }

    private fun describe(): String {
        val surface = surfaces().singleOrNull()
        return "frame=${shell.app.videoFrame} presentation=${shell.app.playback?.presentation} surface=${surfaceInWindow()} whole=${wholeWindow()} " +
            "surfaceOnScreen=${surface?.takeIf { it !== drawnPicture }?.let { runCatching { it.locationOnScreen }.getOrNull() }} overlay=${shell.overlay?.bounds} window=${shell.window.bounds} fullscreen=${shell.app.platform.fullscreen}"
    }

    private fun restored(now: Rectangle, before: Rectangle): Boolean =
        if (isWindows) now == before else now.size == before.size && now.location.distance(before.location) <= 48.0
}

/** Asks Windows which top-level window the pointer would reach at a point of the screen, without moving the pointer there. */
private object HitTest {
    @Suppress("FunctionName")
    private interface User32 : StdCallLibrary {
        fun WindowFromPoint(point: Long): Pointer?
        fun GetAncestor(window: Pointer, flags: Int): Pointer?
        fun GetWindowRect(window: Pointer, rectangle: IntArray): Boolean
    }

    private val user32: User32 by lazy { Native.load("user32", User32::class.java) }
    private const val GA_ROOT = 2

    /** The top-level window the pointer reaches at a point of [window], given as fractions of its size on screen. */
    fun rootAt(window: java.awt.Window, fractionX: Double, fractionY: Double): Pointer? {
        val rectangle = IntArray(4)
        if (!user32.GetWindowRect(Native.getWindowPointer(window), rectangle)) return null
        val x = (rectangle[0] + (rectangle[2] - rectangle[0]) * fractionX).toLong()
        val y = (rectangle[1] + (rectangle[3] - rectangle[1]) * fractionY).toLong()
        // A POINT passed by value is its two 32-bit halves in one register.
        val hit = user32.WindowFromPoint((y shl 32) or (x and 0xFFFFFFFFL)) ?: return null
        return user32.GetAncestor(hit, GA_ROOT)
    }
}

@com.sun.jna.Structure.FieldOrder("left", "top", "right", "bottom")
class EdgeRect : com.sun.jna.Structure() {
    @JvmField var left = 0
    @JvmField var top = 0
    @JvmField var right = 0
    @JvmField var bottom = 0
}

interface User32Probe : com.sun.jna.Library {
    fun GetWindowRect(window: com.sun.jna.Pointer, rect: EdgeRect): Boolean

    companion object { val INSTANCE: User32Probe by lazy { com.sun.jna.Native.load("user32", User32Probe::class.java) } }
}
