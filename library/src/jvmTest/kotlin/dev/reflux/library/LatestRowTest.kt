package dev.reflux.library

import dev.reflux.core.model.CalendarDate
import dev.reflux.core.model.Episode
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

/** HOME-09: Latest, what was released most recently, by each film's and each episode's own date. */
class LatestRowTest {
    private val root: Path = Files.createTempDirectory("reflux-latest")
    private var clock = 1_790_000_000_000L
    private val library = Library(testDatabase()) { clock }
    private val source = LocalFolderSource(root)
    private val today: CalendarDate get() = Library.dateOf(clock)

    init {
        library.addSource(source, root.toString())
    }

    @AfterTest
    fun cleanUp() {
        root.toFile().deleteRecursively()
    }

    private fun file(path: String) = root.resolve(path).also { it.parent.createDirectories(); it.writeBytes(ByteArray(8)) }

    /** Gives [itemId] [date] as its own metadata's date, as a provider would; null leaves it undated. */
    private fun dated(itemId: String, date: CalendarDate?) = library.queries.upsertMetadata(
        itemId, "test:$itemId", null, null, null, null, null, "", null, date?.toString(), null, null, "", null, null, 1.0, clock, null, null, "",
    )

    private fun daysAgo(days: Int): CalendarDate = Library.dateOf(clock - days * 86_400_000L)

    private fun id(title: String) = (library.movies() + library.shows()).single { it.item.title == title }.item.id.value

    private fun episodes(show: String) = library.showDetail(dev.reflux.core.model.MediaId(id(show)))!!.seasons
        .flatMap { it.episodes }.map { it.item as Episode }

    /** What Latest holds; whether Home shows the row (four works at least) is [HomeRules]' and tested there. */
    private fun latest() = library.latest(20)

    @Test
    fun filmsAndEpisodesByTheirOwnDatesNewestFirstAndNothingUndatedOrToCome() = runTest {
        file("Heat (1995).mkv")
        file("Alien (1979).mkv")
        file("Arrival (2016).mkv")
        file("Dune (2021).mkv")
        for (e in 1..3) file("Old Show/Season 4/Old.Show.S04E0$e.mkv")
        library.scan(source)
        // Added long ago: being in Latest does not depend on the date added (AC-HOME-09-5).
        clock += 400L * 86_400_000L
        dated(id("Heat"), daysAgo(30))
        dated(id("Alien"), daysAgo(3))
        dated(id("Arrival"), null) // no date of its own: left out
        dated(id("Dune"), CalendarDate(today.year + 1, 1, 1)) // still to come: waits
        // The show was first shown years ago; its new episode is dated by itself, the others are old.
        dated(id("Old Show"), CalendarDate(2001, 9, 1))
        val (first, second, third) = episodes("Old Show").sortedBy { it.episodeNumber }
        dated(first.id.value, CalendarDate(2010, 1, 1))
        dated(second.id.value, daysAgo(1))
        dated(third.id.value, null)

        val row = latest()
        // The show once, where its newest episode is (B-210); its older episode does not bring it in a second time.
        assertEquals(listOf(id("Old Show"), id("Alien"), id("Heat")).map { dev.reflux.core.model.MediaId(it) }, row.map { it.item.id })
        assertTrue(row.none { it.item.title == "Arrival" || it.item.title == "Dune" }, "undated and still to come are left out")
        assertTrue(row.none { it.item.id == third.id }, "the show's premiere is never an episode's date")
        assertEquals(row.size, row.map { it.item.id }.distinct().size, "each once")

        // The date to come arrives.
        clock = epochOf(CalendarDate(today.year + 1, 1, 2))
        assertTrue(latest().any { it.item.title == "Dune" })
    }

    /** B-210: several new episodes of one show are one card, the show's, saying how many of them are still to see. */
    @Test
    fun aShowIsInLatestOnceWithItsNewEpisodesCounted() = runTest {
        for (e in 1..6) file("Vision Quest/Season 1/Vision.Quest.S01E0$e.mkv")
        file("Heat (1995).mkv")
        library.scan(source)
        val all = episodes("Vision Quest").sortedBy { it.episodeNumber }
        all.forEachIndexed { index, episode -> dated(episode.id.value, daysAgo(7 - index)) } // E6 newest, yesterday
        dated(id("Heat"), daysAgo(3))
        library.setWatched(all[0].id, true)
        library.setWatched(all[1].id, true)

        val row = latest()
        assertEquals(listOf(id("Vision Quest"), id("Heat")).map { dev.reflux.core.model.MediaId(it) }, row.map { it.item.id }, "the show once, placed by its newest episode")
        assertEquals(4, row.first().newEpisodes, "four of its six new episodes are still to see")
        assertEquals(null, row.last().newEpisodes, "a film carries no count")

        // Every one seen: the show stays, by its episodes' dates, with nothing to count.
        all.forEach { library.setWatched(it.id, true) }
        assertEquals(0, latest().first { it.item.id.value == id("Vision Quest") }.newEpisodes)
    }

    @Test
    fun atMostTwenty() = runTest {
        for (n in 1..25) file("Film $n (2000).mkv")
        library.scan(source)
        library.movies().forEachIndexed { index, film -> dated(film.item.id.value, daysAgo(index + 1)) }
        val row = latest()
        assertEquals(20, row.size)
        assertEquals(library.movies().take(20).map { it.item.id }, row.map { it.item.id }, "newest first")
    }

    private fun epochOf(date: CalendarDate): Long = java.time.LocalDate.of(date.year, date.month, date.day).toEpochDay() * 86_400_000L + 43_200_000L
}
