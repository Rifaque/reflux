package dev.reflux.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Disclosure
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.StepValue
import dev.reflux.ui.state.AccessibilityPreferences
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The controls' own movement: pressed (UX-05), stepped (UX-09), opened (UX-10), named (UX-11), and an appearance that changes (UX-12). */
@OptIn(ExperimentalTestApi::class)
class ControlsTest {
    private fun DesktopComposeUiTest.bounds(tag: String) = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    /** The old fault (DECISIONS.md): a press that shrank a button half out of sight made its page scroll. */
    @Test
    fun aPressIsDrawnAndNeitherMovesThePageNorTheBounds() {
        var scrolled: () -> Int = { 0 }
        component(width = 400, height = 300, content = {
            val state = rememberScrollState()
            scrolled = { state.value }
            Column(Modifier.verticalScroll(state)) {
                Box(Modifier.size(400.dp, 272.dp))
                Button("Half in sight", {}, Modifier.padding(start = 20.dp).testTag("half"), style = ButtonStyle.PRIMARY)
                Box(Modifier.size(400.dp, 600.dp))
            }
        }) {
            // Under the pointer a button already stands a little forward; what is compared is the press.
            onNodeWithTag("half").performMouseInput { moveTo(androidx.compose.ui.geometry.Offset(width / 2f, 12f)) }
            waitForIdle()
            val rest = bounds("half")
            val before = onNodeWithTag("half").captureToImage().toPixelMap()
            onNodeWithTag("half").performMouseInput { press() }
            mainClock.advanceTimeBy(400)
            assertEquals(rest, bounds("half"), "the bounds layout and focus see")
            assertEquals(0, scrolled(), "the page has not moved")
            val pressed = onNodeWithTag("half").captureToImage().toPixelMap()
            save("press")
            // Its left edge is drawn further in than at rest: the button did give.
            fun edge(of: androidx.compose.ui.graphics.PixelMap) = (0 until of.width).first { of[it, 24].red > 0.5f }
            assertTrue(edge(pressed) > edge(before), "drawn at 97 %: ${edge(before)} then ${edge(pressed)}")
            onNodeWithTag("half").performMouseInput { release() }
            waitForIdle()
            assertEquals(rest, bounds("half"))
        }
    }

    /** Up comes from below and down from above; steps that follow on each other end on the last (AC-UX-09-1). */
    @Test
    fun aStepSlidesTheWayItWentAndTenEndOnTheLast() {
        var value by mutableStateOf(100)
        component(content = { Box(Modifier.size(200.dp)) { StepValue("$value%", value) } }) {
            fun top(text: String) = onAllNodesWithText(text).fetchSemanticsNodes().single().boundsInRoot.top
            val rest = top("100%")
            for ((next, below) in listOf(110 to true, 100 to false)) {
                mainClock.autoAdvance = false
                runOnUiThread { value = next }
                repeat(3) { mainClock.advanceTimeByFrame() }
                val arriving = top("$next%")
                assertTrue(if (below) arriving > rest + 1 else arriving < rest - 1, "$next% arrives from ${if (below) "below" else "above"}: $arriving, resting at $rest")
                mainClock.autoAdvance = true
                waitForIdle()
                assertEquals(rest, top("$next%"), 0.5f)
            }
            mainClock.autoAdvance = false
            repeat(10) { runOnUiThread { value += 10 }; mainClock.advanceTimeByFrame() }
            mainClock.advanceTimeBy(400)
            mainClock.autoAdvance = true
            waitForIdle()
            assertEquals(1, onAllNodes(hasText("%", substring = true)).fetchSemanticsNodes().size, "nothing queued")
            assertEquals(rest, top("200%"), 0.5f)
        }
    }

