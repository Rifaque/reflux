package dev.reflux.library

import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Movie
import dev.reflux.core.model.Show
import dev.reflux.core.model.WatchState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The profile's taste (HOME-10): weights, damping by count and age, and a profile with no viewing. */
class TasteTest {
    private val now = 1_000 * DAY_MS

    private fun meta(genres: List<String>) = ItemMetadata(
        ref = null, title = null, originalTitle = null, overview = null, tagline = null, genres = genres, runtimeMinutes = null,
        releaseDate = null, rating = null, contentRating = null, externalIds = emptyMap(),
    )

    private fun film(id: String, vararg genres: String, watched: Boolean = false, started: Boolean = false, daysAgo: Long? = null) = LibraryEntry(
        item = Movie(MediaId(id), "Film $id", 2000),
        artwork = emptyMap(),
        watchState = if (watched || started) WatchState(MediaId(id), positionMs = if (started) 60_000 else 0, durationMs = 6_000_000, completed = watched, lastPlayedAtEpochMs = daysAgo?.let { now - it * DAY_MS }) else null,
        availability = Availability.AVAILABLE,
        favorite = false,
        metadata = meta(genres.toList()),
    )

    private fun show(id: String, vararg genres: String, watched: Int, total: Int = 4, daysAgo: Long = 1) = LibraryEntry(
        item = Show(MediaId(id), "Show $id", 2010),
        artwork = emptyMap(),
        watchState = null,
        availability = Availability.AVAILABLE,
        favorite = false,
        metadata = meta(genres.toList()),
        episodes = EpisodeProgress(total = total, watched = watched, begun = 0, lastPlayedAtEpochMs = now - daysAgo * DAY_MS),
    )

    @Test
    fun aProfileWithNoViewingHasNoTasteAndScoresNothing() {
        val taste = Taste.of(listOf(film("a", "Drama"), film("b", "Comedy")), now)
        assertTrue(taste.isEmpty, "works never played say nothing of the profile")
        assertEquals(emptyList(), taste.genres())
        assertEquals(0.0, taste.score(film("c", "Drama")))
        assertFalse(taste.backs("Drama"))
    }

    @Test
    fun oneRecentViewingDoesNotOutweighMoreViewingThatIsOlder() {
        // AC-HOME-10-4: Horror once, yesterday; Drama three times, a year ago. Drama stays first.
        val viewed = listOf(
            film("h", "Horror", watched = true, daysAgo = 1),
            film("d1", "Drama", watched = true, daysAgo = 365),
            film("d2", "Drama", watched = true, daysAgo = 370),
            film("d3", "Drama", watched = true, daysAgo = 380),
        )
        val taste = Taste.of(viewed, now)
        assertEquals(listOf("Drama", "Horror"), taste.genres())
        assertTrue(taste.backs("Drama"))
        assertFalse(taste.backs("Horror"), "one viewing is not enough to speak for a genre")
    }

    @Test
    fun withEqualViewingTheMoreRecentComesFirst() {
        val taste = Taste.of(listOf(film("a", "Comedy", watched = true, daysAgo = 200), film("b", "Thriller", watched = true, daysAgo = 2)), now)
        assertEquals(listOf("Thriller", "Comedy"), taste.genres())
    }

    @Test
    fun recencyHalvesEachHalfLifeAndAnUndatedViewingIsOld() {
        assertEquals(1.0, Taste.recency(now, now), 1e-9)
        assertEquals(0.5, Taste.recency(now - (Taste.HALF_LIFE_DAYS * DAY_MS).toLong(), now), 1e-6)
        assertEquals(0.25, Taste.recency(null, now), 1e-9)
        assertEquals(1.0, Taste.recency(now + DAY_MS, now), 1e-9, "a date in the future counts as now")
    }

    @Test
    fun aStartedWorkIsOneWorkAndWeighsLessThanAFinishedOne() {
        val taste = Taste.of(listOf(film("a", "Western", started = true, daysAgo = 1), film("b", "Musical", watched = true, daysAgo = 100)), now)
        assertEquals(1, taste.genre("Western")!!.works)
        assertEquals(0, taste.genre("Western")!!.finished)
        assertEquals(Taste.STARTED_SHARE, taste.genre("Western")!!.weight)
        assertEquals(1.0, taste.genre("Musical")!!.weight)
        assertTrue(taste.finishedIn("Musical"))
        assertFalse(taste.finishedIn("Western"), "R2: a genre only started is not one finished")
    }

    @Test
    fun twoStartedWorksOutrankOneFinishedYesterday() {
        // D-78 (R3): the number of distinct works decides; a start is a work as much as a finish.
        val taste = Taste.of(
            listOf(
                film("w1", "War", started = true, daysAgo = 300),
                film("w2", "War", started = true, daysAgo = 310),
                film("m", "Mystery", watched = true, daysAgo = 1),
            ),
            now,
        )
        assertEquals(listOf("War", "Mystery"), taste.genres())
        assertTrue(taste.backs("War"))
        assertFalse(taste.backs("Mystery"))
    }

