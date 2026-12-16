package dev.reflux.ui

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
            assertTrue(has("takes off the rows and genres you added"), "and what it changes")
            press("Add a collection")
            await("the choice") { has("Add Friday picks to Home") }
            save("home-layout-add")
            onNodeWithContentDescription("Add Friday picks to Home").performClick()
            await("added") { world.library.homeChoices().rows.size == 1 }
            await("its row") { has("Move Friday picks up") }
            // Up is offered while the row has something above it; press it until nothing is, the last press being what puts it first.
            fun first() = world.library.homeChoices().arrangement(HomeLayout.decode(world.library.profileSetting(HomeLayout.KEY))).first().key.startsWith("collection:")
            var presses = 0
            while (!first() && presses < 30) {
                val before = world.library.homeChoices().arrangement(HomeLayout.decode(world.library.profileSetting(HomeLayout.KEY))).map { it.key }
                onNodeWithContentDescription("Move Friday picks up").performClick(); waitForIdle(); presses++
                await("it moved up one place") { world.library.homeChoices().arrangement(HomeLayout.decode(world.library.profileSetting(HomeLayout.KEY))).map { it.key } != before }
            }
            assertTrue(presses > 0 && first(), "the row moved to the first place by the up button")
            await("first") { world.library.homeChoices().arrangement(HomeLayout.decode(world.library.profileSetting(HomeLayout.KEY))).first().key.startsWith("collection:") }
            // Home shows it, first, and its wide cards when asked.
            onNodeWithContentDescription("Wide cards for Friday picks").performClick()
            await("wide") { world.library.homeChoices().cardsOf("collection:" + world.library.homeChoices().rows.single().ref) == true }
            save("home-layout-chosen")
            runOnIdle { app.go(Destination.Home) }
            await("the row on Home") { saysAnywhere("Friday picks") }
            save("home-with-collection")
            runOnIdle { app.navigator.open(Destination.HomeLayout) }
            await("the page again") { has("Take Friday picks off Home") }
            onNodeWithContentDescription("Take Friday picks off Home").performClick()
            await("removed") { world.library.homeChoices().rows.isEmpty() }
            // Reset: everything back, and nothing kept.
            press("Wide cards for Recently Added")
            await("a card style") { !world.library.homeChoices().isDefault }
            press("Reset Home to its default")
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
            await("its row") { has("Move Friday picks up") }
            val at = order().indexOfFirst { it.startsWith("collection:") }
            assertTrue(at >= 2, "the new row has two places above it to move into (it is at $at)")
            val up = onNodeWithContentDescription("Move Friday picks up")
            up.performClick()
            up.performClick()
            await("two places up") { order().indexOfFirst { it.startsWith("collection:") } == at - 2 }
            waitForIdle()
            assertEquals(at - 2, order().indexOfFirst { it.startsWith("collection:") }, "both presses counted, and nothing more")

            val genre = world.library.homeGenres().first()
            val before = world.library.homeChoices().showsGenre(genre.name, genre.automatic)
            val switch = onNode(androidx.compose.ui.test.hasTestTag("genre:${genre.name}"))
            switch.performClick()
            switch.performClick()
            waitForIdle()
            await("settled") { true }
            assertEquals(before, world.library.homeChoices().showsGenre(genre.name, genre.automatic), "switched twice is as it was")
        }
    }

    @Test
    fun singleGenresAreSwitchedOnAndOff() {
        val world = world()
        screen(world, width = 1440, height = 3200) { app ->
            runOnIdle { app.navigator.open(Destination.HomeLayout) }
            await("genres") { has("Switch single genres") }
            val genre = world.library.homeGenres().first()
            onAllNodes(androidx.compose.ui.test.hasTestTag("genre:${genre.name}"))[0].performClick()
            await("switched") { world.library.homeChoices().showsGenre(genre.name, genre.automatic) != genre.automatic }
        }
    }
}
