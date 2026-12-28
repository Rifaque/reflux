package dev.reflux.ui.screens

import dev.reflux.core.model.Episode
import androidx.compose.foundation.layout.width
import androidx.compose.ui.semantics.testTag
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import dev.reflux.ui.components.fadesInWith
import dev.reflux.ui.components.unfolds
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.InputModality
import dev.reflux.design.FormFactor
import dev.reflux.design.MaterialRole
import dev.reflux.design.StateLayers
import dev.reflux.ui.LocalChromeInsets
import dev.reflux.ui.ReportPageScroll
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.FieldKeyboard
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.InputKind
import dev.reflux.ui.components.PosterCard
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.rememberFieldValue
import dev.reflux.ui.components.showsKeyboardOnFocus
import dev.reflux.ui.components.textEntry
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.GenreFind
import dev.reflux.ui.state.SearchSuggestion
import dev.reflux.ui.state.SearchDiscovery
import dev.reflux.ui.state.SearchModel
import dev.reflux.ui.state.SearchScope
import dev.reflux.ui.state.forgetSearches
import dev.reflux.ui.state.pageState
import dev.reflux.ui.state.recentSearches
import dev.reflux.ui.state.rememberSearch
import dev.reflux.ui.state.searchDiscovery
import dev.reflux.ui.state.searchModel
import dev.reflux.ui.state.searchSections
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass
import kotlinx.coroutines.delay
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.SideEffect
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.reflux.ui.components.rememberArtwork
import dev.reflux.ui.components.ArtworkImage
import dev.reflux.ui.components.TitlePlaceholder
import dev.reflux.ui.components.quickView
import dev.reflux.ui.components.describe
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.design.Motion
import dev.reflux.ui.theme.tween
import dev.reflux.ui.components.EmptyState
import dev.reflux.ui.components.LetterTile

/**
 * Search (B-057): one page from the first glance to what was found.
 *
 * - **The field leads**, and its own line under it holds the scope as plain tabs (All, Movies, Shows): a filter, part of
 *   the search, never a widget beside it (B-057's second design, after the owner's review).
 * - **Idle, the page is an index set in type**, made of this library only: recent searches (this profile's, on this
 *   device), a few suggestions from what this viewer has finished and Home does not show (each with its reason), and the
 *   genres of at least three works with a picture beside each name. Nothing offered that would find nothing.
 * - **Results** say how many there are and what was understood, in sections by kind where there is more than one.
 * - **Nothing found** keeps the query in the field and offers ways on: clear it, search everything, or a suggestion
 *   that does find something.
 *
 * Every element is a control a controller, a remote, a mouse and a finger reach alike; Down from the field goes on to them.
 */
