@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package dev.reflux.android.playback

import android.media.AudioDeviceInfo
import android.media.AudioTimestamp
import android.media.AudioTrack
import android.os.Build
import android.util.Log
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.util.Util
import androidx.media3.exoplayer.audio.AudioOutput
import androidx.media3.exoplayer.audio.AudioOutputProvider
import androidx.media3.exoplayer.audio.AudioTrackAudioOutput
import androidx.media3.exoplayer.audio.ForwardingAudioOutput
import androidx.media3.exoplayer.audio.ForwardingAudioOutputProvider
import java.nio.ByteBuffer
import kotlin.math.abs

/**
 * Decoded sound keeps its place through a pause ([SoundAfterPause], B-139) and when it goes to another device ([RebuiltOutput], B-392), of
 * which [lost] is told on the playback thread. Sound sent on undecoded, offloaded or tunnelled is left as it is: Android does not make such
 * an output anew but fails it, and Media3 begins again from its place.
 */
internal class PausedOutputs(outputs: AudioOutputProvider, private val lost: (WaitingOutput) -> Unit) : ForwardingAudioOutputProvider(outputs) {
    override fun getAudioOutput(config: AudioOutputProvider.OutputConfig): AudioOutput {
        val output = super.getAudioOutput(config)
        return if (output is AudioTrackAudioOutput && Util.isEncodingLinearPcm(config.encoding) && !config.isOffload && !config.isTunneling) PausedOutput(output, config, lost) else output
    }
}

/** Media3's [output], whose place is Media3's own but for the moments after a pause, and after it was made anew. */
private class PausedOutput(private val output: AudioTrackAudioOutput, config: AudioOutputProvider.OutputConfig, private val lost: (WaitingOutput) -> Unit) :
    ForwardingAudioOutput(output), WaitingOutput {
    private val track: AudioTrack = output.audioTrack
    private val frameBytes = Util.getPcmFrameSize(config.encoding, Integer.bitCount(config.channelMask))
    private val rebuilt = RebuiltOutput()
    private var writtenBytes = 0L
    private var placeUs = 0L
    private var waitingSinceUs = 0L

    @Volatile
    override var waiting = false
        private set
    private val stamp = AudioTimestamp()
    private val place = SoundAfterPause()
    private var stopped = false

    override fun carryOn() {
        waiting = false
    }

    override fun play() {
        rebuilt.play(now())
        super.play()
        if (!stopped) place.play(now())
    }

    override fun pause() {
        place.pause()
        super.pause()
        look()
        rebuilt.pause()
        // Once paused, Android starts an output again only when its four seconds are full, which took a second with six-channel sound.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) track.startThresholdInFrames = 1
    }

    override fun stop() {
        stopped = true
        place.letGo()
        super.stop()
    }

    override fun flush() {
        stopped = false
        waiting = false
        writtenBytes = 0
        placeUs = 0
        rebuilt.reset()
        place.reset()
        super.flush()
    }

    override fun setPlaybackParameters(playbackParams: PlaybackParameters) {
        super.setPlaybackParameters(playbackParams)
        place.speed(output.playbackParameters.speed)
        rebuilt.speed(output.playbackParameters.speed)
    }

    override fun release() {
        waiting = false
        super.release()
    }

    /** While waiting nothing is taken: it is from after the gap, and would be heard. */
    override fun write(buffer: ByteBuffer, encodedAccessUnitCount: Int, presentationTimeUs: Long): Boolean {
        if (waits()) return false
        val before = buffer.remaining()
        return super.write(buffer, encodedAccessUnitCount, presentationTimeUs).also { writtenBytes += before - buffer.remaining() }
    }

    /** The output is asked first and looked at after: either may be what makes Android notice the other device. */
    override fun getPositionUs(): Long {
        if (waits()) return placeUs
        val position = position()
        look()
        if (!waiting) placeUs = position
        return placeUs
    }

    private fun look() {
        if (stopped || waiting) return
        val rate = track.sampleRate
        val gone = rebuilt.lost(now(), head(rate), writtenBytes / frameBytes * 1_000_000 / rate) ?: return
        Log.w("RefluxPlayer", "The sound went to another output, which dropped ${gone / 1_000} ms of it")
        waitingSinceUs = now()
        waiting = true
        lost(this)
    }

    /** Should nobody go back, the film goes on without what was lost: it may not stand still. */
    private fun waits(): Boolean {
        if (waiting && now() - waitingSinceUs > LONGEST_WAIT_US) waiting = false
        return waiting
    }

    private fun position(): Long {
        val own = super.getPositionUs()
        if (track.playState != AudioTrack.PLAYSTATE_PLAYING) return place.held ?: own
        return place.at(now(), own, ::reading)
    }

    private fun reading(): SoundAfterPause.Reading {
        val rate = track.sampleRate
        val head = head(rate)
        val said = track.getTimestamp(stamp)
        val device = track.routedDevice
        return SoundAfterPause.Reading(head, if (said) stamp.framePosition * 1_000_000 / rate else null, stamp.nanoTime / 1_000, device?.id, device?.type in BLUETOOTH)
    }

    private fun head(rate: Int) = (track.playbackHeadPosition.toLong() and 0xFFFFFFFFL) * 1_000_000 / rate

    private fun now() = System.nanoTime() / 1_000

    private companion object {
        const val LONGEST_WAIT_US = 1_500_000L

        // By number: the last two are newer than the oldest Android there is a build for.
        val BLUETOOTH = setOf(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_HEARING_AID, 26, 27, 30)
    }
}

