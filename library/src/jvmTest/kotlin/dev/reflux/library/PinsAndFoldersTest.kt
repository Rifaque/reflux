package dev.reflux.library

import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.model.Availability
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.StableIds
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.source.FileEnumeratingSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SectionKind
import dev.reflux.core.source.SectionedSource
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceFile
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.SourceSection
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class PinnedShare(val name: String, vararg paths: String) : FileEnumeratingSource {
    var paths = paths.toList()
    override val descriptor = SourceDescriptor(StableIds.sourceId("share", name), "share", name, SourceLocality.DEVICE, setOf(SourceCapability.ENUMERATE_FILES))
    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("test://$path")
    override fun files() = paths.map { SourceFile(it, 1_000_000_000, 1_700_000_000_000) }.asFlow()
}

private class PinnedServer(val name: String, var shelves: List<String>) : CatalogSource, SectionedSource {
    override val descriptor = SourceDescriptor(StableIds.sourceId("server", name), "server", name, SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG))
    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("test://$path")
    override suspend fun sections() = shelves.map { SourceSection("id-$it", it, SectionKind.MOVIES) }
    override fun catalog() = shelves.map {
        CatalogEntry(ParsedMedia(ParsedKind.MOVIE, "$it of $name", 2000), listOf(CatalogVersion("$name/$it", 1, 1, StreamInfo(Container.MATROSKA))), sections = listOf("id-$it"))
    }.asFlow()
}

/** SRC-01, SRC-11, SRC-12 and LIB-12 in the library: pins, folders, and what a reading left out. */
class PinsAndFoldersTest {
    private val library = Library(testDatabase()) { 1_790_000_000_000 }

    private suspend fun read(source: dev.reflux.core.source.MediaSource) {
        if (library.source(source.descriptor.id) == null) library.addSource(source, "test")
        assertEquals(ScanReport.Status.COMPLETED, library.scan(source).status)
    }

    private fun pin(vararg scopes: LibraryScope.OfSource) {
        library.setPinList(scopes.fold(library.pinList()) { pins, at -> pins.with(Pin(at.sourceId, at.section, at.folder, library.placeName(at).orEmpty())) })
    }

    private fun titles(scope: LibraryScope) = (library.movies(scope) + library.shows(scope)).map { it.item.title }

    @Test
    fun everyLibraryOfAServerIsAPinOfItsOwnInTheOrderTheyWereMade() = runTest {
        val server = PinnedServer("Attic", listOf("Movies", "Shows", "Anime"))
        read(server)
        val id = server.descriptor.id
        val scopes = listOf("Anime", "Movies", "Shows").map { LibraryScope.OfSource(id, "id-$it") }
        pin(*scopes.toTypedArray())
        assertEquals(listOf("Anime", "Movies", "Shows"), library.pinnedPlaces().map { it.name })
        assertEquals(listOf("Anime of Attic"), titles(library.pinnedPlaces().first().pin.scope))
        library.setPinList(library.pinList().moved(scopes[2], -1).moved(scopes[0], 5))
        assertEquals(listOf("Shows", "Movies", "Anime"), library.pinnedPlaces().map { it.name })
        library.setPinList(library.pinList().without(scopes[1]))
        assertEquals(listOf("Shows", "Anime"), library.pinnedPlaces().map { it.name })
        assertTrue(library.pinnedPlaces().all { it.sourceName == "Attic" && !it.gone })
    }

    @Test
    fun aPinWhoseLibraryIsGoneKeepsItsNameAndSaysSo() = runTest {
        val server = PinnedServer("Attic", listOf("Movies", "Anime"))
        read(server)
        pin(LibraryScope.OfSource(server.descriptor.id, "id-Anime"))
        server.shelves = listOf("Movies")
        read(server)
        val place = library.pinnedPlaces().single()
        assertEquals("Anime" to true, place.name to place.gone)
        assertEquals(emptyList(), titles(place.pin.scope), "and never the whole source in its place")
    }

    @Test
    fun pinsAreTheirProfilesOwnAndGoWithTheirSource() = runTest {
        val server = PinnedServer("Attic", listOf("Movies"))
        val share = PinnedShare("Share", "Films/Heat (1995).mkv")
        read(server)
        read(share)
        pin(LibraryScope.OfSource(server.descriptor.id), LibraryScope.OfSource(share.descriptor.id, folder = "Films"))
        val first = library.activeProfile()
        val other = library.createProfile("Other")
        library.switchProfile(other)
        assertEquals(emptyList(), library.pinnedPlaces())
        pin(LibraryScope.OfSource(share.descriptor.id))
        library.removeSource(share.descriptor.id)
        assertNull(library.profileSetting(PinList.KEY))
        library.switchProfile(first)
        assertEquals(listOf("Attic"), library.pinnedPlaces().map { it.name }, "the other profile's removal took it from here too, and nothing else")
        read(share)
        assertEquals(listOf("Attic"), library.pinnedPlaces().map { it.name }, "added again it is not pinned again")
    }

