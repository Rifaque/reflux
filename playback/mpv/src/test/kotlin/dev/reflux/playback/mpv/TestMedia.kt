package dev.reflux.playback.mpv

import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.util.concurrent.TimeUnit

/** Generates small real media files with FFmpeg for engine tests. */
object TestMedia {
    val ffmpegAvailable: Boolean by lazy {
        runCatching { ProcessBuilder("ffmpeg", "-version").start().waitFor(10, TimeUnit.SECONDS) }.getOrDefault(false)
    }

    /** 3 s of 320x240 H.264 with English and Japanese AAC audio and an embedded English subtitle. */
    fun multiTrackMkv(directory: Path): Path {
        val srt = directory.resolve("embedded.srt")
        Files.writeString(srt, "1\n00:00:00,000 --> 00:00:02,000\nHello\n")
        val output = directory.resolve("Sample (2020).mkv")
        val chapters = directory.resolve("chapters.txt")
        Files.writeString(
            chapters,
            ";FFMETADATA1\n[CHAPTER]\nTIMEBASE=1/1000\nSTART=0\nEND=1000\ntitle=Intro\n[CHAPTER]\nTIMEBASE=1/1000\nSTART=1000\nEND=3000\ntitle=Chapter 1\n",
        )
        run(
            "ffmpeg", "-y", "-loglevel", "error",
            "-f", "lavfi", "-i", "testsrc=duration=3:size=320x240:rate=24",
            "-f", "lavfi", "-i", "sine=frequency=440:duration=3",
            "-f", "lavfi", "-i", "sine=frequency=660:duration=3",
            "-i", srt.toString(),
            "-i", chapters.toString(),
            "-map", "0:v", "-map", "1:a", "-map", "2:a", "-map", "3:s", "-map_chapters", "4",
            "-c:v", "libx264", "-pix_fmt", "yuv420p", "-c:a", "aac", "-ac:a:1", "6", "-c:s", "srt",
            "-metadata:s:a:0", "language=eng", "-metadata:s:a:1", "language=jpn", "-metadata:s:s:0", "language=eng",
            output.toString(),
        )
        return output
    }

    /** 3 s of H.264 with English audio and one subtitle the file marks as default, not forced, in no language. */
    fun defaultSubtitleMkv(directory: Path): Path {
        val srt = directory.resolve("default.srt")
        Files.writeString(srt, "1\n00:00:00,000 --> 00:00:03,000\nHello\n")
        val output = directory.resolve("Default subtitle.mkv")
        run(
            "ffmpeg", "-y", "-loglevel", "error",
            "-f", "lavfi", "-i", "testsrc=duration=3:size=320x240:rate=24",
            "-f", "lavfi", "-i", "sine=frequency=440:duration=3",
            "-i", srt.toString(),
            "-map", "0:v", "-map", "1:a", "-map", "2:s",
            "-c:v", "libx264", "-pix_fmt", "yuv420p", "-c:a", "aac", "-c:s", "srt",
            "-metadata:s:a:0", "language=eng", "-disposition:s:0", "default",
            output.toString(),
        )
        return output
    }

    /**
     * 40 s of H.264 and audio cut off after its first quarter, its header still saying 40 s: what a stream whose
     * server went away looks like to the engine.
     */
    fun truncatedMkv(directory: Path): Path {
        val output = directory.resolve("Truncated.mkv")
        run(
            "ffmpeg", "-y", "-loglevel", "error",
            "-f", "lavfi", "-i", "testsrc=duration=40:size=320x240:rate=24",
            "-f", "lavfi", "-i", "sine=frequency=440:duration=40",
            "-c:v", "libx264", "-pix_fmt", "yuv420p", "-c:a", "aac",
            output.toString(),
        )
        FileChannel.open(output, StandardOpenOption.WRITE).use { it.truncate(it.size() / 4) }
        return output
    }

    /** 3 s of H.264 with an audio track in a codec no decoder knows: its name in the file is overwritten. */
    fun undecodableAudioMkv(directory: Path): Path {
        val output = directory.resolve("Undecodable.mkv")
        run(
            "ffmpeg", "-y", "-loglevel", "error",
            "-f", "lavfi", "-i", "testsrc=duration=3:size=320x240:rate=24",
            "-f", "lavfi", "-i", "sine=frequency=440:duration=3",
            "-c:v", "libx264", "-pix_fmt", "yuv420p", "-c:a", "aac",
            output.toString(),
        )
        val bytes = String(Files.readAllBytes(output), Charsets.ISO_8859_1)
        check("A_AAC" in bytes) { "the file names its audio codec some other way" }
        Files.write(output, bytes.replace("A_AAC", "A_ZZZ").toByteArray(Charsets.ISO_8859_1))
        return output
    }

    /** The same, its picture's codec overwritten instead: sound that plays, and a picture nothing decodes. */
    fun undecodableVideoMkv(directory: Path, sound: Boolean = true): Path {
        val output = directory.resolve(if (sound) "NoPicture.mkv" else "Nothing.mkv")
        val audio = if (sound) arrayOf("-f", "lavfi", "-i", "sine=frequency=440:duration=3", "-c:a", "aac") else emptyArray()
        run(
            "ffmpeg", "-y", "-loglevel", "error", "-f", "lavfi", "-i", "testsrc=duration=3:size=320x240:rate=24",
            *audio, "-c:v", "libx264", "-pix_fmt", "yuv420p", output.toString(),
        )
        val bytes = String(Files.readAllBytes(output), Charsets.ISO_8859_1)
        check("V_MPEG4/ISO/AVC" in bytes) { "the file names its video codec some other way" }
        Files.write(output, bytes.replace("V_MPEG4/ISO/AVC", "V_MPEG4/ISO/ZZZ").toByteArray(Charsets.ISO_8859_1))
        return output
    }

