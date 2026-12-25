package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import dev.reflux.design.MaterialRole
import dev.reflux.library.transfer.ExportBatch
import dev.reflux.library.transfer.ExportState
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.FocusGlowReach
import dev.reflux.ui.components.FocusRoom
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.LocalFocusEntry
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.ProgressBar
import dev.reflux.ui.components.focusRoom
import dev.reflux.ui.components.giveFocus
import dev.reflux.ui.components.takesFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.DownloadItem
import dev.reflux.ui.state.ExportQuestion
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.Problems
import dev.reflux.ui.state.answerExport
import dev.reflux.ui.state.exportCopies
import dev.reflux.ui.state.exportSummary
import dev.reflux.ui.state.makeDownloadPrivate
import dev.reflux.ui.state.releaseDownloads
import dev.reflux.ui.state.retryExport
import dev.reflux.ui.state.shareCopies
import dev.reflux.ui.state.showCopyInFolder
import dev.reflux.ui.state.showExported
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass

// What is done with finished copies on the Downloads page: one from its menu, several by choosing them, and how an export goes (DOWN-10).

internal const val DOWNLOAD_MENU = "download-menu"
internal const val SELECTION_BAR = "download-selection"
internal const val EXPORT_PANEL = "download-export"

/** The key of the question about removing everything chosen. */
internal const val CHOSEN = "chosen"

/** The copies chosen, by id. */
internal class Selection(val ids: Set<String>, private val change: (Set<String>) -> Unit) {
    fun toggle(id: String) = change(if (id in ids) ids - id else ids + id)
    fun set(all: Collection<String>, on: Boolean) = change(if (on) ids + all else ids - all.toSet())
}

/** What can be done with one finished copy. Only what this device can do is there. */
@Composable
internal fun CopyMenu(context: DownloadsContext, item: DownloadItem, onClose: () -> Unit) {
    val app = context.app
    val transfer = app.platform.transfer
    val name = listOfNotNull(item.title, item.caption).joinToString(", ")
    DetailsSheet(app, name, onClose, width = 300.dp) {
        Column(
            Modifier.weight(1f, fill = false).focusRoom(vertical = FocusGlowReach).verticalScroll(rememberScrollState()).padding(vertical = FocusRoom).testTag(DOWNLOAD_MENU),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            MenuRow(Icon.PLAY, "Play", Modifier.takesFocus()) { onClose(); app.play(item.itemId, versionId = item.copy, scope = item.scope) }
            MenuRow(Icon.INFO, "Details") { onClose(); app.navigator.open(Destination.Details(item.itemId, item.scope)) }
            if (transfer?.offersShare == true) MenuRow(Icon.SHARE, "Share") { onClose(); app.shareCopies(listOf(item.id)) }
            if (transfer?.offersExport == true) MenuRow(Icon.EXPORT, "Export a copy") { onClose(); app.exportCopies(listOf(item.id)) }
            if (transfer?.showsFiles == true) MenuRow(Icon.FOLDER, "Show in folder") { onClose(); app.showCopyInFolder(item.id) }
            MenuRow(Icon.CHECK, "Select") { onClose(); context.select(item.id) }
            if (item.kept && context.people) MenuRow(if (item.privateCopy) Icon.EYE else Icon.LOCK, if (item.privateCopy) "Make visible to everyone" else "Make private") {
                onClose(); app.makeDownloadPrivate(item.id, !item.privateCopy)
            }
            // A copy another profile keeps is not this profile's to remove.
            if (item.kept) MenuRow(Icon.CLOSE, "Remove from this device") { onClose(); context.ask(item.id) }
        }
    }
}

