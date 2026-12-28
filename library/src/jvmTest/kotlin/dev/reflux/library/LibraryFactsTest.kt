package dev.reflux.library

import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.metadata.Description
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaKind
import dev.reflux.core.model.MediaLocation
import dev.reflux.core.model.ProfileId
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.DynamicRange
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.FileEnumeratingSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SectionKind
import dev.reflux.core.source.SectionedSource
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceFile
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.SourceSection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val DAY = 86_400_000L
private const val NOW = 1_790_000_000_000L // 2026-09

/** A server that lists [shelves] one library after the other, so a film in two of them twice, as Jellyfin does. */
private class ShelfServer(val name: String = "server", var shelves: Map<String, List<CatalogEntry>>) : CatalogSource, SectionedSource {
    override val descriptor = SourceDescriptor(StableIds.sourceId("test", name), "test", name, SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG))
    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("test://$path")
    override suspend fun sections() = shelves.keys.map { SourceSection(it, it, SectionKind.MIXED) }
    override fun catalog(): Flow<CatalogEntry> = shelves.flatMap { (shelf, entries) -> entries.map { it.copy(sections = listOf(shelf)) } }.asFlow()
}

private class FileFolder(var files: List<SourceFile>) : FileEnumeratingSource {
    override val descriptor = SourceDescriptor(StableIds.sourceId("folder", "f"), "folder", "Folder", SourceLocality.DEVICE, setOf(SourceCapability.ENUMERATE_FILES))
    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("test://$path")
    override fun files() = files.asFlow()
}

private fun film(title: String, year: Int? = 2000, added: Long? = null, genres: List<String> = emptyList(), rating: Double? = null, runtime: Int? = null, height: Int? = 1080, range: DynamicRange = DynamicRange.SDR) = CatalogEntry(
    ParsedMedia(ParsedKind.MOVIE, title, year),
    listOf(CatalogVersion("films/$title", 1, 1, StreamInfo(Container.MATROSKA, VideoStream(VideoCodec.H264, height = height, dynamicRange = range)))),
    description = Description(genres = genres, rating = rating, runtimeMinutes = runtime).takeUnless { it.empty },
    addedAtEpochMs = added,
)

private fun episode(show: String, number: Int, added: Long? = null, height: Int = 1080, genres: List<String> = emptyList()) = CatalogEntry(
    ParsedMedia(ParsedKind.EPISODE, show, 2008, season = 1, episode = number),
    listOf(CatalogVersion("tv/$show/$number", 1, 1, StreamInfo(Container.MATROSKA, VideoStream(VideoCodec.H264, height = height)))),
    showDescription = Description(genres = genres).takeUnless { it.empty },
    addedAtEpochMs = added,
)

/** LIB-01, LIB-11, LIB-03 to LIB-07: which libraries a work is in, the facts pages read, and the one model they are read through. */
class LibraryFactsTest {
    private var clock = NOW
    private val library = Library(testDatabase()) { clock }

    private suspend fun read(server: ShelfServer) {
        if (library.source(server.descriptor.id) == null) library.addSource(server, "test")
        assertEquals(ScanReport.Status.COMPLETED, library.scan(server).status)
    }

    private fun films(scope: LibraryScope = LibraryScope.Unified) = library.movies(scope).map { it.item.title }

    // LIB-01 -------------------------------------------------------------------------------------

    private val family = film("Little Lighthouse")
    private val server = ShelfServer(shelves = mapOf("Films" to listOf(film("Heat"), family), "Family" to listOf(family)))

    @Test
    fun aFilmInTwoLibrariesIsOnBothPagesAndOnceInMovies() = runTest {
        read(server)
        val id = server.descriptor.id
        assertEquals(listOf("Heat", "Little Lighthouse"), films())
        assertEquals(listOf("Heat", "Little Lighthouse"), films(LibraryScope.OfSource(id, "Films")))
        assertEquals(listOf("Little Lighthouse"), films(LibraryScope.OfSource(id, "Family")))
        assertEquals(1, library.versions(library.movies().last().item.id).size, "it is one copy")
        assertEquals(listOf(2, 1), library.inclusion(id)!!.libraries.map { it.contents.movies })
    }

