package dev.reflux.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.focusGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.reflux.design.MaterialRole
import dev.reflux.design.Motion
import dev.reflux.ui.LocalChromeInsets
import dev.reflux.ui.components.absorbsPointer
import dev.reflux.ui.components.focusPanel
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.pane
import dev.reflux.ui.state.AppState
import dev.reflux.ui.theme.LocalMotion
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass
import dev.reflux.ui.theme.tween
import dev.reflux.ui.components.TriggerOrigin
import dev.reflux.ui.components.growsFrom
import dev.reflux.ui.theme.unlessStill

/** Tags the sheet a details page opens over itself, for the tests that look for it. */
internal const val DETAILS_SHEET = "details-sheet"

/**
 * A sheet over a work's page, above the navigation: the choice of a season, or what can be done about one episode. Back, a
 * tap outside it, and its own name for a screen reader's dismiss close it; while it is open, focus is inside it.
 */
@Composable
internal fun DetailsSheet(app: AppState, title: String, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ClosesOnBack(app, onClose)
    BoxWithConstraints(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { onClose() } }) {
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().background(RefluxColors.background.copy(alpha = 0.5f)))
        val travel = LocalMotion.current.sheetTravel
        val shown = remember { MutableTransitionState(false).apply { targetState = true } }
        // It rises from beneath the control that opened it (UX-11).
        val opener = remember { TriggerOrigin.recent() }
        AnimatedVisibility(
            shown,
            Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(Motion.sheetEnter.tween()) + slideInVertically(Motion.sheetEnter.tween()) { (it * travel).toInt() }.unlessStill(),
        ) {
            Column(
                Modifier.padding(horizontal = 8.dp).padding(bottom = LocalChromeInsets.current.bottom + 8.dp)
                    .widthIn(max = 640.dp).fillMaxWidth().heightIn(max = maxHeight * 0.78f)
                    .growsFrom(opener, bottomAnchored = true)
                    .testTag(DETAILS_SHEET).glass(MaterialRole.MODAL, Shapes.xlarge).absorbsPointer()
                    .pane(title, onClose).focusPanel().focusGroup()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(title, Modifier.heading(), style = LocalTypography.current.title, maxLines = 2)
                content()
            }
        }
    }
}
