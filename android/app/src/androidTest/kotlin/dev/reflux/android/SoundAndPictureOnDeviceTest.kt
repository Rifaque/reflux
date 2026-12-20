package dev.reflux.android

import android.content.Intent
import android.os.SystemClock
import android.util.Log
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.playback.Media3Player
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.source.PlaybackTarget
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs
import kotlin.test.assertTrue

/**
 * The picture keeps to the sound while a film plays on, through a pause and a seek. Twice a second, the time of the frame on
 * screen is compared with the engine's clock, which is the sound's. What the output adds after that (Bluetooth, a television's
 * own processing) is not seen here.
 *
 * A minute of the generated clip by default. Longer, with a film already in the application's cache:
 * `-e syncSeconds 600 -e syncFilm name.mkv`. The measurements are logged as "RefluxSync".
 */
@RunWith(AndroidJUnit4::class)
class SoundAndPictureOnDeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Volatile private var frameTimeUs = -1L
    @Volatile private var frameReleasedNs = 0L

    @Test
    fun thePictureKeepsToTheSound() {
        val arguments = InstrumentationRegistry.getArguments()
        val seconds = arguments.getString("syncSeconds")?.toInt() ?: 60
        val given = arguments.getString("syncFilm")?.let { File(context.cacheDir, it) }
        val film = given ?: File(context.cacheDir, "sync-clip.mp4").also { file ->
            instrumentation.context.assets.open("clip.mp4").use { input -> file.outputStream().use { input.copyTo(it) } }
        }
        val world = DeviceWorld("sync")
        val player = Media3Player(context, world.environment.capabilities)
        // The surface has to be on a screen: a decoder without one shows no frame.
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val underruns = AtomicInteger()
        try {
            instrumentation.runOnMainSync {
                val surface = android.view.SurfaceView(activity).apply { setZOrderOnTop(true) }
                activity.addContentView(surface, android.view.ViewGroup.LayoutParams(640, 360))
                player.attach(surface)
                activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            player.load(PlaybackRequest(PlaybackTarget(android.net.Uri.fromFile(film).toString()), film.name))
            player.await("the film to play") { it.status == PlayerStatus.PLAYING && it.positionMs > 1_000 }
            val engine = Media3Player::class.java.getDeclaredField("engine").apply { isAccessible = true }.get(player) as ExoPlayer
            instrumentation.runOnMainSync {
                engine.setVideoFrameMetadataListener { presentationTimeUs, releaseTimeNs, _, _ ->
                    frameTimeUs = presentationTimeUs
                    frameReleasedNs = releaseTimeNs
                }
                engine.addAnalyticsListener(object : AnalyticsListener {
                    override fun onAudioUnderrun(eventTime: AnalyticsListener.EventTime, bufferSize: Int, bufferSizeMs: Long, elapsedSinceLastFeedMs: Long) {
                        underruns.incrementAndGet()
                    }
                })
            }
            val offsets = ArrayList<Double>()
            val parts = listOf("from the start" to {}, "after a pause" to { player.pause(); Thread.sleep(3_000); player.play() }, "after a seek" to { player.seekTo(5_000) })
            for ((part, before) in parts) {
                before()
                Thread.sleep(3_000)
                val measured = measure(engine, seconds / parts.size)
                offsets += measured
                Log.i("RefluxSync", "${film.name} $part: first ${"%.1f".format(measured.take(10).median())} ms, last ${"%.1f".format(measured.takeLast(10).median())} ms, furthest ${"%.1f".format(measured.maxBy { abs(it) })} ms, of ${measured.size}")
                val drift = measured.takeLast(10).median() - measured.take(10).median()
                assertTrue(abs(drift) <= 40.0, "$part: the picture moved $drift ms against the sound in ${measured.size / 2} s: $measured")
            }
            var dropped = 0
            instrumentation.runOnMainSync { dropped = engine.videoDecoderCounters?.droppedBufferCount ?: 0 }
            Log.i("RefluxSync", "${film.name}: dropped $dropped, sound underruns ${underruns.get()}")
            // Past about 80 ms a viewer begins to see it. One reading may be late on a busy device; the typical one may not.
            assertTrue(abs(offsets.median()) <= 80.0, "picture against sound: ${offsets.median()} ms")
            assertTrue(offsets.count { abs(it) > 80.0 } <= offsets.size / 20, "more than one reading in twenty was beyond 80 ms: $offsets")
        } finally {
            player.close()
            instrumentation.runOnMainSync { activity.finish() }
            if (given == null) film.delete()
            world.close()
        }
    }

    /** The picture against the sound in milliseconds, twice a second; above zero the picture is ahead. */
    private fun measure(engine: ExoPlayer, seconds: Int): List<Double> {
        val readings = ArrayList<Double>()
        val end = SystemClock.elapsedRealtime() + seconds * 1_000L
        while (SystemClock.elapsedRealtime() < end) {
            instrumentation.runOnMainSync {
                val soundUs = engine.currentPosition * 1_000
                if (engine.isPlaying) readings += (frameTimeUs + (System.nanoTime() - frameReleasedNs) / 1_000 - soundUs) / 1_000.0
            }
            Thread.sleep(500)
        }
        assertTrue(readings.size >= seconds, "the film played while it was measured: ${readings.size} readings in $seconds s")
        return readings
    }

    private fun List<Double>.median() = sorted()[size / 2]
}
