@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package dev.reflux.ui.screens

import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.asItIs
import dev.reflux.design.Motion
import androidx.compose.foundation.lazy.LazyItemScope
import dev.reflux.ui.theme.Shapes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import dev.reflux.library.LibraryScope
import androidx.compose.runtime.key
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusProperties
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.onFocusChanged
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import dev.reflux.core.input.InputModality
import dev.reflux.ui.state.seasonFor
import dev.reflux.library.moreLikeThis
import dev.reflux.ui.state.cards
import dev.reflux.ui.state.Problems
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.border
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.focusGroup
import dev.reflux.ui.components.absorbsPointer
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import dev.reflux.design.Radius
import dev.reflux.ui.theme.tween
import dev.reflux.library.CastMember
import dev.reflux.core.model.Episode
import dev.reflux.ui.state.SeasonModel
import dev.reflux.core.metadata.CreditRole
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.MediaId
import dev.reflux.core.versions.SelectionCriterion
import dev.reflux.design.FormFactor
import dev.reflux.ui.LocalChromeInsets
import dev.reflux.ui.ReportPageScroll
import dev.reflux.ui.components.ArtworkImage
import dev.reflux.ui.components.arrivesFromCard
import dev.reflux.ui.components.Tab
import androidx.compose.ui.graphics.lerp
import dev.reflux.ui.components.rememberArtwork
import dev.reflux.ui.components.rememberPageTone
import dev.reflux.ui.components.ReportMaterialBackdrop
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Chip
import dev.reflux.ui.components.EmptyState
import dev.reflux.ui.components.DownloadGlyph
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.IconSwap
import dev.reflux.ui.components.LocalFocusEntry
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.ProgressBar
import dev.reflux.ui.components.ProgressRing
import dev.reflux.ui.components.SectionHeader
import dev.reflux.ui.components.TitleBackdrop
import dev.reflux.ui.components.TitlePlaceholder
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.pane
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.components.titleTones
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.controlName
import dev.reflux.ui.state.ArtworkChoice
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.DetailsModel
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.unplayableReason
import dev.reflux.ui.state.MediaCard
import dev.reflux.ui.state.EpisodeOffline
import dev.reflux.ui.state.OfflineStatus
import dev.reflux.ui.state.episodeOffline
import dev.reflux.ui.state.offlineState
import dev.reflux.ui.state.offlineStatus
import dev.reflux.ui.state.VersionRow
import dev.reflux.ui.state.detailsModel
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import dev.reflux.ui.besideNavigation
import androidx.compose.ui.BiasAlignment

/**
 * A movie, a show, or an episode: what it is, what the main button will play, and which versions or episodes
 * exist. An episode's own page is its versions under its show's name, reached from its row on the show's page.
 */
@Composable
internal fun DetailsScreen(app: AppState, itemId: MediaId, scope: LibraryScope = LibraryScope.Unified, season: Int? = null, episode: MediaId? = null) {
    val sheetOf = rememberSaveable { mutableStateOf<String?>(null) }
    val sheets = remember { SheetHost(sheetOf) }
    CompositionLocalProvider(LocalLibraryScope provides scope, LocalSheetHost provides sheets) { DetailsPage(app, itemId, scope, season, episode) }
}

/**
 * Where the page was opened from (docs/product/NAVIGATION.md, section 4): what it lists, plays, and keeps is the unified
 * library's, or one source's, and the pages it leads to stay there.
 */
internal val LocalLibraryScope = staticCompositionLocalOf<LibraryScope> { LibraryScope.Unified }

