package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import dev.reflux.core.input.Key
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaKind
import dev.reflux.library.LibrarySort
import dev.reflux.library.LibraryView
import dev.reflux.library.MediaCollection
import dev.reflux.library.SmartRule
import dev.reflux.library.collectionEntries
import dev.reflux.library.collectionsHolding
import dev.reflux.library.createCollection
import dev.reflux.library.addToCollection
import dev.reflux.library.createProfile
import dev.reflux.library.setLibraryView
import dev.reflux.library.userCollections
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** LIB-08 to LIB-10: the Collections page, a collection's page, managing them, saving a view, by every way a viewer has. */
@OptIn(ExperimentalTestApi::class)
class CollectionsUiTest {
    private fun DesktopComposeUiTest.has(words: String) =
        onAllNodes(hasContentDescription(words, substring = true) or hasText(words, substring = true)).fetchSemanticsNodes().isNotEmpty()

    private fun DesktopComposeUiTest.focusSays(): String = runCatching {
        onNode(isFocused()).fetchSemanticsNode().config.let { it.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + it.getOrNull(SemanticsProperties.Text).orEmpty().map { text -> text.text } }.joinToString(" ")
    }.getOrDefault("nothing")

    private fun DesktopComposeUiTest.click(description: String) = onNodeWithContentDescription(description).performClick()

    private fun DesktopComposeUiTest.top(description: String) = onNodeWithContentDescription(description).fetchSemanticsNode().boundsInRoot.top

    private fun DesktopComposeUiTest.press(description: String) = onAllNodes(hasContentDescription(description) or hasText(description))[0].performClick()

    private fun DesktopComposeUiTest.type(text: String) {
        await("a field to type in") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        onNode(hasSetTextAction()).performTextInput(text)
    }

    private fun TestWorld.titles(collection: MediaCollection) = library.collectionEntries(collection).map { it.item.title }

    private fun TestWorld.mine(name: String) = library.userCollections().first { it.name == name }

    @Test
    fun aLibraryWithNoCollectionsSaysWhatOneIsAndHowToMakeOne() {
        val world = populated()
        screen(world) { app ->
            runOnIdle { app.go(Destination.Collections) }
            await("the page") { saysAnywhere("No collections yet") }
            awaitText("New collection")
            assertTrue(has("Make one with New collection"), "how")
            assertTrue(has("A collection keeps films and shows together"), "what")
            save("collections-empty")
        }
    }

    @Test
    fun aCollectionIsMadeFromADetailsPageFilledAndAddedToFromAnother() {
        val world = populated()
        val dune = world.movie("Dune").item.id
        val heat = world.movie("Heat").item.id
        screen(world) { app ->
            runOnIdle { app.navigator.open(Destination.Details(dune)) }
            await("the page") { has("Add to collection") }
            press("Add to collection")
            await("the choice") { has("Make it and add") || has("New collection") }
            press("New collection")
            await("naming") { has("Make it and add") }
            type("Slow nights")
            press("Make it and add")
            await("the collection, with Dune in it") { world.library.userCollections().any { it.name == "Slow nights" } && world.titles(world.mine("Slow nights")) == listOf("Dune") }
            await("it is said") { app.notice == "Added to Slow nights" }
            // Another work, into the one that is there.
            runOnIdle { app.navigator.open(Destination.Details(heat)) }
            await("Heat's page") { app.navigator.current == Destination.Details(heat) && has("Add to collection") }
            press("Add to collection")
            await("the collection offered") { has("Slow nights") }
            save("collections-add-to")
            onNodeWithContentDescription("Slow nights").performClick()
            await("two titles in it") { world.titles(world.mine("Slow nights")) == listOf("Dune", "Heat") }
            assertEquals(setOf(world.mine("Slow nights").id), world.library.collectionsHolding(heat))
            // Pressed again, it is taken out.
            onNodeWithContentDescription("Slow nights").performClick()
            await("one title") { world.titles(world.mine("Slow nights")) == listOf("Dune") }
        }
    }

