package dev.reflux.library

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.metadata.ProviderCollection
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.source.CatalogCollection
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.CollectionSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.library.db.RefluxDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import java.sql.DriverManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A media server with [films], shows, and collections of them, each named by the keys a server would use. */
private class BoxServer(name: String) : CollectionSource {
    override val descriptor =
        SourceDescriptor(StableIds.sourceId("box", name), "jellyfin", name, SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG))
    var online = true
    var films = emptyList<String>()
    var shows = emptyList<String>()
    var boxes = emptyList<CatalogCollection>()

    /** Set, the collections fail after the first one has been given: a partial reading. */
    var broken = false

    override suspend fun availability() = if (online) Availability.AVAILABLE else Availability.UNAVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("box://$path")

    override fun catalog(): Flow<CatalogEntry> = (
        films.map { title ->
            CatalogEntry(ParsedMedia(ParsedKind.MOVIE, title, 2000), listOf(version("items/$title")), collectionKeys = listOf(title))
        } + shows.map { title ->
            CatalogEntry(
                ParsedMedia(ParsedKind.EPISODE, title, 2000, season = 1, episode = 1), listOf(version("items/$title-e1")),
                collectionKeys = listOf("$title-e1", title),
            )
        }
        ).asFlow()

    private fun version(path: String) = CatalogVersion(path, 1, 1, StreamInfo(Container.MATROSKA))

    override fun collections(): Flow<CatalogCollection> = flow {
        boxes.forEach {
            emit(it)
            if (broken) error("HTTP 500")
        }
    }

    fun box(name: String, vararg members: String, key: String = name) = CatalogCollection(key, name, members.toList())
}

/** Collections from the server and from Reflux (LIB-13). */
class ServerCollectionsTest {
    private var clock = 1_790_000_000_000L
    private val library = Library(testDatabase()) { clock }

    private suspend fun server(name: String, set: BoxServer.() -> Unit): BoxServer {
        val server = BoxServer(name).apply(set)
        library.addSource(server, "test")
        clock += 1
        read(server)
        return server
    }

    private suspend fun read(server: BoxServer) = library.scan(server)

    /** Every listed collection as "name: its titles". */
    private fun listed(): List<String> = library.listedCollections().map { collection ->
        "${collection.name}: " + library.collectionEntries(collection).joinToString { it.item.title }
    }

    @Test
    fun aServersCollectionAppearsWithTheWorksThatAreInTheLibraryInItsOrder() = runTest {
        server("Home") {
            films = listOf("Aliens", "Alien")
            shows = listOf("Severance")
            boxes = listOf(box("Favourites of the house", "Severance", "Aliens", "not-in-library", "Alien"), box("Nothing here", "gone"))
        }
        assertEquals(listOf("Favourites of the house: Severance, Aliens, Alien"), listed(), "one with no work here is not listed")
        val collection = assertIs<MediaCollection.Server>(library.listedCollections().single())
        assertEquals(listOf("Home"), collection.servers)
        assertEquals(collection.id, library.collection(collection.id)?.id)
        assertEquals(3, library.collectionSummaries().single().count)
    }

    @Test
    fun aRefreshReplacesWithNoDoublesAndRenamesAndRemovals() = runTest {
        val home = server("Home") {
            films = listOf("Alien", "Heat")
            boxes = listOf(box("Space", "Alien", key = "1"), box("Crime", "Heat", key = "2"))
        }
        read(home)
        assertEquals(listOf("Crime: Heat", "Space: Alien"), listed())
        val id = library.listedCollections().last().id
        home.boxes = listOf(home.box("Out there", "Alien", key = "1"))
        read(home)
        assertEquals(listOf("Out there: Alien"), listed(), "renamed, and the one removed is gone")
        assertEquals(id, library.listedCollections().single().id, "a renamed collection is the same one")
        home.boxes = emptyList()
        read(home)
        assertEquals(emptyList(), listed())
    }

