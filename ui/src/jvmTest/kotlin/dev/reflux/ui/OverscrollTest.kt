package dev.reflux.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.test.down
import androidx.compose.ui.test.moveBy
import androidx.compose.ui.test.up
import androidx.compose.ui.test.center
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.DragOverscroll
import dev.reflux.ui.components.overscrollGive
import dev.reflux.ui.theme.MotionPolicy
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * UX-13, AC-UX-13-1, as far as a JVM shows it: the pull, its resistance, the spring back, and that a wheel does not pull and a
 * drag selects nothing. How it feels under a thumb, and Android's own effect, are for a device.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalFoundationApi::class)
class OverscrollTest {
    /** With motion reduced nothing gives, and a test before this one in the same process may have left it so (B-307). */
    @BeforeTest
    fun motionIsNotReduced() {
        MotionPolicy.reduced = false
    }

    /** Where the last item is drawn: the pull is drawn, not laid out, so it is read from the picture (the right-most grey pixel in the row). */
    private fun androidx.compose.ui.test.ComposeUiTest.edge(): Float {
        waitForIdle()
        val pixels = onNodeWithTag("row").captureToImage().toPixelMap()
        for (x in pixels.width - 1 downTo 0) if (pixels[x, 50] == Color.Gray) return x.toFloat()
        return -1f
    }

    @Test
    fun itResistsMoreTheFurtherItGoes() {
        val reach = 100f
        assertTrue(overscrollGive(0f, reach) == 0.5f)
        assertTrue(overscrollGive(30f, reach) > overscrollGive(60f, reach))
        assertEquals(0f, overscrollGive(100f, reach))
        assertEquals(0f, overscrollGive(300f, reach))
    }

    @Test
    fun aRowPulledPastItsEndGivesAndSpringsBackWithoutSelectingAnything() = runDesktopComposeUiTest(600, 300) {
        var clicks = 0
        setContent {
            CompositionLocalProvider(LocalOverscrollFactory provides DragOverscroll) {
                val state = rememberLazyListState()
                LazyRow(Modifier.width(300.dp).testTag("row"), state) {
                    items((0 until 6).toList()) { index -> Box(Modifier.size(100.dp).background(Color.Gray).testTag("item$index").clickable { clicks++ }) }
                }
            }
        }
        waitForIdle()
        // To the end, by a drag, as a finger does.
        onNodeWithTag("row").performTouchInput { down(center); moveBy(androidx.compose.ui.geometry.Offset(-400f, 0f)); moveBy(androidx.compose.ui.geometry.Offset(-400f, 0f)); up() }
        waitForIdle()
        val rest = edge()
        assertTrue(rest > 250f, "the last item fills the end of the row: $rest")
        clicks = 0
        // Further than the end, with the finger still down.
        onNodeWithTag("row").performTouchInput {
            down(center)
            moveBy(androidx.compose.ui.geometry.Offset(-150f, 0f))
        }
        waitForIdle()
        val pulled = rest - edge()
        assertTrue(pulled > 5f, "it gave: $pulled px")
        assertTrue(pulled < 150f * 0.5f + 1f, "it gave less than the finger moved: $pulled px")
        onNodeWithTag("row").performTouchInput { moveBy(androidx.compose.ui.geometry.Offset(-150f, 0f)) }
        waitForIdle()
        val further = rest - edge()
        assertTrue(further - pulled < pulled, "the second 150 px gave less than the first: $pulled then $further")
        onNodeWithTag("row").performTouchInput { up() }
        waitUntilBack(rest)
        assertEquals(0, clicks, "a pull selects nothing")
    }

    private fun androidx.compose.ui.test.ComposeUiTest.waitUntilBack(rest: Float) {
        mainClock.advanceTimeBy(2000)
        waitForIdle()
        assertEquals(rest, edge(), 0.5f, "it springs back to where it rests")
    }

    @Test
    fun aWheelAtTheEndSimplyStops() = runDesktopComposeUiTest(600, 300) {
        setContent {
            CompositionLocalProvider(LocalOverscrollFactory provides DragOverscroll) {
                LazyRow(Modifier.width(300.dp).testTag("row")) {
                    items((0 until 6).toList()) { index -> Box(Modifier.size(100.dp).background(Color.Gray).testTag("item$index")) }
                }
            }
        }
        waitForIdle()
        onNodeWithTag("row").performMouseInput { scroll(2000f, androidx.compose.ui.test.ScrollWheel.Horizontal) }
        waitForIdle()
        val rest = edge()
        assertTrue(rest > 250f, "the last item fills the end of the row: $rest")
        onNodeWithTag("row").performMouseInput { scroll(500f, androidx.compose.ui.test.ScrollWheel.Horizontal) }
        waitForIdle()
        assertEquals(rest, edge(), 0.5f, "the wheel pulls nothing")
    }
}
