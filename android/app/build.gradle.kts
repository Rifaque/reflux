import java.util.zip.ZipFile

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

/**
 * Whether FFmpeg's software sound decoders are built in (B-230): only with -Preflux.softwareAudio=true, for development on the
 * project's own devices. No build with them may be distributed until the patent, licensing, source and provenance reviews are
 * done (DECISIONS.md, 2026-12-20), so there is no release build with them at all (`beforeVariants` below).
 */
val softwareAudio = rootProject.extra["reflux.softwareAudio"] as Boolean

android {
    namespace = "dev.reflux.android"
    compileSdk = 37

    defaultConfig {
        // Declared once, in gradle.properties; the Kotlin namespace stays dev.reflux.android (DECISIONS.md).
        applicationId = rootProject.extra["reflux.applicationId"] as String
        minSdk = 26
        targetSdk = 36
        // Both derive from reflux.version (docs/release/VERSIONING.md); never set them here.
        versionCode = rootProject.extra["reflux.versionCode"] as Int
        versionName = rootProject.extra["reflux.version"] as String
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // The launcher label; the debug build type says so in its own (below).
        manifestPlaceholders["appLabel"] = "Reflux"
        // The metadata provider's application identifier, Trakt's Client ID (DECISIONS.md, "Trakt is the metadata
        // provider"): -Preflux.trakt.clientId=<id> or REFLUX_TRAKT_CLIENT_ID (a GitHub Actions variable in a release).
        // It is not a secret, but it is not in the repository either: development and production use different IDs.
        // Without one, the app makes no lookups.
        (providers.gradleProperty("reflux.trakt.clientId").orNull ?: providers.environmentVariable("REFLUX_TRAKT_CLIENT_ID").orNull)
            ?.trim()?.takeIf { it.isNotEmpty() }?.let { resValue("string", "reflux_trakt_client_id", it) }
        // -Preflux.jellyfin=<url> points the on-device continuity test at a real server (see JellyfinContinuityTest).
        providers.gradleProperty("reflux.jellyfin").orNull?.takeIf { it.isNotBlank() }?.let { testInstrumentationRunnerArguments["refluxJellyfin"] = it }
    }

    // A release is signed only with a key that lives outside the repository (docs/release/RELEASE.md, "Signing"): a
    // keystore named by REFLUX_SIGNING_STORE_FILE, or `reflux.signing.*` properties in the user's own
    // ~/.gradle/gradle.properties. Without one, a release builds unsigned, and the release tooling refuses it.
    val signing = listOf("STORE_FILE", "STORE_PASSWORD", "KEY_ALIAS", "KEY_PASSWORD").associateWith { key ->
        providers.environmentVariable("REFLUX_SIGNING_$key").orNull
            ?: providers.gradleProperty("reflux.signing." + key.lowercase().replace('_', '.')).orNull
    }
    if (signing.values.all { !it.isNullOrBlank() }) {
        signingConfigs.create("release") {
            storeFile = file(signing.getValue("STORE_FILE")!!)
            storePassword = signing.getValue("STORE_PASSWORD")
            keyAlias = signing.getValue("KEY_ALIAS")
            keyPassword = signing.getValue("KEY_PASSWORD")
        }
    }

    buildTypes {
        // A debug build is its own app on the device, never the permanent identity: it installs beside a store or
        // release build instead of over it, and is never registered or listed (DECISIONS.md, "The permanent Android
        // identity"). The test APK follows: <applicationId>.debug.test. The release build type keeps the ID exactly.
        debug {
            applicationIdSuffix = ".debug"
            manifestPlaceholders["appLabel"] = "Reflux (debug)"
            // -Preflux.measured=true: the debug app compiled as a release is, for measuring starts and frames (PERF-04). It
            // keeps the debug app's identity, key and library, and is never given to anyone. "names" leaves it unshrunk, so that
            // the profile it records has the source's names (tools/qa/baseline-profile.py).
            val measured = providers.gradleProperty("reflux.measured").orNull
            if (measured == "true" || measured == "names") {
                isDebuggable = false
                isMinifyEnabled = measured == "true"
                isShrinkResources = measured == "true"
                proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro", "src/measured/names.pro")
                sourceSets["debug"].manifest.srcFile("src/measured/AndroidManifest.xml")
            }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }

    buildFeatures {
        compose = true
        // The metadata provider's credential arrives as a generated string resource (defaultConfig, above).
        resValues = true
    }
}

kotlin {
    jvmToolchain(21)
}

/**
 * Three minutes of generated video for the on-device playback tests, made with FFmpeg the way the desktop
 * tests make theirs, so that no media is kept in the repository.
 */
abstract class GenerateTestMedia : DefaultTask() {
    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @get:Inject
    abstract val exec: ExecOperations

    @TaskAction
    fun generate() {
        val clip = output.get().file("clip.mp4").asFile
        exec.exec {
            commandLine(
                "ffmpeg", "-loglevel", "error", "-y",
                "-f", "lavfi", "-i", "testsrc=size=320x180:rate=5", "-f", "lavfi", "-i", "sine=frequency=440",
                "-t", "180", "-c:v", "libx264", "-preset", "ultrafast", "-crf", "38", "-pix_fmt", "yuv420p", "-g", "5",
                "-c:a", "aac", "-b:a", "32k", "-metadata:s:a:0", "language=eng", clip.path,
            )
        }
        // English in DTS and French in AAC: what tells a plan's track from whatever else would play.
        exec.exec {
            commandLine(
                "ffmpeg", "-loglevel", "error", "-y",
                "-f", "lavfi", "-i", "testsrc=size=320x180:rate=5", "-f", "lavfi", "-i", "sine=frequency=440", "-f", "lavfi", "-i", "sine=frequency=660",
                "-t", "20", "-map", "0:v", "-map", "1:a", "-map", "2:a",
                "-c:v", "libx264", "-preset", "ultrafast", "-crf", "38", "-pix_fmt", "yuv420p", "-g", "5",
                "-c:a:0", "dca", "-strict", "-2", "-ar", "48000", "-ac", "2", "-c:a:1", "aac", "-b:a:1", "64k",
                "-metadata:s:a:0", "language=eng", "-metadata:s:a:1", "language=fre", output.get().file("tracks.mkv").asFile.path,
            )
        }
        // Picture with DTS sound, which most devices cannot decode: what silent playback is tested with.
        exec.exec {
            commandLine(
                "ffmpeg", "-loglevel", "error", "-y",
                "-f", "lavfi", "-i", "testsrc=size=320x180:rate=5", "-f", "lavfi", "-i", "sine=frequency=440",
                "-t", "20", "-c:v", "libx264", "-preset", "ultrafast", "-crf", "38", "-pix_fmt", "yuv420p", "-g", "5",
                "-c:a", "dca", "-strict", "-2", "-ar", "48000", "-ac", "2", output.get().file("dts.mkv").asFile.path,
            )
        }
        // One short film per kind of sound, for the codec matrix (B-230): what a device decodes itself, what Reflux's FFmpeg renderer
        // decodes in software, and what nothing does. A tone over a moving picture, so that a position that moves is the sound's clock.
        // Half a minute, so that a seek is into the middle of a film and not into its last seconds (B-237).
        // FFmpeg cannot write DTS-HD MA or Atmos: those are not here, and the matrix says so.
        for ((name, audio) in listOf(
            "sound-ac3.mkv" to listOf("-c:a", "ac3", "-b:a", "192k", "-ac", "2"),
            "sound-ac3-51.mkv" to listOf("-c:a", "ac3", "-b:a", "384k", "-ac", "6"),
            "sound-eac3.mkv" to listOf("-c:a", "eac3", "-b:a", "192k", "-ac", "2"),
            "sound-eac3-51.mp4" to listOf("-c:a", "eac3", "-b:a", "384k", "-ac", "6"),
            "sound-dts.mkv" to listOf("-c:a", "dca", "-strict", "-2", "-ac", "2"),
            "sound-truehd.mkv" to listOf("-c:a", "truehd", "-strict", "-2", "-ac", "2"),
            "sound-truehd-mono.mkv" to listOf("-c:a", "truehd", "-strict", "-2", "-ac", "1"),
            "sound-truehd-51.mkv" to listOf("-c:a", "truehd", "-strict", "-2", "-ac", "6"),
            "sound-aac.mp4" to listOf("-c:a", "aac", "-b:a", "96k", "-ac", "2"),
            "sound-opus.mkv" to listOf("-c:a", "libopus", "-b:a", "64k", "-ac", "2"),
            "sound-flac.mkv" to listOf("-c:a", "flac", "-ac", "2"),
            "sound-pcm.mkv" to listOf("-c:a", "pcm_s16le", "-ac", "2"),
            "sound-mp3.mkv" to listOf("-c:a", "libmp3lame", "-b:a", "128k", "-ac", "2"),
        )) {
            exec.exec {
                commandLine(
                    listOf(
                        "ffmpeg", "-loglevel", "error", "-y",
                        "-f", "lavfi", "-i", "testsrc=size=320x180:rate=10", "-f", "lavfi", "-i", "sine=frequency=440:sample_rate=48000",
                        "-t", "30", "-c:v", "libx264", "-preset", "ultrafast", "-crf", "38", "-pix_fmt", "yuv420p", "-g", "10", "-ar", "48000",
                    ) + audio + listOf("-metadata:s:a:0", "language=eng", output.get().file(name).asFile.path),
                )
            }
        }
        // Pictures most phones have no decoder for, with sound that every one has: a file must not play as sound over nothing.
        for ((name, video) in listOf(
            "picture-mpeg2.mkv" to listOf("-c:v", "mpeg2video", "-pix_fmt", "yuv420p"),
            "picture-mpeg4.mkv" to listOf("-c:v", "mpeg4"),
            "picture-prores.mov" to listOf("-c:v", "prores_ks", "-profile:v", "0"),
            "picture-ffv1.mkv" to listOf("-c:v", "ffv1"),
            "picture-h264-10bit.mkv" to listOf("-c:v", "libx264", "-preset", "ultrafast", "-pix_fmt", "yuv420p10le"),
            "picture-h264-444.mkv" to listOf("-c:v", "libx264", "-preset", "ultrafast", "-pix_fmt", "yuv444p"),
        )) {
            exec.exec {
                commandLine(
                    listOf("ffmpeg", "-loglevel", "error", "-y", "-f", "lavfi", "-i", "testsrc2=size=352x288:rate=25", "-f", "lavfi", "-i", "sine=frequency=440", "-t", "6") +
                        video + listOf("-c:a", "aac", "-b:a", "96k", output.get().file(name).asFile.path),
                )
            }
        }
        // A film of three seconds with three chapters, as Matroska and as MP4: what Media3 reads chapters out of
        // (docs/product/PLAYBACK.md, section 18). The same chapters for both; clip.mp4 is the film that has none.
        val chapterList = output.get().file("chapters.ffmetadata").asFile
        chapterList.writeText(
            ";FFMETADATA1\n" + listOf("Opening", "The heist", "Aftermath").withIndex().joinToString("") { (index, title) ->
                "[CHAPTER]\nTIMEBASE=1/1000\nSTART=${index * 1000}\nEND=${index * 1000 + 1000}\ntitle=$title\n"
            },
        )
        for (name in listOf("chapters.mkv", "chapters.mp4")) {
            exec.exec {
                commandLine(
                    "ffmpeg", "-loglevel", "error", "-y", "-f", "lavfi", "-i", "testsrc=size=320x180:rate=10", "-f", "lavfi", "-i", "sine=frequency=440",
                    "-i", chapterList.path, "-t", "3", "-map", "0:v", "-map", "1:a", "-map_metadata", "2", "-map_chapters", "2",
                    "-c:v", "libx264", "-preset", "ultrafast", "-pix_fmt", "yuv420p", "-c:a", "aac", output.get().file(name).asFile.path,
                )
            }
        }
        // A plain Matroska file, and the same file laid out as some real ones are: its first SeekHead only points to a
        // second one at the end, which is the one that names the cues. Valid, and the same media byte for byte.
        val seekable = output.get().file("seekable.mkv").asFile
        exec.exec {
            commandLine(
                "ffmpeg", "-loglevel", "error", "-y", "-f", "lavfi", "-i", "testsrc=size=320x180:rate=5", "-f", "lavfi", "-i", "sine=frequency=440",
                "-t", "60", "-c:v", "libx264", "-preset", "ultrafast", "-crf", "38", "-pix_fmt", "yuv420p", "-g", "5", "-c:a", "aac", "-b:a", "32k", seekable.path,
            )
        }
        output.get().file("chained-seekhead.mkv").asFile.writeBytes(chainSeekHead(seekable.readBytes()))
        // Two films of one colour each, as MP4 and as Matroska: what a picture read off the surface tells apart, so that
        // one film's picture is never taken for the next one's (B-001, SurfaceHandoverOnDeviceTest).
        for ((name, colour) in listOf("red.mp4" to "red", "blue.mkv" to "blue")) {
            exec.exec {
                commandLine(
                    "ffmpeg", "-loglevel", "error", "-y", "-f", "lavfi", "-i", "color=c=$colour:size=320x180:rate=10", "-f", "lavfi", "-i", "sine=frequency=440",
                    "-t", "60", "-c:v", "libx264", "-preset", "ultrafast", "-pix_fmt", "yuv420p", "-g", "10", "-c:a", "aac", "-b:a", "32k",
                    output.get().file(name).asFile.path,
                )
            }
        }
        // Three subtitle tracks in one language, a line a second in each, and a key frame every five seconds: what tells a track that has
        // stopped from one with nothing to say, and one track's line from another's (B-363, SubtitlesStayOnDeviceTest).
        val lines = "abc".map { track ->
            temporaryDir.resolve("$track.srt").apply {
                writeText((1..178).joinToString("\n") { second ->
                    fun at(ms: Int) = "%02d:%02d:%02d,%03d".format(ms / 3_600_000, ms / 60_000 % 60, ms / 1000 % 60, ms % 1000)
                    "$second\n${at(second * 1000)} --> ${at(second * 1000 + 960)}\nline $track$second\n"
                })
            }
        }
        exec.exec {
            commandLine(
                listOf("ffmpeg", "-loglevel", "error", "-y", "-f", "lavfi", "-i", "testsrc=size=320x180:rate=5", "-f", "lavfi", "-i", "sine=frequency=440") +
                    lines.flatMap { listOf("-i", it.path) } +
                    listOf("-map", "0:v", "-map", "1:a", "-map", "2", "-map", "3", "-map", "4", "-t", "180", "-c:v", "libx264", "-preset", "ultrafast", "-crf", "38", "-pix_fmt", "yuv420p", "-g", "25") +
                    listOf("-c:a", "aac", "-b:a", "32k", "-c:s", "srt", "-metadata:s:a:0", "language=eng") +
                    (0..2).flatMap { listOf("-metadata:s:s:$it", "language=eng") } + output.get().file("three-subtitles.mkv").asFile.path,
            )
        }
        // Lines that last eight seconds and begin every ten, with a key frame every two: a jump to the end of one lands after key frames that
        // came later than the line did (B-371, SubtitleSeekOnDeviceTest).
        val long = temporaryDir.resolve("long.srt").apply {
            writeText((1..11).joinToString("\n") { "$it\n00:%02d:%02d,000 --> 00:%02d:%02d,000\nlong line $it\n".format(it * 10 / 60, it * 10 % 60, (it * 10 + 8) / 60, (it * 10 + 8) % 60) })
        }
        exec.exec {
            commandLine(
                "ffmpeg", "-loglevel", "error", "-y", "-f", "lavfi", "-i", "testsrc=size=320x180:rate=5", "-f", "lavfi", "-i", "sine=frequency=440", "-i", long.path,
                "-map", "0:v", "-map", "1:a", "-map", "2", "-t", "120", "-c:v", "libx264", "-preset", "ultrafast", "-crf", "38", "-pix_fmt", "yuv420p", "-g", "10",
                "-c:a", "aac", "-b:a", "32k", "-c:s", "srt", "-metadata:s:s:0", "language=eng", output.get().file("long-lines.mkv").asFile.path,
            )
        }
        // As much as a film's lists can hold: forty chapters, and a dozen subtitle tracks with names longer than a line (PlayerPicturesOnDeviceTest).
        val many = temporaryDir.resolve("many.ffmetadata").apply {
            writeText(
                ";FFMETADATA1\n" + (0 until 40).joinToString("") { index ->
                    val title = if (index % 7 == 3) "Chapter ${index + 1}, in which rather more happens than its name has room for" else "Chapter ${index + 1}"
                    "[CHAPTER]\nTIMEBASE=1/1000\nSTART=${index * 5000}\nEND=${index * 5000 + 5000}\ntitle=$title\n"
                },
            )
        }
        val oneLine = temporaryDir.resolve("one.srt").apply { writeText("1\n00:00:00,500 --> 00:03:00,000\nA line of the subtitles that are chosen\n") }
        val names = listOf("English", "English for the deaf and hard of hearing, with descriptions of sound and music", "Latin American Spanish", "Brazilian Portuguese")
        exec.exec {
            commandLine(
                listOf(
                    "ffmpeg", "-loglevel", "error", "-y", "-f", "lavfi", "-i", "testsrc2=size=1280x536:rate=24,eq=brightness=0.25", "-f", "lavfi", "-i", "sine=frequency=440",
                    "-i", oneLine.path, "-i", many.path, "-t", "200", "-map", "0:v", "-map", "1:a",
                ) + (0 until 12).flatMap { listOf("-map", "2") } +
                    listOf("-map_metadata", "3", "-map_chapters", "3", "-c:v", "libx264", "-preset", "ultrafast", "-crf", "40", "-pix_fmt", "yuv420p", "-g", "24", "-c:a", "aac", "-b:a", "32k", "-c:s", "srt") +
                    (0 until 12).flatMap { listOf("-metadata:s:s:$it", "title=${names[it % names.size]}", "-metadata:s:s:$it", "language=${listOf("eng", "eng", "spa", "por")[it % 4]}") } +
                    output.get().file("many-lists.mkv").asFile.path,
            )
        }
        // One colour in many shapes: what is seen of each on the screen says whether the picture is put where it belongs
        // (B2-012, VideoGeometryOnDeviceTest). The windowboxed one has bars of its own, as some real files do.
        for ((name, size, filter) in listOf(
            Triple("wide", "1280x720", null), Triple("scope", "1280x536", null), Triple("academy", "640x480", null), Triple("portrait", "720x1280", null),
            Triple("small", "320x180", null), Triple("anamorphic", "720x576", "setsar=64/45"), Triple("windowboxed", "640x360", "pad=1280:720:320:180:black"),
        )) {
            exec.exec {
                commandLine(
                    listOf("ffmpeg", "-loglevel", "error", "-y", "-f", "lavfi", "-i", "color=c=0x00C000:size=$size:rate=5", "-f", "lavfi", "-i", "anullsrc=r=16000:cl=mono") + (filter?.let { listOf("-vf", it) } ?: emptyList()) +
                        listOf("-t", "90", "-c:v", "libx264", "-preset", "ultrafast", "-profile:v", "main", "-pix_fmt", "yuv420p", "-g", "10", "-c:a", "aac", "-b:a", "16k", output.get().file("shape-$name.mp4").asFile.path),
                )
            }
        }
        exec.exec { commandLine("ffmpeg", "-loglevel", "error", "-y", "-display_rotation", "90", "-i", output.get().file("shape-wide.mp4").asFile.path, "-c", "copy", output.get().file("shape-rotated.mp4").asFile.path) }
        // A stream whose picture changes size on the way, as a server's conversion can.
        val parts = listOf("1280x720", "640x360", "960x720").map { size ->
            temporaryDir.resolve("$size.ts").also { part ->
                exec.exec {
                    commandLine("ffmpeg", "-loglevel", "error", "-y", "-f", "lavfi", "-i", "color=c=0x00C000:size=$size:rate=5", "-t", "8", "-c:v", "libx264", "-preset", "ultrafast", "-profile:v", "main", "-pix_fmt", "yuv420p", "-g", "5", "-an", "-f", "mpegts", part.path)
                }
            }
        }
        exec.exec { commandLine("ffmpeg", "-loglevel", "error", "-y", "-i", "concat:" + parts.joinToString("|") { it.invariantSeparatorsPath }, "-c", "copy", "-f", "mpegts", output.get().file("shape-changes.ts").asFile.path) }
        // Formats the real library lacks, each answering one question (docs/product/PLAYBACK.md, section 16). The desktop's
        // FormatFixtures makes the same files from the same arguments.
        for ((name, arguments) in formatFixtures) {
            exec.exec { commandLine(listOf("ffmpeg", "-loglevel", "error", "-y") + arguments + output.get().file(name).asFile.path) }
        }
    }

    private val mastering = "master-display=G(13250,34500)B(7500,3000)R(34000,16000)WP(15635,16450)L(10000000,1):max-cll=1000,400"
    private fun picture(size: String, rate: Int, seconds: Int) = listOf("-f", "lavfi", "-i", "testsrc2=size=$size:rate=$rate", "-f", "lavfi", "-i", "sine=frequency=440", "-t", "$seconds")
    private val aac = listOf("-c:a", "aac", "-ac", "2", "-b:a", "64k")
    private val formatFixtures = listOf(
        "av1-1080p-8bit.mkv" to picture("1920x1080", 24, 2) + listOf("-c:v", "libaom-av1", "-cpu-used", "8", "-row-mt", "1", "-b:v", "400k", "-pix_fmt", "yuv420p") + aac,
        "av1-1080p-10bit.mkv" to picture("1920x1080", 24, 2) + listOf("-c:v", "libaom-av1", "-cpu-used", "8", "-row-mt", "1", "-b:v", "400k", "-pix_fmt", "yuv420p10le") + aac,
        "av1-2160p-10bit.mkv" to picture("3840x2160", 5, 1) + listOf("-c:v", "libaom-av1", "-cpu-used", "8", "-row-mt", "1", "-tiles", "2x2", "-b:v", "800k", "-pix_fmt", "yuv420p10le") + aac,
        "hevc-2160p-hdr10.mkv" to picture("3840x2160", 5, 1) + listOf(
            "-c:v", "libx265", "-preset", "ultrafast", "-pix_fmt", "yuv420p10le", "-color_primaries", "bt2020", "-color_trc", "smpte2084", "-colorspace", "bt2020nc",
            "-x265-params", "log-level=error:colorprim=bt2020:transfer=smpte2084:colormatrix=bt2020nc:hdr10=1:$mastering",
        ) + aac,
        "hevc-2160p-hlg.mkv" to picture("3840x2160", 5, 1) + listOf(
            "-c:v", "libx265", "-preset", "ultrafast", "-pix_fmt", "yuv420p10le", "-color_primaries", "bt2020", "-color_trc", "arib-std-b67", "-colorspace", "bt2020nc",
            "-x265-params", "log-level=error:colorprim=bt2020:transfer=arib-std-b67:colormatrix=bt2020nc",
        ) + aac,
        "truehd.mkv" to picture("320x180", 10, 2) + listOf("-c:v", "libx264", "-preset", "ultrafast", "-pix_fmt", "yuv420p", "-c:a", "truehd", "-strict", "-2", "-ar", "48000", "-ac", "2"),
        "vp9-1080p.webm" to picture("1920x1080", 24, 2) + listOf("-c:v", "libvpx-vp9", "-deadline", "realtime", "-cpu-used", "8", "-b:v", "400k", "-pix_fmt", "yuv420p", "-c:a", "libopus", "-b:a", "64k"),
    )

    private fun chainSeekHead(file: ByteArray): ByteArray {
        fun find(id: Int, from: Int = 0): Int = (from until file.size - 4).first { at -> (0..3).all { file[at + it] == (id ushr (24 - 8 * it)).toByte() } }
        fun length(at: Int): Int = Integer.numberOfLeadingZeros(file[at].toInt() and 0xFF) - 23
        val segmentSize = find(0x18538067) + 4
        val data = segmentSize + length(segmentSize)
        val head = find(0x114D9B74, data)
        check(head == data && length(segmentSize) == 8) { "ffmpeg laid this file out differently" }
        val sizeBytes = length(head + 4)
        val body = (1 until sizeBytes).fold(file[head + 4].toInt() and (0xFF ushr sizeBytes)) { size, it -> (size shl 8) or (file[head + 4 + it].toInt() and 0xFF) }
        val headEnd = head + 4 + sizeBytes + body
        val tail = file.copyOfRange(head, headEnd)
        val tailAt = (file.size - data).toLong()
        val seekId = byteArrayOf(0x53, 0xAB.toByte(), 0x84.toByte(), 0x11, 0x4D, 0x9B.toByte(), 0x74)
        val seekPosition = byteArrayOf(0x53, 0xAC.toByte(), 0x88.toByte()) + ByteArray(8) { (tailAt ushr (56 - 8 * it)).toByte() }
        val seek = byteArrayOf(0x4D, 0xBB.toByte(), (0x80 or (seekId.size + seekPosition.size)).toByte()) + seekId + seekPosition
        val chain = byteArrayOf(0x11, 0x4D, 0x9B.toByte(), 0x74, (0x80 or seek.size).toByte()) + seek
        val rest = headEnd - head - chain.size - 2
        check(rest in 0..126) { "no room for the chain" }
        val out = file + tail
        chain.copyInto(out, head)
        out[head + chain.size] = 0xEC.toByte()
        out[head + chain.size + 1] = (0x80 or rest).toByte()
        out.fill(0, head + chain.size + 2, headEnd)
        val size = (out.size - data).toLong()
        for (at in 1..7) out[segmentSize + at] = (size ushr (56 - 8 * at)).toByte()
        return out
    }
}

val generateTestMedia = tasks.register<GenerateTestMedia>("generateTestMedia") {
    output.set(layout.buildDirectory.dir("generated/testMedia"))
}

/** The commit this build is from (docs/release/VERSIONING.md, "Build metadata"), as an asset the About page reads. */
abstract class GenerateBuildIdentity : DefaultTask() {
    @get:Input
    abstract val identity: Property<String>

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun generate() {
        output.get().file("build-identity.properties").asFile.writeText(identity.get())
    }
}

val generateBuildIdentity = tasks.register<GenerateBuildIdentity>("generateBuildIdentity") {
    @Suppress("UNCHECKED_CAST")
    identity.set(rootProject.extra["reflux.gitIdentity"] as Provider<String>)
    output.set(layout.buildDirectory.dir("generated/buildIdentity"))
}

/**
 * "What's new" (UPD-10): this version's section of CHANGELOG.md, unchanged, built in as an asset so it is there offline, as the desktop has
 * it. No section (a version not yet written up) leaves no file, and the application shows nothing for it.
 */
abstract class GenerateWhatsNew : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val changelog: RegularFileProperty

    @get:Input
    abstract val version: Property<String>

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun generate() {
        val lines = changelog.get().asFile.readLines()
        val v = version.get()
        val file = output.get().file("whats-new.md").asFile
        val start = lines.indexOfFirst { it.startsWith("## ") && it.drop(3).trim().let { h -> h == v || (h.startsWith("$v ") && h.drop(v.length).trimStart().firstOrNull() in listOf('\u2014', '-')) } }
        val end = if (start < 0) -1 else (start + 1 until lines.size).firstOrNull { lines[it].startsWith("## ") } ?: lines.size
        val body = if (start < 0) "" else lines.subList(start + 1, end).joinToString("\n").trim()
        if (body.isEmpty()) file.delete() else file.writeText(body, Charsets.UTF_8)
    }
}

