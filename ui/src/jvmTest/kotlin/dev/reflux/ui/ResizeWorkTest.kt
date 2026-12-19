package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.IntSize
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * PERF-03 (AC-PERF-03-1): the work a scripted resize makes the experience layer do, in the offscreen harness: the window is
 * made 8 px wider, step by step, on the Movies grid, and what each step costs is recorded. The harness draws in software, so
 * this is work, not frame time (PERFORMANCE-AUDIT.md, "What the numbers are"); the frame times of a real window need a window
 * test on the reference machine. `REFLUX_BENCHMARK=1` prints the figures; the test itself holds that a resize completes and
 * that nothing is left waiting.
 */
@OptIn(ExperimentalTestApi::class, androidx.compose.ui.InternalComposeUiApi::class)
class ResizeWorkTest {
    @Test
    fun aScriptedResizeOfTheMoviesGridCompletesAndIsMeasured() {
        val steps = (900..1500 step 8).toList()
        screen(populated(), width = 900, height = 700) { app ->
            runOnIdle { app.navigator.show(Destination.Movies) }
            awaitText("Movies")
            val times = ArrayList<Long>()
            val byWidth = ArrayList<Pair<Int, Long>>()
            for (width in steps + steps.reversed()) {
                val began = System.nanoTime()
                scene.size = IntSize(width, 700)
                waitForIdle()
                ((System.nanoTime() - began) / 1_000).also { times += it; byWidth += width to it }
            }
            println("resize-work slowest=" + byWidth.sortedByDescending { it.second }.take(6).joinToString { "${it.first}px:${it.second / 1000.0}ms" })
            times.sort()
            val p = { q: Double -> times[((times.size - 1) * q).toInt()] / 1000.0 }
            println("resize-work steps=${times.size} p50=${p(0.5)}ms p90=${p(0.9)}ms p99=${p(0.99)}ms max=${times.last() / 1000.0}ms")
            // A gate against a storm, not a target: an ordinary step costs about 10 ms here (Windows, software drawing), the steps at a
            // layout class (1200 dp) and at the first columns about 200 to 450 ms. A step that costs the typical ten times over is a regression.
            assertTrue(p(0.5) < 250, "the typical step of a resize costs ${p(0.5)} ms")
        }
    }
}
