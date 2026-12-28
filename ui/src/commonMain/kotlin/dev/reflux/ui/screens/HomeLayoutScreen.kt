package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.design.FormFactor
import dev.reflux.library.ChosenRow
import dev.reflux.library.HomeChoices
import dev.reflux.library.HomeGenre
import dev.reflux.library.HomeItem
import dev.reflux.library.HomeLayout
import dev.reflux.library.HomeSection
import dev.reflux.ui.components.ArrangeState
import dev.reflux.ui.components.Arranged
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Grip
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.IconSwap
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.rememberArrange
import dev.reflux.ui.components.rememberPanelReturn
import dev.reflux.ui.components.returnsFocus
import dev.reflux.ui.components.says
import dev.reflux.ui.components.takesFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.HomeLayoutModel
import dev.reflux.ui.state.changeHome
import dev.reflux.ui.state.homeLayoutModel
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.state.origin
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text

/**
 * Home, arranged for the open profile (HOME-03, B-349, B-350; docs/product/NAVIGATION.md, "Home"): the page is Home's rows in their
 * order. A row is dragged by its grip, its cards are chosen and it is taken off Home where it stands; a phone keeps its cards and its
 * removal in the row's sheet, and a television, which cannot drag, picks a row up from there. Single genres are ordered the same way,
 * under their own row. What is not on Home is beneath, one press from being on it. The hero is not a row and stays.
 */
