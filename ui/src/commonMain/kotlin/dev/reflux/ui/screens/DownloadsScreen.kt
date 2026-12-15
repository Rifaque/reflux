package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.core.model.MediaId
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.offline.FinishedPolicy
import dev.reflux.core.offline.QueueMove
import dev.reflux.core.offline.WaitReason
import dev.reflux.design.FormFactor
import dev.reflux.library.NextEpisodesReport
import dev.reflux.ui.components.ArtworkImage
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.EmptyState
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.LetterTile
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.ProgressBar
import dev.reflux.ui.components.SectionHeader
import dev.reflux.ui.components.Tab
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.pane
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.DownloadGroup
import dev.reflux.ui.state.DownloadItem
import dev.reflux.ui.state.DownloadsExtras
import dev.reflux.ui.state.DownloadsModel
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.OfferedCopy
import dev.reflux.ui.state.OfflineWords
import dev.reflux.ui.state.ShowRule
import dev.reflux.ui.state.chooseFinishedPolicy
import dev.reflux.ui.state.downloadsModel
import dev.reflux.ui.state.keepDownloadToo
import dev.reflux.ui.state.keepNextEpisodesNow
import dev.reflux.ui.state.keepNextEpisodesOf
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.state.limitAutomaticDownloads
import dev.reflux.ui.state.makeDownloadPrivate
import dev.reflux.ui.state.moveDownload
import dev.reflux.ui.state.offlineState
import dev.reflux.ui.state.pauseAllDownloads
import dev.reflux.ui.state.releaseDownload
import dev.reflux.ui.state.releaseDownloads
import dev.reflux.ui.state.resumeAllDownloads
import dev.reflux.ui.state.retryAllFailedDownloads
import dev.reflux.ui.state.undoRemovals
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text

