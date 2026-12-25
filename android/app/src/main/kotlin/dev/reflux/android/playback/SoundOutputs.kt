package dev.reflux.android.playback

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler

/**
 * Whether playback pauses when the system says its sound output went away.
 *
 * The system says so for headphones that are pulled out, and pausing is right then: the film would go on through a speaker. A
 * television says the same whenever it sets up its HDMI sound again: the viewer, the television or the receiver changes the sound
 * format, and the output is reported as unplugged and is back a moment later. Nobody asked for a pause there, and the film stayed
 * paused (B-251, seen on a Fire TV Stick 4K Plus). So a television pauses only while something is worn or carried that can be
 * taken away, and everything else pauses always.
 *
 * On the main thread, as the engine is. [changed] is told when the answer changes.
 */
internal class SoundOutputs(context: Context, private val main: Handler, private val changed: (Boolean) -> Unit) {
    private val audio = context.getSystemService(AudioManager::class.java)
    private val television = context.getSystemService(UiModeManager::class.java)?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)

    var pausesWhenLost: Boolean = pausesWhenLost(television, types())
        private set

    private val look = Runnable {
        val now = pausesWhenLost(television, types())
        if (now != pausesWhenLost) {
            pausesWhenLost = now
            changed(now)
        }
    }

    private val devices = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>) {
            main.removeCallbacks(look)
            look.run()
        }

        // The word that headphones went may come after the device is off the list: what holds with them is kept until it has.
        override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) {
            main.removeCallbacks(look)
            main.postDelayed(look, REMOVED_SETTLES_MS)
        }
    }

    init {
        if (television) audio?.registerAudioDeviceCallback(devices, main)
    }

    fun close() {
        main.removeCallbacks(look)
        if (television) audio?.unregisterAudioDeviceCallback(devices)
    }

    private fun types(): List<Int> = audio?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty().map { it.type }

    companion object {
        private const val REMOVED_SETTLES_MS = 3_000L

        /** What one person listens with, and takes off or out. */
        private val PERSONAL = setOf(
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_USB_HEADSET,
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_HEARING_AID, AudioDeviceInfo.TYPE_BLE_HEADSET,
        )

        fun pausesWhenLost(television: Boolean, outputs: List<Int>): Boolean = !television || outputs.any { it in PERSONAL }
    }
}
