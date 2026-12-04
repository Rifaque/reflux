package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.pressKey
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputSignal
import dev.reflux.library.createProfile
import dev.reflux.library.setPin
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.KeyboardKey
import dev.reflux.ui.state.KeyboardLayout
import dev.reflux.ui.state.KeyboardLayouts
import dev.reflux.ui.state.KeyboardPage
import dev.reflux.ui.state.InputKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Whole typing walks (B2-013) with a controller on a desk, a television, a tablet and a phone's screen: capitals by the
 * stick and by the key, a number, symbols by LT and by the key, spaces, erasing, the cursor, Enter; what is found in sight
 * throughout. And a PIN by each input (B2-014).
 */
@OptIn(ExperimentalTestApi::class)
class TypingWalkTest {
    private fun DesktopComposeUiTest.press(app: AppState, b: GamepadButton) {
        runOnIdle { app.onGamepadButton(b, ControllerFamily.XBOX) }
        waitForIdle()
    }

    /** The directions from [from] to [to], as few as there are. */
    private fun way(layout: KeyboardLayout, from: KeyboardKey, to: KeyboardKey): List<GamepadButton> {
        val moves = listOf(GamepadButton.DPAD_LEFT to (-1 to 0), GamepadButton.DPAD_RIGHT to (1 to 0), GamepadButton.DPAD_UP to (0 to -1), GamepadButton.DPAD_DOWN to (0 to 1))
        val seen = hashMapOf(from to emptyList<GamepadButton>())
        val queue = ArrayDeque(listOf(from))
        while (queue.isNotEmpty()) {
            val here = queue.removeFirst()
            if (here == to) return seen.getValue(here)
            for ((button, d) in moves) layout.neighbour(here, d.first, d.second)?.let { next -> if (next !in seen) { seen[next] = seen.getValue(here) + button; queue += next } }
        }
        error("$to cannot be reached from $from")
    }

    private fun DesktopComposeUiTest.choose(app: AppState, key: KeyboardKey) {
        val session = assertNotNull(app.keyboard)
        for (button in way(session.layout, assertNotNull(session.chosen), key)) press(app, button)
        assertEquals(key, session.chosen)
        press(app, GamepadButton.FACE_SOUTH)
    }

    private fun letter(c: Char) = KeyboardKey.Type(c.toString())

