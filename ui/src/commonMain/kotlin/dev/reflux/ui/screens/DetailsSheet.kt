package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.TriggerOrigin
import dev.reflux.ui.components.FocusGlowReach
import dev.reflux.ui.components.FocusRoom
import dev.reflux.ui.components.focusRoom
import dev.reflux.ui.components.heading
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.PageSheet
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.Text

/**
 * What a sheet offers beneath its header, scrolling by itself where the window has not the height for all of it (B-312): in the column a
 * [DetailsSheet] gives its content.
 */
@Composable
internal fun ColumnScope.SheetChoices(spacing: Dp = 10.dp, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.weight(1f, fill = false).focusRoom(vertical = FocusGlowReach).verticalScroll(rememberScrollState()).padding(vertical = FocusRoom),
        verticalArrangement = Arrangement.spacedBy(spacing), content = content,
    )
}

/** Tags the sheet a details page opens over itself, for the tests that look for it. */
internal const val DETAILS_SHEET = "details-sheet"

/**
 * A sheet a work's page opens over itself: the choice of a season, what can be done about one episode, its artwork. The page
 * keeps it open for as long as this is drawn; it is shown over everything, navigation included, in the frame every choice over a
 * page has ([ChoiceSheet]): a sheet from a phone's bottom edge, a side panel, or a desktop's menu. Back, a tap outside it, a pull
 * down and its own name for a screen reader's dismiss close it; while it is open, focus is inside it.
 *
 * @param width its width as a desktop's menu.
 * @param header what heads it; its title by default.
 */
@Composable
internal fun DetailsSheet(
    app: AppState,
    title: String,
    onClose: () -> Unit,
    width: Dp = 360.dp,
    header: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    ClosesOnBack(app, onClose)
    // It rises from beneath the control that opened it (UX-11).
    val sheet = remember { PageSheet(TriggerOrigin.recent()) }
    val locals = currentCompositionLocalContext
    SideEffect {
        sheet.title = title
        sheet.width = width
        sheet.onClose = onClose
        sheet.locals = locals
        sheet.content = {
            if (header != null) header() else Text(title, Modifier.heading(), style = LocalTypography.current.title, maxLines = 2)
            content()
        }
    }
    DisposableEffect(sheet) {
        app.pageSheet = sheet
        onDispose { if (app.pageSheet === sheet) app.pageSheet = null }
    }
}
