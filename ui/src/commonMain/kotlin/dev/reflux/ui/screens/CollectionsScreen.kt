package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.InputModality
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.library.CaptionStyle
import dev.reflux.library.CollectionSummary
import dev.reflux.library.LibraryScope
import dev.reflux.library.MediaCollection
import dev.reflux.library.SmartRule
import dev.reflux.ui.LocalChromeInsets
import dev.reflux.ui.ReportPageScroll
import dev.reflux.ui.components.ArtworkImage
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.CARD_CAPTION
import dev.reflux.ui.components.EmptyState
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.LocalLibraryLook
import dev.reflux.ui.components.NameOnPicture
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.TitlePlaceholder
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.pane
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.components.rememberPanelReturn
import dev.reflux.ui.components.returnsFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.CollectionsModel
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.collectionPage
import dev.reflux.ui.state.collectionsPage
import dev.reflux.ui.state.inWords
import dev.reflux.ui.state.origin
import dev.reflux.ui.state.removeCollection
import dev.reflux.ui.state.titlesCount
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text

/**
 * The collections there are (LIB-13): the servers' own and Reflux's together, each with its artwork, how many titles it holds and
 * where it comes from. Those made in an earlier version follow in a group of their own. It is a library page like the others: the
 * profile's poster size, cards and captions, and an order, filters and a search, each asked of the titles a collection has (B-347).
 * Nothing here makes or edits one (AC-LIB-13-1).
 */