    @Test
    fun finishedAndStartedTogetherAreCountedAsWorks() {
        val taste = Taste.of(
            listOf(
                film("a", "Crime", watched = true, daysAgo = 50),
                film("b", "Crime", started = true, daysAgo = 2),
                film("c", "Crime", "Drama", watched = true, daysAgo = 400),
                film("d", "Drama", started = true, daysAgo = 3),
            ),
            now,
        )
        assertEquals(3, taste.genre("Crime")!!.works)
        assertEquals(2, taste.genre("Crime")!!.finished)
        assertEquals(1.0 + Taste.STARTED_SHARE + 1.0, taste.genre("Crime")!!.weight)
        assertEquals(2, taste.genre("Drama")!!.works)
        assertEquals(listOf("Crime", "Drama"), taste.genres(), "three works before two, whatever their recency")
    }

    @Test
    fun aFilmInTwoGenresCountsTowardEach() {
        val taste = Taste.of(listOf(film("a", "Action", "Comedy", watched = true, daysAgo = 4)), now)
        assertEquals(1, taste.genre("Action")!!.works)
        assertEquals(1, taste.genre("Comedy")!!.works)
    }

    @Test
    fun aSeriesWithoutGenresStillMakesATaste() {
        val seriesOf = { id: MediaId -> if (id.value == "b1") "bond" else null }
        val taste = Taste.of(listOf(film("b1", watched = true, daysAgo = 4)), now, seriesOf)
        assertFalse(taste.isEmpty)
        assertEquals(emptyList(), taste.genres())
    }

    @Test
    fun aShowCountsOnceAsAWorkWhateverItsEpisodes() {
        val taste = Taste.of(listOf(show("s", "Crime", watched = 4, total = 4), show("t", "Crime", watched = 1, total = 10)), now)
        assertEquals(2, taste.genre("Crime")!!.works, "a finished show and a started one: two works")
        assertEquals(1, taste.genre("Crime")!!.finished)
        assertEquals(1.0 + Taste.STARTED_SHARE, taste.genre("Crime")!!.weight)
    }

    @Test
    fun rankingPutsTheBestMatchFirstAndNeverOffersWhatWasFinished() {
        val viewed = listOf(
            film("seen1", "Sci-Fi", "Action", watched = true, daysAgo = 5),
            film("seen2", "Sci-Fi", watched = true, daysAgo = 10),
        )
        val taste = Taste.of(viewed, now)
        val candidates = listOf(film("romance", "Romance"), film("both", "Sci-Fi", "Action"), film("scifi", "Sci-Fi")) + viewed
        val ranked = taste.rank(candidates)
        assertEquals(listOf("both", "scifi", "romance"), ranked.map { it.item.id.value }, "AC-HOME-10-2: nothing finished comes back")
    }

    @Test
    fun aSeriesTheProfileFollowsCountsMoreThanAGenre() {
        val seriesOf = { id: MediaId -> if (id.value.startsWith("bond")) "bond" else null }
        val taste = Taste.of(listOf(film("bond1", "Action", watched = true, daysAgo = 3), film("x", "Drama", watched = true, daysAgo = 3), film("y", "Drama", watched = true, daysAgo = 4)), now, seriesOf)
        val ranked = taste.rank(listOf(film("drama", "Drama"), film("bond2", "Action")), seriesOf)
        assertEquals("bond2", ranked.first().item.id.value)
    }

    @Test
    fun theOrderReadDoesNotChangeTheTasteOrTheRanking() {
        val viewed = listOf(
            film("a", "Drama", watched = true, daysAgo = 3),
            film("b", "Comedy", watched = true, daysAgo = 3),
            film("c", "Drama", "Comedy", started = true, daysAgo = 9),
        )
        val pool = listOf(film("p", "Drama"), film("q", "Comedy"), film("r", "Horror"), film("s", "Drama", "Comedy"))
        val one = Taste.of(viewed, now)
        val other = Taste.of(viewed.reversed(), now)
        assertEquals(one.genres(), other.genres())
        val byId = { list: List<LibraryEntry> -> list.sortedBy { it.item.id.value } }
        assertEquals(one.rank(pool, tieBreak = byId).map { it.item.id }, other.rank(pool.reversed(), tieBreak = byId).map { it.item.id })
    }

    @Test
    fun tiesKeepTheOrderTheCallerGave() {
        val taste = Taste.of(listOf(film("a", "Drama", watched = true, daysAgo = 1)), now)
        val pool = listOf(film("z", "Horror"), film("m", "Horror"), film("k", "Drama"))
        assertEquals(listOf("k", "z", "m"), taste.rank(pool).map { it.item.id.value })
    }
}