/**
 * Every copy kept on this device, or on its way: what it is a copy of, which version, where it stands, and the
 * one or two things to do about it. Not a second library: a copy is played from its work's page, which a line
 * leads to, and nothing here is browsed. Under the lists are the few choices that belong to downloading: what is kept
 * ready by itself, what happens to what was watched, and how much of the room automatic copies may take.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DownloadsScreen(app: AppState) {
    val offline = app.platform.offline
    val device = app.platform.device
    // A read that fails is kept as the failure, not left as nothing: an empty page was what a failed read showed, until the next
    // change of a download read it again (RC 1 Part 2, M1).
    val loaded by app.offlineState { if (offline == null) null else runCatching { downloadsModel(offline, device) } }
    // What Reflux would keep of what is being watched changes with watching, not with every megabyte.
    val suggestion by app.libraryState { runCatching { offline?.suggest()?.empty == false }.getOrDefault(false) }
    // What keeping the next ones ready added and why it stopped, as it was told when it last ran.
    var notes by remember { mutableStateOf<Map<MediaId, NextEpisodesReport>>(emptyMap()) }
    if (offline == null) return DownloadsUnavailable("Downloads aren't available on this device.")
    val result = loaded ?: return Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Shows only if the wait lasts (DESIGN.md, "Motion language").
        dev.reflux.ui.components.RefluxLoader(size = 64.dp, label = "Loading downloads")
    }
    val model = result.getOrElse { failure ->
        LaunchedEffect(failure) { app.platform.report("Downloads could not be read", failure) }
        return DownloadsUnavailable("Downloads couldn't be read just now.", retry = { app.invalidate() })
    }
    val extras = model.extras
    val ruled = extras.rules.any { it.ahead != null }
    // A show the viewer switched it on for is looked at when the page opens: what is next is kept ready while Reflux runs.
    LaunchedEffect(ruled) { if (ruled) app.keepNextEpisodesNow { reports -> notes = reports.associateBy { it.show } } }
    // The first line is where a remote starts; without any, the one action there is.
    val lines = model.running + model.waiting + model.stopped + model.completed
    val first = lines.firstOrNull()?.id
    var removing by remember { mutableStateOf<String?>(null) }
    // When a line goes, focus goes to the one after it (or before it), not off the page.
    var focusing by remember { mutableStateOf<String?>(null) }
    val removed: (String) -> Unit = { id ->
        val index = lines.indexOfFirst { it.id == id }
        focusing = (lines.getOrNull(index + 1) ?: lines.getOrNull(index - 1))?.id
    }
    val lineFocused: () -> Unit = { focusing = null }
    val context = Context(app, extras, LineFocus(first, focusing, removed, lineFocused), removing, { removing = it }, app.profilesShown)
    val anyRunning = model.active.any { it.state != DownloadState.PAUSED }
    val anyPaused = model.active.any { it.state == DownloadState.PAUSED }
    val anyFailed = model.stopped.any { it.state == DownloadState.FAILED }
    Page {
        item(key = "heading") { Heading("Downloads", model.summary) }
        if (extras.guest) item(key = "guest") { Note(OfflineWords.GUEST) }
        if (!extras.guest && (suggestion == true || anyRunning || anyPaused || anyFailed)) {
            item(key = "actions") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (suggestion == true) Button("Keep what you're watching", { app.offlineOpen = true }, if (first == null) Modifier.initialFocus() else Modifier, icon = Icon.DOWNLOAD)
                    if (anyRunning) Button("Pause all", { app.pauseAllDownloads() }, icon = Icon.PAUSE, style = ButtonStyle.QUIET)
                    if (anyPaused) Button("Resume all", { app.resumeAllDownloads() }, icon = Icon.DOWNLOAD, style = ButtonStyle.QUIET)
                    if (anyFailed) Button("Retry all that stopped", { app.retryAllFailedDownloads() }, icon = Icon.REFRESH, style = ButtonStyle.QUIET)
                }
            }
        }
        if (model.empty) {
            item(key = "empty") {
                EmptyState("Nothing is downloaded", "Use Download on a movie, an episode, or a season to keep it on this device and watch it without its source.") {
                    Button("Browse movies", { app.go(Destination.Movies) }, if (suggestion == true) Modifier else Modifier.initialFocus(), icon = Icon.MOVIES)
                }
            }
        }
        offered(context, extras)
        section("downloading", "Downloading", model.activeGroups, context)
        if (!model.empty && context.app.platform.downloadNotificationsOff) {
            item(key = "notifications-off") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Note("Notifications are off, so a download in the background shows no progress and cannot be paused from the notification. Downloads still run.")
                    Tab("Notification settings", false) { context.app.platform.openNotificationSettings() }
                }
            }
        }
        queue(context, model.waiting)
        section("stopped", "Didn't finish", model.stoppedGroups, context)
        kept(context, model)
        if (!model.empty || extras.rules.isNotEmpty()) {
            nextOnes(context, extras.rules, notes)
            finishedChoice(context, extras)
            automaticLimit(context, extras)
            space(model, extras)
        }
        item(key = "offline") { OfflineExplained() }
    }
}

/** Downloads' page when there is no list to show: why, and, where reading again may help, a way to. */
@Composable
private fun DownloadsUnavailable(message: String, retry: (() -> Unit)? = null) {
    Page {
        item(key = "heading") { Heading("Downloads", null) }
        item(key = "why") {
            EmptyState(message, if (retry != null) "Reading them again may help." else null, actions = retry?.let { { Button("Try again", it, Modifier.initialFocus(), icon = Icon.REFRESH) } })
        }
    }
}

/** Where focus starts on the page, where it goes after a line is removed, and how a removal is told. */
private class LineFocus(val first: String?, val focusing: String?, val removed: (String) -> Unit, val focused: () -> Unit)

/** What every line of the page needs: the app, what the page knows, and which question is open. */
private class Context(
    val app: AppState,
    val extras: DownloadsExtras,
    val focus: LineFocus,
    val removing: String?,
    val ask: (String?) -> Unit,
    /** More than one profile is on this device: who keeps a copy, and whether it is private, is worth saying. */
    val people: Boolean,
) {
    val guest: Boolean get() = extras.guest
}

@Composable
private fun Note(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
}

// The queue and the lists ---------------------------------------------------------------------