    @Test
    fun aLibraryItLeavesLosesItWithTheNextReadOnly() = runTest {
        read(server)
        val id = server.descriptor.id
        server.shelves = mapOf("Films" to listOf(film("Heat"), family), "Family" to emptyList())
        assertEquals(listOf("Little Lighthouse"), films(LibraryScope.OfSource(id, "Family")), "nothing was read yet")
        read(server)
        assertEquals(emptyList(), films(LibraryScope.OfSource(id, "Family")))
        assertEquals(listOf("Heat", "Little Lighthouse"), films(LibraryScope.OfSource(id, "Films")))
    }

    @Test
    fun itStaysInMoviesWhileOneOfItsLibrariesIsIncluded() = runTest {
        read(server)
        val id = server.descriptor.id
        library.setLibraryIncluded(id, "Films", false)
        assertEquals(listOf("Little Lighthouse"), films())
        library.setLibraryIncluded(id, "Family", false)
        assertEquals(emptyList(), films())
        library.setLibraryIncluded(id, "Films", true)
        assertEquals(listOf("Heat", "Little Lighthouse"), films())
    }

    @Test
    fun aCorrectionMadeWithoutTheServerKeepsEveryLibrary() = runTest {
        read(server)
        library.reidentify(server.descriptor.id)
        assertEquals(listOf("Little Lighthouse"), films(LibraryScope.OfSource(server.descriptor.id, "Family")))
        assertEquals(listOf("Heat", "Little Lighthouse"), films(LibraryScope.OfSource(server.descriptor.id, "Films")))
    }

    @Test
    fun aCopyOnTheDeviceIsInItsOriginsLibrariesAlsoOnceThatIsGone() = runTest {
        read(server)
        val id = server.descriptor.id
        val work = library.movies().last()
        val origin = library.versions(work.item.id).single().version
        val copies = StableIds.sourceId("downloads", "here")
        library.queries.insertSource(copies.value, "downloads", "Downloads", "DEVICE", "", "AVAILABLE", 1)
        fun count(section: String) = library.queries.sectionContents(id.value, section).executeAsOne().movies
        library.queries.insertDownload("d1", work.item.id.value, origin.id.value, id.value, origin.location.path, "d1.mkv", "COMPLETED", 1, 1, 1, id.value)
        library.syncDownloads()
        val copy = StableIds.versionId(MediaLocation(copies, "d1.mkv")).value
        assertEquals(setOf("Films", "Family"), sectionsOf(copy))
        server.shelves = mapOf("Films" to listOf(film("Heat")), "Family" to emptyList())
        read(server)
        assertEquals(setOf("Films", "Family"), sectionsOf(copy), "the server no longer has it, the copy stays where it was")
        assertEquals(1L, count("Family"))
    }

    private fun sectionsOf(version: String) = library.queries.librariesOfCopies().executeAsList().filter { it.version_id == version }.map { it.section_id }.toSet()

    // LIB-11 -------------------------------------------------------------------------------------

    @Test
    fun aServersItemKeepsTheServersDateWheneverItIsRead() = runTest {
        val old = film("Old", added = NOW - 900 * DAY)
        val recent = film("Recent", added = NOW - 2 * DAY)
        val unsaid = listOf(film("Unsaid", added = null), film("Zero", added = 0), film("Ahead", added = NOW + 30 * DAY))
        val server = ShelfServer(shelves = mapOf("Films" to listOf(old, recent) + unsaid))
        read(server)
        clock += DAY
        server.shelves = mapOf("Films" to listOf(old, recent) + unsaid + film("Between", added = NOW - 10 * DAY))
        read(server)
        val order = library.recentlyAdded(10).map { it.item.title }
        assertEquals(listOf("Recent", "Between", "Old"), order.take(3))
        assertEquals(setOf("Unsaid", "Zero", "Ahead"), order.drop(3).toSet(), "without a date that can be so, never first")
        val works = library.libraryWorks().associateBy { it.entry.item.title }
        assertEquals(NOW - 2 * DAY, works.getValue("Recent").addedAtEpochMs)
        assertEquals(null, works.getValue("Ahead").addedAtEpochMs)
        assertEquals(NOW, works.getValue("Ahead").seenAtEpochMs)
    }

