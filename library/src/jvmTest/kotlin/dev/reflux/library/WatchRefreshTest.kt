package dev.reflux.library

import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.DisplayCapabilities
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.SubtitleFormat
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoDecoderSupport
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.CopyUserState
import dev.reflux.core.source.MediaSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.SourceUnavailableException
import dev.reflux.core.source.SourceUserState
import dev.reflux.core.source.WatchStateSyncSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A server that keeps watch state, as other devices change it. */
private class SharedServer : CatalogSource, WatchStateSyncSource {
    val states = linkedMapOf<String, SourceUserState>()
    var reads = 0
    var asked = 0
    var answers: suspend () -> Unit = {}
    val told = mutableListOf<String>()

    override val descriptor = SourceDescriptor(
        StableIds.sourceId("server", "shared"), "server", "shared", SourceLocality.LOCAL_NETWORK,
        setOf(SourceCapability.PROVIDES_CATALOG, SourceCapability.WATCH_STATE_SYNC),
    )

    fun path(id: String) = "items/$id/sources/$id"
    fun elsewhere(id: String, positionMs: Long, at: Long, played: Boolean = false) {
        states[path(id)] = SourceUserState(played, positionMs, 1, at, favorite = false)
    }

    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("https://media.example/$path")
    override fun catalog(): Flow<CatalogEntry> = flow {
        reads++
        for (id in listOf("a", "b")) {
            emit(
                CatalogEntry(
                    identity = ParsedMedia(ParsedKind.MOVIE, "Film $id", 2000),
                    versions = listOf(CatalogVersion(path(id), 1, 1, StreamInfo(Container.MATROSKA, VideoStream(VideoCodec.H264, 1920, 1080, 8), durationMs = 7_200_000))),
                    userState = states[path(id)] ?: SourceUserState(false, 0, 0, null, false),
                ),
            )
        }
    }

    override suspend fun reportProgress(path: String, positionMs: Long, paused: Boolean) { told += "progress $path $positionMs" }
    override suspend fun reportStopped(path: String, positionMs: Long) { told += "position $path $positionMs" }
    override suspend fun setPlayed(path: String, played: Boolean) { told += "played $path $played" }
    override suspend fun recentUserStates(): List<CopyUserState> {
        asked++
        answers()
        return states.map { (path, state) -> CopyUserState(path, state) }.sortedByDescending { it.state.lastPlayedAtEpochMs }
    }

    override suspend fun userState(path: String): SourceUserState? {
        asked++
        answers()
        return states[path]
    }
}

/** What was watched on another device, known without the whole source being read again (B2-004). */
@OptIn(ExperimentalCoroutinesApi::class)
class WatchRefreshTest {
    private var clock = 1_790_000_000_000L
    private val library = Library(testDatabase()) { clock }
    private val server = SharedServer()
    private val registry = SourceRegistry(emptyMap()).apply { register(server) }
    private val pipeline = LibraryPipeline(library, registry)
    private val sources: (SourceId) -> MediaSource? = registry::resolve
    private val device = DeviceCapabilities(
        videoDecoders = listOf(VideoDecoderSupport(VideoCodec.H264, 3840, 2160, 8, hardware = true)), audioDecoders = AudioCodec.entries.toSet(),
        display = DisplayCapabilities(3840, 2160), containers = Container.entries.toSet(), subtitleFormats = SubtitleFormat.entries.toSet(),
    )

    init {
        library.addSource(server, "shared")
    }

    private fun film(id: String): MediaId = library.movies().single { it.item.title == "Film $id" }.item.id
    private fun position(id: String) = library.watchState(film(id))?.positionMs ?: 0

