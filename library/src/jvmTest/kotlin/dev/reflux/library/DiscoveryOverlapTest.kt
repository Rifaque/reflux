package dev.reflux.library

import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Movie
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** AC-HOME-10-5: no two rows of suggestions share more than half of their first eight works. */
class DiscoveryOverlapTest {
    private fun film(id: Int) = LibraryEntry(Movie(MediaId("f$id"), "Film $id", 2000), emptyMap(), null, Availability.AVAILABLE, favorite = false)

    private fun row(id: String, ids: IntRange, discovery: Boolean = true) =
        RowCandidate(id, id, ids.map(::film), "", minimum = HomeRules.DISCOVERY_MINIMUM, discovery = discovery)

    private fun firstEight(row: HomeRow) = row.entries.take(HomeRules.OVERLAP_SPAN).map { it.item.id }.toSet()

    @Test
    fun aRowOfSuggestionsLikeAnEarlierOneIsMadeToDiffer() {
        val rows = HomeRules.compose(listOf(row("a", 1..20), row("b", 1..20)), rowLimit = 20)
        assertEquals(2, rows.size)
        val shared = firstEight(rows[0]).intersect(firstEight(rows[1])).size
        assertTrue(shared <= HomeRules.OVERLAP_SPAN / 2, "shared $shared")
        assertEquals(19, rows[1].entries.size, "it loses only the first, for beginning as the other does; the rest move down")
    }

    @Test
    fun everyPairIsKeptApartNotOnlyNeighbours() {
        val rows = HomeRules.compose(listOf(row("a", 1..10), row("b", 5..16), row("c", 1..16)), rowLimit = 20)
        for (i in rows.indices) for (j in i + 1 until rows.size) {
            assertTrue(firstEight(rows[i]).intersect(firstEight(rows[j])).size <= 4, "${rows[i].id} and ${rows[j].id}")
        }
    }

    @Test
    fun aShortRowThatCannotDifferEnoughLosesWhatItRepeats() {
        val rows = HomeRules.compose(listOf(row("a", 1..8), row("b", 1..6)), rowLimit = 20)
        val b = rows.single { it.id == "b" }
        assertEquals(4, b.entries.size, "the four it may share; the rest would be more than half")
    }

    @Test
    fun withRowsShorterThanEightTheWholeRowIsTheSpan() {
        // A narrow screen's row limit of six: the second row still shares at most four works with the first.
        val rows = HomeRules.compose(listOf(row("a", 1..20), row("b", 1..20)), rowLimit = 6)
        assertEquals(2, rows.size)
        assertTrue(rows[0].entries.map { it.item.id }.intersect(rows[1].entries.map { it.item.id }.toSet()).size <= 4)
    }

    @Test
    fun rowsThatAreNotSuggestionsAreLeftAsTheyAre() {
        // Six of its first eight are in the first row's, and its first four are not the first row's (the row-start rule).
        val rows = HomeRules.compose(listOf(row("a", 1..10), row("movies", 3..12, discovery = false)), rowLimit = 20)
        assertEquals((3..12).map { MediaId("f$it") }, rows.single { it.id == "movies" }.entries.map { it.item.id })
    }
}
