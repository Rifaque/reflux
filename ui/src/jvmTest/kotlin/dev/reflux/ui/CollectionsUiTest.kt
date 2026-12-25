package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import dev.reflux.core.input.Key
import dev.reflux.core.input.SemanticAction
import dev.reflux.library.LibrarySort
import dev.reflux.library.LibraryView
import dev.reflux.library.SmartRule
import dev.reflux.library.addToCollection
import dev.reflux.library.createCollection
import dev.reflux.library.listedCollections
import dev.reflux.library.setSourceIncluded
import dev.reflux.library.userCollections
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** LIB-13: the Collections page and a collection's page, with a server's collections, Reflux's, and those made before. */
@OptIn(ExperimentalTestApi::class)
class CollectionsUiTest {
    private fun DesktopComposeUiTest.has(words: String) =
        onAllNodes(hasContentDescription(words, substring = true) or hasText(words, substring = true)).fetchSemanticsNodes().isNotEmpty()

    private fun DesktopComposeUiTest.focusSays(): String = runCatching {
        onNode(isFocused()).fetchSemanticsNode().config.let { it.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + it.getOrNull(SemanticsProperties.Text).orEmpty().map { text -> text.text } }.joinToString(" ")
    }.getOrDefault("nothing")

    private fun DesktopComposeUiTest.click(description: String) = onNodeWithContentDescription(description).performClick()

    private fun DesktopComposeUiTest.press(description: String) = onAllNodes(hasContentDescription(description) or hasText(description))[0].performClick()

    /** No control or words anywhere offer to make or change a collection (AC-LIB-13-1). */
    private fun DesktopComposeUiTest.offersNoMaking() {
        for (words in listOf("New collection", "Add to collection", "Save as collection", "Rename", "Arrange", "Delete", "Make it", "Change search")) {
            assertFalse(has(words), "offers \"$words\"")
        }
    }

    private fun server() = populated().withServer("Desert films" to listOf("Dune", "Arrival"), "Old favourites" to listOf("Heat", "Alien", "Dune"))

    @Test
    fun aLibraryWithNoCollectionsSaysWhereTheyComeFrom() {
        screen(populated()) { app ->
            runOnIdle { app.go(Destination.Collections) }
            await("the page") { saysAnywhere("No collections yet") }
            assertTrue(has("come from a Jellyfin or Plex server"))
            offersNoMaking()
            save("collections-empty")
        }
    }

    @Test
    fun aServerWithNoCollectionsIsSaidByName() {
        screen(populated().withServer()) { app ->
            runOnIdle { app.go(Destination.Collections) }
            await("the page") { saysAnywhere("No collections yet") }
            assertTrue(has("Living Room has no collection"))
            save("collections-server-none")
        }
    }

    @Test
    fun aServersCollectionIsListedWithWhereItComesFromAndOnlyLookedAt() {
        val world = server()
        screen(world) { app ->
            runOnIdle { app.go(Destination.Collections) }
            await("listed, by name") { has("Desert films, 2 titles, Living Room") && has("Old favourites, 3 titles, Living Room") }
            val first = onNodeWithContentDescription("Desert films, 2 titles, Living Room").fetchSemanticsNode().boundsInRoot
            val second = onNodeWithContentDescription("Old favourites, 3 titles, Living Room").fetchSemanticsNode().boundsInRoot
            assertTrue(first.left < second.left, "alphabetical")
            offersNoMaking()
            save("collections-server")
            click("Desert films, 2 titles, Living Room")
            await("its page") { saysAnywhere("2 titles · Living Room") && saysAnywhere("Arrival") }
            assertTrue(has("Sort"), "the grid's order")
            assertFalse(has("Remove"), "a server's collection is not removed here")
            offersNoMaking()
            save("collection-page")
        }
    }

    @Test
    fun aCollectionWhoseTitlesHaveGoneSaysSo() {
        val world = server()
        val id = world.library.listedCollections().first { it.name == "Desert films" }.id
        world.library.setSourceIncluded(world.library.sources().first { it.displayName == "Living Room" }.id, false)
        screen(world) { app ->
            runOnIdle { app.navigator.open(Destination.Collection(id)) }
            await("gone or empty") { saysAnywhere("This collection is gone") }
        }
    }

