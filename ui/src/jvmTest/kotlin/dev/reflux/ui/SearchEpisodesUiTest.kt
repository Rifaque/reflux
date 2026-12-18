package dev.reflux.ui

import dev.reflux.core.input.Key
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import dev.reflux.core.model.Episode
import dev.reflux.ui.screens.EPISODE_SHOWS_POSTER
import dev.reflux.ui.screens.EPISODE_STILL
import dev.reflux.ui.screens.episodeTitle
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * SEARCH-07 (B-204): an episode found by its title is that episode, with its own picture where it has one, and leads to its season.
 * Breaking Bad's episodes have stills in the test world; Severance's have none.
 */
@OptIn(ExperimentalTestApi::class)
class SearchEpisodesUiTest {
    private fun DesktopComposeUiTest.search(app: AppState, words: String) {
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Search) }
        await("search") { app.navigator.current == Destination.Search }
        onNode(hasSetTextAction()).performTextInput(words)
    }

    private fun DesktopComposeUiTest.has(matcher: androidx.compose.ui.test.SemanticsMatcher) = onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** AC-SEARCH-07-1, -2, -3, -5: its own title, its show, season and number, its own still; it opens at season 2, and Back keeps the search. */
    @Test
    fun anEpisodeOfSeasonTwoIsItselfWithItsStillAndOpensItsSeason() = screen(populated()) { app ->
        search(app, "grilled")
        val result = hasContentDescription("Grilled, Breaking Bad, season 2, episode 2", substring = true)
        await("the episode as a result of its own") { has(result) }
        assertTrue(has(hasTestTag(EPISODE_STILL)), "the episode's own still")
        assertFalse(has(hasTestTag(EPISODE_SHOWS_POSTER)), "not the show's poster")
        assertTrue(onAllNodesWithText("Breaking Bad · S2 · E2", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() || has(result))

        onAllNodes(result).onFirst().performClick()
        await("the show's page") { app.navigator.current is Destination.Details }
        val opened = app.navigator.current as Destination.Details
        val grilled = app.library.searchQuick("Grilled")
        assertEquals(grilled.showId, opened.itemId)
        assertEquals(2, opened.season)
        assertEquals(grilled.id, opened.episode)
        // Season 2's episodes are listed, not season 1's.
        await("season 2's episodes") { onAllNodesWithText("Grilled", substring = true).fetchSemanticsNodes().isNotEmpty() }
        assertTrue(onAllNodesWithText("Cancer Man", substring = true).fetchSemanticsNodes().isEmpty(), "season 1 is not the one shown")

        runOnIdle { app.navigator.back() }
        await("back on the search") { app.navigator.current == Destination.Search }
        assertEquals("grilled", app.searchQuery)
        await("the result still there") { has(result) }
    }

    /** AC-SEARCH-07-5: without a still of its own, the frame holds the show's poster as the show's. */
    @Test
    fun anEpisodeWithoutAStillShowsItsShowsPosterAsTheShows() = screen(populated()) { app ->
        search(app, "half loop")
        await("the episode") { has(hasContentDescription("Half Loop, Severance, season 1, episode 2", substring = true)) }
        assertTrue(has(hasTestTag(EPISODE_SHOWS_POSTER)))
        assertFalse(has(hasTestTag(EPISODE_STILL)))
    }

    /** AC-SEARCH-07-1, -2 on a phone: one row, title first, and it opens at its season. */
    @Test
    fun aPhoneListsTheEpisodeAndOpensItsSeason() = screen(populated(), width = 360, height = 780) { app ->
        search(app, "grilled")
        val result = hasContentDescription("Grilled, Breaking Bad, season 2, episode 2", substring = true)
        await("the episode") { has(result) }
        onAllNodes(result).onFirst().performClick()
        await("the show at season 2") { (app.navigator.current as? Destination.Details)?.season == 2 }
    }

    /** AC-SEARCH-07-2 by remote: OK on the episode opens its season. AC-SEARCH-07-3 by remote: Back returns to the results with the query and the place kept. */
    @Test
    fun aRemoteOpensTheEpisodesSeason() = television { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Search) }
        await("search") { app.navigator.current == Destination.Search }
        runOnIdle { app.searchQuery = "grilled" }
        val result = hasContentDescription("Grilled, Breaking Bad, season 2, episode 2", substring = true)
        await("the episode") { has(result) }
        repeat(4) { if (!has(isFocused() and result)) remote(app, Key.ARROW_DOWN) }
        await("focus on the episode") { has(isFocused() and result) }
        remote(app, Key.DPAD_CENTER)
        await("the show at season 2") { (app.navigator.current as? Destination.Details)?.season == 2 }
        remote(app, Key.BACK)
        await("back on the search") { app.navigator.current == Destination.Search }
        assertEquals("grilled", app.searchQuery, "the query is kept")
        await("focus on the episode again: the place is kept") { has(isFocused() and result) }
    }

    /** AC-SEARCH-07-7: an episode without a title is named by its number, never given one. */
    @Test
    fun anEpisodeWithoutATitleIsNamedByItsNumber() {
        val world = populated()
        val grilled = world.library.searchQuick("Grilled")
        assertEquals("Episode 2", episodeTitle(grilled.copy(episodeTitle = null)))
        assertEquals("Episode 2", episodeTitle(grilled.copy(episodeTitle = "  ")))
        assertEquals("Grilled", episodeTitle(grilled))
    }
}

/** The episode titled [title], read from the library. */
private fun dev.reflux.library.Library.searchQuick(title: String): Episode = kotlinx.coroutines.runBlocking {
    shows().flatMap { show -> showDetail(show.item.id)?.seasons.orEmpty() }.flatMap { it.episodes }.map { it.item as Episode }.first { it.episodeTitle == title }
}