/** While choosing: how many and how much, and what can be done with them. It stays over the list, however long that is. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SelectionBar(context: DownloadsContext, selection: Selection, copies: List<DownloadItem>, modifier: Modifier, onDone: () -> Unit) {
    val app = context.app
    val transfer = app.platform.transfer
    val chosen = copies.filter { it.id in selection.ids }
    val ids = chosen.map { it.id }
    val some = chosen.isNotEmpty()
    val removable = chosen.count { it.kept }
    val whole = chosen.size == copies.size
    val exporting = transfer?.exporter?.state?.collectAsState()?.value?.running == true
    Box(modifier.fillMaxWidth().padding(horizontal = LocalLayout.current.safeMarginDp.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        Column(
            Modifier.widthIn(max = 640.dp).fillMaxWidth().glass(MaterialRole.ELEVATED, Shapes.large).padding(14.dp).testTag(SELECTION_BAR),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                if (some) "${chosen.size} selected  ·  ${Formatting.size(chosen.sumOf { it.bytes ?: 0L })}" else "Select downloads",
                Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = LocalTypography.current.bodyStrong, figures = true,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button("Done", onDone, Modifier.focusRequester(context.bar), name = "Stop selecting")
                Button(if (whole) "Clear" else "Select all", { selection.set(copies.map { it.id }, on = !whole) }, style = ButtonStyle.QUIET)
                if (some && !whole) Button("Clear", { selection.set(copies.map { it.id }, on = false) }, style = ButtonStyle.QUIET)
                if (transfer?.offersExport == true) Button("Export", { onDone(); app.exportCopies(ids) }, icon = Icon.EXPORT, style = ButtonStyle.QUIET, enabled = some && !exporting, name = "Export ${counted(chosen.size)}")
                if (transfer?.offersShare == true) Button("Share", { onDone(); app.shareCopies(ids) }, icon = Icon.SHARE, style = ButtonStyle.QUIET, enabled = some, name = "Share ${counted(chosen.size)}")
                Button("Remove", { context.ask(CHOSEN) }, icon = Icon.CLOSE, style = ButtonStyle.QUIET, enabled = removable > 0, name = "Remove ${counted(chosen.size)} from this device")
            }
        }
    }
}

private fun counted(copies: Int) = if (copies == 1) "1 copy" else "$copies copies"

/** One question for all of them, with how many there are and what that frees. */
@Composable
internal fun RemoveChosen(context: DownloadsContext, selection: Selection, copies: List<DownloadItem>, onDone: () -> Unit) {
    val mine = copies.filter { it.id in selection.ids && it.kept }
    val others = selection.ids.size - mine.size
    if (mine.isEmpty()) return LaunchedEffect(Unit) { context.ask(null) }
    Question(
        "Remove ${counted(mine.size)} from this device?",
        listOfNotNull(
            "That frees up to ${Formatting.size(mine.sumOf { it.bytes ?: 0L })}. Only the copies go. They stay in your library, with what you have watched.",
            if (others > 0) "$others that only other people keep ${if (others == 1) "stays" else "stay"}." else null,
        ).joinToString(" "),
        "Remove ${counted(mine.size)}", { onDone(); context.app.releaseDownloads(mine.map { it.id }) }, { context.ask(null) },
    )
}

/** The mark a line that can be chosen begins with. */
@Composable
private fun ChoiceMark(state: ToggleableState) {
    val on = state != ToggleableState.Off
    Box(
        Modifier.size(22.dp).then(if (on) Modifier.background(RefluxColors.contentPrimary, Shapes.small) else Modifier.border(1.5.dp, RefluxColors.contentTertiary, Shapes.small)),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            ToggleableState.On -> Icon(Icon.CHECK, size = 14.dp, tint = RefluxColors.background)
            ToggleableState.Indeterminate -> Box(Modifier.size(10.dp, 2.dp).background(RefluxColors.background))
            ToggleableState.Off -> Unit
        }
    }
}

/** A copy while choosing: the whole line is what is pressed. */
@Composable
internal fun ChoiceRow(context: DownloadsContext, selection: Selection, item: DownloadItem, episode: Boolean, version: Boolean) {
    val requester = remember { FocusRequester() }
    val focus = context.focus
    val showsFocus = LocalLayout.current.showsFocus
    if (focus.focusing == item.id && showsFocus) {
        val entry = LocalFocusEntry.current
        LaunchedEffect(Unit) {
            entry.giveFocus(requester)
            focus.focused()
        }
    }
    ChoiceLine(
        context, if (item.id in selection.ids) ToggleableState.On else ToggleableState.Off, item.named(version),
        if (version) item.quality ?: "This version" else if (episode) item.caption ?: item.title else item.title,
        listOfNotNull(item.caption.takeIf { !episode && !version }, item.version.takeIf { it.isNotEmpty() }).joinToString("  ·  "),
        Modifier.padding(start = if (episode || version) 20.dp else 0.dp).focusRequester(requester),
    ) { selection.toggle(item.id) }
}

/** A show or a season while choosing: everything of it at once. */
@Composable
internal fun GroupChoice(context: DownloadsContext, selection: Selection, spoken: String, title: String, detail: String?, items: List<DownloadItem>, strong: Boolean = false) {
    val ids = items.map { it.id }
    val count = ids.count { it in selection.ids }
    val state = when (count) { 0 -> ToggleableState.Off; ids.size -> ToggleableState.On; else -> ToggleableState.Indeterminate }
    ChoiceLine(context, state, "All of $spoken", title, detail, Modifier.padding(start = if (strong) 0.dp else 10.dp)) { selection.set(ids, on = state != ToggleableState.On) }
}

