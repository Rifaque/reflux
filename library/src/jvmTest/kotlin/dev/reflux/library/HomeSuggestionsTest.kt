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

    @Test
    fun theFeaturedWorkComesFirstThenOthersEachOnce() {
        val featured = Featured.choose(emptyList(), library, day = 3, viewer = "main")!!
        val suggestions = Featured.suggestions(featured, library, session = 42, viewer = "main")
        assertEquals(featured, suggestions.first(), "Home opens where the featured rule says")
        assertEquals(Featured.SUGGESTIONS, suggestions.size)
        assertEquals(suggestions.size, suggestions.map { it.item.id }.toSet().size, "no work twice, so none follows itself, round the end too")
    }

    @Test
    fun theOrderHoldsForASessionAndChangesWithTheNext() {
        val featured = library.first()
        val one = Featured.suggestions(featured, library, session = 1, viewer = "main")
        assertEquals(one, Featured.suggestions(featured, library.shuffled(), session = 1, viewer = "main"), "the library's own order decides nothing")
        val others = (2L..6L).map { Featured.suggestions(featured, library, session = it, viewer = "main") }
        assertTrue(others.any { it != one }, "another session, another order")
        assertNotEquals(one, Featured.suggestions(featured, library, session = 1, viewer = "sam"), "and another profile's")
    }

    @Test
    fun onlyWorksWithArtworkAndPlayableAndUnwatchedFirst() {
        val few = listOf(movie("Lead"), movie("Bare", backdrop = false), movie("Seen", watched = true), movie("Away", away = true), movie("Fresh"))
        val suggestions = Featured.suggestions(few.first(), few, session = 9, viewer = "main").map { it.item.title }
        assertEquals("Lead", suggestions.first())
        assertTrue("Bare" !in suggestions, "no backdrop, no hero")
        assertEquals(setOf("Lead", "Seen", "Away", "Fresh"), suggestions.toSet(), "a small library shows what it has")
        assertTrue(Featured.suggestions(null, few, 1, "main").isEmpty(), "nothing featured, nothing to turn through")
    }

    @Test
    fun aLayoutKeepsEverySectionOnceAndReadsBackAsItWas() {
        val layout = HomeLayout.DEFAULT.moved(HomeSection.MOVIES, -8).toggled(HomeSection.QUALITY)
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
        assertEquals(listOf(HomeSection.MOVIES, HomeSection.CONTINUE, HomeSection.RECENT, HomeSection.FAVORITES), older.order.take(4))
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
