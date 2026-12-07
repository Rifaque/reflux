package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputSignal
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * B-155: every controller or remote signal asks the toolkit for its keyboard input mode, where focus is shown and moves;
 * on Android that takes the window out of the touch mode a finger left it in. A touch or a pointer does not.
 */
@OptIn(ExperimentalTestApi::class)
class ControllerInputModeTest {
    @Test
    fun aControllerAsksForTheKeyboardInputModeAndATouchDoesNot() = screen(populated()) { app ->
        awaitText("Recently Added")
        var asked = 0
        runOnIdle { app.keyboardInputMode = { asked++ } }
        runOnIdle { app.onSignal(InputSignal.Touch) }
        assertEquals(0, asked, "a touch asks nothing")
        runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
        assertEquals(1, asked, "the D-pad asks")
        runOnIdle { app.onGamepadButton(GamepadButton.FACE_SOUTH, ControllerFamily.XBOX) }
        assertEquals(2, asked, "every press asks again: a touch Reflux was not told of may have come between")
        runOnIdle { app.onSignal(InputSignal.Touch) }
        assertEquals(2, asked)
    }
}
