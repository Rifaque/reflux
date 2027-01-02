package dev.reflux.android

import android.os.SystemClock
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.playback.AndroidCapabilities
import dev.reflux.android.playback.Media3Player
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.PlaybackFailure
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.source.PlaybackTarget
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * The sound matrix on this device's real engine (B-230): one short film per kind of sound, each played, sought into and
 * played on. A kind the device decodes, itself or through Reflux's FFmpeg renderer, must play with its sound and say which
 * decoder took it; a kind nothing decodes must say it plays without sound, never pass for normal playback. How much of one
 * processor core the app takes while each plays is measured and logged ("RefluxCodecMatrix" in logcat), with the decoder.
 *
 * A file that plays is not a sound that is heard. What is counted is the sound the engine handed to the output: a decoder that
 * refuses every packet lets a film short enough to be read to its end play on in silence, its clock moving all the same (B-236).
 */
@RunWith(AndroidJUnit4::class)
class CodecMatrixOnDeviceTest {
    @get:org.junit.Rule
    val inFront = InFront()

    private val players = ArrayList<Media3Player>()
    private val worlds = ArrayList<DeviceWorld>()

    @After
    fun cleanUp() {
        players.forEach(Media3Player::close)
        worlds.forEach(DeviceWorld::close)
    }

    private data class Kind(val file: String, val codec: AudioCodec, val channels: Int)

    private val kinds = listOf(
        Kind("sound-ac3.mkv", AudioCodec.AC3, 2),
        Kind("sound-ac3-51.mkv", AudioCodec.AC3, 6),
        Kind("sound-eac3.mkv", AudioCodec.EAC3, 2),
        Kind("sound-eac3-51.mp4", AudioCodec.EAC3, 6),
        Kind("sound-dts.mkv", AudioCodec.DTS, 2),
        Kind("sound-truehd.mkv", AudioCodec.TRUEHD, 2),
        Kind("sound-truehd-mono.mkv", AudioCodec.TRUEHD, 1),
        Kind("sound-truehd-51.mkv", AudioCodec.TRUEHD, 6),
        Kind("sound-aac.mp4", AudioCodec.AAC, 2),
        Kind("sound-opus.mkv", AudioCodec.OPUS, 2),
        Kind("sound-flac.mkv", AudioCodec.FLAC, 2),
        Kind("sound-pcm.mkv", AudioCodec.PCM, 2),
        Kind("sound-mp3.mkv", AudioCodec.MP3, 2),
    )

