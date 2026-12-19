package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.core.model.MediaId
import dev.reflux.design.FormFactor
import dev.reflux.design.MaterialRole
import dev.reflux.design.NavigationStyle
import dev.reflux.design.Radius
import dev.reflux.ui.LocalSystemBars
import dev.reflux.ui.components.ArtworkImage
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.TitlePlaceholder
import dev.reflux.ui.components.TriggerOrigin
import dev.reflux.ui.components.growsFrom
import dev.reflux.ui.components.absorbsPointer
import dev.reflux.ui.components.focusPanel
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.pane
import dev.reflux.ui.components.takesFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.quickViewModel
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.state.offlineState
import dev.reflux.ui.state.offlineStatus
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass

/**
 * Media Quick View (F-P3): a film or show at a glance, over the page it was opened from, with what can be done with
 * it here. Its main action (Play, or Resume) has focus when it opens; Back, X, Menu, or a click outside closes it,
 * and focus goes back to the card that opened it. Only actions that work for this work on this device are offered:
 * Play where something can play, Download where the source and the platform can keep a copy. Missing artwork, a
 * missing overview, missing facts simply leave their place out.
 */
@Composable
internal fun QuickViewOverlay(app: AppState, itemId: MediaId, panel: Modifier = Modifier) {
    val loaded by app.libraryState(itemId) { QuickViewLoaded(quickViewModel(itemId, app.platform.device, app.viewer, app.sourceCapabilities)) }
    val offline by app.offlineState(itemId) { app.platform.offline?.let { offlineStatus(itemId, it, dev.reflux.library.LibraryScope.Unified) } }
    val layout = LocalLayout.current
    val phone = layout.navigation == NavigationStyle.BOTTOM_BAR || layout.navigation == NavigationStyle.COMPACT_RAIL
    val bars = LocalSystemBars.current
    Box(
        // A calm dim behind, not a wash (the owner's walk, 2026-11-20: the page beneath was too blurred and the view too light).
        Modifier.fillMaxSize().background(RefluxColors.background.copy(alpha = 0.6f)).pointerInput(app) { detectTapGestures { app.closeQuickView() } },
        // On a phone it is a sheet from the bottom, under the thumb; elsewhere a panel in the middle.
        contentAlignment = if (phone) Alignment.BottomCenter else Alignment.Center,
    ) {
        // Loading takes a moment at most: nothing is drawn until there is something to say, then it is said whole.
        val state = loaded ?: return@Box
        val details = state.details
        // It grows from the card it was opened from (UX-11); a phone's sheet rises from beneath it.
        val opener = remember { TriggerOrigin.recent() }
        Column(
            panel.growsFrom(opener, bottomAnchored = phone).widthIn(max = if (layout.formFactor == FormFactor.TV) 760.dp else 640.dp).fillMaxWidth()
                .then(if (phone) Modifier else Modifier.padding(horizontal = layout.safeMarginDp.dp + 8.dp, vertical = 24.dp))
                .absorbsPointer()
                // More solid and a little darker than the elevated material, with a lighter blur: it stands out by its own
                // surface, and what is behind stays calm rather than smeared.
                .glass(MaterialRole.ELEVATED, if (phone) RoundedCornerShape(topStart = Radius.XLARGE.dp, topEnd = Radius.XLARGE.dp) else Shapes.large, tint = androidx.compose.ui.graphics.lerp(RefluxColors.surface, RefluxColors.background, 0.35f).copy(alpha = 0.9f), blurScale = 0.4f)
                .pane("Quick view")
                // What is behind is not gone to, by any direction; Back, X or a click outside is the way out (B-109).
                .focusPanel { app.quickView != null && app.profileGate == null }.focusProperties { onExit = { if (app.quickView != null && app.profileGate == null) cancelFocusChange() } }.focusGroup()
                .then(if (phone) Modifier.padding(start = bars.start, end = bars.end, bottom = bars.bottom) else Modifier)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (details == null) {
                // The work left the library while the view was opening: said, with the way out.
                Text("This is no longer in your library.", Modifier.semantics { heading() }, style = LocalTypography.current.bodyStrong)
                Button("Close", { app.closeQuickView() }, Modifier.initialFocus(onArrival = true).takesFocus(), style = ButtonStyle.QUIET)
                return@Column
            }
            val card = details.card
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (!phone) {
                    ArtworkImage(card.poster, 140.dp, Modifier.width(140.dp).aspectRatio(2f / 3f).clip(Shapes.medium)) { TitlePlaceholder(card.title, null) }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(card.title, Modifier.semantics { heading() }, style = LocalTypography.current.headline, maxLines = 2)
                    val facts = details.facts.filter { it.isNotBlank() }.take(4)
                    if (facts.isNotEmpty()) Text(facts.joinToString(" · "), color = RefluxColors.contentSecondary, maxLines = 2)
                    if (details.genres.isNotEmpty()) Text(details.genres.take(3).joinToString(" · "), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
                    (details.tagline ?: details.overview)?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = RefluxColors.contentSecondary, maxLines = if (phone) 4 else 3)
                    }
                }
            }
            // Wraps where there is no room for every action on one line, rather than cutting a name short.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                val playId = details.playId
                val playable = playId != null && !card.offline
                if (playable) {
                    Button(details.playLabel, { app.closeQuickView(); app.play(playId!!) }, Modifier.initialFocus(onArrival = true).takesFocus(), icon = Icon.PLAY, style = ButtonStyle.PRIMARY)
                }
                WatchedButton(app, card, if (playable) Modifier else Modifier.initialFocus(onArrival = true).takesFocus())
                FavoriteButton(app, card)
                CollectionButton(app, card)
                if (offline?.offered == true) {
                    IconButton(
                        if (offline?.downloaded == true) Icon.DOWNLOADED else Icon.DOWNLOAD,
                        if (offline?.downloaded == true) "Downloaded" else "Download",
                        { app.closeQuickView(); app.downloadOrManage(card.id) },
                        glass = true,
                        selected = offline?.downloaded == true,
                    )
                }
                Button("Details", { app.closeQuickView(); app.navigator.open(Destination.Details(card.id)) }, style = ButtonStyle.QUIET)
            }
        }
    }
}

private class QuickViewLoaded(val details: dev.reflux.ui.state.QuickViewModel?)
