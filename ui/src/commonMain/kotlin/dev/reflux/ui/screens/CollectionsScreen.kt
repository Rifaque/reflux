package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.MediaId
import dev.reflux.design.FormFactor
import dev.reflux.design.MaterialRole
import dev.reflux.design.NavigationStyle
import dev.reflux.design.Radius
import dev.reflux.library.CollectionSummary
import dev.reflux.library.LibraryScope
import dev.reflux.library.MediaCollection
import dev.reflux.library.SmartRule
import dev.reflux.ui.LocalChromeInsets
import dev.reflux.ui.LocalSystemBars
import dev.reflux.ui.ReportPageScroll
import dev.reflux.ui.components.ArtworkImage
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.EmptyState
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.IconSwap
import dev.reflux.ui.components.LocalFocusEntry
import dev.reflux.ui.components.LocalFocusedControl
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.TextInput
import dev.reflux.ui.components.TitlePlaceholder
import dev.reflux.ui.components.absorbsPointer
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.focusPanel
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.pane
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.components.takesFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.CollectionDialog
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.MediaCard
import dev.reflux.ui.state.changeRule
import dev.reflux.ui.state.collectionPage
import dev.reflux.ui.state.collectionsModel
import dev.reflux.ui.state.inWords
import dev.reflux.ui.state.kindWord
import dev.reflux.ui.state.makeCollection
import dev.reflux.ui.state.membership
import dev.reflux.ui.state.moveInCollection
import dev.reflux.ui.state.pageState
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.state.removeCollection
import dev.reflux.ui.state.renameCollection
import dev.reflux.ui.state.saveViewAsCollection
import dev.reflux.ui.state.setInCollection
import dev.reflux.ui.state.titlesCount
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass

/**
 * What opens a collection dialog from where the viewer is: the control that has focus is where focus comes back to when it closes,
 * and Quick View, if it is what asked, gives way to it.
 */
@Composable
internal fun rememberCollectionOpener(app: AppState): (CollectionDialog) -> Unit {
    val entry = LocalFocusEntry.current
    val focused = LocalFocusedControl.current
    return remember(app, entry, focused) {
        { dialog ->
            if (app.quickView != null) app.closeQuickView() else focused?.requester?.let { entry?.afterPanel = it }
            app.openCollectionDialog(dialog)
        }
    }
}

/** What a collection is, said where there are none (AC-LIB-08-2). */
private const val WHAT_A_COLLECTION_IS =
    "A collection keeps films and shows together: a list you make, or a saved filter that keeps up with your library. " +
        "Reflux also gathers a film series into one once two of its films are in your library."

/**
 * Every collection of the open profile and every franchise Reflux found (LIB-08), each with artwork made of its works, the kind it is
 * and how many titles it holds. A collection opens on a page of its own.
 */
