package dev.reflux.library

import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Movie
import dev.reflux.core.model.WatchState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** HOME-10: the hero's well rated suggestions follow the profile's taste, and never offer what it finished (AC-HOME-10-2). */
class HeroTasteTest {
    private val now = 1_000 * DAY_MS

    private fun film(id: String, genre: String, watched: Boolean = false, away: Boolean = false) = LibraryEntry(
        item = Movie(MediaId(id), "Film $id", 2000),
        artwork = mapOf(ArtworkKind.BACKDROP to ArtworkLocator.Remote("https://img/$id.jpg")),
        watchState = if (watched) WatchState(MediaId(id), completed = true, lastPlayedAtEpochMs = now - DAY_MS) else null,
        availability = if (away) Availability.UNAVAILABLE else Availability.AVAILABLE,
        favorite = false,
        metadata = ItemMetadata(
            ref = null, title = null, originalTitle = null, overview = null, tagline = null, genres = listOf(genre), runtimeMinutes = null,
            releaseDate = null, rating = 8.0, contentRating = null, externalIds = emptyMap(),
        ),
    )

    @Test
    fun onEveryDayTheRatedSuggestionsMatchingTheTasteComeFirst() {
        val seen = listOf(film("w1", "Western", watched = true), film("w2", "Western", watched = true))
        val library = seen + (1..6).map { film("d$it", "Drama") } + (1..2).map { film("x$it", "Western") }
        val taste = Taste.of(library, now)
        for (day in 1L..10L) {
            val rated = Hero.select(HeroInputs(library = library, taste = taste), day, "main").picks.filter { it.reason == HeroReason.RATED }
            assertEquals(setOf("x1", "x2"), rated.take(2).map { it.entry.item.id.value }.toSet(), "day $day: ${rated.map { it.entry.item.id.value }}")
            assertTrue(rated.none { it.entry.watched }, "nothing finished is suggested")
        }
    }

    @Test
    fun withEverythingAwayTheFewShownAreUnfinishedAndFollowTheTaste() {
        val seen = listOf(film("w1", "Western", watched = true, away = true), film("w2", "Western", watched = true, away = true))
        val library = seen + (1..5).map { film("d$it", "Drama", away = true) } + film("x1", "Western", away = true)
        val selection = Hero.select(HeroInputs(library = library, taste = Taste.of(library, now)), 3, "main")
        assertTrue(selection.awayOnly)
        assertTrue(selection.picks.size <= Hero.AWAY_MAX)
        assertTrue(selection.picks.none { it.entry.watched }, "D-77: nothing finished, away or not")
        assertEquals("x1", selection.picks.first().entry.item.id.value, "the taste's match first")
    }

    @Test
    fun withoutATasteTheDayStillDecides() {
        val library = (1..12).map { film("d$it", "Drama") }
        val orders = (1L..6L).map { day -> Hero.select(HeroInputs(library = library), day, "main").picks.map { it.entry.item.id } }
        assertTrue(orders.toSet().size > 1, "another day, another order")
    }
}
