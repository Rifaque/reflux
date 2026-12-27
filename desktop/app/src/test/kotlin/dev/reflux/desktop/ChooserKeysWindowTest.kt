package dev.reflux.desktop

import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.ui.state.Destination
import org.junit.Assume.assumeTrue
import java.awt.Component
import java.awt.Container
import java.awt.Window
import java.awt.event.KeyEvent
import java.nio.file.Files
import java.nio.file.Path
import javax.swing.JFileChooser
import javax.swing.JTextField
import javax.swing.SwingUtilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * B-112: what is typed in the toolkit's folder chooser (Linux without zenity or kdialog) is the chooser's and not Reflux's
 * shortcuts; and Reflux's are its own again once it is closed. Real windows; run with `-Preflux.windowTests=true`.
 */
class ChooserKeysWindowTest {
    private val root: Path = Files.createTempDirectory("reflux-chooser")

    private fun chooser(): JFileChooser? = Window.getWindows().filter { it.isShowing }.firstNotNullOfOrNull { find<JFileChooser>(it) }

    private inline fun <reified T : Component> find(root: Component): T? = walk(root).filterIsInstance<T>().firstOrNull()

    private fun walk(root: Component): Sequence<Component> = sequence {
        yield(root)
        if (root is Container) for (child in root.components) yieldAll(walk(child))
    }

    private fun Shell.press(target: Component, code: Int, char: Char = KeyEvent.CHAR_UNDEFINED) = ui {
        target.dispatchEvent(KeyEvent(target, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, code, char))
        if (char != KeyEvent.CHAR_UNDEFINED) target.dispatchEvent(KeyEvent(target, KeyEvent.KEY_TYPED, System.currentTimeMillis(), 0, KeyEvent.VK_UNDEFINED, char))
        target.dispatchEvent(KeyEvent(target, KeyEvent.KEY_RELEASED, System.currentTimeMillis(), 0, code, char))
    }

    /** Opened as [FolderPicker] opens it: modal, on the window's own thread. */
    private fun Shell.openChooser(): JFileChooser {
        SwingUtilities.invokeLater { JFileChooser(root.toFile()).apply { fileSelectionMode = JFileChooser.DIRECTORIES_ONLY }.showOpenDialog(window) }
        await("the chooser") { chooser() != null }
        return assertNotNull(ui { chooser() })
    }

    @Test
    fun whatIsTypedInTheChooserIsTheChoosers() {
        assumeTrue("window tests not requested", windowTestsRequested)
        try {
            Shell(DesktopEnvironment(root.resolve("data"))).use { shell ->
                shell.awaitShown("Point Reflux at your media")
                val page = shell.ui { shell.app.navigator.current }
                var chooser = shell.openChooser()
                val name = assertNotNull(shell.ui { find<JTextField>(chooser) }, "its field for a name")
                shell.ui { name.text = "" }
                for (c in "fkjlm") shell.press(name, KeyEvent.getExtendedKeyCodeForChar(c.code), c)
                assertEquals("fkjlm", shell.ui { name.text }, "what was typed is in the chooser")
                // The chooser's own meanings for these (Backspace goes up a folder) are its own.
                for (code in listOf(KeyEvent.VK_SPACE, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_BACK_SPACE, KeyEvent.VK_TAB)) shell.press(chooser, code)
                Thread.sleep(300)
                assertFalse(shell.ui { shell.app.platform.fullscreen }, "F is a letter there")
                assertEquals(page, shell.ui { shell.app.navigator.current })
                assertEquals(null, shell.focused(), "the arrows moved nothing on the page")
                assertTrue(shell.ui { chooser() != null }, "and it is still open")
                // Escape is its own too: it closes the chooser, and goes nowhere on the page.
                shell.press(chooser, KeyEvent.VK_ESCAPE)
                shell.await("Escape to close the chooser") { chooser() == null }
                assertEquals(page, shell.ui { shell.app.navigator.current })
                // And Reflux's shortcuts are Reflux's again.
                shell.key(KeyEvent.VK_F)
                shell.await("F for fullscreen") { shell.app.platform.fullscreen }
                shell.key(KeyEvent.VK_F)
                shell.await("and back") { !shell.app.platform.fullscreen }
                shell.key(KeyEvent.VK_DOWN)
                shell.await("an arrow to move on the page") { shell.focused() != null }
                // Once more, so that the first was not the last.
                chooser = shell.openChooser()
                shell.press(assertNotNull(shell.ui { find<JTextField>(chooser) }), KeyEvent.VK_F, 'f')
                Thread.sleep(200)
                assertFalse(shell.ui { shell.app.platform.fullscreen })
                shell.ui { chooser.cancelSelection() }
                shell.await("the chooser to close") { chooser() == null }
                assertEquals(Destination.Home, shell.ui { shell.app.navigator.current })
            }
        } finally {
            root.toFile().deleteRecursively()
        }
    }

    /** M2 of B-103: a Reflux that comes forward has its focus where it was: in the field that was typed in, or on the control gone to. */
    @Test
    fun comingForwardLeavesFocusWhereItWas() {
        assumeTrue("window tests not requested", windowTestsRequested)
        try {
            Shell(DesktopEnvironment(root.resolve("data"))).use { shell ->
                shell.awaitShown("Point Reflux at your media")
                val focus = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager()
                fun forward(what: String) {
                    val owner = shell.ui { focus.focusOwner }
                    val named = shell.focused()
                    // Asked while it is in front: nothing is moved.
                    shell.ui { bringForward(shell.window) }
                    Thread.sleep(300)
                    assertEquals(owner, shell.ui { focus.focusOwner }, "$what: the toolkit's focus, in front already")
                    assertEquals(named, shell.focused(), "$what, in front already")
                    // And out of the taskbar.
                    shell.ui { shell.window.extendedState = java.awt.Frame.ICONIFIED }
                    shell.await("it to be minimised") { shell.window.extendedState and java.awt.Frame.ICONIFIED != 0 && focus.focusedWindow !== shell.window }
                    Thread.sleep(500)
                    shell.ui { bringForward(shell.window) }
                    shell.await("it to be in front", state = { "state ${shell.window.extendedState} focused ${focus.focusedWindow}" }) { shell.window.extendedState and java.awt.Frame.ICONIFIED == 0 && focus.focusedWindow === shell.window }
                    shell.await("$what: focus to be where it was", state = { "the toolkit's is ${focus.focusOwner?.javaClass?.name} (was ${owner?.javaClass?.name}), on ${shell.focused()} (was $named)" }) {
                        focus.focusOwner === owner && shell.focused() == named
                    }
                }
                shell.await("the window to have focus") { focus.focusedWindow === shell.window && focus.focusOwner != null }
                shell.key(KeyEvent.VK_DOWN)
                shell.await("focus on the page") { shell.focused() != null }
                forward("a control")
                shell.click("Search")
                shell.await("the field") { shell.app.textInputActive }
                forward("a field")
                assertTrue(shell.ui { shell.app.textInputActive }, "the field is typed in still")
                // Nothing focused, a field not typed in: none is gone into.
                shell.click("Home")
                shell.await("Home") { shell.app.navigator.current == Destination.Home && !shell.app.textInputActive }
                // A click leaves no focus in the navigation (B-271).
                shell.await("no focus left behind") { shell.focused() == null }
                forward("nothing")
                assertFalse(shell.ui { shell.app.textInputActive }, "no field was gone into")
            }
        } finally {
            root.toFile().deleteRecursively()
        }
    }
}
