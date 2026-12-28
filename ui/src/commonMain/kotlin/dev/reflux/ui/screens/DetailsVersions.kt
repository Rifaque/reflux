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

/**
 * Every version of a movie or an episode, best first. The question this answers is "which one should I watch?": each copy
 * leads with what it is chosen by (resolution, HDR, edition), the one Play will use says so and why, and
 * where it lives and how it is encoded follow quietly beneath.
 */
@Composable
internal fun Versions(app: AppState, details: DetailsModel, modifier: Modifier = Modifier) {
    val libraryScope = LocalLibraryScope.current
    val several = details.versions.size > 1
    Column(modifier.widthIn(max = 880.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.padding(bottom = 2.dp)) {
            SectionHeader(if (several) "Versions" else "Version")
            // Where the user's choice is set aside this time, that is what needs saying, in place of the general rule.
            val note = details.pinNote ?: "Play picks the best copy for this device. Choose another to play it instead.".takeIf { several }
            note?.let { Text(it, style = LocalTypography.current.caption, color = if (details.pinNote != null) RefluxColors.contentSecondary else RefluxColors.contentTertiary) }
        }
        // Keyed by version: choosing one reorders the list, and focus goes with the version it is on rather than
        // staying in its place, where a second press would choose another.
        details.versions.forEach { version -> key(version.ranked.version.id.value) {
            VersionItem(
                version,
                details.bestReason,
                onPlay = { app.play(details.card.id, version.ranked.version.id, scope = libraryScope) },
                onPin = { app.pinVersion(details.card.id, version.ranked.version.id.takeUnless { version.pinned }) },
            )
        } }
    }
}

/**
 * A version and, where it can be, the standing choice of it: "Always play this", or "Let Reflux choose" on the
 * one already chosen. Beside the version, or beneath it on a phone, where the version needs the width.
 */
@Composable
private fun VersionItem(row: VersionRow, bestReason: SelectionCriterion?, onPlay: () -> Unit, onPin: () -> Unit) {
    val narrow = LocalLayout.current.formFactor == FormFactor.PHONE
    val choice: @Composable () -> Unit = {
        if (row.pinned || row.pinnable) Button(if (row.pinned) "Let Reflux choose" else "Always play this", onPin, style = ButtonStyle.QUIET)
    }
    if (narrow) {
        // Far enough beneath the version that the ring of either stays clear of the other (H2 to H4).
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.End) {
            VersionCard(row, bestReason, onPlay, narrow)
            choice()
        }
    } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { VersionCard(row, bestReason, onPlay, narrow) }
            // The same room beside every version, whatever it says or whether it says anything, so the versions
            // line up as one list.
            Box(Modifier.width(188.dp), contentAlignment = Alignment.CenterStart) { choice() }
        }
    }
}

@Composable
private fun VersionCard(row: VersionRow, bestReason: SelectionCriterion?, onPlay: () -> Unit, narrow: Boolean) {
    val shape = Shapes.large
    val playable = row.ranked.playable
    // The one Play uses is lifted out of the list; the rest are outlines of the same shape.
    val chosen = row.best && bestReason != null
    val pinned = chosen && bestReason == SelectionCriterion.USER_PREFERENCE
    Pressable(onPlay, Modifier.fillMaxWidth(), shape, enabled = playable, lift = 0.15f, actionLabel = "Play") { _, pointed ->
        Row(
            Modifier.fillMaxWidth()
                .background(States.layer((if (chosen) 0.06f else 0f) + (if (pointed) 0.06f else 0f)))
                .border(1.dp, States.layer(if (chosen) 0.14f else 0.07f), shape)
                .padding(horizontal = 18.dp, vertical = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(34.dp).background(if (chosen && playable) RefluxColors.primaryAction else States.layer(0.08f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icon.PLAY,
                    size = 14.dp,
                    tint = when {
                        !playable -> RefluxColors.contentTertiary
                        chosen -> RefluxColors.onPrimaryAction
                        else -> RefluxColors.contentPrimary
                    },
                )
            }
            // On a phone the mark goes above the quality, leaving the reason the whole width beneath it.
            val mark: @Composable () -> Unit = { Chip(if (pinned) "Your choice" else "Recommended", emphasized = true, icon = if (pinned) null else Icon.CHECK) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                if (chosen && narrow) Box(Modifier.padding(bottom = 4.dp)) { mark() }
                Text(row.quality.joinToString("  ·  "), style = LocalTypography.current.title, color = if (playable) RefluxColors.contentPrimary else RefluxColors.contentTertiary, maxLines = 1)
                // Why this is the one: a user's own choice says so in their terms, Best Version gives its reason.
                if (chosen) {
                    Text(
                        if (pinned) "Play always uses this one" else Formatting.criterion(bestReason!!),
                        style = LocalTypography.current.metadata,
                        color = RefluxColors.contentSecondary,
                        maxLines = 1,
                    )
                } else if (row.pinned) {
                    // The user's choice, set aside this time by something that outranks it (the cut being resumed,
                    // a source that is away): said, so the choice is not mistaken for forgotten.
                    Text("Your choice", style = LocalTypography.current.metadata, color = RefluxColors.contentSecondary, maxLines = 1)
                }
                // Why it cannot be played, and on a phone whatever else is worth knowing of it, has lines of its own: at the end of the
                // facts, which stay on one line, it was the part that was cut off (B-286).
                val apart = row.notes.isNotEmpty() && (narrow || !playable)
                // Where it comes from matters more than how it is encoded.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(row.sourceName, style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary, maxLines = 1)
                    val rest = if (apart) row.technical else row.technical + row.notes
                    if (rest.isNotEmpty()) Text(rest.joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
                }
                if (apart) Text(row.notes.joinToString("  ·  "), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
            }
            if (chosen && !narrow) mark()
        }
    }
}

