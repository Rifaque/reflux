package dev.reflux.ui.player

import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.state.PlayerPresentation

/**
 * What the full player draws over the picture, as one value (docs/engineering/PLAYER-SPEC.md, section 7).
 *
 * It is derived, never stored and never set by a component: the player's state and the viewer's last doing go in, and the
 * layers that may be drawn come out. A layer that a mode does not list is absent. A wait for data once playing is not a mode:
 * it is a sign beside whatever is drawn ([waits]), and takes nothing away from the viewer.
 */
enum class ChromeMode {
    /** Not the full player's to draw: the mini-player, the system's window, or the window is arriving there. */
    NONE,

    /** The picture alone, but for an offer to skip and what is said to the viewer. */
    HIDDEN,

    /** The controls: title and the way out, the transport, the bar, an open list. */
    SHOWN,

    /** The timeline alone, where the controls would have it: a seek by key with the controls away, or the picture held for double speed. */
    BAR,

    /** The picture alone, held for double speed for a while: nothing is offered over it either. */
    HELD,

    /** Opening: the Reflux loader and the way out, since there is nothing yet to control. */
    LOADING,

    /** The next episode's countdown, or "Still watching?". */
    ENDING,

    /** Playback stopped: what happened, and the way on. */
    FAILURE,
}

/** What the player's state says, as far as the chrome is concerned. */
data class ChromeFacts(
    val presentation: PlayerPresentation,
    val status: PlayerStatus,
    /** When buffering began (on [ChromeClock]), or null when it is not. */
    val bufferingSinceMs: Long?,
    val failed: Boolean,
    /** A countdown to the next episode, or the question of whether the viewer is still watching, is showing. */
    val postPlay: Boolean,
    /** Android is animating the window into picture-in-picture (API 35+): the controls go before it starts. */
    val systemTransition: Boolean = false,
)

/** Why the controls stay up whatever the clock says. */
enum class Pin(val hard: Boolean) {
    /** Playback is paused: a paused picture with no controls looks frozen. A touch on the picture may still put them away. */
    PAUSED(false),

    /** A list is open. */
    MENU(true),

    /** A screen reader is running: controls that left could never be found again by reading. */
    SCREEN_READER(true),

    /** Keyboard, controller, or remote focus is inside the controls. */
    FOCUS_IN_CONTROLS(false),

    /** A pointer rests over the controls. */
    POINTER_OVER_CONTROLS(false),

    /** The volume overlay is open above the volume button: it is part of the controls, which stay for as long as it does. */
    VOLUME_PANEL(true),

    /** The timeline is being dragged. */
    SCRUBBING(true),

    /** Playback waits for data and the controls were up, or were brought up, meanwhile: the wait is no reason to take them away. */
    WAITING(false),

    /** The controls were up when a hold for double speed began: they are there again as it ends. */
    HOLDING(false),
}

/** What the viewer's doing says: the deadline their last action set, what pins the controls, and whether a touch put them away. */
data class ChromeHold(
    val revealedUntilMs: Long = 0,
    val pins: Set<Pin> = emptySet(),
    /** The viewer touched the picture to put the controls away: what pins softly (a pause, a resting pointer) no longer keeps them. */
    val dismissed: Boolean = false,
    /** The picture is held for double speed: the timeline says so, until [boostShownUntilMs], and everything else is out of the way. */
    val boosted: Boolean = false,
    val boostShownUntilMs: Long = Long.MAX_VALUE,
    /** A seek key's jump is showing. With the controls away it brings the timeline and no more. */
    val seeking: Boolean = false,
    /** The seek key is held down, and only its target moves. */
    val seekHeld: Boolean = false,
) {
    internal fun pinned(): Boolean = pins.any { it.hard || !dismissed }
}

/** The time the chrome's deadlines are on: milliseconds from any one origin. */
object ChromeClock {
    /** Buffering shorter than this changes nothing: a seek or ten seconds back is not a wait the viewer should see. Opening is never given the grace. */
    const val LOADING_GRACE_MS = 600L
}

/**
 * The one rule. In order, the first that applies:
 *
 * 1. Not the full player ([PlayerPresentation.FULL]), or entering the system's window: [ChromeMode.NONE].
 * 2. A failure: [ChromeMode.FAILURE].
 * 3. The next episode's prompt: [ChromeMode.ENDING].
 * 4. Opening: [ChromeMode.LOADING].
 * 5. The picture is held for double speed: [ChromeMode.BAR] at first, then [ChromeMode.HELD]. The speed is not this rule's to end.
 * 6. Pinned, or within the time of the viewer's last action: [ChromeMode.SHOWN].
 * 7. A seek key's jump is showing: [ChromeMode.BAR].
 * 8. [ChromeMode.HIDDEN].
 */