val generateWhatsNew = tasks.register<GenerateWhatsNew>("generateWhatsNew") {
    changelog.set(rootProject.layout.projectDirectory.file("CHANGELOG.md"))
    version.set(providers.gradleProperty("reflux.version"))
    output.set(layout.buildDirectory.dir("generated/whatsNew"))
}

/**
 * The engine is plain JVM code shared with the desktop and compiled against a current JDK, so nothing stops it
 * calling a Java method the oldest supported Android lacks: Fire OS 8 (Android 11) failed on `Stream.toList()`,
 * which Android added in 14 and no emulator at a current API level could show. This reads the built package
 * (after D8, which backports some such methods itself) and fails on any `java.*` or `javax.*` method Reflux's
 * own classes call that Android added after `minSdk`. Android's own APIs are lint's, since the shell guards them.
 */
abstract class CheckPlatformApi : DefaultTask() {
    @get:InputFiles
    abstract val apk: DirectoryProperty

    @get:Internal
    abstract val loader: Property<com.android.build.api.variant.BuiltArtifactsLoader>

    @get:InputFile
    abstract val dexdump: RegularFileProperty

    @get:InputFile
    abstract val apiVersions: RegularFileProperty

    @get:Input
    abstract val minSdk: Property<Int>

    @get:OutputFile
    abstract val report: RegularFileProperty

