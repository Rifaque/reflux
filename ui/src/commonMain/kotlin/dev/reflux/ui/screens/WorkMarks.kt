package dev.reflux.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import dev.reflux.ui.components.Mark
import dev.reflux.ui.components.MarkButton
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.MediaCard

/** Watched, on a work's page and in Quick View (UX-02): what the viewer last said, whether the library has been read again or not. */
@Composable
internal fun WatchedButton(app: AppState, card: MediaCard, modifier: Modifier = Modifier) {
    val on = app.isWatched(card.id, card.watched)
    LaunchedEffect(card.watched, on) { app.marksRead(card.id, card.watched, null) }
    MarkButton(Mark.WATCHED, on, { app.setWatched(card.id, !on) }, modifier, glass = true)
}

/** Favorite, beside it (UX-03). */
@Composable
internal fun FavoriteButton(app: AppState, card: MediaCard, modifier: Modifier = Modifier) {
    val on = app.isFavorite(card.entry)
    LaunchedEffect(card.entry.favorite, on) { app.marksRead(card.entry.item.id, null, card.entry.favorite) }
    MarkButton(Mark.FAVORITE, on, { app.toggleFavorite(card.entry) }, modifier, glass = true)
}
