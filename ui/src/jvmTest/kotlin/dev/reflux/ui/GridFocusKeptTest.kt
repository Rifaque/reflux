package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.Key
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * B-222 and B-223: a poster grid keeps its columns and its focus. Coming back from a film's page on a phone, whose
 * Select key is a controller's (B-223), and a fast run of Down presses (B-222), both leave the viewer in the column and on
 * the card they were on.
 */
@OptIn(ExperimentalTestApi::class)
class GridFocusKeptTest {
    private fun world() = populated().also { world ->
        for (i in 10..170) world.file("Film $i (2001).mkv")
        kotlinx.coroutines.runBlocking { world.pipeline.refresh() }
    }

    private fun DesktopComposeUiTest.focusedNode(): SemanticsNode = onNode(isFocused()).fetchSemanticsNode()

    /** What the focused card is called: its merged words. */
    private fun SemanticsNode.words(): String =
        (config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString() ?: "") + "|" +
            (config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text } ?: "")

    /** How many cards stand in the row of the focused one: the grid's columns, once it has more than one row. */
    private fun DesktopComposeUiTest.columns(): Int {
        val card: Rect = focusedNode().boundsInRoot
        return onAllNodes(SemanticsMatcher("a card in the row") { it.config.contains(SemanticsProperties.Focused) }, useUnmergedTree = false)
            .fetchSemanticsNodes().count { kotlin.math.abs(it.boundsInRoot.top - card.top) < 20f && it.boundsInRoot.width in card.width * 0.8f..card.width * 1.2f && it.boundsInRoot.height > 100f }
    }

    private fun DesktopComposeUiTest.key(app: AppState, key: Key, times: Int = 1, settle: Boolean = true) {
        repeat(times) {
            remote(app, key)
            if (settle) {
                mainClock.advanceTimeBy(300)
                waitForIdle()
            }
        }
    }

    /** The poster width a card has in the grid. */
    private fun DesktopComposeUiTest.cardWidth(): Float = focusedNode().boundsInRoot.width

    /**
     * B-223 (Nothing Phone (2a), upright, 3 columns): Select as a phone's keys deliver it (a remote's centre key) is a controller's, and
     * the layout answers with the larger posters, two across. Back from the film's page then came to a grid in which the card chosen
     * lay beyond what was composed: focus went to another card, and the grid showed another place. The card chosen has focus again,
     * in sight.
     */
    @Test
    fun backFromAFilmsPageOnAPhoneComesBackToTheCardThatWasChosen() {
        screen(world(), FakePlatform(), width = 412, height = 915) { app ->
            runOnIdle { app.onSignal(InputSignal.Touch) }
            runOnIdle { app.go(Destination.Movies) }
            await("Movies") { app.navigator.current == Destination.Movies }
            waitForIdle()
            key(app, Key.ARROW_DOWN, 4)
            key(app, Key.ARROW_RIGHT)
            key(app, Key.ARROW_DOWN, 2)
            val before = focusedNode().words()
            val width = cardWidth()
            remote(app, Key.DPAD_CENTER)
            await("the film's page") { app.navigator.current is Destination.Details }
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            remote(app, Key.BACK)
            await("Movies again") { app.navigator.current == Destination.Movies }
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            assertTrue(cardWidth() > width, "the posters are the controller's larger ones now (the layout answered Select)")
            assertEquals(before, focusedNode().words(), "focus is on the card that was chosen")
            val bounds = focusedNode().boundsInRoot
            assertTrue(bounds.top >= 0f && bounds.bottom <= 915f, "the card is in sight: $bounds")
        }
    }

    /**
     * The same on a phone on its side, where little more than one row of posters is in sight (B-283's walk on a Nothing Phone (2a)):
     * each time the page is left and come back to, the card that was chosen has focus and is in sight.
     */
    @Test
    fun onAPhoneOnItsSideEveryReturnIsToTheCardThatWasChosen() {
        for (down in listOf(0, 1, 4)) screen(world(), FakePlatform(), width = 918, height = 412) { app ->
            runOnIdle { app.onSignal(InputSignal.Touch) }
            runOnIdle { app.go(Destination.Movies) }
            await("Movies") { app.navigator.current == Destination.Movies }
            waitForIdle()
            key(app, Key.ARROW_DOWN)
            repeat(4) { if (focusedNode().boundsInRoot.height < 120f) key(app, Key.ARROW_DOWN) }
            key(app, Key.ARROW_DOWN, down)
            key(app, Key.ARROW_RIGHT, 5)
            val chosen = focusedNode().words()
            repeat(4) { round ->
                remote(app, Key.DPAD_CENTER)
                await("the film's page, round $round") { app.navigator.current is Destination.Details }
                mainClock.advanceTimeBy(1_500)
                waitForIdle()
                remote(app, Key.BACK)
                await("Movies again") { app.navigator.current == Destination.Movies }
                mainClock.advanceTimeBy(1_500)
                waitForIdle()
                assertEquals(chosen, focusedNode().words(), "$down down, round $round: focus is on the card that was chosen")
                val bounds = focusedNode().boundsInRoot
                assertTrue(bounds.bottom > 0f && bounds.top < 412f, "$down down, round $round: the card is in sight: $bounds")
            }
        }
    }

    /** B-212 on a phone on its side: Menu, a remote's key, makes every card larger; Quick View closed, focus is on its card again. */
    @Test
    fun quickViewClosedOnAPhoneOnItsSideFocusIsOnItsCard() {
        for (along in listOf(0, 3, 6, 9)) screen(world(), FakePlatform(), width = 918, height = 412) { app ->
            runOnIdle { app.onSignal(InputSignal.Touch) }
            waitForIdle()
            key(app, Key.ARROW_DOWN)
            repeat(6) { if (focusedNode().boundsInRoot.height < 120f) key(app, Key.ARROW_DOWN) }
            key(app, Key.ARROW_RIGHT, along)
            val chosen = focusedNode().words()
            remote(app, Key.MENU)
            await("Quick View over $chosen") { app.quickView != null }
            mainClock.advanceTimeBy(900)
            waitForIdle()
            remote(app, Key.BACK)
            await("it closed") { app.quickView == null }
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            assertEquals(chosen, focusedNode().words(), "$along along: focus is on the card again")
        }
    }

    /**
     * B-223 with nothing changing: a controller throughout, the grid comes back as it was left, the same columns, the same card in the
     * same place. This is AC-DETAIL-01-4 (Back returns to the same card in the same place) for a library grid; Home's rows are
     * `HomeFocusTest`'s.
     */
    @Test
    fun backFromAFilmsPageWithAControllerComesBackToTheSameGrid() {
        screen(world(), FakePlatform(), width = 412, height = 915) { app ->
            runOnIdle { app.go(Destination.Movies) }
            await("Movies") { app.navigator.current == Destination.Movies }
            waitForIdle()
            fun press(button: dev.reflux.core.input.GamepadButton) {
                runOnIdle { app.onGamepadButton(button, dev.reflux.core.input.ControllerFamily.XBOX) }
                waitForIdle()
                mainClock.advanceTimeBy(400)
                waitForIdle()
            }
            press(dev.reflux.core.input.GamepadButton.DPAD_DOWN)
            repeat(6) { press(dev.reflux.core.input.GamepadButton.DPAD_DOWN) }
            press(dev.reflux.core.input.GamepadButton.DPAD_RIGHT)
            val before = focusedNode().words()
            val bounds = focusedNode().boundsInRoot
            val columnsBefore = columns()
            press(dev.reflux.core.input.GamepadButton.FACE_SOUTH)
            await("the film's page") { app.navigator.current is Destination.Details }
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            press(dev.reflux.core.input.GamepadButton.FACE_EAST)
            await("Movies again") { app.navigator.current == Destination.Movies }
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            assertEquals(before, focusedNode().words(), "focus is on the card that was chosen")
            assertEquals(columnsBefore, columns(), "the grid has the columns it had")
            assertEquals(bounds.top, focusedNode().boundsInRoot.top, 2f, "the card is where it was")
        }
    }

    /** Where a card stands across the page: the column it is in. */
    private fun DesktopComposeUiTest.column(): Float = focusedNode().boundsInRoot.center.x

    /**
     * B-222 (Fire TV Stick 4K Plus, 182 films, five columns): from the fifth column, a burst of eight Down keys left focus in the
     * second, the next burst in the first. The toolkit's search, asked again before the frame that placed the cards the last move
     * brought into being, found them all at the corner of the grid. Every press goes one row down, in the column it was in, however
     * many frames pass between the presses (none, or one, two, three), and none is lost: the three bursts end where 24 presses made
     * one at a time end.
     */
    @Test
    fun aFastRunOfDownKeysKeepsTheColumnAndLosesNoPress() {
        var slow: String? = null
        screen(world(), FakePlatform(television = true), width = 960, height = 540) { app ->
            runOnIdle { app.go(Destination.Movies) }
            await("Movies") { app.navigator.current == Destination.Movies }
            waitForIdle()
            // A television's page starts on its first card by itself.
            await("the first card") { app.focusInPageForTest?.invoke() == true }
            key(app, Key.ARROW_RIGHT, 4)
            key(app, Key.ARROW_DOWN, 24)
            slow = focusedNode().words()
        }
        for (gap in listOf(0, 1, 2, 3)) screen(world(), FakePlatform(television = true), width = 960, height = 540) { app ->
            runOnIdle { app.go(Destination.Movies) }
            await("Movies") { app.navigator.current == Destination.Movies }
            waitForIdle()
            // A television's page starts on its first card by itself.
            await("the first card") { app.focusInPageForTest?.invoke() == true }
            key(app, Key.ARROW_RIGHT, 4)
            val start = column()
            mainClock.autoAdvance = false
            repeat(3) { burst ->
                repeat(8) {
                    runOnIdle { app.onKey(Key.ARROW_DOWN) }
                    repeat(gap) { mainClock.advanceTimeByFrame() }
                }
                repeat(80) { mainClock.advanceTimeByFrame() }
                assertEquals(start, column(), 1f, "the column is kept after burst ${burst + 1} (frames between presses: $gap)")
            }
            assertEquals(slow, focusedNode().words(), "no press was lost (frames between presses: $gap)")
            mainClock.autoAdvance = true
        }
    }
}