@Composable
internal fun SearchScreen(app: AppState) {
    val focus = LocalFocusManager.current
    val layout = LocalLayout.current
    val query = app.searchQuery
    val scope = app.searchScope
    val viewer = app.activeProfile?.id
    // Come back to from a title, the page is as it was left, at once: what was found, where it stood, and focus on that title.
    val cameBack = remember { app.searchLeft.also { app.searchLeft = false } && query.isNotBlank() && app.searchFound?.let { it.first == viewer && it.second == query } == true }
    var model by remember { mutableStateOf(if (cameBack) app.searchFound?.third else null) }
    var recentVersion by remember { mutableStateOf(0) }
    val field = remember { FocusRequester() }
    LaunchedEffect(query) {
        if (query.isBlank()) {
            model = null
            app.searchFound = null
            return@LaunchedEffect
        }
        delay(TYPING_PAUSE_MS)
        // Asked again when the library changes, one search at a time: a scan's changes must not keep putting the answer off.
        snapshotFlow { app.revision }.collect {
            model = app.read { searchModel(query) }.also { app.searchFound = Triple(viewer, query, it) }
            delay(RESULTS_REST_MS)
        }
    }
    // What the library offers is as it was last, at once, and read again behind it: while a scan changes the library no more often
    // than [INDEX_RENEWAL_MS] (SEARCH-01). What was searched before is its own small read, so it waits for neither.
    val offered by app.pageState("search", scope, atMostEveryMs = INDEX_RENEWAL_MS) { searchDiscovery(scope) }
    val recent by app.pageState("recent searches", changes = { recentVersion }) { recentSearches() }
    val discovery = offered?.let { found -> recent?.let { found.copy(recent = it) } ?: found }
        ?: recent?.takeIf { it.isNotEmpty() }?.let { SearchDiscovery(emptyList(), emptyList(), it) }
    LaunchedEffect(Unit) { dev.reflux.core.diagnostics.StartTrace.mark("search opened") }
    LaunchedEffect(offered != null) { if (offered != null) dev.reflux.core.diagnostics.StartTrace.mark("search offered") }
    LaunchedEffect(Unit) { if (!cameBack) field.requestFocus() }

    fun ask(words: String) {
        app.searchQuery = words
        runCatching { field.requestFocus() }
    }
    fun open(card: dev.reflux.ui.state.MediaCard) {
        // What was searched for and then opened is worth remembering; a query nothing came of is not.
        val asked = query
        if (asked.isNotBlank()) app.attempt("That search couldn't be remembered.") { app.read { rememberSearch(asked) } }.invokeOnCompletion { recentVersion++ }
        // An episode opens its show at its season, with the episode named, never at the show's usual season (SEARCH-07, B-204).
        val episode = card.entry.item as? Episode
        app.searchLeft = true
        app.navigator.open(Destination.Details(card.detailsId, season = episode?.seasonNumber, episode = episode?.id))
    }

    val sections = model?.let { searchSections(it.cards, scope) }.orEmpty()
    // Down from the field, and Done on the Reflux keyboard, go straight to what was found; the filter is one step up from it.
    val firstResult = remember { FocusRequester() }
    val hasResults = query.isNotBlank() && sections.any { it.cards.isNotEmpty() }
    val grid = rememberLazyGridState()
    ReportPageScroll(remember { derivedStateOf { grid.firstVisibleItemIndex > 0 || grid.firstVisibleItemScrollOffset > 0 } }.value)
    val phone = layout.formFactor == FormFactor.PHONE
    val television = layout.formFactor == FormFactor.TV
    // The field unfolds from its icon as the page arrives, and what is under it comes in as it widens (UX-08).
    val unfold = dev.reflux.ui.components.rememberUnfold(there = cameBack)
    // On a phone, Back puts the keyboard away (the system's own), then clears the search, then leaves (AC-SEARCH-06-2).
    if (phone && query.isNotEmpty()) ClosesOnBack(app) { app.searchQuery = "" }
    // Moving the results by hand puts the keyboard away and keeps what was typed (SEARCH-03).
    val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    LaunchedEffect(grid, keyboard) {
        grid.interactionSource.interactions.collect { if (it is androidx.compose.foundation.interaction.DragInteraction.Start) keyboard?.hide() }
    }
    val places = rememberCoroutineScope()
    val head: @Composable () -> Unit = {
            Column(
                // Come back to by keys from far down the results, the first of them is under the field again: Down goes to it.
                if (television) Modifier else Modifier.onFocusChanged { if (it.hasFocus && layout.showsFocus && grid.firstVisibleItemIndex > 0) places.launch { grid.scrollToItem(0) } },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SearchField(app, query, field, Modifier, if (hasResults) firstResult else null, { unfold.value }, onDone = {
                    if (query.isNotBlank()) app.attempt("That search couldn't be remembered.") { app.read { rememberSearch(query) } }.invokeOnCompletion { recentVersion++ }
                    if (!hasResults || runCatching { firstResult.requestFocus() }.isFailure) focus.moveFocus(FocusDirection.Down)
                })
                // The field's own line: what to search in, and (with a query) what was found.
                androidx.compose.foundation.layout.Box(Modifier.fadesInWith { unfold.value }) { SearchLine(app, model, sections.sumOf { it.cards.size }, query.isBlank(), field) }
            }
    }
    val insets = LocalChromeInsets.current
    // The field, what it searches and what that found stay at the top; only what is under them moves (SEARCH-03). A television's page
    // moves a row at a time, the field with it, as it did.
    Column(Modifier.fillMaxSize()) {
      if (!television) Box(Modifier.padding(start = layout.safeMarginDp.dp, end = layout.safeMarginDp.dp, top = insets.top, bottom = 4.dp)) { head() }
      StaysUnderTheField(television, insets.bottom) {
    val columns = remember { ColumnCount() }
    val cells = EqualColumns(if (phone) RESULT_ROW_WIDTH else layout.posterWidthDp.dp, columns, beside = layout.navigationWidthDp, travel = dev.reflux.ui.components.LocalPageTravel.current)
    val reflow = dev.reflux.ui.components.rememberGridReflow(grid, columns, cells) { null }
    LazyVerticalGrid(
        columns = cells,
        modifier = Modifier.fillMaxWidth().weight(1f).then(if (television) Modifier else Modifier.fadesAtTheTop(grid)).then(reflow.room),
        state = grid,
        contentPadding = reflow.padding(PaddingValues(start = layout.safeMarginDp.dp, end = layout.safeMarginDp.dp, top = if (television) insets.top else if (phone) 6.dp else 14.dp, bottom = insets.bottom)),
        horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
        verticalArrangement = Arrangement.spacedBy(if (phone) 4.dp else 22.dp),
    ) {
        if (television) fullWidth("field", reflow) { head() }
        val current = model
        when {
            query.isBlank() -> discovery?.let { found ->
                fullWidth("index", reflow) {
                    if (found.isEmpty) Starting()
                    else DiscoveryIndex(
                        found,
                        onAsk = ::ask,
                        onClearRecent = { app.attempt("That couldn't be cleared. Try again.") { app.read { forgetSearches() } }.invokeOnCompletion { recentVersion++ } },
                    )
                }
            }
            current == null -> Unit
            sections.isEmpty() || sections.all { it.cards.isEmpty() } -> fullWidth("none", reflow) {
                NoResults(
                    query, scope, discovery?.suggestions.orEmpty().take(3),
                    onClear = { ask("") },
                    onEverything = {
                        app.searchScope = SearchScope.ALL
                        runCatching { field.requestFocus() }
                    },
                    onBrowse = { app.go(Destination.Movies) },
                    onChoose = { ask(it.query) },
                )
            }
            else -> for ((index, section) in sections.withIndex()) {
                section.heading?.let { heading ->
                    fullWidth("heading-$heading", reflow) {
                        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // The count stands on the heading's baseline (TY-16).
                            Text(heading, Modifier.alignByBaseline().heading(), style = LocalTypography.current.title, maxLines = 1)
                            Text("${section.cards.size}", Modifier.alignByBaseline(), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
                        }
                    }
                }
                items(
                    section.cards, key = { "${section.heading}-${it.id.value}" },
                    // An episode's still is wide: two columns of posters where there are two (SEARCH-07).
                    span = { card -> GridItemSpan(if (!phone && card.entry.item is Episode) minOf(2, maxLineSpan) else 1) },
                ) { card ->
                    val first = index == 0 && card === section.cards.first()
                    val at = if (first) Modifier.focusRequester(firstResult) else Modifier
                    val episode = card.entry.item as? Episode
                    Box(reflow.card("${section.heading}-${card.id.value}"), propagateMinConstraints = true) {
                        when {
                            episode != null -> EpisodeResult(card, episode, phone, { open(card) }, at)
                            phone -> ResultRow(card, { open(card) }, at)
                            else -> PosterCard(card, { open(card) }, at, fill = true, words = reflow.words("${section.heading}-${card.id.value}"))
                        }
                    }
                }
            }
        }
    }
      }
    }
}

