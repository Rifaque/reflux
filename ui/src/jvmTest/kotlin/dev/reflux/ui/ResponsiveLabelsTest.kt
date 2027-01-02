package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.CARD_CAPTION
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Layout-driven truncation, across the widths between a phone and a desktop and the text sizes Android offers: no name in the
 * navigation, and none of a page's headings, tabs, actions or settings, is cut short with an ellipsis, however much room the
 * window has; Home's rows show whole cards. Windows are sizes in dp, never devices: what decides the layout is the room.
 * A render is the toolkit's own drawing on a computer: it proves layout, not a device's screen, its fonts or its bars.
 */
@OptIn(ExperimentalTestApi::class)
class ResponsiveLabelsTest {
    /** A window: its width and height in dp, and the system's text size. */
    data class Window(val width: Int, val height: Int, val fontScale: Float) {
        override fun toString() = "${width}x$height@$fontScale"
    }

    private val navigationNames = setOf("Home", "Movies", "Shows", "Collections", "Search", "Downloads", "Sources", "Settings", "Profiles")

    /**
     * The texts whose layout ran out of room: more lines than they may show, or one line given less than its words need. (The
     * toolkit's own `hasVisualOverflow` is true of every text with a line limit on the desktop, and Skia does not report an ellipsis.)
     */
    private fun DesktopComposeUiTest.cut(): List<String> =
        onAllNodes(SemanticsMatcher("text") { it.config.contains(SemanticsActions.GetTextLayoutResult) }, useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { node ->
            if (node.boundsInRoot.isEmpty) return@mapNotNull null
            val results = mutableListOf<TextLayoutResult>()
            node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
            results.singleOrNull()?.takeIf {
                it.layoutInput.text.text.isNotEmpty() && (it.didOverflowHeight || it.lineCount == 1 && it.size.width + 1f < it.multiParagraph.maxIntrinsicWidth)
            }?.layoutInput?.text?.text
        }

    /** What stands between a work's facts ("2022  ·  50m  ·  TV-MA"). */
    private val FACTS = "  ·  "

    /** What is the viewer's own or the library's: a work's title, its facts and its description are content, cut by design. */
    private fun isContent(text: String, titles: Set<String>): Boolean =
        titles.any { it in text } || text.length > 60 || text.length == 1 || text.matches(Regex("\\d{4}")) || FACTS in text

    private fun DesktopComposeUiTest.wholeCards(window: Window): List<Int> =
        onAllNodesWithTag(CARD_CAPTION).fetchSemanticsNodes().map { it.boundsInRoot }
            .filter { it.top >= 0 && it.top < window.height && it.left >= 0 && it.right <= window.width }.groupBy { it.top.toInt() }.map { it.value.size }

    private fun check(window: Window): List<String> {
        val world = DownloadsWorld()
        val failures = mutableListOf<String>()
        screen(world.world, world.platform, width = window.width, height = window.height, fontScale = window.fontScale) { app ->
            with(world) { begin(app) }
            runOnIdle { app.onSignal(dev.reflux.core.input.InputSignal.Touch) }
            val titles = world.world.library.movies().map { it.item.title }.toSet() + world.world.library.shows().map { it.item.title }
            awaitText("Recently Added")
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            fun labels(where: String) {
                val words = cut().filter { it in navigationNames || !isContent(it, titles) }.distinct()
                if (words.isNotEmpty()) failures += "$window $where: $words"
            }
            labels("Home, nothing downloading")
            // The navigation keeps its own width and the page the rest: at least two whole cards in each of Home's rows.
            val rail = onNodeWithTag(NAVIGATION_COLUMN).fetchSemanticsNode().boundsInRoot.width
            if (rail > window.width / 3f + 1f) failures += "$window: the navigation is $rail dp of ${window.width}"
            val cards = wholeCards(window)
            if (cards.isEmpty() || cards.any { it < 2 }) failures += "$window: Home's rows show $cards whole cards"
            // A download under way changes the navigation's state and nothing of its size.
            kotlinx.coroutines.runBlocking { with(world.offline) { enqueue(planFor(listOf(world.ronin))) } }
            for ((destination, words) in listOf(
                Destination.Downloads to "Ronin", Destination.Settings to "Search settings", Destination.Sources to "Add media", Destination.Profiles to "Watching now",
            )) {
                runOnIdle { app.go(destination) }
                awaitText(words)
                mainClock.advanceTimeBy(1_500)
                waitForIdle()
                labels(destination.toString())
                val now = onNodeWithTag(NAVIGATION_COLUMN).fetchSemanticsNode().boundsInRoot.width
                if (now != rail) failures += "$window: the navigation went from $rail to $now dp with a download under way"
            }
        }
        return failures
    }

    /** B-390: what every profile has in its navigation is there whole, on a tablet too low for it at its usual distance as on any other. */
    @Test
    fun aLowTabletsRailShowsEveryPlaceWhole() {
        for ((width, height) in listOf(960 to 600, 1024 to 700, 1100 to 800)) DownloadsWorld().let { world -> screen(world.world, world.platform, width, height, bars = SystemBars(top = 24.dp)) { app ->
            with(world) { begin(app) }
            runOnIdle { app.onSignal(dev.reflux.core.input.InputSignal.Touch) }
            awaitText("Recently Added")
            val rail = onNodeWithTag(NAVIGATION_RAIL, useUnmergedTree = true).fetchSemanticsNode()
            val places = app.navigationDestinations.map { place -> onNode(hasText(label(app, place)) and hasAnyAncestor(hasTestTag(NAVIGATION_RAIL))).fetchSemanticsNode() }
            assertEquals(8, places.size)
            for (place in places) {
                assertEquals(place.size.height.toFloat(), place.boundsInRoot.height, 1f, "$width x $height: $place is not cut")
                assertTrue(place.size.height >= 48, "$width x $height: room for a finger")
            }
            assertTrue(places.last().boundsInRoot.bottom <= rail.boundsInRoot.bottom, "$width x $height")
            save("rail-$width-$height")
        } }
    }

    @Test
    fun portraitTabletsKeepEveryLabelWhole() {
        val failures = listOf(Window(600, 960, 1f), Window(600, 960, 1.3f), Window(600, 960, 2f), Window(700, 1000, 1.3f), Window(840, 1200, 1f), Window(840, 1200, 2f)).flatMap(::check)
        assertEquals(emptyList(), failures)
    }

    @Test
    fun landscapeTabletsAndDesktopsKeepEveryLabelWhole() {
        val failures = listOf(
            Window(840, 600, 1.3f), Window(960, 600, 1f), Window(960, 600, 1.3f), Window(960, 600, 2f), Window(1024, 768, 1.3f), Window(1280, 800, 1f), Window(1280, 800, 1.3f),
        ).flatMap(::check)
        assertEquals(emptyList(), failures)
    }
}
