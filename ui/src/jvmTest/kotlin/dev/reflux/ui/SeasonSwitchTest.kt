package dev.reflux.ui

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import dev.reflux.core.input.Key
import dev.reflux.core.model.MediaId
import dev.reflux.ui.screens.DETAILS_SHEET
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.detailsModel
import dev.reflux.ui.state.seasonFor
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Changing the season of a show (DETAIL-05): where the page opens, a phone's sheet, each season's place, a remote's steps, and links. */
@OptIn(ExperimentalTestApi::class)
class SeasonSwitchTest {
    /** A show of twenty seasons (and its specials, which come last), the first with thirty episodes. */
    private fun longRunning() = TestWorld(metadata = false).also {
        for (season in 1..20) for (episode in 1..(if (season == 1) 30 else 2)) it.file("Long Show/Season $season/Long.Show.S%02dE%02d.mkv".format(season, episode))
        it.file("Long Show/Season 0/Long.Show.S00E01.mkv")
        runBlocking { it.pipeline.refresh() }
    }

    private fun DesktopComposeUiTest.has(text: String) = onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.said(text: String) = onAllNodesWithContentDescription(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    // The navigation's places are tabs too: a season's is the one that says how many episodes it has.
    private val pageList = SemanticsMatcher("the page's list") { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null && it.config.getOrNull(SemanticsProperties.CollectionInfo) != null }
    private val tab = SemanticsMatcher("a season tab") {
        it.config.getOrNull(SemanticsProperties.Role) == Role.Tab && it.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { text -> text.contains("episode") }
    }
    private val selectedTab = SemanticsMatcher("the selected season") { tab.matches(it) && it.config.getOrNull(SemanticsProperties.Selected) == true }

    @Test
    fun specialsComeLastAndTheShowOpensAtTheSeasonBeingWatched() {
        val world = longRunning()
        val show = world.library.shows().single().item.id
        val model = assertNotNull(world.library.detailsModel(show, testDevice))
        assertEquals((1..20).toList() + 0, model.seasons.map { it.season.number })
        assertEquals(0, model.initialSeason)
        // The page opens at the season of the last episode watched, with the seasons before it never marked.
        world.clock += 1000
        world.library.setWatched(model.seasons[1].episodes.first().id, true)
        assertEquals(1, assertNotNull(world.library.detailsModel(show, testDevice)).initialSeason)
    }

    @Test
    fun aLinkNamesASeasonOrAnEpisodeAndWhatIsGoneOpensTheUsualOne() {
        val world = longRunning()
        val model = assertNotNull(world.library.detailsModel(world.library.shows().single().item.id, testDevice))
        val episodeOfSeven = model.seasons[6].episodes.first().id
        assertEquals(4, model.seasonFor(5, null))
        assertEquals(6, model.seasonFor(null, episodeOfSeven))
        assertEquals(6, model.seasonFor(2, episodeOfSeven), "the episode says more than the season")
        assertEquals(20, model.seasonFor(0, null), "the specials")
        assertEquals(model.initialSeason, model.seasonFor(99, null), "a season that does not exist")
        assertEquals(model.initialSeason, model.seasonFor(null, MediaId("gone")), "an episode that does not exist")
        assertEquals(4, model.seasonFor(5, MediaId("gone")), "the season, when only the episode is gone")
    }

    @Test
    fun aPhoneReachesAnySeasonInTwoTapsEvenWithTwentyOfThem() {
        val world = longRunning()
        screen(world, FakePlatform(), 360, 780) { app ->
            runOnIdle { app.navigator.open(Destination.Details(world.library.shows().single().item.id)) }
            await("the season button") { said("Choose a season") }
            assertTrue(said("Season 1, 30 episodes"), "it says the season, how many episodes it has")
            save("seasons-phone-button")
            onAllNodesWithContentDescription("Choose a season", substring = true).onFirst().performClick()
            await("the sheet") { onAllNodes(hasTestTag(DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty() }
            save("seasons-phone-sheet")
            onNode(hasAnyAncestor(hasTestTag(DETAILS_SHEET)) and hasScrollAction()).performScrollToNode(hasContentDescription("Season 17", substring = true))
            onNode(hasAnyAncestor(hasTestTag(DETAILS_SHEET)) and hasContentDescription("Season 17", substring = true)).performClick()
            await("the sheet to close and the season to be shown") { said("Season 17, 2 episodes") && onAllNodes(hasTestTag(DETAILS_SHEET)).fetchSemanticsNodes().isEmpty() }
            // The phone's rows are numbered "1. Title"; the page may have to be scrolled to them.
            onNode(pageList).performScrollToNode(hasContentDescription("More for Episode 1", substring = true))
            await("its episodes") { onAllNodesWithContentDescription("More for Episode 1", substring = true).fetchSemanticsNodes().isNotEmpty() }
        }
    }

    @Test
    fun goingToAnotherSeasonAndBackReturnsToTheSameEpisodeWhereItWas() {
        val world = longRunning()
        screen(world, FakePlatform(), 1440, 900) { app ->
            runOnIdle { app.navigator.open(Destination.Details(world.library.shows().single().item.id)) }
            await("the seasons") { onAllNodes(tab).fetchSemanticsNodes().size == 21 }
            val episode = "S1 · E20"
            fun top() = onNode(hasText(episode, substring = true) and hasClickAction()).fetchSemanticsNode().boundsInRoot.top
            onNode(pageList).performScrollToNode(hasText(episode, substring = true) and hasClickAction())
            waitForIdle()
            val before = top()
            onNode(pageList).performScrollToNode(tab and hasText("Season 2"))
            onNode(tab and hasText("Season 2")).performClick()
            await("the second season") { onAllNodes(hasText("S2 · E1", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            // At the end of a season the next one is offered.
            onNode(pageList).performScrollToNode(hasText("Next: Season 3"))
            assertTrue(has("Next: Season 3"))
            onNode(pageList).performScrollToNode(tab and hasText("Season 1"))
            onNode(tab and hasText("Season 1")).performScrollTo().performClick()
            await("the first season again") { onAllNodes(hasText(episode, substring = true) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            assertTrue(kotlin.math.abs(top() - before) < 2f, "the episode is where it was: $before, then ${top()}")
        }
    }

    @Test
    fun aSeasonChosenByTouchStaysInViewAndTheNextOneOpensAtItsSeasons() {
        val world = longRunning()
        for ((width, height) in listOf(1280 to 800, 960 to 600)) screen(world, FakePlatform(), width, height) { app ->
            runOnIdle { app.onSignal(dev.reflux.core.input.InputSignal.Touch); app.navigator.open(Destination.Details(world.library.shows().single().item.id, season = 2)) }
            await("the second season") { onAllNodes(selectedTab and hasText("Season 2")).fetchSemanticsNodes().isNotEmpty() }
            fun top() = onNode(selectedTab).fetchSemanticsNode().boundsInRoot.top
            // Thirty episodes: the page has room to go anywhere.
            onNode(tab and hasText("Season 1")).performClick()
            await("the first season, from its first episode") { onAllNodes(hasText("S1 · E1", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            assertTrue(top() >= 63f, "the chosen season stays in view at $width: ${top()}")
            onNode(pageList).performScrollToNode(tab and hasText("Season 2"))
            onNode(tab and hasText("Season 2")).performClick()
            onNode(pageList).performScrollToNode(hasText("Next: Season 3"))
            onNode(hasText("Next: Season 3") and hasClickAction()).performClick()
            await("the third season") { onAllNodes(hasText("S3 · E1", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            assertTrue(top() >= 63f && top() < height - 64f, "the next season opens at its name at $width: ${top()}")
        }
    }

    @Test
    fun aPhonesLinkToAnEpisodeBringsThatEpisodeToTheTopBeneathTheBar() {
        val world = longRunning()
        screen(world, FakePlatform(), 360, 780) { app ->
            val show = world.library.shows().single().item.id
            val episode = assertNotNull(world.library.detailsModel(show, testDevice)).seasons.first().episodes[14]
            runOnIdle { app.navigator.open(Destination.Details(show, episode = episode.id)) }
            await("the linked episode") { onAllNodesWithContentDescription("More for Episode 15", substring = true).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            val top = onNodeWithContentDescription("More for Episode 15", substring = true).fetchSemanticsNode().boundsInRoot.top
            assertTrue(top in 63f..98f, "the linked episode is the first one beneath the bar: $top")
        }
    }

    @Test
    fun theChosenSeasonIsSaidAsSelectedWithItsCountAndKeptInView() {
        val world = longRunning()
        screen(world, FakePlatform(), 960, 600) { app ->
            runOnIdle { app.navigator.open(Destination.Details(world.library.shows().single().item.id, season = 18)) }
            await("the eighteenth season selected") { onAllNodes(selectedTab).fetchSemanticsNodes().isNotEmpty() }
            val node = onNode(selectedTab).fetchSemanticsNode()
            assertEquals(listOf("Season 18, 2 episodes"), node.config.getOrNull(SemanticsProperties.ContentDescription))
            assertTrue(node.boundsInRoot.left >= 0f && node.boundsInRoot.right <= 960f, "in view: ${node.boundsInRoot}")
            save("seasons-tabs-linked")
        }
    }

    @Test
    fun aLinkToAMissingSeasonOpensTheShowWhereItUsuallyOpens() {
        val world = longRunning()
        screen(world, FakePlatform(), 1440, 900) { app ->
            runOnIdle { app.navigator.open(Destination.Details(world.library.shows().single().item.id, season = 77)) }
            await("the first season selected") { onAllNodes(selectedTab and hasText("Season 1")).fetchSemanticsNodes().isNotEmpty() }
        }
    }

    @Test
    fun onATelevisionDownFromTheSeasonsLeadsToTheFirstEpisodeNotSeenAndSidewaysChangesTheSeason() {
        val world = populated()
        val episodes = world.episodes("Breaking Bad")
        world.library.setWatched(episodes[0].item.id, true)
        world.library.setWatched(episodes[1].item.id, true)
        television(world) { app ->
            runOnIdle { app.navigator.open(Destination.Details(world.show("Breaking Bad").item.id)) }
            await("the seasons") { onAllNodes(tab).fetchSemanticsNodes().size == 2 }
            var steps = 0
            while (onAllNodes(tab and isFocused()).fetchSemanticsNodes().isEmpty() && steps++ < 8) remote(app, Key.ARROW_DOWN)
            await("focus on the seasons") { onAllNodes(tab and isFocused()).fetchSemanticsNodes().isNotEmpty() }
            val seasons = onAllNodes(tab).fetchSemanticsNodes().map { it.boundsInRoot }
            assertTrue(seasons.all { it.left >= 0f && it.right <= TV_WIDTH * TV_DENSITY }, "every season fully in view: $seasons")
            save("seasons-tv-tabs")

            remote(app, Key.ARROW_DOWN)
            await("focus on the first episode not seen") { onAllNodes(isFocused() and hasText("S1 · E3", substring = true)).fetchSemanticsNodes().isNotEmpty() }

            // Back up through the episodes before it to the seasons, and to the right: the second season follows after a pause.
            var ups = 0
            while (onAllNodes(tab and isFocused()).fetchSemanticsNodes().isEmpty() && ups++ < 6) remote(app, Key.ARROW_UP)
            await("focus on the seasons again") { onAllNodes(tab and isFocused()).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.ARROW_RIGHT)
            await("the second season's episodes") { has("S2 · E1 · Seven Thirty-Seven") }
            assertTrue(onAllNodes(selectedTab and hasText("Season 2")).fetchSemanticsNodes().isNotEmpty())
            save("seasons-tv-second")
        }
    }

    @Test
    fun aLinkToASeasonOpensItAndBackLeavesTheShowWhereItUsuallyOpens() {
        val world = longRunning()
        val show = world.library.shows().single().item.id
        // The history says season 1; the link says season 5, and the link wins.
        world.clock += 1000
        world.library.setWatched(assertNotNull(world.library.detailsModel(show, testDevice)).seasons[0].episodes.first().id, true)
        screen(world, FakePlatform(), 1440, 900) { app ->
            runOnIdle { app.navigator.open(Destination.Details(show, season = 5)) }
            await("the fifth season selected") { onAllNodes(selectedTab and hasText("Season 5")).fetchSemanticsNodes().isNotEmpty() }
            runOnIdle { app.navigator.back() }
            runOnIdle { app.navigator.open(Destination.Details(show)) }
            await("the season being watched selected") { onAllNodes(selectedTab and hasText("Season 1")).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(onAllNodes(selectedTab and hasText("Season 5")).fetchSemanticsNodes().isEmpty())
        }
    }
}
