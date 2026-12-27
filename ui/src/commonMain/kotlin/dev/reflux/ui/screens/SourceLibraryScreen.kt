package dev.reflux.ui.screens

import dev.reflux.ui.components.focusRoom
import dev.reflux.ui.components.FocusRoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.source.ConnectionKind
import dev.reflux.design.FormFactor
import dev.reflux.library.Library
import dev.reflux.library.LibraryScope
import dev.reflux.library.SourceFolder
import dev.reflux.library.SourceLibrary
import dev.reflux.library.SourceRecord
import dev.reflux.library.inclusion
import dev.reflux.library.placeName
import dev.reflux.library.sourceFolders
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.EmptyState
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.Tab
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.pane
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.contents
import dev.reflux.ui.state.libraryPage
import dev.reflux.ui.state.pageState
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text

/** What a source's own page says beside its works: the source, its libraries or folders, and whether the place still exists. */
internal class PlaceModel(
    val record: SourceRecord,
    val libraries: List<SourceLibrary>,
    val folders: List<SourceFolder>,
    /** What the place is called; null when its source no longer has it. */
    val name: String?,
)

internal fun Library.placeModel(scope: LibraryScope.OfSource, sectioned: Boolean): PlaceModel? {
    val record = source(scope.sourceId) ?: return null
    val libraries = inclusion(scope.sourceId)?.libraries.orEmpty()
    val whole = scope.section == null && scope.folder == null
    return PlaceModel(record, libraries, if (whole && !sectioned && libraries.isEmpty()) sourceFolders(scope.sourceId) else emptyList(), placeName(scope))
}

private class LoadedPlace(val value: PlaceModel?)

/**
 * "Show me what is on this source" (docs/product/NAVIGATION.md, section 4): one source, one of its libraries, or one of its folders,
 * as it is, whether or not it takes part in the unified library. Its works open, play, and are kept from this source's copies; it
 * has the order and the filters of Movies and Shows (SRC-02 to SRC-04), and says when the source is away, refuses Reflux, no longer
 * has this place, or holds nothing.
 *
 * @param pinned it is a place of its own in the navigation: it never becomes another one while it is looked at (SRC-12).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SourceLibraryScreen(app: AppState, opened: LibraryScope.OfSource, pinned: Boolean) {
    // The library shown is the page's own state: Back from a work comes back to it.
    var section by rememberSaveable(opened.sourceId.value, opened.section, opened.folder) { mutableStateOf(opened.section) }
    val scope = opened.copy(section = section)
    val sectioned = app.platform.connections?.sectioned(scope.sourceId) == true
    val loaded by app.pageState("place", scope, sectioned) { LoadedPlace(placeModel(scope, sectioned)) }
    val page = app.libraryPage(pageKey(scope), scope, kind = null)
    val model = (loaded ?: return).value ?: return Removed(app)
    val works = page.model?.works ?: return
    val record = model.record
    val library = model.libraries.firstOrNull { it.id == scope.section }
    val whole = scope.section == null && scope.folder == null
    val lastKnown = app.pins.firstOrNull { it.pin.scope == scope }?.name
    val kind = if (scope.section != null) "library" else if (scope.folder != null) "folder" else "source"
    val gone = model.name == null && record.lastScanAtEpochMs != null
    val title = model.name ?: lastKnown ?: scope.folder?.substringAfterLast('/') ?: "A $kind that is gone"
    val away = record.availability == Availability.UNAVAILABLE
    // A pinned place is unpinned and changed where it is pinned: from its row in the navigation, or on Arrange navigation.
    val pin: @Composable () -> Unit = { if (!gone && !app.pinned(scope)) PinButton(app, scope, title) }
    LibraryGrid(
        app, page, scope, leading = pin,
        below = {
            PlaceNotes(app, model, scope, library, gone, title, works.isEmpty())
            val unsure = works.filter { it.unsure }
            if (unsure.isNotEmpty() && app.canIdentify) Unidentified(app, unsure.size, unsure.first().entry.item.id)
            leftOut(record.leftOut)?.takeIf { whole }?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
            if (model.folders.isNotEmpty()) Folders(app, model.folders, scope)
        },
    ) {
        if (pinned) PinsRow(app)
        Column(Modifier.pane(title), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, Modifier.heading(), style = LocalTypography.current.headline, maxLines = 2)
            val state = when {
                model.record.signInRequired -> "Needs signing in again"
                away -> "Can't be reached"
                record.availability == Availability.UNKNOWN -> "Checking…"
                else -> null
            }
            val included = record.included && (library == null || library.included)
            Text(
                listOfNotNull(
                    if (whole) null else "${kind.replaceFirstChar { it.uppercase() }} of ${record.displayName}",
                    state, if (included) "In your library" else "Not in your library", if (gone) null else page.count(),
                ).joinToString("  ·  "),
                color = RefluxColors.contentTertiary,
            )
            // A source made of several libraries can be looked at one library at a time; a pinned place stays what it is.
            if (!pinned && opened.section == null && opened.folder == null && model.libraries.size > 1) {
                Row(
                    Modifier.focusRoom(horizontal = FocusRoom).horizontalScroll(rememberScrollState()).padding(horizontal = FocusRoom).selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Tab("All", section == null, if (works.isEmpty() && section == null) Modifier.initialFocus() else Modifier) { section = null }
                    model.libraries.forEach { candidate -> Tab(candidate.name, section == candidate.id) { section = candidate.id } }
                }
            }
            // With nothing in it there is no line of controls to stand in.
            if (works.isEmpty()) pin()
        }
    }
}

internal fun pageKey(scope: LibraryScope.OfSource): String =
    "source:" + listOfNotNull(scope.sourceId.value, scope.section?.let { "library:$it" }, scope.folder?.let { "folder:$it" }).joinToString("/")

/** Puts a place in the navigation, or takes it out: the one button for a source, a library and a folder (SRC-01). */
@Composable
internal fun PinButton(app: AppState, scope: LibraryScope.OfSource, name: String, modifier: Modifier = Modifier) {
    val on = app.pinned(scope)
    val sidebar = LocalLayout.current.formFactor != FormFactor.PHONE
    Button(
        if (on) "Unpin" else if (sidebar) "Pin to sidebar" else "Pin", { app.setPinned(scope, !on) }, modifier.testTag("pin"),
        icon = if (on) Icon.PIN_FILLED else Icon.PIN, style = ButtonStyle.QUIET, name = if (on) "Unpin $name" else if (sidebar) "Pin $name to the sidebar" else "Pin $name",
    )
}

