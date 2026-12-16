package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.ScrollAxisRange
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.ui.components.FocusRoom
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * B-220: a scrolling container clips what is drawn outside it, so a row that leaves too little room cuts the focus ring and its
 * glow off at its edge. Walking each page with a controller, what has focus keeps [FocusRoom] clear of the container that
 * scrolls it, at its first and its last item, except where the container's own edge is the window's.
 */
@OptIn(ExperimentalTestApi::class)
class FocusRoomTest {
    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
        mainClock.advanceTimeBy(500)
        waitForIdle()
    }

    private fun scrollOf(node: SemanticsNode): Pair<ScrollAxisRange?, ScrollAxisRange?> =
        node.config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange) to node.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)

    /** Where [focus] has less than [room] px between it and the clip of [scroller], as a description of each such side. */
    private fun shortfalls(focus: Rect, scroller: SemanticsNode, room: Float, window: Rect): List<String> {
        val clip = scroller.boundsInRoot
        val (across, down) = scrollOf(scroller)
        val out = mutableListOf<String>()
        fun check(name: String, gap: Float, windowEdge: Boolean) {
            if (gap < room - 0.5f && !windowEdge) out += "$name ${"%.1f".format(gap)} of ${"%.1f".format(room)} px"
        }
        // A scroller clips along the axis it scrolls, at its ends; across it, the toolkit's clip reaches 30 dp past its bounds.
        val startX = across?.let { it.value() <= 0.5f } ?: false
        val endX = across?.let { it.value() >= it.maxValue() - 0.5f } ?: false
        val startY = down?.let { it.value() <= 0.5f } ?: false
        val endY = down?.let { it.value() >= it.maxValue() - 0.5f } ?: false
        if (startX) check("left", focus.left - clip.left, abs(clip.left - window.left) < 1f)
        if (endX) check("right", clip.right - focus.right, abs(clip.right - window.right) < 1f)
        if (startY) check("top", focus.top - clip.top, abs(clip.top - window.top) < 1f)
        if (endY) check("bottom", clip.bottom - focus.bottom, abs(clip.bottom - window.bottom) < 1f)
        return out
    }

    private fun Rect.describe() = "(${left.toInt()},${top.toInt()} ${width.toInt()}x${height.toInt()})"

    private fun walkPage(size: ReviewSize, name: String, page: (AppState) -> Unit, steps: List<GamepadButton>, problems: MutableSet<String>) {
        screen(populated(), FakePlatform(television = size.television), width = size.width, height = size.height, density = size.density) { app ->
            awaitText("Recently Added")
            runOnIdle { page(app) }
            waitForIdle()
            mainClock.advanceTimeBy(1_500)
            for (button in listOf(GamepadButton.DPAD_DOWN) + steps) {
                press(app, button)
                val node = runCatching { onNode(isFocused()).fetchSemanticsNode() }.getOrNull() ?: continue
                val room = FocusRoom.value * size.density
                val window = Rect(0f, 0f, size.width * size.density, size.height * size.density)
                var parent = node.parent
                while (parent != null) {
                    val (across, down) = scrollOf(parent)
                    // A sidebar is a rounded glass panel that clips what it holds at its own edge by design (D-67 redraws it).
                    val panel = parent.config.getOrNull(SemanticsProperties.TestTag) == NAVIGATION_RAIL && !size.television
                    if ((across != null || down != null) && !panel) {
                        for (fault in shortfalls(node.boundsInRoot, parent, room, window)) {
                            val tag = parent.config.getOrNull(SemanticsProperties.TestTag) ?: "scroller"
                            problems += "${size.name} $name: focus ${node.boundsInRoot.describe()} in $tag ${parent.boundsInRoot.describe()}: $fault"
                        }
                    }
                    parent = parent.parent
                }
            }
        }
    }

    private val pages: List<Pair<String, (AppState) -> Unit>> = listOf(
        "Home" to { app -> app.go(Destination.Home) },
        "Movies" to { app -> app.go(Destination.Movies) },
        "TV Shows" to { app -> app.go(Destination.Shows) },
        "Collections" to { app -> app.go(Destination.Collections) },
        "Search" to { app -> app.go(Destination.Search) },
        "Settings" to { app -> app.go(Destination.Settings) },
        "Show details" to { app -> app.navigator.open(Destination.Details(app.library.shows().first { it.item.title == "Breaking Bad" }.item.id)) },
        "Film details" to { app -> app.navigator.open(Destination.Details(app.library.movies().first { it.item.title == "Heat" }.item.id)) },
    )

    private val way = List(8) { GamepadButton.DPAD_DOWN } + List(9) { GamepadButton.DPAD_RIGHT } + List(9) { GamepadButton.DPAD_LEFT } +
        List(26) { GamepadButton.DPAD_UP } + List(3) { GamepadButton.DPAD_RIGHT } + List(3) { GamepadButton.DPAD_LEFT } +
        List(30) { GamepadButton.DPAD_DOWN } + List(5) { GamepadButton.DPAD_RIGHT }

    private fun audit(size: ReviewSize) {
        val problems = sortedSetOf<String>()
        for ((name, page) in pages) walkPage(size, name, page, way, problems)
        problems.forEach { println("ROOM $it") }
        assertTrue(problems.isEmpty(), "${problems.size} places where the focus treatment is cut off:\n" + problems.joinToString("\n"))
    }

    @Test
    fun onATelevisionNothingCutsTheGlow() = audit(ReviewSize.TELEVISION)

    @Test
    fun onADesktopNothingCutsTheGlow() = audit(ReviewSize.DESKTOP)
}
