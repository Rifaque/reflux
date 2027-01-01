package dev.reflux.library

import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.FileEnumeratingSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceFile
import dev.reflux.core.source.SourceLocality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val DAY = 86_400_000L
private const val MINUTE = 60_000L
private const val NOW = 1_790_000_000_000L

private class DatedServer(var entries: List<CatalogEntry>) : CatalogSource {
    override val descriptor = SourceDescriptor(StableIds.sourceId("test", "dated"), "test", "Server", SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG))
    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("test://$path")
    override fun catalog(): Flow<CatalogEntry> = entries.asFlow()
}

private class DatedFolder(var files: List<SourceFile>) : FileEnumeratingSource {
    override val descriptor = SourceDescriptor(StableIds.sourceId("folder", "dated"), "folder", "Folder", SourceLocality.DEVICE, setOf(SourceCapability.ENUMERATE_FILES))
    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("test://$path")
    override fun files() = files.asFlow()
}

private fun stream() = StreamInfo(Container.MATROSKA, VideoStream(VideoCodec.H264, height = 1080))

private fun film(title: String, added: Long?) =
    CatalogEntry(ParsedMedia(ParsedKind.MOVIE, title, 2000), listOf(CatalogVersion("films/$title", 1, 1, stream())), addedAtEpochMs = added)

private fun episode(show: String, number: Int, added: Long?) =
    CatalogEntry(ParsedMedia(ParsedKind.EPISODE, show, 2008, season = 1, episode = number), listOf(CatalogVersion("tv/$show/$number", 1, 1, stream())), addedAtEpochMs = added)

/**
 * HOME-13's row of Recently Added (AC-HOME-13-1 to -3): every work within seven days of its date added, however many; where
 * those are fewer than the row has room for, the newest before them until it is full (eight, where nothing says how wide it is); newest first, none twice. A missing, zero or
 * future date never makes a work eligible. The date is D-23's, unchanged: a server's own date, a file's earliest time in a
 * folder, a show's newest episode.
 */
class RecentlyAddedWindowTest {
    private var clock = NOW
    private val library = Library(testDatabase()) { clock }

    private suspend fun read(server: DatedServer) {
        if (library.source(server.descriptor.id) == null) library.addSource(server, "test")
        assertEquals(ScanReport.Status.COMPLETED, library.scan(server).status)
    }

    private fun recentRow() = library.home().rows.firstOrNull { it.id == "recent" }

    private fun recent(): List<String> = recentRow()?.entries.orEmpty().map { it.item.title }

    private fun reason() = recentRow()?.reason.orEmpty()

    /** [count] films added a minute apart, the first the newest, from [from]. */
    private fun films(name: String, count: Int, from: Long) = (1..count).map { film("$name ${"%02d".format(it)}", from - it * MINUTE) }

    private fun names(name: String, range: IntRange) = range.map { "$name ${"%02d".format(it)}" }

    @Test
    fun everyWorkWithinTheWindowIsShownHoweverMany() = runTest {
        read(DatedServer(films("New", 15, NOW) + films("Old", 5, NOW - 30 * DAY)))
        assertEquals(names("New", 1..15), recent(), "all fifteen, and nothing older")
        assertEquals("Added to your library in the last 7 days, newest first", reason())
    }

    @Test
    fun sixtyWithinTheWindowAreAllShownPastTheOtherRowsLimit() = runTest {
        read(DatedServer(films("New", 60, NOW) + films("Old", 5, NOW - 30 * DAY)))
        assertEquals(names("New", 1..60), recent())
        assertTrue(library.home().rows.filter { it.id != "recent" }.all { it.entries.size <= 20 })
    }

    @Test
    fun recentWorksShownByOtherRowsStayInIt() = runTest {
        read(DatedServer(films("New", 10, NOW) + films("Old", 5, NOW - 30 * DAY)))
        val works = library.movies().filter { it.item.title.startsWith("New") }
        // Favorites not yet watched would be their second row as well; they are in this one all the same.
        works.forEach { library.setFavorite(it.item.id, true) }
        assertEquals(names("New", 1..10), recent())
    }

    @Test
    fun fewerThanEightGoOnWithTheNewestBeforeTheWindow() = runTest {
        read(DatedServer(films("Old", 12, NOW - 30 * DAY) + films("New", 2, NOW)))
        assertEquals(names("New", 1..2) + names("Old", 1..6), recent(), "no older one before a recent one")
        assertEquals("Added to your library in the last 7 days, then the newest before them, newest first", reason())
    }

    @Test
    fun aLibraryWithFewerThanEightShowsAllItsDatedWorks() = runTest {
        read(DatedServer(listOf(
            film("A", NOW - 1 * DAY), film("B", NOW - 10 * DAY), film("C", NOW - 20 * DAY), film("D", NOW - 30 * DAY), film("E", NOW - 40 * DAY),
            film("Unsaid", null), film("Zero", 0), film("Ahead", NOW + 3 * DAY),
        )))
        assertEquals(listOf("A", "B", "C", "D", "E"), recent())
    }

    @Test
    fun withNothingInTheWindowTheRowHoldsTheNewestAndSaysSo() = runTest {
        read(DatedServer((1..12).map { film("Old ${"%02d".format(it)}", NOW - (7 + it) * DAY) }))
        assertEquals(names("Old", 1..8), recent())
        assertEquals("The last added to your library, newest first", reason())
    }

