package dev.reflux.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import dev.reflux.design.MaterialRole
import dev.reflux.ui.theme.GlassScene
import dev.reflux.ui.theme.LocalBackdropBlur
import dev.reflux.ui.theme.glass
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassTest {
    /** The middle of a sheet floating over a page of one [page] color. */
    private fun sheetOver(page: Color, blurs: Boolean): Color {
        var seen = Color.Unspecified
        runDesktopComposeUiTest(400, 300) {
            setContent {
                CompositionLocalProvider(LocalBackdropBlur provides blurs) {
                    GlassScene(
                        Modifier.fillMaxSize(),
                        overlay = { Box(Modifier.fillMaxSize(), Alignment.Center) { Box(Modifier.size(200.dp, 150.dp).glass(MaterialRole.MODAL)) } },
                    ) { Box(Modifier.fillMaxSize().background(page)) }
                }
            }
            waitForIdle()
            val pixels = onRoot().captureToImage().toPixelMap()
            seen = pixels[200, 150]
        }
        return seen
    }

    /** Every pixel of a sheet of one opaque [tint] over stripes, its edge and corners with it. */
    private fun opaqueSheet(tint: Color): List<Color> {
        var seen = emptyList<Color>()
        runDesktopComposeUiTest(400, 300) {
            setContent {
                CompositionLocalProvider(LocalBackdropBlur provides true) {
                    GlassScene(
                        Modifier.fillMaxSize(),
                        overlay = { Box(Modifier.fillMaxSize(), Alignment.Center) { Box(Modifier.size(200.dp, 150.dp).glass(MaterialRole.FLOATING, tint = tint)) } },
                    ) { Column(Modifier.fillMaxSize()) { repeat(10) { Box(Modifier.fillMaxWidth().height(30.dp).background(if (it % 2 == 0) Color.White else Color.Black)) } } }
                }
            }
            waitForIdle()
            val pixels = onRoot().captureToImage().toPixelMap()
            seen = (0 until 300).flatMap { y -> (0 until 400).map { x -> pixels[x, y] } }
        }
        return seen
    }

    /**
     * L6: an opaque tint is all that is seen of what is behind it, so nothing behind is drawn and blurred for it. The same
     * pixels as one that is not quite opaque has, to the last step of a channel, edge and shadow included; and a page that
     * moves behind does not draw it again, as it does glass.
     */
    @Test
    fun anOpaqueSheetLooksTheSameAndIsNotDrawnAgainForWhatIsBehind() {
        val blurred = opaqueSheet(Color(0.1f, 0.1f, 0.12f, 0.999f))
        val plain = opaqueSheet(Color(0.1f, 0.1f, 0.12f, 1f))
        val apart = plain.indices.filter { distance(plain[it], blurred[it]) > 3.5f / 255f }
        assertTrue(apart.isEmpty(), "${apart.size} pixels apart, the first at ${apart.firstOrNull()?.let { "${it % 400}, ${it / 400}: ${plain[it]} and ${blurred[it]}" }}")
        fun drawings(tint: Color?): Int {
            var drawn = 0
            runDesktopComposeUiTest(400, 300) {
                var page by mutableStateOf(0f)
                setContent {
                    CompositionLocalProvider(LocalBackdropBlur provides true) {
                        GlassScene(
                            Modifier.fillMaxSize(),
                            overlay = { Box(Modifier.size(200.dp, 150.dp).glass(MaterialRole.FLOATING, tint = tint).drawBehind { drawn++ }) },
                        ) { Box(Modifier.fillMaxSize().drawBehind { drawRect(Color(page, page, page)) }) }
                    }
                }
                waitForIdle()
                drawn = 0
                repeat(20) { step -> runOnIdle { page = step / 20f }; waitForIdle() }
            }
            return drawn
        }
        val glass = drawings(null)
        val flat = drawings(Color(0xFF1A1A1E))
        assertTrue(glass >= 15, "glass is drawn again as what is behind changes: $glass of 20")
        assertTrue(flat <= 2, "an opaque sheet is not: $flat of 20")
    }

    private fun distance(a: Color, b: Color) = abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue)

    @Test
    fun withoutBlurAPageDoesNotShowThroughASheet() {
        // Android before 12 (every Fire OS television) cannot blur: the sharp page showed through the tint.
        val overWhite = sheetOver(Color.White, blurs = false)
        val overBlack = sheetOver(Color.Black, blurs = false)
        assertTrue(distance(overWhite, overBlack) < 0.02f, "the sheet over white $overWhite and over black $overBlack should look the same")
    }

    @Test
    fun withBlurASheetStillTakesOnThePageBeneath() {
        // The frosted look is unchanged where blur exists: the page's light comes through, softened.
        assertTrue(distance(sheetOver(Color.White, blurs = true), sheetOver(Color.Black, blurs = true)) > 0.1f)
    }
}
