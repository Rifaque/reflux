package dev.reflux.desktop

import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputModality
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.desktop.engine.FolderAddition
import dev.reflux.desktop.gamepad.GamepadReader
import dev.reflux.desktop.gamepad.GamepadState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.awt.KeyboardFocusManager
import java.awt.event.KeyEvent
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Browsing in the real window: with a mouse, and with a controller read through the shell's real input
 * path (reader, translator, UI thread, semantic actions, toolkit focus).
 *
 * It opens windows, so it only runs on request: `./gradlew :desktop:app:test -Preflux.windowTests=true`.
 */
class BrowsingWindowTest {
    private val root: Path = Files.createTempDirectory("reflux-browsing")

    private val movies = listOf(
        "Alien (1979)", "Arrival (2016)", "Dune (2021)", "Heat (1995)", "Interstellar (2014)", "Parasite (2019)",
        "The Matrix (1999)", "Whiplash (2014)", "Night Drive (2021)", "The Long Road (1998)", "Paper Moon (1973)", "Solaris (1972)",
    )

    private fun environment(): DesktopEnvironment {
        val media = root.resolve("Media")
        fun file(relative: String) = media.resolve(relative).also { it.parent.createDirectories() }.writeBytes(ByteArray(8))
        movies.forEach { file("$it/$it.mkv") }
        for (episode in 1..3) file("Harbour Lights/Season 1/Harbour.Lights.S01E0$episode.mkv")
        return DesktopEnvironment(root.resolve("data")).also { environment ->
            media.addedOneAfterAnother()
            val added = environment.addLocalFolder(media) as FolderAddition.Added
            runBlocking { environment.library.scan(added.source) }
        }
    }

    @Test
    fun theMouseBrowsesTheRealWindow() {
        assumeTrue("window tests not requested", windowTestsRequested)
        try {
            Shell(environment()).use { shell ->
                val app = shell.app
                shell.awaitShown("Recently Added")
                // On X11 the engine must not be able to take the toolkit's error handler away (see X11ErrorGuard).
                if (X11ErrorGuard.needed) assertNotNull(X11ErrorGuard.create(), "the X11 error guard is in place")

                // Hovering a row offers to page it; paging moves it.
                val hidden = movies.map { it.replace(" (", ", ").removeSuffix(")") }.filterNot { shell.shows(it) }
                assertTrue(hidden.isNotEmpty(), "the row is longer than the window is wide")
                shell.clickRevealedBy("Recently Added", belowDp = 150f, target = "More of Recently Added")
                shell.await("the row to page") { hidden.any { shell.shows(it) } }

                // The wheel scrolls the page.
                val before = shell.boundsOf("Recently Added").top
                shell.wheel("Recently Added", 2)
                shell.await("the page to scroll") { shell.boundsOf("Recently Added").top < before - 40f }

                // Navigation, details, and the ways back.
                shell.click("Movies")
                shell.awaitShown("12 titles")
                shell.click("Paper Moon, 1973")
                shell.awaitShown("Version")
                assertTrue(shell.ui { app.navigator.current } is Destination.Details)
                shell.click("Add to favorites")
                shell.awaitShown("Remove from favorites")
                shell.key(KeyEvent.VK_ESCAPE)
                shell.awaitShown("12 titles")
                assertEquals(Destination.Movies, shell.ui { app.navigator.current })
                shell.click("Paper Moon, 1973, in your favorites")
                shell.awaitShown("Version")
                shell.click("Back")
                shell.awaitShown("12 titles")

                // The keyboard reaches a show's card and opens it. Enter is the toolkit's to deliver to the focused
                // control, which it does only to the window keys go to, so the window is made that one, as it is
                // for anyone typing into it.
                shell.click("Shows")
                shell.awaitShown("1 title")
                shell.ui { shell.window.requestFocus() }
                shell.await("the window to take the keyboard") { KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner != null }
                shell.await("a show's card to take focus", state = { "Focused: ${shell.focused()}" }) {
                    shell.focused()?.startsWith("Harbour Lights") == true || run { shell.key(KeyEvent.VK_DOWN); false }
                }
                shell.key(KeyEvent.VK_ENTER)
                shell.await("the show's page to open") { (app.navigator.current as? Destination.Details)?.itemId == app.library.shows().single().item.id }
                shell.awaitShown("Play S1 · E1")
                shell.key(KeyEvent.VK_ESCAPE)
                shell.awaitShown("1 title")

                // Search: a question in words, results, and clearing.
                shell.click("Search")
                shell.awaitShown("Search your whole library")
                shell.await("the search field to take the keyboard", state = { "Focused: ${shell.focused()}" }) { shell.ui { app.textInputActive } }
                shell.type("favorites")
                shell.awaitShown("Paper Moon, 1973, in your favorites")
                assertFalse(shell.shows("Heat, 1995"))
                shell.click("Clear search")
                shell.awaitShown("Search your whole library")
                assertEquals("", shell.ui { app.searchQuery })

                // Sources is a destination of the sidebar, with pages of its own stacked on it.
                shell.click("Sources")
                shell.awaitShown("Add media")
                shell.capture("window-sources")
                shell.click("Add media")
                shell.awaitShown("A folder on this device")
                shell.capture("window-add-media")
                shell.click("Network share")
                shell.awaitShown("Add a network share")
                shell.capture("window-connect")
                shell.click("Cancel")
                shell.await("the choice again") { app.navigator.current == Destination.AddSource }
                shell.click("Back")
                shell.await("the sources again") { app.navigator.current == Destination.Sources }
                // Another destination from the sidebar leaves it.
                shell.click("Search")
                shell.await("the page to be left") { app.navigator.current == Destination.Search }

                shell.click("Home")
                shell.awaitShown("Recently Added")
                assertEquals(InputModality.POINTER, shell.ui { app.input.modality })
            }
        } finally {
            root.toFile().deleteRecursively()
        }
    }