    /** Buffers of sound the engine has handed to the output since its sound decoder started. */
    private fun soundOut(player: Media3Player): Int {
        val engine = Media3Player::class.java.getDeclaredField("engine").apply { isAccessible = true }
        var count = 0
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val counters = (engine.get(player) as androidx.media3.exoplayer.ExoPlayer).audioDecoderCounters
            counters?.ensureUpdated()
            count = counters?.renderedOutputBufferCount ?: 0
        }
        return count
    }

    /** Pictures the engine's decoder has given out since it started, drawn or skipped for having no surface; 0 where none was started. */
    private fun picturesDrawn(player: Media3Player): Int {
        val engine = Media3Player::class.java.getDeclaredField("engine").apply { isAccessible = true }
        var count = 0
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val counters = (engine.get(player) as androidx.media3.exoplayer.ExoPlayer).videoDecoderCounters
            counters?.ensureUpdated()
            count = counters?.let { it.renderedOutputBufferCount + it.skippedOutputBufferCount + it.droppedBufferCount } ?: 0
        }
        return count
    }

    /** Processor time this process has used, in milliseconds (utime and stime, in clock ticks of 10 ms). */
    private fun cpuMs(): Long {
        val fields = File("/proc/self/stat").readText().substringAfterLast(')').trim().split(' ')
        return (fields[11].toLong() + fields[12].toLong()) * 10
    }

    @Test
    fun everyKindOfSoundPlaysWithItsSoundOrSaysItHasNone() {
        val world = DeviceWorld("codecs").also { worlds += it }
        val capabilities = world.environment.capabilities
        Log.i(TAG, "device ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}, Android ${android.os.Build.VERSION.RELEASE}, ${android.os.Build.SUPPORTED_ABIS.first()}")
        Log.i(TAG, "decoders: ${capabilities.audioDecoders.sorted()}; in software: ${capabilities.softwareAudioDecoders.sorted()}; passthrough: ${capabilities.audioPassthrough.sorted()}")
        Log.i(TAG, "FFmpeg renderer: ${AndroidCapabilities.softwareAudio.sorted().ifEmpty { "not available" }}")

        val wrong = ArrayList<String>()
        for (kind in kinds) {
            val file = File(context.cacheDir, kind.file)
            InstrumentationRegistry.getInstrumentation().context.assets.open(kind.file).use { input -> file.outputStream().use { input.copyTo(it) } }
            val player = Media3Player(context, capabilities).also { players += it }
            try {
                player.load(PlaybackRequest(PlaybackTarget(android.net.Uri.fromFile(file).toString()), kind.file))
                player.await("${kind.file} to play") { it.status == PlayerStatus.PLAYING && it.positionMs > 1_000 }
                val decodes = kind.codec in capabilities.audioDecoders || kind.codec in capabilities.audioPassthrough

                // Four seconds of playing, measured.
                val cpuBefore = cpuMs()
                val wallBefore = SystemClock.elapsedRealtime()
                val from = player.state.value.positionMs
                val soundBefore = soundOut(player)
                Thread.sleep(4_000)
                val sound = soundOut(player) - soundBefore
                val cpu = 100.0 * (cpuMs() - cpuBefore) / (SystemClock.elapsedRealtime() - wallBefore)
                val moved = player.state.value.positionMs - from

                // Into the middle, and on from there.
                // Counted from the seek: an output that takes the sound undecoded may take seconds of it at once, and nothing for a while after.
                val soundAtSeek = soundOut(player)
                player.seekTo(6_000)
                val sought = player.await("${kind.file} to play on from the seek") { it.status == PlayerStatus.PLAYING && it.positionMs in 6_500..9_000 }
                val soundOn = soundOut(player) - soundAtSeek
                val state = player.state.value
                val decoder = state.audioDecoder
                Log.i(
                    TAG,
                    "${kind.file}: ${kind.codec} ${kind.channels} ch; sound ${if (state.audioUnavailable) "NONE" else "yes"}; " +
                        "decoder ${decoder?.name ?: "none"} (${when (decoder?.hardware) { true -> "hardware"; false -> "software"; null -> "unknown" }}); " +
                        "cpu ${"%.1f".format(cpu)}% of a core; clock moved $moved ms in 4 s, with $sound buffers of sound, $soundBefore before; after seek at ${sought.positionMs} ms; unsupported ${state.unsupportedAudioCodecs}",
                )
                when {
                    decodes && state.audioUnavailable -> wrong += "${kind.file}: said to decode ${kind.codec}, played without sound (${state.unsupportedAudioCodecs})"
                    // Uncompressed sound goes to the output as it is: no decoder takes it, and none is named.
                    decodes && decoder == null && kind.codec != AudioCodec.PCM && kind.codec !in capabilities.audioPassthrough -> wrong += "${kind.file}: sound, but no decoder said it took it"
                    !decodes && !state.audioUnavailable -> wrong += "${kind.file}: nothing here decodes ${kind.codec}, and silence was not said"
                    // An undecoded film may be taken whole in its first second: then what went out before the four seconds is its sound.
                    decodes && ((if (decoder == null) soundAtSeek else sound) <= 0 || soundOn <= 0) ->
                        wrong += "${kind.file}: played, and no sound reached the output ($soundBefore buffers before, $sound in 4 s, $soundOn after the seek)"
                    moved !in 3_000..5_000 -> wrong += "${kind.file}: four seconds of playing moved the clock $moved ms"
                    // Hardware first: what the device decodes itself is never handed to the software decoder.
                    kind.codec !in capabilities.softwareAudioDecoders && decoder?.name?.startsWith("ffmpeg") == true ->
                        wrong += "${kind.file}: the device decodes ${kind.codec} itself, and FFmpeg took it"
                }
            } catch (failure: Throwable) {
                wrong += "${kind.file}: ${failure.message}"
            } finally {
                player.close()
                players -= player
                file.delete()
            }
        }
        if (wrong.isNotEmpty()) fail(wrong.joinToString("\n"))
    }

    /**
     * B-251: what a viewer does with a film in Dolby or DTS, twenty times each: it starts, jumps forward and back, jumps several
     * times quickly, is paused and played on twice, and ends. Between those presses it never pauses by itself.
     */
    @Test
    fun dolbyAndDtsStartJumpPauseAndEndTwentyTimes() {
        val world = DeviceWorld("twenty").also { worlds += it }
        val wrong = ArrayList<String>()
        for (name in listOf("sound-eac3.mkv", "sound-ac3-51.mkv", "sound-eac3-51.mp4", "sound-dts.mkv", "sound-truehd-51.mkv")) {
            val file = File(context.cacheDir, name)
            InstrumentationRegistry.getInstrumentation().context.assets.open(name).use { input -> file.outputStream().use { input.copyTo(it) } }
            var good = 0
            repeat(20) { round ->
                val player = Media3Player(context, world.environment.capabilities).also { players += it }
                var doing = "start"
                // The clock as a viewer sees it, for what is said of a round that goes wrong.
                val seen = java.util.Collections.synchronizedList(ArrayList<String>())
                val began = SystemClock.elapsedRealtime()
                val watching = Thread {
                    var last = ""
                    while (!Thread.currentThread().isInterrupted) {
                        val now = player.state.value.let { "${it.status} ${it.positionMs}" }
                        if (now != last) seen += "${SystemClock.elapsedRealtime() - began}:$doing:$now"
                        last = now
                        try { Thread.sleep(50) } catch (_: InterruptedException) { break }
                    }
                }.apply { start() }
                try {
                    fun playsOn(from: LongRange) {
                        val at = player.await("$doing: to play") { it.status == PlayerStatus.PLAYING && it.positionMs in from }.positionMs
                        val on = player.await("$doing: to play on") { it.positionMs >= at + 500 || it.status == PlayerStatus.PAUSED || it.status == PlayerStatus.ERROR }
                        assertEquals(PlayerStatus.PLAYING, on.status, "$doing: stopped at ${on.positionMs}, paused by ${player.pausedBy}, ${on.error}")
                    }
                    player.load(PlaybackRequest(PlaybackTarget(android.net.Uri.fromFile(file).toString()), name))
                    playsOn(500L..3_000L)
                    doing = "forward"; player.seekTo(6_000); playsOn(5_500L..8_000L)
                    // The film's clock keeps to the clock on the wall: it neither leaps ahead of the sound nor waits for it.
                    val (from, at) = player.state.value.positionMs to SystemClock.elapsedRealtime()
                    Thread.sleep(1_500)
                    val went = player.state.value.positionMs - from
                    val passed = SystemClock.elapsedRealtime() - at
                    assertTrue(went - passed in -700..700, "$doing: the clock went $went ms in $passed ms")
                    doing = "back"; player.seekTo(2_000); playsOn(1_500L..4_000L)
                    doing = "several at once"; for (to in listOf(3_000L, 5_000L, 7_000L, 4_000L)) { player.seekTo(to); Thread.sleep(120) }; playsOn(3_500L..6_000L)
                    repeat(2) {
                        doing = "pause"; player.pause(); player.await("the pause") { it.status == PlayerStatus.PAUSED }
                        val held = player.state.value.positionMs
                        Thread.sleep(400)
                        assertTrue(player.state.value.positionMs - held < 300, "paused, and the clock went on")
                        doing = "play again"; player.play(); playsOn(3_500L..9_000L)
                    }
                    val length = requireNotNull(player.state.value.durationMs)
                    doing = "the end"; player.seekTo(length - 1_500); player.await("the end") { it.status == PlayerStatus.ENDED }
                    good++
                } catch (failure: Throwable) {
                    wrong += "$name, round ${round + 1}: ${failure.message?.take(200)}"
                    Log.w(TAG, "$name, round ${round + 1}, $doing: ${seen.takeLast(40)}")
                } finally {
                    watching.interrupt()
                    player.close()
                    players -= player
                }
            }
            Log.i(TAG, "$name: $good of 20")
            file.delete()
        }
        if (wrong.isNotEmpty()) fail(wrong.joinToString("\n"))
    }

    /**
     * Pictures many devices have no decoder for, in hardware or software, from a file and from a server on the device itself: each
     * plays with a picture drawn, or fails saying the format is the reason. Sound over a black picture is neither (B-249).
     */
    @Test
    fun aPictureNothingDecodesIsSaidAndNeverPlaysAsSoundAlone() {
        val world = DeviceWorld("pictures").also { worlds += it }
        val capabilities = world.environment.capabilities
        Log.i(TAG, "picture decoders: ${capabilities.videoDecoders.map { "${it.codec}${if (it.hardware == false) " (software)" else ""}" }.distinct()}")
        val wrong = ArrayList<String>()
        for (name in listOf("picture-mpeg2.mkv", "picture-mpeg4.mkv", "picture-prores.mov", "picture-ffv1.mkv", "picture-h264-10bit.mkv", "picture-h264-444.mkv")) {
            val bytes = InstrumentationRegistry.getInstrumentation().context.assets.open(name).use { it.readBytes() }
            val file = File(context.cacheDir, name).apply { writeBytes(bytes) }
            LoopbackFileShare(mapOf(name to bytes)).use { share ->
                for ((where, uri) in listOf("a file" to android.net.Uri.fromFile(file).toString(), "a server" to "${share.url}/$name")) {
                    val player = Media3Player(context, capabilities).also { players += it }
                    try {
                        player.load(PlaybackRequest(PlaybackTarget(uri), name))
                        val state = player.await("$name from $where to play on or fail") { it.status == PlayerStatus.ERROR || it.status == PlayerStatus.ENDED || it.positionMs > 3_000 }
                        val drawn = picturesDrawn(player)
                        Log.i(TAG, "$name from $where: ${state.status}; $drawn pictures by ${state.videoDecoder?.name ?: "nothing"} (hardware ${state.videoDecoder?.hardware}); ${state.failure ?: "no failure"} ${state.unsupportedVideoCodecs} ${state.error.orEmpty()}")
                        when {
                            state.status != PlayerStatus.ERROR && drawn == 0 -> wrong += "$name from $where: ${state.status} at ${state.positionMs} ms without one picture"
                            state.status == PlayerStatus.ERROR && state.unsupportedVideoCodecs.isEmpty() -> wrong += "$name from $where: failed without naming the picture (${state.error})"
                            state.status == PlayerStatus.ERROR && state.failure != PlaybackFailure.UNSUPPORTED -> wrong += "$name from $where: ${state.failure} (${state.error})"
                        }
                    } catch (failure: Throwable) {
                        wrong += "$name from $where: ${failure.message}"
                    } finally {
                        player.close()
                        players -= player
                    }
                }
            }
            file.delete()
        }
        if (wrong.isNotEmpty()) fail(wrong.joinToString("\n"))
    }

    /** Two sound tracks, one only software decodes here: each is chosen in turn and plays with its sound. */
    @Test
    fun aSoftwareTrackAndAHardwareTrackAreChosenInTurn() {
        val world = DeviceWorld("tracks").also { worlds += it }
        val capabilities = world.environment.capabilities
        org.junit.Assume.assumeTrue("FFmpeg's renderer decodes DTS here", AudioCodec.DTS in capabilities.audioDecoders)
        val file = File(context.cacheDir, "tracks.mkv")
        InstrumentationRegistry.getInstrumentation().context.assets.open("tracks.mkv").use { input -> file.outputStream().use { input.copyTo(it) } }
        val player = Media3Player(context, capabilities).also { players += it }
        player.load(PlaybackRequest(PlaybackTarget(android.net.Uri.fromFile(file).toString()), "Tracks"))
        val playing = player.await("the film to play") { it.status == PlayerStatus.PLAYING && it.positionMs > 1_000 && it.audioTracks.size == 2 }
        assertTrue(playing.unsupportedAudioCodecs.isEmpty(), "both tracks can be played: ${playing.unsupportedAudioCodecs}")
        val (dts, aac) = playing.audioTracks.partition { it.language?.startsWith("en") == true }.let { it.first.single() to it.second.single() }

        player.selectAudio(aac.id)
        // The device's own decoder starts for AAC; until it has, the one named is still the one before.
        val onAac = player.await("the AAC track, on the device's own decoder") { it.selectedAudioId == aac.id && it.audioDecoder?.name?.startsWith("ffmpeg") == false }
        assertEquals(false, onAac.audioUnavailable)
        player.selectAudio(dts.id)
        val onDts = player.await("the DTS track") { it.selectedAudioId == dts.id && it.audioDecoder?.name?.startsWith("ffmpeg") == true }
        assertEquals(false, onDts.audioUnavailable)
        val from = onDts.positionMs
        player.await("the film to play on with DTS") { it.positionMs > from + 1_500 && it.status == PlayerStatus.PLAYING }
        file.delete()
    }

    private companion object {
        const val TAG = "RefluxCodecMatrix"
    }
}
