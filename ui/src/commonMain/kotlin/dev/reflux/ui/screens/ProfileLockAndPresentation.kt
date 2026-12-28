package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.reflux.library.IdleLock
import dev.reflux.library.LibraryPresentation
import dev.reflux.library.OpeningPage
import dev.reflux.library.idleLock
import dev.reflux.library.libraryPresentation
import dev.reflux.library.locksOnLeaving
import dev.reflux.ui.components.Tab
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.chooseIdleLock
import dev.reflux.ui.state.chooseLockOnLeaving
import dev.reflux.ui.state.choosePresentation
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text

/** When the open profile asks for its PIN again, and whether leaving Reflux does (PROF-07). Only for a profile that has a PIN. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun IdleLockChoices(app: AppState, modifier: Modifier = Modifier) {
    run {
        val chosen by app.libraryState { idleLock() to locksOnLeaving() }
        val (idle, leaving) = chosen ?: (IdleLock.DEFAULT to false)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Ask for the PIN again", style = LocalTypography.current.bodyStrong)
            Text(
                "After this long without anything pressed or touched. It never asks while something plays, and starts counting when it stops.",
                style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (choice in IdleLock.entries) Tab(idleWords(choice), idle == choice, if (idle == choice) modifier else Modifier) { app.chooseIdleLock(choice) }
            }
            SwitchRow(
                "Also when Reflux is left",
                "Ask for the PIN when Reflux is sent to the background or the computer is locked, and show nothing of this profile in the list of recent applications.",
                leaving,
            ) { app.chooseLockOnLeaving(!leaving) }
        }
    }
}

internal fun idleWords(choice: IdleLock): String = when (choice.minutes) {
    null -> "Never"
    1 -> "1 minute"
    else -> "${choice.minutes} minutes"
}

/** How the library reads for this profile (PERS-01): poster size, shape, captions and the page Reflux opens on. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LibraryPresentationChoices(app: AppState, modifier: Modifier = Modifier) {
    run {
        val chosen by app.libraryState { libraryPresentation() }
        val now = chosen ?: LibraryPresentation()
        val layout = dev.reflux.ui.theme.LocalLayout.current
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Library", style = LocalTypography.current.bodyStrong)
            PicturedChoice("Poster size", posterSizes(layout), now.size, modifier) { app.choosePresentation(now.copy(size = it)) }
            PicturedChoice("Cards", cardShapes(layout), now.shape) { app.choosePresentation(now.copy(shape = it)) }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PicturedChoice("Captions", captionStyles(layout), now.captions) { app.choosePresentation(now.copy(captions = it)) }
                Text("Cards and captions are for your library's pages and Home's posters. A card without a caption still has its name read aloud.", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
            }
            Group("Open on", OpeningPage.entries.filter { it != OpeningPage.DOWNLOADS || dev.reflux.ui.state.Destination.Downloads in app.destinations }, now.opensOn, { it.name.lowercase().replaceFirstChar(Char::uppercase) }) { app.choosePresentation(now.copy(opensOn = it)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Group(title: String, options: List<T>, selected: T, words: (T) -> String, modifier: Modifier = Modifier, choose: (T) -> Unit) {
    Column(Modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (option in options) Tab(words(option), option == selected, if (option == selected) modifier else Modifier) { choose(option) }
        }
    }
}
