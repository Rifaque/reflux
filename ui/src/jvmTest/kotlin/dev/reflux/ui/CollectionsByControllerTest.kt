package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.library.collectionEntries
import dev.reflux.library.userCollections
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.math.abs
import kotlin.test.Test

/** AC-LIB-09-1 with a controller alone: a collection made, named, filled, arranged, renamed and deleted by the D-pad and A. */
@OptIn(ExperimentalTestApi::class)
class CollectionsByControllerTest {
    private fun words(node: SemanticsNode): String =
        (node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text })
            .ifEmpty { node.children.map(::words) }.joinToString(" ")

    private fun DesktopComposeUiTest.focused(): SemanticsNode? = onAllNodes(isFocused()).fetchSemanticsNodes().lastOrNull()

    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        mainClock.advanceTimeBy(400)
        waitForIdle()
    }

    /** Goes to what [name] names as a person does: towards it, the longer way first, and round when the way is closed; then A. */
    private fun DesktopComposeUiTest.choose(app: AppState, name: String) {
        val wanted = SemanticsMatcher("focusable, $name") { it.config.getOrNull(SemanticsActions.OnClick) != null && name in words(it) }
        await("$name to be there") { onAllNodes(wanted).fetchSemanticsNodes().isNotEmpty() }
        val way = mutableListOf<String>()
        repeat(60) {
            val at = focused()
            if (at != null && name in words(at)) return press(app, GamepadButton.FACE_SOUTH)
            way += at?.let(::words) ?: "nothing"
            val to = onAllNodes(wanted).fetchSemanticsNodes().first().boundsInRoot.center
            val from = at?.boundsInRoot?.center ?: androidx.compose.ui.geometry.Offset.Zero
            val across = if (to.x > from.x) GamepadButton.DPAD_RIGHT else GamepadButton.DPAD_LEFT
            val along = if (to.y > from.y) GamepadButton.DPAD_DOWN else GamepadButton.DPAD_UP
            for (button in if (abs(to.y - from.y) >= abs(to.x - from.x) || abs(to.y - from.y) > 30f) listOf(along, across) else listOf(across, along)) {
                press(app, button)
                if (focused()?.id != at?.id) break
            }
        }
        throw AssertionError("the D-pad does not get to \"$name\": $way")
    }

    /** Writes with the Reflux keyboard, which a controller's A opens on a field: whichever key is lit, [times] times; then B, which keeps the text. */
    private fun DesktopComposeUiTest.write(app: AppState, times: Int) {
        if (app.keyboard == null) press(app, GamepadButton.FACE_SOUTH)
        await("the Reflux keyboard") { app.keyboard != null }
        repeat(times) { press(app, GamepadButton.FACE_SOUTH) }
        press(app, GamepadButton.FACE_EAST)
        await("the keyboard gone") { app.keyboard == null }
    }

    @Test
    fun aCollectionFromItsMakingToItsEnd() {
        val world = populated()
        val library = world.library
        fun mine() = library.userCollections().single()
        fun titles() = library.userCollections().singleOrNull()?.let { mine -> library.collectionEntries(mine).map { it.item.title } }
        screen(world) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            runOnIdle { app.navigator.open(Destination.Details(world.movie("Dune").item.id)) }
            choose(app, "Add to collection")
            choose(app, "New collection")
            write(app, 3)
            choose(app, "Make it and add")
            await("made, with Dune in it") { titles() == listOf("Dune") && mine().name.length == 3 }
            val name = mine().name
            runOnIdle { app.navigator.open(Destination.Details(world.movie("Heat").item.id)) }
            await("Heat's page") { app.navigator.current == Destination.Details(world.movie("Heat").item.id) }
            choose(app, "Add to collection")
            choose(app, name)
            await("added") { titles() == listOf("Dune", "Heat") }
            press(app, GamepadButton.FACE_SOUTH)
            await("taken out") { titles() == listOf("Dune") }
            press(app, GamepadButton.FACE_SOUTH)
            await("and in again") { titles() == listOf("Dune", "Heat") }
            press(app, GamepadButton.FACE_EAST)
            runOnIdle { app.navigator.open(Destination.Collection(mine().id)) }
            choose(app, "Arrange $name")
            choose(app, "Move Heat up")
            await("moved") { titles() == listOf("Heat", "Dune") }
            choose(app, "Done")
            choose(app, "Rename $name")
            write(app, 1)
            choose(app, "Rename")
            await("renamed") { mine().name.length == 4 }
            choose(app, "Delete ${mine().name}")
            choose(app, "Delete")
            await("deleted") { library.userCollections().isEmpty() }
        }
    }
}
