@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.design.FormFactor
import dev.reflux.design.StateLayers
import dev.reflux.ui.components.ArtworkImage
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.TitlePlaceholder
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.takesFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.SeasonModel
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

/** How many episodes of a season were seen, with what the viewer has just marked counted. */
internal fun AppState.seen(season: SeasonModel): Int = season.episodes.count { isWatched(it.id, it.watched) }

/** "10 episodes" or "10 episodes · 4 seen": what a season holds and how far the viewer is in it. */
internal fun seasonCount(episodes: Int, seen: Int): String =
    (if (episodes == 1) "1 episode" else "$episodes episodes") + if (seen > 0) " · $seen seen" else ""

/** What a season is called, with its own name where it has one: "Season 1: The First Season". */
internal fun SeasonModel.heading(): String = season.title + (name?.let { ": $it" }.orEmpty())

/** What is said of a season as one thing: its name, how many episodes, how many seen. */
private fun SeasonModel.spoken(seen: Int): String = heading() + ", " + seasonCount(episodes.size, seen).replace(" · ", ", ")

/** A phone's way to change the season: one button with the season shown, how many episodes it has and how many were seen. */
@Composable
internal fun SeasonButton(season: SeasonModel, seen: Int, onClick: () -> Unit, modifier: Modifier = Modifier, onActions: (() -> Unit)? = null) {
    if (onActions == null) {
        SeasonChoice(season, seen, onClick, modifier)
        return
    }
    // The season's own actions beside the choice of it, at a finger's size; a long touch on the choice opens them too.
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        SeasonChoice(season, seen, onClick, Modifier.weight(1f), onActions)
        dev.reflux.ui.components.IconButton(dev.reflux.ui.components.Icon.MORE, "More for ${season.heading()}", onActions, size = 48.dp)
    }
}

@Composable
private fun SeasonChoice(season: SeasonModel, seen: Int, onClick: () -> Unit, modifier: Modifier, onActions: (() -> Unit)? = null) {
    Pressable(
        onClick,
        modifier.fillMaxWidth().semantics { contentDescription = season.spoken(seen) + ". Choose a season" },
        Shapes.medium,
        lift = 0.15f,
        actionLabel = "Choose a season",
        onContext = onActions,
    ) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.1f else StateLayers.SELECTED)).defaultMinSize(minHeight = 56.dp).padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(season.heading(), style = LocalTypography.current.bodyStrong, maxLines = 2)
                Text(seasonCount(season.episodes.size, seen), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1)
            }
            Icon(Icon.CHEVRON_DOWN, size = 20.dp, tint = RefluxColors.contentSecondary)
        }
    }
}

/**
 * The seasons of a show as a row, each with how many episodes it has, for a window with room: the one chosen is kept in view,
 * and where focus moves with directions, resting on a season is [onPreview] (the page follows after a short pause); [onLeave] is
 * focus leaving the row, which ends a pause that was not finished.
 */