@Composable
private fun DetailsPage(app: AppState, itemId: MediaId, scope: LibraryScope, seasonLink: Int?, episodeLink: MediaId?) {
    val loaded by app.libraryState(itemId, scope) {
        val model = detailsModel(itemId, app.platform.device, app.viewer, app.sourceCapabilities, scope)
        // Where Play would be, a work that cannot be played says why (DETAIL-01).
        val why = model?.takeIf { it.playId == null || it.card.offline }
            ?.let { unplayableReason(it.playId ?: itemId, app.platform.device, app.sources, app.viewer, scope) }
        // Only a film's or a show's page has the row, worked out from this profile's library alone.
        val similar = if (model?.showId == null) moreLikeThis(itemId, scope).let { found -> cards(found.map { it.first }).zip(found).map { (card, like) -> SimilarWork(card, like.second.why) } } else emptyList()
        Loaded(model, why, similar)
    }
    // Null while loading; a loaded page without details is a work that has left the library.
    val details = (loaded ?: return).details ?: return Gone(app, itemId)
    val cannotPlay = loaded?.cannotPlay
    val layout = LocalLayout.current
    // The page opens at the season being watched, or at the one a link names (an unknown one is the usual).
    var season by rememberSaveable(itemId) { mutableIntStateOf(details.seasonFor(seasonLink, episodeLink)) }
    val shown = details.seasons.getOrNull(season)
    val episodes = shown?.episodes.orEmpty()
    // Whether it is, or is being, kept on this device; null where the platform keeps nothing.
    val offline by app.offlineState(itemId, scope) { app.platform.offline?.let { offlineStatus(itemId, it, scope) } }
    // For a show: the season shown, and each of its episodes that can be or is kept.
    val seasonId = shown?.season?.id
    val seasonOffline by app.offlineState(seasonId, scope) { seasonId?.let { id -> app.platform.offline?.let { offlineStatus(id, it, scope) } } }
    // Keeping the season is a line of its own above the episodes (on a phone), known from a read of its own. The page does not
    // move under the viewer when that read comes in (FR-01: an episode's button went 40 dp down under a finger mid-tap): what
    // follows the line is held, unseen and out of reach, until the line is known, and while another season's is read the
    // last one keeps its place. The head of the page (Play first) is there at once, so focus arriving with the page has its
    // place (B-209: held whole, the page left a remote's focus to the navigation for a moment).
    val lastSeasonOffline = remember(itemId) { arrayOfNulls<OfflineStatus>(1) }
    val seasonOfflineHeld = seasonOffline ?: lastSeasonOffline[0]
    if (seasonOffline != null) lastSeasonOffline[0] = seasonOffline
    // The header's own read counts too: its Download takes room on the line of actions, and on a narrow phone sends Identify to
    // a second line, 50 dp that would push the episodes down.
    val seasonKnown = !(seasonId != null && app.platform.offline != null && (seasonOfflineHeld == null || offline == null))
    val episodeMarks by app.offlineState(itemId, details.seasons.isNotEmpty()) {
        app.platform.offline?.takeIf { details.seasons.isNotEmpty() }?.let { episodeOffline(itemId, it) }
    }
    val list = rememberLazyListState()
    ReportPageScroll(remember { derivedStateOf { list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 0 } }.value)

    // Changing season (DETAIL-05): where each was left, what has focus, and the sheet a phone chooses in.
    val places = rememberSaveable(itemId, saver = SeasonPlaces.Saver) { SeasonPlaces() }
    // A link to an episode is, until it has been shown, where a step down from the seasons goes (SEARCH-07).
    var linkShown by rememberSaveable(itemId) { mutableStateOf(false) }
    var focusedEpisode by remember(seasonId) { mutableStateOf(episodeLink?.takeIf { link -> !linkShown && episodes.any { it.id == link } }) }
    var seasonSheet by rememberSaveable(itemId) { mutableStateOf(false) }
    // The season whose own actions are open (mark it watched or unwatched), by its place among the seasons.
    var seasonActions by rememberSaveable(itemId) { mutableStateOf<Int?>(null) }
    val seasonTabs = remember { FocusRequester() }
    var arriving by remember { mutableStateOf<Int?>(null) }
    var previewed by remember { mutableStateOf<Int?>(null) }
    val entry = remember { FocusRequester() }
    val scroller = rememberCoroutineScope()
    val hasVersions = details.versions.isNotEmpty()
    // A phone says of a season what is its own, above the episodes; wider, every season has its line (DETAIL-7).
    val hasAbout = shown != null && (layout.formFactor != FormFactor.PHONE || shown.name != null || shown.overview != null)
    // How many episodes stand side by side, known once the page is laid out. The list's items are lines of that many.
    var columns by remember { mutableIntStateOf(1) }
    // Where the episodes begin in the page's list: what comes before them.
    val seasonsAt = 1 + (if (layout.formFactor == FormFactor.PHONE) 1 else 0) + (if (hasVersions) 1 else 0)
    val episodesAt = seasonsAt + 1 + (if (details.elsewhere != null) 1 else 0) + (if (hasAbout) 1 else 0)
    fun firstUnseen(of: SeasonModel?): MediaId? = of?.episodes?.let { all -> (all.firstOrNull { !app.isWatched(it.id, it.watched) } ?: all.firstOrNull())?.id }
    val target = focusedEpisode ?: seasonId?.let { places[it.value] }?.episode?.let(::MediaId)?.takeIf { id -> episodes.any { it.id == id } } ?: firstUnseen(shown)
    // Where the viewer was last reading: the first episode in view when the page is at rest with the seasons out of view.
    var reading by remember(seasonId) { mutableStateOf<SeasonPlace?>(null) }
    LaunchedEffect(seasonId) {
        snapshotFlow {
            val shownItems = list.layoutInfo.visibleItemsInfo
            val first = shownItems.firstOrNull { item -> episodes.any { it.id.value == item.key } }
            val seasonsInView = shownItems.any { it.key == "seasons" }
            if (list.isScrollInProgress || seasonsInView || first == null) null else SeasonPlace(first.key as String, -first.offset)
        }.collect { at -> if (at != null) reading = at }
    }
    val choose: (Int) -> Unit = choose@{ index ->
        previewed = null
        if (index == season || index !in details.seasons.indices) return@choose
        // The place the one being left is at: the episode that has focus, else where the viewer was last reading (the page is
        // usually scrolled up to the seasons by now), else the first episode in view.
        seasonId?.let { id ->
            // At the top, with the seasons in view, the viewer has read nothing past them: there is no place to come back to,
            // and going to one would take the tabs from under the pointer.
            val shownItems = list.layoutInfo.visibleItemsInfo
            val inView = shownItems.firstOrNull { item -> episodes.any { it.id.value == item.key } }.takeIf { shownItems.none { it.key == "seasons" } }
            val place = when {
                focusedEpisode != null -> SeasonPlace(focusedEpisode!!.value, 0)
                reading != null && episodes.any { it.id.value == reading!!.episode } -> reading
                else -> (inView?.key as? String)?.let { SeasonPlace(it, -inView.offset) }
            }
            places.keep(id.value, place)
        }
        season = index
        arriving = index
    }
    // What the page's bar covers at the top of the page: an episode or the seasons brought to the top stand beneath it.
    val covered = with(LocalDensity.current) { LocalChromeInsets.current.top.roundToPx() }
    LaunchedEffect(arriving) {
        val index = arriving ?: return@LaunchedEffect
        // Not cleared here: changing its key would cancel this very effect. The next season chosen is always another one.
        androidx.compose.runtime.withFrameNanos { }
        val now = details.seasons.getOrNull(index) ?: return@LaunchedEffect
        val place = places[now.season.id.value]?.takeIf { p -> now.episodes.any { it.id.value == p.episode } }
        when {
            // With directions the seasons stay in view, where focus is; a step down goes to the episode.
            layout.showsFocus -> list.scrollToItem(seasonsAt)
            place != null -> list.scrollToItem(episodesAt + now.episodes.indexOfFirst { it.id.value == place.episode } / columns, place.offset.coerceAtLeast(0))
            else -> {
                val at = now.episodes.indexOfFirst { it.id == firstUnseen(now) }
                // From its first episode, the season is read from its name: the page stays as it is where both are in view, and
                // otherwise the seasons come to its top with the episodes beneath them.
                val shownItems = list.layoutInfo.visibleItemsInfo
                val seasonsInView = shownItems.any { it.key == "seasons" && it.offset >= covered }
                val end = list.layoutInfo.viewportEndOffset - list.layoutInfo.afterContentPadding
                val firstInView = shownItems.any { it.key == now.episodes.firstOrNull()?.id?.value && it.offset + it.size <= end }
                if (at > 0) list.scrollToItem(episodesAt + at / columns, -covered)
                else if (!seasonsInView || !firstInView) list.scrollToItem(seasonsAt, -covered)
            }
        }
    }
    // A link to an episode brings it into view, once, and marks it in the focus blue a moment so the eye finds it among the
    // season's; the mark is let go by itself. Back to this page later, it is not marked again.
    val linkMark = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(itemId, episodeLink) {
        val at = episodes.indexOfFirst { it.id == episodeLink }
        if (!linkShown && at >= 0) {
            linkShown = true
            androidx.compose.runtime.withFrameNanos { }
            list.scrollToItem(episodesAt + at / columns, -covered)
            linkMark.snapTo(1f)
            linkMark.animateTo(0f, dev.reflux.design.Motion.linkedMark.tween())
        }
    }
    // On a remote, a season rests under focus a moment before the page follows it.
    LaunchedEffect(previewed) {
        val index = previewed ?: return@LaunchedEffect
        kotlinx.coroutines.delay(SEASON_FOLLOWS_MS)
        if (previewed == index) choose(index)
    }
    // A step down from the seasons goes to the episode this season is at: the one last on, else the first not seen. A step up
    // from the first episodes goes to the seasons, from whichever side they are on: beside one another, the one on the right
    // has no season above it, and the header's Play would be found first.
    //
    // Focus is moved after the search that asked for the step has ended, never inside it: a search that goes on past a move
    // made inside it takes focus on to the line beyond.
    var step by remember { mutableStateOf<Job?>(null) }
    fun stepTo(requester: FocusRequester, item: Int, offset: () -> Int) {
        fun there() = runCatching { requester.requestFocus() }.getOrDefault(false)
        if (step?.isActive == true) return
        step = scroller.launch {
            androidx.compose.runtime.withFrameNanos { }
            if (there()) return@launch
            list.scrollToItem(item, offset())
            repeat(12) {
                androidx.compose.runtime.withFrameNanos { }
                if (there()) return@launch
            }
        }
    }
    val stepDown: () -> Unit = {
        previewed?.let { choose(it) }
        val at = episodes.indexOfFirst { it.id == target }
        if (at >= 0) stepTo(entry, episodesAt + at / columns) { 0 }
    }
    val stepUp: () -> Unit = { stepTo(seasonTabs, seasonsAt) { -covered } }
    BoxWithConstraints(Modifier.fillMaxSize().pane(details.card.title)) {
        val television = layout.formFactor == FormFactor.TV
        // Where the artwork runs under the navigation, the page's own content starts after it.
        val contentStart = LocalChromeInsets.current.contentStart
        // The title and Play are in the first view however short the window (a phone on its side): the header
        // never asks for more than the screen leaves above the bottom chrome.
        val headerMin = minOf(if (television) 424.dp else 560.dp, maxHeight - LocalChromeInsets.current.bottom - 16.dp)
        // The poster beside the title needs height as well as width, beside the navigation.
        val room = maxWidth - contentStart >= 760.dp && (television || maxHeight >= 600.dp)
        val art = ArtworkChoice.header(details.card.poster, details.backdrop, maxWidth / headerMin.coerceAtLeast(1.dp), room)
        // The page takes the atmosphere of the artwork across the header down to its end, then fades to the plain
        // base. With a generated header the page takes the poster's, so it agrees with the artwork shown on it.
        val fill = rememberArtwork(art.fill, maxWidth)
        val poster = rememberArtwork(details.card.poster, 220.dp)
        val atmosphere = rememberPageTone(fill ?: poster, details.card.title, app.mediaAtmosphere)
        var headerHeight by remember { mutableStateOf(520.dp) }
        val density = LocalDensity.current
        // The atmosphere recedes as the header scrolls away; versions, episodes, and cast below sit on the plain base.
        val tone = { lerp(RefluxColors.background, atmosphere, list.artworkPresence(with(density) { headerHeight.toPx() })) }
        PageAtmosphere(tone, headerHeight)
        ReportMaterialBackdrop(fill ?: poster) { list.artworkPresence(with(density) { headerHeight.toPx() }) }
        val section = if (layout.formFactor == FormFactor.PHONE) 28.dp else 40.dp
        val phone = layout.formFactor == FormFactor.PHONE
        // Room for a choice of versions beside every episode of a season where any has one, and for a download mark where
        // episodes can be kept, so they line up.
        val versions = shown?.versions.orEmpty()
        val marks = episodeMarks.orEmpty()
        val margin = layout.safeMarginDp.dp
        // A very wide window has the episodes side by side (DETAIL-7): as many as each keep a readable width, so no
        // column of the page is left empty beside them. The reading order is across, then down.
        val across = maxWidth - contentStart - margin * 2
        val least = EPISODE_COLUMN_LEAST * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val fit = if (phone) 1 else ((across + EPISODE_COLUMN_GAP) / (least + EPISODE_COLUMN_GAP)).toInt().coerceIn(1, EPISODE_COLUMNS_MOST)
        androidx.compose.runtime.SideEffect { columns = fit }
        val cell = (across - EPISODE_COLUMN_GAP * (fit - 1)) / fit
        val lines = remember(episodes, fit) { episodes.chunked(fit) }
        LazyColumn(Modifier.fillMaxSize(), state = list, contentPadding = PaddingValues(start = contentStart, bottom = LocalChromeInsets.current.bottom)) {
            item(key = "header") {
                Header(app, details, offline, cannotPlay, art.posterBeside, fill, poster, tone, headerMin, maxHeight, Modifier.bleedStart(contentStart).onSizeChanged { headerHeight = with(density) { it.height.toDp() } }
                    // Coming back up into the header by keys, a remote or a controller shows all of it again, not only
                    // the button that took focus (B-211): the page is at its true top whenever focus is in its header.
                    .onFocusChanged { if (it.hasFocus && layout.showsFocus && (list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 0)) scroller.launch { list.animateScrollToItem(0) } })
            }
            // A phone's synopsis follows its header as a line of the page: below the fold on a short screen, it is scrolled to as
            // anything else is, where the header's own rule would take the page back to its top (B-211).
            if (layout.formFactor == FormFactor.PHONE) {
                // Kept as an empty item beside a poster, so the page's indices do not depend on the artwork.
                item(key = "synopsis") { if (!art.posterBeside) PhoneSynopsis(details, Modifier.besideNavigation().padding(horizontal = layout.safeMarginDp.dp).padding(top = 12.dp)) }
            }
            if (hasVersions) {
                item(key = "versions") { Versions(app, details, Modifier.besideNavigation().padding(horizontal = layout.safeMarginDp.dp).padding(top = section)) }
            }
            if (details.seasons.isNotEmpty()) {
                item(key = "seasons") { HeldWhileRead(seasonKnown) {
                    val chooser: @Composable () -> Unit = {
                        when {
                            shown == null -> Unit
                            // A phone: one button with the season, how many episodes it has and how many were seen; the others are in its sheet.
                            phone -> SeasonButton(shown, app.seen(shown), { seasonSheet = true }, Modifier.padding(horizontal = layout.safeMarginDp.dp, vertical = 6.dp), onActions = { seasonActions = season })
                            // The chosen season's actions are also a button at the end of its tabs: a tab's own (its right-click,
                            // long touch, X or Menu) is a shortcut, never the only way.
                            // Focus coming into the row from above or below lands on the chosen season, never on its "more" button
                            // beside the tabs, which is reached from the last tab; a controller and a remote open the same actions with
                            // X or Menu on a tab, and the button is there for touch, which has only the long press otherwise.
                            else -> Row(Modifier.focusProperties { enter = { seasonTabs } }.focusGroup(), verticalAlignment = Alignment.CenterVertically) {
                                SeasonTabs(
                                    details.seasons, previewed ?: season, choose, { if (layout.modality == InputModality.DIRECTIONAL && it != season) previewed = it },
                                    Modifier.weight(1f, fill = false).focusRequester(seasonTabs),
                                    onLeave = { previewed = null }, onActions = { seasonActions = it },
                                )
                                IconButton(Icon.MORE, "More for ${shown.heading()}", { seasonActions = season }, Modifier.testTag("season-actions"), size = 40.dp)
                            }
                        }
                    }
                    // Keeping the whole season shown is at the end of its tabs' line, over the episodes' marks, so a
                    // remote goes straight up and down between them; beneath the choice on a phone.
                    val keep = seasonOfflineHeld?.takeIf { it.offered }
                    // Read for the season shown, or still the last season's while this one's is read: held in place, not shown.
                    val keepShown = seasonOffline != null
                    val down = Modifier.focusProperties { onExit = { if (requestedFocusDirection == FocusDirection.Down && target != null) { cancelFocusChange(); stepDown() } } }
                    when {
                        keep == null || seasonId == null -> Box(down.besideNavigation().padding(top = section, bottom = 10.dp)) { chooser() }
                        phone -> Column(down.besideNavigation().padding(top = section, bottom = 10.dp)) {
                            chooser()
                            HeldWhileRead(keepShown) { SeasonDownload(app, seasonId, keep, Modifier.padding(horizontal = layout.safeMarginDp.dp)) }
                        }
                        // Beside the seasons, not across the window from them.
                        else -> Row(
                            down.besideNavigation().fillMaxWidth().padding(top = section, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.weight(1f, fill = false)) { chooser() }
                            HeldWhileRead(keepShown) { SeasonDownload(app, seasonId, keep, Modifier.padding(start = if (television) 18.dp else 6.dp, end = layout.safeMarginDp.dp)) }
                        }
                    }
                } }
                details.elsewhere?.let { note ->
                    item(key = "elsewhere") { HeldWhileRead(seasonKnown) {
                        Text(
                            note, Modifier.besideNavigation().padding(horizontal = layout.safeMarginDp.dp).padding(start = 8.dp, bottom = 12.dp),
                            style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
                        )
                    } }
                }
                // The season in a line: how far the viewer is in it, and what it is about.
                if (shown != null && hasAbout) {
                    item(key = "season-about/${shown.season.id.value}") {
                        HeldWhileRead(seasonKnown) {
                            val about = crossfades().besideNavigation().padding(horizontal = margin).padding(start = 8.dp, bottom = 12.dp)
                            if (phone) SeasonAbout(shown, about) else SeasonLine(shown, app.seen(shown), about)
                        }
                    }
                }
                items(lines, key = { it.first().id.value }) { line ->
                    val top = !phone && line.first().id == episodes.firstOrNull()?.id
                    Row(
                        crossfades().besideNavigation().padding(horizontal = margin, vertical = if (phone) 5.dp else 6.dp)
                            .then(if (top) Modifier.focusProperties { onExit = { if (requestedFocusDirection == FocusDirection.Up) { cancelFocusChange(); stepUp() } } }.focusGroup() else Modifier),
                        horizontalArrangement = Arrangement.spacedBy(EPISODE_COLUMN_GAP),
                    ) {
                        line.forEach { episode ->
                            val linked = episode.id == episodeLink
                            val next = if (phone || episode.id != details.playId) null else if (episode.progress != null) "Continue" else "Up next"
                            Box(Modifier.width(cell).then(if (linked) Modifier.linkedMark { linkMark.value } else Modifier)) {
                                HeldWhileRead(seasonKnown) {
                                    EpisodeItem(
                                        app, episode, versions[episode.id], room = versions.isNotEmpty(), marks[episode.id], keeps = marks.isNotEmpty(), cell,
                                        next = next, entry = if (episode.id == target) entry else null, onFocused = { focusedEpisode = episode.id },
                                    )
                                }
                            }
                        }
                    }
                }
                // At the end of a season the next one is offered.
                details.seasons.getOrNull(season + 1)?.let { next ->
                    item(key = "next-season") { HeldWhileRead(seasonKnown) {
                        Box(Modifier.besideNavigation().padding(horizontal = layout.safeMarginDp.dp, vertical = 12.dp)) {
                            Button("Next: ${next.heading()}", { choose(season + 1) }, icon = Icon.CHEVRON_RIGHT, style = ButtonStyle.QUIET)
                        }
                    } }
                }
            }
            val cast = details.credits.filter { it.role == CreditRole.ACTOR }.take(16)
            val similar = loaded?.similar.orEmpty()
            if (similar.isNotEmpty()) item(key = "similar") { HeldWhileRead(seasonKnown) { MoreLikeThisRow(app, similar, scope, Modifier.besideNavigation().padding(top = section)) } }
            // An episode's own cast is its guests; the show's cast is on the show's page.
            if (cast.isNotEmpty()) item(key = "cast") { HeldWhileRead(seasonKnown) { Cast(if (details.showId != null) "Guest cast" else "Cast", cast, Modifier.besideNavigation().padding(top = section)) } }
        }
        // Down a long season, the season stays in reach of a finger and a pointer: its name and progress, in the corner, open the
        // seasons. A remote and a controller go up the list to the tabs themselves.
        val gone by remember(seasonsAt) { derivedStateOf { list.firstVisibleItemIndex > seasonsAt } }
        if (!phone && !layout.showsFocus && shown != null && gone) {
            Button(
                listOfNotNull(shown.season.title, seasonCount(shown.episodes.size, app.seen(shown))).joinToString("  ·  "),
                { seasonSheet = true },
                Modifier.align(Alignment.BottomEnd).padding(bottom = LocalChromeInsets.current.bottom + 16.dp, end = margin).testTag(SEASON_IN_REACH),
                icon = Icon.CHEVRON_DOWN,
            )
        }
        if (seasonSheet) SeasonSheet(app, details.seasons, season, choose) { seasonSheet = false }
        seasonActions?.let { at -> details.seasons.getOrNull(at)?.let { SeasonActionsSheet(app, it) { seasonActions = null } } }
        // An episode's sheet, over the page and not inside the row that opened it.
        val sheets = LocalSheetHost.current
        sheets?.episode?.let { id -> details.seasons.firstNotNullOfOrNull { season -> season.episodes.firstOrNull { it.id.value == id } } }?.let { episode ->
            key(episode.id) {
                EpisodeSheet(app, episode, if (phone) episode.numberedTitle() else episode.caption ?: episode.title, app.isWatched(episode.id, episode.watched), versions[episode.id], marks[episode.id]) { sheets.episode = null }
            }
        }
        sheets?.content?.invoke()
    }
}

