package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.unit.IntSize
import dev.reflux.library.HomeLayout
import dev.reflux.library.HomeSection
import dev.reflux.ui.state.HomeModel
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** AC-HOME-13-2: where little was added lately, Recently Added is filled as far as the page is wide, and follows the window. */
@OptIn(ExperimentalTestApi::class, androidx.compose.ui.InternalComposeUiApi::class)
class RecentlyAddedFitsTest {
    /** Forty films of long ago and [new] of this week. */
    private fun world(new: Int) = TestWorld(metadata = false).also { world ->
        val names = ('A'..'Z').flatMap { a -> listOf("a", "o", "u").map { "$a${it}la" } }
        for (at in 0 until 40 + new) {
            val name = "Film ${names[at]} (2001).mkv"
            world.file(name)
            if (at < 40) world.mediaRoot().resolve(name).setLastModified(world.clock - (10 + at) * 86_400_000L)
        }
        runBlocking { world.pipeline.refresh() }
    }

    private fun DesktopComposeUiTest.recentAlone(app: dev.reflux.ui.state.AppState) {
        runOnIdle { app.setHomeLayout(HomeLayout(hidden = HomeSection.entries.toSet() - HomeSection.RECENT)) }
        awaitText("Recently Added")
        await("the other rows to go") { mainClock.advanceTimeBy(200); waitForIdle(); (app.keptPages[listOf<Any?>("home")]?.value as? HomeModel)?.rows?.size == 1 }
    }

    private fun DesktopComposeUiTest.rowOf(app: dev.reflux.ui.state.AppState) =
        runOnIdle { (app.keptPages[listOf<Any?>("home")]?.value as? HomeModel)?.rows?.firstOrNull { it.id == "recent" }?.cards.orEmpty() }

    /** The cards of the row that are on the page whole, and where the last of them ends. */
    private fun DesktopComposeUiTest.whole(width: Int): Pair<Int, Float> {
        val cards = onAllNodes(SemanticsMatcher("a card") { node ->
            node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Film ") == true && node.size.height > node.size.width
        }).fetchSemanticsNodes().filter { it.positionInRoot.x + it.size.width <= width }
        return cards.size to (cards.maxOfOrNull { it.positionInRoot.x + it.size.width } ?: 0f)
    }

    private fun DesktopComposeUiTest.check(app: dev.reflux.ui.state.AppState, width: Int, height: Int, name: String): Int {
        scene.size = IntSize(width, height)
        var count = 0
        await("the row to be as full as $width allows", state = { "${rowOf(app).size} cards, ${whole(width)} in view" }) {
            mainClock.advanceTimeBy(500)
            waitForIdle()
            count = rowOf(app).size
            count > 0 && whole(width).first == count
        }
        save("recent-$name")
        return count
    }

    @Test
    fun aFewNewFilmsAreFollowedByOlderOnesToTheEdge() = screen(world(2), width = 1280, height = 800) { app ->
        recentAlone(app)
        val counts = listOf(1280 to 800, 1920 to 1080, 2560 to 1440, 3840 to 2160, 1280 to 800).map { (w, h) -> check(app, w, h, "$w") }
        assertTrue(counts[1] > counts[0] && counts[2] > counts[1] && counts[3] > counts[2], "a wider window holds more: $counts")
        assertEquals(counts.first(), counts.last(), "and the same again when it is as it was")
    }

    @Test
    fun allOfTheWeekStayWhateverTheWidth() = screen(world(25), width = 1280, height = 800) { app ->
        recentAlone(app)
        await("the row") { rowOf(app).size == 25 }
        scene.size = IntSize(900, 700)
        mainClock.advanceTimeBy(3_000)
        waitForIdle()
        assertEquals(25, rowOf(app).size)
    }

    @Test
    fun whileTheWindowIsDraggedNothingIsRead() = screen(world(2), width = 1280, height = 800) { app ->
        recentAlone(app)
        waitForIdle()
        var reads = 0
        dev.reflux.ui.state.beforeHomeRead = { reads++ }
        try {
            mainClock.autoAdvance = false
            for (width in 1280..2400 step 16) {
                scene.size = IntSize(width, 800)
                mainClock.advanceTimeBy(16)
            }
            val during = reads
            mainClock.autoAdvance = true
            await("the row to follow once", state = { reads }) { mainClock.advanceTimeBy(500); waitForIdle(); rowOf(app).size == whole(2400).first }
            assertEquals(0, during, "nothing is read while it is dragged")
            assertTrue(reads in 1..2, "read $reads times after it")
        } finally {
            dev.reflux.ui.state.beforeHomeRead = null
        }
    }

    @Test
    fun aPhoneBothWays() = screen(world(1), width = 411, height = 914) { app ->
        recentAlone(app)
        val upright = check(app, 411, 914, "phone")
        scene.size = IntSize(914, 411)
        await("more to be read") { mainClock.advanceTimeBy(500); waitForIdle(); rowOf(app).size > upright }
        // The row begins under the edge of so low a page.
        clearOfTheBar("Recently Added")
        val sideways = check(app, 914, 411, "phone-wide")
        assertTrue(sideways > upright, "$upright upright, $sideways sideways")
    }
}
