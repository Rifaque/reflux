package dev.reflux.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.reflux.ui.theme.States
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * A soft light around [shape], a picture's, fading outwards from the focus ring. Drawn outside the control's own bounds.
 *
 * It is one gradient, not a few rings (B-219): the light is made of bands a pixel wide, so that what each band differs from
 * the next by is no more than a level or two of the display's own 256, and its strength follows a smooth S-curve
 * (zero slope at the ring and again at the far edge), so neither end shows an edge.
 *
 * The bands are drawn once, into a picture that is kept ([GlowPictures]); a frame only lays that picture down with its [strength].
 * Drawn anew in every frame, the 32 outlines took a television's graphics longer than the whole rest of the page (B-221).
 */
@Composable
internal fun Modifier.focusGlow(shape: Shape, strength: State<Float>, inset: Dp = 0.dp): Modifier {
    // Only its beginning and its end change what is composed; between them a frame redraws and nothing else.
    val lit by remember(strength) { derivedStateOf { strength.value > 0f } }
    return if (!lit) this else drawWithCache {
        val bands = GlowBands(this, inset)
        val color = States.layer(GLOW_PEAK)
        val outline = shape.createOutline(size, layoutDirection, this)
        val rounded = outline.rounded()
        val picture = rounded?.takeIf { it.hasOneCorner() }?.let {
            GlowPictures.of(IntSize(size.width.roundToInt(), size.height.roundToInt()), it.topLeftCornerRadius, bands, color, density)
        }
        if (picture != null) {
            val corner = Offset(-bands.margin.toFloat(), -bands.margin.toFloat())
            onDrawBehind { drawImage(picture, corner, alpha = strength.value) }
        } else {
            // A shape of another kind, or one too large to be worth keeping: as it is, band by band.
            val outlines = List(bands.count) { index ->
                val spread = bands.spread(index)
                if (rounded != null) Outline.Rounded(rounded.grown(spread)) to 0f
                else shape.createOutline(Size(size.width + spread * 2, size.height + spread * 2), layoutDirection, this) to spread
            }
            onDrawBehind {
                outlines.forEachIndexed { index, (band, by) ->
                    translate(-by, -by) { drawOutline(band, color, alpha = strength.value * bands.share(index), style = Stroke(bands.width)) }
                }
            }
        }
    }
}

/** The glow's bands at one density: how wide, how many, how far out each lies and its share of the light. */
internal class GlowBands(density: Density, inset: Dp) {
    val width: Float
    val count: Int
    private val start: Float

    init {
        with(density) {
            width = maxOf(1f, GLOW_REACH.toPx() / GLOW_BANDS_MAX)
            count = (GLOW_REACH.toPx() / width).toInt().coerceAtLeast(1)
            start = (RING_GAP + RING_WIDTH - inset).toPx()
        }
    }

    /** Whole pixels from the control's edge to where the light has ended. */
    val margin: Int = ceil(start + count * width).toInt().coerceAtLeast(0) + 1

    fun spread(index: Int): Float = start + index * width + width / 2

    fun share(index: Int): Float {
        val along = (index + 0.5f) / count
        return 1f - along * along * (3f - 2f * along)
    }

    override fun equals(other: Any?) = other is GlowBands && other.width == width && other.count == count && other.start == start

    override fun hashCode() = (width.hashCode() * 31 + count) * 31 + start.hashCode()
}

/**
 * The glows drawn lately, by size, corner and light: the cards of a row share one, and focus coming back finds it. Bounded by the
 * pixels they hold, the longest unused going first.
 */
internal object GlowPictures {
    /** Together about a television's screen: 8 MB. */
    private const val KEPT_PIXELS = 2_100_000

    /** One larger than this is drawn as it is: nothing on a television is, and what a large window needs its graphics can draw. */
    private const val LARGEST_PIXELS = 1_000_000

    private data class Key(val size: IntSize, val corner: CornerRadius, val bands: GlowBands, val color: Color, val density: Float)

    private val kept = LinkedHashMap<Key, ImageBitmap>()

    /** How many were drawn, for the test that holds a row of cards to one. */
    internal var drawn = 0
        private set

