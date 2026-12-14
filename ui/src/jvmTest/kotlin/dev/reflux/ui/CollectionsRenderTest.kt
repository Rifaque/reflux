package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import dev.reflux.library.LibrarySort
import dev.reflux.library.LibraryView
import dev.reflux.library.MediaCollection
import dev.reflux.library.SmartRule
import dev.reflux.library.addToCollection
import dev.reflux.library.createCollection
import dev.reflux.library.createSmartCollection
import dev.reflux.library.userCollections
import dev.reflux.ui.state.CollectionDialog
import dev.reflux.ui.state.Destination
import kotlin.test.Test

/** The collection pages at the six review sizes, saved as `review-<page>-<size>.png` where screenshots are asked for. */
@OptIn(ExperimentalTestApi::class)
class CollectionsRenderTest {
    @Test
    fun collectionPagesAtEverySize() {
        for (size in ReviewSize.entries) {
            val world = populated()
            val picks = world.library.createCollection("Friday picks")
            listOf("Dune", "Heat", "Arrival", "Alien").forEach { world.library.addToCollection(picks.id, world.movie(it).item.id) }
            world.library.createSmartCollection("Nineties", SmartRule.Saved(LibraryView(sort = LibrarySort.YEAR, decades = setOf(1990)), base = dev.reflux.core.model.MediaKind.MOVIE))
            val platform = FakePlatform(television = size.television)
            screen(world, platform, width = (size.width * size.density).toInt(), height = (size.height * size.density).toInt(), density = size.density) { app ->
                val name = size.name.lowercase()
                runOnIdle { app.go(Destination.Collections) }
                await("the list") { saysAnywhere("Nineties") || onAllNodesWithContentDescriptionText("Nineties") }
                save("review-collections-$name")
                runOnIdle { app.navigator.open(Destination.Collection(world.library.userCollections().first { it.name == "Nineties" }.id)) }
                await("the smart page") { onAllNodesWithContentDescriptionText("Rules") }
                save("review-collection-smart-$name")
                runOnIdle { app.navigator.open(Destination.HomeLayout) }
                await("the layout") { onAllNodesWithContentDescriptionText("Choose which rows") }
                save("review-homelayout-$name")
                runOnIdle { app.go(Destination.Home); app.openCollectionDialog(CollectionDialog.AddTo(world.movie("Heat").item.id, "Heat")) }
                await("the dialog") { onAllNodesWithContentDescriptionText("New collection") }
                save("review-addto-$name")
            }
        }
    }

    private fun androidx.compose.ui.test.DesktopComposeUiTest.onAllNodesWithContentDescriptionText(text: String) =
        onAllNodes(androidx.compose.ui.test.hasContentDescription(text, substring = true) or androidx.compose.ui.test.hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
}