/**
 * Where the sound is after a pause (B-139). Media3 forgets on a pause how long the output takes, goes by what the system states until the
 * output's own times agree, believes the first two that do and looks again ten seconds later. On a Fire TV the first ones were 65 ms out; on
 * a tablet and over Bluetooth the stated delay was some 200 ms out, and closing that took two seconds.
 *
 * While playing, the delay between what the output has taken and what it has presented is measured. After a pause the place is what the output
 * has taken less that delay, until its own times have stayed on one line. Once Media3 has found the same line, its place is used again.
 *
 * A line that makes the delay another one than before is believed over Bluetooth only, whose delay can change. Anywhere else the output's
 * count is what went wrong: after a pause of seconds a tablet left out some 180 ms of six-channel sound that was heard (recorded with a
 * microphone), and once said it had presented more than it was given. The measured delay is then kept until the sound begins anew.
 *
 * A difference is closed by at most a tenth of the speed, as Media3 does. Without a measured delay, or after the sound went to another
 * device, Media3's place is used throughout. Times are in microseconds.
 */
internal class SoundAfterPause {
    /** What the output had taken, and presented at [presentedAtUs] if it says, and the device it plays on, whose delay may [change]. */
    class Reading(val takenUs: Long, val presentedUs: Long?, val presentedAtUs: Long, val device: Int?, val change: Boolean = false)

    /** While paused: where the sound was, if Media3's place was not the one in use. */
    var held: Long? = null
        private set

    private val delays = ArrayDeque<Long>()
    private var device: Int? = null
    private var speed = 1f
    private var playedUs = 0L
    private var readUs = 0L

    private var leading = false
    private var change = false
    private var begunWith: Long? = null
    private val taken = ArrayDeque<Long>()
    private val presented = ArrayDeque<Pair<Long, Long>>()
    private var lastUs = 0L
    private var lastPlaceUs: Long? = null

    fun play(nowUs: Long) {
        playedUs = nowUs
        readUs = 0
        held = null
        leading = delays.isNotEmpty()
        begin()
    }

    fun pause() {
        held = lastPlaceUs.takeIf { leading }
        leading = false
    }

    /** From here on Media3's place is the one: the end of the sound is told by its own rules. */
    fun letGo() {
        leading = false
        held = null
        delays.clear()
    }

    fun reset() {
        letGo()
        device = null
        speed = 1f
    }

    fun speed(now: Float) {
        if (now == speed) return
        speed = now
        taken.clear()
        presented.clear()
    }

