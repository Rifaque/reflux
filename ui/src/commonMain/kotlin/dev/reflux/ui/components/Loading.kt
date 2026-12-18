package dev.reflux.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.reflux.design.Motion
import dev.reflux.ui.theme.tween
import kotlinx.coroutines.delay

/**
 * When a wait is shown (UX-19): nothing for a load that ends within [showAfterMs], and one that was shown stays [keepMs] so that it
 * is seen and not a flicker. Pure, so the rule is tested without a clock: [shownAt] says whether the wait is on screen [sinceMs]
 * after it began, for a load that ended [endedAtMs] after it began (null while it goes on).
 */
internal class LoadingTiming(val showAfterMs: Long = Motion.LOADING_SHOW_AFTER_MS, val keepMs: Long = Motion.LOADING_KEEP_MS) {
    fun shownAt(sinceMs: Long, endedAtMs: Long?): Boolean {
        // Ended before it was worth showing: never shown.
        if (endedAtMs != null && endedAtMs <= showAfterMs) return false
        if (sinceMs < showAfterMs) return false
        // Shown from showAfterMs, and kept for keepMs from then even when the load ended in the meantime.
        return endedAtMs == null || sinceMs < maxOf(endedAtMs, showAfterMs + keepMs)
    }

    /** How long after a load began its content may replace the wait: at once if the wait was never shown, else once it has been kept. */
    fun contentFrom(endedAtMs: Long): Long = if (endedAtMs <= showAfterMs) endedAtMs else maxOf(endedAtMs, showAfterMs + keepMs)
}

/**
 * [content] once [loading] is over, and [wait] before: the wait is not drawn for a short load, is kept once drawn, and gives way to
 * the content by a cross-fade ([Motion.artworkReveal]) in the same place, so that nothing jumps. Both are given the room of the gate.
 */
@Composable
internal fun <T> LoadingGate(loaded: T?, wait: @Composable () -> Unit, content: @Composable (T) -> Unit) {
    val timing = remember { LoadingTiming() }
    var shown by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(timing.showAfterMs)
        shown = true
        delay(timing.keepMs)
        held = false
    }
    // Content that came while the wait was not yet drawn is shown at once: nothing was there to give way.
    var revealed by remember { mutableStateOf(false) }
    val ready = loaded != null && (!shown || !held)
    SideEffect { if (ready) revealed = true }
    val showing = loaded?.takeIf { ready || revealed }
    Crossfade(showing, animationSpec = Motion.artworkReveal.tween(), label = "loading") { value ->
        if (value == null) { if (shown) wait() } else content(value)
    }
}
