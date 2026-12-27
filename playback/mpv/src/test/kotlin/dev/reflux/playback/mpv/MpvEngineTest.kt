package dev.reflux.playback.mpv

import dev.reflux.core.model.MediaId
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.DisplayCapabilities
import dev.reflux.core.playback.DynamicRange
import dev.reflux.core.playback.PlaybackController
import dev.reflux.core.playback.PlaybackFailure
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.playback.PlayerState
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.playback.SubtitleColor
import dev.reflux.core.playback.SubtitleStyle
import dev.reflux.core.playback.SubtitleAttachment
import dev.reflux.core.playback.SubtitleFormat
import dev.reflux.core.playback.TrackPreferences
import dev.reflux.core.playback.TrackType
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoProfile
import dev.reflux.core.playback.WatchReporter
import dev.reflux.core.source.PlaybackTarget
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assume.assumeTrue
import com.sun.net.httpserver.HttpServer
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Exercises the real libmpv engine headlessly. Skipped where libmpv or FFmpeg is not installed, except where
 * the environment promises them (`REFLUX_REQUIRE_ENGINE_TESTS=true`, as in CI): there their absence fails.
 */
class MpvEngineTest {
    private lateinit var directory: Path
    private val capabilities = DesktopCapabilities.of(DisplayCapabilities(1920, 1080))

    @BeforeTest
    fun setUp() {
        needs("libmpv not installed", MpvPlayer.isAvailable)
        needs("ffmpeg not installed", TestMedia.ffmpegAvailable)
        directory = Files.createTempDirectory("reflux-mpv")
    }

    private fun needs(what: String, present: Boolean) {
        if (System.getenv("REFLUX_REQUIRE_ENGINE_TESTS") == "true") assertTrue(present, what) else assumeTrue(what, present)
    }

    @AfterTest
    fun tearDown() {
        if (::directory.isInitialized) directory.toFile().deleteRecursively()
    }

    private fun headless() = MpvPlayer.create(capabilities, mapOf("vo" to "null", "ao" to "null"))!!

    private fun MpvPlayer.await(timeoutMs: Long = 10_000, predicate: (PlayerState) -> Boolean): PlayerState =
        runBlocking { withTimeout(timeoutMs) { state.first(predicate) } }

    @Test
    fun probeReadsRealStreamInformation() {
        val file = TestMedia.multiTrackMkv(directory)
        val info = MpvProbe.createOrNull()!!.probe(PlaybackTarget(file.toUri().toString()))
        assertNotNull(info)
        assertEquals(Container.MATROSKA, info.container)
        assertEquals(VideoCodec.H264, info.video?.codec)
        assertEquals(320, info.video?.width)
        assertEquals(240, info.video?.height)
        assertEquals(8, info.video?.bitDepth)
        assertEquals(DynamicRange.SDR, info.video?.dynamicRange)
        assertEquals(listOf(AudioCodec.AAC, AudioCodec.AAC), info.audio.map { it.codec })
        assertEquals(listOf("eng", "jpn"), info.audio.map { it.language })
        assertEquals(6, info.audio[1].channels)
        assertEquals(SubtitleFormat.SRT, info.subtitles.single().format)
        assertTrue(info.durationMs!! in 2_900..3_200, "duration ${info.durationMs}")
    }

    @Test
    fun probeReadsWhatCapabilityQuestionsNeed() {
        val info = MpvProbe.createOrNull()!!.probe(PlaybackTarget(TestMedia.multiTrackMkv(directory).toUri().toString()))!!
        // A track's `codec-profile` arrived with client API 2.3 (mpv 0.38). Before it (Ubuntu 24.04's libmpv 0.37) the
        // profile is unknown, which is the right degradation, not a wrong answer.
        val api = LibMpv.loadOrNull()!!.mpv_client_api_version()
        if (api >= (2L shl 16) + 3) assertEquals(VideoProfile.HIGH, info.video?.profile) else assertEquals(null, info.video?.profile)
        assertEquals(44_100, info.audio.first().sampleRate)
    }

