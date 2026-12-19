package dev.reflux.ui.state

import androidx.compose.runtime.Immutable
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.DownloadPaths
import dev.reflux.library.FolderCheck
import dev.reflux.library.FolderSuggestion
import dev.reflux.library.Library
import dev.reflux.library.MoveReport
import dev.reflux.library.MoveStop
import dev.reflux.library.Offline
import dev.reflux.library.downloadsFolder
import dev.reflux.library.downloads
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Where copies are kept, as the Downloads page says and changes it (DOWN-05). Only where the platform lets the viewer choose (a desktop):
// elsewhere the folder stays the application's own, and the page says nothing of it.

/** One place copies are kept: [folder] null is where Reflux keeps them otherwise. [away] is a drive that is not connected: its copies wait for it. */
@Immutable
data class FolderLine(val folder: String?, val label: String, val copies: Int, val bytes: Long, val away: Boolean)

@Immutable
data class StoragePlaces(
    /** The viewer may choose a folder here. */
    val offered: Boolean = false,
    /** The folder chosen for new copies, whether it is connected or not; null when none was chosen. */
    val chosen: String? = null,
    /** The chosen folder is not connected: new copies are made on the device meanwhile. */
    val chosenAway: Boolean = false,
    /** Room where new copies go now. */
    val freeBytes: Long? = null,
    /** Where copies are now, one line each. */
    val lines: List<FolderLine> = emptyList(),
    val suggestions: List<FolderSuggestion> = emptyList(),
) {
    /** Copies whose drive is not connected. */
    val awayCopies: Int get() = lines.filter { it.away }.sumOf { it.copies }

    /** Something to say beyond the default: a chosen folder, or copies kept elsewhere. */
    val inUse: Boolean get() = chosen != null || lines.any { it.folder != null }
}

internal const val DEFAULT_PLACE = "On this device, where Reflux keeps them"

internal fun Library.storagePlaces(offline: Offline): StoragePlaces {
    if (!offline.offersFolders) return StoragePlaces()
    val chosen = downloadsFolder()
    val finished = downloads().filter { it.state == DownloadState.COMPLETED || it.state == DownloadState.UNAVAILABLE }
    val lines = finished.groupBy { DownloadPaths.folderOf(it.path) }.map { (folder, copies) ->
        FolderLine(
            folder,
            folder?.let(::folderName) ?: DEFAULT_PLACE,
            copies.size,
            copies.sumOf { it.totalBytes ?: it.bytesDownloaded },
            away = folder != null && !offline.folderReachable(folder),
        )
    }.sortedWith(compareBy({ it.folder != null }, { it.label.lowercase() }))
    return StoragePlaces(
        offered = true,
        chosen = chosen,
        chosenAway = chosen != null && !offline.folderReachable(chosen),
        freeBytes = runCatching { offline.storage().freeBytes }.getOrNull(),
        lines = lines,
        suggestions = offline.folderSuggestions(),
    )
}

/** A folder in the words of someone looking for it: its drive and name, as the system writes them. */
internal fun folderName(folder: String): String = folder.trimEnd('/', '\\')

/** What a check of a folder came to, to be said on the page. */
internal sealed interface FolderOutcome {
    data class Using(val folder: String?) : FolderOutcome
    data class Refused(val why: String) : FolderOutcome
    data object Unavailable : FolderOutcome
}

/**
 * New copies go to [parent] from now on (its folder of Reflux's own is made in it), or with null to where Reflux keeps them otherwise.
 * [told] receives what came of it, and the page reads again.
 */
internal fun AppState.useDownloadsFolder(parent: String?, told: (FolderOutcome) -> Unit): Job = attempt(Problems.DOWNLOAD_NOT_CHANGED) {
    val offline = platform.offline ?: return@attempt told(FolderOutcome.Unavailable)
    val check = withContext(background) { offline.useFolder(parent?.trim()?.trim('"')?.takeIf { it.isNotEmpty() }) }
    invalidate()
    told(
        when (check) {
            is FolderCheck.Usable -> FolderOutcome.Using(check.folder.takeIf { it.isNotEmpty() })
            is FolderCheck.Refused -> FolderOutcome.Refused(check.why)
            FolderCheck.Unsupported -> FolderOutcome.Unavailable
        },
    )
}

/** Moves the copies to [folder] (null: where Reflux keeps them otherwise); [progress] and [told] are for the page. */
internal fun AppState.moveCopiesTo(folder: String?, progress: (done: Int, of: Int) -> Unit, told: (MoveReport) -> Unit): Job = attempt(Problems.DOWNLOAD_NOT_CHANGED) {
    val offline = platform.offline ?: return@attempt
    val report = withContext(background) { offline.moveCopies(folder, progress) }
    invalidate()
    told(report)
}

/** Looks again at which drives are connected; the page reads again only if one came or went. */
internal fun AppState.checkDownloadStorage(): Job = scope.launch {
    val offline = platform.offline ?: return@launch
    if (runCatching { withContext(background) { offline.checkStorage() } }.getOrDefault(false)) invalidate()
}

/** The move's result, in words. */
internal fun Problems.moved(report: MoveReport): String = when (report.stoppedFor) {
    MoveStop.NOT_ENOUGH_SPACE -> "There isn't room there for all of them. Nothing was moved."
    MoveStop.DESTINATION_AWAY -> "That drive isn't connected. Nothing was moved."
    MoveStop.UNSUPPORTED -> "This device keeps its copies in one place."
    MoveStop.CANCELLED -> "Stopped. ${report.moved} moved; the rest are where they were, whole."
    null -> buildString {
        append(if (report.moved == 1) "1 copy moved." else "${report.moved} copies moved.")
        if (report.failed > 0) append(" ${report.failed} couldn't be moved and stay where they were, whole.")
        if (report.away > 0) append(" ${report.away} are on a drive that isn't connected; they stay there and can be moved when it is.")
    }
}
