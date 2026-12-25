package dev.reflux.ui.state

import dev.reflux.core.model.Episode
import dev.reflux.core.model.Movie
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.DownloadPaths
import dev.reflux.library.Library
import dev.reflux.library.transfer.ExportBatch
import dev.reflux.library.transfer.ExportCheck
import dev.reflux.library.transfer.ExportDestination
import dev.reflux.library.transfer.ExportItem
import dev.reflux.library.transfer.ExportNames
import dev.reflux.library.transfer.Exporter
import dev.reflux.library.visibleDownloads
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * What a platform can do with a finished copy besides playing it (DOWN-10). The interface offers only what is true here: a television
 * without a folder picker offers no export, and a desktop has no share sheet.
 */
interface TransferPlatform {
    val exporter: Exporter

    /** Whether there is a way to choose a folder. */
    val offersExport: Boolean

    /** Asks for the folder copies go to; null when the viewer closed the picker. */
    suspend fun chooseDestination(): ExportDestination?

    val offersShare: Boolean get() = false

    /** Hands [items] to another application through the system's share sheet, to be read and never written; false where it did not open. */
    suspend fun share(items: List<ExportItem>): Boolean = false

    /** Whether the system has a file manager a file can be shown in. */
    val showsFiles: Boolean get() = false

    /** Shows the kept copy in the file manager, selected. */
    suspend fun showCopy(item: ExportItem): Boolean = false

    /** Shows what [batch] brought to its folder. */
    suspend fun showExported(batch: ExportBatch): Boolean = false
}

/** An export that has not begun because something about it has to be said first. */
data class ExportQuestion(val items: List<ExportItem>, val to: ExportDestination, val check: ExportCheck)

/** The finished copies among [ids] that the open profile can see, in that order, each with a name a person knows it by. */
internal fun Library.exportItems(ids: Collection<String>): List<ExportItem> {
    val visible = visibleDownloads().filter { it.state == DownloadState.COMPLETED }.associateBy { it.id }
    return ids.mapNotNull { visible[it] }.map { copy ->
        val work = item(copy.itemId)
        val extension = DownloadPaths.nameOf(copy.path).substringAfterLast('.', "")
        val name = when (work) {
            is Movie -> ExportNames.film(work.title, work.year, extension)
            is Episode -> ExportNames.episode(item(work.showId)?.title ?: work.title, work.seasonNumber, work.episodeNumber, work.episodeTitle, extension)
            else -> ExportNames.film(work?.title ?: "Video", null, extension)
        }
        ExportItem(copy.id, name.removeSuffix(".$extension"), copy.path, name, copy.totalBytes)
    }
}

/** Asks where to, says what stands in the way, if anything does, and otherwise begins. */
fun AppState.exportCopies(ids: Collection<String>): Job = attempt(Problems.EXPORT_NOT_STARTED) {
    val transfer = platform.transfer ?: return@attempt
    if (transfer.exporter.state.value?.running == true) return@attempt notify("An export is already running.")
    val items = read { exportItems(ids) }
    if (items.isEmpty()) return@attempt notify("Those copies are no longer on this device.")
    val to = transfer.chooseDestination() ?: return@attempt
    val check = withContext(background) { transfer.exporter.check(items, to) }
    if (check.roomShort != null || check.tooLarge.isNotEmpty()) exportQuestion = ExportQuestion(items, to, check)
    else beginExport(items, to)
}

/** Begins what was asked about; what does not fit is told of each file. */
fun AppState.answerExport(go: Boolean) {
    val question = exportQuestion ?: return
    exportQuestion = null
    if (go) attempt(Problems.EXPORT_NOT_STARTED) { beginExport(question.items, question.to) }
}

fun AppState.retryExport(): Job = attempt(Problems.EXPORT_NOT_STARTED) { if (platform.transfer?.exporter?.retry() == true) tellWhenExported() }

private suspend fun AppState.beginExport(items: List<ExportItem>, to: ExportDestination) {
    val exporter = platform.transfer?.exporter ?: return
    if (!exporter.start(items, to)) return notify("An export is already running.")
    tellWhenExported()
}

/** The Downloads page shows how it went; anywhere else it is said when it is over. */
private suspend fun AppState.tellWhenExported() {
    val end = platform.transfer?.exporter?.state?.first { it == null || !it.running } ?: return
    if (navigator.current != Destination.Downloads) notify(exportSummary(end))
}

/** "18 of 20 copied to E:\Films." */
fun exportSummary(batch: ExportBatch): String {
    val all = batch.lines.size
    val to = " to ${batch.destination}"
    return when {
        batch.done == all -> (if (all == 1) "1 copy exported" else "$all copies exported") + to
        batch.failed == 0 -> "Export stopped. ${batch.done} of $all copied$to"
        else -> "${batch.done} of $all copied$to"
    }
}

fun AppState.shareCopies(ids: Collection<String>): Job = attempt(Problems.SHARE_NOT_OPENED) {
    val items = read { exportItems(ids) }
    if (items.isEmpty()) return@attempt notify("Those copies are no longer on this device.")
    if (platform.transfer?.share(items) != true) notify(Problems.SHARE_NOT_OPENED)
}

fun AppState.showCopyInFolder(id: String): Job = attempt(Problems.NOT_SHOWN_IN_FOLDER) {
    val item = read { exportItems(listOf(id)) }.firstOrNull() ?: return@attempt notify("That copy is no longer on this device.")
    if (platform.transfer?.showCopy(item) != true) notify(Problems.NOT_SHOWN_IN_FOLDER)
}

fun AppState.showExported(batch: ExportBatch): Job = attempt(Problems.NOT_SHOWN_IN_FOLDER) {
    if (platform.transfer?.showExported(batch) != true) notify(Problems.NOT_SHOWN_IN_FOLDER)
}
