package dev.reflux.library

import dev.reflux.core.model.MediaId
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.WatchState
import dev.reflux.core.source.MediaSource
import dev.reflux.core.source.WatchStateSyncSource
import dev.reflux.core.watch.WatchRules

/**
 * What the active profile had watched of a work, or of each episode of a show or season, before it was marked as a whole: the
 * way to put every one of them back as it was, not all of them as unwatched or all of them as watched.
 */
class WatchSnapshot internal constructor(private val states: Map<MediaId, WatchState?>) {
    /** How many of the works are changed by marking them all [watched]: those that are not so already. */
    fun changedBy(watched: Boolean): Int = states.values.count { (it?.completed == true) != watched }

    internal val entries: Set<Map.Entry<MediaId, WatchState?>> get() = states.entries
}

/** What [itemId] has watched now: each episode of a show or season, or the work itself. */
fun Library.watchSnapshot(itemId: MediaId): WatchSnapshot = WatchSnapshot(playableIdsOf(itemId).associateWith { watchState(it) })

/**
 * Puts every work of [snapshot] back as it was, here and on the sources that keep their own watch state, and returns how many of
 * those could not be told. Works that were never begun go back to unwatched.
 */
suspend fun Library.restoreWatch(snapshot: WatchSnapshot, sources: (SourceId) -> MediaSource?, kept: () -> Unit = {}): Int {
    val profile = activeProfile()
    val before = database.transactionWithResult {
        snapshot.entries.associate { (id, former) ->
            val current = watchState(id, profile)
            val at = now()
            saveWatchState(former?.copy(updatedAtEpochMs = at) ?: WatchRules.markUnwatched(current, id, at), profile)
            id to (current?.completed == true)
        }
    }
    kept()
    var failures = 0
    for ((id, former) in snapshot.entries) {
        val played = former?.completed == true
        // What the sources were told was the mark: only those that were changed are told again.
        if (before[id] == played) continue
        for (info in versions(id)) {
            if (syncProfileOf(info.version.location.sourceId) != profile) continue
            val source = sources(info.version.location.sourceId) as? WatchStateSyncSource ?: continue
            try {
                source.setPlayed(info.version.location.path, played)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                failures++
            }
        }
    }
    return failures
}