/** As wide as a result is on a phone at least: one column held upright, two on its side. */
private val RESULT_ROW_WIDTH = 300.dp

/** What has focus in the results stops clear of the field above them, its ring with it; a television's page places its own rows. */
@Composable
private fun StaysUnderTheField(television: Boolean, bottom: Dp, results: @Composable () -> Unit) {
    if (television) results() else dev.reflux.ui.components.FocusScrollInsets(dev.reflux.ui.components.FocusRingReach + 6.dp, bottom + 8.dp, content = results)
}

/** What has moved up under the field goes softly, not at a line; nothing while the results are at their start. */
private fun Modifier.fadesAtTheTop(grid: androidx.compose.foundation.lazy.grid.LazyGridState): Modifier =
    graphicsLayer { compositingStrategy = if (grid.canScrollBackward) androidx.compose.ui.graphics.CompositingStrategy.Offscreen else androidx.compose.ui.graphics.CompositingStrategy.Auto }.drawWithContent {
        drawContent()
        if (grid.canScrollBackward) {
            val reach = 14.dp.toPx()
            drawRect(
                androidx.compose.ui.graphics.Brush.verticalGradient(0f to Color.Transparent, 1f to Color.Black, endY = reach),
                size = androidx.compose.ui.geometry.Size(size.width, reach), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn,
            )
        }
    }