    /** The place at [nowUs], when Media3 says [ownUs]. */
    fun at(nowUs: Long, ownUs: Long, reading: () -> Reading): Long {
        if (!leading) {
            if (nowUs - playedUs >= SETTLED_US && nowUs - readUs >= MEASURE_US) {
                readUs = nowUs
                measure(nowUs, reading())
            }
            return ownUs
        }
        if (nowUs - readUs >= if (nowUs - playedUs < SOON_US) READ_US else READ_LATER_US) {
            readUs = nowUs
            val read = reading()
            if (read.device != device) {
                delays.clear()
                leading = false
                return ownUs
            }
            change = read.change
            val first = begunWith ?: read.takenUs.also { begunWith = it }
            // Until the output takes more, nothing moves. Its steps are some tens of milliseconds: the mean of several is taken.
            if (read.takenUs != first || taken.isNotEmpty()) taken.addLimited(wall(read.takenUs) - nowUs, TAKEN)
            if (read.presentedUs != null && read.presentedAtUs > playedUs && read.presentedAtUs != presented.lastOrNull()?.first) {
                presented.addLast(read.presentedAtUs to wall(read.presentedUs) - read.presentedAtUs)
                while (read.presentedAtUs - presented.first().first > LINE_US) presented.removeFirst()
            }
        }
        val delay = delays.sorted()[delays.size / 2]
        val head = begunWith ?: return ownUs
        val last = lastPlaceUs
        if (taken.isEmpty()) return (if (last != null) last + media(nowUs - lastUs) else media(wall(head) - delay)).coerceAtLeast(0)

        val kept = taken.average().toLong() - delay
        val line = line()?.takeIf { change || abs(it - kept) <= SAME_US }
        val own = line != null && abs(wall(ownUs) - nowUs - line) <= AGREED_US
        val targetUs = if (own) ownUs else media(nowUs + (line ?: kept))
        val placeUs = if (last == null || abs(targetUs - last) > JUMP_US) targetUs else {
            val step = media(nowUs - lastUs)
            targetUs.coerceIn(last + step - step / 10, last + step + step / 10)
        }
        lastUs = nowUs
        lastPlaceUs = placeUs
        if (own && placeUs == ownUs) leading = false
        return placeUs.coerceAtLeast(0)
    }

    /** Where the output's own times lie, once they have kept to one line for long enough. */
    private fun line(): Long? {
        if (presented.size < LINE || presented.last().first - presented.first().first < LINE_US / 2) return null
        val lines = presented.map { it.second }.sorted()
        return lines[lines.size / 2].takeIf { lines.last() - lines.first() <= SPREAD_US }
    }

    private fun measure(nowUs: Long, read: Reading) {
        if (read.device != device) {
            delays.clear()
            device = read.device
        }
        if (read.presentedUs == null || nowUs - read.presentedAtUs > FRESH_US) return
        val delay = wall(read.takenUs) - nowUs - (wall(read.presentedUs) - read.presentedAtUs)
        if (delay in 0..LONGEST_US) delays.addLimited(delay, DELAYS)
    }

    private fun begin() {
        begunWith = null
        taken.clear()
        presented.clear()
        lastPlaceUs = null
    }

    /** The output counts the film's time; lines are drawn in the wall's. */
    private fun wall(mediaUs: Long) = (mediaUs / speed.toDouble()).toLong()
    private fun media(wallUs: Long) = (wallUs * speed.toDouble()).toLong()

    private fun ArrayDeque<Long>.addLimited(value: Long, limit: Int) {
        if (size == limit) removeFirst()
        addLast(value)
    }

    private companion object {
        const val SETTLED_US = 1_000_000L
        const val MEASURE_US = 250_000L
        const val READ_US = 20_000L
        const val SOON_US = 2_000_000L
        const val READ_LATER_US = 75_000L
        const val FRESH_US = 300_000L
        const val LONGEST_US = 3_000_000L
        const val LINE_US = 500_000L
        const val SPREAD_US = 20_000L
        const val AGREED_US = 25_000L
        const val SAME_US = 50_000L
        const val JUMP_US = 1_000_000L
        const val LINE = 6
        const val DELAYS = 9
        const val TAKEN = 15
    }
}
