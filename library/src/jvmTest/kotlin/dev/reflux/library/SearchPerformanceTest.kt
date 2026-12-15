package dev.reflux.library

import dev.reflux.core.metadata.Credit
import dev.reflux.core.metadata.CreditRole
import dev.reflux.sources.local.LocalFolderSource
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * B-006's repeatable fixture (docs/verification/VERIFICATION.md, "Phase 1"): a real library scanned from a folder of ordinary names,
 * 1,000 films and 200 shows of 50 episodes (11,000 files), and how long local search takes on it. Only with
 * `-Preflux.perf=true`; numbers go to the console and to `build/perf/search.txt`. No network, no metadata provider:
 * this is local search alone, the part Reflux controls end to end.
 */
class SearchPerformanceTest {
    @Test
    fun localSearchOnALargeLibrary() {
        assumeTrue("-Preflux.perf=true runs it", System.getProperty("reflux.perf") == "true")
        val root = Files.createTempDirectory("reflux-perf")
        val words = listOf("Night", "River", "Glass", "Silent", "Echo", "Winter", "Paper", "Iron", "Golden", "Hollow", "Crimson", "Northern", "Last", "Hidden", "Broken", "Velvet")
        fun name(i: Int) = "${words[i % words.size]} ${words[(i / words.size) % words.size]} ${i / (words.size * words.size) + 1}"
        repeat(1_000) { i ->
            val title = name(i)
            val year = 1960 + i % 60
            stub(root.resolve("Movies/$title ($year)/${title.replace(' ', '.')}.$year.1080p.BluRay.x264.mkv"))
        }
        repeat(200) { s ->
            val show = "Show ${name(s + 3_000)}"
            repeat(50) { e ->
                val season = e / 10 + 1
                val episode = e % 10 + 1
                stub(root.resolve("Shows/$show/Season %02d/${show.replace(' ', '.')}.S%02dE%02d.1080p.WEB-DL.mkv".format(season, season, episode)))
            }
        }
        val library = Library(LibraryDatabase.open(root.resolve("library.db"))) { System.currentTimeMillis() }
        val source = LocalFolderSource(root.resolve("Movies").parent)
        library.addSource(source, root.toString())
        val scanMs = timed { runBlocking { library.scan(source) } }
        val movies = library.movies().size
        val shows = library.shows().size
        assertTrue(movies >= 990 && shows >= 195, "the library is what was made: $movies films, $shows shows")

        val report = StringBuilder()
        fun line(text: String) { println(text); report.append(text).append('\n') }
        line("library: $movies films, $shows shows, ${library.queries.presentPlayables(null, null, null).executeAsList().size} playables; scan ${scanMs} ms (cold, no probe, no metadata)")
        // Where a title search's time goes: reading every row it searches, then everything else (documents, matching, entries).
        for ((label, read) in listOf(
            "  rows: films" to { library.queries.presentMovies(null, null, null).executeAsList() },
            "  rows: shows" to { library.queries.presentShows(null, null, null).executeAsList() },
            "  rows: every playable (for episodes)" to { library.queries.presentPlayables(null, null, null).executeAsList() },
            "  rows: resolved metadata of all" to { library.resolvedMetadata(library.queries.presentPlayables(null, null, null).executeAsList().map { it.id }, 500) },
        )) {
            repeat(3) { read() }
            val samples = (1..15).map { timed { read() } }.sorted()
            line("$label: median ${samples[samples.size / 2]} ms")
        }
        val works = library.libraryWorks()
        val cases = listOf(
            "title, a prefix" to { library.search("silent") },
            "title, two words" to { library.search("night river") },
            "title, a miss" to { library.search("zzzz") },
            "title, an episode's show" to { library.search("show echo") },
            "smart, structured" to { library.smartSearch("movies from the 90s").results },
            "smart, falls back to title" to { library.smartSearch("glass").results },
            "page, Movies" to { library.movies() },
            "page, Shows" to { library.shows() },
            "page, a source's films" to { library.movies(LibraryScope.OfSource(source.descriptor.id)) },
            "row, Recently Added" to { library.recentlyAdded() },
            // The reads Home made before it composed its rows by rule (HOME-01), for what the rules add to compare with.
            "Home, the reads of before the rules" to {
                library.continueWatching(20); library.recentlyAdded(20); library.favorites()
                val reading = library.smartReading()
                reading.movies; reading.shows
                reading.search("4k hdr"); library.franchises().forEach { library.collectionEntries(it) }
                listOf("Drama", "Comedy", "Action", "Thriller").forEach { reading.search("$it movies") }
            },
            "Home, every row and the hero" to { library.home() },
            "page, Movies with what it is sorted and filtered by" to { library.libraryWorks(kind = dev.reflux.core.model.MediaKind.MOVIE).map { it.entry } },
            "page, a source" to { library.libraryWorks(LibraryScope.OfSource(source.descriptor.id)) },
            "page, a folder of 1,000 films" to { library.libraryWorks(LibraryScope.OfSource(source.descriptor.id, folder = "Movies")) },
            "page, a folder of 10,000 episodes" to { library.libraryWorks(LibraryScope.OfSource(source.descriptor.id, folder = "Shows")) },
            "page, a folder of one show" to { library.libraryWorks(LibraryScope.OfSource(source.descriptor.id, folder = "Shows/Show ${name(3_000)}")) },
            "a source's folders with their counts" to { library.sourceFolders(source.descriptor.id) },
            "page, a change of order alone" to { LibraryView(LibrarySort.ADDED).of(works).works },
            "page, a change of filter alone" to { LibraryView(decades = setOf(1990), resolutions = setOf(Resolution.HD1080)).of(works).works },
        )
        for ((label, query) in cases) {
            repeat(3) { query() } // warm
            val samples = (1..25).map { timed { query() } }.sorted()
            line("$label: median ${samples[samples.size / 2]} ms, p95 ${samples[(samples.size * 95 / 100).coerceAtMost(samples.size - 1)]} ms, max ${samples.last()} ms (25 runs)")
        }
        // With what a real library has (SEARCH-02, SEARCH-04): genres, about fifteen credits a film, and some of it watched. Typo
        // tolerance and the idle page are measured here, the idle page against what it was made of before it was made of one reading.
        val provider = FakeMetadataProvider()
        val genres = listOf("Drama", "Comedy", "Action", "Thriller", "Crime", "Science Fiction", "Horror", "Romance", "Animation", "Adventure", "War", "Music")
        repeat(1_000) { i ->
            val title = name(i)
            val year = 1960 + i % 60
            val ref = provider.movie("m$i", title, year, original = "Original ${name(i)}")
            provider.works[ref] = provider.works.getValue(ref).copy(
                genres = listOf(genres[i % genres.size], genres[(i / 7) % genres.size]).distinct(), runtimeMinutes = 90 + i % 60, rating = 5.0 + (i % 50) / 10.0,
                credits = (0 until 15).map { c -> Credit("Given${(i * 7 + c) % 60} Family${(i * 13 + c * 5) % 90}", if (c == 0) CreditRole.DIRECTOR else CreditRole.ACTOR) } +
                    Credit("Solo$i Unique${i % 400}", CreditRole.ACTOR),
            )
        }
        val metaMs = timed { runBlocking { library.refreshMetadata(provider, "en-US") } }
        library.movies().take(400).forEach { library.setWatched(it.item.id, true) }
        line("metadata: ${library.movies().count { it.metadata != null }} films described, 400 watched; refresh ${metaMs} ms")
        val first = timed { library.smartReading().searchOffer() }
        line("idle page, the offer, first run after the metadata: $first ms")
        val after = listOf(
            "title, one mistake in a long word" to { library.search("silnet") },
            "title, four letters (no mistake allowed)" to { library.search("iron") },
            "title, a long miss (every word tried for a mistake)" to { library.search("zzzzzzz") },
            "title, two long words, one wrong" to { library.search("northrn goldn") },
            "smart, a surname that is one person's" to { library.smartSearch("unique37").results },
            "smart, a person and a kind" to { library.smartSearch("family4 movies").results },
            "idle page, Run 1's way: eight searches of one reading" to {
                val reading = library.smartReading()
                for (query in listOf("unfinished", "unwatched", "favorites", "4k", "hdr", "under 2 hours", "1990s", "2000s")) reading.search(query, 10_000)
                reading.movies; reading.shows
            },
            "idle page, the offer (suggestions and genres of one reading)" to { library.smartReading().searchOffer() },
        )
        for ((label, query) in after) {
            repeat(3) { query() }
            val samples = (1..25).map { timed { query() } }.sorted()
            line("$label: median ${samples[samples.size / 2]} ms, p95 ${samples[(samples.size * 95 / 100).coerceAtMost(samples.size - 1)]} ms, max ${samples.last()} ms (25 runs)")
        }
        line("offer: ${library.smartReading().searchOffer().let { "${it.suggestions.size} suggestions ${it.suggestions.map { s -> s.title }}, ${it.genres.size} genres" }}")
        val out = Path.of("build/perf").also { Files.createDirectories(it) }.resolve("search.txt")
        Files.writeString(out, report.toString())
        root.toFile().deleteRecursively()
    }

    private fun stub(path: Path) {
        Files.createDirectories(path.parent)
        Files.write(path, ByteArray(16))
    }

    private fun timed(block: () -> Unit): Long {
        val start = System.nanoTime()
        block()
        return (System.nanoTime() - start) / 1_000_000
    }
}