    /** 3 s of [codec] and [audio] in [name]'s container, for formats hardware decoders leave to software. */
    fun encoded(directory: Path, name: String, codec: List<String>, audio: List<String>): Path {
        val output = directory.resolve(name)
        run(
            *(listOf("ffmpeg", "-y", "-loglevel", "error", "-f", "lavfi", "-i", "testsrc2=duration=3:size=352x288:rate=25", "-f", "lavfi", "-i", "sine=frequency=440:duration=3:sample_rate=48000") +
                codec + audio + listOf("-strict", "-2", output.toString())).toTypedArray(),
        )
        return output
    }

    /** 2 s of 10-bit HEVC tagged as HDR10 (PQ transfer). */
    fun hdrHevcMp4(directory: Path): Path {
        val output = directory.resolve("hdr.mp4")
        run(
            "ffmpeg", "-y", "-loglevel", "error",
            "-f", "lavfi", "-i", "testsrc2=duration=2:size=640x360:rate=24",
            // Tagged in the bitstream by the encoder: newer FFmpeg no longer copies the output colour
            // options below into the HEVC stream, and a probe reads the stream.
            "-c:v", "libx265", "-pix_fmt", "yuv420p10le",
            "-x265-params", "log-level=error:colorprim=bt2020:transfer=smpte2084:colormatrix=bt2020nc",
            "-color_primaries", "bt2020", "-color_trc", "smpte2084", "-colorspace", "bt2020nc",
            output.toString(),
        )
        return output
    }

    /** 6 s of H.264 and sound in three chapters of 2 s each, named "Opening", "Middle" and "End". */
    fun threeChaptersMkv(directory: Path): Path {
        val output = directory.resolve("Three chapters.mkv")
        val chapters = directory.resolve("three.txt")
        Files.writeString(
            chapters,
            ";FFMETADATA1\n" + listOf("Opening" to 0, "Middle" to 2000, "End" to 4000).joinToString("") { (name, start) ->
                "[CHAPTER]\nTIMEBASE=1/1000\nSTART=$start\nEND=${start + 2000}\ntitle=$name\n"
            },
        )
        run(
            "ffmpeg", "-y", "-loglevel", "error",
            "-f", "lavfi", "-i", "testsrc=duration=6:size=320x240:rate=24",
            "-f", "lavfi", "-i", "sine=frequency=440:duration=6",
            "-i", chapters.toString(),
            "-map", "0:v", "-map", "1:a", "-map_chapters", "2",
            "-c:v", "libx264", "-pix_fmt", "yuv420p", "-c:a", "aac",
            output.toString(),
        )
        return output
    }

    /** 3 s with two picture tracks (the second smaller), and sound. */
    fun twoPicturesMkv(directory: Path): Path {
        val output = directory.resolve("Two pictures.mkv")
        run(
            "ffmpeg", "-y", "-loglevel", "error",
            "-f", "lavfi", "-i", "testsrc=duration=3:size=320x240:rate=24",
            "-f", "lavfi", "-i", "testsrc2=duration=3:size=160x120:rate=24",
            "-f", "lavfi", "-i", "sine=frequency=440:duration=3",
            "-map", "0:v", "-map", "1:v", "-map", "2:a",
            "-c:v", "libx264", "-pix_fmt", "yuv420p", "-c:a", "aac",
            "-metadata:s:v:0", "title=Main", "-metadata:s:v:1", "title=Alternate",
            output.toString(),
        )
        return output
    }

    /** [seconds] of a 440 Hz sine as 16-bit WAV: its length and its pitch are what a speed test measures. */
    fun toneWav(directory: Path, seconds: Int = 4): Path {
        val output = directory.resolve("tone.wav")
        run("ffmpeg", "-y", "-loglevel", "error", "-f", "lavfi", "-i", "sine=frequency=440:sample_rate=44100:duration=$seconds", "-c:a", "pcm_s16le", output.toString())
        return output
    }

    /** 3 s of interlaced (top field first) 640x480 H.264. */
    fun interlacedMkv(directory: Path): Path {
        val output = directory.resolve("Interlaced.mkv")
        run(
            "ffmpeg", "-y", "-loglevel", "error",
            "-f", "lavfi", "-i", "testsrc=duration=3:size=640x480:rate=50",
            "-vf", "interlace=scan=tff", "-flags", "+ildct+ilme", "-c:v", "libx264", "-pix_fmt", "yuv420p", "-x264-params", "tff=1",
            output.toString(),
        )
        return output
    }

    /** 5 s of 720x576 H.264 whose pixels are 16:15, as a DVD's: shown 768 wide. */
    fun anamorphicMkv(directory: Path): Path {
        val output = directory.resolve("Anamorphic.mkv")
        run(
            "ffmpeg", "-y", "-loglevel", "error",
            "-f", "lavfi", "-i", "testsrc=duration=5:size=720x576:rate=25",
            "-vf", "setsar=16/15", "-c:v", "libx264", "-pix_fmt", "yuv420p",
            output.toString(),
        )
        return output
    }

    private fun run(vararg command: String) {
        val process = ProcessBuilder(*command).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().readText()
        check(process.waitFor(60, TimeUnit.SECONDS) && process.exitValue() == 0) { "ffmpeg failed: $output" }
    }
}
