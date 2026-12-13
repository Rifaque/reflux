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
    private fun platform(size: ReviewSize) = FakePlatform(television = size.television)

    /** Where the title of the first row below the hero starts, against the window's height: partly in view if it starts above the bottom. */
    private fun DesktopComposeUiTest.firstRowShows(size: ReviewSize, name: String, row: String = "Recently Added") {
        val top = onAllNodesWithText(row).fetchSemanticsNodes().minOf { it.boundsInRoot.top }
        val bottom = size.height * size.density
        println("HERO $name at ${size.name}: the first row's title starts at ${"%.0f".format(top / size.density)} of ${size.height} dp")
        assertTrue(top < bottom - 20f, "$name at $size: the first row's title is below the window ($top of $bottom)")
    }

    private fun states(name: String, text: Float = 1f, build: () -> TestWorld, check: Boolean = true, ready: String = "Recently Added", touch: Boolean = true) {
        for (size in ReviewSize.entries) {
            screen(build(), platform(size), width = size.width, height = size.height, density = size.density, fontScale = text) { app: AppState ->
                awaitText(ready)
                if (touch && size.form != dev.reflux.design.FormFactor.DESKTOP && !size.television) runOnIdle { app.onSignal(InputSignal.Touch) }
                waitForIdle()
                mainClock.advanceTimeBy(900)
                save("home-$name-${size.name.lowercase()}")
                if (check) firstRowShows(size, name, ready)
            }
        }
    }

    @Test
    fun normal() = states("normal", build = { populated() })

    @Test
    fun largestText() = states("text200", text = 2f, build = { populated() }, check = false)

    @Test
    fun someSourcesAway() = states("some-away", build = { twoSources().also { it.setAway(it.other, true) }.world })

    @Test
    fun everySourceAway() = states("all-away", build = { twoSources().also { it.setAway(it.other, true); it.setAway(it.world.source, true) }.world })

    @Test
    fun aLongTitleAndNoBackdrops() = states("long-title", build = {
        TestWorld(metadata = false).also { world ->
            world.file("An Extraordinarily Long Title for a Film That Goes On and On and Never Quite Seems to Reach Its End (2011)/An.Extraordinarily.Long.Title.for.a.Film.That.Goes.On.and.On.and.Never.Quite.Seems.to.Reach.Its.End.2011.1080p.mkv")
            repeat(8) { world.file("Film Number ${it + 1} (20${10 + it})/Film.Number.${it + 1}.20${10 + it}.1080p.mkv") }
            kotlinx.coroutines.runBlocking { world.populate() }
        }
    })

    @Test
    fun anEmptyLibrary() {
        for (size in ReviewSize.entries) {
            screen(TestWorld(metadata = false), platform(size), width = size.width, height = size.height, density = size.density) { _ ->
                awaitText("Nothing to watch here yet")
                save("home-empty-${size.name.lowercase()}")
            }
        }
    }
}
