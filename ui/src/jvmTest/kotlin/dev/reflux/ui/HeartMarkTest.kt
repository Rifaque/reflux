package dev.reflux.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.HeartMark
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The heart over a card is one round mark on any screen: its icon in the middle, and the light under a pointer all over it (B-380). */
@OptIn(ExperimentalTestApi::class)
class HeartMarkTest {
    @Test
    fun itsPartsShareOneMiddle() {
        val wrong = mutableListOf<String>()
        for (density in listOf(1f, 1.25f, 1.5f, 1.75f, 2f)) for (on in listOf(false, true)) component(width = 120, height = 120, density = density, content = {
            Box(Modifier.fillMaxSize().background(Color.White).testTag("page")) { HeartMark(on, {}, Modifier.padding(40.dp)) }
        }) {
            for (pointed in listOf(false, true)) {
                if (pointed) {
                    onNodeWithTag("page").performMouseInput { moveTo(androidx.compose.ui.geometry.Offset(51 * density, 51 * density)) }
                    mainClock.advanceTimeBy(100)
                    waitForIdle()
                }
                val map = onNodeWithTag("page").captureToImage().toPixelMap()
                // The pointer's label may stand above the mark: only the mark's own surroundings are looked at.
                save("heartmark-$density-$on-$pointed")
                val near = (37 * density).toInt()..(65 * density).toInt()
                val disc = near.flatMap { y -> near.filter { x -> map[x, y].luminance() < 0.5f }.map { it to y } }
                val (left, right) = disc.minOf { it.first } to disc.maxOf { it.first }
                val (top, bottom) = disc.minOf { it.second } to disc.maxOf { it.second }
                val (cx, cy) = (left + right) / 2f to (top + bottom) / 2f
                val radius = (right - left + 1) / 2f
                val icon = near.flatMap { y -> near.filter { x -> (x - cx) * (x - cx) + (y - cy) * (y - cy) < radius * radius * 0.6f && map[x, y].luminance() > 0.45f }.map { it to y } }
                val x = (icon.minOf { it.first } + icon.maxOf { it.first }) / 2f - cx
                val y = (icon.minOf { it.second } + icon.maxOf { it.second }) / 2f - cy
                val case = "at $density, ${if (on) "a favorite" else "none"}, ${if (pointed) "pointed at" else "at rest"}"
                if (abs(x) > 0.5f || abs(y) > 0.5f) wrong += "$case: the icon is $x, $y from the middle"
                // One tone all over: the same just inside the edge as further in, on every side.
                val edge = radius - 2f
                val tones = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1).map { (dx, dy) -> map[(cx + dx * edge).toInt(), (cy + dy * edge).toInt()].luminance() }
                if (tones.max() - tones.min() > 0.004f) wrong += "$case: its edge has the tones $tones (disc $left..$right, $top..$bottom)"
                if (pointed) assertTrue(tones.max() > 0.03f || tones.min() > 0.0f, "$case: it is lit")
            }
        }
        assertEquals(emptyList(), wrong)
    }
}
