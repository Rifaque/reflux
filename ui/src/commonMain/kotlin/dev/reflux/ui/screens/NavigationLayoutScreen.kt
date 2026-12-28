package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import dev.reflux.ui.components.ConfirmCheck
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.PinMarksAccess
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
import dev.reflux.ui.components.ArrangeState
import dev.reflux.ui.components.Arranged
import dev.reflux.ui.components.Grip
import dev.reflux.ui.components.says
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
 *
 * Four text styles and no more (SRC-13): the page's heading, a name, its description, and the small strong line that heads a
 * group or says a value.
 */
@Composable
internal fun NavigationLayoutScreen(app: AppState) {
    val navigation = LocalLayout.current.navigation
    // The bar's choice is offered where there is a bar: a phone, upright or on its side (whose rail holds what the bar does).
    val phone = navigation == NavigationStyle.BOTTOM_BAR || navigation == NavigationStyle.COMPACT_RAIL
    var marking by rememberSaveable { mutableStateOf<String?>(null) }
    val list = androidx.compose.foundation.lazy.rememberLazyListState()
    val keyOf = { scope: dev.reflux.library.LibraryScope.OfSource? -> scope?.toString() ?: COLLECTIONS_ROW }
    val arrange = dev.reflux.ui.components.rememberArrange(app, list, onHeld = { marking = null }) { order -> app.arrangePlaces(order.map { key -> app.places.firstOrNull { keyOf(it) == key } }) }
    // Collections has its place among them where the navigation has it.
    val rows = app.places.filter { it != null || app.navigation.collectionsShown }
    val order = arrange.order(rows.map(keyOf))
    // What the row of Collections offers without dragging.
    var menu by remember { mutableStateOf(false) }
    if (menu) CollectionsMenu(app) { menu = false }
    var menuOf by remember { mutableStateOf<String?>(null) }
    app.pins.firstOrNull { it.pin.scope.toString() == menuOf }?.let { place -> PinMenu(app, place) { menuOf = null } }
    Page(list = list) {
        item(key = "heading") {
            QuietHeading("Navigation", if (phone) "What this profile's bar and Profile show beside Home, Movies, Shows and Search." else "What this profile's navigation shows beside Home, Movies, Shows and Search.")
        }
        item(key = "collections") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                GroupTitle("Collections")
                CollectionsSwitch(app)
                if (app.navigation.collectionsShown) Button("Open Collections", { app.go(Destination.Collections) }, icon = Icon.LIBRARY, style = ButtonStyle.QUIET)
            }
        }
        if (phone) barChoices(app)
        item(key = "pins-heading") {
            GroupTitle(
                "Pinned places", app.pins.takeIf { it.isNotEmpty() }?.let { "${it.size} of ${PinList.LIMIT}" },
                if (app.pins.any { it.pin.hidden }) "A hidden place stays pinned; it is only left out of the navigation." else null,
            )
        }
        if (app.pins.isEmpty()) {
            item(key = "pins-empty") {
                Column(Modifier.padding(horizontal = GROUP_INSET), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Nothing is pinned", style = LocalTypography.current.bodyStrong)
                    Text("Pin a source, or one of its libraries or folders, in Sources.", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
                }
            }
        }
        if (app.pins.isNotEmpty()) order.forEach { at ->
            item(key = at) {
                val place = app.pins.firstOrNull { it.pin.scope.toString() == at }
                Arranged(arrange, at) {
                    Box(Modifier.fillMaxWidth().background(States.layer(0.03f), Shapes.medium)) {
                        if (place != null) PinArrangement(app, place, arrange, order, marking == at, { menuOf = at }) { marking = if (marking == at) null else at }
                        else CollectionsArrangement(app, arrange, order) { menu = true }
                    }
                }
            }
        }
        item(key = "add") {
            Button("Sources", { app.go(Destination.Sources) }, if (app.pins.isEmpty()) Modifier.initialFocus() else Modifier, icon = Icon.SOURCES, style = ButtonStyle.QUIET, name = "Sources, where places are pinned")
        }
    }
}

/** The key of the row Collections has among the pinned places. */
private const val COLLECTIONS_ROW = "place:collections"