    private fun walk(width: Int, height: Int, television: Boolean) = screen(populated(), FakePlatform(television = television), width = width, height = height) { app ->
        awaitText("Recently Added")
        runOnIdle { app.onSignal(InputSignal.GamepadButtonPress(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX)) }
        runOnIdle { app.go(Destination.Search) }
        await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() && app.textInputActive }
        press(app, GamepadButton.FACE_SOUTH)
        await("the keyboard") { app.keyboard != null }
        val text = { app.searchQuery }
        // A capital by the left stick's press, then letters by the D-pad.
        press(app, GamepadButton.STICK_LEFT)
        choose(app, letter('h'))
        for (c in "eat") choose(app, letter(c))
        assertEquals("Heat", text())
        mainClock.advanceTimeBy(800)
        waitForIdle()
        // What was found is in sight, above the keyboard.
        val panel = onNode(hasTestTag("key:1")).fetchSemanticsNode().boundsInRoot.top
        await("the results") { onAllNodes(androidx.compose.ui.test.hasContentDescription("Heat, 1995", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        val found = onAllNodes(androidx.compose.ui.test.hasContentDescription("Heat, 1995", substring = true)).fetchSemanticsNodes().first().boundsInRoot
        assertTrue(found.top < panel - 40f, "$width×$height: what is found ($found) is in sight above the keyboard ($panel)")
        val repeated = onAllNodes(androidx.compose.ui.test.SemanticsMatcher("the field again") { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag)?.startsWith("keyboard-text:") == true }).fetchSemanticsNodes()
        assertTrue(repeated.isNotEmpty() && repeated.none { it.boundsInRoot.height > 2f }, "the field is said and not shown a second time: ${repeated.map { it.boundsInRoot }}")
        // A space by Y and by its key, a number, a symbol by LT, and back to letters.
        press(app, GamepadButton.FACE_NORTH)
        choose(app, letter('1'))
        choose(app, KeyboardKey.Space)
        press(app, GamepadButton.TRIGGER_LEFT)
        assertEquals(KeyboardPage.SYMBOLS, app.keyboard!!.page)
        choose(app, letter('&'))
        choose(app, KeyboardKey.Page)
        assertEquals(KeyboardPage.LETTERS, app.keyboard!!.page)
        assertEquals("Heat 1 &", text())
        // Erased by X and by its key; the cursor by the bumpers and by its keys; a letter put in the middle.
        press(app, GamepadButton.FACE_WEST)
        choose(app, KeyboardKey.Erase)
        assertEquals("Heat 1", text())
        press(app, GamepadButton.SHOULDER_LEFT)
        choose(app, KeyboardKey.CursorBack)
        choose(app, KeyboardKey.CursorForward)
        choose(app, KeyboardKey.Shift)
        choose(app, letter('x'))
        assertEquals("Heat X1", text())
        // Capitals kept on: Shift twice.
        choose(app, KeyboardKey.Shift)
        choose(app, KeyboardKey.Shift)
        choose(app, letter('a'))
        choose(app, letter('b'))
        assertEquals("Heat XAB1", text())
        choose(app, KeyboardKey.Clear)
        assertEquals("", text())
        // A physical keyboard types into the field meanwhile, and lights and presses none of these keys (D5).
        val chosen = app.keyboard?.chosen
        onRoot().performKeyInput { pressKey(Key.D) }
        waitForIdle()
        assertEquals(chosen, assertNotNull(app.keyboard, "the Reflux keyboard is still there").chosen)
        assertTrue(text().length <= 1, "and typed no more than the key itself: \"${text()}\"")
        runOnIdle { app.searchQuery = "dune" }
        choose(app, KeyboardKey.Done)
        await("Enter puts it away") { app.keyboard == null }
        assertEquals("dune", text())
    }

    @Test
    fun onADesk() = walk(1440, 900, television = false)

    @Test
    fun onATelevision() = walk(960, 540, television = true)

    @Test
    fun onATablet() = walk(960, 600, television = false)

    @Test
    fun onAPhonesScreen() = walk(412, 915, television = false)

    /** How far keys are by the D-pad, every key from every other (GROUP-B-PLAN, section 7), and none out of reach. */
    @Test
    fun everyKeyIsWithinAFewPresses() {
        for (kind in listOf(InputKind.SEARCH, InputKind.ADDRESS, InputKind.PIN)) for (page in KeyboardPage.entries) {
            val layout = KeyboardLayouts.controller(kind, page)
            val far = layout.keys.flatMap { a -> layout.keys.map { b -> way(layout, a.key, b.key).size } }
            println("keyboard reach: $kind $page average ${"%.2f".format(far.average())} worst ${far.max()}")
            assertTrue(far.max() <= 9, "$kind $page: ${far.max()}")
        }
    }

    @Test
    fun aPinByEachInput() {
        for (input in listOf("controller", "mouse", "touch", "keyboard")) {
            val world = populated()
            // With a desk's keyboard, which a mouse takes over to (V5); a finger's screen has none.
            val platform = FakePlatform(deskKeyboard = input == "controller")
            val sam = world.library.createProfile("Sam")
            world.library.setPin(sam, "2580", platform.pinKey!!)
            screen(world, platform, width = if (input == "touch") 412 else 1440, height = if (input == "touch") 915 else 900) { app ->
                awaitText("Recently Added")
                await("the profiles") { app.profiles.size == 2 }
                if (input == "touch") runOnIdle { app.onSignal(InputSignal.Touch) }
                runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
                awaitText("Enter this profile's PIN.")
                when (input) {
                    "controller" -> {
                        press(app, GamepadButton.DPAD_DOWN)
                        await("the field") { app.textInputActive }
                        press(app, GamepadButton.FACE_SOUTH)
                        await("the pad") { app.keyboard?.kind == InputKind.PIN }
                        assertEquals(letter('1'), app.keyboard!!.chosen, "the pad starts on 1")
                        mainClock.advanceTimeBy(800)
                        waitForIdle()
                        compact("controller")
                        // The mouse takes over: no key moves from under it (V5).
                        val before = onNode(hasTestTag("key:5")).fetchSemanticsNode().boundsInRoot
                        runOnIdle { app.onSignal(InputSignal.PointerMove(80f, 0f)) }
                        await("the mouse's hand") { app.input.modality == dev.reflux.core.input.InputModality.POINTER }
                        mainClock.advanceTimeBy(1_600)
                        Thread.sleep(700)
                        mainClock.advanceTimeBy(1_600)
                        waitForIdle()
                        assertEquals(before, onNode(hasTestTag("key:5")).fetchSemanticsNode().boundsInRoot, "the pad stays where it is")
                        runOnIdle { app.onSignal(InputSignal.GamepadButtonPress(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX)) }
                        mainClock.advanceTimeBy(800)
                        waitForIdle()
                        // A wrong one, refused and cleared; erased by X; then the right one.
                        for (c in "2589") choose(app, letter(c))
                        press(app, GamepadButton.START)
                        await("refused") { (app.profileGate as? dev.reflux.ui.state.ProfileGate.Unlock)?.attempt == 1 }
                        waitForIdle()
                        if (app.keyboard == null) press(app, GamepadButton.FACE_SOUTH)
                        await("the pad again") { app.keyboard?.kind == InputKind.PIN }
                        choose(app, letter('7'))
                        press(app, GamepadButton.FACE_WEST)
                        for (c in "2580") choose(app, letter(c))
                    }
                    "keyboard" -> {
                        await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
                        onNode(hasSetTextAction()).performMouseInput { click() }
                        // As typing on one reaches the field; no pad is opened for it.
                        onNode(hasSetTextAction()).performTextInput("2580")
                        assertEquals(null, app.keyboard)
                    }
                    else -> {
                        await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
                        if (app.keyboard == null) {
                            onNode(hasSetTextAction()).let { if (input == "mouse") it.performMouseInput { click() } else it.performTouchInput { click() } }
                            press(app, GamepadButton.FACE_SOUTH)
                        }
                        await("the pad") { app.keyboard?.kind == InputKind.PIN }
                        mainClock.advanceTimeBy(800)
                        waitForIdle()
                        compact(input)
                        for (c in "2580") onNode(hasTestTag("key:$c")).let { if (input == "mouse") it.performMouseInput { click() } else it.performTouchInput { click() } }
                    }
                }
                await("Sam open by $input") { app.activeProfile?.name == "Sam" && app.profileGate == null }
            }
        }
    }

    /**
     * B2-014: wherever the pad is docked, the gate's own field and its buttons are above it, in sight, and the pad does not
     * draw the field again. On a television's 960 × 540 the pad was taller than the room under the field, so it covered
     * the field and repeated it (RC 1 Part 2, C2).
     */
    @Test
    fun theGateKeepsItsFieldAboveThePadOnEveryScreen() {
        for ((name, size, television) in listOf(Triple("television", 960 to 540, true), Triple("desk", 1440 to 900, false), Triple("phone", 412 to 915, false))) {
            val world = populated()
            val platform = FakePlatform(television = television)
            val sam = world.library.createProfile("Sam")
            world.library.setPin(sam, "2580", platform.pinKey!!)
            screen(world, platform, width = size.first, height = size.second) { app ->
                awaitText("Recently Added")
                await("the profiles") { app.profiles.size == 2 }
                runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
                awaitText("Enter this profile's PIN.")
                press(app, GamepadButton.DPAD_DOWN)
                await("the field") { app.textInputActive }
                press(app, GamepadButton.FACE_SOUTH)
                await("the pad") { app.keyboard?.kind == InputKind.PIN }
                mainClock.advanceTimeBy(1_000)
                waitForIdle()
                val top = onNode(androidx.compose.ui.test.SemanticsMatcher("the pad") { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.PaneTitle)?.startsWith("Keyboard") == true }).fetchSemanticsNode().boundsInRoot.top
                val field = onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
                assertTrue(field.top >= 0f && field.bottom <= top, "$name: the gate's field is above the pad: $field, the pad at $top")
                for (button in listOf("Someone else", "Forgot PIN")) {
                    onAllNodesWithText(button).fetchSemanticsNodes().forEach { assertTrue(it.boundsInRoot.bottom <= top, "$name: $button is above the pad: ${it.boundsInRoot}") }
                }
                val repeated = onAllNodes(androidx.compose.ui.test.SemanticsMatcher("the field again") { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag)?.startsWith("keyboard-text:") == true }).fetchSemanticsNodes()
                assertTrue(repeated.none { it.boundsInRoot.height > 2f }, "$name: the pad does not show the field a second time: ${repeated.map { it.boundsInRoot }}")
                save("pin-gate-$name")
                // And it still takes the PIN.
                for (c in "2580") choose(app, letter(c))
                await("Sam open on the $name") { app.activeProfile?.name == "Sam" && app.profileGate == null }
            }
        }
    }

    /** No wider than its three keys need, every key inside it, and the gate's own field not repeated. */
    private fun DesktopComposeUiTest.compact(input: String) {
        val keys = (0..9).map { onNode(hasTestTag("key:$it")).fetchSemanticsNode().boundsInRoot }
        val span = Rect(keys.minOf { it.left }, keys.minOf { it.top }, keys.maxOf { it.right }, keys.maxOf { it.bottom })
        assertTrue(span.width <= 260f && span.width / span.height in 0.8f..1.6f, "$input: the pad's digits are $span")
    }
}
