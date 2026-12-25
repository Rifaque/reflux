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
import dev.reflux.ui.state.ArtworkChoice
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.DetailsModel
import dev.reflux.ui.state.Formatting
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
import androidx.compose.ui.focus.onFocusChanged

/**
 * An episode on a wide window or a television (DETAIL-7): a large still, then its season, number and name, one quiet line of
 * what is known of it, and its description, all one thing to press. Beside its words, never in a lane of their own at
 * the window's edge, are the way to its versions when it has several and its download mark where episodes can be kept.
 * [width] is the room the episode has in the list; [room] keeps the versions' place beside every episode of the season,
 * and [keeps] the mark's, so they line up. On a phone the episode has a row of its own (DETAIL-04).
 */
@Composable
internal fun EpisodeItem(
    app: AppState,
    episode: MediaCard,
    versions: Int?,
    room: Boolean,
    mark: EpisodeOffline?,
    keeps: Boolean,
    width: Dp,
    modifier: Modifier = Modifier,
    /** What is said of the episode Play would play, "Up next" or "Continue"; null for every other. */
    next: String? = null,
    /** Where a step down from the seasons arrives, when this is the episode it leads to. */
    entry: FocusRequester? = null,
    /** Focus is now on this episode (or something beside it), so the page can bring the viewer back to it. */
    onFocused: () -> Unit = {},
) {
    val libraryScope = LocalLibraryScope.current
    val modifier = modifier.onFocusChanged { if (it.hasFocus) onFocused() }
    val layout = LocalLayout.current
    // A phone has a row of its own (DETAIL-04): its picture and title, a description that opens, and a button for the rest.
    if (layout.formFactor == FormFactor.PHONE) return PhoneEpisodeItem(app, episode, versions, mark, modifier, entry)
    val gap = if (layout.formFactor == FormFactor.TV) 24.dp else 12.dp
    // What a long press or a right-click opens has a button too (AC-UX-25-3). A remote and a controller have a key for it.
    val more = layout.formFactor != FormFactor.TV
    val beside = (if (room) VersionsWidth + gap else 0.dp) + (if (keeps) MarkWidth + gap else 0.dp) + (if (more) MarkWidth + gap else 0.dp)
    val still = (width * STILL_SHARE).coerceIn(STILL_LEAST, STILL_MOST)
    // The words keep a measure that is read with ease, however wide the window.
    val words = (width - beside - still - ROW_PADDING * 2 - ROW_GAP).coerceAtMost(EPISODE_MEASURE * LocalDensity.current.fontScale.coerceAtLeast(1f))
    val title = episode.caption ?: episode.title
    // A long touch, a right-click, a controller's X or a remote's Menu, or the button: the episode's sheet, with its description in full.
    val sheet = episodeSheet(app, episode, title, app.isWatched(episode.id, episode.watched), versions, mark, described = true)
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
        EpisodeRow(app, episode, mark, next, still, words, sheet, Modifier.then(if (entry != null) Modifier.focusRequester(entry) else Modifier))
        if (room) {
            Box(Modifier.width(VersionsWidth), contentAlignment = Alignment.CenterStart) {
                if (versions != null) {
                    // Back from the episode's page comes back here, not to the top of the show's.
                    val back = rememberFocusReturn("versions/${episode.id.value}")
                    Button("$versions versions", { back.leaving(); app.navigator.open(Destination.Details(episode.id, libraryScope)) }, back.modifier, style = ButtonStyle.QUIET)
                }
            }
        }
        if (keeps) Box(Modifier.width(MarkWidth), contentAlignment = Alignment.Center) { mark?.let { EpisodeDownload(app, episode, it) } }
        if (more) Box(Modifier.width(MarkWidth), contentAlignment = Alignment.Center) { IconButton(Icon.MORE, "More for $title", sheet, size = 48.dp) }
    }
}

/** The still's share of an episode's width, and the least and most it takes. */
private const val STILL_SHARE = 0.32f
private val STILL_LEAST = 160.dp
private val STILL_MOST = 320.dp

/** How wide an episode's words are at most: about eighty characters of a description. */
private val EPISODE_MEASURE = 640.dp

private val ROW_PADDING = 8.dp
private val ROW_GAP = 20.dp

private val VersionsWidth = 120.dp

/** The room a download mark takes beside an episode, focused or not. */
private val MarkWidth = 56.dp

/**
 * Whether an episode is kept, on its way, or can be: one control that keeps it, or, once there is a copy, opens it and what
 * can be done about it. Progress is a thin ring that moves only with the download.
 */
