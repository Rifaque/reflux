package dev.reflux.desktop

import dev.reflux.ui.state.MenuSound
import dev.reflux.ui.state.MenuSoundDesign
import java.util.concurrent.atomic.AtomicInteger
import javax.sound.sampled.LineUnavailableException
import kotlin.test.Test
import kotlin.test.assertEquals

/** Menu sounds without a device (F-007): quiet, and not tried again at every move. */
class DesktopSoundsTest {
    @Test
    fun withoutADeviceItIsQuietAndTriedAgainLater() {
        val opened = AtomicInteger()
        DesktopSounds { opened.incrementAndGet(); throw LineUnavailableException("none") }.use { sounds ->
            repeat(20) {
                sounds.play(MenuSound.MOVE, MenuSoundDesign.pcm(MenuSound.MOVE), 1f)
                Thread.sleep(20)
            }
            assertEquals(1, opened.get())
        }
    }
}
