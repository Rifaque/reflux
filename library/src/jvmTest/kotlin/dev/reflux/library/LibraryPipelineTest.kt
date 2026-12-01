package dev.reflux.library

import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.MediaProber
import dev.reflux.core.playback.StreamInfo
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
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** An in-memory folder-like source. */
private class MemorySource(name: String) : FileEnumeratingSource, ChangeNotifyingSource {
    val files = mutableListOf<SourceFile>()
    var online = true
    var scans = 0

    /** Thrown by the next check of whether it is there, once: what an adapter, or the library, can throw there. */
    var failsNext: Exception? = null
    val signals = MutableSharedFlow<Unit>(extraBufferCapacity = 16)

    override val descriptor = SourceDescriptor(
        StableIds.sourceId("memory", name), "memory", name, SourceLocality.DEVICE,
        setOf(SourceCapability.ENUMERATE_FILES, SourceCapability.CHANGE_NOTIFICATIONS),
    )

    override suspend fun availability(): Availability {
        failsNext?.let { failsNext = null; throw it }
        return if (online) Availability.AVAILABLE else Availability.UNAVAILABLE
    }
    override suspend fun playbackTarget(path: String) = PlaybackTarget("memory://$path")
    override fun files(): Flow<SourceFile> {
        scans++
        return files.toList().asFlow()
    }
    override fun changes(): Flow<Unit> = signals

    fun add(path: String) {
        files += SourceFile(path, 100, 1)
    }
}

class LibraryPipelineTest {
    private var clock = 1_790_000_000_000L
    private val library = Library(testDatabase()) { clock }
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
        // A refresh is busy (its probe waits on a gate) when a new source is asked for twice, as connecting a server
        // and the availability check that sees it come up both ask: the source is scanned once more, not twice.
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        val busy = LibraryPipeline(library, registry, prober = MediaProber { gate.await(); StreamInfo(durationMs = 1000) })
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
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        val busy = LibraryPipeline(library, registry, prober = MediaProber { gate.await(); StreamInfo(durationMs = 1000) })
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
}
