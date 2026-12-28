package dev.reflux.ui.screens

import dev.reflux.ui.state.pinIcon
import dev.reflux.ui.components.focusRoom
import dev.reflux.ui.components.FocusRoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.focus.FocusDirection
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.foundation.focusGroup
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
    val columns = remember { ColumnCount() }
    val cells = libraryCells(columns)
    val wide = libraryCardsAreWide
    val current = rememberUpdatedState(cards)
    val moves = rememberGridMoves(grid, columns) { current.value.size }
    KeepsTheChosenCardInView(grid, columns, { current.value }, layout.showsFocus)
    // The next rows' posters are decoded before they come into view, and those just passed stay ready (B-340).
    val across = columns.value.coerceAtLeast(1)
    val entry = dev.reflux.ui.components.LocalFocusEntry.current
    val screen = dev.reflux.ui.components.LocalFocusScreen.current
    val reflow = dev.reflux.ui.components.rememberGridReflow(grid, columns, cells) { if (layout.showsFocus) entry?.left?.get(screen) else null }
    dev.reflux.ui.components.PreparesArtwork(
        count = cards.size, ahead = across * ROWS_AHEAD, behind = across, key = cards,
        view = { grid.layoutInfo.visibleItemsInfo.let { seen -> if (seen.isEmpty()) IntRange.EMPTY else (seen.first().index - 1).coerceAtLeast(0)..(seen.last().index - 1) } },
        picture = { index -> cards[index].let { (if (wide) dev.reflux.ui.state.ArtworkChoice.landscape(it.wide, it.poster, 16f / 9f) else dev.reflux.ui.state.ArtworkChoice.portrait(it.poster, it.wide)) to cells.minimum } },
    )
    LazyVerticalGrid(
        columns = cells,
        modifier = Modifier.fillMaxSize().then(reflow.room),
        state = grid,
        contentPadding = reflow.padding(PaddingValues(start = layout.safeMarginDp.dp, end = layout.safeMarginDp.dp, top = LocalChromeInsets.current.top, bottom = LocalChromeInsets.current.bottom)),
        horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        fullWidth("header", reflow) { header() }
        itemsIndexed(cards, key = { _, card -> card.id.value }) { index, card ->
            PosterCard(
                card,
                { app.navigator.open(Destination.Details(card.detailsId, scope)) },
                with(moves) { reflow.card(card.id.value).then(if (index == 0 && startsOnFirst) Modifier.initialFocus() else Modifier).inMoves(index) },
                fill = true, wide = wide, words = reflow.words(card.id.value),
            )
        }
    }
}

/** How many rows of posters are made ready before they come into view. */
private const val ROWS_AHEAD = 3

/**
 * As many columns of at least [minimum] as fit, every one exactly the same width. Columns that differ by a
 * pixel make posters of different heights, and the captions under a row no longer line up.
 *
 * Counted for the width the page is going to have ([travel]: what it still has to lose or gain as the sidebar beside it moves, to a rest
 * at [beside]): a page that narrows never goes through a number of columns it does not end with. Where they are [counted] they are as wide
 * as they are going to be, too, and [dev.reflux.ui.components.GridReflow] draws them on the way there.
 */
internal data class EqualColumns(
    val minimum: Dp, private val counted: ColumnCount? = null, private val usual: Dp = minimum, private val size: dev.reflux.library.PosterSize = dev.reflux.library.PosterSize.MEDIUM,
    private val beside: Float = 0f, private val travel: Density.() -> Int = { 0 },
) : GridCells {
    /** How many there are where [settled] is all the width there is. */
    fun Density.count(settled: Int, spacing: Int): Int {
        fun fits(width: Dp) = ((settled + spacing) / (width.roundToPx() + spacing)).coerceAtLeast(1)
        return columnsFor(size, fits(usual), fits(minimum))
    }

    override fun Density.calculateCrossAxisCellSizes(availableSize: Int, spacing: Int): List<Int> {
        // A grid that goes along has the wider of its two widths already.
        val settled = availableSize - if (counted != null) maxOf(travel(), 0) else travel()
        val count = count(settled, spacing)
        counted?.value = count
        return List(count) { ((if (counted != null) settled else availableSize) - spacing * (count - 1)) / count }
    }
}