private fun LazyListScope.section(key: String, title: String, groups: List<DownloadGroup>, context: Context) {
    if (groups.isEmpty()) return
    item(key = "header-$key") { SectionHeader(title, Modifier.padding(top = 12.dp)) }
    for ((index, group) in groups.withIndex()) {
        // A show's episodes under the show, named once (M2): the heading is for the eye, not a stop for the remote.
        if (group.show != null) item(key = "show-$key-$index-${group.show}") { ShowHeading(group) }
        items(group.items, key = { it.id }) { item -> Line(item, group, context) }
    }
}

/** What waits, in the order it will be made: one line each, with the words for what it waits for and a way to move it. */
private fun LazyListScope.queue(context: Context, waiting: List<DownloadItem>) {
    if (waiting.isEmpty()) return
    item(key = "header-waiting") { SectionHeader("Waiting", Modifier.padding(top = 12.dp)) }
    val queued = waiting.filter { it.state == DownloadState.QUEUED || it.state == DownloadState.PAUSED }
    items(waiting, key = { it.id }) { item ->
        val at = queued.indexOfFirst { it.id == item.id }
        Line(item, null, context, order = if (at >= 0 && queued.size > 1 && !context.guest) Order(at > 0, at < queued.size - 1) else null)
    }
}

/** "On this device": a film by itself or with its versions, a show with its seasons and each season's episodes. */
private fun LazyListScope.kept(context: Context, model: DownloadsModel) {
    if (model.completedGroups.isEmpty()) return
    item(key = "header-kept") { SectionHeader("On this device", Modifier.padding(top = 12.dp)) }
    for ((index, group) in model.completedGroups.withIndex()) {
        if (group.show != null) {
            item(key = "show-kept-$index-${group.show}") { ShowHeading(group) }
            val seasons = model.extras.seasons[group.show].orEmpty()
            var season: Int? = null
            for (copy in group.items) {
                val number = copy.season ?: 0
                if (number != season) {
                    season = number
                    val line = seasons.firstOrNull { it.number == number }
                    val ids = group.items.filter { (it.season ?: 0) == number }.map { it.id }
                    item(key = "season-${group.show}-$number") { SeasonHeading(context, group, number, line?.kept ?: ids.size, line?.of, line?.bytes ?: group.items.filter { (it.season ?: 0) == number }.sumOf { it.bytes ?: 0L }, line?.ids ?: ids) }
                }
                item(key = copy.id) { Line(copy, group, context) }
            }
        } else if (group.versions) {
            item(key = "versions-kept-$index-${group.items.first().itemId.value}") { VersionsHeading(group) }
            items(group.items, key = { it.id }) { Line(it, group, context) }
        } else {
            items(group.items, key = { it.id }) { Line(it, group, context) }
        }
    }
}

/** A season of a show on this device: how much of it is, its size, and one action to take it all away. */
@Composable
private fun SeasonHeading(context: Context, group: DownloadGroup, number: Int, kept: Int, of: Int?, bytes: Long, ids: List<String>) {
    val title = if (number == 0) "Specials" else "Season $number"
    val counted = if (of != null && kept < of) "$kept of $of kept" else "$kept kept"
    val key = "season:${group.show?.value}:$number"
    val phone = LocalLayout.current.formFactor == FormFactor.PHONE
    val asked = context.removing == key
    if (asked) {
        Question(
            "Remove $title of ${group.title.orEmpty()} from this device?",
            "That frees ${Formatting.size(bytes)}. Only the copies go. They stay in your library, with what you have watched.",
            "Remove season", { context.ask(null); context.app.releaseDownloads(ids) }, { context.ask(null) },
        )
        return
    }
    Row(Modifier.fillMaxWidth().padding(start = if (phone) 4.dp else 8.dp, top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
            Text(title, style = LocalTypography.current.bodyStrong)
            Text(listOfNotNull(counted, Formatting.size(bytes)).joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, figures = true)
        }
        if (!context.guest) Button("Remove season", { context.ask(key) }, style = ButtonStyle.QUIET, name = "Remove $title of ${group.title.orEmpty()} from this device")
    }
}

