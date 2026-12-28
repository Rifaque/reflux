package dev.reflux.ui.player

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.unit.dp
import dev.reflux.ui.state.PlaybackSession
import kotlin.math.abs
import kotlin.math.roundToInt

/** What a finger on the picture has turned out to be doing. */
private enum class Finger { TAP, HOLD, UP_OR_DOWN, SOMETHING_ELSE }

/** How much of the picture's height is the whole of the volume: a thumb's reach, not the whole screen. */
private const val VOLUME_TRAVEL = 0.7f

/** A finger that comes down this near an edge is the system's: its bars, its Back and its notifications. */
private val EDGE_ACROSS = 32.dp
private val EDGE_UP_DOWN = 56.dp

/**
 * How long the picture is pressed before it plays at double speed: as short as still tells it from a tap, which must go on
 * meaning play, pause or a double tap. A tap is over in about a tenth of a second; the systems' own long press is 400 to 500 ms,
 * which here is a wait. A mouse's click is the slower of the two.
 */
internal const val HOLD_TOUCH_MS = 200L
internal const val HOLD_MOUSE_MS = 250L

/**
 * A press on the picture beyond a tap (PLAY-20, PLAY-22): a finger drawn up or down on the right half is the device's volume,
 * where [changesVolume]; a finger or a mouse's first button held still plays at double speed until it is let go, wherever on the
 * picture it is. A tap, a click, a double one, a sideways drag and whatever a control has taken are left to what else listens.
 * Placed inside the tap detector, so that what it uses is no tap.
 *
 * @param onHeld the picture begins to be held for double speed, and is let go.
 * @param onVolume whether a finger is on the volume now.
 */
internal fun Modifier.pictureGestures(session: PlaybackSession, changesVolume: () -> Boolean, onHeld: (Boolean) -> Unit, onVolume: (Boolean) -> Unit): Modifier = pointerInput(session) {
    awaitEachGesture {
        val down = awaitFirstDown()
        val finger = down.type == PointerType.Touch
        if (!finger && !(down.type == PointerType.Mouse && currentEvent.buttons.isPrimaryPressed)) return@awaitEachGesture
        // A drag from an edge is the system's; a press that lies still there is as good as anywhere.
        val atEdge = down.position.x < EDGE_ACROSS.toPx() || down.position.x > size.width - EDGE_ACROSS.toPx() ||
            down.position.y < EDGE_UP_DOWN.toPx() || down.position.y > size.height - EDGE_UP_DOWN.toPx()
        val volume = finger && !atEdge && down.position.x > size.width / 2f && changesVolume()
        when (withTimeoutOrNull(if (finger) HOLD_TOUCH_MS else HOLD_MOUSE_MS) { doing(down, volume) } ?: Finger.HOLD) {
            Finger.HOLD -> if (session.startBoost()) {
                try {
                    onHeld(true)
                    whileDown(down.id) { }
                } finally {
                    // However it ends: let go, taken by the system, or the player gone from under it.
                    session.endBoost(PlaybackSession.POINTER)
                    onHeld(false)
                }
            }
            Finger.UP_OR_DOWN -> try {
                onVolume(true)
                val from = currentEvent.changes.first { it.id == down.id }.position.y
                val level = session.volumeReading().shown
                whileDown(down.id) { at -> session.dragVolume((level + (from - at.position.y) / (size.height * VOLUME_TRAVEL) * 100f).roundToInt().coerceIn(0, 100)) }
            } finally {
                onVolume(false)
            }
            Finger.TAP, Finger.SOMETHING_ELSE -> Unit
        }
    }
}

/** Waits until it is clear what the finger that came [down] is doing, or for as long as the caller lets it lie still. */
private suspend fun AwaitPointerEventScope.doing(down: PointerInputChange, volume: Boolean): Finger {
    while (true) {
        val event = awaitPointerEvent()
        if (event.changes.size > 1) return Finger.SOMETHING_ELSE
        val change = event.changes.firstOrNull { it.id == down.id } ?: return Finger.SOMETHING_ELSE
        if (!change.pressed) return Finger.TAP
        if (change.isConsumed) return Finger.SOMETHING_ELSE
        val moved = change.position - down.position
        if (moved.getDistance() <= viewConfiguration.touchSlop) continue
        // Clearly up or down: a slanted drag is nobody's volume.
        if (!volume || abs(moved.y) < abs(moved.x) * 2) return Finger.SOMETHING_ELSE
        change.consume()
        return Finger.UP_OR_DOWN
    }
}

/** Uses up everything finger [id] does until it is lifted, the lifting too, so that it is no tap; [moved] at each move. */
private suspend fun AwaitPointerEventScope.whileDown(id: PointerId, moved: (PointerInputChange) -> Unit) {
    while (true) {
        val event = awaitPointerEvent()
        val change = event.changes.firstOrNull { it.id == id } ?: return
        val stays = change.pressed
        if (stays && change.positionChanged()) moved(change)
        event.changes.forEach { it.consume() }
        if (!stays) return
    }
}
