package dev.reflux.ui.state

import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.time.TimeSource

/** Milliseconds on one monotonic clock, from the first time anyone asked: for deadlines that are only compared with each other. */
internal object UiClock {
    private val origin = TimeSource.Monotonic.markNow()

    fun nowMs(): Long = origin.elapsedNow().inWholeMilliseconds
}

/**
 * The time a composition compares its own deadlines with: [UiClock], and nothing else in the application. A test gives
 * the clock its composition's `delay` already waits on, so that the two are one (B-044).
 */
internal val LocalNowMs = staticCompositionLocalOf<() -> Long> { UiClock::nowMs }
