package dev.reflux.android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import dev.reflux.core.playback.MasterVolume
import dev.reflux.core.playback.SystemVolume
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

/** Where a device keeps its media volume: [AudioManager]'s media stream, or a test's. Steps run from 0 to [steps]. */
internal interface MediaStream {
    val steps: Int
    val step: Int
    val muted: Boolean

    /** The output plays at one level whatever is asked (a receiver or a television that does the volume itself). */
    val fixed: Boolean

    fun set(step: Int)
}

/**
 * The media volume in percent over a device's own few steps (PLAY-20, PLAY-21). A small change always moves at least one step, so
 * "louder" is louder on a device with seven; what is said is what the device is at, not what was asked of it.
 */
internal class MediaVolumeSteps(private val stream: MediaStream) {
    /** The level now, or null where the volume cannot be changed from here. A muted stream reads 0: [last] is what it comes back to. */
    fun read(last: MasterVolume?): MasterVolume? {
        val steps = stream.steps
        if (stream.fixed || steps <= 0) return null
        val muted = stream.muted
        val step = stream.step
        val level = if (muted && step == 0) last?.level ?: 0 else (step * 100f / steps).roundToInt()
        return MasterVolume(level.coerceIn(0, 100), muted)
    }

    /** Asks for [level] and says which step that was. */
    fun write(level: Int, from: Int): Int {
        val now = stream.step
        val asked = (level.coerceIn(0, 100) * stream.steps / 100f).roundToInt()
        val step = (if (asked != now || level == from) asked else now + if (level > from) 1 else -1).coerceIn(0, stream.steps)
        stream.set(step)
        return step
    }
}

/**
 * Whether the television or the receiver does the volume, so that the device's own does nothing. A stick or a box on HDMI is such:
 * it takes a new volume without a word and stays at full, and [AudioManager.isVolumeFixed] still says it is not fixed (seen on a
 * Fire TV Stick). Sound that goes to headphones or a speaker of its own has the device's volume again.
 */
internal fun volumeIsTheTelevisions(television: Boolean, outputs: Set<Int>): Boolean =
    television && outputs.any { it in HDMI } && outputs.none { it in OWN_VOLUME }

private val HDMI = setOf(AudioDeviceInfo.TYPE_HDMI, AudioDeviceInfo.TYPE_HDMI_ARC, AudioDeviceInfo.TYPE_HDMI_EARC)

private val OWN_VOLUME = setOf(
    AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLE_HEADSET, AudioDeviceInfo.TYPE_BLE_SPEAKER, AudioDeviceInfo.TYPE_HEARING_AID,
    AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_USB_DEVICE,
)

/** The device's media volume, followed whoever changes it. Nothing is written but by [setLevel] and [setMuted]. */
internal class AndroidMediaVolume(private val context: Context) : SystemVolume {
    private val audio = context.getSystemService(AudioManager::class.java)
    private val television = context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)

    /** This television device took a change and did nothing with it: not offered again until the sound goes somewhere else. */
    @Volatile
    private var ignored = false
    private val steps = MediaVolumeSteps(object : MediaStream {
        override val steps: Int get() = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        override val step: Int get() = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        override val muted: Boolean get() = audio.isStreamMute(AudioManager.STREAM_MUSIC)
        override val fixed: Boolean get() = ignored || audio.isVolumeFixed ||
            volumeIsTheTelevisions(television, audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS).mapTo(HashSet()) { it.type })

        override fun set(step: Int) = audio.setStreamVolume(AudioManager.STREAM_MUSIC, step, 0)
    })
    private val reading = MutableStateFlow(steps.read(null))
    private val outside = MutableSharedFlow<MasterVolume>(extraBufferCapacity = 16)
    override val volume: StateFlow<MasterVolume?> get() = reading
    override val outsideChanges: Flow<MasterVolume> get() = outside

    private val changed = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = follow()
    }
    private val outputs = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>) = elsewhere()
        override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) = elsewhere()
    }

    init {
        val filter = IntentFilter().apply {
            addAction(VOLUME_CHANGED)
            addAction(MUTE_CHANGED)
        }
        ContextCompat.registerReceiver(context, changed, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        audio.registerAudioDeviceCallback(outputs, Handler(Looper.getMainLooper()))
    }

    private fun elsewhere() {
        ignored = false
        follow()
    }

    /** What the device says now. Reflux's own writes have been read back already, so what differs is somebody else's. */
    private fun follow() {
        val now = steps.read(reading.value)
        if (now == reading.value) return
        reading.value = now
        now?.let(outside::tryEmit)
    }

    // Do Not Disturb can refuse a change: the reading then stays what it is, which is the truth.
    private fun write(change: () -> Unit) {
        runCatching(change)
        reading.value = steps.read(reading.value)
    }

    override fun setLevel(level: Int) {
        val now = reading.value ?: return
        val before = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        write {
            val asked = steps.write(level, from = now.level)
            if (television && asked != before && audio.getStreamVolume(AudioManager.STREAM_MUSIC) == before) ignored = true
        }
    }

    override fun setMuted(muted: Boolean) {
        if (reading.value == null) return
        write { audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, if (muted) AudioManager.ADJUST_MUTE else AudioManager.ADJUST_UNMUTE, 0) }
    }

    override fun close() {
        runCatching { context.unregisterReceiver(changed) }
        audio.unregisterAudioDeviceCallback(outputs)
    }

    private companion object {
        const val VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION"
        const val MUTE_CHANGED = "android.media.STREAM_MUTE_CHANGED_ACTION"
    }
}
