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

    private fun titles(row: String) = library.home().rows.firstOrNull { it.id == row }?.entries.orEmpty().map { it.item.title }

    @Test
    fun withoutRepeatsTheFirstRowKeepsATitle() = runTest {
        films("Heat (1995)", "Alien (1979)", "Ronin (1998)", "The Thing (1982)", "The Thing (2011)", "Speed (1994)")
        val works = library.movies().associateBy { it.item.title + (it.item as dev.reflux.core.model.Movie).year }
        library.setFavorite(works.getValue("Heat1995").item.id, true)
        library.setFavorite(works.getValue("The Thing1982").item.id, true)
        library.progress(works.getValue("Alien1979").item.id, 1_000_000, 6_000_000)
        library.setProfileSetting(HomeLayout.KEY, HomeLayout.DEFAULT.moved(HomeSection.FAVORITES, -100).encode())
        val before = library.home().rows
        assertTrue(before.count { row -> row.entries.any { it.item.title == "Heat" } } > 1, "$before")

        library.setHomeChoices(HomeChoices(noRepeats = true))
        assertEquals(HomeChoices(noRepeats = true), library.homeChoices(), "it is kept")
        assertEquals(listOf("Alien"), titles("continue"))
        assertEquals(setOf("Heat", "The Thing"), titles("favorites").toSet())
        val shown = library.home().rows.flatMap { it.entries }.map { it.item.id }
        assertEquals(shown.distinct(), shown, "no title twice")
        assertEquals(library.movies().map { it.item.id }.toSet(), shown.toSet(), "and every title still somewhere")
        assertTrue(works.getValue("The Thing2011").item.id in shown, "another film of the same name is another film")
        assertEquals(library.home(), library.home(), "the same each time")

        // The order of the rows says which comes first.
        val moviesFirst = HomeLayout.DEFAULT.moved(HomeSection.MOVIES, -100)
        library.setProfileSetting(HomeLayout.KEY, moviesFirst.encode())
        assertEquals(6, titles("movies").size)
        assertEquals(emptyList(), titles("favorites"), "all of them are above")
        assertEquals(listOf("Alien"), titles("continue"), "what was begun stays whole, wherever it is")
        assertEquals(2, library.favorites().size, "nothing but Home changed")

        library.setHomeChoices(HomeChoices.NONE)
        library.setProfileSetting(HomeLayout.KEY, HomeLayout.DEFAULT.moved(HomeSection.FAVORITES, -100).encode())
        assertEquals(before, library.home().rows, "switched off, Home is as it was")
    }

    @Test
    fun aRowIsFilledFromWhatIsFurtherBackAndACollectionIsWhole() = runTest {
        films(*Array(12) { "Film ${'A' + it} (2001)" })
        val works = library.movies().map { it.item.id }
        val picks = library.createCollection("Picks")
        works.take(3).forEach { library.addToCollection(picks.id, it) }
        works.take(4).forEach { library.setFavorite(it, true) }
        val layout = HomeLayout.DEFAULT.moved(HomeSection.FAVORITES, -100)
        library.setProfileSetting(HomeLayout.KEY, layout.encode())
        library.setHomeChoices(HomeChoices(noRepeats = true).with(ChosenRow.collection(picks.id, null), layout))
        val rows = library.home(rowLimit = 5).rows.associate { row -> row.id to row.entries.map { it.item.id } }
        assertEquals(works.take(3).toSet(), rows.getValue(ChosenRow.collection(picks.id, null).key).toSet())
        val others = rows - "favorites" - ChosenRow.collection(picks.id, null).key
        assertTrue(others.values.first().size == 5, "still full: $rows")
        assertTrue(others.values.flatten().none { it in works.take(4) })
    }

    @Test
    fun anEpisodeCountsAsItsShow() {
        val id = dev.reflux.core.model.MediaId("show")
        fun entry(item: dev.reflux.core.model.MediaItem) = LibraryEntry(item, emptyMap(), null, dev.reflux.core.model.Availability.entries.first(), favorite = false)
        val show = entry(dev.reflux.core.model.Show(id, "Severance", 2022))
        val episodes = (1..2).map { entry(dev.reflux.core.model.Episode(dev.reflux.core.model.MediaId("e$it"), id, dev.reflux.core.model.MediaId("s1"), 1, it)) }
        val rows = HomeRules.withoutRepeats(listOf(HomeRow("episodes", "New Episodes", episodes), HomeRow("shows", "TV Shows", listOf(show))), 20)
        assertEquals(listOf("episodes"), rows.map { it.id })
        assertEquals(episodes, rows.single().entries, "two episodes of one show are both there")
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

    /** B-350: genres are in the profile's order; one that is off is not shown and keeps its place, and a new one comes after them. */
    @Test
    fun genresAreInTheProfilesOrderAndOneThatIsOffKeepsItsPlace() {
        val shown = listOf("Comedy", "Drama", "Horror")
        var choices = HomeChoices.NONE.genresArranged(listOf("Horror", "Comedy", "Drama"))
        assertEquals(listOf("Horror", "Comedy", "Drama"), choices.genresInOrder(shown) { it })
        choices = choices.genre("Comedy", shown = false, automatic = true).genresArranged(listOf("Drama", "Horror"))
        assertEquals(listOf("Drama", "Horror"), choices.genresInOrder(shown.filter { choices.showsGenre(it, true) }) { it })
        choices = HomeChoices.decode(choices.encode()).genre("Comedy", shown = true, automatic = true)
        assertEquals(listOf("Drama", "Comedy", "Horror"), choices.genresInOrder(shown) { it }, "back where it was")
        assertEquals(listOf("Drama", "Comedy", "Horror", "Noir"), choices.genresInOrder(listOf("Noir") + shown) { it })
        assertTrue(!choices.isDefault)
    }

    /** B-349: Home put in an order at once, its sections and its chosen rows together; what is not named keeps its place. */
    @Test
    fun rowsArePutInAnOrderAtOnce() {
        val row = ChosenRow.collection("picks", null)
        val start = HomeChoices.NONE.with(row, HomeLayout.DEFAULT)
        val keys = start.arrangement(HomeLayout.DEFAULT).map { it.key }
        val wanted = listOf(row.key) + (keys - row.key).reversed()
        val (layout, choices) = start.arranged(HomeLayout.DEFAULT, wanted)
        assertEquals(wanted, choices.arrangement(layout).map { it.key })
        val (some, _) = start.arranged(HomeLayout.DEFAULT, listOf(keys[2], keys[0]))
        assertEquals(listOf(keys[2], keys[1], keys[0]), some.order.take(3).map { it.key })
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
