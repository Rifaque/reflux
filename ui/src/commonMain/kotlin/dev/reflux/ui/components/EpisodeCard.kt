package dev.reflux.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import dev.reflux.core.model.ArtworkKind
import dev.reflux.ui.state.MediaCard
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text

/** Test tags: a New Episodes card's picture is the episode's own still, or its show's poster upright where it has none (as in Search, B-204). */
internal const val NEW_EPISODE_STILL = "new-episode-still"
internal const val NEW_EPISODE_SHOWS_POSTER = "new-episode-shows-poster"

/**
 * One episode in New Episodes (HOME-12, D-72): a landscape 16:9 card with the episode's own still, the show's name and, under it,
 * the episode's number and title. An episode without a still shows its show's poster upright in the frame, never a stretched or
 * cropped one. A card of the same width as the row's wide cards.
 */
@Composable
fun EpisodeWideCard(card: MediaCard, onClick: () -> Unit, modifier: Modifier = Modifier, focusKey: String = card.id.value) {
    val focusReturn = rememberFocusReturn(focusKey)
    val layout = LocalLayout.current
    val width = (layout.posterWidthDp * 1.9f).dp
    val shape = Shapes.medium
    val still = card.entry.artwork[ArtworkKind.THUMBNAIL]
    val image = rememberArtwork(listOfNotNull(still ?: card.poster), width)
    Pressable(
        {
            focusReturn.leaving()
            onClick()
        },
        modifier.width(width).then(focusReturn.modifier).semantics { contentDescription = describe(card) }, shape, lift = 0.6f, picture = true, onContext = quickView(card),
    ) { _, pointed ->
        if (pointed) Box(Modifier.matchParentSize().background(States.layer(0.06f)))
        Column(Modifier.clearAndSetSemantics { }) {
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(shape).background(RefluxColors.surface).semantics { testTag = if (still != null) NEW_EPISODE_STILL else NEW_EPISODE_SHOWS_POSTER }) {
                if (still != null) ArtworkImage(image, Modifier.fillMaxSize()) { LetterTile(card.caption ?: card.title) }
                else ArtworkImage(image, Modifier.fillMaxHeight().aspectRatio(2f / 3f).align(Alignment.Center)) { LetterTile(card.title) }
                if (pointed) Box(Modifier.fillMaxSize().background(States.layer(0.06f)))
                Box(Modifier.fillMaxSize().border(1.dp, States.layer(0.07f), shape))
            }
            Column(Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, top = 8.dp).semantics { testTag = CARD_CAPTION }) {
                Column(Modifier.padding(horizontal = 6.dp).padding(bottom = 8.dp)) {
                    Text(card.title, style = LocalTypography.current.captionStrong, maxLines = 1)
                    Text(card.caption ?: " ", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
                }
            }
        }
    }
}
