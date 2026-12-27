package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.IconSwap
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.ProgressRing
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
 * An episode on a phone (DETAIL-04): a 112 dp picture with how far it was watched, beside it "3. Title" in at most two lines
 * and its length, and a button at the end for the rest (its sheet). Touching the row plays. Its description is one line below
 * that opens in place, and stays open when the screen turns. The room left for the text is [TEXT_ROOM] at 360 dp.
 */
@Composable
internal fun PhoneEpisodeItem(
    app: AppState,
    episode: MediaCard,
    versions: Int?,
    mark: EpisodeOffline?,
    modifier: Modifier = Modifier,
    entry: FocusRequester? = null,
) {
    val libraryScope = LocalLibraryScope.current
    var open by rememberSaveable(episode.id.value, "description") { mutableStateOf(false) }
    val watched = app.isWatched(episode.id, episode.watched)
    val states = phoneStateWords(watched, mark)
    val overview = episode.entry.metadata?.overview?.takeIf { it.isNotBlank() }
    val title = episode.numberedTitle()
    val openSheet = episodeSheet(app, episode, title, watched, versions, mark)
    // The gaps keep a focused part's ring off its neighbours: the description beneath the row, the next episode. Beside the button the gap is taken from the page's margin, so the text keeps its room.
    Column(modifier.fillMaxWidth().padding(bottom = RING_ROOM), verticalArrangement = Arrangement.spacedBy(RING_ROOM)) {
        Row(Modifier.fillMaxWidth().intoTheMargin(RING_ROOM), horizontalArrangement = Arrangement.spacedBy(RING_ROOM), verticalAlignment = Alignment.CenterVertically) {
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
            ) { active ->
                Row(
                    Modifier.fillMaxWidth().background(States.layer(if (active) 0.07f else 0f)).padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EpisodeThumbnail(episode, PICTURE)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, style = LocalTypography.current.bodyStrong, color = if (episode.offline) RefluxColors.contentTertiary else RefluxColors.contentPrimary, maxLines = 2)
                        val facts = listOfNotNull(
                            "Not connected".takeIf { episode.offline },
                            Formatting.remaining(episode.entry.watchState) ?: episode.entry.metadata?.runtimeMinutes?.takeIf { it > 0 }?.let(Formatting::runtime),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (facts.isNotEmpty()) Text(facts.joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
                            // Small marks, each named with the row (its state is said there).
                            if (watched) Icon(Icon.CHECK, size = 14.dp, tint = RefluxColors.contentSecondary)
                            mark?.state?.let { kept ->
                                if (kept == DownloadState.QUEUED || kept == DownloadState.PREPARING || kept == DownloadState.DOWNLOADING || kept == DownloadState.PAUSED) {
                                    // On its way: a ring that moves with the copy, so how far it is can be read without leaving the list.
                                    ProgressRing(mark.progress ?: 0f, Modifier.size(14.dp), stroke = 1.5.dp, color = if (kept == DownloadState.PAUSED) RefluxColors.contentTertiary else RefluxColors.contentPrimary)
                                } else {
                                    IconSwap(
                                        if (kept == DownloadState.COMPLETED) Icon.DOWNLOADED else Icon.DOWNLOAD,
                                        size = 14.dp,
                                        tint = if (kept == DownloadState.FAILED || kept == DownloadState.UNAVAILABLE) RefluxColors.unavailable else RefluxColors.contentSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Box(Modifier.size(MORE), contentAlignment = Alignment.Center) {
                IconButton(Icon.MORE, "More for $title", openSheet, size = MORE)
            }
        }
        if (overview != null) {
            // One line; touching it opens the rest where it is.
            Pressable(
                { open = !open },
                Modifier.fillMaxWidth().semantics { stateDescription = if (open) "Shown in full" else "Shortened"; contentDescription = "Description of $title" },
                Shapes.small,
                lift = 0f,
                actionLabel = if (open) "Show less" else "Show the whole description",
            ) { _ ->
                Box(Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).padding(vertical = 4.dp), contentAlignment = Alignment.CenterStart) {
                    Text(overview, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = if (open) Int.MAX_VALUE else 1)
                }
            }
        }
    }
}

/**
 * The sheet of an episode: its opener is returned, and while it is open it is shown by the page, over everything, not as part
 * of the row that opened it (a row in a list would put it wherever the row is). [described] puts the whole description in it.
 */
@Composable
internal fun episodeSheet(app: AppState, episode: MediaCard, title: String, watched: Boolean, versions: Int?, mark: EpisodeOffline?, described: Boolean = false): () -> Unit {
    var sheet by rememberSaveable(episode.id.value) { mutableStateOf(false) }
    val host = LocalSheetHost.current
    val latest = rememberUpdatedState(SheetFacts(watched, versions, mark))
    if (sheet && host == null) EpisodeSheet(app, episode, title, watched, versions, mark, described) { sheet = false }
    if (host != null) {
        DisposableEffect(sheet, host) {
            if (!sheet) return@DisposableEffect onDispose { }
            val content: @Composable () -> Unit = {
                val facts = latest.value
                EpisodeSheet(app, episode, title, facts.watched, facts.versions, facts.mark, described) { sheet = false }
            }
            host.content = content
            onDispose { if (host.content === content) host.content = null }
        }
    }
    return { sheet = true }
}

/** What the open sheet of an episode says, as it is now. */
private class SheetFacts(val watched: Boolean, val versions: Int?, val mark: EpisodeOffline?)

/** Where a page shows the sheet of the episode that opened one: one at a time, over the page. */
internal class SheetHost {
    var content by mutableStateOf<(@Composable () -> Unit)?>(null)
}

internal val LocalSheetHost = staticCompositionLocalOf<SheetHost?> { null }

/** What can be done about one episode, in a sheet: keep it on the device, mark it, and choose between its versions. */
@Composable
private fun EpisodeSheet(app: AppState, episode: MediaCard, title: String, watched: Boolean, versions: Int?, mark: EpisodeOffline?, described: Boolean, onClose: () -> Unit) {
    val libraryScope = LocalLibraryScope.current
    DetailsSheet(app, title, onClose, width = 380.dp, header = { EpisodeSheetHeader(episode, title, watched, mark) }) {
        SheetChoices {
            val overview = episode.entry.metadata?.overview?.takeIf { it.isNotBlank() }
            if (described && overview != null) Text(overview, Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = LocalTypography.current.body, color = RefluxColors.contentSecondary, maxLines = 14)
            if (mark != null) {
                val kept = phoneStateWords(false, mark).firstOrNull()
                SheetAction(if (mark.state == DownloadState.COMPLETED) Icon.DOWNLOADED else Icon.DOWNLOAD, "Download", kept) {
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
internal fun SheetAction(icon: Icon, label: String, detail: String?, onClick: () -> Unit) {
    Pressable(onClick, Modifier.fillMaxWidth().semantics { contentDescription = listOfNotNull(label, detail).joinToString(", ") }, Shapes.medium, lift = 0.15f) { active ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (active) 0.1f else 0f)).defaultMinSize(minHeight = 56.dp).padding(horizontal = 12.dp, vertical = 8.dp),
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

/** The picture of an episode on a phone: about 112 dp wide. */
private val PICTURE = 112.dp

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
internal val TEXT_ROOM = 328.dp - PICTURE - 8.dp - MORE