@Composable
internal fun HomeLayoutScreen(app: AppState) {
    val loaded by app.libraryState { homeLayoutModel() }
    // Nothing moves under a press (B-227): what an earlier press changed is shown once this one is let go. Each change is made on what
    // is kept, not on what is shown.
    var pressing by remember { mutableStateOf(false) }
    val kept = remember { arrayOfNulls<HomeLayoutModel>(1) }
    val model = (kept[0]?.takeIf { pressing } ?: loaded)?.also { kept[0] = it } ?: return
    val layout = model.layout
    val choices = model.choices
    val television = LocalLayout.current.formFactor == FormFactor.TV
    val phone = LocalLayout.current.formFactor == FormFactor.PHONE
    // The row whose sheet is open, whether its genres are, and which question is asked.
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    var genresOpen by rememberSaveable { mutableStateOf(false) }
    var asking by rememberSaveable { mutableStateOf<String?>(null) }
    val list = rememberLazyListState()
    val rows = rememberArrange(app, list, onHeld = { genresOpen = false }) { order ->
        app.changeHome { l, c -> c.arranged(l, order) }
    }
    val genres = rememberArrange(app, list) { order -> app.changeHome { l, c -> l to c.genresArranged(order.map { it.removePrefix(GENRE) }) } }

    val items = choices.arrangement(layout)
    val byKey = items.associateBy { it.key }
    val onHome = items.filter { it.shown(layout) }.map { it.key }
    val offHome = items.filter { !it.shown(layout) }
    val order = rows.order(onHome)
    val genresOn = choices.genresInOrder(model.genres.filter { choices.showsGenre(it.name, it.automatic) }) { it.name }
    val genreOrder = genres.order(genresOn.map { GENRE + it.name })

    // Focus goes back to the row its sheet was opened from, which it is then moved with; and to its neighbour where the row was taken off.
    val back = rememberPanelReturn()
    var backTo by remember { mutableStateOf<String?>(null) }
    open?.let(byKey::get)?.let { entry ->
        HomeRowSheet(app, entry, model, order, { rows.pickUp(entry.key, order) }, { genresOpen = true }) { removed ->
            open = null
            val at = order.indexOf(entry.key)
            backTo = if (removed) order.getOrNull(at + 1) ?: order.getOrNull(at - 1) else entry.key
            back.back()
        }
    }
    when (asking) {
        COLLECTION -> ChooseSheet(
            app, "Add a collection", model.collections.map { Triple(it.id, it.name, it.origin) }, "Every collection you have is on Home already, or you have none yet.",
            { id -> app.changeHome { l, c -> l to c.with(ChosenRow.collection(id, null), l) } },
        ) { asking = null }
        PLACE -> ChooseSheet(
            app, "Add a pinned library", model.places.map { Triple(it.pin.scope.toString(), it.name, it.sourceName) }, "Pin a library in Sources first, or every one you pinned is on Home already.",
            { id -> model.places.firstOrNull { it.pin.scope.toString() == id }?.let { place -> app.changeHome { l, c -> l to c.with(ChosenRow.place(place.pin.scope, null), l) } } },
        ) { asking = null }
        RESET -> ResetSheet(app, layout, choices) { asking = null }
    }
    // Watched, never taken: every press still reaches what it is on.
    Box(
        Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) pressing = awaitPointerEvent(PointerEventPass.Initial).changes.any { it.pressed }
            }
        },
    ) {
        Page(list = list) {
            item(key = "heading") {
                QuietHeading(
                    "Home",
                    if (television) "These are Home's rows, in their order. Choose one to move it, change its cards or take it off."
                    else "These are Home's rows, in their order. Drag one by its handle to move it.",
                )
            }
            order.forEachIndexed { index, key ->
                val entry = byKey[key] ?: return@forEachIndexed
                item(key = key) {
                    Arranged(rows, key) {
                        HomeRowLine(
                            app, rows, order, entry, model, index, phone, television, genresOpen,
                            Modifier.then(if (index == 0) Modifier.initialFocus() else Modifier).then(if (key == backTo) Modifier.returnsFocus(back) else Modifier).testTag("row:$key"),
                            onGenres = { genresOpen = !genresOpen },
                        ) { open = key }
                    }
                }
                if (genresOpen && key == HomeSection.GENRES.key) {
                    genreOrder.forEach { at ->
                        item(key = at) {
                            Arranged(genres, at, Modifier.padding(start = GENRE_INSET)) {
                                GenreLine(app, genres, at, genreOrder, television) { name -> model.genres.firstOrNull { it.name == name }?.let { genre -> app.changeHome { l, c -> l to c.genre(name, false, genre.automatic) } } }
                            }
                        }
                    }
                    item(key = "genres-more") { GenresOff(model.genres.filter { !choices.showsGenre(it.name, it.automatic) }) { genre -> app.changeHome { l, c -> l to c.genre(genre.name, true, genre.automatic) } } }
                }
            }
            item(key = "off-home") {
                SettingCard("Add to Home", Modifier.padding(top = 14.dp)) {
                    offHome.forEach { entry ->
                        val name = entry.name(model)
                        AddLine(name, entry.note(model), "Add $name to Home", Modifier.testTag("row:${entry.key}")) { app.changeHome { l, c -> entry.shownIn(l, c) } }
                    }
                    AddLine("A collection", "Its titles, as a row", "Add a collection", Modifier.testTag("add-collection")) { asking = COLLECTION }
                    AddLine("A pinned library", "The newest in it, as a row", "Add a pinned library", Modifier.testTag("add-place")) { asking = PLACE }
                }
            }
            item(key = "repeats") {
                SettingCard(null, Modifier.padding(top = 14.dp)) {
                    SwitchRow(
                        "Show each title once", "A film or show is left out of a row when a row above it has it. Continue Watching, New Episodes and collections stay whole.",
                        choices.noRepeats, Modifier.testTag("no-repeats"),
                    ) { app.changeHome { l, c -> l to c.copy(noRepeats = !c.noRepeats) } }
                    PressLine("Reset", "Home's order, its rows, or all of it", "Reset Home", Icon.CHEVRON_RIGHT, Modifier.testTag("reset")) { asking = RESET }
                }
            }
        }
    }
}

/** What a genre's key in the list starts with, what is asked for, and how far a genre stands in under its row. */
private const val GENRE = "genre:"
private const val COLLECTION = "collection"
private const val PLACE = "place"
private const val RESET = "reset"
private val GENRE_INSET = 28.dp

private fun HomeItem.cardsKey(): String = key

private fun HomeItem.name(model: HomeLayoutModel): String = when (this) {
    is HomeItem.Section -> section.title
    is HomeItem.Chosen -> model.names[key]?.first ?: key
}

private fun HomeItem.shown(layout: HomeLayout): Boolean = when (this) {
    is HomeItem.Section -> section !in layout.hidden
    is HomeItem.Chosen -> !row.hidden
}

private fun HomeItem.note(model: HomeLayoutModel): String = when (this) {
    is HomeItem.Section -> sectionNote(section)
    is HomeItem.Chosen -> chosenNote(row, model)
}

/** Whether the row has wide cards; a row of progress is wide by itself, the others are posters. */
private fun HomeItem.wide(choices: HomeChoices): Boolean = choices.cardsOf(cardsKey()) ?: (this is HomeItem.Section && section.usuallyWide)