    @get:Inject
    abstract val exec: ExecOperations

    @TaskAction
    fun check() {
        val since = HashMap<String, Int>()
        val parents = HashMap<String, List<String>>()
        val xml = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(apiVersions.get().asFile)
        val classes = xml.getElementsByTagName("class")
        for (i in 0 until classes.length) {
            val element = classes.item(i) as org.w3c.dom.Element
            val name = element.getAttribute("name")
            val added = element.getAttribute("since").toIntOrNull() ?: 1
            since[name] = added
            val inherited = ArrayList<String>()
            val children = element.childNodes
            for (j in 0 until children.length) {
                val child = children.item(j) as? org.w3c.dom.Element ?: continue
                when (child.tagName) {
                    "method" -> since["$name.${child.getAttribute("name")}"] = child.getAttribute("since").toIntOrNull() ?: added
                    "extends", "implements" -> inherited += child.getAttribute("name")
                }
            }
            parents[name] = inherited
        }
        fun added(type: String, method: String): Int? {
            val queue = ArrayDeque(listOf(type))
            val seen = HashSet<String>()
            while (queue.isNotEmpty()) {
                val next = queue.removeFirst().takeIf(seen::add) ?: continue
                since["$next.$method"]?.let { return it }
                queue += parents[next].orEmpty()
            }
            return null
        }

        val apkFile = loader.get().load(apk.get())!!.elements.single().outputFile.let(::File)
        val scratch = temporaryDir.also { it.deleteRecursively(); it.mkdirs() }
        val invoke = Regex("""invoke-\w+(?:/range)? \{[^}]*}, L((?:java|javax)/[^;]+);\.([^:]+):(\([^)]*\)\S+)""")
        val owner = Regex("""^\s+Class descriptor\s+: 'L([^;]+);'""")
        val problems = sortedSetOf<String>()
        ZipFile(apkFile).use { zip ->
            for (entry in zip.entries().asSequence().filter { it.name.matches(Regex("classes\\d*\\.dex")) }) {
                val dex = File(scratch, entry.name).also { file -> zip.getInputStream(entry).use { file.outputStream().use(it::copyTo) } }
                // Only the parts of the package with Reflux's own classes in them.
                if (!dex.readBytes().decodeToString(throwOnInvalidSequence = false).contains("Ldev/reflux/")) continue
                val listing = File(scratch, entry.name + ".txt")
                listing.outputStream().use { out -> exec.exec { commandLine(dexdump.get().asFile.path, "-d", dex.path); standardOutput = out } }
                var current: String? = null
                listing.forEachLine { line ->
                    owner.find(line)?.let { current = it.groupValues[1]; return@forEachLine }
                    val caller = current?.takeIf { it.startsWith("dev/reflux/") } ?: return@forEachLine
                    val (type, method, descriptor) = invoke.find(line)?.destructured ?: return@forEachLine
                    val level = added(type, method + descriptor) ?: return@forEachLine
                    if (level > minSdk.get()) problems += "${type.replace('/', '.')}.$method$descriptor (Android $level) from ${caller.replace('/', '.')}"
                }
            }
        }
        report.get().asFile.writeText(problems.joinToString("\n"))
        if (problems.isNotEmpty()) {
            throw GradleException("Reflux calls Java methods that Android ${minSdk.get()} lacks:\n" + problems.joinToString("\n") { "  $it" })
        }
    }
}

