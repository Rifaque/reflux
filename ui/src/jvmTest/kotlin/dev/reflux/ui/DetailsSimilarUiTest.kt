package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import dev.reflux.library.moreLikeThis
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** "More like this" on a film's page (DETAIL-02), over the fixture library: the row, its reasons, and its absence. */
@OptIn(ExperimentalTestApi::class)
class DetailsSimilarUiTest {
    private val world = populated()
    private val dune = world.library.movies().single { it.item.title == "Dune" && (it.item as dev.reflux.core.model.Movie).year == 2021 }.item.id
    private val arrival = world.movie("Arrival").item.id
    private val pageList = SemanticsMatcher("the page's list") { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null && it.config.getOrNull(SemanticsProperties.CollectionInfo) != null }

    @Test
    fun theRowNamesWorksOfTheSameDirectorAndTheSameGenresAndNeverTheWorkItself() {
        val row = world.library.moreLikeThis(dune)
        assertEquals(setOf("Arrival", "Blade Runner 2049", "Interstellar"), row.map { it.first.item.title }.toSet())
        assertTrue(row.none { it.first.item.id == dune })
        assertTrue(row.first { it.first.item.title == "Arrival" }.second.why.startsWith("Same director: "))
        assertEquals(row, world.library.moreLikeThis(dune), "the same library, the same row")
    }

    @Test
    fun aFilmWithFewerThanThreeSimilarHasNoRow() {
        assertEquals(emptyList(), world.library.moreLikeThis(arrival).takeIf { it.size < 3 } ?: emptyList())
        screen(world, FakePlatform(), 1280, 800) { app ->
            runOnIdle { app.navigator.open(Destination.Details(arrival)) }
            await("the page") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(onAllNodes(hasText("More like this")).fetchSemanticsNodes().isEmpty())
        }
    }

    @Test
    fun theRowIsOnThePageWithEachReason() = screen(world, FakePlatform(), 1280, 800) { app ->
        runOnIdle { app.navigator.open(Destination.Details(dune)) }
        await("the page") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
        onNode(pageList).performScrollToNode(hasText("More like this"))
        await("the reasons") { onAllNodes(hasText("Same director: ", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        save("details-more-like-this")
    }
}
