package dev.reflux.desktop

import dev.reflux.core.input.Key
import java.awt.event.KeyEvent

/**
 * What became of the player's keys (B-192), in the log, only when `REFLUX_KEY_TRACE=1` asks for it: for a report of arrows that
 * do nothing which nobody has been able to repeat. It names the player's own command keys, while the full player is in front,
 * and whether Reflux has the keyboard. Never a letter or a digit, and nothing while anything can be typed.
 */
internal class KeyTrace private constructor(private val record: (String) -> Unit) {
    fun key(event: KeyEvent, watching: Boolean, ours: Boolean) {
        if (!watching || event.id == KeyEvent.KEY_TYPED) return
        val key = event.toRefluxKey()?.takeIf { it in COMMANDS } ?: return
        record("key $key ${if (event.id == KeyEvent.KEY_PRESSED) "down" else "up"}${if (ours) "" else ", not in Reflux's window"}")
    }

    fun window(ours: Boolean) = record(if (ours) "keys: Reflux has the keyboard" else "keys: another window has the keyboard")

    companion object {
        private val COMMANDS = setOf(Key.ARROW_LEFT, Key.ARROW_RIGHT, Key.ARROW_UP, Key.ARROW_DOWN, Key.SPACE, Key.ENTER, Key.ESCAPE)

        fun asked(record: (String) -> Unit, env: String? = System.getenv("REFLUX_KEY_TRACE")): KeyTrace? = if (env == "1") KeyTrace(record) else null
    }
}
