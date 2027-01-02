package dev.reflux.android.playback

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** B-392: an output made anew on another device counts what it dropped as played. Times in milliseconds. */
class RebuiltOutputTest {
    /** An output that holds [holds] and takes sound in steps of [step]. */
    private class Output(val holds: Long = 1_000, val step: Long = 40) {
        val rebuilt = RebuiltOutput()
        var now = 50_000L
        var media = 0.0
        var speed = 1f
        var written = 0L
        var based = 0L
        var playing = false

        fun play() = apply { rebuilt.play(now * 1_000); playing = true }
        fun pause() { look(); rebuilt.pause(); playing = false }
        fun speed(to: Float) { speed = to; rebuilt.speed(to) }

        fun taken() = based + media.toLong() / step * step
        fun look(): Long? = rebuilt.lost(now * 1_000, taken() * 1_000, written * 1_000)?.div(1_000)

        fun run(ms: Long, every: Long = 10): List<Long> = (0 until ms step every).mapNotNull {
            now += every
            if (playing) media += every * speed
            written = maxOf(written, taken() + holds)
            look()
        }

        /** What Android does: the count is what was written, and the new output is empty. */
        fun made() { based = written; media = 0.0 }
    }

    @Test
    fun whatAnOutputMadeAnewDropsIsFoundOnce() {
        for (holds in listOf(500L, 1_000L, 4_000L)) for (speed in listOf(0.5f, 1f, 2f)) {
            val output = Output(holds).play()
            output.speed(speed)
            assertEquals(emptyList(), output.run(3_000), "$holds at $speed")
            output.made()
            val lost = assertNotNull(output.look(), "$holds at $speed")
            assertEquals(holds.toDouble(), lost.toDouble(), 45.0)
            assertEquals(emptyList(), output.run(3_000), "only once: $holds at $speed")
        }
    }

    @Test
    fun itIsFoundWhilePausedAndWhenPlayIsPressedLongAfter() {
        val output = Output().play()
        output.run(3_000)
        output.pause()
        output.made()
        assertNotNull(output.look())
        output.play().run(3_000)
        output.pause()
        output.now += 3_600_000
        output.made()
        output.play()
        assertNotNull(output.look(), "the time it was paused explains nothing")
    }

    @Test
    fun eachOfSeveralIsFound() {
        val output = Output().play()
        repeat(4) {
            assertEquals(emptyList(), output.run(1_500))
            output.made()
            assertNotNull(output.look())
        }
    }

    @Test
    fun anOrdinaryOutputIsNeverTakenForOne() {
        for (step in listOf(20L, 40L, 100L)) for (holds in listOf(120L, 500L, 1_000L)) for (speed in listOf(0.5f, 1f, 2f)) {
            val output = Output(holds, step).play()
            output.speed(speed)
            assertEquals(emptyList(), output.run(5_000), "$step $holds $speed")
            assertEquals(emptyList(), output.run(5_000, every = 700), "looked at seldom")
            output.pause()
            output.now += 60_000
            assertNull(output.look())
            assertEquals(emptyList(), output.play().run(3_000), "after a pause")
        }
    }

    @Test
    fun aCountThatIsWrongButNotAtTheEndOfWhatWasWrittenIsLeftAlone() {
        val output = Output(4_000).play()
        output.run(3_000)
        output.based += 400
        assertNull(output.look())
    }

    @Test
    fun anEmptiedOutputStartsFromNothing() {
        val output = Output().play()
        output.run(3_000)
        output.rebuilt.reset()
        output.media = 0.0
        output.written = 0
        output.play()
        assertEquals(emptyList(), output.run(3_000))
    }

    @Test
    fun almostNothingLostIsNotWorthGoingBackFor() {
        val output = Output(holds = 100).play()
        output.run(3_000)
        output.made()
        assertNull(output.look())
    }
}
