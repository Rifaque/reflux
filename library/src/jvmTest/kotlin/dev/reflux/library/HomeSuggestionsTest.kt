package dev.reflux.library

import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Movie
import dev.reflux.core.model.WatchState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Home's hero suggestions (RC 1 Part 2, K) and a profile's Home layout (L). */
class HomeSuggestionsTest {
    private fun movie(title: String, backdrop: Boolean = true, watched: Boolean = false, away: Boolean = false, rating: Double? = null): LibraryEntry {
        val id = "m-${title.hashCode().toUInt()}"
        return LibraryEntry(
            item = Movie(MediaId(id), title, 2000),
            artwork = if (backdrop) mapOf(ArtworkKind.BACKDROP to ArtworkLocator.Remote("https://img/$id.jpg")) else emptyMap(),
            watchState = if (watched) WatchState(MediaId(id), completed = true) else null,
            availability = if (away) Availability.UNAVAILABLE else Availability.AVAILABLE,
            favorite = false,
        )
    }

    private val library = (1..30).map { movie("Film $it") }

    private fun select(inputs: HeroInputs, day: Long = 3, viewer: String = "main") = Hero.select(inputs, day, viewer)

    @Test
    fun theFeaturedWorkComesFirstThenOthersEachOnce() {
        val continuing = library[7]
        val suggestions = select(HeroInputs(continuing = listOf(continuing), library = library)).entries
        assertEquals(continuing, suggestions.first(), "Home opens where the first claim says")
        assertEquals(Hero.MAX, suggestions.size)
        assertEquals(suggestions.size, suggestions.map { it.item.id }.toSet().size, "no work twice, so none follows itself, round the end too")
    }

    @Test
    fun theOrderHoldsForADayAndChangesWithTheNext() {
        val one = select(HeroInputs(library = library), day = 1).entries
        assertEquals(one, select(HeroInputs(library = library.shuffled()), day = 1).entries, "the library's own order decides nothing")
        assertEquals(one, select(HeroInputs(library = library), day = 1).entries, "a restart on the same day is the same")
        val others = (2L..6L).map { select(HeroInputs(library = library), day = it).entries }
        assertTrue(others.any { it != one }, "another day, another order")
        assertNotEquals(one, select(HeroInputs(library = library), day = 1, viewer = "sam").entries, "and another profile's")
    }

    @Test
    fun onlyWorksWithArtworkAndPlayableAndUnwatchedFirst() {
        val few = listOf(movie("Lead"), movie("Bare", backdrop = false), movie("Seen", watched = true), movie("Away", away = true), movie("Fresh"))
        val suggestions = select(HeroInputs(continuing = few.take(1), library = few)).entries.map { it.item.title }
        assertEquals("Lead", suggestions.first())
        assertTrue("Bare" !in suggestions, "no backdrop, no hero")
        assertTrue("Away" !in suggestions, "a work that is away waits while others can be played")
        // AC-HOME-10-2, D-77: what the profile finished is not suggested again, even to fill a small library's hero.
        assertEquals(setOf("Lead", "Fresh"), suggestions.toSet(), "a small library shows what it has not finished")
        assertTrue(select(HeroInputs()).picks.isEmpty(), "nothing featured, nothing to turn through")
    }

    @Test
    fun aLayoutKeepsEverySectionOnceAndReadsBackAsItWas() {
        val layout = HomeLayout.DEFAULT.moved(HomeSection.MOVIES, -HomeSection.entries.size).toggled(HomeSection.QUALITY)
        assertEquals(HomeSection.MOVIES, layout.order.first())
        assertEquals(layout, HomeLayout.decode(layout.encode()))
        assertTrue(HomeSection.QUALITY !in layout.shown)
        assertEquals(HomeSection.entries.toSet(), layout.order.toSet())
        // Moves stop at the ends.
        assertEquals(layout, layout.moved(HomeSection.MOVIES, -1))
        // Damaged or unknown text is the default; a section a stored layout does not name keeps its default place, shown.
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode("v9;movies"))
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode(null))
        val older = HomeLayout.decode("v1;movies,continue,-recent")
        assertEquals(listOf(HomeSection.MOVIES, HomeSection.CONTINUE, HomeSection.RECENT, HomeSection.LATEST, HomeSection.FAVORITES), older.order.take(5))
        assertEquals(setOf(HomeSection.RECENT), older.hidden)
        assertEquals(HomeSection.entries.size, older.order.size)
    }

    @Test
    fun rowsBelongToTheirSection() {
        assertEquals(HomeSection.COLLECTIONS, HomeSection.of("franchise:42"))
        assertEquals(HomeSection.GENRES, HomeSection.of("genre:Drama"))
        assertEquals(HomeSection.CONTINUE, HomeSection.of("continue"))
        assertEquals(null, HomeSection.of("something-new"))
    }
}
