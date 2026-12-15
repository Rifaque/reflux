package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * B-209: a film chosen with a remote opens its page, and focus goes into it. On Android the chosen card goes with the page it
 * was on, and the platform gives focus to the first control it finds, the navigation, before the details page has anything
 * to take it; a television's navigation widens while it has focus. Focus the platform placed is no choice of the viewer's
 * (B-155): the details page's first button takes it as it arrives, and the navigation is never opened by it.
 */
@OptIn(ExperimentalTestApi::class)
class DetailsArrivalFocusTest {
    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
        mainClock.advanceTimeBy(700)
        waitForIdle()
    }

    private fun choosingAFilmOpensItsPageWithFocusInIt(television: Boolean) {
        screen(populated(), FakePlatform(television = television), width = 960, height = 540) { app ->
            runOnIdle { app.go(Destination.Movies) }
            await("Movies") { app.navigator.current == Destination.Movies }
            awaitText("Arrival")
            press(app, GamepadButton.DPAD_DOWN)
            assertTrue(app.focusInPageForTest?.invoke() == true, "a film has focus on Movies")
            // A, and in the same moment what Android does as the card goes: focus to the navigation, placed by the platform.
            runOnIdle {
                app.onGamepadButton(GamepadButton.FACE_SOUTH, ControllerFamily.XBOX)
                app.focusNavigation?.invoke()
                app.onFocusPlacedByPlatform()
            }
            await("the details page") { app.navigator.current is Destination.Details }
            waitForIdle()
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            assertTrue(app.navigator.current is Destination.Details, "the details page stays open")
            assertTrue(app.focusInPageForTest?.invoke() == true, "focus is in the details page, not left in the navigation")
        }
    }

    /** B-211: down a details page and back up returns it to its true top, the header whole, as it was on arrival. */
    @Test
    fun upThroughADetailsPageComesBackToItsTop() {
        for (television in listOf(true, false)) screen(populated(), FakePlatform(television = television), width = 960, height = 540) { app ->
            runOnIdle { app.go(Destination.Movies) }
            await("Movies") { app.navigator.current == Destination.Movies }
            awaitText("Arrival")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.FACE_SOUTH)
            await("the details page") { app.navigator.current is Destination.Details }
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            val atArrival = headerTop()
            repeat(8) { press(app, GamepadButton.DPAD_DOWN) }
            assertTrue(headerTop() < atArrival - 50f, "the page scrolled down (television $television)")
            repeat(12) { press(app, GamepadButton.DPAD_UP) }
            assertEquals(atArrival, headerTop(), 1f, "back at the top (television $television)")
        }
    }

    /** Where the page's first element, its header, begins on screen. */
    private fun DesktopComposeUiTest.headerTop(): Float =
        onAllNodes(androidx.compose.ui.test.SemanticsMatcher("anything") { true }, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.config.contains(androidx.compose.ui.semantics.SemanticsProperties.Heading) }.minOf { it.boundsInRoot.top }

    @Test
    fun onATelevision() = choosingAFilmOpensItsPageWithFocusInIt(television = true)

    @Test
    fun andWithAControllerOnADesk() = choosingAFilmOpensItsPageWithFocusInIt(television = false)
}
