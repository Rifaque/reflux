package dev.reflux.android.playback

/**
 * Recognises that Android has made a sound output anew on another device (B-392). It then drops what the old one still held and counts it
 * as played (`AudioTrack::restoreTrack_l`), and says so to nobody: the count goes, at once, to the end of what had been written.
 *
 * So that is what is looked for: the count has moved on by clearly more than the time that passed explains, and to the end of what had
 * been written when it was last read. What is found is said once; afterwards the output is as good as new. Times are in microseconds.
 */
internal class RebuiltOutput {
    private var playing = false
    private var speed = 1f
    private var readAtUs = 0L
    private var takenUs = 0L
    private var writtenUs = 0L

    /** From now on time that passes explains sound taken. Called before the output is started: that may be when Android makes it anew. */
    fun play(nowUs: Long) {
        playing = true
        readAtUs = nowUs
    }

    fun pause() {
        playing = false
    }

    fun speed(now: Float) {
        speed = now
    }

    /** The output is empty, and counts from nothing. */
    fun reset() {
        playing = false
        takenUs = 0
        writtenUs = 0
    }

    /** At [nowUs] the output has taken [takenUs] of the [writtenUs] it was given: how much of that was lost since the last reading, or null. */
    fun lost(nowUs: Long, takenUs: Long, writtenUs: Long): Long? {
        val explained = this.takenUs + if (playing) ((nowUs - readAtUs) * speed.toDouble()).toLong() else 0
        val lost = (takenUs - explained).takeIf { it > NOTICED_US && takenUs >= this.writtenUs - ROUNDING_US }
        readAtUs = nowUs
        this.takenUs = takenUs
        this.writtenUs = writtenUs
        return lost
    }

    private companion object {
        /** More than any output takes in one step, and little enough to be missed without harm. */
        const val NOTICED_US = 150_000L
        const val ROUNDING_US = 1_000L
    }
}

/** An output that was made anew and stands at the place the sound had reached, taking nothing, until the player goes back there or [carryOn]. */
internal interface WaitingOutput {
    /** False once it was emptied, which every seek does, or carries on. */
    val waiting: Boolean

    fun carryOn()
}
