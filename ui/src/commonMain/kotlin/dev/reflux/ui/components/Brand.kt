package dev.reflux.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.design.BrandMark
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import kotlinx.coroutines.delay

/**
 * The Reflux mark as motion (DESIGN.md, "Motion language"), drawn from its own centreline (design's BrandMark), so the
 * app, the website, and the Android splash trace the same line. Animation happens in the draw phase only: the frames
 * read animated values while drawing, and nothing recomposes for them.
 */
private class MarkPaths {
    /** The whole line, first pass then return, as one path: what the loader flows along. */
    val line: Path = PathParser().parsePathString(BrandMark.FIRST_PASS + " " + BrandMark.RETURN_PASS.substringAfter(" C").let { "C$it" }).toPath()
    val fill: Path = PathParser().parsePathString(BrandMark.FILL).toPath().apply { fillType = PathFillType.EvenOdd }
    val measure = PathMeasure().apply { setPath(line, false) }
    val length = measure.length
    val segment = Path()

    fun segment(from: Float, to: Float): Path {
        segment.reset()
        measure.getSegment(from.coerceIn(0f, 1f) * length, to.coerceIn(0f, 1f) * length, segment, true)
        return segment
    }
}

/** Draws in the mark's own 100-unit square, centred in the canvas. */
private fun DrawScope.inMark(draw: DrawScope.() -> Unit) {
    val unit = size.minDimension / BrandMark.VIEWPORT
    translate((size.width - size.minDimension) / 2, (size.height - size.minDimension) / 2) {
        scale(unit, unit, pivot = Offset.Zero) { draw() }
    }
}

private val Flow = CubicBezierEasing(0.2f, 0.7f, 0.2f, 1f)

/** The signs of work going on that pages show themselves, so that the navigation's own steps aside for them (UX-23). */
class MovingSigns {
    var onPage by androidx.compose.runtime.mutableIntStateOf(0)
        internal set
}

val LocalMovingSigns = androidx.compose.runtime.staticCompositionLocalOf { MovingSigns() }

/** Says that a sign of work going on is shown here, for as long as it is. */
@Composable
internal fun OnPageSign() {
    val signs = LocalMovingSigns.current
    androidx.compose.runtime.DisposableEffect(signs) {
        signs.onPage++
        onDispose { signs.onPage-- }
    }
}

/**
 * The loader for a genuine wait (a player loading, a library being built): a bright length of the line flowing along
 * the faint mark, again and again, like media passing through. It appears only after [delayMs], so a short wait never
 * flashes it; with reduce motion on, the still mark and the word instead.
 */
@Composable
fun RefluxLoader(modifier: Modifier = Modifier, size: Dp = 56.dp, label: String = "Loading", delayMs: Long = 400) {
    var shown by remember { mutableStateOf(delayMs <= 0) }
    LaunchedEffect(Unit) { delay(delayMs); shown = true }
    val busy = Modifier.semantics {
        contentDescription = label
        progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
    }
    if (!shown) return
    OnPageSign()
    val paths = remember { MarkPaths() }
    val color = RefluxColors.contentPrimary
    if (LocalAccessibility.current.reduceMotion) {
        Column(modifier.then(busy), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Canvas(Modifier.size(size)) { inMark { drawPath(paths.fill, color.copy(alpha = 0.55f)) } }
            Text("$label…", style = LocalTypography.current.bodyStrong)
        }
        return
    }
    val transition = rememberInfiniteTransition()
    val phase = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1500, easing = Flow), RepeatMode.Restart))
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(240, easing = LinearEasing)) }
    Canvas(modifier.size(size).then(busy)) {
        val width = BrandMark.STROKE_WIDTH
        inMark {
            drawPath(paths.line, color.copy(alpha = 0.16f * appear.value), style = Stroke(width, cap = StrokeCap.Round))
            // A third of the line, entering at the start and leaving at the end.
            val head = phase.value * 1.34f
            drawPath(paths.segment(head - 0.34f, head), color.copy(alpha = appear.value), style = Stroke(width, cap = StrokeCap.Round))
        }
    }
}

/**
 * The mark drawing itself once, then settling into the solid mark: the brand's own motion (flow → gather → transform →
 * settle), for a moment that introduces Reflux (the first-run screen). Immediate with reduce motion on.
 */
@Composable
fun RefluxMarkDrawIn(modifier: Modifier = Modifier, size: Dp = 64.dp) {
    val paths = remember { MarkPaths() }
    val color = RefluxColors.contentPrimary
    val reduce = LocalAccessibility.current.reduceMotion
    val drawn = remember { Animatable(if (reduce) 1f else 0f) }
    val settled = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (reduce) return@LaunchedEffect
        drawn.animateTo(1f, tween(900, easing = Flow))
        settled.animateTo(1f, tween(240, easing = LinearEasing))
    }
    Canvas(modifier.size(size).semantics { contentDescription = "Reflux" }) {
        inMark {
            if (settled.value < 1f) {
                drawPath(paths.segment(0f, drawn.value), color.copy(alpha = 1f - settled.value), style = Stroke(BrandMark.STROKE_WIDTH, cap = StrokeCap.Round))
            }
            if (settled.value > 0f) drawPath(paths.fill, color.copy(alpha = settled.value))
        }
    }
}

/** The lockup's outline, parsed once. */
private val LockupPath: Path by lazy { PathParser().parsePathString(BrandMark.LOCKUP).toPath().apply { fillType = PathFillType.EvenOdd } }
private val MarkPath: Path by lazy { PathParser().parsePathString(BrandMark.FILL).toPath().apply { fillType = PathFillType.EvenOdd } }

/**
 * The Reflux mark, still, in the interface's own neutral (design/brand/README.md: no color of its own, never smaller
 * than 24 dp in an interface unless it stands in a row of icons of its size). For the eye: where it names Reflux to
 * assistive technology, the caller says so.
 */
@Composable
fun RefluxMark(modifier: Modifier = Modifier, size: Dp = 24.dp, color: Color = RefluxColors.contentPrimary) {
    Canvas(modifier.size(size)) { inMark { drawPath(MarkPath, color) } }
}

/** The lockup, mark and wordmark side by side, [height] tall and as wide as its own proportions make it. */
@Composable
fun RefluxLockup(modifier: Modifier = Modifier, height: Dp = 22.dp, color: Color = RefluxColors.contentPrimary) {
    Canvas(modifier.size(height * (BrandMark.LOCKUP_WIDTH / BrandMark.LOCKUP_HEIGHT), height)) {
        val unit = this.size.height / BrandMark.LOCKUP_HEIGHT
        scale(unit, unit, pivot = Offset.Zero) { drawPath(LockupPath, color) }
    }
}

/**
 * Where the mark ends inside the lockup, in the lockup's own units: the right edge of its outlines (the loop, and the
 * tail that reaches under it), which sit apart from the wordmark's. Not the mark's 100-unit square: in the lockup the
 * mark is drawn at another scale, and clipping it to 100 cut the loop off (seen on the television's closed rail).
 */
internal val LockupMarkRight: Float by lazy {
    val parts = BrandMark.LOCKUP.split('Z').map { it.trim() }.filter { it.isNotEmpty() }
        .map { PathParser().parsePathString("$it Z").toPath().getBounds() }
    val loop = parts.first()
    parts.filter { it.left < loop.right }.maxOf { it.right }
}

/** How wide the mark is within a lockup of [height]: what is left of it when only the mark has room. */
fun lockupMarkWidth(height: Dp): Dp = height * ((LockupMarkRight + 1f) / BrandMark.LOCKUP_HEIGHT)
