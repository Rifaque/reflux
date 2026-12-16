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
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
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
import dev.reflux.core.playback.SubtitleStyle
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
 * What a change of the volume shows while the controls are away (D-59): a small speaker and a short bar at the bottom right of
 * the picture, and nothing behind them. It reads over any picture by a soft dark edge round the strokes, as a caption does,
 * not by a surface. It takes no focus and says nothing of itself: [announcement] is said by a node that was already there.
 */
@Composable
internal fun VolumeIndicator(reading: VolumeReading, modifier: Modifier = Modifier) {
    val fraction by animateFloatAsState(reading.shown / 100f, Motion.focusChange.tween())
    Row(
        modifier.testTag(VOLUME_INDICATOR).cutsVideo().clearAndSetSemantics { },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            // The edge: the glyph again in shadow, a pixel round it.
            for ((dx, dy) in EDGE) {
                SpeakerGlyph(reading, Color.Black.copy(alpha = 0.55f), Modifier.offset(dx.dp, dy.dp))
            }
            SpeakerGlyph(reading, Color.White)
        }
        Canvas(Modifier.size(INDICATOR_BAR_WIDTH_DP.dp, 8.dp).testTag(VOLUME_INDICATOR_BAR)) {
            val y = size.height / 2
            val stroke = 3.dp.toPx()
            val end = size.width - stroke / 2
            val x = stroke / 2 + (end - stroke / 2) * fraction
            drawLine(Color.Black.copy(alpha = 0.6f), Offset(stroke / 2, y), Offset(end, y), stroke + 3.dp.toPx(), StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.28f), Offset(stroke / 2, y), Offset(end, y), stroke, StrokeCap.Round)
            if (fraction > 0f) drawLine(Color.White, Offset(stroke / 2, y), Offset(x, y), stroke, StrokeCap.Round)
        }
    }
}

/** Muted, low (the inner wave only) or high (both). */
@Composable
private fun SpeakerGlyph(reading: VolumeReading, tint: Color, modifier: Modifier = Modifier) {
    val size = 22.dp
    when {
        reading.shown == 0 -> Icon(Icon.VOLUME_MUTED, modifier, size, tint)
        // The outer wave is cut away: the icon's own drawing, less its last arc.
        reading.shown < LOW_VOLUME -> Box(modifier.size(size).clipToBounds().drawWithContent { clipRect(right = this.size.width * 19.5f / 24f) { this@drawWithContent.drawContent() } }) {
            Icon(Icon.VOLUME, Modifier, size, tint)
        }
        else -> Icon(Icon.VOLUME, modifier, size, tint)
    }
}

private val EDGE = listOf(0 to 1, 1 to 0, -1 to 0, 0 to -1, 1 to 1, -1 to 1)
private const val LOW_VOLUME = 40
private const val INDICATOR_BAR_WIDTH_DP = 64f
internal const val VOLUME_INDICATOR_BAR = "volume-indicator-bar"

/**
 * How far the indicator sits above the window's bottom: clear of the subtitles, which are centred and can run long enough to
 * reach the right, and of the offer to skip in the corner. The subtitles' band is two lines at the viewer's size from where
 * the viewer put them ([style]: its position lifts them, its size grows them), with a little air.
 */
internal fun volumeIndicatorLift(windowHeight: Dp, style: SubtitleStyle): Dp =
    maxOf(96.dp, windowHeight * (style.position / 100f + SUBTITLE_BAND * (style.size / 100f).coerceAtLeast(1f) + 0.03f))

/** Two lines of subtitles at their usual size, as a share of the window's height. */
internal const val SUBTITLE_BAND = 0.12f

/**
 * The wheel over the volume button turns the system's volume by [WHEEL_PERCENT] a notch, and is used up there. A touchpad's
 * small steps are added up until they make a whole percent, so one gesture does not jump.
 */
internal fun Modifier.turnsVolume(session: PlaybackSession): Modifier = pointerInput(session) {
    var pending = 0f
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Main)
            val change = event.changes.firstOrNull() ?: continue
            if (event.type != PointerEventType.Scroll || change.scrollDelta.y == 0f) continue
            // Up (negative) raises.
            pending += -change.scrollDelta.y * WHEEL_PERCENT
            val whole = pending.toInt()
            if (whole != 0) {
                pending -= whole
                session.adjustVolume(whole)
            }
            change.consume()
        }
    }
}

internal const val WHEEL_PERCENT = 2f
