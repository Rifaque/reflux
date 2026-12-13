package dev.reflux.library

import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaKind
import dev.reflux.core.model.SourceId
import dev.reflux.sources.local.LocalFolderSource
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Collections: managing them, a smart one's kept view, what an earlier version stored, and whose they are (LIB-08 to LIB-10). */
class CollectionsTest {
    private val root: Path = Files.createTempDirectory("reflux-collections")
    private var clock = 1_790_000_000_000L
    private val library = Library(testDatabase()) { clock }
    private val source = LocalFolderSource(root)

    init {
        library.addSource(source, root.toString())
    }

    @AfterTest
    fun cleanUp() {
        root.toFile().deleteRecursively()
    }

    private fun file(relative: String) = root.resolve(relative).also { it.parent.createDirectories(); it.writeBytes(ByteArray(8)) }

    private suspend fun films(vararg names: String): List<MediaId> {
        names.forEach { file("$it.mkv") }
        library.scan(source)
        return names.map { name -> library.movies().first { it.item.title == name.substringBefore(" (") }.item.id }
    }

    @Test
    fun anotherProfilesCollectionCannotBeChangedByItsIdentity() = runTest {
        val (heat, alien) = films("Heat (1995)", "Alien (1979)")
        val alex = library.activeProfile()
        val mine = library.createCollection("Mine")
        library.addToCollection(mine.id, heat)
        val sam = library.createProfile("Sam")
        library.switchProfile(sam)
        // Everything a stranger can do with the identity alone is refused, and changes nothing.
        assertFalse(library.renameCollection(mine.id, "Taken"))
        assertFalse(library.addToCollection(mine.id, alien))
        assertFalse(library.removeFromCollection(mine.id, heat))
        assertFalse(library.moveInCollection(mine.id, heat, 1))
        assertFalse(library.deleteCollection(mine.id))
        assertNull(library.snapshotCollection(mine.id))
        assertNull(library.userCollection(mine.id))
        assertEquals(emptyList(), library.collectionEntries(mine))
        library.switchProfile(alex)
        assertEquals(listOf("Mine"), library.userCollections().map { it.name })
        assertEquals(listOf("Heat"), library.collectionEntries(mine).map { it.item.title })
    }

    @Test
    fun renamingAndDeletingKeepEverythingElse() = runTest {
        val (heat, alien) = films("Heat (1995)", "Alien (1979)")
        val picks = library.createCollection("Friday picks")
        library.addToCollection(picks.id, heat)
        library.setWatched(heat, true)
        library.setFavorite(heat, true)
        assertTrue(library.renameCollection(picks.id, "  Weekend  "))
        assertEquals("Weekend", library.userCollections().single().name)
        assertFalse(library.renameCollection(picks.id, "   "), "an empty name is refused")
        val before = library.movies().map { it.item.title to (it.watched to it.favorite) }
        assertTrue(library.deleteCollection(picks.id))
        assertEquals(emptyList(), library.userCollections())
        assertEquals(before, library.movies().map { it.item.title to (it.watched to it.favorite) }, "no work and no watch state goes with it")
        assertEquals(2, library.movies().size)
        assertNotNull(alien)
    }

    @Test
    fun aDeletedCollectionComesBackAsItWas() = runTest {
        val (heat, alien, dark) = films("Heat (1995)", "Alien (1979)", "Dark City (1998)")
        val picks = library.createCollection("Picks")
        listOf(dark, heat, alien).forEach { library.addToCollection(picks.id, it) }
        val smart = library.createSmartCollection("Old", SmartRule.Search("movies I haven't watched"))
        val keptPicks = library.snapshotCollection(picks.id)!!
        val keptSmart = library.snapshotCollection(smart.id)!!
        library.deleteCollection(picks.id)
        library.deleteCollection(smart.id)
        assertTrue(library.restoreCollection(keptPicks))
        assertTrue(library.restoreCollection(keptSmart))
        assertFalse(library.restoreCollection(keptPicks), "not over one that exists")
        val back = library.userCollections()
        assertEquals(setOf("Picks", "Old"), back.map { it.name }.toSet())
        assertEquals(listOf("Dark City", "Heat", "Alien"), library.collectionEntries(back.first { it.name == "Picks" }).map { it.item.title }, "in its order")
        assertEquals(SmartRule.Search("movies I haven't watched"), (back.first { it.name == "Old" } as MediaCollection.Smart).rule)
        // Not into another profile.
        library.deleteCollection(picks.id)
        library.switchProfile(library.createProfile("Sam"))
        assertFalse(library.restoreCollection(keptPicks))
    }