/** One thing found, on a phone: a small poster, its name whole where it fits, and what it is. Four are in sight above a keyboard. */
@Composable
private fun ResultRow(card: dev.reflux.ui.state.MediaCard, onClick: () -> Unit, modifier: Modifier) {
    val focusReturn = dev.reflux.ui.components.rememberFocusReturn(card.id.value)
    val image = rememberArtwork(dev.reflux.ui.state.ArtworkChoice.portrait(card.poster, card.wide), 56.dp)
    Pressable(
        { focusReturn.leaving(); onClick() },
        modifier.then(focusReturn.modifier).fillMaxWidth().semantics { contentDescription = describe(card) },
        Shapes.medium, lift = 0f, onContext = quickView(card),
    ) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (pointed) StateLayers.ACTIVE_ON_GLASS else 0f)).padding(horizontal = 6.dp, vertical = 5.dp).clearAndSetSemantics { },
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(width = 42.dp, height = 63.dp).clip(Shapes.small)) { ArtworkImage(image, Modifier.fillMaxSize()) { LetterTile(card.title) } }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(card.title, style = LocalTypography.current.bodyStrong, maxLines = 2)
                card.caption?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1) }
            }
            if (card.entry.favorite) Icon(Icon.HEART_FILLED, size = 14.dp, tint = RefluxColors.contentSecondary)
            if (card.watched) Icon(Icon.WATCHED, size = 16.dp, tint = RefluxColors.contentSecondary)
        }
    }
}

/**
 * An episode found (SEARCH-07, B-204): its own title first, then its show, season and number; its own still in a frame of 16:9
 * that keeps its size while the picture comes. Without a still of its own the show's poster stands in the frame as the show's,
 * upright and whole, so that it is not taken for a picture of the episode. An episode without a title is named by its number.
 */
@Composable
private fun EpisodeResult(card: dev.reflux.ui.state.MediaCard, episode: Episode, phone: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val focusReturn = dev.reflux.ui.components.rememberFocusReturn(card.id.value)
    val still = card.entry.artwork[dev.reflux.core.model.ArtworkKind.THUMBNAIL]
    val title = episodeTitle(episode)
    val where = dev.reflux.ui.state.Formatting.episodeNumber(episode)
    val frame = if (phone) 112.dp else 320.dp
    val image = rememberArtwork(listOfNotNull(still ?: card.poster), frame)
    val picture: @Composable (Modifier) -> Unit = { box ->
        Box(box.aspectRatio(16f / 9f).clip(Shapes.small).background(RefluxColors.surface).semantics { testTag = if (still != null) EPISODE_STILL else EPISODE_SHOWS_POSTER }) {
            if (still != null) ArtworkImage(image, Modifier.fillMaxSize()) { LetterTile(title) }
            else ArtworkImage(image, Modifier.fillMaxHeight().aspectRatio(2f / 3f).align(Alignment.Center)) { LetterTile(card.title) }
        }
    }
    Pressable(
        { focusReturn.leaving(); onClick() },
        modifier.then(focusReturn.modifier).fillMaxWidth().semantics { contentDescription = describeEpisode(title, card.title, episode, card.watched) },
        Shapes.medium, lift = if (phone) 0f else 0.6f, onContext = quickView(card),
    ) { _, pointed ->
        val words: @Composable () -> Unit = {
            Text(title, style = LocalTypography.current.bodyStrong, maxLines = if (phone) 2 else 1)
            Text("${card.title} · $where", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1)
        }
        if (phone) Row(
            Modifier.fillMaxWidth().background(States.layer(if (pointed) StateLayers.ACTIVE_ON_GLASS else 0f)).padding(horizontal = 6.dp, vertical = 5.dp).clearAndSetSemantics { },
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            picture(Modifier.width(frame))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) { words() }
            if (card.watched) Icon(Icon.WATCHED, size = 16.dp, tint = RefluxColors.contentSecondary)
        } else Column(Modifier.fillMaxWidth().clearAndSetSemantics { }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box { picture(Modifier.fillMaxWidth()); if (pointed) Box(Modifier.matchParentSize().clip(Shapes.small).background(States.layer(0.06f))) }
            Column(Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) { words() }
        }
    }
}

/** An episode's own title, or its number where it has none: a title is never made up (AC-SEARCH-07-7). */
internal fun episodeTitle(episode: Episode): String =
    episode.episodeTitle?.takeIf { it.isNotBlank() } ?: episode.episodeNumber?.let { "Episode $it" } ?: dev.reflux.ui.state.Formatting.episodeNumber(episode)

/** Read as "episode title, show, season N episode M" (SEARCH-07). */
internal fun describeEpisode(title: String, show: String, episode: Episode, watched: Boolean): String = listOfNotNull(
    title, show,
    if (episode.seasonNumber == 0) "special" else "season ${episode.seasonNumber}",
    episode.episodeNumber?.let { "episode $it" },
    "watched".takeIf { watched },
).joinToString(", ")

