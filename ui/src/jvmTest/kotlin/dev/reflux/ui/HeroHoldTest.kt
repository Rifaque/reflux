package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.Key
import dev.reflux.ui.screens.HERO_DWELL_MS
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** AC-HOME-06-10: while the hero has focus, a finger on it or the pointer over it, it does not move on by itself; let go, it waits a whole dwell. */
@OptIn(ExperimentalTestApi::class)
class HeroHoldTest {
    private fun DesktopComposeUiTest.shownTitle(): String? =
        onAllNodes(SemanticsMatcher("the suggestion on show") { it.config.getOrNull(SemanticsProperties.Selected) == true && it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Suggestion ") == true })
            .fetchSemanticsNodes().firstOrNull()?.config?.get(SemanticsProperties.ContentDescription)?.first()?.substringAfter(": ")

    private fun DesktopComposeUiTest.focusedName(): String? =
        onAllNodes(isFocused()).fetchSemanticsNodes().firstOrNull()?.let { node ->
            node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull() ?: node.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text
        }

    @Test
    fun whileTheHeroHasFocusItDoesNotMoveOn() {
        television(populated()) { app ->
            awaitText("Recently Added")
            await("focus on the hero's main action", state = { focusedName() }) { focusedName() == "Play" || focusedName() == "Resume" }
            val first = assertNotNull(shownTitle(), "a suggestion on show")
            repeat(4) {
                mainClock.advanceTimeBy(HERO_DWELL_MS)
                waitForIdle()
                assertEquals(first, shownTitle(), "with focus on it, the hero stays (after ${it + 1} dwells)")
            }
            // Focus goes down into the rows: the wait starts again from there, with no change at once.
            remote(app, Key.ARROW_DOWN)
            waitForIdle()
            await("focus off the hero", state = { focusedName() }) { focusedName() != "Play" && focusedName() != "Resume" }
            assertEquals(first, shownTitle(), "leaving the hero changes nothing at once")
            mainClock.advanceTimeBy(HERO_DWELL_MS - 1_000)
            waitForIdle()
            assertEquals(first, shownTitle(), "nor before a whole dwell has passed")
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            assertTrue(shownTitle() != first, "after a dwell it moves on again")
        }
    }

    @Test
    fun whileThePointerIsOverTheHeroItDoesNotMoveOn() = screen(populated(), width = 1280, height = 800) { _ ->
        awaitText("Recently Added")
        val first = assertNotNull(shownTitle(), "a suggestion on show")
        onRoot().performMouseInput { moveTo(Offset(900f, 200f)) }
        repeat(3) {
            mainClock.advanceTimeBy(HERO_DWELL_MS)
            waitForIdle()
            assertEquals(first, shownTitle(), "with the pointer over it, the hero stays")
        }
        // The pointer leaves: it moves on again after a dwell.
        onRoot().performMouseInput { moveTo(Offset(900f, 760f)) }
        mainClock.advanceTimeBy(HERO_DWELL_MS + 500)
        waitForIdle()
        assertTrue(shownTitle() != first, "without the pointer it moves on")
    }

    @Test
    fun whileAFingerRestsOnTheHeroItDoesNotMoveOn() = screen(populated(), width = 360, height = 780) { app ->
        awaitText("Recently Added")
        runOnIdle { app.onSignal(InputSignal.Touch) }
        waitForIdle()
        val first = assertNotNull(shownTitle(), "a suggestion on show")
        // A finger on the picture, still, away from the buttons.
        onRoot().performTouchInput { down(Offset(180f, 120f)) }
        repeat(3) {
            mainClock.advanceTimeBy(HERO_DWELL_MS)
            waitForIdle()
            assertEquals(first, shownTitle(), "with a finger on it, the hero stays (after ${it + 1} dwells)")
        }
        onRoot().performTouchInput { up() }
        waitForIdle()
        assertEquals(first, shownTitle(), "lifting the finger changes nothing at once")
        mainClock.advanceTimeBy(HERO_DWELL_MS - 1_000)
        waitForIdle()
        assertEquals(first, shownTitle(), "nor before a whole dwell has passed")
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        assertTrue(shownTitle() != first, "after a dwell it moves on again")
    }
}