    @Test
    fun aServerThatIsAwayOrAnswersInPartLeavesWhatWasRead() = runTest {
        val home = server("Home") {
            films = listOf("Alien", "Heat")
            boxes = listOf(box("Space", "Alien"), box("Crime", "Heat"))
        }
        val before = listed()
        home.online = false
        assertEquals(ScanReport.Status.UNAVAILABLE, read(home).status)
        assertEquals(before, listed())
        home.online = true
        home.broken = true
        home.boxes = listOf(home.box("Renamed", "Alien"))
        val report = read(home)
        assertEquals(ScanReport.Status.COMPLETED, report.status, "the scan does not fail for its collections")
        assertNotNull(report.collectionsFailed)
        assertEquals(before, listed(), "a partial reading is not taken for the whole one")
        library.removeSource(home.descriptor.id)
        assertEquals(emptyList(), listed())
        assertTrue(library.queries.sourceCollections().executeAsList().isEmpty())
    }

    @Test
    fun twoServersGivingTheSameCollectionShowItOnce() = runTest {
        server("Home") {
            films = listOf("Alien", "Aliens", "Heat")
            boxes = listOf(box("Alien Collection", "Alien"), box("Both", "Alien", "Heat"), box("Picks", "Heat"))
        }
        server("Office") {
            films = listOf("Alien", "Aliens", "Ronin")
            // The same name and a film in common; the same films under another name; the same name and nothing in common.
            boxes = listOf(box("Alien", "Aliens", "Alien"), box("Picks", "Ronin"))
        }
        server("Loft") {
            films = listOf("Alien", "Heat")
            boxes = listOf(box("Two films", "Heat", "Alien"))
        }
        assertEquals(listOf("Alien Collection: Alien, Aliens", "Both: Alien, Heat", "Picks: Heat", "Picks: Ronin"), listed())
        val all = library.listedCollections().filterIsInstance<MediaCollection.Server>().associateBy { it.name }
        assertEquals(listOf("Home", "Office"), all.getValue("Alien Collection").servers)
        assertEquals(listOf("Home", "Loft"), all.getValue("Both").servers)
        assertEquals(2, all.getValue("Alien Collection").ids.size, "each server's is remembered")
    }

    /** Gives the films called [titles] the franchise [name], as a metadata provider does. */
    private suspend fun franchise(name: String, vararg titles: String) {
        val provider = FakeMetadataProvider()
        titles.forEach { title ->
            val ref = provider.movie(title, title, 2000)
            provider.works[ref] = provider.works.getValue(ref).copy(collection = ProviderCollection("tmdb:collection:$name", name, null))
        }
        library.refreshMetadata(provider, "en-US")
    }

    @Test
    fun aLargeMixedCollectionThatMerelyHoldsAFranchisesFilmsDoesNotHideIt() = runTest {
        server("Home") {
            films = listOf("Alien", "Aliens", "Heat", "Ran", "Tampopo")
            boxes = listOf(box("Favourites", "Alien", "Aliens", "Heat", "Ran", "Tampopo"))
        }
        franchise("Alien Collection", "Alien", "Aliens")
        assertEquals(listOf("Alien Collection", "Favourites"), library.listedCollections().map { it.name })
    }

    @Test
    fun aFranchiseIsListedOnlyWhereNoServerCollectionSaysTheSame() = runTest {
        val home = server("Home") { films = listOf("Alien", "Aliens", "Heat") }
        franchise("Alien Collection", "Alien", "Aliens")
        val own = assertIs<MediaCollection.Franchise>(library.listedCollections().single())

        home.boxes = listOf(home.box("Ripley", "Alien"))
        read(home)
        assertEquals(listOf("Alien Collection: Alien, Aliens", "Ripley: Alien"), listed(), "one film of it covers nothing")

        home.boxes = listOf(home.box("Ripley and a heist", "Alien", "Aliens", "Heat"))
        read(home)
        assertEquals(listOf("Ripley and a heist: Alien, Aliens, Heat"), listed(), "it holds them all")
        assertEquals("Ripley and a heist", library.collection(own.id)?.name, "what named the franchise finds what stands for it")

        home.boxes = listOf(home.box("The Alien", "Alien"))
        read(home)
        assertEquals(listOf("The Alien: Alien"), listed(), "the same name is the same grouping")

        // Home shows the server's collection in the franchise's place, never both.
        home.boxes = listOf(home.box("Alien", "Aliens", "Alien"))
        read(home)
        val rows = library.home().rows.filter { HomeSection.of(it.id) == HomeSection.COLLECTIONS }
        assertEquals(listOf("Alien"), rows.map { it.title })
        assertEquals("A collection of Home", rows.single().reason)
    }