androidComponents {
    onVariants { variant ->
        variant.sources.kotlin?.addStaticSourceDirectory("src/${if (softwareAudio) "softwareAudio" else "noSoftwareAudio"}/kotlin")
        variant.androidTest?.sources?.assets?.addGeneratedSourceDirectory(generateTestMedia, GenerateTestMedia::output)
        // The library the published Beta 3 wrote (QA-01), for Android's own SQLite to bring through.
        variant.androidTest?.sources?.assets?.addStaticSourceDirectory(rootProject.file("library/src/jvmTest/resources/beta-3").path)
        variant.sources.assets?.addGeneratedSourceDirectory(generateBuildIdentity, GenerateBuildIdentity::output)
        variant.sources.assets?.addGeneratedSourceDirectory(generateWhatsNew, GenerateWhatsNew::output)
    }
    beforeVariants(selector().withBuildType("release")) { it.enable = !softwareAudio }
    onVariants(selector().withBuildType("debug")) { variant ->
        val sdk = sdkComponents.sdkDirectory
        val check = tasks.register<CheckPlatformApi>("check${variant.name.replaceFirstChar(Char::uppercase)}PlatformApi") {
            apk.set(variant.artifacts.get(com.android.build.api.artifact.SingleArtifact.APK))
            loader.set(variant.artifacts.getBuiltArtifactsLoader())
            val tools = android.buildToolsVersion
            dexdump.set(sdk.map { it.file("build-tools/$tools/dexdump" + if (System.getProperty("os.name").startsWith("Windows")) ".exe" else "") })
            // The platform's folder is `android-37` or `android-37.0`, depending on how it was installed.
            apiVersions.set(sdk.map { dir ->
                listOf("", ".0").map { dir.file("platforms/android-${android.compileSdk}$it/data/api-versions.xml") }.firstOrNull { it.asFile.exists() }
                    ?: dir.file("platforms/android-${android.compileSdk}/data/api-versions.xml")
            })
            minSdk.set(variant.minSdk.apiLevel)
            report.set(layout.buildDirectory.file("reports/platformApi/${variant.name}.txt"))
        }
        tasks.named("check") { dependsOn(check) }
    }
}

