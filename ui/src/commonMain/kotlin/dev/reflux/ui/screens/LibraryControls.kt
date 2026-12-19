package dev.reflux.ui.screens

import dev.reflux.ui.components.FocusGlowReach
import dev.reflux.ui.components.focusRoom
import dev.reflux.ui.components.FocusRoom
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.reflux.core.model.MediaKind
import dev.reflux.design.FormFactor
import dev.reflux.design.MaterialRole
import dev.reflux.design.NavigationStyle
import dev.reflux.design.Radius
import dev.reflux.design.StateLayers
import dev.reflux.library.LibrarySort
import dev.reflux.ui.LocalSystemBars
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.ChoiceChip
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.InputKind
import dev.reflux.ui.components.LocalFocusEntry
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.Tab
import dev.reflux.ui.components.TextInput
import dev.reflux.ui.components.absorbsPointer
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.focusPanel
import dev.reflux.ui.components.growsFrom
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.pane
import dev.reflux.ui.components.takesFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.FilterGroup
import dev.reflux.ui.state.FilterOption
import dev.reflux.ui.state.LibraryPage
import dev.reflux.ui.state.ViewPanel
import dev.reflux.ui.state.ViewStep
import dev.reflux.ui.state.direction
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass
import dev.reflux.ui.components.EmptyState

/** How a window's sort and filter are shown (FI-01): the same choices, in the form that suits what is in the hand. */
internal enum class ViewPanelForm {
    /** From the bottom of a phone, or of a tablet held upright. */
    SHEET,

    /** Down the right side: a tablet or a phone on its side. */
    SIDE,

    /** Beneath its button, on a desktop. */
    MENU,

    /** Down a television's right side, one choice at a time. */
    STEPS,
    ;

    companion object {
        fun of(formFactor: FormFactor, navigation: NavigationStyle, wide: Boolean): ViewPanelForm = when {
            formFactor == FormFactor.TV -> STEPS
            formFactor == FormFactor.DESKTOP -> MENU
            navigation == NavigationStyle.BOTTOM_BAR -> SHEET
            else -> if (wide) SIDE else SHEET
        }
    }
}