    @Test
    fun aPlaybackSaysHowManyChannelsWentInAndCameOut() {
        val seen = java.util.Collections.synchronizedList(mutableListOf<Pair<Int, Int>>())
        val options = mapOf("vo" to "null", "ao" to "null")
        MpvPlayer.create(capabilities, options, onAudioOutput = { source, output -> seen += source to output })!!.use { player ->
            player.load(PlaybackRequest(PlaybackTarget(TestMedia.multiTrackMkv(directory).toUri().toString()), "Sample"))
            player.await { it.status == PlayerStatus.PLAYING && it.positionMs > 500 }
        }
        assertEquals(1, seen.size, "once per file: $seen")
        assertTrue(seen.single().first > 0 && seen.single().second > 0, "$seen")
    }

    @Test
    fun probeDetectsHdr() {
        val file = TestMedia.hdrHevcMp4(directory)
        val info = MpvProbe.createOrNull()!!.probe(PlaybackTarget(file.toUri().toString()))!!
        assertEquals(Container.MP4, info.container)
        assertEquals(VideoCodec.HEVC, info.video?.codec)
        assertEquals(DynamicRange.HDR10, info.video?.dynamicRange)
        assertEquals(10, info.video?.bitDepth)
    }

    @Test
    fun probeOfMissingFileIsNull() {
        assertNull(MpvProbe.createOrNull()!!.probe(PlaybackTarget(directory.resolve("missing.mkv").toUri().toString()), 3_000))
    }

    @Test
    fun playsToTheEndWithTracksAndExternalSubtitles() {
        val file = TestMedia.multiTrackMkv(directory)
        val external = directory.resolve("Sample (2020).fr.srt")
        Files.writeString(external, "1\n00:00:00,000 --> 00:00:01,000\nBonjour\n")
        headless().use { player ->
            player.load(
                PlaybackRequest(
                    target = PlaybackTarget(file.toUri().toString()),
                    title = "Sample",
                    subtitles = listOf(SubtitleAttachment(PlaybackTarget(external.toUri().toString()), "fr")),
                ),
            )
            val loaded = player.await { it.status == PlayerStatus.PLAYING && it.tracks.isNotEmpty() }
            assertEquals(2, loaded.audioTracks.size)
            assertEquals(2, loaded.subtitleTracks.size)
            assertTrue(loaded.subtitleTracks.any { it.external })
            assertEquals(TrackType.VIDEO, loaded.tracks.first().type)
            val withChapters = player.await { it.chapters.size == 2 }
            assertEquals(listOf("Intro", "Chapter 1"), withChapters.chapters.map { it.title })
            assertEquals(1_000L, withChapters.chapters[1].startMs)

            val ended = player.await { it.status == PlayerStatus.ENDED }
            assertTrue(ended.positionMs >= 2_900)
        }
    }