/** Test tags: an episode's own still, or its show's poster standing in for it. */
internal const val EPISODE_STILL = "episode-still"
internal const val EPISODE_SHOWS_POSTER = "episode-shows-poster"

/** How far apart two renewals of what Search offers are at least, while it is open: a scan changes the library many times a second. */
internal const val INDEX_RENEWAL_MS = 15_000L

/** How far apart two readings of the same search are at least, while the library changes. */
private const val RESULTS_REST_MS = 1_000L

/**
 * What is drawn of a button inside the search field (H1): its lit disc and ring stay inside the field's rim at every input, while
 * the target keeps the layout's full size.
 */
private val FIELD_BUTTON = 36.dp

/** The field: the page's lead, its focus shown by a brighter rim, its clear and (on a desk) keyboard buttons inside it. */
@Composable
private fun SearchField(app: AppState, query: String, field: FocusRequester, modifier: Modifier, results: FocusRequester?, unfolded: () -> Float, onDone: () -> Unit) {
    val layout = LocalLayout.current
    var focused by remember { mutableStateOf(false) }
    val height = when (layout.formFactor) {
        FormFactor.PHONE -> 56.dp
        FormFactor.TV -> 60.dp
        else -> 64.dp
    }
    // The field is as wide as its icon, and grows to its own; held to its pill while it does.
    val folding by remember { derivedStateOf { unfolded() < 1f } }
    Row(
        modifier.unfolds(unfolded, height).then(if (folding) Modifier.clip(CircleShape) else Modifier).fillMaxWidth().heightIn(min = height)
            .glass(MaterialRole.ELEVATED, CircleShape)
            .border(if (focused) 1.5.dp else 1.dp, if (focused) RefluxColors.contentPrimary.copy(alpha = 0.55f) else RefluxColors.divider, CircleShape)
            .padding(start = 22.dp, end = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icon.SEARCH, size = 22.dp, tint = if (focused) RefluxColors.contentPrimary else RefluxColors.contentSecondary)
        val self = remember { Any() }
        val opener = remember { FieldKeyboard() }
        // UX-08: the field is empty at once; a picture of what was in it goes, and typing puts an end to that.
        var gone by remember { mutableStateOf<String?>(null) }
        var cleared by remember { mutableStateOf(false) }
        val going = remember(gone) { androidx.compose.animation.core.Animatable(0f) }
        LaunchedEffect(gone) {
            if (gone == null) return@LaunchedEffect
            going.animateTo(1f, Motion.dissolve.tween())
            gone = null
        }
        if (query.isNotEmpty() && (gone != null || cleared)) SideEffect { gone = null; cleared = false }
        Box(Modifier.announces("Search cleared".takeIf { cleared }))
        val (shown, change) = rememberFieldValue(self, query) { app.searchQuery = it }
        BasicTextField(
            value = shown,
            onValueChange = change,
            // Searching starts in the field, with a remote as with a keyboard.
            modifier = Modifier.weight(1f).fadesInWith(unfolded).focusRequester(field).initialFocus()
                .onFocusChanged { focused = it.isFocused }
                .focusProperties { if (results != null) down = results }
                // Done on the Reflux keyboard goes on to what was found (B-011).
                .textEntry(query, { app.searchQuery = it }, "Search", InputKind.SEARCH, onDone = onDone, field = self, opener = opener, caretAtStart = { shown.selection.collapsed && shown.selection.start == 0 })
                .semantics { contentDescription = "Search your library" },
            singleLine = true,
            keyboardOptions = KeyboardOptions(showKeyboardOnFocus = showsKeyboardOnFocus()),
            textStyle = LocalTypography.current.title.copy(color = RefluxColors.contentPrimary),
            cursorBrush = SolidColor(RefluxColors.contentPrimary),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    val words = gone
                    if (words != null && query.isEmpty()) {
                        Text(
                            words,
                            Modifier.clearAndSetSemantics { }.graphicsLayer { alpha = 1f - going.value; translationY = -6.dp.toPx() * going.value },
                            style = LocalTypography.current.title, maxLines = 1,
                        )
                    }
                    // Short and quiet (B-034): lighter than what is typed. It comes as what was cleared goes.
                    if (query.isEmpty()) Text(SEARCH_PLACEHOLDER, if (words == null) Modifier else Modifier.graphicsLayer { alpha = going.value }, style = LocalTypography.current.bodyStrong, color = RefluxColors.contentTertiary, maxLines = 1)
                    inner()
                }
            },
        )
        if (query.isNotEmpty()) {
            IconButton(Icon.CLOSE, "Clear search", {
                if (!MotionPolicy.reduced) gone = query
                cleared = true
                app.searchQuery = ""
                runCatching { field.requestFocus() }
            }, tint = RefluxColors.contentSecondary, drawn = FIELD_BUTTON)
        }
        // B-051: on a Windows or Linux desk, the Reflux keyboard for someone with only a mouse; always there.
        if (app.platform.pointerKeyboard) {
            IconButton(Icon.KEYBOARD, "On-screen keyboard", {
                runCatching { field.requestFocus() }
                opener.open()
            }, Modifier.fadesInWith(unfolded), tint = RefluxColors.contentSecondary, drawn = FIELD_BUTTON)
        }
    }
}

