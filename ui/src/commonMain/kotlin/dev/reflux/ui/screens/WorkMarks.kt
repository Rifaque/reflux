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

/** Add to collection, beside them (LIB-09): opens the choice of collections, with the way to a new one. [labelled] is the page's quiet button. */
@Composable
internal fun CollectionButton(app: AppState, card: MediaCard, modifier: Modifier = Modifier, labelled: Boolean = false) {
    val open = rememberCollectionOpener(app)
    val ask = { open(dev.reflux.ui.state.CollectionDialog.AddTo(card.id, card.title)) }
    if (labelled) dev.reflux.ui.components.Button("Add to collection", ask, modifier, icon = dev.reflux.ui.components.Icon.LIBRARY, style = dev.reflux.ui.components.ButtonStyle.QUIET)
    else dev.reflux.ui.components.IconButton(dev.reflux.ui.components.Icon.LIBRARY, "Add to collection", ask, modifier, glass = true)
}
