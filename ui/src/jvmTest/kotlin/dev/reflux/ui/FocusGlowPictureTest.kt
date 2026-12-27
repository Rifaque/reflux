package dev.reflux.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.GlowBands
import dev.reflux.ui.components.GlowPictures
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The kept picture of a focus glow (B-221) is the glow its bands draw, and is made once for every control of one size. */
class FocusGlowPictureTest {
    private val light = Color.White.copy(alpha = 0.16f)

    /** The bands drawn round the control itself, as every frame did before the picture was kept. */
    private fun asDrawn(size: IntSize, corner: Float, bands: GlowBands, density: Float): ImageBitmap {
        val picture = ImageBitmap(size.width + bands.margin * 2, size.height + bands.margin * 2)
        CanvasDrawScope().draw(Density(density), LayoutDirection.Ltr, Canvas(picture), Size(picture.width.toFloat(), picture.height.toFloat())) {
            translate(bands.margin.toFloat(), bands.margin.toFloat()) {
                repeat(bands.count) { index ->
                    val by = bands.spread(index)
                    val radius = if (corner == 0f) CornerRadius.Zero else CornerRadius(corner + by)
                    drawOutline(Outline.Rounded(RoundRect(-by, -by, size.width + by, size.height + by, radius)), light, alpha = bands.share(index), style = Stroke(bands.width))
                }
            }
        }
        return picture
    }

    @Test
    fun theKeptPictureIsWhatTheBandsDraw() {
        for (density in listOf(1f, 1.5f, 2f, 2.625f)) {
            val bands = GlowBands(Density(density), 0.dp)
            val sizes = listOf(IntSize(232, 348) to 24f, IntSize(231, 81) to 40.5f, IntSize(56, 56) to 28f, IntSize(640, 97) to 0f, IntSize(30, 400) to 12f, IntSize(5, 5) to 2.5f)
            for ((size, corner) in sizes) {
                val kept = assertNotNull(GlowPictures.of(size, CornerRadius(corner), bands, light, density)).toPixelMap()
                val drawn = asDrawn(size, corner, bands, density).toPixelMap()
                assertEquals(drawn.width to drawn.height, kept.width to kept.height)
                var worst = 0f
                for (y in 0 until drawn.height) for (x in 0 until drawn.width) worst = maxOf(worst, abs(drawn[x, y].alpha - kept[x, y].alpha) * 255f)
                assertTrue(worst <= 1.01f, "$size, corner $corner at $density: $worst levels apart")
            }
        }
    }

    @Test
    fun oneIsMadeForEverySizeAndTheyAreBounded() {
        val bands = GlowBands(Density(2f), 0.dp)
        val color = Color.White.copy(alpha = 0.1234f)
        val before = GlowPictures.drawn
        repeat(20) { GlowPictures.of(IntSize(300, 450), CornerRadius(20f), bands, color, 2f) }
        assertEquals(before + 1, GlowPictures.drawn, "a row of cards shares one")
        // More than is kept: the first has gone and is made again, and what was used last is still there.
        repeat(12) { GlowPictures.of(IntSize(600 + it, 450), CornerRadius(20f), bands, color, 2f) }
        val after = GlowPictures.drawn
        GlowPictures.of(IntSize(611, 450), CornerRadius(20f), bands, color, 2f)
        assertEquals(after, GlowPictures.drawn)
        GlowPictures.of(IntSize(300, 450), CornerRadius(20f), bands, color, 2f)
        assertEquals(after + 1, GlowPictures.drawn)
        assertNull(GlowPictures.of(IntSize(3000, 1600), CornerRadius(20f), bands, color, 2f), "too large to be worth keeping")
    }
}
