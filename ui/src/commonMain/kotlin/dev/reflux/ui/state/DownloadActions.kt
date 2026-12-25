package dev.reflux.ui.state

import dev.reflux.core.model.MediaId
import dev.reflux.core.offline.FinishedPolicy
import dev.reflux.core.offline.QueueMove
import dev.reflux.library.NextEpisodesReport
import dev.reflux.library.ReplaceStart
import dev.reflux.library.Offline
import dev.reflux.library.keepDownload
import dev.reflux.library.keepNextEpisodes
import dev.reflux.library.setAutomaticLimitBytes
import dev.reflux.library.setDownloadPrivate
import dev.reflux.library.scheduleFinishedRemovals
import dev.reflux.library.setFinishedPolicy
import dev.reflux.library.undoFinishedRemovals
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext

// What the Downloads page does, each bound to the active profile by the library (the keeping, the queue and the rules are the library's
// own; nothing here decides them). Each one reads the page again when it is done.

private fun AppState.changeKeeping(change: suspend (Offline) -> Unit): Job = attempt(Problems.DOWNLOAD_NOT_CHANGED) {
    val offline = platform.offline ?: return@attempt
    withContext(background) { change(offline) }
    invalidate()
}

/** The active profile lets go of a copy: its file goes only when nobody else keeps it (PROF-03). */
fun AppState.releaseDownload(id: String): Job = releaseDownloads(listOf(id))

/** One that is being exported is let go of there first: a file that is open is not removed on Windows. */
fun AppState.releaseDownloads(ids: List<String>): Job = changeKeeping {
    platform.transfer?.exporter?.letGo(ids)
    it.release(ids)
}

/** The active profile keeps a copy that is already there, so that it stays when others let go. A guest keeps nothing. */
fun AppState.keepDownloadToo(id: String): Job = changeKeeping { library.keepDownload(id) }

fun AppState.makeDownloadPrivate(id: String, private: Boolean): Job = changeKeeping { library.setDownloadPrivate(id, private) }

fun AppState.moveDownload(id: String, move: QueueMove): Job = changeKeeping { it.move(id, move) }

fun AppState.pauseAllDownloads(): Job = changeKeeping { it.pauseAll() }

fun AppState.resumeAllDownloads(): Job = changeKeeping { it.resumeAll() }

fun AppState.retryAllFailedDownloads(): Job = changeKeeping { it.retryAllFailed() }

fun AppState.chooseFinishedPolicy(policy: FinishedPolicy): Job = changeKeeping {
    library.setFinishedPolicy(policy)
    // "Remove after watching" chooses what is finished at once, to go in a day, and can be undone until then.
    if (policy == FinishedPolicy.REMOVE) library.scheduleFinishedRemovals() else library.undoFinishedRemovals()
}

fun AppState.undoRemovals(ids: List<String>? = null): Job = changeKeeping { library.undoFinishedRemovals(ids) }

/** Removes the finished copies the viewer was offered, once they say so: each is let go like any other. */
fun AppState.removeOffered(ids: List<String>): Job = releaseDownloads(ids)

fun AppState.limitAutomaticDownloads(bytes: Long?): Job = changeKeeping {
    library.setAutomaticLimitBytes(bytes)
    it.conditionsChanged()
}

/**
 * Switches keeping the next episodes ready on for [show], [ahead] of them, or off with null, and, when on, asks at once what that
 * adds. [told] receives what was added and why it stopped short, to be said on the page.
 */
fun AppState.keepNextEpisodesOf(show: MediaId, ahead: Int?, told: (NextEpisodesReport?) -> Unit): Job = changeKeeping { offline ->
    library.keepNextEpisodes(show, ahead)
    told(if (ahead == null) null else offline.keepNextEpisodesReady().firstOrNull { it.show == show })
}

/**
 * Fetches the newer file of what the copy [id] was made from, beside the copy (DOWN-11). The copy stays whole and playable until the new one is
 * complete; [told] receives whether it began.
 */
fun AppState.replaceDownload(id: String, told: (ReplaceStart) -> Unit = {}): Job = changeKeeping { told(it.replaceCopy(id)) }

/** Breaks off the newer copy of [id]: the copy that is there is as it was. */
fun AppState.stopReplacingDownload(id: String): Job = changeKeeping { it.stopReplacing(id) }

/** Looks again at every show the viewer switched it on for, now; [told] receives what was added to each and why it stopped short, if it did. */
fun AppState.keepNextEpisodesNow(told: (List<NextEpisodesReport>) -> Unit): Job = changeKeeping { told(it.keepNextEpisodesReady()) }
