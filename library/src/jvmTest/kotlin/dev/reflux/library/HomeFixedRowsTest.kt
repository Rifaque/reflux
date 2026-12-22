package dev.reflux.library

import dev.reflux.core.metadata.RemoteArtwork
import dev.reflux.core.model.ArtworkKind
import dev.reflux.sources.local.LocalFolderSource
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * HOME-10's limits on the ranking: the viewer's own rows and the library's fixed rows are there whatever the taste says
 * (AC-HOME-10-6), and Highly Rated Unwatched makes its stated reason true (AC-HOME-10-7).
 */
class HomeFixedRowsTest {
    private val day = 86_400_000L
    private val root: Path = Files.createTempDirectory("reflux-homefixed")
    private var clock = 1_790_000_000_000L
    private val library = Library(testDatabase()) { clock }
    private val source = LocalFolderSource(root)
    private val provider = FakeMetadataProvider()

    init {
        library.addSource(source, root.toString())
    }

    @AfterTest
    fun cleanUp() {
        root.toFile().deleteRecursively()
    }

    /**
     * Twenty-four Dramas (also Thrillers, so Because You Watched has two genres to match) and six Comedies, each with a rating and a backdrop. The Comedies were added two days ago, so they are
     * Recently Added; the Dramas months ago. Released over the years, so Latest has an order.
     */
    private suspend fun shelves() {
        listOf("Drama" to 24, "Comedy" to 6).forEach { (genre, count) ->
            repeat(count) { index ->
                val title = "$genre $index"
                val year = (if (genre == "Comedy") 2010 else 1990) + index
                val ref = provider.movie("$genre$index", title, year)
                provider.works[ref] = provider.works.getValue(ref).copy(
                    artwork = listOf(RemoteArtwork(ArtworkKind.BACKDROP, "https://img/$genre$index.jpg")),
                    genres = if (genre == "Drama") listOf("Drama", "Thriller") else listOf(genre),
                    rating = 5.0 + (index * 37 % 40) / 10.0,
                )
                root.resolve("$title ($year).mkv").also { it.parent.createDirectories(); it.writeBytes(ByteArray(8)) }
                    .toFile().setLastModified(clock - (if (genre == "Comedy") 2 else 90) * day)
            }
        }
        library.scan(source)
        library.refreshMetadata(provider, "en-US")
    }

    private fun film(title: String) = library.movies().single { it.item.title == title }.item.id

    private fun row(id: String) = library.home().rows.firstOrNull { it.id == id }

    @Test
    fun continueRecentlyAddedAndLatestAreThereWhateverTheTasteSays() = runTest {
        shelves()
        // A profile with no viewing sees the library's fixed rows.
        val first = library.activeProfile()
        val recentBefore = assertNotNullRow("recent").entries.map { it.item.id }
        val latestBefore = assertNotNullRow("latest").entries.map { it.item.id }
        // Another profile whose viewing is all Drama, one more of them begun: its taste says Drama, and nothing of that moves
        // the rows that are not suggestions. (The begun film is an old one: a work stands in two rows at most, AC-HOME-01-5, and
        // a film begun and just added would take its two in Continue Watching and Recently Added, leaving Latest for that reason.)
        val second = library.createProfile("Sam")
        library.switchProfile(second)
        (0 until 8).forEach { library.setWatched(film("Drama $it"), true) }
        library.stopped(film("Drama 8"), 600_000, 6_000_000)
        val home = library.home()
        assertTrue(home.rows.any { it.id.startsWith("genre:Drama") } || home.rows.any { it.id == "because" }, "the taste has something to say: ${home.rows.map { it.id }}")
        assertEquals(listOf(film("Drama 8")), assertNotNullRow("continue").entries.map { it.item.id }, "Continue Watching holds what was begun")
        assertEquals(recentBefore, assertNotNullRow("recent").entries.map { it.item.id }, "Recently Added is the same for both profiles")
        assertEquals(latestBefore, assertNotNullRow("latest").entries.map { it.item.id }, "Latest is the same for both profiles")
        // And in the recommended order, at the head of Home (HOME-12): a ranking never moves them down.
        assertEquals(listOf("continue", "recent", "latest"), home.rows.take(3).map { it.id })
        library.switchProfile(first)
        assertEquals(recentBefore, assertNotNullRow("recent").entries.map { it.item.id })
    }

    @Test
    fun highlyRatedUnwatchedHoldsOnlyUnwatchedFilmsTheBetterRatedFirst() = runTest {
        shelves()
        (0 until 4).forEach { library.setWatched(film("Drama $it"), true) }
        val row = assertNotNullRow("unwatched")
        // Its reason, as Home states it: "Films you have not watched, the better rated tending to come first".
        assertTrue(row.reason.contains("not watched") && row.reason.contains("better rated"), row.reason)
        assertTrue(row.entries.none { it.watched }, "no film in it is watched: ${row.entries.filter { it.watched }.map { it.item.title }}")
        assertTrue(row.entries.all { it.item is dev.reflux.core.model.Movie }, "films only")
        // "Tending": the row-start and overlap rules may pass a film over, so the order is not strictly by rating; but the
        // better rated half of the row is, on average, rated above the other half.
        val ratings = row.entries.map { it.metadata?.rating ?: 0.0 }
        val half = ratings.size / 2
        assertTrue(half > 0 && ratings.take(half).average() >= ratings.drop(half).average(), "the better rated first: $ratings")
    }

    private fun assertNotNullRow(id: String): HomeRow = kotlin.test.assertNotNull(row(id), "the row $id is on Home: ${library.home().rows.map { it.id }}")

    /** AC-HOME-10-7 where no rating is known: the row is there, and neither its name nor its reason speaks of ratings. */
    @Test
    fun withoutAnyRatingTheRowDoesNotCallItsFilmsHighlyRated() = runTest {
        repeat(6) { index -> root.resolve("Film $index (${2000 + index}).mkv").writeBytes(ByteArray(8)) }
        library.scan(source)
        val row = assertNotNullRow("unwatched")
        assertEquals("Unwatched Movies", row.title)
        assertEquals("Films you have not watched", row.reason)
    }
}
