package dev.reflux.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputSignal
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.RefluxColors
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * The glow around a picture that has focus is one soft gradient (B-219), not a few separate rings: sampled outwards from the white ring on a flat
 * background, its light only ever falls, and never by more than a step or two of the display's 256 levels at once.
 */
@OptIn(ExperimentalTestApi::class)
class FocusGlowTest {
    /** The luminance of the page at [x], [y] of a frame in which a control on a television has focus by a controller. */
    private fun glowAlong(density: Float, width: Int, height: Int): List<Float> {
        var levels = emptyList<Float>()
        component(FakePlatform(television = true), width = width, height = height, density = density, content = { app ->
            val focus = remember { FocusRequester() }
            SideEffect { focus.requestFocus() }
            Box(Modifier.fillMaxSize().background(RefluxColors.background).testTag("frame"), contentAlignment = Alignment.Center) {
                Pressable({}, Modifier.focusRequester(focus).size(120.dp, 56.dp), shape = Shapes.medium, lift = 0f, picture = true) { _, _ -> Box(Modifier.fillMaxSize().background(Color.Black)) }
            }
        }) { app ->
            runOnIdle { app.onSignal(InputSignal.GamepadButtonPress(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX)) }
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
            save("glow-$density")
            val map = onNodeWithTag("frame").captureToImage().toPixelMap()
            val y = map.height / 2
            // From the control's right edge outwards, to the frame's.
            val edge = map.width / 2 + (60 * density).toInt()
            levels = (edge until map.width).map { x -> map[x, y].let { (it.red + it.green + it.blue) / 3f } }
        }
        return levels
    }

    private fun smooth(density: Float, largestStep: Float) {
        val levels = glowAlong(density, 400, 240)
                // Past the white ring (the first bright run), the light falls.
        val ring = levels.indexOfLast { it > 0.7f }
        val after = levels.drop(ring + 1).map { it * 255f }
        // The ring's own soft edge is not the glow: it begins at its brightest.
        val glow = after.drop(after.take(8).indices.maxBy { after[it] })
        val rises = glow.zipWithNext().count { (a, b) -> b > a + 0.6f }
        val biggest = glow.zipWithNext().maxOf { (a, b) -> abs(b - a) }
        println("GLOW at $density: ${glow.take(40).joinToString(" ") { "%.1f".format(it) }} | rises $rises biggest step %.2f".format(biggest))
        assertTrue(rises == 0, "the glow only falls ($rises rises)")
        assertTrue(biggest <= largestStep + 0.01f, "no step of more than $largestStep levels: it is $biggest")
    }

    @Test
    fun onATelevisionTheGlowFallsInNoSteps() = smooth(2f, largestStep = 3f)

    @Test
    fun onADesktopToo() = smooth(1f, largestStep = 4f)
}
