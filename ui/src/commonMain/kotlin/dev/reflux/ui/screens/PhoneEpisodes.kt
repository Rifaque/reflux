package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.core.model.Episode
import dev.reflux.ui.components.heading
import dev.reflux.core.offline.DownloadState
import dev.reflux.ui.components.DownloadGlyph
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.IconSwap
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.EpisodeOffline
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.MediaCard
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text

/** "3. Title": the number an episode has in its season, where it has one, and its name. */
internal fun MediaCard.numberedTitle(): String {
    val episode = entry.item as? Episode
    val name = episode?.episodeTitle?.takeIf { it.isNotBlank() }
    val number = episode?.episodeNumber
    return when {
        number != null && name != null -> "$number. $name"
        number != null -> "Episode $number"
        else -> name ?: caption ?: title
    }
}

/** What the marks beside an episode's length say, for a screen reader and for the page: watched, and what is kept of it. */
internal fun episodeStateWords(watched: Boolean, mark: EpisodeOffline?): List<String> = listOfNotNull(
    "Watched".takeIf { watched },
    when (mark?.state) {
        DownloadState.COMPLETED -> "On this device"
        DownloadState.PAUSED -> "Download paused"
        DownloadState.QUEUED, DownloadState.PREPARING, DownloadState.DOWNLOADING -> "Downloading"
        DownloadState.FAILED, DownloadState.UNAVAILABLE -> "Download didn't finish"
        else -> null
    },
)

/** [episodeStateWords] with how far a copy on its way has come, where that is known: "Downloading, 42 percent" (AC-DETAIL-04-3). */
internal fun phoneStateWords(watched: Boolean, mark: EpisodeOffline?): List<String> = episodeStateWords(watched, mark).map { words ->
    val progress = mark?.progress
    if (words == "Downloading" && progress != null) "$words, ${(progress * 100).toInt().coerceIn(0, 100)} percent" else words
}

/**
 * An episode on a phone (DETAIL-04): its picture, with how far it was watched and whether it was, beside it "3. Title" in at most
 * two lines, its length and its date, and a button at the end for the rest (its sheet). Touching the row plays. What the episode is
 * about is not in the list, where it stood between one episode and the next (B-181): it is whole in the sheet. [width] is the room
 * the episode has; on the narrowest phone the words keep [TEXT_ROOM].
 */
@Composable
internal fun PhoneEpisodeItem(
    app: AppState,
    episode: MediaCard,
    mark: EpisodeOffline?,
    width: Dp,
    modifier: Modifier = Modifier,
    entry: FocusRequester? = null,
) {
    val libraryScope = LocalLibraryScope.current
    val watched = app.isWatched(episode.id, episode.watched)
    val states = phoneStateWords(watched, mark)
    val title = episode.numberedTitle()
    val sheets = LocalSheetHost.current
    val openSheet = { sheets?.episode = episode.id.value }
    // The gap keeps a focused row's ring off its button. It is taken from the page's margin, so the text keeps its room.
    Row(modifier.fillMaxWidth().intoTheMargin(RING_ROOM), horizontalArrangement = Arrangement.spacedBy(RING_ROOM), verticalAlignment = Alignment.CenterVertically) {
        Pressable(
            { app.play(episode.id, scope = libraryScope) },
            Modifier.weight(1f).then(if (entry != null) Modifier.focusRequester(entry) else Modifier).semantics {
                if (states.isNotEmpty()) stateDescription = states.joinToString(", ")
            },
            Shapes.medium,
            enabled = !episode.offline,
            lift = 0.15f,
            actionLabel = "Play",
            // A long touch opens what the button at its end does: the episode's sheet.
            onContext = openSheet,
        ) { _, pointed ->
            Row(
                Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.07f else 0f)).padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(PICTURE_GAP),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EpisodeThumbnail(episode, (width * PICTURE_SHARE).coerceIn(PICTURE_LEAST, PICTURE_MOST), watched)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(title, style = LocalTypography.current.bodyStrong, color = if (episode.offline) RefluxColors.contentTertiary else RefluxColors.contentPrimary, maxLines = 2)
                    // One that was begun says how much is left; any other how long it is and when it was first shown.
                    val left = Formatting.remaining(episode.entry.watchState)
                    val facts = listOfNotNull(
                        "Not connected".takeIf { episode.offline },
                        left ?: episode.entry.metadata?.runtimeMinutes?.takeIf { it > 0 }?.let(Formatting::runtime),
                        ((episode.entry.item as? Episode)?.airDate ?: episode.entry.metadata?.releaseDate)?.takeIf { left == null }?.let(Formatting::date),
                    )
                    if (facts.isNotEmpty() || mark?.state != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (facts.isNotEmpty()) Text(facts.joinToString("  ·  "), Modifier.weight(1f, fill = false), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 2)
                            // Named with the row (its state is said there).
                            mark?.state?.let { kept ->
                                // On its way: a ring that moves with the copy, so how far it is can be read without leaving the list.
                                DownloadGlyph(kept, mark.progress, 16.dp, tint = if (kept == DownloadState.COMPLETED) RefluxColors.contentSecondary else RefluxColors.contentPrimary)
                            }
                        }
                    }
                }
            }
        }
        IconButton(Icon.MORE, "More for $title", openSheet, size = MORE)
    }
}

