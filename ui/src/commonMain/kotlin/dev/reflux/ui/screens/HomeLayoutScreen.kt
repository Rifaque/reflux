package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import dev.reflux.ui.components.Tab
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.HomeLayoutModel
import dev.reflux.ui.state.homeLayoutModel
import dev.reflux.ui.state.kindWord
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.state.setHome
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
    val model = loaded ?: return
    val layout = model.layout
    val choices = model.choices
    var adding by rememberSaveable { mutableStateOf<String?>(null) }
    val items = choices.arrangement(layout)
    Page {
        item(key = "heading") { Heading("Home", "Choose which rows Home shows for this profile, in what order, and with which cards. What is in each row of Reflux's own is still chosen for you.") }
        items.forEachIndexed { index, entry ->
            item(key = entry.key) {
                Column2 {
                    val name = when (entry) {
                        is HomeItem.Section -> entry.section.title
                        is HomeItem.Chosen -> model.names[entry.key]?.first ?: entry.key
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        val on = when (entry) {
                            is HomeItem.Section -> entry.section !in layout.hidden
                            is HomeItem.Chosen -> !entry.row.hidden
                        }
                        SwitchRow(
                            name,
                            if (!on) "Hidden" else when (entry) {
                                is HomeItem.Section -> sectionNote(entry.section)
                                is HomeItem.Chosen -> chosenNote(entry.row, model)
                            },
                            on,
                            Modifier.weight(1f).then(if (index == 0) Modifier.initialFocus() else Modifier).testTag("row:${entry.key}"),
                        ) {
                            when (entry) {
                                is HomeItem.Section -> app.setHome(layout.toggled(entry.section), choices)
                                is HomeItem.Chosen -> app.setHome(layout, choices.toggled(entry.key))
                            }
                        }
                        IconButton(Icon.CHEVRON_UP, "Move $name up", { choices.moved(layout, entry.key, -1).let { (l, c) -> app.setHome(l, c) } }, size = 40.dp, iconSize = 16.dp, enabled = index > 0, tint = RefluxColors.contentSecondary)
                        IconButton(Icon.CHEVRON_DOWN, "Move $name down", { choices.moved(layout, entry.key, 1).let { (l, c) -> app.setHome(l, c) } }, size = 40.dp, iconSize = 16.dp, enabled = index < items.lastIndex, tint = RefluxColors.contentSecondary)
                        if (entry is HomeItem.Chosen) IconButton(Icon.CLOSE, "Take $name off Home", { app.setHome(layout, choices.without(entry.key)) }, size = 40.dp, iconSize = 16.dp, tint = RefluxColors.contentSecondary)
                    }
                    CardStyle(name, entry, choices) { wide -> app.setHome(layout, choices.cards(entry.cardsKey(), wide)) }
                }
            }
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
                    app.setHome(layout, choices.genre(genre.name, !shown, genre.automatic))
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
                                "${collection.name} · ${collection.kindWord}", { adding = null; app.setHome(layout, choices.with(ChosenRow.collection(collection.id, null), layout)) },
                                Modifier.testTag("choose:${collection.id}"), icon = Icon.PLUS, style = ButtonStyle.QUIET, name = "Add ${collection.name} to Home",
                            )
                        }
                    }
                    "place" -> {
                        if (model.places.isEmpty()) Text("Pin a library in Sources first, or every one you pinned is on Home already.", color = RefluxColors.contentSecondary)
                        model.places.forEach { place ->
                            Button(
                                "${place.name} · ${place.sourceName}", { adding = null; app.setHome(layout, choices.with(ChosenRow.place(place.pin.scope, null), layout)) },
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
                        "Restore recommended order", { adding = null; app.setHome(layout.withRecommendedOrder(), choices) }, Modifier.testTag("restore-order"),
                        style = ButtonStyle.QUIET, icon = Icon.CHEVRON_UP, enabled = layout.order != HomeSection.RECOMMENDED_ORDER,
                    )
                    Button(
                        "Restore recommended visibility", { adding = null; app.setHome(layout.withRecommendedVisibility(), choices) }, Modifier.testTag("restore-visibility"),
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
                    "Reset Home", { adding = null; app.setHome(HomeLayout.DEFAULT, HomeChoices.NONE) }, Modifier.padding(top = 12.dp).testTag("reset"), style = ButtonStyle.QUIET,
                    enabled = !layout.isDefault || !choices.isDefault, name = "Reset Home to its default",
                )
                Text(
                    "Puts the rows back in Reflux's order, all shown, with their usual cards, and takes off the rows and genres you added or switched. Your collections and pinned libraries are not touched.",
                    style = LocalTypography.current.caption, color = RefluxColors.contentTertiary,
                )
            }
        }
    }
}

@Composable
private fun Column2(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) =
    androidx.compose.foundation.layout.Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)

private fun HomeItem.cardsKey(): String = key

/** Poster or wide cards for one row; a row of progress is wide by itself, the others are posters. */
@Composable
private fun CardStyle(name: String, entry: HomeItem, choices: HomeChoices, onChoose: (Boolean?) -> Unit) {
    val usual = entry is HomeItem.Section && entry.section.usuallyWide
    val wide = choices.cardsOf(entry.cardsKey()) ?: usual
    Row(Modifier.padding(start = 8.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Cards", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, modifier = Modifier.padding(end = 6.dp))
        Tab("Posters", !wide, Modifier.semantics { contentDescription = "Poster cards for $name" }.testTag("posters:${entry.key}"), compact = true) { onChoose(if (usual) false else null) }
        Tab("Wide", wide, Modifier.semantics { contentDescription = "Wide cards for $name" }.testTag("wide:${entry.key}"), compact = true) { onChoose(if (usual) null else true) }
    }
}

private fun chosenNote(row: ChosenRow, model: HomeLayoutModel): String {
    val gone = model.names[row.key]?.second == true
    return when {
        gone && row.kind == ChosenRow.Kind.COLLECTION -> "Deleted. Nothing is shown until it is back or you take it off"
        gone -> "No longer there. Nothing is shown until it is back or you take it off"
        row.kind == ChosenRow.Kind.COLLECTION -> "Your collection's titles"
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
    HomeSection.COLLECTIONS -> "Film series you have more than one of"
    HomeSection.SHOWS -> "Every show"
    HomeSection.GENRES -> "Your library's biggest genres, a row each"
    HomeSection.MOVIES -> "Every film"
}
