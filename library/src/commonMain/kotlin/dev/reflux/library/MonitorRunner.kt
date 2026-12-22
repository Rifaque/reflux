package dev.reflux.library

import dev.reflux.core.model.ProfileId
import dev.reflux.core.model.SourceId
import dev.reflux.core.source.ChangeSignal
import dev.reflux.core.source.ChangeSignalSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** What the system did with a notification. */
sealed interface PostResult {
    data object Posted : PostResult

    /** The system does not allow it (permission refused, notifications off, no way to show one): the history has it (AC-NOTIF-01-2). */
    data class Blocked(val reason: String) : PostResult
}

/**
 * Where an event is told outside Reflux: Android's channel, Windows' toast, the freedesktop service (NOTIF-01). An event is posted
 * under a name made from [NewsEvent.id], so that posting it again replaces it and never repeats it (NOTIF-05).
 */
fun interface NotificationSink {
    suspend fun post(event: NewsEvent, text: NewsText): PostResult
}

/**
 * Keeps two processes from writing the library together (AC-BG-01-4): a worker holds it for a pass, and an application that starts
 * asks it to yield. The in-process mutex of [MonitorRunner] keeps two passes of one process apart.
 */
interface PassLock {
    fun tryAcquire(): Boolean
    fun release()

    /** Whether an application asked the pass to end. */
    fun yieldRequested(): Boolean

    object None : PassLock {
        override fun tryAcquire() = true
        override fun release() = Unit
        override fun yieldRequested() = false
    }
}

/** How often each source is really read (BG-06), as the sources' own signals allow. */
data class MonitorPolicy(
    /** A source that says nothing moved is read whole after this long anyway, in case it never moves its counter (AC-BG-06-2). */
    val backstopMs: Long = 12L * 3_600_000,
    /** A source with no signal is read whole this often; a folder on the device is cheap enough to read at every pass. */
    val unknownPaceMs: (SourceRecord) -> Long = { if (it.type == "local") 0 else 2L * 3_600_000 },
    /** Passes that find a source away before it is told (NOTIF-04). */
    val failuresBeforeTold: Int = 3,
) {
    fun due(record: SourceRecord, state: MonitorState?, signal: ChangeSignal, now: Long): Boolean {
        val read = state?.lastFullReadAt ?: return true
        return when (signal) {
            is ChangeSignal.Changed -> true
            ChangeSignal.Unchanged -> now - read >= backstopMs
            ChangeSignal.Unknown -> now - read >= unknownPaceMs(record)
        }
    }
}

/** What the system says about the moment a pass runs. */
data class RunConditions(
    val metered: Boolean = false,
    /** Local time's difference from UTC at [now], for quiet hours. */
    val utcOffsetMs: Long = 0,
)

data class PassResult(
    val skipped: Skipped? = null,
    val read: Int = 0,
    val unchanged: Int = 0,
    val locked: Int = 0,
    val events: Int = 0,
    val told: Int = 0,
    val yielded: Boolean = false,
) {
    enum class Skipped { NOT_WANTED, METERED, BUSY, APP_OPEN }
}

/**
 * One monitor pass (BG-01): asks each source whether anything moved, reads those that say so, finds what is new, writes it once for
 * each profile that is told, and tells it. Safe to end at any point: what was found is written in one step with what it was found
 * in, and what was written is told until it is told (at least once, under one name, so never twice on the screen).
 *
 * It never asks for a sign-in and never makes a source whose store is locked or whose connection could not be opened: a source that
 * cannot be had is left as it was, not marked signed out (SEC-02, AC-SEC-02-1). The same code runs on every platform; only the
 * schedule, the [sink] and the [lock] differ.
 */
