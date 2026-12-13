package dev.reflux.library

import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.MediaProber
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.ChangeNotifyingSource
import dev.reflux.core.source.FileEnumeratingSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceFile
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.metadata.RemoteArtwork
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** An in-memory folder-like source. */
private class MemorySource(name: String, private val locality: SourceLocality = SourceLocality.DEVICE) : FileEnumeratingSource, ChangeNotifyingSource {
    val files = mutableListOf<SourceFile>()
    var online = true
    var scans = 0

    /** Waited for by a reading, and by a check, when there is one: a source that takes its time, or never answers. */
    var reading: CompletableDeferred<Unit>? = null
    var checking: CompletableDeferred<Unit>? = null

    /** Thrown by the next check of whether it is there, once: what an adapter, or the library, can throw there. */
    var failsNext: Exception? = null
    val signals = MutableSharedFlow<Unit>(extraBufferCapacity = 16)

    override val descriptor = SourceDescriptor(
        StableIds.sourceId("memory", name), "memory", name, locality,
        setOf(SourceCapability.ENUMERATE_FILES, SourceCapability.CHANGE_NOTIFICATIONS),
    )

    override suspend fun availability(): Availability {
        checking?.await()
        failsNext?.let { failsNext = null; throw it }
        return if (online) Availability.AVAILABLE else Availability.UNAVAILABLE
    }
    override suspend fun playbackTarget(path: String) = PlaybackTarget("memory://$path")
    override fun files(): Flow<SourceFile> {
        scans++
        return flow {
            reading?.await()
            files.toList().forEach { emit(it) }
        }
    }
    override fun changes(): Flow<Unit> = signals

    fun add(path: String) {
        files += SourceFile(path, 100, 1)
    }
}

/** A server that counts how often its catalog is read. */
private class CountedCatalog : CatalogSource {
    var reads = 0
    override val descriptor = SourceDescriptor(StableIds.sourceId("memory", "catalog"), "memory", "Catalog", SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG))
    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("memory://$path")
    override fun catalog(): Flow<CatalogEntry> = flow { reads++ }
}

class LibraryPipelineTest {
    private var clock = 1_790_000_000_000L
    /** Sources are waited for on the test's own clock. */
    private val limits = SourceLimits(timer = EmptyCoroutineContext)
    private val library = Library(testDatabase(), limits) { clock }
    private val source = MemorySource("Media")
    private val registry = SourceRegistry(emptyMap()).apply { register(source) }
    private val provider = FakeMetadataProvider()
    private val probed = mutableListOf<String>()
    private val prefetched = mutableListOf<ArtworkLocator>()
    private val pipeline = LibraryPipeline(
        library, registry,
        prober = MediaProber { target -> probed += target.uri; StreamInfo(durationMs = 1000) },
        // The gate's rest after a failure runs on this test's clock.
        metadata = ProviderGate(provider, spacingMs = 0, clock = { clock }),
        prefetchArtwork = { prefetched += it },
    )

    init {
        library.addSource(source, "memory")
    }

    @Test
    fun anUnreachableMetadataProviderIsAStateNotAFailure() = runTest {
        provider.movie("1", "Heat", 1995)
        source.add("Heat (1995).mkv")
        provider.offline = true
        assertEquals(1, pipeline.refresh().single().added, "the library is built from file names regardless")
        assertEquals(true, pipeline.metadataUnreachable.value)
        assertEquals("Heat", library.movies().single().item.title)

        provider.offline = false
        // Straight away, the provider is left to rest: nothing is asked of it, nothing is lost.
        provider.calls.clear()
        pipeline.refresh()
        assertTrue(provider.calls.isEmpty(), "no storm against a provider that just failed")
        assertEquals("Heat", library.movies().single().item.title)
        clock += 61_000
        pipeline.refresh()
        assertEquals(false, pipeline.metadataUnreachable.value, "the next refresh after its rest picks up where the last one stopped")
        assertEquals("About Heat", library.movies().single().metadata?.overview)
    }