@Composable
private fun EpisodeDownload(app: AppState, episode: MediaCard, mark: EpisodeOffline) {
    val libraryScope = LocalLibraryScope.current
    val requester = remember { FocusRequester() }
    val entry = LocalFocusEntry.current
    val name = episode.caption ?: episode.title
    val state = mark.state
    val busy = state == DownloadState.QUEUED || state == DownloadState.PREPARING || state == DownloadState.DOWNLOADING || state == DownloadState.PAUSED
    val stopped = state == DownloadState.FAILED || state == DownloadState.UNAVAILABLE
    val description = when {
        state == DownloadState.COMPLETED -> "$name is on this device"
        state == DownloadState.PAUSED -> "Download of $name paused"
        busy -> "Downloading $name"
        stopped -> "Download of $name didn't finish"
        else -> "Download $name"
    }
    val target = maxOf(40f, minOf(LocalLayout.current.minTargetDp, 56f)).dp
    Pressable(
        // One tap keeps the episode; the sheet, which takes focus and gives it back here, opens for a copy to look after.
        { app.downloadOrManage(episode.id, libraryScope) { entry?.afterPanel = requester } },
        Modifier.focusRequester(requester).semantics { contentDescription = description },
        CircleShape,
        lift = 0.8f,
    ) { active ->
        Box(
            Modifier.size(target).background(States.layer((if (state == DownloadState.COMPLETED) 0.18f else 0f) + (if (active) 0.14f else 0f))),
            contentAlignment = Alignment.Center,
        ) {
            if (busy) ProgressRing(mark.progress ?: 0f, Modifier.size(target * 0.74f), color = if (state == DownloadState.PAUSED) RefluxColors.contentTertiary else RefluxColors.contentPrimary)
            IconSwap(
                if (state == DownloadState.COMPLETED) Icon.DOWNLOADED else Icon.DOWNLOAD,
                size = target * if (busy) 0.36f else 0.46f,
                tint = when {
                    stopped -> RefluxColors.unavailable
                    state == null -> RefluxColors.contentSecondary
                    else -> RefluxColors.contentPrimary
                },
            )
        }
    }
}

/**
 * Keeping every episode of a season: "Download season", or "Season on this device" once all of it is, with how
 * much of it is kept beside it. One tap keeps what of it is not kept yet; once it is all kept or on its way, it opens the season's copies.
 */
@Composable
internal fun SeasonDownload(app: AppState, seasonId: MediaId, status: OfflineStatus, modifier: Modifier = Modifier) {
    val libraryScope = LocalLibraryScope.current
    val requester = remember { FocusRequester() }
    val entry = LocalFocusEntry.current
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        status.label?.takeUnless { status.downloaded }?.let {
            Text(it, style = LocalTypography.current.caption, color = if (status.failed) RefluxColors.unavailable else RefluxColors.contentSecondary, maxLines = 1)
        }
        status.progress?.let { ProgressBar(it, Modifier.width(72.dp)) }
        Button(
            if (status.downloaded) "Season on this device" else "Download season",
            { app.downloadOrManage(seasonId, libraryScope) { entry?.afterPanel = requester } },
            Modifier.focusRequester(requester),
            icon = if (status.downloaded) Icon.DOWNLOADED else Icon.DOWNLOAD,
            style = ButtonStyle.QUIET,
        )
    }
}

@Composable
private fun EpisodeRow(app: AppState, episode: MediaCard, mark: EpisodeOffline?, next: String?, still: Dp, words: Dp, sheet: () -> Unit, modifier: Modifier = Modifier) {
    val libraryScope = LocalLibraryScope.current
    val television = LocalLayout.current.formFactor == FormFactor.TV
    val type = LocalTypography.current
    // Watched, and what is kept of it, said as one state with the row (DETAIL-06-1), counting what was just marked.
    val watched = app.isWatched(episode.id, episode.watched)
    val states = episodeStateWords(watched, mark)
    val title = episode.caption ?: episode.title
    Pressable(
        { app.play(episode.id, scope = libraryScope) },
        modifier.semantics { if (states.isNotEmpty()) stateDescription = states.joinToString(", ") },
        Shapes.medium,
        enabled = !episode.offline,
        lift = 0.15f,
        actionLabel = "Play",
        onContext = sheet,
    ) { active ->
        Row(
            // The episode Play would play is lifted a little out of the list, so it is found at a glance (AC-DETAIL-7-3).
            Modifier.background(States.layer((if (next != null) 0.05f else 0f) + (if (active) 0.07f else 0f))).padding(ROW_PADDING),
            horizontalArrangement = Arrangement.spacedBy(ROW_GAP),
        ) {
            EpisodeThumbnail(episode, still)
            Column(Modifier.width(words), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = type.title, color = if (episode.offline) RefluxColors.contentTertiary else RefluxColors.contentPrimary, maxLines = 2)
                val facts = listOfNotNull(
                    "Not connected".takeIf { episode.offline },
                    Formatting.remaining(episode.entry.watchState) ?: episode.entry.metadata?.runtimeMinutes?.takeIf { it > 0 }?.let(Formatting::runtime),
                    ((episode.entry.item as? Episode)?.airDate ?: episode.entry.metadata?.releaseDate)?.let(Formatting::date),
                    "Watched".takeIf { watched },
                )
                if (next != null || facts.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                        next?.let { Text(it, style = type.captionStrong, maxLines = 1) }
                        if (watched) Icon(Icon.CHECK, size = 14.dp, tint = RefluxColors.contentSecondary)
                        if (facts.isNotEmpty()) Text(facts.joinToString("  ·  "), style = type.metadata, color = RefluxColors.contentTertiary, maxLines = 2)
                    }
                }
                episode.entry.metadata?.overview?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = type.body, color = RefluxColors.contentSecondary, maxLines = if (television) 4 else 3)
                }
            }
        }
    }
}

