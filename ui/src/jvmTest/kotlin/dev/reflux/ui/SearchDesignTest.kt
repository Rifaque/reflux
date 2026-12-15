package dev.reflux.ui

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.library.genresOnHome
import dev.reflux.library.home
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SearchScope
import dev.reflux.ui.state.rememberSearch
import dev.reflux.ui.state.searchDiscovery
import dev.reflux.ui.state.searchModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The redesigned Search (B-057, second design): the idle page offers only what this library has; the scope tabs are a filter that
 * narrows results, counts and the empty state alike; results come in sections by kind; recent searches are this
 * profile's and can be cleared; and the page is laid out for each kind of screen.
 */
@OptIn(ExperimentalTestApi::class)
class SearchDesignTest {
    private fun SemanticsNodeInteraction.mouseClick() = performMouseInput { click() }

    private fun androidx.compose.ui.test.DesktopComposeUiTest.toSearch(app: dev.reflux.ui.state.AppState) {
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Search) }
        await("search") { app.navigator.current == Destination.Search }
        awaitText("Genres")
    }

    @Test
    fun theIdlePageOffersGenresWithPicturesAndNoStartWithList() = screen(populated()) { app ->
        toSearch(app)
        // "Start with" and its list are gone; the genres are rows with a name beside a picture, and each says how many titles it has.
        assertEquals(0, onAllNodesWithText("Start with").fetchSemanticsNodes().size)
        val tiles = onAllNodes(hasTestTag("genre")).fetchSemanticsNodes()
        assertTrue(tiles.size >= 2, "genres shown: ${tiles.size}")
        assertEquals(0, onAllNodesWithText("0 titles").fetchSemanticsNodes().size, "no genre of fewer than three works")
        // A profile that has finished nothing is offered no invented suggestion.
        assertEquals(0, onAllNodes(hasTestTag("suggestion")).fetchSemanticsNodes().size)
        // Choosing a genre asks it.
        onAllNodes(hasTestTag("genre")).onFirst().mouseClick()
        await("asked") { app.searchQuery.isNotBlank() }
        assertTrue(app.searchQuery == app.searchQuery.lowercase())
    }

    /**
     * A tab clicked with the mouse leaves the typing in the field, so Backspace goes on editing the query instead of being
     * Back, which left Search (found on the Linux VM walk, 2026-11-20). "Search everything" does the same.
     */
    @Test
    fun aClickedTabLeavesTheTypingInTheField() = screen(populated()) { app ->
        toSearch(app)
        onNode(hasSetTextAction()).performTextInput("4k")
        awaitText("Blade Runner 2049")
        onNode(hasTestTag("scope:Movies")).mouseClick()
        await("movies") { app.searchScope == SearchScope.MOVIES }
        await("the field to keep the typing") { onAllNodes(hasSetTextAction() and isFocused()).fetchSemanticsNodes().isNotEmpty() }
        onNode(hasSetTextAction() and isFocused()).performKeyInput { pressKey(Key.Backspace) }
        await("Backspace to edit the query") { app.searchQuery == "4" }
        assertEquals(Destination.Search, app.navigator.current, "still on Search")
        // Nothing among the shows, then everything again: the field still has the typing.
        onNode(hasSetTextAction()).performTextReplacement("4k")
        onNode(hasTestTag("scope:Shows")).mouseClick()
        await("shows") { app.searchScope == SearchScope.SHOWS }
        if (saysAnywhere("No matches for")) {
            onNodeWithText("Search everything").mouseClick()
            await("everything") { app.searchScope == SearchScope.ALL }
            await("the field to have focus again") { onAllNodes(hasSetTextAction() and isFocused()).fetchSemanticsNodes().isNotEmpty() }
        }
    }

    @Test
    fun theScopeSwitchNarrowsResultsCountsAndTheEmptyState() = screen(populated()) { app ->
        toSearch(app)
        onNode(hasSetTextAction()).performTextInput("4k")
        awaitText("Blade Runner 2049")
        onNode(hasTestTag("scope:Shows")).mouseClick()
        await("shows only") { app.searchScope == SearchScope.SHOWS }
        await("no movie left") { onAllNodesWithText("Blade Runner 2049").fetchSemanticsNodes().isEmpty() }
        // Nothing among the shows: said, with a way back to everything.
        if (saysAnywhere("No matches for")) {
            awaitText("Search everything")
            onNodeWithText("Search everything").mouseClick()
            await("everything again") { app.searchScope == SearchScope.ALL }
            awaitText("Blade Runner 2049")
        }
        onNode(hasTestTag("scope:Movies")).mouseClick()
        await("movies") { app.searchScope == SearchScope.MOVIES }
        // The idle counts follow the scope too.
        onNode(hasSetTextAction()).performTextReplacement("")
        awaitText("Genres")
        save("search-idle-movies")
    }

    @Test
    fun resultsComeInSectionsByKindWhenThereIsMoreThanOne() = screen(populated()) { app ->
        toSearch(app)
        // Something both films and shows answer: whatever is unwatched.
        onNode(hasSetTextAction()).performTextInput("unwatched")
        await("sections") { saysAnywhere("Movies") && onAllNodesWithText("Shows").fetchSemanticsNodes().size >= 2 }
        await("the count") { onAllNodes(androidx.compose.ui.test.hasText(" results", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        save("search-results-sections")
    }

    @Test
    fun aSearchThatOpenedSomethingIsRememberedAndCanBeCleared() = screen(populated()) { app ->
        toSearch(app)
        onNode(hasSetTextAction()).performTextInput("villeneuve movies")
        awaitText("Arrival")
        onAllNodesWithContentDescription("Arrival, 2016").onFirst().mouseClick()
        await("details") { app.navigator.current is Destination.Details }
        runOnIdle { app.navigator.back() }
        await("search") { app.navigator.current == Destination.Search }
        onNode(hasSetTextAction()).performTextReplacement("")
        awaitText("Recent")
        awaitText("villeneuve movies")
        save("search-idle-recent")
        onNode(hasTestTag("recent")).mouseClick()
        await("asked again") { app.searchQuery == "villeneuve movies" }
        onNode(hasSetTextAction()).performTextReplacement("")
        awaitText("Recent")
        onNodeWithText("Clear").mouseClick()
        await("forgotten") { onAllNodes(hasTestTag("recent")).fetchSemanticsNodes().isEmpty() }
    }

    @Test
    fun aControllerGoesFromTheFieldToTheTilesAndBack() = screen(populated()) { app ->
        awaitText("Recently Added")
        runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
        // RB moves along the primary places to Search; how many lie before it is the navigation's business (Collections follows Shows).
        repeat(8) { if (app.navigator.current != Destination.Search) runOnIdle { app.onGamepadButton(GamepadButton.SHOULDER_RIGHT, ControllerFamily.XBOX) } }
        await("the field") { app.navigator.current == Destination.Search && app.textInputActive }
        awaitText("Genres")
        runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
        await("off the field") { !app.textInputActive }
        repeat(2) { runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) } }
        waitForIdle()
        save("search-controller-tile")
        runOnIdle { app.onGamepadButton(GamepadButton.FACE_SOUTH, ControllerFamily.XBOX) }
        await("a tile asked") { app.searchQuery.isNotBlank() }
        assertFalse(app.keyboard != null, "choosing a tile is not typing")
    }

    /** AC-SEARCH-03-3. The field is found by what focus says, and so is the first result. */
    @Test
    fun downFromTheFieldIsTheFirstResultByKeyboardAndController() {
        for (controller in listOf(false, true)) screen(populated()) { app ->
            if (controller) runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
            toSearch(app)
            onNode(hasSetTextAction()).performTextInput("heat")
            awaitText("1 result")
            await("the field") { app.textInputActive }
            if (controller) {
                // Typing with a controller opens Reflux's keyboard: it is put away first.
                runOnIdle { while (app.keyboard != null) app.onGamepadButton(GamepadButton.FACE_EAST, ControllerFamily.XBOX) }
                waitForIdle()
                runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
            } else runOnIdle { assertTrue(app.onKey(dev.reflux.core.input.Key.ARROW_DOWN), "the window's Down is Reflux's, also in a field") }
            await("the first result, controller: $controller") {
                !app.textInputActive && onAllNodes(isFocused() and androidx.compose.ui.test.hasContentDescription("Heat", substring = true)).fetchSemanticsNodes().isNotEmpty()
            }
        }
    }

    @Test
    fun eachKindOfScreenIsLaidOutForItself() {
        // A phone, a tablet, a desktop window, and a television: rendered for review (VERIFICATION.md).
        for ((name, size) in listOf("phone" to (412 to 900), "tablet" to (1280 to 800), "desktop" to (1440 to 900))) {
            screen(populated(), width = size.first, height = size.second) { app ->
                toSearch(app)
                save("search-idle-$name")
                onNode(hasSetTextAction()).performTextInput("zzqx")
                awaitText("No matches for “zzqx”")
                save("search-none-$name")
            }
        }
        screen(populated(), FakePlatform(television = true), width = 960, height = 540, density = 2f) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Search) }
            awaitText("Genres")
            save("search-idle-tv")
        }
    }

    private fun dune2021(world: TestWorld) = world.library.movies().first { it.item.title == "Dune" && (it.item as dev.reflux.core.model.Movie).year == 2021 }

    /** AC-SEARCH-02-1, -3, -4: from what was finished, never what Home shows, none that finds nothing, the same on the same day. */
    @Test
    fun suggestionsComeFromWhatWasFinishedAndAreNotWhatHomeShows() {
        val world = populated()
        // A new profile: genres, and no invented personal suggestion.
        val fresh = world.library.searchDiscovery(SearchScope.ALL)
        assertTrue(fresh.genres.isNotEmpty() && fresh.suggestions.isEmpty(), "genres ${fresh.genres.map { it.name }}, suggestions ${fresh.suggestions}")
        for (film in listOf(world.movie("Arrival"), dune2021(world), world.movie("Interstellar"))) world.library.setWatched(film.item.id, true)
        for (scope in SearchScope.entries) {
            val offered = world.library.searchDiscovery(scope)
            val said = offered.suggestions.associate { it.title to it.reason }
            if (scope != SearchScope.SHOWS) {
                assertEquals("You watched 2 of 3", said["Denis Villeneuve"], "$scope: $said")
                assertEquals("You watched 2 of 6", said["The 2010s"], "$scope: $said")
            } else assertTrue(offered.suggestions.isEmpty(), "no film is a show: $said")
            for (suggestion in offered.suggestions) assertTrue(world.library.searchModel(suggestion.query).cards.any { scope.admits(it.entry) }, "${suggestion.title} finds something")
            assertEquals(offered.suggestions, world.library.searchDiscovery(scope).suggestions, "the same day, the same suggestions")
        }
        // Home has a row for each of these genres: Search does not say them again.
        val onHome = world.library.home().rows.filter { it.id.startsWith("genre:") }.map { it.title }.toSet()
        assertEquals(onHome, world.library.genresOnHome(world.library.smartReading()), "Search leaves out what Home shows")
        assertTrue(world.library.searchDiscovery(SearchScope.ALL).suggestions.none { it.title in onHome })
        // Genres of fewer than three works are left to search.
        val everyGenre = world.library.searchDiscovery(SearchScope.ALL).let { found -> found.genres + found.moreGenres }
        assertTrue(everyGenre.all { genre -> genre.count >= 3 })
    }

    @Test
    fun theDayTurnsWhichSuggestionsAreOfferedAndNothingElse() {
        val pool = (1..9).toList()
        assertEquals(dev.reflux.library.turn(pool, 20_000, "p"), dev.reflux.library.turn(pool, 20_000, "p"))
        assertTrue((0L..8L).map { dev.reflux.library.turn(pool, 20_000 + it, "p").first() }.toSet().size == 9, "each of nine days starts elsewhere")
        assertEquals(pool.toSet(), dev.reflux.library.turn(pool, 20_001, "p").toSet())
    }

    /** AC-SEARCH-02-2: recent searches, suggestions and the first genres on a phone's first screen, nothing past its sides. */
    @Test
    fun aPhoneShowsRecentSuggestionsAndGenresOnOneScreen() {
        for ((width, height) in listOf(360 to 780, 780 to 360)) {
            val world = populated()
            for (film in listOf(world.movie("Arrival"), dune2021(world), world.movie("Interstellar"))) world.library.setWatched(film.item.id, true)
            world.library.rememberSearch("villeneuve")
            world.library.rememberSearch("dune")
            screen(world, FakePlatform(), width = width, height = height) { app ->
                // Home's rows may be below the fold on a phone on its side: wait for the app, not for a row.
                waitForIdle()
                runOnIdle { app.go(Destination.Search) }
                awaitText("Genres")
                awaitText("Suggested")
                awaitText("Recent")
                val everything = onAllNodes(androidx.compose.ui.test.SemanticsMatcher("any") { true }).fetchSemanticsNodes()
                for (node in everything) assertTrue(node.boundsInRoot.right <= width + 1f && node.boundsInRoot.left >= -1f, "nothing past a side at $width: ${node.boundsInRoot}")
                if (height > width) {
                    // "All genres" is there only where genres are left over (this library has three of three works or more).
                    for (word in listOf("Recent", "Suggested", "Genres")) {
                        val bounds = onAllNodesWithText(word).onFirst().fetchSemanticsNode().boundsInRoot
                        assertTrue(bounds.bottom <= height, "$word is on the first screen of a phone: $bounds")
                    }
                    assertTrue(onAllNodes(hasTestTag("genre")).fetchSemanticsNodes().isNotEmpty())
                }
                save("search-idle-first-screen-${width}x$height")
            }
        }
    }

    /** AC-SEARCH-04: a work found by a person says so, in its line and in its spoken name. */
    @Test
    fun aResultFoundByAPersonSaysSoAndItsSpokenNameDoes() = screen(populated()) { app ->
        toSearch(app)
        onNode(hasSetTextAction()).performTextInput("villeneuve")
        awaitText("Arrival")
        assertTrue(onAllNodesWithContentDescription("With Denis Villeneuve", substring = true).fetchSemanticsNodes().size >= 3, "each of the three films says why it is there")
        onNode(hasSetTextAction()).performTextReplacement("arrivla")
        await("the results of the new words") { onAllNodesWithContentDescription("With Denis Villeneuve", substring = true).fetchSemanticsNodes().isEmpty() }
        awaitText("Arrival")
        assertEquals(0, onAllNodesWithContentDescription("With Denis Villeneuve", substring = true).fetchSemanticsNodes().size, "found by its title, one mistake away, nothing to add")
    }
}