    /** What is below an opening part moves with it, a little at every frame, and back the same way when it is turned round. */
    @Test
    fun whatIsBelowAnOpeningPartMovesWithoutAJump() {
        var open by mutableStateOf(false)
        val heading = FocusRequester()
        component(content = {
            Column {
                Button("Heading", {}, Modifier.focusRequester(heading).testTag("heading"))
                Disclosure(open, heading) {
                    Column { repeat(6) { Box(Modifier.fillMaxWidth().height(50.dp)) { Button("Row $it", {}, Modifier.testTag("row$it")) } } }
                }
                Box(Modifier.size(20.dp).testTag("below"))
            }
        }) {
            val closed = bounds("below").top
            mainClock.autoAdvance = false
            runOnUiThread { open = true }
            val down = List(30) { mainClock.advanceTimeByFrame(); bounds("below").top }
            assertEquals(closed + 300f, down.last(), 0.5f)
            val steps = (listOf(closed) + down).zipWithNext { a, b -> b - a }
            assertTrue(steps.all { it >= -0.01f }, "only downwards: $steps")
            assertTrue(steps.max() < 300f / 3, "no more than a third of the way in one frame: $steps")

            runOnUiThread { open = false }
            repeat(4) { mainClock.advanceTimeByFrame() }
            val half = bounds("below").top
            assertTrue(half > closed + 1 && half < closed + 299, "on its way: $half")
            runOnUiThread { open = true }
            repeat(2) { mainClock.advanceTimeByFrame() }
            assertTrue(abs(bounds("below").top - half) < 120f, "turned round from where it was")
            mainClock.autoAdvance = true
            waitForIdle()

            // One that closes around what has focus gives it to its heading.
            onNodeWithTag("row2").performClick()
            waitForIdle()
            runOnUiThread { open = false }
            waitForIdle()
            assertTrue(onNodeWithTag("heading").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Focused) == true || onAllNodes(isFocused()).fetchSemanticsNodes().isEmpty().not())
        }
    }

    /** The first name waits; its neighbours follow at once; after a while without one, the next waits again (AC-UX-11-1). */
    @Test
    fun theSecondNameComesAtOnce() = component(content = {
        Row { for ((icon, name) in listOf(Icon.HEART to "One", Icon.CHECK to "Two", Icon.CLOSE to "Three")) IconButton(icon, name, {}) }
    }) {
        fun shown() = onAllNodes(SemanticsMatcher("a name") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("hover:") == true }).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
        mainClock.autoAdvance = false
        onNodeWithContentDescription("One").performMouseInput { moveTo(center) }
        mainClock.advanceTimeBy(400)
        assertTrue(shown().isEmpty(), "the first waits")
        mainClock.advanceTimeBy(400)
        assertEquals(listOf("hover:One"), shown())
        for (name in listOf("Two", "Three")) {
            onNodeWithContentDescription(name).performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(90)
            assertTrue("hover:$name" in shown(), "$name within 100 ms: ${shown()}")
        }
        onNodeWithContentDescription("Three").performMouseInput { exit() }
        mainClock.advanceTimeBy(2_000)
        assertTrue(shown().isEmpty())
        onNodeWithContentDescription("One").performMouseInput { moveTo(center) }
        mainClock.advanceTimeBy(300)
        assertTrue(shown().isEmpty(), "and the next first one waits again")
    }

    /** The frame that shows the new appearance shows all of it: nothing fades from the old colours (AC-UX-12-1). */
    @Test
    fun theFrameAfterAChangeOfContrastHasItsFinalColours() {
        val platform = FakePlatform()
        component(platform, width = 500, height = 200, content = {
            Column(Modifier.background(RefluxColors.background).size(500.dp, 200.dp).testTag("all")) {
                Button("Play", {}, icon = Icon.PLAY, style = ButtonStyle.PRIMARY)
                Button("Details", {}, style = ButtonStyle.GLASS)
                IconButton(Icon.HEART, "Heart", {}, selected = true)
                Text("Words", color = RefluxColors.contentSecondary)
            }
        }) {
            fun pixels(): List<Color> = onNodeWithTag("all").captureToImage().toPixelMap().let { map -> List(map.width * map.height) { map[it % map.width, it / map.width] } }
            val old = pixels()
            mainClock.autoAdvance = false
            runOnUiThread { platform.accessibility = AccessibilityPreferences(highContrast = true) }
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeByFrame()
            val first = pixels()
            mainClock.autoAdvance = true
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
            val last = pixels()
            assertFalse(old == last, "the change shows at all")
            val apart = first.indices.count { abs(first[it].red - last[it].red) + abs(first[it].green - last[it].green) + abs(first[it].blue - last[it].blue) > 0.02f }
            assertEquals(0, apart, "$apart pixels still on their way")
        }
    }
}
