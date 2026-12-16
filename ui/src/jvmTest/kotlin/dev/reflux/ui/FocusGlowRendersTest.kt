package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test

/**
 * The focus treatment of a card, a button and a tab, rendered where a controller has focus (B-219, B-220), saved
 * (`-Preflux.screenshots`) to be looked at: a render is the toolkit's drawing on a computer, not a device.
 */
@OptIn(ExperimentalTestApi::class)
class FocusGlowRendersTest {
    private fun androidx.compose.ui.test.DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
        mainClock.advanceTimeBy(900)
        waitForIdle()
    }

    private fun walk(name: String, page: (AppState) -> Unit, steps: List<GamepadButton>) {
        for (size in listOf(ReviewSize.TELEVISION, ReviewSize.DESKTOP)) {
            screen(populated(), FakePlatform(television = size.television), width = size.width, height = size.height, density = size.density) { app ->
                awaitText("Recently Added")
                runOnIdle { page(app) }
                waitForIdle()
                mainClock.advanceTimeBy(1_500)
                for (button in steps) press(app, button)
                save("glow-$name-${size.name.lowercase()}")
            }
        }
    }

    @Test
    fun aFocusedCardOnHome() = walk("home-card", { it.go(Destination.Home) }, listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_DOWN))

    @Test
    fun aFocusedTabAndACardOnMovies() = walk("movies-top", { it.go(Destination.Movies) }, List(3) { GamepadButton.DPAD_DOWN } + List(8) { GamepadButton.DPAD_UP })

    @Test
    fun aFocusedButtonOnDetails() = walk(
        "details-button",
        { app -> app.navigator.open(Destination.Details(app.library.movies().first { it.item.title == "Heat" }.item.id)) },
        listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_RIGHT),
    )
}
