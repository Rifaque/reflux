package dev.reflux.library

import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Movie
import dev.reflux.core.model.Show
import dev.reflux.core.model.WatchState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** The rules behind Home's rows (HOME-01, HOME-02, HOME-05): each as a function, tested without a library. */
class HomeRulesTest {
    private val now = 1_000 * DAY_MS

    private fun meta(genres: List<String> = emptyList(), rating: Double? = null) = ItemMetadata(
        ref = null, title = null, originalTitle = null, overview = null, tagline = null, genres = genres, runtimeMinutes = null,
        releaseDate = null, rating = rating, contentRating = null, externalIds = emptyMap(),
    )

    private fun film(
        id: String,
        genres: List<String> = emptyList(),
        rating: Double? = null,
        watched: Boolean = false,
        playedAt: Long? = null,
        away: Boolean = false,
    ) = LibraryEntry(
        item = Movie(MediaId(id), "Film $id", 2000),
        artwork = mapOf(ArtworkKind.BACKDROP to ArtworkLocator.Remote("https://img/$id.jpg")),
        watchState = if (watched || playedAt != null) WatchState(MediaId(id), completed = watched, lastPlayedAtEpochMs = playedAt) else null,
        availability = if (away) Availability.UNAVAILABLE else Availability.AVAILABLE,
        favorite = false,
        metadata = meta(genres, rating),
    )

    private fun show(id: String, watched: Int = 0, begun: Int = 0, total: Int = 10, playedAt: Long? = null) = LibraryEntry(
        item = Show(MediaId(id), "Show $id", 2010),
        artwork = mapOf(ArtworkKind.BACKDROP to ArtworkLocator.Remote("https://img/$id.jpg")),
        watchState = null,
        availability = Availability.AVAILABLE,
        favorite = false,
        metadata = meta(),
        episodes = EpisodeProgress(total, watched, begun, playedAt),
    )

    private fun candidate(id: String, entries: List<LibraryEntry>, minimum: Int = 1) = RowCandidate(id, id, entries, "reason of $id", minimum = minimum)
    private fun films(range: IntRange) = range.map { film("f$it") }
    private fun ids(row: HomeRow) = row.entries.map { it.item.id.value }

    // Rows together --------------------------------------------------------------------------------------------------

    @Test
    fun aWorkStandsInAtMostTwoRows() {
        val all = films(1..8)
        val rows = HomeRules.compose(listOf("a", "b", "c", "d").map { candidate(it, all.drop(it.single() - 'a')) }, rowLimit = 20)
        val uses = rows.flatMap { it.entries }.groupingBy { it.item.id }.eachCount()
        assertTrue(uses.values.all { it <= 2 }, "$uses")
        assertEquals(listOf("a", "b"), rows.map { it.id }.take(2))
    }

    /** AC-HOME-01-5 as reworded (B-210, D-82): a show in Latest stands for its new episodes and takes none of its own two rows. */
    @Test
    fun aShowInLatestDoesNotCountTowardsItsTwoRows() {
        val inLatest = show("s").copy(newEpisodes = 3)
        val rows = HomeRules.compose(
            listOf(
                RowCandidate("latest", "Latest", listOf(inLatest), "new episodes", keepsItsStart = true),
                candidate("a", listOf(show("s"))),
                candidate("b", listOf(show("s"))),
                candidate("c", listOf(show("s"))),
            ),
            rowLimit = 20,
        )
        assertEquals(listOf("latest", "a", "b"), rows.map { it.id }, "Latest, then its two rows; a third is not given it")
    }

    @Test
    fun noTwoRowsBeginWithTheSameFour() {
        val same = films(1..10)
        val rows = HomeRules.compose(listOf(candidate("a", same), candidate("b", same), candidate("c", films(11..20)), candidate("d", films(11..20))), rowLimit = 20)
        val beginnings = rows.filter { it.entries.size >= 4 }.map { row -> ids(row).take(4).toSet() }
        assertEquals(beginnings.size, beginnings.toSet().size, "$beginnings")
        assertEquals(listOf("a", "b", "c", "d"), rows.map { it.id })
        assertEquals(ids(rows[0]), same.map { it.item.id.value }, "the first row keeps its works")
        assertEquals(same.drop(1).map { it.item.id.value }, ids(rows[1]), "the second gives up the first it shares")
    }