/** A work with more than one finished copy: one card's worth of words, "2 versions", then each version by its quality. */
@Composable
private fun VersionsHeading(group: DownloadGroup) {
    Column(Modifier.fillMaxWidth().padding(start = 8.dp, top = 10.dp, bottom = 2.dp).semantics(mergeDescendants = true) { heading() }, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(listOfNotNull(group.title, group.items.first().caption).joinToString(", "), style = LocalTypography.current.bodyStrong)
        group.detail?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, figures = true) }
    }
}

/** A show whose episodes follow: its poster, its name, and how many of them there are and their size. */
@Composable
private fun ShowHeading(group: DownloadGroup) {
    val phone = LocalLayout.current.formFactor == FormFactor.PHONE
    val width = if (phone) 44.dp else 52.dp
    Row(
        Modifier.fillMaxWidth().padding(start = 8.dp, top = 10.dp, bottom = 2.dp).semantics(mergeDescendants = true) { heading() },
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val poster = Shapes.small
        Box(Modifier.width(width).aspectRatio(2f / 3f).clip(poster)) {
            ArtworkImage(group.poster, width, Modifier.fillMaxSize()) {
                LetterTile(group.title.orEmpty())
            }
            Box(Modifier.fillMaxSize().border(1.dp, States.layer(0.07f), poster))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(group.title.orEmpty(), style = LocalTypography.current.bodyStrong, maxLines = 2)
            group.detail?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, figures = true) }
        }
    }
}

/** Whether a waiting copy can be moved up or down. */
private class Order(val up: Boolean, val down: Boolean)

/** One line, or the question about taking it away. */
@Composable
private fun Line(item: DownloadItem, group: DownloadGroup?, context: Context, order: Order? = null) {
    if (context.removing == item.id) {
        val others = item.alsoKeptBy
        Question(
            "Remove ${listOfNotNull(item.title, item.caption, item.quality?.takeIf { group?.versions == true }).joinToString(", ")} from this device?",
            if (others.isEmpty()) "Only the copy goes. It stays in your library, with what you have watched."
            else "Only you let go of it. ${others.joinToString(" and ")} keeps it too, so the file stays on this device.",
            "Remove", { context.ask(null); context.focus.removed(item.id); context.app.releaseDownload(item.id) }, { context.ask(null) },
        )
    } else {
        DownloadRow(context, item, episode = group?.show != null, version = group?.versions == true, order = order)
    }
}

