package dev.reflux.android

import android.media.AudioDeviceInfo
import dev.reflux.core.playback.MasterVolume
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The device's few volume steps in percent (PLAY-20, PLAY-21). */
class MediaVolumeStepsTest {
    private class Stream(override val steps: Int, override var step: Int, override var muted: Boolean = false, override val fixed: Boolean = false) : MediaStream {
        override fun set(step: Int) {
            this.step = step
        }
    }

    @Test
    fun fivePercentIsAlwaysAtLeastOneStep() {
        for (steps in listOf(7, 15, 25, 100, 150)) {
            val stream = Stream(steps, 0)
            val volume = MediaVolumeSteps(stream)
            var presses = 0
            while (stream.step < steps) {
                val was = stream.step
                val level = volume.read(null)!!.level
                volume.write((level + 5).coerceAtMost(100), from = level)
                assertTrue(stream.step > was, "$steps steps, at $was")
                presses++
            }
            assertTrue(presses <= 25, "$steps steps: $presses presses")
            while (stream.step > 0) {
                val was = stream.step
                val level = volume.read(null)!!.level
                volume.write((level - 5).coerceAtLeast(0), from = level)
                assertTrue(stream.step < was, "$steps steps, down from $was")
            }
        }
    }

    @Test
    fun aFixedVolumeIsNone() = assertNull(MediaVolumeSteps(Stream(15, 15, fixed = true)).read(null))

    @Test
    fun aMutedStreamKeepsTheLevelItComesBackTo() {
        val stream = Stream(15, 0, muted = true)
        assertEquals(MasterVolume(40, true), MediaVolumeSteps(stream).read(MasterVolume(40, false)))
    }

    /** On HDMI the television does the volume, whatever the stick says of its own (seen on a Fire TV Stick). */
    @Test
    fun aStickOnHdmiHasNoVolumeOfItsOwnUnlessTheSoundGoesToHeadphones() {
        assertTrue(volumeIsTheTelevisions(television = true, setOf(AudioDeviceInfo.TYPE_HDMI)))
        assertTrue(volumeIsTheTelevisions(television = true, setOf(AudioDeviceInfo.TYPE_HDMI, AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)))
        assertFalse(volumeIsTheTelevisions(television = true, setOf(AudioDeviceInfo.TYPE_HDMI, AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)))
        assertFalse(volumeIsTheTelevisions(television = true, setOf(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)), "a television with Reflux on it")
        assertFalse(volumeIsTheTelevisions(television = false, setOf(AudioDeviceInfo.TYPE_HDMI, AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)), "a phone on a screen")
    }
}
