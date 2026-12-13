package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.click
import dev.reflux.core.input.InputModality
import dev.reflux.core.input.InputSignal
import dev.reflux.ui.screens.HERO_DWELL_MS
import dev.reflux.ui.state.AccessibilityPreferences
import dev.reflux.ui.state.AppState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A finger swipes the hero (HOME-06, AC-HOME-06-2 and -5): left for the next suggestion, right for the one before; marks,
 * picture and words name the same work; a swipe that begins on a button does not press it; a drag that is mostly up or down
 * is the page's; rapid swipes each count. The feel of it under a real finger is not shown by these.
 */
@OptIn(ExperimentalTestApi::class)
class HeroSwipeTest {
    private val width = 360
    private val height = 780

    private fun DesktopComposeUiTest.dots(): List<Pair<String, Boolean>> =
        onAllNodes(SemanticsMatcher("a suggestion's dot") { node ->
            node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Suggestion ") == true
        }).fetchSemanticsNodes().map { node -> node.config[SemanticsProperties.ContentDescription].first() to (node.config.getOrNull(SemanticsProperties.Selected) == true) }

    private fun DesktopComposeUiTest.shown(): Int = dots().indexOfFirst { it.second }

    /** The hero's own title, as a screen reader finds it: the first heading on the page. */
    private fun DesktopComposeUiTest.heroTitle(): String =
        onAllNodes(SemanticsMatcher("a heading") { it.config.contains(SemanticsProperties.Heading) }).fetchSemanticsNodes()
            .first { it.config.getOrNull(SemanticsProperties.Text) != null }.config[SemanticsProperties.Text].first().text

    private fun phone(platform: FakePlatform = FakePlatform(), pause: Boolean = true, block: DesktopComposeUiTest.(AppState) -> Unit) = screen(populated(), platform, width = width, height = height) { app ->
        awaitText("Recently Added")
        await("the hero's dots", state = { dots() }) { dots().size >= 3 }
        // A finger is what is used: the layout is the one a touch gives.
        runOnIdle { app.onSignal(InputSignal.Touch) }
        waitForIdle()
        assertEquals(InputModality.TOUCH, app.input.modality)
        // Nothing moves on by itself while a test looks: that is HomeChoicesTest's.
        if (pause && !platform.accessibility.reduceMotion) onNodeWithContentDescription("Stop moving through suggestions").performClick()
        block(app)
    }

    private fun DesktopComposeUiTest.swipeSideways(from: Float, to: Float, y: Float = height * 0.3f, millis: Long = 150) =
        onRoot().performTouchInput { swipe(Offset(from, y), Offset(to, y), millis) }

    @Test
    fun aSwipeLeftShowsTheNextAndARightTheOneBefore() = phone { _ ->
        val count = dots().size
        assertEquals(0, shown())
        swipeSideways(width * 0.85f, width * 0.15f)
        await("the next suggestion", state = { shown() }) { shown() == 1 }
        swipeSideways(width * 0.85f, width * 0.15f)
        await("and the next", state = { shown() }) { shown() == 2 }
        swipeSideways(width * 0.15f, width * 0.85f)
        await("back one", state = { shown() }) { shown() == 1 }
        swipeSideways(width * 0.15f, width * 0.85f)
        swipeSideways(width * 0.15f, width * 0.85f)
        await("round to the last, as the arrows go", state = { shown() }) { shown() == count - 1 }
    }

    @Test
    fun marksPictureAndWordsAlwaysNameTheSameWork() = phone { _ ->
        repeat(4) {
            swipeSideways(width * 0.85f, width * 0.15f)
            waitForIdle()
            mainClock.advanceTimeBy(600)
            waitForIdle()
            val named = dots()[shown()].first.substringAfter(": ")
            assertEquals(named, heroTitle(), "the words are of the work the mark says")
        }
    }

    @Test
    fun aSwipeThatBeginsOnAButtonDoesNotPressIt() = phone { app ->
        val play = onNodeWithText("Play").fetchSemanticsNode().boundsInRoot
        val y = play.center.y
        val count = dots().size
        swipeSideways(play.center.x, (play.center.x + width * 0.6f).coerceAtMost(width - 5f), y)
        await("the swipe took effect: the one before, round to the last", state = { shown() }) { shown() == count - 1 }
        assertNull(app.playback, "nothing started to play")
        assertTrue(app.navigator.current is dev.reflux.ui.state.Destination.Home, "and nothing opened")
    }