    @Test
    fun aFolderHasEachFilesEarliestTimeAndWhatHasNoneIsOrderedByWhenItWasSeen() = runTest {
        val folder = FileFolder(listOf(SourceFile("Heat (1995).mkv", 1, NOW - 50 * DAY), SourceFile("First (2001).mkv", 1, 0)))
        library.addSource(folder, "test")
        library.scan(folder)
        clock += DAY
        // Heat was written to again, and another file without a time came.
        folder.files = listOf(SourceFile("Heat (1995).mkv", 2, NOW), SourceFile("First (2001).mkv", 1, 0), SourceFile("Second (2002).mkv", 1, 0))
        library.scan(folder)
        val works = library.libraryWorks().associateBy { it.entry.item.title }
        assertEquals(NOW - 50 * DAY, works.getValue("Heat").addedAtEpochMs)
        assertEquals(DAY, works.getValue("Second").seenAtEpochMs - works.getValue("First").seenAtEpochMs, "two scans a day apart")
        assertEquals(listOf("Heat", "Second", "First"), library.recentlyAdded(10).map { it.item.title })
    }

    @Test
    fun aGenreOnlyTheServerKnowsIsFoundInSearchAndOfferedAsAFilter() = runTest {
        read(ShelfServer(shelves = mapOf("Films" to listOf(film("Heat", genres = listOf("Crime", "Nordic Noir")), film("Alien", genres = listOf("Horror"))))))
        assertEquals(listOf("Heat"), library.smartSearch("nordic noir movies").results.map { it.item.title })
        val listing = LibraryView(genres = setOf("Nordic Noir")).of(library.libraryWorks())
        assertTrue("Nordic Noir" in listing.genres)
        assertEquals(listOf("Heat"), listing.works.map { it.item.title })
    }

    @Test
    fun aShowIsWatchedThroughItsEpisodesAndANewOneMakesItStartedAgain() = runTest {
        val server = ShelfServer(shelves = mapOf("TV" to listOf(episode("Bluey", 1), episode("Bluey", 2))))
        read(server)
        val show = { library.shows().single() }
        assertFalse(show().watched || show().started)
        val first = library.showDetail(show().item.id)!!.seasons.single().episodes.first().item.id
        library.setWatched(first, true)
        assertEquals(1, show().episodes!!.watched)
        assertTrue(show().started && !show().watched)
        library.setWatched(show().item.id, true)
        assertTrue(show().watched && !show().started)
        assertTrue(library.showDetail(show().item.id)!!.seasons.single().entry.watched, "the season too")
        server.shelves = mapOf("TV" to listOf(episode("Bluey", 1), episode("Bluey", 2), episode("Bluey", 3)))
        read(server)
        assertTrue(show().started && !show().watched, "AC-LIB-06-1")
        assertEquals(listOf("Bluey"), LibraryView(watched = setOf(WatchedFilter.STARTED)).of(library.libraryWorks()).works.map { it.item.title })
        // Another viewer has seen none of it.
        library.switchProfile(library.createProfile("Sam"))
        assertFalse(show().watched || show().started)
        assertEquals(null, show().lastPlayedAtEpochMs)
    }

    // LIB-03 and LIB-04 --------------------------------------------------------------------------

    private fun LibraryView.titles(kind: MediaKind? = null) = of(library.libraryWorks(kind = kind)).works.map { it.item.title }

