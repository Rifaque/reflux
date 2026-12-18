package dev.reflux.ui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.background
import dev.reflux.design.FormFactor
import dev.reflux.design.Motion
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.lapping

/*
 * Placeholders for content that is on its way (UX-19): the shape of what will be there, with one soft band passing along all of them
 * together. A page's placeholders share one animation; each only draws its part of the band, so a screenful costs one clock and no
 * recomposition. With motion reduced, and on a television (which cannot spare the frames), they are still.
 */

/** Where the band is, 0 to 1 along a lap; null where placeholders do not move. */
internal val LocalShimmer = compositionLocalOf<State<Float>?> { null }

/** Gives every [Skeleton] inside it one shared band. */
@Composable
internal fun ShimmerHost(content: @Composable () -> Unit) {
    val still = MotionPolicy.reduced || LocalLayout.current.formFactor == FormFactor.TV
    if (still) {
        CompositionLocalProvider(LocalShimmer provides null, content = content)
        return
    }
    val phase = rememberInfiniteTransition(label = "skeleton").animateFloat(0f, 1f, lapping(Motion.SHIMMER_LAP_MS))
    CompositionLocalProvider(LocalShimmer provides phase, content = content)
}

/**
 * A placeholder the shape of what will take its place: a faint surface, and (inside a [ShimmerHost]) the band passing over it. It has
 * the size it is given and no other, so what replaces it fills the same place and nothing moves when it arrives.
 */
@Composable
internal fun Skeleton(shape: Shape, modifier: Modifier = Modifier) {
    val phase = LocalShimmer.current
    Box(
        modifier.clip(shape).background(States.layer(REST_LAYER)).then(
            if (phase == null) Modifier else Modifier.drawWithContent {
                drawContent()
                drawBand(phase.value)
            },
        ),
    )
}

private const val REST_LAYER = 0.04f

/** How wide the band is, as a share of the placeholder's width. */
internal const val BAND_WIDTH = 0.45f

/**
 * Where the band's centre is at [phase] along a lap, as a share of the placeholder's width: it enters before the start and leaves
 * after the end, so a lap has a rest in it and the band never begins in the middle of a placeholder.
 */
internal fun bandCentre(phase: Float): Float = -BAND_WIDTH + phase.coerceIn(0f, 1f) * (1f + 2 * BAND_WIDTH)

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBand(phase: Float) {
    val centre = bandCentre(phase) * size.width
    val half = BAND_WIDTH * size.width / 2
    val light = States.layer(Motion.SHIMMER_STRENGTH)
    drawRect(Brush.horizontalGradient(listOf(Color.Transparent, light, Color.Transparent), startX = centre - half, endX = centre + half))
}

