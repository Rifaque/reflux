package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.graphics.toPixelMap
import dev.reflux.core.input.InputSignal
import dev.reflux.ui.screens.heroBlend
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.HeroInterval
import dev.reflux.ui.state.SettingsCategory
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** How long Home's featured title stays (AC-HOME-06-11), and the soft edge between two of them under a finger (AC-HOME-06-12). */
@OptIn(ExperimentalTestApi::class)
class HeroIntervalTest {
    /** Which suggestion is on show: from the dot that is lit, or from a phone's count. */
    private fun DesktopComposeUiTest.shown(): Int = onAllNodes(SemanticsMatcher("a suggestion's place") { node ->
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Suggestion ") == true && node.config.getOrNull(SemanticsProperties.Selected) != false
    }).fetchSemanticsNodes().firstOrNull()?.config?.get(SemanticsProperties.ContentDescription)?.first()?.let { Regex("""Suggestion (\d+)""").find(it)!!.groupValues[1].toInt() - 1 } ?: -1

    private fun DesktopComposeUiTest.pass(ms: Long) { mainClock.advanceTimeBy(ms); waitForIdle() }

    @Test
    fun whatIsKeptIsReadAndWhatIsUnknownIsTheUsual() {
        for (interval in HeroInterval.entries) assertEquals(interval, HeroInterval.of(interval.kept))
        assertEquals(HeroInterval.USUAL, HeroInterval.of(null))
        assertEquals(HeroInterval.USUAL, HeroInterval.of("7"))
        assertEquals(HeroInterval.USUAL, HeroInterval.of("nonsense"))
    }

    @Test
    fun theChoiceIsFollowedAtOnce() = screen(populated()) { app ->
        awaitText("Recently Added")
        await("the hero") { shown() == 0 }
        runOnIdle { app.chooseHeroInterval(HeroInterval.TWENTY) }
        pass(18_000)
        assertEquals(0, shown(), "eighteen of twenty seconds")
        pass(3_000)
        assertEquals(1, shown())
        // Shorter, while it waits: a whole new wait of the new length.
        runOnIdle { app.chooseHeroInterval(HeroInterval.FIVE) }
        pass(4_000)
        assertEquals(1, shown())
        pass(1_500)
        assertEquals(2, shown())
        runOnIdle { app.chooseHeroInterval(HeroInterval.OFF) }
        pass(120_000)
        assertEquals(2, shown(), "off, it stays")
        onNodeWithContentDescription("Next suggestion").performClick()
        await("a step by hand") { shown() == 3 }
    }

    @Test
    fun outOfSightItWaitsAndThenWaitsAWholeTurn() = screen(populated()) { app ->
        awaitText("Recently Added")
        await("the hero") { shown() == 0 }
        pass(6_000)
        runOnIdle { app.windowShown = false }
        pass(60_000)
        assertEquals(0, shown(), "nothing moves in a window nobody sees")
        runOnIdle { app.windowShown = true }
        pass(6_000)
        assertEquals(0, shown(), "a whole wait again")
        pass(3_000)
        assertEquals(1, shown())
    }

    @Test
    fun itIsChosenInSettingsAndKept() {
        val world = populated()
        screen(world) { app ->
            openSettings(app, SettingsCategory.APPEARANCE)
            clearOfTheBar("Change the featured title")
            onNode(hasText("20 s")).performClick()
            await("it to be chosen") { app.heroInterval == HeroInterval.TWENTY }
            waitForIdle()
            save("hero-interval")
        }
        screen(world) { app -> await("it after a start") { app.heroInterval == HeroInterval.TWENTY } }
    }

    @Test
    fun theBlendBeginsAndEndsWithNothingAndStaysInsideTheOtherPicture() {
        val width = 1_000f
        assertEquals(0f, heroBlend(width, width))
        assertEquals(0f, heroBlend(0f, width))
        assertEquals(400f, heroBlend(700f, width))
        var before = 0f
        for (seam in 1_000 downTo 0) {
            val blend = heroBlend(seam.toFloat(), width)
            assertTrue(abs(blend - before) <= 2.01f, "no jump at $seam: $before, $blend")
            assertTrue(seam - blend >= seam * 0.3f - 0.01f, "the picture on the right covers all of it at $seam")
            before = blend
        }
    }

    /** Across the middle of a swipe no two neighbouring columns of the picture differ as two pictures set edge to edge do. */
    @Test
    fun halfwayThereIsNoEdge() {
        for ((width, height) in listOf(412 to 900, 900 to 412, 800 to 1280)) screen(populated(), width = width, height = height) { app ->
            awaitText("Recently Added")
            await("the hero") { shown() == 0 }
            runOnIdle { app.onSignal(InputSignal.Touch) }
            onNodeWithContentDescription("Stop moving through suggestions").performClick()
            mainClock.advanceTimeBy(1_000)
            for ((way, from, to) in listOf(Triple("left", 0.9f, 0.45f), Triple("right", 0.1f, 0.55f))) {
                onRoot().performTouchInput {
                    down(Offset(width * from, height * 0.25f))
                    for (step in 1..12) moveTo(Offset(width * (from + (to - from) * step / 12), height * 0.25f))
                }
                waitForIdle()
                save("hero-swipe-$way-$width")
                val pixels = onRoot().captureToImage().toPixelMap()
                // Past the navigation, and down a whole column: a picture's own shapes are not upright lines.
                val steps = (width / 8 until width).map { x ->
                    (10..25 step 3).minOf { share ->
                        val (a, b) = (height * share / 100).let { y -> pixels[x, y] to pixels[x - 1, y] }
                        maxOf(abs(a.red - b.red), abs(a.green - b.green), abs(a.blue - b.blue))
                    }
                }
                assertTrue(steps.max() < 0.04f, "an edge of ${steps.max()} at ${width / 8 + steps.indexOf(steps.max())} of $width, $way")
                onRoot().performTouchInput { moveTo(Offset(width * from, height * 0.25f)); up() }
                mainClock.advanceTimeBy(1_000)
                waitForIdle()
            }
            assertEquals(Destination.Home, app.navigator.current)
        }
    }
}