    @Test
    fun refreshRunsTheWholePipeline() = runTest {
        provider.movie("1", "Heat", 1995, artwork = arrayOf(RemoteArtwork(ArtworkKind.POSTER, "https://img/heat.jpg")))
        source.add("Heat (1995).mkv")
        val reports = pipeline.refresh()
        assertEquals(1, reports.single().added)
        assertEquals(listOf("memory://Heat (1995).mkv"), probed)
        assertEquals("About Heat", library.movies().single().metadata?.overview)
        assertEquals(listOf<ArtworkLocator>(ArtworkLocator.Remote("https://img/heat.jpg")), prefetched)
        assertEquals(PipelineActivity.Idle, pipeline.activity.value)
    }

    @Test
    fun changeSignalsAreDebouncedIntoOneScan() = runTest {
        val job = pipeline.watch(backgroundScope, debounceMs = 2_000, availabilityIntervalMs = 3_600_000)
        runCurrent()
        val scansAfterStart = source.scans
        source.add("Heat (1995).mkv")
        repeat(5) {
            source.signals.emit(Unit)
            advanceTimeBy(500)
        }
        advanceTimeBy(2_500)
        runCurrent()
        assertEquals(scansAfterStart + 1, source.scans)
        assertEquals(1, library.movies().size)
        job.cancel()
    }

    @Test
    fun reconnectedSourcesAreRescanned() = runTest {
        source.add("Heat (1995).mkv")
        pipeline.refresh()
        source.online = false
        library.refreshAvailability(source)
        source.add("Alien (1979).mkv")

        val job = pipeline.watch(backgroundScope, availabilityIntervalMs = 10_000)
        runCurrent()
        assertEquals(1, library.movies().size, "offline: nothing changes")
        source.online = true
        advanceTimeBy(10_001)
        runCurrent()
        assertEquals(2, library.movies().size)
        assertTrue(library.movies().all { it.availability == Availability.AVAILABLE })
        job.cancel()
    }

    /** B2-016: a check that fails unexpectedly does not end the checking, which would leave every source as it last was. */
    @Test
    fun aCheckThatFailsIsNotTheLast() = runTest {
        source.add("Movies/Heat (1995).mkv")
        pipeline.refresh()
        source.online = false
        val watching = pipeline.watch(CoroutineScope(backgroundScope.coroutineContext + SupervisorJob() + CoroutineExceptionHandler { _, _ -> }))
        advanceTimeBy(31_000)
        runCurrent()
        assertEquals(Availability.UNAVAILABLE, library.sources().single().availability)
        source.failsNext = IllegalStateException("injected")
        advanceTimeBy(31_000)
        source.online = true
        advanceTimeBy(62_000)
        runCurrent()
        assertTrue(watching.isActive)
        assertEquals(Availability.AVAILABLE, library.sources().single().availability)
        watching.cancel()
    }

    @Test
    fun worksWithoutOptionalStages() = runTest {
        val minimal = LibraryPipeline(library, registry)
        source.add("Heat (1995).mkv")
        minimal.refresh()
        assertEquals("Heat", library.movies().single().item.title)
    }

    @Test
    fun aRefreshAlreadyWaitingIsJoinedNotQueuedAgain() = runTest {
        // A reading is busy (it waits on a gate) when the source is asked for twice more, as connecting a server and the
        // availability check that sees it come up both ask: the source is scanned once more, not twice.
        val gate = CompletableDeferred<Unit>()
        val busy = LibraryPipeline(library, registry)
        source.reading = gate
        source.add("Heat (1995).mkv")
        val first = launch { busy.refresh() }
        runCurrent()
        val scansBefore = source.scans
        val second = async { busy.refresh(source.descriptor.id) }
        val third = async { busy.refresh(source.descriptor.id) }
        runCurrent()
        gate.complete(Unit)
        first.join()
        assertEquals(second.await(), third.await(), "the second request was answered by the first")
        assertEquals(scansBefore + 1, source.scans)
        // Asked again once that refresh is over, it runs again: there may be news.
        busy.refresh(source.descriptor.id)
        assertEquals(scansBefore + 2, source.scans)
    }

