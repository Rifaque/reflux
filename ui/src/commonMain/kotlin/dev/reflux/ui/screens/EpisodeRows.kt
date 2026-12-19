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
 * An episode and, beside it, the way to its versions when it has several ("2 versions", its own page) and its
 * download mark where episodes of the show can be kept: where a remote reaches them with a step to the right
 * and their focus stays clear of the episode's own. On a phone the mark is at the row's end and the versions
 * beneath it. [room] keeps the versions' place beside every row of the season, and [keeps] the mark's, so the
 * rows line up.
 */
@Composable
internal fun EpisodeItem(
    app: AppState,
    episode: MediaCard,
    versions: Int?,
    room: Boolean,
    mark: EpisodeOffline?,
    keeps: Boolean,
    modifier: Modifier = Modifier,
    /** Where a step down from the seasons arrives, when this is the episode it leads to. */
    entry: FocusRequester? = null,
    /** Focus is now on this episode (or something beside it), so the page can bring the viewer back to it. */
    onFocused: () -> Unit = {},
) {
    val libraryScope = LocalLibraryScope.current
    val modifier = modifier.onFocusChanged { if (it.hasFocus) onFocused() }
    val row = if (entry != null) Modifier.focusRequester(entry) else Modifier
    val choice: @Composable () -> Unit = {
        if (versions != null) {
            // Back from the episode's page comes back here, not to the top of the show's.
            val back = rememberFocusReturn("versions/${episode.id.value}")
            Button("$versions versions", { back.leaving(); app.navigator.open(Destination.Details(episode.id, libraryScope)) }, back.modifier, style = ButtonStyle.QUIET)
        }
    }
    val download: @Composable () -> Unit = { Box(Modifier.width(MarkWidth), contentAlignment = Alignment.Center) { mark?.let { EpisodeDownload(app, episode, it) } } }
    when {
        // A phone has a row of its own (DETAIL-04): its picture and title, a description that opens, and a button for the rest.
        LocalLayout.current.formFactor == FormFactor.PHONE -> PhoneEpisodeItem(app, episode, versions, mark, modifier, entry)
        !room && !keeps -> EpisodeRow(app, episode, mark, modifier.widthIn(max = 980.dp).then(row))
        // A focused control grows; on a television the gap leaves its ring clear of the row beside it.
        else -> Row(
            modifier.widthIn(max = episodeRowWidth(room, keeps)).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (LocalLayout.current.formFactor == FormFactor.TV) 24.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EpisodeRow(app, episode, mark, Modifier.weight(1f).then(row))
            if (room) Box(Modifier.width(160.dp), contentAlignment = Alignment.CenterStart) { choice() }
            if (keeps) download()
        }
    }
}

/** The room a download mark takes beside an episode, focused or not. */
private val MarkWidth = 56.dp

/** How wide an episode's line is at most, with what is beside it. */
internal fun episodeRowWidth(room: Boolean, keeps: Boolean): Dp = 980.dp + (if (room) 184.dp else 0.dp) + (if (keeps) MarkWidth + 24.dp else 0.dp)

/**
 * Whether an episode is kept, on its way, or can be: one control that opens what Reflux would keep of it, or
 * the copy there is and what can be done about it. Progress is a thin ring that moves only with the download.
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
        {
            // The sheet takes focus; when it closes, focus comes back here.
            entry?.afterPanel = requester
            app.reviewDownload(episode.id, libraryScope)
        },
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
 * much of it is kept beside it. It opens what Reflux would keep and the season's copies, for the user to confirm.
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
            {
                entry?.afterPanel = requester
                app.reviewDownload(seasonId, libraryScope)
            },
            Modifier.focusRequester(requester),
            icon = if (status.downloaded) Icon.DOWNLOADED else Icon.DOWNLOAD,
            style = ButtonStyle.QUIET,
        )
    }
}

@Composable
private fun EpisodeRow(app: AppState, episode: MediaCard, mark: EpisodeOffline?, modifier: Modifier = Modifier) {
    val libraryScope = LocalLibraryScope.current
    val shape = Shapes.medium
    // Watched, and what is kept of it, said as one state with the row (DETAIL-06-1), counting what was just marked.
    val watched = app.isWatched(episode.id, episode.watched)
    val states = episodeStateWords(watched, mark)
    Pressable(
        { app.play(episode.id, scope = libraryScope) },
        modifier.fillMaxWidth().semantics { if (states.isNotEmpty()) stateDescription = states.joinToString(", ") },
        shape,
        enabled = !episode.offline,
        lift = 0.15f,
        actionLabel = "Play",
    ) { active ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (active) 0.07f else 0f)).padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EpisodeThumbnail(episode, 176.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // Up to three lines: beside its picture on a phone, one line keeps only the number, and episodes are
                // told apart by name.
                Text(episode.caption ?: episode.title, style = LocalTypography.current.bodyStrong, color = if (episode.offline) RefluxColors.contentTertiary else RefluxColors.contentPrimary, maxLines = 3)
                val facts = listOfNotNull(
                    "Not connected".takeIf { episode.offline },
                    Formatting.remaining(episode.entry.watchState) ?: episode.entry.metadata?.runtimeMinutes?.takeIf { it > 0 }?.let(Formatting::runtime),
                    ((episode.entry.item as? Episode)?.airDate ?: episode.entry.metadata?.releaseDate)?.let(Formatting::date),
                )
                if (facts.isNotEmpty()) Text(facts.joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
                episode.entry.metadata?.overview?.takeIf { it.isNotBlank() }?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 2) }
            }
            if (watched) Icon(Icon.CHECK, Modifier.padding(end = 10.dp), size = 18.dp, tint = RefluxColors.contentSecondary)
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
