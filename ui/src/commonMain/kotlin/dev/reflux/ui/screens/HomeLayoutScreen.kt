package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.library.ChosenRow
import dev.reflux.library.HomeChoices
import dev.reflux.library.HomeItem
import dev.reflux.library.HomeLayout
import dev.reflux.library.HomeSection
import dev.reflux.library.MediaCollection
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.HomeLayoutModel
import dev.reflux.ui.state.homeLayoutModel
import dev.reflux.ui.state.origin
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.state.changeHome
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text

/**
 * Home's rows for the open profile (RC 1 Part 2, L; HOME-03; docs/product/NAVIGATION.md, "Home"): each kind of row shown or hidden,
 * moved up or down, and given poster or wide cards; collections, smart collections and pinned libraries added as rows of their
 * own; single genres on or off; and a reset that says what it changes. What is in a row of Reflux's own is still chosen for you.
 * The hero is not a row and stays.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HomeLayoutScreen(app: AppState) {
    val loaded by app.libraryState { homeLayoutModel() }
    // Nothing moves under a press (B-227): what an earlier press changed is shown once this one is let go, so a row moved up does not
    // leave the pointer or the finger that is pressing its button. Each change is made on what is kept, not on what is shown.
    var pressing by remember { mutableStateOf(false) }
    val held = remember { arrayOfNulls<HomeLayoutModel>(1) }
    val model = (held[0]?.takeIf { pressing } ?: loaded)?.also { held[0] = it } ?: return
    val layout = model.layout
    val choices = model.choices
    var adding by rememberSaveable { mutableStateOf<String?>(null) }
    // The row whose sheet is open: its cards, its place, taking it off Home.
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val items = choices.arrangement(layout)
    items.firstOrNull { it.key == open }?.let { entry ->
        val shownRows = items.filter { it.shown(layout) }
        val at = shownRows.indexOfFirst { it.key == entry.key }
        HomeRowSheet(app, entry, model, at, shownRows.size) { open = null }
    }
    // Watched, never taken: every press still reaches what it is on.
    Box(
        Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) pressing = awaitPointerEvent(PointerEventPass.Initial).changes.any { it.pressed }
            }
        },
    ) {
        Page {
            item(key = "heading") { Heading("Home", "Choose which rows Home shows for this profile, in what order, and with which cards. What is in each row of Reflux's own is still chosen for you.") }
            val shownRows = items.filter { it.shown(layout) }
            val hiddenRows = items.filter { !it.shown(layout) }
            item(key = "on-home") { Section("On Home") }
            shownRows.forEachIndexed { index, entry ->
                item(key = entry.key) {
                    val name = entry.name(model)
                    HomeRowLine(
                        name, entry.note(model), wide = entry.wide(choices), first = index == 0, last = index == shownRows.lastIndex,
                        Modifier.then(if (index == 0) Modifier.initialFocus() else Modifier).testTag("row:${entry.key}"),
                        onMove = { by -> app.changeHome { l, c -> c.moved(l, entry.key, by) } },
                        onRemove = { app.changeHome { l, c -> entry.hiddenIn(l, c) } },
                    ) { open = entry.key }
                }
            }
            if (hiddenRows.isNotEmpty()) {
                item(key = "off-home") { Section("Not on Home") }
                hiddenRows.forEach { entry ->
                    item(key = entry.key) {
                        val name = entry.name(model)
                        HiddenRowLine(name, entry.note(model), Modifier.testTag("row:${entry.key}")) { app.changeHome { l, c -> entry.shownIn(l, c) } }
                    }
                }
            }
            item(key = "repeats") {
                SwitchRow(
                    "Show each title once", "A film or show is left out of a row when a row above it has it. Continue Watching, New Episodes and collections stay whole.",
                    choices.noRepeats, Modifier.padding(top = 12.dp).testTag("no-repeats"),
                ) { app.changeHome { l, c -> l to c.copy(noRepeats = !c.noRepeats) } }
            }
            item(key = "genres") {
                Column2 {
                    Section("Genres")
                    Text("Switch single genres on or off. Rows of the biggest ones are shown by themselves; \"Genres\" above hides them all.", color = RefluxColors.contentSecondary)
                }
            }
            model.genres.forEach { genre ->
                item(key = "genre:${genre.name}") {
                    val shown = choices.showsGenre(genre.name, genre.automatic)
                    SwitchRow(genre.name, if (genre.automatic) "One of your biggest genres" else "Not shown unless you switch it on", shown, Modifier.testTag("genre:${genre.name}")) {
                        app.changeHome { l, c -> l to c.genre(genre.name, !c.showsGenre(genre.name, genre.automatic), genre.automatic) }
                    }
                }
            }
            item(key = "add") {
                Column2 {
                    Section("Add a row")
                    Text("A collection, a smart collection or a library you pinned can be a row of Home.", color = RefluxColors.contentSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button("Add a collection", { adding = if (adding == "collection") null else "collection" }, Modifier.testTag("add-collection"), icon = Icon.LIBRARY)
                        Button("Add a pinned library", { adding = if (adding == "place") null else "place" }, Modifier.testTag("add-place"), icon = Icon.PIN)
                    }
                    when (adding) {
                        "collection" -> {
                            if (model.collections.isEmpty()) {
                                Text("Every collection you have is on Home already, or you have none yet.", color = RefluxColors.contentSecondary)
                                Button("Collections", { app.go(Destination.Collections) }, style = ButtonStyle.QUIET, icon = Icon.LIBRARY)
                            }
                            model.collections.forEach { collection ->
                                Button(
                                    "${collection.name} · ${collection.origin}", { adding = null; app.changeHome { l, c -> l to c.with(ChosenRow.collection(collection.id, null), l) } },
                                    Modifier.testTag("choose:${collection.id}"), icon = Icon.PLUS, style = ButtonStyle.QUIET, name = "Add ${collection.name} to Home",
                                )
                            }
                        }
                        "place" -> {
                            if (model.places.isEmpty()) Text("Pin a library in Sources first, or every one you pinned is on Home already.", color = RefluxColors.contentSecondary)
                            model.places.forEach { place ->
                                Button(
                                    "${place.name} · ${place.sourceName}", { adding = null; app.changeHome { l, c -> l to c.with(ChosenRow.place(place.pin.scope, null), l) } },
                                    Modifier.testTag("choose:${place.name}"), icon = Icon.PLUS, style = ButtonStyle.QUIET, name = "Add ${place.name} to Home",
                                )
                            }
                        }
                    }
                }
            }
            item(key = "restore") {
                Column2 {
                    Section("Recommended")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            "Restore recommended order", { adding = null; app.changeHome { l, c -> l.withRecommendedOrder() to c } }, Modifier.testTag("restore-order"),
                            style = ButtonStyle.QUIET, icon = Icon.CHEVRON_UP, enabled = layout.order != HomeSection.RECOMMENDED_ORDER,
                        )
                        Button(
                            "Restore recommended visibility", { adding = null; app.changeHome { l, c -> l.withRecommendedVisibility() to c } }, Modifier.testTag("restore-visibility"),
                            style = ButtonStyle.QUIET, icon = Icon.WATCHED, enabled = layout.hidden.isNotEmpty(),
                        )
                    }
                    Text(
                        "The recommended order puts Reflux's own rows where Reflux puts them; rows you added stay after the row they follow. The recommended visibility shows every row again. Neither changes your cards or the rows you added.",
                        style = LocalTypography.current.caption, color = RefluxColors.contentTertiary,
                    )
                }
            }
            item(key = "reset") {
                Column2 {
                    Button(
                        "Reset Home", { adding = null; app.changeHome { _, _ -> HomeLayout.DEFAULT to HomeChoices.NONE } }, Modifier.padding(top = 12.dp).testTag("reset"), style = ButtonStyle.QUIET,
                        enabled = !layout.isDefault || !choices.isDefault, name = "Reset Home to its default",
                    )
                    Text(
                        "Puts the rows back in Reflux's order, all shown, with their usual cards, takes off the rows and genres you added or switched, and shows a title in more than one row again. Your collections and pinned libraries are not touched.",
                        style = LocalTypography.current.caption, color = RefluxColors.contentTertiary,
                    )
                }
            }
        }
    }
}

@Composable
private fun Column2(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) =
    androidx.compose.foundation.layout.Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)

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
 * A row that is on Home, as one line: its name and what it holds, how its cards look, and the way to its sheet. A screen reader is
 * offered moving it up or down and taking it off Home without opening the sheet.
 */