/** An episode's picture, 16:9 and [width] wide, with how far it was watched on it. */
@Composable
internal fun EpisodeThumbnail(episode: MediaCard, width: Dp) {
    val thumbnail = Shapes.small
    Box(Modifier.width(width).aspectRatio(16f / 9f).clip(thumbnail)) {
        ArtworkImage(episode.wide, width, Modifier.fillMaxSize()) { EpisodePlaceholder(episode) }
        episode.progress?.let {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.6f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.55f))))
            ProgressBar(it, Modifier.align(Alignment.BottomCenter).padding(6.dp))
        }
        Box(Modifier.matchParentSize().border(1.dp, States.layer(0.07f), thumbnail))
    }
}

@Composable
private fun EpisodePlaceholder(episode: MediaCard) {
    val (light, dark) = titleTones(episode.title)
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(light, dark))), contentAlignment = Alignment.Center) {
        Icon(Icon.PLAY, size = 22.dp, tint = States.layer(0.7f))
    }
}

/**
 * What heads a season's episodes on a wide window (DETAIL-7): when it began, how many episodes it has and how many were
 * seen, with a line of that progress, and what the season is about where the source says. Read, not chosen.
 */
@Composable
internal fun SeasonLine(season: SeasonModel, seen: Int, modifier: Modifier = Modifier) {
    val type = LocalTypography.current
    val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    // The tabs already say how many episodes there are: with nothing more to say, the list starts straight away.
    if (season.name == null && season.overview == null && season.aired == null && seen == 0) return
    Column(modifier.semantics(mergeDescendants = true) { }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        season.name?.let { Text(it, style = type.bodyStrong, maxLines = 2) }
        val facts = listOfNotNull(
            season.aired?.year?.toString(),
            seasonCount(season.episodes.size, seen).takeIf { season.episodes.isNotEmpty() },
        )
        if (facts.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                Text(facts.joinToString("  ·  "), style = type.metadata, color = RefluxColors.contentSecondary, maxLines = 2)
                if (seen in 1 until season.episodes.size) ProgressBar(seen.toFloat() / season.episodes.size, Modifier.width(120.dp).clearAndSetSemantics { })
            }
        }
        season.overview?.let { Text(it, Modifier.widthIn(max = EPISODE_MEASURE * scale), style = type.body, color = RefluxColors.contentSecondary, maxLines = 2) }
    }
}

/**
 * A season's own name, when it began, and what it is about, beside its poster: read, not chosen, so nothing in
 * it takes focus and a remote goes from the tabs straight to the episodes.
 */
@Composable
internal fun SeasonAbout(season: SeasonModel, modifier: Modifier = Modifier) {
    val television = LocalLayout.current.formFactor == FormFactor.TV
    Row(modifier.fillMaxWidth().semantics(mergeDescendants = true) { }, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
        val shape = Shapes.small
        val width = if (television) 64.dp else 76.dp
        Box(Modifier.width(width).aspectRatio(2f / 3f).clip(shape).clearAndSetSemantics { }) {
            ArtworkImage(season.poster, width, Modifier.fillMaxSize()) { TitlePlaceholder(season.season.title, null) }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            season.name?.let { Text(it, style = LocalTypography.current.bodyStrong, maxLines = 2) }
            val facts = listOfNotNull(
                season.aired?.year?.toString(),
                season.episodes.size.takeIf { it > 0 }?.let { if (it == 1) "1 episode" else "$it episodes" },
            )
            if (facts.isNotEmpty()) Text(facts.joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
            season.overview?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = if (television) 2 else 3) }
        }
    }
}
