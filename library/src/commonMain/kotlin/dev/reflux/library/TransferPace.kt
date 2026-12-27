package dev.reflux.library

import kotlin.concurrent.Volatile

/**
 * How fast one copy is arriving, from what arrived in the last [WINDOW_MS]: short enough to follow a connection that changes, long enough
 * that a transfer that comes in bursts does not swing. It says how long is left only when it has something to say it from (B-320): not before
 * [LEAST_MS] of the transfer have been seen, and not once nothing has arrived for [STALLED_MS]. One is made each time a copy starts or
 * goes on, so what came before a pause says nothing about after it.
 *
 * Written by the transfer and read by the pages; what is read is one list that is replaced, never changed.
 */
internal class TransferPace(val id: String) {
    private class Moment(val at: Long, val bytes: Long)

    @Volatile
    private var moments: List<Moment> = emptyList()

    /** [bytes] of the copy are here at [at]. */
    fun arrived(at: Long, bytes: Long) {
        val seen = moments
        val last = seen.lastOrNull()
        // The device's clock was set back, or the source began again: what was measured before is not comparable.
        if (last != null && (at < last.at || bytes < last.bytes)) {
            moments = listOf(Moment(at, bytes))
            return
        }
        // A fast connection records many times a second. Moments closer than this are one, whose bytes are the latest.
        val kept = if (seen.size > 1 && last != null && at - seen[seen.size - 2].at < APART_MS) seen.dropLast(1) else seen
        val from = kept.indexOfLast { at - it.at >= WINDOW_MS }.coerceAtLeast(0)
        moments = kept.subList(from, kept.size) + Moment(at, bytes)
    }

    /** How long until [total] bytes are here at the pace of now, in milliseconds; null while that cannot be said honestly. */
    fun leftMs(now: Long, total: Long): Long? {
        val seen = moments
        val first = seen.firstOrNull() ?: return null
        val last = seen.last()
        if (seen.size < 3 || last.at - first.at < LEAST_MS) return null
        if (now < last.at || now - last.at > STALLED_MS) return null
        // Up to now and not to the last arrival: while nothing comes the pace falls, and the time left grows, as it does.
        val rate = (last.bytes - first.bytes).toDouble() / (now - first.at)
        if (rate <= 0.0) return null
        return ((total - last.bytes).coerceAtLeast(0) / rate).toLong()
    }

    internal companion object {
        const val WINDOW_MS = 45_000L
        const val LEAST_MS = 10_000L
        const val STALLED_MS = 20_000L
        const val APART_MS = 500L
    }
}
