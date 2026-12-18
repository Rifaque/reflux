package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.design.NavigationStyle
import dev.reflux.library.BarChoice
import dev.reflux.library.PinIcon
import dev.reflux.library.PinList
import dev.reflux.library.PinnedPlace
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.EmptyState
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.PinMarksAccess
import dev.reflux.ui.components.SwitchMark
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.theme.Text
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.pinIcon
import dev.reflux.ui.state.shownName
import dev.reflux.ui.state.spokenName
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States

/** Tags for the page's tests. */
internal const val NAVIGATION_LAYOUT_BAR = "navigation-layout-bar"
internal const val NAVIGATION_LAYOUT_MARKS = "navigation-layout-marks"

/**
 * How the open profile's navigation is arranged (the developer's direction of 2026-12-19, D-83): which of its pinned sources,
 * libraries and folders the navigation draws, in what order and with which mark; whether Collections is one of them; and on a
 * phone, which one of them its bar holds beside Home, Movies, Shows and Search. Reached from Settings, Sources and a phone's
 * Profile. Pinning itself is done where a place is: in Sources, and on its own page.
 */
@Composable
internal fun NavigationLayoutScreen(app: AppState) {
    val navigation = LocalLayout.current.navigation
    // The bar's choice is offered where there is a bar: a phone, upright or on its side (whose rail holds what the bar does).
    val phone = navigation == NavigationStyle.BOTTOM_BAR || navigation == NavigationStyle.COMPACT_RAIL
    var marking by rememberSaveable { mutableStateOf<String?>(null) }
    Page {
        item(key = "heading") {
            Heading(
                "Navigation",
                if (phone) "Choose what this profile's bar holds beside Home, Movies, Shows and Search, and which pinned places and marks Profile lists."
                else "Choose which pinned sources, libraries and folders this profile's navigation shows beside Home, Movies, Shows and Search, in what order, and with which marks.",
            )
        }
        if (phone) barChoices(app)
        item(key = "pins-heading") {
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Pinned places", Modifier.semantics { heading() }, style = LocalTypography.current.title)
                Text(
                    if (app.pins.isEmpty()) "None yet." else "${app.pins.size} of ${PinList.LIMIT}. A hidden place stays pinned and keeps its place; it is only left out of the navigation.",
                    style = LocalTypography.current.caption, color = RefluxColors.contentTertiary,
                )
            }
        }
        if (app.pins.isEmpty()) {
            item(key = "pins-empty") {
                EmptyState(
                    "Nothing is pinned",
                    "Pin a whole source, or one of its libraries or folders, and it gets a place of its own in the navigation. Open Sources, choose a source, and choose Pin beside it or beside one of its libraries.",
                ) {
                    Button("Sources", { app.go(Destination.Sources) }, Modifier.initialFocus(), icon = Icon.SOURCES, style = ButtonStyle.PRIMARY)
                }
            }
        }
        app.pins.forEachIndexed { index, place ->
            val key = place.pin.scope.toString()
            item(key = "pin/$key") {
                PinArrangement(app, place, index, marking == key) { marking = if (marking == key) null else key }
            }
        }
        item(key = "collections") {
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Collections", Modifier.semantics { heading() }, style = LocalTypography.current.title)
                SwitchRow(
                    "Show Collections in the navigation",
                    "Your collections and the series Reflux found. Off, they are still on Home's collection rows and on each film's page.",
                    app.navigation.collectionsShown,
                ) { app.setCollectionsShown(!app.navigation.collectionsShown) }
                Button("Open Collections", { app.go(Destination.Collections) }, icon = Icon.LIBRARY, style = ButtonStyle.QUIET)
            }
        }
    }
}