class MonitorRunner(
    private val library: Library,
    private val registry: SourceRegistry,
    private val sink: NotificationSink,
    private val lock: PassLock = PassLock.None,
    private val policy: MonitorPolicy = MonitorPolicy(),
    /** Whether the store that holds a source's sign-in cannot be asked now (a locked keyring): its source is left alone. */
    private val locked: (SourceId) -> Boolean = { false },
    /** Whether an application of this device is open, which does its own watching. */
    private val appOpen: () -> Boolean = { false },
    private val report: (String, Throwable) -> Unit = { _, _ -> },
    /** For tests: runs after a reading was written and before what it found is. */
    internal val afterRead: suspend (SourceId) -> Unit = {},
) {
    private val running = Mutex()

    suspend fun runOnce(conditions: RunConditions = RunConditions()): PassResult {
        if (!library.monitoringWanted()) return PassResult(PassResult.Skipped.NOT_WANTED)
        if (library.deviceNotificationPrefs().unmeteredOnly && conditions.metered) return PassResult(PassResult.Skipped.METERED)
        if (appOpen()) return PassResult(PassResult.Skipped.APP_OPEN)
        if (!running.tryLock()) return PassResult(PassResult.Skipped.BUSY)
        try {
            if (!lock.tryAcquire()) return PassResult(PassResult.Skipped.BUSY)
            try {
                return pass(conditions)
            } finally {
                lock.release()
            }
        } finally {
            running.unlock()
        }
    }

    /**
     * Tells what is pending without reading any source: for an event that the application itself wrote (a download that finished or
     * stopped, NOTIF-03), which should not wait for the next hourly check. The same rules as a pass: a PIN, the profile's kinds, muted
     * sources and quiet hours. Returns how many were handed to the system.
     */
    suspend fun tellPending(conditions: RunConditions = RunConditions()): Int = running.withLock { deliver(conditions) }

    private suspend fun pass(conditions: RunConditions): PassResult {
        var result = PassResult()
        val outcomes = mutableMapOf<SourceId, ScanReport.Status>()
        for (record in library.sources()) {
            if (lock.yieldRequested()) return result.copy(yielded = true)
            if (!record.included || record.type == "downloads" || record.signInRequired && library.monitorState(record.id)?.outageTold == true) continue
            if (locked(record.id)) {
                result = result.copy(locked = result.locked + 1)
                continue
            }
            val source = registry.resolve(record.id) ?: continue
            val step = yielding { check(record, source) } ?: return result.copy(yielded = true)
            step.status?.let { outcomes[record.id] = it }
            result = result.copy(read = result.read + step.read, unchanged = result.unchanged + step.unchanged, events = result.events + step.events)
        }
        applyOutcomes(outcomes)
        return result.copy(told = deliver(conditions))
    }

    private class Step(val status: ScanReport.Status?, val read: Int, val unchanged: Int, val events: Int)

    private suspend fun check(record: SourceRecord, source: dev.reflux.core.source.MediaSource): Step {
        val now = library.now()
        val state = library.monitorState(record.id)
        val signal = if (state != null && source is ChangeSignalSource) {
            try {
                source.changeSignal(state.watermark)
            } catch (e: CancellationException) {
                throw e
            } catch (ignored: Exception) {
                // A signal that could not be had is no signal: the source is read whole, which notices what changed anyway.
                ChangeSignal.Unknown
            }
        } else {
            ChangeSignal.Unknown
        }
        if (state != null && !policy.due(record, state, signal, now)) {
            library.putMonitorState(state.copy(lastCheckAt = now))
            return Step(null, 0, 1, 0)
        }
        val scan = try {
            library.scan(source)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            report("A background check of a ${record.type} source failed (${e::class.simpleName})", e)
            return Step(ScanReport.Status.UNAVAILABLE, 0, 0, 0)
        }
        if (scan.status != ScanReport.Status.COMPLETED) return Step(scan.status, 0, 0, 0)
        afterRead(record.id)
        val facts = library.monitorFacts(record.id)
        val drafts = if (state?.baselineAt == null) emptyList() else EventDetector.detect(facts, library.knownWork(), record.id.value, record.displayName, now / DAY_MS)
        val watermark = (signal as? ChangeSignal.Changed)?.watermark ?: state?.watermark
        library.commitFinding(
            record.id, facts, drafts,
            MonitorState(record.id.value, state?.baselineAt ?: now, watermark, now, now, if (drafts.isNotEmpty()) now else state?.lastChangedAt, state?.failures ?: 0, state?.outageStartedAt, state?.outageTold ?: false),
        )
        return Step(ScanReport.Status.COMPLETED, 1, 0, drafts.size)
    }

    /** Away for several passes is told once, and its end once; every source away at once is the network, not the sources (NOTIF-04). */
    private fun applyOutcomes(outcomes: Map<SourceId, ScanReport.Status>) {
        val networkAway = outcomes.size >= 2 && outcomes.values.all { it != ScanReport.Status.COMPLETED }
        val now = library.now()
        for ((id, status) in outcomes) {
            val state = library.monitorState(id) ?: continue
            val record = library.source(id) ?: continue
            when {
                status == ScanReport.Status.COMPLETED -> if (state.outageStartedAt != null) {
                    if (state.outageTold && !record.signInRequired) tellSource(id, record.displayName, NewsKind.SOURCE_RESTORED, "src:${id.value}:restored:${state.outageStartedAt}")
                    library.putMonitorState(state.copy(failures = 0, outageStartedAt = null, outageTold = false))
                }
                networkAway -> Unit
                record.signInRequired -> if (!state.outageTold) {
                    tellSource(id, record.displayName, NewsKind.SIGN_IN_ENDED, "src:${id.value}:signin:${state.outageStartedAt ?: now}")
                    library.putMonitorState(state.copy(outageStartedAt = state.outageStartedAt ?: now, outageTold = true))
                }
                else -> {
                    val failures = state.failures + 1
                    val started = state.outageStartedAt ?: now
                    val tell = failures >= policy.failuresBeforeTold && !state.outageTold
                    if (tell) tellSource(id, record.displayName, NewsKind.SOURCE_UNAVAILABLE, "src:${id.value}:unavailable:$started")
                    library.putMonitorState(state.copy(failures = failures, outageStartedAt = started, outageTold = state.outageTold || tell))
                }
            }
        }
    }

    private fun tellSource(id: SourceId, name: String, kind: NewsKind, key: String) = library.database.transaction {
        for (profile in library.profilesSeeing(id)) {
            val prefs = library.notificationPrefs(profile)
            if (prefs.enabled && kind in prefs.kinds) library.recordNews(profile, id.value, NewsDraft(kind, key, name, "", null, null, null, 1, null, listOf(key)), library.now())
        }
    }

    /** Tells what is pending, by each profile's choices (NOTIF-06, D-29). Returns how many were handed to the system. */
    private suspend fun deliver(conditions: RunConditions): Int {
        val device = library.deviceNotificationPrefs()
        val minute = (((library.now() + conditions.utcOffsetMs) / 60_000) % 1_440).toInt().let { if (it < 0) it + 1_440 else it }
        var told = 0
        for (event in library.pendingNews()) {
            val prefs = library.notificationPrefs(event.profile)
            val pin = library.profile(event.profile)?.hasPin == true
            val outcome = when {
                pin -> Delivery.WITHHELD
                !prefs.enabled || event.kind !in prefs.kinds || event.sourceId in prefs.mutedSources -> Delivery.MUTED
                device.quiet(minute) -> continue
                else -> when (sink.post(event, NewsText.of(event))) {
                    PostResult.Posted -> Delivery.DELIVERED.also { told++ }
                    is PostResult.Blocked -> Delivery.BLOCKED
                }
            }
            library.setNewsDelivery(event.id, outcome)
        }
        for (profile in library.profiles()) library.trimNews(profile.id)
        return told
    }

    /** Runs [block] until it ends or an application asks for the library: then it is cancelled and null is returned. */
    private suspend fun <T> yielding(block: suspend () -> T): T? = coroutineScope {
        val work = async { block() }
        val watch = launch {
            while (isActive) {
                delay(YIELD_POLL_MS)
                if (lock.yieldRequested()) {
                    work.cancel()
                    return@launch
                }
            }
        }
        try {
            work.await()
        } catch (e: CancellationException) {
            if (lock.yieldRequested()) null else throw e
        } finally {
            watch.cancel()
        }
    }

    private companion object {
        const val DAY_MS = 86_400_000L
        const val YIELD_POLL_MS = 250L
    }
}

internal fun Library.profilesSeeing(source: SourceId): List<ProfileId> = database.monitorQueries.profilesSeeing(source.value).executeAsList().map(::ProfileId)
