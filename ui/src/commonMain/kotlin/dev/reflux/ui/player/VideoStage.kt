package dev.reflux.ui.player

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.design.Radius
import dev.reflux.design.Motion
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.VideoFrame
import dev.reflux.ui.theme.tween
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

/**
 * Where a shell's video surface is right now, on its way between the whole window and the mini-player's dock. One
 * per shell; made by [rememberVideoPlacement].
 */
@Stable
class VideoPlacement internal constructor() {
    /** 0 across the whole window, 1 in the dock. */
    internal val docking = Animatable(0f)

    /** Where the dock's picture is, kept after the dock has gone so the way back starts from there. */
    internal var dock: Rect? by mutableStateOf(null)

    /** Whether something covers what is playing ([VideoFrame.Hidden]). */
    internal var covered by mutableStateOf(false)

    /**
     * Whether something plays, or is about to: read where it is asked, so a new playback is where it belongs from its first
     * layout.
     */
    internal var playing: () -> Boolean = { true }

    /**
     * Whether the surface is out of sight. One whose playback has ended is too, for the moment its engine takes to let go of it:
     * left across the window it is over the page the viewer is back on, and takes that page's clicks (B-090 from the dock,
     * B-113 from the full player). One that is made for a playback on its way is not: the page is not the viewer's then.
     */
    val hidden: Boolean get() = covered || !playing()

    /**
     * How far a back gesture has gone toward stepping aside (0 to 1), read where the surface is laid out: while it is
     * in progress the picture shrinks in place by [PREVIEW_SCALE], and a cancelled gesture lets it go back by itself
     * because nothing but this changed (docs/engineering/PLAYER-SPEC.md, section 4.4).
     */
    internal var preview: () -> Float? = { null }

    /**
     * The picture as it was when it set out, for a shell whose surface cannot travel: it is drawn where [boundsIn] says, over the window,
     * while the surface itself is put where it is going out of sight, and leaves once the surface is there to be seen. Null at rest.
     */
    var carried: ImageBitmap? by mutableStateOf(null)
        internal set

    /** Whether the surface is out of sight while [carried] stands for it, and where it is laid out meanwhile: already as where it is going. */
    internal var away by mutableStateOf(false)
    internal var surfaceAt: Float? by mutableStateOf(null)

    /**
     * Whether the surface is the whole window, and at rest there. The full player's controls belong over it only
     * then; while it travels, and in the dock, the shell shows the mini-player's own surface instead.
     */
    val full: Boolean by derivedStateOf { docking.value == 0f && !hidden && carried == null }

    /**
     * The corner radius the picture has at this moment: none across the whole window, [DOCK_PICTURE_RADIUS] in the dock, and
     * in between as far along as it has travelled. A surface a shell composes itself is clipped to this, because the toolkit
     * cannot round what a surface puts on screen: the dock's rounded box is only drawn around it.
     */
    val pictureRadius: Dp get() = DOCK_PICTURE_RADIUS * docking.value

    /**
     * Where the picture's box is at this moment, within a window of [width] by [height]. A shell that can draw its surface somewhere
     * without laying it out again reads this as it draws: a surface measured anew at every frame holds each of them up.
     */
    fun boundsIn(width: Float, height: Float): Rect = boundsAt(docking.value, width, height)

    internal fun boundsAt(docking: Float, width: Float, height: Float): Rect {
        val dock = dock
        val whole = Rect(0f, 0f, width, height)
        if (dock != null && docking != 0f) return lerp(whole, dock, docking)
        // On its way to being put aside by a gesture: the whole window shrinks toward its middle.
        return preview()?.takeIf { it > 0f && !hidden }?.let { lerp(whole, shrunk(whole), it.coerceIn(0f, 1f)) } ?: whole
    }
}

/**
 * The radius of the dock's picture: one step below the dock's own (nested shapes step down one size, `Radius`), which is
 * the corner the picture's padding leaves concentric. The dock draws its picture box with the same size.
 */
val DOCK_PICTURE_RADIUS: Dp = Radius.LARGE.dp

/**
 * Follows [AppState.videoFrame] for a shell. A new playback always starts across the whole window.
 *
 * @param travels whether the surface is seen going between the whole window and the dock, or is put there at once.
 * A surface the toolkit composes itself can travel (and takes no time about it when the system asks for less motion).
 * A native window cannot: resizing one on every frame under an engine that is rendering into it comes out as a few
 * uneven jumps (measured on Windows: DECISIONS.md, 2026-11-12), so it moves once.
 * @param still what such a surface shows now, or null when that cannot be had: it travels in the surface's place ([VideoPlacement.carried]).
 * Without one the dock arriving around the picture is what carries the eye.
 */