/** Why the page is as it is, and what can be done: each state its own words and its own way out (AC-SRC-02-3). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaceNotes(app: AppState, model: PlaceModel, scope: LibraryScope.OfSource, library: SourceLibrary?, gone: Boolean, title: String, empty: Boolean) {
    val record = model.record
    val source = record.displayName
    val kind = app.kindOf(record.id)
    val away = record.availability == Availability.UNAVAILABLE
    val sectioned = app.platform.connections?.sectioned(record.id) == true
    val note = when {
        record.signInRequired -> "$source no longer accepts Reflux's sign-in. What it had is listed as it was last seen; sign in again to play it."
        gone && scope.section != null -> "$source no longer has the library $title, or no longer shares it with this account. Nothing else is shown in its place."
        gone && scope.folder != null -> "$source no longer has the folder $title, or there is nothing to play in it."
        away -> "Reflux can't reach $source right now. What it had is listed as it was last seen, and plays again when it's back."
        record.lastScanAtEpochMs == null -> "Reading $source… Films and shows appear here as they are found."
        empty && sectioned && model.libraries.isEmpty() -> "$source has no libraries with movies or shows."
        empty -> "There are no films or shows here yet."
        !record.included -> "What's here is not in Home, Movies, Shows, or Search. It can be opened and played here, and you can put it in your library from Sources."
        library != null && !library.included -> "This library is not in Home, Movies, Shows, or Search. It can be opened and played here."
        else -> null
    } ?: return
    val start = if (empty) Modifier.initialFocus() else Modifier
    val actions: @Composable () -> Unit = {
        when {
            record.signInRequired && kind != null -> Button("Sign in again", { app.navigator.open(Destination.Connect(kind, record.id)) }, start, icon = Icon.PROFILE)
            gone -> if (app.pinned(scope)) Button("Unpin", { app.setPinned(scope, false, vanishes = true) }, start, icon = Icon.PIN_FILLED, name = "Unpin $title")
            else Button("Show all of $source", { app.navigator.open(Destination.SourceLibrary(record.id)) }, start)
            away -> Button("Try again", { app.checkSource(record.id) }, start, icon = Icon.REFRESH, enabled = record.id !in app.checking)
            record.lastScanAtEpochMs == null -> Button("Sources", { app.go(Destination.Sources) }, start, icon = Icon.SOURCES)
            empty -> Button("Check again", { app.checkSource(record.id) }, start, icon = Icon.REFRESH, enabled = record.id !in app.checking)
        }
    }
    val hasAction = record.signInRequired && kind != null || gone || away || record.lastScanAtEpochMs == null || empty
    if (empty || gone) {
        // A page with nothing to list says so the way every page does (UX-19): what this is, why, and the next step.
        EmptyState(
            when {
                gone -> "Not here any more"
                record.lastScanAtEpochMs == null -> "Reading $source"
                else -> "Nothing here yet"
            },
            note, actions = if (hasAction) actions else null,
        )
    } else {
        Text(note, color = RefluxColors.contentSecondary)
        if (hasAction) FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { actions() }
    }
}

/** Files Reflux is unsure of: they are here, called what their file is called, and can be told what they are (LIB-12). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Unidentified(app: AppState, count: Int, first: MediaId) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp), itemVerticalAlignment = Alignment.CenterVertically) {
        Text(
            if (count == 1) "Reflux isn't sure what 1 title here is. It's listed by its file name and can be played." else "Reflux isn't sure what $count titles here are. They're listed by file name and can be played.",
            Modifier.padding(vertical = 8.dp), color = RefluxColors.contentSecondary,
        )
        val back = rememberFocusReturn("source/identify")
        Button(if (count == 1) "Identify it" else "Identify the first", { back.leaving(); app.navigator.open(Destination.Identify(first)) }, back.modifier, icon = Icon.SEARCH, style = ButtonStyle.QUIET)
    }
}

/** What its last reading left out, and why (AC-LIB-12-2); nothing when nothing was. */
internal fun leftOut(counts: Map<ParsedKind, Int>): String? {
    val total = counts.values.sum().takeIf { it > 0 } ?: return null
    fun part(kind: ParsedKind, one: String, many: String) = counts[kind]?.takeIf { it > 0 }?.let { if (it == 1) "1 $one" else "$it $many" }
    val why = listOfNotNull(
        part(ParsedKind.EXTRA, "trailer or extra", "trailers and extras"),
        part(ParsedKind.SAMPLE, "sample", "samples"),
        part(ParsedKind.DISC_STRUCTURE, "file of a disc copy, which Reflux can't play yet", "files of disc copies, which Reflux can't play yet"),
    ).joinToString(", ")
    return (if (total == 1) "1 file was left out: " else "$total files were left out: ") + why + "."
}

