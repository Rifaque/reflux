package dev.reflux.ui.screens

import dev.reflux.ui.components.giveFocus
import dev.reflux.ui.components.LocalFocusEntry
import dev.reflux.ui.CompactRowBottom
import dev.reflux.ui.LocalChromeInsets
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.LocalPinnableContainer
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
import dev.reflux.core.model.ArtworkLocator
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
    LaunchedEffect(ruled) { if (ruled) app.keepNextEpisodesNow { } }
    // The first line is where a remote starts; without any, the one action there is.
    val lines = model.running + model.waiting + model.stopped + model.completed
    val first = lines.firstOrNull()?.id
    var removing by remember { mutableStateOf<String?>(null) }
    // The copies chosen for doing one thing with several; null while nothing is being chosen.
    var chosen by remember { mutableStateOf<Set<String>?>(null) }
    // When a line goes, focus goes to the one after it (or before it), not off the page.
    var focusing by remember { mutableStateOf<String?>(null) }
    val removed: (String) -> Unit = { id ->
        val index = lines.indexOfFirst { it.id == id }
        focusing = (lines.getOrNull(index + 1) ?: lines.getOrNull(index - 1))?.id
    }
    val lineFocused: () -> Unit = { focusing = null }
    val copies = model.completed
    val here = remember(copies) { copies.mapTo(LinkedHashSet()) { it.id } }
    val selection = chosen?.let { ids -> Selection(ids intersect here) { chosen = it } }
    val transfer = app.platform.transfer
    val exporting = transfer?.exporter?.state?.collectAsState()?.value
    // The rows are drawn anew as choosing begins and ends, so focus is given to a line that is there on both sides of it.
    val choose: (Set<String>?) -> Unit = { ids ->
        removing = null
        focusing = ids?.firstOrNull() ?: copies.firstOrNull()?.id
        chosen = ids
    }
    if (chosen != null) {
        ClosesOnBack(app) { choose(null) }
        if (copies.isEmpty()) LaunchedEffect(Unit) { chosen = null }
    }
    var menuOf by remember { mutableStateOf<String?>(null) }
    val bar = remember { FocusRequester() }
    val context = DownloadsContext(app, extras, LineFocus(first, focusing, removed, lineFocused, remember { HeldLine() }), removing, { removing = it }, app.profilesShown, selection, { choose(setOf(it)) }, { menuOf = it }, bar)
    val question = app.exportQuestion
    val anyRunning = model.active.any { it.state != DownloadState.PAUSED }
    val anyPaused = model.active.any { it.state == DownloadState.PAUSED }
    val anyFailed = model.stopped.any { it.state == DownloadState.FAILED }
    val insets = LocalChromeInsets.current
    Column(Modifier.fillMaxSize()) {
    if (selection != null) SelectionBar(context, selection, copies, Modifier.padding(top = if (LocalLayout.current.formFactor == FormFactor.PHONE) maxOf(insets.top, CompactRowBottom) else insets.top)) { choose(null) }
    CompositionLocalProvider(LocalChromeInsets provides if (selection != null) insets.copy(top = 0.dp) else insets) {
    Box(Modifier.weight(1f)) {
    if (selection != null) Page {
        if (removing == CHOSEN) item(key = "remove-chosen") { RemoveChosen(context, selection, copies) { choose(null) } }
        kept(context, model)
    } else Page {
        item(key = "heading") {
            // A phone held upright has little room beside the name: what is there is its icon alone.
            val upright = LocalLayout.current.navigation == dev.reflux.design.NavigationStyle.BOTTOM_BAR
            // What there is and what room is left are a line of their own, under the name: beside the buttons it broke.
            Column(Modifier.padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val summary: @Composable () -> Unit = { if (!model.empty) Text(model.summary, color = RefluxColors.contentSecondary) }
                val selects = !extras.guest && copies.isNotEmpty()
                val keeps = !extras.guest && suggestion == true
                // The name is one line. Where the words beside it leave too little room (a larger interface, a wide font), what is
                // beside it is its icon alone, as on a phone; asked again when the room or the size of the text changes,
                // and not when only the input does: the button being pressed would be replaced under the pointer.
                val room = LocalLayout.current
                var tight by remember(room.columns, room.posterWidthDp, room.navigationWidthDp, LocalDensity.current, selects, keeps) { mutableStateOf(false) }
                val select: @Composable () -> Unit = { if (selects) Button("Select", { choose(emptySet()) }, icon = Icon.CHECK, style = ButtonStyle.QUIET, name = "Select downloads") }
                // Where the profile's button is in the corner beside it: level with that, and ending before it.
                Row((if (insets.besideCorner) Modifier.raised(16.dp).padding(end = 48.dp) else Modifier).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (upright) 0.dp else 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { PageName { if (it > 1) tight = true } }
                    if (!upright) select()
                    if (keeps) KeepWatching(brief = upright || tight) { app.offlineOpen = true }
                    IconButton(Icon.SETTINGS, "Download settings", { app.navigator.open(Destination.SettingsPage(dev.reflux.ui.state.SettingsCategory.DOWNLOADS)) }, tint = RefluxColors.contentSecondary)
                }
                // An upright phone has the page's own two on the name's line (B-354), and choosing among what is listed on the list's.
                if (upright && selects) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { summary() }
                    select()
                } else summary()
            }
        }
        if (question != null) item(key = "export-question") { ExportAsks(app, question) }
        if (exporting != null) item(key = "export") { ExportPanel(app, exporting) }
        if (extras.guest) item(key = "guest") { DownloadNote(OfflineWords.GUEST) }
        if (!extras.guest && (anyRunning || anyPaused || anyFailed)) {
            item(key = "actions") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (anyRunning) Button("Pause all", { app.pauseAllDownloads() }, icon = Icon.PAUSE, style = ButtonStyle.QUIET)
                    if (anyPaused) Button("Resume all", { app.resumeAllDownloads() }, icon = Icon.RESUME, style = ButtonStyle.QUIET)
                    if (anyFailed) Button("Retry all that stopped", { app.retryAllFailedDownloads() }, icon = Icon.REFRESH, style = ButtonStyle.QUIET)
                }
            }
        }
        if (model.empty) {
            item(key = "empty") {
                EmptyState("Nothing is downloaded", "Use Download on a movie, an episode, or a season to keep it on this device and watch it without its source.") {
                    Button("Browse movies", { app.go(Destination.Movies) }, Modifier.initialFocus(), icon = Icon.MOVIES)
                    Button("Browse shows", { app.go(Destination.Shows) }, icon = Icon.SHOWS)
                }
            }
        }
        section("downloading", "Downloading", model.activeGroups, context)
        if (!model.empty && context.app.platform.downloadNotificationsOff) {
            item(key = "notifications-off") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DownloadNote("Notifications are off, so a download in the background shows no progress and cannot be paused from the notification. Downloads still run.")
                    Tab("Notification settings", false) { context.app.platform.openNotificationSettings() }
                }
            }
        }
        queue(context, model.waiting)
        section("stopped", "Didn't finish", model.stoppedGroups, context)
        kept(context, model)
        offered(context, extras)
    }
    }
    }
    }
    val menu = menuOf?.let { id -> copies.firstOrNull { it.id == id } }
    if (menu != null) CopyMenu(context, menu) { menuOf = null }
}