/**
 * A copy: its work's artwork and name, the version kept, where it stands, and beside it what can be done. On a
 * television the actions are a step to the right of the line, with room between them so a focused control's
 * ring stays clear of the line's text. What goes further (moving a waiting copy, making it private, keeping it too) is
 * a line of its own beneath.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DownloadRow(context: Context, item: DownloadItem, episode: Boolean, version: Boolean, order: Order?) {
    val app = context.app
    val focus = context.focus
    val layout = LocalLayout.current
    val television = layout.formFactor == FormFactor.TV
    val phone = layout.formFactor == FormFactor.PHONE
    val shape = Shapes.medium
    // Back from the work's page comes back to this line.
    val back = rememberFocusReturn("download/${item.id}")
    val requester = remember { FocusRequester() }
    if (focus.focusing == item.id && layout.showsFocus) {
        LaunchedEffect(Unit) {
            withFrameNanos { }
            runCatching { requester.requestFocus() }
            focus.focused()
        }
    }
    val first = focus.first == item.id
    // Giving up a line that is not finished goes at once: focus moves on first.
    val gone: () -> Unit = { focus.removed(item.id); app.releaseDownload(item.id) }
    val name = listOfNotNull(item.title, item.caption).joinToString(", ")
    val named = if (version && item.quality != null) "the ${item.quality} version of $name" else name
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (television) 24.dp else 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Pressable(
                { back.leaving(); app.navigator.open(Destination.Details(item.itemId, item.scope)) },
                Modifier.weight(1f).then(back.modifier).focusRequester(requester).then(if (first) Modifier.initialFocus() else Modifier),
                shape,
                lift = 0.15f,
            ) { active ->
                Row(
                    Modifier.fillMaxWidth().background(States.layer(if (active) 0.07f else 0f)).padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val poster = Shapes.small
                    val width = if (phone) 44.dp else 52.dp
                    // An episode, and a version beneath its work's heading, sit under a poster they do not repeat: their line starts where the name does.
                    if (episode || version) Spacer(Modifier.width(width)) else Box(Modifier.width(width).aspectRatio(2f / 3f).clip(poster)) {
                        // Too small for a title of its own, and the title is beside it: its letter stands in.
                        ArtworkImage(item.poster, width, Modifier.fillMaxSize()) {
                            LetterTile(item.title)
                        }
                        Box(Modifier.fillMaxSize().border(1.dp, States.layer(0.07f), poster))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        // Under its show, an episode is its number and name; the show's name is the heading above it. A version is named by its quality.
                        Text(
                            if (version) item.quality ?: "This version" else if (episode) item.caption ?: item.title else item.title,
                            style = LocalTypography.current.bodyStrong, maxLines = 2,
                        )
                        if (!episode && !version) item.caption?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 2) }
                        // Whole, however many facts there are: a line of facts that is cut says nothing (review finding).
                        if (item.version.isNotEmpty()) Text(item.version, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, figures = true)
                        // Under "On this device" a kept copy needs no line saying so.
                        if (item.state != DownloadState.COMPLETED) {
                            Text(
                                if (item.state == DownloadState.QUEUED) item.waits ?: item.status else item.status,
                                style = LocalTypography.current.caption,
                                color = if (item.state == DownloadState.FAILED || item.state == DownloadState.UNAVAILABLE) RefluxColors.unavailable else RefluxColors.contentSecondary,
                                figures = true,
                            )
                        }
                        item.advice?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary) }
                        item.reached?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary) }
                        if (item.automatic && item.state != DownloadState.COMPLETED) Text("Kept ready by Reflux", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
                        if (item.removalDue) Text("Chosen to be removed after watching", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
                        item.progress?.let { ProgressBar(it, Modifier.padding(top = 3.dp)) }
                    }
                }
            }
            if (context.guest) return@Row
            Row(horizontalArrangement = Arrangement.spacedBy(if (television) 12.dp else 4.dp), verticalAlignment = Alignment.CenterVertically) {
                // One button per place, whatever the state: its icon changes in it (UX-04) instead of one button being replaced by another.
                val primary: Triple<Icon, String, () -> Unit>? = when (item.state) {
                    DownloadState.QUEUED, DownloadState.PREPARING, DownloadState.DOWNLOADING -> Triple(Icon.PAUSE, "Pause the download of $name") { app.pauseDownload(item.id) }
                    DownloadState.PAUSED -> Triple(Icon.DOWNLOAD, "Continue the download of $name") { app.resumeDownload(item.id) }
                    DownloadState.FAILED, DownloadState.UNAVAILABLE -> Triple(Icon.REFRESH, "Try the download of $name again") { app.resumeDownload(item.id) }
                    else -> null
                }
                if (primary != null) IconButton(primary.first, primary.second, primary.third, tint = RefluxColors.contentSecondary)
                // A copy another profile keeps is not this profile's to remove: it keeps it too first.
                if (item.kept) when (item.state) {
                    DownloadState.QUEUED, DownloadState.PREPARING, DownloadState.DOWNLOADING, DownloadState.PAUSED ->
                        IconButton(Icon.CLOSE, "Cancel the download of $name", gone, tint = RefluxColors.contentSecondary)
                    // What a stopped download has is kept for trying again; giving it up is removing it.
                    DownloadState.FAILED, DownloadState.UNAVAILABLE ->
                        IconButton(Icon.CLOSE, "Remove the download of $name", gone, tint = RefluxColors.contentSecondary)
                    // A finished copy is only removed when the user says so twice.
                    DownloadState.COMPLETED -> IconButton(Icon.CLOSE, "Remove $named from this device", { context.ask(item.id) }, tint = RefluxColors.contentSecondary)
                    DownloadState.CANCELLED -> Unit
                }
            }
        }
        val actions = order != null || item.newer != null || (!context.guest && (!item.kept || (context.people && item.state == DownloadState.COMPLETED))) || item.alsoKeptBy.isNotEmpty()
        if (actions) {
            FlowRow(
                Modifier.padding(start = if (episode || version) 8.dp + (if (phone) 44.dp else 52.dp) + 14.dp else 8.dp + (if (phone) 44.dp else 52.dp) + 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (order != null) {
                    if (order.up) IconButton(Icon.CHEVRON_UP, "Move $name up in the queue", { app.moveDownload(item.id, QueueMove.UP) }, tint = RefluxColors.contentSecondary)
                    if (order.down) IconButton(Icon.CHEVRON_DOWN, "Move $name down in the queue", { app.moveDownload(item.id, QueueMove.DOWN) }, tint = RefluxColors.contentSecondary)
                    if (order.up) Button("To the front", { app.moveDownload(item.id, QueueMove.TOP) }, style = ButtonStyle.QUIET, name = "Move $name to the front of the queue")
                }
                if (item.newer != null) {
                    Text(item.newer, Modifier.padding(end = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
                    Button("See it", { app.navigator.open(Destination.Details(item.itemId, item.scope)) }, style = ButtonStyle.QUIET, name = "See the newer version of $name")
                }
                if (item.alsoKeptBy.isNotEmpty() && item.kept) {
                    Text("Also kept by ${item.alsoKeptBy.joinToString(", ")}", Modifier.padding(end = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
                }
                if (!item.kept && !context.guest) {
                    Text(
                        if (item.alsoKeptBy.isEmpty()) OfflineWords.SHARED_COPY else "Kept by ${item.alsoKeptBy.joinToString(", ")}. Keep it too and it stays when they let go.",
                        Modifier.padding(end = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary,
                    )
                    Button("Keep it too", { app.keepDownloadToo(item.id) }, style = ButtonStyle.QUIET, name = "Keep $named on this device too")
                }
                if (item.kept && context.people && item.state == DownloadState.COMPLETED && !context.guest) {
                    Button(
                        if (item.privateCopy) "Private: make visible" else "Make private",
                        { app.makeDownloadPrivate(item.id, !item.privateCopy) },
                        style = ButtonStyle.QUIET,
                        name = if (item.privateCopy) "$named is private to the people who keep it. Make it visible to everyone" else "Make $named private to the people who keep it",
                    )
                }
            }
        }
    }
}

/** Taking something away asks once, saying what goes and what stays. With a remote, focus starts on Keep, so that a press too many keeps it. */
@Composable
private fun Question(question: String, detail: String, confirm: String, onConfirm: () -> Unit, onKeep: () -> Unit) {
    val answer = remember { FocusRequester() }
    val showsFocus = LocalLayout.current.showsFocus
    LaunchedEffect(Unit) { if (showsFocus) runCatching { answer.requestFocus() } }
    Column(Modifier.fillMaxWidth().pane(question).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(question, style = LocalTypography.current.bodyStrong)
        Text(detail, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(confirm, onConfirm)
            Button("Keep", onKeep, Modifier.focusRequester(answer), style = ButtonStyle.QUIET)
        }
    }
}

