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
private class SharedServer(name: String = "shared", private val height: Int = 1080) : CatalogSource, WatchStateSyncSource {
    val states = linkedMapOf<String, SourceUserState>()
    var reads = 0
    var asked = 0
    var answers: suspend () -> Unit = {}
    val told = mutableListOf<String>()
    var telling: suspend () -> Unit = {}
    var listing: suspend () -> Unit = {}
    var recentFails = false

    override val descriptor = SourceDescriptor(
        StableIds.sourceId("server", name), "server", name, SourceLocality.LOCAL_NETWORK,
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
                    versions = listOf(CatalogVersion(path(id), 1, 1, StreamInfo(Container.MATROSKA, VideoStream(VideoCodec.H264, height * 16 / 9, height, 8), durationMs = 7_200_000))),
                    userState = states[path(id)] ?: SourceUserState(false, 0, 0, null, false),
                ),
            )
        }
        // What was listed is on its way; the rest of a large library is still being read.
        listing()
    }

    override suspend fun reportProgress(path: String, positionMs: Long, paused: Boolean) { told += "progress $path $positionMs" }
    override suspend fun reportStopped(path: String, positionMs: Long) {
        telling()
        told += "position $path $positionMs"
    }
    override suspend fun setPlayed(path: String, played: Boolean) { told += "played $path $played" }
    override suspend fun recentUserStates(): List<CopyUserState> {
        asked++
        answers()
        if (recentFails) throw SourceUnavailableException(descriptor.id)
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

    /** As Android's requests are: blocking, so that cancelling what waits for one does not end it. */
    @Test
    fun aRequestThatCannotBeInterruptedIsNotWaitedForEither() = kotlinx.coroutines.runBlocking {
        pipeline.refresh()
        library.progress(film("a"), 900_000, 7_200_000)
        server.answers = { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { Thread.sleep(6_000) } }
        val began = System.nanoTime()
        assertEquals(900_000, assertNotNull(library.planPlayback(film("a"), device, sources)).resume.positionMs)
        val took = (System.nanoTime() - began) / 1_000_000
        assertTrue(took < 4_000, "held up for $took ms")
    }

    /** What a server has not heard of is not told it while a viewer waits for Play. */
    @Test
    fun whatTheServerMustBeToldDoesNotHoldUpPlay() = runTest {
        pipeline.refresh()
        server.elsewhere("a", 1_800_000, clock + 1)
        clock += 60_000
        library.refreshWatchState(server)
        clock += 60_000
        library.stopped(film("a"), 3_000_000, 7_200_000)
        server.telling = { kotlinx.coroutines.delay(60_000) }
        val started = testScheduler.currentTime
        assertEquals(3_000_000, assertNotNull(library.planPlayback(film("a"), device, sources)).resume.positionMs)
        assertTrue(testScheduler.currentTime - started <= 2_000, "held up for ${testScheduler.currentTime - started} ms")
        // It is told at the next check.
        server.telling = {}
        library.refreshWatchState(server)
        assertEquals(listOf("position ${server.path("a")} 3000000"), server.told)
    }

    /** A scan that listed the film before it was watched here, and writes after that was settled, is behind. */
    @Test
    fun aScanThatBeganEarlierDoesNotUndoWhatWasSettledMeanwhile() = runTest {
        server.elsewhere("a", 600_000, clock - 60_000)
        pipeline.refresh()
        assertEquals(600_000, position("a"))
        clock += 60_000
        server.elsewhere("a", 660_000, clock)
        val rest = kotlinx.coroutines.CompletableDeferred<Unit>()
        server.listing = { rest.await() }
        val scanning = launch { pipeline.refresh() }
        runCurrent()
        // Listed, not written. The viewer watches on here, the server hears of it, and a check finds the two agreed.
        clock += 60_000
        library.stopped(film("a"), 3_000_000, 7_200_000)
        server.elsewhere("a", 3_000_000, clock)
        clock += 1_000
        library.refreshWatchState(server)
        clock += 1_000
        rest.complete(Unit)
        scanning.join()
        assertEquals(3_000_000, position("a"), "the scan's older answer was not taken for news")
        // The next whole scan is heard as ever.
        clock += 60_000
        server.listing = {}
        server.elsewhere("a", 3_600_000, clock)
        clock += 1_000
        pipeline.refresh()
        assertEquals(3_600_000, position("a"))
    }

    /** The same for a film finished here: it does not become unfinished. */
    @Test
    fun aScanThatBeganEarlierDoesNotUnfinishAFilm() = runTest {
        server.elsewhere("a", 600_000, clock - 60_000)
        pipeline.refresh()
        clock += 60_000
        server.elsewhere("a", 7_000_000, clock)
        val rest = kotlinx.coroutines.CompletableDeferred<Unit>()
        server.listing = { rest.await() }
        val scanning = launch { pipeline.refresh() }
        runCurrent()
        clock += 60_000
        library.stopped(film("a"), 7_190_000, 7_200_000)
        server.elsewhere("a", 0, clock, played = true)
        clock += 1_000
        library.refreshWatchState(server)
        clock += 1_000
        rest.complete(Unit)
        scanning.join()
        assertEquals(true, library.watchState(film("a"))?.completed)
    }

    /** What a source was told is heard back once; what another device does later is not taken for it. */
    @Test
    fun whatAnotherDeviceWatchesLaterIsNotTakenForAnEcho() = runTest {
        pipeline.refresh()
        server.elsewhere("a", 0, clock + 1, played = true)
        clock += 60_000
        library.refreshWatchState(server)
        assertEquals(true, library.watchState(film("a"))?.completed)
        // Marked unwatched here, and the server told; its record of that is undated, and not among what was watched last.
        clock += 60_000
        library.setWatched(film("a"), false)
        library.refreshWatchState(server)
        assertEquals(listOf("played ${server.path("a")} false"), server.told)
        server.states.remove(server.path("a"))
        clock += 60_000
        library.refreshWatchState(server)
        // Another device, half an hour in.
        clock += 60_000
        server.elsewhere("a", 1_800_000, clock)
        clock += 1_000
        pipeline.refresh()
        assertEquals(1_800_000, position("a"))
    }

    /** The server took it and the answer to that was lost: what it then says is still what it was told. */
    @Test
    fun anUpdateWhoseAnswerWasLostIsStillHeardBack() = runTest {
        pipeline.refresh()
        server.elsewhere("a", 600_000, clock + 1)
        clock += 60_000
        library.refreshWatchState(server)
        clock += 60_000
        library.stopped(film("a"), 1_800_000, 7_200_000)
        server.telling = {
            clock += 5_000
            library.stopped(film("a"), 3_000_000, 7_200_000)
            clock += 5_000
            server.elsewhere("a", 1_800_000, clock)
            throw SourceUnavailableException(server.descriptor.id)
        }
        library.refreshWatchState(server)
        server.telling = {}
        clock += 30_000
        library.refreshWatchState(server)
        assertEquals(3_000_000, position("a"))
    }

    /** A server slow to be told: what the viewer does while it is told is not in what it heard. */
    @Test
    fun whatIsWatchedWhileAServerIsToldIsStillToldAfterwards() = runTest {
        pipeline.refresh()
        server.elsewhere("a", 600_000, clock + 1)
        clock += 60_000
        library.refreshWatchState(server)
        clock += 60_000
        library.stopped(film("a"), 1_800_000, 7_200_000)
        server.telling = {
            // Stopped again, further on, as the server is being told of the first.
            clock += 5_000
            library.stopped(film("a"), 3_000_000, 7_200_000)
            clock += 5_000
            server.telling = {}
        }
        library.refreshWatchState(server)
        clock += 30_000
        server.elsewhere("a", 1_800_000, clock - 30_000)
        library.refreshWatchState(server)
        assertEquals(3_000_000, position("a"))
        assertEquals(listOf("position ${server.path("a")} 1800000", "position ${server.path("a")} 3000000"), server.told)
    }

    /** With the server's clock hours ahead, its older answer is dated later than what the viewer did since: it is still older. */
    @Test
    fun anOlderAnswerDatedLaterIsStillOlder() = runTest {
        server.elsewhere("a", 600_000, clock - 60_000)
        pipeline.refresh()
        clock += 60_000
        server.elsewhere("a", 660_000, clock + 3 * 3_600_000)
        val rest = kotlinx.coroutines.CompletableDeferred<Unit>()
        server.listing = { rest.await() }
        val scanning = launch { pipeline.refresh() }
        runCurrent()
        clock += 60_000
        library.stopped(film("a"), 3_000_000, 7_200_000)
        clock += 1_000
        rest.complete(Unit)
        scanning.join()
        assertEquals(3_000_000, position("a"))
    }

    /** What the player has let go is told again, however its playback ended. */
    @Test
    fun aPlaybackThatEndedWithoutAStopKeepsNothingFromTheServer() = runTest {
        pipeline.refresh()
        server.elsewhere("a", 600_000, clock + 1)
        clock += 60_000
        library.refreshWatchState(server)
        clock += 60_000
        SyncingWatchReporter(library, library.versions(film("a")).single().version, null, backgroundScope).progress(film("a"), 900_000, 7_200_000)
        library.refreshWatchState(server)
        assertEquals(emptyList(), server.told)
        library.playbackEnded(film("a"))
        library.refreshWatchState(server)
        assertEquals(listOf("position ${server.path("a")} 900000"), server.told)
    }

    /** A clock set back leaves settling moments in its future: answers are still heard. */
    @Test
    fun aClockThatWasSetBackDoesNotMakeEveryAnswerOld() = runTest {
        server.elsewhere("a", 600_000, clock - 60_000)
        pipeline.refresh()
        clock -= 3_600_000
        server.elsewhere("a", 1_800_000, clock)
        library.refreshWatchState(server)
        assertEquals(1_800_000, position("a"))
    }

    /** The server's clock hours from this device's, either way: what is watched there alone is followed, what is watched here last stays. */
    @Test
    fun aServerWhoseClockIsHoursAway() = runTest {
        for (skew in listOf(3 * 3_600_000L, -3 * 3_600_000L)) {
            server.states.clear()
            library.clearWatchHistory(library.activeProfile())
            clock += 4 * 24 * 3_600_000L
            pipeline.refresh()
            server.elsewhere("b", 900_000, clock + skew)
            library.refreshWatchState(server)
            assertEquals(900_000, position("b"), "skew $skew: watched there")
            clock += 600_000
            server.elsewhere("b", 1_800_000, clock + skew)
            library.refreshWatchState(server)
            assertEquals(1_800_000, position("b"), "skew $skew: and on")
            // Watched here, and the server has its own date for the same place.
            clock += 600_000
            library.stopped(film("b"), 3_000_000, 7_200_000)
            server.elsewhere("b", 3_000_000, clock + skew)
            clock += 1_000
            library.refreshWatchState(server)
            assertEquals(3_000_000, position("b"), "skew $skew: here")
            clock += 600_000
            server.elsewhere("b", 4_200_000, clock + skew)
            library.refreshWatchState(server)
            assertEquals(4_200_000, position("b"), "skew $skew: and there again")
        }
    }

    /** The film plays from another copy: its record on the server is told when it stops, not at every check. */
    @Test
    fun aServerIsNotToldAtEveryCheckOfWhatPlaysFromElsewhere() = runTest {
        pipeline.refresh()
        server.elsewhere("a", 600_000, clock + 1)
        clock += 60_000
        library.refreshWatchState(server)
        val reporter = SyncingWatchReporter(library, library.versions(film("a")).single().version, null, backgroundScope)
        repeat(4) { i ->
            clock += 30_000
            reporter.progress(film("a"), 900_000L + i * 30_000, 7_200_000)
            library.refreshWatchState(server)
        }
        assertEquals(emptyList(), server.told)
        clock += 1_000
        reporter.stopped(film("a"), 1_000_000, 7_200_000)
        library.refreshWatchState(server)
        assertEquals(listOf("position ${server.path("a")} 1000000"), server.told)
    }

    /** A server that cannot say what was watched last, and whose library was not read: it is read again all the same. */
    @Test
    fun aServerThatCannotSayWhatWasWatchedIsStillReadAgain() = runTest {
        val reports = mutableListOf<String>()
        val watched = LibraryPipeline(library, registry, report = { what, _ -> reports += what })
        var readable = false
        server.listing = { if (!readable) throw SourceUnavailableException(server.descriptor.id) }
        watched.refresh()
        server.recentFails = true
        val watching = watched.watch(backgroundScope)
        advanceTimeBy(31_000)
        readable = true
        val reads = server.reads
        advanceTimeBy(20 * 60_000)
        runCurrent()
        assertTrue(server.reads > reads, "the library was read again")
        assertEquals(1, reports.count { it.contains("watched") }, "said once, not at every check: $reports")
        watching.cancel()
    }

    /** Away when Reflux last ran and not heard of yet: a copy that is there is played, not one of that source's. */
    @Test
    fun aCopyThatIsThereIsChosenOverOneNotHeardOfSinceItWasAway() = runTest {
        pipeline.refresh()
        val other = SharedServer("other", height = 720)
        registry.register(other)
        library.addSource(other, "other")
        pipeline.refresh()
        library.recordAvailability(server.descriptor.id, Availability.UNAVAILABLE)
        library.forgetUnavailable()
        assertEquals(Availability.UNKNOWN, library.source(server.descriptor.id)?.availability)
        assertEquals(other.descriptor.id, assertNotNull(library.planPlayback(film("a"), device, sources)).version.version.location.sourceId)
        // Pages do not say it is away, and a copy asked for by name is tried.
        val selection = library.selectVersion(film("a"), device)
        assertTrue(selection.ranked.all { it.playable }, "shown as away: ${selection.ranked.map { it.candidate.availability }}")
        val chosen = library.versions(film("a")).single { it.version.location.sourceId == server.descriptor.id }.version.id
        assertEquals(server.descriptor.id, assertNotNull(library.planPlayback(film("a"), device, sources, versionId = chosen)).version.version.location.sourceId)
        library.recordAvailability(server.descriptor.id, Availability.AVAILABLE)
        assertEquals(server.descriptor.id, assertNotNull(library.planPlayback(film("a"), device, sources)).version.version.location.sourceId, "and once heard of, the better copy")
    }

    /** A source there is no way to ask (its connection cannot be read) would be shown as there for good. */
    @Test
    fun aSourceThatCannotBeAskedStaysAway() = runTest {
        pipeline.refresh()
        library.recordAvailability(server.descriptor.id, Availability.UNAVAILABLE)
        library.forgetUnavailable { false }
        assertEquals(Availability.UNAVAILABLE, library.source(server.descriptor.id)?.availability)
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
