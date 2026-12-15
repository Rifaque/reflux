package dev.reflux.android

import dev.reflux.ui.state.MenuSound
import dev.reflux.ui.state.MenuSoundDesign
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import org.junit.Test

/** Menu sounds and the activities they are made for (F-007, L8). No sound is made here: there is no device. */
class AndroidSoundsTest {
    private fun threads() = Thread.getAllStackTraces().keys.count { it.name == AndroidSounds.THREAD && it.isAlive }

    private fun until(expected: Int) {
        val end = System.nanoTime() + 5_000_000_000
        while (threads() != expected && System.nanoTime() < end) Thread.sleep(10)
        assertEquals(expected, threads())
    }

    @Test
    fun anActivityThatGoesLeavesNoThread() {
        val before = threads()
        repeat(20) {
            val sounds = AndroidSounds()
            repeat(3) { sounds.play(MenuSound.MOVE, MenuSoundDesign.pcm(MenuSound.MOVE), 1f) }
            until(before + 1)
            sounds.close()
            until(before)
        }
    }

    @Test
    fun aSoundAskedForAfterItHasGoneIsNotAFailure() {
        val sounds = AndroidSounds()
        sounds.close()
        sounds.close()
        sounds.play(MenuSound.MOVE, MenuSoundDesign.pcm(MenuSound.MOVE), 1f)
    }

    /** A track that says what is done with it; the first start of [slow] waits until [release]. */
    private class Fake(val sound: MenuSound, val log: CopyOnWriteArrayList<String>, val made: AtomicInteger, val entered: CountDownLatch, val release: CountDownLatch, val slow: Boolean) : MenuTrack {
        var started = 0
        override fun play(gain: Float) {
            log += "$sound@$gain"
            if (slow && started++ == 0) { entered.countDown(); release.await(5, TimeUnit.SECONDS) }
        }
        override fun stop() { log += "stop $sound" }
        override fun release() { made.decrementAndGet() }
    }

    private class Rig {
        val log = CopyOnWriteArrayList<String>()
        val alive = AtomicInteger()
        val madeEver = AtomicInteger()
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val clock = AtomicLong()
        val sounds = AndroidSounds({ sound, _ -> alive.incrementAndGet(); madeEver.incrementAndGet(); Fake(sound, log, alive, entered, release, slow = sound == MenuSound.MOVE) }, { clock.get() })
        fun play(sound: MenuSound, gain: Float = 1f) = sounds.play(sound, MenuSoundDesign.pcm(sound), gain)
        fun plays() = log.filter { !it.startsWith("stop") }
    }

    private fun waitFor(what: String, condition: () -> Boolean) {
        val end = System.nanoTime() + 5_000_000_000
        while (!condition()) { assertTrue("timed out: $what", System.nanoTime() < end); Thread.sleep(5) }
    }

    /** A device slow to start a sound: the moves asked for meanwhile are one, the newest, and it is played at once after. */
    @Test
    fun aBurstOfMovesBehindASlowStartIsOneNewestMove() {
        val rig = Rig()
        rig.play(MenuSound.MOVE, 0.1f)
        assertTrue(rig.entered.await(5, TimeUnit.SECONDS))
        repeat(30) { n -> rig.play(MenuSound.MOVE, 0.2f + n / 100f) }
        rig.release.countDown()
        waitFor("two plays") { rig.plays().size == 2 }
        Thread.sleep(100)
        assertEquals(listOf("MOVE@0.1", "MOVE@0.49"), rig.plays())
        rig.sounds.close()
    }

    /** A move that waited longer than the ear forgives is not played. */
    @Test
    fun aMoveThatWaitedTooLongIsNotPlayed() {
        val rig = Rig()
        rig.play(MenuSound.MOVE, 0.1f)
        assertTrue(rig.entered.await(5, TimeUnit.SECONDS))
        rig.play(MenuSound.MOVE, 0.9f)
        rig.clock.addAndGet(500)
        rig.release.countDown()
        Thread.sleep(200)
        assertEquals(listOf("MOVE@0.1"), rig.plays())
        rig.sounds.close()
    }

    /** A confirmation after moves is played, and the move that waited is not played beside it. */
    @Test
    fun aConfirmAfterMovesIsPlayedAndTheWaitingMoveIsNot() {
        val rig = Rig()
        rig.play(MenuSound.MOVE, 0.1f)
        assertTrue(rig.entered.await(5, TimeUnit.SECONDS))
        rig.play(MenuSound.MOVE, 0.5f)
        rig.play(MenuSound.CONFIRM)
        rig.play(MenuSound.MOVE, 0.6f)
        rig.release.countDown()
        waitFor("the confirm") { rig.plays().contains("CONFIRM@1.0") }
        Thread.sleep(100)
        assertEquals(listOf("MOVE@0.1", "CONFIRM@1.0"), rig.plays())
        assertTrue("the tick that was sounding is stopped for it: ${rig.log}", rig.log.indexOf("stop MOVE") in 1 until rig.log.indexOf("CONFIRM@1.0"))
        rig.sounds.close()
    }

    /** A long run asks for no more than one track a sound and one thread, and many presses leave no pile of checks behind. */
    @Test
    fun aLongRunMakesOneTrackASoundAndOneThread() {
        val before = Thread.getAllStackTraces().keys.count { it.name == AndroidSounds.THREAD && it.isAlive }
        val rig = Rig()
        rig.release.countDown()
        repeat(500) { n ->
            rig.clock.addAndGet(100)
            rig.play(if (n % 7 == 0) MenuSound.OPEN else MenuSound.MOVE)
            if (n % 50 == 0) Thread.sleep(5)
        }
        waitFor("quiet") { rig.sounds.backlog() <= 1 }
        assertTrue("tracks: ${rig.madeEver.get()}", rig.madeEver.get() <= MenuSound.entries.size)
        assertTrue(Thread.getAllStackTraces().keys.count { it.name == AndroidSounds.THREAD && it.isAlive } <= before + 1)
        assertTrue("checks waiting: ${rig.sounds.backlog()}", rig.sounds.backlog() <= 1)
        rig.sounds.close()
        waitFor("tracks let go") { rig.alive.get() == 0 }
    }
}
