package dev.reflux.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.ui.components.ButtonCap
import dev.reflux.ui.components.KeyCap
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * The controller's face buttons as Reflux draws them: in the hint bar ([KeyCap]) and on the keys of the Reflux keyboard
 * ([ButtonCap]). Measured from the pixels, not the font's metrics: where the visible mark sits in its circle (B-128), and how
 * much of the circle it fills (B-129).
 */
@OptIn(ExperimentalTestApi::class)
class ControllerGlyphTest {
    private val faces = listOf(GamepadButton.FACE_SOUTH, GamepadButton.FACE_EAST, GamepadButton.FACE_WEST, GamepadButton.FACE_NORTH)

    /** A mark's visible bounds inside the circle of [tag], relative to the circle: its centre's offset and its height, in px. */
    data class Ink(val dx: Float, val dy: Float, val height: Int, val diameter: Int)

    private fun measure(density: Float, cap: @androidx.compose.runtime.Composable (GamepadButton, ControllerFamily) -> Unit): Map<Pair<ControllerFamily, GamepadButton>, Ink> {
        val found = mutableMapOf<Pair<ControllerFamily, GamepadButton>, Ink>()
        runDesktopComposeUiTest(800, 400) {
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(density)) {
                    Column(Modifier.background(Color.Black).padding(8.dp)) {
                        for (family in listOf(ControllerFamily.XBOX, ControllerFamily.PLAYSTATION)) {
                            Row {
                                for (button in faces) {
                                    Box(Modifier.padding(6.dp).testTag("${family.name}:${button.name}")) { cap(button, family) }
                                }
                            }
                        }
                    }
                }
            }
            waitForIdle()
            val pixels = captureToImage().toPixelMap()
            for (family in listOf(ControllerFamily.XBOX, ControllerFamily.PLAYSTATION)) for (button in faces) {
                val bounds = onNodeWithTag("${family.name}:${button.name}").fetchSemanticsNode().boundsInRoot
                val cx = (bounds.left + bounds.right) / 2f
                val cy = (bounds.top + bounds.bottom) / 2f
                val diameter = minOf(bounds.width, bounds.height)
                // The mark: bright pixels well inside the circle's outline.
                val inner = diameter / 2f * 0.7f
                var top = Int.MAX_VALUE; var bottom = -1; var left = Int.MAX_VALUE; var right = -1
                for (y in bounds.top.toInt() until bounds.bottom.toInt()) for (x in bounds.left.toInt() until bounds.right.toInt()) {
                    // A disc, not a square: a square's corners reach the circle's own outline.
                    val ox = x + 0.5f - cx; val oy = y + 0.5f - cy
                    if (ox * ox + oy * oy > inner * inner) continue
                    val c = pixels[x, y]
                    // Visible ink, anti-aliased edges included: a stricter cut sees only fragments of a 9 sp letter at
                    // density 1 (Liberation Sans on Linux CI measured 2 to 3 of its rows), so its centre and height
                    // would be those of a fragment, not of the letter a person sees.
                    if ((c.red + c.green + c.blue) / 3f < 0.35f) continue
                    top = minOf(top, y); bottom = maxOf(bottom, y); left = minOf(left, x); right = maxOf(right, x)
                }
                check(bottom >= 0) { "no mark drawn for $family $button" }
                found[family to button] = Ink((left + right + 1) / 2f - cx, (top + bottom + 1) / 2f - cy, bottom - top + 1, diameter.toInt())
            }
        }
        return found
    }

    private fun report(name: String, ink: Map<Pair<ControllerFamily, GamepadButton>, Ink>) =
        ink.entries.joinToString("\n") { (key, value) -> "$name ${key.first} ${key.second}: dx=${value.dx} dy=${value.dy} h=${value.height}/${value.diameter}" }.also(::println)

    @Test
    fun theHintBarsMarksAreCentredInTheirCircles() {
        val all = listOf(1f, 2f).associateWith { density -> measure(density) { button, family -> KeyCap(button, family, null) } }
        val text = all.entries.joinToString("\n") { (density, ink) -> report("hint bar @$density", ink) }
        for ((density, ink) in all) {
            // Within a pixel of the centre, horizontally and vertically, at either density (B-128).
            for ((key, value) in ink) {
                assertTrue(abs(value.dx) <= 1f * density && abs(value.dy) <= 1f * density, "${key.first} ${key.second} off centre @$density\n$text")
            }
        }
    }

    @Test
    fun theKeyboardsMarksAreCentredAndInProportionToTheirCircles() {
        val all = listOf(1f, 2f).associateWith { density -> measure(density) { button, family -> ButtonCap(button, family, ink = Color.White) } }
        val text = all.entries.joinToString("\n") { (density, ink) -> report("keyboard @$density", ink) }
        for ((density, ink) in all) {
            for ((key, value) in ink) {
                assertTrue(abs(value.dx) <= 1f * density && abs(value.dy) <= 1f * density, "${key.first} ${key.second} off centre @$density\n$text")
                // As in the hint bar, whose proportion is the reference (B-129): the mark at most half its circle's height.
                val share = value.height.toFloat() / value.diameter
                assertTrue(share in 0.3f..0.52f, "${key.first} ${key.second} fills $share of its circle @$density\n$text")
            }
        }
    }

    // B-129: the keys' own glyphs ------------------------------------------------------------------------------------------

    private fun androidx.compose.ui.test.DesktopComposeUiTest.openSearch(app: dev.reflux.ui.state.AppState) {
        awaitText("Recently Added")
        runOnIdle { app.onSignal(dev.reflux.core.input.InputSignal.GamepadButtonPress(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX)) }
        runOnIdle { app.go(dev.reflux.ui.state.Destination.Search) }
        await("the field") { onAllNodes(androidx.compose.ui.test.hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        await("the field has focus") { app.textInputActive }
        runOnIdle { app.onGamepadButton(GamepadButton.FACE_SOUTH, ControllerFamily.XBOX) }
        await("the keyboard") { app.keyboard != null }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
    }

    /** The visible height of what key [name] says, as a share of the key's height. */
    private fun androidx.compose.ui.test.DesktopComposeUiTest.share(name: String): Float {
        val pixels = captureToImage().toPixelMap()
        val bounds = onNodeWithTag("key:$name").fetchSemanticsNode().boundsInRoot
        var top = Int.MAX_VALUE; var bottom = -1
        for (y in (bounds.top + 2).toInt() until (bounds.bottom - 2).toInt()) for (x in (bounds.left + 2).toInt() until (bounds.right - 2).toInt()) {
            val c = pixels[x, y]
            if ((c.red + c.green + c.blue) / 3f < 0.6f) continue
            top = minOf(top, y); bottom = maxOf(bottom, y)
        }
        check(bottom >= 0) { "nothing drawn on key $name" }
        return (bottom - top + 1) / bounds.height
    }

    @Test
    fun theKeysGlyphsAreInProportionToTheKeysOnEveryFormFactor() {
        val seen = mutableListOf<String>()
        for ((name, platform, size) in listOf(Triple("desk", FakePlatform(), 1440 to 900), Triple("television", FakePlatform(television = true), 960 to 540), Triple("phone", FakePlatform(), 412 to 915))) {
            for (density in listOf(1f, 2f)) {
                screen(populated(), platform, width = size.first, height = size.second, density = density) { app ->
                    openSearch(app)
                    // Digits and capitals have the same visible height in the UI font; a digit stands for both. "0" is never the
                    // chosen key when the keyboard opens.
                    val digit = share("7")
                    seen += "$name @$density: a digit fills $digit of its key"
                    assertTrue(digit in 0.2f..0.3f, "$name @$density: a digit fills $digit of its key; all: $seen")
                }
            }
        }
        println(seen.joinToString(" | "))
    }
}
