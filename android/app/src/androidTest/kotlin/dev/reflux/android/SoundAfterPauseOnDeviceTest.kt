package dev.reflux.android

import android.content.Intent
import android.media.AudioTimestamp
import android.media.AudioTrack
import android.os.SystemClock
import android.util.Log
import androidx.media3.exoplayer.ExoPlayer
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.playback.Media3Player
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.source.PlaybackTarget
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.lang.reflect.Modifier
import java.util.IdentityHashMap
import kotlin.math.abs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The film's clock keeps to the sound that has left the device through pauses, short, long, and one after another (B-139). The
 * engine's clock, which the picture follows, is compared with the output's own account of the frames it has presented
 * (`AudioTrack.getTimestamp`): what lies between the two may not change across a pause. Bluetooth's and a television's own delay is seen
 * only as far as the system reports it. As good as without sound: the volume is
 * next to nothing. With none at all a tablet took its loudspeaker to rest after eight seconds, and the sound stood still for some 170 ms.
 *
 * The output's account can be wrong. With six-channel sound a tablet left some 180 ms out of its count after a pause of seconds, or said it
 * had presented more than it was given; a microphone showed that the sound had kept its delay to what the output had taken. So where the
 * two disagree and the output is not a Bluetooth one, the clock is compared with what the output has taken, and the log says so.
 *
 * The generated clip by default; a film in the application's files on the shared storage with `-e syncFilm name.mkv`. Logged as "RefluxPause".
 */