/** Home as it is with this row off it: one of Reflux's own is hidden, one that was added is taken off. */
private fun HomeItem.hiddenIn(layout: HomeLayout, choices: HomeChoices): Pair<HomeLayout, HomeChoices> = when (this) {
    is HomeItem.Section -> (if (section in layout.hidden) layout else layout.toggled(section)) to choices
    is HomeItem.Chosen -> layout to choices.without(key)
}

/** Home as it is with this row shown again. */
private fun HomeItem.shownIn(layout: HomeLayout, choices: HomeChoices): Pair<HomeLayout, HomeChoices> = when (this) {
    is HomeItem.Section -> (if (section in layout.hidden) layout.toggled(section) else layout) to choices
    is HomeItem.Chosen -> layout to (if (row.hidden) choices.toggled(key) else choices)
}

/**
 * A row that is on Home: its name and what it holds, its cards, taking it off, and the grip it is moved by. Where there is no room for
 * all of that (a phone), and on a television, the name opens its sheet, and only what a finger drags by stands beside it. A screen
 * reader is offered moving it up or down and taking it off Home without either.
 */
@Composable
private fun HomeRowLine(
    app: AppState,
    rows: ArrangeState,
    order: List<String>,
    entry: HomeItem,
    model: HomeLayoutModel,
    index: Int,
    phone: Boolean,
    television: Boolean,
    genresOpen: Boolean,
    modifier: Modifier,
    onGenres: () -> Unit,
    onOpen: () -> Unit,
) {
    val name = entry.name(model)
    val wide = entry.wide(model.choices)
    val said = rows.says(entry.key, order.size)
    val note = said ?: entry.note(model)
    val isGenres = entry.key == HomeSection.GENRES.key
    fun move(by: Int) = true.also { app.changeHome { l, c -> c.arranged(l, order.toMutableList().apply { add((index + by).coerceIn(0, lastIndex), removeAt(index)) }) } }
    BoxWithConstraints(Modifier.fillMaxWidth().background(States.layer(0.03f), Shapes.medium)) {
        val inline = !phone && !television && maxWidth >= INLINE_FROM * LocalDensity.current.fontScale.coerceAtLeast(1f)
        Row(Modifier.fillMaxWidth().padding(end = if (television) 0.dp else 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Pressable(
                if (inline && isGenres) onGenres else onOpen,
                modifier.weight(1f).semantics {
                    contentDescription = "$name, $note, ${if (wide) "wide cards" else "poster cards"}"
                    if (said != null) liveRegion = LiveRegionMode.Polite
                    customActions = listOfNotNull(
                        CustomAccessibilityAction("Move $name up") { move(-1) }.takeIf { index > 0 },
                        CustomAccessibilityAction("Move $name down") { move(1) }.takeIf { index < order.lastIndex },
                        CustomAccessibilityAction("Remove $name from Home") { app.changeHome { l, c -> entry.hiddenIn(l, c) }; true },
                    )
                },
                Shapes.medium,
                lift = 0f,
                actionLabel = if (inline && isGenres) "choose and order genres" else "change $name",
            ) { _, pointed ->
                Row(
                    Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.06f else 0f)).padding(start = 14.dp, end = if (television) 14.dp else 8.dp, top = 11.dp, bottom = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(name, style = LocalTypography.current.bodyStrong, maxLines = 2)
                        Text(note, style = LocalTypography.current.caption, color = if (said != null) RefluxColors.contentPrimary else RefluxColors.contentSecondary, maxLines = if (said != null) 2 else 1)
                    }
                    if (!inline) CardsSketch(wide, Modifier.clearAndSetSemantics { })
                    if (inline && isGenres) IconSwap(if (genresOpen) Icon.CHEVRON_UP else Icon.CHEVRON_DOWN, size = 18.dp, tint = RefluxColors.contentTertiary)
                    else if (television) IconSwap(if (said != null) Icon.GRIP else Icon.CHEVRON_RIGHT, size = 18.dp, tint = if (said != null) RefluxColors.contentPrimary else RefluxColors.contentTertiary)
                    else if (!inline) Icon(Icon.CHEVRON_RIGHT, size = 16.dp, tint = RefluxColors.contentTertiary)
                }
            }
            if (inline) {
                CardsPicker(name, entry.key, wide) { app.chooseCards(entry, it) }
                IconButton(Icon.EYE_OFF, "Remove $name from Home", { app.changeHome { l, c -> entry.hiddenIn(l, c) } }, Modifier.testTag("remove:${entry.key}"), size = 44.dp, iconSize = 18.dp, tint = RefluxColors.contentTertiary)
            }
            if (!television) Grip(rows, entry.key, name, order, Modifier.testTag("grip:${entry.key}"), onTap = onOpen)
        }
    }
}