/**
 * A season giving way to another is the same page with other rows: they cross-fade where they are, and nothing slides, which
 * would say a page had changed. Motion reduced leaves the fade only (the still fade), and nothing is moved.
 */
private fun LazyItemScope.crossfades(): Modifier =
    Modifier.animateItem(fadeInSpec = Motion.stillFade.asItIs(), placementSpec = null, fadeOutSpec = Motion.stillFade.asItIs())

private class Loaded(val details: DetailsModel?, val cannotPlay: String? = null, val similar: List<SimilarWork> = emptyList())

/** The least width an episode is given before two stand side by side, the room between them, and the most there are. */
private val EPISODE_COLUMN_LEAST = 640.dp
private val EPISODE_COLUMN_GAP = 24.dp
private const val EPISODE_COLUMNS_MOST = 4

/** Tags the season's name kept at the top of a long list, for tests. */
internal const val SEASON_IN_REACH = "season-in-reach"

/** Tags the page's poster, for the test that sees where it comes from (F-008). */
internal const val DETAILS_POSTER = "details-poster"

/** Shown when the open work disappears, e.g. its last file was deleted or its source removed. */
@Composable
internal fun Gone(app: AppState, itemId: MediaId) {
    // A favorite outlives the copies it had (B-033): it is said here, and can be let go of without the source back.
    val favorite by app.libraryState(itemId) { isFavorite(itemId) }
    AmbientBackdrop()
    Box(Modifier.fillMaxSize().padding(start = LocalChromeInsets.current.contentStart, top = LocalChromeInsets.current.top), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 460.dp).padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            EmptyState(
                "This is no longer in your library",
                if (favorite == true) {
                    "Its files were moved or deleted, or its source was removed. It stays in your favorites until you remove it; if it comes back, so does everything you watched."
                } else {
                    "Its files were moved or deleted, or its source was removed. If they come back, so does everything you watched."
                },
                centered = true,
            ) {
                Button("Back", { if (!app.navigator.back()) app.navigator.show(Destination.Home) }, Modifier.initialFocus(), icon = Icon.BACK, style = ButtonStyle.PRIMARY)
                if (favorite == true) Button("Remove from favorites", { app.removeFavorite(itemId) }, style = ButtonStyle.QUIET)
            }
        }
    }
}

