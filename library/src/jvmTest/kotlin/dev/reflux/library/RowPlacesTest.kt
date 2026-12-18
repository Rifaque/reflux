package dev.reflux.library

import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Movie
import dev.reflux.core.model.Show
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * AC-HOME-01-5, as reworded by D-82: a work stands in at most two rows of one Home; a show in Latest, which stands for its
 * new episodes, does not count towards its two (B-210).
 */
class RowPlacesTest {
    private fun film(id: Int) = LibraryEntry(Movie(MediaId("f$id"), "Film $id", 2000), emptyMap(), null, Availability.AVAILABLE, favorite = false)
    private val show = LibraryEntry(Show(MediaId("s1"), "Show", 2020), emptyMap(), null, Availability.AVAILABLE, favorite = false)
    /** The show as Latest holds it: a card for its new episodes. */
    private val showInLatest = show.copy(newEpisodes = 3)

    private fun row(id: String, entries: List<LibraryEntry>, keepsItsStart: Boolean = false) = RowCandidate(id, id, entries, "", keepsItsStart = keepsItsStart)

    private fun placesOf(rows: List<HomeRow>, id: String) = rows.count { row -> row.entries.any { it.item.id.value == id } }

    @Test
    fun aWorkIsInTwoRowsAtMost() {
        val films = (1..6).map(::film)
        val rows = HomeRules.compose(listOf(row("a", films), row("b", films.reversed()), row("c", films)), rowLimit = 20)
        assertTrue(films.all { placesOf(rows, it.item.id.value) <= 2 }, rows.map { r -> r.id to r.entries.map { it.item.id.value } }.toString())
        assertEquals(listOf("a", "b"), rows.map { it.id }, "the third row has nothing left to hold")
    }

    @Test
    fun aShowInLatestDoesNotTakeOneOfItsTwo() {
        val films = (1..4).map(::film)
        // Rows shorter than four, so the row-start rule (no two rows begin with the same four) plays no part.
        val rows = HomeRules.compose(
            listOf(row("latest", listOf(showInLatest) + films, keepsItsStart = true), row("shows", listOf(show, film(9))), row("more", listOf(show, film(10)))),
            rowLimit = 20,
        )
        // In Latest, and still in two rows of its own beside it.
        assertEquals(3, placesOf(rows, "s1"), rows.map { r -> r.id to r.entries.map { it.item.id.value } }.toString())
        assertTrue(films.all { placesOf(rows, it.item.id.value) <= 2 }, "a film's two are counted as before")
    }

    @Test
    fun theShowItselfCountsWhereItIsNotLatestsCard() {
        // The same show without its count of new episodes is the work, counted like any other.
        val rows = HomeRules.compose(listOf(row("a", listOf(show, film(1))), row("b", listOf(show, film(2))), row("c", listOf(show, film(3)))), rowLimit = 20)
        assertEquals(2, placesOf(rows, "s1"))
    }
}
