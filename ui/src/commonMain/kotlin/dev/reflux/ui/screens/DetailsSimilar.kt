package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.library.LibraryScope
import dev.reflux.ui.components.PosterCard
import dev.reflux.ui.components.SectionHeader
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.MediaCard
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text

/** A work in "More like this" and why it is there. */
internal class SimilarWork(val card: MediaCard, val why: String)

/**
 * "More like this" (DETAIL-02): works from the library like this one, each with the reason it is there, which is said with its
 * title. The page leaves the row out when there are fewer than three.
 */
@Composable
internal fun MoreLikeThisRow(app: AppState, works: List<SimilarWork>, scope: LibraryScope, modifier: Modifier = Modifier) {
    val layout = LocalLayout.current
    val width = layout.posterWidthDp.dp
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionHeader("More like this", Modifier.padding(horizontal = layout.safeMarginDp.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = layout.safeMarginDp.dp), horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)) {
            items(works, key = { it.card.id.value }) { work ->
                Column(Modifier.width(width).semantics(mergeDescendants = true) { }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PosterCard(work.card, { app.navigator.open(Destination.Details(work.card.detailsId, scope)) }, focusKey = "similar/${work.card.id.value}")
                    Text(work.why, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 2)
                }
            }
        }
    }
}