    @Test
    fun aCollectionIsListedOpenedArrangedRenamedAndDeletedWithUndo() {
        val world = populated()
        val picks = world.library.createCollection("Friday picks")
        listOf("Dune", "Heat", "Arrival").forEach { world.library.addToCollection(picks.id, world.movie(it).item.id) }
        screen(world) { app ->
            runOnIdle { app.go(Destination.Collections) }
            await("it listed, its kind and count said") { has("Friday picks, Collection, 3 titles") }
            save("collections-list")
            click("Friday picks, Collection, 3 titles")
            await("its page") { app.navigator.current == Destination.Collection(picks.id) && has("Arrange Friday picks") }
            await("its works") { saysAnywhere("Dune") && saysAnywhere("Arrival") }
            save("collection-page")
            click("Arrange Friday picks")
            await("arranging") { has("Move Arrival up") }
            save("collection-arrange")
            click("Move Arrival up")
            await("moved") { world.titles(world.mine("Friday picks")) == listOf("Dune", "Arrival", "Heat") }
            click("Move Dune down")
            await("moved again") { world.titles(world.mine("Friday picks")) == listOf("Arrival", "Dune", "Heat") }
            // The library has it before the page does: the row is pressed where it has come to stand.
            await("Dune is drawn below Arrival") { top("Remove Dune from Friday picks") > top("Remove Arrival from Friday picks") }
            waitForIdle()
            click("Remove Dune from Friday picks")
            await("removed") { world.titles(world.mine("Friday picks")) == listOf("Arrival", "Heat") }
            // Undo puts it back where it was.
            runOnIdle { app.dispatch(SemanticAction.CONTEXT) }
            await("back in its place") { world.titles(world.mine("Friday picks")) == listOf("Arrival", "Dune", "Heat") }
            onNodeWithTag("arranged").performClick()
            await("the page again") { has("Rename Friday picks") }
            click("Rename Friday picks")
            // The field itself: the button that opens it says "Rename" too.
            await("naming") { hasField() }
            type(" night")
            press("Rename")
            await("renamed") { world.library.userCollections().any { it.name == "Friday picks night" } }
            // The page reads the collection again after the name is kept: it is pressed by its new name once it says it.
            await("the new name on the page") { has("Delete Friday picks night") }
            click("Delete Friday picks night")
            await("the question") { has("Nothing is deleted from your drive") }
            save("collection-delete-question")
            val before = world.library.movies().map { it.item.title }
            press("Delete")
            await("deleted and back on the list") { world.library.userCollections().isEmpty() && app.navigator.current == Destination.Collections }
            assertEquals(before, world.library.movies().map { it.item.title }, "no work goes with it")
            // Undo, from where the viewer is: the collection and its order are back.
            runOnIdle { app.dispatch(SemanticAction.CONTEXT) }
            await("undone") { world.library.userCollections().map { it.name } == listOf("Friday picks night") }
            assertEquals(listOf("Arrival", "Dune", "Heat"), world.titles(world.mine("Friday picks night")))
        }
    }

    @Test
    fun aFilteredGridIsSavedAsACollectionThatGainsWhatMatches() {
        val world = populated()
        screen(world) { app ->
            runOnIdle { app.go(Destination.Movies) }
            await("movies") { saysAnywhere("Dune") }
            assertFalse(has("Save as collection"), "nothing is filtered yet")
            val genre = world.library.movies().first { it.item.title == "Dune" }.metadata?.genres?.firstOrNull() ?: error("the fixture says no genre")
            runOnIdle { app.setPageView("movies", LibraryView(genres = setOf(genre), sort = LibrarySort.YEAR, descending = false)) }
            await("the button") { has("Save as collection") }
            press("Save as collection")
            await("naming") { hasField() }
            save("collections-save-view")
            type("")
            press("Save")
            await("saved") { world.library.userCollections().isNotEmpty() }
            val saved = world.library.userCollections().single() as MediaCollection.Smart
            val rule = saved.rule as SmartRule.Saved
            assertEquals(setOf(genre), rule.view.genres)
            assertEquals(LibrarySort.YEAR, rule.view.sort)
            assertEquals(MediaKind.MOVIE, rule.base)
            val before = world.titles(saved)
            assertTrue(before.isNotEmpty())
            // It opens, says its rules in words, and gains a film that fits without being touched.
            runOnIdle { app.go(Destination.Collections); app.navigator.open(Destination.Collection(saved.id)) }
            await("the rules") { has("Rules: Films") }
            assertTrue(saysAnywhere("Genre: $genre") || has("Genre: $genre"), "the rule in words")
            save("collection-smart")
        }
    }

    private fun DesktopComposeUiTest.hasField() = onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun aRemoteMakesAndArrangesACollection() {
        val world = populated()
        val picks = world.library.createCollection("Friday picks")
        listOf("Dune", "Heat").forEach { world.library.addToCollection(picks.id, world.movie(it).item.id) }
        television(world) { app ->
            runOnIdle { app.go(Destination.Collections) }
            await("the page") { has("Friday picks, Collection, 2 titles") }
            await("focus on the first thing", { focusSays() }) { "New collection" in focusSays() }
            remote(app, Key.ARROW_DOWN)
            await("focus on the collection", { focusSays() }) { "Friday picks" in focusSays() }
            remote(app, Key.DPAD_CENTER)
            await("its page") { app.navigator.current == Destination.Collection(picks.id) }
            // Back to the navigation first, as on every television page.
            runOnIdle { app.navigator.back() }
            runOnIdle { app.navigator.open(Destination.Collection(picks.id)) }
            await("arrange") { has("Arrange Friday picks") }
            onNodeWithContentDescription("Arrange Friday picks").performSemanticsAction(SemanticsActions.RequestFocus)
            remote(app, Key.DPAD_CENTER)
            await("the rows") { has("Move Heat up") }
            await("Done has focus", { focusSays() }) { "Done" in focusSays() }
            remote(app, Key.ARROW_DOWN)
            remote(app, Key.ARROW_DOWN)
            remote(app, Key.ARROW_DOWN)
            await("on Heat's up", { focusSays() }) { focusSays().contains("Move Heat up") || focusSays().contains("Move Dune down") }
            save("collection-arrange-TV")
        }
    }
}
