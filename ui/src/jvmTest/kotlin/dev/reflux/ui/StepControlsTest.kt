package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.Key
import dev.reflux.ui.screens.PAGE_LIST
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SettingsCategory
import dev.reflux.ui.state.UI_SCALES
import kotlin.test.Test
import kotlin.test.assertEquals

/** B-311: Left and Right step a setting with a value among steps, from a keyboard, a remote and a controller, and never leave it. */
@OptIn(ExperimentalTestApi::class)
class StepControlsTest {
    private fun DesktopComposeUiTest.value(): String? = onAllNodes(isFocused()).fetchSemanticsNodes().firstOrNull()?.config?.getOrNull(SemanticsProperties.StateDescription)

    private fun DesktopComposeUiTest.walk(app: AppState, left: (AppState) -> Unit, right: (AppState) -> Unit, up: (AppState) -> Unit) {
        val row = hasText("Interface size", substring = true)
        awaitText("Recently Added")
        runOnIdle { app.navigator.show(Destination.Settings); app.navigator.open(Destination.SettingsPage(SettingsCategory.APPEARANCE)) }
        await("the page") { onAllNodes(hasTestTag(PAGE_LIST)).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag(PAGE_LIST).performScrollToNode(row)
        runOnIdle { right(app) }
        waitForIdle()
        onNode(row).performSemanticsAction(SemanticsActions.RequestFocus)
        waitForIdle()
        fun press(what: (AppState) -> Unit) { runOnIdle { what(app) }; waitForIdle(); mainClock.advanceTimeBy(200); waitForIdle() }
        val at = UI_SCALES.indexOf(app.uiScale)
        press(left)
        assertEquals(UI_SCALES[at - 1], app.uiScale, "Left is a step down")
        assertEquals("${UI_SCALES[at - 1]}%", value(), "and focus is still on it")
        press(right)
        assertEquals(UI_SCALES[at], app.uiScale, "Right is a step up")
        repeat(UI_SCALES.size + 2) { press(left) }
        assertEquals(UI_SCALES.first(), app.uiScale)
        assertEquals("${UI_SCALES.first()}%", value(), "a Left held past the last step does not leave for the navigation")
        repeat(UI_SCALES.size + 2) { press(right) }
        assertEquals("${UI_SCALES.last()}%", value())
        press(up)
        assertEquals(UI_SCALES.last(), app.uiScale, "Up is a move, as from any control")
        assertEquals(false, value() == "${UI_SCALES.last()}%", "and it left the row")
    }

    @Test
    fun withAKeyboard() = screen(populated(), FakePlatform(), 1440, 900) { app ->
        walk(app, { it.onKey(Key.ARROW_LEFT) }, { it.onKey(Key.ARROW_RIGHT) }, { it.onKey(Key.ARROW_UP) })
    }

    @Test
    fun withAController() = screen(populated(), FakePlatform(), 1440, 900) { app ->
        fun press(button: GamepadButton): (AppState) -> Unit = { it.onGamepadButton(button, ControllerFamily.XBOX) }
        walk(app, press(GamepadButton.DPAD_LEFT), press(GamepadButton.DPAD_RIGHT), press(GamepadButton.DPAD_UP))
    }

    @Test
    fun withATelevisionsRemote() = television(populated(), FakePlatform(television = true)) { app ->
        walk(app, { it.onKey(Key.ARROW_LEFT) }, { it.onKey(Key.ARROW_RIGHT) }, { it.onKey(Key.ARROW_UP) })
    }
}
