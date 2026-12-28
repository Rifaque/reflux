package dev.reflux.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import dev.reflux.design.Motion
import dev.reflux.ui.theme.LocalMotion
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.tween
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/*
 * Menus, popups and sheets come out of the control that opened them (UX-11): they grow from its place, not from nowhere. The control
 * is whatever was last activated, by any input; a panel asks for it as it opens.
 */

/**
 * Where a panel grows from, as a share of the panel's own bounds: the middle of [trigger] where that falls over the panel, or the
 * nearest point of it. [bottomAnchored] keeps the vertical origin at the panel's foot, for a sheet that rises from the bottom.
 * Without a trigger it is the middle of the panel.
 */
internal fun originWithin(trigger: Rect?, panel: Rect?, bottomAnchored: Boolean = false): TransformOrigin {
    if (trigger == null || panel == null || panel.width <= 0f || panel.height <= 0f) return TransformOrigin.Center
    val x = ((trigger.center.x - panel.left) / panel.width).coerceIn(0f, 1f)
    val y = if (bottomAnchored) 1f else ((trigger.center.y - panel.top) / panel.height).coerceIn(0f, 1f)
    return TransformOrigin(x, y)
}

/**
 * The bounds of the control that was activated last. Its time begins once what the press changed has been drawn ([drawn]), not at the press:
 * on a computer too busy to draw for a second or two, the panel it opens is composed only after that, and still belongs to it (B-359).
 */
internal object TriggerOrigin {
    private var bounds: Rect? = null
    private var at: TimeMark? = null

    /** Counts the activations, for whoever tells [drawn]. */
    var presses by mutableIntStateOf(0)
        private set

    fun note(trigger: Rect) {
        bounds = trigger
        at = null
        presses++
    }

    /** What activation number [press] changed is on the screen. */
    fun drawn(press: Int) {
        if (press == presses && bounds != null && at == null) at = TimeSource.Monotonic.markNow()
    }

    /** The control activated last, unless it was more than [maxAge] ago (a panel that opens later than that was not opened by it). */
    fun recent(maxAge: Duration = RECENT): Rect? = bounds?.takeIf { at?.let { mark -> mark.elapsedNow() < maxAge } ?: true }

    fun clear() {
        bounds = null
        at = null
    }

    private val RECENT = 1_500.milliseconds
}

/** Tells [TriggerOrigin] when what a press changed has been composed and drawn: the first frame after it does both, the second is after that. */
@Composable
internal fun AgesTriggers() {
    val press = TriggerOrigin.presses
    LaunchedEffect(press) {
        repeat(2) { withFrameNanos { } }
        TriggerOrigin.drawn(press)
    }
}

/**
 * Grows the panel from [trigger] as it arrives, from [Motion.ORIGIN_FROM] of its size to all of it, about the trigger's place on the
 * panel. Drawn, not laid out: the panel is where it will be from the first frame. Nothing grows with motion reduced, on a television
 * (whose panels only fade), or without a trigger. [bottomAnchored] is for a sheet rising from the bottom edge.
 */
@Composable
internal fun Modifier.growsFrom(trigger: Rect?, bottomAnchored: Boolean = false): Modifier {
    val still = trigger == null || MotionPolicy.reduced || LocalMotion.current.sheetTravel == 0f
    val grow = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) { if (grow.value < 1f) grow.animateTo(1f, Motion.originGrow.tween()) }
    if (still) return this
    // Known once it is placed; the layer reads it as a state, so the first frame drawn before that is drawn again.
    var panel by remember { mutableStateOf<Rect?>(null) }
    return onGloballyPositioned { panel = it.boundsInRoot() }.graphicsLayer {
        val size = growth(grow.value)
        transformOrigin = originWithin(trigger, panel, bottomAnchored)
        scaleX = size
        scaleY = size
    }
}

/** How large a panel is, as a share of its size, [progress] of the way through its arrival. */
internal fun growth(progress: Float): Float = Motion.ORIGIN_FROM + (1f - Motion.ORIGIN_FROM) * progress.coerceIn(0f, 1f)
