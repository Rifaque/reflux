package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.performScrollToNode
import dev.reflux.ui.screens.SEASON_SIDE_ROOM
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * DETAIL-06, the room beside a show's episodes: where the window is wide enough it holds what is known of the season and the
 * show; narrower, it is not there and nothing overflows sideways.
 */
@OptIn(ExperimentalTestApi::class)
class SeasonSideRoomTest {
    private val pageList = SemanticsMatcher("the page's list") { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null && it.config.getOrNull(SemanticsProperties.CollectionInfo) != null }
    private val room = hasTestTag(SEASON_SIDE_ROOM)

    private fun DesktopComposeUiTest.rooms() = onAllNodes(room, useUnmergedTree = true).fetchSemanticsNodes()

    private fun openShow(size: ReviewSize, world: TestWorld, id: dev.reflux.core.model.MediaId, season: Int? = null, fontScale: Float = 1f, block: DesktopComposeUiTest.(dev.reflux.ui.state.AppState) -> Unit) {
        screen(world, FakePlatform(television = size.television), size.width, size.height, size.density, fontScale) { app ->
            runOnIdle { app.navigator.open(Destination.Details(id, season = season)) }
            await("the page") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            block(app)
        }
    }

    private fun longWorld() = TestWorld(metadata = false).also {
        for (season in 1..20) for (episode in 1..(if (season == 1) 12 else 2)) it.file("The Extraordinarily Long Titled Documentary Series About Everything/Season $season/The.Extraordinarily.Long.Titled.Documentary.Series.About.Everything.S%02dE%02d.An.Equally.Long.Episode.Name.That.Goes.On.mkv".format(season, episode))
        runBlocking { it.pipeline.refresh() }
    }

    /** AC-DETAIL-06-2: at 1280 dp and wider the room is there, beside the episodes (not over them), and the first episode is in view. */
    @Test
    fun aWideWindowHasTheRoomBesideTheEpisodesAndTheFirstOneInView() {
        val world = populated()
        val show = world.show("Breaking Bad").item.id
        for (size in listOf(ReviewSize.LARGE_TABLET, ReviewSize.DESKTOP)) openShow(size, world, show) { _ ->
            await("the room on ${size.name}") { rooms().isNotEmpty() }
            val box = rooms().single().boundsInRoot
            assertTrue(box.right <= size.width + 0.5f && box.left >= 0f, "the room is inside the window: $box")
            // An episode's row, from its picture to its end, stands left of the room.
            val episode = onAllNodes(hasText("Pilot", substring = true), useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
            assertTrue(episode.right <= box.left, "the first episode ($episode) is beside the room ($box), not under it")
            assertTrue(episode.top < size.height, "the first episode is in view on ${size.name} without scrolling: $episode")
            save("review-details-room-${size.name.lowercase()}")
        }
    }

    /** B-276: in a window wider than the episodes and the room need, a long line of seasons ends before the room, not beneath it. */
    @Test
    fun aLongLineOfSeasonsEndsBeforeTheRoom() {
        val world = longWorld()
        val show = world.library.shows().single().item.id
        for ((width, height) in listOf(1920 to 1080, 2560 to 1300)) screen(world, FakePlatform(), width, height) { app ->
            runOnIdle { app.navigator.open(Destination.Details(show, season = 18)) }
            await("the room at $width") { rooms().isNotEmpty() }
            waitForIdle()
            save("review-details-room-wide-$width")
            val more = onNode(hasTestTag("season-actions")).fetchSemanticsNode().boundsInRoot
            assertTrue(more.right <= rooms().single().boundsInRoot.left, "the seasons' line ends at ${more.right}, the room begins at ${rooms().single().boundsInRoot.left}")
        }
    }

    /** AC-DETAIL-06-3: below that width the room is not there, and nothing runs past the window's edge. */
    @Test
    fun belowThatWidthThereIsNoRoomAndNothingOverflows() {
        val world = populated()
        val show = world.show("Breaking Bad").item.id
        for (size in listOf(ReviewSize.PHONE, ReviewSize.PHONE_ON_ITS_SIDE, ReviewSize.SMALL_TABLET, ReviewSize.TELEVISION)) openShow(size, world, show) { _ ->
            assertTrue(rooms().isEmpty(), "no room on ${size.name}")
            val edge = size.width * size.density
            assertTrue(onAllNodes(hasText("Pilot", substring = true), useUnmergedTree = true).fetchSemanticsNodes().all { it.boundsInRoot.right <= edge + 0.5f }, "nothing past the right edge on ${size.name}")
        }
    }

    /** AC-DETAIL-06-1: the season chosen is the one the room names, and it follows a link to another. */
    @Test
    fun theRoomNamesTheSeasonShown() {
        val world = populated()
        val show = world.show("Breaking Bad").item.id
        openShow(ReviewSize.DESKTOP, world, show, season = 2) { _ ->
            await("the room") { rooms().isNotEmpty() }
            assertTrue(onAllNodes(hasAnyAncestor(room) and hasText("Season 2", substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(), "the room names season 2")
            assertTrue(onAllNodes(hasAnyAncestor(room) and hasText("Season 1", substring = true), useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
        }
    }

    /** AC-DETAIL-06-4: nothing in the room takes focus, so a remote never lands in it. */
    @Test
    fun nothingInTheRoomTakesFocus() {
        val world = populated()
        openShow(ReviewSize.DESKTOP, world, world.show("Breaking Bad").item.id) { _ ->
            await("the room") { rooms().isNotEmpty() }
            assertEquals(0, onAllNodes(isFocusable() and (room or hasAnyAncestor(room)), useUnmergedTree = true).fetchSemanticsNodes().size)
        }
    }

    /** AC-DETAIL-06-2: the room stays beside the episodes as the page scrolls. */
    @Test
    fun theRoomStaysBesideTheEpisodesWhileThePageScrolls() {
        val world = longWorld()
        val show = world.library.shows().single().item.id
        openShow(ReviewSize.DESKTOP, world, show) { _ ->
            await("the room") { rooms().isNotEmpty() }
            val before = rooms().single().boundsInRoot
            onNode(pageList).performScrollToNode(hasText("Next: ", substring = true))
            waitForIdle()
            val after = rooms().single().boundsInRoot
            assertTrue(after.top >= 0f && after.top < before.top, "the room rose with the page and then stayed: $before, $after")
            assertTrue(after.bottom <= 900f + 0.5f, "inside the window: $after")
        }
    }

    /** AC-DETAIL-06-5: twenty seasons, long titles and 200 % text, at the six review sizes: the room is in the window or absent, and nothing runs sideways. */
    @Test
    fun twentySeasonsLongTitlesAndLargeTextAtEverySize() {
        val world = longWorld()
        val show = world.library.shows().single().item.id
        for (scale in listOf(1f, 2f)) for (size in ReviewSize.entries) openShow(size, world, show, season = 18, fontScale = scale) { _ ->
            val edge = size.width * size.density
            onAllNodes(hasText("Extraordinarily", substring = true), useUnmergedTree = true).fetchSemanticsNodes().forEach { assertTrue(it.boundsInRoot.right <= edge + 0.5f, "${size.name} at $scale: ${it.boundsInRoot}") }
            val wide = size.width >= 1280
            assertEquals(wide, rooms().isNotEmpty(), "the room on ${size.name} at $scale")
            rooms().forEach { assertTrue(it.boundsInRoot.right <= edge + 0.5f && it.boundsInRoot.left >= 0f, "${size.name} at $scale: ${it.boundsInRoot}") }
            save("review-details-room-twenty-${size.name.lowercase()}" + if (scale > 1f) "-text" else "")
        }
    }
}