@Composable
private fun HomeRowLine(
    name: String,
    note: String,
    wide: Boolean,
    first: Boolean,
    last: Boolean,
    modifier: Modifier,
    onMove: (Int) -> Unit,
    onRemove: () -> Unit,
    onOpen: () -> Unit,
) {
    val cards = if (wide) "Wide cards" else "Poster cards"
    dev.reflux.ui.components.Pressable(
        onOpen,
        modifier.fillMaxWidth().semantics {
            contentDescription = "$name, $note, ${cards.lowercase()}"
            customActions = listOfNotNull(
                androidx.compose.ui.semantics.CustomAccessibilityAction("Move $name up") { onMove(-1); true }.takeIf { !first },
                androidx.compose.ui.semantics.CustomAccessibilityAction("Move $name down") { onMove(1); true }.takeIf { !last },
                androidx.compose.ui.semantics.CustomAccessibilityAction("Remove $name from Home") { onRemove(); true },
            )
        },
        dev.reflux.ui.theme.Shapes.medium,
        lift = 0f,
        actionLabel = "Change $name",
    ) { active ->
        Row(
            Modifier.fillMaxWidth().background(dev.reflux.ui.theme.States.layer(if (active) 0.07f else 0.03f)).padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.layout.Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(name, style = LocalTypography.current.bodyStrong, maxLines = 2)
                Text(note, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1)
            }
            CardsSketch(wide, Modifier.clearAndSetSemantics { })
            dev.reflux.ui.components.Icon(Icon.CHEVRON_RIGHT, size = 18.dp, tint = RefluxColors.contentTertiary)
        }
    }
}

