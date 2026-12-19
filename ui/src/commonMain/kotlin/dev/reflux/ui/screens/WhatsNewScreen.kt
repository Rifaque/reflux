package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Episode
import dev.reflux.library.Delivery
import dev.reflux.library.NewsEvent
import dev.reflux.library.NewsKind
import dev.reflux.library.NewsText
import dev.reflux.library.activeProfile
import dev.reflux.library.newsClock
import dev.reflux.library.newsHistory
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.EmptyState
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.clearNewsHistory
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.state.markNewsRead
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text

private const val DAY_MS = 86_400_000L

/** The day an event falls in, in the words of a heading: counted in days from now, so that a list reads "Today", "Yesterday" (NOTIF-07). */
internal fun dayHeading(updatedAt: Long, now: Long): String = when (val days = (now / DAY_MS - updatedAt / DAY_MS).coerceAtLeast(0)) {
    0L -> "Today"
    1L -> "Yesterday"
    in 2L..6L -> "Earlier this week"
    else -> if (days < 31) "Earlier this month" else "Earlier"
}

/**
 * New in your library (NOTIF-07): the open profile's news from the weeks while Reflux was closed, newest first, in days, unread marked, each
 * opening its work. It is its own profile's only, and it is where the news is when the system showed none: a notification the system
 * blocked, a muted source, a profile with a PIN (D-29).
 */
@Composable
internal fun WhatsNewScreen(app: AppState) {
    val loaded by app.libraryState { newsHistory(activeProfile()) }
    val events = loaded ?: return
    // What was unread when the page opened keeps its mark for the visit; leaving marks it read.
    var unread by remember { mutableStateOf<Set<String>?>(null) }
    if (unread == null) unread = events.filter { it.unread }.map { it.id }.toSet()
    DisposableEffect(Unit) { onDispose { app.markNewsRead() } }
    val now = app.library.newsClock()
    Page {
        item(key = "heading") { Heading("New in your library", "What Reflux found in your sources, for this profile. Kept for ${dev.reflux.library.HISTORY_DAYS} days.") }
        if (events.isEmpty()) {
            item(key = "empty") { EmptyState("Nothing new yet", "When a new episode or film arrives in a source, it appears here, and as a notification if you turned them on in Settings.") }
            return@Page
        }
        item(key = "actions") {
            FlowRow(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button("Clear what's new", { app.clearNewsHistory() }, Modifier.initialFocus(), icon = Icon.CLOSE, style = ButtonStyle.GLASS)
            }
        }
        events.groupBy { dayHeading(it.updatedAt, now) }.forEach { (day, group) ->
            item(key = "day/$day") { Text(day, Modifier.padding(top = 6.dp).heading(), style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary) }
            group.forEach { event ->
                item(key = event.id) { NewsRow(app, event, new = event.id in unread.orEmpty()) }
            }
        }
    }
}

@Composable
private fun NewsRow(app: AppState, event: NewsEvent, new: Boolean) {
    val text = NewsText.of(event)
    val where = when (event.delivery) {
        Delivery.BLOCKED -> " Not shown: the system did not allow it."
        Delivery.MUTED -> " Muted."
        else -> ""
    }
    Option(icon(event.kind), (if (new) "New: " else "") + text.title, text.line + where) { open(app, event) }
}

private fun icon(kind: NewsKind): Icon = when (kind) {
    NewsKind.DOWNLOAD_COMPLETED, NewsKind.DOWNLOAD_FAILED -> Icon.DOWNLOAD
    NewsKind.SOURCE_UNAVAILABLE, NewsKind.SOURCE_RESTORED, NewsKind.SIGN_IN_ENDED -> Icon.SERVER
    else -> Icon.PLUS
}

/** Opens what the event is about: its work, the downloads, or the sources (NOTIF-08's places, from inside Reflux). */
private fun open(app: AppState, event: NewsEvent) {
    when (event.kind) {
        NewsKind.DOWNLOAD_COMPLETED, NewsKind.DOWNLOAD_FAILED -> app.go(Destination.Downloads)
        NewsKind.SOURCE_UNAVAILABLE, NewsKind.SOURCE_RESTORED, NewsKind.SIGN_IN_ENDED, NewsKind.LIBRARY_UPDATED -> app.go(Destination.Sources)
        else -> event.itemId?.let { id ->
            val episode = app.library.item(MediaId(id)) as? Episode
            app.navigator.open(if (episode != null) Destination.Details(episode.showId, season = episode.seasonNumber, episode = episode.id) else Destination.Details(MediaId(id)))
        } ?: app.go(Destination.Shows)
    }
}