/**
 * The field's own line, no surface of its own: the scope as plain tabs (All, Movies, Shows), the chosen one bright and
 * underlined, and at the far end what a query found and how it was understood ("12 results · Movies · 4K"). The same on every
 * screen: it reads as part of the field, never as a widget beside it.
 */
@Composable
private fun SearchLine(app: AppState, model: SearchModel?, count: Int, idle: Boolean, field: FocusRequester) {
    Row(Modifier.fillMaxWidth().padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        ScopeTabs(app, field)
        Spacer(Modifier.weight(1f))
        if (!idle && model != null && count > 0) {
            val total = if (count == 1) "1 result" else "$count results"
            // Someone not looking at the page is told how many there are, by a node of its own.
            Box(Modifier.announces(total))
            Row(Modifier.padding(start = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                for (understood in model.interpretation.take(3)) {
                    Text(understood, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
                    Text("\u00b7", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
                }
                Text(total, style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary, maxLines = 1)
            }
        }
    }
}

/** All, Movies, Shows: tabs of text. The chosen one is bright with a short rule under it; the others are quiet until pointed at. */
@Composable
private fun ScopeTabs(app: AppState, field: FocusRequester) {
    val layout = LocalLayout.current
    val ink = RefluxColors.contentPrimary
    // Where focus is shown, the tabs stand far enough apart that the ring of one stays clear of the next (H2 to H4, B-144).
    Row(Modifier.semantics { contentDescription = "Search in" }, horizontalArrangement = Arrangement.spacedBy(if (layout.roomForFocus) 8.dp else 2.dp)) {
        for (scope in SearchScope.entries) {
            val chosen = app.searchScope == scope
            Pressable(
                {
                    app.searchScope = scope
                    // A tab is the query's own filter: clicked, the typing goes on in the field, so Backspace still
                    // edits the query rather than going Back (the Linux walk, 2026-11-20). Chosen by a controller or the
                    // arrows, focus stays on the tabs to move along them.
                    if (app.input.modality == InputModality.POINTER) runCatching { field.requestFocus() }
                },
                Modifier.testTag("scope:${scope.label}").semantics { selected = chosen },
                Shapes.small, lift = 0f, role = Role.Tab,
            ) { active, pointed ->
                Box(
                    Modifier.heightIn(min = maxOf(36f, layout.minTargetDp - 8f).dp)
                        .background(if (pointed && !chosen) States.layer(StateLayers.ACTIVE_ON_GLASS) else Color.Transparent, Shapes.small)
                        .drawBehind {
                            if (chosen) {
                                val inset = 10.dp.toPx()
                                drawRect(ink, androidx.compose.ui.geometry.Offset(inset, size.height - 2.dp.toPx()), androidx.compose.ui.geometry.Size(size.width - 2 * inset, 2.dp.toPx()))
                            }
                        }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        scope.label, style = LocalTypography.current.captionStrong, maxLines = 1,
                        color = when {
                            chosen -> RefluxColors.contentPrimary
                            active -> RefluxColors.contentSecondary
                            else -> RefluxColors.contentTertiary
                        },
                    )
                }
            }
        }
    }
}

/**
 * The idle page as an index (SEARCH-02), set in type rather than built of boxes: on a wide screen two columns, recent searches
 * and suggestions narrow on the left and the genres wide on the right; on a phone, one above the other, a few of each so that
 * all three are on the first screen. Everything here is this library's and finds something.
 */
@Composable
private fun DiscoveryIndex(found: SearchDiscovery, onAsk: (String) -> Unit, onClearRecent: () -> Unit) {
    val layout = LocalLayout.current
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 18.dp)) {
        val wide = maxWidth >= 720.dp
        var all by remember { mutableStateOf(false) }
        // A phone's first screen holds three recent searches and four genres; what is left of them is under "All genres".
        val first = if (wide) found.genres else found.genres.take(PHONE_GENRES)
        val rest = (if (wide) emptyList() else found.genres.drop(PHONE_GENRES)) + found.moreGenres
        val starts: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier, verticalArrangement = Arrangement.spacedBy(if (wide) 26.dp else 18.dp)) {
                if (found.recent.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(IndexRowGap)) {
                        Label("Recent", trailing = { QuietAction("Clear", onClearRecent) })
                        for (words in found.recent.take(if (wide) found.recent.size else PHONE_RECENT)) IndexRow(words, null, "recent", quiet = true) { onAsk(words) }
                    }
                }
                if (found.suggestions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(IndexRowGap)) {
                        Label("Suggested")
                        for (suggestion in found.suggestions) IndexRow(suggestion.title, suggestion.reason, "suggestion") { onAsk(suggestion.query) }
                    }
                }
            }
        }
        val genres: @Composable (Modifier) -> Unit = { modifier ->
            if (first.isNotEmpty()) {
                Column(modifier, verticalArrangement = Arrangement.spacedBy(IndexRowGap)) {
                    Label("Genres")
                    GenreGrid(first, if (wide) 3 else 2) { onAsk(it.name.lowercase()) }
                    if (rest.isNotEmpty()) {
                        IndexRow(if (all) "Fewer genres" else "All genres", null, "all-genres") { all = !all }
                        if (all) GenreWords(rest) { onAsk(it.name.lowercase()) }
                    }
                }
            }
        }
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(if (layout.formFactor == FormFactor.TV) 72.dp else 56.dp)) {
                starts(Modifier.weight(0.36f).widthIn(max = 420.dp))
                genres(Modifier.weight(0.64f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                starts(Modifier.fillMaxWidth())
                genres(Modifier.fillMaxWidth())
            }
        }
    }
}

