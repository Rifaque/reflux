package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.performMouseInput
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.Key
import dev.reflux.library.createProfile
import dev.reflux.library.setPin
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** B-109: while Quick View is open it is what is moved in and pressed, however it was opened; and Back always leaves it. */
@OptIn(ExperimentalTestApi::class)
class QuickViewFocusTest {
    private val pane = SemanticsMatcher("Quick view") { it.config.getOrNull(SemanticsProperties.PaneTitle) == "Quick view" }
    private val aCard = SemanticsMatcher("a card") { it.boundsInRoot.height > 150f && it.config.getOrNull(SemanticsProperties.ContentDescription) != null }

    private fun DesktopComposeUiTest.open() = onAllNodes(pane).fetchSemanticsNodes().isNotEmpty()

    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        mainClock.advanceTimeBy(120)
        waitForIdle()
    }

    /** Every direction, further than anything in Quick View is; then at rest, for a move that comes late. */
    private fun DesktopComposeUiTest.pastEveryEdge(app: AppState, what: String) {
        for (direction in directions) {
            repeat(5) { press(app, direction); assertMovedIn("$direction $what") }
            mainClock.advanceTimeBy(600)
            waitForIdle()
            assertMovedIn("$direction $what, at rest")
        }
    }

    private fun SemanticsNode.isIn(title: String): Boolean = generateSequence(this) { it.parent }.any { it.config.getOrNull(SemanticsProperties.PaneTitle) == title }

    private fun SemanticsNode.named() = config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull() ?: config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text

    /** What has focus, wherever it is: what is behind says nothing to a reader, and may have it all the same. */
    private fun DesktopComposeUiTest.focusedNode(): SemanticsNode? = onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()

    private fun DesktopComposeUiTest.assertMovedIn(what: String) {
        val focused = assertNotNull(focusedNode(), "$what: something in Quick View has focus")
        assertTrue(focused.isIn("Quick view"), "$what: focus is in Quick View, not on ${focused.named()} at ${focused.boundsInRoot}")
    }

    private fun DesktopComposeUiTest.cardOnScreen(): Rect = onAllNodes(aCard).fetchSemanticsNodes().first { it.boundsInRoot.left in 250f..900f && it.boundsInRoot.top in 300f..780f && it.boundsInRoot.width < 300f }.boundsInRoot

    private fun DesktopComposeUiTest.rightClickACard() {
        val card = cardOnScreen()
        onRoot().performMouseInput { moveTo(Offset(card.center.x, card.top + 60f)); press(MouseButton.Secondary); release(MouseButton.Secondary) }
        await("Quick View") { open() }
        await("what it shows") { onAllNodes(SemanticsMatcher("its Details") { it.named() == "Details" && it.isIn("Quick view") }).fetchSemanticsNodes().isNotEmpty() }
        mainClock.advanceTimeBy(600)
        waitForIdle()
    }

    private val directions = listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_LEFT, GamepadButton.DPAD_UP, GamepadButton.DPAD_RIGHT)

    @Test
    fun aMouseOpensItAndAControllersFirstMoveIsIntoIt() {
        screen(populated(), width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            for (first in directions) {
                rightClickACard()
                assertNull(focusedNode(), "a mouse shows no focus, and nothing behind has it")
                press(app, first)
                assertMovedIn("the first move, $first")
                // And every move after it, past each edge.
                pastEveryEdge(app, "after $first")
                assertEquals(Destination.Home, app.navigator.current)
                press(app, GamepadButton.FACE_EAST)
                await("closed") { !open() }
                assertEquals(Destination.Home, app.navigator.current, "Back closed it, and nothing else")
                runOnIdle { app.clearFocus?.invoke() }
                onRoot().performMouseInput { moveTo(Offset(700f, 20f)) }
                waitForIdle()
            }
        }
    }

    @Test
    fun aKeyboardsFirstArrowIsIntoItToo() {
        screen(populated(), width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            for (key in listOf(Key.ARROW_LEFT, Key.ARROW_DOWN)) {
                rightClickACard()
                runOnIdle { app.onKey(key) }
                mainClock.advanceTimeBy(400)
                waitForIdle()
                assertMovedIn("$key")
                runOnIdle { app.onKey(Key.ESCAPE) }
                await("closed") { !open() }
                runOnIdle { app.clearFocus?.invoke() }
                onRoot().performMouseInput { moveTo(Offset(700f, 20f)) }
                waitForIdle()
            }
        }
    }

    /** What had focus behind is not what is pressed, by a controller's A or the keyboard's own Enter, and has focus again after. */
    @Test
    fun whatHasFocusBehindIsNotPressedAndGetsItBack() {
        screen(populated(), width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            val behind = assertNotNull(assertNotNull(focusedNode(), "a card has focus").named())
            rightClickACard()
            onRoot().performKeyInput { pressKey(androidx.compose.ui.input.key.Key.Enter) }
            waitForIdle()
            assertEquals(Destination.Home, app.navigator.current, "Enter did not open the page of what is behind")
            assertTrue(open())
            press(app, GamepadButton.FACE_SOUTH)
            assertEquals(Destination.Home, app.navigator.current, "nor did A, whose first press goes into Quick View")
            assertNull(app.playback)
            assertMovedIn("A")
            press(app, GamepadButton.FACE_EAST)
            await("closed") { !open() }
            await("focus back on $behind") { focusedNode()?.named() == behind }
        }
    }

    @Test
    fun aControllerThatOpensItIsKeptInItAndComesBackToTheCardEachTime() {
        screen(populated(), width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            val card = assertNotNull(focusedNode()?.named())
            repeat(5) { round ->
                press(app, GamepadButton.FACE_WEST)
                await("focus in Quick View, round $round") { focusedNode()?.isIn("Quick view") == true }
                pastEveryEdge(app, "round $round")
                press(app, GamepadButton.FACE_EAST)
                await("focus back on $card, round $round") { !open() && focusedNode()?.named() == card }
            }
        }
    }

    /** Opened and closed faster than it can be drawn: focus is where it was, not lost and not behind. */
    @Test
    fun openedAndClosedAtOnceItLeavesFocusWhereItWas() {
        screen(populated(), width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            val card = assertNotNull(focusedNode()?.named())
            repeat(5) {
                runOnIdle { app.onGamepadButton(GamepadButton.FACE_WEST, ControllerFamily.XBOX) }
                runOnIdle { app.onGamepadButton(GamepadButton.FACE_EAST, ControllerFamily.XBOX) }
            }
            await("focus on $card") { !open() && focusedNode()?.named() == card }
        }
    }

    /** The moment it reads, nothing is drawn yet: an arrow moves nothing behind, and a press opens nothing there (V3). */
    @Test
    fun whileItReadsNothingBehindIsMovedOrPressed() {
        val reads = object : kotlinx.coroutines.CoroutineDispatcher() {
            val held = java.util.concurrent.CountDownLatch(1)
            @Volatile var holding = false
            override fun dispatch(context: kotlin.coroutines.CoroutineContext, block: Runnable) =
                kotlinx.coroutines.Dispatchers.IO.dispatch(context) { if (holding) held.await(); block.run() }
        }
        screen(populated(), width = 1440, height = 900, background = reads) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            val card = assertNotNull(focusedNode()?.named())
            reads.holding = true
            press(app, GamepadButton.FACE_WEST)
            for (button in directions + GamepadButton.FACE_SOUTH) {
                press(app, button)
                assertEquals(card, focusedNode()?.named(), "$button moved nothing behind")
                assertEquals(Destination.Home, app.navigator.current, "$button opened nothing")
            }
            for (key in listOf(Key.ARROW_LEFT, Key.ARROW_DOWN, Key.ARROW_RIGHT, Key.ARROW_UP, Key.TAB)) {
                runOnIdle { assertTrue(app.onKey(key), "$key is not left to the toolkit, which would move what is behind") }
                waitForIdle()
                assertEquals(card, focusedNode()?.named(), "$key moved nothing behind")
            }
            runOnIdle { assertTrue(app.onKey(Key.ENTER), "a remote's OK is not left to the toolkit, which would press what is behind") }
            assertEquals(Destination.Home, app.navigator.current)
            assertNull(app.playback)
            reads.holding = false
            reads.held.countDown()
            await("focus in it once it is there") { focusedNode()?.isIn("Quick view") == true }
            press(app, GamepadButton.FACE_EAST)
            await("focus back on $card") { !open() && focusedNode()?.named() == card }
        }
    }

    /** From the launcher, in the profile that has a PIN: what was open over the page is closed, and the PIN can be gone into (V1). */
    @Test
    fun aPinAskedForOverItIsGoneInto() {
        val world = populated()
        val platform = FakePlatform()
        val sam = world.library.createProfile("Sam")
        world.library.setPin(sam, "2580", platform.pinKey!!)
        screen(world, platform, width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            await("the profiles") { app.profiles.size == 2 }
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.FACE_WEST)
            await("focus in Quick View") { focusedNode()?.isIn("Quick view") == true }
            runOnIdle { app.continueFromOutside(app.library.movies().first().item.id, sam) }
            awaitText("Enter this profile's PIN.")
            assertNull(app.quickView, "it is closed")
            press(app, GamepadButton.DPAD_DOWN)
            await("the PIN's field, or a key of its question") { focusedNode()?.isIn("Enter PIN") == true }
            for (direction in directions) { press(app, direction); assertTrue(focusedNode()?.isIn("Enter PIN") != false, "$direction") }
        }
    }

    /** Its Download opens the sheet in its place: focus is the sheet's, kept there, and nothing holds the one that goes (V7). */
    @Test
    fun theSheetOpenedFromItHasFocusToItself() {
        val offline = OfflineWorld()
        screen(offline.world, offline.platform, width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            val card = assertNotNull(focusedNode()?.named())
            press(app, GamepadButton.FACE_WEST)
            await("focus in Quick View") { focusedNode()?.isIn("Quick view") == true }
            runOnIdle { app.closeQuickView(); app.offlineOpen = true }
            await("the sheet") { onAllNodes(SemanticsMatcher("the sheet") { it.config.getOrNull(SemanticsProperties.PaneTitle) == "Keep what you're watching" }).fetchSemanticsNodes().isNotEmpty() && !open() }
            for (direction in directions) {
                press(app, direction)
                assertTrue(assertNotNull(focusedNode(), "$direction: something has focus").isIn("Keep what you're watching"), "$direction: focus is in the sheet, not on ${focusedNode()?.named()}")
            }
            press(app, GamepadButton.FACE_EAST)
            await("the sheet closed, and focus on $card") { !app.offlineOpen && focusedNode()?.named() == card }
        }
    }

    /** The sheet opened from it and closed, and it opened again, before it had gone from the screen: it has focus to itself as ever (W8). */
    @Test
    fun openedAgainBeforeItHadGoneItIsThePanelAgain() {
        val offline = OfflineWorld()
        screen(offline.world, offline.platform, width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.FACE_WEST)
            await("focus in Quick View") { focusedNode()?.isIn("Quick view") == true }
            val work = assertNotNull(app.quickView)
            mainClock.autoAdvance = false
            runOnUiThread { app.closeQuickView(); app.offlineOpen = true }
            mainClock.advanceTimeBy(48)
            runOnUiThread { app.offlineOpen = false; app.openQuickView(work) }
            mainClock.advanceTimeBy(48)
            mainClock.autoAdvance = true
            await("Quick View again") { open() }
            mainClock.advanceTimeBy(600)
            waitForIdle()
            press(app, GamepadButton.DPAD_DOWN)
            assertMovedIn("the first move")
            pastEveryEdge(app, "opened again")
        }
    }

    /** With something playing beside the page, and on a work that has left the library, as anywhere. */
    @Test
    fun besideAPlaybackAndOnAWorkThatHasGoneItIsTheSame() {
        val platform = FakePlatform(docksVideo = true)
        screen(populated(), platform, width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            runOnIdle { app.play(app.library.movies().first { it.item.title == "Heat" }.item.id) }
            await("the player") { app.playback != null }
            runOnIdle { assertTrue(app.playback!!.collapse()) }
            await("the page") { app.docked != null }
            rightClickACard()
            press(app, GamepadButton.DPAD_RIGHT)
            assertMovedIn("beside a playback")
            pastEveryEdge(app, "beside a playback")
            press(app, GamepadButton.FACE_EAST)
            await("closed") { !open() }
            runOnIdle { app.openQuickView(dev.reflux.core.model.MediaId("gone")) }
            await("what it says") { onAllNodes(SemanticsMatcher("Close") { it.named() == "Close" && it.isIn("Quick view") }).fetchSemanticsNodes().isNotEmpty() }
            press(app, GamepadButton.DPAD_LEFT)
            assertMovedIn("on a work that has gone")
            press(app, GamepadButton.FACE_SOUTH)
            await("Close closed it") { !open() }
        }
    }

    /** A remote's Menu, from a television's card: kept in, with the rail not gone to by Left. */
    @Test
    fun aRemoteIsKeptInItToo() {
        television(populated()) { app ->
            awaitText("Recently Added")
            repeat(2) { runOnIdle { app.onKey(Key.ARROW_DOWN) } }
            mainClock.advanceTimeBy(400)
            waitForIdle()
            runOnIdle { app.onKey(Key.MENU) }
            await("focus in Quick View") { focusedNode()?.isIn("Quick view") == true }
            for (key in listOf(Key.ARROW_LEFT, Key.ARROW_UP, Key.ARROW_RIGHT, Key.ARROW_DOWN)) repeat(5) {
                runOnIdle { app.onKey(key) }
                mainClock.advanceTimeBy(120)
                waitForIdle()
                assertMovedIn("$key")
            }
            runOnIdle { app.onKey(Key.BACK) }
            await("closed, and focus in the page") { !open() && focusedNode() != null }
            assertEquals(Destination.Home, app.navigator.current)
        }
    }
}
