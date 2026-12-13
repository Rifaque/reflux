package dev.reflux.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.InputModality
import dev.reflux.design.AdaptiveLayout
import dev.reflux.ui.screens.artworkScrims
import dev.reflux.ui.theme.LocalLayout
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

/** A television's shade over artwork is laid on in one pass (B-200), and looks as it does everywhere else. */
@OptIn(ExperimentalTestApi::class)
class ArtworkShadeTest {
    private val width = 963
    private val height = 343

    private fun shade(television: Boolean, start: Float, travel: Float): List<Color> {
        var seen = emptyList<Color>()
        val layout = AdaptiveLayout.profile(1280f, 800f, television, InputModality.DIRECTIONAL)
        runDesktopComposeUiTest(width, height) {
            setContent {
                CompositionLocalProvider(LocalLayout provides layout) {
                    // As bright as artwork gets: every difference of the shade is seen at its largest.
                    Box(Modifier.fillMaxSize().background(Color.White)) {
                        Box(Modifier.size(width.dp, height.dp).artworkScrims({ Color(0xFF120C14) }, left = 0.9f, right = 0f, start = start.dp, travel = { travel }))
                    }
                }
            }
            waitForIdle()
            val pixels = onRoot().captureToImage().toPixelMap()
            seen = (0 until height).flatMap { y -> (0 until width).map { x -> pixels[x, y] } }
        }
        return seen
    }

    private fun largestDifference(start: Float, travel: Float, from: Int = 0): Pair<Float, Int> {
        val plain = shade(false, start, travel)
        val kept = shade(true, start, travel)
        return plain.indices.filter { it % width >= from }.map { i ->
            maxOf(abs(plain[i].red - kept[i].red), abs(plain[i].green - kept[i].green), abs(plain[i].blue - kept[i].blue)) * 255 to i
        }.maxBy { it.first }
    }

    @Test
    fun itLooksAsItDoesEverywhereElse() {
        for (start in listOf(0f, 72f)) {
            val (levels, at) = largestDifference(start, 0f)
            assertTrue(levels <= 6f, "start $start: $levels levels at ${at % width}, ${at / width}")
        }
    }

    /** While the navigation opens, the shade stays under the words that move with it: as dark there as it is elsewhere, and more. */
    @Test
    fun itGoesWithTheWordsAsTheNavigationOpens() {
        val moved = shade(true, 72f, 150f)
        val plain = shade(false, 72f, 150f)
        for (y in listOf(120, 200, 300)) for (x in 222 until 600 step 20) {
            val difference = (moved[y * width + x].green - plain[y * width + x].green) * 255
            assertTrue(difference < 20f, "at $x, $y it is $difference levels brighter")
        }
    }
}