@RunWith(AndroidJUnit4::class)
class SoundAfterPauseOnDeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Test
    fun theClockKeepsToTheSoundThroughPauses() {
        val given = InstrumentationRegistry.getArguments().getString("syncFilm")?.let { File(context.getExternalFilesDir(null), it) }
        val film = given ?: File(context.cacheDir, "pause-clip.mp4").also { file ->
            instrumentation.context.assets.open("clip.mp4").use { input -> file.outputStream().use { input.copyTo(it) } }
        }
        val world = DeviceWorld("pause")
        val player = Media3Player(context, world.environment.capabilities)
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            instrumentation.runOnMainSync {
                val surface = android.view.SurfaceView(activity).apply { setZOrderOnTop(true) }
                activity.addContentView(surface, android.view.ViewGroup.LayoutParams(640, 360))
                player.attach(surface)
                activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            player.load(PlaybackRequest(PlaybackTarget(android.net.Uri.fromFile(film).toString()), film.name))
            val field = Media3Player::class.java.getDeclaredField("engine").apply { isAccessible = true }
            val end = SystemClock.elapsedRealtime() + 10_000
            while (field.get(player) == null && SystemClock.elapsedRealtime() < end) Thread.sleep(2)
            val engine = field.get(player) as ExoPlayer
            instrumentation.runOnMainSync { engine.volume = 0.002f }
            player.await("the film to play") { it.status == PlayerStatus.PLAYING && it.positionMs > 1_000 }
            val track = assertNotNull(trackOf(engine), "the engine's sound output")
            Thread.sleep(3_000)
            val before = settled(engine, track)
            val beforeTaken = (1..20).map { Thread.sleep(50); overTaken(engine, track) }.median()
            Log.i("RefluxPause", "${film.name}: ${track.sampleRate} Hz, format ${track.audioFormat}, buffer ${track.bufferSizeInFrames * 1_000L / track.sampleRate} ms, to a Bluetooth output ${track.routedDevice?.type in BLUETOOTH}")
            val worst = ArrayList<Double>()
            val failed = ArrayList<String>()
            for (pauseMs in listOf(50L, 300L, 1_000L, 4_000L, 100L, 100L)) {
                val stamp = AudioTimestamp()
                player.pause()
                Thread.sleep(pauseMs)
                player.play()
                val resumed = SystemClock.elapsedRealtime()
                val readings = ArrayList<Pair<Long, Double>>()
                val overTaken = ArrayList<Pair<Long, Double>>()
                val traced = ArrayList<String>()
                var impossible = 0
                val bluetooth = track.routedDevice?.type in BLUETOOTH
                while (SystemClock.elapsedRealtime() - resumed < 3_000) {
                    raw(engine, track, stamp, resumed)?.let { traced += it }
                    overTaken += SystemClock.elapsedRealtime() - resumed to overTaken(engine, track) - beforeTaken
                    if (saysMoreThanItTook(track, stamp)) impossible++
                    else between(engine, track, stamp)?.let { readings += SystemClock.elapsedRealtime() - resumed to it - before }
                    Thread.sleep(50)
                }
                assertTrue(trackOf(engine) === track, "one output through the pause")
                Log.i("RefluxPause", "trace $pauseMs ms: ${traced.filterIndexed { index, _ -> index < 12 || index % 5 == 0 }.joinToString(" ")}")
                fun List<Pair<Long, Double>>.parts() = PARTS.map { part -> filter { it.first in part }.map { it.second }.takeIf { it.isNotEmpty() }?.median() }
                fun List<Double?>.said() = joinToString(" ") { it?.let { ms -> "%.0f".format(ms) } ?: "-" }
                val toPresented = readings.parts()
                val toTaken = overTaken.parts()
                Log.i("RefluxPause", "${film.name}, $pauseMs ms: the clock ahead of the sound by ${toPresented.said()} ms; of what the output has taken, less the delay before: ${toTaken.said()} ms; $impossible readings of more presented than taken")
                // From half a second after Play on.
                worst += PARTS.indices.drop(2).map { at ->
                    val byTaken = assertNotNull(toTaken[at], "the output says what it has taken")
                    val byPresented = toPresented[at]
                    // How far the output's own delay is from the one before the pause.
                    val miscounts = byPresented == null && impossible > 0 || byPresented != null && abs(byPresented - byTaken) > 50
                    if (miscounts) Log.w("RefluxPause", "$pauseMs ms, ${PARTS[at]}: the output's count changed by ${byPresented?.let { it - byTaken }} ms")
                    val shift = if (miscounts && !bluetooth) byTaken else assertNotNull(byPresented, "the output says where it is")
                    abs(shift).also { if (it > 60) failed += "$pauseMs ms, ${PARTS[at]}: $shift ms" }
                }
            }
            assertTrue(failed.isEmpty(), "the clock moved against the sound across a pause: $failed")
            Log.i("RefluxPause", "${film.name}: at most ${"%.0f".format(worst.max())} ms from half a second after Play")
        } finally {
            player.close()
            instrumentation.runOnMainSync { activity.finish() }
            if (given == null) film.delete()
            world.close()
        }
    }

    private fun settled(engine: ExoPlayer, track: AudioTrack): Double {
        val stamp = AudioTimestamp()
        val readings = (1..20).mapNotNull { Thread.sleep(50); between(engine, track, stamp) }
        assertTrue(readings.size >= 10, "the output says where it is: ${readings.size} readings")
        return readings.median()
    }

    /** The engine's place less that of the sound now leaving the output, in milliseconds, or null while the output does not say. */
    private fun between(engine: ExoPlayer, track: AudioTrack, stamp: AudioTimestamp): Double? {
        var result: Double? = null
        instrumentation.runOnMainSync {
            val fresh = track.getTimestamp(stamp) && System.nanoTime() - stamp.nanoTime in 0..500_000_000L
            if (fresh && engine.isPlaying) {
                val heard = stamp.framePosition * 1_000.0 / track.sampleRate + (System.nanoTime() - stamp.nanoTime) / 1_000_000.0
                result = engine.currentPosition - heard
            }
        }
        return result
    }

    /** The engine's place less what the output has taken from Reflux: it keeps the output's delay, so it may not change across a pause either. */
    private fun overTaken(engine: ExoPlayer, track: AudioTrack): Double {
        var result = 0.0
        instrumentation.runOnMainSync { result = engine.currentPosition - (track.playbackHeadPosition.toLong() and 0xFFFFFFFFL) * 1_000.0 / track.sampleRate }
        return result
    }

    /** An output cannot have presented what it has not taken. A tablet said so after a pause, and then the same place for seconds. */
    private fun saysMoreThanItTook(track: AudioTrack, stamp: AudioTimestamp): Boolean {
        var result = false
        instrumentation.runOnMainSync {
            result = track.getTimestamp(stamp) && stamp.framePosition > (track.playbackHeadPosition.toLong() and 0xFFFFFFFFL) + track.sampleRate / 10
        }
        return result
    }

    /** For the log: milliseconds since Play, then the engine's place, the output's head, and its timestamp, each less that time. */
    private fun raw(engine: ExoPlayer, track: AudioTrack, stamp: AudioTimestamp, resumed: Long): String? {
        var result: String? = null
        instrumentation.runOnMainSync {
            val now = SystemClock.elapsedRealtime() - resumed
            val said = track.getTimestamp(stamp)
            val rate = track.sampleRate
            result = "$now:${engine.currentPosition - now}/${track.playbackHeadPosition * 1_000L / rate - now}/" +
                if (said) "${stamp.framePosition * 1_000L / rate + (System.nanoTime() - stamp.nanoTime) / 1_000_000 - now}(${(System.nanoTime() - stamp.nanoTime) / 1_000_000})" else "-"
        }
        return result
    }

    private val PARTS = listOf(0L..250L, 250L..500L, 500L..1_000L, 1_000L..2_000L, 2_000L..3_000L)

    private fun List<Double>.median() = sorted()[size / 2]

    /** The platform's output, found from the engine through Media3's own objects: it has no public way to it. */
    private fun trackOf(engine: ExoPlayer): AudioTrack? {
        val seen = IdentityHashMap<Any, Unit>()
        val next = ArrayDeque<Any>().apply { add(engine) }
        while (next.isNotEmpty()) {
            val at = next.removeFirst()
            if (seen.put(at, Unit) != null) continue
            if (at is AudioTrack) return at.takeIf { it.state == AudioTrack.STATE_INITIALIZED && it.playState != AudioTrack.PLAYSTATE_STOPPED } ?: continue
            if (at is Array<*>) { at.filterNotNullTo(next); continue }
            var type: Class<*>? = at.javaClass
            while (type != null && type.isPlayers()) {
                for (field in type.declaredFields) {
                    if (field.type.isPrimitive || Modifier.isStatic(field.modifiers)) continue
                    val value = runCatching { field.isAccessible = true; field.get(at) }.getOrNull() ?: continue
                    if (value is AudioTrack || value is Array<*> || value.javaClass.isPlayers()) next += value
                }
                type = type.superclass
            }
        }
        return null
    }

    /** Media3's, or the layer of Reflux's own over its output. */
    private fun Class<*>.isPlayers() = name.startsWith("androidx.media3.") || name.startsWith("dev.reflux.android.playback.")

    private companion object {
        val BLUETOOTH = setOf(android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, android.media.AudioDeviceInfo.TYPE_BLE_HEADSET, android.media.AudioDeviceInfo.TYPE_BLE_SPEAKER)
    }
}
