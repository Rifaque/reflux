package dev.reflux.android

import android.media.AudioDeviceInfo
import dev.reflux.android.playback.SoundOutputs
import org.junit.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** B-251: a television whose sound is set up again is not a pair of headphones pulled out. */
class SoundOutputsTest {
    private val hdmi = listOf(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, AudioDeviceInfo.TYPE_HDMI, AudioDeviceInfo.TYPE_HDMI_ARC)

    @Test
    fun aTelevisionsOwnSoundIsNoReasonToPause() {
        assertFalse(SoundOutputs.pausesWhenLost(television = true, outputs = hdmi))
        assertFalse(SoundOutputs.pausesWhenLost(television = true, outputs = emptyList()), "between one set-up and the next")
    }

    @Test
    fun headphonesPausesEverywhere() {
        for (worn in listOf(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_USB_HEADSET)) {
            assertTrue(SoundOutputs.pausesWhenLost(television = true, outputs = hdmi + worn))
        }
        assertTrue(SoundOutputs.pausesWhenLost(television = false, outputs = hdmi), "a phone or a tablet pauses as it did")
    }
}