    @Test
    fun aServersOtherCollectionsAreNotHomeRowsUntilChosen() = runTest {
        server("Home") {
            films = listOf("Alien", "Heat")
            boxes = listOf(box("Picks", "Alien", "Heat"))
        }
        assertTrue(library.home().rows.none { HomeSection.of(it.id) == HomeSection.COLLECTIONS })
        val id = library.listedCollections().single().id
        library.setHomeChoices(library.homeChoices().with(ChosenRow.collection(id, null), HomeLayout.DEFAULT))
        assertTrue(library.home().rows.any { it.title == "Picks" })
    }

    @Test
    fun aProfileIsToldNothingOfWhatItDoesNotSee() = runTest {
        val home = server("Home") {
            films = listOf("Alien", "Heat")
            boxes = listOf(box("Grown ups", "Alien", "Heat"))
        }
        server("Kids") {
            films = listOf("Heat")
            boxes = listOf(box("For the kids", "Heat"))
        }
        val main = library.activeProfile()
        val sam = library.createProfile("Sam")
        assertTrue(library.setSourceHidden(home.descriptor.id, sam, hidden = true, by = main))
        library.switchProfile(sam)
        assertEquals(listOf("For the kids: Heat"), listed(), "not the hidden server's name, though a title of it is shared")
        library.switchProfile(main)
        assertEquals(2, listed().size)
        library.setSourceIncluded(home.descriptor.id, false)
        assertEquals(listOf("For the kids: Heat"), listed())
        library.setSourceIncluded(home.descriptor.id, true)
        // Another profile's own account on a server.
        library.queries.setSourceOwnership(null, sam.value, sam.value, home.descriptor.id.value)
        library.setSourceIncluded(home.descriptor.id, true)
        assertEquals(listOf("For the kids: Heat"), listed())
    }

    @Test
    fun theNavigationShowsCollectionsOnceAServerHasSome() = runTest {
        val home = server("Home") { films = listOf("Alien") }
        assertEquals(false, library.navigationChoices().collectionsShown)
        home.boxes = listOf(home.box("Picks", "Alien"))
        read(home)
        assertEquals(true, library.navigationChoices().collectionsShown)
        library.setCollectionsShown(false)
        assertEquals(false, library.navigationChoices().collectionsShown)
    }

    @Test
    fun aLibraryFromBeforeKeepsItsOwnCollections() {
        val directory = Files.createTempDirectory("reflux-collections-migration")
        val file = directory.resolve("library.db")
        JdbcSqliteDriver("jdbc:sqlite:$file").use { RefluxDatabase.Schema.create(it) }
        DriverManager.getConnection("jdbc:sqlite:$file").use { connection ->
            connection.createStatement().use { sql ->
                shapeBeforeServerCollections { sql.execute(it) }
                sql.execute("INSERT INTO user_collection(id, name, smart_query, created_at) VALUES ('c1', 'Weekend', NULL, 1), ('c2', 'Unseen', 'movies I haven''t watched', 2)")
                sql.execute("INSERT INTO user_collection_item(collection_id, item_id, added_at) VALUES ('c1', 'movie', 1)")
                sql.execute("PRAGMA user_version = 11")
            }
        }
        val migrated = Library(LibraryDatabase.open(file)) { 10 }
        assertEquals(listOf("Weekend", "Unseen"), migrated.userCollections().map { it.name })
        assertEquals(1, migrated.queries.userCollectionItemIds("c1", "default").executeAsList().size)
        assertTrue(migrated.listedCollections().isEmpty())
        assertNull(migrated.collection("nothing"))
        directory.toFile().deleteRecursively()
    }
}