    @Test
    fun aRowWithTooFewLeftIsNotShownAndLeavesNoGap() {
        val few = films(1..3)
        val rows = HomeRules.compose(listOf(candidate("a", few), candidate("b", few), candidate("c", few, minimum = 4)), rowLimit = 20)
        assertEquals(listOf("a", "b"), rows.map { it.id }, "the third finds the works used twice and has none")
        assertEquals(emptyList(), HomeRules.compose(listOf(candidate("x", emptyList())), 20))
    }

    @Test
    fun aRowCarriesItsOwnReasonAndTheLimit() {
        val rows = HomeRules.compose(listOf(candidate("a", films(1..30))), rowLimit = 20)
        assertEquals(20, rows.single().entries.size)
        assertEquals("reason of a", rows.single().reason)
    }

    // Recently Added -------------------------------------------------------------------------------------------------

    @Test
    fun datesOfOneScanSayNothingAndADayLaterSaysSomething() {
        assertFalse(HomeRules.spread(dated = emptyList(), seen = listOf(5 * DAY_MS, 5 * DAY_MS + 4_000, 5 * DAY_MS + 9_000)), "a fresh library")
        assertFalse(HomeRules.spread(dated = listOf(DAY_MS), seen = emptyList()), "one dated work has no spread")
        assertTrue(HomeRules.spread(dated = emptyList(), seen = listOf(6 * DAY_MS, 5 * DAY_MS, 5 * DAY_MS)), "a file added the next day")
        assertTrue(HomeRules.spread(dated = listOf(1 * DAY_MS, 400 * DAY_MS), seen = listOf(900 * DAY_MS, 900 * DAY_MS)), "the source's own dates, when there are any")
    }

    // The viewer's own rows ------------------------------------------------------------------------------------------

    @Test
    fun newEpisodesAreStartedShowsWithSomethingAddedInTwoWeeks() {
        val started = show("s1", watched = 2)
        val begun = show("s2", begun = 1)
        val never = show("s3")
        val done = show("s4", watched = 10)
        val old = show("s5", watched = 3)
        val added = mapOf(
            started.item.id to now - 3 * DAY_MS, begun.item.id to now - 1 * DAY_MS, never.item.id to now - DAY_MS,
            done.item.id to now - DAY_MS, old.item.id to now - 15 * DAY_MS,
        )
        val row = HomeRules.newEpisodes(listOf(started, begun, never, done, old), added, now)
        assertEquals(listOf("s2", "s1"), row.map { it.item.id.value }, "newest first; not begun, finished or older than 14 days")
    }

    @Test
    fun recentlyWatchedIsWhatWasFinishedInSixtyDaysLatestFirst() {
        val works = listOf(
            film("a", watched = true, playedAt = now - 5 * DAY_MS), film("b", watched = true, playedAt = now - 1 * DAY_MS),
            film("c", watched = true, playedAt = now - 70 * DAY_MS), film("d", playedAt = now - DAY_MS), film("e"),
        )
        assertEquals(listOf("b", "a"), HomeRules.recentlyWatched(works, now).map { it.item.id.value })
    }

    @Test
    fun becauseYouWatchedNamesWhatItSharesAndIsNeverTheWorkItself() {
        val seed = film("seed", genres = listOf("Drama", "Crime", "Thriller"), watched = true, playedAt = now)
        val works = listOf(
            seed,
            film("two", genres = listOf("Drama", "Crime"), rating = 6.0),
            film("three", genres = listOf("Drama", "Crime", "Thriller"), rating = 5.0),
            film("one", genres = listOf("Drama"), rating = 9.0),
            film("seen", genres = listOf("Drama", "Crime"), watched = true, playedAt = now - DAY_MS),
            film("series", genres = listOf("Comedy"), rating = 4.0),
            film("tie", genres = listOf("Drama", "Crime"), rating = 6.0),
        )
        val series = mapOf(MediaId("seed") to "S", MediaId("series") to "S")
        val row = HomeRules.because(seed, works) { series[it] }
        assertEquals(listOf("three", "tie", "two", "series"), row.map { it.item.id.value }, "most in common, then rating, then identity: a series counts as two in common")
        assertTrue(row.none { it.watched || it.item.id.value == "seed" })
        assertEquals(seed, HomeRules.lastFinished(works.filter { it.item.id.value != "seen" } + film("older", watched = true, playedAt = now - 9 * DAY_MS)))
    }

