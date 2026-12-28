package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.library.PinIcon
import dev.reflux.library.PinnedPlace
import dev.reflux.library.libraryWorks
import dev.reflux.ui.components.ArtworkImage
import dev.reflux.ui.components.FocusGlowReach
import dev.reflux.ui.components.FocusRoom
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.PinMarksAccess
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.focusRoom
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.takesFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.cards
import dev.reflux.ui.state.describedAs
import dev.reflux.ui.state.pageState
import dev.reflux.ui.state.pinIcon
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.design.StateLayers
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text

internal const val PIN_MENU = "pin-menu"
internal const val PIN_ARTWORK = "pin-artwork"

/** How many of a place's titles offer their artwork as its picture: the newest ones, enough to choose from with a remote. */
private const val ARTWORK_OFFERED = 18

/**
 * What a pinned place is drawn with: the picture the viewer chose for it, or its mark. A place that is not there now shows the mark
 * that says so, and a picture that cannot be had (its title left the library) gives way to the mark of its kind.
 */
@Composable
internal fun PinGlyph(app: AppState, place: PinnedPlace, size: Dp, tint: Color, marksAway: Boolean = false) {
    val mark = app.pinIcon(place, marksAway)
    val picture = app.pinArt[place.pin.scope]
    if (picture == null || (marksAway && mark == Icon.OFFLINE)) Icon(mark, size = size, tint = tint)
    else ArtworkImage(picture, size, Modifier.size(size).clip(Shapes.small)) { Icon(mark, size = size, tint = tint) }
}

/**
 * What can be done with a pinned place, from its row in the navigation: a right-click, a long touch, the row's own button, a
 * controller's X or a remote's Menu. The same is on Arrange navigation, where nothing has to be held or found (NAVIGATION.md, section 3).
 */
@Composable
internal fun PinMenu(app: AppState, place: PinnedPlace, /** Told whether its row is there for focus to go back to. */ onClose: (toRow: Boolean) -> Unit) {
    val scope = place.pin.scope
    var marking by remember { mutableStateOf(false) }
    DetailsSheet(app, if (marking) "Icon of ${place.name}" else place.name, { if (marking) marking = false else onClose(true) }, width = if (marking) 380.dp else 280.dp, header = if (marking) null else ({ PinMenuHead(app, place) })) {
        if (marking) {
            Column(Modifier.weight(1f, fill = false).focusRoom(vertical = FocusGlowReach).verticalScroll(rememberScrollState()).padding(vertical = FocusRoom)) {
                PinMarkChoices(app, place, startsHere = true) { onClose(true) }
            }
        } else {
            // How it looks and where it stands, then where it is shown, then the one that takes it away: what is alike is together.
            Column(Modifier.weight(1f, fill = false).focusRoom(vertical = FocusGlowReach).verticalScroll(rememberScrollState()).padding(vertical = FocusRoom).testTag(PIN_MENU), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                MenuRow(Icon.MARK_STAR, "Change icon", Modifier.takesFocus()) { marking = true }
                MovesInMenu(app, scope)
                MenuRule()
                MenuRow(Icon.EYE_OFF, "Hide from navigation") { onClose(false); app.setPinHidden(scope, true) }
                MenuRow(Icon.SORT, "Arrange navigation") { onClose(false); app.navigator.open(Destination.NavigationLayout) }
                MenuRule()
                MenuRow(Icon.PIN_FILLED, "Unpin") { onClose(false); app.setPinned(scope, false, vanishes = true) }
            }
        }
    }
}

/** Up and down past the navigation's other places, where there is one to go past. */
@Composable
private fun MovesInMenu(app: AppState, scope: dev.reflux.library.LibraryScope.OfSource?) {
    val shown = app.navigationPlaces.map { (it as? Destination.Pinned)?.scope }
    val index = shown.indexOf(scope)
    if (index > 0) MenuRow(Icon.CHEVRON_UP, "Move up") { app.movePlace(scope, -1) }
    if (index in 0 until shown.lastIndex) MenuRow(Icon.CHEVRON_DOWN, "Move down") { app.movePlace(scope, 1) }
}

/**
 * The menu of Collections in the navigation (B-348): what a pinned place's is, without what only a pinned place has. Its mark is
 * Reflux's own, as those of Movies and Shows are; and unpinned it is hidden, with its place kept, so there is no second way to say so.
 */