@Composable
fun rememberVideoPlacement(app: AppState, travels: Boolean = true, still: (suspend () -> ImageBitmap?)? = null): VideoPlacement {
    val placement = remember(app) { VideoPlacement().also {
        it.preview = { app.backPreview }
        it.playing = { app.playback != null || app.makingEngine }
    } }
    val frame = app.videoFrame
    val playing = app.playback != null
    if (frame is VideoFrame.Docked) SideEffect { placement.dock = frame.bounds }
    // Which of the three it is, and not where the dock is: the dock is laid out again on the way (the system's bars come back, a phone
    // turns), and a movement begun anew each time stood still for as long. Where it goes follows the dock by itself.
    val docked = frame is VideoFrame.Docked
    LaunchedEffect(docked, frame == VideoFrame.Hidden, playing) {
        placement.covered = frame == VideoFrame.Hidden
        if (!playing || placement.covered) placement.putDown()
        when {
            !playing -> placement.docking.snapTo(0f)
            // Out of sight there is nothing to watch travel: it is where it will be when it is seen again.
            frame == VideoFrame.Hidden -> placement.docking.snapTo(1f)
            travels -> placement.docking.animateTo(if (docked) 1f else 0f, Motion.playerDock.tween())
            else -> placement.carry(if (docked) 1f else 0f, still.takeUnless { dev.reflux.ui.theme.MotionPolicy.reduced })
        }
    }
    return placement
}

private suspend fun VideoPlacement.carry(to: Float, still: (suspend () -> ImageBitmap?)?) {
    if (docking.value == to && carried == null) return
    // Turned back on the way: the same picture goes back from where it is.
    val picture = carried ?: still?.let { withTimeoutOrNull(STILL_WITHIN_MS) { it() } }
    if (picture == null) {
        docking.snapTo(to)
        return
    }
    val setsOut = carried == null
    if (setsOut) surfaceAt = docking.value
    carried = picture
    // Only once the still is on the screen does the surface leave it, and the other way round at the end.
    if (setsOut) repeat(STILL_SETTLES_FRAMES) { withFrameNanos { } }
    surfaceAt = to
    away = true
    docking.animateTo(to, Motion.playerDock.tween())
    away = false
    delay(SURFACE_SETTLES_MS)
    putDown()
}

/** Nothing stands for the surface: it is where the placement says. */
private fun VideoPlacement.putDown() {
    away = false
    surfaceAt = null
    carried = null
}

/** A still that takes longer than this would be noticed as a wait: the surface then moves at once, as it did. */
private const val STILL_WITHIN_MS = 150L
private const val STILL_SETTLES_FRAMES = 2
private const val SURFACE_SETTLES_MS = 90L

/**
 * Lays a shell's video surface out where [placement] says: across everything this is given, in the dock, or out of
 * sight while something covers the dock. It fills the window, above the experience layer; only [surface] is drawn.
 *
 * A surface that is out of sight is moved outside the window, not removed or resized: an engine that renders into it
 * keeps doing so undisturbed, and the picture is there the moment it comes back. (One whose playback has ended
 * takes the whole window's size there, for the next.)
 */
@Composable
fun VideoStage(placement: VideoPlacement, modifier: Modifier = Modifier, surface: @Composable () -> Unit) {
    Layout(surface, modifier) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val previewed = placement.surfaceAt?.let { placement.boundsAt(it, width.toFloat(), height.toFloat()) } ?: placement.boundsIn(width.toFloat(), height.toFloat())
        val placeables = measurables.map {
            it.measure(Constraints.fixed(previewed.width.roundToInt().coerceAtLeast(1), previewed.height.roundToInt().coerceAtLeast(1)))
        }
        layout(width, height) {
            val x = if (placement.hidden || placement.away) -(previewed.width.roundToInt() + OUT_OF_SIGHT_PX) else previewed.left.roundToInt()
            placeables.forEach { it.place(x, previewed.top.roundToInt()) }
        }
    }
}

/** The window as it is drawn at the end of a back gesture's preview: centred, at [PREVIEW_SCALE]. */
internal fun shrunk(whole: Rect): Rect {
    val dx = whole.width * (1f - PREVIEW_SCALE) / 2f
    val dy = whole.height * (1f - PREVIEW_SCALE) / 2f
    return Rect(whole.left + dx, whole.top + dy, whole.right - dx, whole.bottom - dy)
}

/** How small the window gets at the end of a back gesture (Android's own back animations scale to about 90%). */
internal const val PREVIEW_SCALE = 0.9f

private fun lerp(from: Rect, to: Rect, fraction: Float): Rect = Rect(
    from.left + (to.left - from.left) * fraction,
    from.top + (to.top - from.top) * fraction,
    from.right + (to.right - from.right) * fraction,
    from.bottom + (to.bottom - from.bottom) * fraction,
)

/** How far past the window's leading edge a surface that is out of sight is put. */
private const val OUT_OF_SIGHT_PX = 64
