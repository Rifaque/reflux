package dev.reflux.library

import app.cash.sqldelight.coroutines.asFlow
import dev.reflux.core.identify.IdentityOverride
import dev.reflux.core.identify.MediaPathParser
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.metadata.ArtworkPrecedence
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.Availability
import dev.reflux.core.model.CalendarDate
import dev.reflux.core.model.Episode
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaItem
import dev.reflux.core.model.MediaKind
import dev.reflux.core.model.MediaLocation
import dev.reflux.core.model.MediaVersion
import dev.reflux.core.model.Movie
import dev.reflux.core.model.ProfileId
import dev.reflux.core.model.Season
import dev.reflux.core.model.Show
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.VersionId
import dev.reflux.core.model.WatchState
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.TrackPreferences
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.playback.MediaProber
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.WatchReporter
import dev.reflux.core.playback.withHints
import dev.reflux.core.search.SearchDocument
import dev.reflux.core.search.SearchMatcher
import dev.reflux.core.search.SmartQueryParser
import dev.reflux.core.source.CatalogCollection
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CollectionSource
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.FileEnumeratingSource
import dev.reflux.core.source.SourceUserState
import dev.reflux.core.source.FileRole
import dev.reflux.core.source.ScanRules
import dev.reflux.core.source.MediaSource
import dev.reflux.core.source.PlayableAddresses
import dev.reflux.core.source.SourceFile
import dev.reflux.core.source.SourceUnavailableException
import dev.reflux.core.source.SourceSignInRequiredException
import dev.reflux.core.source.SectionedSource
import dev.reflux.core.source.CopyUserState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.SourceDescriptor
import kotlin.coroutines.CoroutineContext
import dev.reflux.core.model.StableIds
import dev.reflux.core.source.WatchStateSyncSource
import dev.reflux.core.versions.VersionCandidate
import dev.reflux.core.versions.VersionSelection
import dev.reflux.core.versions.VersionSelector
import dev.reflux.core.watch.NextUp
import dev.reflux.core.watch.SourceUpdate
import dev.reflux.core.watch.SyncBaseline
import dev.reflux.core.watch.WatchReconciler
import dev.reflux.core.watch.WatchRules
import dev.reflux.library.db.Item
import dev.reflux.library.db.RefluxDatabase
import dev.reflux.library.db.Watch_state
import kotlin.concurrent.Volatile
import kotlin.math.abs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.toList

/**
 * How long a source is waited for: [checkMs] to say whether it is there, [silenceMs] without another word while it is read.
 * [timer] is where the waiting is counted.
 */
class SourceLimits(val checkMs: Long = 30_000, val silenceMs: Long = 180_000, internal val timer: CoroutineContext = Dispatchers.Default)

/** How far apart two checks without an answer are at least for a server or a share to be away. */
internal const val SECOND_CHECK_MS = 2_000L

/**
 * The local-first library: Reflux's persistent understanding of the user's media.
 *
 * Everything here keeps working while sources are offline. Scans only ever *add to or correct* the cached
 * library for sources that are reachable; an unreachable or suspiciously empty source never erases it.
 *
 * @param now wall-clock time in epoch milliseconds.
 */