private const val PHONE_RECENT = 3
private const val PHONE_GENRES = 4

/** A section's name, small and spaced, in the page's quietest colour: a label for what follows, not a heading competing with it. */
@Composable
private fun Label(text: String, trailing: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(start = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text, Modifier.weight(1f).heading(),
            style = LocalTypography.current.label.copy(letterSpacing = 1.4.sp), color = RefluxColors.contentTertiary, maxLines = 1,
        )
        trailing?.invoke()
    }
}

/** A small text action beside a label (Clear). */
@Composable
private fun QuietAction(text: String, onClick: () -> Unit) {
    Pressable(onClick, Modifier, Shapes.small, lift = 0f) { active, pointed ->
        Box(
            Modifier.heightIn(min = 32.dp).background(if (pointed) States.layer(StateLayers.ACTIVE_ON_GLASS) else Color.Transparent, Shapes.small)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text, style = LocalTypography.current.captionStrong, color = if (active) RefluxColors.contentPrimary else RefluxColors.contentSecondary, maxLines = 1)
        }
    }
}

/**
 * One line of the index: what it is and, under it where there is one, why it is offered, quietly. No box: pointed at or
 * focused, the line takes a soft light behind it. [quiet] is a recent search, in the secondary colour.
 */
@Composable
private fun IndexRow(title: String, reason: String?, tag: String, quiet: Boolean = false, onClick: () -> Unit) {
    val layout = LocalLayout.current
    Pressable(onClick, Modifier.fillMaxWidth().testTag(tag), Shapes.small, lift = 0f) { active, pointed ->
        Column(
            Modifier.fillMaxWidth().heightIn(min = maxOf(if (reason == null) 44f else 56f, layout.minTargetDp).dp)
                .background(if (pointed) States.layer(StateLayers.ACTIVE_ON_GLASS) else Color.Transparent, Shapes.small)
                .padding(horizontal = 12.dp, vertical = if (reason == null) 0.dp else 6.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                title, Modifier.fillMaxWidth(), style = LocalTypography.current.body, maxLines = 1,
                color = when {
                    active -> RefluxColors.contentPrimary
                    quiet -> RefluxColors.contentSecondary
                    else -> RefluxColors.contentPrimary.copy(alpha = 0.9f)
                },
            )
            if (reason != null) Text(reason, Modifier.fillMaxWidth(), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
        }
    }
}

/**
 * The first genres: each a small picture of one of its works and its name beside it with how many titles it has, in rows of
 * [columns]. The name is text beside the picture, never only in it.
 */
@Composable
private fun GenreGrid(genres: List<GenreFind>, columns: Int, onChoose: (GenreFind) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(IndexRowGap)) {
        for (row in genres.chunked(columns)) {
            Row(horizontalArrangement = Arrangement.spacedBy(IndexRowGap)) {
                for (genre in row) GenreTile(genre, Modifier.weight(1f)) { onChoose(genre) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun GenreTile(genre: GenreFind, modifier: Modifier, onClick: () -> Unit) {
    val layout = LocalLayout.current
    val image = rememberArtwork(dev.reflux.ui.state.ArtworkChoice.portrait(genre.poster, genre.wide), 40.dp)
    val titles = if (genre.count == 1) "1 title" else "${genre.count} titles"
    Pressable(onClick, modifier.testTag("genre"), Shapes.small, lift = 0f) { active, pointed ->
        Row(
            Modifier.fillMaxWidth().heightIn(min = maxOf(54f, layout.minTargetDp).dp)
                .background(if (pointed) States.layer(StateLayers.ACTIVE_ON_GLASS) else Color.Transparent, Shapes.small)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(width = 36.dp, height = 54.dp).clip(Shapes.small).clearAndSetSemantics { }) { ArtworkImage(image, Modifier.fillMaxSize()) { LetterTile(genre.name) } }
            Column(Modifier.weight(1f)) {
                Text(genre.name, style = LocalTypography.current.bodyStrong, maxLines = 2, color = if (active) RefluxColors.contentPrimary else RefluxColors.contentPrimary.copy(alpha = 0.9f))
                Text(titles, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
            }
        }
    }
}

/** The rest of the genres, words only, flowing: what "All genres" opens. */
@Composable
private fun GenreWords(genres: List<GenreFind>, onChoose: (GenreFind) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(SuggestionGap), verticalArrangement = Arrangement.spacedBy(IndexRowGap)) {
        for (genre in genres) {
            Pressable({ onChoose(genre) }, Modifier.testTag("genre-more"), Shapes.small, lift = 0f) { active, pointed ->
                Row(
                    Modifier.heightIn(min = maxOf(44f, LocalLayout.current.minTargetDp).dp)
                        .background(if (pointed) States.layer(StateLayers.ACTIVE_ON_GLASS) else Color.Transparent, Shapes.small)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(genre.name, style = LocalTypography.current.body, maxLines = 1, color = if (active) RefluxColors.contentPrimary else RefluxColors.contentPrimary.copy(alpha = 0.82f))
                }
            }
        }
    }
}

/** Room between the lines of the index: enough that a focused line's ring never meets the next (B-010). */
private val IndexRowGap = 8.dp

/** A library with nothing yet to suggest: a word on what Search does, rather than an empty page. */
@Composable
private fun Starting() {
    Column(Modifier.fillMaxWidth().padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Search your whole library", style = LocalTypography.current.bodyStrong, align = TextAlign.Center)
        Text("Type a title, a person or a genre, or ask for something like \u201cunfinished shows\u201d.", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, align = TextAlign.Center)
    }
}

/**
 * Nothing found (B-037, B-057): said plainly with the query, which stays in the field above to change, and ways on: clear it,
 * search everything when a tab narrowed it (else browse), or a suggestion that does find something here.
 */
@Composable
private fun NoResults(
    query: String,
    scope: SearchScope,
    alternatives: List<SearchSuggestion>,
    onClear: () -> Unit,
    onEverything: () -> Unit,
    onBrowse: () -> Unit,
    onChoose: (SearchSuggestion) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(top = 36.dp, bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        EmptyState(
            "No matches for \u201c$query\u201d",
            if (scope == SearchScope.ALL) "Check the spelling, try fewer words, or ask for something like \u201cunfinished shows\u201d."
            else "Nothing in ${scope.label}. It may be among the rest of your library.",
            centered = true,
        ) {
            Button("Clear search", onClear, style = ButtonStyle.QUIET)
            if (scope != SearchScope.ALL) Button("Search everything", onEverything, style = ButtonStyle.QUIET)
            else Button("Browse movies", onBrowse, style = ButtonStyle.QUIET)
        }
        if (alternatives.isNotEmpty()) {
            Column(Modifier.widthIn(max = 420.dp).padding(top = 22.dp), verticalArrangement = Arrangement.spacedBy(IndexRowGap)) {
                Label("Or try")
                for (find in alternatives) IndexRow(find.title, find.reason, "suggestion") { onChoose(find) }
            }
        }
    }
}

private const val TYPING_PAUSE_MS = 140L