/** Drawn [by] higher than it would stand, and what follows moves up with it. */
private fun Modifier.raised(by: androidx.compose.ui.unit.Dp) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.width, (placeable.height - by.roundToPx()).coerceAtLeast(0)) { placeable.place(0, -by.roundToPx()) }
}

/** The page's name, by itself: what is beside and beneath it is the page's own. */
@Composable
private fun PageName(lines: (Int) -> Unit = {}) =
    Text("Downloads", Modifier.semantics { heading() }, style = LocalTypography.current.headline, onTextLayout = { lines(it.lineCount) })

/**
 * Keeps what is being watched, from the head of the page beside its settings: a quiet button, or its icon alone
 * ([brief]) on a phone held upright, which has not the room for its words.
 */
@Composable
private fun KeepWatching(brief: Boolean, onOpen: () -> Unit) {
    val name = "Keep what you're watching"
    if (brief) IconButton(Icon.DOWNLOAD, name, onOpen, tint = RefluxColors.contentSecondary)
    else Button(name, onOpen, icon = Icon.DOWNLOAD, style = ButtonStyle.QUIET)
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
internal class LineFocus(val first: String?, val focusing: String?, val removed: (String) -> Unit, val focused: () -> Unit, val held: HeldLine)

/**
 * The line that has focus now, and which of its buttons. A copy that starts or finishes goes to another part of the page, where its
 * line is made anew: it takes focus along (B-337), and not to whatever happened to stand beside the old place.
 */
internal class HeldLine {
    var id: String? = null
    var button: Button? = null

    enum class Button { STATE, GIVE_UP }
}

/** What every line of the page needs: the app, what the page knows, and which question is open. */
internal class DownloadsContext(
    val app: AppState,
    val extras: DownloadsExtras,
    val focus: LineFocus,
    val removing: String?,
    val ask: (String?) -> Unit,
    /** More than one profile is on this device: who keeps a copy, and whether it is private, is worth saying. */
    val people: Boolean,
    /** What is chosen, while the viewer is choosing. */
    val selection: Selection?,
    /** Begins choosing, with this copy. */
    val select: (String) -> Unit,
    /** Opens the menu of a copy, or closes it. */
    val menu: (String?) -> Unit,
    /** The bar over the page while choosing: to the right of every line, for a remote deep in a long list. */
    val bar: FocusRequester,
) {
    val guest: Boolean get() = extras.guest
}

@Composable
internal fun DownloadNote(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
}

// The queue and the lists ---------------------------------------------------------------------

private fun LazyListScope.section(key: String, title: String, groups: List<DownloadGroup>, context: DownloadsContext) {
    if (groups.isEmpty()) return
    item(key = "header-$key") { SectionHeader(title, Modifier.padding(top = 12.dp)) }
    for ((index, group) in groups.withIndex()) {
        // A show's episodes under the show, named once (M2): the heading is for the eye, not a stop for the remote.
        if (group.show != null) item(key = "show-$key-$index-${group.show}") { ShowHeading(group) }
        items(group.items, key = { it.id }) { item -> Line(item, group, context) }
    }
}

/** What waits, in the order it will be made: one line each, with the words for what it waits for and a way to move it. */
private fun LazyListScope.queue(context: DownloadsContext, waiting: List<DownloadItem>) {
    if (waiting.isEmpty()) return
    item(key = "header-waiting") { SectionHeader("Waiting", Modifier.padding(top = 12.dp)) }
    val queued = waiting.filter { it.state == DownloadState.QUEUED || it.state == DownloadState.PAUSED }
    items(waiting, key = { it.id }) { item ->
        val at = queued.indexOfFirst { it.id == item.id }
        Line(item, null, context, order = if (at >= 0 && queued.size > 1 && !context.guest) Order(at > 0, at < queued.size - 1) else null)
    }
}

/** "On this device": a film by itself or with its versions, a show with its seasons and each season's episodes. */
private fun LazyListScope.kept(context: DownloadsContext, model: DownloadsModel) {
    if (model.completedGroups.isEmpty()) return
    item(key = "header-kept") { SectionHeader("On this device", Modifier.padding(top = 12.dp)) }
    for ((index, group) in model.completedGroups.withIndex()) {
        if (group.show != null) {
            item(key = "show-kept-$index-${group.show}") {
                val chosen = context.selection
                if (chosen == null) ShowHeading(group) else GroupChoice(context, chosen, group.title.orEmpty(), group.items, Modifier.padding(top = 10.dp)) { GroupFacts(group.poster, group.title.orEmpty(), group.detail) }
            }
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
private fun SeasonHeading(context: DownloadsContext, group: DownloadGroup, number: Int, kept: Int, of: Int?, bytes: Long, ids: List<String>) {
    val title = if (number == 0) "Specials" else "Season $number"
    val counted = if (of != null && kept < of) "$kept of $of kept" else "$kept kept"
    val key = "season:${group.show?.value}:$number"
    val phone = LocalLayout.current.formFactor == FormFactor.PHONE
    val asked = context.removing == key
    context.selection?.let { chosen ->
        GroupChoice(context, chosen, "$title of ${group.title.orEmpty()}", group.items.filter { (it.season ?: 0) == number }) {
            Column(Modifier.weight(1f)) {
                Text(title, style = LocalTypography.current.bodyStrong)
                Text(listOfNotNull(counted, Formatting.size(bytes)).joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, figures = true)
            }
        }
        return
    }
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
    Row(
        Modifier.fillMaxWidth().padding(start = 8.dp, top = 10.dp, bottom = 2.dp).semantics(mergeDescendants = true) { heading() },
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
    ) { GroupFacts(group.items.first().poster, listOfNotNull(group.title, group.items.first().caption).joinToString(", "), group.detail) }
}

/** A show whose episodes follow: its poster, its name, and how many of them there are and their size. */
@Composable
private fun ShowHeading(group: DownloadGroup) {
    Row(
        Modifier.fillMaxWidth().padding(start = 8.dp, top = 10.dp, bottom = 2.dp).semantics(mergeDescendants = true) { heading() },
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { GroupFacts(group.poster, group.title.orEmpty(), group.detail) }
}

/** The poster, the name and the count that head what belongs together, on the page and while several are chosen alike. */
@Composable
internal fun RowScope.GroupFacts(art: ArtworkLocator?, title: String, detail: String?) {
    val width = if (LocalLayout.current.formFactor == FormFactor.PHONE) 44.dp else 52.dp
    val poster = Shapes.small
    Box(Modifier.width(width).aspectRatio(2f / 3f).clip(poster)) {
        ArtworkImage(art, width, Modifier.fillMaxSize()) {
            LetterTile(title)
        }
        Box(Modifier.fillMaxSize().border(1.dp, States.layer(0.07f), poster))
    }
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = LocalTypography.current.bodyStrong, maxLines = 2)
        detail?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, figures = true) }
    }
}

/** Whether a waiting copy can be moved up or down. */
private class Order(val up: Boolean, val down: Boolean)

/** One line, or the question about taking it away. */
@Composable
private fun Line(item: DownloadItem, group: DownloadGroup?, context: DownloadsContext, order: Order? = null) {
    context.selection?.let { return ChoiceRow(context, it, item, episode = group?.show != null, version = group?.versions == true) }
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
private fun DownloadRow(context: DownloadsContext, item: DownloadItem, episode: Boolean, version: Boolean, order: Order?) {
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
        val entry = LocalFocusEntry.current
        LaunchedEffect(Unit) {
            entry.giveFocus(requester)
            focus.focused()
        }
    }
    val held = focus.held
    // Asked as the line is made, before the one it replaces is gone and focus with it.
    // Where the viewer has not moved, the page goes on showing what is being made: a copy that finishes takes nothing down with it.
    val here = LocalFocusEntry.current
    val takes = remember { held.button.takeIf { held.id == item.id } to (held.id == item.id && (item.state != DownloadState.COMPLETED || here?.movedOn == true)) }
    val stateButton = remember { FocusRequester() }
    val giveUpButton = remember { FocusRequester() }
    if (takes.second && layout.showsFocus) {
        val entry = LocalFocusEntry.current
        // Its new place can be out of sight: the list keeps the line until it has focus, which brings it there.
        val list = LocalPinnableContainer.current
        var kept by remember { mutableStateOf(true) }
        if (kept) DisposableEffect(list) {
            val pin = list?.pin()
            onDispose { pin?.release() }
        }
        LaunchedEffect(Unit) {
            // A finished copy has other buttons in the same places: the line itself, so that the next press does nothing unexpected.
            entry.giveFocus(if (item.state == DownloadState.COMPLETED || context.guest) requester else when (takes.first) {
                HeldLine.Button.STATE -> stateButton
                HeldLine.Button.GIVE_UP -> if (item.kept) giveUpButton else requester
                null -> requester
            })
            kept = false
        }
    }
    fun Modifier.button(which: HeldLine.Button, requester: FocusRequester) = focusRequester(requester).onFocusChanged { if (it.hasFocus) held.button = which else if (held.id == item.id && held.button == which) held.button = null }
    val first = focus.first == item.id
    // Giving up a line that is not finished goes at once: focus moves on first.
    val gone: () -> Unit = { focus.removed(item.id); app.releaseDownload(item.id) }
    val name = listOfNotNull(item.title, item.caption).joinToString(", ")
    val named = item.named(version)
    val finished = item.state == DownloadState.COMPLETED
    val menu: (() -> Unit)? = if (finished && !context.guest) ({ context.menu(item.id) }) else null
    Column(
        Modifier.fillMaxWidth().onFocusChanged { if (it.hasFocus) held.id = item.id else if (held.id == item.id) held.id = null },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (television) 24.dp else 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Pressable(
                { back.leaving(); app.navigator.open(Destination.Details(item.itemId, item.scope)) },
                Modifier.weight(1f).then(back.modifier).focusRequester(requester).then(if (first) Modifier.initialFocus() else Modifier),
                shape,
                lift = 0.15f,
                onContext = menu,
                contextLabel = "Options",
            ) { _, pointed ->
                Row(
                    Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.07f else 0f)).padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CopyFacts(item, episode, version)
                }
            }
            val play: @Composable () -> Unit = {
                IconButton(Icon.PLAY, "Play $named", { app.play(item.itemId, versionId = item.copy, scope = item.scope) }, tint = RefluxColors.contentSecondary)
            }
            if (context.guest) {
                if (finished) play()
                return@Row
            }
            Row(horizontalArrangement = Arrangement.spacedBy(if (television) 12.dp else 4.dp), verticalAlignment = Alignment.CenterVertically) {
                // One button per place, whatever the state: its icon changes in it (UX-04) instead of one button being replaced by another.
                val primary: Triple<Icon, String, () -> Unit>? = when (item.state) {
                    DownloadState.QUEUED, DownloadState.PREPARING, DownloadState.DOWNLOADING -> Triple(Icon.PAUSE, "Pause the download of $name") { app.pauseDownload(item.id) }
                    DownloadState.PAUSED -> Triple(Icon.RESUME, "Continue the download of $name") { app.resumeDownload(item.id) }
                    DownloadState.FAILED, DownloadState.UNAVAILABLE -> Triple(Icon.REFRESH, "Try the download of $name again") { app.resumeDownload(item.id) }
                    else -> null
                }
                if (finished) {
                    play()
                    IconButton(Icon.MORE, "Options for $named", { context.menu(item.id) }, tint = RefluxColors.contentSecondary)
                }
                if (primary != null) IconButton(primary.first, primary.second, primary.third, Modifier.button(HeldLine.Button.STATE, stateButton), tint = RefluxColors.contentSecondary)
                // A copy another profile keeps is not this profile's to remove: it keeps it too first.
                if (item.kept) when (item.state) {
                    DownloadState.QUEUED, DownloadState.PREPARING, DownloadState.DOWNLOADING, DownloadState.PAUSED ->
                        IconButton(Icon.CLOSE, "Cancel the download of $name", gone, Modifier.button(HeldLine.Button.GIVE_UP, giveUpButton), tint = RefluxColors.contentSecondary)
                    // What a stopped download has is kept for trying again; giving it up is removing it.
                    DownloadState.FAILED, DownloadState.UNAVAILABLE ->
                        IconButton(Icon.CLOSE, "Remove the download of $name", gone, Modifier.button(HeldLine.Button.GIVE_UP, giveUpButton), tint = RefluxColors.contentSecondary)
                    // A finished copy is removed from its menu, and asked about there.
                    DownloadState.COMPLETED, DownloadState.CANCELLED -> Unit
                }
            }
        }
        val actions = order != null || item.newer != null || (!context.guest && !item.kept) || item.privateCopy || item.alsoKeptBy.isNotEmpty()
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
                if (item.newer != null) NewerVersionActions(app, item, name)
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
                if (item.privateCopy) Text("Private to the people who keep it", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
            }
        }
    }
}

