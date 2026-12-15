package dev.reflux.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import dev.reflux.design.StateLayers
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.FocusRingReach
import dev.reflux.ui.components.FocusScrollInsets
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import dev.reflux.core.model.MediaKind
import dev.reflux.library.LibraryScope
import dev.reflux.ui.state.LibraryPage
import dev.reflux.ui.state.destination
import dev.reflux.ui.state.libraryPage
import dev.reflux.ui.state.shownName
import dev.reflux.ui.state.spokenName
import dev.reflux.ui.LocalChromeInsets
import dev.reflux.ui.ReportPageScroll
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.Chip
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.textEntry
import dev.reflux.ui.components.InputKind
import dev.reflux.ui.components.showsKeyboardOnFocus
import dev.reflux.ui.components.PosterCard
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.MediaCard
import dev.reflux.ui.state.SearchModel
import dev.reflux.ui.state.cards
import dev.reflux.ui.state.pageState
import dev.reflux.ui.state.searchModel
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import kotlinx.coroutines.delay
import dev.reflux.ui.components.EmptyState

/**
 * A grid of posters with a header above it. The grid's density follows the adaptive layout. Each poster opens its
 * work's page in [scope]: from a source's own page, the work as that source has it.
 */
@Composable
internal fun PosterGrid(
    app: AppState,
    cards: List<MediaCard>,
    startsOnFirst: Boolean = true,
    scope: LibraryScope = LibraryScope.Unified,
    /** Pulling down at the top checks the library for changes (B-048): Movies and Shows. */
    pullToRefresh: Boolean = false,
    grid: androidx.compose.foundation.lazy.grid.LazyGridState = rememberLazyGridState(),
    header: @Composable () -> Unit,
) {
    val layout = LocalLayout.current
    if (pullToRefresh) {
        dev.reflux.ui.components.PullToRefresh(
            app.pullRefreshing, { app.pullToRefresh() },
            enabled = layout.modality == dev.reflux.core.input.InputModality.TOUCH,
            top = LocalChromeInsets.current.top,
        ) { PosterGridContent(app, cards, startsOnFirst, scope, grid, header) }
    } else {
        PosterGridContent(app, cards, startsOnFirst, scope, grid, header)
    }
}

@Composable
private fun PosterGridContent(
    app: AppState,
    cards: List<MediaCard>,
    startsOnFirst: Boolean,
    scope: LibraryScope,
    grid: androidx.compose.foundation.lazy.grid.LazyGridState,
    header: @Composable () -> Unit,
) {
    val layout = LocalLayout.current
    ReportPageScroll(remember { derivedStateOf { grid.firstVisibleItemIndex > 0 || grid.firstVisibleItemScrollOffset > 0 } }.value)
    LazyVerticalGrid(
        columns = EqualColumns(layout.posterWidthDp.dp),
        modifier = Modifier.fillMaxSize(),
        state = grid,
        contentPadding = PaddingValues(start = layout.safeMarginDp.dp, end = layout.safeMarginDp.dp, top = LocalChromeInsets.current.top, bottom = LocalChromeInsets.current.bottom),
        horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        fullWidth("header") { header() }
        itemsIndexed(cards, key = { _, card -> card.id.value }) { index, card ->
            PosterCard(
                card,
                { app.navigator.open(Destination.Details(card.detailsId, scope)) },
                if (index == 0 && startsOnFirst) Modifier.initialFocus() else Modifier,
                fill = true,
            )
        }
    }
}

/**
 * As many columns of at least [minimum] as fit, every one exactly the same width. Columns that differ by a
 * pixel make posters of different heights, and the captions under a row no longer line up.
 */
internal data class EqualColumns(private val minimum: Dp) : GridCells {
    override fun Density.calculateCrossAxisCellSizes(availableSize: Int, spacing: Int): List<Int> {
        val count = ((availableSize + spacing) / (minimum.roundToPx() + spacing)).coerceAtLeast(1)
        return List(count) { (availableSize - spacing * (count - 1)) / count }
    }
}

