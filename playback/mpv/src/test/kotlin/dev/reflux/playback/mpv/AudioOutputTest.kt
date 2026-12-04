package dev.reflux.playback.mpv

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * B-108, B-131: which audio outputs libmpv may open. On Linux, the sound server's and ALSA's only: never sndio (which took the
 * sound card while the sound server was away) or JACK, and with no sound at all the picture still plays.
 */
class AudioOutputTest {
    @Test
    fun linuxUsesTheSoundServerOrAlsaAndOtherwiseNoSound() {
        val linux = MpvPlayer.defaultOptions("Linux")
        assertEquals("pipewire,pulse,alsa", linux["ao"])
        assertFalse("sndio" in linux.getValue("ao").split(','))
        assertEquals("yes", linux["audio-fallback-to-null"], "with no output, the picture plays without sound")
        assertTrue("ao" in MpvPlayer.LIST_OPTIONS, "a build without PipeWire's output keeps pulse and alsa")
        assertEquals("pulse,alsa", MpvPlayer.knownEntries(linux.getValue("ao")) { it != "pipewire" })
    }

    @Test
    fun windowsLeavesTheChoiceToLibmpv() {
        val windows = MpvPlayer.defaultOptions("Windows 11")
        assertFalse("ao" in windows)
        assertEquals("yes", windows["audio-fallback-to-null"])
    }
}
