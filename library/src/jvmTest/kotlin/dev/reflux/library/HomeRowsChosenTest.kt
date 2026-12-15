package dev.reflux.library

import dev.reflux.sources.local.LocalFolderSource
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** HOME-03 and HOME-04: collections and places as rows of Home, single genres, cards, and what an earlier layout keeps. */
class HomeRowsChosenTest {
    private val root: Path = Files.createTempDirectory("reflux-homechosen")
    private val library = Library(testDatabase()) { 1_790_000_000_000L }
    private val source = LocalFolderSource(root)

    init {
        library.addSource(source, root.toString())
    }

    @AfterTest
    fun cleanUp() {
        root.toFile().deleteRecursively()
    }

    private suspend fun films(vararg names: String) {
        names.forEach { root.resolve("$it.mkv").also { file -> file.parent.createDirectories(); file.writeBytes(ByteArray(8)) } }
        library.scan(source)
    }

    private fun ids() = library.home().rows.map { it.id }

    @Test
    fun aProfileThatChoseNothingSeesTheDefaultHome() = runTest {
        films("Heat (1995)", "Alien (1979)")
        val before = library.home().rows
        assertTrue(library.homeChoices().isDefault)
        assertNull(library.profileSetting(HomeChoices.KEY), "nothing is kept for it")
        assertEquals(before, library.home().rows)
    }

    @Test
    fun aCollectionIsAddedMovedFirstAndRemoved() = runTest {
        films("Heat (1995)", "Alien (1979)")
        val picks = library.createCollection("Friday picks")
        library.addToCollection(picks.id, library.movies().first { it.item.title == "Heat" }.item.id)
        val layout = HomeLayout.DEFAULT
        val key = ChosenRow.collection(picks.id, null).key
        library.setHomeChoices(HomeChoices.NONE.with(ChosenRow.collection(picks.id, null), layout))
        assertEquals("movies", ids().takeLast(2).first(), "last, after the section it was put after: ${ids()}")
        assertEquals(key, ids().last())
        val row = library.home().rows.last()
        assertEquals("Friday picks", row.title)
        assertEquals(listOf("Heat"), row.entries.map { it.item.title })
        assertEquals("collection:${picks.id}", row.seeAll)
        // Moved first: up as far as it goes.
        val (movedLayout, moved) = library.homeChoices().moved(layout, key, -100)
        library.setHomeChoices(moved)
        library.setProfileSetting(HomeLayout.KEY, movedLayout.encode())
        assertEquals(key, ids().first())
        // Hidden, and then taken off.
        library.setHomeChoices(library.homeChoices().toggled(key))
        assertTrue(key !in ids())
        library.setHomeChoices(library.homeChoices().toggled(key).without(key))
        assertTrue(key !in ids())
        assertTrue(library.homeChoices().isDefault)
    }

    @Test
    fun anEarlierLayoutKeepsItsOrderWhenARowAppears() = runTest {
        films("Heat (1995)")
        val picks = library.createCollection("Picks")
        library.addToCollection(picks.id, library.movies().single().item.id)
        // What an earlier version stored: no choices, an order of its own.
        val earlier = HomeLayout.DEFAULT.moved(HomeSection.MOVIES, -8).toggled(HomeSection.COLLECTIONS)
        library.setProfileSetting(HomeLayout.KEY, earlier.encode())
        val without = ids()
        library.setHomeChoices(HomeChoices.NONE.with(ChosenRow.collection(picks.id, null), earlier))
        assertEquals(without, ids() - ChosenRow.collection(picks.id, null).key, "the rest is in the order it was")
        assertEquals(earlier, HomeLayout.decode(library.profileSetting(HomeLayout.KEY)))
        // A chosen row is an item of its own: moving it changes where it comes, and leaves the sections in the order they had.
        val row = ChosenRow.collection(picks.id, HomeSection.MOVIES)
        val choices = library.homeChoices().copy(rows = listOf(row))
        val (layout, next) = choices.moved(earlier, row.key, -1)
        assertEquals(earlier.order, layout.order)
        val arranged = next.arrangement(layout).map { it.key }
        assertEquals(arranged.indexOf(row.key) + 1, arranged.indexOf("movies"), "it now comes just before Movies: $arranged")
    }

    @Test
    fun aPlaceIsARowAndAGoneOneIsLeftOut() = runTest {
        films("Heat (1995)", "Alien (1979)")
        val scope = LibraryScope.OfSource(source.descriptor.id)
        library.setHomeChoices(HomeChoices.NONE.with(ChosenRow.place(scope, null), HomeLayout.DEFAULT))
        val row = library.home().rows.last()
        assertEquals(setOf("Heat", "Alien"), row.entries.map { it.item.title }.toSet())
        assertEquals(scope, ChosenRow.place(scope, null).place)
        val gone = LibraryScope.OfSource(dev.reflux.core.model.SourceId("nowhere"))
        library.setHomeChoices(HomeChoices.NONE.with(ChosenRow.place(gone, null), HomeLayout.DEFAULT))
        assertTrue(ids().none { it.startsWith("place:") })
    }

    @Test
    fun cardsAndGenresAreChosenOneByOne() = runTest {
        films("Heat (1995)", "Alien (1979)")
        var choices = HomeChoices.NONE.cards(HomeSection.MOVIES.key, true).cards(HomeSection.CONTINUE.key, false)
        library.setHomeChoices(choices)
        val rows = library.home().rows.associateBy { it.id }
        assertEquals(true, rows.getValue("movies").wide)
        assertTrue(rows.filterKeys { it != "movies" }.values.all { it.wide == null }, "the others are as they were")
        choices = choices.cards(HomeSection.MOVIES.key, null)
        assertNull(choices.cardsOf("movies"))
        // A genre Reflux shows by itself can be switched off; one it does not, on.
        assertTrue(choices.genre("Drama", shown = false, automatic = true).showsGenre("Drama", true).not())
        assertTrue(choices.genre("Noir", shown = true, automatic = false).showsGenre("Noir", false))
        val text = HomeChoices(listOf(ChosenRow.collection("c1", null), ChosenRow.place(LibraryScope.OfSource(dev.reflux.core.model.SourceId("a|b"), "x;y"), HomeSection.SHOWS, ).copy(hidden = true)), setOf("Noir"), setOf("Drama"), setOf("recent"), setOf("continue"))
        assertEquals(text, HomeChoices.decode(text.encode()))
    }

    @Test
    fun twoProfilesKeepTheirOwnRows() = runTest {
        films("Heat (1995)")
        val alex = library.activeProfile()
        val picks = library.createCollection("Picks")
        library.addToCollection(picks.id, library.movies().single().item.id)
        library.setHomeChoices(HomeChoices.NONE.with(ChosenRow.collection(picks.id, null), HomeLayout.DEFAULT))
        val sam = library.createProfile("Sam")
        library.switchProfile(sam)
        assertTrue(library.homeChoices().isDefault)
        assertTrue(ids().none { it.startsWith("collection:") })
        library.setHomeChoices(HomeChoices.NONE.cards("movies", true))
        library.switchProfile(alex)
        assertEquals(ChosenRow.collection(picks.id, null).key, ids().last())
        assertNull(library.home().rows.first { it.id == "movies" }.wide)
        library.switchProfile(sam)
        assertEquals(true, library.home().rows.first { it.id == "movies" }.wide)
        assertTrue(ids().none { it.startsWith("collection:") }, "and Sam still has none of Alex's")
    }
}
