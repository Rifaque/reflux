package dev.reflux.ui.state

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A sheet a page opens over itself (a show's seasons, what can be done about an episode, a work's artwork). The page keeps it,
 * and says what is in it; it is drawn over everything, navigation included, in the frame every choice over a page has
 * ([dev.reflux.ui.screens.ChoiceSheet]), with what the page provides to what it draws.
 *
 * @property anchor what opened it, which it rises or grows from.
 */
class PageSheet(val anchor: Rect?) {
    var title by mutableStateOf("")
    var width by mutableStateOf(360.dp)

    /** It is a question to be answered before anything else, and not choices beside the page: in the middle of the window, or from a phone's bottom edge. */
    var asks by mutableStateOf(false)
    var onClose by mutableStateOf<() -> Unit>({})
    var locals by mutableStateOf<CompositionLocalContext?>(null)
    var content by mutableStateOf<@Composable ColumnScope.() -> Unit>({})
}