    @Test
    fun hiddenGemsAreRatedNeverPlayedAndOldEnoughToSayIt() {
        val gems = listOf(
            film("g1", rating = 8.0), film("g2", rating = 9.1), film("low", rating = 7.9), film("played", rating = 9.0, playedAt = now - 100 * DAY_MS),
            film("recent", rating = 9.0), film("undated", rating = 9.0), film("seen", rating = 9.0, watched = true, playedAt = now - 90 * DAY_MS),
        )
        val added = mapOf(
            MediaId("g1") to now - 40 * DAY_MS, MediaId("g2") to now - 31 * DAY_MS, MediaId("low") to now - 40 * DAY_MS,
            MediaId("played") to now - 40 * DAY_MS, MediaId("recent") to now - 29 * DAY_MS, MediaId("seen") to now - 400 * DAY_MS,
        )
        val row = HomeRules.hiddenGems(gems, added, now, "main:1")
        assertEquals(8.0, HomeRules.GEM_RATING)
        assertEquals(setOf("g1", "g2"), row.map { it.item.id.value }.toSet(), "8.0 is in, 7.9 is out")
        assertEquals(row, HomeRules.hiddenGems(gems.reversed(), added, now, "main:1"), "the same day gives the same order whatever the order read")
    }

    @Test
    fun hiddenGemsComeBiasedToTheHigherRatedAndYetNotInAFixedOrder() {
        val works = listOf(film("high", rating = 9.2), film("mid", rating = 8.6), film("edge", rating = 8.0), film("edge2", rating = 8.0))
        val added = works.associate { it.item.id to now - 60 * DAY_MS }
        val orders = (1..500).map { day -> HomeRules.hiddenGems(works, added, now, "main:$day").map { it.item.id.value } }
        fun mean(id: String) = orders.map { it.indexOf(id) }.average()
        assertTrue(mean("high") < mean("edge"), "a 9.2 comes earlier on average than an 8.0: ${mean("high")} against ${mean("edge")}")
        assertTrue(mean("high") < mean("mid") && mean("mid") < mean("edge"), "and the order of the means follows the ratings")
        assertTrue(orders.any { it.first() == "edge" }, "a lower rated film can still come first")
        assertTrue(orders.map { it.first() }.toSet().size > 1, "the order is not fixed")
        assertEquals(orders[7], HomeRules.hiddenGems(works.reversed(), added, now, "main:8").map { it.item.id.value }, "the same seed gives the same order")
        assertTrue(orders.distinct().size > 1 && orders[0] != orders[1] || orders[1] != orders[2], "another day, another order")
    }

    @Test
    fun theDayAndTheProfileDecideTheOrderAndNothingElseDoes() {
        val all = films(1..20)
        assertEquals(dailyOrder(all, "main:7"), dailyOrder(all.shuffled(), "main:7"))
        assertNotEquals(dailyOrder(all, "main:7"), dailyOrder(all, "main:8"), "the next day")
        assertNotEquals(dailyOrder(all, "main:7"), dailyOrder(all, "sam:7"), "another profile")
    }

    @Test
    fun genresOfWhatTheViewerFinishedComeBeforeTheLibrarysOwn() {
        val finished = listOf(film("a", genres = listOf("Western"), watched = true), film("b", genres = listOf("Western", "War"), watched = true))
        val library = listOf("Drama", "Drama", "Drama", "Comedy", "Comedy", "Action").mapIndexed { i, g -> film("l$i", genres = listOf(g)) }
        val (genres, own) = HomeRules.genres(Taste.of(finished, now = 0), library, count = 4)
        assertEquals(listOf("Western", "War", "Drama", "Comedy"), genres)
        assertEquals(setOf("Western", "War"), own)
        assertEquals(emptyList(), HomeRules.genres(Taste.NONE, listOf(film("x")), count = 4).first, "a library without genres has no genre rows")
        assertEquals(listOf("Drama", "Comedy", "Action"), HomeRules.genres(Taste.NONE, library, count = 4).first, "a new profile has the library's own")
    }
}
