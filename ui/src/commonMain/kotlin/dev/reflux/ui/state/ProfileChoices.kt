package dev.reflux.ui.state

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import dev.reflux.design.LayoutProfile
import dev.reflux.library.IdleLock
import dev.reflux.library.LibraryPresentation
import dev.reflux.library.setIdleLock
import dev.reflux.library.setLibraryPresentation
import dev.reflux.library.setLocksOnLeaving
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// What a profile chooses about locking (PROF-07) and about how the library reads (PERS-01), and the parts a shell wires in.

/**
 * Tells the app that something was pressed, touched or moved, without taking it from whatever handles it: the idle time of a profile with
 * a PIN starts again ([AppState.noteActivity]). A shell puts it on the root of what it draws, once. Input that does not pass through the
 * window (a controller) is reported by [AppState.noteActivity] where the shell receives it.
 */
fun Modifier.idleLockActivity(app: AppState): Modifier =
    pointerInput(app) {
        awaitPointerEventScope { while (true) { awaitPointerEvent(PointerEventPass.Initial); app.noteActivity() } }
    }.onPreviewKeyEvent { app.noteActivity(); false }

internal fun AppState.chooseIdleLock(choice: IdleLock): Job = attempt("That couldn't be saved. Try again.") {
    read { setIdleLock(choice) }
    invalidate()
}

internal fun AppState.chooseLockOnLeaving(on: Boolean): Job = attempt("That couldn't be saved. Try again.") {
    read { setLocksOnLeaving(on) }
    invalidate()
}

internal fun AppState.choosePresentation(choice: LibraryPresentation): Job = attempt("That couldn't be saved. Try again.") {
    read { setLibraryPresentation(choice) }
    invalidate()
}

/**
 * The layout as the active profile's presentation asks (PERS-01): posters as large as it chose. The default is the layout itself, exactly:
 * a profile that chose nothing sees what it saw before there was a choice. Where the cards are laid out is the shell's; this is the one number
 * it needs.
 */
fun LayoutProfile.presented(choice: LibraryPresentation): LayoutProfile =
    if (choice.isDefault || choice.size.scale == 1f) this else copy(posterWidthDp = posterWidthDp * choice.size.scale)
