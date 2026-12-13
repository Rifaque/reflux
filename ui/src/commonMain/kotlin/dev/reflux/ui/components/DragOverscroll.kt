package dev.reflux.ui.components

import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animate
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.OverscrollFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import dev.reflux.design.Motion
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.spring
import kotlin.math.abs

/**
 * UX-13: a row or a page dragged by a finger past its end gives a little, more the further it goes, and springs back when let go.
 * Android's own effect does this on a phone or a tablet; the desktop toolkit has none, so a touch screen there gets this one. A
 * wheel, the keys and a remote never reach it: only a finger (or a pen) pulls, and what is pulled is drawn, never selected.
 */
internal object DragOverscroll : OverscrollFactory {
    override fun createOverscrollEffect(): OverscrollEffect = DragOverscrollEffect()

    override fun equals(other: Any?) = other === this

    override fun hashCode() = 1
}

/** How far a pull may stretch, as a share of the length it is pulled along. */
internal const val OVERSCROLL_REACH = 0.18f

/** How much of a pull is felt at [pulled] of [reach]: half at the end, none at the limit, so it resists more the further it goes. */
internal fun overscrollGive(pulled: Float, reach: Float): Float = if (reach <= 0f) 0f else (0.5f * (1f - abs(pulled) / reach)).coerceIn(0f, 0.5f)

private class DragOverscrollEffect : OverscrollEffect {
    private var pulled by mutableStateOf(Offset.Zero)
    private var size = IntSize.Zero
    private var fingerDown = false

    override val isInProgress: Boolean get() = pulled != Offset.Zero

    override fun applyToScroll(delta: Offset, source: NestedScrollSource, performScroll: (Offset) -> Offset): Offset {
        if (source != NestedScrollSource.UserInput || !fingerDown || MotionPolicy.reduced) return performScroll(delta)
        // What is pulled out comes back first, then the row itself moves, then what is left pulls again.
        var unwound = Offset.Zero
        var rest = delta
        var shown = pulled
        fun axis(d: Float, o: Float, reach: Float): Triple<Float, Float, Float> {
            if (o == 0f || d * o > 0f) return Triple(0f, d, o)
            val give = overscrollGive(o, reach).coerceAtLeast(0.02f)
            val back = -o / give
            return if (abs(d) >= abs(back)) Triple(back, d - back, 0f) else Triple(d, 0f, o + d * give)
        }
        val x = axis(rest.x, shown.x, size.width * OVERSCROLL_REACH)
        val y = axis(rest.y, shown.y, size.height * OVERSCROLL_REACH)
        unwound = Offset(x.first, y.first)
        rest = Offset(x.second, y.second)
        shown = Offset(x.third, y.third)
        val moved = performScroll(rest)
        val left = rest - moved
        shown += Offset(left.x * overscrollGive(shown.x, size.width * OVERSCROLL_REACH), left.y * overscrollGive(shown.y, size.height * OVERSCROLL_REACH))
        pulled = shown
        return unwound + rest
    }

    override suspend fun applyToFling(velocity: Velocity, performFling: suspend (Velocity) -> Velocity) {
        performFling(velocity)
        val from = pulled
        if (from == Offset.Zero) return
        animate(Offset.VectorConverter, from, Offset.Zero, animationSpec = Motion.follow.spring()) { value, _ -> pulled = value }
        pulled = Offset.Zero
    }

    override val node: DelegatableNode = PullNode()

    /** Draws what is pulled, knows how long the thing is, and sees whether it is a finger that moves (a wheel's events are a mouse's, and a mouse does not pull). */
    private inner class PullNode : Modifier.Node(), DrawModifierNode, LayoutAwareModifierNode, PointerInputModifierNode {
        override fun ContentDrawScope.draw() {
            translate(pulled.x, pulled.y) { this@draw.drawContent() }
        }

        override fun onRemeasured(size: IntSize) {
            this@DragOverscrollEffect.size = size
        }

        override fun onPointerEvent(pointerEvent: PointerEvent, pass: PointerEventPass, bounds: IntSize) {
            if (pass == PointerEventPass.Initial) {
                fingerDown = pointerEvent.changes.any { it.pressed && (it.type == PointerType.Touch || it.type == PointerType.Stylus) }
            }
        }

        override fun onCancelPointerInput() {
            fingerDown = false
        }
    }
}
