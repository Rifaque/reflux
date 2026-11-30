package dev.reflux.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.util.lerp
import dev.reflux.core.model.MediaId
import dev.reflux.design.Motion
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.tween
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/**
 * A poster on its way from the card it was chosen on to its place on the work's page (F-008). The page reads its work before
 * it can show it, so nothing is shared while both are drawn: where the poster was is remembered, and the page's own poster
 * begins there when it appears, if that is soon enough for the two to be one movement.
 */
class ArtworkConnection internal constructor() {
    private var item: MediaId? = null
    private var from: Rect? = null
    private var since: TimeMark? = null

    internal fun leaves(item: MediaId, at: LayoutCoordinates?) {
        this.item = item
        // All of it, also where a page's edge hides a part: what is seen of it is not its shape.
        from = at?.takeIf { it.isAttached }?.let { Rect(it.positionInRoot(), androidx.compose.ui.geometry.Size(it.size.width.toFloat(), it.size.height.toFloat())) }?.takeIf { it.width > 1f && it.height > 1f }
        since = TimeSource.Monotonic.markNow()
    }

    /** Where [item]'s poster comes from; once, and only just after it left. */
    internal fun take(item: MediaId): Rect? {
        val rect = from.takeIf { this.item == item && since?.let { it.elapsedNow() < PATIENCE } == true }
        from = null
        return rect
    }

    private companion object {
        val PATIENCE = 700.milliseconds
    }
}

/** A page as it comes in: how near it is drawn about its middle in this frame, and where it is. */
internal class ArrivingPage {
    var scale: State<Float>? = null
    var at: LayoutCoordinates? = null
}

internal val LocalArrivingPage = staticCompositionLocalOf<ArrivingPage?> { null }

val LocalArtworkConnection = staticCompositionLocalOf<ArtworkConnection?> { null }

/**
 * Where the page's poster is drawn from as it appears: the card it was chosen on, when it was. Drawn only: it has its place in
 * the layout from the start, focus and everything else included.
 */
@Composable
internal fun Modifier.arrivesFromCard(item: MediaId): Modifier {
    val connection = LocalArtworkConnection.current ?: return this
    val from = remember(connection, item) { connection.take(item).takeUnless { MotionPolicy.reduced } } ?: return this
    val progress = remember(item) { Animatable(0f) }
    val own = remember(item) { arrayOfNulls<LayoutCoordinates>(1) }
    val page = LocalArrivingPage.current
    LaunchedEffect(item) { progress.animateTo(1f, Motion.posterToDetails.tween()) }
    return onPlaced { own[0] = it }
        .graphicsLayer {
            val t = progress.value
            val nearness = page?.scale?.value ?: 1f
            val place = own[0]?.takeIf { it.isAttached && it.size.width > 0 && it.size.height > 0 } ?: return@graphicsLayer
            if (t >= 1f) return@graphicsLayer
            // Its place as the page is drawn in this frame. The page's nearness is taken out of the way there by its own value: a
            // place measured through the page's layer may be the frame before's, and the poster then starts the wrong way.
            val inside = page?.at?.takeIf { it.isAttached }
            val at = if (inside == null) place.localToRoot(Offset.Zero) else {
                val middle = Offset(inside.size.width / 2f, inside.size.height / 2f)
                inside.localToRoot(middle) + (inside.localPositionOf(place, Offset.Zero) - middle) * nearness
            }
            val width = place.size.width * nearness
            val height = place.size.height * nearness
            transformOrigin = TransformOrigin(0f, 0f)
            scaleX = lerp(from.width / width, 1f, t)
            scaleY = lerp(from.height / height, 1f, t)
            translationX = lerp(from.left - at.x, 0f, t) / nearness
            translationY = lerp(from.top - at.y, 0f, t) / nearness
        }
}
