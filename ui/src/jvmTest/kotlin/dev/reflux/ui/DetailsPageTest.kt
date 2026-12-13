package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.source.MediaSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The order and the actions of a work's page (DETAIL-01): the main action says what it will do and is in the first view at
 * every size, a work that cannot be played says why where Play would be, and marking a whole show names how many episodes it
 * changed and can be undone, each episode as it was.
 */
@OptIn(ExperimentalTestApi::class)
class DetailsPageTest {
    private val longTitle = "The Extraordinarily Long and Winding Title of a Film About Almost Nothing at All Though It Has Very Many Words In It"

    private fun DesktopComposeUiTest.mainAction() =
        onAllNodes(hasClickAction() and (hasText("Play", substring = true) or hasText("Resume", substring = true) or hasText("Continue", substring = true))).onFirst()

    private fun worldWithALongTitle() = TestWorld(metadata = false).also {
        it.file("$longTitle (2001).mkv")
        for (season in 1..2) for (episode in 1..2) it.file("$longTitle/Season $season/$longTitle.S0${season}E0$episode.mkv")
        runBlocking { it.pipeline.refresh() }
    }

    private fun check(size: ReviewSize, world: TestWorld, open: (dev.reflux.ui.state.AppState) -> MediaId, name: String, fontScale: Float = 1f, around: String) {
        screen(world, FakePlatform(television = size.television), size.width, size.height, density = size.density, fontScale = fontScale) { app ->
            runOnIdle { app.navigator.open(Destination.Details(open(app))) }
            await("the main action of $name at ${size.name}") { onAllNodes(hasClickAction() and (hasText("Play", substring = true) or hasText("Resume", substring = true) or hasText("Continue", substring = true))).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            val action = mainAction().fetchSemanticsNode().boundsInRoot
            save("details-$name-${size.name.lowercase()}-$around")
            assertTrue(action.top >= 0f && action.bottom <= size.height * size.density, "the main action of $name is in the first view at ${size.name} ($around): $action in ${size.width * size.density} x ${size.height * size.density} px")
        }
    }

    @Test
    fun theMainActionIsInTheFirstViewAtEverySizeForAFilmAndAShow() {
        for (size in ReviewSize.entries) {
            val world = populated()
            world.library.stopped(world.movie("Heat").item.id, 62 * 60_000L, 170 * 60_000L)
            check(size, world, { world.movie("Heat").item.id }, "film", around = "normal")
            check(size, world, { world.show("Breaking Bad").item.id }, "show", around = "normal")
        }
    }

    @Test
    fun theMainActionIsInTheFirstViewWithALongTitleAndLargeText() {
        val world = worldWithALongTitle()
        for (size in listOf(ReviewSize.PHONE, ReviewSize.PHONE_ON_ITS_SIDE, ReviewSize.SMALL_TABLET, ReviewSize.TELEVISION)) {
            for (scale in listOf(1f, 2f)) {
                check(size, world, { world.library.movies().first().item.id }, "film", fontScale = scale, around = "long-${(scale * 100).toInt()}")
                check(size, world, { world.library.shows().first().item.id }, "show", fontScale = scale, around = "long-${(scale * 100).toInt()}")
            }
        }
    }

    @Test
    fun theMainActionSaysWhereItPicksUp() {
        val world = populated()
        world.library.stopped(world.movie("Heat").item.id, 62 * 60_000L, 170 * 60_000L)
        world.library.stopped(world.movie("Arrival").item.id, 34 * 60_000L, 116 * 60_000L)
        screen(world) { app ->
            waitForIdle()
            runOnIdle { app.navigator.open(Destination.Details(world.movie("Heat").item.id)) }
            awaitText("Resume at 1 h 2 min")
            runOnIdle { app.navigator.open(Destination.Details(world.movie("Arrival").item.id)) }
            awaitText("Resume at 34 min")
            runOnIdle { app.navigator.open(Destination.Details(world.movie("Whiplash").item.id)) }
            awaitText("Play")
            assertFalse(saysAnywhere("Resume at 34 min"))
            runOnIdle { app.navigator.open(Destination.Details(world.show("Breaking Bad").item.id)) }
            awaitText("Play S1 · E1")
        }
    }

    @Test
    fun aWorkThatCannotBePlayedSaysWhyWherePlayWouldBe() {
        val world = populated()
        val away = object : MediaSource {
            override val descriptor = world.source.descriptor
            override suspend fun availability() = Availability.UNAVAILABLE
            override suspend fun playbackTarget(path: String) = PlaybackTarget(path)
        }
        runBlocking { world.library.refreshAvailability(away) }
        for (size in listOf(ReviewSize.PHONE, ReviewSize.DESKTOP, ReviewSize.TELEVISION)) {
            screen(world, FakePlatform(television = size.television), size.width, size.height, density = size.density) { app ->
                runOnIdle { app.navigator.open(Destination.Details(world.movie("Heat").item.id)) }
                await("why it cannot be played") { onAllNodesWithText("This can't be played right now.", substring = true).fetchSemanticsNodes().isNotEmpty() }
                val why = onAllNodesWithText("This can't be played right now.", substring = true).onFirst().fetchSemanticsNode().boundsInRoot
                val marks = onAllNodesWithContentDescription("Mark as watched").onFirst().fetchSemanticsNode().boundsInRoot
                assertTrue(why.bottom <= marks.top + 1f || why.right <= marks.left + 1f, "it is said where Play would be, before the other actions: $why, $marks")
                assertTrue(onAllNodes(hasClickAction() and hasText("Play")).fetchSemanticsNodes().isEmpty(), "no Play that does nothing")
                save("details-unavailable-${size.name.lowercase()}")
            }
        }
    }

    @Test
    fun markingAShowAsWatchedNamesTheEpisodesAndUndoPutsEachBack() {
        val world = populated()
        val episodes = world.episodes("Breaking Bad").map { it.item.id }
        world.library.setWatched(episodes[0], true)
        world.library.stopped(episodes[1], 600_000L, 2_800_000L)
        val before = episodes.associateWith { world.library.watchState(it) }
        assertEquals(8, episodes.size)

        screen(world) { app ->
            waitForIdle()
            runOnIdle { app.navigator.open(Destination.Details(world.show("Breaking Bad").item.id)) }
            await("the page") { onAllNodesWithContentDescription("Mark as watched").fetchSemanticsNodes().isNotEmpty() }
            onAllNodesWithContentDescription("Mark as watched").onFirst().performClick()
            // Seven of the eight were not watched; the first already was.
            awaitText("7 episodes marked as watched.")
            assertTrue(episodes.all { world.library.watchState(it)?.completed == true }, "every episode is marked")

            onAllNodes(SemanticsMatcher("a notice that can be undone") { it.config.getOrNull(SemanticsActions.OnClick)?.label == "Undo" }).onFirst().performSemanticsAction(SemanticsActions.OnClick)
            awaitText("Back as it was.")
            await("each episode as it had been", { episodes.map { world.library.watchState(it) } }) { episodes.all { (world.library.watchState(it)?.completed == true) == (before[it]?.completed == true) } }
            assertEquals(before[episodes[1]]?.positionMs, world.library.watchState(episodes[1])?.positionMs, "the begun episode keeps its place")
            assertTrue(world.library.watchState(episodes[0])?.completed == true, "the one that was watched stays so")
            assertTrue(episodes.drop(2).none { world.library.watchState(it)?.completed == true })
        }
    }

    @Test
    fun theTelevisionArrivesOnItsMainAction() = television(populated()) { app ->
        runOnIdle { app.navigator.open(Destination.Details(app.library.movies().first { it.item.title == "Arrival" }.item.id)) }
        await("focus on the main action") { onAllNodes(isFocused() and hasText("Play")).fetchSemanticsNodes().isNotEmpty() }
    }
}
