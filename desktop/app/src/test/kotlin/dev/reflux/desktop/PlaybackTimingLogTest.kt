package dev.reflux.desktop

import dev.reflux.core.playback.DisplayCapabilities
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.playback.mpv.DesktopCapabilities
import dev.reflux.playback.mpv.MpvPlayer
import org.junit.Assume.assumeTrue
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * The opt-in playback timing log (B-139) against the real engine: it records what libmpv reports about keeping time, while a
 * film plays and once more at the end, and never the film's file or name. Skipped where libmpv or FFmpeg is missing, except
 * where the environment promises them (`REFLUX_REQUIRE_ENGINE_TESTS=true`).
 */
class PlaybackTimingLogTest {
    @Test
    fun itRecordsTheEnginesTimingAndNothingThatNamesTheFilm() {
        val present = MpvPlayer.isAvailable && ffmpegAvailable
        val what = "libmpv and ffmpeg are needed"
        if (System.getenv("REFLUX_REQUIRE_ENGINE_TESTS") == "true") assertTrue(present, what) else assumeTrue(what, present)

        val directory = Files.createTempDirectory("reflux-timing")
        val film = directory.resolve("Private Holiday Film.mkv").toFile()
        val ffmpeg = ProcessBuilder(
            "ffmpeg", "-y", "-loglevel", "error", "-f", "lavfi", "-i", "testsrc2=size=320x240:rate=24", "-f", "lavfi", "-i",
            "sine=frequency=440:sample_rate=48000", "-t", "4", "-c:v", "mpeg4", "-c:a", "mp2", "-shortest", film.path,
        ).redirectErrorStream(true).start()
        check(ffmpeg.waitFor(60, TimeUnit.SECONDS) && ffmpeg.exitValue() == 0)

        val engine = MpvPlayer.create(DesktopCapabilities.of(DisplayCapabilities(1920, 1080)), mapOf("vo" to "null", "ao" to "null"))!!
        val lines = java.util.Collections.synchronizedList(mutableListOf<String>())
        try {
            engine.load(PlaybackRequest(PlaybackTarget(film.toURI().toString()), "Private Holiday Film"))
            val log = PlaybackTimingLog(engine, renderer = null, record = { lines += it }, intervalMs = 500)
            log.start()
            val until = System.currentTimeMillis() + 10_000
            while (lines.none { it.contains("avsync=0") || it.contains("avsync=-0") } && System.currentTimeMillis() < until) Thread.sleep(100)
            log.stop()
        } finally {
            engine.close()
            film.delete()
            Files.deleteIfExists(directory)
        }

        assertTrue(lines.first().startsWith("Playback timing: on"), lines.toString())
        val samples = lines.filter { it.startsWith("Playback timing: t=") }
        assertTrue(samples.isNotEmpty(), "samples while playing: $lines")
        val sample = samples.last()
        for (field in listOf("pos=", "avsync=", "total-avsync-change=", "dropped(vo)=", "dropped(decoder)=", "delayed=", "fps(container)=24", "heapMb=", "cpuS="))
            assertTrue(field in sample, "$field in $sample")
        assertTrue(lines.last().startsWith("Playback timing: at the end: "), lines.toString())
        assertTrue(lines.none { "Holiday" in it || "reflux-timing" in it || ".mkv" in it }, "nothing names the film: $lines")
    }

    private companion object {
        val ffmpegAvailable: Boolean by lazy {
            runCatching { ProcessBuilder("ffmpeg", "-version").start().waitFor(10, TimeUnit.SECONDS) }.getOrDefault(false)
        }
    }
}
