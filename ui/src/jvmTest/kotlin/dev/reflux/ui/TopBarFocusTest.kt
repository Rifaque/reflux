package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performSemanticsAction
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.library.addToCollection
import dev.reflux.library.createCollection
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertTrue

/** Between a page and the bar over its top, where Back is, by a controller's D-pad: into the bar, and out of it again (B-277, B-278). */
@OptIn(ExperimentalTestApi::class)
class TopBarFocusTest {
    private fun words(node: SemanticsNode): String =
        (node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text })
            .ifEmpty { node.children.map(::words) }.joinToString(" ")

    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton): String {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        mainClock.advanceTimeBy(400)
        waitForIdle()
        return onAllNodes(isFocused()).fetchSemanticsNodes().lastOrNull()?.let(::words) ?: "nothing"
    }

    private fun DesktopComposeUiTest.arrive(app: AppState, page: Destination, has: String) {
        runOnIdle { app.navigator.open(page) }
        await("$page") { onAllNodes(hasContentDescription(has, substring = true)).fetchSemanticsNodes().isNotEmpty() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
    }

    private fun intoThePageAgain(width: Int, height: Int) {
        val world = populated()
        val picks = world.library.createCollection("Picks")
        listOf("Dune", "Heat").forEach { world.library.addToCollection(picks.id, world.movie(it).item.id) }
        screen(world, width = width, height = height) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            for ((page, start) in listOf(Destination.Collection(picks.id) to "Dune", Destination.Details(world.movie("Heat").item.id) to "Play", Destination.AddSource to "A folder on this device")) {
                arrive(app, page, "Back")
                await("$start on $page") { onAllNodes(isFocused()).fetchSemanticsNodes().isNotEmpty() || app.navigator.current == page }
                for (button in listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_RIGHT)) {
                    onAllNodesWithContentDescription("Back")[0].performSemanticsAction(SemanticsActions.RequestFocus)
                    waitForIdle()
                    val at = press(app, button)
                    assertTrue(start in at, "$button from Back goes to $start on $page, not to \"$at\"")
                }
            }
        }
    }

    @Test fun fromBackIntoThePageOnADesktop() = intoThePageAgain(1440, 900)

    @Test fun fromBackIntoThePageOnATablet() = intoThePageAgain(960, 600)

    @Test fun fromBackIntoThePageOnAPhone() = intoThePageAgain(400, 860)

    /** Up from the works comes to the page's own controls, and only from there to Back. */
    @Test
    fun upFromACollectionsWorksComesToItsControls() {
        val world = populated()
        val picks = world.library.createCollection("Picks")
        listOf("Dune", "Heat").forEach { world.library.addToCollection(picks.id, world.movie(it).item.id) }
        screen(world) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            arrive(app, Destination.Collection(picks.id), "Arrange Picks")
            val way = listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_UP, GamepadButton.DPAD_LEFT, GamepadButton.DPAD_LEFT, GamepadButton.DPAD_LEFT).map { press(app, it) }
            val wanted = listOf("Dune", "Sort", "Delete Picks", "Arrange Picks", "Rename Picks")
            assertTrue(way.zip(wanted).all { (at, want) -> want in at }, "$way, not $wanted")
        }
    }
}
