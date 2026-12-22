package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import dev.reflux.core.input.InputModality
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.Key
import dev.reflux.ui.state.AppState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The hero on a phone (HOME-06, HOME-08): it shows the right things, not all of them. A finger has no arrows (a swipe moves on, and
 * each dot is a tap to its suggestion), the dots and the pause share the buttons' line where they fit beside them and take a line
 * of their own where they do not, and with every source away it is said once. Keys and a controller on a phone keep the arrows,
 * and a larger hero keeps its own arrangement. Renders on a computer: not a device's screen.
 */
@OptIn(ExperimentalTestApi::class)
class HeroPhoneLayoutTest {
    private fun DesktopComposeUiTest.dots(): List<Rect> =
        onAllNodes(SemanticsMatcher("a suggestion's dot") { it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Suggestion ") == true })
            .fetchSemanticsNodes().map { it.boundsInRoot }

    private fun DesktopComposeUiTest.bounds(description: String): Rect? =
        onAllNodesWithContentDescription(description).fetchSemanticsNodes().firstOrNull()?.boundsInRoot

    private fun DesktopComposeUiTest.textBounds(text: String): Rect? = onAllNodesWithText(text).fetchSemanticsNodes().firstOrNull()?.boundsInRoot

    private fun DesktopComposeUiTest.has(text: String, substring: Boolean = false) = onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty()

    private fun phone(world: TestWorld = populated(), width: Int = 412, height: Int = 915, fontScale: Float = 1f, touch: Boolean = true, block: DesktopComposeUiTest.(AppState) -> Unit) =
        screen(world, FakePlatform(), width = width, height = height, fontScale = fontScale) { app ->
            awaitText("Recently Added")
            runOnIdle { app.onSignal(if (touch) InputSignal.Touch else InputSignal.KeyPress(Key.ARROW_DOWN)) }
            waitForIdle()
            assertEquals(if (touch) InputModality.TOUCH else InputModality.KEYBOARD, app.input.modality)
            // Its place among the suggestions: the dots, or the count that stands in for them where they do not fit.
            await("the hero's place", state = { dots().size }) { dots().isNotEmpty() }
            block(app)
        }

    private fun DesktopComposeUiTest.counted() = onAllNodesWithText(" / ", substring = true).fetchSemanticsNodes().isNotEmpty()

    private fun overlaps(a: Rect, b: Rect) = a.left < b.right && b.left < a.right && a.top < b.bottom && b.top < a.bottom

    /** The dots, or the count that stands in for them, and the pause share the buttons' line on a 412 dp phone. */
    @Test
    fun aFingerHasNoArrowsAndThePlaceSharesTheButtonsLine() = phone { _ ->
        assertTrue(bounds("Previous suggestion") == null && bounds("Next suggestion") == null, "no arrows under a finger")
        val pause = assertNotNullBounds("Stop moving through suggestions")
        val play = textBounds("Play")!!
        val dots = dots()
        // On the buttons' line: the dots and the pause are level with Play, after it, and touch nothing.
        for (dot in dots + pause) {
            assertTrue(dot.center.y in play.top..play.bottom, "level with the buttons: $dot against $play")
            assertTrue(dot.left >= play.right, "after the buttons: $dot against $play")
        }
        assertTrue(dots.zipWithNext().all { (a, b) -> !overlaps(a, b) } && dots.none { overlaps(it, pause) }, "nothing overlaps")
        assertTrue(pause.right <= 412f, "inside the window: $pause")
        // The test library's ten suggestions do not fit as dots beside Play and Details at 412 dp: the count stands in.
        assertTrue(counted() && dots.size == 1, "a count in place of ten dots: $dots")
        save("hero-phone-touch")
    }

    /** Each dot is a tap to its suggestion; where a count stands in for them, a tap on it moves to the next. */
    @Test
    fun thePlaceIsATapAlong() = phone { app ->
        onNodeWithContentDescription("Stop moving through suggestions").performClick()
        // The harness's click is a pointer's to Reflux; a phone's is a finger's.
        runOnIdle { app.onSignal(InputSignal.Touch) }
        waitForIdle()
        if (counted()) {
            await("1 of the count") { onAllNodesWithText("1 / ", substring = true).fetchSemanticsNodes().isNotEmpty() }
            // Measured at rest: once tapped, the suggestion it moves to is drawn in while the bounds are read.
            assertTrue(dots().single().width >= 48f && dots().single().height >= 48f, "a finger's target: ${dots().single()}")
            onAllNodes(SemanticsMatcher("the count") { it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Suggestion 1 of") == true })[0]
                // As a screen reader presses it: the harness's click would be a pointer's, which brings the arrows back under it.
                .performSemanticsAction(SemanticsActions.OnClick)
            await("2 of the count") { onAllNodesWithText("2 / ", substring = true).fetchSemanticsNodes().isNotEmpty() }
        } else {
            val target = onAllNodes(SemanticsMatcher("the third dot") { it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Suggestion 3 of") == true })
            target.fetchSemanticsNodes().single()
            target[0].performClick()
            await("the third on show") { target.fetchSemanticsNodes().single().config.getOrNull(SemanticsProperties.Selected) == true }
        }
    }

    /** A narrow phone (360 dp): where its place stands is reported and drawn; nothing overlaps the buttons or leaves the window. */
    @Test
    fun aNarrowPhoneKeepsItsPlaceClearOfTheButtons() = phone(width = 360, height = 780) { _ ->
        val play = textBounds("Play")!!
        val pause = assertNotNullBounds("Stop moving through suggestions")
        val all = dots() + pause
        println("HERO360 play=$play place=${dots()} pause=$pause counted=${counted()}")
        assertTrue(all.none { overlaps(it, play) } && all.all { it.right <= 360f }, "clear of the buttons and inside the window: $all against $play")
        save("hero-phone-360")
    }

    @Test
    fun keysOnAPhoneKeepTheArrows() = phone(touch = false) { _ ->
        assertTrue(bounds("Previous suggestion") != null && bounds("Next suggestion") != null, "a way along for keys and a controller")
        val play = textBounds("Play")!!
        val all = dots() + listOfNotNull(bounds("Previous suggestion"), bounds("Next suggestion"), bounds("Stop moving through suggestions"))
        assertTrue(all.none { overlaps(it, play) }, "nothing over the buttons")
    }

    /**
     * A larger text size (130%) still keeps the place on the buttons' line where the platform's font leaves room for the count
     * beside them, and gives it a line above only where the words are too wide for that (`ButtonsAndDots`).
     */
    @Test
    fun aLargerTextKeepsThePlaceOnTheButtonsLine() = phone(fontScale = 1.3f) { _ ->
        val play = textBounds("Play")!!
        val pause = assertNotNullBounds("Stop moving through suggestions")
        val strip = dots() + pause
        val details = textBounds("Details")!!
        // The page's margin, the least gap after the buttons, and the count (72) with the pause (48), as the hero counts them.
        val fits = 412f - 16f - details.right - 16f >= 72f + 48f
        for (it in strip) {
            assertTrue(it.right <= 412f, "inside the window: $it")
            if (fits) {
                assertTrue(it.center.y in play.top..play.bottom && it.left >= details.right, "on the buttons' line, after them: $it against $details")
            } else {
                assertTrue(it.bottom <= play.top, "above the buttons, not over them: $it against $play")
            }
        }
        if (System.getProperty("os.name").startsWith("Windows")) assertTrue(fits, "Windows' own font leaves the room: $details")
        save("hero-phone-text-130")
    }

    /** At 200% on a 360 dp phone Play and Details fill the line: the place and the pause go above them, never over them. */
    @Test
    fun largeTextGivesTheDotsALineOfTheirOwnAboveTheButtons() = phone(width = 360, height = 780, fontScale = 2f) { _ ->
        val play = textBounds("Play")!!
        val dots = dots()
        val pause = assertNotNullBounds("Stop moving through suggestions")
        for (dot in dots + pause) {
            assertTrue(dot.bottom <= play.top, "above the buttons, not beside them: $dot against $play")
            assertTrue(dot.right <= 360f, "inside the window: $dot")
        }
        save("hero-phone-large-text")
    }

    @Test
    fun withEverySourceAwayAPhoneSaysItOnce() {
        val sources = twoSources()
        sources.setAway(sources.other, true)
        sources.setAway(sources.world.source, true)
        phone(sources.world) { _ ->
            await("not connected, in the facts") { has("Not connected", substring = true) }
            assertTrue(!has("None of your sources is connected", substring = true), "not said a second time")
            assertTrue(!has("Play"), "nothing to press Play on")
            assertTrue(onAllNodesWithText("Sources").fetchSemanticsNodes().isNotEmpty(), "the way to what is wrong")
            save("hero-phone-away")
        }
    }

    @Test
    fun theFirstRowStartsInTheUpperPartOfAPhone() = phone(width = 412, height = 915) { _ ->
        // The hero leaves the first row's title on screen with room for its cards (HOME-08), with its controls on one line less.
        val first = listOf("Continue Watching", "Recently Added").mapNotNull { textBounds(it) }.minBy { it.top }
        assertTrue(first.top < 915f * 0.72f, "the first row begins high enough to be seen: ${first.top}")
    }

    private fun DesktopComposeUiTest.assertNotNullBounds(description: String): Rect =
        bounds(description) ?: throw AssertionError("no \"$description\" on screen")
}