@Composable
private fun ChoiceLine(context: DownloadsContext, state: ToggleableState, name: String, title: String, detail: String?, modifier: Modifier, onToggle: () -> Unit) {
    val showsFocus = LocalLayout.current.showsFocus
    Pressable(
        onToggle,
        modifier.fillMaxWidth().then(if (showsFocus) Modifier.focusProperties { right = context.bar } else Modifier).semantics {
            contentDescription = name
            toggleableState = state
        },
        Shapes.medium, lift = 0f, role = Role.Checkbox,
    ) { active ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (state == ToggleableState.On) 0.10f else if (active) 0.07f else 0f))
                .heightIn(min = maxOf(48f, LocalLayout.current.minTargetDp).dp).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            ChoiceMark(state)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = LocalTypography.current.bodyStrong, maxLines = 2)
                if (!detail.isNullOrEmpty()) Text(detail, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, figures = true)
            }
        }
    }
}

// An export ---------------------------------------------------------------------------------------

/** What stands in the way, said before a byte is written. */
@Composable
internal fun ExportAsks(app: AppState, question: ExportQuestion) {
    val check = question.check
    val short = check.roomShort
    val large = check.tooLarge.size
    Question(
        if (short != null) "There isn't room for all of it" else if (large == 1) "One file is too large for that drive" else "$large files are too large for that drive",
        listOfNotNull(
            short?.let { "The copies need ${Formatting.size(check.bytes)}, and ${question.to.label} has ${Formatting.size(check.freeBytes ?: 0L)}. What fits can be copied; the rest is named when it is over." },
            if (large > 0) "It is formatted as FAT32, which holds no file over 4 GB: ${check.tooLarge.joinToString(", ") { it.title }}." else null,
        ).joinToString(" "),
        "Copy what fits", { app.answerExport(true) }, { app.answerExport(false) }, keep = "Cancel",
    )
}

/** How the export goes, and how it went: in all, and of each file. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ExportPanel(app: AppState, batch: ExportBatch) {
    val transfer = app.platform.transfer ?: return
    var every by remember { mutableStateOf(false) }
    val over = batch.done + batch.failed + batch.skipped
    Column(Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, Shapes.large).padding(16.dp).testTag(EXPORT_PANEL), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (batch.running) {
            Text("Copying ${minOf(over + 1, batch.lines.size)} of ${batch.lines.size}", style = LocalTypography.current.bodyStrong, figures = true)
            batch.lines.firstOrNull { it.state is ExportState.Copying }?.let { Text(it.item.title, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 2) }
            ProgressBar(batch.fraction ?: 0f, Modifier.fillMaxWidth())
            Text("${Formatting.size(batch.copiedBytes)} of ${Formatting.size(batch.totalBytes)}  ·  to ${batch.destination}", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, figures = true)
        } else {
            Text(exportSummary(batch), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = LocalTypography.current.bodyStrong, figures = true)
        }
        // What did not arrive is named without being asked for; the rest is one press away.
        for (line in batch.lines) {
            val state = line.state
            val says = when (state) {
                is ExportState.Failed -> Problems.export(state.why)
                ExportState.Skipped -> "Not copied"
                is ExportState.Done -> if (every) "Copied as ${state.name}" else null
                is ExportState.Copying -> if (every) "Copying" else null
                ExportState.Waiting -> if (every) "Waiting" else null
            } ?: continue
            Column(Modifier.semantics(mergeDescendants = true) { }) {
                Text(line.item.title, style = LocalTypography.current.caption, maxLines = 2)
                Text(says, style = LocalTypography.current.caption, color = if (state is ExportState.Failed) RefluxColors.unavailable else RefluxColors.contentTertiary)
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (batch.running) Button("Cancel", { transfer.exporter.cancel() }, icon = Icon.CLOSE, style = ButtonStyle.QUIET, name = "Cancel the export")
            else {
                if (batch.again.isNotEmpty()) Button("Try again", { app.retryExport() }, icon = Icon.REFRESH, name = "Copy what is missing again")
                if (batch.done > 0 && transfer.showsFiles) Button("Show in folder", { app.showExported(batch) }, icon = Icon.FOLDER, style = ButtonStyle.QUIET)
                Button("Close", { transfer.exporter.dismiss() }, style = ButtonStyle.QUIET, name = "Close the export's results")
            }
            if (batch.lines.size > 1) Button(if (every) "Hide files" else "Every file", { every = !every }, style = ButtonStyle.QUIET)
        }
    }
}
