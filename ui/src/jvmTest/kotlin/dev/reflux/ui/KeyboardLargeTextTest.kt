package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputSignal
import dev.reflux.library.createProfile
import dev.reflux.library.setPin
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.InputKind
import dev.reflux.ui.state.KeyboardMode
import dev.reflux.core.source.ConnectionKind
import dev.reflux.library.SourceConnections
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * B-111: what a key says is whole at every text size, with a controller's buttons on the keys and without. Measured, at the
 * sizes the systems go to: 200 % on Android, 225 % on Windows.
 */
@OptIn(ExperimentalTestApi::class)
class KeyboardLargeTextTest {
    private class Screen(val name: String, val width: Int, val height: Int, val television: Boolean = false)

    private val screens = listOf(
        Screen("desk", 1440, 900), Screen("small desk", 900, 600), Screen("television", 960, 540, television = true),
        Screen("tablet", 1280, 800), Screen("tablet upright", 800, 1280), Screen("small tablet", 960, 600),
        Screen("phone", 412, 915), Screen("phone on its side", 915, 412),
    )

    /** Every screen at every size where the pictures are asked for too (-Preflux.screenshots); else the largest, and all of them on two. */
    private fun sizes(on: Screen): List<Float> =
        if (System.getProperty("reflux.screenshots").isNullOrBlank() && on.name != "television" && on.name != "desk") listOf(2.25f) else listOf(1f, 1.3f, 2f, 2.25f)

    private fun largest(on: Screen): List<Float> = if (on.name == "television") listOf(1f, 2.25f) else sizes(on).takeLast(1)

    private fun DesktopComposeUiTest.press(app: AppState, b: GamepadButton) {
        runOnIdle { app.onGamepadButton(b, ControllerFamily.XBOX) }
        waitForIdle()
    }

