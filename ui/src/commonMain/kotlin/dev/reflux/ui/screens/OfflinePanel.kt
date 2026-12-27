package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import dev.reflux.core.offline.DownloadState
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.DownloadGlyph
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.ProgressBar
import dev.reflux.ui.components.TriggerOrigin
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.pane
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.OfflineLine
import dev.reflux.ui.state.OfflineModel
import dev.reflux.ui.state.Problems
import dev.reflux.ui.state.keepDownloadToo
import dev.reflux.ui.state.offlineModel
import dev.reflux.ui.state.offlineState
import dev.reflux.ui.state.releaseDownload
import dev.reflux.ui.state.releaseDownloads
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text

/** Tags the sheet about what is kept on the device, for the tests that look for it. */
internal const val OFFLINE_SHEET = "offline-sheet"

/** What heads the sheet: where the one copy it is about stands, or what the sheet is for. */
internal fun OfflineModel.heading(): String = when (single?.state) {
    DownloadState.COMPLETED -> "On this device"
    DownloadState.QUEUED, DownloadState.PREPARING, DownloadState.DOWNLOADING -> "Downloading"
    DownloadState.PAUSED -> "Download paused"
    DownloadState.FAILED -> "Download didn't finish"
    DownloadState.UNAVAILABLE -> "Copy not found"
    DownloadState.CANCELLED, null -> if (reviewing == null) "Keep what you're watching" else if (downloads.isNotEmpty()) "Downloads" else "Download"
}

/**
 * What there is on this device of a work, and what can be done about it (B-323). About the one copy of a film or an episode it says where
 * that stands and offers its two actions: play it or remove it, pause it or cancel it, try again or give it up. About a season, a show or
 * several versions it lists the copies. Opened without a work, or for one with no copy, it proposes what Reflux would keep and what that costs.
 * Which version, which codec, which source is Reflux's to work out and is not asked here. It comes in the frame of every choice over a page
 * ([ChoiceSheet]), by the control that opened it.
 */
@Composable
internal fun OfflinePanel(app: AppState, motion: @Composable (ViewPanelForm) -> Modifier) {
    val offline = app.platform.offline ?: return
    // While the sheet closes it keeps showing what it showed, rather than turning into the general sheet on its way out.
    var shown by remember { mutableStateOf(app.offlineReview) }
    var scope by remember { mutableStateOf(app.offlineScope) }
    if (app.offlineOpen) { shown = app.offlineReview; scope = app.offlineScope }
    val reviewing = shown
    val opener = remember { TriggerOrigin.recent() }
    val loaded by app.offlineState(reviewing, scope) { offlineModel(offline, reviewing, scope) }
    // A moment at most: nothing is drawn until there is something to say, then it is said whole.
    val model = loaded ?: return
    var removing by remember(reviewing) { mutableStateOf<String?>(null) }
    val first = remember { FocusRequester() }
    val showsFocus = LocalLayout.current.showsFocus
    // The panel takes focus and keeps it, or Tab would walk the page behind it however the panel was opened. When a copy it lists goes,
    // focus goes back to its main button rather than nowhere.
    LaunchedEffect(model.downloads.size, model.single?.id) {
        if (!app.offlineOpen) return@LaunchedEffect
        withFrameNanos { }
        runCatching { first.requestFocus() }
    }
    // Asked whether to remove, focus is on keeping: a press too many keeps the copy.
    val answer = remember { FocusRequester() }
    LaunchedEffect(removing) {
        if (!showsFocus || removing == null) return@LaunchedEffect
        withFrameNanos { }
        runCatching { answer.requestFocus() }
    }
    val close = { app.offlineOpen = false }
    ChoiceSheet(app, model.heading(), close, opener, OFFLINE_SHEET, motion, menuWidth = 380.dp, isOpen = { app.offlineOpen && app.profileGate == null }) {
        val single = model.single
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (single != null) DownloadGlyph(single.state, single.progress, 32.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(model.heading(), Modifier.heading(), style = LocalTypography.current.title, maxLines = 2)
                model.subject?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 2) }
            }
        }
        if (single != null) SheetChoices(spacing = 2.dp) { OneCopy(app, model, single, removing == single.id, first, answer, { removing = if (it) single.id else null }) { app.play(single.itemId!!, versionId = single.copy, scope = scope) } }
        else Copies(app, model, removing, { removing = it }, first, answer) { app.play(it.itemId!!, versionId = it.copy, scope = scope) }
    }
}