class Library(
    internal val database: RefluxDatabase,
    /** How long a source is waited for. */
    private val limits: SourceLimits = SourceLimits(),
    internal val now: () -> Long,
) : WatchReporter {
    internal val queries = database.libraryQueries

    /** When this run began: a choice made before it is one of an earlier run ([finishedRemovalsDue]). */
    internal val openedAtEpochMs: Long = now()
    internal val writer = PlanApplier(queries, now)

    /** Where downloads are kept, once something that downloads is running (see [Offline]). */
    @Volatile
    internal var downloadStore: DownloadStore? = null
    internal val metadataSync = MetadataSync(database, now)

    /**
     * Where each source stands when sources disagree (the oldest first), kept in memory: every page reads it,
     * and only adding or removing a source changes it. Null until first asked for, and after either.
     */
    @Volatile
    internal var sourceOrderCache: Map<String, Int>? = null
    private val smartSearch = SmartSearch(database)
    private val parser get() = MediaPathParser(maxYear = latestReleaseYear())

    /** The active profile, kept in memory: every read of viewer state asks for it. Null until first asked for. */
    @Volatile
    internal var activeProfileCache: ProfileId? = null

    /**
     * What title search searches (B-006), made once and kept until anything it is made of changes: a work, a version or
     * what a profile sees of it, a description, a source. Measured on 11,000 playables, making it was nearly all of a
     * search's time, and it was made again for every keystroke (docs/verification/VERIFICATION.md, "Phase 1"). [searchGeneration]
     * counts the changes, so that a set made while one happened is never kept.
     */
    @Volatile
    private var searchDocuments: Pair<Long, List<SearchDocument>>? = null

    /** What smart search knows of the library (PERF-05, SEARCH-01), kept as [searchDocuments] are, for the same reason. */
    @Volatile
    private var catalogFacts: Pair<Long, CatalogFacts>? = null

    @Volatile
    private var searchGeneration = 0L

    /** Held so that the database keeps telling: every write to these tables comes through the same queries. */
    private val searchWatch: List<app.cash.sqldelight.Query<*>> =
        listOf(queries.anyPlayables(), queries.metadataOf(""), queries.sourceMetadataOfSource(""), queries.sourceOrder(), queries.versionFacts(), queries.creditNames())
    private val searchChanged = app.cash.sqldelight.Query.Listener {
        searchGeneration++
        searchDocuments = null
        catalogFacts = null
    }

    init {
        ensureProfiles()
        searchWatch.forEach { it.addListener(searchChanged) }
    }

    /** The latest year a release can name; a later number in a title is part of it (`Blade Runner 2049`). */
    fun latestReleaseYear(): Int = yearOf(now()) + 1

    // Sources ------------------------------------------------------------------------------------

    /**
     * Registers a source (idempotent). [config] is what the adapter needs to be recreated later. It is shared by every
     * profile; a source that keeps its own watch state (a catalog source) is compared with the profile that added it. Connecting an
     * account (`SourceConnections`) then makes it that profile's own.
     */
    fun addSource(source: MediaSource, config: String) {
        val d = source.descriptor
        database.transaction {
            queries.insertSource(d.id.value, d.type, d.displayName, d.locality.name, config, Availability.UNKNOWN.name, now())
            if ((source is CatalogSource || source is WatchStateSyncSource) && queries.sourceById(d.id.value).executeAsOne().sync_profile_id == null) {
                queries.setSourceOwnership(null, null, activeProfile().value, d.id.value)
            }
        }
        sourceOrderCache = null
    }

    fun sources(): List<SourceRecord> = queries.allSources().executeAsList().map { it.toModel() }

    fun source(id: SourceId): SourceRecord? = queries.sourceById(id.value).executeAsOneOrNull()?.toModel()

    /** Removes a source and everything Reflux derived from it. Watch history of its works is kept, in its profile. */
    fun removeSource(id: SourceId) = database.transaction {
        writer.apply(ScanPlan(id, emptyList(), emptyList(), emptyList(), emptyMap()))
        queries.deleteWatchSyncOfSource(id.value)
        // Its inclusion goes with it: added again, it starts included (docs/product/NAVIGATION.md, section 5).
        queries.deleteSourceSectionsOf(id.value)
        queries.deleteExcludedSectionsOf(id.value)
        // So do its places in anyone's navigation (SRC-01).
        forgetPinsOf(id)
        forgetCollectionsOf(id)
        queries.deleteHiddenOfSource(id.value)
        queries.deleteSource(id.value)
        queries.deleteUnusedEndpoints()
        sourceOrderCache = null
        writer.recomputeLibraries()
    }

    /** Records a reachability check, e.g. on start-up or when a drive is plugged in. */
    suspend fun refreshAvailability(source: MediaSource): Availability {
        val availability = answer(limits.checkMs) { source.availability() } ?: Availability.UNAVAILABLE
        recordAvailability(source.descriptor.id, if (availability == Availability.AVAILABLE || away(source.descriptor)) availability else Availability.UNKNOWN)
        return availability
    }

    /**
     * Sources whose adapter could not be made at start ([SourceRegistry.load]) are away: nothing can ask them, so no check would
     * ever say it. Their works stay in the library (B-196).
     */
    fun leaveAway(ids: List<SourceId>) {
        ids.forEach { recordAvailability(it, Availability.UNAVAILABLE) }
    }

    /** When each server or share first did not answer, since it last did. */
    internal val missed = MutableStateFlow(emptyMap<SourceId, Long>())

    /** The genre rows Home last showed each profile, so that Search does not offer them again (SEARCH-02). Kept only while open. */
    internal val genresOnHome = MutableStateFlow(emptyMap<String, Set<String>>())

    /**
     * Whether a source that did not answer just now is away. A folder that is not there is not there; a server or a share
     * that misses one check may be a network that is not up yet, so it is away only once it has missed two, apart from each
     * other (PERF-05). Until then it is being checked, which is what is said of it and of what it holds.
     */
    private fun away(source: SourceDescriptor): Boolean {
        if (source.locality == SourceLocality.DEVICE) return true
        if (queries.sourceById(source.id.value).executeAsOneOrNull()?.availability == Availability.UNAVAILABLE.name) return true
        val first = missed.value[source.id]
        if (first == null) missed.update { it + (source.id to now()) }
        return first != null && now() - first !in 0 until SECOND_CHECK_MS
    }

    /** Told of what pages show and no work or copy is written for ([changes]): whether a source is there, what was watched elsewhere. */
    private val quietChanges = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    private val asked = MutableStateFlow(emptySet<SourceId>())

    /** Whether [id] has answered, or failed to, since Reflux started: until then what is stored of it is what it last was (PERF-05). */
    fun askedOf(id: SourceId): Boolean = id in asked.value

    internal fun recordAvailability(id: SourceId, availability: Availability) {
        val first = !askedOf(id)
        asked.update { it + id }
        val before = queries.sourceById(id.value).executeAsOneOrNull()?.availability
        queries.setSourceAvailability(availability.name, now(), id.value)
        if (availability == Availability.AVAILABLE) missed.update { it - id }
        // Being checked: not said to be away, but Play takes a copy that is known to be there first.
        awayBefore.update { if (availability == Availability.UNKNOWN) it + id else it - id }
        if (first || before != availability.name) quietChanges.tryEmit(Unit)
    }

    /**
     * Forgets that sources were away when Reflux last ran, as it starts: none has been asked yet this time, and one not
     * asked yet is not away (B2-016). What each is now is known with its first check. One that wants signing in to still does,
     * and one there is no way to ask ([canBeAsked]) stays as it was: no check would ever say again that it is away.
     */
    fun forgetUnavailable(canBeAsked: (SourceId) -> Boolean = { true }) {
        val away = queries.allSources().executeAsList()
            .filter { it.availability == Availability.UNAVAILABLE.name && it.sign_in_required == 0L && canBeAsked(SourceId(it.id)) }.map { it.id }
        awayBefore.update { before -> before + away.map(::SourceId) }
        queries.forgetUnavailableSources(away)
        quietChanges.tryEmit(Unit)
    }

    /**
     * Sources that were away when Reflux last ran and have not been heard of this time. They are not said to be away
     * ([forgetUnavailable]), but Play takes a copy that is known to be there before one of theirs ([planPlayback]).
     */
    internal val awayBefore = MutableStateFlow(emptySet<SourceId>())

    // Scanning -----------------------------------------------------------------------------------

    /**
     * Scans a source and updates the library: file-enumerating sources are parsed and identified by Reflux,
     * catalog sources contribute their own identification. Safe to call repeatedly, and for several sources at once: they are
     * read side by side and written one after another ([writing]). [onReading] is told once the source has answered and its
     * files or its catalog are about to be read. A source that says nothing for [SourceLimits.silenceMs] is given up.
     */
    suspend fun scan(source: MediaSource, onReading: () -> Unit = {}): ScanReport {
        val id = source.descriptor.id
        check(registered(id)) { "source $id is not registered" }
        if (source !is FileEnumeratingSource && source !is CatalogSource) return ScanReport(id, ScanReport.Status.COMPLETED)
        if (refreshAvailability(source) != Availability.AVAILABLE) return ScanReport(id, ScanReport.Status.UNAVAILABLE)
        onReading()
        return try {
            (source as? SectionedSource)?.let { rememberSections(id, answered(id) { _ -> it.sections() }) }
            when (source) {
                is CatalogSource -> {
                    val asked = now()
                    val entries = source.catalog().answered(id)
                    // Its collections are extra: one that cannot be read leaves what was stored, and the scan stands (LIB-13).
                    var unread: Exception? = null
                    val collections = (source as? CollectionSource)?.let { server ->
                        try {
                            server.collections().answered(id)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            unread = e
                            null
                        }
                    }
                    val settled = now()
                    val (report, updates) = writing.withLock { scanCatalog(id, entries, collections, source as? WatchStateSyncSource, asked) }
                    deliver(source, updates.second, updates.first, settled)
                    report.copy(collectionsFailed = unread)
                }
                is FileEnumeratingSource -> source.files().answered(id).let { writing.withLock { scanFiles(id, it) } }
                else -> error("unreachable")
            }.also { syncDownloads() } // copies follow the works their origins belong to
        } catch (_: SourceSignInRequiredException) {
            queries.setSourceSignInRequired(id.value)
            quietChanges.tryEmit(Unit)
            ScanReport(id, ScanReport.Status.UNAVAILABLE)
        } catch (_: SourceUnavailableException) {
            // One request that was not answered (a long list from a server that has just woken) is not the source being away:
            // it is asked again, and says so itself (B2-016). What was not read is read later (LibraryPipeline).
            refreshAvailability(source)
            ScanReport(id, ScanReport.Status.UNAVAILABLE)
        }
    }

    /** Held by whoever writes works and copies: scans, and what the viewer says a work is. */
    internal val writing = Mutex()

    /**
     * What [ask] answers, or null when the source says nothing for [limitMs]: from the beginning, and from each time [ask] says
     * that something was heard. The time is the world's ([SourceLimits.timer]), whatever the source itself runs on.
     */
    private suspend fun <T : Any> answer(limitMs: Long, ask: suspend (heard: () -> Unit) -> T): T? = coroutineScope {
        val words = MutableStateFlow(0)
        val silent = MutableStateFlow(false)
        val asked = async { ask { words.update { it + 1 } } }
        // Not a child of this: an answer is had when it is given, not once the timer has been put away on its own thread.
        val waiting = CoroutineScope(currentCoroutineContext().minusKey(Job) + limits.timer).launch {
            words.collectLatest {
                delay(limitMs)
                silent.value = true
                asked.cancel()
            }
        }
        try {
            asked.await()
        } catch (e: CancellationException) {
            currentCoroutineContext().ensureActive()
            if (silent.value) null else throw e
        } finally {
            waiting.cancel()
        }
    }

    private suspend fun <T : Any> answered(id: SourceId, ask: suspend (heard: () -> Unit) -> T): T =
        answer(limits.silenceMs, ask) ?: throw SourceUnavailableException(id, null, "the source stopped answering")

    private suspend fun <T> Flow<T>.answered(id: SourceId): List<T> = answered(id) { heard -> onEach { heard() }.toList() }

    private fun scanFiles(id: SourceId, listing: List<SourceFile>): ScanReport {
        val (unread, files) = listing.partition { it.unreadableFolder }
        val hasVideo = files.any { ScanRules.roleOf(it.path.substringAfterLast('/')) == FileRole.VIDEO }
        if (!hasVideo && hasKnownVersions(id)) return keepEmpty(id)
        val planned = planAhead(id) { plan(id, files, it.overrides, it.yearHints, it.sourceName) }
        return database.transactionWithResult {
            if (!registered(id)) return@transactionWithResult ScanReport(id, ScanReport.Status.REMOVED)
            val report = writer.apply(planned.asItIsNow(), unread.map { it.path })
            queries.markSourceScanned(now(), id.value)
            report
        }
    }

    /**
     * The report, and what the source has to be told for its watch state to agree with Reflux's: the source's
     * records are compared with the watch state of the one profile it is reconciled with (its account's owner, or for
     * a shared server the profile that added it), whichever profile is active now; with none, they are not read.
     */
    private fun scanCatalog(id: SourceId, listed: List<CatalogEntry>, collections: List<CatalogCollection>?, syncing: WatchStateSyncSource?, asked: Long): Pair<ScanReport, Pair<ProfileId?, List<PendingSourceUpdate>>> {
        val none = null to emptyList<PendingSourceUpdate>()
        if (listed.isEmpty() && hasKnownVersions(id)) return keepEmpty(id) to none
        val entries = ScanPlanner.listedOnce(listed)
        val planned = planAhead(id) { planCatalog(id, entries, it.overrides, it.yearHints) }
        return database.transactionWithResult {
            val record = queries.sourceById(id.value).executeAsOneOrNull() ?: return@transactionWithResult ScanReport(id, ScanReport.Status.REMOVED) to none
            val plan = planned.asItIsNow()
            val report = writer.apply(plan)
            collections?.let { replaceCollections(id, it, entries) }
            val profile = record.sync_profile_id?.let(::ProfileId)?.takeIf { queries.profileById(it.value).executeAsOneOrNull() != null }
            val clearedAt = profile?.let { queries.profileById(it.value).executeAsOne().history_cleared_at }
            val versionByPath = plan.versions.associate { it.version.location.path to it.version }
            val updates = if (profile == null) emptyList() else entries.mapNotNull { entry ->
                val state = entry.userState ?: return@mapNotNull null
                val version = entry.versions.firstNotNullOfOrNull { versionByPath[it.path] } ?: return@mapNotNull null
                reconcile(profile, version, state, syncing, clearedAt, asked)?.let { PendingSourceUpdate(version.location.path, it, version.itemId) }
            }
            queries.markSourceScanned(now(), id.value)
            report to (profile to updates)
        }
    }

    /**
     * Whether [id] is still a source of the library. A scan reads its source before writing, which can take a
     * while; a source removed meanwhile must not have its works written back, where nothing would remove them.
     */
    private fun registered(id: SourceId): Boolean = queries.sourceById(id.value).executeAsOneOrNull() != null

    private fun hasKnownVersions(id: SourceId): Boolean = queries.versionsOfSource(id.value).executeAsList().isNotEmpty()

    /** An empty listing from a source Reflux knows media on is treated as a disconnection, never a deletion. */
    private fun keepEmpty(id: SourceId): ScanReport {
        recordAvailability(id, Availability.UNAVAILABLE)
        return ScanReport(id, ScanReport.Status.EMPTY_KEPT)
    }

    /**
     * Settles the canonical watch state of a work against what a source says about its own copy of it
     * (see [WatchReconciler]): what is news from the source is adopted, so watching on a server's own
     * clients is reflected here, and what the source has not heard of yet is returned for delivery.
     * Server favorites are added; local favorites are never removed by a server.
     *
     * [asked] is when the source was asked for this. A scan of a large library is minutes between asking and writing, and what
     * was watched meanwhile may have been settled by another answer: one asked for before that is older than what is known, not
     * news, and changes nothing; nor does one asked for before the viewer's last change here, which it cannot know of. (A moment
     * that is still to come is another clock's, or one before a clock was set back, and says nothing.)
     */
    private fun reconcile(profile: ProfileId, version: MediaVersion, state: SourceUserState, syncing: WatchStateSyncSource?, clearedAt: Long?, asked: Long): SourceUpdate? {
        val location = version.location
        val baseline = queries.watchSyncOf(profile.value, location.sourceId.value, location.path).executeAsOneOrNull()
            ?.let { SyncBaseline(it.played != 0L, it.position_ms, it.last_played_at, it.reconciled_at) }
        val local = watchState(version.itemId, profile)
        val known = listOfNotNull(baseline?.reconciledAtEpochMs, local?.let(WatchRules::changedAt)).filter { it <= now() }.maxOrNull()
        if (known != null && asked < known) return null
        // What the source was told, heard back: it dates it itself, when it gets to it, which can be after the viewer went on.
        val key = Triple(profile, location.sourceId, location.path)
        // It matters only where the viewer did, and only to the first answer asked for after it was told; later ones are news.
        val changedHere = baseline != null && local?.let(WatchRules::changedAt)?.let { it > baseline.reconciledAtEpochMs } == true
        val heard = told.value[key]?.takeIf { (_, at) -> asked >= at }
        if (heard != null) told.update { it - key }
        val echo = changedHere && heard != null && heard.first.let { (played, position) ->
            state.played == (played ?: false) && abs((position ?: 0) - state.positionMs) < WatchReconciler.POSITION_TOLERANCE_MS
        }
        val weighed = if (echo) baseline?.copy(played = state.played, positionMs = state.positionMs, lastPlayedAtEpochMs = state.lastPlayedAtEpochMs) else baseline
        val outcome = WatchReconciler.reconcile(version.itemId, local, state, weighed, version, now(), syncing?.marksPlayedPast, clearedAt, syncing?.keepsPositionsFrom)
        outcome.state?.let { saveWatchState(it, profile) }
        val seen = outcome.baseline
        queries.upsertWatchSync(profile.value, location.sourceId.value, location.path, seen.played.toLong(), seen.positionMs, seen.lastPlayedAtEpochMs, seen.reconciledAtEpochMs)
        if (state.favorite) queries.insertFavorite(profile.value, version.itemId.value, now())
        return outcome.update
    }

    /**
     * Compares what [source] says of the copies watched most recently with Reflux's state, as a scan does for all of them
     * (B2-004): what was watched on another device is here without the source being read whole. Only copies the library
     * has; only for the profile the source is reconciled with. Throws what the source throws when it cannot be asked.
     */
    suspend fun refreshWatchState(source: MediaSource) {
        val syncing = source as? WatchStateSyncSource ?: return
        val asked = now()
        val recent = syncing.recentUserStates()
        val settled = now()
        val (profile, updates) = settle(syncing, recent, asked)
        // What is playing here, from this source or from any other copy, is told when it stops, not at every check.
        deliver(syncing, updates.filter { it.itemId !in underway.value }, profile, settled)
    }

    /** Works playing here, whatever they play from ([SyncingWatchReporter]). */
    internal val underway = MutableStateFlow(emptySet<MediaId>())

    /** What sources were told, and when ([deliver]), until each is next heard. */
    internal val told = MutableStateFlow(emptyMap<Triple<ProfileId, SourceId, String>, Pair<SourceUpdate, Long>>())

    /** The player has let [itemId] go, however its playback ended. */
    fun playbackEnded(itemId: MediaId) = underway.update { it - itemId }

    /**
     * As [refreshWatchState], for the copies of one work, before it is played: continued where the viewer is, not where they
     * were when the source was last asked. The sources are asked at once and given [STATE_PATIENCE_MS] together. One that has
     * not answered by then is not waited for, even where its request cannot be interrupted (Android's are blocking): it is asked
     * beside what waits, not in it. What a source has to be told waits for the next check: that can take longer than a viewer does.
     */
    internal suspend fun refreshWatchStateOf(itemId: MediaId, sources: (SourceId) -> MediaSource?, profile: ProfileId) {
        val beside = CoroutineScope(currentCoroutineContext().minusKey(Job) + SupervisorJob())
        val asked = now()
        val answers = mutableListOf<Triple<WatchStateSyncSource, String, Deferred<SourceUserState?>>>()
        for ((sourceId, copies) in versions(itemId).groupBy { it.version.location.sourceId }) {
            val syncing = sources(sourceId) as? WatchStateSyncSource ?: continue
            if (syncProfileOf(sourceId) != profile || copies.all { it.availability == Availability.UNAVAILABLE }) continue
            // The copy scans compare, where there are several: its record has the history of what was already weighed.
            val path = copies.map { it.version.location.path }.let { paths ->
                paths.firstOrNull { queries.watchSyncOf(profile.value, sourceId.value, it).executeAsOneOrNull() != null } ?: paths.first()
            }
            answers += Triple(syncing, path, beside.async { runCatching { syncing.userState(path) }.getOrNull() })
        }
        try {
            withTimeoutOrNull(STATE_PATIENCE_MS) { answers.forEach { it.third.join() } }
            for ((syncing, path, answer) in answers) {
                // Where there is no answer, what Reflux knows already is what it goes by.
                val state = (if (answer.isCompleted) answer.await() else null) ?: continue
                try {
                    settle(syncing, listOf(CopyUserState(path, state)), asked)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Nor is what cannot be written down a reason not to play.
                }
            }
        } finally {
            beside.cancel()
        }
    }

    /** What [states], asked for at [asked], change here; and what the source has to be told, and for whom. */
    private fun settle(source: WatchStateSyncSource, states: List<CopyUserState>, asked: Long): Pair<ProfileId?, List<PendingSourceUpdate>> {
        if (states.isEmpty()) return null to emptyList()
        val id = source.descriptor.id
        var adopted = false
        val (profile, updates) = database.transactionWithResult {
            val none: Pair<ProfileId?, List<PendingSourceUpdate>> = null to emptyList()
            val profile = syncProfileOf(id) ?: return@transactionWithResult none
            val clearedAt = (queries.profileById(profile.value).executeAsOneOrNull() ?: return@transactionWithResult none).history_cleared_at
            profile to states.mapNotNull { (path, state) ->
                val version = version(StableIds.versionId(MediaLocation(id, path)))?.version ?: return@mapNotNull null
                val before = watchState(version.itemId, profile)
                val update = reconcile(profile, version, state, source, clearedAt, asked)
                if (watchState(version.itemId, profile) != before) adopted = true
                update?.let { PendingSourceUpdate(path, it, version.itemId) }
            }
        }
        if (adopted) quietChanges.tryEmit(Unit)
        return profile to updates
    }

    /**
     * Re-identifies a source from the file listing Reflux already knows, without touching the source.
     * Used after identity corrections; works while the source is offline.
     */
    fun reidentify(sourceId: SourceId): ScanReport = if (source(sourceId)?.isDownloads() == true) {
        // Copies are not identified; they belong where their origins do.
        syncDownloads()
        ScanReport(sourceId, ScanReport.Status.COMPLETED)
    } else {
        reidentifyFromListing(sourceId).also { syncDownloads() }
    }

    private fun reidentifyFromListing(sourceId: SourceId): ScanReport {
        val versions = queries.versionsOfSource(sourceId.value).executeAsList()
        if (versions.any { it.source_identity != null }) {
            val descriptions = queries.catalogDescriptionsOfSource(sourceId.value).executeAsList().associate { it.version_id to it.encoded }
            val entries = versions.mapNotNull { row ->
                val stream = version(VersionId(row.id))?.version ?: return@mapNotNull null
                ScanPlanner.decodeCatalogEntry(row.source_identity ?: return@mapNotNull null, row.path, row.size_bytes, row.modified_at, stream, descriptions[row.id])
            }
            return database.transactionWithResult {
                writer.apply(planner().planCatalog(sourceId, entries, overrides(sourceId), yearHints(sourceId)))
            }
        }
        val files = versions.map { SourceFile(it.path, it.size_bytes, it.modified_at) } +
            queries.externalSubtitlePathsOfSource(sourceId.value).executeAsList().map { SourceFile(it, 0, 0) } +
            queries.artworkPathsOfSource(sourceId.value).executeAsList().map { SourceFile(it, 0, 0) }
        val report = database.transactionWithResult {
            val plan = planner().plan(sourceId, files.distinctBy { it.path }, overrides(sourceId), yearHints(sourceId), sourceName(sourceId))
            writer.apply(plan)
        }
        return report
    }

    private fun sourceName(id: SourceId): String = source(id)?.displayName.orEmpty()

    private fun planner() = ScanPlanner(parser, aliases())

    private fun aliases() = queries.allAliases().executeAsList().associate { it.alias_key to it.canonical_key }

    /** What of the library a plan is made from, besides what the source lists. */
    private data class PlanBasis(
        val aliases: Map<String, String>,
        val overrides: Map<String, IdentityOverride>,
        val yearHints: Map<Pair<ParsedKind, String>, Set<Int>>,
        val sourceName: String,
    )

    private fun planBasis(id: SourceId) = PlanBasis(aliases(), overrides(id), yearHints(id), sourceName(id))

    /**
     * A plan made before the transaction that writes it, which nobody else can write during (B-239): planning a large catalog
     * is seconds on a television. [asItIsNow], asked inside the transaction, is that plan while the library still says what
     * it was made from, and otherwise one made again.
     */
    private inner class PlanAhead(private val id: SourceId, private val make: ScanPlanner.(PlanBasis) -> ScanPlan) {
        private val basis = planBasis(id)
        private val plan = planFrom(basis)

        private fun planFrom(basis: PlanBasis) = ScanPlanner(parser, basis.aliases).make(basis)

        fun asItIsNow(): ScanPlan = planBasis(id).let { if (it == basis) plan else planFrom(it) }
    }

    private fun planAhead(id: SourceId, make: ScanPlanner.(PlanBasis) -> ScanPlan) = PlanAhead(id, make)

    private fun overrides(sourceId: SourceId): Map<String, IdentityOverride> =
        queries.overridesOfSource(sourceId.value).executeAsList().mapNotNull { row ->
            val kind = enumOrNull<ParsedKind>(row.kind) ?: return@mapNotNull null
            row.path to runCatching {
                IdentityOverride(kind, row.title, row.year?.toInt(), row.season?.toInt(), row.episode?.toInt())
            }.getOrElse { return@mapNotNull null }
        }.toMap()

    private fun yearHints(sourceId: SourceId): Map<Pair<ParsedKind, String>, Set<Int>> =
        queries.yearHintsExcludingSource(sourceId.value).executeAsList()
            .groupBy(
                { (if (it.kind == MediaKind.SHOW.name) ParsedKind.EPISODE else ParsedKind.MOVIE) to it.title_key },
                { it.year!!.toInt() },
            )
            .mapValues { it.value.toSet() }

    /** What a player is given for an address of a source, set once by the engine of the platform (B-326). */
    var playable: PlayableAddresses = PlayableAddresses.AsTheyAre

    // Probing ------------------------------------------------------------------------------------

    /**
     * Probes versions that are still described by file-name hints, newest first, on available sources.
     * Returns how many were probed successfully. Failures are remembered until the file changes.
     */
    suspend fun probePending(sources: (SourceId) -> MediaSource?, prober: MediaProber, limit: Int = 50): Int {
        var probed = 0
        for (id in queries.versionsAwaitingProbe(limit.toLong()).executeAsList()) {
            val info = version(VersionId(id)) ?: continue
            val source = sources(info.version.location.sourceId) ?: continue
            val stream = runCatching { prober.probe(playable.media(source.playbackTarget(info.version.location.path))) }.getOrNull()
            if (stream == null) {
                queries.markProbeAttempted(now(), id)
            } else {
                recordProbe(info.version.id, stream.withHints(info.version.stream))
                probed++
            }
        }
        return probed
    }

    /** Stores probed stream information for a version. */
    fun recordProbe(versionId: VersionId, stream: StreamInfo) = database.transaction { writer.recordProbe(versionId, stream) }

    // Identity corrections -----------------------------------------------------------------------

    /** "Identify this movie/show": remembers what a file is and re-identifies its source immediately. */
    fun identify(location: MediaLocation, override: IdentityOverride) {
        queries.upsertOverride(
            location.sourceId.value, location.path, override.kind.name, override.title, override.year?.toLong(),
            override.season?.toLong(), override.episode?.toLong(), now(),
        )
        reidentify(location.sourceId)
    }

    fun clearIdentification(location: MediaLocation) {
        queries.deleteOverride(location.sourceId.value, location.path)
        reidentify(location.sourceId)
    }

    // Reading ------------------------------------------------------------------------------------

    fun movies(scope: LibraryScope = LibraryScope.Unified): List<LibraryEntry> =
        entries(queries.presentMovies(scope.sourceValue, scope.sectionValue, scope.folderValue).executeAsList().map { it.toModel() }, scope)

    fun shows(scope: LibraryScope = LibraryScope.Unified): List<LibraryEntry> =
        entries(queries.presentShows(scope.sourceValue, scope.sectionValue, scope.folderValue).executeAsList().map { it.toModel() }, scope)

    fun recentlyAdded(limit: Int = 20): List<LibraryEntry> =
        queries.datesAdded(null, null, null, limit.toLong()).executeAsList().map { it.owner }.let { order ->
            val items = itemsByIds(order).associateBy { it.id.value }
            entries(order.mapNotNull(items::get))
        }

    /** A work with its display title (provider metadata wins over the parsed title). */
    fun item(id: MediaId): MediaItem? = rawItem(id)?.let { it.withMetadata(metadata(id)) }

    internal fun rawItem(id: MediaId): MediaItem? = queries.itemById(id.value).executeAsOneOrNull()?.toModel()

    fun entry(id: MediaId, scope: LibraryScope = LibraryScope.Unified): LibraryEntry? = item(id)?.let { entries(listOf(it), scope).single() }

    /** A show with its seasons and episodes as [scope] has them: a source's page lists only what is on that source. */
    fun showDetail(showId: MediaId, scope: LibraryScope = LibraryScope.Unified): ShowDetail? {
        val show = item(showId) as? Show ?: return null
        val ordered = orderedSeasons(showId, scope)
        // The show, its seasons, and their episodes in one read: each read of entries costs its queries once.
        val all = entries(listOf(show) + ordered.flatMap { (season, episodes) -> listOf(season) + episodes }, scope).associateBy { it.item.id }
        val seasonDetails = ordered.map { (season, episodes) -> SeasonDetail(season, all.getValue(season.id), episodes.map { all.getValue(it.id) }) }
        val allEpisodes = seasonDetails.flatMap { detail -> detail.episodes.map { it.item as Episode } }
        return ShowDetail(all.getValue(show.id), seasonDetails, NextUp.of(allEpisodes, watchStates()))
    }

    /**
     * A show as a summary needs it (Media Quick View): its own entry, its seasons and episodes as plain items in viewing order,
     * and what to play next. [showDetail] also reads every season's and episode's entry (artwork, watch state, availability),
     * which costs about a millisecond an episode; a long show made Quick View wait for all of it (CACHY-003).
     */
    fun showOutline(showId: MediaId, scope: LibraryScope = LibraryScope.Unified): ShowOutline? {
        val show = item(showId) as? Show ?: return null
        val ordered = orderedSeasons(showId, scope)
        return ShowOutline(entries(listOf(show), scope).single(), ordered, NextUp.of(ordered.flatMap { it.second }, watchStates()))
    }

    /**
     * How many episodes of a show the place [scope] does not have, and the names of the sources that have them (SRC-03); null where
     * it has every one, and in the unified library, which leaves none out.
     */
    fun episodesElsewhere(showId: MediaId, scope: LibraryScope): EpisodesElsewhere? {
        if (scope !is LibraryScope.OfSource) return null
        val outside = queries.episodesOutside(showId.value, scope.sourceValue!!, scope.sectionValue, scope.folderValue).executeAsList()
        if (outside.isEmpty()) return null
        val holders = outside.mapNotNull { it.library_source_id }.toSet()
        return EpisodesElsewhere(
            outside.map { it.item_id }.distinct().size,
            sources().filter { it.id != scope.sourceId && it.id.value in holders }.map { it.displayName },
            here = scope.sourceId.value in holders,
        )
    }

    /** A show's seasons in [scope], specials last, each with its episodes in viewing order. */
    private fun orderedSeasons(showId: MediaId, scope: LibraryScope): List<Pair<Season, List<Episode>>> =
        queries.presentSeasonsOfShow(showId.value, scope.sourceValue, scope.sectionValue, scope.folderValue).executeAsList().map { it.toModel() as Season }
            .sortedBy { if (it.number == 0) Int.MAX_VALUE else it.number }
            .map { season ->
                season to queries.presentEpisodesOfSeason(season.id.value, scope.sourceValue, scope.sectionValue, scope.folderValue).executeAsList()
                    .map { it.toModel() as Episode }.sortedWith(NextUp.episodeOrder)
            }

    /** The versions of a playable work in [scope], with source state, in stable order. */
    fun versions(itemId: MediaId, scope: LibraryScope = LibraryScope.Unified): List<VersionInfo> =
        queries.versionsOfItem(itemId.value, scope.sourceValue, scope.sectionValue, scope.folderValue, ::versionRow).executeAsList().map { it.withDetails() }

    fun version(id: VersionId): VersionInfo? =
        queries.versionById(id.value, ::versionRow).executeAsOneOrNull()?.withDetails()

    private fun VersionInfo.withDetails(): VersionInfo = complete(tracks(version.id.value), subtitles(version.id.value))

    /**
     * Best Version for this device, honoring the user's pinned version.
     *
     * @param resuming false ranks the versions for playing from the start, without regard to which cut
     *   the user is part-way through.
     * @param continuing playback picks up again after an interruption ([WatchRules.resumePosition]).
     * @param preferences the viewer's languages, so that versions are judged by the audio they would play.
     * @param sourceCapabilities what each source really declares. Without it nothing counts on a source converting.
     */
    fun selectVersion(
        itemId: MediaId,
        device: DeviceCapabilities,
        resuming: Boolean = true,
        continuing: Boolean = false,
        preferences: TrackPreferences? = null,
        sourceCapabilities: (SourceId) -> Set<SourceCapability> = { emptySet() },
        scope: LibraryScope = LibraryScope.Unified,
    ): VersionSelection {
        val candidates = versions(itemId, scope).map { VersionCandidate(it.version, it.availability, it.locality, sourceCapabilities(it.version.location.sourceId)) }
        val pinned = queries.preferredVersion(activeProfile().value, itemId.value).executeAsOneOrNull()?.let(::VersionId)
        // A copy on the device is the version it was made from: pinning one is honored by the other, so
        // a pinned version that was downloaded plays from the device rather than being streamed again.
        val preferred = pinned?.let { pin ->
            queries.downloadOfOrigin(pin.value).executeAsOneOrNull()?.toModel()?.let(::copyOf)
                ?.takeIf { it.availability != Availability.UNAVAILABLE }?.version?.id ?: pin
        }
        return VersionSelector.select(candidates, device, preferred, if (resuming) watchState(itemId) else null, continuing, preferences)
    }

    fun setPreferredVersion(itemId: MediaId, versionId: VersionId?) {
        val profile = activeProfile().value
        if (versionId == null) queries.clearPreferredVersion(profile, itemId.value)
        else queries.setPreferredVersion(profile, itemId.value, versionId.value)
    }

    /**
     * Continue Watching: unfinished works and the next episode of started shows, most recent first,
     * one entry per show.
     */
    fun continueWatching(limit: Int = 20): List<LibraryEntry> = continuations(limit).map { it.entry }

    /**
     * What [continueWatching] lists, with what a launcher needs besides: the show an episode belongs to, and
     * when the user last engaged with it. Everything that continues outside the application is derived from
     * this, so there is one rule for what can be continued.
     */
    fun continuations(limit: Int = 20): List<Continuation> {
        val profile = activeProfile()
        val states = watchStates(profile)
        val result = linkedMapOf<MediaId, Pair<MediaItem, Long>>() // keyed by movie or show
        val recent = queries.recentlyPlayed(profile.value, 500, ::Watch_state).executeAsList().map { it.toModel() }
        val items = itemsByIds(recent.map { it.itemId.value }).associateBy { it.id }
        for (state in recent) {
            // Most recent first, so the first state seen for a movie or show is when the user last engaged with it.
            val engaged = state.lastPlayedAtEpochMs ?: continue
            when (val item = items[state.itemId]) {
                is Movie -> if (WatchRules.resumePosition(state) != null && hasVersions(item.id)) result.getOrPut(item.id) { item to engaged }
                is Episode -> if (item.showId !in result) {
                    val episodes = queries.episodesOfShow(item.showId.value).executeAsList().map { it.toModel() as Episode }
                    NextUp.of(episodes, states)?.let { next ->
                        if (hasVersions(next.id)) result[item.showId] = next to engaged
                    }
                }
                else -> Unit
            }
            if (result.size >= limit) break
        }
        val found = result.values.toList()
        val shows = entries(itemsByIds(found.mapNotNull { (it.first as? Episode)?.showId?.value }.distinct())).associateBy { it.item.id }
        return entries(found.map { it.first }).zip(found) { entry, (_, engaged) ->
            Continuation(entry, (entry.item as? Episode)?.let { shows[it.showId] }, engaged)
        }
    }

    /** Deterministic title search across movies, shows, and episodes. */
    fun search(query: String, limit: Int = 50): List<LibraryEntry> = searchFinding(query, limit).first

    /** As [search], with what each work was found by where it was not its title ("Original title: Dark"), by work. */
    internal fun searchFinding(query: String, limit: Int = 50): Pair<List<LibraryEntry>, Map<MediaId, String>> {
        val hits = SearchMatcher.search(query, searchDocuments(), limit)
        val byId = entries(itemsByIds(hits.map { it.document.id.value })).associateBy { it.item.id }
        val found = hits.mapNotNull { hit -> byId[hit.document.id]?.let { it to hit } }
        return found.map { it.first } to found.mapNotNull { (entry, hit) -> hit.foundBy?.let { entry.item.id to it } }.toMap()
    }

    /** What [search] searches, as kept in [searchDocuments] while nothing it is made of has changed. */
    private fun searchDocuments(): List<SearchDocument> {
        val generation = searchGeneration
        searchDocuments?.takeIf { it.first == generation }?.let { return it.second }
        return makeSearchDocuments().also { if (searchGeneration == generation) searchDocuments = generation to it }
    }

    private fun makeSearchDocuments(): List<SearchDocument> {
        val movies = queries.presentMovies(null, null, null).executeAsList()
        val shows = queries.presentShows(null, null, null).executeAsList()
        val episodes = queries.presentPlayables(null, null, null).executeAsList().filter { it.kind == MediaKind.EPISODE.name }
        val metadata = metadataOf((movies + shows + episodes).map { it.id })
        val showTitles = shows.associate { it.id to (metadata[it.id]?.title ?: it.title) }
        fun document(row: Item, kind: MediaKind, aliases: List<String?> = emptyList()): SearchDocument? {
            val meta = metadata[row.id]
            val title = meta?.title ?: row.title.ifEmpty { return null }
            val year = meta?.releaseDate?.year ?: row.year?.toInt()
            // What the work is also called, each with what it is: the show's title for an episode says nothing more than its card does.
            val names = (aliases.map { it to null } + (row.title to "Also known as") + (meta?.originalTitle to "Original title"))
                .filter { (name, _) -> !name.isNullOrEmpty() && name != title }.distinctBy { it.first }
            return SearchDocument(MediaId(row.id), kind, title, year, names.map { it.first!! }, names.map { it.second })
        }
        return movies.mapNotNull { document(it, MediaKind.MOVIE) } +
            shows.mapNotNull { document(it, MediaKind.SHOW) } +
            episodes.mapNotNull { document(it, MediaKind.EPISODE, listOf(showTitles[it.show_id])) }
    }

    /**
     * Deterministic smart search: understands kinds, watch state, quality, genres, people, years, and
     * runtimes ("4k movies I haven't watched", "Nolan movies", "90s comedies under 2 hours"). Queries with
     * nothing structured fall back to title search. The interpretation is returned for display.
     */
    fun smartSearch(query: String, limit: Int = 100): SmartSearchResult = smartReading().search(query, limit)

    /** For a page that asks several smart searches at once: they share one reading of the library ([SmartReading]). */
    fun smartReading(): SmartReading = SmartReading(this, smartSearch)

    internal fun thisYear(): Int = yearOf(now())

    internal fun episodeEntries(): List<LibraryEntry> =
        entries(queries.presentPlayables(null, null, null).executeAsList().filter { it.kind == MediaKind.EPISODE.name }.map { it.toModel() })

    /** What smart search knows of the library, as kept in [catalogFacts] while nothing it is made of has changed. */
    internal fun catalogFacts(): CatalogFacts {
        val generation = searchGeneration
        catalogFacts?.takeIf { it.first == generation }?.let { return it.second }
        return smartSearch.catalogFacts(presentGenres()).also { if (searchGeneration == generation) catalogFacts = generation to it }
    }

    /** The genres of the films and shows there are, as their pages show them. */
    private fun presentGenres(): Set<String> =
        metadataOf((queries.presentMovies(null, null, null).executeAsList() + queries.presentShows(null, null, null).executeAsList()).map { it.id }).values.flatMapTo(HashSet()) { it.genres }

    /** Versions whose identification is weak, for diagnostics and the Identify flow. */
    fun lowConfidence(): List<VersionInfo> =
        queries.lowConfidenceVersions(WEAK_CONFIDENCE).executeAsList().mapNotNull { version(VersionId(it.id)) }

    /** Emits whenever library contents change, whether a source is there, or what was watched elsewhere, so UIs can refresh. */
    fun changes(): Flow<Unit> = merge(queries.anyPlayables().asFlow().map { }, quietChanges)

    // Watch state and favorites --------------------------------------------------------------------

    /** A work's state for [profile], the active one unless another is named. */
    fun watchState(itemId: MediaId, profile: ProfileId = activeProfile()): WatchState? =
        queries.watchStateOf(profile.value, itemId.value).executeAsOneOrNull()?.toModel()

    override fun progress(itemId: MediaId, positionMs: Long, durationMs: Long?) = progress(itemId, positionMs, durationMs, null)

    override fun stopped(itemId: MediaId, positionMs: Long, durationMs: Long?) = stopped(itemId, positionMs, durationMs, null)

    /**
     * Periodic playback progress (see [WatchRules.onProgress]). The state is the work's, in [profile]: the one a
     * playback started in, which a profile switch while it plays does not change ([SyncingWatchReporter]); [version]
     * is the copy that is playing, whose timeline the position is on.
     */
    fun progress(itemId: MediaId, positionMs: Long, durationMs: Long?, version: MediaVersion?, profile: ProfileId = activeProfile()) =
        saveWatchState(WatchRules.onProgress(watchState(itemId, profile), itemId, positionMs, durationMs, now(), version), profile)

    /** End of a playback session (see [WatchRules.onStop]), in [profile] as for [progress]. */
    fun stopped(itemId: MediaId, positionMs: Long, durationMs: Long?, version: MediaVersion?, profile: ProfileId = activeProfile()) =
        saveWatchState(WatchRules.onStop(watchState(itemId, profile), itemId, positionMs, durationMs, now(), version), profile)

    /** Marks a work as watched or unwatched for the active profile. Shows and seasons apply to all their episodes. */
    fun setWatched(itemId: MediaId, watched: Boolean) = database.transaction {
        val profile = activeProfile()
        for (id in playableIdsOf(itemId)) {
            val previous = watchState(id, profile)
            saveWatchState(if (watched) WatchRules.markWatched(previous, id, now()) else WatchRules.markUnwatched(previous, id, now()), profile)
        }
    }

    /** One of Reflux's own preferences, or null when the viewer never chose ([setSetting]). */
    fun setting(key: String): String? = queries.settingValue(key).executeAsOneOrNull()

    /** Keeps one of Reflux's own preferences; null forgets it, so its default applies again. */
    fun setSetting(key: String, value: String?) {
        if (value == null) queries.deleteSetting(key) else queries.setSetting(key, value)
    }

    /** [addedAt] is for one put back after it was removed (UX-03): when it was first added, which is its place among the others. */
    fun setFavorite(itemId: MediaId, favorite: Boolean, addedAt: Long? = null) {
        val profile = activeProfile().value
        if (favorite) queries.insertFavorite(profile, itemId.value, addedAt ?: now()) else queries.deleteFavorite(profile, itemId.value)
    }

    /** When [itemId] became one of the active profile's favorites; null when it is none. */
    fun favoriteSince(itemId: MediaId): Long? = queries.allFavorites(activeProfile().value).executeAsList().firstOrNull { it.item_id == itemId.value }?.added_at

    /**
     * Whether [itemId] is one of the active profile's favorites, whether or not anything can play it: a favorite stays
     * when its only source goes (B-033), so that it is there again if the work comes back, until the viewer removes it.
     */
    fun isFavorite(itemId: MediaId): Boolean = queries.allFavorites(activeProfile().value).executeAsList().any { it.item_id == itemId.value }

    /** The active profile's favorites, most recently added first. */
    fun favorites(): List<LibraryEntry> {
        val order = queries.allFavorites(activeProfile().value).executeAsList().map { it.item_id }.let { all -> outOfView(all).let { gone -> all.filter { it !in gone } } }
        val items = itemsByIds(order).associateBy { it.id.value }
        return entries(order.mapNotNull { items[it] })
    }

    internal fun saveWatchState(state: WatchState, profile: ProfileId = activeProfile()) = queries.save(state, profile)

    internal fun playableIdsOf(itemId: MediaId): List<MediaId> = when (val item = item(itemId)) {
        is Show -> queries.episodesOfShow(item.id.value).executeAsList().map { MediaId(it.id) }
        is Season -> queries.episodesOfShow(item.showId.value).executeAsList()
            .filter { it.season_id == item.id.value }.map { MediaId(it.id) }
        null -> emptyList()
        else -> listOf(itemId)
    }

    // Helpers ------------------------------------------------------------------------------------

    private fun watchStates(profile: ProfileId = activeProfile()): Map<MediaId, WatchState> =
        queries.allWatchStates(profile.value).executeAsList().associate { MediaId(it.item_id) to it.toModel() }

    private fun tracks(versionId: String) = queries.tracksOfVersion(versionId).executeAsList()

    private fun subtitles(versionId: String) = queries.externalSubtitlesOfVersion(versionId).executeAsList()

    private fun metadataOf(ids: List<String>): Map<String, ItemMetadata> = resolvedMetadata(ids, QUERY_CHUNK)

    internal fun itemsByIds(ids: List<String>): List<MediaItem> =
        ids.chunked(QUERY_CHUNK).flatMap { queries.itemsByIds(it).executeAsList() }.map { it.toModel() }

    private fun hasVersions(id: MediaId): Boolean = queries.itemHasVersions(id.value).executeAsOne()

    internal fun entries(items: List<MediaItem>, scope: LibraryScope = LibraryScope.Unified): List<LibraryEntry> {
        if (items.isEmpty()) return emptyList()
        val ids = items.map { it.id.value }
        val episodes = presentEpisodes(items, scope)
        val availability = itemAvailability(items, episodes, scope)
        val profile = activeProfile().value
        val favorites = queries.allFavorites(profile).executeAsList().map { it.item_id }.toSet()
        val states = ids.chunked(QUERY_CHUNK).flatMap { queries.watchStatesOfItems(profile, it).executeAsList() }
            .associate { it.item_id to it.toModel() }
        val played = if (episodes.isEmpty()) emptyMap() else queries.allWatchStates(profile).executeAsList().associateBy { it.item_id }
        val metadata = metadataOf(ids)
        // Each kind of picture by the artwork precedence (core ArtworkPrecedence): the sources' own, the oldest
        // source first, then the provider's. Never the order they were scanned in.
        val ranks = sourceRanks()
        val rowsOf = ids.chunked(QUERY_CHUNK).flatMap { queries.artworkOfItems(it).executeAsList() }.groupBy { it.item_id }
        // What the viewer chose comes before all of it and is not touched by a refresh (PERS-02).
        val chosen = queries.artworkChoices().executeAsList().groupBy { it.item_id }
        val artwork = (rowsOf.keys + ids.filter { it in chosen }).associateWith { id ->
            ArtworkPrecedence.choose(rowsOf[id].orEmpty().mapNotNull { row -> row.offer(ranks) } + chosen[id].orEmpty().mapNotNull { it.offer() })
                .mapValues { it.value.locator }
        }
        return items.map { item ->
            val itemMetadata = metadata[item.id.value]
            LibraryEntry(
                item = item.withMetadata(itemMetadata),
                artwork = artwork[item.id.value].orEmpty(),
                watchState = states[item.id.value],
                availability = availability(item),
                favorite = item.id.value in favorites,
                metadata = itemMetadata,
                episodes = if (item is Show || item is Season) episodes[item.id.value].orEmpty().let { all ->
                    val states = all.mapNotNull(played::get)
                    EpisodeProgress(all.size, states.count { it.completed != 0L }, states.count { it.completed == 0L && it.position_ms > 0 }, states.mapNotNull { it.last_played_at }.maxOrNull())
                } else null,
            )
        }
    }

    /** The episodes in [scope] of every show and season of [items], by show and by season. */
    private fun presentEpisodes(items: List<MediaItem>, scope: LibraryScope): Map<String, List<String>> {
        val shows = items.mapNotNull { item -> (item as? Show)?.id?.value ?: (item as? Season)?.showId?.value }.distinct()
        val episodes = shows.chunked(QUERY_CHUNK).flatMap { queries.presentEpisodesOfShows(it, scope.sourceValue, scope.sectionValue, scope.folderValue).executeAsList() }
        return episodes.flatMap { listOf(it.show_id!! to it.id, it.season_id!! to it.id) }.groupBy({ it.first }, { it.second })
    }

    /**
     * Availability per item: available if any version is, unknown if any might be, otherwise unavailable. Read for
     * [items] alone, and for a show or a season through its episodes in [scope]: what a listing shows, not the whole
     * library, which every listing used to read (B-006).
     */
    private fun itemAvailability(items: List<MediaItem>, episodesByParent: Map<String, List<String>>, scope: LibraryScope): (MediaItem) -> Availability {
        val wanted = (items.filter { it !is Show && it !is Season }.map { it.id.value } + episodesByParent.values.flatten()).distinct()
        val byItem = wanted.chunked(QUERY_CHUNK).flatMap { queries.itemAvailabilityOf(it, scope.sourceValue, scope.sectionValue, scope.folderValue).executeAsList() }
            .groupBy({ it.item_id }, { enumOrNull<Availability>(it.availability) ?: Availability.UNKNOWN })
        fun combine(values: List<Availability>): Availability = when {
            Availability.AVAILABLE in values -> Availability.AVAILABLE
            Availability.UNKNOWN in values -> Availability.UNKNOWN
            else -> Availability.UNAVAILABLE
        }
        return { item ->
            when (item) {
                is Show, is Season -> combine(episodesByParent[item.id.value].orEmpty().flatMap { byItem[it].orEmpty() })
                else -> combine(byItem[item.id.value].orEmpty())
            }
        }
    }

    companion object {
        /** How long a source is waited for to say where a work stands, as it is played. */
        const val STATE_PATIENCE_MS = 1_500L

        /** Stays below SQLite's historical limit of 999 bound parameters. */
        private const val QUERY_CHUNK = 500

        /** The calendar year of an epoch-millisecond timestamp (UTC). */
        internal fun yearOf(epochMs: Long): Int = dateOf(epochMs).year

        /** The UTC calendar date of an epoch-millisecond timestamp (proleptic Gregorian, civil-from-days). */
        internal fun dateOf(epochMs: Long): CalendarDate {
            val days: Long = epochMs.floorDiv(86_400_000L) + 719_468L
            val era: Long = days.floorDiv(146_097L)
            val dayOfEra: Long = days - era * 146_097L
            val yearOfEra: Long = (dayOfEra - dayOfEra / 1_460L + dayOfEra / 36_524L - dayOfEra / 146_096L) / 365L
            val dayOfYear: Long = dayOfEra - (365L * yearOfEra + yearOfEra / 4L - yearOfEra / 100L)
            val mp: Long = (5L * dayOfYear + 2L) / 153L
            val day = (dayOfYear - (153L * mp + 2L) / 5L + 1L).toInt()
            val month = if (mp < 10L) (mp + 3L).toInt() else (mp - 9L).toInt()
            val year = (yearOfEra + era * 400L).toInt() + if (month <= 2) 1 else 0
            return CalendarDate(year, month, day)
        }
    }
}
