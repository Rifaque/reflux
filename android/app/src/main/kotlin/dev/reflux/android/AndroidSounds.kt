package dev.reflux.android

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import dev.reflux.ui.state.MenuSound
import dev.reflux.ui.state.MenuSoundDesign
import dev.reflux.ui.state.SoundOutput
import dev.reflux.ui.state.SoundQueue
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** What a sound is played on: a track that can be started over, stopped and let go. */
internal interface MenuTrack {
    fun play(gain: Float)
    fun stop()
    fun release()
}

/** A static [AudioTrack] holding one sound's samples. */
private class StaticTrack(private val track: AudioTrack) : MenuTrack {
    override fun play(gain: Float) {
        if (track.playState != AudioTrack.PLAYSTATE_STOPPED) track.stop()
        track.reloadStaticData()
        track.setVolume(gain)
        track.play()
    }

    override fun stop() {
        track.stop()
    }

    override fun release() {
        track.release()
    }
}

/**
 * Menu sounds on Android (F-007): the system's own kind of sound for an interface, at its own volume, with no audio focus
 * asked for, so nothing that plays is lowered or stopped. One track a sound, made with its first use and let go when the
 * menus have been quiet for a while. A device that gives none is simply quiet.
 *
 * What is asked for goes through a [SoundQueue] and is played by one thread: only the newest move waits, a request that
 * waited too long is dropped when its turn comes, and a sound that is not a move is never held back by moves. The caller never
 * waits for the device.
 */
internal class AndroidSounds(
    private val makeTrack: (MenuSound, ShortArray) -> MenuTrack = { _, pcm -> StaticTrack(makeAudioTrack(pcm)) },
    private val now: () -> Long = { System.nanoTime() / 1_000_000 },
) : SoundOutput, AutoCloseable {
    private val worker = Executors.newSingleThreadScheduledExecutor { Thread(it, THREAD).apply { isDaemon = true } }
    private val queue = SoundQueue(now)
    private val lock = Any()
    private var draining = false
    private var idleCheck = false
    private val tracks = HashMap<MenuSound, MenuTrack>()
    private var lastAt = 0L

    override fun play(sound: MenuSound, pcm: ShortArray, gain: Float) {
        // Closed: a press that arrives as the activity goes is heard by nobody.
        runCatching {
            val start = synchronized(lock) {
                queue.offer(sound, pcm, gain)
                !draining.also { draining = true }
            }
            if (start) worker.execute(::drain)
        }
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

    /** Tasks waiting or running: the sounds' own and the one idle check. For a test. */
    internal fun backlog(): Int = synchronized(lock) { (if (draining) 1 else 0) + (if (idleCheck) 1 else 0) }

    private fun drain() {
        while (true) {
            val next = synchronized(lock) { queue.poll() ?: run { draining = false; null } } ?: break
            runCatching {
                // One thing at a time: a tick that is still sounding is cut for what is more than a tick.
                if (next.sound != MenuSound.MOVE) tracks[MenuSound.MOVE]?.let { runCatching { it.stop() } }
                val track = tracks.getOrPut(next.sound) { makeTrack(next.sound, next.pcm) }
                try {
                    track.play(next.gain)
                } catch (e: Throwable) {
                    tracks.remove(next.sound)?.let { gone -> runCatching { gone.release() } }
                }
                lastAt = now()
            }
        }
        // One check at a time, however many sounds there were.
        val ask = synchronized(lock) { (!idleCheck).also { if (it) idleCheck = true } }
        if (ask) runCatching { worker.schedule(::checkIdle, IDLE_MS, TimeUnit.MILLISECONDS) }
    }

    private fun checkIdle() {
        val left = IDLE_MS - (now() - lastAt)
        if (left > 0) {
            runCatching { worker.schedule(::checkIdle, left, TimeUnit.MILLISECONDS) }
            return
        }
        releaseAll()
        synchronized(lock) { idleCheck = false }
    }

    private fun releaseAll() {
        tracks.values.forEach { runCatching { it.release() } }
        tracks.clear()
    }

    companion object {
        internal const val THREAD = "reflux-menu-sounds"
        private const val IDLE_MS = 10_000L
    }
}

private fun makeAudioTrack(pcm: ShortArray): AudioTrack = AudioTrack.Builder()
    .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
    .setAudioFormat(AudioFormat.Builder().setSampleRate(MenuSoundDesign.RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
    // The device's shortest way to the loudspeaker, where it has one; a device without it plays as before (B-345).
    .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
    .setTransferMode(AudioTrack.MODE_STATIC)
    .setBufferSizeInBytes(pcm.size * 2)
    .build()
    .also { track -> track.write(pcm, 0, pcm.size) }
