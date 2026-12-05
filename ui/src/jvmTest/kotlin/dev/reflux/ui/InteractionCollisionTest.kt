package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performMouseInput
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a control draws when it is hovered or focused stays where it belongs (RC 1 Part 2, H): inside its own target, and inside
 * what holds it, so it covers neither its neighbours nor the edge of the field or dock it sits in. Measured on the rendered
 * picture, since a ring is drawn, not laid out: the focus ring is the one pure white on these screens.
 */
@OptIn(ExperimentalTestApi::class)
class InteractionCollisionTest {
    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
    }

    /** The box around every pure white pixel within [around] (grown by [margin] px), or null where there is none. */
    private fun DesktopComposeUiTest.ringIn(around: Rect, margin: Float = 8f): Rect? {
        waitForIdle()
        val pixels = captureToImage().toPixelMap()
        var left = Int.MAX_VALUE; var top = Int.MAX_VALUE; var right = -1; var bottom = -1
        val x0 = (around.left - margin).toInt().coerceAtLeast(0); val x1 = (around.right + margin).toInt().coerceAtMost(pixels.width - 1)
        val y0 = (around.top - margin).toInt().coerceAtLeast(0); val y1 = (around.bottom + margin).toInt().coerceAtMost(pixels.height - 1)
        for (y in y0..y1) for (x in x0..x1) {
            val c = pixels[x, y]
            if (c.red > 0.96f && c.green > 0.96f && c.blue > 0.96f) {
                left = minOf(left, x); top = minOf(top, y); right = maxOf(right, x); bottom = maxOf(bottom, y)
            }
        }
        return if (right < 0) null else Rect(left.toFloat(), top.toFloat(), right + 1f, bottom + 1f)
    }

    private fun Rect.holds(inner: Rect, tolerance: Float = 1f) =
        inner.left >= left - tolerance && inner.top >= top - tolerance && inner.right <= right + tolerance && inner.bottom <= bottom + tolerance

    private fun DesktopComposeUiTest.bounds(description: String): Rect = onNodeWithContentDescription(description).fetchSemanticsNode().boundsInRoot

    @Test
    fun aControllersRingOnTheSearchFieldsButtonsStaysInsideTheField() = screen(populated(), FakePlatform(pointerKeyboard = true)) { app ->
        awaitText("Recently Added")
        runOnIdle { app.navigator.open(Destination.Search); app.searchQuery = "the" }
        await("the clear button") { saysAnywhere("Clear search") }
        val field = onNode(hasContentDescription("Search your library")).fetchSemanticsNode().boundsInRoot
        fun focusedName() = onAllNodes(isFocused()).fetchSemanticsNodes().firstOrNull()?.config?.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()
        // From the field, right reaches Clear and then the keyboard.
        for (name in listOf("Clear search", "On-screen keyboard")) {
            var presses = 0
            while (focusedName() != name && presses++ < 4) press(app, GamepadButton.DPAD_RIGHT)
            assertEquals(name, focusedName())
            mainClock.advanceTimeBy(500)
            val target = bounds(name)
            val ring = assertNotNullRing(ringIn(target), name)
            save("collision-search-" + name.substringAfterLast(' '))
            assertTrue(target.holds(ring), "$name's ring $ring stays inside its target $target")
            // The field's rim: a desk's search field is 64 dp tall around its line of text. The ring keeps inside it, top and bottom.
            val rimTop = field.center.y - 32f
            val rimBottom = field.center.y + 32f
            assertTrue(ring.top > rimTop && ring.bottom < rimBottom, "$name's ring $ring stays inside the field's rim ($rimTop to $rimBottom)")
        }
    }

    @Test
    fun theDocksButtonsKeepTheirLightInsideTheirTargetsByEveryInput() {
        val platform = FakePlatform(docksVideo = true)
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.play(app.library.movies().first { it.item.title == "Heat" }.item.id) }
            await("the player") { saysAnywhere("Timeline") }
            runOnIdle { app.playback!!.collapse() }
            await("the dock") { saysAnywhere("Stop playing") }
            val dock = SemanticsMatcher("the mini-player") { it.config.getOrNull(SemanticsProperties.PaneTitle) == "Mini player" }
            // A pointer: the lit disc under it is the dock button's own size, inside its target.
            onNode(hasContentDescription("Pause") and hasAnyAncestor(dock)).performMouseInput { moveTo(center) }
            waitForIdle()
            // A controller: the ring around Close stays inside its target, and so clear of the progress line and the dock's edge.
            repeat(12) { press(app, GamepadButton.DPAD_DOWN) }
            press(app, GamepadButton.DPAD_RIGHT)
            val focused = onNode(isFocused()).fetchSemanticsNode()
            val name = focused.config.getOrNull(SemanticsProperties.ContentDescription)?.single()
            assertTrue(name == "Stop playing" || name == "Pause", "a dock button has focus: $name")
            mainClock.advanceTimeBy(500)
            val ring = assertNotNullRing(ringIn(focused.boundsInRoot), name!!)
            save("collision-dock-controller")
            assertTrue(focused.boundsInRoot.holds(ring), "the ring $ring stays inside the target ${focused.boundsInRoot}")
            val panel = onNode(dock).fetchSemanticsNode().boundsInRoot
            assertTrue(panel.holds(ring), "and inside the dock $panel")
        }
    }

    private fun assertNotNullRing(ring: Rect?, what: String): Rect = ring ?: throw AssertionError("no focus ring drawn around $what")
}