@Composable
internal fun CollectionsMenu(app: AppState, onClose: (toRow: Boolean) -> Unit) {
    DetailsSheet(app, "Collections", { onClose(true) }, width = 280.dp, header = {
        Row(Modifier.fillMaxWidth().padding(start = 11.dp, end = 12.dp), horizontalArrangement = Arrangement.spacedBy(11.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icon.LIBRARY, size = 20.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("Collections", Modifier.heading(), style = LocalTypography.current.bodyStrong, maxLines = 1)
                Text("Film series and collections", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
            }
        }
    }) {
        Column(Modifier.weight(1f, fill = false).focusRoom(vertical = FocusGlowReach).verticalScroll(rememberScrollState()).padding(vertical = FocusRoom).testTag(PIN_MENU), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            MovesInMenu(app, null)
            MenuRow(Icon.SORT, "Arrange navigation", Modifier.takesFocus()) { onClose(false); app.navigator.open(Destination.NavigationLayout) }
            MenuRule()
            MenuRow(Icon.PIN_FILLED, "Unpin") { onClose(false); app.unpinCollections() }
        }
    }
}

/** What heads a pinned place's menu: its picture, its name, and in smaller words what it is and whose. */
@Composable
private fun PinMenuHead(app: AppState, place: PinnedPlace) {
    Row(Modifier.fillMaxWidth().padding(start = 11.dp, end = 12.dp), horizontalArrangement = Arrangement.spacedBy(11.dp), verticalAlignment = Alignment.CenterVertically) {
        PinGlyph(app, place, 20.dp, RefluxColors.contentPrimary, marksAway = true)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(place.name, Modifier.heading(), style = LocalTypography.current.bodyStrong, maxLines = 2)
            Text(place.describedAs().replaceFirstChar { it.uppercase() }, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
        }
    }
}

/** What parts the groups of a menu. */
@Composable
internal fun MenuRule() = Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).height(1.dp).background(RefluxColors.divider))

/** A line of a menu: a mark and what it does. */
@Composable
internal fun MenuRow(icon: Icon, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Pressable(onClick, modifier.fillMaxWidth().semantics { contentDescription = label }, Shapes.medium, enabled = enabled, lift = 0f) { active, pointed ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (pointed) StateLayers.HOVER else 0f)).heightIn(min = maxOf(40f, LocalLayout.current.minTargetDp).dp).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            val tint = if (!enabled) RefluxColors.contentTertiary else if (active) RefluxColors.contentPrimary else RefluxColors.contentSecondary
            Icon(icon, size = 18.dp, tint = tint)
            Text(label, style = LocalTypography.current.body, color = if (enabled) RefluxColors.contentPrimary else RefluxColors.contentTertiary, maxLines = 1)
        }
    }
}

/**
 * What a pinned place can be drawn with (D-83): its kind's own mark, one of Reflux's marks, or the artwork of one of its titles.
 * The artwork is what the library already has, so no picture has to be found in a file dialog a television does not have.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PinMarkChoices(app: AppState, place: PinnedPlace, startsHere: Boolean = false, onChosen: () -> Unit) {
    val scope = place.pin.scope
    val own = PinIcon.of(place.pin.icon)
    val art = place.pin.art
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp).selectableGroup().testTag(NAVIGATION_LAYOUT_MARKS),
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(
                iconOf(scope, app.kindOf(place.pin.source), app.typeOf(place.pin.source)), "Default icon", { app.setPinIcon(scope, null); onChosen() },
                if (startsHere) Modifier.takesFocus() else Modifier, size = 44.dp, iconSize = 20.dp, selected = own == null && art == null,
            )
            PinIcon.entries.forEach { mark ->
                IconButton(with(PinMarksAccess) { mark.mark }, mark.label, { app.setPinIcon(scope, mark); onChosen() }, size = 44.dp, iconSize = 20.dp, selected = own == mark)
            }
        }
        val offered by app.pageState("pin-art", scope) {
            cards(libraryWorks(scope).sortedByDescending { it.seenAtEpochMs }.map { it.entry }).filter { it.poster != null }.take(ARTWORK_OFFERED)
        }
        val titles = offered.orEmpty()
        if (titles.isNotEmpty()) {
            Text("Artwork from this place", Modifier.padding(horizontal = 4.dp).heading(), style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary)
            FlowRow(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp).selectableGroup().testTag(PIN_ARTWORK),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                titles.forEach { card ->
                    val chosen = art == card.id
                    Pressable(
                        { app.setPinArt(scope, card.id); onChosen() },
                        Modifier.semantics { contentDescription = "Artwork of ${card.title}"; this.selected = chosen }, Shapes.small, lift = 0f, role = androidx.compose.ui.semantics.Role.RadioButton,
                    ) { _, _ ->
                        Box(Modifier.size(48.dp)) {
                            ArtworkImage(card.poster, 48.dp, Modifier.size(48.dp))
                            if (chosen) Box(Modifier.align(Alignment.BottomEnd).padding(3.dp).background(RefluxColors.background.copy(alpha = 0.8f), Shapes.small).padding(2.dp)) { Icon(Icon.CHECK, size = 12.dp) }
                        }
                    }
                }
            }
        }
    }
}
