package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithTag
import dev.reflux.core.input.Key
import dev.reflux.library.CaptionStyle
import dev.reflux.library.CardShape
import dev.reflux.library.LibraryPresentation
import dev.reflux.library.OpeningPage
import dev.reflux.library.PosterSize
import dev.reflux.library.setLibraryPresentation
import dev.reflux.ui.components.CARD_CAPTION
import dev.reflux.ui.components.CARD_NAME
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** B-344: what Settings, Library offers is what the library does: poster size, wide cards, captions, and the page Reflux opens on. */
@OptIn(ExperimentalTestApi::class)
class LibraryLookTest {
    /** The page's first card. */
    private fun DesktopComposeUiTest.film(app: AppState): SemanticsNode? {
        val titles = app.library.movies().map { it.item.title }
        return onAllNodes(hasContentDescription("", substring = true)).fetchSemanticsNodes().firstOrNull { node ->
            node.config.getOrNull(SemanticsProperties.ContentDescription)?.first()?.let { said -> titles.any { said.startsWith("$it, ") } } == true
        }
    }

    private fun DesktopComposeUiTest.movies(app: AppState) {
        await("the profile") { app.activeProfile != null }
        runOnIdle { app.go(Destination.Movies) }
        await("the films") { film(app) != null }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
    }

    private fun looked(look: LibraryPresentation, width: Int, height: Int, name: String, touch: Boolean = false, check: DesktopComposeUiTest.(AppState) -> Unit) {
        val world = populated().also { it.library.setLibraryPresentation(look) }
        screen(world, FakePlatform(startsWithTouch = touch), width, height) { app ->
            movies(app)
            save("look-$name-$width")
            check(app)
        }
    }

    @Test
    fun everySizeIsAnotherSizeOnEveryWindow() {
        for ((width, height) in listOf(360 to 780, 412 to 915, 777 to 1164, 1440 to 900)) {
            val widths = PosterSize.entries.map { size ->
                var card = 0
                looked(LibraryPresentation(size = size), width, height, "size-${size.key}", touch = width < 1000) { app -> card = film(app)!!.size.width }
                card
            }
            assertTrue(widths[0] < widths[1] && widths[1] < widths[2], "$width: $widths")
        }
    }

    @Test
    fun wideCardsAreWideAndStandClearOfEachOther() {
        for ((width, height) in listOf(360 to 780, 915 to 412, 777 to 1164, 1440 to 900)) looked(LibraryPresentation(shape = CardShape.WIDE), width, height, "wide", touch = width < 1000) { app ->
            val card = film(app)!!.size
            assertEquals(16f / 9f, card.width / card.height.toFloat(), 0.03f)
            assertTrue(card.width >= 140, "$width: $card")
        }
    }

    @Test
    fun captionsSayWhatWasChosen() {
        fun words(app: DesktopComposeUiTest) = app.onAllNodesWithTag(CARD_CAPTION).fetchSemanticsNodes().map { it.size.height }
        var both = 0
        looked(LibraryPresentation(), 1440, 900, "captions-both") { both = words(this).max() }
        looked(LibraryPresentation(captions = CaptionStyle.TITLE), 1440, 900, "captions-title") {
            val heights = words(this)
            assertEquals(1, heights.distinct().size, "every card's words are as tall, whatever marks they carry")
            assertTrue(heights.max() < both * 0.7f, "one line instead of two: $heights, $both")
        }
        looked(LibraryPresentation(captions = CaptionStyle.NONE_ON_HOVER), 1440, 900, "captions-none") { app ->
            assertEquals(0, words(this).size)
            assertEquals(0, onAllNodesWithTag(CARD_NAME, useUnmergedTree = true).fetchSemanticsNodes().size)
            // Still said to a screen reader, and written on the card that has focus.
            assertTrue(film(app) != null)
            repeat(6) { if (onAllNodes(isFocused()).fetchSemanticsNodes().none { it.config.getOrNull(SemanticsProperties.ContentDescription) != null && it.size.height > 150 }) { runOnIdle { app.onKey(Key.ARROW_DOWN) }; waitForIdle() } }
            save("look-captions-none-focused")
        }
    }

    @Test
    fun refluxOpensOnThePageChosenAndBackLeadsHome() {
        for ((page, destination) in listOf(OpeningPage.MOVIES to Destination.Movies, OpeningPage.SHOWS to Destination.Shows)) {
            val world = populated().also { it.library.setLibraryPresentation(LibraryPresentation(opensOn = page)) }
            screen(world) { app ->
                await("$page") { app.navigator.current == destination }
                runOnIdle { app.navigator.back() }
                await("Home") { app.navigator.current == Destination.Home }
            }
        }
        // Nothing to keep copies with: a choice made elsewhere does not lead to a page that is not there.
        val world = populated().also { it.library.setLibraryPresentation(LibraryPresentation(opensOn = OpeningPage.DOWNLOADS)) }
        screen(world) { app ->
            awaitText("Recently Added")
            assertEquals(Destination.Home, app.navigator.current)
        }
    }
}
