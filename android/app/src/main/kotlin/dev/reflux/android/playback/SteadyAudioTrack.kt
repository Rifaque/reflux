@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package dev.reflux.android.playback

import android.content.Context
import android.media.AudioTrack
import android.os.SystemClock
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.Util
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink

/** Media3's own sound output, but for sound sent on undecoded, whose place is read through [SteadyHead] (B-251). */
internal object SteadyTracks : DefaultAudioSink.AudioTrackProvider {
    override fun getAudioTrack(config: AudioSink.AudioTrackConfig, attributes: AudioAttributes, session: Int, context: Context?): AudioTrack =
        if (Util.isEncodingLinearPcm(config.encoding) || config.offload || config.tunneling) DefaultAudioSink.AudioTrackProvider.DEFAULT.getAudioTrack(config, attributes, session, context)
        else SteadyAudioTrack(config, attributes, session)
}

private class SteadyAudioTrack(config: AudioSink.AudioTrackConfig, attributes: AudioAttributes, session: Int) : AudioTrack(
    attributes.platformAudioAttributes, Util.getAudioFormat(config.sampleRate, config.channelConfig, config.encoding), config.bufferSize, MODE_STREAM, session,
) {
    private val head = SteadyHead(config.sampleRate)
    private var played = 0L
    private var since = 0L
    private var corrected = false

    private fun playedMs() = played + if (since == 0L) 0L else SystemClock.elapsedRealtime() - since

    override fun getPlaybackHeadPosition(): Int {
        val raw = super.getPlaybackHeadPosition()
        val steady = head.of(raw, playedMs())
        // Said once for each time it goes wrong, not for every reading.
        if (steady != raw && !corrected) Log.w("RefluxPlayer", "The sound output says $raw frames after ${playedMs()} ms; taken as $steady")
        corrected = steady != raw
        return steady
    }

    override fun play() {
        super.play()
        if (since == 0L) since = SystemClock.elapsedRealtime()
    }

    override fun pause() {
        super.pause()
        rest()
    }

    override fun stop() {
        super.stop()
        rest()
        begin()
    }

    override fun flush() {
        super.flush()
        begin()
    }

    private fun rest() {
        played = playedMs()
        since = 0L
    }

    private fun begin() {
        head.reset()
        played = 0L
        if (since != 0L) since = SystemClock.elapsedRealtime()
    }
}

/**
 * Where a sound output of [rate] frames a second says it is, believed as far as it can be. After a jump, a Fire TV's Dolby output says
 * for a moment where the output before it had been, and then begins at nothing. Media3 takes a counter of 32 bits that goes back for one
 * that has begun again after 4,294,967,296 frames: the film's clock ran ahead of the sound, up to all that was waiting to be heard, and
 * playback stood still there (B-251).
 */
internal class SteadyHead(private val rate: Int) {
    private var last = 0

    /** [raw] as read when the output has played for [playedMs]. */
    fun of(raw: Int, playedMs: Long): Int {
        // Just begun, it cannot have played for longer than it has been playing. Later it is not judged: outputs keep their own time.
        val left = playedMs < BEGINNING_MS && last == 0 && raw.toLong() and 0xFFFFFFFFL > (playedMs + ALLOWED_MS) * rate / 1000
        // Compared as a counter that begins again: a real new beginning is a step forward of less than half its range.
        if (!left && raw - last > 0) last = raw
        return last
    }

    /** The output was emptied: it counts from nothing again. */
    fun reset() {
        last = 0
    }

    private companion object {
        const val BEGINNING_MS = 1_000L
        const val ALLOWED_MS = 100L
    }
}
