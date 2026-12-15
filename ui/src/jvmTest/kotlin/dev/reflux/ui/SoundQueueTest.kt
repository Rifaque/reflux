package dev.reflux.ui

import dev.reflux.ui.state.MenuSound
import dev.reflux.ui.state.MenuSoundDesign
import dev.reflux.ui.state.MenuSounds
import dev.reflux.ui.state.SoundOutput
import dev.reflux.ui.state.SoundQueue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What waits to be played (F-007): fresh, small, and never at the cost of a sound that is more than a move. */
class SoundQueueTest {
    private var clock = 0L
    private val queue = SoundQueue({ clock })

    private fun offer(sound: MenuSound, gain: Float = 1f) = queue.offer(sound, MenuSoundDesign.pcm(sound), gain)

    @Test
    fun aMoveNeverWaitsBehindAMoveOnlyTheNewestDoes() {
        repeat(50) { n -> offer(MenuSound.MOVE, n / 100f); clock += 2 }
        assertEquals(0.49f, queue.poll()?.gain)
        assertNull(queue.poll())
    }

    @Test
    fun aStaleMoveIsDroppedNotPlayedLate() {
        offer(MenuSound.MOVE)
        clock += SoundQueue.MOVE_STALE_MS + 1
        assertNull(queue.poll())
        assertTrue(queue.isEmpty)
    }

    @Test
    fun otherSoundsAreNotDroppedForMovesAndComeInOrder() {
        offer(MenuSound.MOVE)
        offer(MenuSound.OPEN)
        offer(MenuSound.MOVE)
        offer(MenuSound.CONFIRM)
        clock += 200
        assertEquals(MenuSound.OPEN, queue.poll()?.sound)
        assertEquals(MenuSound.CONFIRM, queue.poll()?.sound)
        assertNull(queue.poll(), "the ticks beside them are not played")
    }

    @Test
    fun theOthersAreFewAndTheOldestGoesFirst() {
        repeat(10) { offer(MenuSound.CLOSE); clock += 1 }
        val taken = generateSequence { queue.poll() }.toList()
        assertEquals(SoundQueue.KEEP, taken.size)
        assertTrue(taken.zipWithNext().all { (a, b) -> a.at < b.at })
    }

    @Test
    fun anOtherSoundThatWaitedFarTooLongIsDropped() {
        offer(MenuSound.REFUSED)
        clock += SoundQueue.KEEP_STALE_MS + 1
        assertNull(queue.poll())
    }

    /** One focus change is one request, and a choice right after moves is not held back by them (no one clock across kinds). */
    @Test
    fun aConfirmRightAfterMovesIsPlayedAndNothingIsPlayedWhenOff() {
        val played = mutableListOf<MenuSound>()
        val out = object : SoundOutput { override fun play(sound: MenuSound, pcm: ShortArray, gain: Float) { played += sound } }
        var time = 0L
        val sounds = MenuSounds({ out }, { time })
        sounds.play(MenuSound.MOVE); time += 100
        sounds.play(MenuSound.MOVE); time += 1
        sounds.play(MenuSound.CONFIRM); time += 1
        sounds.play(MenuSound.OPEN); time += 1
        sounds.play(MenuSound.CLOSE)
        assertEquals(listOf(MenuSound.MOVE, MenuSound.MOVE, MenuSound.CONFIRM, MenuSound.OPEN, MenuSound.CLOSE), played)
        played.clear()
        sounds.on = false
        MenuSound.entries.forEach(sounds::play)
        assertTrue(played.isEmpty())
    }
}
