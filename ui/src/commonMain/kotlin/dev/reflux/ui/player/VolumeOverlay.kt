package dev.reflux.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.SemanticAction
import dev.reflux.design.MaterialRole
import dev.reflux.design.Motion
import dev.reflux.design.PlayerChromeSpec
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.absorbsPointer
import dev.reflux.ui.state.PlaybackSession
import dev.reflux.ui.state.VolumeReading
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.TABULAR_FIGURES
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass
import dev.reflux.ui.theme.tween
import kotlin.math.roundToInt

internal const val VOLUME_PANEL = "volume-panel"
internal const val VOLUME_INDICATOR = "volume-indicator"

/** How long the vertical indicator stays after the last change of the volume. */
internal const val VOLUME_INDICATOR_REST_MS = 1_200L

/** The volume button's name: what it opens, and the level it is at, for a screen reader. */
internal fun VolumeReading.buttonName(): String = if (muted) "Volume, muted" else "Volume, $level percent"

/** What a screen reader is told as the volume changes with no controls on screen. */
internal fun VolumeReading.announcement(): String = if (muted) "Volume muted" else "Volume $level percent"

internal const val VOLUME_UNAVAILABLE = "System volume unavailable · Reflux volume"

/**
 * The volume overlay (D-59): a horizontal bar above the volume button, with the mute and the level as a number. It is drawn over
 * the controls' layout, not in it, and what it sets is the volume wherever [session] keeps it (the system's, or, said so, Reflux's own).
 */
@Composable
internal fun VolumePanel(session: PlaybackSession, reading: VolumeReading, chrome: PlayerChromeSpec, width: Dp, modifier: Modifier = Modifier) {
    val typography = LocalTypography.current
    Column(
        modifier.width(width).testTag(VOLUME_PANEL).cutsVideo()
            .glass(MaterialRole.MODAL, RoundedCornerShape(28.dp), tint = playerTint.copy(alpha = 0.92f))
            .absorbsPointer()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
                if (reading.shown == 0) Icon.VOLUME_MUTED else Icon.VOLUME,
                if (reading.muted) "Unmute" else "Mute",
                { session.handle(SemanticAction.MUTE) },
                size = chrome.buttonDp.dp,
            )
            VolumeBar(reading, onSet = session::setVolume, Modifier.weight(1f))
            Text(
                reading.shown.toString(),
                Modifier.width(40.dp).padding(end = 8.dp).clearAndSetSemantics { },
                style = typography.bodyStrong.copy(fontFeatureSettings = TABULAR_FIGURES, textAlign = TextAlign.End),
                maxLines = 1,
            )
        }
        // Said as it is: where the system's volume cannot be reached this is Reflux's own, and never shown as the system's.
        if (!reading.system) {
            Text(
                VOLUME_UNAVAILABLE,
                Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 6.dp),
                style = typography.caption,
                color = RefluxColors.contentSecondary,
                maxLines = 1,
            )
        }
    }
}

/** The bar: a click or a drag sets the level; a screen reader moves it in steps of five. */
@Composable
private fun VolumeBar(reading: VolumeReading, onSet: (Int) -> Unit, modifier: Modifier = Modifier) {
    var dragged by remember { mutableStateOf<Int?>(null) }
    val set by rememberUpdatedState(onSet)
    val level = dragged ?: reading.shown
    val fraction by animateFloatAsState(level / 100f, Motion.focusChange.tween())
    Canvas(
        modifier.height(32.dp)
            .semantics {
                contentDescription = "Volume"
                progressBarRangeInfo = ProgressBarRangeInfo(level.toFloat(), 0f..100f, steps = 19)
                stateDescription = if (reading.muted) "Muted" else "$level percent"
                setProgress { value ->
                    set(((value / 5f).roundToInt() * 5).coerceIn(0, 100))
                    true
                }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    fun at(x: Float) = ((x / size.width) * 100f).roundToInt().coerceIn(0, 100)
                    var value = at(down.position.x)
                    dragged = value
                    set(value)
                    drag(down.id) { moved ->
                        value = at(moved.position.x)
                        dragged = value
                        set(value)
                        moved.consume()
                    }
                    dragged = null
                }
            },
    ) {
        val y = size.height / 2
        val stroke = 6.dp.toPx()
        val x = size.width * fraction
        drawLine(States.layer(0.26f), Offset(0f, y), Offset(size.width, y), stroke, StrokeCap.Round)
        if (x > 0f) drawLine(Color.White, Offset(0f, y), Offset(x, y), stroke, StrokeCap.Round)
        drawCircle(Color.White, radius = 7.dp.toPx(), center = Offset(x.coerceIn(7.dp.toPx(), size.width - 7.dp.toPx()), y))
    }
}

/**
 * What a change of the volume shows while the controls are away (D-59): a slim vertical bar, the speaker, and the level, at the
 * left of the picture. It takes no focus and says nothing of itself: [announcement] is said by a node that was already there.
 */
@Composable
internal fun VolumeIndicator(reading: VolumeReading, chrome: PlayerChromeSpec, modifier: Modifier = Modifier) {
    val fraction by animateFloatAsState(reading.shown / 100f, Motion.focusChange.tween())
    val typography = LocalTypography.current
    Column(
        modifier.testTag(VOLUME_INDICATOR).cutsVideo()
            .glass(MaterialRole.MODAL, RoundedCornerShape(24.dp), tint = playerTint.copy(alpha = 0.92f))
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .clearAndSetSemantics { },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(if (reading.shown == 0) Icon.VOLUME_MUTED else Icon.VOLUME, size = (chrome.buttonDp * 0.6f).dp, tint = RefluxColors.contentPrimary)
        Canvas(Modifier.size(6.dp, 120.dp)) {
            val x = size.width / 2
            val stroke = size.width
            drawLine(States.layer(0.26f), Offset(x, 0f), Offset(x, size.height), stroke, StrokeCap.Round)
            if (fraction > 0f) drawLine(Color.White, Offset(x, size.height), Offset(x, size.height * (1f - fraction)), stroke, StrokeCap.Round)
        }
        Box(Modifier.width(36.dp), contentAlignment = Alignment.Center) {
            Text(reading.shown.toString(), style = typography.bodyStrong.copy(fontFeatureSettings = TABULAR_FIGURES), maxLines = 1)
        }
    }
}
