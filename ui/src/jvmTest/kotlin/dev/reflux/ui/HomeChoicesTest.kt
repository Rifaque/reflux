package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performMouseInput
import dev.reflux.ui.state.AccessibilityPreferences
import dev.reflux.ui.screens.HERO_DWELL_MS
import dev.reflux.ui.state.Destination
import dev.reflux.library.profileSetting
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** RC 1 Part 2: Home's hero suggestions (K), a profile's Home rows (L), the interface size (O), and a card's heart (P1). */
@OptIn(ExperimentalTestApi::class)
class HomeChoicesTest {
    /** The hero's dots, as a screen reader has them: "Suggestion i of n: title", the one on show selected. */
    private fun DesktopComposeUiTest.dots(): List<Pair<String, Boolean>> =
        onAllNodes(androidx.compose.ui.test.SemanticsMatcher("a suggestion's dot") { node ->
            node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Suggestion ") == true
        }).fetchSemanticsNodes().map { node ->
            node.config[SemanticsProperties.ContentDescription].first() to (node.config.getOrNull(SemanticsProperties.Selected) == true)
        }

    private fun DesktopComposeUiTest.shown(): Int = dots().indexOfFirst { it.second }

    @Test
    fun theHeroTurnsThroughItsSuggestionsAndStopsWhenAsked() = screen(populated()) { _ ->
        awaitText("Recently Added")
        await("the hero's dots", state = { dots() }) { dots().size >= 2 }
        val count = dots().size
        assertTrue(count <= 10, "at most ten suggestions: $count")
        assertEquals(0, shown(), "Home opens on the featured work")
        assertEquals(count, dots().map { it.first.substringAfter(": ") }.toSet().size, "each work once")

        save("k-hero")
        mainClock.advanceTimeBy(HERO_DWELL_MS + 500)
        await("the next suggestion, by itself", state = { shown() }) { shown() == 1 }

        onNodeWithContentDescription("Next suggestion").performClick()
        await("a step on", state = { shown() }) { shown() == 2 }
        onNodeWithContentDescription("Previous suggestion").performClick()
        await("a step back", state = { shown() }) { shown() == 1 }
        onNodeWithContentDescription(dots().last().first).performClick()
        await("straight to the last", state = { shown() }) { shown() == count - 1 }
        onNodeWithContentDescription("Next suggestion").performClick()
        await("round to the first", state = { shown() }) { shown() == 0 }

        onNodeWithContentDescription("Stop moving through suggestions").performClick()
        mainClock.advanceTimeBy(HERO_DWELL_MS * 3)
        waitForIdle()
        assertEquals(0, shown(), "paused, it stays")
        assertTrue(onAllNodesWithContentDescription("Move through suggestions").fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun withReducedMotionOrAScreenReaderItNeverMovesByItself() {
        for (preferences in listOf(AccessibilityPreferences(reduceMotion = true), AccessibilityPreferences(screenReader = true))) {
            val platform = FakePlatform().apply { accessibility = preferences }
            screen(populated(), platform) { _ ->
                awaitText("Recently Added")
                await("the hero's dots", state = { dots() }) { dots().size >= 2 }
                mainClock.advanceTimeBy(HERO_DWELL_MS * 3)
                waitForIdle()
                assertEquals(0, shown(), "$preferences: still the first")
                onNodeWithContentDescription("Next suggestion").performClick()
                await("$preferences: a step on when asked", state = { shown() }) { shown() == 1 }
            }
        }
    }

    @Test
    fun aProfileChoosesItsRowsAndTheirOrder() {
        val world = populated()
        screen(world) { app ->
            awaitText("Recently Added")
            app.navigator.open(Destination.HomeLayout)
            awaitText("Choose which rows Home shows for this profile, and their order. What is in each row is still chosen for you.")
            assertTrue(SemanticsProperties.Disabled in onNodeWithText("Reset to default").fetchSemanticsNode().config, "nothing to reset yet")
            onNodeWithText("Recently Added").performClick()
            await("Recently Added hidden", state = { saysAnywhere("Hidden") }) { saysAnywhere("Hidden") }
            onNodeWithContentDescription("Move Movies up").performClick()
            app.navigator.back()
            awaitText("Movies")
            await("Home without Recently Added", state = { onAllNodesWithText("Recently Added").fetchSemanticsNodes().size }) { !saysAnywhere("Recently Added") }
            val stored = runBlocking { dev.reflux.library.HomeLayout.decode(app.read { profileSetting(dev.reflux.library.HomeLayout.KEY) }) }
            assertTrue(dev.reflux.library.HomeSection.RECENT in stored.hidden)
            assertEquals(dev.reflux.library.HomeSection.MOVIES, stored.order[stored.order.lastIndex - 1], "one place up")

            app.navigator.open(Destination.HomeLayout)
            awaitText("Reset to default")
            save("l-home-layout")
            onNodeWithText("Reset to default").performClick()
            app.navigator.back()
            awaitText("Recently Added")
        }
    }

    @Test
    fun theInterfaceSizeScalesWhatRefluxDrawsAndIsKept() {
        val world = populated()
        screen(world) { app ->
            awaitText("Recently Added")
            fun height() = onAllNodesWithText("Recently Added").fetchSemanticsNodes().first().size.height
            val usual = height()
            app.setUiScale(125)
            await("larger", state = { height() }) { height() > usual * 1.15 }
            app.setUiScale(130)
            assertEquals(125, app.uiScale, "only the sizes offered")
            app.setUiScale(100)
            await("back to the usual", state = { height() }) { height() == usual }
            app.setUiScale(150)
            waitForIdle()
        }
        screen(world) { app ->
            await("kept for the next start", state = { app.uiScale }) { app.uiScale == 150 }
            app.setUiScale(100)
        }
    }

    @Test
    fun aPointerOnACardOffersItsHeart() {
        val world = populated()
        screen(world) { app ->
            awaitText("Recently Added")
            assertTrue(onAllNodesWithContentDescription("Add to favorites").fetchSemanticsNodes().isEmpty(), "no heart until a pointer rests on a card")
            val card = onAllNodes(androidx.compose.ui.test.SemanticsMatcher("Arrival's card") { node ->
                node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Arrival") == true
            }).onFirst()
            card.performMouseInput { moveTo(center) }
            await("the heart", state = { onAllNodesWithContentDescription("Add to favorites").fetchSemanticsNodes().size }) {
                onAllNodesWithContentDescription("Add to favorites").fetchSemanticsNodes().isNotEmpty()
            }
            assertFalse(onNodeWithContentDescription("Add to favorites").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Focused) == true)
            onNodeWithContentDescription("Add to favorites").performMouseInput { moveTo(center); click(center) }
            await("Arrival a favorite", state = { null }) { runBlocking { app.read { favorites().any { it.item.title == "Arrival" } } } }
            save("p1-heart")
        }
    }
}
