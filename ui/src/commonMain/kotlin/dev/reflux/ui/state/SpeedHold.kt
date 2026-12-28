package dev.reflux.ui.state

import dev.reflux.core.input.SemanticAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Tells a press from a hold for the keys, the remote's OK and the controller's trigger that play at double speed while they are
 * held (B-375). What double speed is, what it gives back and how several holds go together is [PlaybackSession]'s, as it is for a
 * finger and a mouse.
 *
 * A key with a meaning of its own ([Press.tap]) has it when it is let go in time; held longer it is a hold, and letting go of it
 * then means nothing more. Every press belongs to the session it was made in, and does nothing to another.
 */
internal class SpeedHold(private val scope: CoroutineScope, private val watching: () -> PlaybackSession?) {
    private class Press(val session: PlaybackSession, val tap: SemanticAction?) {
        var waiting: Job? = null
        var held = false
    }

    private val presses = HashMap<Any, Press>()

    /** Whether [by] is down and is this class's: its repeats and its release are nobody else's. */
    fun has(by: Any): Boolean = by in presses

    /** [by] went down in [session]. False, and nothing is kept, where a hold means nothing now: the press is then an ordinary one. */
    fun down(by: Any, session: PlaybackSession, tap: SemanticAction?): Boolean {
        lost(by)
        if (!session.canBoost) return false
        val press = Press(session, tap)
        presses[by] = press
        press.waiting = scope.launch {
            delay(HOLD_MS)
            press.held = true
            if (watching() === session) session.startBoost(by)
        }
        return true
    }

    /** [by] was let go. What it stands for if it was only pressed, and nothing has come over the picture since; null otherwise. */
    fun up(by: Any): SemanticAction? {
        val press = presses[by] ?: return null
        lost(by)
        return press.tap?.takeIf { !press.held && watching() === press.session && press.session.canBoost }
    }

    /** [by] is gone without having been let go: its device, or the system took it. */
    fun lost(by: Any) {
        val press = presses.remove(by) ?: return
        press.waiting?.cancel()
        press.session.endBoost(by)
    }

    /** Everything held counts as let go, and as nothing pressed: the window no longer hears its keys. */
    fun forget() = presses.keys.toList().forEach(::lost)

    companion object {
        /** As long as a finger's (HOLD_TOUCH_MS): a tap of a key is over in about a tenth of a second. */
        const val HOLD_MS = 200L
    }
}
