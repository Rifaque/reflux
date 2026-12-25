package dev.reflux.desktop.setup

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.jetbrains.skia.EncodedImageFormat

/** Reflux Setup's pages (LINUX-04): by keyboard alone, and drawn at the sizes and scales they have to hold. */
@OptIn(ExperimentalTestApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
class SetupPagesTest {
    private val start = SetupView(version = "0.9.0-beta.5", folder = "/home/tester/.local/opt/reflux", space = "Needs about 190 MB. 57 GB free.", library = "~/.local/share/reflux", prototype = true)

    private var view by mutableStateOf(start)
    private var gone = 0
    private val actions = SetupActions(
        goOn = { view = view.copy(page = if (view.page == SetupPage.WELCOME) SetupPage.FOLDER else SetupPage.INSTALLING) },
        back = { view = view.copy(page = SetupPage.WELCOME) }, cancel = { gone++ },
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
        view = view.copy(page = SetupPage.FOLDER)
        setContent { SetupScreen(view, actions) }
        waitForIdle()
        tabTo("Folder")
        press(Key.Enter)
        assertEquals(SetupPage.INSTALLING, view.page)
    }

    /** In the smallest window everything can still be reached: what does not fit scrolls, and the buttons stay. */
    @Test
    fun aSmallWindowLeavesNothingOutOfReach() = runDesktopComposeUiTest(360, 320) {
        view = view.copy(page = SetupPage.FOLDER)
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

    /** Pictures to look at, with `-Preflux.screenshots=<folder>`: each page at three scales, and in the shapes a tiling desktop gives. */
    @Test
    fun pictures() {
        val folder = System.getProperty("reflux.screenshots")?.let(::File) ?: return
        folder.mkdirs()
        val shapes = listOf(Triple("100", 745 to 540, 1f), Triple("150", 1118 to 810, 1.5f), Triple("200", 1490 to 1080, 2f), Triple("narrow", 420 to 900, 1f), Triple("low", 900 to 340, 1f), Triple("small", 360 to 320, 1f), Triple("large", 1600 to 1000, 1f))
        for (page in SetupPage.entries) for ((name, size, density) in shapes) {
            val scene = ImageComposeScene(size.first, size.second, Density(density)) {
                SetupScreen(start.copy(page = page, step = "Copying Reflux", done = 0.46f), SetupActions())
            }
            val picture = (1..4).map { scene.render(it * 100_000_000L) }.last()
            File(folder, "setup-${page.name.lowercase()}-$name.png").writeBytes(picture.encodeToData(EncodedImageFormat.PNG)!!.bytes)
            scene.close()
        }
    }
}