@Composable
private fun Header(
    app: AppState,
    details: DetailsModel,
    offline: OfflineStatus?,
    cannotPlay: String?,
    posterBeside: Boolean,
    fill: ImageBitmap?,
    poster: ImageBitmap?,
    tone: () -> Color,
    minHeight: Dp,
    viewport: Dp,
    modifier: Modifier = Modifier,
) {
    val layout = LocalLayout.current
    val card = details.card
    if (layout.formFactor == FormFactor.PHONE && !posterBeside) {
        PhoneHeader(app, details, offline, cannotPlay, fill, poster, tone, viewport, modifier)
        return
    }
    Box(modifier.fillMaxWidth()) {
        // A television's screen is its whole canvas: the header leaves room for what follows it to show.
        val television = layout.formFactor == FormFactor.TV
        Box(Modifier.fillMaxWidth().heightIn(min = minHeight)) {
            ArtworkImage(fill, Modifier.matchParentSize(), alignment = Alignment.TopCenter) { TitleBackdrop(card.title, poster = poster) }
            // Scrims keep the text readable and dissolve the backdrop into the page's own tone.
            Box(Modifier.matchParentSize().artworkScrims(tone, left = 0.92f, right = 0.08f, start = LocalChromeInsets.current.contentStart, travel = dev.reflux.ui.LocalNavigationTravel.current))
            Row(
                Modifier.align(Alignment.BottomStart).besideNavigation().padding(start = LocalChromeInsets.current.contentStart).padding(horizontal = layout.safeMarginDp.dp)
                    .padding(top = LocalChromeInsets.current.top + 24.dp),
                horizontalArrangement = Arrangement.spacedBy(36.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                if (posterBeside) {
                    val shape = Shapes.medium
                    val posterWidth = if (television) 164.dp else 220.dp
                    // The title is beside it, and is said there.
                    Box(Modifier.width(posterWidth).aspectRatio(2f / 3f).arrivesFromCard(card.id).shadow(32.dp, shape).clip(shape).clearAndSetSemantics { testTag = DETAILS_POSTER }) {
                        ArtworkImage(card.poster, posterWidth, Modifier.fillMaxSize()) { TitlePlaceholder(card.title, card.caption) }
                        Box(Modifier.matchParentSize().border(1.dp, States.layer(0.08f), shape))
                    }
                }
                Column(Modifier.weight(1f, fill = false).widthIn(max = 760.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // The details are where a title is read in full: one too long for two lines at display size is set
                    // smaller, step by step, rather than cut off (it is cut off everywhere else).
                    var titleStep by remember(card.title) { mutableIntStateOf(0) }
                    val typography = LocalTypography.current
                    Text(
                        card.title,
                        Modifier.heading(),
                        style = listOf(typography.display, typography.headline, typography.title)[titleStep],
                        maxLines = listOf(2, 5, 8)[titleStep],
                        onTextLayout = { if (it.hasVisualOverflow && titleStep < 2) titleStep++ },
                        wholeWords = true,
                    )
                    // The name it has in its own language, quietly, where it differs ("Le Fabuleux Destin d'Amélie Poulain").
                    details.originalTitle?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1) }
                    details.tagline?.takeIf { it.isNotBlank() }?.let { Text(it, style = LocalTypography.current.title.copy(fontWeight = FontWeight.Normal), color = if (details.showId != null) RefluxColors.contentPrimary else RefluxColors.contentSecondary, maxLines = if (details.showId != null) 2 else 1) }
                    // Facts in one line of plain text, then what the best copy is in one short sentence (DETAIL-01).
                    if (details.facts.isNotEmpty()) {
                        Text(details.facts.joinToString("  ·  "), style = LocalTypography.current.metadata, color = RefluxColors.contentSecondary, maxLines = 1)
                    }
                    details.quality?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 2) }
                    // A short screen keeps what it takes to choose and play; the quietest lines wait for a taller one.
                    val short = viewport < 600.dp
                    if (details.genres.isNotEmpty() && !short) Text(details.genres.joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
                    details.overview?.takeIf { it.isNotBlank() }?.let { Text(it, Modifier.widthIn(max = 680.dp).padding(top = 2.dp), color = RefluxColors.contentSecondary, maxLines = if (short) (if (details.showId != null) 3 else 2) else 5) }
                    credit(details.credits)?.takeUnless { short }?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1) }
                    HeaderActions(app, details, offline, cannotPlay)
                }
            }
        }
    }
}

