package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.reflux.library.HomeLayout
import dev.reflux.library.HomeSection
import dev.reflux.library.profileSetting
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.theme.RefluxColors

/**
 * Home's rows for the open profile (RC 1 Part 2, L; docs/product/NAVIGATION.md, "Home"): each kind of row shown or hidden, and
 * moved up or down, and a reset. Bounded on purpose: the rows are Reflux's own, chosen by its rules; a profile only picks which
 * of them it wants and in what order. The hero is not a row and stays.
 */
@Composable
internal fun HomeLayoutScreen(app: AppState) {
    val stored by app.libraryState(app.revision) { HomeLayout.decode(profileSetting(HomeLayout.KEY)) }
    val layout = stored ?: return
    Page {
        item(key = "heading") { Heading("Home", "Choose which rows Home shows for this profile, and their order. What is in each row is still chosen for you.") }
        layout.order.forEachIndexed { index, section ->
            item(key = section.key) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    SwitchRow(
                        section.title,
                        if (section in layout.hidden) "Hidden" else sectionNote(section),
                        section !in layout.hidden,
                        Modifier.weight(1f).then(if (index == 0) Modifier.initialFocus() else Modifier),
                    ) { app.setHomeLayout(layout.toggled(section)) }
                    IconButton(Icon.CHEVRON_UP, "Move ${section.title} up", { app.setHomeLayout(layout.moved(section, -1)) }, size = 40.dp, iconSize = 16.dp, enabled = index > 0, tint = RefluxColors.contentSecondary)
                    IconButton(Icon.CHEVRON_DOWN, "Move ${section.title} down", { app.setHomeLayout(layout.moved(section, 1)) }, size = 40.dp, iconSize = 16.dp, enabled = index < layout.order.lastIndex, tint = RefluxColors.contentSecondary)
                }
            }
        }
        item(key = "reset") {
            Button("Reset to default", { app.setHomeLayout(HomeLayout.DEFAULT) }, Modifier.padding(top = 12.dp), style = ButtonStyle.QUIET, enabled = !layout.isDefault)
        }
    }
}

/** What a row holds, said under its name where it is shown. */
private fun sectionNote(section: HomeSection): String = when (section) {
    HomeSection.CONTINUE -> "What you're in the middle of"
    HomeSection.RECENT -> "The newest in your library"
    HomeSection.FAVORITES -> "What you've marked as a favorite"
    HomeSection.NEW_EPISODES -> "Shows you've started that got something new"
    HomeSection.WATCHED -> "What you finished lately"
    HomeSection.BECAUSE -> "More like the last thing you finished"
    HomeSection.UNSEEN_FAVORITES -> "Favorites you haven't finished"
    HomeSection.GEMS -> "Well rated, never played, in your library a while"
    HomeSection.READY -> "Films you haven't watched, best first"
    HomeSection.QUALITY -> "Your 4K HDR films and shows"
    HomeSection.COLLECTIONS -> "Film series you have more than one of"
    HomeSection.SHOWS -> "Every show"
    HomeSection.GENRES -> "Your library's biggest genres, a row each"
    HomeSection.MOVIES -> "Every film"
}