    fun of(size: IntSize, corner: CornerRadius, bands: GlowBands, color: Color, density: Float): ImageBitmap? {
        val width = size.width + bands.margin * 2
        val height = size.height + bands.margin * 2
        if (size.width <= 0 || size.height <= 0 || width.toLong() * height > LARGEST_PIXELS) return null
        val key = Key(size, corner, bands, color, density)
        // Taken out and put back: the last is the one used most recently.
        val picture = kept.remove(key) ?: draw(size, corner, bands, color, density)
        kept[key] = picture
        while (kept.size > 1 && kept.values.sumOf { it.width * it.height } > KEPT_PIXELS) kept.remove(kept.keys.first())
        return picture
    }

    /**
     * The bands round a control of [size]. They are drawn round the smallest control with the same corners, and that is taken apart into
     * its corners, whole, and one row and one column between them, repeated: to the pixel what drawing them round the control itself
     * gives, without a processor drawing outlines as large as a card.
     */
    private fun draw(size: IntSize, corner: CornerRadius, bands: GlowBands, color: Color, density: Float): ImageBitmap {
        drawn++
        val margin = bands.margin
        val small = IntSize(minOf(size.width, ceil(corner.x).toInt() * 2 + 3), minOf(size.height, ceil(corner.y).toInt() * 2 + 3))
        val pattern = ImageBitmap(small.width + margin * 2, small.height + margin * 2)
        paint(pattern, density) {
            translate(margin.toFloat(), margin.toFloat()) {
                val shape = RoundRect(Rect(0f, 0f, small.width.toFloat(), small.height.toFloat()), corner)
                repeat(bands.count) { index -> drawOutline(Outline.Rounded(shape.grown(bands.spread(index))), color, alpha = bands.share(index), style = Stroke(bands.width)) }
            }
        }
        if (small == size) return pattern.also { it.prepareToDraw() }
        val picture = ImageBitmap(size.width + margin * 2, size.height + margin * 2)
        val across = pieces(pattern.width, picture.width)
        val down = pieces(pattern.height, picture.height)
        paint(picture, density) {
            for (row in down) for (column in across) {
                drawImage(
                    pattern, IntOffset(column.from, row.from), IntSize(column.length, row.length), IntOffset(column.to, row.to), IntSize(column.reach, row.reach),
                    filterQuality = FilterQuality.None,
                )
            }
        }
        return picture.also { it.prepareToDraw() }
    }

    private class Piece(val from: Int, val length: Int, val to: Int, val reach: Int)

    /** The first half as it is, its middle pixel as often as it takes, and the rest as it is. */
    private fun pieces(pattern: Int, picture: Int): List<Piece> {
        if (pattern == picture) return listOf(Piece(0, pattern, 0, picture))
        val first = pattern / 2
        val last = pattern - first - 1
        return listOf(Piece(0, first, 0, first), Piece(first, 1, first, picture - first - last), Piece(first + 1, last, picture - last, last))
    }

    private fun paint(on: ImageBitmap, density: Float, block: DrawScope.() -> Unit) =
        CanvasDrawScope().draw(Density(density), LayoutDirection.Ltr, Canvas(on), Size(on.width.toFloat(), on.height.toFloat()), block)
}

private fun RoundRect.hasOneCorner() = topLeftCornerRadius == topRightCornerRadius && topLeftCornerRadius == bottomLeftCornerRadius && topLeftCornerRadius == bottomRightCornerRadius

/** This outline as a rectangle with corners, where it is one. */
internal fun Outline.rounded(): RoundRect? = (this as? Outline.Rounded)?.roundRect ?: (this as? Outline.Rectangle)?.rect?.let { RoundRect(it) }

/** The shape grown by [by] all round (or shrunk, below zero), corners included: what is drawn there stays parallel to it and leaves no gap. */
internal fun RoundRect.grown(by: Float): RoundRect {
    fun CornerRadius.grown() = if (x <= 0f && y <= 0f) this else CornerRadius((x + by).coerceAtLeast(0f), (y + by).coerceAtLeast(0f))
    return RoundRect(left - by, top - by, right + by, bottom + by, topLeftCornerRadius.grown(), topRightCornerRadius.grown(), bottomRightCornerRadius.grown(), bottomLeftCornerRadius.grown())
}