/**
 * What a work's header offers beneath what it says: how far it was watched, Play (where the page arrives, B-053) and the actions
 * beside it, and what is kept of it on this device. The same in every layout of the header.
 */
@Composable
private fun HeaderActions(app: AppState, details: DetailsModel, offline: OfflineStatus?, cannotPlay: String?) {
    val libraryScope = LocalLibraryScope.current
    val layout = LocalLayout.current
    val card = details.card
    // Whether it has been started, and how much is left, said once and quietly.
    val progress = Formatting.progress(card.entry.watchState)
    val remaining = Formatting.remaining(card.entry.watchState)
    if (progress != null && remaining != null) {
        Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ProgressBar(progress, Modifier.width(200.dp))
            Text(remaining, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1)
        }
    }
    // On a narrow screen the lesser actions go to a second line rather than off the edge. On a
    // television the focused action grows and wears a ring, so its neighbours stand further off.
    val gap = when {
        LocalLayout.current.formFactor == FormFactor.TV -> 22.dp
        // A finger sees no ring: a phone's line keeps the icons' own gap, or "Resume at 1 h 2 min" and three icons are 2 dp too wide (B-246).
        LocalLayout.current.formFactor == FormFactor.PHONE && !LocalLayout.current.roomForFocus -> 6.dp
        else -> 10.dp
    }
    // A phone keeps Resume, From the start, watched and favorite on one line: their words stay as they are.
    androidx.compose.runtime.CompositionLocalProvider(dev.reflux.ui.components.LocalButtonTextGrows provides (LocalLayout.current.formFactor != FormFactor.PHONE)) {
        FlowRow(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(gap), verticalArrangement = Arrangement.spacedBy(10.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            val playId = details.playId
            // With a controller or a remote, the page arrives on its main action, Play (or Resume, Play episode),
            // so Select again plays (B-053). If there is nothing to play here, on the first action beside it.
            val playable = playId != null && !card.offline
            // The main action says what it will do: where it picks up, or why it cannot be played at all.
            if (playable) {
                Button(listOfNotNull(details.playLabel, details.resumeAt).joinToString(" "), { playId?.let { app.play(it, scope = libraryScope) } }, Modifier.initialFocus(onArrival = true), icon = Icon.PLAY, style = ButtonStyle.PRIMARY)
            } else {
                CannotPlay(cannotPlay ?: Problems.NOTHING_TO_PLAY, Modifier.fillMaxWidth())
            }
            // Said where it picks up, the main action is long: on a phone "From the start" is an icon with its name, in the group beside it.
            val fromStart = details.resumes && playId != null && playable
            val phone = layout.formFactor == FormFactor.PHONE
            if (fromStart && !phone) Button("From the start", { app.play(playId!!, resume = false, scope = libraryScope) }, style = ButtonStyle.QUIET)
            // The compact actions are one group, and wrap together: four actions must never leave one icon alone on a line, and
            // the group's own gap is tighter than the line's (a television's stays wide: its focus ring needs the room). Elsewhere,
            // where focus is shown, it is still the ring's reach and the lift, so a lit icon's ring stays clear of the next (H2 to
            // H4: 150 %); a finger sees no ring and keeps the tighter gap, so four actions still fit a phone's line (B-147).
            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    when {
                        LocalLayout.current.formFactor == FormFactor.TV -> gap
                        LocalLayout.current.roomForFocus -> 8.dp
                        else -> 6.dp
                    },
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (fromStart && phone) IconButton(Icon.PREVIOUS, "From the start", { app.play(playId!!, resume = false, scope = libraryScope) }, glass = true)
                WatchedButton(app, card, if (playable) Modifier else Modifier.initialFocus(onArrival = true))
                FavoriteButton(app, card)
                // A film, an episode on its own page, or a show (its next few episodes); a season is kept from beside its tabs.
                if (offline?.offered == true) {
                    // The sheet this opens, where there is a copy to look after, takes focus; when it closes, focus comes back here, not to Play.
                    val download = remember { FocusRequester() }
                    val entry = LocalFocusEntry.current
                    IconButton(
                        if (offline.downloaded) Icon.DOWNLOADED else Icon.DOWNLOAD,
                        offline.controlName(),
                        // One tap keeps it; what is kept or on its way opens the sheet, with what can be done about it.
                        { app.downloadOrManage(card.id, libraryScope) { entry?.afterPanel = download } },
                        Modifier.focusRequester(download),
                        glass = true,
                        selected = offline.downloaded,
                        glyph = { DownloadGlyph(offline.state, offline.progress, if (offline.busy) it * 1.2f else it) },
                    )
                }
            }
            // Telling Reflux what this is, when it guessed wrong; offered more plainly below when it is unsure.
            // An episode is identified through its show, which its page leads back to.
            val showId = details.showId
            if (showId != null) {
                Button("All episodes", { app.navigator.open(Destination.Details(showId, libraryScope)) }, style = ButtonStyle.QUIET)
            } else if (app.canIdentify && !details.weak) {
                Button("Identify", { app.navigator.open(Destination.Identify(card.id)) }, style = ButtonStyle.QUIET)
            }
        }
    }
    if (app.canIdentify && details.weak) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Reflux isn't sure what this is.", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1)
            Button("Identify", { app.navigator.open(Destination.Identify(card.id)) }, icon = Icon.SEARCH)
        }
    }
    // Said once, quietly, like progress: that it is on this device, or on its way.
    offline?.label?.let { label ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            offline.progress?.let { ProgressBar(it, Modifier.width(120.dp)) } ?: if (offline.state != null) DownloadGlyph(offline.state, null, 16.dp, tint = RefluxColors.contentSecondary) else Unit
            Text(label, style = LocalTypography.current.caption, color = if (offline.failed) RefluxColors.unavailable else RefluxColors.contentSecondary, maxLines = 2, figures = true)
        }
    }
}

