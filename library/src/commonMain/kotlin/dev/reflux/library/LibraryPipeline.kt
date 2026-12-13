package dev.reflux.library

import dev.reflux.core.metadata.MetadataCandidate
import dev.reflux.core.metadata.MetadataProvider
import dev.reflux.core.metadata.MetadataUnavailableException
import dev.reflux.core.metadata.ProviderAttribution
import dev.reflux.core.metadata.ScoredCandidate
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.ProfileId
import dev.reflux.core.model.SourceId
import dev.reflux.core.playback.MediaProber
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.ChangeNotifyingSource
import dev.reflux.core.source.FileEnumeratingSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** What the pipeline is doing, for a quiet progress indicator in the UI. */
sealed interface PipelineActivity {
    data object Idle : PipelineActivity
    /** [owner] is the profile whose account the source is, null for one everyone shares: only that profile is told its name. */
    data class Scanning(val sourceName: String, val sourceId: SourceId? = null, val owner: ProfileId? = null) : PipelineActivity
    data object Probing : PipelineActivity
    data object FetchingMetadata : PipelineActivity
    data object FetchingArtwork : PipelineActivity
}

/**
 * Keeps the library current with no user involvement: scan → probe → metadata → artwork, triggered on demand,
 * by source change notifications, and when an offline source comes back.
 *
 * Every stage is optional and degrades gracefully: without a prober, hints are kept; without a metadata
 * provider or network, the library is still fully browsable and playable.
 */
