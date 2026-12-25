package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import dev.reflux.core.input.Key
import dev.reflux.ui.screens.SEASON_IN_REACH
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** DETAIL-7: the list of episodes is the page, at every width, with what the source knows of each and nothing for what it does not. */
@OptIn(ExperimentalTestApi::class)
class EpisodePageTest {
    private val pageList = SemanticsMatcher("the page's list") { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null && it.config.getOrNull(SemanticsProperties.CollectionInfo) != null }

    /** An episode's own row: what is pressed to play it. */
    private val row = SemanticsMatcher("an episode's row") { node ->
        node.config.getOrNull(SemanticsActions.OnClick)?.label == "Play" && node.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text.startsWith("S") && " · E" in it.text }
    }

    private fun words(node: SemanticsNode) = node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }

    /** The rows in view: one composed beyond the window has no bounds. */
    private fun DesktopComposeUiTest.rows() = onAllNodes(row).fetchSemanticsNodes().filter { it.boundsInRoot.width > 0f }

    private fun open(world: SuitsWorld, width: Int, height: Int, season: Int = 1, television: Boolean = false, density: Float = 1f, fontScale: Float = 1f, block: DesktopComposeUiTest.(AppState) -> Unit) =
        screen(world.world, world.platform(television), width, height, density, fontScale) { app ->
            runOnIdle { app.navigator.open(Destination.Details(world.show, season = season)) }
            await("the page") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            block(app)
        }

    private fun DesktopComposeUiTest.toEpisode(name: String) {
        onNode(pageList).performScrollToNode(hasText(name, substring = true))
        waitForIdle()
    }

    /** AC-DETAIL-7-1: no column of the page is left empty beside the episodes, with long, short and missing descriptions. */
    @Test
    fun noRegionBesideTheEpisodesIsLargerThanOne() {
        val world = SuitsWorld()
        for ((width, height, columns) in listOf(Triple(1280, 800, 1), Triple(1920, 1080, 2), Triple(3840, 2160, 4))) for (season in 1..3) {
            open(world, width, height, season) { _ ->
                val name = if (season == 1) "Episode name 6" else if (season == 2) "Short 3" else "Bare 3"
                toEpisode(name)
                val list = onNode(pageList).fetchSemanticsNode().boundsInRoot
                val shown = rows().map { it.boundsInRoot }
                val tops = shown.map { it.top }.distinct().sorted()
                val first = shown.filter { it.top == tops.first() }.sortedBy { it.left }
                assertEquals(columns, first.size, "episodes side by side at $width, season $season")
                // Between two, and after the last, less than an episode's width is left; between lines, less than its height.
                first.zipWithNext { a, b -> assertTrue(b.left - a.right < a.width / 2, "a gap of ${b.left - a.right} at $width") }
                assertTrue(list.right - first.last().right < first.last().width / 2, "${list.right - first.last().right} left empty at the end at $width, season $season")
                tops.zipWithNext { a, b -> assertTrue(b - shown.filter { it.top == a }.maxOf { it.bottom } < shown.first().height, "lines apart at $width") }
                save("episodes-$width-season-$season")
            }
        }
        open(world, 960, 540, television = true, density = 2f) { _ ->
            toEpisode("Episode name 6")
            val list = onNode(pageList).fetchSemanticsNode().boundsInRoot
            val one = rows().first().boundsInRoot
            assertTrue(list.right - one.right < one.width / 4, "the television's episodes use the width: ${list.right - one.right} of ${list.width}")
        }
    }

    /** AC-DETAIL-7-2: what the source says is shown, and a row without it closes up, with nothing standing in. */
    @Test
    fun aRowSaysWhatIsKnownAndNothingForWhatIsNot() {
        val world = SuitsWorld()
        var told = 0f
        open(world, 1440, 900) { _ ->
            toEpisode("Errors and Omissions")
            val node = rows().first { "S1 · E2 · Errors and Omissions" in words(it) }
            val said = words(node)
            assertTrue("43m  ·  Jul 3, 2011" in said && said.any { it.startsWith("Mike juggles") }, "number, title, length, date and description: $said")
            told = node.size.height.toFloat()
        }
        open(world, 1440, 900, season = 3) { _ ->
            toEpisode("Bare 2")
            val node = rows().first { "S3 · E2 · Bare 2" in words(it) }
            assertEquals(listOf("S3 · E2 · Bare 2"), words(node), "its number and name, and nothing in place of the rest")
            assertTrue(node.size.height <= told, "no taller than one with everything: ${node.size.height} beside $told")
        }
    }

    /** AC-DETAIL-7-3: the episode Play would play is marked, its season is chosen and its progress said. */
    @Test
    fun theNextEpisodeAndItsSeasonAreToldAtAGlance() {
        val world = SuitsWorld()
        open(world, 1440, 900) { app ->
            runOnIdle { world.world.episodes("Suits").take(2).forEach { app.setWatched(it.item.id, true) } }
            await("what was watched") { onAllNodes(hasText("2 seen", substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            toEpisode("Inside Track")
            await("the mark") { rows().any { "Up next" in words(it) && "S1 · E3 · Inside Track" in words(it) } }
            assertEquals(1, rows().count { "Up next" in words(it) || "Continue" in words(it) })
            assertTrue(rows().first { "S1 · E2 · Errors and Omissions" in words(it) }.config.getOrNull(SemanticsProperties.StateDescription) == "Watched")
        }
    }

    /** AC-DETAIL-7-3: every episode of a long season is reached by the directions, side by side or in one line, and the season is above them. */
    @Test
    fun everyEpisodeIsReachedByTheDirections() {
        val world = SuitsWorld()
        for ((width, height, television) in listOf(Triple(1920, 1080, false), Triple(960, 540, true))) {
            open(world, width, height, television = television, density = if (television) 2f else 1f) { app ->
                val reached = sortedSetOf<Int>()
                fun note() {
                    val said = runCatching { words(onNode(isFocused()).fetchSemanticsNode()) }.getOrDefault(emptyList())
                    said.firstNotNullOfOrNull { Regex("""S1 · E(\d+) · """).find(it) }?.let { reached += it.groupValues[1].toInt() }
                }
                // Down to the seasons first: the header's actions above them are not what is walked here.
                var steps = 0
                while (runCatching { words(onNode(isFocused()).fetchSemanticsNode()).none { it.startsWith("Season 1") } }.getOrDefault(true) && steps++ < 10) remote(app, Key.ARROW_DOWN)
                steps = 0
                while (reached.size < 24 && steps++ < 60) {
                    remote(app, Key.ARROW_DOWN)
                    note()
                    // Across, past an episode's own button, to the episode beside, and back the same way: Left from a line's start is the navigation.
                    var across = 0
                    while (across < 5) {
                        val at = onNode(isFocused()).fetchSemanticsNode().id
                        remote(app, Key.ARROW_RIGHT)
                        note()
                        if (onNode(isFocused()).fetchSemanticsNode().id == at) break
                        across++
                    }
                    repeat(across) { remote(app, Key.ARROW_LEFT) }
                    note()
                }
                assertEquals((1..24).toList(), reached.toList(), "every episode takes focus at $width")
                steps = 0
                while (steps++ < 60 && runCatching { words(onNode(isFocused()).fetchSemanticsNode()).none { it.startsWith("Season 1") } }.getOrDefault(true)) {
                    remote(app, Key.ARROW_UP)
                }
                val there = onNode(isFocused()).fetchSemanticsNode()
                assertTrue(words(there).any { it.startsWith("Season") }, "and the way up ends at the seasons at $width")
            }
        }
    }

    /** A remote's Menu on an episode: its sheet, with the description whole, and focus comes back to the episode. */
    @Test
    fun theWholeDescriptionIsOpenedFromAnEpisodeAndFocusReturns() {
        val world = SuitsWorld()
        open(world, 960, 540, television = true, density = 2f) { app ->
            toEpisode("Errors and Omissions")
            val wanted = row and hasText("Errors and Omissions", substring = true)
            onNode(wanted).performSemanticsAction(SemanticsActions.RequestFocus)
            waitForIdle()
            remote(app, Key.MENU)
            await("the sheet") { onAllNodes(hasText("Mark as", substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(onAllNodes(hasText("Mike juggles", substring = true), useUnmergedTree = true).fetchSemanticsNodes().size >= 2, "the sheet says it too")
            save("episodes-tv-sheet")
            remote(app, Key.BACK)
            await("focus back") { runCatching { words(onNode(isFocused()).fetchSemanticsNode()).any { "Errors and Omissions" in it } }.getOrDefault(false) }
        }
    }

    /** AC-UX-25-3 on a tablet and a desktop: what a long press on an episode opens, a finger or a mouse opens from its button. */
    @Test
    fun anEpisodesButtonOpensItsSheetOnATabletAndADesktop() {
        val world = SuitsWorld()
        for ((width, height) in listOf(800 to 1280, 1280 to 800, 1920 to 1080)) open(world, width, height) { app ->
            runOnIdle { app.onSignal(dev.reflux.core.input.InputSignal.Touch) }
            toEpisode("Errors and Omissions")
            val more = onNode(hasContentDescription("More for", substring = true) and hasContentDescription("Errors and Omissions", substring = true))
            more.performTouchInput { click() }
            await("the sheet at $width") { onAllNodes(hasText("Mark as", substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(onAllNodes(hasText("Mike juggles", substring = true), useUnmergedTree = true).fetchSemanticsNodes().size >= 2, "the sheet has the whole description at $width")
            save("episodes-more-$width")
        }
    }

    /** Down a long season, a pointer keeps the season in reach and chooses another from there. */
    @Test
    fun aLongSeasonKeepsItsNameInReach() {
        val world = SuitsWorld()
        open(world, 1440, 900) { _ ->
            assertTrue(onAllNodes(hasTestTag(SEASON_IN_REACH)).fetchSemanticsNodes().isEmpty(), "not while the seasons are in view")
            toEpisode("Episode name 20")
            await("the season in reach") { onAllNodes(hasTestTag(SEASON_IN_REACH)).fetchSemanticsNodes().isNotEmpty() }
            save("episodes-season-in-reach")
            onNode(hasTestTag(SEASON_IN_REACH)).performClick()
            await("the seasons") { onAllNodes(hasText("6 episodes") and hasClickAction(), useUnmergedTree = false).fetchSemanticsNodes().isNotEmpty() || saysAnywhere("Seasons") }
        }
    }

    /** At the largest text and on every shape of window, nothing runs past the edge and one episode is enough for a page. */
    @Test
    fun largeTextAndOneEpisodeStayInTheWindow() {
        val world = SuitsWorld()
        for ((width, height, scale) in listOf(Triple(360, 800, 2f), Triple(800, 360, 1f), Triple(960, 600, 1f), Triple(1280, 800, 2f), Triple(2560, 1440, 1f))) {
            open(world, width, height, fontScale = scale) { app ->
                runOnIdle { app.navigator.back(); app.navigator.open(Destination.Details(world.solo)) }
                await("the one episode") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
                waitForIdle()
                runCatching { toEpisode("Only One") }
                onAllNodes(hasText("Only One", substring = true), useUnmergedTree = true).fetchSemanticsNodes().forEach {
                    assertTrue(it.boundsInRoot.left >= 0f && it.boundsInRoot.right <= width + 0.5f, "inside the window at $width x$scale: ${it.boundsInRoot}")
                }
            }
        }
    }
}
