package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.reflux.library.MoveReport
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.InputKind
import dev.reflux.ui.components.SectionHeader
import dev.reflux.ui.components.Tab
import dev.reflux.ui.components.TextInput
import dev.reflux.ui.components.announces
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.DEFAULT_PLACE
import dev.reflux.ui.state.FolderLine
import dev.reflux.ui.state.FolderOutcome
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.Problems
import dev.reflux.ui.state.StoragePlaces
import dev.reflux.ui.state.checkDownloadStorage
import dev.reflux.ui.state.folderName
import dev.reflux.ui.state.moveCopiesTo
import dev.reflux.ui.state.moved
import dev.reflux.ui.state.useDownloadsFolder
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import kotlinx.coroutines.delay

// Where copies are kept (DOWN-05): the folder new copies go to, where the copies are now, and moving them. Only where the viewer may choose
// (a desktop); elsewhere the folder stays the application's own and this page says nothing of it.

/** How often the page looks again for a drive that came or went, while one is in use. */
private const val LOOK_AGAIN_MS = 4_000L

/** The width from which the field for a folder and its button stand side by side. */
private val FIELD_AND_BUTTON = 420.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FolderChoice(app: AppState, places: StoragePlaces, modifier: Modifier = Modifier) {
    // A drive that is in use may be pulled or pushed back in while the page is open: it is looked at again, and the page follows.
    LaunchedEffect(places.inUse) {
        while (places.inUse) {
            delay(LOOK_AGAIN_MS)
            app.checkDownloadStorage()
        }
    }
    var typed by remember { mutableStateOf("") }
    var said by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }
    var moving by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val use: (String?) -> Unit = { parent ->
        checking = true
        app.useDownloadsFolder(parent) { outcome ->
            checking = false
            said = when (outcome) {
                is FolderOutcome.Using -> {
                    typed = ""
                    if (outcome.folder == null) "New copies are kept where Reflux keeps them." else "New copies are kept in ${folderName(outcome.folder)}."
                }
                is FolderOutcome.Refused -> outcome.why
                FolderOutcome.Unavailable -> "This device keeps its copies in one place."
            }
        }
    }
    Titled("Where copies are kept") { Column(InCard.fillMaxWidth().padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "New copies go to the folder you choose; copies you already have stay where they are until you move them. Reflux makes a folder of its own there and never removes anything else from it.",
            style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
        )
        val destination = places.chosen?.takeUnless { places.chosenAway }
        Text("New copies go to", style = LocalTypography.current.bodyStrong)
        Text(
            (destination?.let(::folderName) ?: DEFAULT_PLACE) + (places.freeBytes?.let { "  ·  ${Formatting.size(it)} free" } ?: ""),
            style = LocalTypography.current.body, color = RefluxColors.contentSecondary, figures = true,
        )
        if (places.chosenAway) {
            Text(
                "${folderName(places.chosen.orEmpty())} isn't connected. New copies are made on this device until it is, and then go there again.",
                style = LocalTypography.current.caption, color = RefluxColors.unavailable,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Tab("On this device", places.chosen == null, modifier) { if (places.chosen != null) use(null) }
            for (suggestion in places.suggestions) Tab(suggestion.label, places.chosen != null && folderName(places.chosen).startsWith(folderName(suggestion.path), ignoreCase = true)) { use(suggestion.path) }
        }
        Column {
            BoxWithConstraints {
                val field: @Composable (Modifier) -> Unit = { width ->
                    TextInput(
                        typed, { typed = it; said = null }, "Another folder", width, kind = InputKind.NAME, placeholder = "A folder on another drive",
                        last = true, enabled = !checking, onDone = { if (typed.isNotBlank()) use(typed) },
                    )
                }
                val useIt: @Composable () -> Unit = {
                    Button("Use this folder", { use(typed) }, icon = Icon.FOLDER, enabled = typed.isNotBlank() && !checking, busy = checking, style = ButtonStyle.QUIET)
                }
                // Beside the button a path has too little room in a narrow window.
                if (maxWidth < FIELD_AND_BUTTON) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { field(Modifier.fillMaxWidth()); useIt() }
                else Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = androidx.compose.ui.Alignment.Bottom) { field(Modifier.weight(1f)); useIt() }
            }
            // Said as it changes, to a screen reader as to the eye: what came of the folder, or of the move. No line is kept for it.
            Box(Modifier.announces(said)) {
                said?.let { Text(it, Modifier.padding(top = 10.dp), style = LocalTypography.current.caption, color = if (it.startsWith("New copies")) RefluxColors.contentSecondary else RefluxColors.unavailable) }
            }
        }

        if (places.lines.isNotEmpty()) {
            Text("Where your copies are now", Modifier.padding(top = 6.dp), style = LocalTypography.current.bodyStrong)
            places.lines.forEach { PlaceLine(it) }
            if (places.awayCopies > 0) {
                Text(
                    "Copies on a drive that isn't connected show as away, and come back when it is. Nothing is removed.",
                    style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
                )
            }
            MoveCopies(app, places, destination, moving, { moving = it }) { said = Problems.moved(it) }
        }
    } }
}

@Composable
private fun PlaceLine(line: FolderLine) {
    val words = listOfNotNull(
        if (line.copies == 1) "1 copy" else "${line.copies} copies",
        Formatting.size(line.bytes),
        "not connected".takeIf { line.away },
    ).joinToString("  ·  ")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(line.folder?.let(::folderName) ?: DEFAULT_PLACE, Modifier.weight(1f), style = LocalTypography.current.body, color = RefluxColors.contentSecondary, shortenInMiddle = line.folder != null)
        Text(words, style = LocalTypography.current.body, color = if (line.away) RefluxColors.unavailable else RefluxColors.contentPrimary, figures = true)
    }
}

/** Moving the copies to where new ones go: offered when some are elsewhere, and says why when it cannot be done now. */
@Composable
private fun MoveCopies(app: AppState, places: StoragePlaces, destination: String?, moving: Pair<Int, Int>?, setMoving: (Pair<Int, Int>?) -> Unit, told: (MoveReport) -> Unit) {
    val elsewhere = places.lines.filter { it.folder != destination && !it.away }.sumOf { it.copies }
    if (elsewhere == 0 && moving == null) return
    val blocked = if (places.chosenAway) "Connect ${folderName(places.chosen.orEmpty())} to move copies there." else null
    Text(
        "Moving copies each copy whole to the new place before the old one is removed, so stopping it, or the drive going, loses nothing.",
        style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Button(
            moving?.let { (done, of) -> "Moving $done of $of" } ?: "Move $elsewhere ${if (elsewhere == 1) "copy" else "copies"} to ${destination?.let(::folderName) ?: "this device"}",
            { setMoving(0 to elsewhere); app.moveCopiesTo(destination, { done, of -> setMoving(done to of) }) { setMoving(null); told(it) } },
            icon = Icon.FOLDER, enabled = blocked == null && moving == null, busy = moving != null, style = ButtonStyle.QUIET,
        )
        blocked?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
    }
}