/** Whether the open profile's navigation has the Collections page. Its collections are untouched either way. */
@Composable
internal fun CollectionsSwitch(app: AppState, modifier: Modifier = Modifier) {
    val phone = LocalLayout.current.navigation.let { it == NavigationStyle.BOTTOM_BAR || it == NavigationStyle.COMPACT_RAIL }
    val on = app.navigation.collectionsShown
    val where = when {
        !phone -> "In the navigation, among your pinned places."
        app.barDestination == Destination.Collections -> "In your bar."
        else -> "In Profile. It can be in your bar instead."
    }
    SwitchRow(
        "Collections page",
        if (on) where else "Left out of the navigation. Your collections are kept, and are still on Home and on each film's page.",
        on, modifier,
    ) { app.setCollectionsShown(!on) }
}

/** A page's heading whose words about it are set as a description, so the page keeps to its four styles. */
@Composable
internal fun QuietHeading(title: String, description: String) {
    Column(Modifier.padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, Modifier.heading(), style = LocalTypography.current.headline)
        Text(description, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
    }
}

/** What heads a group: its name in small strong letters, what it counts to beside it, what needs saying once beneath, and at most one action beside it, where a step down from above meets it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GroupTitle(name: String, value: String? = null, description: String? = null, action: (@Composable () -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.padding(start = GROUP_INSET), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(name, Modifier.semantics { heading() }, style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary)
                value?.let { Text(it, style = LocalTypography.current.captionStrong, color = RefluxColors.contentTertiary, maxLines = 1) }
            }
            action?.invoke()
        }
        description?.let { Text(it, Modifier.padding(start = GROUP_INSET), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
    }
}

/** A group's one surface, holding its rows. */
@Composable
internal fun GroupSurface(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().background(States.layer(0.03f), Shapes.medium).padding(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp), content = content)
}

/** Where a row's words start within its group, and where the group's own title does. */
private val GROUP_INSET = 14.dp

/**
 * One pinned place as a row: [main] (its mark, name and where it is from) and its controls at the end, always in the same order.
 * Where the row is too narrow for a name beside [controls] buttons, they go beneath it, still at the end.
 */
@Composable
internal fun PinLine(controls: Int, main: @Composable (Modifier) -> Unit, trailing: @Composable () -> Unit) {
    val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val beside = maxWidth >= (PIN_CONTROL + PIN_GAP) * controls + PIN_WORDS * scale
        if (beside) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PIN_GAP), verticalAlignment = Alignment.CenterVertically) {
                main(Modifier.weight(1f))
                trailing()
            }
        } else {
            Column(Modifier.fillMaxWidth()) {
                main(Modifier.fillMaxWidth())
                Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(PIN_GAP)) { trailing() }
            }
        }
    }
}

/** A control at the end of a pinned place's row, the room between two (a focus ring's), and the least a name is given beside them. */
internal val PIN_CONTROL = 44.dp
private val PIN_GAP = 4.dp
private val PIN_WORDS = 150.dp

/** A pinned place's name and, on one quiet line, where it is from. */
@Composable
internal fun PinWords(name: String, from: String, dimmed: Boolean = false, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(name, style = LocalTypography.current.bodyStrong, color = if (dimmed) RefluxColors.contentSecondary else RefluxColors.contentPrimary, maxLines = 2)
        Text(from, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 3)
    }
}

/** Where a pinned place is from: "Library of Living Room". */
internal fun PinnedPlace.from(): String = spokenName().removePrefix("$name, ").replaceFirstChar { it.uppercase() }

/** A phone's bar: the four destinations alone, or with one of the profile's places between Shows and Search. */
private fun androidx.compose.foundation.lazy.LazyListScope.barChoices(app: AppState) {
    item(key = "bar") {
        val current = app.navigation.bar
        val places = app.pins.filter { !it.pin.hidden }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GroupTitle("Between Shows and Search", description = if (places.isEmpty()) "Pin a source or a library in Sources to put it in your bar." else "What isn't in the bar is in Profile.")
            GroupSurface(Modifier.selectableGroup().testTag(NAVIGATION_LAYOUT_BAR)) {
                BarOption(Icon.CLOSE, "None", "Home, Movies, Shows and Search only", current == BarChoice.None) { app.setBarChoice(BarChoice.None) }
                places.forEach { place ->
                    BarOption(app.pinIcon(place), app.pins.shownName(place), place.from(), current == BarChoice.Place(place.pin.scope)) {
                        app.setBarChoice(BarChoice.Place(place.pin.scope))
                    }
                }
                if (app.navigation.collectionsShown) {
                    BarOption(Icon.LIBRARY, "Collections", "Film series and collections", current == BarChoice.Collections) { app.setBarChoice(BarChoice.Collections) }
                }
            }
        }
    }
}

