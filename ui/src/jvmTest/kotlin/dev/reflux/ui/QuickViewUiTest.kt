package dev.reflux.ui

import dev.reflux.ui.state.SettingsCategory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.click
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.Key
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Media Quick View (F-P3): X, right-click, a long touch and a remote's Menu on a card; focus on Play; Back returns. */
@OptIn(ExperimentalTestApi::class)
class QuickViewUiTest {
    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        mainClock.advanceTimeBy(400)
        waitForIdle()
    }

    private fun DesktopComposeUiTest.focusedName(): String? =
        onAllNodes(isFocused()).fetchSemanticsNodes().firstOrNull()?.let { node ->
            node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull() ?: node.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text
        }

    private val quickView = SemanticsMatcher("Quick view") { it.config.getOrNull(SemanticsProperties.PaneTitle) == "Quick view" }

    private fun DesktopComposeUiTest.open() = onAllNodes(quickView).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun xOnAFocusedCardOpensItsQuickViewOnPlay_andBGoesBackToTheCard() {
        screen(populated(), width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            val card = assertNotNull(focusedName(), "a card has focus")
            press(app, GamepadButton.FACE_WEST)
            await("Quick View") { open() }
            assertNotNull(app.quickView)
            await("focus on its main action") { focusedName()?.let { it == "Play" || it == "Resume" || it.startsWith("Play") || it.startsWith("Continue") } == true }
            save("quick-view-controller")
            assertEquals(Destination.Home, app.navigator.current, "opening it navigated nowhere")
            assertNull(app.playback, "and played nothing")
            press(app, GamepadButton.FACE_EAST)
            await("closed") { !open() }
            await("focus back on the card") { focusedName() == card }
            assertEquals(Destination.Home, app.navigator.current)
        }
    }

    @Test
    fun playFromQuickViewPlaysTheWork_andDetailsOpensItsPage() {
        val platform = FakePlatform()
        screen(populated(), platform, width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            val heat = app.library.movies().first { it.item.title == "Heat" }.item.id
            runOnIdle { app.openQuickView(heat) }
            await("Quick View") { open() }
            awaitText("Details")
            onNodeWithText("Details").performClick()
            await("the page") { app.navigator.current == Destination.Details(heat) && app.quickView == null }
            runOnIdle { app.navigator.back() }
            runOnIdle { app.openQuickView(heat) }
            await("Quick View again") { open() }
            onNodeWithText("Play").performClick()
            await("playing Heat") { app.playback != null && platform.players.isNotEmpty() }
            assertNull(app.quickView)
        }
    }

    @Test
    fun aRightClickOpensIt_andAClickOutsideClosesIt() {
        screen(populated(), width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            val card = onAllNodes(SemanticsMatcher("a card") { it.boundsInRoot.height > 150f && it.config.getOrNull(SemanticsProperties.ContentDescription) != null })
                .fetchSemanticsNodes().first { it.boundsInRoot.left > 200f }.boundsInRoot
            onRoot().performMouseInput { moveTo(card.center); press(androidx.compose.ui.test.MouseButton.Secondary); release(androidx.compose.ui.test.MouseButton.Secondary) }
            await("Quick View") { open() }
            assertEquals(Destination.Home, app.navigator.current, "a right-click opens no page")
            onRoot().performMouseInput { click(Offset(20f, 880f)) }
            await("closed") { !open() }
        }
    }

    @Test
    fun aLongTouchOpensIt() {
        screen(populated(), width = 412, height = 915) { app ->
            awaitText("Recently Added")
            val card = onAllNodes(SemanticsMatcher("a card") { it.boundsInRoot.height > 120f && it.config.getOrNull(SemanticsProperties.ContentDescription) != null })
                .fetchSemanticsNodes().first().boundsInRoot
            onRoot().performTouchInput { longClick(card.center) }
            await("Quick View") { open() }
            assertEquals(Destination.Home, app.navigator.current)
            // The system's Back (a phone's gesture) is the app's while Quick View is open, and closes it.
            assertEquals(dev.reflux.ui.state.BackRoute.APP, app.backRoute)
            save("quick-view-phone")
        }
    }

    @Test
    fun aRemotesMenuOnACardOpensIt_butAControllersStartStillOpensSources() {
        television(populated()) { app ->
            awaitText("Recently Added")
            runOnIdle { app.onKey(Key.ARROW_DOWN) }
            runOnIdle { app.onKey(Key.ARROW_DOWN) }
            mainClock.advanceTimeBy(400)
            waitForIdle()
            runOnIdle { app.onKey(Key.MENU) }
            await("Quick View") { open() }
            save("quick-view-tv")
            runOnIdle { app.onKey(Key.BACK) }
            await("closed") { !open() }
            assertEquals(Destination.Home, app.navigator.current)
            // Start is never the context key: it opens Sources, as it did.
            press(app, GamepadButton.START)
            await("Sources") { app.navigator.current == Destination.Sources }
            assertFalse(open())
        }
    }

    /**
     * A controller's Start closes Quick View, as Menu did before Start was given the sidebar (F-P1; INPUT_MODEL.md, "Profile
     * gate, panels"), on a desk with a sidebar and on a television alike; it neither shrinks the sidebar behind it nor opens
     * Sources. Found by the Windows acceptance audit of `cachyos-final-audit` (2026-11-24): Start had become a no-op there.
     */
    @Test
    fun aControllersStartClosesQuickView_withoutTouchingTheSidebarOrSources() {
        screen(populated(), width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.FACE_WEST)
            await("Quick View") { open() }
            press(app, GamepadButton.START)
            await("closed by Start") { !open() }
            assertFalse(app.navigationCollapsed, "the sidebar behind it was not shrunk")
            assertEquals(Destination.Home, app.navigator.current)
        }
        television(populated()) { app ->
            awaitText("Recently Added")
            runOnIdle { app.onKey(Key.ARROW_DOWN) }
            runOnIdle { app.onKey(Key.ARROW_DOWN) }
            mainClock.advanceTimeBy(400)
            waitForIdle()
            runOnIdle { app.onKey(Key.MENU) }
            await("Quick View") { open() }
            press(app, GamepadButton.START)
            await("closed by Start") { !open() }
            assertEquals(Destination.Home, app.navigator.current, "Start closed it rather than opening Sources")
        }
    }

    /** B-212: a remote's Menu on the navigation, or with no card focused, stays where the viewer is; it no longer opens Sources. */
    @Test
    fun aRemotesMenuWithNoCardFocusedStaysOnThePage() {
        television(populated()) { app ->
            awaitText("Recently Added")
            runOnIdle { app.focusNavigation?.invoke() }
            waitForIdle()
            runOnIdle { app.onKey(Key.MENU) }
            mainClock.advanceTimeBy(700)
            waitForIdle()
            assertEquals(Destination.Home, app.navigator.current, "Menu on the navigation did not leave Home")
            assertFalse(open(), "nor opened a Quick View")
        }
    }

    @Test
    fun xWithNoFilmOrShowFocusedDoesNothing() {
        screen(populated(), width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            openSettings(app, SettingsCategory.APPEARANCE)
            awaitText("Media Atmosphere")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.FACE_WEST)
            assertNull(app.quickView)
            assertFalse(open())
            assertEquals(Destination.SettingsPage(SettingsCategory.APPEARANCE), app.navigator.current)
        }
    }
}