/** The one copy of a film or an episode: what is worth knowing of it, and its two actions. */
@Composable
private fun OneCopy(app: AppState, model: OfflineModel, copy: OfflineLine, asked: Boolean, first: FocusRequester, answer: FocusRequester, ask: (Boolean) -> Unit, play: () -> Unit) {
    val state = copy.state
    val finished = state == DownloadState.COMPLETED
    val running = state == DownloadState.QUEUED || state == DownloadState.PREPARING || state == DownloadState.DOWNLOADING
    val size = copy.bytes?.let { Formatting.size(it) }
    val close = { app.offlineOpen = false }
    Column(Modifier.padding(horizontal = 12.dp).padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            if (finished) listOfNotNull(size, "Plays without its source or a network").joinToString("  ·  ") else copy.detail,
            style = LocalTypography.current.caption, color = if (state == DownloadState.FAILED || state == DownloadState.UNAVAILABLE) RefluxColors.unavailable else RefluxColors.contentSecondary, figures = true,
        )
        copy.advice?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary) }
        copy.progress?.let { ProgressBar(it, Modifier.fillMaxWidth()) }
        if (copy.kept && copy.alsoKeptBy.isNotEmpty()) Text("Also kept by ${copy.alsoKeptBy.joinToString(", ")}", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
    }
    if (asked) {
        Removal(
            "Remove this copy from this device?",
            if (copy.alsoKeptBy.isEmpty()) "Only the copy goes. It stays in your library, with what you have watched."
            else "Only you let go of it. ${copy.alsoKeptBy.joinToString(" and ")} keeps it too, so the file stays on this device.",
            "Remove", answer, { close(); app.releaseDownload(copy.id) }, { ask(false) },
        )
        return
    }
    // One place for the main action, whatever the state: its icon and words change in it (UX-04).
    if (finished) SheetAction(Icon.PLAY, "Play from this device", null, Modifier.focusRequester(first)) { close(); play() }
    else if (!model.guest) SheetAction(
        if (running) Icon.PAUSE else if (state == DownloadState.PAUSED) Icon.RESUME else Icon.REFRESH,
        if (running) "Pause" else if (state == DownloadState.PAUSED) "Continue" else "Try again",
        if (running) "What has arrived is kept" else null, Modifier.focusRequester(first),
    ) { if (running) app.pauseDownload(copy.id) else app.resumeDownload(copy.id) }
    if (model.guest) return
    if (!copy.kept) {
        SheetAction(Icon.CHECK, "Keep it too", "It stays when ${copy.alsoKeptBy.joinToString(" and ").ifEmpty { "the one who keeps it" }} lets go") { app.keepDownloadToo(copy.id) }
    } else if (finished) {
        SheetAction(Icon.CLOSE, "Remove from this device", if (copy.alsoKeptBy.isEmpty()) size?.let { "Frees $it" } else null) { ask(true) }
    } else {
        // A copy that is not finished goes at once; one that is asks first.
        SheetAction(Icon.CLOSE, if (running || state == DownloadState.PAUSED) "Cancel download" else "Remove download", "What has arrived is removed") { close(); app.releaseDownload(copy.id) }
    }
}