/**
 * What a library page has above its works, beneath its heading: films or shows alone where it has both, the way to its order and its
 * filters, and what is in force, each gone with one press. A television has the one button, with the count of what is in force.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LibraryControls(app: AppState, page: LibraryPage, search: Boolean, startsHere: Modifier = Modifier) {
    val listing = page.listing ?: return
    val model = page.model ?: return
    if (model.works.isEmpty()) return
    val layout = LocalLayout.current
    val television = layout.formFactor == FormFactor.TV
    val view = page.view
    val entry = LocalFocusEntry.current
    val sortButton = remember { FocusRequester() }
    val filterButton = remember { FocusRequester() }
    var sortAt by remember { mutableStateOf<Rect?>(null) }
    var filterAt by remember { mutableStateOf<Rect?>(null) }
    val open = { kind: ViewPanel.Kind ->
        // What opened it is where focus comes back to, however it was opened.
        entry?.afterPanel = if (kind == ViewPanel.Kind.FILTER && !television) filterButton else sortButton
        app.openViewPanel(page, if (television) ViewPanel.Kind.BOTH else kind, if (kind == ViewPanel.Kind.FILTER) filterAt else sortAt)
    }
    val keys by rememberUpdatedState(open)
    // The keys are the page's that is arrived at, not those of one still on its way out.
    val here = remember { app.navigator.current }
    val current = app.navigator.current == here
    DisposableEffect(app, current) {
        val control: (ViewPanel.Kind) -> Boolean = { keys(it); true }
        if (current) app.pageControls = control
        onDispose { if (app.pageControls === control) app.pageControls = null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            if (model.mixed) {
                // On a phone a line of its own: what is shown, then how.
                Row(Modifier.selectableGroup().then(if (layout.formFactor == FormFactor.PHONE) Modifier.fillMaxWidth() else Modifier), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Tab("All", view.kind == null) { page.change(view.copy(kind = null), onPage = true) }
                    Tab("Films", view.kind == MediaKind.MOVIE) { page.change(view.copy(kind = MediaKind.MOVIE), onPage = true) }
                    Tab("Shows", view.kind == MediaKind.SHOW) { page.change(view.copy(kind = MediaKind.SHOW), onPage = true) }
                }
            }
            val order = "${page.label(listing.sort)}, ${direction(listing.sort, shownDescending(page))}"
            val active = page.active()
            val inForce = if (active.isEmpty()) "none in force" else "${active.size} in force: " + active.joinToString(", ") { it.label }
            if (television) {
                Button(
                    if (active.isEmpty()) "Sort and filter" else "Sort and filter (${active.size})", { open(ViewPanel.Kind.BOTH) },
                    startsHere.focusRequester(sortButton).testTag(SORT_BUTTON), icon = Icon.FILTER,
                    name = "Sort and filter. Sorted by $order. Filters, $inForce",
                )
            } else {
                Button(
                    page.label(listing.sort), { open(ViewPanel.Kind.SORT) },
                    startsHere.focusRequester(sortButton).onGloballyPositioned { sortAt = it.boundsInRoot() }.testTag(SORT_BUTTON), icon = Icon.SORT,
                    name = "Sort: $order",
                )
                if (listing.offersFilters || active.isNotEmpty()) {
                    Button(
                        if (active.isEmpty()) "Filter" else "Filter (${active.size})", { open(ViewPanel.Kind.FILTER) },
                        Modifier.focusRequester(filterButton).onGloballyPositioned { filterAt = it.boundsInRoot() }.testTag(FILTER_BUTTON), icon = Icon.FILTER,
                        name = "Filter, $inForce",
                    )
                }
            }
            // Any filtered grid can be kept as a collection that keeps its filters and its order (LIB-10).
            if (page.saves && view.filterCount > 0) {
                val saveAs = rememberCollectionOpener(app)
                Button(
                    "Save as collection",
                    { entry?.afterPanel = filterButton; page.savable()?.let { saveAs(it) } },
                    Modifier.testTag("save-as-collection"), icon = Icon.PLUS, style = ButtonStyle.QUIET,
                )
            }
            if (search) {
                TextInput(
                    page.query, { page.query = it }, "Find on this page", if (layout.navigation == dev.reflux.design.NavigationStyle.BOTTOM_BAR) Modifier.fillMaxWidth() else Modifier.width(280.dp),
                    kind = InputKind.SEARCH, last = true,
                )
            }
        }
        val active = page.active()
        if (active.isNotEmpty() && !television) {
            val clear = {
                page.change(view.cleared(), onPage = true)
                // The chip with focus goes; the button that stays has it.
                if (layout.showsFocus) runCatching { filterButton.requestFocus() }
                Unit
            }
            val chips: @Composable () -> Unit = {
                active.forEach { option ->
                    ChoiceChip(option.label, true, removes = true) {
                        page.change(option.toggled, onPage = true)
                        if (layout.showsFocus) runCatching { filterButton.requestFocus() }
                    }
                }
                Button("Clear all", clear, style = ButtonStyle.QUIET)
            }
            if (layout.formFactor == FormFactor.PHONE) {
                Row(Modifier.focusRoom(horizontal = FocusRoom).horizontalScroll(rememberScrollState()).padding(horizontal = FocusRoom), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { chips() }
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) { chips() }
            }
        }
        page.unchecked()?.let { Text(if (listing.unchecked == 1) "$it, so it may be missing here." else "$it, so some may be missing here.", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary) }
        // What a change on the page came to, said once; what is changed in the panel is said there.
        Box(Modifier.announces(page.said.takeIf { app.viewPanel == null }))
    }
}

/** No work answers to the filters or to the words looked for: why, and the way out (AC-LIB-07). */
@Composable
internal fun NothingMatches(page: LibraryPage) {
    val active = page.active()
    EmptyState(
            when {
                page.query.isNotBlank() && active.isNotEmpty() -> "Nothing here is called “${page.query.trim()}” and is ${active.joinToString(", ") { it.label }}."
                page.query.isNotBlank() -> "Nothing here is called “${page.query.trim()}”."
                else -> "Nothing here is ${active.joinToString(", ") { it.label }} all at once."
            },
            null,
    ) {
        Button(if (active.isEmpty()) "Show everything" else "Clear filters", {
            page.query = ""
            page.change(page.view.cleared(), onPage = true)
        }, icon = Icon.CLOSE)
    }
}