/**
 * A work's header on a phone (DETAIL-01): its artwork alone across about a third of the screen, nothing over it but the title on
 * its faded lower edge; then, on the page itself, one line of facts, Play and the actions beside it, and the synopsis in three lines
 * that opens in place, with the genres and who made it. A phone on its side keeps the title and Play in the first view.
 */
@Composable
private fun PhoneHeader(
    app: AppState,
    details: DetailsModel,
    offline: OfflineStatus?,
    cannotPlay: String?,
    fill: ImageBitmap?,
    poster: ImageBitmap?,
    tone: () -> Color,
    viewport: Dp,
    modifier: Modifier,
) {
    val layout = LocalLayout.current
    val card = details.card
    // The artwork runs to the edges; words and controls keep clear of the navigation, a cut-out and the screen's edge, as the
    // header beside it does.
    val side = Modifier.besideNavigation().padding(start = LocalChromeInsets.current.contentStart).padding(horizontal = layout.safeMarginDp.dp)
    val artHeight = (viewport * PHONE_ART_SHARE).coerceIn(minOf(PHONE_ART_LEAST, viewport * 0.3f), PHONE_ART_MOST)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().height(artHeight).arrivesFromCard(card.id)) {
                ArtworkImage(fill, Modifier.matchParentSize(), alignment = Alignment.TopCenter) { TitleBackdrop(card.title, poster = poster) }
                // The status bar and Back read over the top; the artwork dissolves into the page's own tone beneath the title.
                Box(
                    Modifier.matchParentSize().drawBehind {
                        drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(0f to RefluxColors.background.copy(alpha = 0.45f), 0.22f to Color.Transparent))
                        drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(0.45f to Color.Transparent, 1f to tone()))
                    },
                )
            }
            // On the artwork's faded edge: what the page is about is the first thing read.
            Column(Modifier.padding(top = (artHeight - PHONE_TITLE_OVERLAP).coerceAtLeast(0.dp)).then(side), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                var titleStep by remember(card.title) { mutableIntStateOf(0) }
                val typography = LocalTypography.current
                Text(
                    card.title,
                    Modifier.heading(),
                    style = listOf(typography.display, typography.headline, typography.title)[titleStep],
                    // Smaller as it needs to be, and at the smallest never cut: the page's own name is read whole.
                    maxLines = listOf(2, 4, Int.MAX_VALUE)[titleStep],
                    onTextLayout = { if (it.hasVisualOverflow && titleStep < 2) titleStep++ },
                    wholeWords = true,
                )
                details.originalTitle?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1) }
                // An episode's page is under its show's name: which episode it is comes with it (DETAIL-7).
                if (details.showId != null) details.tagline?.let { Text(it, style = LocalTypography.current.title, maxLines = 3) }
            }
        }
        Column(side, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (details.facts.isNotEmpty()) {
                Text(details.facts.joinToString("  ·  "), style = LocalTypography.current.metadata, color = RefluxColors.contentSecondary, maxLines = 2)
            }
            details.quality?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 2) }
            HeaderActions(app, details, offline, cannotPlay)
        }
    }
}

