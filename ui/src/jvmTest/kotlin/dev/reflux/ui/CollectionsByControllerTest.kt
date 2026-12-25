package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.library.addToCollection
import dev.reflux.library.createCollection
import dev.reflux.library.userCollections
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals

/** AC-LIB-13 with a controller alone: a server's collection opened and left, one made before removed, by the D-pad, A and B. */
@OptIn(ExperimentalTestApi::class)
class CollectionsByControllerTest {
    private fun words(node: SemanticsNode): String =
        (node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text })
            .ifEmpty { node.children.map(::words) }.joinToString(" ")

    private fun DesktopComposeUiTest.focused(): String = onAllNodes(isFocused()).fetchSemanticsNodes().lastOrNull()?.let(::words) ?: "nothing"

    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        mainClock.advanceTimeBy(400)
        waitForIdle()
    }

    /** A page arrived at may show no focus until the first direction, which starts it where the page means to (as every desktop page). */
    private fun DesktopComposeUiTest.begin(app: AppState) {
        if (focused() == "nothing") press(app, GamepadButton.DPAD_DOWN)
    }

    /** Presses [button] until what has focus says [name]. */
    private fun DesktopComposeUiTest.toward(app: AppState, button: GamepadButton, name: String) {
        val way = mutableListOf<String>()
        repeat(12) {
            if (name in focused()) return
            way += focused()
            press(app, button)
        }
        throw AssertionError("$button does not get to \"$name\": $way")
    }

    @Test
    fun thePageIsWalkedByTheDPad() {
        val world = populated().withServer("Desert films" to listOf("Dune", "Arrival"))
        val picks = world.library.createCollection("Friday picks")
        world.library.addToCollection(picks.id, world.movie("Heat").item.id)
        screen(world) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            runOnIdle { app.go(Destination.Collections) }
            await("the page") { saysAnywhere("Made in an earlier version") }
            begin(app)
            await("focus on the first collection", { focused() }) { "Desert films" in focused() }
            press(app, GamepadButton.FACE_SOUTH)
            await("its page") { app.navigator.current is Destination.Collection }
            press(app, GamepadButton.FACE_EAST)
            await("back") { app.navigator.current == Destination.Collections }
            begin(app)
            await("on the card again", { focused() }) { "Desert films" in focused() }
            // The one made before is beneath.
            toward(app, GamepadButton.DPAD_DOWN, "Friday picks")
            press(app, GamepadButton.FACE_SOUTH)
            await("its page") { app.navigator.current == Destination.Collection(picks.id) }
            begin(app)
            await("something has focus", { focused() }) { focused() != "nothing" }
            toward(app, GamepadButton.DPAD_UP, "Sort")
            toward(app, GamepadButton.DPAD_LEFT, "Remove Friday picks")
            press(app, GamepadButton.FACE_SOUTH)
            await("the question") { saysAnywhere("Remove “Friday picks”?") }
            // Refused, it leaves the controller where it asked.
            press(app, GamepadButton.FACE_EAST)
            await("its button again", { focused() }) { "Remove Friday picks" in focused() }
            assertEquals(Destination.Collection(picks.id), app.navigator.current)
            press(app, GamepadButton.FACE_SOUTH)
            await("the question again") { saysAnywhere("Remove “Friday picks”?") }
            toward(app, GamepadButton.DPAD_RIGHT, "Remove")
            press(app, GamepadButton.FACE_SOUTH)
            await("removed") { world.library.userCollections().isEmpty() }
            begin(app)
            await("focus is on something", { focused() }) { focused() != "nothing" }
        }
    }
}