private fun shownDescending(page: LibraryPage): Boolean = page.listing?.let { if (it.sort == page.view.sort) page.view.descending else it.sort.descendingFirst } ?: false

/** Sorting and filtering, over the page (UX-26), in the form this window calls for. */
@Composable
internal fun ViewPanelOverlay(app: AppState, panel: ViewPanel, motion: @Composable (ViewPanelForm) -> Modifier) {
    val layout = LocalLayout.current
    val bars = LocalSystemBars.current
    BoxWithConstraints(
        // The page is seen to change behind it, so it is dimmed only where the panel takes part of a small screen.
        Modifier.fillMaxSize().pointerInput(app) { detectTapGestures { app.closeViewPanel() } },
    ) {
        val form = ViewPanelForm.of(layout.formFactor, layout.navigation, wide = maxWidth > maxHeight)
        if (form == ViewPanelForm.SHEET) Box(Modifier.fillMaxSize().background(RefluxColors.background.copy(alpha = 0.5f)))
        val density = LocalDensity.current
        val place = when (form) {
            ViewPanelForm.SHEET -> Modifier.align(Alignment.BottomCenter).fillMaxWidth().heightIn(max = maxHeight * 0.78f)
            ViewPanelForm.SIDE, ViewPanelForm.STEPS -> Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(minOf(if (form == ViewPanelForm.STEPS) 380.dp else 360.dp, maxWidth * 0.6f))
            ViewPanelForm.MENU -> with(density) {
                val at = panel.anchor
                val width = if (panel.kind == ViewPanel.Kind.SORT) 300.dp else 440.dp
                val top = (at?.bottom?.toDp() ?: 96.dp).coerceIn(0.dp, (maxHeight - 200.dp).coerceAtLeast(0.dp)) + 8.dp
                Modifier.offset((at?.left?.toDp() ?: 0.dp).coerceIn(8.dp, (maxWidth - width - 16.dp).coerceAtLeast(8.dp)), top).width(width).heightIn(max = maxHeight - top - 16.dp)
            }
        }
        val shape = when (form) {
            ViewPanelForm.SHEET -> RoundedCornerShape(topStart = Radius.XLARGE.dp, topEnd = Radius.XLARGE.dp)
            ViewPanelForm.SIDE, ViewPanelForm.STEPS -> RoundedCornerShape(topStart = Radius.XLARGE.dp, bottomStart = Radius.XLARGE.dp)
            ViewPanelForm.MENU -> Shapes.large
        }
        val inner = when (form) {
            ViewPanelForm.SHEET -> Modifier.padding(start = bars.start, end = bars.end, bottom = bars.bottom)
            ViewPanelForm.SIDE -> Modifier.padding(top = bars.top, bottom = bars.bottom, end = bars.end)
            ViewPanelForm.STEPS -> Modifier.padding(top = 20.dp, bottom = 20.dp, end = layout.safeMarginDp.dp / 2)
            ViewPanelForm.MENU -> Modifier
        }
        val title = when (panel.kind) {
            ViewPanel.Kind.SORT -> "Sort"
            ViewPanel.Kind.FILTER -> "Filter"
            ViewPanel.Kind.BOTH -> "Sort and filter"
        }
        val isOpen = { app.viewPanel === panel && app.profileGate == null }
        // A menu grows from the button that opened it, and a sheet rises from beneath it; a side panel comes from its edge (UX-11).
        val grows = if (form == ViewPanelForm.MENU || form == ViewPanelForm.SHEET) Modifier.growsFrom(panel.anchor, bottomAnchored = form == ViewPanelForm.SHEET) else Modifier
        Column(
            motion(form).then(place).then(grows).testTag(VIEW_PANEL).glass(MaterialRole.MODAL, shape).absorbsPointer()
                .pane(title) { app.closeViewPanel() }
                .focusPanel(isOpen).focusProperties { onExit = { if (isOpen()) cancelFocusChange() } }.focusGroup()
                .then(inner).padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when {
                form == ViewPanelForm.STEPS -> Steps(app, panel)
                panel.kind == ViewPanel.Kind.SORT -> {
                    Text(title, Modifier.heading(), style = LocalTypography.current.title)
                    Orders(panel.page, Modifier.weight(1f, fill = false))
                }
                else -> Filters(app, panel.page, title)
            }
            // The number the page has come to, said once for each change (UX-26).
            Box(Modifier.announces(panel.page.count()))
        }
    }
}