    @Test
    fun aPinOfAKindThisVersionDoesNotKnowIsNotShownAndIsKeptInItsPlace() {
        val stored = "v1;source|a||A;shelf|a|x|New;library|a|1|B%7cC%3b;broken"
        val list = PinList.decode(stored)
        assertEquals(listOf("A", "B|C;"), list.pins.map { it.name })
        assertEquals(stored, list.encode())
        assertEquals("v1;library|a|1|B%7cC%3b;shelf|a|x|New;source|a||A;broken", list.moved(LibraryScope.OfSource(SourceId("a")), 1).encode())
        assertEquals("v1;broken", list.without(SourceId("a")).encode())
        assertEquals(stored, list.with(Pin(SourceId("a"), name = "again")).encode(), "a place is pinned once")
        assertNull(PinList.decode("v9;source|a||A").encode())
    }

    @Test
    fun aFolderIsWhatIsInItAndBelowAndNothingOfItsNeighbour() = runTest {
        val share = PinnedShare(
            "Share",
            "A/B/Heat (1995).mkv", "A/B/Deep/Down/Alien (1979).mkv", "A/Bc/Dune (2021).mkv", "A/B (1)/Arrival (2016).mkv", "A/B.mkv",
            "50%_off/Whiplash (2014).mkv", "50x0off/Parasite (2019).mkv", "Über [x]/Ronin (1998).mkv", "Loose (2001).mkv",
        )
        read(share)
        val id = share.descriptor.id
        fun within(folder: String) = titles(LibraryScope.OfSource(id, folder = folder)).sorted()
        assertEquals(listOf("Alien", "Heat"), within("A/B"))
        assertEquals(listOf("Whiplash"), within("50%_off"))
        assertEquals(listOf("Ronin"), within("Über [x]"))
        assertEquals(emptyList(), within("a/b"), "a folder's name is its name")
        assertEquals(emptyList(), within("Gone"))
        assertEquals(listOf("50%_off", "50x0off", "A", "Über [x]").sorted(), library.sourceFolders(id).map { it.name }.sorted())
        assertEquals(listOf("B" to 2, "B (1)" to 1, "Bc" to 1), library.sourceFolders(id, "A").map { it.name to it.contents.movies })
        assertEquals(listOf("A/B/Deep"), library.sourceFolders(id, "A/B").map { it.path })
    }

    @Test
    fun aFolderOfSeasonsHoldsShowsOneOfFilmsFilmsAndAMixedOneBoth() = runTest {
        val share = PinnedShare(
            "Share",
            "TV/Dark/Season 1/Dark.S01E01.mkv", "TV/Dark/Season 1/Dark.S01E02.mkv", "TV/Dark/Season 2/Dark.S02E01.mkv",
            "Films/Heat (1995)/Heat (1995).mkv", "Films/Alien (1979).mkv",
            "Mixed/Severance/Season 1/Severance.S01E01.mkv", "Mixed/Ronin (1998).mkv",
        )
        read(share)
        val folders = library.sourceFolders(share.descriptor.id).associate { it.name to it.contents }
        assertEquals(mapOf("Films" to SourceContents(2, 0), "Mixed" to SourceContents(1, 1), "TV" to SourceContents(0, 1)), folders)
        val season = LibraryScope.OfSource(share.descriptor.id, folder = "TV/Dark/Season 2")
        val show = library.shows(season).single()
        assertEquals(1, show.episodes!!.total, "what is said of it is of this folder")
        assertEquals(listOf(1), library.showDetail(show.item.id, season)!!.seasons.map { it.episodes.size })
    }

    @Test
    fun aPinnedFolderThatIsGoneSaysSo() = runTest {
        val share = PinnedShare("Share", "Films/Heat (1995).mkv", "Other/Alien (1979).mkv")
        read(share)
        pin(LibraryScope.OfSource(share.descriptor.id, folder = "Films"))
        assertFalse(library.pinnedPlaces().single().gone)
        share.paths = listOf("Other/Alien (1979).mkv")
        read(share)
        assertEquals("Films" to true, library.pinnedPlaces().single().let { it.name to it.gone })
    }

    @Test
    fun whatAReadingLeftOutIsWhatItCountedAndGoesWhenThereIsNone() = runTest {
        val share = PinnedShare("Share", "Heat (1995)/Heat (1995).mkv", "Heat (1995)/Sample/heat-sample.mkv", "Heat (1995)/Featurettes/Making of.mkv", "Heat (1995)/Featurettes/Trailer.mkv")
        library.addSource(share, "test")
        val report = library.scan(share)
        assertEquals(3, report.skipped.values.sum())
        assertEquals(report.skipped, library.source(share.descriptor.id)!!.leftOut)
        share.paths = listOf("Heat (1995)/Heat (1995).mkv")
        read(share)
        assertEquals(emptyMap(), library.source(share.descriptor.id)!!.leftOut)
    }
}