    @Test
    fun aRefreshThatWasJoinedIsMadeThoughWhoAskedFirstGoes() = runTest {
        // What asks first may be the watch, which is started again as a source is connected or removed (B-074): who joined it
        // is still answered, and the source still read.
        val gate = CompletableDeferred<Unit>()
        val busy = LibraryPipeline(library, registry)
        source.reading = gate
        source.add("Heat (1995).mkv")
        val first = launch { busy.refresh() }
        runCurrent()
        val scansBefore = source.scans
        val watching = launch { busy.refresh(source.descriptor.id) }
        runCurrent()
        val joined = async { busy.refresh(source.descriptor.id) }
        runCurrent()
        watching.cancel()
        runCurrent()
        assertTrue(joined.isActive, "only the one that was cancelled is")
        gate.complete(Unit)
        first.join()
        assertEquals(source.descriptor.id, joined.await().single().sourceId)
        assertEquals(scansBefore + 1, source.scans)
    }

    private fun another(name: String, locality: SourceLocality = SourceLocality.LOCAL_NETWORK) = MemorySource(name, locality).also {
        registry.register(it)
        library.addSource(it, "memory")
    }

    /** AC-PERF-05-2: a source that never answers delays no other, and its attempt ends at the stated limit. */
    @Test
    fun aSourceThatNeverAnswersDelaysNoOther() = runTest {
        source.add("Heat (1995).mkv")
        val silent = another("Silent").apply { checking = CompletableDeferred() }
        val started = testScheduler.currentTime
        val refresh = async { pipeline.refresh() }
        runCurrent()
        assertEquals(listOf("Heat"), library.movies().map { it.item.title }, "the other is read")
        assertEquals(listOf("memory://Heat (1995).mkv"), probed, "and what is in it looked at")
        assertEquals(PipelineActivity.Idle, pipeline.activity.value, "waiting for an answer is not reading")
        val reports = refresh.await()
        assertEquals(ScanReport.Status.UNAVAILABLE, reports.single { it.sourceId == silent.descriptor.id }.status)
        assertEquals(limits.checkMs, testScheduler.currentTime - started)
    }

    @Test
    fun aReadingThatFallsSilentEndsAndKeepsWhatWasKnown() = runTest {
        val share = another("Share").apply { add("Alien (1979).mkv") }
        pipeline.refresh()
        share.reading = CompletableDeferred()
        val started = testScheduler.currentTime
        assertEquals(ScanReport.Status.UNAVAILABLE, pipeline.refresh(share.descriptor.id).single().status)
        assertEquals(limits.silenceMs, testScheduler.currentTime - started)
        assertEquals(listOf("Alien"), library.movies().map { it.item.title })
        assertEquals(emptySet(), pipeline.reading.value)
    }

    /** AC-PERF-05-3: away only after a second failed check, apart from the first. */
    @Test
    fun aServerIsAwayAfterASecondMissAndAFolderAtOnce() = runTest {
        val server = another("Server").apply { add("Alien (1979).mkv") }
        fun state(of: MemorySource) = library.source(of.descriptor.id)?.availability
        pipeline.refresh()
        server.online = false
        source.online = false
        library.refreshAvailability(server)
        library.refreshAvailability(source)
        assertEquals(Availability.UNKNOWN, state(server), "one miss: being checked")
        assertEquals(Availability.UNAVAILABLE, state(source), "a folder that is not there is not there")
        assertTrue(library.movies().none { it.availability == Availability.UNAVAILABLE && it.item.title == "Alien" })
        library.refreshAvailability(server)
        assertEquals(Availability.UNKNOWN, state(server), "asked twice in the same moment is asked once")
        clock += 3_000
        library.refreshAvailability(server)
        assertEquals(Availability.UNAVAILABLE, state(server))
        server.online = true
        library.refreshAvailability(server)
        server.online = false
        clock += 60_000
        library.refreshAvailability(server)
        assertEquals(Availability.UNKNOWN, state(server), "an answer between starts the count again")
    }

