package dev.reflux.desktop.setup

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Reflux Setup's pages (LINUX-04): by keyboard alone, and drawn at the sizes and scales they have to hold. */
@OptIn(ExperimentalTestApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
class SetupPagesTest {
    private val start = SetupView(version = "0.9.0-beta.5", folder = "/home/tester/.local/opt/reflux", space = "Needs about 190 MB. 57 GB free.", library = "~/.local/share/reflux")

    private val folder = start.copy(page = SetupPage.FOLDER, title = "Install Reflux", buttons = SetupButtons(main = "Install", other = "Back"))

    private var view by mutableStateOf(start)
    private var gone = 0
    private val actions = SetupActions(
        goOn = { view = if (view.page == SetupPage.WELCOME) folder else view.copy(page = SetupPage.INSTALLING, buttons = SetupButtons()) },
        back = { view = view.copy(page = SetupPage.WELCOME, buttons = start.buttons) }, cancel = { gone++ },
        folder = { view = view.copy(folder = it) }, inMenu = { view = view.copy(inMenu = it) }, onDesktop = { view = view.copy(onDesktop = it) },
    )

    private fun DesktopComposeUiTest.press(key: Key) {
        onRoot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /** Tab until [name] has the focus: it has to be reachable, in a round of the page. */
    private fun DesktopComposeUiTest.tabTo(name: String) {
        repeat(12) {
            if (onAllNodes(isFocused() and (hasText(name) or hasContentDescription(name))).fetchSemanticsNodes().isNotEmpty()) return
            press(Key.Tab)
        }
        error("Tab never reached $name")
    }

    @Test
    fun everyPageIsDoneWithTheKeyboardAlone() = runDesktopComposeUiTest(745, 540) {
        setContent { SetupScreen(view, actions) }
        waitForIdle()
        press(Key.Enter)
        assertEquals(SetupPage.FOLDER, view.page, "Enter goes on")
        for (name in listOf("Back", "Cancel", "Folder", "Browse", "Add a desktop shortcut")) tabTo(name)
        press(Key.Spacebar)
        assertTrue(view.onDesktop, "Space turns a switch")
        tabTo("Add to the applications menu")
        press(Key.Spacebar)
        assertFalse(view.inMenu)
        tabTo("Back")
        press(Key.Enter)
        assertEquals(SetupPage.WELCOME, view.page, "Enter presses the button it is on, not the page's main one")
        press(Key.Escape)
        assertEquals(1, gone, "Escape goes away")
    }

    @Test
    fun enterInTheFieldInstalls() = runDesktopComposeUiTest(745, 540) {
        view = folder
        setContent { SetupScreen(view, actions) }
        waitForIdle()
        tabTo("Folder")
        press(Key.Enter)
        assertEquals(SetupPage.INSTALLING, view.page)
    }

    /** In the smallest window everything can still be reached: what does not fit scrolls, and the buttons stay. */
    @Test
    fun aSmallWindowLeavesNothingOutOfReach() = runDesktopComposeUiTest(360, 320) {
        view = folder
        setContent { SetupScreen(view, actions) }
        waitForIdle()
        for (name in listOf("Install", "Cancel")) onNode(hasText(name) and hasClickAction()).assertIsDisplayed()
        tabTo("Add a desktop shortcut")
        onNode(hasText("Add a desktop shortcut")).assertIsDisplayed()
    }

    @Test
    fun theShortcutIsOfferedOnlyWhereADesktopShowsFiles() {
        for (yes in listOf("KDE", "ubuntu:GNOME", "X-Cinnamon", "XFCE")) assertTrue(desktopShowsIcons(yes), yes)
        for (no in listOf("GNOME", "niri", "sway", "Hyprland", "")) assertFalse(desktopShowsIcons(no), no)
    }

    /** What a low window cuts off is read with the keys too, and why a folder can't be used is brought to where it is seen. */
    @Test
    fun wordsBelowTheWindowAreReachedWithTheKeys() = runDesktopComposeUiTest(360, 320) {
        view = view.copy(words = List(12) { "line $it of what it says" }.joinToString("\n"))
        setContent { SetupScreen(view, actions) }
        waitForIdle()
        onNode(hasText("Free software", substring = true)).assertIsNotDisplayed()
        repeat(8) { press(Key.DirectionDown) }
        onNode(hasText("Free software", substring = true)).assertIsDisplayed()
        view = folder.copy(turn = 1)
        waitForIdle()
        view = view.copy(problem = "Reflux keeps your library there.")
        waitForIdle()
        onNode(hasText("Reflux keeps your library there.")).assertIsDisplayed()
    }

    /** As measured under KWin: a title bar of 28 taken from the page. A tile, and a page larger than asked for, are left alone. */
    @Test
    fun whatTheFrameTookFromThePageIsAdded() {
        assertEquals(30, frameShare(540, 510))
        assertEquals(0, frameShare(540, 540))
        assertEquals(0, frameShare(540, 1040))
        assertEquals(0, frameShare(540, 340))
    }
}
