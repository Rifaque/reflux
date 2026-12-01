package dev.reflux.android

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import dev.reflux.ui.state.MenuSound
import dev.reflux.ui.state.MenuSoundDesign
import dev.reflux.ui.state.SoundOutput
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Menu sounds on Android (F-007): the system's own kind of sound for an interface, at its own volume, with no audio focus
 * asked for, so nothing that plays is lowered or stopped. One track a sound, made with its first use and let go when the
 * menus have been quiet for a while. A device that gives none is simply quiet.
 */
internal class AndroidSounds : SoundOutput, AutoCloseable {
    private val worker = Executors.newSingleThreadScheduledExecutor { Thread(it, THREAD).apply { isDaemon = true } }
    private val tracks = HashMap<MenuSound, AudioTrack>()
    private var lastAt = 0L

    override fun play(sound: MenuSound, pcm: ShortArray, gain: Float) {
        // Closed: a press that arrives as the activity goes is heard by nobody.
        runCatching { hand(sound, pcm, gain) }
    }

    /** With the activity it was made for: its tracks are let go and its thread ends, or each activity made again leaves one. */
    override fun close() {
        runCatching {
            worker.execute {
                releaseAll()
                worker.shutdownNow()
            }
        }
    }

    private fun hand(sound: MenuSound, pcm: ShortArray, gain: Float) {
        worker.execute {
            runCatching {
                val track = tracks.getOrPut(sound) { make(pcm) }
                if (track.playState != AudioTrack.PLAYSTATE_STOPPED) track.stop()
                track.reloadStaticData()
                track.setVolume(gain)
                track.play()
                lastAt = System.nanoTime()
            }.onFailure { tracks.remove(sound)?.let { gone -> runCatching { gone.release() } } }
        }
        worker.schedule({ if (System.nanoTime() - lastAt > IDLE_MS * 900_000) releaseAll() }, IDLE_MS, TimeUnit.MILLISECONDS)
    }

    private fun releaseAll() {
        tracks.values.forEach { runCatching { it.release() } }
        tracks.clear()
    }

    private fun make(pcm: ShortArray): AudioTrack = AudioTrack.Builder()
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
        .setAudioFormat(AudioFormat.Builder().setSampleRate(MenuSoundDesign.RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
        .setTransferMode(AudioTrack.MODE_STATIC)
        .setBufferSizeInBytes(pcm.size * 2)
        .build()
        .also { track -> track.write(pcm, 0, pcm.size) }

    companion object {
        internal const val THREAD = "reflux-menu-sounds"
        private const val IDLE_MS = 10_000L
    }
}
