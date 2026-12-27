package dev.reflux.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.core.offline.DownloadState
import dev.reflux.design.Motion
import dev.reflux.library.visibleDownloads
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.offlineState
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.tween

/**
 * What the navigation says of downloading (DOWN-02): a thin arc round the Downloads icon for the combined progress of what is on its
 * way, a small mark that stays after a copy did not finish until Downloads is opened, and nothing while idle.
 */
@Immutable
internal data class DownloadSign(
    /** Something is waiting or being copied. */
    val running: Boolean = false,
    /** The combined share of what is on its way, 0 to 1; null while no size is known. */
    val progress: Float? = null,
    /** How many did not finish since Downloads was last opened. */
    val failed: Int = 0,
) {
    val shown: Boolean get() = running || failed > 0

    /** What a screen reader hears after the entry's name: "downloading 40 percent, one did not finish". */
    val words: String
        get() = listOfNotNull(
            if (running) "downloading" + (progress?.let { " ${(it * 100).toInt()} percent" } ?: "") else null,
            when (failed) {
                0 -> null
                1 -> "one did not finish"
                else -> "$failed did not finish"
            },
        ).joinToString(", ")

    /** The entry's state for a screen reader, as a sentence that begins with a capital: "Downloading 40 percent, one did not finish". */
    val state: String get() = words.replaceFirstChar { it.uppercase() }

    fun named(label: String): String = if (shown) "$label, $words" else label
}

internal val LocalDownloadSign = compositionLocalOf { DownloadSign() }

/**
 * Reads what is being downloaded for the active profile once for the whole navigation. A failure is told until Downloads has been
 * opened after it; leaving the app and coming back does not forget it, a restart does not either (it is the copy's own state).
 */
@Composable
internal fun downloadSign(app: AppState): DownloadSign {
    if (app.platform.offline == null) return DownloadSign()
    val read by app.offlineState {
        val all = visibleDownloads()
        val active = all.filter { it.active }
        val sized = active.filter { (it.totalBytes ?: 0) > 0 }
        val total = sized.sumOf { it.totalBytes ?: 0L }
        Triple(
            active.isNotEmpty(),
            if (active.isNotEmpty() && sized.size == active.size && total > 0) (sized.sumOf { it.bytesDownloaded }.toFloat() / total).coerceIn(0f, 1f) else null,
            all.filter { it.state == DownloadState.FAILED }.map { it.updatedAtEpochMs },
        )
    }
    // The time of the newest failure the viewer has had a chance to see: while Downloads is open, every failure there is.
    var seen by remember { mutableLongStateOf(0L) }
    val failures = read?.third.orEmpty()
    val here = app.navigator.section == Destination.Downloads
    LaunchedEffect(here, failures) { if (here) seen = maxOf(seen, failures.maxOrNull() ?: 0L) }
    val running = read?.first == true
    return DownloadSign(running, read?.second, if (here) 0 else failures.count { it > seen })
}

/**
 * The sign in the corner of an entry [size] wide: the arc round it while something is on its way, the mark beside it after a
 * failure. The arc catches up with the progress in the time a state change takes, and with motion reduced it moves in steps of an eighth of
 * a turn rather than gliding; it never turns on its own.
 */
@Composable
internal fun BoxScope.DownloadSignMark(sign: DownloadSign, size: Dp, modifier: Modifier = Modifier) {
    if (!sign.shown) return
    // Laid over what it is on, at that size, whatever its own is: a ring that took room of its own made the icon's box larger than the
    // icon, which then sat in its corner, and moved the name beside it (B-319).
    Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) { DrawnSign(sign, size, modifier) }
}

@Composable
private fun BoxScope.DrawnSign(sign: DownloadSign, size: Dp, modifier: Modifier) {
    val target = arcTarget(sign.progress, MotionPolicy.reduced)
    val sweep by animateFloatAsState(target, Motion.focusChange.tween<Float>(), label = "download progress")
    val ink = RefluxColors.contentPrimary
    val track = States.layer(0.18f)
    if (sign.running) {
        Canvas(modifier.requiredSize(size).testTag(DOWNLOAD_RING)) {
            val stroke = 1.5.dp.toPx()
            val arc = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(track, 0f, 360f, false, Offset(stroke / 2, stroke / 2), arc, style = Stroke(stroke))
            drawArc(ink, -90f, 360f * sweep.coerceIn(0f, 1f), false, Offset(stroke / 2, stroke / 2), arc, style = Stroke(stroke, cap = StrokeCap.Round))
        }
    }
    if (sign.failed > 0) FailureMark(Modifier.align(Alignment.TopEnd))
}

/** A small disc with a bar and a dot in it, in the colour of what did not work: its shape says it, not its colour alone. */
@Composable
private fun FailureMark(modifier: Modifier = Modifier, across: Dp = 10.dp) {
    val ground = RefluxColors.background
    Box(modifier.size(across).background(RefluxColors.unavailable, CircleShape)) {
        Canvas(Modifier.size(across)) {
            val x = size.width / 2
            drawLine(ground, Offset(x, size.height * 0.2f), Offset(x, size.height * 0.55f), strokeWidth = size.width * 0.14f, cap = StrokeCap.Round)
            drawCircle(ground, size.width * 0.08f, Offset(x, size.height * 0.78f))
        }
    }
}

/** Tags the ring of the navigation's sign, for the tests that measure where it is. */
internal const val DOWNLOAD_RING = "download-ring"

/**
 * Where a copy stands, as every place that shows it draws it (DOWN-02): an arrow over a line where there is none, an arrow in a ring that
 * fills while it is on its way, the ring dimmed while it is paused, a filled disc once it is here, and the first of them in the colour of
 * what did not work, with its mark, after it stopped. [size] is across the whole of it.
 */
@Composable
internal fun DownloadGlyph(state: DownloadState?, progress: Float?, size: Dp, modifier: Modifier = Modifier, tint: Color = RefluxColors.contentPrimary) {
    val paused = state == DownloadState.PAUSED
    val moving = paused || state == DownloadState.QUEUED || state == DownloadState.PREPARING || state == DownloadState.DOWNLOADING
    val stopped = state == DownloadState.FAILED || state == DownloadState.UNAVAILABLE
    val ink = if (stopped) RefluxColors.unavailable else if (paused) RefluxColors.contentTertiary else tint
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        if (moving) ProgressRing(progress ?: 0f, Modifier.size(size), stroke = size * RING_STROKE, color = ink)
        IconSwap(
            if (moving) Icon.DOWNLOADING else if (state == DownloadState.COMPLETED) Icon.DOWNLOADED else Icon.DOWNLOAD,
            size = if (moving) size * ARROW_IN_RING else size, tint = ink,
        )
        // Under this it is a spot, not a mark: the colour and the words beside it say it.
        if (stopped && size >= 18.dp) FailureMark(Modifier.align(Alignment.TopEnd), size * 0.45f)
    }
}

/** The arrow's size in a ring, and the ring's line, as shares of the ring. */
internal const val ARROW_IN_RING = 0.6f
private const val RING_STROKE = 0.08f

/** How far round the arc is drawn: the progress itself, or, with motion reduced, the last eighth of a turn reached; a quarter while no size is known. */
internal fun arcTarget(progress: Float?, reduced: Boolean): Float =
    progress?.let { if (reduced) kotlin.math.floor(it * 8) / 8 else it } ?: 0.25f
