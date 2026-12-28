package dev.reflux.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.design.Motion
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.spring
import dev.reflux.ui.theme.tween
import dev.reflux.ui.theme.unlessStill

/*
 * Things that change in their place (UX-02 to UX-04, UX-09, UX-10): an icon, a switch, a value, a part of a page. What a screen
 * reader hears is the new state at once; only the drawing takes its time, and a change on the way to another is taken over.
 */

/**
 * An icon that may become another (UX-04): the old one leaves as the new one arrives from 0.97 of its size, in one place. The
 * first is simply there. A heart that fills goes a little past its size and settles. [within]: see [Icon].
 */
@Composable
fun IconSwap(icon: Icon, modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = RefluxColors.contentPrimary, within: Dp = size) {
    val seen = remember { arrayOfNulls<Icon>(2) }
    val change = remember(icon) {
        val was = seen[1]
        seen[0] = was
        seen[1] = icon
        Animatable(if (was == null || was == icon || MotionPolicy.reduced) 1f else 0f)
    }
    val filling = icon == Icon.HEART_FILLED && seen[0] == Icon.HEART
    val bounce = remember(icon) { Animatable(if (filling && !MotionPolicy.reduced) Motion.FILLED_FROM else 1f) }
    LaunchedEffect(change) { if (change.value < 1f) change.animateTo(1f, Motion.iconSwap.tween()) }
    LaunchedEffect(bounce) { if (bounce.value != 1f) bounce.animateTo(1f, Motion.lively.spring()) }
    val before = seen[0]
    Canvas(modifier.size(within)) {
        val at = change.value
        fun glyph(which: Icon, alpha: Float, by: Float) = scale(by, pivot = center) {
            centred(size, within) { draw(which, tint.copy(alpha = tint.alpha * alpha)) }
        }
        if (at < 1f && before != null) glyph(before, 1f - at, 1f - (1f - Motion.APPEAR) * at)
        glyph(icon, at, (Motion.APPEAR + (1f - Motion.APPEAR) * at) * bounce.value)
    }
}

/** A chevron that turns over as what it belongs to opens (UX-04, IC-05). */
@Composable
internal fun DisclosureChevron(open: Boolean, size: Dp = 16.dp, tint: Color = RefluxColors.contentSecondary) {
    val turned by animateFloatAsState(if (open) 1f else 0f, Motion.disclose.tween())
    Canvas(Modifier.size(size)) {
        rotate(180f * turned) { scale(this.size.minDimension / 24f, pivot = Offset.Zero) { draw(Icon.CHEVRON_DOWN, tint) } }
    }
}

/** The two marks a viewer puts on a work, each the same wherever it is (PS-11): its icons, its words, what it is called when on. */
enum class Mark(internal val off: Icon, internal val on: Icon, internal val add: String, internal val remove: String, internal val state: String) {
    WATCHED(Icon.UNWATCHED, Icon.WATCHED, "Mark as watched", "Mark as unwatched", "Watched"),
    FAVORITE(Icon.HEART, Icon.HEART_FILLED, "Add to favorites", "Remove from favorites", "In favorites"),
}

/**
 * The one control that puts [mark] on a work and takes it off (UX-02, UX-03): the icon fills and the control lights, its name and
 * its state say so at once. Where a page has its own look for buttons it says only [glass], [size] and where it sits;
 * not [lit] where it stands among marks that are not, and the filled icon says it alone.
 */
@Composable
fun MarkButton(
    mark: Mark, on: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier,
    glass: Boolean = false, size: Dp = 40.dp, iconSize: Dp? = null, compact: Boolean = false, drawn: Dp? = null, lit: Boolean = true, ground: Color = Color.Transparent,
) = IconButton(
    if (on) mark.on else mark.off, if (on) mark.remove else mark.add, onToggle,
    modifier.semantics { if (on) stateDescription = mark.state },
    size = size, glass = glass, selected = on, iconSize = iconSize, compact = compact, drawn = drawn, lit = lit, ground = ground,
)

/** A switch's mark: its thumb travels from one side to the other, and on is filled as well as to the right (UX-16). */
@Composable
internal fun SwitchMark(on: Boolean, thumb: Dp = 20.dp, dimmed: Boolean = false) {
    val strength = if (dimmed) DIMMED_MARK else 1f
    val across by animateFloatAsState(if (on) 1f else 0f, Motion.settle.spring())
    val lit by animateFloatAsState(if (on) 1f else 0f, Motion.focusChange.tween())
    val pad = 3.dp
    val travel = thumb - 2.dp
    Box(
        Modifier.size(thumb + pad * 2 + travel, thumb + pad * 2).background(States.layer(0.9f * strength * lit), CircleShape)
            .border(1.5.dp, States.layer(0.35f * strength * (1f - lit)), CircleShape).padding(pad),
    ) {
        Box(
            Modifier.graphicsLayer { translationX = travel.toPx() * across.coerceIn(0f, 1f) }.size(thumb)
                .background(if (on) RefluxColors.background else States.layer(0.55f * strength), CircleShape),
        )
    }
}

private const val DIMMED_MARK = 0.45f

/**
 * A value among steps (UX-09): up comes from below, down from above. [order] is where it is among them, which says which way it
 * went. Steps that follow on each other take over from one another, so a held key ends on the value it ends on.
 */
@Composable
internal fun StepValue(text: String, order: Int, modifier: Modifier = Modifier, style: TextStyle = LocalTypography.current.bodyStrong, color: Color = RefluxColors.contentPrimary) {
    AnimatedContent(
        targetState = order to text,
        modifier = modifier,
        transitionSpec = {
            val up = if (targetState.first >= initialState.first) 1 else -1
            (fadeIn(Motion.valueStep.tween()) + (slideInVertically(Motion.valueStep.tween()) { up * it / 2 } + scaleIn(Motion.valueStep.tween(), Motion.APPEAR)).unlessStill()) togetherWith
                (fadeOut(Motion.valueStep.tween()) + (slideOutVertically(Motion.valueStep.tween()) { -up * it / 2 } + scaleOut(Motion.valueStep.tween(), Motion.APPEAR)).unlessStill()) using
                SizeTransform(clip = false) { _, _ -> Motion.valueStep.tween() }
        },
        contentAlignment = Alignment.Center,
        contentKey = { it.second },
    ) { (_, words) ->
        // The one on its way out says nothing more; the row says the value as its state.
        Text(words, if (words == text) Modifier else Modifier.clearAndSetSemantics { }, style = style, color = color, maxLines = 1, figures = true)
    }
}

/**
 * A part of a page that opens under its heading (UX-10): its height is measured once and uncovered, so what is below moves with it.
 * One that closes around what has focus gives it to [heading] first, so it is never lost. Turned round half-way, it goes back from
 * where it is.
 */
@Composable
internal fun Disclosure(open: Boolean, heading: FocusRequester? = null, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val inside = remember { booleanArrayOf(false) }
    val was = remember { booleanArrayOf(open) }
    SideEffect {
        if (was[0] && !open && inside[0]) heading?.let { runCatching { it.requestFocus() } }
        was[0] = open
    }
    AnimatedVisibility(
        open, modifier,
        enter = fadeIn(Motion.disclose.tween()) + expandVertically(Motion.disclose.tween(), Alignment.Top).unlessStill(),
        exit = fadeOut(Motion.disclose.tween()) + shrinkVertically(Motion.disclose.tween(), Alignment.Top).unlessStill(),
    ) {
        Box(Modifier.onFocusChanged { inside[0] = it.hasFocus }) { content() }
    }
}