@Composable
internal fun CollectionsScreen(app: AppState) {
    val loaded by app.pageState("collections") { collectionsModel() }
    val model = loaded ?: return
    val layout = LocalLayout.current
    val open = rememberCollectionOpener(app)
    val grid = rememberLazyGridState()
    ReportPageScroll(remember { derivedStateOf { grid.firstVisibleItemIndex > 0 || grid.firstVisibleItemScrollOffset > 0 } }.value)
    LazyVerticalGrid(
        columns = EqualColumns(layout.posterWidthDp.dp),
        modifier = Modifier.fillMaxSize(),
        state = grid,
        contentPadding = PaddingValues(start = layout.safeMarginDp.dp, end = layout.safeMarginDp.dp, top = LocalChromeInsets.current.top, bottom = LocalChromeInsets.current.bottom),
        horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        fullWidth("header") {
            Column(Modifier.padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PinsRow(app)
                Column(Modifier.pane("Collections"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Collections", Modifier.heading(), style = LocalTypography.current.headline, maxLines = 1)
                    Text(
                        when (model.summaries.size) { 0 -> "None yet"; 1 -> "1 collection"; else -> "${model.summaries.size} collections" },
                        color = RefluxColors.contentTertiary,
                    )
                }
                Button("New collection", { open(CollectionDialog.New()) }, Modifier.initialFocus().testTag("new-collection"), icon = Icon.PLUS, style = ButtonStyle.PRIMARY)
            }
        }
        if (model.summaries.isEmpty()) {
            fullWidth("none") {
                EmptyState(
                    "No collections yet",
                    "$WHAT_A_COLLECTION_IS Make one with New collection, or open Movies or Shows, choose a filter, and Save as collection.",
                )
            }
        }
        if (model.own.isNotEmpty() || model.franchises.isNotEmpty()) {
            fullWidth("yours") { Text("Yours", Modifier.heading(), style = LocalTypography.current.title) }
            if (model.own.isEmpty()) fullWidth("yours-none") { Text("You haven't made one yet. $WHAT_A_COLLECTION_IS", color = RefluxColors.contentSecondary, modifier = Modifier.widthIn(max = 560.dp)) }
        }
        items(model.own, key = { it.collection.id }) { summary -> CollectionCard(summary) { app.navigator.open(Destination.Collection(summary.collection.id)) } }
        if (model.franchises.isNotEmpty()) {
            fullWidth("series") { Text("Film series", Modifier.heading(), style = LocalTypography.current.title) }
            items(model.franchises, key = { it.collection.id }) { summary -> CollectionCard(summary) { app.navigator.open(Destination.Collection(summary.collection.id)) } }
        }
    }
}

/** A collection in the list: its artwork, its name, what kind it is and how many titles it has; one stop, said as one. */
@Composable
private fun CollectionCard(summary: CollectionSummary, onClick: () -> Unit) {
    val collection = summary.collection
    val focusReturn = rememberFocusReturn("collection/${collection.id}")
    val shape = Shapes.medium
    val said = "${collection.name}, ${collection.kindWord}, ${titlesCount(summary.count)}"
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Pressable({ focusReturn.leaving(); onClick() }, focusReturn.modifier.semantics { contentDescription = said }.testTag("collection:${collection.id}"), shape, lift = 0f) { active ->
            Box(Modifier.fillMaxWidth().aspectRatio(2f / 3f).clip(shape).clearAndSetSemantics { }) {
                Cover(collection.name, collection.kindWord, summary.covers)
                if (active) Box(Modifier.fillMaxSize().background(States.layer(0.06f)))
                Box(Modifier.fillMaxSize().border(1.dp, States.layer(0.07f), shape))
            }
        }
        Column(Modifier.padding(horizontal = 2.dp).clearAndSetSemantics { }) {
            Text(collection.name, style = LocalTypography.current.captionStrong, maxLines = 1)
            Text("${collection.kindWord} · ${titlesCount(summary.count)}", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
        }
    }
}

/** Artwork made of the works: four posters where there are four, the first where there are fewer, and the name where there is none. */
@Composable
private fun Cover(name: String, kind: String, covers: List<ArtworkLocator>) {
    val width = LocalLayout.current.posterWidthDp.dp
    when {
        covers.size >= 4 -> Column(Modifier.fillMaxSize()) {
            for (row in 0..1) Row(Modifier.weight(1f).fillMaxWidth()) {
                for (column in 0..1) Box(Modifier.weight(1f).fillMaxSize().border(0.5.dp, RefluxColors.background)) {
                    ArtworkImage(covers[row * 2 + column], width / 2, Modifier.fillMaxSize()) { Box(Modifier.fillMaxSize().background(States.layer(0.06f))) }
                }
            }
        }
        covers.isNotEmpty() -> ArtworkImage(covers.first(), width, Modifier.fillMaxSize()) { TitlePlaceholder(name, kind) }
        else -> TitlePlaceholder(name, kind)
    }
}

/**
 * One collection: its works in the standard grid, with the order and the filters of every library page (AC-LIB-08-1), and what can
 * be done with it. A smart collection says its rules in words, and what is changed on its page is the rule; a manual one is
 * arranged without dragging; a franchise is Reflux's own and only looked at.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CollectionScreen(app: AppState, id: String) {
    val state = app.collectionPage(id)
    val model = state.model
    if (state.gone) {
        Box(Modifier.fillMaxSize().padding(LocalChromeInsets.current.let { PaddingValues(top = it.top, bottom = it.bottom) }).padding(horizontal = LocalLayout.current.safeMarginDp.dp)) {
            EmptyState("This collection is gone", "It was deleted, or it is another profile's.") {
                Button("Collections", { app.go(Destination.Collections) }, Modifier.initialFocus(), icon = Icon.LIBRARY)
            }
        }
        return
    }
    if (model == null) return
    val page = state.page
    val collection = model.collection
    val open = rememberCollectionOpener(app)
    var arranging by rememberSaveable(id) { mutableStateOf(false) }
    // The one thing being asked of the viewer in the page's heading: a new name, a new search, or whether to delete.
    var asking by rememberSaveable(id) { mutableStateOf<String?>(null) }
    val works = model.page.works.size
    if (arranging && collection is MediaCollection.Manual) {
        Arrange(app, collection, model.ordered) { arranging = false }
        return
    }
    LibraryGrid(
        app, page, LibraryScope.Unified,
        below = {
            if (works == 0) {
                if (collection is MediaCollection.Manual) {
                    EmptyState("Nothing in this collection yet", "Open a film or a show, and choose Add to collection.") {
                        Button("Movies", { app.go(Destination.Movies) }, Modifier.initialFocus(), icon = Icon.MOVIES)
                        Button("Shows", { app.go(Destination.Shows) }, icon = Icon.SHOWS)
                    }
                } else {
                    EmptyState("Nothing is in this collection right now", "It fills as films and shows that fit are added to your library.")
                }
            }
        },
    ) {
        PinsRow(app)
        Column(Modifier.pane(collection.name), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(collection.name, Modifier.heading(), style = LocalTypography.current.headline, maxLines = 2)
            val count = if (collection is MediaCollection.Smart || collection is MediaCollection.Franchise) titlesCount(page.listing?.works?.size ?: 0) else page.count()
            Text("${collection.kindWord} · $count", color = RefluxColors.contentTertiary)
            if (collection is MediaCollection.Smart) Rules(model, page.view)
            if (model.manageable) {
                when (asking) {
                    "rename" -> NameField(collection.name, "Rename", "Rename", { asking = null }) { name -> app.renameCollection(collection, name); asking = null }
                    "search" -> NameField(((collection as? MediaCollection.Smart)?.rule as? SmartRule.Search)?.query.orEmpty(), "Search", "Change search", { asking = null }, label = "What it matches") { query ->
                        if (query.isNotBlank()) app.changeRule(collection, SmartRule.Search(query.trim()))
                        asking = null
                    }
                    "delete" -> dev.reflux.ui.screens.Confirm(
                        app, "Delete “${collection.name}”?",
                        "Only this ${if (collection is MediaCollection.Smart) "rule" else "list"} is deleted. Nothing is deleted from your drive or your servers, and no watch history or other profile changes. You can undo it for a few seconds.",
                        confirm = "Delete", onConfirm = { asking = null; app.removeCollection(collection) { app.navigator.back() } }, onCancel = { asking = null },
                    )
                    else -> FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button("Rename", { asking = "rename" }, icon = Icon.MORE, style = ButtonStyle.QUIET, name = "Rename ${collection.name}")
                        if (collection is MediaCollection.Manual && works > 1) Button("Arrange", { arranging = true }, icon = Icon.SORT, style = ButtonStyle.QUIET, name = "Arrange ${collection.name}")
                        if (collection is MediaCollection.Smart && collection.rule is SmartRule.Search) Button("Change search", { asking = "search" }, icon = Icon.SEARCH, style = ButtonStyle.QUIET)
                        Button("Delete", { asking = "delete" }, icon = Icon.CLOSE, style = ButtonStyle.QUIET, name = "Delete ${collection.name}")
                    }
                }
            }
        }
    }
}

/** A smart collection's rules, each in words (AC-LIB-10): the page's own filters are how they are changed. */
@Composable
private fun Rules(model: dev.reflux.ui.state.CollectionModel, view: dev.reflux.library.LibraryView) {
    val rule = (model.rule as? SmartRule.Saved)?.copy(view = view) ?: model.rule ?: return
    val lines = rule.inWords(model.names, model.scopeName)
    Column(Modifier.testTag("rules").semantics(mergeDescendants = true) { contentDescription = "Rules: " + lines.joinToString(". ") }, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Rules", style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary, modifier = Modifier.clearAndSetSemantics { })
        Text(lines.joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, modifier = Modifier.clearAndSetSemantics { })
        if (rule is SmartRule.Saved) Text("Changing the order or the filters below changes the rules.", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, modifier = Modifier.clearAndSetSemantics { })
    }
}

/** A name, or a few words, asked for in place, with its way out. */
@Composable
private fun NameField(initial: String, title: String, confirm: String, onCancel: () -> Unit, label: String = "Name", onDone: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    var refusals by remember { mutableStateOf(0) }
    val done: () -> Unit = { if (text.isBlank()) refusals++ else onDone(text) }
    Column(Modifier.fillMaxWidth().widthIn(max = 520.dp).glass(MaterialRole.ELEVATED, Shapes.large).padding(16.dp).pane(title, onCancel), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextInput(
            text, { text = it.take(60) }, label, Modifier.initialFocus().takesFocus(), last = true, required = true,
            problem = NAME_REQUIRED.takeIf { refusals > 0 && text.isBlank() }, refusals = refusals, check = { NAME_REQUIRED.takeIf { name -> name.isBlank() } }, onDone = done,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(confirm, done, style = ButtonStyle.PRIMARY)
            Button("Cancel", onCancel, style = ButtonStyle.QUIET)
        }
    }
}

private const val NAME_REQUIRED = "Give it a name."

/**
 * A manual collection's works in its own order, each with the way up, down, or out (AC-LIB-09-1): no dragging, so a finger, a
 * keyboard, a controller and a remote all do it. Removing one can be undone.
 */
@Composable
private fun Arrange(app: AppState, collection: MediaCollection.Manual, ordered: List<MediaCard>, done: () -> Unit) {
    val layout = LocalLayout.current
    val insets = LocalChromeInsets.current
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = layout.safeMarginDp.dp, end = layout.safeMarginDp.dp, top = insets.top, bottom = insets.bottom),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item("header") {
            Column(Modifier.padding(bottom = 8.dp).pane("Arrange ${collection.name}"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Arrange ${collection.name}", Modifier.heading(), style = LocalTypography.current.headline, maxLines = 2)
                Text("Move a title up or down, or take it out of the collection. Nothing is deleted from your drive.", color = RefluxColors.contentSecondary, modifier = Modifier.widthIn(max = 560.dp))
                Button("Done", done, Modifier.initialFocus().testTag("arranged"), icon = Icon.CHECK, style = ButtonStyle.PRIMARY)
            }
        }
        itemsIndexed(ordered, key = { _, card -> card.id.value }) { index, card ->
            val title = card.title
            Row(
                Modifier.fillMaxWidth().widthIn(max = 720.dp).glass(MaterialRole.ELEVATED, Shapes.medium).padding(horizontal = 12.dp, vertical = 8.dp).semantics(mergeDescendants = false) { },
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(40.dp).aspectRatio(2f / 3f).clip(Shapes.small).clearAndSetSemantics { }) {
                    ArtworkImage(card.poster, 40.dp, Modifier.fillMaxSize()) { TitlePlaceholder(title, null) }
                }
                Column(Modifier.weight(1f).clearAndSetSemantics { }, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = LocalTypography.current.bodyStrong, maxLines = 2)
                    card.caption?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1) }
                }
                val size = maxOf(48f, layout.minTargetDp).dp
                IconButton(Icon.CHEVRON_UP, "Move $title up", { if (index > 0) app.moveInCollection(collection, card.id, -1) }, Modifier.testTag("up:${card.id.value}"), size = size, glass = true)
                IconButton(Icon.CHEVRON_DOWN, "Move $title down", { if (index < ordered.lastIndex) app.moveInCollection(collection, card.id, 1) }, Modifier.testTag("down:${card.id.value}"), size = size, glass = true)
                IconButton(Icon.CLOSE, "Remove $title from ${collection.name}", { app.setInCollection(collection, card.id, false) }, Modifier.testTag("remove:${card.id.value}"), size = size, glass = true)
            }
        }
    }
}

