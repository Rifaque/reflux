package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performMouseInput
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputModality
import dev.reflux.design.AdaptiveLayout
import dev.reflux.ui.components.CARD_CAPTION
import dev.reflux.ui.components.FocusRingReach
import dev.reflux.ui.components.STATE_MARK_INSET
import dev.reflux.ui.components.STATE_MARK_SIZE
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.cards
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Cards and chips as they are drawn (B-009, B-015, B-032, B-010): a focused card's ring never crosses its title or the
 * section's title above, cards in a row line up, a card's state marks never meet, and suggestion chips keep their rings
 * apart and come whole into view.
 */
@OptIn(ExperimentalTestApi::class)
class CardLayoutTest {
    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
    }

    private fun DesktopComposeUiTest.focused(): Rect = onNode(isFocused()).fetchSemanticsNode().boundsInRoot

    private fun Rect.overlaps(other: Rect) = left < other.right && other.left < right && top < other.bottom && other.top < bottom

    @Test
    fun aFocusedCardsRingNeverCrossesItsTitleOrTheRowsTitle() {
        for ((width, height) in listOf(1440 to 900, 1024 to 768, 960 to 540)) {
            screen(populated(), width = width, height = height) { app ->
                awaitText("Recently Added")
                press(app, GamepadButton.DPAD_DOWN)
                repeat(3) { step ->
                    press(app, GamepadButton.DPAD_DOWN)
                    // Let the lift and the words' step settle.
                    mainClock.advanceTimeBy(600)
                    waitForIdle()
                    val card = focused()
                    if (card.height < 100f) return@repeat
                    val ring = card.inflate(FocusRingReach.value)
                    val captions = onAllNodesWithTag(CARD_CAPTION).fetchSemanticsNodes().map { it.boundsInRoot }
                        .filter { it.left < card.right && card.left < it.right && it.top >= card.top }
                    assertTrue(captions.isNotEmpty(), "the focused card has its words beneath it")
                    val own = captions.minBy { it.top }
                    assertTrue(!ring.overlaps(own), "$width×$height step $step: the ring $ring crosses the title $own")
                    val headings = onAllNodes(SemanticsMatcher("heading") { it.config.contains(SemanticsProperties.Heading) }).fetchSemanticsNodes()
                        .map { it.boundsInRoot }.filter { it.bottom <= card.top + 1f && it.left < card.right + 400f }
                    headings.maxByOrNull { it.bottom }?.let { above ->
                        assertTrue(!ring.overlaps(above), "$width×$height step $step: the ring $ring reaches the row's title $above")
                    }
                }
            }
        }
    }

    @Test
    fun cardsInARowShareTheirTopAndBottom() {
        // B-015: with and without artwork (a generated card), and with a controller's larger cards.
        for (posters in listOf(true, false)) {
            screen(populated(), FakePlatform(posters = posters)) { app ->
                awaitText("Recently Added")
                for (directional in listOf(false, true)) {
                    if (directional) press(app, GamepadButton.DPAD_UP)
                    mainClock.advanceTimeBy(800)
                    waitForIdle()
                    val cards = onAllNodes(SemanticsMatcher("a card") { it.config.getOrNull(SemanticsProperties.Role) == Role.Button && it.boundsInRoot.height > 150f })
                        .fetchSemanticsNodes().map { it.boundsInRoot }
                        .filter { !it.overlaps(focusedOrEmpty()) }
                    val rows = cards.groupBy { (it.top / 20f).toInt() }.values.filter { it.size > 1 }
                    assertTrue(rows.isNotEmpty(), "rows of cards were found")
                    for (row in rows) {
                        val tops = row.map { it.top }
                        val bottoms = row.map { it.bottom }
                        assertTrue(tops.max() - tops.min() < 1f && bottoms.max() - bottoms.min() < 1f, "posters=$posters directional=$directional: $row")
                    }
                }
            }
        }
    }

    private fun DesktopComposeUiTest.focusedOrEmpty(): Rect = runCatching { focused() }.getOrDefault(Rect.Zero)

    private fun DesktopComposeUiTest.cards(): List<Rect> =
        onAllNodes(SemanticsMatcher("a card") { it.config.getOrNull(SemanticsProperties.Role) == Role.Button && it.boundsInRoot.height > 150f })
            .fetchSemanticsNodes().map { it.boundsInRoot }
            // Whole cards only: one cut off by the window's edge is narrower without being at rest.
            .filter { it.left > 1f && it.right < 1439f }

    @Test
    fun aRestingPointerNeverLiftsACardWhileAControllerHasFocus() {
        // B-042: hover and focus are separate states. The pointer rests on one card; the controller moves focus; only
        // the focused card is lifted, whatever card is under the pointer, and hover comes back with the pointer.
        screen(populated(), width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            mainClock.advanceTimeBy(800)
            waitForIdle()
            val target = cards().first { it.left > 300f }
            onRoot().performMouseInput { moveTo(Offset(target.center.x, target.center.y)) }
            mainClock.advanceTimeBy(800)
            waitForIdle()
            val hoveredWidth = cards().filter { it.center.y in target.top..target.bottom }.maxOf { it.width }
            val restWidth = cards().filter { it.center.y in target.top..target.bottom }.minOf { it.width }
            assertTrue(hoveredWidth > restWidth + 1f, "under the pointer, hover lifts the card ($hoveredWidth against $restWidth)")
            for (button in listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_RIGHT, GamepadButton.DPAD_RIGHT, GamepadButton.DPAD_UP)) {
                press(app, button)
                mainClock.advanceTimeBy(800)
                waitForIdle()
                val focus = focusedOrEmpty()
                val rows = cards().filter { !it.overlaps(focus) }.groupBy { (it.top / 20f).toInt() }.values.filter { it.size > 1 }
                for (row in rows) {
                    val widths = row.map { it.width }
                    assertTrue(widths.max() - widths.min() < 1f, "after $button only the focused card is lifted, not the one under the pointer: $row")
                }
            }
            // The pointer used again: hover is shown again.
            val under = cards().first { it.left > 300f }
            for (dx in listOf(30f, 60f, 90f, 60f, 30f, 0f)) {
                onRoot().performMouseInput { moveTo(Offset(under.center.x + dx, under.center.y)) }
                mainClock.advanceTimeBy(16)
            }
            // The travel the window reports (the test's synthetic moves carry no position change of their own).
            runOnIdle { app.onSignal(dev.reflux.core.input.InputSignal.PointerMove(40f, 0f)) }
            mainClock.advanceTimeBy(800)
            waitForIdle()
            assertTrue(app.input.modality == InputModality.POINTER, "the pointer took over")
            val row = cards().filter { it.center.y in under.top - 40f..under.bottom + 40f }
            assertTrue(row.maxOf { it.width } > row.minOf { it.width } + 1f, "hover lifts again once the pointer is in use: $row")
        }
    }

    @Test
    fun aCardsStateMarksNeverMeetOnTheNarrowestCard() {
        // B-032: not connected sits at the top start, watched at the top end, each a fixed small mark.
        val narrowest = listOf(
            AdaptiveLayout.profile(360f, 800f, false, InputModality.TOUCH),
            AdaptiveLayout.profile(700f, 1000f, false, InputModality.TOUCH),
            AdaptiveLayout.profile(960f, 540f, true, InputModality.DIRECTIONAL),
            AdaptiveLayout.profile(1440f, 900f, false, InputModality.POINTER),
        ).minOf { it.posterWidthDp }
        val needed = 2 * (STATE_MARK_SIZE.value + STATE_MARK_INSET.value)
        assertTrue(needed + 8f <= narrowest, "two marks need $needed dp; the narrowest card is $narrowest dp")
    }

    @Test
    fun suggestionChipsKeepTheirRingsApartAndScrollWholeIntoView() {
        // B-010: on a desktop window and on a phone. An empty field offers its genres as tiles with pictures since
        // SEARCH-02 (the suggestions above them are rows, and only after something has been finished).
        for ((width, height) in listOf(1440 to 900, 412 to 900)) {
            screen(populated(), width = width, height = height) { app ->
                awaitText("Recently Added")
                runOnIdle { app.go(Destination.Search) }
                await("the field") { app.textInputActive }
                await("the genres") { onAllNodes(hasTestTag("genre")).fetchSemanticsNodes().size >= 3 }
                press(app, GamepadButton.DPAD_DOWN)
                repeat(8) {
                    mainClock.advanceTimeBy(400)
                    waitForIdle()
                    val tile = focused()
                    assertTrue(tile.left >= 0f && tile.right <= width.toFloat(), "$width: the focused tile is whole on screen ($tile)")
                    val tiles = onAllNodes(hasTestTag("genre")).fetchSemanticsNodes().map { it.boundsInRoot }
                    // A focused tile's ring never reaches its neighbour: tiles in a row, and the rows, are further apart than it reaches.
                    val lines = tiles.groupBy { (it.center.y / 8f).toInt() }.toSortedMap().values.toList()
                    lines.forEach { line -> line.sortedBy { it.left }.zipWithNext().forEach { (a, b) -> assertTrue(b.left - a.right > FocusRingReach.value, "$width: tiles $a and $b are apart") } }
                    lines.zipWithNext().forEach { (a, b) -> assertTrue(b.minOf { it.top } - a.maxOf { it.bottom } > FocusRingReach.value, "$width: rows are apart") }
                    press(app, GamepadButton.DPAD_RIGHT)
                }
            }
        }
    }

    /**
     * B-369: a show's new episodes are said on its own line, where another card has its year, in words and with nothing over the artwork;
     * a profile that wants no such line has them on the picture, in words too, clear of its corner and its edges.
     */
    @Test
    fun newEpisodesAreSaidInWordsAndNotOverTheArtwork() {
        val world = populated()
        val cards = kotlinx.coroutines.runBlocking { world.library.shows() }.first().let { show -> listOf(0, 1, 12, 240).map { world.library.cards(listOf(show.copy(newEpisodes = it))).single() } }
        for (size in listOf(ReviewSize.PHONE, ReviewSize.SMALL_TABLET, ReviewSize.DESKTOP, ReviewSize.TELEVISION)) {
            for (captions in listOf(dev.reflux.library.CaptionStyle.TITLE_AND_YEAR, dev.reflux.library.CaptionStyle.NONE_ON_HOVER)) {
                component(FakePlatform(television = size.television), size.width, size.height, size.density, content = {
                    androidx.compose.runtime.CompositionLocalProvider(dev.reflux.ui.components.LocalLibraryLook provides dev.reflux.library.LibraryPresentation(captions = captions)) {
                        androidx.compose.foundation.layout.FlowRow(androidx.compose.ui.Modifier.padding(24.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)) {
                            cards.forEachIndexed { index, card -> dev.reflux.ui.components.PosterCard(card, {}, focusKey = "$index") }
                        }
                    }
                }) {
                    val name = size.name.lowercase()
                    waitForIdle()
                    save("card-new-$name-${captions.name.lowercase()}")
                    val said = onAllNodesWithTag(dev.reflux.ui.components.CARD_NEW, useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot }
                    assertTrue(said.size == 3, "$name $captions: said for those that have any: $said")
                    val posters = onAllNodes(SemanticsMatcher("a card") { it.config.getOrNull(SemanticsProperties.Role) == Role.Button }).fetchSemanticsNodes().map { it.boundsInRoot }.drop(1)
                    for ((poster, words) in posters.zip(said)) {
                        if (captions == dev.reflux.library.CaptionStyle.NONE_ON_HOVER) assertTrue(words.left > poster.left + 4f && words.right <= poster.right && words.height < poster.height / 4, "$name: $words within $poster")
                        else assertTrue(words.top >= poster.bottom && words.right <= poster.right + 1f, "$name: $words beneath $poster")
                    }
                }
            }
        }
    }
}
