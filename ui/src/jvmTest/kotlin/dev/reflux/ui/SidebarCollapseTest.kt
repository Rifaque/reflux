package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.design.NavigationStyle
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.unit.toSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * F-P1 as the owner specified it in the CachyOS audit brief (2026-11-24; CACHY-004): a controller's Start (≡) shrinks the
 * sidebar to its icons and back without moving focus; Y still goes to the sidebar and back; where there is no sidebar to
 * shrink (a tablet's rail, a phone) Start opens Sources as before; a pointer has a button for it; the choice is kept.
 */
@OptIn(ExperimentalTestApi::class)
class SidebarCollapseTest {
    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton): Boolean {
        val handled = runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
        return handled
    }

    private fun DesktopComposeUiTest.focused(): Rect? = runCatching { onNode(isFocused()).fetchSemanticsNode().boundsInRoot }.getOrNull()

    private fun DesktopComposeUiTest.focusedName(): String? = runCatching {
        val node = onNode(isFocused()).fetchSemanticsNode()
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()
            ?: node.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text
            ?: node.children.firstNotNullOfOrNull { it.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text }
    }.getOrNull()

    /** Whether the sidebar shows the word, not only a name for assistive technology. */
    private fun DesktopComposeUiTest.showsWord(word: String) = onAllNodes(hasText(word)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun startShrinksTheSidebarToItsIconsAndBackWithoutMovingFocus() {
        val world = populated()
        screen(world) { app ->
            awaitText("Recently Added")
            repeat(3) { press(app, GamepadButton.DPAD_DOWN) }
            press(app, GamepadButton.DPAD_RIGHT)
            val card = focusedName()
            val before = focused()!!.left
            assertTrue(before > NavigationStyle.SIDEBAR.widthDp, "a card in the page to begin with")
            assertTrue(showsWord("Movies"))
            save("sidebar-full-controller")

            assertTrue(press(app, GamepadButton.START))
            await("shrunk") { app.navigationCollapsed }
            await("the names gone") { !showsWord("Movies") }
            // Still every destination, named for a screen reader, and the page moved over into the room it gave.
            assertTrue(onAllNodes(hasContentDescription("Movies")).fetchSemanticsNodes().isNotEmpty())
            assertEquals(card, focusedName(), "focus did not move")
            assertEquals(Destination.Home, app.navigator.current, "Start opened nothing")
            // The room the sidebar gave up: 216 dp less 76.
            val gave = NavigationStyle.SIDEBAR.widthDp - NavigationStyle.COLLAPSED_SIDEBAR_DP
            await("the page moved into the room", state = { focused() }) { kotlin.math.abs((focused()?.left ?: 0f) - (before - gave)) < 4f }
            save("sidebar-collapsed-controller")

            // Y still goes to the sidebar, which is still navigable shrunk, and back to the card.
            press(app, GamepadButton.FACE_NORTH)
            await("in the sidebar") { focusedName() == "Home" }
            press(app, GamepadButton.DPAD_DOWN)
            assertEquals("Movies", focusedName())
            press(app, GamepadButton.FACE_NORTH)
            await("back") { focusedName() == card }

            assertTrue(press(app, GamepadButton.START))
            await("full again") { !app.navigationCollapsed && showsWord("Movies") }
            assertEquals(card, focusedName(), "focus did not move")
        }
    }

    /**
     * UX-01: sampled at every frame, both ways and turned round half-way. Icons stay on one line, the page keeps beside the
     * sidebar's edge without a jump.
     */
    @Test
    fun iconsStayOnOneLineWhileTheEdgePassesOverTheNames() {
        for (page in listOf("Home", "Movies")) {
            val world = populated()
            screen(world) { app ->
                awaitText("Recently Added")
                if (page == "Movies") { runOnIdle { app.go(Destination.Movies) }; await("the page") { app.navigator.current == Destination.Movies }; waitForIdle() }
                fun column(): List<Int> = captureToImage().toPixelMap().let { map ->
                    // The middle of what is drawn bright in the row of Movies, Shows and Search, left of where names begin.
                    listOf("Movies", "Shows", "Search").map { name ->
                        val row = onAllNodes(hasContentDescription(name) or hasText(name)).fetchSemanticsNodes().first { it.boundsInRoot.left < 60f }.boundsInRoot
                        val lit = (20 until 60).filter { x -> (row.top.toInt() + 8 until row.bottom.toInt() - 8).any { y -> map[x, y].red > 0.45f } }.filter { it < 52 }
                        if (lit.isEmpty()) -1 else (lit.first() + lit.last()) / 2
                    }
                }
                // Movies by its heading: a card on its way to another row passes the page's margin (B-361).
                fun first(): Float =
                    if (page == "Movies") onAllNodes(hasText("Movies")).fetchSemanticsNodes().first { it.config.contains(SemanticsProperties.Heading) }.boundsInRoot.left
                    else onAllNodes(hasClickAction()).fetchSemanticsNodes().map { it.boundsInRoot }.filter { it.left > 70f && it.top > 70f }.minOf { it.left }
                val rest = column()
                // An icon grows about its middle as its name goes; read off whole pixels, that middle rounds by one at most.
                fun onTheLine(message: String? = null) = column().let { now -> assertTrue(now.zip(rest).all { (a, b) -> kotlin.math.abs(a - b) <= 1 }, "$message: $now, at rest $rest") }
                // On the shrunk column's centre line (AC-UX-30-6): the column begins at the window's edge (D-67), so its middle, 38.
                val line = (dev.reflux.design.NavigationStyle.COLLAPSED_SIDEBAR_DP / 2).toInt()
                assertTrue(rest.all { it in line - 2..line + 2 }, "on the line at $line: $rest")
                val wide = first()
                mainClock.autoAdvance = false
                runOnUiThread { app.toggleNavigationCollapsed() }
                val shrinking = List(20) { mainClock.advanceTimeByFrame(); onTheLine("frame $it"); first() }
                assertEquals(wide - 140f, shrinking.last(), 1.5f)
                val steps = (listOf(wide) + shrinking).zipWithNext { a, b -> a - b }
                assertTrue(steps.all { it >= -0.5f } && steps.max() < 60f, "$page moves with the edge: $steps")
                runOnUiThread { app.toggleNavigationCollapsed() }
                repeat(6) { mainClock.advanceTimeByFrame(); onTheLine() }
                if (page == "Home") save("sidebar-half")
                val half = first()
                assertTrue(half > shrinking.last() + 5f && half < wide - 5f, "on its way: $half")
                // Turned round half-way, it goes back from where it is.
                runOnUiThread { app.toggleNavigationCollapsed() }
                mainClock.advanceTimeByFrame()
                assertTrue(kotlin.math.abs(first() - half) < 60f, "no jump as it turns round: $half then ${first()}")
                mainClock.autoAdvance = true
                waitForIdle()
                onTheLine()
                assertFalse(showsWord("Movies") && page == "Home")
            }
        }
    }

    @Test
    fun withReducedMotionTheSidebarIsSimplyThere() {
        val platform = FakePlatform().apply { accessibility = dev.reflux.ui.state.AccessibilityPreferences(reduceMotion = true) }
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            fun first(): Float = onAllNodes(hasClickAction()).fetchSemanticsNodes().map { it.boundsInRoot }.filter { it.left > 70f && it.top > 70f }.minOf { it.left }
            val wide = first()
            mainClock.autoAdvance = false
            runOnUiThread { app.toggleNavigationCollapsed() }
            repeat(3) { mainClock.advanceTimeByFrame() }
            assertEquals(wide - 140f, first(), 1.5f)
            mainClock.autoAdvance = true
        }
    }

    @Test
    fun theChoiceIsKeptAcrossARestart() {
        val world = populated()
        screen(world) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.START)
            await("shrunk") { app.navigationCollapsed }
        }
        assertEquals("collapsed", world.library.setting("navigation_collapsed"))
        screen(world) { app ->
            await("shrunk again") { app.navigationCollapsed }
            awaitText("Recently Added")
            assertFalse(showsWord("Movies"))
        }
    }

    @Test
    fun whereThereIsNoSidebarStartStillOpensSources() {
        // A tablet-sized window has the rail with names beneath: already compact, so there is nothing to shrink.
        screen(populated(), width = 1000, height = 700) { app ->
            awaitText("Recently Added")
            assertTrue(press(app, GamepadButton.START))
            await("Sources") { app.navigator.current == Destination.Sources }
            assertFalse(app.navigationCollapsed)
        }
    }

    /** Nor has a phone one, upright or on its side: Start opens Sources there, and shrinks nothing. */
    @Test
    fun onAPhoneStartOpensSources() {
        for ((width, height) in listOf(412 to 915, 915 to 412)) screen(populated(), width = width, height = height) { app ->
            awaitText("Recently Added")
            assertTrue(press(app, GamepadButton.START), "$width x $height")
            await("Sources") { app.navigator.current == Destination.Sources }
            assertFalse(app.navigationCollapsed)
            assertTrue(press(app, GamepadButton.START))
            await("and Home again, as a second press does") { app.navigator.current == Destination.Home }
        }
    }

    @Test
    fun theSidebarsNameShrinksAndExpandsItForAPointerAndAFinger() {
        // The owner's correction (2026-11-24): no button of its own; Reflux's name at the head of the sidebar is the toggle,
        // and while shrunk the mark alone is there to bring it back. Nothing else is a toggle.
        screen(populated()) { app ->
            awaitText("Recently Added")
            assertTrue(onAllNodes(hasContentDescription("Shrink sidebar")).fetchSemanticsNodes().isEmpty(), "no separate button")
            onNode(hasContentDescription(BRAND_SHRINK_NAME)).performClick()
            await("shrunk") { app.navigationCollapsed }
            assertEquals(Destination.Home, app.navigator.current, "the name did not go Home")
            assertTrue(onAllNodes(hasContentDescription("Expand sidebar")).fetchSemanticsNodes().isEmpty(), "no separate button")
            save("sidebar-collapsed-pointer")
            onNode(hasContentDescription(BRAND_EXPAND_NAME)).performTouchInput { click() }
            await("full") { !app.navigationCollapsed }
        }
    }

    /** P2: shrunk, each icon names itself to a resting pointer, beside it, clear of the icons above and below and inside the window. */
    @Test
    fun aShrunkSidebarsIconSaysWhatItIsBesideIt() {
        screen(populated()) { app ->
            awaitText("Recently Added")
            onNode(hasContentDescription(BRAND_SHRINK_NAME)).performClick()
            await("shrunk") { app.navigationCollapsed }
            fun labels() = onAllNodes(SemanticsMatcher("a hover label") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("hover:") == true })
                .fetchSemanticsNodes()
            assertTrue(labels().isEmpty())
            val movies = onNode(hasContentDescription("Movies") and hasClickAction())
            movies.performMouseInput { moveTo(center) }
            await("the label", { labels().map { it.config[SemanticsProperties.TestTag] } }) { labels().map { it.config[SemanticsProperties.TestTag] } == listOf("hover:Movies") }
            val icon = movies.fetchSemanticsNode().boundsInRoot
            val label = labels().single().let { Rect(it.positionInWindow, it.size.toSize()) }
            assertTrue(label.left >= icon.right, "beside the icon, not over it: $label by $icon")
            assertTrue(label.center.y in icon.top..icon.bottom, "level with it: $label by $icon")
            save("sidebar-collapsed-hover")
            // Full again, the words are there and no label is wanted.
            onNode(hasContentDescription(BRAND_EXPAND_NAME)).performClick()
            await("full") { !app.navigationCollapsed }
            onNode(hasText("Shows") and hasClickAction()).performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            assertTrue(labels().isEmpty(), "a sidebar with its words needs no label")
        }
    }

    @Test
    fun yMovesFocusAndNeverShrinksTheSidebar() {
        screen(populated()) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            val card = focusedName()
            repeat(2) {
                press(app, GamepadButton.FACE_NORTH)
                await("in the sidebar") { focusedName() == "Home" }
                assertFalse(app.navigationCollapsed, "Y does not shrink it")
                press(app, GamepadButton.FACE_NORTH)
                await("back") { focusedName() == card }
                assertFalse(app.navigationCollapsed)
            }
        }
    }
}