    @Test
    fun everyOrderPutsWhatHasNoValueLastBothWays() = runTest {
        read(ShelfServer(shelves = mapOf("Films" to listOf(
            film("The Birch", 1990, NOW - 3 * DAY, rating = 5.0, runtime = 90),
            film("Aspen", 2010, NOW - 1 * DAY, rating = 8.0, runtime = 120),
            film("Cedar", null, null),
            film("Dogwood", 2010, NOW - 2 * DAY, rating = 8.0, runtime = 60),
        ))))
        library.stopped(library.movies().first { it.item.title == "The Birch" }.item.id, 5_400_000, 5_400_000)
        clock += DAY
        library.stopped(library.movies().first { it.item.title == "Dogwood" }.item.id, 3_600_000, 3_600_000)
        val expected = mapOf(
            LibrarySort.TITLE to (listOf("Aspen", "The Birch", "Cedar", "Dogwood") to listOf("Dogwood", "Cedar", "The Birch", "Aspen")),
            LibrarySort.YEAR to (listOf("The Birch", "Aspen", "Dogwood", "Cedar") to listOf("Aspen", "Dogwood", "The Birch", "Cedar")),
            LibrarySort.ADDED to (listOf("The Birch", "Dogwood", "Aspen", "Cedar") to listOf("Aspen", "Dogwood", "The Birch", "Cedar")),
            LibrarySort.RATING to (listOf("The Birch", "Aspen", "Dogwood", "Cedar") to listOf("Aspen", "Dogwood", "The Birch", "Cedar")),
            LibrarySort.RUNTIME to (listOf("Dogwood", "The Birch", "Aspen", "Cedar") to listOf("Aspen", "The Birch", "Dogwood", "Cedar")),
            LibrarySort.PLAYED to (listOf("The Birch", "Dogwood", "Aspen", "Cedar") to listOf("Dogwood", "The Birch", "Aspen", "Cedar")),
        )
        assertEquals(LibrarySort.entries.toSet() - LibrarySort.SIZE, expected.keys, "a number of titles is a collection's alone (CollectionsTest)")
        for ((sort, orders) in expected) {
            assertEquals(orders.first, LibraryView(sort, descending = false).titles(), "$sort, ascending")
            assertEquals(orders.second, LibraryView(sort, descending = true).titles(), "$sort, descending")
        }
    }

    @Test
    fun anOrderNothingAnswersToIsNotOfferedAndTheStoredOneFallsBackToTitle() = runTest {
        read(ShelfServer(shelves = mapOf("Films" to listOf(film("B", null), film("A", null)))))
        val listing = LibraryView(LibrarySort.RATING).of(library.libraryWorks())
        assertEquals(listOf(LibrarySort.TITLE, LibrarySort.ADDED), listing.sorts)
        assertEquals(LibrarySort.TITLE, listing.sort)
        assertEquals(listOf("A", "B"), listing.works.map { it.item.title })
        assertEquals(LibrarySort.RATING, listing.view.sort, "what was chosen is kept for when there is one")
    }

    @Test
    fun aShowIsAsNewAsItsNewestEpisodeAndAsRecentAsTheLastOnePlayedByThisProfile() = runTest {
        val server = ShelfServer(shelves = mapOf("TV" to listOf(episode("Ash", 1, NOW - 90 * DAY), episode("Bay", 1, NOW - 40 * DAY), episode("Bay", 2, NOW - 30 * DAY))))
        read(server)
        assertEquals(listOf("Bay", "Ash"), LibraryView(LibrarySort.ADDED).titles(MediaKind.SHOW))
        server.shelves = mapOf("TV" to server.shelves.getValue("TV") + episode("Ash", 2, NOW - DAY))
        read(server)
        assertEquals(listOf("Ash", "Bay"), LibraryView(LibrarySort.ADDED).titles(MediaKind.SHOW))
        fun play(title: String) {
            clock += DAY
            val show = library.shows().first { it.item.title == title }
            library.stopped(library.showDetail(show.item.id)!!.seasons.single().episodes.first().item.id, 600_000, 1_200_000)
        }
        play("Ash"); play("Bay")
        assertEquals(listOf("Bay", "Ash"), LibraryView(LibrarySort.PLAYED).titles(MediaKind.SHOW))
        library.switchProfile(library.createProfile("Sam"))
        play("Ash")
        assertEquals(listOf("Ash", "Bay"), LibraryView(LibrarySort.PLAYED).titles(MediaKind.SHOW))
        library.switchProfile(ProfileId.DEFAULT)
        assertEquals(listOf("Bay", "Ash"), LibraryView(LibrarySort.PLAYED).titles(MediaKind.SHOW))
        assertFalse(LibrarySort.RUNTIME in LibraryView().of(library.libraryWorks(kind = MediaKind.SHOW)).sorts)
    }

