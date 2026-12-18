package dev.reflux.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.design.Motion
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.tween

/** How far each part of a confirmation is drawn, 0 to 1. */
internal class ConfirmStages(val circle: Float, val check: Float) {
    companion object {
        /** The circle closes in the first [Motion.CONFIRM_CIRCLE_SHARE] of [progress], and the check draws itself in the rest. */
        fun of(progress: Float): ConfirmStages {
            val p = progress.coerceIn(0f, 1f)
            val share = Motion.CONFIRM_CIRCLE_SHARE
            return ConfirmStages((p / share).coerceIn(0f, 1f), ((p - share) / (1f - share)).coerceIn(0f, 1f))
        }
    }
}

/**
 * A choice or a completion, confirmed: a circle closes, then the check draws itself (UX-02). Put where the confirmation is, it draws
 * itself as it arrives; with [animate] false, or motion reduced, it is drawn whole at once (a list that scrolls its chosen row into
 * view has no business confirming it again). Not said to a screen reader: what is confirmed says so in its own state.
 */
@Composable
fun ConfirmCheck(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = RefluxColors.contentPrimary, circle: Boolean = true, animate: Boolean = true) {
    val progress = remember { Animatable(if (animate && !MotionPolicy.reduced) 0f else 1f) }
    LaunchedEffect(Unit) { if (progress.value < 1f) progress.animateTo(1f, Motion.confirm.tween()) }
    val paths = remember { ConfirmPaths() }
    Canvas(modifier.size(size).clearAndSetSemantics { }) {
        val stages = ConfirmStages.of(progress.value)
        val unit = this.size.minDimension / 24f
        scale(unit, pivot = Offset.Zero) {
            val line = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (circle && stages.circle > 0f) drawArc(tint, -90f, 360f * stages.circle, false, Offset(2f, 2f), androidx.compose.ui.geometry.Size(20f, 20f), style = line)
            if (stages.check > 0f) drawPath(paths.upTo(stages.check), tint, style = line)
        }
    }
}

/** The check's stroke, trimmed to however much of it is drawn. */
private class ConfirmPaths {
    private val whole = Path().apply { moveTo(7f, 12.5f); lineTo(10.5f, 16f); lineTo(17f, 8.5f) }
    private val measure = PathMeasure().apply { setPath(whole, false) }
    private val part = Path()

    fun upTo(share: Float): Path {
        part.reset()
        measure.getSegment(0f, measure.length * share.coerceIn(0f, 1f), part, true)
        return part
    }
}