/** From this width a row holds its cards and its removal beside its name. */
private val INLINE_FROM = 480.dp

/** A row's cards, either of two, each shown as it looks; the chosen one is lit. */
@Composable
private fun CardsPicker(name: String, key: String, wide: Boolean, onChoose: (Boolean) -> Unit) {
    Row(Modifier.background(States.layer(0.05f), CircleShape).selectableGroup(), verticalAlignment = Alignment.CenterVertically) {
        for (option in listOf(false, true)) {
            IconButton(
                Icon.MOVIES, (if (option) "Wide" else "Poster") + " cards for $name", { onChoose(option) }, Modifier.testTag((if (option) "wide:" else "posters:") + key),
                size = 44.dp, selected = option == wide, role = Role.RadioButton, drawn = 38.dp, glyph = { CardsSketch(option, scale = if (option) 0.85f else 1f, lit = option == wide) },
            )
        }
    }
}

/** One genre that has a row, in its place among them. */
@Composable
private fun GenreLine(app: AppState, genres: ArrangeState, key: String, order: List<String>, television: Boolean, onOff: (String) -> Unit) {
    val name = key.removePrefix(GENRE)
    val said = genres.says(key, order.size)
    var menu by remember { mutableStateOf(false) }
    if (menu) DetailsSheet(app, name, { menu = false }, width = 280.dp) {
        SheetChoices(2.dp) {
            val at = order.indexOf(key)
            fun move(by: Int) = app.changeHome { l, c -> l to c.genresArranged(order.toMutableList().apply { add(at + by, removeAt(at)) }.map { it.removePrefix(GENRE) }) }
            if (at > 0) SheetAction(Icon.CHEVRON_UP, "Move up", "Now ${at + 1} of ${order.size}", Modifier.takesFocus()) { move(-1) }
            if (at < order.lastIndex) SheetAction(Icon.CHEVRON_DOWN, "Move down", null) { move(1) }
            SheetAction(Icon.EYE_OFF, "Remove from Home", null) { menu = false; onOff(name) }
        }
    }
    Row(
        Modifier.fillMaxWidth().background(States.layer(0.03f), Shapes.medium).testTag(key).padding(start = 14.dp, end = 6.dp, top = 3.dp, bottom = 3.dp).semantics { if (said != null) liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, style = LocalTypography.current.bodyStrong, maxLines = 1)
            if (said != null) Text(said, style = LocalTypography.current.caption, maxLines = 2)
        }
        // A remote has the grip first: what a genre is opened for is most often its place.
        if (television) Grip(genres, key, name, order, Modifier.testTag("grip:$key")) { menu = true }
        IconButton(Icon.EYE_OFF, "Remove $name from Home", { onOff(name) }, Modifier.testTag("remove:$key"), size = 44.dp, iconSize = 18.dp, tint = RefluxColors.contentTertiary)
        if (!television) Grip(genres, key, name, order, Modifier.testTag("grip:$key")) { menu = true }
    }
}

/** The genres that have no row, each one press from having one. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GenresOff(genres: List<HomeGenre>, onAdd: (HomeGenre) -> Unit) {
    if (genres.isEmpty()) return
    FlowRow(Modifier.fillMaxWidth().padding(start = GENRE_INSET, bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        genres.forEach { genre -> Button(genre.name, { onAdd(genre) }, Modifier.testTag(GENRE + genre.name), icon = Icon.PLUS, style = ButtonStyle.QUIET, name = "Add ${genre.name} to Home") }
    }
}

/** A line of a card that does one thing when it is pressed: [title], what it is, and [icon] at its end. */
@Composable
private fun PressLine(title: String, body: String, name: String, icon: Icon, modifier: Modifier = Modifier, onPress: () -> Unit) {
    Pressable(onPress, modifier.fillMaxWidth().semantics { contentDescription = name }, Shapes.medium, lift = 0f) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.07f else 0f)).padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = LocalTypography.current.bodyStrong, color = RefluxColors.contentSecondary, maxLines = 2)
                Text(body, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
            }
            Icon(icon, size = 20.dp, tint = RefluxColors.contentSecondary)
        }
    }
}