// The engine modules are plain JVM libraries, shared with the desktop as they are. Their desktop database
// driver stays behind: Android has its own SQLite.
configurations.configureEach {
    exclude(group = "org.xerial", module = "sqlite-jdbc")
    exclude(group = "app.cash.sqldelight", module = "sqlite-driver")
}

dependencies {
    constraints {
        // Media3 1.11.1 brings Guava 33.3.1-android, which has GHSA-xxph-c9ww-hj94 (CVE-2026-102554: memory exhaustion when
        // deserialising its collections). Reflux never uses Java serialization, but the release should not ship a version
        // with a known advisory: the first fixed version, in the same major line (tools/ci/dependency_audit.py found it).
        implementation("com.google.guava:guava:33.7.2-android") { because("GHSA-xxph-c9ww-hj94 is fixed in 33.7.2-android") }
    }
    implementation(project(":ui"))
    implementation(project(":sources:local"))
    implementation(project(":sources:jellyfin"))
    implementation(project(":sources:plex"))
    implementation(project(":sources:webdav"))
    implementation(project(":sources:smb"))
    implementation(project(":metadata:trakt"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.sqldelight.android.driver)
    implementation(libs.androidx.activity.compose)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.hls) // a server's converted stream; DefaultMediaSourceFactory finds it by itself
    // The sound the device's own decoders cannot play (B-230); DefaultRenderersFactory finds it by itself. Not in any build that
    // is given to anyone: see `softwareAudio` above.
    if (softwareAudio) implementation(libs.media3.ffmpeg.decoder)
    implementation(libs.media3.session)
    // The launcher's Watch Next row on Android TV and Google TV (DECISIONS.md, 2026-10-18).
    implementation(libs.androidx.tvprovider)
    // Periodic background checks for new media, on the system's own scheduler (BG-02, D-30; Apache-2.0).
    implementation(libs.androidx.work.runtime)
    // The platform's launch screen on every supported Android, with the brand mark (DESIGN.md, "Motion language").
    implementation(libs.androidx.core.splashscreen)
    // WebDAV's PROPFIND, which HttpURLConnection refuses; used by the WebDAV transport only (DECISIONS.md, 2026-10-18).
    implementation(libs.okhttp)

    testImplementation(kotlin("test-junit"))
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(kotlin("test-junit"))
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