// Finished copies -----------------------------------------------------------------------------

/** What was watched to the end: offered, under "ask", to be taken away; or chosen to go, with the way to keep it until it does. */
private fun LazyListScope.offered(context: Context, extras: DownloadsExtras) {
    if (extras.guest) return
    if (extras.offered.isNotEmpty()) {
        item(key = "header-offered") { SectionHeader("Watched", Modifier.padding(top = 12.dp)) }
        item(key = "offered-why") {
            Note("You have watched these to the end. They take ${Formatting.size(extras.offered.sumOf { it.bytes })}. Remove the ones you no longer need; nothing goes unless you say so.")
        }
        items(extras.offered, key = { "offered-${it.id}" }) { copy ->
            if (context.removing == copy.id) {
                Question(
                    "Remove ${listOfNotNull(copy.title, copy.caption).joinToString(", ")} from this device?",
                    "Only the copy goes. It stays in your library, with what you have watched.",
                    "Remove", { context.ask(null); context.app.releaseDownload(copy.id) }, { context.ask(null) },
                )
            } else {
                CopyLine(copy) { IconButton(Icon.CLOSE, "Remove ${listOfNotNull(copy.title, copy.caption).joinToString(", ")}, watched, from this device", { context.ask(copy.id) }, tint = RefluxColors.contentSecondary) }
            }
        }
        if (extras.offered.size > 1) item(key = "offered-all") {
            if (context.removing == "offered-all") {
                Question(
                    "Remove these ${extras.offered.size} watched copies from this device?", "That frees ${Formatting.size(extras.offered.sumOf { it.bytes })}. Only the copies go.",
                    "Remove all", { context.ask(null); context.app.releaseDownloads(extras.offered.map { it.id }) }, { context.ask(null) },
                )
            } else {
                Button("Remove all watched", { context.ask("offered-all") }, style = ButtonStyle.QUIET, name = "Remove all ${extras.offered.size} watched copies from this device")
            }
        }
    }
    if (extras.scheduled.isNotEmpty()) {
        item(key = "header-scheduled") { SectionHeader("Chosen to be removed", Modifier.padding(top = 12.dp)) }
        item(key = "scheduled-why") { Note("These are watched to the end. They go in a day, or when Reflux next starts, unless you keep them.") }
        items(extras.scheduled, key = { "scheduled-${it.id}" }) { copy ->
            CopyLine(copy) { IconButton(Icon.CHECK, "Keep ${listOfNotNull(copy.title, copy.caption).joinToString(", ")} on this device", { context.app.undoRemovals(listOf(copy.id)) }, tint = RefluxColors.contentSecondary) }
        }
        if (extras.scheduled.size > 1) item(key = "scheduled-all") { Button("Keep them all", { context.app.undoRemovals(null) }, style = ButtonStyle.QUIET) }
    }
}