    @Test
    fun worksAreArrangedWithoutDragging() = runTest {
        val (heat, alien, dark) = films("Heat (1995)", "Alien (1979)", "Dark City (1998)")
        val picks = library.createCollection("Picks")
        // Added in the same instant: still in the order they were added.
        listOf(heat, alien, dark).forEach { library.addToCollection(picks.id, it) }
        fun titles() = library.collectionEntries(picks).map { it.item.title }
        assertEquals(listOf("Heat", "Alien", "Dark City"), titles())
        assertTrue(library.moveInCollection(picks.id, dark, -1))
        assertEquals(listOf("Heat", "Dark City", "Alien"), titles())
        assertTrue(library.moveInCollection(picks.id, dark, -5), "kept inside the list")
        assertEquals(listOf("Dark City", "Heat", "Alien"), titles())
        assertFalse(library.moveInCollection(picks.id, dark, -1), "already first")
        assertTrue(library.moveInCollection(picks.id, dark, 1))
        assertEquals(listOf("Heat", "Dark City", "Alien"), titles())
        // A work added afterwards is last, whatever was arranged.
        clock -= 10_000
        val (extra) = films("Brazil (1985)")
        library.addToCollection(picks.id, extra)
        assertEquals("Brazil", titles().last())
        assertEquals(setOf(picks.id), library.collectionsHolding(extra))
    }

    @Test
    fun aSmartCollectionKeepsAViewAndGainsWhatMatches() = runTest {
        films("Heat (1995)", "Alien (1979)")
        val view = LibraryView(sort = LibrarySort.YEAR, descending = false, decades = setOf(1990), watched = setOf(WatchedFilter.UNWATCHED))
        val rule = SmartRule.Saved(view, base = MediaKind.MOVIE)
        val smart = library.createSmartCollection("Nineties to see", rule)
        assertEquals(listOf("Heat"), library.collectionEntries(smart).map { it.item.title })
        // A film that fits arrives without the collection being touched.
        films("Casino (1995)")
        assertEquals(listOf("Casino", "Heat"), library.collectionEntries(smart).map { it.item.title }.sorted())
        assertEquals(rule, (library.userCollections().single() as MediaCollection.Smart).rule, "what is stored reads back as it was")
        // Edited: the rule is the new one, the name is as it was.
        assertTrue(library.setSmartRule(smart.id, rule.copy(view = view.copy(decades = setOf(1970)))))
        assertEquals(listOf("Alien"), library.collectionEntries(library.userCollection(smart.id)!!).map { it.item.title })
        assertEquals("Nineties to see", library.userCollection(smart.id)!!.name)
        // A manual collection takes no rule.
        val manual = library.createCollection("Manual")
        assertFalse(library.setSmartRule(manual.id, rule))
        assertFalse(library.addToCollection(smart.id, MediaId("x")), "a smart collection holds no list")
    }

    @Test
    fun aViewKeepsItsPlaceAndKindThroughTheText() {
        val rule = SmartRule.Saved(
            LibraryView(sort = LibrarySort.RATING, genres = setOf("Sci-Fi; Fantasy"), hdr = true, resolutions = setOf(Resolution.UHD), favorites = true),
            LibraryScope.OfSource(SourceId("jellyfin:a|b"), section = "lib=1", folder = "Films/x;y"),
            MediaKind.SHOW,
        )
        assertEquals(rule, SmartRule.decode(rule.encode()))
        assertTrue(rule.encode().startsWith(SmartRule.PREFIX))
        val whole = SmartRule.Saved(LibraryView(sort = LibrarySort.PLAYED, kind = MediaKind.MOVIE))
        assertEquals(whole, SmartRule.decode(whole.encode()))
    }

    @Test
    fun textStoredByAnEarlierVersionStillOpensAsAQuery() = runTest {
        films("Heat (1995)", "Alien (1979)")
        // What version 0.9.0-beta.3 wrote: the query, with nothing in front.
        val old = library.createCollection("Unwatched", smartQuery = "movies I haven't watched")
        assertEquals(SmartRule.Search("movies I haven't watched"), (old as MediaCollection.Smart).rule)
        assertEquals(2, library.collectionEntries(old).size)
        library.setWatched(library.movies().first { it.item.title == "Heat" }.item.id, true)
        assertEquals(listOf("Alien"), library.collectionEntries(old).map { it.item.title })
        assertEquals(listOf("Alien"), library.smartWorks(old.rule).map { it.entry.item.title })
        // Even text that begins like a view's prefix but is not one reads as a search.
        assertEquals(SmartRule.Search("view"), SmartRule.decode("view"))
    }

    @Test
    fun summariesCountWhatThereIsAndShowArtwork() = runTest {
        val (heat, alien) = films("Heat (1995)", "Alien (1979)")
        val picks = library.createCollection("Picks")
        library.addToCollection(picks.id, heat)
        library.addToCollection(picks.id, alien)
        library.createSmartCollection("Old", SmartRule.Saved(LibraryView(decades = setOf(1970))))
        val summaries = library.collectionSummaries().associateBy { it.collection.name }
        assertEquals(2, summaries.getValue("Picks").count)
        assertEquals(1, summaries.getValue("Old").count)
        assertEquals(0, library.collectionSummaries().first { it.collection.name == "Old" }.covers.size, "no artwork: the page draws the title")
    }
}
