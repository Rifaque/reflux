package dev.reflux.android

import dev.reflux.ui.state.MenuSound
import dev.reflux.ui.state.MenuSoundDesign
import org.junit.Assert.assertEquals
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
}
