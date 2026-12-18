package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.core.metadata.CreditRole
import dev.reflux.ui.components.heading
import dev.reflux.ui.state.DetailsModel
import dev.reflux.ui.state.SeasonModel
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text

/** Tags the room beside a show's episodes (DETAIL-06), for the tests that look at it. */
internal const val SEASON_SIDE_ROOM = "season-side-room"

/** The window width from which a show's episodes have a room beside them (AC-DETAIL-06-2); narrower, the season's words stay above the episodes. */
internal val SIDE_ROOM_FROM = 1280.dp

/** How wide the room is, and the gap between it and the episodes. */
internal val SIDE_ROOM_WIDTH = 320.dp
internal val SIDE_ROOM_GAP = 32.dp

/** The least width the episodes keep beside the room: with less, the room is left out and the season's words stay above them (AC-DETAIL-06-3). */
private val EPISODES_LEAST = 560.dp

/**
 * Whether a show's page has the room beside its episodes: a window at least [SIDE_ROOM_FROM] wide, not a phone, and the episodes
 * keep [EPISODES_LEAST] after the room is taken, so the room never pushes them narrower than they read.
 */
internal fun hasSideRoom(window: Dp, content: Dp, phone: Boolean): Boolean =
    !phone && window >= SIDE_ROOM_FROM && content - SIDE_ROOM_WIDTH - SIDE_ROOM_GAP >= EPISODES_LEAST

/**
 * What the room holds (DETAIL-06): the season shown, what it is and how far the viewer is in it, then what is known of the show.
 * It is read, not acted on: nothing in it takes focus (AC-DETAIL-06-4), so a remote goes between the tabs and the episodes as it
 * does without it. Its text is bounded, so it never grows past the episodes it stands beside; it is no advertising and offers no
 * related works (those are the row below, by DETAIL-02's rules).
 */
@Composable
internal fun SeasonSideRoom(season: SeasonModel, seen: Int, details: DetailsModel, list: LazyListState, modifier: Modifier = Modifier) {
    val type = LocalTypography.current
    // The room stays beside the episodes as the page scrolls; the wheel, a drag or a key over it moves the page, not nothing.
    val scrolling = rememberScrollableState { delta -> list.dispatchRawDelta(-delta); delta }
    Column(
        modifier.width(SIDE_ROOM_WIDTH).heightIn(max = 520.dp).scrollable(scrolling, Orientation.Vertical)
            .background(States.layer(0.05f), Shapes.medium).padding(16.dp)
            .semantics(mergeDescendants = true) { testTag = SEASON_SIDE_ROOM },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(season.heading(), Modifier.heading(), style = type.bodyStrong, maxLines = 3)
        val counted = listOfNotNull(season.aired?.year?.toString(), seasonCount(season.episodes.size, seen).takeIf { season.episodes.isNotEmpty() })
        if (counted.isNotEmpty()) Text(counted.joinToString("  ·  "), style = type.caption, color = RefluxColors.contentTertiary, maxLines = 2)
        // The season's own words, else the show's.
        (season.overview ?: details.overview)?.takeIf { it.isNotBlank() }?.let { Text(it, style = type.caption, color = RefluxColors.contentSecondary, maxLines = 7) }
        val show = listOfNotNull(
            details.facts.takeIf { it.isNotEmpty() }?.joinToString("  ·  "),
            details.genres.takeIf { it.isNotEmpty() }?.joinToString("  ·  "),
            details.credits.filter { it.role == CreditRole.CREATOR }.map { it.name }.distinct().take(3).takeIf { it.isNotEmpty() }?.let { "Created by ${it.joinToString()}" },
            details.credits.filter { it.role == CreditRole.ACTOR }.map { it.name }.distinct().take(5).takeIf { it.isNotEmpty() }?.let { "With ${it.joinToString()}" },
        )
        if (show.isNotEmpty()) {
            Text(details.card.title, Modifier.padding(top = 8.dp), style = type.bodyStrong, maxLines = 2)
            show.forEach { Text(it, style = type.caption, color = RefluxColors.contentTertiary, maxLines = 3) }
        }
    }
}

/**
 * Where the room's top is in the page, in pixels: level with the seasons' tabs ([lead] below their item's top, past its padding) while they are in view, then fixed under the page's
 * bar as the episodes scroll by; out of the way (below the window) while the header still fills it.
 */
internal fun sideRoomTop(list: LazyListState, bar: Int, window: Int, lead: Int): Int {
    val seasons = list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == "seasons" }
    return when {
        seasons != null -> maxOf(seasons.offset + lead, bar)
        list.firstVisibleItemIndex > 0 -> bar
        else -> window
    }
}