/** The artwork's share of a phone's screen, and the least and most it takes. */
private const val PHONE_ART_SHARE = 0.38f
private val PHONE_ART_LEAST = 160.dp
private val PHONE_ART_MOST = 420.dp

/** How far up the artwork's faded edge a phone's title starts. */
private val PHONE_TITLE_OVERLAP = 64.dp

/**
 * What a work is about, on a phone: three lines, and touching them opens the rest in place, with its tagline, its genres and who
 * made it. Where there is nothing more to open, what there is is simply shown.
 */
@Composable
private fun PhoneSynopsis(details: DetailsModel, modifier: Modifier = Modifier) {
    val overview = details.overview?.takeIf { it.isNotBlank() }
    val more = listOfNotNull(
        // An episode's is its number and name, which its header already says.
        details.tagline?.takeIf { it.isNotBlank() && details.showId == null },
        details.genres.takeIf { it.isNotEmpty() }?.joinToString("  ·  "),
        credit(details.credits),
    )
    if (overview == null) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            more.forEach { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 2) }
        }
        return
    }
    var open by rememberSaveable(details.card.id.value, "synopsis") { mutableStateOf(false) }
    var cut by remember(overview) { mutableStateOf(false) }
    val opens = cut || more.isNotEmpty()
    Pressable(
        { open = !open },
        modifier.fillMaxWidth().semantics { if (opens) stateDescription = if (open) "Shown in full" else "Shortened" },
        Shapes.small,
        enabled = opens,
        lift = 0f,
        actionLabel = if (open) "Show less" else "Show more",
    ) { _, _ ->
        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                overview,
                color = RefluxColors.contentSecondary,
                maxLines = if (open) Int.MAX_VALUE else PHONE_SYNOPSIS_LINES,
                onTextLayout = { if (!open) cut = it.hasVisualOverflow },
            )
            if (open) {
                more.forEach { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
            } else if (opens) {
                Text("More", style = LocalTypography.current.captionStrong, color = RefluxColors.contentPrimary, modifier = Modifier.clearAndSetSemantics { })
            }
        }
    }
}

