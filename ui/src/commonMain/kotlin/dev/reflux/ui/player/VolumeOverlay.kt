package dev.reflux.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.reflux.core.playback.SubtitleStyle
import dev.reflux.design.Motion
import dev.reflux.design.PlayerChromeSpec
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.LocalAccessibility
import dev.reflux.ui.state.PlaybackSession
import dev.reflux.ui.state.VolumeReading
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.TABULAR_FIGURES
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.tween
import kotlin.math.roundToInt

internal const val VOLUME_LEVEL = "volume-level"
internal const val VOLUME_DRAG = "volume-drag"
internal const val VOLUME_INDICATOR = "volume-indicator"

/** How long the vertical indicator stays after the last change of the volume. */
internal const val VOLUME_INDICATOR_REST_MS = 1_200L

/** The volume button's name: what it opens, and the level it is at, for a screen reader. */
internal fun VolumeReading.buttonName(): String = if (muted) "Volume, muted" else "Volume, $level percent"

/** What a screen reader is told as the volume changes with no controls on screen. */
internal fun VolumeReading.announcement(): String = if (muted) "Volume muted" else "Volume $level percent"

/** Said beside the level where the system's volume cannot be reached: this is Reflux's own, and never shown as the system's. */
internal const val VOLUME_UNAVAILABLE = "Reflux only"

/** The speaker for [level], 0 where nothing is heard: muted, low, medium and high each have their own shape (PLAY-19). */
internal fun speakerIcon(level: Int): Icon = when {
    level <= 0 -> Icon.VOLUME_MUTED
    level <= 33 -> Icon.VOLUME_LOW
    level <= 66 -> Icon.VOLUME_MEDIUM
    else -> Icon.VOLUME_HIGH
}

/**
 * The speaker in the bar, and beside it, in the bar too, the level (PLAY-19): it opens to the right, into the space between the two
 * groups of buttons, while a pointer is over it, while the volume is changing, or once a finger has pressed the speaker. Nothing
 * moves out from under the pointer for it and nothing opens over the picture. With the level in sight the speaker mutes.
 *
 * @param changing the volume was changed a moment ago, by whatever means.
 */
@Composable
internal fun VolumeControl(session: PlaybackSession, reading: VolumeReading, chrome: PlayerChromeSpec, changing: Boolean) {
    val over = remember { MutableInteractionSource() }
    val hovered by over.collectIsHoveredAsState()
    val showing = hovered || changing || session.volumePanelOpen || LocalAccessibility.current.screenReader
    Row(Modifier.hoverable(over).turnsVolume(session), verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            speakerIcon(reading.shown),
            reading.buttonName(),
            { session.pressSpeaker(showing) },
            size = chrome.buttonDp.dp,
            shortcut = "M",
            expanded = showing,
        )
        AnimatedVisibility(
            showing,
            enter = expandHorizontally(Motion.controlsShow.tween(), Alignment.Start) + fadeIn(Motion.controlsShow.tween()),
            exit = shrinkHorizontally(Motion.controlsHide.tween(), Alignment.Start) + fadeOut(Motion.controlsHide.tween()),
        ) {
            Row(Modifier.testTag(VOLUME_LEVEL).padding(start = 6.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                VolumeBar(reading, onSet = session::setVolume, Modifier.width(LEVEL_WIDTH_DP.dp))
                LevelNumber(reading, chrome)
                if (!reading.system) Text(VOLUME_UNAVAILABLE, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1)
            }
        }
    }
}

@Composable
private fun LevelNumber(reading: VolumeReading, chrome: PlayerChromeSpec) = Text(
    reading.shown.toString(),
    Modifier.widthIn(min = 28.dp).clearAndSetSemantics { },
    style = LocalTypography.current.captionStrong.copy(fontFeatureSettings = TABULAR_FIGURES, fontSize = chrome.clockSp.sp),
    maxLines = 1,
)

/** The level's bar, and all that opens beside the speaker with its air and its number, in dp (what the bar keeps free for it). */
private const val LEVEL_WIDTH_DP = 96f
internal const val VOLUME_LEVEL_ROOM_DP = LEVEL_WIDTH_DP + 60f

/** The level at the head of the Volume list, for a remote or a controller (PLAY-21): what the lines beneath it change. */
@Composable
internal fun VolumeListLevel(session: PlaybackSession, reading: VolumeReading, chrome: PlayerChromeSpec) = Row(
    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
) {
    Icon(speakerIcon(reading.shown), size = 22.dp)
    VolumeBar(reading, onSet = session::setVolume, Modifier.weight(1f))
    LevelNumber(reading, chrome)
}

/**
 * The level at the side of the picture while a finger moves it (PLAY-20): the speaker over an upright bar, on the soft edge the small
 * indicator has rather than on a surface.
 */
@Composable
internal fun VolumeDragIndicator(reading: VolumeReading, modifier: Modifier = Modifier) {
    val fraction by animateFloatAsState(reading.shown / 100f, Motion.focusChange.tween())
    Column(
        modifier.testTag(VOLUME_DRAG).cutsVideo().clearAndSetSemantics { },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Canvas(Modifier.size(12.dp, 132.dp)) {
            val x = size.width / 2
            val stroke = 5.dp.toPx()
            val top = size.width / 2
            val bottom = size.height - top
            drawLine(Color.Black.copy(alpha = 0.5f), Offset(x, bottom), Offset(x, top), stroke + 4.dp.toPx(), StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.3f), Offset(x, bottom), Offset(x, top), stroke, StrokeCap.Round)
            if (fraction > 0f) drawLine(Color.White, Offset(x, bottom), Offset(x, bottom - (bottom - top) * fraction), stroke, StrokeCap.Round)
        }
        EdgedSpeaker(reading)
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
        EdgedSpeaker(reading)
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

/** The speaker over any picture: the glyph again in shadow, a pixel round it. */
@Composable
private fun EdgedSpeaker(reading: VolumeReading) = Box {
    val icon = speakerIcon(reading.shown)
    for ((dx, dy) in EDGE) Icon(icon, Modifier.offset(dx.dp, dy.dp), 22.dp, Color.Black.copy(alpha = 0.55f))
    Icon(icon, size = 22.dp, tint = Color.White)
}

private val EDGE = listOf(0 to 1, 1 to 0, -1 to 0, 0 to -1, 1 to 1, -1 to 1)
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
 * The wheel over the speaker and its level turns the system's volume by [WHEEL_PERCENT] a notch, and is used up there. A touchpad's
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
