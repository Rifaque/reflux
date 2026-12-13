package dev.reflux.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.ui.components.LocalArtworkLoader
import dev.reflux.ui.screens.Portrait
import dev.reflux.ui.state.ArtworkLoader
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

/** DETAIL-03: a portrait of any shape keeps its face, and without one there are initials. */
@OptIn(ExperimentalTestApi::class)
class PortraitTest {
    /** A picture whose four corners and upper middle are marked, so what was cut can be seen. */
    private fun picture(width: Int, height: Int) = ImageBitmap(width, height).also { image ->
        val canvas = Canvas(image)
        fun fill(color: Color, area: Rect) = canvas.drawRect(area, Paint().apply { this.color = color })
        val w = width.toFloat()
        val h = height.toFloat()
        fill(Color.Gray, Rect(0f, 0f, w, h))
        fill(Color.Red, Rect(0f, 0f, w * .1f, h * .1f))
        fill(Color.Blue, Rect(w * .9f, h * .9f, w, h))
        fill(Color.Green, Rect(w * .45f, h * .3f, w * .55f, h * .4f))
    }

    private val pictures = mapOf("poster" to (200 to 300), "square" to (300 to 300), "wide" to (480 to 270), "tall" to (200 to 600)).mapValues { (_, size) -> picture(size.first, size.second) }

    private val loader = object : ArtworkLoader {
        override fun cached(locator: ArtworkLocator, widthPx: Int): ImageBitmap? = pictures[(locator as ArtworkLocator.Remote).url]
        override suspend fun load(locator: ArtworkLocator, widthPx: Int): ImageBitmap? = cached(locator, widthPx)
    }

    private fun near(a: Color, b: Color) = abs(a.red - b.red) < .1f && abs(a.green - b.green) < .1f && abs(a.blue - b.blue) < .1f

    @Test
    fun everyShapeKeepsTheUpperMiddleAndAPosterIsUncut() = component(width = 700, height = 220, content = {
        CompositionLocalProvider(LocalArtworkLoader provides loader) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (shape in pictures.keys) Portrait("Ada Lovelace", ArtworkLocator.Remote(shape), Modifier.testTag(shape))
                Portrait("Ada Lovelace", null, Modifier.testTag("none"))
                Portrait("Grace Hopper", ArtworkLocator.Remote("broken"), Modifier.testTag("broken"))
            }
        }
    }) {
        save("portraits")
        fun seen(tag: String): Set<Color> {
            // Drawn off the tree's semantics: found by the size each has.
            val pixels = onNodeWithTag(tag, useUnmergedTree = true).captureToImage().toPixelMap()
            return buildSet { for (x in 0 until pixels.width step 2) for (y in 0 until pixels.height step 2) add(pixels[x, y]) }
        }
        for (shape in pictures.keys) assertTrue(seen(shape).any { near(it, Color.Green) }, "the upper middle of a $shape picture is there")
        val whole = seen("poster")
        assertTrue(whole.any { near(it, Color.Red) } && whole.any { near(it, Color.Blue) }, "a picture of two to three is not cut")
        for (tag in listOf("none", "broken")) assertTrue(seen(tag).any { it.red > .5f && near(it, Color(it.red, it.red, it.red)) }, "$tag: initials, not an empty frame")
    }
}