    // LIB-05, LIB-06, LIB-07 ---------------------------------------------------------------------

    private val mixed = ShelfServer(shelves = mapOf(
        "Films" to listOf(
            film("Ash", 1994, genres = listOf("Drama"), height = 2160, range = DynamicRange.HDR10), film("Birch", 1999, genres = listOf("Crime", "Drama")),
            film("Cedar", 1996, genres = listOf("Comedy"), height = 480), film("Dogwood", 2004, genres = listOf("Drama")),
        ),
        "Family" to listOf(film("Elm", 1998, genres = listOf("Comedy")), film("Ash", 1994, genres = listOf("Drama"), height = 2160, range = DynamicRange.HDR10)),
        "TV" to listOf(episode("Ash", 1, height = 720), episode("Ash", 2, height = 2160), episode("Fir", 1)),
    ))

    @Test
    fun kindsOfFilterNarrowAndChoicesOfOneKindWiden() = runTest {
        read(mixed)
        assertEquals(listOf("Ash", "Birch", "Cedar", "Elm"), LibraryView(genres = setOf("Drama", "Comedy"), decades = setOf(1990)).titles(MediaKind.MOVIE), "AC-LIB-07-1")
        assertEquals(listOf("Ash", "Birch"), LibraryView(genres = setOf("Drama"), decades = setOf(1990)).titles(MediaKind.MOVIE))
        val narrowed = LibraryView(LibrarySort.YEAR, true, genres = setOf("Drama"), decades = setOf(1990), hdr = true)
        assertEquals(3, narrowed.filterCount)
        assertEquals(LibraryView(LibrarySort.YEAR, true), narrowed.cleared())
        assertEquals(5, narrowed.cleared().titles(MediaKind.MOVIE).size, "AC-LIB-07-2")
    }

    @Test
    fun everyChoiceOfferedIsAnsweredByTheScope() = runTest {
        read(mixed)
        library.setFavorite(library.movies().first().item.id, true)
        library.setWatched(library.movies().last().item.id, true)
        for (kind in listOf(null, MediaKind.MOVIE, MediaKind.SHOW)) {
            val works = library.libraryWorks(kind = kind)
            val all = LibraryView().of(works)
            val views = all.genres.map { LibraryView(genres = setOf(it)) } + all.decades.map { LibraryView(decades = setOf(it)) } +
                all.watched.map { LibraryView(watched = setOf(it)) } + all.resolutions.map { LibraryView(resolutions = setOf(it)) } +
                all.places.map { LibraryView(places = setOf(it)) } + listOfNotNull(LibraryView(favorites = true).takeIf { all.favorites }, LibraryView(hdr = true).takeIf { all.hdr })
            assertTrue(views.size > 2, "$kind offers $views")
            for (view in views) assertTrue(view.of(works).works.isNotEmpty(), "$view on $kind")
        }
    }

    @Test
    fun aShowWithOneEpisodeIn4KHasIt() = runTest {
        read(mixed)
        assertEquals(listOf("Ash"), LibraryView(resolutions = setOf(Resolution.UHD)).titles(MediaKind.SHOW), "AC-LIB-06-2")
        assertEquals(listOf("Ash", "Ash"), LibraryView(resolutions = setOf(Resolution.UHD)).titles(), "the film and the show")
    }

