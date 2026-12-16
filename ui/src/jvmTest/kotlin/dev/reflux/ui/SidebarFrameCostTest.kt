package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * What a television's rail costs a frame while it opens and closes (UX-30, B-200): the time the toolkit takes to compose, lay
 * out and draw each frame of the animation on a computer's JVM, over many repetitions. It is a comparison between builds, printed
 * as `RAILCOST`, not a device measure: the Fire TV Stick's is taken there. It fails only if the frames do not run.
 */
@OptIn(ExperimentalTestApi::class)
class SidebarFrameCostTest {
    private fun DesktopComposeUiTest.frames(count: Int): List<Double> = List(count) {
        val began = System.nanoTime()
        mainClock.advanceTimeByFrame()
        waitForIdle()
        (System.nanoTime() - began) / 1e6
    }

    @Test
    fun theTelevisionRailOpensAndClosesAtAFrameCostWeCanCompare() {
        val size = ReviewSize.TELEVISION
        screen(populated(), FakePlatform(television = true), width = size.width, height = size.height, density = size.density) { app ->
            waitUntil(timeoutMillis = 60_000) { onAllNodesWithText("Details").fetchSemanticsNodes().isNotEmpty() }
            mainClock.advanceTimeBy(1_500)
            mainClock.autoAdvance = false
            val costs = mutableListOf<Double>()
            // Warm up, then open and close the rail again and again.
            repeat(3) { cycle ->
                runOnIdle { app.focusNavigation?.invoke() }
                val frames = frames(30)
                runOnIdle { app.focusPage?.invoke() }
                val back = frames(30)
                if (cycle > 0) costs += frames + back
            }
            val sorted = costs.sorted()
            val mean = costs.average()
            println("RAILCOST frames=${costs.size} mean=%.2f ms median=%.2f ms p95=%.2f ms max=%.2f ms".format(mean, sorted[sorted.size / 2], sorted[(sorted.size * 0.95).toInt()], sorted.last()))
            assertTrue(costs.isNotEmpty())
        }
    }
}
