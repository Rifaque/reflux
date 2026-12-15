package dev.reflux.library

import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaVersion
import dev.reflux.core.model.ProfileId
import dev.reflux.core.model.SourceId
import dev.reflux.core.playback.WatchReporter
import dev.reflux.core.source.MediaSource
import dev.reflux.core.source.WatchStateSyncSource
import dev.reflux.core.watch.Handoff
import dev.reflux.core.watch.SourceUpdate
import dev.reflux.core.watch.TimelineMatch
import dev.reflux.core.watch.WatchRules
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Reports playback to the library and, when the playing version lives on a source that keeps its own watch
 * state (a media server), to that source as well. The library is always updated first and synchronously;
 * source reports are best-effort and never block or fail playback. They reach the source one at a time and
 * in the order they were made, so that a stop is never overtaken by the progress report before it.
 *
 * Like any [WatchReporter], it is called by one caller at a time.
 */
class SyncingWatchReporter(
    private val library: Library,
    private val version: MediaVersion,
    private val source: MediaSource?,
    private val scope: CoroutineScope,
    /**
     * Whose playback this is: the profile active when it started. Every report goes there, whichever profile is
     * active by the time it is made, so a playback never changes hands (docs/product/WATCH_STATE.md, "Profiles").
     */
    val profile: ProfileId = library.activeProfile(),
) : WatchReporter {
    override fun progress(itemId: MediaId, positionMs: Long, durationMs: Long?) {
        library.underway.update { it + itemId }
        library.progress(itemId, positionMs, durationMs, version, profile)
        val told = held(itemId, positionMs)
        sync { it.reportProgress(version.location.path, reported(it, told, durationMs), paused = false) }
    }

    override fun stopped(itemId: MediaId, positionMs: Long, durationMs: Long?) {
        library.stopped(itemId, positionMs, durationMs, version, profile)
        library.underway.update { it - itemId }
        // A playback that finished (as Reflux records it, by its own rule) is reported as having reached the
        // end of the source's copy, so that the source counts it watched by its own rule, as its own clients
        // do; any other stop is a position.
        val end = (version.stream.durationMs ?: durationMs)
            ?.takeIf { WatchRules.isCompletedAt(positionMs, durationMs ?: version.stream.durationMs) }
            ?.let { maxOf(positionMs, it) }
        val told = held(itemId, positionMs)
        sync { it.reportStopped(version.location.path, end ?: reported(it, told, durationMs)) }
    }

    /**
     * Where the source is told the viewer is: the place Reflux still holds for the work when that is a place worth
     * resuming on this copy's timeline (the first minute of starting over keeps it, [WatchRules.onProgress]), so
     * the source does not record a few seconds and hand them back at the next scan as news; else the playback's own.
     */
    private fun held(itemId: MediaId, positionMs: Long): Long {
        val state = library.watchState(itemId, profile)
        return when (Handoff.relation(state, version)) {
            null, TimelineMatch.DIFFERENT -> positionMs
            else -> state!!.positionMs
        }
    }

    /** A position as the source is told it: never far enough for the source to count the work watched by itself. */
    private fun reported(source: WatchStateSyncSource, positionMs: Long, durationMs: Long?): Long =
        WatchRules.reportedPosition(positionMs, version.stream.durationMs ?: durationMs, source.marksPlayedPast)

    private var lastReport: Job? = null

    private fun sync(action: suspend (WatchStateSyncSource) -> Unit) {
        val syncing = source as? WatchStateSyncSource ?: return
        // A guest's viewing is told to nobody (PROF-01).
        if (!library.mayTellServers(profile)) return
        // A source's account belongs to one profile: another profile's viewing is never told to it.
        if (library.syncProfileOf(syncing.descriptor.id) != profile) return
        val previous = lastReport
        lastReport = scope.launch {
            previous?.join()
            bestEffort { action(syncing) }
        }
    }
}

/**
 * Marks a work (or every episode of a show or season) watched or unwatched in Reflux, then on every syncing
 * source that holds one of its versions. Returns the number of source updates that failed (e.g. offline).
 *
 * [kept] is called once it is kept here, before any source is told: a slow server never delays what the viewer sees (UX-02).
 */
suspend fun Library.setWatchedEverywhere(itemId: MediaId, watched: Boolean, kept: () -> Unit = {}, sources: (SourceId) -> MediaSource?): Int {
    val profile = activeProfile()
    setWatched(itemId, watched)
    kept()
    var failures = 0
    for (playable in playableIdsOf(itemId)) {
        for (info in versions(playable)) {
            // Only the active profile's own accounts are told: another profile's server record is not this viewer's.
            if (!mayTellServers(profile)) continue
            if (syncProfileOf(info.version.location.sourceId) != profile) continue
            val source = sources(info.version.location.sourceId) as? WatchStateSyncSource ?: continue
            if (!bestEffort { source.setPlayed(info.version.location.path, watched) }) failures++
        }
    }
    return failures
}

/** Something a source has not heard of yet about the item at [path]. */
internal data class PendingSourceUpdate(val path: String, val update: SourceUpdate, val itemId: MediaId)

/**
 * Tells a source what changed in Reflux while the two were out of step: what was watched or marked on
 * another copy, or while the source was away. What cannot be delivered stays pending for the next scan.
 *
 * [settledAt] is when the updates were worked out, and what they are marked with: telling a slow source takes a while, and
 * what the viewer does meanwhile is not in what it was told.
 */
internal suspend fun Library.deliver(source: MediaSource, updates: List<PendingSourceUpdate>, profile: ProfileId?, settledAt: Long) {
    val syncing = source as? WatchStateSyncSource ?: return
    profile ?: return
    // Whatever was left unsaid for a guest is not said (PROF-01).
    if (!mayTellServers(profile)) return
    for ((path, update) in updates) {
        // Before it is sent: an update can arrive and its answer be lost.
        told.update { it + (Triple(profile, source.descriptor.id, path) to (update to now())) }
        val delivered = bestEffort {
            update.played?.let { syncing.setPlayed(path, it) }
            update.positionMs?.let { syncing.updatePosition(path, it) }
        }
        if (delivered) queries.markWatchSyncReconciled(settledAt, profile.value, source.descriptor.id.value, path)
    }
}

private suspend fun bestEffort(action: suspend () -> Unit): Boolean = try {
    action()
    true
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    false
}
