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

/** HOME-10 on a real library: Home's genre rows follow the profile's taste and offer nothing it finished. */
class HomeTasteTest {
    private val day = 86_400_000L
    private val root: Path = Files.createTempDirectory("reflux-hometaste")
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

    /** Eight Dramas, seven Horrors and six Comedies, one genre each, all with a backdrop. */
    private suspend fun shelves() {
        listOf("Drama" to 8, "Horror" to 7, "Comedy" to 6).forEach { (genre, count) ->
            repeat(count) { index ->
                val title = "$genre $index"
                val ref = provider.movie("$genre$index", title, 1990 + index)
                provider.works[ref] = provider.works.getValue(ref).copy(
                    artwork = listOf(RemoteArtwork(ArtworkKind.BACKDROP, "https://img/$genre$index.jpg")),
                    genres = listOf(genre),
                )
                root.resolve("$title (${1990 + index}).mkv").also { it.parent.createDirectories(); it.writeBytes(ByteArray(8)) }
                    .toFile().setLastModified(clock - 90 * day)
            }
        }
        library.scan(source)
        library.refreshMetadata(provider, "en-US")
        // Twenty-one films: Latest and Highly Rated Unwatched would each hold nearly all of them, and a work is in two rows at
        // most (AC-HOME-01-5), so nothing would be left for the genre rows this is about. Both are hidden, as a profile may.
        library.setProfileSetting(HomeLayout.KEY, HomeLayout.DEFAULT.toggled(HomeSection.LATEST).toggled(HomeSection.READY).encode())
    }

    private fun film(title: String) = library.movies().single { it.item.title == title }.item.id

    private fun genreRows() = library.home().rows.filter { it.id.startsWith("genre:") }

    @Test
    fun aProfileWithNoViewingGetsTheLibrarysGenresWithNoPersonalReason() = runTest {
        shelves()
        val rows = genreRows()
        assertEquals(listOf("genre:Drama", "genre:Horror", "genre:Comedy"), rows.map { it.id }, "the library's most common first")
        assertTrue(rows.none { it.reason.contains("you have finished") || it.reason.contains("you have started") }, "AC-HOME-10-3: ${rows.map { it.reason }}")
    }

    @Test
    fun oneRecentViewingDoesNotPutItsGenreAboveOneWithMoreAndFinishedWorksAreNotOffered() = runTest {
        shelves()
        // Three Dramas finished weeks ago; one Horror finished today.
        listOf("Drama 0", "Drama 1", "Drama 2").forEach { library.setWatched(film(it), true) }
        clock += 30 * day
        library.setWatched(film("Horror 0"), true)
        val rows = genreRows()
        val ids = rows.map { it.id }
        assertTrue(ids.indexOf("genre:Drama") < ids.indexOf("genre:Horror"), "AC-HOME-10-4: $ids")
        assertTrue(rows.first { it.id == "genre:Drama" }.reason.contains("you have finished"), rows.first().reason)
        val finished = setOf("Drama 0", "Drama 1", "Drama 2", "Horror 0")
        assertTrue(rows.flatMap { it.entries }.none { it.item.title in finished }, "AC-HOME-10-2: ${rows.map { r -> r.id to r.entries.map { it.item.title } }}")
    }

    /** B-229: what Search takes for Home's genres before Home was read is what Home then shows, for a viewer who only started something. */
    @Test
    fun searchKnowsHomesGenresBeforeHomeIsMade() = runTest {
        shelves()
        listOf("Comedy 0", "Comedy 1", "Comedy 2").forEach { library.stopped(film(it), 600_000, 6_000_000) }
        val guessed = library.smartReading().homeGenreRows()
        assertEquals(guessed, library.genresOnHome(library.smartReading()))
        assertEquals(genreRows().map { it.title }.toSet(), guessed)
    }

    @Test
    fun aGenreOnlyStartedSaysSo() = runTest {
        shelves()
        // R2: two Horrors started, nothing of it finished.
        listOf("Horror 0", "Horror 1").forEach { title ->
            val id = film(title)
            library.stopped(id, 600_000, 6_000_000)
        }
        val horror = genreRows().first { it.id == "genre:Horror" }
        assertTrue(horror.reason.contains("you have started"), horror.reason)
    }

    @Test
    fun eachProfileHasItsOwnTaste() = runTest {
        shelves()
        // The first profile started two Comedies; a second, two Horrors. Neither sees the other's.
        listOf("Comedy 0", "Comedy 1").forEach { library.stopped(film(it), 600_000, 6_000_000) }
        val first = library.activeProfile()
        val second = library.createProfile("Sam")
        library.switchProfile(second)
        library.setProfileSetting(HomeLayout.KEY, HomeLayout.DEFAULT.toggled(HomeSection.LATEST).toggled(HomeSection.READY).encode())
        listOf("Horror 0", "Horror 1").forEach { library.stopped(film(it), 600_000, 6_000_000) }
        assertEquals(listOf("genre:Horror", "genre:Drama", "genre:Comedy"), genreRows().map { it.id })
        assertTrue(genreRows().first().reason.contains("you have started"))
        assertTrue(genreRows().drop(1).none { it.reason.contains("you have started") || it.reason.contains("you have finished") }, "Comedy was the other profile's")
        library.switchProfile(first)
        assertEquals(listOf("genre:Comedy", "genre:Drama", "genre:Horror"), genreRows().map { it.id })
    }

    @Test
    fun theTasteAndHomeAreMadeWithoutAskingAnythingOfAProvider() = runTest {
        shelves()
        listOf("Drama 0", "Horror 0").forEach { library.setWatched(film(it), true) }
        val before = provider.calls.toList()
        library.home()
        library.home()
        // AC-HOME-10-1, in part: Home and its ranking read only the library. Library.home has no client of any kind to send with;
        // what the profile watched goes nowhere. The interface's own requests (artwork) carry no viewing and are not tested here.
        assertEquals(before, provider.calls, "no call to the metadata provider while Home was made")
    }
}