@Composable
private fun AddLine(title: String, body: String, name: String, modifier: Modifier, onAdd: () -> Unit) = PressLine(title, body, name, Icon.PLUS, modifier, onAdd)

/** What can be added as a row, to choose one from; [none] where there is nothing. */
@Composable
private fun ChooseSheet(app: AppState, title: String, offered: List<Triple<String, String, String>>, none: String, onChoose: (String) -> Unit, onClose: () -> Unit) {
    DetailsSheet(app, title, onClose, width = 380.dp) {
        SheetChoices(2.dp) {
            if (offered.isEmpty()) Text(none, color = RefluxColors.contentSecondary)
            offered.forEachIndexed { index, (id, name, from) ->
                PressLine(name, from, "Add $name to Home", Icon.PLUS, Modifier.testTag("choose:$id").then(if (index == 0) Modifier.takesFocus() else Modifier)) { onClose(); onChoose(id) }
            }
        }
    }
}

/** What can be put back, each saying what it changes. */
@Composable
private fun ResetSheet(app: AppState, layout: HomeLayout, choices: HomeChoices, onClose: () -> Unit) {
    DetailsSheet(app, "Reset Home", onClose, width = 420.dp) {
        SheetChoices(2.dp) {
            if (layout.order != HomeSection.RECOMMENDED_ORDER) SheetAction(Icon.SORT, "Recommended order", "Rows you added stay after the row they follow", Modifier.testTag("restore-order")) {
                onClose(); app.changeHome { l, c -> l.withRecommendedOrder() to c }
            }
            if (layout.hidden.isNotEmpty()) SheetAction(Icon.EYE, "Show every row", "Reflux's own rows, all of them again", Modifier.testTag("restore-visibility")) {
                onClose(); app.changeHome { l, c -> l.withRecommendedVisibility() to c }
            }
            if (layout.isDefault && choices.isDefault) Text("Home is as Reflux sets it up.", color = RefluxColors.contentSecondary)
            else SheetAction(Icon.REFRESH, "Reset everything", "Order, rows, genres and cards. Your collections and pinned libraries are not touched", Modifier.testTag("reset-all")) {
                onClose(); app.changeHome { _, _ -> HomeLayout.DEFAULT to HomeChoices.NONE }
            }
        }
    }
}

/** Poster or wide cards for [entry]; its usual ones are kept as nothing chosen. */
private fun AppState.chooseCards(entry: HomeItem, wide: Boolean) = changeHome { l, c -> l to c.cards(entry.cardsKey(), wide.takeIf { it != (entry is HomeItem.Section && entry.section.usuallyWide) }) }

/** How a row's cards look, drawn small: three posters, or two wide cards. */
@Composable
private fun CardsSketch(wide: Boolean, modifier: Modifier = Modifier, scale: Float = 1f, lit: Boolean = false) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy((3 * scale).dp), verticalAlignment = Alignment.CenterVertically) {
        val shape = androidx.compose.foundation.shape.RoundedCornerShape((2 * scale).dp)
        repeat(if (wide) 2 else 3) {
            Box(
                Modifier.width(((if (wide) 16 else 8) * scale).dp).height((12 * scale).dp)
                    .background(if (lit) RefluxColors.contentPrimary else RefluxColors.contentTertiary.copy(alpha = 0.55f), shape),
            )
        }
    }
}

/**
 * One row's sheet: its cards chosen by how they look, its place on Home, and taking it off. With the directions it is picked up here
 * and moved on the page itself, where its new place is seen; a finger, which can drag it by its grip, has a step up and down as well.
 */