/** The panel over the page for choosing collections and naming one (LIB-09, LIB-10): a sheet on a phone, a panel elsewhere. */
@Composable
internal fun CollectionDialogOverlay(app: AppState, dialog: CollectionDialog, panel: Modifier = Modifier) {
    val layout = LocalLayout.current
    val phone = layout.navigation == NavigationStyle.BOTTOM_BAR || layout.navigation == NavigationStyle.COMPACT_RAIL
    val bars = LocalSystemBars.current
    val title = when (dialog) {
        is CollectionDialog.AddTo -> "Add to collection"
        is CollectionDialog.New -> "New collection"
        is CollectionDialog.SaveView -> "Save as collection"
    }
    Box(
        Modifier.fillMaxSize().background(RefluxColors.background.copy(alpha = 0.6f)).pointerInput(app) { detectTapGestures { app.closeCollectionDialog() } },
        contentAlignment = if (phone) Alignment.BottomCenter else Alignment.Center,
    ) {
        Column(
            panel.widthIn(max = if (layout.formFactor == FormFactor.TV) 680.dp else 520.dp).fillMaxWidth()
                .then(if (phone) Modifier else Modifier.padding(horizontal = layout.safeMarginDp.dp + 8.dp, vertical = 24.dp))
                .absorbsPointer()
                .glass(MaterialRole.ELEVATED, if (phone) RoundedCornerShape(topStart = Radius.XLARGE.dp, topEnd = Radius.XLARGE.dp) else Shapes.large, tint = androidx.compose.ui.graphics.lerp(RefluxColors.surface, RefluxColors.background, 0.35f).copy(alpha = 0.9f), blurScale = 0.4f)
                .pane(title)
                .focusPanel { app.collectionDialog != null && app.profileGate == null }.focusProperties { onExit = { if (app.collectionDialog != null && app.profileGate == null) cancelFocusChange() } }.focusGroup()
                .then(if (phone) Modifier.padding(start = bars.start, end = bars.end, bottom = bars.bottom) else Modifier)
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, Modifier.heading(), style = LocalTypography.current.headline)
            when (dialog) {
                is CollectionDialog.AddTo -> AddTo(app, dialog)
                is CollectionDialog.New -> Naming(app, "", "Make it", dialog.thenAdd?.let { "It starts with this title in it." }) { name ->
                    app.makeCollection(name, dialog.thenAdd) { made -> if (dialog.thenAdd == null) app.navigator.open(Destination.Collection(made.id)) }
                }
                is CollectionDialog.SaveView -> {
                    Text("The collection keeps these filters and this order, and gains any film or show added later that fits.", color = RefluxColors.contentSecondary)
                    Naming(app, dialog.suggestion, "Save") { name -> app.saveViewAsCollection(name, dialog.rule) }
                }
            }
        }
    }
}