    @Test
    fun noPageMenuOrKeyMakesACollection() {
        val world = server()
        screen(world) { app ->
            runOnIdle { app.navigator.open(Destination.Details(world.movie("Heat").item.id)) }
            await("the page") { has("Play") }
            offersNoMaking()
            runOnIdle { app.openQuickView(world.movie("Heat").item.id) }
            await("Quick View") { app.quickView != null && has("Add to favorites") }
            offersNoMaking()
            runOnIdle { app.closeQuickView(); app.go(Destination.Movies) }
            await("movies") { saysAnywhere("Dune") }
            val genre = world.library.movies().first { it.item.title == "Dune" }.metadata?.genres?.firstOrNull() ?: error("the fixture says no genre")
            runOnIdle { app.setPageView("movies", LibraryView(genres = setOf(genre), sort = LibrarySort.YEAR, descending = false)) }
            waitForIdle()
            offersNoMaking()
        }
    }

    @Test
    fun thoseMadeBeforeAreInTheirOwnGroupOpenAndCanOnlyBeRemoved() {
        val world = server()
        val picks = world.library.createCollection("Friday picks")
        listOf("Dune", "Heat").forEach { world.library.addToCollection(picks.id, world.movie(it).item.id) }
        world.library.createCollection("Nineties", SmartRule.Saved(LibraryView(sort = LibrarySort.YEAR, decades = setOf(1990))).encode())
        screen(world) { app ->
            runOnIdle { app.go(Destination.Collections) }
            await("the group") { saysAnywhere("Made in an earlier version") && has("Friday picks, 2 titles") }
            val group = onAllNodes(hasText("Made in an earlier version")).fetchSemanticsNodes().first().boundsInRoot.top
            assertTrue(onNodeWithContentDescription("Friday picks, 2 titles, Made in an earlier version").fetchSemanticsNode().boundsInRoot.top > group, "at the end")
            save("collections-earlier")
            click("Friday picks, 2 titles, Made in an earlier version")
            await("its page") { has("Remove Friday picks") && saysAnywhere("Heat") }
            offersNoMaking()
            save("collection-earlier")
            click("Remove Friday picks")
            await("the question") { has("Nothing is deleted from your drive") }
            assertEquals(2, world.library.userCollections().size, "nothing goes before the answer")
            val before = world.library.movies().map { it.item.title }
            press("Remove")
            await("removed, and back on the list") { world.library.userCollections().map { it.name } == listOf("Nineties") && app.navigator.current == Destination.Collections }
            assertEquals(before, world.library.movies().map { it.item.title }, "no work goes with it")
            runOnIdle { app.dispatch(SemanticAction.CONTEXT) }
            await("undone") { world.library.userCollections().map { it.name }.toSet() == setOf("Friday picks", "Nineties") }
            runOnIdle { app.navigator.open(Destination.Collection(world.library.userCollections().first { it.name == "Nineties" }.id)) }
            await("its rules") { has("Rules: ") && has("Remove Nineties") }
            offersNoMaking()
        }
    }

    @Test
    fun withoutOneMadeBeforeThereIsNoSuchGroup() {
        screen(server()) { app ->
            runOnIdle { app.go(Destination.Collections) }
            await("listed") { has("Desert films, 2 titles") }
            assertFalse(has("Made in an earlier version"))
        }
    }

    @Test
    fun aFingerAndALongPressFindNothingToMake() {
        val world = server()
        screen(world, width = 1080, height = 2340, density = 3f) { app ->
            runOnIdle { app.go(Destination.Collections) }
            await("listed") { has("Desert films, 2 titles") }
            onNodeWithContentDescription("Desert films, 2 titles, Living Room").performTouchInput { longClick() }
            waitForIdle()
            offersNoMaking()
            save("collections-server-phone")
        }
    }

    @Test
    fun aRemoteOpensACollectionFromThePage() {
        val world = server()
        television(world) { app ->
            runOnIdle { app.go(Destination.Collections) }
            await("the page") { has("Desert films, 2 titles") }
            await("focus on the first collection", { focusSays() }) { "Desert films" in focusSays() }
            remote(app, Key.ARROW_RIGHT)
            await("on the next", { focusSays() }) { "Old favourites" in focusSays() }
            save("collections-server-television")
            remote(app, Key.DPAD_CENTER)
            await("its page") { saysAnywhere("3 titles · Living Room") }
            await("something has focus", { focusSays() }) { focusSays() != "nothing" }
        }
    }
}