    /** A controller whose buttons the test presses. Everything downstream of the reader is the real shell. */
    private class ScriptedGamepad(private val family: ControllerFamily) : GamepadReader {
        @Volatile private var state = GamepadState("scripted", family, emptySet())

        private val polls = java.util.concurrent.atomic.AtomicInteger()

        override fun poll(): List<GamepadState> = listOf(state).also { polls.incrementAndGet() }

        /** Until what is held has been read, by a look that began after it was: a time is not that, on a machine too busy to look. */
        private fun read() {
            val seen = polls.get()
            val end = System.nanoTime() + 10_000_000_000
            while (polls.get() < seen + 2) { check(System.nanoTime() < end) { "the controller is not being read" }; Thread.sleep(2) }
        }

        fun press(button: GamepadButton) {
            state = state.copy(buttons = setOf(button))
            read()
            state = state.copy(buttons = emptySet())
            read()
            Thread.sleep(70)
        }

        fun stick(x: Float, y: Float, holdMs: Long = 70) {
            state = state.copy(stickX = x, stickY = y)
            read()
            Thread.sleep(holdMs)
            state = state.copy(stickX = 0f, stickY = 0f)
            read()
            Thread.sleep(70)
        }
    }

    @Test
    fun aControllerBrowsesTheRealWindow() {
        assumeTrue("window tests not requested", windowTestsRequested)
        val pad = ScriptedGamepad(ControllerFamily.PLAYSTATION)
        try {
            val environment = environment()
            Shell(environment, pad).use { shell ->
                val app = shell.app
                shell.awaitShown("Recently Added")
                // Controllers act only on the application in use; the test window has to be that application.
                shell.ui { shell.window.requestFocus() }
                val active = runCatching { shell.await("the window to become active", 5_000) { KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow != null } }.isSuccess
                assumeTrue("the test window could not become the active window", needs("the test window as the active window", active))

                // The first press morphs the layout and puts focus on the main action; no mode was switched.
                assertFalse(shell.prompted("Cross"))
                pad.press(GamepadButton.DPAD_DOWN)
                shell.await("the layout to morph") { app.input.modality == InputModality.DIRECTIONAL }
                assertEquals(ControllerFamily.PLAYSTATION, shell.ui { app.input.controllerFamily })
                shell.await("the controller's prompts") { shell.prompted("Cross") }
                // Y, the sidebar, in its family's terms (Phase 2, F-P2; Start still opens Sources, without a prompt).
                shell.await("its Triangle prompt") { shell.prompted("Triangle Sidebar") }
                assertEquals(Destination.Home, shell.ui { app.navigator.current })
                Thread.sleep(500)
                shell.capture("window-controller")

                // Down to the first row, along it with the stick, and into a title; each move seen before the next, since on a
                // starved machine a press can come before the last has landed (B-116: A once played the hero's title).
                val onHero = shell.focused()
                pad.press(GamepadButton.DPAD_DOWN)
                shell.await("the first row to take focus", state = { "Focused: ${shell.focused()}" }) { shell.focused().let { it != null && it != onHero } }
                val inRow = shell.focused()
                pad.stick(1f, 0f)
                shell.await("the stick to move along the row", state = { "Focused: ${shell.focused()}" }) { shell.focused().let { it != null && it != inRow } }
                pad.press(GamepadButton.FACE_SOUTH)
                shell.await("details to open") { app.navigator.current is Destination.Details }
                shell.await("the way back in its terms") { shell.prompted("Circle") }
                pad.press(GamepadButton.FACE_EAST)
                shell.await("Back to return Home") { app.navigator.current == Destination.Home }

                // Holding a direction travels. What the machine was found to decode refreshes pages once, a few
                // seconds after start; that is not navigation.
                shell.await("the decode probe to finish", timeoutMs = 30_000) { environment.capabilities.probeFinished }
                pad.press(GamepadButton.DPAD_DOWN)
                pad.press(GamepadButton.DPAD_DOWN)
                val start = shell.ui { app.revision }
                pad.stick(1f, 0f, holdMs = 1_200)
                assertEquals(start, shell.ui { app.revision }, "navigation alone changes nothing in the library")

                // Options shrinks the sidebar to its icons and back, staying on the page (F-P1, CACHY-004).
                pad.press(GamepadButton.START)
                shell.await("the sidebar shrunk") { shell.ui { app.navigationCollapsed } && shell.prompted("Expand sidebar") }
                pad.press(GamepadButton.START)
                shell.await("the sidebar full again") { shell.ui { !app.navigationCollapsed } }
                assertEquals(Destination.Home, shell.ui { app.navigator.current }, "Options opened nothing")

                // Create toggles fullscreen, in the real window.
                pad.press(GamepadButton.SELECT)
                shell.await("fullscreen") { app.platform.fullscreen }
                pad.press(GamepadButton.SELECT)
                shell.await("windowed") { !app.platform.fullscreen }

                // The pointer takes over again just by being used.
                shell.click("Movies")
                shell.await("pointer mode") { app.input.modality == InputModality.POINTER }
                shell.await("the prompts to go") { !shell.prompted("Cross") }
            }
        } finally {
            root.toFile().deleteRecursively()
        }
    }
}
