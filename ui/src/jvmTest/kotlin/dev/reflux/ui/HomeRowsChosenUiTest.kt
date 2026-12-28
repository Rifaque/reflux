package dev.reflux.ui

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import dev.reflux.library.HomeChoices
import dev.reflux.library.HomeLayout
import dev.reflux.library.addToCollection
import dev.reflux.library.createCollection
import dev.reflux.library.homeChoices
import dev.reflux.library.homeGenres
import dev.reflux.library.profileSetting
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** HOME-03 and HOME-04 on the layout page: a collection added, moved first and removed; cards; genres; a reset that says what it does. */
@OptIn(ExperimentalTestApi::class)
class HomeRowsChosenUiTest {
    private fun DesktopComposeUiTest.has(words: String) =
        onAllNodes(hasContentDescription(words, substring = true) or hasText(words, substring = true)).fetchSemanticsNodes().isNotEmpty()

    /** Opens the sheet of the row [key], and waits for it. */
    private fun DesktopComposeUiTest.sheetOf(key: String) {
        onAllNodes(hasTestTag("row:$key"))[0].performClick()
        await("the sheet of $key") { onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Presses what a row's sheet offers, by its name. */
    private fun DesktopComposeUiTest.inSheet(action: String) =
        onAllNodes(androidx.compose.ui.test.hasAnyAncestor(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)) and hasContentDescription(action, substring = true))[0].performClick()

    private fun DesktopComposeUiTest.closeSheet(app: dev.reflux.ui.state.AppState) {
        runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
        await("the sheet closed") { onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isEmpty() }
    }

    private fun DesktopComposeUiTest.press(words: String) = onAllNodes(hasContentDescription(words) or hasText(words))[0].performClick()

    private fun world() = populated().also { w ->
        val picks = w.library.createCollection("Friday picks")
        listOf("Dune", "Heat").forEach { w.library.addToCollection(picks.id, w.movie(it).item.id) }
    }

    @Test
    fun aCollectionIsAddedToHomeMovedFirstAndTakenOff() {
        val world = world()
        screen(world, width = 1440, height = 3200) { app ->
            runOnIdle { app.navigator.open(Destination.HomeLayout) }
            await("the page") { has("Add a collection") }
            assertTrue(has("Reset Home"), "the reset says what it is")
            press("Add a collection")
            await("the choice") { has("Add Friday picks to Home") }
            save("home-layout-add")
            onNodeWithContentDescription("Add Friday picks to Home").performClick()
            await("added") { world.library.homeChoices().rows.size == 1 }
            val key = "collection:" + world.library.homeChoices().rows.single().ref
            await("its row") { onAllNodes(hasTestTag("row:$key")).fetchSemanticsNodes().isNotEmpty() }
            sheetOf(key)
            // Up is offered while the row has something above it; press it until nothing is, the last press being what puts it first.
            fun first() = world.library.homeChoices().arrangement(HomeLayout.decode(world.library.profileSetting(HomeLayout.KEY))).first().key.startsWith("collection:")
            var presses = 0
            while (!first() && presses < 30) {
                val before = world.library.homeChoices().arrangement(HomeLayout.decode(world.library.profileSetting(HomeLayout.KEY))).map { it.key }
                inSheet("Move up"); waitForIdle(); presses++
                await("it moved up one place") { world.library.homeChoices().arrangement(HomeLayout.decode(world.library.profileSetting(HomeLayout.KEY))).map { it.key } != before }
            }
            assertTrue(presses > 0 && first(), "the row moved to the first place by the up button")
            await("first") { world.library.homeChoices().arrangement(HomeLayout.decode(world.library.profileSetting(HomeLayout.KEY))).first().key.startsWith("collection:") }
            // Home shows it, first, and its wide cards when asked.
            inSheet("Wide cards for Friday picks")
            await("wide") { world.library.homeChoices().cardsOf("collection:" + world.library.homeChoices().rows.single().ref) == true }
            save("home-layout-chosen")
            // Leaving as a viewer does: the sheet first (its scrim is over the navigation), then the page.
            closeSheet(app)
            runOnIdle { app.go(Destination.Home) }
            await("the row on Home") { saysAnywhere("Friday picks") }
            save("home-with-collection")
            runOnIdle { app.navigator.open(Destination.HomeLayout) }
            await("the page again") { onAllNodes(hasTestTag("row:$key")).fetchSemanticsNodes().isNotEmpty() }
            sheetOf(key)
            inSheet("Remove from Home")
            await("removed") { world.library.homeChoices().rows.isEmpty() }
            // Reset: everything back, and nothing kept.
            await("the sheet closed") { onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isEmpty() }
            onAllNodes(hasTestTag("wide:recent"))[0].performClick()
            await("a card style") { !world.library.homeChoices().isDefault }
            press("Reset Home")
            await("what it changes") { has("Your collections and pinned libraries are not touched") }
            onAllNodes(hasTestTag("reset-all"))[0].performClick()
            await("reset") { world.library.homeChoices() == HomeChoices.NONE && world.library.profileSetting(HomeLayout.KEY) == null }
            assertEquals(null, world.library.profileSetting(HomeChoices.KEY))
        }
    }

    /**
     * B-227: each press is made on what is kept at that moment, not on what the page showed before the last one was saved. Two presses
     * of Move up with no time between them move the row two places; a genre switched twice is back as it was.
     */
    @Test
    fun pressesInQuickSuccessionAreEachCounted() {
        val world = world()
        fun order() = world.library.homeChoices().arrangement(HomeLayout.decode(world.library.profileSetting(HomeLayout.KEY))).map { it.key }
        screen(world, width = 1440, height = 3200) { app ->
            runOnIdle { app.navigator.open(Destination.HomeLayout) }
            await("the page") { has("Add a collection") }
            press("Add a collection")
            await("the choice") { has("Add Friday picks to Home") }
            onNodeWithContentDescription("Add Friday picks to Home").performClick()
            await("added") { world.library.homeChoices().rows.size == 1 }
            val key = "collection:" + world.library.homeChoices().rows.single().ref
            await("its row") { onAllNodes(hasTestTag("row:$key")).fetchSemanticsNodes().isNotEmpty() }
            val at = order().indexOfFirst { it.startsWith("collection:") }
            assertTrue(at >= 2, "the new row has two places above it to move into (it is at $at)")
            sheetOf(key)
            val up = onAllNodes(androidx.compose.ui.test.hasAnyAncestor(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)) and hasContentDescription("Move up", substring = true))[0]
            up.performClick()
            up.performClick()
            await("two places up") { order().indexOfFirst { it.startsWith("collection:") } == at - 2 }
            waitForIdle()
            assertEquals(at - 2, order().indexOfFirst { it.startsWith("collection:") }, "both presses counted, and nothing more")
            closeSheet(app)

            // Each change is kept in the background and then said (the revision): both are waited for, so a press that was lost is
            // a wait that never ends, and the state is never read between the two.
            val before = world.library.homeChoices().noRepeats
            val switch = onNode(hasTestTag("no-repeats"))
            val said = app.revision
            switch.performClick()
            switch.performClick()
            await("both presses to be kept", { "${app.revision - said} of 2" }) { app.revision >= said + 2 }
            assertEquals(before, world.library.homeChoices().noRepeats, "switched twice is as it was")
        }
    }

    @Test
    fun singleGenresAreSwitchedOnAndOff() {
        val world = world()
        screen(world, width = 1440, height = 3200) { app ->
            runOnIdle { app.navigator.open(Destination.HomeLayout) }
            await("the row") { onAllNodes(hasTestTag("row:genre")).fetchSemanticsNodes().isNotEmpty() }
            onAllNodes(hasTestTag("row:genre"))[0].performClick()
            val genre = world.library.homeGenres().first()
            await("the genres") { onAllNodes(hasTestTag("genre:${genre.name}")).fetchSemanticsNodes().isNotEmpty() }
            fun shown() = world.library.homeChoices().showsGenre(genre.name, genre.automatic)
            fun turn() = onAllNodes(hasTestTag(if (shown()) "remove:genre:${genre.name}" else "genre:${genre.name}"))[0].performClick()
            turn()
            await("switched") { shown() != genre.automatic }
            waitForIdle()
            await("offered the other way") { onAllNodes(hasTestTag(if (shown()) "remove:genre:${genre.name}" else "genre:${genre.name}")).fetchSemanticsNodes().isNotEmpty() }
            turn()
            await("and back") { shown() == genre.automatic }
        }
    }
}
