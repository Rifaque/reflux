package dev.reflux.desktop

import dev.reflux.core.playback.MasterVolume
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

/** How a system's own scales map to the port's 0 to 100. */
internal object MasterVolumeScale {
    /** A scalar from 0.0 to 1.0 (Windows' endpoint volume) as a whole level. */
    fun fromScalar(scalar: Float): Int = if (scalar.isNaN()) 0 else (scalar * 100f).roundToInt().coerceIn(0, 100)

    fun toScalar(level: Int): Float = level.coerceIn(0, 100) / 100f

    /** A PulseAudio volume (65536 is 100 %); one above 100 % is shown as 100. */
    fun fromPulse(raw: Long): Int = (raw * 100.0 / PULSE_NORM).roundToInt().coerceIn(0, 100)

    fun toPulse(level: Int): Long = (level.coerceIn(0, 100) * PULSE_NORM / 100.0).roundToInt().toLong()

    const val PULSE_NORM = 65536L
}

/** The two flows of a [dev.reflux.core.playback.SystemVolume], and the rules for what goes to which. */
internal class MasterVolumeFlows {
    private val state = MutableStateFlow<MasterVolume?>(null)
    private val outside = MutableSharedFlow<MasterVolume>(extraBufferCapacity = 64, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    val volume: StateFlow<MasterVolume?> = state.asStateFlow()
    val outsideChanges = outside.asSharedFlow()

    /** A reading that is the system's echo of Reflux's own newest write: the state follows, nobody is told of a change. */
    fun own(reading: MasterVolume) {
        state.value = reading
    }

    /** A change made elsewhere, or another output device. */
    fun outside(reading: MasterVolume) {
        state.value = reading
        outside.tryEmit(reading)
    }

    fun unreachable() {
        state.value = null
    }
}

/**
 * Tells the echo of Reflux's own writes from a change made elsewhere, where the system's report does not say who made it
 * (PulseAudio, PipeWire). Each write is remembered for [window] milliseconds; a reading that equals the newest of them
 * is that write's echo, one that equals only an older one is a late echo to be ignored (a drag does not jump back), and
 * anything else is another party's change. [tolerance] absorbs a device that rounds to its own steps.
 */
internal class WriteEchoes(
    private val now: () -> Long,
    private val window: Long = 300,
    private val tolerance: Int = 1,
) {
    enum class Verdict { OWN, STALE, OUTSIDE }

    private class Write(val at: Long, val level: Int?, val muted: Boolean?)

    private val writes = ArrayDeque<Write>()

    @Synchronized
    fun wrote(level: Int? = null, muted: Boolean? = null) {
        prune()
        writes.addLast(Write(now(), level, muted))
    }

    /** Forgets what was written: the output device is another one now. */
    @Synchronized
    fun reset() = writes.clear()

    /** Judges [reading], given the [known] reading before it. */
    @Synchronized
    fun judge(reading: MasterVolume, known: MasterVolume?): Verdict {
        prune()
        val level = judgeComponent(writes.mapNotNull { it.level }, reading.level, known?.level) { a, b -> kotlin.math.abs(a - b) <= tolerance }
        val muted = judgeComponent(writes.mapNotNull { it.muted }, reading.muted, known?.muted) { a, b -> a == b }
        return when {
            level == Verdict.OUTSIDE || muted == Verdict.OUTSIDE -> Verdict.OUTSIDE
            level == Verdict.STALE || muted == Verdict.STALE -> Verdict.STALE
            else -> Verdict.OWN
        }
    }

    private fun <T> judgeComponent(written: List<T>, seen: T, known: T?, same: (T, T) -> Boolean): Verdict = when {
        written.isEmpty() -> if (known != null && same(known, seen)) Verdict.OWN else Verdict.OUTSIDE
        same(written.last(), seen) -> Verdict.OWN
        written.any { same(it, seen) } -> Verdict.STALE
        else -> Verdict.OUTSIDE
    }

    private fun prune() {
        val cutoff = now() - window
        while (writes.isNotEmpty() && writes.first().at < cutoff) writes.removeFirst()
    }
}

/**
 * Numbers Reflux's own writes where the system carries a tag with its notifications (Windows' event context): a report
 * of an older write than the newest is a late echo.
 */
internal class WriteSequence {
    private var last = 0L

    @Synchronized
    fun next(): Long = ++last

    @Synchronized
    fun isStale(sequence: Long): Boolean = sequence < last
}
