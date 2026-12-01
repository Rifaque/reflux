package dev.reflux.ui.theme

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import dev.reflux.design.MaterialRole
import dev.reflux.design.Materials
import dev.reflux.design.Argb
import dev.reflux.design.Motion
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.platform.LocalDensity

/**
 * The content that glass materials float above. It is recorded as it draws, so materials can blur what is
 * behind them (docs/product/DESIGN.md: blur applies to what is behind a material, never to its own content).
 */
class GlassBackdrop internal constructor(internal val layer: GraphicsLayer) {
    /** Advances whenever the backdrop is redrawn, so the materials above it redraw too. */
    internal var frame by mutableIntStateOf(0)
    internal var origin by mutableStateOf(Offset.Zero)
}

val LocalGlassBackdrop = compositionLocalOf<GlassBackdrop?> { null }

/** Whether this platform can blur what is drawn behind a material. Android before 12 ignores render effects. */
internal expect val platformBlursBackdrop: Boolean

/** Whether glass may blur its backdrop here; tests provide `false` to draw as Android before 12 does. */
val LocalBackdropBlur = staticCompositionLocalOf { platformBlursBackdrop }

/**
 * Hosts [content] as the backdrop of [overlay]: glass materials inside [overlay] blur [content].
 * Materials inside [content] itself get tint and highlight only.
 */
@Composable
fun GlassScene(
    modifier: Modifier = Modifier,
    overlay: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val layer = rememberGraphicsLayer()
    val backdrop = remember(layer) { GlassBackdrop(layer) }
    Box(modifier) {
        Box(
            Modifier
                .onGloballyPositioned { backdrop.origin = it.positionInRoot() }
                .drawWithContent {
                    layer.record { this@drawWithContent.drawContent() }
                    drawLayer(layer)
                    // Unobserved, or this draw would invalidate itself by reading what it writes.
                    Snapshot.withoutReadObservation { backdrop.frame++ }
                },
        ) {
            CompositionLocalProvider(LocalGlassBackdrop provides null) { content() }
        }
        CompositionLocalProvider(LocalGlassBackdrop provides backdrop) { overlay() }
    }
}

/**
 * What a functional material is floating over, where a page knows it: a grey as bright as the brightest part of the
 * artwork beneath the navigation ([Materials.backdropOf]). PREMIUM material is made just strong enough for it;
 * everywhere else, and wherever nothing is known, the worst case (bright artwork) is assumed.
 */
class MaterialBackdrop {
    var color: Argb? by mutableStateOf(null)
}

val LocalMaterialBackdrop = staticCompositionLocalOf<MaterialBackdrop?> { null }

/**
 * Draws functional material (docs/product/DESIGN.md, "Material system"): as the device's [MaterialTier] allows, the blurred
 * backdrop (inside a [GlassScene] overlay), a tint, a top-lit hairline highlight, and a shadow. The tint is raised
 * until secondary text stays readable over what is behind it, so material never costs legibility; on BASIC it is
 * opaque. A change of strength (the artwork behind changing) is a short transition, not a jump.
 *
 * For what floats: navigation, bars, sheets, panels, notices, transient controls. Never for cards, rows, or posters.
 *
 * @param tint overrides the material's tint, e.g. over video, where the backdrop cannot be sampled.
 */
@Composable
fun Modifier.glass(
    role: MaterialRole,
    shape: Shape = RoundedCornerShape(Materials.spec(role).cornerRadiusDp.dp),
    tint: Color? = null,
    /** A gentler blur than the role's, for a surface that should read as solid rather than frosted (Quick View). */
    blurScale: Float = 1f,
): Modifier {
    val tier = LocalMaterialTier.current
    val roles = AppearancePolicy.roles
    val spec = Materials.spec(role, tier, roles)
    val backdrop = LocalGlassBackdrop.current
    val measured = if (tier.adaptsToBackdrop && backdrop != null) LocalMaterialBackdrop.current?.color else null
    val strength by animateFloatAsState(
        Materials.scrimFor(role, roles.contentSecondary, tier = tier, backdrop = measured ?: Materials.BRIGHT_ARTWORK),
        Motion.materialChange.tween(),
    )
    val tintColor = tint ?: spec.tint.toColor().copy(alpha = strength)
    val highlight = Brush.verticalGradient(
        listOf(States.layer(spec.highlightAlpha), States.layer(spec.highlightAlpha * 0.3f)),
    )
    val base = if (spec.shadowElevationDp > 0f) shadow(spec.shadowElevationDp.dp, shape, clip = false) else this
    // Under an opaque tint (the Windows dock: B2-007) nothing of what is behind is seen, so it is not drawn and blurred for it.
    if (backdrop == null || spec.blurRadiusDp <= 0f || tint?.alpha == 1f) {
        return base.clip(shape).drawBehind { drawRect(tintColor) }.border(1.dp, highlight, shape)
    }
    if (!LocalBackdropBlur.current) {
        // Unblurred, the page beneath would show sharp through the tint and compete with the material's own
        // text (seen on Fire OS 8, Android 11). Where there is no blur the material is solid instead.
        return base.clip(shape).drawBehind { drawRect(RefluxColors.background); drawRect(tintColor) }.border(1.dp, highlight, shape)
    }
    val blurred = rememberGraphicsLayer()
    var position by remember { mutableStateOf(Offset.Zero) }
    val radius = with(LocalDensity.current) { (spec.blurRadiusDp * blurScale).dp.toPx() }
    val effect = remember(radius) { BlurEffect(radius, radius, TileMode.Clamp) }
    return base
        .onGloballyPositioned { position = it.positionInRoot() }
        .clip(shape)
        .drawBehind {
            backdrop.frame // read: redraw whenever the backdrop does
            blurred.renderEffect = effect
            val offset = backdrop.origin - position
            blurred.record { translate(offset.x, offset.y) { drawLayer(backdrop.layer) } }
            // The recording is transparent wherever the page drew nothing, and the page itself is right
            // beneath this material. Without an opaque base the sharp original would show through the blur.
            drawRect(RefluxColors.background)
            drawLayer(blurred)
            drawRect(tintColor)
        }
        .border(1.dp, highlight, shape)
}