/** The orders, the one in force with which way round it is; chosen again, it turns. */
@Composable
private fun Orders(page: LibraryPage, modifier: Modifier, onChosen: () -> Unit = {}) {
    val listing = page.listing ?: return
    Column(modifier.focusRoom(vertical = FocusGlowReach).verticalScroll(rememberScrollState()).selectableGroup().padding(vertical = FocusRoom), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        listing.sorts.forEach { sort ->
            val here = sort == listing.sort
            val way = direction(sort, if (here) shownDescending(page) else sort.descendingFirst)
            PanelRow(page.label(sort), way, here, if (here) Modifier.takesFocus() else Modifier, Role.RadioButton) {
                page.change(if (here) page.view.copy(sort = sort, descending = !shownDescending(page)) else page.view.sortedBy(sort))
                onChosen()
            }
        }
    }
}

/** Every filter at once, for a finger and a pointer: what is chosen is lit, and the page follows behind. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.Filters(app: AppState, page: LibraryPage, title: String) {
    val options = page.options()
    val groups = options.groupBy { it.group }
    // Two sizes on one line stand on the same baseline (TY-16), not on the same middle.
    Row(Modifier.fillMaxWidth()) {
        Text(title, Modifier.weight(1f).alignByBaseline().heading(), style = LocalTypography.current.title)
        Text(page.count(), Modifier.alignByBaseline(), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
    }
    Column(Modifier.weight(1f, fill = false).focusRoom(vertical = FocusGlowReach).verticalScroll(rememberScrollState()).padding(vertical = FocusRoom), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        var first = true
        @Composable
        fun choices(heading: String?, choices: List<FilterOption>, note: String? = null) {
            if (choices.isEmpty()) return
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                heading?.let { Text(it, Modifier.heading(), style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    choices.forEach { option ->
                        val start = first.also { first = false }
                        ChoiceChip(option.label, option.on, if (start) Modifier.takesFocus() else Modifier) { page.change(option.toggled) }
                    }
                }
                note?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
            }
        }
        FilterGroup.entries.filter { !it.single }.forEach { group ->
            val extra = when (group) {
                FilterGroup.WATCHED -> groups[FilterGroup.FAVORITES].orEmpty() + groups[FilterGroup.ON_DEVICE].orEmpty()
                FilterGroup.RESOLUTION -> groups[FilterGroup.HDR]
                else -> null
            }.orEmpty()
            choices(title(group), groups[group].orEmpty(), note(page, group))
            // On their own line: they narrow what is beside them, where the others widen it.
            choices(null, extra)
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Button(page.listing?.works?.size.let { if (it == null || it == 0) "Done" else "Show ${LibraryPage.titles(it)}" }, { app.closeViewPanel() }, style = ButtonStyle.PRIMARY)
        Button("Clear all", { page.change(page.view.cleared()) }, style = ButtonStyle.QUIET, enabled = page.view.filterCount > 0)
    }
}

private fun title(group: FilterGroup): String = if (group == FilterGroup.RESOLUTION) "Picture" else group.title

/** What a group's choices mean where that is not plain. */
private fun note(page: LibraryPage, group: FilterGroup): String? = when (group) {
    FilterGroup.WATCHED -> "A watched show with a new episode is in progress again.".takeIf { page.model?.works.orEmpty().any { it.entry.item.kind == MediaKind.SHOW } && page.view.kind != MediaKind.MOVIE }
    FilterGroup.RESOLUTION -> page.unchecked()?.let { "$it." }
    else -> null
}