@Composable
private fun BarOption(icon: Icon, title: String, body: String, chosen: Boolean, onChoose: () -> Unit) {
    Pressable(
        onChoose,
        Modifier.fillMaxWidth().semantics { contentDescription = "$title, $body"; selected = chosen },
        Shapes.small, lift = 0f, role = androidx.compose.ui.semantics.Role.RadioButton,
    ) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().background(States.layer((if (chosen) 0.08f else 0f) + (if (pointed) 0.06f else 0f))).padding(horizontal = 10.dp, vertical = 8.dp).clearAndSetSemantics { },
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(PIN_CONTROL), contentAlignment = Alignment.Center) { Icon(icon, size = 20.dp, tint = if (chosen) RefluxColors.contentPrimary else RefluxColors.contentSecondary) }
            PinWords(title, body, modifier = Modifier.weight(1f))
            // The chosen one is ticked, so it is told apart without colour.
            Box(Modifier.size(PIN_CONTROL), contentAlignment = Alignment.Center) { if (chosen) ConfirmCheck(size = 20.dp, animate = false) }
        }
    }
}

/** Collections among the pinned places: its place, and taking it out of the navigation. */
@Composable
private fun CollectionsArrangement(app: AppState, arrange: ArrangeState, order: List<String>, onMenu: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
        PinLine(
            2,
            main = { modifier ->
                Row(modifier.semantics(mergeDescendants = true) { }, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(PIN_CONTROL), contentAlignment = Alignment.Center) { Icon(Icon.LIBRARY, size = 20.dp) }
                    PinWords("Collections", arrange.says(COLLECTIONS_ROW, order.size) ?: "Film series and collections", modifier = Modifier.weight(1f))
                }
            },
        ) {
            IconButton(Icon.EYE, "Hide Collections from the navigation", { app.setCollectionsShown(false) }, size = PIN_CONTROL, iconSize = 18.dp, tint = RefluxColors.contentSecondary)
            Grip(arrange, COLLECTIONS_ROW, "Collections", order, size = PIN_CONTROL, onTap = onMenu)
        }
    }
}

/** One pinned place: its mark (pressed, the marks to choose from), its name, whether it is shown, unpinning, and the grip it is moved by. */
@Composable
private fun PinArrangement(app: AppState, place: PinnedPlace, arrange: ArrangeState, order: List<String>, marking: Boolean, onMenu: () -> Unit, onMarking: () -> Unit) {
    val key = place.pin.scope.toString()
    val scope = place.pin.scope
    val hidden = place.pin.hidden
    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PinLine(
            3,
            main = { modifier ->
                Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Pressable(onMarking, Modifier.semantics { contentDescription = "Icon of ${place.name}: choose another" }, CircleShape, lift = 0f) { _, pointed ->
                        Box(Modifier.size(PIN_CONTROL).background(States.layer(if (marking) 0.18f else if (pointed) 0.14f else 0.07f)), contentAlignment = Alignment.Center) {
                            PinGlyph(app, place, 20.dp, if (hidden) RefluxColors.contentTertiary else RefluxColors.contentPrimary)
                        }
                    }
                    PinWords(app.pins.shownName(place), arrange.says(key, order.size) ?: listOfNotNull(place.from(), "hidden".takeIf { hidden }).joinToString(", "), hidden, Modifier.weight(1f).semantics(mergeDescendants = true) { })
                }
            },
        ) {
            IconButton(if (hidden) Icon.EYE_OFF else Icon.EYE, if (hidden) "Show ${place.name} in the navigation" else "Hide ${place.name} from the navigation", { app.setPinHidden(scope, !hidden) }, size = PIN_CONTROL, iconSize = 18.dp, tint = RefluxColors.contentSecondary)
            IconButton(Icon.PIN_FILLED, "Unpin ${place.name}", { app.setPinned(scope, false, vanishes = true) }, size = PIN_CONTROL, iconSize = 18.dp, tint = RefluxColors.contentSecondary)
            Grip(arrange, key, place.name, order, size = PIN_CONTROL, onTap = onMenu)
        }
        if (marking) {
            PinMarkChoices(app, place, onChosen = onMarking)
        }
    }
}
