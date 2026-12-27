package dev.reflux.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** What a test sees of its screen is what is on it, however it looks ([PixelsWhenRead]): every other picture in the suite rests on this. */
@OptIn(ExperimentalTestApi::class)
class PixelsWhenReadTest {
    private var color by mutableStateOf(Color.Red)
    private var drawn = 0

    private fun swatch(test: DesktopComposeUiTest.() -> Unit) = runDesktopComposeUiTest(80, 60) {
        paintsWhenRead()
        setContent { Box(Modifier.fillMaxSize().background(Color.Black)) { Box(Modifier.size(40.dp).testTag("swatch").drawBehind { drawn++; drawRect(color) }) } }
        waitForIdle()
        test()
    }

    private fun ImageBitmap.at(x: Int, y: Int) = toPixelMap()[x, y]

    private fun DesktopComposeUiTest.looks(expected: Color, how: String) {
        assertEquals(expected, captureToImage().at(20, 20), "the whole window, $how")
        assertEquals(Color.Black, captureToImage().at(70, 50), "beside it, $how")
        assertEquals(expected, onRoot().captureToImage().at(20, 20), "the root, $how")
        assertEquals(expected, onNodeWithTag("swatch").captureToImage().at(20, 20), "the node, $how")
    }

    @Test
    fun everyWayOfLookingSeesTheScreen() = swatch {
        looks(Color.Red, "at the start")
        runOnIdle { color = Color.Green }
        looks(Color.Green, "after a change")
        looks(Color.Green, "with nothing changed since")
    }

    @Test
    fun aClockThatStandsStillIsSeenToo() = swatch {
        mainClock.autoAdvance = false
        runOnIdle { color = Color.Blue }
        mainClock.advanceTimeBy(32)
        looks(Color.Blue, "with the clock held")
        repeat(3) { mainClock.advanceTimeByFrame() }
        looks(Color.Blue, "frames later")
    }

    @Test
    fun aLookFromTheWindowsOwnThreadSeesTheScreen() = swatch {
        runOnIdle { color = Color.Yellow }
        waitForIdle()
        assertEquals(Color.Yellow, runOnIdle { onNodeWithTag("swatch").captureToImage() }.at(20, 20))
    }

    @Test
    fun aFrameNobodyLooksAtIsStillDrawn() = swatch {
        val before = drawn
        runOnIdle { color = Color.Cyan }
        waitForIdle()
        assertTrue(drawn > before, "what is on the screen draws itself, whether or not it is painted")
    }
}