/** The lines of a phone's synopsis before it is opened. */
private const val PHONE_SYNOPSIS_LINES = 3

/** Where the main action would be, for a work that cannot be played: what stands in its way, as a line that is read like the rest. */
@Composable
private fun CannotPlay(why: String, modifier: Modifier = Modifier) {
    Row(modifier.semantics(mergeDescendants = true) { }, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Icon(Icon.OFFLINE, Modifier.padding(top = 2.dp), size = 18.dp, tint = RefluxColors.unavailable)
        Text(why, style = LocalTypography.current.body, color = RefluxColors.contentSecondary, maxLines = 4)
    }
}

/** "Directed by …" for movies and episodes, "Created by …" for shows. */
private fun credit(credits: List<CastMember>): String? {
    val directors = credits.filter { it.role == CreditRole.DIRECTOR }.map { it.name }.distinct()
    if (directors.isNotEmpty()) return "Directed by ${directors.take(3).joinToString()}"
    val creators = credits.filter { it.role == CreditRole.CREATOR }.map { it.name }.distinct()
    return if (creators.isNotEmpty()) "Created by ${creators.take(3).joinToString()}" else null
}

/** Marks an episode opened from a link while [strength] is above nothing: a wash and an edge in the focus blue, around the row. */
internal const val LINKED_EPISODE = "linked-episode"

private fun Modifier.linkedMark(strength: () -> Float): Modifier = this
    .semantics { if (strength() > 0f) testTag = LINKED_EPISODE }
    .drawBehind {
        val shown = strength()
        if (shown <= 0f) return@drawBehind
        val reach = 6.dp.toPx()
        val corner = androidx.compose.ui.geometry.CornerRadius(Radius.MEDIUM.dp.toPx())
        val at = Offset(-reach, -reach)
        val size = androidx.compose.ui.geometry.Size(size.width + reach * 2, size.height + reach * 2)
        drawRoundRect(RefluxColors.focused.copy(alpha = 0.16f * shown), at, size, corner)
        drawRoundRect(RefluxColors.focused.copy(alpha = 0.9f * shown), at, size, corner, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
    }

/**
 * [content] where it is [shown]; otherwise its room alone, kept so nothing below it moves while what it says is read again:
 * not drawn, out of focus, out of a screen reader's reach, and not pressed by a finger.
 */
@Composable
private fun HeldWhileRead(shown: Boolean, content: @Composable () -> Unit) {
    if (shown) return content()
    Box(Modifier.clearAndSetSemantics { }.focusProperties { onEnter = { cancelFocusChange() } }.focusGroup()) {
        Box(Modifier.graphicsLayer { alpha = 0f }) { content() }
        Box(Modifier.matchParentSize().absorbsPointer())
    }
}