/** A television's way (UX-26): a list of what can be chosen, each leading to its own short list, and back with the choice made. */
@Composable
private fun ColumnScope.Steps(app: AppState, panel: ViewPanel) {
    val page = panel.page
    val listing = page.listing ?: return
    val groups = page.options().groupBy { it.group }
    val step = panel.step
    val heading = when (step) {
        null -> "Sort and filter"
        ViewStep.Order -> "Sort by"
        is ViewStep.Choices -> title(step.group)
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(heading, Modifier.heading(), style = LocalTypography.current.title)
        Text(page.count(), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
    }
    when (step) {
        null -> Column(Modifier.weight(1f).focusRoom(vertical = FocusGlowReach).verticalScroll(rememberScrollState()).padding(vertical = FocusRoom), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val start = panel.from ?: ViewStep.Order
            fun at(target: ViewStep) = target == start || (start is ViewStep.Choices && start.group !in groups && target == ViewStep.Order)
            PanelRow("Sort by", "${page.label(listing.sort)}, ${direction(listing.sort, shownDescending(page))}", false, if (at(ViewStep.Order)) Modifier.takesFocus() else Modifier) { panel.step = ViewStep.Order }
            FilterGroup.entries.forEach { group ->
                val choices = groups[group] ?: return@forEach
                val target = ViewStep.Choices(group)
                val focus = if (at(target)) Modifier.takesFocus() else Modifier
                if (group.single) {
                    PanelRow(choices.single().label, if (choices.single().on) "Only these" else "Any", choices.single().on, focus, Role.Checkbox) {
                        page.change(choices.single().toggled)
                    }
                } else {
                    PanelRow(title(group), choices.filter { it.on }.joinToString(", ") { it.label }.ifEmpty { "Any" }, false, focus) { panel.step = target }
                }
            }
            if (page.view.filterCount > 0) PanelRow("Clear all", null, false) { page.change(page.view.cleared()) }
        }
        ViewStep.Order -> Orders(page, Modifier.weight(1f)) { panel.back() }
        is ViewStep.Choices -> Column(Modifier.weight(1f).focusRoom(vertical = FocusGlowReach).verticalScroll(rememberScrollState()).padding(vertical = FocusRoom), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val choices = groups[step.group].orEmpty()
            val start = choices.indexOfFirst { it.on }.coerceAtLeast(0)
            choices.forEachIndexed { index, option ->
                PanelRow(option.label, null, option.on, if (index == start) Modifier.takesFocus() else Modifier, Role.Checkbox) {
                    page.change(option.toggled)
                    panel.back()
                }
            }
            note(page, step.group)?.let { Text(it, Modifier.padding(horizontal = 14.dp, vertical = 8.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
        }
    }
    // A step that leaves nothing with focus (a list that became empty) is gone back from by Back, as any other.
    LaunchedEffect(step) { withFrameNanos { } }
}

/** A row of a panel: what it is, what it is now, and a mark when it is the one in force. */
@Composable
private fun PanelRow(label: String, value: String?, on: Boolean, modifier: Modifier = Modifier, role: Role = Role.Button, onClick: () -> Unit) {
    Pressable(
        onClick,
        modifier.fillMaxWidth().semantics {
            contentDescription = listOfNotNull(label, value).joinToString(", ")
            if (role != Role.Button) stateDescription = if (on) "On" else "Off"
        },
        Shapes.medium, lift = 0f, role = role,
    ) { active ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (active) StateLayers.HOVER else 0f)).heightIn(min = maxOf(44f, LocalLayout.current.minTargetDp).dp).padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = LocalTypography.current.bodyStrong, color = if (on || active) RefluxColors.contentPrimary else RefluxColors.contentSecondary)
                value?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 2) }
            }
            // Its room is kept, so nothing moves when it comes.
            val onAsItCame = remember { booleanArrayOf(on) }
            if (!on) onAsItCame[0] = false
            Box(Modifier.size(18.dp)) { if (on) dev.reflux.ui.components.ConfirmCheck(size = 18.dp, animate = !onAsItCame[0]) }
        }
    }
}

internal const val SORT_BUTTON = "library:sort"
internal const val FILTER_BUTTON = "library:filter"
internal const val VIEW_PANEL = "library:panel"
