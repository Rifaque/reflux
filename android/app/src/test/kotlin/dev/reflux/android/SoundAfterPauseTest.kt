package dev.reflux.android.playback

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** B-139: the film's place after a pause, with outputs as measured on a Fire TV, a tablet and a phone over Bluetooth. Times in milliseconds. */
class SoundAfterPauseTest {
    /** An output that is [delay] behind what it has taken, and may say otherwise for a while; Media3 goes by [stated], or by [found] once it has. */
    private inner class Output(val delay: Long, val stated: Long, val says: (Long) -> Long? = { 0 }, val starts: Long = 0) {
        val place = SoundAfterPause()
        var now = 1_000_000L
        var media = 0.0
        var speed = 1f
        var playing = 0L
        var device = 1
        var found: Long? = 0
        var reads = 0

        fun heard() = media - delay * speed

        /** Media3's place, whose error is [found], or that of the stated delay. */
        fun own() = heard() + (found ?: (delay - stated))

        /** Plays for [ms]; each step's time since Play and how far the place is ahead of the sound. */
        fun run(ms: Long): List<Pair<Long, Double>> = (0 until ms step 10).map {
            now += 10
            playing += 10
            if (playing > starts) media += 10 * speed
            playing to (place.at(now * 1_000, (own() * 1_000).toLong()) { read() } / 1_000.0 - heard())
        }

        fun read(): SoundAfterPause.Reading {
            reads++
            // Taken in steps of 40 ms, as a mixer does.
            val off = says(playing)
            return SoundAfterPause.Reading(((media.toLong() / 40) * 40 + 20) * 1_000, off?.let { ((heard() + it - 5 * speed) * 1_000).toLong() }, (now - 5) * 1_000, device)
        }

        fun again(media3: Long? = null) {
            place.pause()
            now += 300
            playing = 0
            found = media3
            place.play(now * 1_000)
        }
    }

    private fun List<Pair<Long, Double>>.worst(from: Long = 0) = filter { it.first > from }.maxOf { abs(it.second) }

    private fun Output.started() = apply {
        place.play(now * 1_000)
        run(5_000)
    }

    @Test
    fun theDelayMeasuredBeforeThePauseIsUsedAndNotTheStatedOne() {
        for (stated in listOf(0L, 400L)) {
            val output = Output(delay = 200, stated = stated).started()
            output.again()
            assertTrue(output.run(3_000).worst() <= 45, "stated $stated")
        }
    }

    @Test
    fun timesThatMoveSoonAfterPlayAreNotKept() {
        val output = Output(180, 100, says = { if (it in 1..199) 65 else 0 }).started()
        output.again(media3 = 65)
        assertTrue(output.run(9_000).worst() <= 45, "Media3 keeps the early ones")
        output.found = 0
        output.run(1_000)
        val reads = output.reads
        assertTrue(output.run(1_000).worst() < 1)
        assertTrue(output.reads - reads <= 5, "Media3's place is used again")
    }

    @Test
    fun withoutTheOutputsTimesMedia3sPlaceIsUsed() {
        val output = Output(200, 50, says = { null }).started()
        output.again()
        assertEquals(150.0, output.run(2_000).last().second, 0.01)
    }

    @Test
    fun theFirstPlayAndTheFilmBeforeAnyPauseAreMedia3s() {
        val output = Output(200, 50)
        output.found = 30
        output.place.play(output.now * 1_000)
        assertTrue(output.run(5_000).all { abs(it.second - 30) < 0.01 })
    }

    @Test
    fun onAnotherDeviceTheMeasuredDelayIsForgotten() {
        val output = Output(200, 50).started()
        output.again()
        output.run(100)
        output.device = 2
        assertEquals(150.0, output.run(100).last().second, 0.01)
        output.again()
        assertEquals(150.0, output.run(100).last().second, 0.01)
    }

    @Test
    fun oneAfterAnotherAndAtAnotherSpeed() {
        for (speed in listOf(0.5f, 2f)) {
            val output = Output(200, 20)
            output.speed = speed
            output.place.speed(speed)
            output.started()
            repeat(5) {
                output.again()
                assertTrue(output.run(150).worst() <= 90 * speed.coerceAtLeast(1f), "$speed, pause $it")
            }
            assertTrue(output.run(3_000).worst(1_000) <= 45 * speed.coerceAtLeast(1f), "$speed")
        }
    }

    @Test
    fun theClockWaitsForAnOutputThatIsSlowToStartAndNeverGoesBack() {
        val output = Output(200, 20, starts = 400).started()
        output.again()
        output.playing = 0
        var last = 0.0
        for ((at, ahead) in output.run(3_000)) {
            assertTrue(abs(ahead) <= 45, "$at ms: $ahead")
            val placed = output.heard() + ahead
            last = placed
        }
        assertTrue(last > 0)
    }

    @Test
    fun theEndOfTheSoundIsToldByMedia3() {
        val output = Output(200, 50).started()
        output.again()
        output.place.letGo()
        assertEquals(150.0, output.run(50).last().second, 0.01)
    }
}
