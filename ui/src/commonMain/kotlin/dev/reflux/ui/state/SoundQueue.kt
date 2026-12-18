package dev.reflux.ui.state

/** One sound asked for: [at] is when, on the queue's clock. */
class SoundRequest(val sound: MenuSound, val pcm: ShortArray, val gain: Float, val at: Long)

/**
 * What a platform's player has still to play, kept small and fresh (F-007). Two lanes: the moves, of which only the newest
 * waits, and everything else (open, close, confirm, refused), a few in order. A move is never queued behind a move, and a
 * move waiting beside a sound of the other lane is dropped, since a tick beside a page opening says nothing. A request
 * older than the ear forgives is dropped when it is taken, never played late. A move never takes a place from the others.
 * Not thread safe by itself: a player guards it with its own lock.
 */
class SoundQueue(private val now: () -> Long, private val moveStaleMs: Long = MOVE_STALE_MS, private val keepStaleMs: Long = KEEP_STALE_MS) {
    private var move: SoundRequest? = null
    private val others = ArrayDeque<SoundRequest>()

    val isEmpty: Boolean get() = move == null && others.isEmpty()

    fun offer(sound: MenuSound, pcm: ShortArray, gain: Float) {
        val request = SoundRequest(sound, pcm, gain, now())
        if (sound == MenuSound.MOVE) {
            // The newest move replaces the one waiting, and waits for nothing of the others.
            if (others.isEmpty()) move = request
        } else {
            move = null
            if (others.size >= KEEP) others.removeFirst()
            others += request
        }
    }

    /** The next to play, or null: what is too old is dropped here. The others come first, in the order they were asked for. */
    fun poll(): SoundRequest? {
        val time = now()
        while (others.isNotEmpty()) {
            val next = others.removeFirst()
            if (time - next.at <= keepStaleMs) return next
        }
        val waiting = move ?: return null
        move = null
        return waiting.takeIf { time - it.at <= moveStaleMs }
    }

    companion object {
        /**
         * How long a move may wait for the player. AC-UX-29-2 asks that none sound more than 50 ms after focus moved (D-64), so
         * the wait is held under it, leaving the device's own start of the sound the rest; that start is measured on the Fire TV.
         */
        const val MOVE_STALE_MS = 40L
        const val KEEP_STALE_MS = 400L
        const val KEEP = 3
    }
}
