package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** How a phone's episodes stand in their list (B-181): close together, each one's words beside its picture, whatever is known of it. */
@OptIn(ExperimentalTestApi::class)
class EpisodeListLayoutTest {
    private val pageList = SemanticsMatcher("the page's list") { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null && it.config.getOrNull(SemanticsProperties.CollectionInfo) != null }

    private fun open(world: SuitsWorld, width: Int, height: Int, season: Int = 1, television: Boolean = false, fontScale: Float = 1f, block: DesktopComposeUiTest.(AppState) -> Unit) =
        screen(world.world, world.platform(television), width, height, 2f, fontScale) { app ->
            runOnIdle {
                world.world.episodes("Suits").take(2).forEach { app.setWatched(it.item.id, true) }
                app.navigator.open(Destination.Details(world.show, season = season))
            }
            await("the page") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            block(app)
        }

    private fun DesktopComposeUiTest.reach(matcher: SemanticsMatcher) {
        await("$matcher on the page") { runCatching { onNode(pageList).performScrollToNode(matcher) }.isSuccess }
        waitForIdle()
    }

    private fun DesktopComposeUiTest.row(start: String): Rect =
        onNode(SemanticsMatcher("the row of $start") { node ->
            node.config.getOrNull(SemanticsActions.OnClick)?.label == "Play" && node.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text.startsWith(start) }
        }).fetchSemanticsNode().let { Rect(it.positionInRoot, androidx.compose.ui.geometry.Size(it.size.width.toFloat(), it.size.height.toFloat())) }

    private fun DesktopComposeUiTest.said(start: String) = onNode(SemanticsMatcher("the row of $start") { node ->
        node.config.getOrNull(SemanticsActions.OnClick)?.label == "Play" && node.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text.startsWith(start) }
    }).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }

    /** One episode follows another with only the room a focus ring needs between them, whatever is known of them, upright and on its side. */
    @Test
    fun episodesFollowOneAnotherClosely() {
        val world = SuitsWorld()
        for ((width, height) in listOf(360 to 780, 412 to 915, 915 to 412)) for ((season, name) in listOf(1 to "Episode name", 2 to "Short", 3 to "Bare")) {
            open(world, width, height, season) { _ ->
                val at = if (season == 1) 11 else 2
                reach(hasText("${at + 1}. $name", substring = true) and hasClickAction())
                val a = row("$at. $name")
                val b = row("${at + 1}. $name")
                assertEquals(a.height, b.height, "rows of one height at $width, season $season")
                val gap = (b.top - a.bottom) / 2f
                assertTrue(gap in 8f..12f, "the gap at $width, season $season: $gap dp")
                assertTrue((b.top - a.top) / 2f <= 105f, "an episode takes ${(b.top - a.top) / 2f} dp at $width, season $season")
                assertTrue(a.height / 2f >= 48f, "a finger's target")
            }
        }
    }

    /** What an episode is about is not in its row; its number, name, length and date are, and nothing stands in for what is not known. */
    @Test
    fun aRowSaysItsNameLengthAndDateAndNoMore() {
        val world = SuitsWorld()
        open(world, 360, 780) { _ ->
            reach(hasText("3. Inside Track", substring = true) and hasClickAction())
            assertEquals(listOf("3. Inside Track", "43m  ·  Jul 4, 2011"), said("3. Inside Track"))
        }
        open(world, 360, 780, season = 3) { _ ->
            reach(hasText("2. Bare 2", substring = true) and hasClickAction())
            assertEquals(listOf("2. Bare 2"), said("2. Bare 2"))
        }
    }

    /** A title that does not fit is cut after two lines, and its row is hardly taller than the others. */
    @Test
    fun aLongTitleKeepsToTwoLines() = open(SuitsWorld(), 360, 780) { _ ->
        reach(hasText("9. Episode name 9", substring = true) and hasClickAction())
        val long = row("${SuitsCatalog.LONG_TITLE}. The One")
        val usual = row("9. Episode name 9")
        assertTrue(long.height <= usual.height * 1.2f, "${long.height} beside ${usual.height}")
    }

    /** The last episode of a season, and what follows it, can be brought clear of the navigation that floats over the page's end. */
    @Test
    fun theEndOfTheListIsClearOfTheNavigation() {
        val world = SuitsWorld()
        for ((width, height) in listOf(360 to 780, 412 to 915)) open(world, width, height, season = 3) { _ ->
            reach(hasText("4. Bare 4") and hasClickAction())
            val last = clearOfTheBar("4. Bare 4").fetchSemanticsNode().boundsInRoot
            val bar = onAllNodes(hasContentDescription("Home") and hasClickAction()).fetchSemanticsNodes().map { it.boundsInRoot }.firstOrNull { it.top > height * 2 * 0.8f }
            assertTrue(bar != null && last.bottom <= bar.top, "the last episode ($last) is above the navigation ($bar)")
        }
    }

    /** The list at every size, to be looked at. */
    @Test
    fun picturesAtEverySize() {
        val world = SuitsWorld()
        for ((name, width, height) in listOf(Triple("phone-360", 360, 780), Triple("phone-412", 412, 915), Triple("phone-side", 915, 412), Triple("tablet", 800, 1280), Triple("tablet-side", 1280, 800), Triple("desktop", 1440, 900))) {
            for (season in 1..3) open(world, width, height, season) { _ ->
                reach(hasText(if (season == 1) "Episode name 9" else if (season == 2) "Short 5" else "Bare 4", substring = true) and hasClickAction())
                save("episode-list-$name-season-$season")
            }
        }
        open(world, 960, 540, television = true) { _ -> reach(hasText("Episode name 9", substring = true) and hasClickAction()); save("episode-list-tv") }
        open(world, 360, 780, fontScale = 2f) { _ -> reach(hasText("Episode name 9", substring = true) and hasClickAction()); save("episode-list-phone-360-text-200") }
    }
}