    @Test
    fun aPageOfBothIsOneListByTitleAndCanBeOnlyFilmsOrOnlyShows() = runTest {
        read(mixed)
        val both = LibraryView().of(library.libraryWorks())
        assertEquals(listOf("Ash", "Ash", "Birch", "Cedar", "Dogwood", "Elm", "Fir"), both.works.map { it.item.title })
        assertEquals(7, both.works.map { it.item.id }.distinct().size, "AC-SRC-04-3")
        assertFalse(LibrarySort.RUNTIME in both.sorts)
        val films = LibraryView(kind = MediaKind.MOVIE).of(library.libraryWorks())
        assertTrue(films.works.all { it.item.kind == MediaKind.MOVIE } && films.total == 5, "AC-SRC-04-2")
    }

    @Test
    fun aLibraryIsAFilterAndAWorkInTwoAnswersToBoth() = runTest {
        read(mixed)
        val id = mixed.descriptor.id
        assertEquals(listOf("Ash", "Elm"), LibraryView(places = setOf(LibraryPlace(id, "Family"))).titles(MediaKind.MOVIE))
        assertFalse(LibraryPlace(id) in LibraryView().of(library.libraryWorks()).places, "the only source is no choice")
    }

    @Test
    fun whatHasNotBeenLookedIntoIsCounted() = runTest {
        val folder = FileFolder(listOf(SourceFile("Heat (1995).2160p.mkv", 1, 1), SourceFile("Alien (1979).mkv", 1, 1), SourceFile("Big (1988).mkv", 1, 1)))
        library.addSource(folder, "test")
        library.scan(folder)
        val listing = LibraryView(resolutions = setOf(Resolution.UHD)).of(library.libraryWorks())
        assertEquals(listOf("Heat"), listing.works.map { it.item.title })
        assertEquals(2, listing.unchecked, "AC-LIB-05-2")
        assertEquals(0, LibraryView().of(library.libraryWorks()).unchecked)
        val alien = library.movies().first { it.item.title == "Alien" }
        library.recordProbe(library.versions(alien.item.id).single().version.id, StreamInfo(Container.MATROSKA, VideoStream(VideoCodec.HEVC, 1920, 1080)))
        assertEquals(1, LibraryView(resolutions = setOf(Resolution.UHD)).of(library.libraryWorks()).unchecked)
    }

    @Test
    fun aViewComesBackAsItWasAndAnUnknownFieldIsPassedOver() {
        val view = LibraryView(
            LibrarySort.RATING, false, MediaKind.SHOW, setOf("Sci-Fi & Fantasy", "a;b|c=d%"), setOf(1990, 2020), setOf(WatchedFilter.STARTED), true,
            setOf(Resolution.UHD, Resolution.SD), true, setOf(LibraryPlace(server.descriptor.id), LibraryPlace(server.descriptor.id, "x/y|z")),
        )
        assertEquals(view, LibraryView.decode(view.encode()))
        assertEquals(view, LibraryView.decode(view.encode() + ";mood=blue;audio"), "AC-LIB-07-4")
        assertEquals(LibraryView(), LibraryView.decode("v1;sort=mood-;watched=often;kind=SONG"))
        for (nothing in listOf(null, "", "v2;x", ";;;")) assertEquals(LibraryView(), LibraryView.decode(nothing))
    }

    @Test
    fun aViewIsItsProfilesOwnAndSurvivesARestart() {
        val database = testDatabase()
        val view = LibraryView(LibrarySort.YEAR, genres = setOf("Drama"))
        Library(database) { clock }.setLibraryView("movies", view)
        val again = Library(database) { clock }
        assertEquals(view, again.libraryView("movies"), "AC-LIB-07-3")
        assertEquals(LibraryView(), again.libraryView("shows"))
        val sam = again.createProfile("Sam")
        again.switchProfile(sam)
        assertEquals(LibraryView(), again.libraryView("movies"))
        again.switchProfile(ProfileId.DEFAULT)
        again.setLibraryView("movies", LibraryView())
        assertEquals(null, again.profileSetting("view.movies"))
    }
}