/** Whether the open profile has its library's pages in wide cards (PERS-01). */
internal val libraryCardsAreWide: Boolean
    @Composable get() = dev.reflux.ui.components.LocalLibraryLook.current.shape == dev.reflux.library.CardShape.WIDE

/**
 * A library page's columns, as the profile chose its cards (PERS-01). Wide cards are fewer and larger; and the size chosen always
 * shows, on a phone too, where a column more or less is all there is.
 */
@Composable
internal fun libraryCells(counted: ColumnCount? = null): EqualColumns {
    val size = dev.reflux.ui.components.LocalLibraryLook.current.size
    val chosen = LocalLayout.current.posterWidthDp * if (libraryCardsAreWide) WIDE_CARD else 1f
    return EqualColumns(chosen.dp, counted, (chosen / size.scale).dp, size, LocalLayout.current.navigationWidthDp, dev.reflux.ui.components.LocalPageTravel.current)
}

/** A wide card's width, in posters. */
internal const val WIDE_CARD = 1.6f

/**
 * The columns a page has for a chosen [size]: as many as [fit], but always more than the [usual] for small and fewer for large. On a
 * narrow page a card a fifth larger still fits as often, and the choice changed nothing.
 */
internal fun columnsFor(size: dev.reflux.library.PosterSize, usual: Int, fit: Int): Int = when (size) {
    dev.reflux.library.PosterSize.SMALL -> maxOf(fit, usual + 1)
    dev.reflux.library.PosterSize.MEDIUM -> fit
    dev.reflux.library.PosterSize.LARGE -> minOf(fit, usual - 1).coerceAtLeast(1)
}

/** One thing from edge to edge, in a grid that goes along with the sidebar by its [reflow]. */
internal fun LazyGridScope.fullWidth(key: String, reflow: dev.reflux.ui.components.GridReflow? = null, content: @Composable () -> Unit) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { if (reflow == null) content() else Box(reflow.line(key), propagateMinConstraints = true) { content() } }

