package dev.reflux.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputModality
import dev.reflux.core.input.InputSignal
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.FocusRingProbe
import dev.reflux.ui.components.FocusRingReach
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.RING_GAP
import dev.reflux.ui.components.Tab
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import java.io.File
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** How focus looks (B-356), how large things are for a controller (B-357), and the way back at the head of a page (B-358). */
@OptIn(ExperimentalTestApi::class)
class FocusLookTest {
    private fun DesktopComposeUiTest.controller(app: AppState, button: GamepadButton = GamepadButton.DPAD_DOWN) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
        mainClock.advanceTimeBy(600)
        waitForIdle()
    }

    private fun DesktopComposeUiTest.modality(app: AppState, signal: InputSignal, expected: InputModality) {
        runOnIdle { app.onSignal(signal) }
        mainClock.advanceTimeBy(600)
        waitForIdle()
        assertEquals(expected, app.input.modality)
    }

    private val gamepad = InputSignal.GamepadButtonPress(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX)

    /** How light the middle of the control's left part is, where it has no words. */
    private fun PixelMap.light(x: Int, y: Int) = this[x, y].let { (it.red + it.green + it.blue) / 3f }

    /** A control in the middle of a black page: its surface at rest, under a pointer, and with a controller's focus while the pointer still rests on it. */
    private fun surfaces(name: String, content: @androidx.compose.runtime.Composable (Modifier) -> Unit): Triple<Float, Float, Float> {
        var found = Triple(0f, 0f, 0f)
        component(width = 400, height = 200, content = {
            val focus = remember { FocusRequester() }
            SideEffect { focus.requestFocus() }
            Box(Modifier.fillMaxSize().background(Color.Black).testTag("frame"), contentAlignment = Alignment.Center) { content(Modifier.focusRequester(focus).testTag("control")) }
        }) { app ->
            fun surface(): Float {
                val at = onNodeWithTag("control").fetchSemanticsNode().boundsInRoot
                return captureToImage().toPixelMap().light((at.left + 9).toInt(), at.center.y.toInt())
            }
            modality(app, InputSignal.PointerClick, InputModality.POINTER)
            val rest = surface()
            onNodeWithTag("control").performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(600)
            waitForIdle()
            val pointed = surface()
            modality(app, gamepad, InputModality.DIRECTIONAL)
            found = Triple(rest, pointed, surface())
            save("focus-look-$name")
        }
        return found
    }

    /** The ring is what focus is shown by: a pointer's light is not under it, also while the pointer still rests on the control. */
    @Test
    fun focusHasTheRingAndOnlyAPointerLightsTheSurface() {
        val kinds: Map<String, @androidx.compose.runtime.Composable (Modifier) -> Unit> = mapOf(
            "glass" to { Button("Settings", {}, it) },
            "quiet" to { Button("Settings", {}, it, style = ButtonStyle.QUIET) },
            "tab" to { Tab("Settings", selected = false, it) {} },
        )
        for ((name, control) in kinds) {
            val (rest, pointed, focused) = surfaces(name, control)
            assertTrue(pointed > rest + 0.02f, "$name: a pointer lights it ($rest, $pointed)")
            assertEquals(rest, focused, 0.012f, "$name: focus leaves its surface as it is at rest")
        }
    }

    /** The same for every control there is: a surface is lit by what is pointed at, never by what is merely active. */
    @Test
    fun noScreenLightsASurfaceForFocus() {
        val lit = Regex("""(States\.layer|RefluxColors\.\w+\.copy).*if \(active|if \(active\b.*(States\.layer|StateLayers\.)""")
        val root = File("src/commonMain/kotlin")
        assertTrue(root.isDirectory, "run from the module's folder")
        val found = root.walk().filter { it.extension == "kt" }.flatMap { file ->
            file.readLines().withIndex().filter { (_, line) -> lit.containsMatchIn(line) && ".background" in line }.map { "${file.name}:${it.index + 1}: ${it.value.trim()}" }
        }.toList()
        assertTrue(found.isEmpty(), "lit for focus as well as for a pointer:\n" + found.joinToString("\n"))
    }

    /** The sliver between a control and its ring is as wide round its corners as along its sides, whatever its shape. */
    @Test
    fun theRingFollowsTheShapeOfItsControl() {
        val density = 4f
        val shapes: List<Triple<String, Shape, Float>> = listOf(
            Triple("small", Shapes.small, 8f), Triple("medium", Shapes.medium, 12f), Triple("large", Shapes.large, 16f),
            Triple("round", androidx.compose.foundation.shape.CircleShape, 28f),
        )
        for ((name, shape, radius) in shapes) {
            FocusRingProbe.color = Color.Magenta
            try {
                component(width = 200, height = 120, density = density, content = {
                    val focus = remember { FocusRequester() }
                    SideEffect { focus.requestFocus() }
                    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                        Pressable({}, Modifier.focusRequester(focus).size(100.dp, 56.dp), shape = shape, lift = 0f) { _, _ -> Box(Modifier.fillMaxSize().background(Color.White)) }
                    }
                }) { app ->
                    modality(app, gamepad, InputModality.DIRECTIONAL)
                    val map = captureToImage().toPixelMap()
                    // Outwards from the centre of the bottom right corner's circle: how far past the control's edge the ring begins.
                    val from = Offset((100 + 50 - radius) * density, (60 + 28 - radius) * density)
                    fun gap(degrees: Double): Float {
                        val angle = Math.toRadians(degrees)
                        var at = radius * density
                        while (at < (radius + 12) * density) {
                            val c = map[(from.x + cos(angle) * at).toInt(), (from.y + sin(angle) * at).toInt()]
                            if (c.red > 0.5f && c.blue > 0.5f && c.green < 0.2f) return at / density - radius
                            at += 0.25f
                        }
                        error("$name: no ring at $degrees degrees")
                    }
                    for (degrees in listOf(0.0, 22.5, 45.0, 67.5, 90.0)) {
                        assertTrue(abs(gap(degrees) - RING_GAP.value) <= 0.5f, "$name at $degrees degrees: ${gap(degrees)} dp from the control, ${RING_GAP.value} along its sides")
                    }
                }
            } finally {
                FocusRingProbe.color = null
            }
        }
    }

    private fun DesktopComposeUiTest.row(name: String): androidx.compose.ui.geometry.Rect =
        onAllNodes(hasContentDescription(name)).fetchSemanticsNodes().firstOrNull()?.boundsInRoot
            ?: onAllNodesWithText(name).fetchSemanticsNodes().first { n -> n.config.getOrNull(SemanticsProperties.Role) != null }.boundsInRoot

    /** A destination beside its name is a step taller for a controller, not half as tall again; the icons alone keep their larger row. */
    @Test
    fun theSidebarIsAStepLargerForAController() = screen(populated()) { app ->
        awaitText("Recently Added")
        modality(app, InputSignal.PointerClick, InputModality.POINTER)
        assertEquals(36f, row("Movies").height, 0.5f)
        controller(app)
        assertEquals(44f, row("Movies").height, 0.5f)
        save("sidebar-controller-open")
        runOnIdle { app.toggleNavigationCollapsed() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        assertEquals(56f, row("Movies").height, 0.5f)
        save("sidebar-controller-shrunk")
        modality(app, InputSignal.PointerClick, InputModality.POINTER)
        assertEquals(36f, row("Movies").height, 0.5f, "a pointer's rows are one height either way")
    }

    /** The way back has its whole ring well inside the window on the pages that have one, and a target of 44 dp. */
    @Test
    fun theWayBackStandsClearOfTheWindowsEdge() {
        val pages: Map<String, (AppState) -> Unit> = mapOf(
            "film" to { it.navigator.open(Destination.Details(it.library.movies().first { film -> film.item.title == "Heat" }.item.id)) },
            "show" to { it.navigator.open(Destination.Details(it.library.shows().first { show -> show.item.title == "Breaking Bad" }.item.id)) },
            "settings" to { it.navigator.open(Destination.SettingsPage(dev.reflux.ui.state.SettingsCategory.entries.first())) },
        )
        for (size in listOf(ReviewSize.DESKTOP, ReviewSize.SMALL_TABLET)) for ((name, page) in pages) screen(populated(), width = size.width, height = size.height) { app ->
            awaitText("Recently Added")
            runOnIdle { page(app) }
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            for (move in List(14) { GamepadButton.DPAD_UP } + List(6) { GamepadButton.DPAD_LEFT }) {
                if (onAllNodes(isFocused() and hasContentDescription("Back")).fetchSemanticsNodes().isNotEmpty()) break
                controller(app, move)
            }
            val back = onAllNodes(isFocused() and hasContentDescription("Back")).fetchSemanticsNodes().singleOrNull()?.boundsInRoot
                ?: error("${size.name} $name: focus reaches the way back")
            save("back-${size.name.lowercase()}-$name")
            assertTrue(back.height >= 44f, "${size.name} $name: its target is ${back.height}")
            // What is drawn is 40 dp in the middle of the target.
            val ring = back.center.y - 20f - FocusRingReach.value
            assertTrue(ring >= 6f, "${size.name} $name: its ring is $ring dp from the window's edge")
        }
    }

    /** Changing between a pointer and a controller leaves nothing of the one under the other. */
    @Test
    fun nothingOfOneInputIsLeftUnderAnother() = component(width = 400, height = 200, content = {
        val focus = remember { FocusRequester() }
        SideEffect { focus.requestFocus() }
        Box(Modifier.fillMaxSize().background(RefluxColors.background), contentAlignment = Alignment.Center) { Button("Settings", {}, Modifier.focusRequester(focus).testTag("control"), style = ButtonStyle.QUIET) }
    }) { app ->
        FocusRingProbe.color = Color.Magenta
        try {
            fun ringed(): Boolean = captureToImage().toPixelMap().let { map -> (0 until map.width).any { x -> map[x, map.height / 2].let { it.red > 0.5f && it.blue > 0.5f && it.green < 0.2f } } }
            repeat(3) {
                modality(app, gamepad, InputModality.DIRECTIONAL)
                assertTrue(ringed(), "a controller's focus has its ring")
                modality(app, InputSignal.PointerClick, InputModality.POINTER)
                assertTrue(!ringed(), "a pointer leaves no ring")
                modality(app, InputSignal.Touch, InputModality.TOUCH)
                assertTrue(!ringed(), "nor does a finger")
            }
        } finally {
            FocusRingProbe.color = null
        }
    }
}