class LibraryPipeline(
    private val library: Library,
    private val registry: SourceRegistry,
    private val prober: MediaProber? = null,
    metadata: MetadataProvider? = null,
    private val language: String = "en-US",
    private val prefetchArtwork: (suspend (List<ArtworkLocator>) -> Unit)? = null,
    /** Told of what failed where no one asked for it, for the diagnostics log. */
    private val report: (String, Throwable) -> Unit = { _, _ -> },
) {
    /** The provider in the build, behind its gate (coalescing, spacing, backing off); null without one. */
    private val provider: ProviderGate? = metadata?.let { it as? ProviderGate ?: ProviderGate(it) }

    /**
     * The provider while the viewer allows Reflux to look things up online ([Library.onlineMetadata]); null
     * otherwise, when what is cached and what sources say is all there is.
     */
    private val metadata: MetadataProvider? get() = provider?.takeIf { library.onlineMetadata }
    private val mutex = Mutex()
    private val mutableActivity = MutableStateFlow<PipelineActivity>(PipelineActivity.Idle)
    val activity: StateFlow<PipelineActivity> = mutableActivity.asStateFlow()

    private val mutableMetadataUnreachable = MutableStateFlow(false)

    /**
     * Whether the last attempt to fetch titles and artwork could not reach the provider. The library stays
     * complete without it (file-name identification); the next refresh picks up where this one stopped.
     */
    val metadataUnreachable: StateFlow<Boolean> = mutableMetadataUnreachable.asStateFlow()

    /** How the metadata provider in use asks to be credited (the About page); null without one. */
    val metadataAttribution: ProviderAttribution? get() = provider?.attribution

    /** Sources whose last reading did not finish: read again once they answer ([watch]). */
    private val unread = MutableStateFlow(emptySet<SourceId>())

    /** Refreshes waiting for their turn, by the source they are for (null: every source). */
    private val waiting = mutableMapOf<SourceId?, CompletableDeferred<List<ScanReport>>>()
    private val waitingLock = Mutex()

    /**
     * Scans [sourceId] (or every source) and enriches the library. Concurrent calls run one after another, and a call
     * for a source whose refresh is already waiting its turn joins that one rather than queuing the same work again
     * (a new server is asked for by its connection and by the availability check together). A refresh that has
     * already started is not joined: what changed since may need scanning.
     */
    suspend fun refresh(sourceId: SourceId? = null): List<ScanReport> {
        while (true) {
            val (turn, mine) = waitingLock.withLock {
                waiting[sourceId]?.let { return@withLock it to false }
                CompletableDeferred<List<ScanReport>>().also { waiting[sourceId] = it } to true
            }
            if (mine) return takeTurn(sourceId, turn)
            try {
                return turn.await()
            } catch (e: CancellationException) {
                // Whoever was to make it was cancelled (the watch, started again as a source is connected: B-074), which is
                // theirs and not this caller's: it is asked for again.
                currentCoroutineContext().ensureActive()
            }
        }
    }

    private suspend fun takeTurn(sourceId: SourceId?, turn: CompletableDeferred<List<ScanReport>>): List<ScanReport> = try {
        mutex.withLock {
            waitingLock.withLock { waiting.remove(sourceId) }
            runRefresh(sourceId)
        }.also { turn.complete(it) }
    } catch (e: Throwable) {
        // Also when cancelled: a turn left here would be joined by everyone after, and made by no one.
        withContext(NonCancellable) { waitingLock.withLock { if (waiting[sourceId] === turn) waiting.remove(sourceId) } }
        turn.completeExceptionally(e)
        throw e
    }

    private suspend fun runRefresh(sourceId: SourceId?): List<ScanReport> {
        try {
            val ids = sourceId?.let(::listOf) ?: library.sources().map { it.id }
            val reports = ids.mapNotNull { id ->
                val source = registry.resolve(id)?.takeIf { it is FileEnumeratingSource || it is CatalogSource } ?: return@mapNotNull null
                mutableActivity.value = PipelineActivity.Scanning(source.descriptor.displayName, id, library.source(id)?.profileId)
                library.scan(source).also { report ->
                    unread.update { if (report.status == ScanReport.Status.UNAVAILABLE) it + id else it - id }
                }
            }
            enrich()
            return reports
        } finally {
            mutableActivity.value = PipelineActivity.Idle
        }
    }

    private suspend fun enrich() {
        prober?.let { prober ->
            mutableActivity.value = PipelineActivity.Probing
            while (library.probePending(registry::resolve, prober, limit = BATCH) == BATCH) Unit
        }
        metadata?.let { provider ->
            mutableActivity.value = PipelineActivity.FetchingMetadata
            var report: MetadataReport
            do {
                report = library.refreshMetadata(provider, language, limit = BATCH)
                mutableMetadataUnreachable.value = report.offline
            } while (!report.offline && report.matched + report.ambiguous + report.unmatched == BATCH)
            // A few of the oldest matches are read again each pass, so nothing kept is older than the
            // provider's terms allow, without ever re-reading the whole library at once.
            if (!report.offline && library.refreshStaleMetadata(provider, language, limit = STALE_BATCH) == null) {
                mutableMetadataUnreachable.value = true
            }
        }
        // Works that turned out to share a provider ID become one work with several versions.
        library.unifyWorks()
        prefetchArtwork?.let { prefetch ->
            mutableActivity.value = PipelineActivity.FetchingArtwork
            val kinds = setOf(ArtworkKind.POSTER, ArtworkKind.BACKDROP, ArtworkKind.LOGO)
            // Posters, backdrops, and logos of every movie and show; of episodes, only the stills of those the
            // viewer is about to watch (Continue Watching). The rest are fetched as they come into view.
            val stills = library.continueWatching().mapNotNull { it.artwork[ArtworkKind.THUMBNAIL] }
            prefetch((library.movies() + library.shows()).flatMap { entry -> entry.artwork.filterKeys { it in kinds }.values } + stills)
        }
    }

    /**
     * Rescans sources when they report changes (debounced so a copy in progress triggers one scan), and
     * re-checks availability periodically so a reconnected drive or share is picked up automatically.
     */
    @OptIn(FlowPreview::class)
    fun watch(scope: CoroutineScope, debounceMs: Long = 2_000, availabilityIntervalMs: Long = 30_000): Job = scope.launch {
        for (source in registry.all().filterIsInstance<ChangeNotifyingSource>()) {
            launch {
                try {
                    source.changes().debounce(debounceMs).collect { refresh(source.descriptor.id) }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Watching failed (e.g. watch limits); availability checks below still catch reconnects.
                }
            }
        }
        launch {
            // Each source on its own, so that one that takes long to answer, or whose library is being read, keeps no other
            // from being asked (B2-016).
            val watched = HashMap<SourceId, Job>()
            while (isActive) {
                for (source in registry.all()) {
                    val id = source.descriptor.id
                    if (watched[id]?.isActive != true) watched[id] = launch { watchAvailability(id, availabilityIntervalMs) }
                }
                delay(availabilityIntervalMs)
            }
        }
    }

    /**
     * Asks a source whether it is there for as long as it is registered, and reads it when it is back or was not read whole.
     * One that does not answer is asked again soon at first (a network that is not up yet as Reflux starts), then at the
     * ordinary interval; one that answers and cannot be read is read again less and less often. A check that fails is not
     * the last one: the failure is reported and the source asked again.
     */
    private suspend fun watchAvailability(id: SourceId, intervalMs: Long) = coroutineScope {
        var reading: Job? = null
        var misses = 0
        var failedReads = 0
        var waits = 0
        var asked = false
        var watchStateFailed = false
        while (isActive) {
            val source = registry.resolve(id) ?: break
            var here = false
            if (reading?.isActive == false) {
                reading = null
                failedReads = if (id in unread.value) failedReads + 1 else 0
                waits = (1 shl failedReads.coerceAtMost(MAX_READ_BACKOFF)) - 1
            }
            try {
                val before = library.source(id)?.availability ?: break
                here = library.refreshAvailability(source) == Availability.AVAILABLE
                if (!asked) dev.reflux.core.diagnostics.StartTrace.mark(if (here) "source answered" else "source away")
                val back = before != Availability.AVAILABLE
                // The first reading at start is the whole library's own; one it has not got to yet is not unread.
                val again = id in unread.value && waits-- <= 0
                if (here && (back || again) && reading == null) {
                    if (back) failedReads = 0
                    reading = launch {
                        try {
                            refresh(id)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            report("Reading a source that is back failed", e)
                        }
                    }
                }
                // What was watched on another device, from a source that was here and still is (B2-004): one that is back is
                // read whole, and so is the one Reflux has only started with. Failing at it is no reason not to read the source.
                if (here && asked && !back && reading == null) {
                    try {
                        library.refreshWatchState(source)
                        watchStateFailed = false
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        if (!watchStateFailed) report("Asking a source what was watched failed", e)
                        watchStateFailed = true
                    }
                }
                asked = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                report("Checking a source failed", e)
            }
            misses = if (here) 0 else misses + 1
            delay(if (here) intervalMs else (FIRST_RECHECK_MS shl (misses - 1).coerceAtMost(MAX_RECHECK_SHIFT)).coerceAtMost(intervalMs))
        }
    }

    /**
     * Whether works can be identified against a metadata provider here: the build supplied its credential, and
     * the viewer allows online lookups.
     */
    val canIdentify: Boolean get() = metadata != null

    /** Whether the build has a metadata provider at all, whatever the viewer chose. */
    val hasProvider: Boolean get() = provider != null

    /**
     * Reads [itemId]'s details and artwork again (a movie, a show, or a season: [Library.refreshDetails]), then
     * fetches its pictures. Only when the viewer asks; nothing happens without a provider or with lookups off.
     */
    suspend fun refreshDetails(itemId: MediaId): MetadataRefresh? {
        val provider = metadata ?: return null
        this.provider?.reset()
        val result = mutex.withLock { library.refreshDetails(itemId, provider, language) }
        mutableMetadataUnreachable.value = result == MetadataRefresh.UNREACHABLE
        if (result == MetadataRefresh.REFRESHED) prefetchArtwork?.let { prefetch -> library.entry(itemId)?.let { prefetch(it.artwork.values.toList()) } }
        return result
    }

    /**
     * What [itemId] could be, best first, for a title the user typed (and a year, if they gave one).
     * Throws [MetadataUnavailableException] when the provider cannot be reached; returns nothing without one.
     */
    suspend fun identifyCandidates(itemId: MediaId, title: String, year: Int?): List<ScoredCandidate> {
        val provider = metadata ?: return emptyList()
        this.provider?.wake()
        return library.searchMetadata(itemId, provider, language, title, year)
    }

    /**
     * Makes [itemId] the work [candidate] is, from now on and across rescans, with its titles and artwork, and
     * returns the work's ID afterwards. Runs between scans, never during one.
     */
    suspend fun identify(itemId: MediaId, candidate: MetadataCandidate): MediaId {
        val provider = metadata ?: return itemId
        this.provider?.wake()
        val identified = mutex.withLock { library.identifyAs(itemId, candidate, provider, language) }
        prefetchArtwork?.let { prefetch -> library.entry(identified)?.let { entry -> prefetch(entry.artwork.values.toList()) } }
        return identified
    }

    /** Gives [itemId] back to automatic identification ([Library.undoIdentification]); the work it is now, if any. */
    suspend fun undoIdentification(itemId: MediaId): MediaId? = mutex.withLock { library.undoIdentification(itemId) }

    private companion object {
        const val BATCH = 50
        const val STALE_BATCH = 10

        /** How soon a source that did not answer is asked again, the first time; doubled each time up to the interval. */
        const val FIRST_RECHECK_MS = 3_000L
        const val MAX_RECHECK_SHIFT = 10

        /** A source that answers and cannot be read: at most 2^this intervals (16 minutes) between readings. */
        const val MAX_READ_BACKOFF = 5
    }
}
