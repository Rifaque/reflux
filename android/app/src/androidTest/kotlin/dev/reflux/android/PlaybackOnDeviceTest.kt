package dev.reflux.android

import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.reflux.android.playback.Media3Player
import dev.reflux.core.model.SourceId
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.net.HttpRequest
import dev.reflux.core.playback.PlaybackController
import dev.reflux.core.playback.PlaybackFailure
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.playback.TrackPreferences
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.watch.ResumeBasis
import dev.reflux.library.SyncingWatchReporter
import dev.reflux.library.planPlayback
import dev.reflux.sources.jellyfin.JellyfinSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Real playback on the device: Media3 decoding a generated clip, driven through the same contract and the
 * same controller as the desktop engine, and reporting into the same watch state.
 */
@RunWith(AndroidJUnit4::class)
class PlaybackOnDeviceTest {
    @get:org.junit.Rule
    val inFront = InFront()

    private val worlds = ArrayList<DeviceWorld>()
    private val players = ArrayList<Media3Player>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private fun world(name: String) = DeviceWorld(name).also { worlds += it }
    private fun player(world: DeviceWorld) = Media3Player(context, world.environment.capabilities).also { players += it }

    @After
    fun cleanUp() {
        players.forEach(Media3Player::close)
        scope.cancel()
        worlds.forEach(DeviceWorld::close)
    }