@Composable
private fun Naming(app: AppState, initial: String, confirm: String, note: String? = null, onName: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    var refusals by remember { mutableStateOf(0) }
    val done: () -> Unit = { if (text.isBlank()) refusals++ else { onName(text); app.closeCollectionDialog() } }
    note?.let { Text(it, color = RefluxColors.contentSecondary) }
    TextInput(
        text, { text = it.take(60) }, "Name", Modifier.initialFocus(onArrival = true).takesFocus(), last = true, required = true,
        problem = NAME_REQUIRED.takeIf { refusals > 0 && text.isBlank() }, refusals = refusals, check = { NAME_REQUIRED.takeIf { name -> name.isBlank() } }, onDone = done,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(confirm, done, style = ButtonStyle.PRIMARY)
        Button("Cancel", { app.closeCollectionDialog() }, style = ButtonStyle.QUIET)
    }
}

/** The manual collections, each one press from having the work or not; and the way to a new one. */
@Composable
private fun AddTo(app: AppState, dialog: CollectionDialog.AddTo) {
    val loaded by app.libraryState(dialog.itemId) { membership(dialog.itemId) }
    var naming by remember { mutableStateOf(false) }
    // What was pressed shows at once; what is read says the same a moment later, and takes over.
    val pressed = remember { mutableStateMapOf<String, Boolean>() }
    LaunchedEffect(loaded) { pressed.clear() }
    val membership = loaded ?: return
    Text(dialog.title, color = RefluxColors.contentSecondary, maxLines = 2)
    if (naming) {
        Naming(app, "", "Make it and add", "It starts with ${dialog.title} in it.") { name -> app.makeCollection(name, dialog.itemId) }
        return
    }
    if (membership.collections.isEmpty()) Text("You have no collections yet. $WHAT_A_COLLECTION_IS", color = RefluxColors.contentSecondary)
    Column(Modifier.testTag("choices"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        membership.collections.forEachIndexed { index, collection ->
            val held = pressed[collection.id] ?: (collection.id in membership.holding)
            Pressable(
                { pressed[collection.id] = !held; app.setInCollection(collection, dialog.itemId, !held) },
                Modifier.fillMaxWidth().semantics { contentDescription = collection.name; selected = held; stateDescription = if (held) "In this collection" else "Not in this collection" }
                    .then(if (index == 0) Modifier.initialFocus(onArrival = true).takesFocus() else Modifier),
                Shapes.medium, lift = 0f, role = Role.Checkbox,
            ) { active ->
                Row(
                    Modifier.fillMaxWidth().background(States.layer((if (held) 0.08f else 0.03f) + (if (active) 0.05f else 0f)), Shapes.medium)
                        .heightIn(min = maxOf(48f, LocalLayout.current.minTargetDp).dp).padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconSwap(if (held) Icon.CHECK else Icon.PLUS, size = 18.dp, tint = if (held) RefluxColors.contentPrimary else RefluxColors.contentTertiary)
                    Text(collection.name, Modifier.weight(1f).clearAndSetSemantics { }, style = LocalTypography.current.bodyStrong, maxLines = 1)
                }
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button("New collection", { naming = true }, (if (membership.collections.isEmpty()) Modifier.initialFocus(onArrival = true).takesFocus() else Modifier).testTag("new-collection"), icon = Icon.PLUS)
        Button("Done", { app.closeCollectionDialog() }, style = ButtonStyle.PRIMARY)
    }
    Box(Modifier.announces(null))
}
