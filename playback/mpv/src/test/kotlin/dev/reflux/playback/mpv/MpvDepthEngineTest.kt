package dev.reflux.playback.mpv

import dev.reflux.core.playback.Chapter
import dev.reflux.core.playback.ChapterSteps
import dev.reflux.core.playback.DisplayCapabilities
import dev.reflux.core.playback.PictureAdjust
import dev.reflux.core.playback.PictureAspect
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.playback.PlayerState
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.playback.TrackType
import dev.reflux.core.source.PlaybackTarget
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assume.assumeTrue
import java.nio.file.Files
import java.nio.file.Path
import kotlin.math.abs
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The playback depth features against the real libmpv, headless (no window, no sound device): chapters, speed and pitch, picture
 * properties, subtitle delay, video tracks. Skipped where libmpv or FFmpeg is not installed, as the other engine tests are.
 */
class MpvDepthEngineTest {
    private lateinit var directory: Path
    private val capabilities = DesktopCapabilities.of(DisplayCapabilities(1920, 1080))

    @BeforeTest
    fun setUp() {
        needs("libmpv not installed", MpvPlayer.isAvailable)
        needs("ffmpeg not installed", TestMedia.ffmpegAvailable)
        directory = Files.createTempDirectory("reflux-mpv-depth")
    }

    private fun needs(what: String, present: Boolean) {
        if (System.getenv("REFLUX_REQUIRE_ENGINE_TESTS") == "true") assertTrue(present, what) else assumeTrue(what, present)
    }

    @AfterTest
    fun tearDown() {
        if (::directory.isInitialized) directory.toFile().deleteRecursively()
    }

    private fun headless(extra: Map<String, String> = emptyMap()) = MpvPlayer.create(capabilities, mapOf("vo" to "null", "ao" to "null") + extra)!!

    private fun MpvPlayer.await(timeoutMs: Long = 15_000, predicate: (PlayerState) -> Boolean): PlayerState =
        runBlocking { withTimeout(timeoutMs) { state.first(predicate) } }