internal fun LazyGridScope.fullWidth(key: String, content: @Composable () -> Unit) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }

/** Every film or every show of the library, in the order and as narrow as the viewer left it (LIB-03 to LIB-07). */
@Composable
internal fun LibraryScreen(app: AppState, shows: Boolean) {
    val page = app.libraryPage(if (shows) "shows" else "movies", LibraryScope.Unified, if (shows) MediaKind.SHOW else MediaKind.MOVIE)
    LibraryGrid(app, page, LibraryScope.Unified, pullToRefresh = true, below = { if (page.model?.works?.isEmpty() == true) NoneOfAKind(app, shows) }) {
        PinsRow(app)
        Text(if (shows) "TV Shows" else "Movies", Modifier.heading(), style = LocalTypography.current.headline, maxLines = 1)
        Text(page.count(), color = RefluxColors.contentTertiary)
    }
}

/** Movies or Shows with none of them in the library: why, and the way to some (UX-19). */
@Composable
private fun NoneOfAKind(app: AppState, shows: Boolean) {
    val kind = if (shows) "shows" else "movies"
    EmptyState("No $kind yet", "None were found in what Reflux reads. Add a folder, a server, or a network share that has some, or see what your sources hold.") {
        Button("Add media", { app.navigator.open(Destination.AddSource) }, Modifier.initialFocus(), icon = Icon.PLUS, style = dev.reflux.ui.components.ButtonStyle.PRIMARY)
        Button("Sources", { app.go(Destination.Sources) }, icon = Icon.SOURCES)
    }
}

/**
 * A page of works with its controls beneath its [heading]: Movies, Shows, and a source's, a library's or a folder's page alike.
 * [below] is what a page has to say between its controls and its works.
 */
@Composable
internal fun LibraryGrid(app: AppState, page: LibraryPage, scope: LibraryScope, pullToRefresh: Boolean = false, search: Boolean = false, below: @Composable () -> Unit = {}, heading: @Composable () -> Unit) {
    val listing = page.listing
    val model = page.model
    // Read for the first time: the page's own name at once, and posters' places only if the read takes long.
    if (listing == null || model == null) return LoadingPosters { Column(Modifier.padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { heading() } }
    val cards = remember(model, listing) { listing.works.mapNotNull { model.cards[it.item.id] } }
    val nothing = cards.isEmpty() && model.works.isNotEmpty()
    val grid = rememberLazyGridState()
    // Another order or other filters is another list: it is seen from its top.
    val view = page.view
    var seen by remember(page) { mutableStateOf(view) }
    LaunchedEffect(view) {
        if (seen != view) {
            seen = view
            grid.scrollToItem(0)
        }
    }
    PosterGrid(app, cards, startsOnFirst = cards.isNotEmpty(), scope = scope, pullToRefresh = pullToRefresh, grid = grid) {
        Column(Modifier.padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { heading() }
            LibraryControls(app, page, search, if (nothing) Modifier.initialFocus() else Modifier)
            below()
            if (nothing) NothingMatches(page)
        }
    }
}

/**
 * What a library page shows while its first read is under way (UX-19): the heading it was given, and places the shape of the posters
 * that will fill them, drawn only once the wait is no longer a blink. They are one thing to a screen reader, "Loading", and take no focus.
 */
@Composable
internal fun LoadingPosters(header: @Composable () -> Unit) {
    val layout = LocalLayout.current
    var late by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(dev.reflux.ui.components.LOADER_DELAY_MS); late = true }
    LazyVerticalGrid(
        columns = EqualColumns(layout.posterWidthDp.dp),
        modifier = Modifier.fillMaxSize(),
        userScrollEnabled = false,
        contentPadding = PaddingValues(start = layout.safeMarginDp.dp, end = layout.safeMarginDp.dp, top = LocalChromeInsets.current.top, bottom = LocalChromeInsets.current.bottom),
        horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        fullWidth("header") { header() }
        if (late) items(PLACEHOLDER_POSTERS, key = { "place-$it" }) { index ->
            Column(
                Modifier.fillMaxWidth().then(if (index == 0) Modifier.semantics { contentDescription = "Loading" } else Modifier.clearAndSetSemantics { }),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.fillMaxWidth().aspectRatio(2f / 3f).background(States.layer(0.04f), Shapes.medium))
                Box(Modifier.fillMaxWidth(0.6f).height(10.dp).background(States.layer(0.04f), CircleShape))
            }
        }
    }
}