    @Test
    fun aRunningRefluxHasWhatAnotherDeviceWatched() = runTest {
        pipeline.refresh()
        val watching = pipeline.watch(backgroundScope)
        var changes = 0
        backgroundScope.launch { library.changes().collect { changes++ } }
        runCurrent()
        val reads = server.reads
        val before = changes
        clock += 60_000
        server.elsewhere("a", 1_800_000, clock)
        advanceTimeBy(31_000)
        runCurrent()
        assertEquals(1_800_000, position("a"))
        assertEquals(reads, server.reads, "the server's library was not read again for it")
        assertTrue(changes > before, "and pages are told")
        assertTrue(library.continueWatching().any { it.item.id == film("a") })
        // Nothing new: asked, and nothing told to anyone.
        val settled = changes
        advanceTimeBy(91_000)
        runCurrent()
        assertEquals(settled, changes)
        assertEquals(emptyList(), server.told)
        watching.cancel()
    }

    @Test
    fun aWorkIsContinuedWhereAnotherDeviceLeftIt() = runTest {
        pipeline.refresh()
        clock += 60_000
        server.elsewhere("a", 1_800_000, clock)
        val plan = assertNotNull(library.planPlayback(film("a"), device, sources))
        assertEquals(1_800_000, plan.resume.positionMs)
        assertEquals(0, assertNotNull(library.planPlayback(film("a"), device, sources, resume = false)).resume.positionMs ?: 0, "from the start is from the start")
    }

    @Test
    fun whatIsNewerHereIsKeptAndTheServerIsTold() = runTest {
        pipeline.refresh()
        server.elsewhere("a", 1_800_000, clock + 1)
        clock += 60_000
        library.refreshWatchState(server)
        clock += 60_000
        library.stopped(film("a"), 3_000_000, 7_200_000)
        library.refreshWatchState(server)
        assertEquals(3_000_000, position("a"))
        assertEquals(listOf("position ${server.path("a")} 3000000"), server.told)
        // An old record read again changes nothing.
        library.refreshWatchState(server)
        assertEquals(3_000_000, position("a"))
    }

    @Test
    fun aServerThatDoesNotAnswerIsNotWaitedFor() = runTest {
        pipeline.refresh()
        library.progress(film("a"), 900_000, 7_200_000)
        server.answers = { awaitCancellation() }
        val started = testScheduler.currentTime
        assertEquals(900_000, assertNotNull(library.planPlayback(film("a"), device, sources)).resume.positionMs)
        assertTrue(testScheduler.currentTime - started <= 2_000)
        server.answers = { throw SourceUnavailableException(server.descriptor.id) }
        assertEquals(900_000, assertNotNull(library.planPlayback(film("a"), device, sources)).resume.positionMs)
    }

    @Test
    fun anotherProfilesRecordIsNotThisViewers() = runTest {
        pipeline.refresh()
        val owner = library.activeProfile()
        val other = library.createProfile("Sam")
        library.switchProfile(other)
        clock += 60_000
        server.elsewhere("a", 1_800_000, clock)
        val asked = server.asked
        library.planPlayback(film("a"), device, sources)
        assertEquals(asked, server.asked, "the account is not this profile's to ask with")
        library.refreshWatchState(server)
        assertNull(library.watchState(film("a"), other))
        assertEquals(1_800_000, library.watchState(film("a"), owner)?.positionMs)
    }

    @Test
    fun whatTheViewerClearedStaysCleared() = runTest {
        server.elsewhere("a", 1_800_000, clock)
        pipeline.refresh()
        assertEquals(1_800_000, position("a"))
        clock += 60_000
        library.clearWatchHistory(library.activeProfile())
        library.refreshWatchState(server)
        assertNull(library.watchState(film("a"))?.takeIf { it.positionMs > 0 })
    }

    @Test
    fun aRecordOfSomethingTheLibraryDoesNotHaveIsPassedOver() = runTest {
        pipeline.refresh()
        server.elsewhere("z", 1_800_000, clock + 1)
        server.elsewhere("b", 600_000, clock + 2)
        library.refreshWatchState(server)
        assertEquals(600_000, position("b"))
    }
}
