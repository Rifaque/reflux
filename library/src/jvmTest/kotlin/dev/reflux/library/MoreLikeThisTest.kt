package dev.reflux.library

import dev.reflux.core.model.MediaId
import java.util.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** "More like this" (DETAIL-02): the same row for the same library, a true reason for each card, and never what cannot be played. */
class MoreLikeThisTest {
    private fun work(
        id: String,
        year: Int? = 2000,
        genres: List<String> = emptyList(),
        series: String? = null,
        makers: List<String> = emptyList(),
        lead: List<String> = emptyList(),
        watched: Boolean = false,
        playable: Boolean = true,
        title: String = id,
    ) = Resemblance(MediaId(id), title, year, genres, series, makers, lead, watched, playable)

    private val subject = work("subject", 2000, listOf("Drama", "Crime"), series = "Saga", makers = listOf("Ana Reyes"), lead = listOf("Kim Lee", "Tom Ash"))

    private val library = listOf(
        work("sequel", 2003, listOf("Comedy"), series = "Saga"),
        work("same-director", 1990, listOf("Horror"), makers = listOf("ana reyes")),
        work("same-actor", 2010, listOf("Horror"), lead = listOf("Zed Zed", "Tom Ash")),
        work("same-genres", 2004, listOf("Crime", "Drama", "Thriller")),
        work("far-period", 1950, listOf("Crime", "Drama")),
        work("one-genre", 2001, listOf("Drama")),
        work("away", 2000, listOf("Crime", "Drama"), playable = false),
        work("seen", 2001, listOf("Crime", "Drama"), watched = true),
    )

    @Test
    fun seriesFirstThenPeopleThenGenresAndWatchedLastWithEachReasonTrue() {
        val row = MoreLikeThis.of(subject, library)
        assertEquals(listOf("sequel", "same-director", "same-actor", "same-genres", "seen"), row.map { it.id.value })
        assertEquals("Same series: Saga", row[0].why)
        assertEquals("Same director: Ana Reyes", row[1].why)
        assertEquals("With Tom Ash", row[2].why)
        assertEquals("Both Drama and Crime, from 2004", row[3].why)
    }

    @Test
    fun neverItselfNeverAwayNeverTwice() {
        val row = MoreLikeThis.of(subject, library + library + subject + work("copy", 2004, listOf("Crime", "Drama", "Thriller"), title = "same-genres"))
        val ids = row.map { it.id.value }
        assertTrue("subject" !in ids && "away" !in ids)
        assertEquals(ids.distinct(), ids)
        assertEquals(1, ids.count { it == "same-genres" || it == "copy" }, "the same work under two ids is one card")
    }

    @Test
    fun theSameLibraryGivesTheSameRowInAnyOrder() {
        val expected = MoreLikeThis.of(subject, library)
        repeat(20) { seed -> assertEquals(expected, MoreLikeThis.of(subject, library.shuffled(Random(seed.toLong())))) }
    }

    @Test
    fun withFewerThanThreeThereIsNoRow() {
        assertEquals(emptyList(), MoreLikeThis.of(subject, library.take(2)))
        assertEquals(emptyList(), MoreLikeThis.of(subject, library.filter { it.id.value in setOf("sequel", "same-actor", "away", "one-genre") }))
        assertEquals(3, MoreLikeThis.of(subject, library.filter { it.id.value in setOf("sequel", "same-actor", "same-director") }).size)
    }

    @Test
    fun aWorkWithoutYearOrCreditsIsMatchedOnlyWhatItSharesAndNothingIsInvented() {
        val bare = work("bare", null, genres = emptyList())
        assertEquals(emptyList(), MoreLikeThis.of(bare, library))
    }

    @Test
    fun theRowIsAtMostTwelve() {
        val many = (1..40).map { work("s$it", 2000, series = "Saga") }
        assertEquals(MoreLikeThis.LIMIT, MoreLikeThis.of(subject, many).size)
    }

    @Test
    fun aShowIsJudgedByTheSameRuleAsAFilm() {
        // B-216: films and shows by one rule. The same works, as shows: the same row, the maker named as a creator; and with
        // fewer than three, none, as for a film.
        fun asShows(works: List<Resemblance>) = works.map { it.copy(show = true) }
        val show = subject.copy(series = null, show = true)
        val films = MoreLikeThis.of(subject.copy(series = null), library.filter { it.series == null })
        val shows = MoreLikeThis.of(show, asShows(library.filter { it.series == null }))
        assertEquals(films.map { it.id }, shows.map { it.id })
        assertEquals("Same creator: Ana Reyes", shows.first { it.id.value == "same-director" }.why)
        assertEquals(emptyList(), MoreLikeThis.of(show, asShows(library.filter { it.id.value in setOf("same-actor", "one-genre", "far-period") })))
    }

    @Test
    fun tooFewSimilarGivesFewerOrNoneAndNothingElseIsBroughtIn() {
        // D-81: More Like This never falls back to anything but resemblance (the profile's taste included). A library of works
        // that share nothing with the subject, however many and however watched, gives no row; it is never filled up to three.
        val unrelated = (1..30).map { work("other$it", 1960 + it, listOf("Western"), makers = listOf("Someone Else")) }
        assertEquals(emptyList(), MoreLikeThis.of(subject, unrelated))
        assertEquals(listOf("sequel", "same-director", "same-actor"), MoreLikeThis.of(subject, unrelated + library.take(3)).map { it.id.value })
    }
}
