package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.core.model.MediaId
import dev.reflux.library.ArtworkCandidate
import dev.reflux.library.ArtworkCandidates
import dev.reflux.library.ArtworkRefusal
import dev.reflux.ui.components.ArtworkImage
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.LetterTile
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.Text
import kotlinx.coroutines.launch

/**
 * "Choose artwork" (PERS-02): the posters a work's sources and its provider offer, each numbered and named by who offers it, so that one is
 * picked for the work, or the pick taken back. The list is asked for when this opens, not for a page of cards; with the provider away it is
 * what the library has, and says so. A page puts it where it offers the action (a work's page: `if (choosing) ArtworkPicker(app, id) { choosing = false }`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArtworkPicker(app: AppState, itemId: MediaId, onClose: () -> Unit) {
    var loaded by remember(itemId) { mutableStateOf<ArtworkCandidates?>(null) }
    var failed by remember(itemId) { mutableStateOf(false) }
    var said by remember(itemId) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(itemId) {
        loaded = runCatching { app.artworkCandidatesOf(itemId) }.onFailure { failed = true }.getOrNull()
    }
    fun refresh() = scope.launch { loaded = runCatching { app.artworkCandidatesOf(itemId) }.getOrNull() ?: loaded }
    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Choose artwork", Modifier.heading(), style = LocalTypography.current.title)
        val result = loaded
        when {
            failed -> Text("The pictures couldn't be listed just now. Try again.", color = RefluxColors.unavailable)
            result == null -> Text("Looking for pictures…", color = RefluxColors.contentSecondary)
            result.candidates.isEmpty() -> Text(
                if (result.providerReached == null) "This work has no pictures to choose from. Turn on online metadata in Settings to see the provider's." else "Neither its sources nor the provider offer a poster for it.",
                color = RefluxColors.contentSecondary,
            )
            else -> {
                if (result.providerReached == false) Text("The provider couldn't be reached, so these are the pictures Reflux already has.", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    result.candidates.forEachIndexed { index, candidate ->
                        Choice(index, candidate) {
                            scope.launch {
                                said = when (app.chooseArtworkOf(itemId, candidate, result.candidates)) {
                                    null -> "Poster ${index + 1} is chosen."
                                    ArtworkRefusal.NOT_SECURE -> "That picture isn't offered over a secure connection, so it can't be used."
                                    else -> "That picture couldn't be used."
                                }
                                app.invalidate()
                                refresh()
                            }
                        }
                    }
                }
            }
        }
        Text(said.orEmpty(), Modifier.announces(said), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (loaded?.chosen != null) {
                Button("Use the automatic poster", { scope.launch { app.resetArtworkOf(itemId); said = "The automatic poster is back."; app.invalidate(); refresh() } }, style = ButtonStyle.QUIET)
            }
            Button("Done", onClose, Modifier.initialFocus(), style = ButtonStyle.QUIET)
        }
    }
}

@Composable
private fun Choice(index: Int, candidate: ArtworkCandidate, onChoose: () -> Unit) {
    val name = "Poster ${index + 1}, from ${candidate.label}" + (candidate.language?.let { ", $it" } ?: "") + (if (candidate.chosen) ", chosen" else if (candidate.shown) ", shown now" else "")
    Pressable(onChoose, Modifier.width(120.dp).semantics { contentDescription = name; selected = candidate.chosen || candidate.shown }, Shapes.small, lift = 0.4f) { _, _ ->
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ArtworkImage(candidate.locator, 120.dp, Modifier.fillMaxWidth().aspectRatio(2f / 3f).clip(RoundedCornerShape(8.dp))) { LetterTile("${index + 1}") }
            Text("${index + 1} · ${candidate.label}", style = LocalTypography.current.caption, maxLines = 1)
            Text(if (candidate.chosen) "Your choice" else if (candidate.shown) "Shown now" else candidate.language.orEmpty(), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
        }
    }
}

/**
 * "Choose artwork" on a work's page (AC-PERS-02-1): a quiet button that opens [ArtworkPicker] in the page's sheet, over the page, the way an
 * episode's sheet is opened. Offered to whoever may correct the library (the same role as Identify).
 */
@Composable
internal fun ChooseArtworkButton(app: AppState, itemId: MediaId) {
    var open by remember(itemId) { mutableStateOf(false) }
    dev.reflux.ui.components.Button("Choose artwork", { open = true }, style = dev.reflux.ui.components.ButtonStyle.QUIET)
    val host = LocalSheetHost.current
    if (open && host == null) DetailsSheet(app, "Choose artwork", { open = false }, width = 560.dp, header = {}) { ArtworkPicker(app, itemId) { open = false } }
    if (host != null) {
        androidx.compose.runtime.DisposableEffect(open, host) {
            if (!open) return@DisposableEffect onDispose { }
            val content: @Composable () -> Unit = { DetailsSheet(app, "Choose artwork", { open = false }, width = 560.dp, header = {}) { ArtworkPicker(app, itemId) { open = false } } }
            host.content = content
            onDispose { if (host.content === content) host.content = null }
        }
    }
}
