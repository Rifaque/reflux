package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import dev.reflux.core.input.InputSignal
import dev.reflux.ui.state.AppState
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Home's top at the six review sizes (HOME-08, AC-HOME-08-1) and in its states: the renders are saved (`-Preflux.screenshots`) to
 * be looked at, and what can be measured is: the first row below the hero is partly in view at the normal text size
 * (AC-HOME-06-3). A render is the toolkit's drawing on a computer, not a device.
 */
@OptIn(ExperimentalTestApi::class)
class HeroRendersTest {
    /** At a desk the first row is whole under the hero, captions too, and the next one shows that there is more: 1080p, 1440p at 125 %, 1600p at 150 %. */
    @Test
    fun atADeskTheFirstRowIsWholeUnderTheHero() {
        for ((width, height) in listOf(1920 to 1080, 2048 to 1152, 1706 to 1066)) screen(populated(), width = width, height = height) { _ ->
            awaitText("Recently Added")
            waitForIdle()
            fun tops(text: String) = onAllNodes(androidx.compose.ui.test.hasText(text)).fetchSemanticsNodes().map { it.boundsInRoot }
            val next = tops("Latest").firstOrNull()
            kotlin.test.assertNotNull(next, "the second row is there at $width x $height")
            kotlin.test.assertTrue(next.top > tops("Recently Added").first().bottom + 200f && next.bottom <= height, "the second row's title is in view at $width x $height: $next")
        }
    }

    private fun platform(size: ReviewSize) = FakePlatform(television = size.television)

    private fun states(name: String, text: Float = 1f, build: () -> TestWorld, check: Boolean = true, ready: String = "Recently Added", touch: Boolean = true) {
        val faults = mutableListOf<String>()
        for (size in ReviewSize.entries) {
            screen(build(), platform(size), width = size.width, height = size.height, density = size.density, fontScale = text) { app: AppState ->
                // The first row is only composed once it is near the window: waiting for the hero's own button, or for that row, says
                // Home has read its library. Never a word the navigation also shows ("Sources"), which is there before Home is.
                waitUntil(timeoutMillis = 30_000) { onAllNodesWithText("Details").fetchSemanticsNodes().isNotEmpty() || onAllNodesWithText(ready).fetchSemanticsNodes().isNotEmpty() }
                if (touch && size.form != dev.reflux.design.FormFactor.DESKTOP && !size.television) runOnIdle { app.onSignal(InputSignal.Touch) }
                waitForIdle()
                mainClock.advanceTimeBy(900)
                save("home-$name-${size.name.lowercase()}")
                val top = onAllNodesWithText(ready).fetchSemanticsNodes().minOfOrNull { it.boundsInRoot.top }
                println("HERO $name at ${size.name}: the first row's title starts at ${top?.let { "%.0f".format(it / size.density) } ?: "(not composed)"} of ${size.height} dp")
                if (check && (top == null || top >= size.height * size.density - 20f)) faults += "$name at ${size.name}: the first row's title is not in view ($top)"
            }
        }
        assertTrue(faults.isEmpty(), faults.joinToString("; "))
    }

    @Test
    fun normal() = states("normal", build = { populated() })

    /** The sizes AC-HOME-08-1 names beside the six: a tablet upright, and a computer's narrowest and widest windows. */
    @Test
    fun aTabletUprightAndTheOtherDesktopWidths() {
        for ((name, width, height) in listOf(Triple("tablet_upright", 800, 1280), Triple("desktop_narrow", 1100, 720), Triple("desktop_wide", 1920, 1080))) {
            screen(populated(), FakePlatform(), width = width, height = height) { _: AppState ->
                waitUntil(timeoutMillis = 30_000) { onAllNodesWithText("Recently Added").fetchSemanticsNodes().isNotEmpty() }
                waitForIdle()
                mainClock.advanceTimeBy(900)
                save("home-normal-$name")
                val top = onAllNodesWithText("Recently Added").fetchSemanticsNodes().minOf { it.boundsInRoot.top }
                assertTrue(top < height - 20f, "$name: the first row's title is not in view ($top)")
            }
        }
    }

    @Test
    fun largestText() = states("text200", text = 2f, build = { populated() }, check = false)

    @Test
    fun someSourcesAway() = states("some-away", build = { twoSources().also { it.setAway(it.other, true) }.world })

    @Test
    fun everySourceAway() = states("all-away", build = { twoSources().also { it.setAway(it.other, true); it.setAway(it.world.source, true) }.world })

    @Test
    fun aLongTitleAndNoBackdrops() = states("long-title", ready = "Continue Watching", build = {
        TestWorld(metadata = false).also { world ->
            world.file("An Extraordinarily Long Title for a Film That Goes On and On and Never Quite Seems to Reach Its End (2011)/An.Extraordinarily.Long.Title.for.a.Film.That.Goes.On.and.On.and.Never.Quite.Seems.to.Reach.Its.End.2011.1080p.mkv")
            repeat(8) { world.file("Film Number ${it + 1} (20${10 + it})/Film.Number.${it + 1}.20${10 + it}.1080p.mkv") }
            kotlinx.coroutines.runBlocking { world.populate() }
            // Under way, so the hero opens on it.
            world.library.stopped(world.library.movies().first { it.item.title.startsWith("An Extraordinarily") }.item.id, 1_800_000, 7_200_000)
        }
    })

    @Test
    fun anEmptyLibrary() {
        for (size in ReviewSize.entries) {
            screen(TestWorld(metadata = false).also { kotlinx.coroutines.runBlocking { it.pipeline.refresh() } }, platform(size), width = size.width, height = size.height, density = size.density) { _ ->
                awaitText("Nothing to watch here yet")
                save("home-empty-${size.name.lowercase()}")
            }
        }
    }
}
