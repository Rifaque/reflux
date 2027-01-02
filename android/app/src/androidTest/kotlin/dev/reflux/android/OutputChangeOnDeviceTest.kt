package dev.reflux.android

import android.content.Intent
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.SystemClock
import android.util.Log
import androidx.media3.common.Player.DISCONTINUITY_REASON_SEEK
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.playback.Media3Player
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.source.PlaybackTarget
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs
import kotlin.test.assertTrue

/**
 * The film stays where it is when its sound goes to another output (B-392). Android then makes the output anew underneath the engine and
 * counts what the old one held as played: the film jumped by as much. The sound is sent between a phone's loudspeaker and its earpiece; a
 * device without the two skips this. `-e syncFilm name` takes another film, as [SoundAndPictureOnDeviceTest] does. Logged as "RefluxOutput".
 */
@RunWith(AndroidJUnit4::class)
class OutputChangeOnDeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Volatile private var frameTimeUs = -1L
    @Volatile private var frameReleasedNs = 0L
    private val seeks = AtomicInteger()
    private val underruns = AtomicInteger()
    private var late = LATE_MS
    private lateinit var player: Media3Player
    private lateinit var engine: ExoPlayer
    private lateinit var earpiece: AudioDeviceInfo
    private lateinit var speaker: AudioDeviceInfo

    @Test
    fun theFilmStaysWhereItIsWhilePlayingAndPaused() = film {
        val wrong = ArrayList<String>()
        for (round in 1..2) for ((name, paused, to) in listOf(Triple("playing, to the earpiece", false, earpiece), Triple("playing, back", false, speaker), Triple("paused, to the earpiece", true, earpiece), Triple("paused, back", true, speaker))) {
            if (paused) { player.pause(); Thread.sleep(500) }
            val seeksBefore = seeks.get()
            val from = place()
            val began = SystemClock.elapsedRealtime()
            send(to)
            var playedFrom = began
            if (paused) {
                Thread.sleep(1_200)
                val rested = place()
                if (abs(rested - from) > NEAR_MS) wrong += "$name: $rested ms while paused, from $from"
                playedFrom = SystemClock.elapsedRealtime()
                player.play()
            }
            Thread.sleep(late + 1_500)
            val now = place()
            val ahead = now - from - (SystemClock.elapsedRealtime() - playedFrom)
            val picture = picture()
            val returns = seeks.get() - seeksBefore
            Log.i(TAG, "$name: from $from to $now ms, $ahead ms ahead of the wall; went back $returns times; picture against the sound ${picture.joinToString(" ")} ms")
            if (ahead > NEAR_MS || ahead < -late) wrong += "$name: $ahead ms ahead"
            if (returns > 1) wrong += "$name: went back $returns times"
            if (picture.any { abs(it) > 120 }) wrong += "$name: picture $picture ms from the sound"
        }
        Log.i(TAG, "sound underruns ${underruns.get()}, pictures dropped ${dropped()}")
        assertTrue(wrong.isEmpty(), wrong.toString())
    }

    @Test
    fun oneChangeAfterAnotherLeavesItThereToo() = film {
        for (apart in listOf(1_500L, 400L, 100L)) {
            val before = seeks.get()
            val from = place()
            val began = SystemClock.elapsedRealtime()
            repeat(6) { send(if (it % 2 == 0) earpiece else speaker); Thread.sleep(apart) }
            Thread.sleep(4_000)
            val ahead = place() - from - (SystemClock.elapsedRealtime() - began)
            val picture = picture()
            Log.i(TAG, "six changes $apart ms apart: $ahead ms ahead of the wall, went back ${seeks.get() - before} times; picture against the sound ${picture.joinToString(" ")} ms")
            assertTrue(ahead <= NEAR_MS, "$apart ms apart: $ahead ms ahead")
            assertTrue(seeks.get() - before <= 6, "$apart ms apart: went back ${seeks.get() - before} times for six changes")
            assertTrue(picture.all { abs(it) <= 120 }, "$apart ms apart: picture $picture ms from the sound")
        }
    }

    /** A seek before, with and after a change, from either side of the moment the change is noticed: the film is where the viewer went. */
    @Test
    fun aViewersSeekIsNeverUndone() = film {
        val wrong = ArrayList<String>()
        var to = earpiece
        // What a seek costs here with no change at all, to read the others by.
        for (target in listOf(45_000L, 12_000L)) {
            player.seekTo(target)
            Thread.sleep(3_000)
            Log.i(TAG, "a seek alone: ${place() - target - 3_000} ms from where the viewer went")
        }
        for (paused in listOf(false, true)) for (after in listOf(-30L, 0L, 5L, 15L, 30L, 60L, 150L, 400L)) {
            if (paused) { player.pause(); Thread.sleep(300) }
            val target = if (place() > 40_000) 12_000L else 45_000L
            if (after < 0) { player.seekTo(target); Thread.sleep(-after); send(to) } else { send(to); Thread.sleep(after); player.seekTo(target) }
            val asked = SystemClock.elapsedRealtime()
            Thread.sleep(late + 500)
            val off = place() - target - if (paused) 0 else SystemClock.elapsedRealtime() - asked
            Log.i(TAG, "${if (paused) "paused" else "playing"}, a seek $after ms after the change: $off ms from where the viewer went")
            if (off > NEAR_MS || off < -late) wrong += "paused $paused, $after ms: $off"
            if (paused) player.play()
            to = if (to === earpiece) speaker else earpiece
            Thread.sleep(500)
        }
        assertTrue(wrong.isEmpty(), wrong.toString())
    }

    /**
     * Headphones that a person takes out and puts back: `-e byHand seconds`, and not run without it. Reflux pauses as they go; the film is
     * played on here after a moment, each time from where it was paused.
     */
    @Test
    fun headphonesComeAndGo() {
        val seconds = InstrumentationRegistry.getArguments().getString("byHand")?.toLongOrNull()
        assumeTrue("somebody with headphones", seconds != null)
        film {
            val audio = context.getSystemService(AudioManager::class.java)
            fun heard() = if (audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || it.type == AudioDeviceInfo.TYPE_BLE_HEADSET || it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES || it.type == AudioDeviceInfo.TYPE_USB_HEADSET }) "headphones" else "loudspeaker"
            val wrong = ArrayList<String>()
            var on = heard()
            var changes = 0
            var place = place()
            var at = SystemClock.elapsedRealtime()
            var paused = 0L
            Log.i(TAG, "by hand: begins on the $on at $place ms")
            val until = at + seconds!! * 1_000
            while (SystemClock.elapsedRealtime() < until) {
                Thread.sleep(50)
                val now = SystemClock.elapsedRealtime()
                val there = place()
                // Further than the time explains, in one step: that is the jump this is about.
                if (there - place > now - at + NEAR_MS) { wrong += "from $place to $there ms in ${now - at} ms"; Log.w(TAG, "by hand: ${wrong.last()}") }
                if (there < place - 20) Log.i(TAG, "by hand: went back from $place to $there ms")
                place = there
                at = now
                heard().let { if (it != on) { on = it; changes++; Log.i(TAG, "by hand: now on the $on, at $there ms, ${player.state.value.status}, picture against the sound ${picture().joinToString(" ")} ms"); place = place(); at = SystemClock.elapsedRealtime() } }
                if (player.state.value.status == PlayerStatus.PAUSED) { if (paused == 0L) { paused = now; Log.i(TAG, "by hand: paused at $there ms") } else if (now - paused > 2_000) { paused = 0; player.play(); Log.i(TAG, "by hand: played on from $there ms") } }
            }
            Log.i(TAG, "by hand: $changes changes, went back ${seeks.get()} times, underruns ${underruns.get()}, pictures dropped ${dropped()}; picture against the sound ${picture().joinToString(" ")} ms")
            assertTrue(wrong.isEmpty(), wrong.toString())
            assertTrue(changes > 0, "nobody took them out")
        }
    }

    private fun send(to: AudioDeviceInfo) = instrumentation.runOnMainSync { engine.setPreferredAudioDevice(to) }

    private fun place(): Long {
        var place = 0L
        instrumentation.runOnMainSync { place = engine.currentPosition }
        return place
    }

    private fun dropped(): Int {
        var dropped = 0
        instrumentation.runOnMainSync { dropped = engine.videoDecoderCounters?.run { ensureUpdated(); droppedBufferCount } ?: 0 }
        return dropped
    }

    /** The picture against the sound's clock, five times in a second; above zero the picture is ahead. */
    private fun picture(): List<Long> = List(5) {
        var off = 0L
        instrumentation.runOnMainSync { off = (frameTimeUs + (System.nanoTime() - frameReleasedNs) / 1_000) / 1_000 - engine.currentPosition }
        Thread.sleep(200)
        off
    }

    private fun film(test: () -> Unit) {
        val outputs = context.getSystemService(AudioManager::class.java).getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val both = listOf(AudioDeviceInfo.TYPE_BUILTIN_EARPIECE, AudioDeviceInfo.TYPE_BUILTIN_SPEAKER).map { type -> outputs.firstOrNull { it.type == type } }
        assumeTrue("an earpiece and a loudspeaker", both.all { it != null })
        earpiece = both[0]!!
        speaker = both[1]!!
        val given = InstrumentationRegistry.getArguments().getString("syncFilm")?.let { File(context.cacheDir, it) }
        if (given != null) late = LATE_LARGE_MS
        val film = given ?: File(context.cacheDir, "output-clip.mp4").also { file ->
            instrumentation.context.assets.open("clip.mp4").use { input -> file.outputStream().use { input.copyTo(it) } }
        }
        val world = DeviceWorld("output")
        player = Media3Player(context, world.environment.capabilities)
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            instrumentation.runOnMainSync {
                val surface = android.view.SurfaceView(activity).apply { setZOrderOnTop(true) }
                activity.addContentView(surface, android.view.ViewGroup.LayoutParams(640, 360))
                player.attach(surface)
                activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            player.load(PlaybackRequest(PlaybackTarget(android.net.Uri.fromFile(film).toString()), film.name))
            player.await("the film to play") { it.status == PlayerStatus.PLAYING && it.positionMs > 1_000 }
            engine = Media3Player::class.java.getDeclaredField("engine").apply { isAccessible = true }.get(player) as ExoPlayer
            instrumentation.runOnMainSync {
                // Not silent: some devices put an output that is given nothing to hear into another way of playing.
                engine.volume = 0.002f
                engine.setVideoFrameMetadataListener { presentationTimeUs, releaseTimeNs, _, _ -> frameTimeUs = presentationTimeUs; frameReleasedNs = releaseTimeNs }
                engine.addAnalyticsListener(object : AnalyticsListener {
                    override fun onAudioUnderrun(eventTime: AnalyticsListener.EventTime, bufferSize: Int, bufferSizeMs: Long, elapsedSinceLastFeedMs: Long) { underruns.incrementAndGet() }

                    override fun onPositionDiscontinuity(eventTime: AnalyticsListener.EventTime, oldPosition: androidx.media3.common.Player.PositionInfo, newPosition: androidx.media3.common.Player.PositionInfo, reason: Int) {
                        if (reason == DISCONTINUITY_REASON_SEEK) seeks.incrementAndGet()
                    }
                })
            }
            Thread.sleep(3_000)
            test()
        } finally {
            player.close()
            instrumentation.runOnMainSync { activity.finish() }
            if (given == null) film.delete()
            world.close()
        }
    }

    private companion object {
        const val TAG = "RefluxOutput"
        const val NEAR_MS = 150L

        /**
         * What a change may cost: the device is silent for most of a second while it moves the sound, and then the film is sought. A seek alone
         * took a phone 0.3 s with the clip and 0.7 to 1.3 s with a 4K film, which is decoded again from its last whole picture.
         */
        const val LATE_MS = 2_500L
        const val LATE_LARGE_MS = 4_000L
    }
}