/** A copy as its line shows it, on the page and while several are chosen alike: its poster, its name, the version kept, and where it stands. */
@Composable
internal fun RowScope.CopyFacts(item: DownloadItem, episode: Boolean, version: Boolean) {
    val phone = LocalLayout.current.formFactor == FormFactor.PHONE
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
                item.waits ?: item.status,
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

/** Taking something away asks once, saying what goes and what stays. With a remote, focus starts on Keep, so that a press too many keeps it. */
@Composable
internal fun Question(question: String, detail: String, confirm: String, onConfirm: () -> Unit, onKeep: () -> Unit, keep: String = "Keep") {
    val answer = remember { FocusRequester() }
    val showsFocus = LocalLayout.current.showsFocus
    val entry = LocalFocusEntry.current
    LaunchedEffect(Unit) { if (showsFocus) entry.giveFocus(answer) }
    Column(Modifier.fillMaxWidth().pane(question).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(question, style = LocalTypography.current.bodyStrong)
        Text(detail, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(confirm, onConfirm)
            Button(keep, onKeep, Modifier.focusRequester(answer), style = ButtonStyle.QUIET)
        }
    }
}

// Finished copies -----------------------------------------------------------------------------

/** What was watched to the end: offered, under "ask", to be taken away; or chosen to go, with the way to keep it until it does. */
private fun LazyListScope.offered(context: DownloadsContext, extras: DownloadsExtras) {
    if (extras.guest) return
    if (extras.offered.isNotEmpty()) {
        item(key = "header-offered") { SectionHeader("Watched", Modifier.padding(top = 12.dp)) }
        item(key = "offered-why") {
            DownloadNote("You have watched these to the end. They take ${Formatting.size(extras.offered.sumOf { it.bytes })}. Remove the ones you no longer need; nothing goes unless you say so.")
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
        item(key = "scheduled-why") { DownloadNote("These are watched to the end. They go in a day, or when Reflux next starts, unless you keep them.") }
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


/** A copy by the name its controls say: with its quality where its work has more than one. */
internal fun DownloadItem.named(version: Boolean): String {
    val name = listOfNotNull(title, caption).joinToString(", ")
    return if (version && quality != null) "the $quality version of $name" else name
}