/** A row that is not on Home: its name and what it would hold, and the way to put it back. */
@Composable
private fun HiddenRowLine(name: String, note: String, modifier: Modifier, onAdd: () -> Unit) {
    Row(
        modifier.fillMaxWidth().padding(start = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.layout.Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, style = LocalTypography.current.bodyStrong, color = RefluxColors.contentSecondary, maxLines = 2)
            Text(note, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
        }
        IconButton(Icon.PLUS, "Add $name to Home", onAdd, size = 48.dp, iconSize = 20.dp)
    }
}

/** How a row's cards look, drawn small: three posters, or two wide cards. */
@Composable
private fun CardsSketch(wide: Boolean, modifier: Modifier = Modifier, scale: Float = 1f) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy((3 * scale).dp), verticalAlignment = Alignment.CenterVertically) {
        val shape = androidx.compose.foundation.shape.RoundedCornerShape((2 * scale).dp)
        repeat(if (wide) 2 else 3) {
            Box(
                Modifier.width(((if (wide) 16 else 8) * scale).dp).height((12 * scale).dp)
                    .background(RefluxColors.contentTertiary.copy(alpha = 0.55f), shape),
            )
        }
    }
}

/**
 * One row's sheet: what it holds, its cards chosen by how they look, its place on Home, and taking it off. It stays open while the
 * row is moved, so it can be moved again.
 */
@Composable
private fun HomeRowSheet(app: AppState, entry: HomeItem, model: HomeLayoutModel, at: Int, count: Int, onClose: () -> Unit) {
    val name = entry.name(model)
    val choices = model.choices
    val wide = entry.wide(choices)
    val usual = entry is HomeItem.Section && entry.section.usuallyWide
    DetailsSheet(app, name, onClose, width = 380.dp, header = {
        androidx.compose.foundation.layout.Column(Modifier.fillMaxWidth().padding(bottom = 4.dp).heading().semantics(mergeDescendants = true) { }, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, style = LocalTypography.current.title, maxLines = 2)
            Text(entry.note(model), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 2)
        }
    }) {
        SheetChoices {
            Text("Cards", Modifier.heading(), style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary)
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CardsChoice("Posters", false, !wide, "Poster cards for $name", Modifier.weight(1f).testTag("posters:${entry.key}")) {
                    app.changeHome { l, c -> l to c.cards(entry.cardsKey(), if (usual) false else null) }
                }
                CardsChoice("Wide", true, wide, "Wide cards for $name", Modifier.weight(1f).testTag("wide:${entry.key}")) {
                    app.changeHome { l, c -> l to c.cards(entry.cardsKey(), if (usual) null else true) }
                }
            }
            if (at >= 0) {
                if (at > 0) SheetAction(Icon.CHEVRON_UP, "Move up", "Now ${at + 1} of $count") { app.changeHome { l, c -> c.moved(l, entry.key, -1) } }
                if (at < count - 1) SheetAction(Icon.CHEVRON_DOWN, "Move down", if (at == 0) "Now first" else null) { app.changeHome { l, c -> c.moved(l, entry.key, 1) } }
                SheetAction(Icon.EYE_OFF, "Remove from Home", if (entry is HomeItem.Chosen) "Nothing is deleted. You can add it again" else "Nothing is deleted. It waits under Not on Home") {
                    onClose()
                    app.changeHome { l, c -> entry.hiddenIn(l, c) }
                }
            }
        }
    }
}

/** One of a row's two looks, shown as it looks: chosen, it is lit and checked. */
@Composable
private fun CardsChoice(label: String, wide: Boolean, chosen: Boolean, name: String, modifier: Modifier, onChoose: () -> Unit) {
    dev.reflux.ui.components.Pressable(
        onChoose,
        modifier.semantics {
            contentDescription = name
            selected = chosen
        },
        dev.reflux.ui.theme.Shapes.medium,
        lift = 0f,
        role = androidx.compose.ui.semantics.Role.RadioButton,
    ) { active ->
        androidx.compose.foundation.layout.Column(
            Modifier.fillMaxWidth().background(dev.reflux.ui.theme.States.layer(if (chosen) dev.reflux.design.StateLayers.SELECTED else if (active) 0.07f else 0.03f))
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