/** A phone's bar: the four destinations alone, or with one of the profile's places as its fifth. */
private fun androidx.compose.foundation.lazy.LazyListScope.barChoices(app: AppState) {
    item(key = "bar") {
        val current = app.navigation.bar
        val places = app.pins.filter { !it.pin.hidden }
        Column(Modifier.fillMaxWidth().selectableGroup().testTag(NAVIGATION_LAYOUT_BAR), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("The bar's fifth place", Modifier.semantics { heading() }, style = LocalTypography.current.title)
            Text(
                "Your bar has room for one more destination. The rest of your pinned places are at the top of Movies and Shows, and in Profile.",
                Modifier.padding(bottom = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary,
            )
            BarOption(Icon.CLOSE, "None", "Home, Movies, Shows and Search only", current == BarChoice.None) { app.setBarChoice(BarChoice.None) }
            places.forEach { place ->
                BarOption(app.pinIcon(place), app.pins.shownName(place), place.spokenName().removePrefix(place.name + ", ").replaceFirstChar { it.uppercase() }, current == BarChoice.Place(place.pin.scope)) {
                    app.setBarChoice(BarChoice.Place(place.pin.scope))
                }
            }
            BarOption(Icon.LIBRARY, "Collections", "Your collections and the series Reflux found", current == BarChoice.Collections) { app.setBarChoice(BarChoice.Collections) }
            if (places.isEmpty()) {
                Text("Pin a source or a library in Sources to put it in your bar.", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
            }
        }
    }
}

@Composable
private fun BarOption(icon: Icon, title: String, body: String, chosen: Boolean, onChoose: () -> Unit) {
    Pressable(
        onChoose,
        Modifier.fillMaxWidth().semantics { contentDescription = "$title, $body"; selected = chosen },
        Shapes.medium, lift = 0f, role = androidx.compose.ui.semantics.Role.RadioButton,
    ) { active ->
        Row(
            Modifier.fillMaxWidth().background(States.layer((if (chosen) 0.1f else 0.03f) + (if (active) 0.05f else 0f))).padding(horizontal = 14.dp, vertical = 11.dp).clearAndSetSemantics { },
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, size = 18.dp, tint = if (chosen) RefluxColors.contentPrimary else RefluxColors.contentSecondary)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = LocalTypography.current.bodyStrong, maxLines = 1)
                Text(body, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 2)
            }
            // A filled mark for the one chosen; an empty ring for the others: told apart without colour.
            SwitchMark(chosen)
        }
    }
}

/** One pinned place: its mark (pressed, the marks to choose from), its name, its order, whether it is shown, and unpinning. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PinArrangement(app: AppState, place: PinnedPlace, index: Int, marking: Boolean, onMarking: () -> Unit) {
    val scope = place.pin.scope
    val hidden = place.pin.hidden
    Column(Modifier.fillMaxWidth().background(States.layer(0.03f), Shapes.medium).padding(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(app.pinIcon(place), "Mark of ${place.name}: choose another", onMarking, size = 44.dp, iconSize = 20.dp, selected = marking, tint = if (hidden) RefluxColors.contentTertiary else RefluxColors.contentPrimary)
            Column(Modifier.weight(1f).padding(start = 6.dp).semantics(mergeDescendants = true) { }, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(app.pins.shownName(place), style = LocalTypography.current.bodyStrong, color = if (hidden) RefluxColors.contentSecondary else RefluxColors.contentPrimary, maxLines = 1)
                Text(
                    listOfNotNull(place.spokenName().removePrefix(place.name + ", ").replaceFirstChar { it.uppercase() }, "hidden from the navigation".takeIf { hidden }).joinToString(", "),
                    style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 2,
                )
            }
            IconButton(Icon.CHEVRON_UP, "Move ${place.name} up", { app.movePin(scope, -1) }, size = 40.dp, iconSize = 16.dp, enabled = index > 0, tint = RefluxColors.contentSecondary)
            IconButton(Icon.CHEVRON_DOWN, "Move ${place.name} down", { app.movePin(scope, 1) }, size = 40.dp, iconSize = 16.dp, enabled = index < app.pins.lastIndex, tint = RefluxColors.contentSecondary)
            IconButton(if (hidden) Icon.EYE_OFF else Icon.EYE, if (hidden) "Show ${place.name} in the navigation" else "Hide ${place.name} from the navigation", { app.setPinHidden(scope, !hidden) }, size = 40.dp, iconSize = 18.dp, tint = RefluxColors.contentSecondary)
            IconButton(Icon.PIN_FILLED, "Unpin ${place.name}", { app.setPinned(scope, false, vanishes = true) }, size = 40.dp, iconSize = 18.dp, tint = RefluxColors.contentSecondary)
        }
        if (marking) {
            FlowRow(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp).selectableGroup().testTag(NAVIGATION_LAYOUT_MARKS),
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val own = PinIcon.of(place.pin.icon)
                IconButton(iconOf(scope, app.kindOf(place.pin.source)), "Its kind's own mark", { app.setPinIcon(scope, null); onMarking() }, size = 44.dp, iconSize = 20.dp, selected = own == null)
                PinIcon.entries.forEach { mark ->
                    IconButton(with(PinMarksAccess) { mark.mark }, mark.label, { app.setPinIcon(scope, mark); onMarking() }, size = 44.dp, iconSize = 20.dp, selected = own == mark)
                }
            }
        }
    }
}
