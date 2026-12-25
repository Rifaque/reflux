package dev.reflux.desktop.gamepad

import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputMapping
import dev.reflux.core.input.Key

/** What [button] is for, whoever made the controller: confirm is [GamepadButton.FACE_SOUTH] and cancel [GamepadButton.FACE_EAST], on Nintendo's too. */
internal fun meaning(button: GamepadButton, family: ControllerFamily): GamepadButton = when (button) {
    InputMapping.confirmButton(family) -> GamepadButton.FACE_SOUTH
    InputMapping.cancelButton(family) -> GamepadButton.FACE_EAST
    else -> button
}

/**
 * One press heard twice (B-293). Steam's desktop layout types an arrow, Enter or Escape for a controller's button while Reflux reads
 * the button itself, so one press of the D-pad moved two places. Of a key and a button that mean the same within [WITHIN_MS] of
 * each other the second is an echo and is dropped; so are a key's repeats for as long as the button is held.
 *
 * Used on the UI thread alone.
 */
internal class PressEcho {
    private class Heard(val meaning: GamepadButton, val atMs: Long)

    private var key: Heard? = null
    private var button: Heard? = null

    /** Whether [pressed] is a controller's button typed again; [repeat] where the key is held. */
    fun isEcho(pressed: Key, repeat: Boolean, nowMs: Long): Boolean {
        val meaning = MEANINGS[pressed] ?: return false
        val last = button
        if (last != null && last.meaning == meaning && nowMs - last.atMs <= (if (repeat) HELD_MS else WITHIN_MS)) return true
        key = Heard(meaning, nowMs)
        return false
    }

    /** Whether [pressed] on a controller was already heard as a key. */
    fun isEcho(pressed: GamepadButton, family: ControllerFamily, nowMs: Long): Boolean {
        val meaning = meaning(pressed, family)
        val typed = key?.let { it.meaning == meaning && nowMs - it.atMs <= WITHIN_MS } == true
        // Heard either way: what the keyboard repeats while this is held is its echo.
        button = Heard(meaning, nowMs)
        return typed
    }

    companion object {
        const val WITHIN_MS = 90L

        /** Longer than a held button waits before its first repeat. */
        const val HELD_MS = GamepadTranslator.REPEAT_DELAY_MS + WITHIN_MS

        private val MEANINGS = mapOf(
            Key.ARROW_UP to GamepadButton.DPAD_UP, Key.ARROW_DOWN to GamepadButton.DPAD_DOWN,
            Key.ARROW_LEFT to GamepadButton.DPAD_LEFT, Key.ARROW_RIGHT to GamepadButton.DPAD_RIGHT,
            Key.ENTER to GamepadButton.FACE_SOUTH, Key.ESCAPE to GamepadButton.FACE_EAST,
        )
    }
}