/**
 * Where a page shows a sheet over itself: one at a time. [episode] is the episode whose sheet is open. The page keeps it, not the
 * row that opened it: a row leaves the list when the screen turns or the list moves, and its sheet stays.
 */
internal class SheetHost(episode: MutableState<String?>) {
    var episode by episode
    var content by mutableStateOf<(@Composable () -> Unit)?>(null)
}

internal val LocalSheetHost = staticCompositionLocalOf<SheetHost?> { null }

/** What one episode is about, whole, and what can be done about it, in a sheet: keep it on the device, mark it, and choose between its versions. */
@Composable
internal fun EpisodeSheet(app: AppState, episode: MediaCard, title: String, watched: Boolean, versions: Int?, mark: EpisodeOffline?, onClose: () -> Unit) {
    val libraryScope = LocalLibraryScope.current
    DetailsSheet(app, title, onClose, width = 380.dp, header = { EpisodeSheetHeader(episode, title, watched, mark) }) {
        SheetChoices {
            val overview = episode.entry.metadata?.overview?.takeIf { it.isNotBlank() }
            if (overview != null) Text(overview, Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = LocalTypography.current.body, color = RefluxColors.contentSecondary, maxLines = Int.MAX_VALUE)
            if (mark != null) {
                val kept = phoneStateWords(false, mark).firstOrNull()
                val moving = mark.state == DownloadState.QUEUED || mark.state == DownloadState.PREPARING || mark.state == DownloadState.DOWNLOADING
                // Named by what a touch leads to: the copy there is, or a download.
                SheetAction(if (mark.state == DownloadState.COMPLETED) Icon.DOWNLOADED else if (moving) Icon.DOWNLOADING else if (mark.state == DownloadState.PAUSED) Icon.RESUME else Icon.DOWNLOAD, if (mark.state == DownloadState.COMPLETED || moving) "Manage download" else "Download", kept) {
                    onClose()
                    app.downloadOrManage(episode.id, libraryScope)
                }
            }
            SheetAction(if (watched) Icon.UNWATCHED else Icon.WATCHED, if (watched) "Mark as unwatched" else "Mark as watched", null) {
                onClose()
                app.setWatched(episode.id, !watched)
            }
            if (versions != null) {
                val back = rememberFocusReturn("versions/${episode.id.value}")
                SheetAction(Icon.CHEVRON_RIGHT, "$versions versions", "Choose which one plays") {
                    onClose()
                    back.leaving()
                    app.navigator.open(Destination.Details(episode.id, libraryScope))
                }
            }
        }
    }
}

/** What heads an episode's sheet: its picture, "3. Title", and where it is, how long it is and what is kept of it. */
@Composable
private fun EpisodeSheetHeader(episode: MediaCard, title: String, watched: Boolean, mark: EpisodeOffline?) {
    val item = episode.entry.item as? Episode
    val facts = listOfNotNull(
        item?.let { listOfNotNull("S${it.seasonNumber}", it.episodeNumber?.let { number -> "E$number" }).joinToString(" ") }?.takeIf { it.isNotBlank() },
        Formatting.remaining(episode.entry.watchState) ?: episode.entry.metadata?.runtimeMinutes?.takeIf { it > 0 }?.let(Formatting::runtime),
    ) + phoneStateWords(watched, mark)
    Row(Modifier.fillMaxWidth().padding(bottom = 4.dp).heading().semantics(mergeDescendants = true) { }, horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        EpisodeThumbnail(episode, HEADER_PICTURE)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = LocalTypography.current.title, maxLines = 2)
            if (facts.isNotEmpty()) Text(facts.joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 2)
        }
    }
}

/** The picture heading an episode's sheet. */
private val HEADER_PICTURE = 96.dp

/** One thing a sheet offers: its icon, what it does, and a line more where there is something to say. */
@Composable
internal fun SheetAction(icon: Icon, label: String, detail: String?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Pressable(onClick, modifier.fillMaxWidth().semantics { contentDescription = listOfNotNull(label, detail).joinToString(", ") }, Shapes.medium, lift = 0.15f) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.1f else 0f)).defaultMinSize(minHeight = 56.dp).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconSwap(icon, size = 22.dp)
            Column(Modifier.weight(1f)) {
                Text(label, style = LocalTypography.current.bodyStrong, maxLines = 2)
                if (detail != null) Text(detail, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 2)
            }
        }
    }
}

/** The picture of an episode on a phone: a third of the row, and the least and most it takes. */
private const val PICTURE_SHARE = 0.33f
private val PICTURE_LEAST = 108.dp
private val PICTURE_MOST = 144.dp
private val PICTURE_GAP = 12.dp

/** The button at the row's end: the least a finger needs. */
private val MORE = 48.dp

/** The room a focus ring needs between one part and the next: its gap and line, and a little for the lift. */
private val RING_ROOM = 8.dp

/** A row [by] wider than the room it is given, to the end: the button there rests in the page's margin. */
private fun Modifier.intoTheMargin(by: Dp): Modifier = layout { measurable, constraints ->
    val wide = constraints.maxWidth + by.roundToPx()
    val placeable = measurable.measure(constraints.copy(minWidth = wide, maxWidth = wide))
    layout(constraints.maxWidth, placeable.height) { placeable.place(0, 0) }
}

/** How much of a 360 dp wide phone's row is left for the text: 328 dp of page, less the picture, a gap and the button. */
internal val TEXT_ROOM = 328.dp - PICTURE_LEAST - PICTURE_GAP - MORE