@Composable
private fun HomeRowSheet(app: AppState, entry: HomeItem, model: HomeLayoutModel, order: List<String>, onPickUp: () -> Unit, onGenres: () -> Unit, onClose: (removed: Boolean) -> Unit) {
    val name = entry.name(model)
    val wide = entry.wide(model.choices)
    val at = order.indexOf(entry.key)
    fun move(by: Int) = app.changeHome { l, c -> c.stepped(l, entry.key, by) }
    DetailsSheet(app, name, { onClose(false) }, width = 380.dp, header = {
        Column(Modifier.fillMaxWidth().padding(bottom = 4.dp).heading().semantics(mergeDescendants = true) { }, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, style = LocalTypography.current.title, maxLines = 2)
            Text(entry.note(model), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 2)
        }
    }) {
        SheetChoices {
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CardsChoice("Posters", false, !wide, "Poster cards for $name", Modifier.weight(1f).testTag("posters:${entry.key}")) { app.chooseCards(entry, false) }
                CardsChoice("Wide", true, wide, "Wide cards for $name", Modifier.weight(1f).testTag("wide:${entry.key}")) { app.chooseCards(entry, true) }
            }
            if (at >= 0) Column {
                if (LocalLayout.current.showsFocus) SheetAction(Icon.GRIP, "Move", "Now ${at + 1} of ${order.size}") { onClose(false); onPickUp() }
                else {
                    if (at > 0) SheetAction(Icon.CHEVRON_UP, "Move up", "Now ${at + 1} of ${order.size}") { move(-1) }
                    if (at < order.lastIndex) SheetAction(Icon.CHEVRON_DOWN, "Move down", if (at == 0) "Now first" else null) { move(1) }
                }
                if (entry.key == HomeSection.GENRES.key) SheetAction(Icon.SORT, "Choose and order genres", null) { onClose(false); onGenres() }
                SheetAction(Icon.EYE_OFF, "Remove from Home", if (entry is HomeItem.Chosen) "Nothing is deleted. You can add it again" else "Nothing is deleted. It waits under Add to Home") {
                    onClose(true)
                    app.changeHome { l, c -> entry.hiddenIn(l, c) }
                }
            }
        }
    }
}

/** The row [key] moved past the next one that is shown, [by] −1 or +1; rows that are off Home are no step. */
private fun HomeChoices.stepped(layout: HomeLayout, key: String, by: Int): Pair<HomeLayout, HomeChoices> {
    val shown = arrangement(layout).filter { it.shown(layout) }.map { it.key }
    val at = shown.indexOf(key)
    if (at < 0 || at + by !in shown.indices) return layout to this
    return arranged(layout, shown.toMutableList().apply { add(at + by, removeAt(at)) })
}

/** One of a row's two looks, shown as it looks: chosen, it is lit and checked. */
@Composable
private fun CardsChoice(label: String, wide: Boolean, chosen: Boolean, name: String, modifier: Modifier, onChoose: () -> Unit) {
    Pressable(
        onChoose,
        modifier.semantics {
            contentDescription = name
            selected = chosen
        },
        Shapes.medium,
        lift = 0f,
        role = Role.RadioButton,
    ) { _, pointed ->
        Column(
            Modifier.fillMaxWidth().background(States.layer(if (chosen) dev.reflux.design.StateLayers.SELECTED else if (pointed) 0.07f else 0.03f))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CardsSketch(wide, scale = 2.4f)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = LocalTypography.current.bodyStrong, color = if (chosen) RefluxColors.contentPrimary else RefluxColors.contentSecondary)
                if (chosen) dev.reflux.ui.components.ConfirmCheck(size = 16.dp, animate = false)
            }
        }
    }
}

private fun chosenNote(row: ChosenRow, model: HomeLayoutModel): String {
    val gone = model.names[row.key]?.second == true
    return when {
        gone && row.kind == ChosenRow.Kind.COLLECTION -> "Deleted. Nothing is shown until it is back or you take it off"
        gone -> "No longer there. Nothing is shown until it is back or you take it off"
        row.kind == ChosenRow.Kind.COLLECTION -> "The collection's titles"
        else -> "The newest in this library"
    }
}

/** What a row holds, said under its name where it is shown. */
private fun sectionNote(section: HomeSection): String = when (section) {
    HomeSection.CONTINUE -> "What you're in the middle of"
    HomeSection.RECENT -> "Added to your library in the last week"
    HomeSection.LATEST -> "Films and episodes released most recently"
    HomeSection.FAVORITES -> "What you've marked as a favorite"
    HomeSection.NEW_EPISODES -> "Episodes of shows you've started, released lately"
    HomeSection.WATCHED -> "What you finished lately"
    HomeSection.BECAUSE -> "More like the last thing you finished"
    HomeSection.UNSEEN_FAVORITES -> "Favorites you haven't finished"
    HomeSection.GEMS -> "Rated 8 or higher, never played, in your library a while"
    HomeSection.READY -> "Films you haven't watched, best rated first"
    HomeSection.QUALITY -> "Your 4K HDR films and shows"
    HomeSection.COLLECTIONS -> "Film series, as your servers or Reflux group them"
    HomeSection.SHOWS -> "Every show"
    HomeSection.GENRES -> "Your library's biggest genres, a row each"
    HomeSection.MOVIES -> "Every film"
}