    private val key = SemanticsMatcher("a key") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("key:") == true }

    private fun SemanticsNode.under(): List<SemanticsNode> = children.flatMap { listOf(it) + it.under() }

    /** What is wrong with the keys on screen, in words; nothing when each says the whole of what it says. */
    private fun DesktopComposeUiTest.cut(window: Rect): List<String> = onAllNodes(key, useUnmergedTree = true).fetchSemanticsNodes().also { assertTrue(it.size >= 12, "${it.size} keys") }.flatMap { node ->
        val tag = node.config[SemanticsProperties.TestTag]
        val keyAt = Rect(node.positionInRoot, androidx.compose.ui.geometry.Size(node.size.width.toFloat(), node.size.height.toFloat()))
        val texts = node.under().mapNotNull { child ->
            val results = mutableListOf<TextLayoutResult>()
            child.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
            results.firstOrNull()?.let { child to it }
        }
        buildList {
            if (keyAt.left < window.left - 1 || keyAt.right > window.right + 1 || keyAt.top < window.top - 1 || keyAt.bottom > window.bottom + 1) add("$tag is out of the window: $keyAt")
            for ((child, result) in texts) {
                val said = result.layoutInput.text.text
                val at = Rect(child.positionInRoot, androidx.compose.ui.geometry.Size(child.size.width.toFloat(), child.size.height.toFloat()))
                val needs = result.multiParagraph.maxIntrinsicWidth
                if (needs > child.size.width + 1.5f || result.multiParagraph.height > child.size.height + 1.5f) add("\"$said\" on $tag needs $needs x ${result.multiParagraph.height} and has ${child.size}")
                else if (at.left < keyAt.left - 1 || at.right > keyAt.right + 1 || at.top < keyAt.top - 1 || at.bottom > keyAt.bottom + 1) add("\"$said\" on $tag is at $at, past its key $keyAt")
            }
        }
    }

    private fun DesktopComposeUiTest.settle() { mainClock.advanceTimeBy(700); waitForIdle() }

    private fun DesktopComposeUiTest.search(app: AppState) {
        awaitText("Recently Added")
        runOnIdle { app.onSignal(InputSignal.GamepadButtonPress(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX)) }
        runOnIdle { app.go(Destination.Search) }
        await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() && app.textInputActive }
        press(app, GamepadButton.FACE_SOUTH)
        await("the keyboard") { app.keyboard != null }
        settle()
    }

    private fun DesktopComposeUiTest.keysAt(): Map<String, Rect> = onAllNodes(key).fetchSemanticsNodes().associate { it.config[SemanticsProperties.TestTag] to it.boundsInRoot }

    /** Whether a button's picture is drawn on its key: something is, to the left of the erase key's own sign. */
    private fun DesktopComposeUiTest.drawnOnKeys(): Boolean {
        val erase = onAllNodes(key).fetchSemanticsNodes().first { it.config[SemanticsProperties.TestTag] == "key:Erase" }.boundsInRoot
        val pixels = onRoot().captureToImage().toPixelMap()
        val y = erase.center.y.toInt()
        val lit = (erase.left.toInt() + 6 until erase.right.toInt() - 6).filter { pixels[it, y].let { c -> c.red + c.green + c.blue } > 1.2f }
        // The sign alone is one group in the middle; the picture beside it makes the whole wider than the sign is.
        return lit.isNotEmpty() && lit.last() - lit.first() > 30
    }

    private fun check(what: String, found: MutableList<String>, cut: List<String>) { found += cut.map { "$what: $it" } }

    @Test
    fun withAControllerEveryKeyIsWhole() {
        val found = mutableListOf<String>()
        for (screen in screens) for (size in sizes(screen)) {
            screen(populated(metadata = false), FakePlatform(television = screen.television), width = screen.width, height = screen.height, fontScale = size) { app ->
                search(app)
                val window = Rect(0f, 0f, screen.width.toFloat(), screen.height.toFloat())
                check("${screen.name} at $size, letters", found, cut(window))
                save("keyboard-${screen.name.replace(' ', '-')}-$size")
                press(app, GamepadButton.STICK_LEFT)
                press(app, GamepadButton.STICK_LEFT)
                settle()
                check("${screen.name} at $size, capitals", found, cut(window))
                press(app, GamepadButton.TRIGGER_LEFT)
                settle()
                check("${screen.name} at $size, symbols", found, cut(window))
                // Going to the symbols and back moves no key.
                press(app, GamepadButton.TRIGGER_LEFT)
                settle()
                val there = keysAt()
                press(app, GamepadButton.TRIGGER_LEFT)
                settle()
                if (there["key:Erase"] != keysAt()["key:Erase"]) found += "${screen.name} at $size: the keys moved with the page: ${there["key:Erase"]}, ${keysAt()["key:Erase"]}"
                // And each button is named somewhere: on its key (wide enough for its picture and its word), or beneath.
                if (!prompted("Erase") && !drawnOnKeys()) found += "${screen.name} at $size: the buttons are named nowhere"
            }
        }
        assertTrue(found.isEmpty(), "${found.size} cut:\n" + found.joinToString("\n"))
    }

    /** The desk's picture of a keyboard, under the mouse. */
    @Test
    fun underAMouseEveryKeyIsWhole() {
        val found = mutableListOf<String>()
        for (screen in screens.take(2)) for (size in sizes(screen)) {
            screen(populated(metadata = false), FakePlatform(deskKeyboard = true), width = screen.width, height = screen.height, fontScale = size) { app ->
                awaitText("Recently Added")
                runOnIdle { app.go(Destination.Search) }
                await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
                runOnIdle { app.openKeyboard(dev.reflux.ui.state.KeyboardRequest(this, "Search", InputKind.SEARCH, { app.searchQuery }, { app.searchQuery = it }, {})) }
                await("the desk's keyboard") { app.keyboard?.mode == KeyboardMode.POINTER }
                settle()
                check("${screen.name} at $size, pointer", found, cut(Rect(0f, 0f, screen.width.toFloat(), screen.height.toFloat())))
                save("keyboard-pointer-${screen.name.replace(' ', '-')}-$size")
            }
        }
        assertTrue(found.isEmpty(), "${found.size} cut:\n" + found.joinToString("\n"))
    }

    @Test
    fun thePinPadIsWhole() {
        val found = mutableListOf<String>()
        for (screen in screens) for (size in largest(screen)) {
            val world = populated(metadata = false)
            val platform = FakePlatform(television = screen.television)
            val sam = world.library.createProfile("Sam")
            world.library.setPin(sam, "2580", platform.pinKey!!)
            screen(world, platform, width = screen.width, height = screen.height, fontScale = size) { app ->
                awaitText("Recently Added")
                await("the profiles") { app.profiles.size == 2 }
                runOnIdle { app.onSignal(InputSignal.GamepadButtonPress(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX)) }
                runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
                await("its field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
                press(app, GamepadButton.DPAD_DOWN)
                await("the field to be gone into") { app.textInputActive }
                press(app, GamepadButton.FACE_SOUTH)
                await("the pad") { app.keyboard?.kind == InputKind.PIN }
                settle()
                check("${screen.name} at $size, PIN", found, cut(Rect(0f, 0f, screen.width.toFloat(), screen.height.toFloat())))
                save("pin-${screen.name.replace(' ', '-')}-$size")
            }
        }
        assertTrue(found.isEmpty(), "${found.size} cut:\n" + found.joinToString("\n"))
    }

    /** The address's own keys, "http://" and ".com", the longest there are. */
    @Test
    fun theAddressKeysAreWhole() {
        val found = mutableListOf<String>()
        for (screen in screens) for (size in largest(screen)) {
            val world = populated(metadata = false)
            val platform = FakePlatform(television = screen.television, connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server)))
            screen(world, platform, width = screen.width, height = screen.height, fontScale = size) { app ->
                awaitText("Recently Added")
                runOnIdle { app.onSignal(InputSignal.GamepadButtonPress(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX)) }
                runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
                await("the form") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
                if (!app.textInputActive) press(app, GamepadButton.DPAD_DOWN)
                await("the field") { app.textInputActive }
                press(app, GamepadButton.FACE_SOUTH)
                await("the keyboard") { app.keyboard != null }
                assertEquals(InputKind.ADDRESS, app.keyboard!!.kind)
                settle()
                check("${screen.name} at $size, address", found, cut(Rect(0f, 0f, screen.width.toFloat(), screen.height.toFloat())))
                // The long words are on the letters only, and their size is the symbols' too: going there moves no key (W4).
                val letters = keysAt()["key:Erase"]
                press(app, GamepadButton.TRIGGER_LEFT)
                settle()
                if (letters != keysAt()["key:Erase"]) found += "${screen.name} at $size: the keys moved with the page: $letters, ${keysAt()["key:Erase"]}"
            }
        }
        assertTrue(found.isEmpty(), "${found.size} cut:\n" + found.joinToString("\n"))
    }
}