@Composable
internal fun SeasonTabs(
    seasons: List<SeasonModel>,
    selected: Int,
    onChoose: (Int) -> Unit,
    onPreview: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onLeave: () -> Unit = {},
    /** A season's own actions (a right-click, a long touch, a controller's X or a remote's Menu on its tab); null where it has none. */
    onActions: ((Int) -> Unit)? = null,
) {
    val layout = LocalLayout.current
    val places = remember(seasons.size) { List(seasons.size) { FocusRequester() } }
    val scroll = rememberScrollState()
    val margin = with(LocalDensity.current) { layout.safeMarginDp.dp.roundToPx() }
    // Where each tab stands along the row, with the row's margin on both sides. The row is moved to the chosen one itself: a request to be brought into view is answered
    // by the page as well, which then opened a few pixels below its top (B-232).
    val spans = remember(seasons.size) { mutableStateMapOf<Int, IntRange>() }
    LaunchedEffect(selected, spans) {
        val (span, width) = snapshotFlow { spans[selected] to scroll.viewportSize }.first { (span, width) -> span != null && width > 0 }
        if (span!!.first < scroll.value) scroll.animateScrollTo(span.first) else if (span.last > scroll.value + width) scroll.animateScrollTo(span.last - width)
    }
    // Focus coming into the row from above or below lands on the season that is chosen, not on whichever is nearest: a
    // season resting under focus is followed by the page, so landing on a neighbour would change the season on the way down.
    Row(
        modifier.focusProperties { enter = { places.getOrNull(selected) ?: FocusRequester.Default } }
            // Focus passing on to something else, such as the season's action beside the row, leaves the season as it was.
            .onFocusChanged { if (!it.hasFocus) onLeave() }.focusGroup()
            .horizontalScroll(scroll).padding(horizontal = layout.safeMarginDp.dp, vertical = 6.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        seasons.forEachIndexed { index, season ->
            val here = index == selected
            Pressable(
                { onChoose(index) },
                Modifier.onPlaced { val x = it.positionInParent().x.roundToInt(); spans[index] = x..x + it.size.width + 2 * margin }.focusRequester(places[index]).onFocusChanged { if (it.isFocused) onPreview(index) },
                CircleShape,
                lift = 0f,
                role = Role.Tab,
                onContext = onActions?.let { { it(index) } },
            ) { active, pointed ->
                Row(
                    Modifier.background(States.layer(if (here) StateLayers.SELECTED else if (pointed) StateLayers.HOVER else 0f))
                        .defaultMinSize(minHeight = 36.dp).padding(horizontal = 16.dp)
                        // Said as one thing, selected, with its count (merged into the tab's own node).
                        .semantics { this.selected = here; contentDescription = season.heading() + ", " + seasonCount(season.episodes.size, 0) },
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(season.season.title, style = LocalTypography.current.bodyStrong, color = if (here || active) RefluxColors.contentPrimary else RefluxColors.contentSecondary, maxLines = 1)
                    Text(season.episodes.size.toString(), Modifier.clearAndSetSemantics { }, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
                }
            }
        }
    }
}

/** All the seasons, each with its picture, how many episodes it has and how many were seen, to choose one from. */
@Composable
internal fun SeasonSheet(app: AppState, seasons: List<SeasonModel>, selected: Int, onChoose: (Int) -> Unit, onClose: () -> Unit) {
    DetailsSheet(app, "Seasons", onClose) {
        val list = rememberLazyListState(initialFirstVisibleItemIndex = (selected - 2).coerceAtLeast(0))
        LazyColumn(Modifier.weight(1f, fill = false).selectableGroup(), state = list, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            itemsIndexed(seasons, key = { _, season -> season.season.id.value }) { index, season ->
                val here = index == selected
                val seen = app.seen(season)
                Pressable(
                    { onChoose(index); onClose() },
                    (if (here) Modifier.takesFocus() else Modifier).fillMaxWidth().semantics {
                        this.selected = here
                        role = Role.RadioButton
                        contentDescription = season.spoken(seen)
                    },
                    Shapes.medium,
                    lift = 0.15f,
                ) { _, pointed ->
                    Row(
                        Modifier.fillMaxWidth().background(States.layer(if (here) StateLayers.SELECTED else if (pointed) StateLayers.HOVER else 0f)).defaultMinSize(minHeight = 64.dp).padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.width(40.dp).aspectRatio(2f / 3f).clip(Shapes.small).clearAndSetSemantics { }) {
                            ArtworkImage(season.poster, 40.dp, Modifier.fillMaxSize()) { TitlePlaceholder(season.season.title, null) }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(season.heading(), style = LocalTypography.current.bodyStrong, maxLines = 2)
                            Text(seasonCount(season.episodes.size, seen), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1)
                        }
                        if (here) dev.reflux.ui.components.ConfirmCheck(size = 18.dp, animate = false)
                    }
                }
            }
        }
    }
}

/**
 * What can be done about a whole season (DETAIL-01): mark every episode of it watched, or unwatched. A season partly seen offers
 * both, each saying how many episodes it changes; the notice that follows can put each episode back as it was.
 */
@Composable
internal fun SeasonActionsSheet(app: AppState, season: SeasonModel, onClose: () -> Unit) {
    val total = season.episodes.size
    val seen = app.seen(season)
    DetailsSheet(app, season.heading(), onClose, width = 340.dp, header = { SeasonSheetHeader(season, seen) }) {
        SheetChoices {
            if (seen < total) {
                SheetAction(dev.reflux.ui.components.Icon.WATCHED, "Mark season as watched", if (seen == 0) everyEpisode(total) else "The ${total - seen} not yet seen") {
                    onClose()
                    app.setWatched(season.season.id, true)
                }
            }
            if (seen > 0) {
                SheetAction(dev.reflux.ui.components.Icon.UNWATCHED, "Mark season as unwatched", if (seen == total) everyEpisode(total) else "The $seen already seen") {
                    onClose()
                    app.setWatched(season.season.id, false)
                }
            }
        }
    }
}

private fun everyEpisode(total: Int): String = if (total == 1) "Its 1 episode" else "All $total episodes"

/** What heads a season's sheet: its picture, its name, and how far the viewer is in it. */
@Composable
private fun SeasonSheetHeader(season: SeasonModel, seen: Int) {
    Row(Modifier.fillMaxWidth().padding(bottom = 4.dp).heading().semantics(mergeDescendants = true) { }, horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(48.dp).aspectRatio(2f / 3f).clip(Shapes.small)) {
            ArtworkImage(season.poster, 48.dp, Modifier.fillMaxSize()) { TitlePlaceholder(season.season.title, null) }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(season.heading(), style = LocalTypography.current.title, maxLines = 2)
            Text(seasonCount(season.episodes.size, seen), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1)
        }
    }
}

/** Where a season was left: the episode that was first in view (or had focus), and how far above the top of the list it was. */
internal class SeasonPlace(val episode: String, val offset: Int)

/**
 * Each season keeps its place while the page is open: going to another season and back returns to the same episode, where it
 * was. Kept across a turn of the screen.
 */
internal class SeasonPlaces(saved: List<String> = emptyList()) {
    private val places = mutableMapOf<String, SeasonPlace>()

    init {
        saved.forEach { line ->
            val parts = line.split('\u0000')
            if (parts.size == 3) parts[2].toIntOrNull()?.let { places[parts[0]] = SeasonPlace(parts[1], it) }
        }
    }

    operator fun get(season: String): SeasonPlace? = places[season]

    fun keep(season: String, place: SeasonPlace?) {
        if (place == null) places.remove(season) else places[season] = place
    }

    fun encode(): List<String> = places.map { (season, place) -> listOf(season, place.episode, place.offset).joinToString("\u0000") }

    companion object {
        val Saver = androidx.compose.runtime.saveable.listSaver<SeasonPlaces, String>(save = { it.encode() }, restore = { SeasonPlaces(it) })
    }
}

/** How long a season rests under a remote's focus before the page follows it: long enough to pass over several with a held press. */
internal const val SEASON_FOLLOWS_MS = 450L
