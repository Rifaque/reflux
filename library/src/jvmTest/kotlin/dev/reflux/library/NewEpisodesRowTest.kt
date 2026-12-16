package dev.reflux.library

import dev.reflux.core.model.CalendarDate
import dev.reflux.core.model.Episode
import dev.reflux.core.model.MediaId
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

/** HOME-12, D-72, B-210: Latest is works (a show once); New Episodes is episodes, each its own card, several to a show. */
class NewEpisodesRowTest {
    private val root: Path = Files.createTempDirectory("reflux-new-episodes")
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

    private fun file(path: String) = root.resolve(path).also { it.parent.createDirectories(); it.writeBytes(ByteArray(8)) }

    private fun dated(itemId: String, date: CalendarDate?) = library.queries.upsertMetadata(
        itemId, "test:$itemId", null, null, null, null, null, "", null, date?.toString(), null, null, "", null, null, 1.0, clock, null, null, "",
    )

    private fun daysAgo(days: Int): CalendarDate = Library.dateOf(clock - days * 86_400_000L)
    private fun id(title: String) = (library.movies() + library.shows()).single { it.item.title == title }.item.id
    private fun episodes(show: String) = library.showDetail(id(show))!!.seasons.flatMap { it.episodes }.map { it.item as Episode }.sortedBy { it.episodeNumber }
    private fun started(show: String) = library.shows().single { it.item.title == show }.started

    @Test
    fun oneShowWithThreeNewEpisodesIsOneLatestEntryAndThreeNewEpisodesCards() = runTest {
        for (e in 1..5) file("Vision Quest/Season 1/Vision.Quest.S01E0$e.mkv")
        for (e in 1..2) file("Other Show/Season 1/Other.Show.S01E0$e.mkv")
        for (n in 1..3) file("Film $n (2000).mkv")
        library.scan(source)
        val vq = episodes("Vision Quest")
        dated(vq[0].id.value, daysAgo(120)) // watched long ago: the show is started
        dated(vq[1].id.value, daysAgo(6))
        dated(vq[2].id.value, daysAgo(4))
        dated(vq[3].id.value, daysAgo(2))
        dated(vq[4].id.value, daysAgo(40)) // too old for New Episodes
        library.setWatched(vq[0].id, true)
        val other = episodes("Other Show")
        dated(other[0].id.value, daysAgo(200))
        dated(other[1].id.value, daysAgo(1))
        library.setWatched(other[0].id, true)
        library.movies().forEachIndexed { index, film -> dated(film.item.id.value, daysAgo(index + 3)) }
        assertTrue(started("Vision Quest") && started("Other Show"))

        val feed = library.home()
        val latest = feed.rows.single { it.id == "latest" }.entries
        assertEquals(1, latest.count { it.item.id == id("Vision Quest") }, "a show is one entry in Latest however many of its episodes qualify")
        assertTrue(latest.none { it.item is Episode }, "Latest is at the level of works")

        val row = feed.rows.single { it.id == "episodes" }.entries
        assertTrue(row.all { it.item is Episode }, "New Episodes is episodes")
        assertEquals(setOf(vq[1].id, vq[2].id, vq[3].id), row.filter { (it.item as Episode).showId == id("Vision Quest") }.map { it.item.id }.toSet(), "the three, not the old one or the watched one")
        assertEquals(4, row.size, "and the other show's one")
        assertEquals(listOf(other[1].id, vq[3].id, vq[2].id, vq[1].id), row.map { it.item.id }, "newest first")
    }

    @Test
    fun onlyReleasedUnwatchedEpisodesOfStartedShowsInTheWindowCount() = runTest {
        for (e in 1..4) file("Started/Season 1/Started.S01E0$e.mkv")
        for (e in 1..2) file("Unstarted/Season 1/Unstarted.S01E0$e.mkv")
        library.scan(source)
        val s = episodes("Started")
        dated(s[0].id.value, daysAgo(90)); library.setWatched(s[0].id, true)
        dated(s[1].id.value, daysAgo(3))
        dated(s[2].id.value, daysAgo(2)); library.setWatched(s[2].id, true) // seen already
        dated(s[3].id.value, CalendarDate(Library.dateOf(clock).year + 1, 1, 1)) // still to come
        val u = episodes("Unstarted")
        u.forEach { dated(it.id.value, daysAgo(1)) }
        val startedIds = library.shows().filter { it.started }.map { it.item.id }.toSet()
        assertEquals(listOf(s[1].id), library.newEpisodeCards(startedIds, 20).map { it.item.id })
        assertEquals(emptyList(), library.newEpisodeCards(emptySet(), 20))
        // Time moves on: after the window it leaves.
        clock += 15 * 86_400_000L
        assertEquals(emptyList(), library.newEpisodeCards(startedIds, 20))
    }

    @Test
    fun aSingleNewEpisodeIsNotARowByItself() = runTest {
        for (e in 1..2) file("Solo/Season 1/Solo.S01E0$e.mkv")
        library.scan(source)
        val s = episodes("Solo")
        dated(s[0].id.value, daysAgo(90)); library.setWatched(s[0].id, true)
        dated(s[1].id.value, daysAgo(1))
        assertTrue(library.home().rows.none { it.id == "episodes" }, "the row's minimum is two episodes")
    }

    @Test
    fun hiddenNewEpisodesIsNeverDrawnAndTheDataStays() = runTest {
        for (e in 1..4) file("Show/Season 1/Show.S01E0$e.mkv")
        library.scan(source)
        val s = episodes("Show")
        dated(s[0].id.value, daysAgo(90)); library.setWatched(s[0].id, true)
        dated(s[1].id.value, daysAgo(3)); dated(s[2].id.value, daysAgo(2)); dated(s[3].id.value, daysAgo(1))
        assertTrue(library.home().rows.any { it.id == "episodes" })
        val hidden = HomeLayout.DEFAULT.toggled(HomeSection.NEW_EPISODES)
        assertTrue(library.home(layout = hidden).rows.none { it.id == "episodes" })
        assertTrue(library.home(layout = hidden.toggled(HomeSection.NEW_EPISODES)).rows.any { it.id == "episodes" }, "shown again, the same row")
        assertEquals(3, library.newEpisodeCards(setOf(id("Show")), 20).size)
    }
}
