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
 * HOME-02's row of Recently Added and its window (AC-HOME-02-5, AC-HOME-02-6): a work is in the row only within seven days of
 * its date added, and is gone after them; a missing, zero or future date never makes it eligible. The date is D-23's, unchanged:
 * a server's own date, a file's earliest time in a folder, a show's newest episode; a date that cannot be so is no date
 * (first seen orders such a work, never makes it recent). Seven days are inclusive: a work added exactly seven days ago is in.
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

    @Test
    fun exactlySevenDaysOldIsInAndJustOlderIsOut() = runTest {
        read(DatedServer(listOf(
            film("Yesterday", NOW - 1 * DAY),
            film("Seven", NOW - 7 * DAY),
            film("SevenAndAMinute", NOW - 7 * DAY - MINUTE),
            film("Month", NOW - 30 * DAY),
        )))
        assertEquals(listOf("Yesterday", "Seven"), recent(), "newest first, the seventh day included, nothing older")
    }

    @Test
    fun aWorkLeavesTheRowWhenItsSevenDaysAreOver() = runTest {
        read(DatedServer(listOf(film("Two", NOW - 2 * DAY), film("Six", NOW - 6 * DAY), film("Old", NOW - 40 * DAY))))
        assertEquals(listOf("Two", "Six"), recent())
        clock += DAY + MINUTE // Six is now seven days and a minute old.
        assertEquals(listOf("Two"), recent())
        clock += 6 * DAY
        assertNull(recentRow(), "nothing in its window: no row, and no empty row in its place")
    }

    @Test
    fun eachKindOfDateAddedIsReadAsD23Says() = runTest {
        val server = DatedServer(listOf(
            film("Server recent", NOW - 3 * DAY),
            film("Server old", NOW - 20 * DAY),
            // A show is as new as its newest episode.
            episode("Show with a new episode", 1, NOW - 60 * DAY), episode("Show with a new episode", 2, NOW - 2 * DAY),
            episode("Show with old episodes", 1, NOW - 60 * DAY), episode("Show with old episodes", 2, NOW - 30 * DAY),
            // No date, a zero date and a future one are no date: never eligible, however recently they were first seen.
            film("Unsaid", null), film("Zero", 0), film("Ahead", NOW + 3 * DAY),
        ))
        read(server)
        // A folder's file has its earliest time.
        val folder = DatedFolder(listOf(SourceFile("Folder recent (2001).mkv", 1, NOW - 4 * DAY), SourceFile("Folder old (2002).mkv", 1, NOW - 15 * DAY)))
        library.addSource(folder, "test")
        library.scan(folder)
        assertEquals(listOf("Show with a new episode", "Server recent", "Folder recent"), recent())
        // AC-HOME-02-4: a work without a usable date never stands before one that has one. Since B-224 it is not in the row at
        // all, which is the strongest form of it: every work in the row has a date, and they are newest first.
        assertTrue(listOf("Unsaid", "Zero", "Ahead").none { it in recent() }, "the undated are not in the row: ${recent()}")
    }

    @Test
    fun aWindowWithOnlyOneWorkShowsThatOne() = runTest {
        read(DatedServer(listOf(film("Only", NOW - 5 * DAY)) + (1..12).map { film("Old $it", NOW - (20 + it) * DAY) }))
        assertEquals(listOf("Only"), recent())
    }

    @Test
    fun aLibraryWithNothingInTheWindowHasNoRow() = runTest {
        read(DatedServer((1..12).map { film("Old $it", NOW - (8 + it) * DAY) }))
        assertNull(recentRow())
        assertTrue(library.home().rows.all { it.entries.isNotEmpty() }, "no empty row stands in its place")
    }
}