@Composable
internal fun CollectionsScreen(app: AppState) {
    val (page, loaded) = app.collectionsPage()
    val name: @Composable () -> Unit = { Text("Collections", Modifier.heading(), style = LocalTypography.current.headline, maxLines = 1) }
    val model = loaded ?: return LoadingPosters { Column(Modifier.padding(bottom = 6.dp)) { name() } }
    val listing = page.listing ?: return
    val shown = remember(model, listing) {
        val summaries = model.summaries.associateBy { it.work.entry.item.id }
        listing.works.mapNotNull { summaries[it.item.id] }
    }
    val listed = remember(shown, model) { shown.filter { it in model.listed } }
    val earlier = remember(shown, model) { shown.filter { it in model.earlier } }
    val none = model.summaries.isEmpty()
    val nothing = shown.isEmpty() && !none
    val layout = LocalLayout.current
    val grid = rememberLazyGridState()
    SeenFromItsTop(page, grid)
    ReportPageScroll(remember { derivedStateOf { grid.firstVisibleItemIndex > 0 || grid.firstVisibleItemScrollOffset > 0 } }.value)
    val columns = remember { ColumnCount() }
    val cells = libraryCells(columns)
    val reflow = dev.reflux.ui.components.rememberGridReflow(grid, columns, cells) { null }
    LazyVerticalGrid(
        columns = cells,
        modifier = Modifier.fillMaxSize().then(reflow.room),
        state = grid,
        contentPadding = reflow.padding(PaddingValues(start = layout.safeMarginDp.dp, end = layout.safeMarginDp.dp, top = LocalChromeInsets.current.top, bottom = LocalChromeInsets.current.bottom)),
        horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        val first = (listed.firstOrNull() ?: earlier.firstOrNull())?.collection?.id
        fun card(summary: CollectionSummary) = @Composable {
            Box(reflow.card(summary.collection.id), propagateMinConstraints = true) {
                CollectionCard(summary, if (summary.collection.id == first) Modifier.initialFocus() else Modifier) { app.navigator.open(Destination.Collection(summary.collection.id)) }
            }
        }
        fullWidth("header", reflow) {
            LibraryHeader(
                app, page, nothing,
                below = {
                    if (model.listed.isNotEmpty() && model.serversHaveNone) {
                        Text("No collections on ${model.servers.joinToString(" or ")}.", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
                    }
                },
            ) {
                Column(Modifier.pane("Collections"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    name()
                    Text(if (none) "None" else page.count(), color = RefluxColors.contentTertiary)
                }
            }
        }
        if (model.listed.isEmpty()) {
            fullWidth("none", reflow) {
                EmptyState("No collections yet", noCollections(model)) {
                    val focus = if (first == null && !nothing) Modifier.initialFocus() else Modifier
                    Button("Movies", { app.go(Destination.Movies) }, focus, icon = Icon.MOVIES)
                    Button("Shows", { app.go(Destination.Shows) }, icon = Icon.SHOWS)
                }
            }
        }
        items(listed, key = { it.collection.id }) { card(it)() }
        if (earlier.isNotEmpty()) {
            fullWidth("earlier", reflow) { Text("Made in an earlier version", Modifier.heading(), style = LocalTypography.current.title) }
            items(earlier, key = { it.collection.id }) { card(it)() }
        }
    }
}

/** Why there is none, in the words that are true of what is connected (AC-LIB-13-7). */
private fun noCollections(model: CollectionsModel): String {
    val series = "Reflux gathers a film series into one once two of its films are in your library."
    return if (model.servers.isEmpty()) "Collections come from a Jellyfin or Plex server. $series"
    else "${model.servers.joinToString(" and ")} ${if (model.servers.size == 1) "has" else "have"} no collection with a title in your library. $series"
}

/** A collection in the list: its artwork, its name, how many titles it has and where it comes from; one stop, said as one. */
@Composable
private fun CollectionCard(summary: CollectionSummary, modifier: Modifier, onClick: () -> Unit) {
    val collection = summary.collection
    val focusReturn = rememberFocusReturn("collection/${collection.id}")
    val shape = Shapes.medium
    val earlier = collection is MediaCollection.Manual || collection is MediaCollection.Smart
    val said = "${collection.name}, ${titlesCount(summary.count)}, ${collection.origin}"
    val wide = libraryCardsAreWide
    val words = LocalLibraryLook.current.captions
    val pictures = if (wide) summary.wides.ifEmpty { summary.covers.take(1) } else summary.covers
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Pressable({ focusReturn.leaving(); onClick() }, modifier.then(focusReturn.modifier).semantics { contentDescription = said }.testTag("collection:${collection.id}"), shape, lift = 0f, picture = true) { active, pointed ->
            Box(Modifier.fillMaxWidth().aspectRatio(if (wide) 16f / 9f else 2f / 3f).clip(shape).clearAndSetSemantics { }) {
                Cover(collection.name, pictures)
                if (pointed) Box(Modifier.fillMaxSize().background(States.layer(0.06f)))
                if (words == CaptionStyle.NONE_ON_HOVER && active && pictures.isNotEmpty() && LocalLayout.current.modality != InputModality.TOUCH) NameOnPicture(collection.name)
                Box(Modifier.fillMaxSize().border(1.dp, States.layer(0.07f), shape))
            }
        }
        if (words != CaptionStyle.NONE_ON_HOVER) Column(Modifier.padding(horizontal = 2.dp).clearAndSetSemantics { testTag = CARD_CAPTION }) {
            Text(collection.name, style = LocalTypography.current.captionStrong, maxLines = 1)
            if (words == CaptionStyle.TITLE_AND_YEAR) {
                Text(titlesCount(summary.count), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1)
                // The group's heading says it of those made before.
                if (!earlier) Text(collection.origin, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
            }
        }
    }
}

/** Artwork made of the works: four pictures where there are four, the first where there are fewer, and the name where there is none. */
@Composable
private fun Cover(name: String, covers: List<ArtworkLocator>) {
    val width = libraryCells().minimum
    when {
        covers.size >= 4 -> Column(Modifier.fillMaxSize()) {
            for (row in 0..1) Row(Modifier.weight(1f).fillMaxWidth()) {
                for (column in 0..1) Box(Modifier.weight(1f).fillMaxSize().border(0.5.dp, RefluxColors.background)) {
                    ArtworkImage(covers[row * 2 + column], width / 2, Modifier.fillMaxSize()) { Box(Modifier.fillMaxSize().background(States.layer(0.06f))) }
                }
            }
        }
        covers.isNotEmpty() -> ArtworkImage(covers.first(), width, Modifier.fillMaxSize()) { TitlePlaceholder(name, "Collection") }
        else -> TitlePlaceholder(name, "Collection")
    }
}

/**
 * One collection: its works in the standard grid, with the order and the filters of every library page. A server's and
 * Reflux's own are only looked at; one made in an earlier version is too, and can be removed (AC-LIB-13-6).
 */
@Composable
internal fun CollectionScreen(app: AppState, id: String) {
    val state = app.collectionPage(id)
    val model = state.model
    if (state.gone) {
        Box(Modifier.fillMaxSize().padding(LocalChromeInsets.current.let { PaddingValues(top = it.top, bottom = it.bottom) }).padding(horizontal = LocalLayout.current.safeMarginDp.dp)) {
            EmptyState("This collection is gone", "It was removed, or this profile does not see it.") {
                Button("Collections", { app.go(Destination.Collections) }, Modifier.initialFocus(), icon = Icon.LIBRARY)
            }
        }
        return
    }
    if (model == null) return
    val page = state.page
    val collection = model.collection
    // Asking whether to remove, in the page's heading.
    var asking by rememberSaveable(id) { mutableStateOf(false) }
    val returns = rememberPanelReturn()
    LibraryGrid(
        app, page, LibraryScope.Unified,
        below = {
            if (model.page.works.isEmpty()) {
                EmptyState("Nothing in this collection is in your library", "What it holds appears here when it is in your library again.") {
                    Button("Collections", { app.go(Destination.Collections) }, Modifier.initialFocus(), icon = Icon.LIBRARY)
                }
            }
        },
    ) {
        Column(Modifier.pane(collection.name), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(collection.name, Modifier.heading(), style = LocalTypography.current.headline, maxLines = 2)
            val count = if (collection is MediaCollection.Manual) page.count() else titlesCount(page.listing?.works?.size ?: 0)
            Text("$count · ${collection.origin}", color = RefluxColors.contentTertiary)
            model.rule?.let { Rules(it, model) }
            if (model.removable) {
                if (asking) {
                    dev.reflux.ui.screens.Confirm(
                        app, "Remove “${collection.name}”?",
                        "Only this ${if (collection is MediaCollection.Smart) "rule" else "list"} is removed. Nothing is deleted from your drive or your servers, and no watch history or other profile changes. You can undo it for a few seconds.",
                        confirm = "Remove", onConfirm = { asking = false; app.removeCollection(collection) { app.navigator.back() } }, onCancel = { asking = false; returns.back() },
                    )
                } else {
                    Button("Remove", { asking = true }, Modifier.returnsFocus(returns), icon = Icon.CLOSE, style = ButtonStyle.QUIET, name = "Remove ${collection.name}")
                }
            }
        }
    }
}

/** A saved rule made in an earlier version, in words. */
@Composable
private fun Rules(rule: dev.reflux.library.SmartRule, model: dev.reflux.ui.state.CollectionModel) {
    val lines = rule.inWords(model.names, model.scopeName)
    Column(Modifier.testTag("rules").semantics(mergeDescendants = true) { contentDescription = "Rules: " + lines.joinToString(". ") }, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Rules", style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary, modifier = Modifier.clearAndSetSemantics { })
        Text(lines.joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, modifier = Modifier.clearAndSetSemantics { })
    }
}
