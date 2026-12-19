package dev.reflux.core.playback

import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * How early or late the subtitles are shown, for the title playing (SUB-03). Positive shows them later. Steps of a tenth of a
 * second; it is never kept: the next title starts with none.
 */
object SubtitleDelay {
    /** One step, in tenths of a second. */
    const val STEP_TENTHS = 1

    /** The furthest either way, in tenths of a second: a minute. */
    const val LIMIT_TENTHS = 600

    /** [tenths] a step further in [direction] (+1 later, −1 earlier), kept within the limit. */
    fun step(tenths: Int, direction: Int): Int = (tenths + direction * STEP_TENTHS).coerceIn(-LIMIT_TENTHS, LIMIT_TENTHS)

    /** The delay in seconds for an engine. */
    fun seconds(tenths: Int): Double = tenths / 10.0

    /** `+0.3 s`, `−1.2 s`, `0.0 s` for the line that shows it. */
    fun label(tenths: Int): String {
        val sign = if (tenths > 0) "+" else if (tenths < 0) "−" else ""
        return sign + (abs(tenths) / 10) + "." + (abs(tenths) % 10) + " s"
    }

    /** What a screen reader says: "0.3 seconds later", "1.2 seconds earlier", "no delay". */
    fun spoken(tenths: Int): String = when {
        tenths == 0 -> "no delay"
        else -> "${abs(tenths) / 10}.${abs(tenths) % 10} seconds " + if (tenths > 0) "later" else "earlier"
    }

    /** [seconds] rounded to a step. */
    fun tenths(seconds: Double): Int = (seconds * 10).roundToInt().coerceIn(-LIMIT_TENTHS, LIMIT_TENTHS)
}
