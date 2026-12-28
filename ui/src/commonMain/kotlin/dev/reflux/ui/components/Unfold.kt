package dev.reflux.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import dev.reflux.design.FormFactor
import dev.reflux.design.Motion
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.tween
import kotlin.math.roundToInt

/*
 * A control that unfolds from its icon (UX-08): the search field arrives as the width of its magnifier and grows to its own, the
 * magnifier staying at the leading edge, and what is in the field comes in as it widens.
 */

/**
 * How far a field has unfolded, 0 (the icon's width) to 1 (its own). It is a phone's: there the field is opened from an icon in the bar.
 * On a larger screen a field that grows across the page looks like the page being enlarged (B-353), so it is whole at once and the page
 * arrives as every page does; so it is with motion reduced, and where [there] says that the page was only come back to.
 */
@Composable
internal fun rememberUnfold(there: Boolean = false): Animatable<Float, androidx.compose.animation.core.AnimationVector1D> {
    val still = there || MotionPolicy.reduced || LocalLayout.current.formFactor != FormFactor.PHONE
    val unfold = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) { if (unfold.value < 1f) unfold.animateTo(1f, Motion.searchUnfold.tween()) }
    return unfold
}

/** The width of what unfolds, [progress] of the way from [from] to [full]. */
internal fun unfoldedWidth(progress: Float, from: Int, full: Int): Int = from + ((full - from).coerceAtLeast(0) * progress.coerceIn(0f, 1f)).roundToInt()

/** How much of what is in a field is shown, [progress] of the way: nothing while the field is no wider than its icon, all of it before it is whole. */
internal fun unfoldedContent(progress: Float): Float = ((progress - CONTENT_AFTER) / (1f - CONTENT_AFTER)).coerceIn(0f, 1f)

private const val CONTENT_AFTER = 0.2f

/** Laid out as wide as [progress] of the way from [from] to the room it is given; its content is drawn at its own place. */
internal fun Modifier.unfolds(progress: () -> Float, from: Dp): Modifier = layout { measurable, constraints ->
    if (constraints.maxWidth == Constraints.Infinity) {
        val placeable = measurable.measure(constraints)
        return@layout layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
    val width = unfoldedWidth(progress(), from.roundToPx().coerceAtMost(constraints.maxWidth), constraints.maxWidth).coerceAtLeast(constraints.minWidth)
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

/** What is inside a field that unfolds: faded in once the field is wide enough to hold it. */
internal fun Modifier.fadesInWith(progress: () -> Float): Modifier = graphicsLayer { alpha = unfoldedContent(progress()) }