/** The folders at the top of a folder or a share (SRC-11), each a page of its own. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Folders(app: AppState, folders: List<SourceFolder>, scope: LibraryScope.OfSource) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Folders", Modifier.heading(), style = LocalTypography.current.title)
        // The first few, and the rest at a press: a share can have hundreds.
        var all by rememberSaveable(scope.sourceId.value) { mutableStateOf(false) }
        val few = if (LocalLayout.current.formFactor == FormFactor.PHONE) 4 else 12
        androidx.compose.runtime.CompositionLocalProvider(dev.reflux.ui.components.LocalButtonTextGrows provides false) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (if (all) folders else folders.take(few)).forEach { folder ->
                    val back = rememberFocusReturn("folder/${folder.path}")
                    val counts = Formatting.contents(folder.contents.movies, folder.contents.shows)
                    Button(
                        listOfNotNull(folder.name, counts).joinToString("  ·  "),
                        { back.leaving(); app.navigator.open(Destination.SourceLibrary(scope.sourceId, folder = folder.path)) },
                        back.modifier, icon = Icon.FOLDER, name = listOfNotNull("Folder ${folder.name}", counts).joinToString(", "),
                    )
                }
                if (!all && folders.size > few) Button("Show all ${folders.size}", { all = true }, style = ButtonStyle.QUIET, name = "Show all ${folders.size} folders")
            }
        }
    }
}

/** A source that was removed while its page was open: there is nothing left to show, and Back leads out. */
@Composable
private fun Removed(app: AppState) {
    Page {
        item(key = "gone") {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("This source is no longer in Reflux.", color = RefluxColors.contentSecondary)
                Button("Sources", { app.go(Destination.Sources) }, Modifier.initialFocus(), icon = Icon.BACK, style = ButtonStyle.PRIMARY)
            }
        }
    }
}