/** Enough places to fill a screen of posters; a grid that is read in is longer, and replaces them. */
private const val PLACEHOLDER_POSTERS = 24

/**
 * The pinned places and Collections on a phone, whose bar has no room for them (D-22): a row across the top of Movies, Shows, Collections
 * and each pinned page. On a television the rail has the pins but no room for Collections within its safe area: the row holds Collections
 * alone. Everywhere else they are in the navigation itself.
 */
@Composable
internal fun PinsRow(app: AppState) {
    val layout = LocalLayout.current
    val television = layout.formFactor == dev.reflux.design.FormFactor.TV
    if (layout.formFactor != dev.reflux.design.FormFactor.PHONE && !television) return
    val here = app.navigator.current
    androidx.compose.foundation.layout.Row(
        // Upright, the profile button floats at the end of this line: the row ends before it.
        Modifier.padding(bottom = 6.dp, end = if (layout.navigation == dev.reflux.design.NavigationStyle.BOTTOM_BAR) 56.dp else 0.dp)
            .horizontalScroll(rememberScrollState()).selectableGroup().testTag("pins"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Collections is a library page like Movies and Shows, with no room in the bar: it is switched to here (LIB-08).
        val inCollections = here == Destination.Collections || here is Destination.Collection
        PinTab("Collections", "Collections", Icon.LIBRARY, inCollections) { app.go(Destination.Collections) }
        if (!television) app.pins.forEach { place ->
            PinTab(app.pins.shownName(place), place.spokenName(), iconOf(place.pin.scope, app.kindOf(place.pin.source)), place.destination == here) { app.go(place.destination) }
        }
    }
}

@Composable
private fun PinTab(label: String, spoken: String, icon: Icon, selected: Boolean, onClick: () -> Unit) {
    Pressable(onClick, Modifier.semantics { contentDescription = spoken; this.selected = selected }, CircleShape, lift = 0f, role = androidx.compose.ui.semantics.Role.Tab) { active ->
        androidx.compose.foundation.layout.Row(
            Modifier.background(States.layer((if (selected) StateLayers.SELECTED else StateLayers.REST) + (if (active) StateLayers.HOVER else 0f)))
                .heightIn(min = maxOf(40f, LocalLayout.current.minTargetDp).dp).padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val tint = if (selected || active) RefluxColors.contentPrimary else RefluxColors.contentSecondary
            Icon(icon, size = 16.dp, tint = tint)
            Text(label, Modifier.widthIn(max = 180.dp).clearAndSetSemantics { }, style = LocalTypography.current.captionStrong, color = tint, maxLines = 1)
        }
    }
}

/** The complete contents of a Home row, under its title ([query] is its smart search). */
@Composable
internal fun ListingScreen(app: AppState, title: String, query: String) {
    val loaded by app.pageState("browse", title, query) { cards(smartSearch(query).results) }
    val cards = loaded ?: return
    PosterGrid(app, cards) {
        Column(Modifier.padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, Modifier.heading(), style = LocalTypography.current.headline, maxLines = 1)
            Text(
                when (cards.size) {
                    0 -> "Nothing here yet"
                    1 -> "1 title"
                    else -> "${cards.size} titles"
                },
                color = RefluxColors.contentTertiary,
            )
        }
    }
}


/** Search's placeholder (B-034): a few words, never truncated at a phone's width. */
internal const val SEARCH_PLACEHOLDER = "Search your library"

/** Room between suggestion chips: more than a focus ring's reach, so a focused chip's ring never touches the next. */
internal val SuggestionGap = 12.dp

