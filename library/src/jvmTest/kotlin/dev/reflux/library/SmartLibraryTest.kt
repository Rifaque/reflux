package dev.reflux.library

import dev.reflux.core.metadata.ProviderCollection
import dev.reflux.core.metadata.RemoteArtwork
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.CalendarDate
import dev.reflux.sources.local.LocalFolderSource
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SmartLibraryTest {
    private val root: Path = Files.createTempDirectory("reflux-smartlib")
    private var clock = 1_790_000_000_000L // 2026-09-21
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

    private fun file(relative: String) = root.resolve(relative).also { it.parent.createDirectories(); it.writeBytes(ByteArray(8)) }

    private fun franchiseMovie(id: String, title: String, year: Int) {
        val ref = provider.movie(id, title, year)
        provider.works[ref] = provider.works.getValue(ref).copy(
            collection = ProviderCollection("tmdb:collection:263", "The Dark Knight Collection", "https://img/c.jpg"),
            artwork = listOf(RemoteArtwork(ArtworkKind.BACKDROP, "https://img/$id-backdrop.jpg")),
            genres = listOf("Action", "Crime"),
        )
    }

    @Test
    fun franchisesAppearWithTwoPresentMovies() = runTest {
        franchiseMovie("272", "Batman Begins", 2005)
        franchiseMovie("155", "The Dark Knight", 2008)
        franchiseMovie("49026", "The Dark Knight Rises", 2012)
        file("The Dark Knight (2008).mkv")
        library.scan(source)
        library.refreshMetadata(provider, "en-US")
        assertTrue(library.franchises().isEmpty(), "a single movie is not a collection")

        file("Batman Begins (2005).mkv")
        library.scan(source)
        library.refreshMetadata(provider, "en-US")
        val franchise = library.franchises().single()
        assertEquals("The Dark Knight Collection", franchise.name)
        assertEquals(2, franchise.presentCount)
        assertEquals(listOf("Batman Begins", "The Dark Knight"), library.collectionEntries(franchise).map { it.item.title })
        val darkKnight = library.movies().single { it.item.title == "The Dark Knight" }
        assertEquals(franchise.id, library.franchiseOf(darkKnight.item.id)?.id)
    }

    @Test
    fun manualAndSmartCollections() = runTest {
        file("Heat (1995).mkv")
        file("Alien (1979).mkv")
        library.scan(source)
        val heat = library.movies().single { it.item.title == "Heat" }

        val picks = library.createCollection("Friday picks")
        library.addToCollection(picks.id, heat.item.id)
        library.addToCollection(picks.id, heat.item.id)
        assertEquals(listOf("Heat"), library.collectionEntries(picks).map { it.item.title })

        val unwatched = library.createCollection("Unwatched", smartQuery = "movies I haven't watched")
        assertEquals(2, library.collectionEntries(unwatched).size)
        library.setWatched(heat.item.id, true)
        assertEquals(listOf("Alien"), library.collectionEntries(unwatched).map { it.item.title })

        assertEquals(listOf("Friday picks", "Unwatched"), library.userCollections().map { it.name })
        library.deleteCollection(picks.id)
        assertEquals(listOf("Unwatched"), library.userCollections().map { it.name })
    }

    @Test
    fun homeFeedForAFreshLibrary() = runTest {
        franchiseMovie("272", "Batman Begins", 2005)
        franchiseMovie("155", "The Dark Knight", 2008)
        file("Batman Begins (2005).mkv")
        file("The Dark Knight (2008).mkv")
        file("TV/Lost/Season 1/Lost.S01E01.mkv")
        library.scan(source)
        library.refreshMetadata(provider, "en-US")

        val home = library.home()
        // A fresh library has no Recently Added: everything in it arrived together (HOME-02). Three dated works are too few for
        // Latest (HOME-09), which waits for as many as the library's other rows.
        assertEquals(listOf("franchise:tmdb:collection:263", "shows", "movies"), home.rows.map { it.id })
        assertTrue(home.rows.all { it.reason.isNotBlank() }, "every row says why it is there")
        assertNotNull(home.featured?.artwork?.get(ArtworkKind.BACKDROP))

        val batman = library.movies().first()
        library.stopped(batman.item.id, 20 * 60_000L, 120 * 60_000L)
        assertEquals("continue", library.home().rows.first().id)

        // A profile's Home layout (RC 1 Part 2, L): its order, without what it hid; the hero stays; another profile's is its own.
        library.setProfileSetting(HomeLayout.KEY, HomeLayout.DEFAULT.moved(HomeSection.MOVIES, -HomeSection.entries.size).toggled(HomeSection.COLLECTIONS).encode())
        val arranged = library.home()
        assertEquals(listOf("movies", "continue", "shows"), arranged.rows.map { it.id })
        assertNotNull(arranged.featured)
        library.switchProfile(library.createProfile("Sam"))
        assertEquals("franchise:tmdb:collection:263", library.home().rows.first().id, "Sam has the default (and nothing to continue)")
    }

    /** HOME-02, AC-HOME-02-1 and -4: a fresh library has no Recently Added; a file added the next day brings it back with that file first. */
    @Test
    fun recentlyAddedWaitsForAdditionsToBeSpreadOverTime() = runTest {
        val day = 86_400_000L
        fun dated(relative: String, at: Long) = file(relative).also { it.toFile().setLastModified(at) }
        dated("Alien (1979).mkv", clock)
        dated("Heat (1995).mkv", clock)
        dated("Solaris (1972).mkv", clock)
        library.scan(source)
        assertTrue(library.home().rows.none { it.id == "recent" }, "all three arrived together")
        assertNull(library.home().hero.picks.firstOrNull { it.reason == HeroReason.ADDED }, "and none was added this week in any meaningful sense")

        clock += day
        dated("Brazil (1985).mkv", clock)
        library.scan(source)
        val recent = library.home().rows.single { it.id == "recent" }
        assertEquals("Brazil", recent.entries.first().item.title)
        assertEquals(4, recent.entries.size, "works without artwork or a year keep their place")
        assertEquals(recent.entries.map { it.item.id }, library.home().rows.single { it.id == "recent" }.entries.map { it.item.id }, "returning to Home reorders nothing")
    }

    /** AC-HOME-01-1 and -4: the same library, viewer and day give the same Home; the next day's rows may differ in order, not in what they hold. */
    @Test
    fun theSameDayGivesTheSameHomeAndTheNextDayMayOrderItAnew() = runTest {
        repeat(24) { index ->
            val ref = provider.movie("g$index", "Gem $index", 1990 + index % 20)
            provider.works[ref] = provider.works.getValue(ref).copy(
                artwork = listOf(RemoteArtwork(ArtworkKind.BACKDROP, "https://img/g$index.jpg")),
                genres = listOf("Drama", "Mystery"), rating = 8.0,
            )
            file("Gem $index (${1990 + index % 20}).mkv").toFile().setLastModified(clock - (60 + index) * 86_400_000L)
        }
        library.scan(source)
        library.refreshMetadata(provider, "en-US")
        // Twenty-four films of one kind, all dated: Latest would hold most of them, and this is about the order of the day.
        library.setProfileSetting(HomeLayout.KEY, HomeLayout.DEFAULT.toggled(HomeSection.LATEST).encode())
        val one = library.home()
        assertEquals(one.rows.map { it.id to it.entries.map { e -> e.item.id } }, library.home().rows.map { it.id to it.entries.map { e -> e.item.id } })
        assertEquals(one.hero.entries, library.home().hero.entries)
        val gems = one.rows.single { it.id == "gems" }
        assertTrue(gems.entries.size >= 4 && gems.reason.contains("never played"))
        val sets = (1..6).map { clock += 86_400_000L; library.home().rows.single { it.id == "gems" }.entries.map { it.item.id } }
        assertTrue(sets.toSet().size > 1, "another day, another order")
        assertTrue(one.rows.map { it.entries.take(HomeRules.FIRST).map { e -> e.item.id }.toSet() }.filter { it.size == HomeRules.FIRST }.let { it.size == it.toSet().size }, "no two rows begin with the same four")
        // A show in Latest stands for its new episodes, which were cards of their own before they were gathered (B-210): not the show's place.
        assertTrue(one.rows.flatMap { it.entries }.filter { it.newEpisodes == null }.groupingBy { it.item.id }.eachCount().values.all { it <= 2 }, "no work in more than two rows")
    }

    @Test
    fun emptyLibraryHasAnEmptyHome() {
        val home = library.home()
        assertTrue(home.rows.isEmpty())
        assertNull(home.featured)
    }

    @Test
    fun diagnostics() = runTest {
        provider.show("1396", "Breaking Bad", 2008, mapOf(1 to 7))
        provider.movie("a", "Solaris", 1972, popularity = 40.0)
        provider.movie("b", "Solaris", 2002, popularity = 50.0)
        file("TV/Breaking Bad/Season 1/Breaking.Bad.S01E01.mkv")
        file("TV/Breaking Bad/Season 1/Breaking.Bad.S01E02-E03.mkv")
        file("TV/Breaking Bad/Season 1/Breaking.Bad.S01E06.mkv")
        file("Solaris.mkv")
        file("Heat (1995)/Heat.1995.1080p.mkv")
        file("Heat (1995)/Heat.1995.2160p.mkv")
        file("movie.mkv")
        library.scan(source)
        library.refreshMetadata(provider, "en-US")

        val report = library.diagnostics()
        val missing = report.missingEpisodes.single()
        assertEquals("Breaking Bad", missing.showTitle)
        assertEquals(listOf(4, 5, 7), missing.missing)
        assertTrue(report.unmatched.any { it.item.title == "Solaris" })
        assertEquals(listOf("Heat"), report.multipleVersions.map { it.item.title })
        assertEquals("movie.mkv", report.lowConfidence.single().version.location.fileName)
        assertTrue(report.missingArtwork.any { it.item.title == "Heat" })
        assertTrue(report.unavailableSources.isEmpty())
    }

    @Test
    fun calendarConversion() {
        assertEquals(CalendarDate(1970, 1, 1), Library.dateOf(0))
        assertEquals(CalendarDate(2000, 2, 29), Library.dateOf(951_782_400_000L))
        assertEquals(CalendarDate(2026, 9, 21), Library.dateOf(1_790_000_000_000L))
        assertEquals(CalendarDate(1969, 12, 31), Library.dateOf(-1))
    }

}