    private fun MpvPlayer.open(file: Path) = load(PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Fixture"))

    /** AC-PLAY-10-1: each step of a three-chapter fixture lands on the chapter within 100 ms. */
    @Test
    fun chapterStepsLandOnEachChapterWithin100Ms() {
        headless().use { player ->
            player.open(TestMedia.threeChaptersMkv(directory))
            val ready = player.await { it.status == PlayerStatus.PLAYING && it.chapters.size == 3 }
            assertEquals(listOf("Opening", "Middle", "End"), ready.chapters.map { it.title })
            player.pause()
            var position = player.await { it.status == PlayerStatus.PAUSED }.positionMs
            val visited = mutableListOf<Long>()
            repeat(2) {
                val next = ChapterSteps.next(player.state.value.chapters, position)!!
                player.seekTo(next.startMs)
                position = player.await { abs(it.positionMs - next.startMs) < 100 }.positionMs
                visited += position
            }
            visited.zip(listOf(2_000L, 4_000L)).forEach { (landed, chapter) -> assertTrue(abs(landed - chapter) <= 100, "landed at $landed for the chapter at $chapter") }
        }
    }

    /** AC-PLAY-13-1: at each speed the sound is as long as it should be and keeps its pitch, within 1 %. */
    @Test
    fun eachSpeedKeepsTheDurationAndThePitchOfATone() {
        val tone = TestMedia.toneWav(directory, seconds = 4)
        for (speed in dev.reflux.core.playback.PlaybackController.SPEEDS) {
            val out = directory.resolve("out-$speed.wav")
            MpvPlayer.create(capabilities, mapOf("vo" to "null", "ao" to "pcm", "ao-pcm-file" to out.toString(), "ao-pcm-waveheader" to "yes"))!!.use { player ->
                player.setSpeed(speed)
                player.open(tone)
                player.await(30_000) { it.status == PlayerStatus.ENDED }
            }
            val (seconds, hertz) = Tone.measure(out)
            val expected = 4.0 / speed
            assertTrue(abs(seconds - expected) / expected < 0.01, "speed $speed: ${"%.3f".format(seconds)} s instead of ${"%.3f".format(expected)} s")
            assertTrue(abs(hertz - 440.0) / 440.0 < 0.01, "speed $speed: ${"%.1f".format(hertz)} Hz instead of 440 Hz")
        }
    }

    /** AC-PLAY-09-1/3: the picture properties are the engine's defaults with the controls at zero, away from them when moved, and back after one reset. */
    @Test
    fun pictureControlsReachTheEngineAndOneResetBringsThemBack() {
        headless().use { player ->
            player.open(TestMedia.multiTrackMkv(directory))
            player.await { it.status == PlayerStatus.PLAYING }
            // The engine reads an aspect back as a number, not as the "16:9" it was given.
            fun number(text: String) = if (text == "no") -2.0 else text.toDoubleOrNull() ?: text.split(':').takeIf { it.size == 2 }?.let { (w, h) -> w.toDouble() / h.toDouble() }
            fun same(read: String?, expected: String) = read != null && (read == expected || (number(read) != null && number(expected) != null && abs(number(read)!! - number(expected)!!) < 1e-3))
            fun settle(adjust: PictureAdjust) = player.pictureProperties(adjust).forEach { (name, expected) ->
                val arrived = runBlocking { kotlinx.coroutines.withTimeoutOrNull(5_000) { while (!same(player.property(name), expected)) kotlinx.coroutines.delay(20); true } }
                assertTrue(arrived == true, "$name never became $expected; the engine says ${player.property(name)}")
            }
            settle(PictureAdjust.DEFAULT)
            val changed = PictureAdjust(PictureAspect.WIDE, 20, 10, -10, 20, -30, true)
            player.setPicture(changed)
            settle(changed)
            assertEquals("yes", player.property("deinterlace"))
            assertEquals(10.0, player.property("brightness")?.toDouble())
            player.setPicture(PictureAdjust.DEFAULT)
            settle(PictureAdjust.DEFAULT)
            assertEquals("no", player.property("deinterlace"))
            assertEquals(0.0, player.property("brightness")?.toDouble())
        }
    }

    /** A picture whose pixels are not square (a DVD's 720 x 576, shown 768 wide) keeps its shape in every libmpv (B-245). */
    @Test
    fun aPictureWhosePixelsAreNotSquareKeepsItsOwnShape() {
        headless().use { player ->
            player.open(TestMedia.anamorphicMkv(directory))
            player.await { it.status == PlayerStatus.PLAYING }
            fun settle(size: String) {
                fun read() = "${player.property("video-params/dw")}x${player.property("video-params/dh")}"
                val arrived = runBlocking { kotlinx.coroutines.withTimeoutOrNull(5_000) { while (read() != size) kotlinx.coroutines.delay(20); true } }
                assertTrue(arrived == true, "never shown $size; the engine says ${read()}")
            }
            settle("768x576")
            player.setPicture(PictureAdjust(aspect = PictureAspect.WIDE))
            settle("1024x576")
            player.setPicture(PictureAdjust.DEFAULT)
            settle("768x576")
        }
    }

    /** AC-PLAY-09-2 (the property side): deinterlacing is switched on for an interlaced file; the combing itself is a picture check. */
    @Test
    fun deinterlacingIsSwitchedOnForAnInterlacedFile() {
        headless().use { player ->
            player.open(TestMedia.interlacedMkv(directory))
            player.await { it.status == PlayerStatus.PLAYING }
            player.setPicture(PictureAdjust(deinterlace = true))
            runBlocking { withTimeout(5_000) { while (player.property("deinterlace") != "yes") kotlinx.coroutines.delay(20) } }
        }
    }

    /** AC-SUB-03-1/2: the delay reaches the engine in steps of 0.1 s either way, and the next file starts with none. */
    @Test
    fun theSubtitleDelayMovesByTenthsAndTheNextFileStartsWithNone() {
        headless().use { player ->
            fun delay() = player.property("sub-delay")?.toDouble()
            fun settle(expected: Double) = runBlocking { withTimeout(5_000) { while (delay()?.let { abs(it - expected) < 1e-6 } != true) kotlinx.coroutines.delay(20) } }
            player.open(TestMedia.multiTrackMkv(directory))
            player.await { it.status == PlayerStatus.PLAYING }
            for (tenths in listOf(1, 2, 3, -1, -2, -3)) {
                player.setSubtitleDelay(tenths / 10.0)
                settle(tenths / 10.0)
            }
            player.setSubtitleDelay(0.3)
            settle(0.3)
            player.open(TestMedia.defaultSubtitleMkv(directory))
            player.await { it.status == PlayerStatus.PLAYING && it.tracks.any { track -> track.type == TrackType.SUBTITLE } }
            settle(0.0)
        }
    }

    /** AC-PLAY-12-1: a two-picture fixture offers both tracks and switches; an ordinary file offers one. */
    @Test
    fun aFileWithTwoPicturesOffersBothAndSwitches() {
        headless().use { player ->
            player.open(TestMedia.twoPicturesMkv(directory))
            val ready = player.await { it.status == PlayerStatus.PLAYING && it.videoTracks.size == 2 }
            val first = ready.videoTracks[0].id
            val second = ready.videoTracks[1].id
            player.await { it.selectedVideoId == first }
            player.selectVideo(second)
            player.await { it.selectedVideoId == second }
            player.open(TestMedia.multiTrackMkv(directory))
            val ordinary = player.await { it.status == PlayerStatus.PLAYING && it.tracks.isNotEmpty() && it.videoTracks.size <= 1 && it.audioTracks.size == 2 }
            assertEquals(1, ordinary.videoTracks.size, "an ordinary file has one picture and no list")
        }
    }

    /** AC-PLAY-14-2: after a playback the engine names the outputs it used. */
    @Test
    fun afterAPlaybackTheEngineNamesItsOutputs() {
        headless().use { player ->
            player.open(TestMedia.multiTrackMkv(directory))
            val state = player.await { it.status == PlayerStatus.PLAYING && it.output != null }
            val output = state.output!!
            assertEquals("null", output.audio, "the audio output the test asked for")
            assertEquals("null", output.video)
            assertEquals(false, output.audioPassedThrough, "decoded sound is not passed through")
        }
    }
}

/** Measures a PCM WAV (16-bit, or 32-bit float): its length in seconds and its pitch from the zero crossings of the first channel. */
internal object Tone {
    fun measure(file: Path): Pair<Double, Double> {
        val bytes = Files.readAllBytes(file)
        val buffer = java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        var offset = 12
        var channels = 2
        var rate = 44_100
        var bits = 16
        var float = false
        var dataStart = -1
        var dataLength = 0
        while (offset + 8 <= bytes.size) {
            val id = String(bytes, offset, 4, Charsets.US_ASCII)
            val size = buffer.getInt(offset + 4)
            if (id == "fmt ") {
                val tag = buffer.getShort(offset + 8).toInt() and 0xFFFF
                float = tag == 3 || (tag == 0xFFFE && buffer.getShort(offset + 32).toInt() == 3)
                channels = buffer.getShort(offset + 10).toInt()
                rate = buffer.getInt(offset + 12)
                bits = buffer.getShort(offset + 22).toInt()
            }
            if (id == "data") {
                dataStart = offset + 8
                dataLength = if (size <= 0 || dataStart + size > bytes.size) bytes.size - dataStart else size
                break
            }
            offset += 8 + size + (size and 1)
        }
        check(dataStart >= 0) { "no sound data in ${file.fileName}" }
        val step = channels * bits / 8
        val frames = dataLength / step
        fun at(frame: Int): Double {
            val position = dataStart + frame * step
            return when {
                float && bits == 32 -> buffer.getFloat(position).toDouble()
                bits == 16 -> buffer.getShort(position).toDouble()
                bits == 32 -> buffer.getInt(position).toDouble()
                else -> error("a $bits-bit sound is not measured here")
            }
        }
        var crossings = 0
        var previous = at(0)
        for (frame in 1 until frames) {
            val value = at(frame)
            if (previous < 0 && value >= 0) crossings++
            previous = value
        }
        val seconds = frames.toDouble() / rate
        return seconds to crossings / seconds
    }
}