    /** PERF-05: what the sources said is known before titles and pictures were looked up. */
    @Test
    fun whatWasReadIsToldBeforeItIsProbed() = runTest {
        val gate = CompletableDeferred<Unit>()
        val slow = LibraryPipeline(library, registry, prober = MediaProber { gate.await(); StreamInfo(durationMs = 1000) })
        source.add("Heat (1995).mkv")
        var told: List<ScanReport>? = null
        val refresh = launch { slow.refresh(onRead = { told = it }) }
        runCurrent()
        assertEquals(1, told?.single()?.added)
        assertTrue(refresh.isActive)
        // And a probe that waits holds up no reading.
        source.add("Alien (1979).mkv")
        val again = launch { slow.refresh(source.descriptor.id) }
        runCurrent()
        assertEquals(2, library.movies().size)
        gate.complete(Unit)
        refresh.join()
        again.join()
    }

    /** PERF-05: one source whose reading fails takes no other's with it. */
    @Test
    fun aReadingThatFailsLeavesTheOthersTheirs() = runTest {
        source.add("Heat (1995).mkv")
        another("Broken").failsNext = IllegalStateException("injected")
        assertEquals("injected", runCatching { pipeline.refresh() }.exceptionOrNull()?.message)
        assertEquals(listOf("Heat"), library.movies().map { it.item.title })
        assertEquals(1, probed.size)
    }

    /** PERF-05: a start reads each source once, though the watch finds it there at the same time; so does a missed check. */
    @Test
    fun aStartReadsEachSourceOnce() = runTest {
        val server = another("Server").apply { add("Alien (1979).mkv") }
        pipeline.refresh()
        library.forgetUnavailable()
        library.recordAvailability(server.descriptor.id, Availability.UNKNOWN)
        val before = server.scans
        val start = launch { pipeline.refresh() }
        val watching = pipeline.watch(backgroundScope)
        advanceTimeBy(5_000)
        runCurrent()
        start.join()
        assertEquals(before + 1, server.scans)
        // One check it misses, and then answers, is not a source that was away.
        server.online = false
        advanceTimeBy(30_000)
        assertEquals(Availability.UNKNOWN, library.source(server.descriptor.id)?.availability)
        server.online = true
        advanceTimeBy(10_000)
        runCurrent()
        assertEquals(Availability.AVAILABLE, library.source(server.descriptor.id)?.availability)
        assertEquals(before + 1, server.scans)
        watching.cancel()
    }

    /** PERF-05: coming back asks folders again and leaves a server read a moment ago to the watch. */
    @Test
    fun aReturnAsksOnlyForChanges() = runTest {
        source.add("Heat (1995).mkv")
        val share = another("Share")
        val catalog = CountedCatalog()
        registry.register(catalog)
        library.addSource(catalog, "memory")
        pipeline.refreshChanges()
        assertEquals(listOf(1, 1, 1), listOf(source.scans, share.scans, catalog.reads), "nothing has been read yet")
        pipeline.refreshChanges()
        assertEquals(listOf(2, 2, 1), listOf(source.scans, share.scans, catalog.reads), "only a listing says what changed in a folder or a share")
        clock += 31 * 60_000
        pipeline.refreshChanges()
        assertEquals(2, catalog.reads)
    }

    /** PERF-05: a miss that anyone finds is followed up soon, not at the watch's next round. */
    @Test
    fun aMissIsFollowedUpSoon() = runTest {
        val server = another("Server")
        pipeline.refresh()
        val watching = pipeline.watch(backgroundScope)
        runCurrent()
        server.online = false
        pipeline.refresh(server.descriptor.id)
        assertEquals(Availability.UNKNOWN, library.source(server.descriptor.id)?.availability)
        clock += 3_000
        advanceTimeBy(3_001)
        runCurrent()
        assertEquals(Availability.UNAVAILABLE, library.source(server.descriptor.id)?.availability)
        watching.cancel()
    }
}