    @Test
    fun aMostlyVerticalDragIsThePagesAndChangesNothing() = phone { _ ->
        val before = onNodeWithContentDescription("Next suggestion").fetchSemanticsNode().boundsInRoot.top
        onRoot().performTouchInput { swipe(Offset(width * 0.5f, height * 0.7f), Offset(width * 0.55f, height * 0.25f), 200) }
        waitForIdle()
        mainClock.advanceTimeBy(500)
        assertEquals(0, shown(), "the same suggestion is on show")
        val after = onNodeWithContentDescription("Next suggestion").fetchSemanticsNode().boundsInRoot.top
        assertTrue(after < before - 100f, "the page moved up under the finger: $before to $after")
    }

    @Test
    fun aShortSlowDragGoesBack() = phone { _ ->
        swipeSideways(width * 0.5f, width * 0.4f, millis = 700)
        waitForIdle()
        mainClock.advanceTimeBy(600)
        assertEquals(0, shown())
    }

    @Test
    fun aDragPastAThirdTakesTheNextAtOnceAndAFlickDoesToo() = phone { _ ->
        swipeSideways(width * 0.9f, width * 0.45f, millis = 900)
        await("a long drag", state = { shown() }) { shown() == 1 }
        swipeSideways(width * 0.6f, width * 0.4f, millis = 40)
        await("a quick flick", state = { shown() }) { shown() == 2 }
    }

    @Test
    fun rapidSwipesEachCount() = phone { _ ->
        val count = dots().size
        mainClock.autoAdvance = false
        repeat(5) {
            swipeSideways(width * 0.9f, width * 0.1f, millis = 60)
            mainClock.advanceTimeBy(40)
        }
        mainClock.autoAdvance = true
        waitForIdle()
        await("every swipe taken", state = { shown() }) { shown() == 5 % count }
        assertEquals(count, dots().size)
    }

    @Test
    fun onAPhoneItStillMovesOnByItself() = phone(pause = false) { _ ->
        mainClock.advanceTimeBy(HERO_DWELL_MS + 500)
        await("the next suggestion, by itself", state = { shown() }) { shown() == 1 }
    }

    @Test
    fun aSwipeStartsTheWaitAgain() = phone(pause = false) { _ ->
        mainClock.advanceTimeBy(HERO_DWELL_MS - 1_000)
        swipeSideways(width * 0.85f, width * 0.15f)
        waitForIdle()
        assertEquals(1, shown())
        mainClock.advanceTimeBy(HERO_DWELL_MS - 1_000)
        waitForIdle()
        assertEquals(1, shown(), "the wait began with the swipe, not before it")
        mainClock.advanceTimeBy(HERO_DWELL_MS)
        await("and then it moves on", state = { shown() }) { shown() == 2 }
    }

    @Test
    fun aMouseIsNotMovedByIt() = screen(populated(), width = 1280, height = 800) { _ ->
        awaitText("Recently Added")
        await("the hero's dots", state = { dots() }) { dots().size >= 3 }
        onNodeWithContentDescription("Stop moving through suggestions").performMouseInput { click() }
        onRoot().performMouseInput { moveTo(Offset(900f, 250f)); press(); moveTo(Offset(300f, 250f)); release() }
        waitForIdle()
        assertEquals(0, shown(), "a mouse drag across the hero changes nothing")
    }

    @Test
    fun withReducedMotionASwipeStillStepsAndNothingSlides() {
        val platform = FakePlatform().apply { accessibility = AccessibilityPreferences(reduceMotion = true) }
        phone(platform) { _ ->
            swipeSideways(width * 0.85f, width * 0.15f)
            await("the next suggestion", state = { shown() }) { shown() == 1 }
            swipeSideways(width * 0.15f, width * 0.85f)
            await("and back", state = { shown() }) { shown() == 0 }
        }
    }
}