@Composable
private fun CopyLine(copy: OfferedCopy, action: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(copy.title, style = LocalTypography.current.bodyStrong, maxLines = 2)
            Text(listOfNotNull(copy.caption, Formatting.size(copy.bytes)).joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, figures = true)
        }
        action()
    }
}

// The viewer's choices ------------------------------------------------------------------------

/** Per show, off until switched on: the next episodes after the last one watched, how many, and what was added or why it stopped. */
private fun LazyListScope.nextOnes(context: Context, rules: List<ShowRule>, notes: Map<MediaId, NextEpisodesReport>) {
    if (context.guest) return
    item(key = "header-next") { SectionHeader("Keep what's next ready", Modifier.padding(top = 16.dp)) }
    if (rules.isEmpty()) {
        item(key = "next-none") { Note(OfflineWords.NO_RULES) }
        return
    }
    item(key = "next-why") { Note("Off until you switch it on for a show. Reflux then keeps the next ones after the last you watched, never more than the room and the limit below allow.") }
    items(rules, key = { "next-${it.show.value}" }) { rule -> NextRule(context, rule, notes[rule.show]) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NextRule(context: Context, rule: ShowRule, report: NextEpisodesReport?) {
    val app = context.app
    val on = rule.ahead != null
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SwitchRow(
            "Keep what's next in ${rule.title} ready",
            if (on) "The next ${rule.ahead} after the one you watched last." else "Off. Nothing is downloaded for it by itself.",
            on,
        ) { app.keepNextEpisodesOf(rule.show, if (on) null else 3) {} }
        if (on) {
            val ahead = rule.ahead ?: 3
            Row(Modifier.padding(start = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button("Fewer", { app.keepNextEpisodesOf(rule.show, ahead - 1) {} }, enabled = ahead > 1, style = ButtonStyle.QUIET, name = "Keep fewer ready for ${rule.title}, now $ahead")
                Text("$ahead ahead", style = LocalTypography.current.bodyStrong, figures = true)
                Button("More", { app.keepNextEpisodesOf(rule.show, ahead + 1) {} }, enabled = ahead < 10, style = ButtonStyle.QUIET, name = "Keep more ready for ${rule.title}, now $ahead")
            }
            val said = listOfNotNull(report?.let(::reportWords), rule.note)
            for (line in said) Note(line, Modifier.padding(start = 14.dp))
        }
    }
}

/** What keeping the next ones ready did, in words: how many were added, and which limit stopped it, if one did. */
internal fun reportWords(report: NextEpisodesReport): String? {
    val added = report.added.size
    val why = when (report.endedBy) {
        WaitReason.METERED_NETWORK -> "the network is metered"
        WaitReason.BATTERY_LOW -> "the battery is low"
        WaitReason.OVER_LIMIT -> "the limit for automatic downloads is reached"
        WaitReason.NOT_ENOUGH_SPACE -> "there isn't room on this device"
        WaitReason.SYSTEM_STOPPED -> "the system stopped the download"
        null -> null
    }
    return when {
        added > 0 && why != null -> "Added $added, then stopped because $why."
        added > 0 -> "Added $added."
        why != null -> "Stopped because $why."
        else -> null
    }
}

/** Keep (the default), ask, or remove after watching. */
private fun LazyListScope.finishedChoice(context: Context, extras: DownloadsExtras) {
    if (context.guest) return
    item(key = "header-finished") { SectionHeader("When you've watched a copy", Modifier.padding(top = 16.dp)) }
    item(key = "finished-choice") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Choice("Keep it", "Nothing is ever removed for you.", extras.policy == FinishedPolicy.KEEP) { context.app.chooseFinishedPolicy(FinishedPolicy.KEEP) }
            Choice("Ask me", "Watched copies are listed above, with their size, for you to remove.", extras.policy == FinishedPolicy.ASK) { context.app.chooseFinishedPolicy(FinishedPolicy.ASK) }
            Choice(
                "Remove after watching",
                "What you have watched of a show goes in a day, or when Reflux next starts, and you can keep it until then. A film, or anything not watched to the end, stays.",
                extras.policy == FinishedPolicy.REMOVE,
            ) { context.app.chooseFinishedPolicy(FinishedPolicy.REMOVE) }
        }
    }
}