fun chrome(facts: ChromeFacts, hold: ChromeHold, nowMs: Long): ChromeMode = when {
    facts.presentation != PlayerPresentation.FULL -> ChromeMode.NONE
    facts.systemTransition -> ChromeMode.NONE
    facts.failed -> ChromeMode.FAILURE
    facts.postPlay -> ChromeMode.ENDING
    facts.status == PlayerStatus.LOADING -> ChromeMode.LOADING
    hold.boosted -> if (nowMs < hold.boostShownUntilMs) ChromeMode.BAR else ChromeMode.HELD
    hold.pinned() || nowMs < hold.revealedUntilMs -> ChromeMode.SHOWN
    hold.seeking || hold.seekHeld -> ChromeMode.BAR
    else -> ChromeMode.HIDDEN
}

/**
 * Whether the loader shows beside what [chrome] draws: playing, and out of data for longer than [ChromeClock.LOADING_GRACE_MS],
 * unless the viewer is dragging the timeline or holding a seek (they are waiting for their own seek, and see the target).
 */
fun waits(facts: ChromeFacts, hold: ChromeHold, nowMs: Long): Boolean = graceEnds(facts, hold)?.let { nowMs >= it } == true

/** When a wait for data becomes one to show; null where there is none to show. */
private fun graceEnds(facts: ChromeFacts, hold: ChromeHold): Long? = when {
    facts.presentation != PlayerPresentation.FULL || facts.systemTransition || facts.failed || facts.postPlay -> null
    facts.status != PlayerStatus.BUFFERING || Pin.SCRUBBING in hold.pins || hold.seekHeld -> null
    else -> facts.bufferingSinceMs?.let { it + ChromeClock.LOADING_GRACE_MS }
}

/**
 * The one moment the chrome will change by itself, if nothing else does: the end of the buffering grace, of the controls' time, or
 * of a hold's timeline. Null when only a new fact can change it. The player waits for this and for nothing else.
 */
fun nextChange(facts: ChromeFacts, hold: ChromeHold, nowMs: Long): Long? {
    if (facts.presentation != PlayerPresentation.FULL || facts.systemTransition || facts.failed || facts.postPlay) return null
    val deadlines = ArrayList<Long>(2)
    graceEnds(facts, hold)?.takeIf { it > nowMs }?.let(deadlines::add)
    if (hold.boosted) {
        if (hold.boostShownUntilMs in (nowMs + 1)..<Long.MAX_VALUE) deadlines += hold.boostShownUntilMs
    } else if (!hold.pinned() && hold.revealedUntilMs > nowMs) deadlines += hold.revealedUntilMs
    return deadlines.minOrNull()
}

/** What each mode may draw, so that a layer outside its mode is absent by the model and a test can say so. */
data class ChromeLayers(
    /** The way out and what is playing, at the top. */
    val context: Boolean,
    /** Minimize beside it, where there is a mini-player and nothing is wrong. */
    val minimize: Boolean,
    /** Play, pause, and the ten-second seeks in the middle of the picture (touch layouts). */
    val centreTransport: Boolean,
    /** The bottom row: timeline, times, and the actions. */
    val bar: Boolean,
    /** The timeline and its times, in the same place, whether or not the actions are with it. */
    val timeline: Boolean,
    /** An open list, and the tracks and speed that open it. */
    val menus: Boolean,
    /** The loader in place of controls, while opening. A wait once playing has its own ([waits]). */
    val loader: Boolean,
    /** The offer to skip an intro or the credits. */
    val skipOffer: Boolean,
    val upNext: Boolean,
    val failure: Boolean,
    /**
     * The vertical volume indicator at the left (D-59), for a change made while the controls are away. With the controls up the
     * volume button shows the change, so a second indicator is not expressible: only a bare picture ([ChromeMode.bare]) has this layer.
     */
    val volume: Boolean,
)

/** Nothing of the controls is over the picture, and they leave it by fading. */
val ChromeMode.bare: Boolean get() = this == ChromeMode.HIDDEN || this == ChromeMode.HELD

fun ChromeMode.layers(): ChromeLayers = when (this) {
    ChromeMode.NONE -> ChromeLayers(false, false, false, false, false, false, false, false, false, false, false)
    ChromeMode.HIDDEN -> ChromeLayers(false, false, false, false, false, false, false, true, false, false, true)
    ChromeMode.SHOWN -> ChromeLayers(true, true, true, true, true, true, false, true, false, false, false)
    ChromeMode.BAR -> ChromeLayers(false, false, false, false, true, false, false, false, false, false, false)
    ChromeMode.HELD -> ChromeLayers(false, false, false, false, false, false, false, false, false, false, true)
    ChromeMode.LOADING -> ChromeLayers(true, true, false, false, false, false, true, false, false, false, false)
    ChromeMode.ENDING -> ChromeLayers(true, true, false, false, false, false, false, false, true, false, false)
    // A failure is answered where it is: it is not put aside into the mini-player.
    ChromeMode.FAILURE -> ChromeLayers(true, false, false, false, false, false, false, false, false, true, false)
}