    /** The system pauses a film when another application takes the sound for good; the player says so, and Play takes it back (B-251). */
    @Test
    fun aFilmPausesWhenAnotherTakesTheSoundAndPlayTakesItBack() {
        // HyperOS can let several applications sound at once; it then tells none of them that another began (seen on a Pad 7).
        assumeTrue("the viewer lets several applications sound at once", shell("settings get global key_ignore_music_focus_req").trim() != "1")
        val world = world("focus")
        val player = player(world)
        player.load(PlaybackRequest(PlaybackTarget(world.tree.open(world.clip("clip.mp4").path)), "Clip"))
        player.await("playback to start") { it.status == PlayerStatus.PLAYING && it.positionMs > 300 }

        val audio = context.getSystemService(android.media.AudioManager::class.java)
        val other = android.media.AudioFocusRequest.Builder(android.media.AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA).build())
            .setOnAudioFocusChangeListener({ }, android.os.Handler(android.os.Looper.getMainLooper())).build()
        try {
            assertEquals(android.media.AudioManager.AUDIOFOCUS_REQUEST_GRANTED, audio.requestAudioFocus(other))
            val paused = player.await("the pause") { it.status == PlayerStatus.PAUSED }
            assertEquals("audio focus lost", player.pausedBy)
            assertEquals(null, paused.failure, "a pause, not a failure")
            player.play()
            player.await("playback to go on from there") { it.status == PlayerStatus.PLAYING && it.positionMs > paused.positionMs + 500 }
            assertEquals(null, player.pausedBy)
        } finally {
            audio.abandonAudioFocusRequest(other)
        }
    }

    /**
     * The television's sound output set up again during a film (B-251): Fire OS reports it as unplugged each time the surround setting
     * changes, as it would for a television or a receiver that changes format. Nobody asked for a pause, and there is none.
     */
    @Test
    fun aTelevisionsSoundSetUpAgainDoesNotPauseTheFilm() {
        assumeTrue("not a television", context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK))
        val setting = "encoded_surround_output"
        val before = shell("settings get global $setting")
        val world = world("surround")
        val removed = java.util.concurrent.atomic.AtomicInteger()
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: android.content.Context, intent: android.content.Intent) { removed.incrementAndGet() }
        }
        context.registerReceiver(receiver, android.content.IntentFilter(android.media.AudioManager.ACTION_AUDIO_BECOMING_NOISY))
        try {
            for (name in listOf("sound-eac3-51.mp4", "sound-ac3-51.mkv", "sound-aac.mp4")) {
                val file = File(world.directory, name)
                InstrumentationRegistry.getInstrumentation().context.assets.open(name).use { input -> file.outputStream().use { input.copyTo(it) } }
                for (value in listOf("1", "2", "0")) {
                    val player = player(world)
                    player.load(PlaybackRequest(PlaybackTarget(android.net.Uri.fromFile(file).toString()), name))
                    val at = player.await("$name to play") { it.status == PlayerStatus.PLAYING && it.positionMs > 1_000 }.positionMs
                    shell("settings put global $setting $value")
                    // On past the change by itself, for longer than the output takes to come back.
                    val on = player.await("$name to play on after surround $value") { it.positionMs > at + 5_000 || it.status == PlayerStatus.PAUSED || it.status == PlayerStatus.ERROR }
                    assertEquals(PlayerStatus.PLAYING, on.status, "$name, surround $value: ${player.pausedBy} ${on.error}")
                    player.close()
                }
            }
            android.util.Log.i("RefluxPlayer", "sound output reported as removed ${removed.get()} times, no pause")
            assumeTrue("this device does not report its output as removed for that setting", removed.get() > 0)
        } finally {
            context.unregisterReceiver(receiver)
            if (before == "null") shell("settings delete global $setting") else shell("settings put global $setting $before")
        }
    }

    /** The sound output starts again after a pause only when it is full or has been told that no more comes. */
    @Test
    fun aPauseInTheLastSecondsDoesNotKeepTheFilmFromEnding() {
        val world = world("last seconds")
        val clip = world.clip("clip.mp4")
        val player = player(world)
        player.load(PlaybackRequest(PlaybackTarget(world.tree.open(clip.path)), "Clip"))
        player.await("playback to start") { it.status == PlayerStatus.PLAYING && it.positionMs > 300 }
        for (left in listOf(5_500L, 3_500L, 2_000L)) {
            player.seekTo(180_000 - left)
            player.await("$left ms before the end") { it.status == PlayerStatus.PLAYING && it.positionMs > 180_400 - left }
            player.pause()
            player.await("the pause") { it.status == PlayerStatus.PAUSED }
            Thread.sleep(500)
            val held = player.state.value.positionMs
            player.play()
            if (left > 2_000L) player.await("to play on, $left ms before the end") { it.positionMs > held + 500 }
            else player.await("the end") { it.status == PlayerStatus.ENDED }
        }
    }

    @Test
    fun theEnginePlaysSeeksAndEnds() {
        val world = world("engine")
        val clip = world.clip("clip.mp4")
        val player = player(world)
        player.load(PlaybackRequest(PlaybackTarget(world.tree.open(clip.path)), "Clip"))
        assertEquals(PlayerStatus.LOADING, player.state.value.status)

        val playing = player.await("playback to start") { it.status == PlayerStatus.PLAYING && it.durationMs != null && it.positionMs > 300 }
        assertTrue(abs(playing.durationMs!! - 180_000) < 2_000, "the clip runs three minutes: ${playing.durationMs}")
        // The engine names languages its own way (two letters); track selection understands both forms.
        assertEquals("en", playing.audioTracks.single().language)
        assertNotNull(playing.selectedAudioId)
        assertNotNull(player.videoAspect.value, "the picture's shape is known, for laying out the surface")

        player.pause()
        player.await("pause") { it.status == PlayerStatus.PAUSED }
        player.seekTo(120_000)
        player.await("the seek") { abs(it.positionMs - 120_000) < 1_500 }
        assertEquals(PlayerStatus.PAUSED, player.state.value.status, "seeking while paused stays paused")
        player.setSpeed(2.0)
        player.play()
        val faster = player.await("playback at double speed") { it.status == PlayerStatus.PLAYING && it.speed == 2.0 && it.positionMs > 121_000 }
        assertTrue(faster.positionMs < 180_000)

        player.seekTo(178_500)
        val ended = player.await("the end") { it.status == PlayerStatus.ENDED }
        assertEquals(ended.durationMs, ended.positionMs, "an ending is at the end, so that it counts as watched")
    }

    @Test
    fun audioThisDeviceCannotDecodeIsNotPassedOffAsNormalPlayback() {
        val world = world("silent")
        assumeTrue("this device has a DTS decoder", AudioCodec.DTS !in world.environment.capabilities.audioDecoders)
        val file = File(context.cacheDir, "dts.mkv")
        InstrumentationRegistry.getInstrumentation().context.assets.open("dts.mkv").use { input -> file.outputStream().use { input.copyTo(it) } }
        val player = player(world)
        player.load(PlaybackRequest(PlaybackTarget(android.net.Uri.fromFile(file).toString()), "DTS"))
        val state = player.await("the picture to play") { it.status == PlayerStatus.PLAYING && it.positionMs > 1_000 }
        assertTrue(state.audioUnavailable, "picture without sound is said: $state")
        assertEquals(listOf("audio/vnd.dts"), state.unsupportedAudioCodecs)
        file.delete()
    }

    /** How many codecs the system's resource manager counts as this process's. */
    private fun codecsHeld(): Int {
        val dump = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand("dumpsys media.resource_manager")
            .let { android.os.ParcelFileDescriptor.AutoCloseInputStream(it).bufferedReader().readText() }
        val mine = dump.substringAfter("Pid: ${android.os.Process.myPid()}\n", "").substringBefore("Pid: ").substringBefore("Events logs")
        return Regex("codec/video-codec|codec/audio-codec").findAll(mine).count()
    }

    @Test
    fun leavingTheAppLetsGoOfTheDecodersAndKeepsThePlace() {
        val world = world("standby")
        val clip = world.clip("clip.mp4")
        val player = player(world)
        player.load(PlaybackRequest(PlaybackTarget(world.tree.open(clip.path)), "Clip"))
        player.await("playback to start") { it.status == PlayerStatus.PLAYING && it.positionMs > 2_000 }
        player.pause()
        val paused = player.await("pause") { it.status == PlayerStatus.PAUSED }
        assumeTrue("this device's resource manager lists the decoder", codecsHeld() > 0)

        // Out of sight (the activity stopped): the decoders go, and what the player says does not change.
        player.standBy()
        awaitTrue("the decoders to be released") { codecsHeld() == 0 }
        val standing = player.state.value
        assertEquals(PlayerStatus.PAUSED, standing.status)
        assertTrue(abs(standing.positionMs - paused.positionMs) < 250, "kept ${standing.positionMs}, paused at ${paused.positionMs}")
        assertEquals(paused.selectedAudioId, standing.selectedAudioId)

        // Seen again: paused where it was, with its decoders, and Play goes on from there.
        player.wake()
        awaitTrue("the decoders to come back") { codecsHeld() > 0 }
        assertEquals(PlayerStatus.PAUSED, player.state.value.status)
        assertTrue(abs(player.state.value.positionMs - paused.positionMs) < 500, "resumed at ${player.state.value.positionMs}, left at ${paused.positionMs}")
        player.play()
        player.await("playback to go on") { it.status == PlayerStatus.PLAYING && it.positionMs > paused.positionMs + 500 }

        // Play while out of sight (a remote's or headset's play key reaching the session in the background) is not
        // obeyed: Reflux does not play in the background, and does not take the decoders back for it.
        player.pause()
        val left = player.await("pause") { it.status == PlayerStatus.PAUSED }
        player.standBy()
        awaitTrue("the decoders to be released") { codecsHeld() == 0 }
        player.play()
        val audio = context.getSystemService(android.media.AudioManager::class.java)
        for (action in listOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP)) {
            audio.dispatchMediaKeyEvent(android.view.KeyEvent(action, android.view.KeyEvent.KEYCODE_MEDIA_PLAY))
        }
        Thread.sleep(3_000)
        assertEquals(0, codecsHeld(), "no decoder was taken back")
        assertEquals(PlayerStatus.PAUSED, player.state.value.status)
        assertTrue(abs(player.state.value.positionMs - left.positionMs) < 250, "the place did not move")

        // Seen again, Play is the viewer's once more.
        player.wake()
        player.play()
        player.await("playback once seen") { it.status == PlayerStatus.PLAYING && it.positionMs > left.positionMs + 500 }
    }

    private fun awaitTrue(what: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 15_000
        while (!condition()) {
            assertTrue(System.currentTimeMillis() < deadline, "timed out waiting for $what")
            Thread.sleep(200)
        }
    }

    @Test
    fun aMissingFileIsSaidToBeUnreachable() {
        val world = world("missing")
        val player = player(world)
        player.load(PlaybackRequest(PlaybackTarget(File(world.media, "gone.mp4").toURI().toString()), "Gone"))
        val failed = player.await("the failure") { it.status == PlayerStatus.ERROR }
        assertEquals(PlaybackFailure.UNREACHABLE, failed.failure)
        assertNotNull(failed.error)
    }

    /** A download or a copy that stopped early (B-285): the file is there, so it is not called gone. */
    @Test
    fun aFileCutShortIsSaidToBeIncomplete() {
        val world = world("cut")
        for (name in listOf("chapters.mkv", "clip.mp4")) {
            val file = File(world.directory, name)
            InstrumentationRegistry.getInstrumentation().context.assets.open(name).use { input -> file.writeBytes(input.readBytes().let { it.copyOf(it.size / 3) }) }
            val player = player(world)
            player.load(PlaybackRequest(PlaybackTarget(android.net.Uri.fromFile(file).toString()), "Cut"))
            val failed = player.await("$name to stop", 60_000) { it.status == PlayerStatus.ERROR || it.status == PlayerStatus.ENDED }
            assertEquals(PlaybackFailure.INCOMPLETE, failed.failure, "$name: $failed")
            player.close()
        }
    }

    @Test
    fun watchingOnTheDeviceMovesTheWorksProgressAndPlaybackResumesThere() = runBlocking {
        val world = world("resume")
        world.clip("Movies/Night Drive (2021)/Night Drive (2021).mp4")
        val library = world.environment.library
        world.environment.pipeline.refresh()
        val movie = world.movie("Night Drive")

        // First viewing: from the start, on to 1:40, and out a little later.
        val first = assertNotNull(library.planPlayback(movie, world.environment.capabilities, world.sources))
        assertEquals(null, first.request.startPositionMs)
        val player = player(world)
        val controller = PlaybackController(player, movie, SyncingWatchReporter(library, first.version.version, first.source, scope), TrackPreferences(listOf("en")))
        controller.start(scope, first.request)
        player.await("playback to start") { it.status == PlayerStatus.PLAYING }
        player.seekTo(100_000)
        player.await("playback past the seek") { it.status == PlayerStatus.PLAYING && it.positionMs > 101_000 }
        controller.stop()
        player.close()

        // The progress is the work's, with the timeline of the copy that played.
        val state = assertNotNull(library.watchState(movie))
        assertTrue(state.positionMs in 101_000L..110_000L, "about 1:41: ${state.positionMs}")
        assertEquals(first.version.version.id, state.versionId)
        assertTrue(abs(state.durationMs!! - 180_000) < 2_000)

        // Second viewing: the plan starts there, and so does the engine.
        val second = assertNotNull(library.planPlayback(movie, world.environment.capabilities, world.sources))
        assertEquals(ResumeBasis.SAME_VERSION, second.resume.basis)
        assertEquals(state.positionMs, second.request.startPositionMs)
        val again = player(world)
        again.load(second.request)
        val resumed = again.await("playback to resume") { it.status == PlayerStatus.PLAYING }
        assertTrue(resumed.positionMs >= state.positionMs - 1_500 && resumed.positionMs < state.positionMs + 5_000, "resumed at ${resumed.positionMs}, left at ${state.positionMs}")
    }

    /**
     * The whole promise against a real Jellyfin server, when one is named (`-Preflux.jellyfin=http://10.0.2.2:8096`
     * reaches a server on the machine running the emulator; `tools/ci/jellyfin-test-server.sh` starts one):
     * a film watched from this device's storage to 00:30:12 continues at 00:30:12 from the server, and what
     * is then watched from the server continues from the local file. Real engine, real database, real server.
     */
    @Test
    fun aFilmContinuesBetweenThisDeviceAndARealJellyfinServer() {
        val url = InstrumentationRegistry.getArguments().getString("refluxJellyfin").orEmpty()
        assumeTrue("no Jellyfin server named (-Preflux.jellyfin=<url>)", url.isNotBlank())
        runBlocking { continueWithJellyfin(url) }
    }

    private suspend fun continueWithJellyfin(url: String) {
        val world = world("jellyfin")
        val http = world.environment.http
        val server = JellyfinSource(JellyfinSource.connect(url, "reflux", "reflux-test", http, deviceId = "reflux-android-test"), http, "Jellyfin")
        val film = server.catalog().toList().first { entry -> entry.versions.any { (it.stream.durationMs ?: 0) >= 35 * MINUTE } }
        val path = film.versions.first().path
        server.setPlayed(path, false)

        // The same film on this device's storage: the server's own file, fetched once.
        val stream = server.playbackTarget(path)
        val bytes = http.send(HttpRequest(stream.uri, headers = stream.headers)).body
        File(world.media, "Movies/Night Drive (2021)").mkdirs()
        File(world.media, "Movies/Night Drive (2021)/Night Drive (2021).mkv").writeBytes(bytes)
        world.add(server, "live")
        val library = world.environment.library
        world.environment.pipeline.refresh()
        val movie = world.movie("Night Drive")
        assertEquals(2, library.versions(movie).size, "one work: the local file and the server's copy")
        val device = world.environment.capabilities

        // Played from the device's storage to 00:30:12.
        val local = assertNotNull(library.planPlayback(movie, device, world.sources))
        assertEquals(world.folder.descriptor.id, local.version.version.location.sourceId, "the local copy plays while both are there")
        val leftAt = 30 * MINUTE + 12_000
        watch(world, movie, local, leftAt)
        assertTrue(abs(library.watchState(movie)!!.positionMs - leftAt) < 4_000)

        // The local file is no longer there. Play continues from the server, where the viewer was.
        world.tree.present = false
        world.environment.pipeline.refresh()
        val remote = assertNotNull(library.planPlayback(movie, device, world.sources))
        assertEquals(server.descriptor.id, remote.version.version.location.sourceId)
        assertEquals(ResumeBasis.SAME_TIMELINE, remote.resume.basis)
        val streaming = player(world)
        streaming.load(remote.request)
        val resumed = streaming.await("the server's stream to play", timeoutMs = 60_000) { it.status == PlayerStatus.PLAYING }
        assertTrue(abs(resumed.positionMs - leftAt) < 6_000, "resumed from the server at ${resumed.positionMs / 1000} s, left at ${leftAt / 1000} s")
        streaming.close()

        // Watched on from the server to 00:33:00, which the server also hears of.
        val further = 33 * MINUTE
        watch(world, movie, remote, further)
        delay(1_500)
        val onServer = server.catalog().toList().first { entry -> entry.versions.any { it.path == path } }.userState!!
        assertTrue(abs(library.watchState(movie)!!.positionMs - further) < 4_000)
        assertTrue(abs(onServer.positionMs - library.watchState(movie)!!.positionMs) < 3_000, "the server has ${onServer.positionMs / 1000} s")

        // Back with the local file, it continues from there.
        world.tree.present = true
        world.environment.pipeline.refresh()
        val home = assertNotNull(library.planPlayback(movie, device, world.sources))
        assertEquals(world.folder.descriptor.id, home.version.version.location.sourceId)
        assertTrue(abs(home.request.startPositionMs!! - further) < 4_000, "continues locally at ${home.request.startPositionMs}")
        server.setPlayed(path, false)
    }

    /** Plays [plan] on a real engine, jumps close to [untilMs], lets it play past it, and leaves, as a viewer would. */
    private suspend fun watch(world: DeviceWorld, movie: dev.reflux.core.model.MediaId, plan: dev.reflux.library.PlaybackPlan, untilMs: Long) {
        val player = player(world)
        val controller = PlaybackController(player, movie, SyncingWatchReporter(world.environment.library, plan.version.version, plan.source, scope), TrackPreferences(listOf("en")))
        controller.start(scope, plan.request)
        player.await("playback to start", timeoutMs = 60_000) { it.status == PlayerStatus.PLAYING }
        player.seekTo(untilMs - 2_000)
        player.await("playback to reach ${untilMs / 1000} s", timeoutMs = 60_000) { it.status == PlayerStatus.PLAYING && it.positionMs >= untilMs }
        controller.stop()
        player.close()
        delay(500)
    }
}
