package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.reflux.library.CaptionStyle
import dev.reflux.library.CardShape
import dev.reflux.library.IdleLock
import dev.reflux.library.LibraryPresentation
import dev.reflux.library.OpeningPage
import dev.reflux.library.PosterSize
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
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Library", style = LocalTypography.current.bodyStrong)
            Group("Poster size", PosterSize.entries, now.size, modifier = modifier, words = { it.name.lowercase().replaceFirstChar(Char::uppercase) }) { app.choosePresentation(now.copy(size = it)) }
            Group("Cards", CardShape.entries, now.shape, { if (it == CardShape.POSTER) "Posters" else "Wide" }) { app.choosePresentation(now.copy(shape = it)) }
            Group(
                "Captions", CaptionStyle.entries, now.captions,
                { when (it) { CaptionStyle.TITLE_AND_YEAR -> "Title and year"; CaptionStyle.TITLE -> "Title"; CaptionStyle.NONE_ON_HOVER -> "None, shown when pointed at" } },
            ) { app.choosePresentation(now.copy(captions = it)) }
            Text("Without a caption a work's name is still read aloud, and cards keep their size to touch.", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
            Group("Open on", OpeningPage.entries, now.opensOn, { it.name.lowercase().replaceFirstChar(Char::uppercase) }) { app.choosePresentation(now.copy(opensOn = it)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Group(title: String, options: List<T>, selected: T, words: (T) -> String, modifier: Modifier = Modifier, choose: (T) -> Unit) {
    Column(Modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (option in options) Tab(words(option), option == selected, if (option == selected) modifier else Modifier) { choose(option) }
        }
    }
}