/** Every film or every show of the library, in the order and as narrow as the viewer left it (LIB-03 to LIB-07). */
@Composable
internal fun LibraryScreen(app: AppState, shows: Boolean) {
    val page = app.libraryPage(if (shows) "shows" else "movies", LibraryScope.Unified, if (shows) MediaKind.SHOW else MediaKind.MOVIE)
    LibraryGrid(app, page, LibraryScope.Unified, pullToRefresh = true, below = { if (page.model?.works?.isEmpty() == true) NoneOfAKind(app, shows) }) {
        // The page's own name: Movies and TV Shows are destinations of their own (D-83 removed B-214's selector, B-218).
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
internal fun LibraryGrid(
    app: AppState, page: LibraryPage, scope: LibraryScope, pullToRefresh: Boolean = false, below: @Composable () -> Unit = {}, leading: @Composable () -> Unit = {},
    heading: @Composable () -> Unit,
) {
    val listing = page.listing
    val model = page.model
    // Read for the first time: the page's own name at once, and posters' places only if the read takes long.
    if (listing == null || model == null) return LoadingPosters { Column(Modifier.padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { heading() } }
    val cards = remember(model, listing) { listing.works.mapNotNull { model.cards[it.item.id] } }
    val nothing = cards.isEmpty() && model.works.isNotEmpty()
    val grid = rememberLazyGridState()
    SeenFromItsTop(page, grid)
    PosterGrid(app, cards, startsOnFirst = cards.isNotEmpty(), scope = scope, pullToRefresh = pullToRefresh, grid = grid) {
        LibraryHeader(app, page, nothing, below, leading, heading)
    }
}

/** Another order or other filters is another list: it is seen from its top. */
@Composable
internal fun SeenFromItsTop(page: LibraryPage, grid: androidx.compose.foundation.lazy.grid.LazyGridState) {
    val view = page.view
    var seen by remember(page) { mutableStateOf(view) }
    LaunchedEffect(view) {
        if (seen != view) {
            seen = view
            grid.scrollToItem(0)
        }
    }
}

/** What stands above a library page's works: its [heading], its controls, and what it has to say [below] them. */
@Composable
internal fun LibraryHeader(
    app: AppState, page: LibraryPage, /** Its filters or its search leave nothing. */ nothing: Boolean, below: @Composable () -> Unit = {}, leading: @Composable () -> Unit = {},
    heading: @Composable () -> Unit,
) {
    val mixed = page.model?.mixed == true
    Column(Modifier.padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (mixed || LocalLayout.current.navigation == dev.reflux.design.NavigationStyle.BOTTOM_BAR) {
            // A page of films and shows has its tabs on the controls' line, and a phone has no room for the heading and the
            // controls side by side: the controls under the heading, as wide as they need.
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { heading() }
            // Their first icon stands under the heading's first letter, and the works follow closely: a finger's room round an
            // icon is not to be seen as an indent and an empty band (B-344).
            val tucked = !mixed && !nothing && page.active().isEmpty()
            Box(if (tucked) Modifier.tuckedIn(start = 12.dp, bottom = 16.dp) else Modifier) { LibraryControls(app, page, if (nothing) Modifier.initialFocus() else Modifier, leading) }
        } else {
            // The heading and its count at the start, how the page is sorted and narrowed at the end of the same line (B-213).
            // Up from the works comes to Sort and filter, as it did when it stood above them (AC-UX-26-3): the tabs are beside it.
            val controls = remember { androidx.compose.ui.focus.FocusRequester() }
            androidx.compose.foundation.layout.Row(
                Modifier.fillMaxWidth().focusProperties {
                    onEnter = {
                        // Asked for, not cancelled first: a cancelled change is looked on from, to the Back button above (B-277).
                        if (requestedFocusDirection == androidx.compose.ui.focus.FocusDirection.Up) controls.requestFocus()
                    }
                }.focusGroup(),
                horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) { heading() }
                LibraryControls(app, page, (if (nothing) Modifier.initialFocus() else Modifier).focusRequester(controls), leading)
            }
        }
        below()
        if (nothing) NothingMatches(page)
    }
}

/** Drawn [start] further out and taking [bottom] less room than it is tall. */
private fun Modifier.tuckedIn(start: Dp, bottom: Dp) = layout { measurable, constraints ->
    val placed = measurable.measure(constraints)
    layout(placed.width, (placed.height - bottom.roundToPx()).coerceAtLeast(0)) { placed.placeRelative(-start.roundToPx(), 0) }
}

/**
 * What a library page shows while its first read is under way (UX-19): the heading it was given, and places the shape of the posters
 * that will fill them, drawn only once the wait is no longer a blink. They are one thing to a screen reader, "Loading", and take no focus.
 */
@Composable
internal fun LoadingPosters(header: @Composable () -> Unit) {
    val layout = LocalLayout.current
    val aspect = if (libraryCardsAreWide) 16f / 9f else 2f / 3f
    var late by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(dev.reflux.ui.components.LOADER_DELAY_MS); late = true }
    // One soft band passes along all the places together; with motion reduced, and on a television, they are still.
    dev.reflux.ui.components.ShimmerHost {
        LazyVerticalGrid(
            columns = libraryCells(),
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = false,
            contentPadding = PaddingValues(start = layout.safeMarginDp.dp, end = layout.safeMarginDp.dp, top = LocalChromeInsets.current.top, bottom = LocalChromeInsets.current.bottom),
            horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            fullWidth("header") { header() }
            if (late) items(PLACEHOLDER_POSTERS, key = { "place-$it" }) { index ->
                // The places are the poster's and its caption's own size, so what arrives takes the same room.
                Column(
                    Modifier.fillMaxWidth().then(if (index == 0) Modifier.semantics { contentDescription = "Loading" } else Modifier.clearAndSetSemantics { }),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    dev.reflux.ui.components.Skeleton(Shapes.medium, Modifier.fillMaxWidth().aspectRatio(aspect))
                    dev.reflux.ui.components.Skeleton(CircleShape, Modifier.fillMaxWidth(0.6f).height(10.dp))
                }
            }
        }
    }
}

/** Enough places to fill a screen of posters; a grid that is read in is longer, and replaces them. */
private const val PLACEHOLDER_POSTERS = 24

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