    @Test
    fun theEnginesLogCarriesNoCredentials() {
        val file = TestMedia.multiTrackMkv(directory)
        val lines = java.util.Collections.synchronizedList(mutableListOf<String>())
        // The engine's log thread may still be writing: read what there is, held still (B-077).
        fun said() = synchronized(lines) { lines.toList() }
        // The log-file option is not taken: what the engine writes there cannot be redacted.
        val logFile = directory.resolve("engine.log")
        MpvPlayer.create(capabilities, mapOf("vo" to "null", "ao" to "null", "log-file" to logFile.toString()), log = { lines += it })!!.use { player ->
            val headers = mapOf("Authorization" to """MediaBrowser Client="Reflux", Device="Desk", DeviceId="d1", Version="0.1.0", Token="0123456789abcdef0123456789abcdef"""")
            player.load(PlaybackRequest(target = PlaybackTarget(file.toUri().toString(), headers), title = "Sample"))
            player.await { it.status == PlayerStatus.PLAYING }
            // The log comes on its own schedule: closing at once can leave this test nothing to look at.
            val deadline = System.currentTimeMillis() + 5_000
            while (said().none { "http-header-fields" in it } && System.currentTimeMillis() < deadline) Thread.sleep(50)
        }
        assertTrue(said().any { "http-header-fields" in it }, "including the line that sets the headers")
        assertTrue(said().none { "0123456789abcdef" in it }, "but never the token")
        assertTrue(!Files.exists(logFile), "and the engine writes no file of its own")
    }

    /** B-139: a decoder that is too slow skips late frames, or the picture falls further and further behind the sound. */
    @Test
    fun theDecoderMaySkipFramesThatAreLate() {
        val file = TestMedia.multiTrackMkv(directory)
        headless().use { player ->
            player.load(PlaybackRequest(target = PlaybackTarget(file.toUri().toString()), title = "Sample"))
            player.await { it.status == PlayerStatus.PLAYING && it.positionMs > 1_000 }
            assertEquals("decoder+vo", player.property("framedrop"))
            assertEquals("0", player.property("decoder-frame-drop-count"), "none is skipped where it keeps up")
        }
    }

    /** B-326: the engine follows a redirect with the headers it was given, so it is given an address that has none to lose. */
    @Test
    fun aServerThatSendsOnElsewhereKeepsItsSignIn() {
        val file = TestMedia.multiTrackMkv(directory)
        val seen = java.util.concurrent.CopyOnWriteArrayList<String?>()
        val storage = HttpServer.create(InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0)
        storage.executor = java.util.concurrent.Executors.newCachedThreadPool()
        storage.createContext("/") { exchange ->
            seen += exchange.requestHeaders.getFirst("X-Plex-Token")
            val bytes = Files.readAllBytes(file)
            val from = exchange.requestHeaders.getFirst("Range")?.substringAfter("bytes=")?.substringBefore('-')?.toInt()
            runCatching {
                exchange.use {
                    if (from != null) it.responseHeaders.add("Content-Range", "bytes $from-${bytes.size - 1}/${bytes.size}")
                    it.sendResponseHeaders(if (from != null) 206 else 200, (bytes.size - (from ?: 0)).toLong())
                    it.responseBody.write(bytes, from ?: 0, bytes.size - (from ?: 0))
                }
            }
        }
        storage.start()
        val server = HttpServer.create(InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0)
        server.createContext("/") { exchange ->
            exchange.responseHeaders.add("Location", "http://127.0.0.1:${storage.address.port}/file.mkv")
            exchange.sendResponseHeaders(302, -1)
            exchange.close()
        }
        server.start()
        val relay = dev.reflux.core.net.LocalStreamServer()
        try {
            val address = PlaybackTarget("http://127.0.0.1:${server.address.port}/library/parts/1/file.mkv", mapOf("X-Plex-Token" to "secret"))
            headless().use { player ->
                player.load(PlaybackRequest(target = address, title = "Sample"))
                player.await { it.status == PlayerStatus.PLAYING }
            }
            assertTrue("secret" in seen, "what the fault is: the engine takes the sign-in along by itself")
            seen.clear()
            val given = runBlocking { dev.reflux.core.net.PlayerAddresses({ relay }, "Reflux test").media(address) }
            headless().use { player ->
                player.load(PlaybackRequest(target = given, title = "Sample"))
                player.await { it.status == PlayerStatus.PLAYING }
                player.pause()
                player.seekTo(2_000)
                player.await { it.positionMs >= 1_900 }
            }
            assertNotNull(MpvProbe.createOrNull()!!.probe(given), "the probe reads it too")
            assertTrue(seen.isNotEmpty() && seen.all { it == null }, "$seen")
        } finally {
            relay.close()
            server.stop(0)
            storage.stop(0)
        }
    }

    /** Serves [file] and keeps every value of the `Authorization` header it is sent, as a server would see them. */
    private fun <T> serving(file: Path, seen: MutableList<List<String>>, use: (String) -> T): T {
        val server = HttpServer.create(InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0)
        val bytes = Files.readAllBytes(file)
        server.createContext("/") { exchange ->
            seen += exchange.requestHeaders["Authorization"].orEmpty()
            val range = exchange.requestHeaders.getFirst("Range")?.removePrefix("bytes=")?.substringBefore('-')?.toIntOrNull()
            val from = range ?: 0
            exchange.responseHeaders.add("Accept-Ranges", "bytes")
            exchange.responseHeaders.add("Content-Type", "video/x-matroska")
            if (range != null) exchange.responseHeaders.add("Content-Range", "bytes $from-${bytes.size - 1}/${bytes.size}")
            exchange.sendResponseHeaders(if (range != null) 206 else 200, (bytes.size - from).toLong())
            runCatching { exchange.responseBody.use { it.write(bytes, from, bytes.size - from) } }
        }
        server.start()
        try {
            return use("http://127.0.0.1:${server.address.port}/stream")
        } finally {
            server.stop(0)
        }
    }

    private val jellyfinAuthorization = """MediaBrowser Client="Reflux", Device="Desk", DeviceId="d1", Version="0.1.0", Token="tok""""

    @Test
    fun aHeaderWithCommasReachesTheServerWhole() {
        // Jellyfin's Authorization value is full of commas, and the engine's header option is a comma-separated list.
        val file = TestMedia.multiTrackMkv(directory)
        val seen = java.util.Collections.synchronizedList(mutableListOf<List<String>>())
        serving(file, seen) { url ->
            headless().use { player ->
                player.load(PlaybackRequest(PlaybackTarget(url, mapOf("Authorization" to jellyfinAuthorization)), "Sample"))
                player.await { it.status == PlayerStatus.PLAYING }
            }
        }
        assertTrue(seen.isNotEmpty())
        assertTrue(seen.all { it == listOf(jellyfinAuthorization) }, "every request carried it whole: $seen")
    }

    @Test
    fun theProbeSendsAHeaderWithCommasWholeToo() {
        val file = TestMedia.multiTrackMkv(directory)
        val seen = java.util.Collections.synchronizedList(mutableListOf<List<String>>())
        val info = serving(file, seen) { url -> MpvProbe.createOrNull()!!.probe(PlaybackTarget(url, mapOf("Authorization" to jellyfinAuthorization))) }
        assertNotNull(info)
        assertTrue(seen.isNotEmpty() && seen.all { it == listOf(jellyfinAuthorization) }, "every request carried it whole: $seen")
    }

    @Test
    fun aFileWhoseAudioCannotBeDecodedIsSaidToBeSilent() {
        val file = TestMedia.undecodableAudioMkv(directory)
        headless().use { player ->
            player.load(PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample"))
            val silent = player.await { it.audioUnavailable }
            assertEquals(PlayerStatus.PLAYING, silent.status, "the picture goes on, which is why this needs saying")
            assertEquals(1, silent.audioTracks.size)
            assertNull(silent.selectedAudioId)
        }
    }

    /** libmpv plays such a file's sound on over nothing. It is said to be a failure, with the codec, and the next film plays. */
    @Test
    fun aFileWhosePictureCannotBeDecodedFailsInsteadOfPlayingItsSoundAlone() {
        headless().use { player ->
            player.load(PlaybackRequest(PlaybackTarget(TestMedia.undecodableVideoMkv(directory).toUri().toString()), "Sample"))
            val failed = player.await { it.status == PlayerStatus.ERROR }
            assertEquals(PlaybackFailure.UNSUPPORTED, failed.failure, failed.toString())
            // mpv 0.37 has closed the file, tracks and all, by the time it says so: then the format has no name to give.
            assertEquals(failed.videoTracks.size, failed.unsupportedVideoCodecs.size)
            if (failed.error == "no decoder for the video") assertEquals(1, failed.unsupportedVideoCodecs.size)
            Thread.sleep(500)
            assertEquals(PlayerStatus.ERROR, player.state.value.status, "the engine's stop does not take the failure away")

            player.load(PlaybackRequest(PlaybackTarget(TestMedia.multiTrackMkv(directory).toUri().toString()), "Fine"))
            val playing = player.await { it.status == PlayerStatus.PLAYING }
            assertNull(playing.failure)
            assertEquals(emptyList(), playing.unsupportedVideoCodecs)

            player.load(PlaybackRequest(PlaybackTarget(TestMedia.undecodableVideoMkv(directory, sound = false).toUri().toString()), "Nothing"))
            assertEquals(PlaybackFailure.UNSUPPORTED, player.await { it.status == PlayerStatus.ERROR }.failure)
        }
    }

    /**
     * What no graphics card here decodes is decoded in software, picture and sound, from a file and from a server alike.
     * Asked of the engine's own words: the decoder in use, and a clock that moves with a sound track chosen.
     */
    @Test
    fun whatHardwareDoesNotDecodeIsDecodedInSoftware() {
        val tenBit = listOf("-c:v", "libx264", "-preset", "ultrafast", "-pix_fmt", "yuv420p10le")
        val films = listOf(
            Triple("mpeg2-dts.mkv", listOf("-c:v", "mpeg2video", "-pix_fmt", "yuv420p"), listOf("-c:a", "dca", "-ac", "2")),
            Triple("mpeg4-ac3.mkv", listOf("-c:v", "mpeg4"), listOf("-c:a", "ac3")),
            Triple("h264-10bit-eac3.mkv", tenBit, listOf("-c:a", "eac3")),
            Triple("h264-444-truehd.mkv", listOf("-c:v", "libx264", "-preset", "ultrafast", "-pix_fmt", "yuv444p"), listOf("-c:a", "truehd", "-ac", "2")),
            // Its index at the front: the server here answers no byte ranges, which one at the end would need.
            Triple("prores-pcm.mov", listOf("-c:v", "prores_ks", "-movflags", "+faststart"), listOf("-c:a", "pcm_s16le")),
            Triple("wmv2-wma.mkv", listOf("-c:v", "wmv2"), listOf("-c:a", "wmav2")),
            Triple("h264-10bit-alac.mkv", tenBit, listOf("-c:a", "alac")),
            Triple("ffv1-flac.mkv", listOf("-c:v", "ffv1"), listOf("-c:a", "flac")),
        )
        val problems = ArrayList<String>()
        for ((name, video, audio) in films) {
            val file = TestMedia.encoded(directory, name, video, audio)
            fun play(where: String, uri: String) = headless().use { player ->
                player.load(PlaybackRequest(PlaybackTarget(uri), name))
                val state = runCatching { player.await { it.status == PlayerStatus.ERROR || (it.status == PlayerStatus.PLAYING && it.positionMs > 500 && it.videoDecoder != null) } }
                    .getOrElse { player.state.value }
                val sound = state.audioTracks.firstOrNull { it.id == state.selectedAudioId }?.codec
                println("SOFTWARE $name from $where: ${state.status} picture ${state.videoDecoder} sound $sound ${state.failure ?: ""}")
                if (state.status != PlayerStatus.PLAYING || state.videoDecoder?.hardware != false || sound == null) {
                    problems += "$name from $where: ${state.status} ${state.videoDecoder} sound $sound ${state.error}"
                }
            }
            play("a file", file.toUri().toString())
            serving(file, java.util.Collections.synchronizedList(mutableListOf())) { url -> play("a server", url) }
        }
        assertEquals(emptyList(), problems)
    }

    @Test
    fun tracksSayWhereTheyAreAmongTheirKind() {
        val file = TestMedia.multiTrackMkv(directory)
        val external = directory.resolve("external.srt")
        Files.writeString(external, "1\n00:00:00,000 --> 00:00:01,000\nBonjour\n")
        headless().use { player ->
            player.load(PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample", subtitles = listOf(SubtitleAttachment(PlaybackTarget(external.toUri().toString()), "fr"))))
            val loaded = player.await { it.status == PlayerStatus.PLAYING && it.tracks.isNotEmpty() }
            assertEquals(listOf(0, 1), loaded.audioTracks.map { it.position })
            assertEquals(listOf(false to 0, true to 0), loaded.subtitleTracks.map { it.external to it.position })
        }
    }

    @Test
    fun aSubtitleThatArrivesLateDoesNotHoldUpThePicture() {
        // The server takes its time, as one extracting a track from a large film does.
        val file = TestMedia.multiTrackMkv(directory)
        val subtitle = "1\n00:00:00,000 --> 00:00:01,000\nBonjour\n".encodeToByteArray()
        val server = HttpServer.create(InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0)
        server.executor = java.util.concurrent.Executors.newCachedThreadPool()
        val answered = java.util.concurrent.CountDownLatch(1)
        server.createContext("/") { exchange ->
            Thread.sleep(1_500)
            exchange.sendResponseHeaders(200, subtitle.size.toLong())
            exchange.responseBody.use { it.write(subtitle) }
            answered.countDown()
        }
        server.start()
        try {
            headless().use { player ->
                val late = SubtitleAttachment(PlaybackTarget("http://127.0.0.1:${server.address.port}/Stream.srt"), "fr", arrivesLate = true)
                player.load(PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample", subtitles = listOf(late)))
                val first = player.await { it.status == PlayerStatus.PLAYING }
                assertEquals(1L, answered.count, "the picture came first")
                assertEquals(0, first.subtitleTracks.count { it.external })
                val arrived = player.await { state -> state.subtitleTracks.any { it.external } }
                assertEquals(0, arrived.subtitleTracks.single { it.external }.position)
            }
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun aSubtitleThatNeverArrivesIsReportedAndThePictureGoesOn() {
        val file = TestMedia.multiTrackMkv(directory)
        val server = HttpServer.create(InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0)
        server.createContext("/") { exchange ->
            exchange.sendResponseHeaders(500, -1)
            exchange.close()
        }
        server.start()
        try {
            headless().use { player ->
                val late = SubtitleAttachment(PlaybackTarget("http://127.0.0.1:${server.address.port}/Stream.srt"), "fr", arrivesLate = true)
                player.load(PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample", subtitles = listOf(late)))
                val lost = player.await { it.subtitlesNotLoaded == 1 }
                assertEquals(0, lost.subtitleTracks.count { it.external })
                assertNull(lost.failure, "a film without its subtitle is still a film")
                player.await { it.status == PlayerStatus.PLAYING }
            }
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun aPlaybackCanHaveNoAudioAndSaySo() {
        val file = TestMedia.multiTrackMkv(directory)
        headless().use { player ->
            player.load(PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample"))
            player.await { it.status == PlayerStatus.PLAYING && it.selectedAudioId != null }
            player.selectNoAudio()
            val silent = player.await { it.audioUnavailable }
            assertEquals(PlayerStatus.PLAYING, silent.status)
        }
    }

    @Test
    fun theDecoderInUseIsReported() {
        val file = TestMedia.multiTrackMkv(directory)
        headless().use { player ->
            player.load(PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample"))
            val decoded = player.await { it.videoDecoder != null }
            assertNotNull(decoded.videoDecoder?.hardware)
        }
    }

    @Test
    fun aFileWithAudioInUseIsNotSaidToBeSilent() {
        val file = TestMedia.multiTrackMkv(directory)
        headless().use { player ->
            player.load(PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample"))
            val playing = player.await { it.status == PlayerStatus.PLAYING && it.positionMs > 500 }
            assertTrue(!playing.audioUnavailable, "selected audio: ${playing.selectedAudioId}")
        }
    }

    @Test
    fun startPositionPauseSeekAndTrackSelection() {
        val file = TestMedia.multiTrackMkv(directory)
        headless().use { player ->
            player.load(PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample", startPositionMs = 1_500))
            val started = player.await { it.status == PlayerStatus.PLAYING && it.durationMs != null }
            assertTrue(started.positionMs >= 1_400, "started at ${started.positionMs}")

            player.pause()
            player.await { it.status == PlayerStatus.PAUSED }
            player.seekTo(500)
            player.await { it.status == PlayerStatus.PAUSED && it.positionMs in 400..700 }

            val japanese = player.state.value.audioTracks.single { it.language == "jpn" }
            player.selectAudio(japanese.id)
            player.await { it.selectedAudioId == japanese.id }
            player.selectSubtitle(null)
            player.await { it.selectedSubtitleId == null }
            player.setSpeed(1.5)
            player.await { it.speed == 1.5 }
            // Subtitles can be lifted clear of the player's controls and put back.
            assertEquals(100, MpvPlayer.subtitlePosition(0f))
            assertEquals(82, MpvPlayer.subtitlePosition(0.18f))
            player.setSubtitleClearance(0.18f)
            player.setSubtitleClearance(0f)
            // A profile's subtitle style reaches the engine as its own properties, and the bar's clearance and the viewer's
            // place are one lift, never added (RC 1 Part 2, J3).
            player.setSubtitleStyle(SubtitleStyle(size = 150, position = 10, text = SubtitleColor.YELLOW, background = SubtitleColor.BLACK, backgroundOpacity = 60))
            fun reads(name: String, expected: (String) -> Boolean) {
                val until = System.currentTimeMillis() + 5_000
                while (System.currentTimeMillis() < until && player.property(name)?.let(expected) != true) Thread.sleep(20)
                assertTrue(player.property(name)?.let(expected) == true, "$name is ${player.property(name)}")
            }
            reads("sub-scale") { it.toDouble() == 1.5 }
            reads("sub-pos") { it.toDouble() == 90.0 }
            reads("sub-ass-override") { it == "scale" }
            // The box is mpv's sub-border-style where it has one (0.41, 0.42); libmpv 0.37 (Ubuntu 24.04) has neither it nor
            // sub-outline-*, and takes the older sub-border-* that are set beside them, with the background as its back colour.
            if (player.property("sub-border-style") != null) reads("sub-border-style") { it == "background-box" }
            else reads("sub-back-color") { it.uppercase() != "#00000000" }
            player.setSubtitleClearance(0.05f)
            reads("sub-pos") { it.toDouble() == 90.0 }
            player.setSubtitleClearance(0.2f)
            reads("sub-pos") { it.toDouble() == 80.0 }
            player.setSubtitleStyle(SubtitleStyle.DEFAULT)
            reads("sub-scale") { it.toDouble() == 1.0 }
            reads("sub-pos") { it.toDouble() == 80.0 }
            player.setSubtitleClearance(0f)
            reads("sub-pos") { it.toDouble() == 100.0 }
            player.setSpeed(1.0)
            player.await { it.speed == 1.0 && it.failure == null }

            player.stop()
            player.await { it.status == PlayerStatus.IDLE }
        }
    }

    @Test
    fun controllerAppliesDefaultTracksAndReportsCompletion() {
        val file = TestMedia.multiTrackMkv(directory)
        val reports = mutableListOf<String>()
        val reporter = object : WatchReporter {
            override fun progress(itemId: MediaId, positionMs: Long, durationMs: Long?) { synchronized(reports) { reports += "progress" } }
            override fun stopped(itemId: MediaId, positionMs: Long, durationMs: Long?) { synchronized(reports) { reports += "stopped:$positionMs" } }
        }
        headless().use { player ->
            runBlocking {
                val controller = PlaybackController(player, MediaId("m"), reporter, TrackPreferences(listOf("ja")))
                controller.start(this, PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample"))
                val japanese = withTimeout(10_000) {
                    player.state.first { s -> s.selectedAudioId != null && s.audioTracks.any { it.id == s.selectedAudioId && it.language == "jpn" } }
                }
                // Japanese audio is understood, the only subtitle is English and not forced: subtitles off.
                assertNull(japanese.selectedSubtitleId)
                withTimeout(10_000) { player.state.first { it.status == PlayerStatus.ENDED } }
                withTimeout(5_000) { while (synchronized(reports) { reports.none { it.startsWith("stopped") } }) delay(20) }
                controller.stop()
            }
        }
        assertEquals(1, reports.count { it.startsWith("stopped") })
        assertTrue(reports.first().startsWith("progress"))
    }

    @Test
    fun aLoadedFileSaysWhichTracksArePlayingWithItsTracks() {
        // mpv picks a file's default subtitle as it opens it. The tracks must not be shown without that choice,
        // or whoever decides from them (the controller) decides against a selection that is not there yet.
        val file = TestMedia.defaultSubtitleMkv(directory)
        headless().use { player ->
            player.load(PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample"))
            val loaded = player.await { it.tracks.isNotEmpty() && it.status != PlayerStatus.LOADING }
            assertEquals(loaded.subtitleTracks.single().id, loaded.selectedSubtitleId)
            assertEquals(loaded.audioTracks.single().id, loaded.selectedAudioId)
        }
    }

    @Test
    fun aDefaultSubtitleIsTurnedOffWhenTheAudioIsUnderstood() {
        // Found playing a real Jellyfin film: its only subtitle, marked default but not forced, stayed on.
        val file = TestMedia.defaultSubtitleMkv(directory)
        val reporter = object : WatchReporter {
            override fun progress(itemId: MediaId, positionMs: Long, durationMs: Long?) {}
            override fun stopped(itemId: MediaId, positionMs: Long, durationMs: Long?) {}
        }
        headless().use { player ->
            runBlocking {
                val controller = PlaybackController(player, MediaId("m"), reporter, TrackPreferences(listOf("en")))
                controller.start(this, PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample"))
                withTimeout(10_000) { player.state.first { it.status == PlayerStatus.PLAYING && it.selectedAudioId != null } }
                delay(1_000)
                assertNull(player.state.value.selectedSubtitleId)
                controller.stop()
            }
        }
    }

    @Test
    fun aStreamThatStopsBeforeItsEndIsNotWatchedToTheEnd() {
        // Found with a real Jellyfin server cut off mid-episode: mpv reports a stream that stops arriving as the end
        // of the file, and the episode was recorded as watched.
        val file = TestMedia.truncatedMkv(directory)
        val stops = mutableListOf<Long>()
        val reporter = object : WatchReporter {
            override fun progress(itemId: MediaId, positionMs: Long, durationMs: Long?) {}
            override fun stopped(itemId: MediaId, positionMs: Long, durationMs: Long?) { stops += positionMs }
        }
        headless().use { player ->
            runBlocking {
                val controller = PlaybackController(player, MediaId("m"), reporter, TrackPreferences(listOf("en")))
                controller.start(this, PlaybackRequest(PlaybackTarget(file.toUri().toString()), "Sample", startPositionMs = 4_000))
                val end = withTimeout(30_000) { player.state.first { it.status == PlayerStatus.ENDED || it.status == PlayerStatus.ERROR } }
                assertEquals(PlayerStatus.ERROR, end.status)
                assertEquals(PlaybackFailure.INCOMPLETE, end.failure, "the file is there, and shorter than its video (B-285)")
                assertTrue(end.positionMs < 20_000, "position ${end.positionMs}")
                controller.stop()
                assertEquals(listOf(end.positionMs), stops)
            }
        }
    }

    @Test
    fun failuresSayWhatWentWrong() {
        // A file that is not there, and a file that is not media: the two failures users actually meet.
        headless().use { player ->
            player.load(PlaybackRequest(PlaybackTarget(directory.resolve("gone.mkv").toUri().toString()), "Gone"))
            val missing = player.await { it.status == PlayerStatus.ERROR }
            assertEquals(PlaybackFailure.UNREACHABLE, missing.failure)
            assertNotNull(missing.error, "the engine's own wording is kept for diagnostics")
        }
        headless().use { player ->
            val notMedia = Files.write(directory.resolve("notes.mkv"), ByteArray(4096) { 7 })
            player.load(PlaybackRequest(PlaybackTarget(notMedia.toUri().toString()), "Notes"))
            assertEquals(PlaybackFailure.UNSUPPORTED, player.await { it.status == PlayerStatus.ERROR }.failure)

            // A failure is not sticky: the same engine plays the next thing asked of it.
            player.load(PlaybackRequest(PlaybackTarget(TestMedia.multiTrackMkv(directory).toUri().toString()), "Fine"))
            val playing = player.await { it.status == PlayerStatus.PLAYING }
            assertNull(playing.failure)
            assertNull(playing.error)
        }
    }

    @Test
    fun onlyAFileThatIsStillThereIsCutShort() {
        val there = Files.write(directory.resolve("short.mkv"), ByteArray(16))
        assertTrue(MpvPlayer.cutShort(there.toUri().toString()))
        assertEquals(false, MpvPlayer.cutShort(directory.resolve("gone.mkv").toUri().toString()), "a drive that went took the file with it")
        assertEquals(false, MpvPlayer.cutShort("http://127.0.0.1:1/film.mkv"), "a server that stopped sending")
        assertEquals(false, MpvPlayer.cutShort(null))
    }

    @Test
    fun engineErrorCodesMapToFailures() {
        assertEquals(PlaybackFailure.UNREACHABLE, MpvPlayer.failureOf(LibMpv.ERROR_LOADING_FAILED))
        assertEquals(PlaybackFailure.UNSUPPORTED, MpvPlayer.failureOf(LibMpv.ERROR_UNKNOWN_FORMAT))
        assertEquals(PlaybackFailure.UNSUPPORTED, MpvPlayer.failureOf(LibMpv.ERROR_NOTHING_TO_PLAY))
        assertEquals(PlaybackFailure.OUTPUT, MpvPlayer.failureOf(LibMpv.ERROR_VO_INIT_FAILED))
        assertEquals(PlaybackFailure.OUTPUT, MpvPlayer.failureOf(LibMpv.ERROR_AO_INIT_FAILED))
        assertEquals(PlaybackFailure.UNKNOWN, MpvPlayer.failureOf(-1))
    }

    @Test
    fun anEndingKeepsItsDurationSoThatItCountsAsWatched() {
        // The engine withdraws a file's duration as it unloads the file, around the moment it reports the
        // ending. Whichever comes first, the ended state must still say how long the file was.
        repeat(5) {
            headless().use { player ->
                player.load(PlaybackRequest(PlaybackTarget(TestMedia.multiTrackMkv(directory).toUri().toString()), "Short"))
                player.await { it.status == PlayerStatus.PLAYING && it.durationMs != null }
                player.seekTo(2_600)
                val ended = player.await { it.status == PlayerStatus.ENDED }
                assertNotNull(ended.durationMs, "the ended state knows the duration")
                assertEquals(ended.durationMs, ended.positionMs)
                Thread.sleep(250) // let the unload notifications arrive
                val later = player.state.value
                assertEquals(PlayerStatus.ENDED, later.status)
                assertEquals(ended.durationMs to ended.positionMs, later.durationMs to later.positionMs, "and nothing that follows takes it away")
            }
        }
    }
}