    @Test
    fun aLibraryAllFromOneReadingOrWithNoDatesHasNoRow() = runTest {
        read(DatedServer((1..12).map { film("Film $it", NOW - DAY) } + film("Unsaid", null)))
        assertNull(recentRow())
    }

    @Test
    fun theRowIsFilledToWhatFitsAndNeverCutToIt() = runTest {
        for ((fits, new, total) in listOf(
            Triple(8, 3, 8), Triple(8, 8, 8), Triple(8, 12, 12), Triple(12, 5, 12), Triple(12, 12, 12), Triple(12, 15, 15),
            Triple(16, 4, 16), Triple(16, 20, 20), Triple(3, 1, 3), Triple(16, 0, 16),
        )) {
            val library = Library(testDatabase()) { clock }
            val server = DatedServer((1..30).map { film("Old ${"%02d".format(it)}", NOW - (7 + it) * DAY) } + films("New", new, NOW))
            library.addSource(server, "test")
            library.scan(server)
            val row = library.home(fits = RowFits(fits, 2)).rows.first { it.id == "recent" }
            assertEquals(names("New", 1..new) + names("Old", 1..(total - new)), row.entries.map { it.item.title }, "$fits fit, $new new")
            assertEquals(when { new == 0 -> "The last added to your library, newest first"; total > new -> "Added to your library in the last 7 days, then the newest before them, newest first"; else -> "Added to your library in the last 7 days, newest first" }, row.reason)
        }
    }

    @Test
    fun wideCardsAreCountedAsWide() = runTest {
        read(DatedServer(films("Old", 30, NOW - 30 * DAY) + films("New", 2, NOW)))
        library.setHomeChoices(library.homeChoices().cards("recent", true))
        assertEquals(6, library.home(fits = RowFits(12, 6)).rows.first { it.id == "recent" }.entries.size)
    }

    @Test
    fun withoutRepeatsTheRowIsStillFilled() = runTest {
        read(DatedServer(films("Old", 40, NOW - 30 * DAY) + films("New", 6, NOW)))
        // Favorites stand above Recently Added and have two of the new and two of the old.
        library.movies().filter { it.item.title in listOf("New 01", "New 02", "Old 01", "Old 02") }.forEach { library.setFavorite(it.item.id, true) }
        library.setHomeChoices(library.homeChoices().copy(noRepeats = true))
        val rows = library.home(fits = RowFits(12, 6)).rows
        val above = rows.takeWhile { it.id != "recent" }.flatMap { row -> row.entries.map { it.item.title } }.toSet()
        val row = rows.first { it.id == "recent" }.entries.map { it.item.title }
        assertEquals((names("New", 1..6) + names("Old", 1..40)).filter { it !in above }.take(12), row)
    }

    @Test
    fun theWindowsEdgeCountsAsInside() = runTest {
        val old = films("Old", 10, NOW - 30 * DAY)
        read(DatedServer(old + films("New", 7, NOW) + film("Edge", NOW - 7 * DAY) + film("Inside", NOW - 7 * DAY + MINUTE) + film("Outside", NOW - 7 * DAY - MINUTE)))
        // Nine within the window, the one exactly seven days old among them; the one a minute older is not needed to make eight.
        assertEquals(names("New", 1..7) + listOf("Inside", "Edge"), recent())
    }

    @Test
    fun aWorkLeavesTheWindowAndStaysOnlyToMakeEight() = runTest {
        read(DatedServer(films("New", 8, NOW) + film("Six", NOW - 6 * DAY) + films("Old", 3, NOW - 30 * DAY)))
        assertEquals(names("New", 1..8) + "Six", recent())
        clock += DAY + MINUTE // Six is now over seven days old, and eight are still within them.
        assertEquals(names("New", 1..8), recent())
    }

    @Test
    fun equalDatesKeepOneOrder() = runTest {
        val tied = listOf("Delta", "Alpha", "Charlie", "Bravo").map { film(it, NOW - DAY) }
        val server = DatedServer(tied + films("Old", 2, NOW - 30 * DAY))
        read(server)
        val first = recent()
        assertEquals(listOf("Alpha", "Bravo", "Charlie", "Delta", "Old 01", "Old 02"), first, "by title where the dates are one")
        server.entries = server.entries.reversed()
        read(server)
        assertEquals(first, recent())
        assertEquals(first, recent())
    }

    @Test
    fun filmsAndShowsAreTogetherByDateEachOnce() = runTest {
        read(DatedServer(listOf(
            film("Film new", NOW - 3 * DAY),
            // A show is as new as its newest episode, and is one work.
            episode("Show with a new episode", 1, NOW - 60 * DAY), episode("Show with a new episode", 2, NOW - 2 * DAY),
            episode("Show with old episodes", 1, NOW - 60 * DAY), episode("Show with old episodes", 2, NOW - 30 * DAY),
            film("Film old", NOW - 20 * DAY),
        )))
        // A folder's file has its earliest time.
        val folder = DatedFolder(listOf(SourceFile("Folder recent (2001).mkv", 1, NOW - 4 * DAY), SourceFile("Folder old (2002).mkv", 1, NOW - 15 * DAY)))
        library.addSource(folder, "test")
        library.scan(folder)
        assertEquals(listOf("Show with a new episode", "Film new", "Folder recent", "Folder old", "Film old", "Show with old episodes"), recent())
    }
}