/** What Reflux would keep, or the copies of a season, a show, or a film in more than one version, each with what can be done about it. */
@Composable
private fun androidx.compose.foundation.layout.ColumnScope.Copies(
    app: AppState, model: OfflineModel, removing: String?, ask: (String?) -> Unit, first: FocusRequester, answer: FocusRequester, play: (OfflineLine) -> Unit,
) {
    val reviewing = model.reviewing
    Text(
        when {
            reviewing != null && model.proposal == null -> "On this device or on its way, with what can be done about each."
            reviewing != null -> Problems.OFFLINE_PREPARING
            else -> "Reflux keeps a copy on this device, in the version that plays best here. Where you are in it carries over, both ways."
        },
        style = LocalTypography.current.caption,
        color = RefluxColors.contentSecondary,
    )
    SheetChoices(spacing = 12.dp) {
        if (model.proposal != null) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (reviewing == null) Text("Ready to keep", style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary)
                model.proposed.forEach { Line(it) }
                model.room?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary) }
            }
        }
        model.leftOut.forEach { Text(it, style = LocalTypography.current.caption, color = if (reviewing != null) RefluxColors.contentSecondary else RefluxColors.contentTertiary) }
        model.downloads.forEach { line ->
            if (removing == line.id) {
                Removal(
                    "Remove ${line.title} from this device?",
                    if (line.alsoKeptBy.isEmpty()) "Only the copy goes. It stays in your library, with what you have watched."
                    else "Only you let go of it. ${line.alsoKeptBy.joinToString(" and ")} keeps it too, so the file stays on this device.",
                    "Remove", answer, { ask(null); app.releaseDownload(line.id) }, { ask(null) },
                )
            } else {
                Line(line) {
                    val running = line.state == DownloadState.QUEUED || line.state == DownloadState.PREPARING || line.state == DownloadState.DOWNLOADING
                    // One button whose icon changes in it (UX-04).
                    if (line.state == DownloadState.COMPLETED) {
                        IconButton(Icon.PLAY, "Play ${line.title} from this device", { app.offlineOpen = false; play(line) }, size = 32.dp, tint = RefluxColors.contentSecondary)
                    } else if (!model.guest) {
                        IconButton(
                            if (running) Icon.PAUSE else if (line.state == DownloadState.PAUSED) Icon.RESUME else Icon.REFRESH,
                            if (running) "Pause the download of ${line.title}" else if (line.state == DownloadState.PAUSED) "Continue the download of ${line.title}" else "Try the download of ${line.title} again",
                            { if (running) app.pauseDownload(line.id) else app.resumeDownload(line.id) },
                            size = 32.dp, tint = RefluxColors.contentSecondary,
                        )
                    }
                    // A copy that is not finished goes at once; one that is asks first. One that only somebody else keeps is not this profile's to remove.
                    if (line.kept && !model.guest) {
                        if (line.state == DownloadState.COMPLETED || line.state == DownloadState.UNAVAILABLE) {
                            IconButton(Icon.CLOSE, "Remove ${line.title} from this device", { ask(line.id) }, size = 32.dp, tint = RefluxColors.contentSecondary)
                        } else {
                            IconButton(Icon.CLOSE, "Cancel the download of ${line.title}", { app.releaseDownload(line.id) }, size = 32.dp, tint = RefluxColors.contentSecondary)
                        }
                    }
                }
            }
        }
        if (model.proposal == null && model.downloads.isEmpty() && reviewing == null) {
            Text(
                "Nothing you are part-way through needs keeping right now. Use Download on a movie, an episode, or a season to keep it for later.",
                style = LocalTypography.current.caption,
                color = RefluxColors.contentSecondary,
            )
        }
        // A season or a show kept episode by episode goes the same way, once, rather than one copy at a time.
        val kept = model.downloads.filter { it.state == DownloadState.COMPLETED && it.kept }
        if (reviewing != null && kept.size > 1 && !model.guest) {
            val these = if (model.collection) "${kept.size} episodes" else "${kept.size} versions"
            if (removing == EVERY_COPY) {
                Removal(
                    "Remove these $these from this device?", "Only the copies go. They stay in your library, with what you have watched.",
                    "Remove all", answer, { ask(null); app.releaseDownloads(kept.map { it.id }) }, { ask(null) },
                )
            } else {
                Button("Remove all from this device", { ask(EVERY_COPY) }, style = ButtonStyle.QUIET)
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (model.proposal != null) {
            Button(
                if (model.proposed.size == 1) "Download" else "Download ${model.proposed.size}",
                // Confirmed, the sheet goes: progress is beside what was chosen, and on the Downloads page.
                {
                    if (reviewing != null) app.download(reviewing, app.offlineScope) else app.prepareOffline()
                    app.offlineOpen = false
                },
                Modifier.focusRequester(first),
                icon = Icon.DOWNLOAD,
                style = ButtonStyle.PRIMARY,
            )
            Button(if (reviewing != null) "Not now" else "Done", { app.offlineOpen = false }, style = ButtonStyle.QUIET)
        } else {
            Button("Done", { app.offlineOpen = false }, Modifier.focusRequester(first))
        }
    }
}

/** The key of the question about removing every copy the sheet lists. */
private const val EVERY_COPY = "every-copy"

/** Asked once, with what goes and what stays. */
@Composable
private fun Removal(question: String, detail: String, confirm: String, answer: FocusRequester, onConfirm: () -> Unit, onKeep: () -> Unit) {
    Column(Modifier.fillMaxWidth().pane(question).padding(horizontal = 12.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(question, style = LocalTypography.current.bodyStrong)
        Text(detail, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(confirm, onConfirm)
            Button("Keep", onKeep, Modifier.focusRequester(answer), style = ButtonStyle.QUIET)
        }
    }
}

@Composable
private fun Line(line: OfflineLine, actions: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(line.title, style = LocalTypography.current.bodyStrong, maxLines = 2)
            line.caption?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 2) }
            Text(line.detail, style = LocalTypography.current.caption, color = if (line.state == DownloadState.FAILED) RefluxColors.unavailable else RefluxColors.contentSecondary)
            line.note?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 2) }
            line.progress?.let { ProgressBar(it, Modifier.padding(top = 3.dp)) }
        }
        actions()
    }
}
