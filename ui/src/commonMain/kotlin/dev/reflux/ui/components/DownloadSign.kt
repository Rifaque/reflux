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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
    val target = arcTarget(sign.progress, MotionPolicy.reduced)
    val sweep by animateFloatAsState(target, Motion.focusChange.tween<Float>(), label = "download progress")
    val ink = RefluxColors.contentPrimary
    val track = States.layer(0.18f)
    if (sign.running) {
        Canvas(modifier.requiredSize(size).align(Alignment.Center)) {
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
private fun FailureMark(modifier: Modifier = Modifier) {
    val ground = RefluxColors.background
    Box(modifier.size(10.dp).background(RefluxColors.unavailable, CircleShape)) {
        Canvas(Modifier.size(10.dp)) {
            val x = size.width / 2
            drawLine(ground, Offset(x, size.height * 0.2f), Offset(x, size.height * 0.55f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(ground, 0.8.dp.toPx(), Offset(x, size.height * 0.78f))
        }
    }
}

/** How far round the arc is drawn: the progress itself, or, with motion reduced, the last eighth of a turn reached; a quarter while no size is known. */
internal fun arcTarget(progress: Float?, reduced: Boolean): Float =
    progress?.let { if (reduced) kotlin.math.floor(it * 8) / 8 else it } ?: 0.25f