@Composable
private fun Choice(title: String, body: String, selected: Boolean, onChoose: () -> Unit) {
    Pressable(onChoose, Modifier.fillMaxWidth().semantics { this.selected = selected }, Shapes.medium, lift = 0f, role = androidx.compose.ui.semantics.Role.RadioButton) { active ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (active) 0.07f else 0.03f)).padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = LocalTypography.current.bodyStrong, color = if (selected) RefluxColors.contentPrimary else RefluxColors.contentSecondary)
                Text(body, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
            }
            if (selected) Icon(Icon.CHECK, size = 20.dp, tint = RefluxColors.contentPrimary) else Spacer(Modifier.width(20.dp))
        }
    }
}

private const val GB = 1L shl 30
private val LIMITS = listOf(2L, 5L, 10L, 20L, 50L)

/** How much of the room copies Reflux asks for by itself may take together. A copy asked for by hand is not held to it. */
@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.automaticLimit(context: Context, extras: DownloadsExtras) {
    if (context.guest) return
    item(key = "header-limit") { SectionHeader("Room for what Reflux keeps by itself", Modifier.padding(top = 16.dp)) }
    item(key = "limit") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Note(
                "Up to ${Formatting.size(extras.limitBytes)} in all${if (extras.limitChosen) "" else ", a tenth of the free room"}. " +
                    "What you ask for yourself is not held to it, but Reflux asks first when it would pass it.",
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Tab("Automatic", !extras.limitChosen) { context.app.limitAutomaticDownloads(null) }
                for (size in LIMITS) Tab("$size GB", extras.limitChosen && extras.limitBytes == size * GB) { context.app.limitAutomaticDownloads(size * GB) }
            }
        }
    }
}

/** Where the room went, by films, shows and source. */
private fun LazyListScope.space(model: DownloadsModel, extras: DownloadsExtras) {
    if (extras.storage.isEmpty()) return
    item(key = "header-space") { SectionHeader("Where the room went", Modifier.padding(top = 16.dp)) }
    items(extras.storage, key = { "space-${it.label}" }) { line ->
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(line.label, Modifier.weight(1f), style = LocalTypography.current.body, color = RefluxColors.contentSecondary)
            Text(Formatting.size(line.bytes), style = LocalTypography.current.body, figures = true)
        }
    }
}

/** What being offline means for copies, said once on the page that holds them (DOWN-12). */
@Composable
private fun OfflineExplained() {
    Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Offline", Modifier.semantics { heading() }, style = LocalTypography.current.title)
        Note(OfflineWords.EXPLAINED)
    }
}
