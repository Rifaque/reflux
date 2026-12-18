package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.library.LibraryEntry
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * AC-HOME-10-1, the interface's half: nothing of a profile's viewing leaves the device while Home and its ranking are made.
 * The library's half (no provider called while Home is made) is `HomeTasteTest`. What the interface sends while Home is on
 * screen is its artwork; each request must be an address the library already held for a work, unchanged: nothing of what
 * was watched added to it, and nothing asked for that the library did not already have.
 */
@OptIn(ExperimentalTestApi::class)
class HomeViewingStaysTest {
    /** Every address of artwork the library holds: films, shows, and each show's seasons and episodes. */
    private fun stored(world: TestWorld): Set<String> {
        val entries: List<LibraryEntry> = world.library.movies() + world.library.shows().flatMap { show ->
            val detail = world.library.showDetail(show.item.id)
            listOf(show) + detail?.seasons.orEmpty().flatMap { listOf(it.entry) + it.episodes }
        }
        return entries.flatMap { it.artwork.values }.mapTo(HashSet()) {
            when (it) {
                is ArtworkLocator.Remote -> it.url
                is ArtworkLocator.SourceFile -> "file:${it.location.path}"
            }
        }
    }

    @Test
    fun homeAsksOnlyForArtworkTheLibraryHeldWhateverWasWatched() {
        val world = populated()
        // A profile with a history: two films finished, one begun, and an episode of a show finished, so the ranking has
        // genres, a series and a kind to go on, and Home's personal rows and hero use them.
        val films = world.library.movies()
        films.take(2).forEach { world.library.setWatched(it.item.id, true) }
        films.getOrNull(2)?.let { world.library.stopped(it.item.id, 600_000, 6_000_000) }
        world.library.shows().firstOrNull()?.let { show ->
            world.library.showDetail(show.item.id)?.seasons?.firstOrNull()?.episodes?.firstOrNull()?.let { world.library.setWatched(it.item.id, true) }
        }
        val known = stored(world)
        assertTrue(known.isNotEmpty(), "the library holds artwork to ask for")
        val platform = FakePlatform()
        screen(world, platform) { _ ->
            // The begun film puts Continue Watching on Home: the personal rows, and their artwork, are on screen.
            awaitText("Continue Watching")
            waitForIdle()
            val asked = platform.artwork.served.map { it.first }.toSet()
            assertTrue(asked.isNotEmpty(), "Home asked for its artwork")
            val unknown = asked - known
            assertTrue(unknown.isEmpty(), "every request is an address the library held, unchanged; not so: $unknown")
            val titles = (world.library.movies() + world.library.shows()).filter { it.watched || it.started }.map { it.item.title }
            assertTrue(titles.isNotEmpty(), "the profile has a history")
        }
    }
}
