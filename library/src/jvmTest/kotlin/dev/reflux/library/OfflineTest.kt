package dev.reflux.library

import dev.reflux.core.identify.IdentityOverride
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaVersion
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.StableIds
import dev.reflux.core.offline.DeviceConditions
import dev.reflux.core.offline.DownloadFailure
import dev.reflux.core.offline.WaitReason
import dev.reflux.core.offline.WaitRules
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.offline.OfflineReason
import dev.reflux.core.offline.OfflineSkipReason
import dev.reflux.core.offline.RetryPlan
import dev.reflux.core.offline.StorageSnapshot
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.AudioStream
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.DeliveryMode
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.PlanOutcome
import dev.reflux.core.playback.PlannedPlayback
import dev.reflux.core.playback.DisplayCapabilities
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.SubtitleFormat
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoDecoderSupport
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogSubtitle
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.DownloadableSource
import dev.reflux.core.source.FileEnumeratingSource
import dev.reflux.core.source.MediaSource
import dev.reflux.core.source.NegotiatedDelivery
import dev.reflux.core.source.NegotiatingSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceFile
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.SourceUnavailableException
import dev.reflux.core.source.SourceUserState
import dev.reflux.core.source.WatchStateSyncSource
import dev.reflux.core.versions.SelectionCriterion
import dev.reflux.core.watch.ResumeBasis
import dev.reflux.core.watch.ResumePoint
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val MINUTE = 60_000L
private const val KB = 1024

private fun stream(minutes: Double, height: Int = 1080, codec: VideoCodec = VideoCodec.H264, bitDepth: Int = 8) = StreamInfo(
    container = Container.MATROSKA,
    video = VideoStream(codec, height * 16 / 9, height, bitDepth),
    audio = listOf(AudioStream(AudioCodec.AC3, 6, "eng")),
    durationMs = (minutes * MINUTE).toLong(),
)

/** Recognizable bytes of a given length, so that a copy can be compared with what it was made from. */
private fun content(seed: Int, length: Int) = ByteArray(length) { ((it * 31 + seed) % 251).toByte() }

/** What a source serves, by address. Shared by the sources below and the transport that fetches from them. */
private class Wire {
    val files = HashMap<String, ByteArray>()
    val unreachable = HashSet<String>()

    /** Whether a transfer can continue from part-way, as with a server that honors range requests. */
    var ranges = true

    /** Break the next transfer after this many bytes. */
    var breakAfter: Int? = null

    /** Hold the next transfer after its first chunk until this completes. */
    var hold: CompletableDeferred<Unit>? = null
    val reached = CompletableDeferred<Unit>()
    val fetched = ArrayList<Pair<String, Long>>()
}

private class WireTransport(private val wire: Wire) : DownloadTransport {
    override suspend fun fetch(target: PlaybackTarget, offset: Long, receiver: DownloadReceiver) {
        if (wire.unreachable.any { target.uri.startsWith(it) }) throw DownloadException(DownloadFailure.SOURCE_UNAVAILABLE)
        val bytes = wire.files[target.uri] ?: throw DownloadException(DownloadFailure.MEDIA_GONE)
        val from = if (wire.ranges) offset.toInt().coerceAtMost(bytes.size) else 0
        wire.fetched += target.uri to from.toLong()
        receiver.started(from.toLong(), bytes.size.toLong())
        var sent = 0
        var position = from
        while (position < bytes.size) {
            val length = minOf(16 * KB, bytes.size - position)
            receiver.bytes(bytes.copyOfRange(position, position + length), length)
            position += length
            sent += length
            wire.breakAfter?.let { limit ->
                if (sent >= limit) {
                    wire.breakAfter = null
                    throw DownloadException(DownloadFailure.INTERRUPTED)
                }
            }
            wire.hold?.let { hold ->
                wire.hold = null
                wire.reached.complete(Unit)
                hold.await()
            }
        }
    }
}

/** A media server: identifies its own works, keeps its own watch state, and hands out its files. */
private class KeepingServer(private val wire: Wire) : CatalogSource, WatchStateSyncSource, DownloadableSource, NegotiatingSource {
    private val entries = linkedMapOf<String, CatalogEntry>()
    var reachable = true
        set(value) {
            field = value
            if (value) wire.unreachable -= "server://" else wire.unreachable += "server://"
        }
    val told = mutableListOf<String>()

    /** Whether it converts sound a device cannot decode, as a media server does while it streams; off unless a test says so. */
    var convertsSound = false

    override val descriptor get() = SourceDescriptor(
        StableIds.sourceId("server", "https://home.example"), "server", "Home Server", SourceLocality.LOCAL_NETWORK,
        setOfNotNull(
            SourceCapability.PROVIDES_CATALOG, SourceCapability.WATCH_STATE_SYNC, SourceCapability.DOWNLOAD,
            SourceCapability.SERVER_AUDIO_CONVERSION.takeIf { convertsSound },
        ),
    )

    /** Only converted sound is negotiated: everything else is the file, as before. */
    override suspend fun negotiate(version: MediaVersion, plan: PlannedPlayback, device: DeviceCapabilities): NegotiatedDelivery? =
        if (convertsSound && plan.delivery == DeliveryMode.AUDIO_CONVERSION) NegotiatedDelivery(PlaybackTarget("server://converted/${version.location.path}")) else null

    override suspend fun release(path: String) = Unit

    override suspend fun availability() = if (reachable) Availability.AVAILABLE else Availability.UNAVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("server://$path")
    override suspend fun downloadTarget(path: String) = playbackTarget(path)
    override fun catalog(): Flow<CatalogEntry> = if (reachable) entries.values.toList().asFlow() else flow { throw SourceUnavailableException(descriptor.id) }
    override suspend fun reportProgress(path: String, positionMs: Long, paused: Boolean) = Unit
    override suspend fun reportStopped(path: String, positionMs: Long) = tell("position $path ${positionMs / MINUTE}")
    override suspend fun setPlayed(path: String, played: Boolean) = tell("played $path $played")

    private fun tell(what: String) {
        if (!reachable) throw SourceUnavailableException(descriptor.id)
        told += what
    }

    private val untouched = SourceUserState(played = false, positionMs = 0, playCount = 0, lastPlayedAtEpochMs = null, favorite = false)

    /** A film in one or more versions, each `id to stream`, with [bytes] of content each. */
    fun movie(title: String, year: Int, vararg versions: Pair<String, StreamInfo>, bytes: Int = 300 * KB, edition: (String) -> String? = { null }, subtitles: List<CatalogSubtitle> = emptyList()) {
        entries[title] = CatalogEntry(
            ParsedMedia(ParsedKind.MOVIE, title, year),
            versions.mapIndexed { index, (id, stream) ->
                wire.files["server://items/$id"] = content(id.hashCode(), bytes + index * 10 * KB)
                CatalogVersion("items/$id", (bytes + index * 10 * KB).toLong(), 1, stream, edition(id), subtitles)
            },
            userState = untouched,
        )
    }

    fun episode(show: String, season: Int, episode: Int, bytes: Int = 100 * KB) {
        val id = "$show-$season-$episode".lowercase().replace(' ', '-')
        wire.files["server://items/$id"] = content(id.hashCode(), bytes)
        entries[id] = CatalogEntry(
            ParsedMedia(ParsedKind.EPISODE, show, null, season = season, episode = episode),
            listOf(CatalogVersion("items/$id", bytes.toLong(), 1, stream(45.0))),
            userState = untouched,
        )
    }

    fun remove(title: String) {
        entries.remove(title)
    }

    /** What the server's own record says, as after watching on one of its own clients. */
    fun says(key: String, minutes: Long, at: Long) {
        entries[key] = entries.getValue(key).copy(userState = SourceUserState(false, minutes * MINUTE, 0, at, false))
    }
}

/** A share: files Reflux identifies itself, served as they are. */
private class Share(private val wire: Wire, downloadable: Boolean = true) : FileEnumeratingSource, DownloadableSource {
    private val listing = ArrayList<SourceFile>()
    override val descriptor = SourceDescriptor(
        StableIds.sourceId("share", "nas"), "share", "NAS", SourceLocality.LOCAL_NETWORK,
        setOfNotNull(SourceCapability.ENUMERATE_FILES, SourceCapability.DOWNLOAD.takeIf { downloadable }),
    )

    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("share://$path")
    override suspend fun downloadTarget(path: String) = playbackTarget(path)
    override fun files(): Flow<SourceFile> = listing.toList().asFlow()

    fun file(path: String, bytes: ByteArray = content(path.hashCode(), 64 * KB)) {
        wire.files["share://$path"] = bytes
        listing += SourceFile(path, bytes.size.toLong(), 1)
    }
}

/** Downloads in a real directory, with as much room as the test says there is. */
private class TestStore(val directory: File) : DownloadStore {
    private val files = FileDownloadStore(directory, folders = true)
    var room = StorageSnapshot(freeBytes = 64L * 1024 * 1024 * 1024, totalBytes = 128L * 1024 * 1024 * 1024)
    var away = false

    /** The room on the drive a chosen folder is on, while it is there: not that of the machine the test runs on, which may be nearly full. */
    var driveRoom = StorageSnapshot(freeBytes = 64L * 1024 * 1024 * 1024, totalBytes = 128L * 1024 * 1024 * 1024)

    /** A move of a copy is stopped, as by the viewer or a drive pulled, after it has begun; [failTransfers] makes it fail as a broken write does. */
    var stopTransfers = false
    var failTransfers = false

    /** Done once, as the room for a copy is looked at: the moment the next copy has been chosen and not yet begun. */
    var asRoomIsAsked: (() -> Unit)? = null

    private fun chosen(path: String) = DownloadPaths.folderOf(path) != null

    override fun available() = !away && files.available()
    override val offersFolders get() = true
    override fun reachable(path: String) = if (chosen(path)) files.reachable(path) else available()
    override fun uri(path: String) = files.uri(path)
    override fun length(path: String) = if (away && !chosen(path)) null else files.length(path)
    override fun open(path: String, offset: Long) = files.open(path, offset)
    override fun move(from: String, to: String) = files.move(from, to)
    override fun delete(path: String) = files.delete(path)
    override fun storage() = room
    override fun storage(path: String): StorageSnapshot {
        asRoomIsAsked?.let { asRoomIsAsked = null; it() }
        return if (!chosen(path)) room else if (files.reachable(path)) driveRoom else files.storage(path)
    }
    override fun prepareFolder(parent: String) = files.prepareFolder(parent)
    override fun transfer(from: String, to: String, cancelled: () -> Boolean): Boolean {
        var polls = 0
        return files.transfer(from, to) {
            if (failTransfers && polls++ > 0) throw java.io.IOException("the drive was pulled")
            cancelled() || (stopTransfers && polls++ > 0)
        }
    }
}

/**
 * Smart Offline through the library, as a shell uses it: a copy of a version is one more version of the
 * same work, chosen like any other and resumed from the work's own progress. Sources are stand-ins with
 * nothing of any particular server or protocol.
 */
class OfflineTest {
    private val root: File = Files.createTempDirectory("reflux-offline").toFile()
    private var clock = 1_790_000_000_000L
    private val library = Library(testDatabase()) { clock }
    private val wire = Wire()
    private val server = KeepingServer(wire)
    private val share = Share(wire)
    private val store = TestStore(File(root, "downloads"))
    private val registered = HashMap<SourceId, MediaSource>()
    private val sources = { id: SourceId ->
        when (id) {
            server.descriptor.id -> server
            share.descriptor.id -> share
            else -> registered[id]
        }
    }
    private val reports = ArrayList<String>()

    /** Plays H.264 and HEVC in hardware on a 1080p display. */
    private val device = DeviceCapabilities(
        videoDecoders = listOf(
            VideoDecoderSupport(VideoCodec.H264, 3840, 2160, 8, hardware = true),
            VideoDecoderSupport(VideoCodec.HEVC, 3840, 2160, 10, hardware = true),
        ),
        audioDecoders = AudioCodec.entries.toSet(),
        display = DisplayCapabilities(1920, 1080),
        containers = Container.entries.toSet(),
        subtitleFormats = SubtitleFormat.entries.toSet(),
    )

    init {
        library.addSource(server, "https://home.example")
        library.addSource(share, "nas")
    }

    @AfterTest
    fun cleanUp() {
        root.deleteRecursively()
    }

    /** What the device says about the moment; a test changes it and says so with [Offline.conditionsChanged]. */
    private var conditions = DeviceConditions.UNRESTRICTED

    private fun TestScope.offline(languages: List<String> = listOf("en")): Offline =
        Offline(
            library, store, WireTransport(wire), sources, { device }, languages, { registered[it.descriptor.id] = it }, UnconfinedTestDispatcher(testScheduler),
            conditions = { conditions },
        ) { problem, _ -> reports += problem }

    private fun TestScope.started(languages: List<String> = listOf("en")): Offline = offline(languages).also { it.start(backgroundScope) }

    private fun movie(title: String): MediaId = library.movies().single { it.item.title == title }.item.id
    private fun copyOn(source: SourceId, item: MediaId): MediaVersion = library.versions(item).single { it.version.location.sourceId == source }.version
    private fun onServer(item: MediaId) = copyOn(server.descriptor.id, item)
    private fun downloaded(item: MediaId) = copyOn(DownloadsSource.ID, item)
    private fun watch(version: MediaVersion, minutes: Long) {
        clock += 60_000
        library.stopped(version.itemId, minutes * MINUTE, version.stream.durationMs, version)
    }

    private fun bytesOf(version: MediaVersion): ByteArray = File(java.net.URI(store.uri(version.location.path))).readBytes()

    private suspend fun serverGoesAway() {
        server.reachable = false
        library.scan(server)
    }

    private suspend fun serverComesBack() {
        server.reachable = true
        library.scan(server)
    }

    @Test
    fun aDownloadedCopyIsOneMoreVersionOfTheSameWork() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val heat = movie("Heat")
        val offline = started()
        assertTrue(offline.possible())
        assertFalse(library.sources().any { it.isDownloads() }, "nothing is set up for downloads until there is one")

        val plan = offline.planFor(listOf(heat))
        assertEquals(listOf(heat), plan.downloads.map { it.itemId })
        assertEquals(300L * KB, plan.requiredBytes)
        val queued = offline.enqueue(plan).single()
        runCurrent()

        val done = assertNotNull(library.download(queued.id))
        assertEquals(DownloadState.COMPLETED, done.state)
        assertEquals(300L * KB, done.bytesDownloaded)
        assertEquals(done.bytesDownloaded, done.totalBytes)
        assertNotNull(done.completedAtEpochMs)
        assertEquals(onServer(heat).id, done.originVersionId)

        // One work, two versions: the server's and the copy. Nothing new appeared in the library.
        assertEquals(listOf("Heat"), library.movies().map { it.item.title })
        val copy = downloaded(heat)
        assertEquals(2, library.versions(heat).size)
        assertEquals(onServer(heat).stream, copy.stream, "the copy is the same file, so it is described the same way")
        assertEquals(300L * KB, copy.sizeBytes)
        assertContentEquals(wire.files.getValue("server://items/heat"), bytesOf(copy), "byte for byte")
        assertEquals(SourceLocality.DEVICE, library.versions(heat).single { it.version.id == copy.id }.locality)

        // Where downloads are kept is Reflux's own, not one of the user's sources.
        assertEquals(listOf("Home Server", "NAS"), library.userSources().map { it.displayName })
        assertTrue(library.sources().any { it.isDownloads() })
        // The copy is private to Reflux: inside its downloads directory and nowhere else.
        assertTrue(File(java.net.URI(store.uri(copy.location.path))).canonicalPath.startsWith(store.directory.canonicalPath))

        // Asking again changes nothing: it is here.
        assertEquals(OfflineSkipReason.ALREADY_ON_DEVICE, offline.planFor(listOf(heat)).skipped.single().reason)
        assertTrue(offline.enqueue(offline.planFor(listOf(heat))).isEmpty())
        assertEquals(1, library.downloads().size)
    }

    /**
     * The downloaded-episode sound report (B-230): the server converts AC-3 sound for a phone with no AC-3 decoder of its own (the
     * Nothing Phone (2a)'s list, read from it: AAC, MP3, FLAC, Opus, Vorbis, PCM), so streaming has sound; the copy is the original
     * file, which nothing converts. Without a decoder for it, the viewer is told when the download starts, and while the server is
     * there the film is played from it, with its sound, not from the silent copy; away from it, the copy plays and says it has no sound.
     */
    @Test
    fun aCopyWhoseSoundNothingHereDecodesIsSaidSoAndTheServerPlaysWithSound() = runTest {
        server.convertsSound = true
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val heat = movie("Heat")
        val phone = device.copy(audioDecoders = setOf(AudioCodec.AAC, AudioCodec.MP3, AudioCodec.FLAC, AudioCodec.OPUS, AudioCodec.VORBIS, AudioCodec.PCM))
        assertEquals(AudioCodec.AC3, onServer(heat).stream.audio.single().codec)

        val streamed = assertNotNull(library.planPlayback(heat, phone, sources))
        assertEquals(DeliveryMode.AUDIO_CONVERSION, streamed.planned?.delivery, "streamed, the server converts the sound")
        assertEquals(PlanOutcome.PLAYS, streamed.planned?.outcome)

        val offline = Offline(
            library, store, WireTransport(wire), sources, { phone }, listOf("en"), { registered[it.descriptor.id] = it }, UnconfinedTestDispatcher(testScheduler),
            conditions = { conditions },
        ) { problem, _ -> reports += problem }.also { it.start(backgroundScope) }
        val plan = offline.planFor(listOf(heat))
        assertEquals(listOf(heat), plan.downloads.map { it.itemId })
        assertTrue(plan.downloads.single().withoutSound, "the plan says the copy will have no sound here")
        offline.enqueue(plan)
        runCurrent()
        assertEquals(AudioCodec.AC3, downloaded(heat).stream.audio.single().codec, "the copy is the original: its sound is AC-3")

        val both = assertNotNull(library.planPlayback(heat, phone, sources))
        assertEquals(server.descriptor.id, both.version.version.location.sourceId, "with the server there, it plays from the server")
        assertEquals(SelectionCriterion.COMPATIBILITY, both.selection.decidedBy, "because the copy would have no sound")
        assertEquals(PlanOutcome.PLAYS, both.planned?.outcome)

        serverGoesAway()
        val away = assertNotNull(library.planPlayback(heat, phone, sources))
        assertEquals(DownloadsSource.ID, away.version.version.location.sourceId)
        assertEquals(PlanOutcome.PLAYS_WITHOUT_AUDIO, away.planned?.outcome, "away from it, the copy plays, and says it has no sound")
    }

    /** The same copy where Reflux's software decoder takes AC-3 (Android's FFmpeg renderer, B-230): it is kept, and played, with its sound. */
    @Test
    fun aCopyWhoseSoundIsDecodedInSoftwarePlaysWithSound() = runTest {
        server.convertsSound = true
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val heat = movie("Heat")
        val own = setOf(AudioCodec.AAC, AudioCodec.MP3, AudioCodec.FLAC, AudioCodec.OPUS, AudioCodec.VORBIS, AudioCodec.PCM)
        val software = setOf(AudioCodec.AC3, AudioCodec.EAC3, AudioCodec.DTS, AudioCodec.DTS_HD_MA, AudioCodec.TRUEHD)
        val phone = device.copy(audioDecoders = own + software, softwareAudioDecoders = software)

        val offline = Offline(
            library, store, WireTransport(wire), sources, { phone }, listOf("en"), { registered[it.descriptor.id] = it }, UnconfinedTestDispatcher(testScheduler),
            conditions = { conditions },
        ) { problem, _ -> reports += problem }.also { it.start(backgroundScope) }
        val plan = offline.planFor(listOf(heat))
        assertFalse(plan.downloads.single().withoutSound)
        offline.enqueue(plan)
        runCurrent()

        val both = assertNotNull(library.planPlayback(heat, phone, sources))
        assertEquals(DownloadsSource.ID, both.version.version.location.sourceId, "the copy, closer, plays")
        assertEquals(PlanOutcome.PLAYS, both.planned?.outcome, "with its sound")
        assertEquals(DeliveryMode.DIRECT_PLAY, both.planned?.delivery)
    }

    @Test
    fun theCopyPlaysWhenItsSourceIsAwayAndProgressIsTheWorks() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val heat = movie("Heat")
        // Watched from the server to 00:30:12, before leaving the house.
        clock += 60_000
        library.stopped(heat, 30 * MINUTE + 12_000, 170 * MINUTE, onServer(heat))
        val offline = started()
        offline.enqueue(offline.planFor(listOf(heat)))
        runCurrent()

        // With both there, the copy on the device is the one played: the same thing, closer.
        val both = assertNotNull(library.planPlayback(heat, device, sources))
        assertEquals(DownloadsSource.ID, both.version.version.location.sourceId)
        assertEquals(SelectionCriterion.LOCALITY, both.selection.decidedBy)

        // The server is out of reach. The library is as it was, and the film plays from the device, from 00:30:12.
        serverGoesAway()
        assertEquals(listOf("Heat"), library.movies().map { it.item.title })
        assertEquals(Availability.AVAILABLE, library.movies().single().availability)
        val away = assertNotNull(library.planPlayback(heat, device, sources))
        assertEquals(DownloadsSource.ID, away.version.version.location.sourceId)
        assertEquals(ResumePoint(30 * MINUTE + 12_000, ResumeBasis.SAME_TIMELINE), away.resume)
        assertTrue(away.request.target.uri.startsWith("file:"))

        // Watched on to 00:50:00 with no server in sight. Nothing is lost and nothing is sent.
        watch(downloaded(heat), minutes = 50)
        assertEquals(50 * MINUTE, library.watchState(heat)?.positionMs)
        assertTrue(server.told.isEmpty())

        // The server is back, still saying 00:30. That is not news: it is the server that is behind, and it is told.
        server.says("Heat", minutes = 30, at = clock - 3_600_000)
        serverComesBack()
        assertEquals(50 * MINUTE, library.watchState(heat)?.positionMs)
        assertEquals(listOf("position items/heat 50"), server.told)
        // And watching on the server's own client afterwards comes back here as it always did.
        clock += 3_600_000
        server.says("Heat", minutes = 80, at = clock)
        library.scan(server)
        assertEquals(80 * MINUTE, library.watchState(heat)?.positionMs)
        assertEquals(ResumePoint(80 * MINUTE, ResumeBasis.SAME_TIMELINE), assertNotNull(library.planPlayback(heat, device, sources)).resume)
    }

    @Test
    fun aPinnedVersionStaysTheUsersChoiceOnlineAndOffline() = runTest {
        server.movie("Dune", 2021, "dune-1080" to stream(155.0), "dune-4k" to stream(155.0, 2160, VideoCodec.HEVC, 10))
        library.scan(server)
        val dune = movie("Dune")
        val versions = library.versions(dune).map { it.version }
        val uhd = versions.single { it.location.path == "items/dune-4k" }
        val hd = versions.single { it.location.path == "items/dune-1080" }
        val offline = started()

        // On this 1080p display Reflux would keep the 1080p file. The user pinned the 4K one, so that is what is kept.
        assertEquals(hd.id, offline.planFor(listOf(dune)).downloads.single().version.id)
        library.setPreferredVersion(dune, uhd.id)
        assertEquals(uhd.id, offline.planFor(listOf(dune)).downloads.single().version.id)
        offline.enqueue(offline.planFor(listOf(dune)))
        runCurrent()

        // The copy of the pinned version is the pinned version: it plays from the device, not from the server again.
        val online = assertNotNull(library.planPlayback(dune, device, sources))
        assertEquals(DownloadsSource.ID, online.version.version.location.sourceId)
        assertEquals(uhd.stream, online.version.version.stream)

        // A pin on something else is not overridden by a download having been made.
        library.setPreferredVersion(dune, hd.id)
        assertEquals(hd.id, assertNotNull(library.planPlayback(dune, device, sources)).version.version.id)
        // And with the server away, a pin on what cannot be reached gives way to what can.
        serverGoesAway()
        assertEquals(DownloadsSource.ID, assertNotNull(library.planPlayback(dune, device, sources)).version.version.location.sourceId)
    }

    @Test
    fun pinningTheCopyOnTheDevicePinsTheVersionItWasMadeFrom() = runTest {
        server.movie("Dune", 2021, "dune-1080" to stream(155.0), "dune-4k" to stream(155.0, 2160, VideoCodec.HEVC, 10))
        library.scan(server)
        val dune = movie("Dune")
        val uhd = library.versions(dune).map { it.version }.single { it.location.path == "items/dune-4k" }
        val offline = started()
        library.setPreferredVersion(dune, uhd.id)
        offline.enqueue(offline.planFor(listOf(dune)))
        runCurrent()
        library.setPreferredVersion(dune, null)
        val copy = library.versions(dune).map { it.version }.single { it.location.sourceId == DownloadsSource.ID }

        // "Always play this" on the copy is a choice of the film as it is in that copy: the version it was made from.
        library.pinVersion(dune, copy.id)
        assertEquals(setOf(uhd.id, copy.id), library.pinnedVersions(dune))
        assertEquals(copy.id, assertNotNull(library.planPlayback(dune, device, sources)).version.version.id, "played from the device while it is there")

        // So the choice outlives the copy.
        offline.remove(library.downloads().single().id)
        assertEquals(setOf(uhd.id), library.pinnedVersions(dune))
        assertEquals(uhd.id, assertNotNull(library.planPlayback(dune, device, sources)).version.version.id)

        library.pinVersion(dune, null)
        assertEquals(emptySet(), library.pinnedVersions(dune))
    }

    @Test
    fun aCopyOfOneCutNeverResumesAnotherCutsPosition() = runTest {
        server.movie("Aliens", 1986, "aliens-theatrical" to stream(137.0), "aliens-extended" to stream(154.0), edition = { if ("extended" in it) "Extended Edition" else null })
        library.scan(server)
        val aliens = movie("Aliens")
        val extended = library.versions(aliens).map { it.version }.single { it.edition != null }
        val theatrical = library.versions(aliens).map { it.version }.single { it.edition == null }
        val offline = started()

        // Part-way through the extended cut: that is the cut that is kept.
        watch(extended, minutes = 100)
        assertEquals(extended.id, offline.planFor(listOf(aliens)).downloads.single().version.id)
        offline.enqueue(offline.planFor(listOf(aliens)))
        runCurrent()
        serverGoesAway()
        val continued = assertNotNull(library.planPlayback(aliens, device, sources))
        assertEquals("extended", library.watchState(aliens)?.cut)
        assertEquals(ResumePoint(100 * MINUTE, ResumeBasis.SAME_TIMELINE), continued.resume)

        // Had only the theatrical cut been kept, minute 100 would not be reused on it.
        offline.remove(library.downloads().single().id)
        serverComesBack()
        library.setPreferredVersion(aliens, theatrical.id)
        offline.enqueue(offline.planFor(listOf(aliens)))
        runCurrent()
        library.setPreferredVersion(aliens, null)
        serverGoesAway()
        val other = assertNotNull(library.planPlayback(aliens, device, sources))
        assertEquals(theatrical.stream.durationMs, other.version.version.stream.durationMs)
        assertEquals(ResumeBasis.ADJUSTED, other.resume.basis)
        assertTrue(other.resume.positionMs!! < 100 * MINUTE)
    }

    @Test
    fun anEpisodesCopyOnTheDeviceIsTheVersionItWasMadeFrom() = runTest {
        share.file("Severance/Season 1/Severance.S01E01.1080p.mkv")
        share.file("Severance/Season 1/Severance.S01E01.720p.mkv")
        share.file("Severance/Season 1/Severance.S01E02.1080p.mkv")
        library.scan(share)
        val show = library.shows().single().item.id
        val (pilot, second) = library.showDetail(show)!!.seasons.single().episodes.map { it.item.id }
        val offline = started()
        offline.enqueue(offline.planFor(listOf(pilot)))
        runCurrent()
        val copy = downloaded(pilot)
        val origin = library.downloads().single().originVersionId

        // Three versions are listed (two on the share and the copy), and there are two to choose between.
        assertEquals(3, library.versions(pilot).size)
        assertEquals(2, library.versionChoices(pilot, library.versions(pilot).map { it.version.id }))
        assertEquals(mapOf(pilot to 2, second to 1), library.episodeVersionChoices(show))

        // Choosing the copy is choosing the episode as it is in that copy: the version it was made from.
        library.pinVersion(pilot, copy.id)
        assertEquals(setOf(origin, copy.id), library.pinnedVersions(pilot))
        assertEquals(copy.id, assertNotNull(library.planPlayback(pilot, device, sources)).version.version.id, "played from the device while it is there")

        // The choice outlives the copy, and the episode is one choice fewer again.
        offline.remove(library.downloads().single().id)
        assertEquals(setOf(origin), library.pinnedVersions(pilot))
        assertEquals(origin, assertNotNull(library.planPlayback(pilot, device, sources)).version.version.id)
        assertEquals(mapOf(pilot to 2, second to 1), library.episodeVersionChoices(show))
    }

    @Test
    fun whatIsBeingWatchedAndWhatComesNextIsProposed() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        server.movie("Arrival", 2016, "arrival" to stream(116.0))
        for (number in 1..5) server.episode("Breaking Bad", 1, number)
        share.file("Movies/Whiplash (2014)/Whiplash.2014.1080p.mkv")
        library.scan(server)
        library.scan(share)
        val offline = started()
        assertTrue(offline.suggest().empty, "nothing is in progress, so nothing is presumed")

        // 35% through a film, 60% through the second episode of a show.
        val heat = movie("Heat")
        val episodes = library.showDetail(library.shows().single().item.id)!!.seasons.single().episodes.map { it.item.id }
        watch(onServer(heat), minutes = 60)
        watch(onServer(episodes[1]), minutes = 27)

        val plan = offline.suggest()
        assertEquals(listOf(episodes[1], episodes[2], heat), plan.downloads.map { it.itemId }, "most recent first, and the episode after the one in progress")
        assertEquals(listOf(OfflineReason.IN_PROGRESS, OfflineReason.NEXT_EPISODE, OfflineReason.IN_PROGRESS), plan.downloads.map { it.reason })
        assertEquals(100L * KB * 2 + 300L * KB, plan.requiredBytes)
        assertTrue(plan.skipped.isEmpty())
        assertFalse(movie("Arrival") in plan.downloads.map { it.itemId }, "what was not started is not presumed either")

        // With room for only some of it, what matters most is kept and the rest is said to be left out.
        store.room = StorageSnapshot(freeBytes = 500L * 1024 * 1024 + 250L * KB, totalBytes = 1024L * 1024 * 1024)
        val tight = offline.suggest()
        assertEquals(listOf(episodes[1], episodes[2]), tight.downloads.map { it.itemId })
        assertEquals(listOf(heat to OfflineSkipReason.NOT_ENOUGH_STORAGE), tight.skipped.map { it.itemId to it.reason })
        assertEquals(250L * KB, tight.usableBytes)
        assertTrue(tight.requiredBytes <= tight.usableBytes)

        // Choosing a show keeps the next few episodes, not the whole run.
        store.room = StorageSnapshot(freeBytes = 64L * 1024 * 1024 * 1024)
        assertEquals(listOf(episodes[1], episodes[2], episodes[3]), offline.planFor(listOf(library.shows().single().item.id)).downloads.map { it.itemId })
        // A file on a share is kept the same way as one on a server.
        assertEquals(listOf(movie("Whiplash")), offline.planFor(listOf(movie("Whiplash"))).downloads.map { it.itemId })

        offline.enqueue(plan)
        runCurrent()
        assertTrue(library.downloads().all { it.state == DownloadState.COMPLETED })
        assertTrue(offline.suggest().empty, "what is here is not proposed again")
        assertEquals(setOf(OfflineSkipReason.ALREADY_ON_DEVICE), offline.suggest().skipped.map { it.reason }.toSet())
        assertEquals(1, library.shows().size)
    }

    @Test
    fun roomIsCheckedAgainWhenTheCopyStartsAndWhatIsOnItsWayCounts() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        server.movie("Arrival", 2016, "arrival" to stream(116.0))
        library.scan(server)
        val offline = started()
        val plan = offline.planFor(listOf(movie("Heat")))

        // Planned with room, started without: the device filled up in between.
        store.room = StorageSnapshot(freeBytes = 500L * 1024 * 1024 + 100L * KB)
        val download = offline.enqueue(plan).single()
        runCurrent()
        val failed = assertNotNull(library.download(download.id))
        assertEquals(DownloadState.FAILED to DownloadFailure.INSUFFICIENT_STORAGE, failed.state to failed.failure)
        assertEquals(0, failed.bytesDownloaded)
        assertEquals(1, library.versions(movie("Heat")).size, "nothing half-made is in the library")

        // Room again: trying again is all it takes.
        store.room = StorageSnapshot(freeBytes = 64L * 1024 * 1024 * 1024)
        offline.resume(download.id)
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(download.id)?.state)

        // A download that is paused still has its room spoken for.
        wire.hold = CompletableDeferred()
        val second = offline.enqueue(offline.planFor(listOf(movie("Arrival")))).single()
        runCurrent()
        offline.pause(second.id)
        assertEquals(DownloadState.PAUSED, library.download(second.id)?.state)
        assertEquals(300L * KB - 16 * KB, offline.storage().committedBytes)
    }

    @Test
    fun aBrokenTransferContinuesFromWhereItStopped() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val heat = movie("Heat")
        val offline = started()

        wire.breakAfter = 96 * KB
        val download = offline.enqueue(offline.planFor(listOf(heat))).single()
        runCurrent()
        val broken = assertNotNull(library.download(download.id))
        assertEquals(DownloadState.FAILED to DownloadFailure.INTERRUPTED, broken.state to broken.failure)
        assertEquals(96L * KB, broken.bytesDownloaded)
        assertEquals(300L * KB, broken.totalBytes)
        assertEquals(1, library.versions(heat).size)

        // What passes by itself is tried again by itself, and from the 96 KB that are already here.
        offline.retryWaiting()
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(download.id)?.state)
        assertEquals(listOf(0L, 96L * KB), wire.fetched.map { it.second })
        assertContentEquals(wire.files.getValue("server://items/heat"), bytesOf(downloaded(heat)))

        // A source that cannot continue part-way is fetched from the start, and the result is still the file.
        offline.remove(download.id)
        wire.ranges = false
        wire.breakAfter = 64 * KB
        val again = offline.enqueue(offline.planFor(listOf(heat))).single()
        runCurrent()
        offline.resume(again.id)
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(again.id)?.state)
        assertContentEquals(wire.files.getValue("server://items/heat"), bytesOf(downloaded(heat)))
    }

    @Test
    fun aSourceThatIsAwayIsWaitedForNotGivenUpOn() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val heat = movie("Heat")
        val offline = started()
        val plan = offline.planFor(listOf(heat))

        server.reachable = false
        val download = offline.enqueue(plan).single()
        runCurrent()
        val waiting = assertNotNull(library.download(download.id))
        assertEquals(DownloadState.FAILED to DownloadFailure.SOURCE_UNAVAILABLE, waiting.state to waiting.failure)
        // While it is away there is nothing to plan either, and the reason is given.
        library.missed(server) { clock += 3_000 }
        offline.remove(download.id)
        assertEquals(OfflineSkipReason.SOURCE_UNAVAILABLE, offline.planFor(listOf(heat)).skipped.single().reason)

        serverComesBack()
        val retried = offline.enqueue(offline.planFor(listOf(heat))).single()
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(retried.id)?.state)

        // A file the source no longer has is said to be gone, which waiting will not fix.
        server.movie("Arrival", 2016, "arrival" to stream(116.0))
        library.scan(server)
        val arrival = offline.planFor(listOf(movie("Arrival")))
        wire.files.remove("server://items/arrival")
        val gone = offline.enqueue(arrival).single()
        runCurrent()
        assertEquals(DownloadState.FAILED to DownloadFailure.MEDIA_GONE, library.download(gone.id)!!.let { it.state to it.failure })
        offline.retryWaiting()
        runCurrent()
        assertEquals(DownloadState.FAILED, library.download(gone.id)?.state, "not retried by itself")
        assertTrue(reports.isNotEmpty(), "what went wrong is kept for diagnostics")
    }

    @Test
    fun aSourceThatDoesNotHandOutFilesIsNeverAskedTo() = runTest {
        val closed = Share(wire, downloadable = false)
        closed.file("Movies/Heat (1995)/Heat.1995.1080p.mkv")
        val only = { id: SourceId -> if (id == closed.descriptor.id) closed else registered[id] }
        library.scan(closed)
        val offline = Offline(library, store, WireTransport(wire), only, { device }, listOf("en"), { registered[it.descriptor.id] = it }, UnconfinedTestDispatcher(testScheduler))
        offline.start(backgroundScope)
        assertFalse(offline.possible())
        val plan = offline.planFor(listOf(movie("Heat")))
        assertTrue(plan.empty)
        assertEquals(OfflineSkipReason.NOT_DOWNLOADABLE, plan.skipped.single().reason)
        assertTrue(wire.fetched.isEmpty())
    }

    /** B-279: a copy chosen as the next one, and paused or removed before its work has begun. */
    @Test
    fun aCopyPausedOrRemovedAsItsTurnComesIsNotMade() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val heat = movie("Heat")
        val offline = started()
        val caller = UnconfinedTestDispatcher(testScheduler)

        store.asRoomIsAsked = { backgroundScope.launch(caller) { offline.pause(library.downloads().single().id) } }
        val download = offline.enqueue(offline.planFor(listOf(heat))).single()
        runCurrent()
        assertEquals(null, store.asRoomIsAsked, "it was paused in that moment")
        assertEquals(DownloadState.PAUSED, library.download(download.id)?.state)
        assertTrue(wire.fetched.isEmpty(), "nothing was fetched: ${wire.fetched}")

        store.asRoomIsAsked = { backgroundScope.launch(caller) { offline.remove(download.id) } }
        offline.resume(download.id)
        runCurrent()
        assertTrue(library.downloads().isEmpty())
        assertTrue(wire.fetched.isEmpty(), "nothing was fetched: ${wire.fetched}")
        assertTrue(store.directory.listFiles().orEmpty().isEmpty(), "left behind: ${store.directory.list()?.toList()}")

        // What was given up in that moment does not hold up what is asked for after it.
        offline.enqueue(offline.planFor(listOf(heat)))
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.downloads().single().state)
    }

    @Test
    fun cancellingLeavesNothingBehindAndPausingKeepsWhatItHas() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val heat = movie("Heat")
        val offline = started()

        // Paused after the first chunk: it stops, keeps its bytes, and continues from them.
        wire.hold = CompletableDeferred()
        val download = offline.enqueue(offline.planFor(listOf(heat))).single()
        runCurrent()
        assertEquals(DownloadState.DOWNLOADING, library.download(download.id)?.state)
        offline.pause(download.id)
        runCurrent()
        val paused = assertNotNull(library.download(download.id))
        assertEquals(DownloadState.PAUSED, paused.state)
        assertEquals(16L * KB, paused.bytesDownloaded)
        assertEquals(16L * KB, store.length(paused.path + ".part"))
        assertEquals(1, library.versions(heat).size)
        offline.resume(download.id)
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(download.id)?.state)
        assertEquals(listOf(0L, 16L * KB), wire.fetched.map { it.second })
        assertContentEquals(wire.files.getValue("server://items/heat"), bytesOf(downloaded(heat)))

        // Cancelled part-way: no record, no file, no version.
        offline.remove(download.id)
        wire.hold = CompletableDeferred()
        val second = offline.enqueue(offline.planFor(listOf(heat))).single()
        runCurrent()
        offline.cancel(second.id)
        runCurrent()
        assertTrue(library.downloads().isEmpty())
        assertTrue(store.directory.listFiles().orEmpty().isEmpty(), "left behind: ${store.directory.list()?.toList()}")
        assertEquals(1, library.versions(heat).size)
        assertEquals(listOf("Heat"), library.movies().map { it.item.title })
    }

    @Test
    fun aDownloadInterruptedByTheApplicationStoppingContinuesAtTheNextStart() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val heat = movie("Heat")
        val first = offline()
        val running: Job = first.start(backgroundScope)
        wire.hold = CompletableDeferred()
        val download = first.enqueue(first.planFor(listOf(heat))).single()
        runCurrent()
        assertEquals(DownloadState.DOWNLOADING, library.download(download.id)?.state)

        // The process ends in the middle. What was written is on disk; the record says it was under way.
        running.cancel()
        runCurrent()
        assertEquals(16L * KB, store.length(download.path + ".part"))

        // A new start finds it, and the rest arrives.
        val second = started()
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(download.id)?.state)
        assertEquals(16L * KB, wire.fetched.last().second)
        assertContentEquals(wire.files.getValue("server://items/heat"), bytesOf(downloaded(heat)))
        assertEquals(listOf(DownloadsSource.ID), registered.keys.toList(), "the copies are playable again without anything being asked")
        assertNotNull(second.source)
    }

    @Test
    fun subtitlesInSeparateFilesComeAlongInTheLanguagesTheViewerReads() = runTest {
        share.file("Movies/Heat (1995)/Heat.1995.1080p.mkv")
        share.file("Movies/Heat (1995)/Heat.1995.1080p.en.srt", "1\n00:00:01,000 --> 00:00:02,000\nHello\n".toByteArray())
        share.file("Movies/Heat (1995)/Heat.1995.1080p.en.forced.srt", "forced".toByteArray())
        share.file("Movies/Heat (1995)/Heat.1995.1080p.de.srt", "Hallo".toByteArray())
        share.file("Movies/Heat (1995)/Heat.1995.1080p.fr.srt", "Bonjour".toByteArray())
        library.scan(share)
        val heat = movie("Heat")
        assertEquals(4, copyOn(share.descriptor.id, heat).externalSubtitles.size)
        val offline = started(languages = listOf("en-GB"))

        // One of the wanted subtitles is not there to be had. The film is still worth keeping.
        wire.files.remove("share://Movies/Heat (1995)/Heat.1995.1080p.en.forced.srt")
        offline.enqueue(offline.planFor(listOf(heat)))
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.downloads().single().state)

        val copy = downloaded(heat)
        assertEquals(listOf("en" to false), copy.externalSubtitles.map { it.language to it.forced }, "English, and not the two languages nobody asked for")
        val subtitle = copy.externalSubtitles.single()
        assertEquals(DownloadsSource.ID, subtitle.location.sourceId)
        assertEquals(SubtitleFormat.SRT, subtitle.format)
        val fetched = wire.fetched.map { it.first }
        assertFalse(fetched.any { it.endsWith(".de.srt") || it.endsWith(".fr.srt") })

        // Offline, the player is handed the film and its subtitle from the device.
        val plan = assertNotNull(library.planPlayback(heat, device, { id -> if (id == share.descriptor.id) null else sources(id) }))
        assertEquals(DownloadsSource.ID, plan.version.version.location.sourceId)
        assertTrue(plan.request.subtitles.single().target.uri.startsWith("file:"))
        assertTrue(File(java.net.URI(plan.request.subtitles.single().target.uri)).readText().contains("Hello"))

        // Removing the download removes what came with it.
        offline.remove(library.downloads().single().id)
        assertTrue(store.directory.listFiles().orEmpty().isEmpty())
    }

    @Test
    fun removingADownloadOrItsSourceNeverTakesTheWorkOrItsHistoryWithIt() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        server.movie("Arrival", 2016, "arrival" to stream(116.0))
        library.scan(server)
        val heat = movie("Heat")
        val arrival = movie("Arrival")
        val offline = started()
        offline.enqueue(offline.planFor(listOf(heat, arrival)))
        runCurrent()
        watch(downloaded(heat), minutes = 40)

        // The copy is removed: the file is gone, the work and where the viewer was are not.
        val heatDownload = library.downloads().single { it.itemId == heat }
        val file = File(java.net.URI(store.uri(heatDownload.path)))
        assertTrue(file.isFile)
        offline.remove(heatDownload.id)
        assertFalse(file.exists())
        assertEquals(listOf(server.descriptor.id), library.versions(heat).map { it.version.location.sourceId })
        assertEquals(40 * MINUTE, library.watchState(heat)?.positionMs)
        assertEquals(ResumePoint(40 * MINUTE, ResumeBasis.SAME_TIMELINE), assertNotNull(library.planPlayback(heat, device, sources)).resume)

        // The server is removed altogether. What was copied from it is still the user's to watch.
        library.removeSource(server.descriptor.id)
        assertEquals(listOf("Arrival"), library.movies().map { it.item.title })
        assertEquals(DownloadsSource.ID, assertNotNull(library.planPlayback(arrival, device, sources)).version.version.location.sourceId)
        library.syncDownloads()
        assertEquals(listOf("Arrival"), library.movies().map { it.item.title }, "a copy outlives what it was copied from")

        // Removing the last copy removes the work from the library, and never its history.
        watch(downloaded(arrival), minutes = 20)
        offline.remove(library.downloads().single().id)
        assertTrue(library.movies().isEmpty())
        assertEquals(20 * MINUTE, library.watchState(arrival)?.positionMs)
    }

    @Test
    fun aCopyFollowsItsOriginThroughCorrectionsAndSurvivesItsStorageGoingAway() = runTest {
        share.file("Movies/Heat.1995.1080p.mkv")
        library.scan(share)
        val before = movie("Heat")
        val offline = started()
        offline.enqueue(offline.planFor(listOf(before)))
        runCurrent()
        assertEquals(2, library.versions(before).size)

        // The file turns out to be something else. The copy is the same file, so it is that too.
        library.identify(copyOn(share.descriptor.id, before).location, IdentityOverride(ParsedKind.MOVIE, "Ronin", 1998))
        val after = movie("Ronin")
        assertEquals(listOf("Ronin"), library.movies().map { it.item.title })
        assertEquals(2, library.versions(after).size)
        assertEquals(after, library.downloads().single().itemId)

        // Where downloads are kept is away (storage ejected): the library keeps everything, marked as away.
        store.away = true
        library.syncDownloads()
        assertEquals(2, library.versions(after).size)
        assertEquals(Availability.UNAVAILABLE, library.versions(after).single { it.version.location.sourceId == DownloadsSource.ID }.availability)
        assertEquals(DownloadState.COMPLETED, library.downloads().single().state)
        assertEquals(share.descriptor.id, assertNotNull(library.planPlayback(after, device, sources)).version.version.location.sourceId)
        store.away = false
        library.syncDownloads()
        assertEquals(DownloadsSource.ID, assertNotNull(library.planPlayback(after, device, sources)).version.version.location.sourceId)

        // The file itself is gone while the storage is there (cleared behind Reflux's back): the copy is no
        // longer a version, the download says so, and downloading again puts it back.
        File(java.net.URI(store.uri(library.downloads().single().path))).delete()
        library.syncDownloads()
        assertEquals(DownloadState.UNAVAILABLE, library.downloads().single().state)
        assertEquals(listOf(share.descriptor.id), library.versions(after).map { it.version.location.sourceId })
        offline.resume(library.downloads().single().id)
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.downloads().single().state)
        assertEquals(2, library.versions(after).size)
    }

    @Test
    fun aSeasonIsEveryEpisodeOfItAndWhatIsKeptIsNotKeptTwice() = runTest {
        for (number in 1..5) server.episode("Severance", 1, number)
        for (number in 1..2) server.episode("Severance", 2, number)
        library.scan(server)
        val detail = assertNotNull(library.showDetail(library.shows().single().item.id))
        val show = detail.show.item.id
        val (first, second) = detail.seasons.map { it.season.id }
        val episodes = detail.seasons.first().episodes.map { it.item.id }
        // One of them already watched: choosing a season is choosing all of it.
        library.setWatched(episodes[1], true)
        val offline = started()

        // One episode on its own first.
        offline.enqueue(offline.planFor(listOf(episodes[0])))
        runCurrent()
        assertEquals(OfflineCoverage(works = 5, kept = 1, pending = 0, failed = 0), library.offlineCoverage(first))

        // Then the season: the four that are not here, and not the one that is.
        val plan = offline.planFor(listOf(first))
        assertEquals(episodes.drop(1), plan.downloads.map { it.itemId })
        assertEquals(listOf(episodes[0] to OfflineSkipReason.ALREADY_ON_DEVICE), plan.skipped.map { it.itemId to it.reason })
        offline.enqueue(plan)
        // Asked again, nothing is queued twice.
        offline.enqueue(offline.planFor(listOf(first)))
        runCurrent()
        assertEquals(5, library.downloads().size)
        assertTrue(library.downloads().all { it.state == DownloadState.COMPLETED })
        assertTrue(library.offlineCoverage(first).complete)
        assertTrue(offline.planFor(listOf(first)).empty)

        // The show is not on the device: its second season is not.
        assertEquals(OfflineCoverage(works = 7, kept = 5, pending = 0, failed = 0), library.offlineCoverage(show))
        assertFalse(library.offlineCoverage(show).complete)
        assertEquals(OfflineCoverage(works = 2, kept = 0, pending = 0, failed = 0), library.offlineCoverage(second))
        // One work per episode, never a work of its own for the copies.
        assertEquals(7, library.worksOf(show).size)
        assertEquals(1, library.shows().size)
    }

    @Test
    fun aShowIsOnTheDeviceOnlyWhenEveryEpisodeIs() = runTest {
        for (number in 1..30) server.episode("The Wire", 1, number, bytes = 8 * KB)
        library.scan(server)
        val show = library.shows().single().item.id
        val episodes = library.worksOf(show)
        assertEquals(30, episodes.size)
        val offline = started()

        // Asked for the show, Reflux keeps the next few, not the whole run.
        val plan = offline.planFor(listOf(show))
        assertEquals(episodes.take(3), plan.downloads.map { it.itemId })
        offline.enqueue(plan)
        runCurrent()
        val coverage = library.offlineCoverage(show)
        assertEquals(OfflineCoverage(works = 30, kept = 3, pending = 0, failed = 0), coverage)
        assertFalse(coverage.complete, "three of thirty is not the show")
        assertTrue(library.offlineCoverage(episodes[0]).complete)
        assertFalse(library.offlineCoverage(episodes[3]).complete)
    }

    @Test
    fun keepingASeasonAgainPicksUpWhatWasPausedOrDidNotFinish() = runTest {
        for (number in 1..3) server.episode("Andor", 1, number)
        library.scan(server)
        val season = assertNotNull(library.showDetail(library.shows().single().item.id)).seasons.single()
        val episodes = season.episodes.map { it.item.id }
        val offline = offline()
        offline.enqueue(offline.planFor(listOf(season.season.id)))
        val first = library.downloads().single { it.itemId == episodes[0] }
        offline.pause(first.id)
        // The others find their source gone when their turn comes.
        wire.unreachable += "server://"
        offline.start(backgroundScope)
        runCurrent()
        assertEquals(DownloadState.PAUSED, library.download(first.id)?.state)
        assertTrue(library.downloads().filter { it.id != first.id }.all { it.state == DownloadState.FAILED && it.failure == DownloadFailure.SOURCE_UNAVAILABLE })
        assertEquals(OfflineCoverage(works = 3, kept = 0, pending = 1, failed = 2), library.offlineCoverage(season.season.id))
        // Planning sees them as on their way, so asking again does not plan them twice...
        assertTrue(offline.planFor(listOf(season.season.id)).empty)

        // ...and asking again is what picks them up.
        wire.unreachable.clear()
        assertEquals(3, offline.resumeStopped(listOf(season.season.id)))
        runCurrent()
        assertTrue(library.downloads().all { it.state == DownloadState.COMPLETED })
        assertEquals(3, library.downloads().size)
        assertTrue(library.offlineCoverage(season.season.id).complete)
        assertEquals(0, offline.resumeStopped(listOf(season.season.id)), "nothing left to pick up")
    }

    @Test
    fun keepingCopiesNeverChangesWhatWasWatched() = runTest {
        for (number in 1..3) server.episode("Dark", 1, number)
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val show = library.shows().single().item.id
        val season = assertNotNull(library.showDetail(show)).seasons.single().season.id
        val episodes = library.worksOf(show)
        val heat = movie("Heat")
        watch(onServer(episodes[0]), minutes = 20)
        library.setWatched(episodes[1], true)
        watch(onServer(heat), minutes = 45)
        val works = episodes + heat
        fun states() = works.associateWith { library.watchState(it) }
        val before = states()
        val told = server.told.toList()
        val offline = started()

        // Planned, made, paused, failed, picked up, and removed: none of it is watching.
        wire.hold = CompletableDeferred()
        offline.enqueue(offline.planFor(listOf(season, heat)))
        runCurrent()
        assertEquals(before, states())
        offline.pause(library.downloads().first { it.state == DownloadState.DOWNLOADING }.id)
        wire.unreachable += "server://"
        offline.resumeStopped(listOf(season, heat))
        runCurrent()
        assertEquals(before, states())
        wire.unreachable.clear()
        offline.resumeStopped(listOf(season, heat))
        runCurrent()
        assertTrue(library.downloads().all { it.state == DownloadState.COMPLETED })
        assertEquals(before, states())
        library.downloads().forEach { offline.remove(it.id) }
        assertEquals(before, states())
        assertEquals(told, server.told, "nothing is said to the server about a copy")
        // What was watched is still what Continue Watching and Next Up go by.
        assertEquals(20 * MINUTE, library.watchState(episodes[0])?.positionMs)
        assertEquals(true, library.watchState(episodes[1])?.completed)
    }

    // Background work and the rules for the network and the battery (DOWN-01, DOWN-10) ---------------

    @Test
    fun whenTheSystemStopsTheWorkTheCopyIsPausedWithThatReasonAndContinuesWhereItWas() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val offline = started()
        wire.hold = CompletableDeferred()
        val id = offline.enqueue(offline.planFor(listOf(movie("Heat")))).single().id
        runCurrent()
        assertEquals(DownloadState.DOWNLOADING, library.download(id)?.state)
        assertTrue(offline.hasWork())

        offline.systemStopped()
        val paused = assertNotNull(library.download(id))
        assertEquals(DownloadState.PAUSED, paused.state)
        assertEquals(WaitReason.SYSTEM_STOPPED, paused.waiting)
        assertEquals(null, paused.failure, "a stop by the system is not a failure")
        assertFalse(offline.hasWork())
        val had = assertNotNull(store.length(paused.path + ".part"))
        assertTrue(had > 0)

        assertEquals(1, offline.resumeSystemStopped())
        runCurrent()
        val done = assertNotNull(library.download(id))
        assertEquals(DownloadState.COMPLETED, done.state)
        assertEquals(null, done.waiting)
        assertEquals(had, wire.fetched.last().second, "it continued from the bytes it had, not from the start")
        assertContentEquals(wire.files.getValue("server://items/heat"), bytesOf(downloaded(movie("Heat"))))
    }

    /** B-310: what the system paused goes on by itself, so what the viewer paused must never carry that reason, not even from an earlier stop. */
    @Test
    fun whatTheViewerPausedStaysPausedAlsoAfterTheSystemHadStoppedIt() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val offline = started()
        wire.hold = CompletableDeferred()
        val id = offline.enqueue(offline.planFor(listOf(movie("Heat")))).single().id
        runCurrent()
        offline.systemStopped()
        wire.hold = CompletableDeferred()
        offline.resume(id)
        assertEquals(null, library.download(id)?.waiting, "continued by hand, it waits for nothing")
        runCurrent()
        assertEquals(DownloadState.DOWNLOADING, library.download(id)?.state)

        offline.pause(id)
        assertEquals(DownloadState.PAUSED, library.download(id)?.state)
        assertEquals(0, offline.resumeSystemStopped())
        runCurrent()
        assertEquals(DownloadState.PAUSED, library.download(id)?.state)
    }

    @Test
    fun anAutomaticCopyWaitsForAnUnmeteredNetworkAndSaysWhy() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val offline = started()
        conditions = DeviceConditions(unmetered = false)
        val id = offline.enqueue(offline.planFor(listOf(movie("Heat"))), automatic = true).single().id
        runCurrent()
        assertEquals(DownloadState.QUEUED, library.download(id)?.state)
        assertEquals(WaitReason.METERED_NETWORK, library.download(id)?.waiting)
        assertTrue(wire.fetched.isEmpty())
        assertFalse(offline.hasWork(), "what only waits does not keep the background work alive")

        conditions = DeviceConditions(unmetered = true)
        offline.conditionsChanged()
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(id)?.state)
    }

    @Test
    fun anAutomaticCopyWaitsForTheBatteryButOneAskedForByHandDoesNot() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        server.movie("Alien", 1979, "alien" to stream(117.0))
        library.scan(server)
        val offline = started()
        conditions = DeviceConditions(batteryLow = true)
        val automatic = offline.enqueue(offline.planFor(listOf(movie("Heat"))), automatic = true).single().id
        val byHand = offline.enqueue(offline.planFor(listOf(movie("Alien")))).single().id
        runCurrent()
        assertEquals(WaitReason.BATTERY_LOW, library.download(automatic)?.waiting)
        assertEquals(DownloadState.COMPLETED, library.download(byHand)?.state)

        conditions = DeviceConditions(batteryLow = true, charging = true)
        offline.conditionsChanged()
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(automatic)?.state)
    }

    @Test
    fun anAutomaticCopyUnderWayGoesBackToWaitingWhenTheNetworkBecomesMeteredAndKeepsWhatItHas() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val offline = started()
        wire.hold = CompletableDeferred()
        val id = offline.enqueue(offline.planFor(listOf(movie("Heat"))), automatic = true).single().id
        runCurrent()
        assertEquals(DownloadState.DOWNLOADING, library.download(id)?.state)

        conditions = DeviceConditions(unmetered = false)
        offline.conditionsChanged()
        runCurrent()
        val waiting = assertNotNull(library.download(id))
        assertEquals(DownloadState.QUEUED, waiting.state)
        assertEquals(WaitReason.METERED_NETWORK, waiting.waiting)
        assertTrue(waiting.bytesDownloaded > 0)

        conditions = DeviceConditions(unmetered = true)
        offline.conditionsChanged()
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(id)?.state)
        assertTrue(wire.fetched.last().second > 0, "continued, not started again")
    }

    @Test
    fun aCopyAskedForByHandOnMobileDataAsksOnceAndThenGoesAhead() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val offline = started()
        conditions = DeviceConditions(unmetered = false)
        val plan = offline.planFor(listOf(movie("Heat")))
        assertEquals(WaitRules.Ask.METERED_NETWORK, offline.asksBefore(plan))
        val id = offline.enqueue(plan).single().id
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(id)?.state, "the viewer said yes by asking")
    }

    @Test
    fun aTemporaryFailureIsTriedAgainAtTheScheduledTimeAndAPermanentOneNever() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        server.movie("Alien", 1979, "alien" to stream(117.0))
        library.scan(server)
        val offline = started()
        wire.breakAfter = 32 * KB
        val heat = offline.enqueue(offline.planFor(listOf(movie("Heat")))).single().id
        runCurrent()
        val failed = assertNotNull(library.download(heat))
        assertEquals(DownloadState.FAILED, failed.state)
        assertEquals(DownloadFailure.INTERRUPTED, failed.failure)
        assertEquals(clock + 30_000, failed.retryAtEpochMs)

        clock += 30_000
        advanceTimeBy(30_001)
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(heat)?.state)
        assertTrue(wire.fetched.last().second > 0, "from where it stopped")

        wire.files.remove("server://items/alien")
        val alien = offline.enqueue(offline.planFor(listOf(movie("Alien")))).single().id
        runCurrent()
        val gone = assertNotNull(library.download(alien))
        assertEquals(DownloadFailure.MEDIA_GONE, gone.failure)
        assertEquals(null, gone.retryAtEpochMs)
        val tries = wire.fetched.size
        clock += 10 * 3_600_000L
        advanceTimeBy(10 * 3_600_000L)
        offline.retryWaiting(networkReturned = true)
        runCurrent()
        assertEquals(tries, wire.fetched.size, "a permanent failure is never tried again by itself")
    }

    /** B-310: a connection that breaks again and again, and gets further each time, is not given up after five breaks. */
    @Test
    fun aCopyThatGetsFurtherWithEachTryIsNotGivenUp() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val step = Offline.PROGRESS_STEP_BYTES.toInt()
        wire.files["server://items/heat"] = ByteArray(10 * step) { (it / 7).toByte() }
        val offline = started()
        wire.breakAfter = step
        val heat = offline.enqueue(offline.planFor(listOf(movie("Heat")))).single().id
        runCurrent()
        repeat(8) { round ->
            val failed = assertNotNull(library.download(heat))
            assertEquals(DownloadState.FAILED, failed.state, "round $round")
            assertEquals(1, failed.retries, "round $round: the count began again, because the last try got further")
            assertEquals(clock + 30_000, failed.retryAtEpochMs, "round $round: and so did the waits")
            wire.breakAfter = step
            clock += 30_000
            advanceTimeBy(30_001)
            runCurrent()
        }
        wire.breakAfter = null
        clock += 30_000
        advanceTimeBy(30_001)
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(heat)?.state)
        assertContentEquals(wire.files.getValue("server://items/heat"), bytesOf(downloaded(movie("Heat"))))
    }

    /** B-310: the other side of it. A source that cannot continue part-way and breaks at the same place gets nowhere, and is given up. */
    @Test
    fun aCopyThatStartsOverAndGetsNoFurtherIsStillGivenUp() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        library.scan(server)
        val step = Offline.PROGRESS_STEP_BYTES.toInt()
        wire.files["server://items/heat"] = ByteArray(10 * step)
        wire.ranges = false
        val offline = started()
        wire.breakAfter = 2 * step
        val heat = offline.enqueue(offline.planFor(listOf(movie("Heat")))).single().id
        runCurrent()
        var tries = 1
        while (true) {
            val due = library.download(heat)?.retryAtEpochMs ?: break
            check(tries++ < 20) { "never given up" }
            wire.breakAfter = 2 * step
            val wait = due - clock
            clock = due
            advanceTimeBy(wait + 1)
            runCurrent()
        }
        assertEquals(DownloadState.FAILED, library.download(heat)?.state)
        assertEquals(RetryPlan.MAX_RETRIES, library.download(heat)?.retries)
    }
}

/**
 * Where copies are kept, a newer copy that can be broken off, and "On this device" (DOWN-05, DOWN-11, DOWN-12), through the library as a
 * shell uses it. The drive is a folder that is renamed away and back: what a removable drive does to the paths that lead into it.
 */
class OfflineFoldersTest {
    private val root: File = Files.createTempDirectory("reflux-folders").toFile()
    private var clock = 1_790_000_000_000L
    private val library = Library(testDatabase()) { clock }
    private val wire = Wire()
    private val server = KeepingServer(wire)
    private val store = TestStore(File(root, "downloads"))
    private val drive = File(root, "drive").also { it.mkdirs() }
    private val driveAway = File(root, "drive-away")
    private val registered = HashMap<SourceId, MediaSource>()
    private val sources = { id: SourceId -> if (id == server.descriptor.id) server else registered[id] }
    private val device = DeviceCapabilities(
        videoDecoders = listOf(VideoDecoderSupport(VideoCodec.H264, 3840, 2160, 8, hardware = true), VideoDecoderSupport(VideoCodec.HEVC, 3840, 2160, 10, hardware = true)),
        audioDecoders = AudioCodec.entries.toSet(),
        display = DisplayCapabilities(1920, 1080),
        containers = Container.entries.toSet(),
        subtitleFormats = SubtitleFormat.entries.toSet(),
    )

    init {
        library.addSource(server, "https://home.example")
    }

    @AfterTest
    fun cleanUp() {
        root.deleteRecursively()
    }

    private fun TestScope.started(): Offline =
        Offline(library, store, WireTransport(wire), sources, { device }, listOf("en"), { registered[it.descriptor.id] = it }, UnconfinedTestDispatcher(testScheduler)) { _, _ -> }
            .also { it.start(backgroundScope) }

    private fun movie(title: String): MediaId = library.movies().single { it.item.title == title }.item.id
    private fun copyOf(item: MediaId): MediaVersion = library.versions(item).single { it.version.location.sourceId == DownloadsSource.ID }.version
    private fun bytesOf(version: MediaVersion): ByteArray = File(java.net.URI(store.uri(version.location.path))).readBytes()
    private fun theDrive(): FolderCheck.Usable = assertIs<FolderCheck.Usable>(store.prepareFolder(drive.path))
    private fun unplug() = assertTrue(drive.renameTo(driveAway))
    private fun plugIn() = assertTrue(driveAway.renameTo(drive))

    /** What is in a folder besides Reflux's mark: the copies, and anything half-written. */
    private fun filesIn(folder: String) = File(folder).listFiles().orEmpty().map { it.name }.filterNot { it.startsWith(".") }.sorted()

    private suspend fun TestScope.keptTwo(): Pair<Offline, Pair<MediaId, MediaId>> {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        server.movie("Alien", 1979, "alien" to stream(117.0))
        library.scan(server)
        return started() to (movie("Heat") to movie("Alien"))
    }

    /** AC-DOWN-05-1: a copy made on another drive plays; unplugging the drive marks it away, and plugging it back restores it. */
    @Test
    fun aCopyOnAnotherDrivePlaysAndIsAwayOnlyWhileTheDriveIsNot() = runTest {
        val (offline, films) = keptTwo()
        val (heat, alien) = films
        val folder = theDrive()
        library.setDownloadsFolder(folder.folder)
        assertEquals(folder.folder, offline.destination())

        offline.enqueue(offline.planFor(listOf(heat)))
        runCurrent()
        val kept = library.downloads().single()
        assertEquals(DownloadState.COMPLETED, kept.state)
        assertEquals(folder.folder, kept.folder)
        assertEquals(folder.folder, DownloadPaths.folderOf(kept.path))
        val copy = copyOf(heat)
        assertContentEquals(wire.files.getValue("server://items/heat"), bytesOf(copy), "byte for byte, on the other drive")
        assertTrue(File(java.net.URI(store.uri(copy.location.path))).canonicalPath.startsWith(File(folder.folder).canonicalPath), "inside Reflux's folder on that drive")

        // Plays with its source gone: it is the copy on the other drive that plays.
        server.reachable = false
        library.scan(server)
        assertEquals(DownloadsSource.ID, assertNotNull(library.planPlayback(heat, device, sources)).version.version.location.sourceId)
        server.reachable = true
        library.scan(server)

        // Another copy, on the device's own storage, is not touched by the drive.
        library.setDownloadsFolder(null)
        offline.enqueue(offline.planFor(listOf(alien)))
        runCurrent()
        assertEquals(null, library.downloads().single { it.itemId == alien }.folder)

        // Unplugged: away, not deleted. The other one is as it was, and the page can say which drive it waits for.
        unplug()
        offline.storageChanged()
        val away = library.downloads().single { it.itemId == heat }
        assertEquals(DownloadState.UNAVAILABLE, away.state)
        assertEquals(folder.folder, away.folder, "it remembers where it is")
        assertTrue(library.versions(heat).none { it.version.location.sourceId == DownloadsSource.ID })
        assertEquals(DownloadState.COMPLETED, library.downloads().single { it.itemId == alien }.state)
        assertEquals(2, library.downloads().size, "nothing was removed")

        // Plugged back in: it is a version again, and plays.
        plugIn()
        offline.storageChanged()
        assertEquals(DownloadState.COMPLETED, library.downloads().single { it.itemId == heat }.state)
        assertContentEquals(wire.files.getValue("server://items/heat"), bytesOf(copyOf(heat)))
    }

    /** AC-DOWN-05-1: with the chosen drive away, a new copy goes where Reflux keeps copies otherwise and says so, instead of failing. */
    @Test
    fun aNewCopyGoesToTheDevicesOwnStorageWhileTheChosenDriveIsAway() = runTest {
        val (offline, films) = keptTwo()
        library.setDownloadsFolder(theDrive().folder)
        unplug()
        assertEquals(null, offline.destination())
        offline.enqueue(offline.planFor(listOf(films.first)))
        runCurrent()
        val kept = library.downloads().single()
        assertEquals(null, kept.folder)
        assertEquals(DownloadState.COMPLETED, kept.state)
    }

    /** AC-DOWN-05-2: a move that is stopped, or broken by a write that fails, loses no copy; one that is finished leaves each whole in its new place. */
    @Test
    fun anInterruptedMoveLosesNoCopy() = runTest {
        val (offline, films) = keptTwo()
        offline.enqueue(offline.planFor(listOf(films.first, films.second)))
        runCurrent()
        val folder = theDrive().folder
        val before = library.downloads().associate { it.id to it.path }
        val contents = films.toList().associateWith { bytesOf(copyOf(it)) }
        fun assertAsItWas(because: String) {
            assertEquals(before, library.downloads().associate { it.id to it.path }, because)
            assertTrue(library.downloads().all { it.state == DownloadState.COMPLETED }, because)
            contents.forEach { (film, bytes) -> assertContentEquals(bytes, bytesOf(copyOf(film)), because) }
            assertEquals(emptyList(), filesIn(folder), "nothing half-written is left at the new place: $because")
        }

        store.stopTransfers = true
        val stopped = offline.moveCopies(folder)
        assertEquals(MoveStop.CANCELLED, stopped.stoppedFor)
        assertEquals(0, stopped.moved)
        assertAsItWas("stopped")

        store.stopTransfers = false
        store.failTransfers = true
        val broken = offline.moveCopies(folder)
        assertEquals(2, broken.failed)
        assertEquals(0, broken.moved)
        assertAsItWas("a write failed")

        // What a crash left at the new place does not stand in the way of the move that follows.
        store.failTransfers = false
        File(folder, DownloadPaths.nameOf(before.getValue(library.downloads().first().id))).writeText("left by a crash")
        val done = offline.moveCopies(folder)
        assertEquals(2, done.moved)
        assertEquals(null, done.stoppedFor)
        assertTrue(library.downloads().all { it.folder == folder && DownloadPaths.folderOf(it.path) == folder && it.state == DownloadState.COMPLETED })
        contents.forEach { (film, bytes) -> assertContentEquals(bytes, bytesOf(copyOf(film)), "whole in the new place") }
        assertEquals(emptyList(), File(store.directory.path).listFiles().orEmpty().map { it.name }, "the old files went after the library knew the new place")

        // And back to where Reflux keeps them, once more.
        val back = offline.moveCopies(null)
        assertEquals(2, back.moved)
        assertTrue(library.downloads().all { it.folder == null })
        contents.forEach { (film, bytes) -> assertContentEquals(bytes, bytesOf(copyOf(film))) }
        assertEquals(emptyList(), filesIn(folder))
    }

    /** AC-DOWN-05-2: a copy whose drive is away is left where it is; a move without room for what it moves does not begin. */
    @Test
    fun aMoveLeavesWhatIsAwayAndNeverBeginsWithoutRoom() = runTest {
        val (offline, films) = keptTwo()
        val folder = theDrive().folder
        library.setDownloadsFolder(folder)
        offline.enqueue(offline.planFor(listOf(films.first)))
        runCurrent()
        library.setDownloadsFolder(null)
        offline.enqueue(offline.planFor(listOf(films.second)))
        runCurrent()

        unplug()
        offline.storageChanged()
        val report = offline.moveCopies(null)
        assertEquals(1, report.alreadyThere)
        assertEquals(1, report.away)
        assertEquals(0, report.moved)
        assertEquals(DownloadState.UNAVAILABLE, library.downloads().single { it.itemId == films.first }.state)
        plugIn()
        offline.storageChanged()
        assertEquals(DownloadState.COMPLETED, library.downloads().single { it.itemId == films.first }.state)

        store.room = StorageSnapshot(freeBytes = 1_000, totalBytes = 2_000)
        val crowded = offline.moveCopies(null)
        assertEquals(MoveStop.NOT_ENOUGH_SPACE, crowded.stoppedFor)
        assertEquals(DownloadPaths.folderOf(library.downloads().single { it.itemId == films.first }.path), folder)
        unplug()
        assertEquals(MoveStop.DESTINATION_AWAY, offline.moveCopies(folder).stoppedFor)
        plugIn()
    }

    /** DOWN-05: a folder is checked for writing, gets one of Reflux's own, and never an existing folder's contents. */
    @Test
    fun aChosenFolderIsCheckedAndOnlyReflusOwnFilesAreEverRemovedFromIt() = runTest {
        File(drive, "holiday.mkv").writeText("not Reflux's")
        val folder = theDrive()
        assertEquals(File(drive, "Reflux Downloads").canonicalPath, folder.folder)
        assertIs<FolderCheck.Refused>(store.prepareFolder(File(root, "nowhere").path))
        // The same folder; its free space is read live and moves with whatever else writes to the disk meanwhile.
        assertEquals(folder.folder, theDrive().folder, "choosing it again keeps it")
        val (offline, films) = keptTwo()
        library.setDownloadsFolder(folder.folder)
        offline.enqueue(offline.planFor(listOf(films.first)))
        runCurrent()
        offline.remove(library.downloads().single().id)
        assertEquals("not Reflux's", File(drive, "holiday.mkv").readText())
        assertEquals(emptyList(), filesIn(folder.folder))
    }

    /** DOWN-11 (AC-DOWN-11-1): what a newer origin changes is said by the copy; AC-DOWN-11-3: breaking off the new download leaves the old copy playable. */
    @Test
    fun breakingOffTheNewDownloadLeavesTheOldCopyPlayable() = runTest {
        val (offline, films) = keptTwo()
        val heat = films.first
        offline.enqueue(offline.planFor(listOf(heat)))
        runCurrent()
        val id = library.downloads().single().id
        val old = wire.files.getValue("server://items/heat")
        assertEquals(ReplaceStart.NOTHING_NEWER, offline.replaceCopy(id), "an unchanged origin is no reason")

        // The server's file is replaced by a larger one.
        server.movie("Heat", 1995, "heat" to stream(170.0), bytes = 340 * KB)
        library.scan(server)
        val newer = wire.files.getValue("server://items/heat")
        assertTrue(library.staleCopies(device).containsKey(id))

        wire.hold = CompletableDeferred()
        assertEquals(ReplaceStart.STARTED, offline.replaceCopy(id))
        runCurrent()
        assertTrue(wire.reached.isCompleted, "the new file is on its way")
        assertEquals(ReplaceStart.ALREADY_UNDER_WAY, offline.replaceCopy(id))
        assertNotNull(library.download(id)?.replacementPath)
        assertContentEquals(old, bytesOf(copyOf(heat)), "the old copy is whole and playable while the new one is made")
        assertEquals(DownloadState.COMPLETED, library.download(id)?.state)

        offline.stopReplacing(id)
        val after = assertNotNull(library.download(id))
        assertNull(after.replacementPath)
        assertEquals(DownloadState.COMPLETED, after.state)
        assertContentEquals(old, bytesOf(copyOf(heat)), "broken off: the old copy is as it was")
        assertEquals(listOf(DownloadPaths.nameOf(after.path)), filesIn(store.directory.path), "nothing of the new file is left")
        assertTrue(offline.replacements.value.isEmpty())
        assertTrue(library.staleCopies(device).containsKey(id), "it is still said to have a newer version")
        server.reachable = false
        library.scan(server)
        assertEquals(DownloadsSource.ID, assertNotNull(library.planPlayback(heat, device, sources)).version.version.location.sourceId)
        server.reachable = true
        library.scan(server)

        // A connection that breaks does the same, and says so.
        wire.breakAfter = 32 * KB
        assertEquals(ReplaceStart.STARTED, offline.replaceCopy(id))
        runCurrent()
        assertEquals(DownloadFailure.INTERRUPTED, offline.replacements.value.getValue(id).failed)
        assertContentEquals(old, bytesOf(copyOf(heat)))
        assertEquals(1, filesIn(store.directory.path).size)
        assertNull(library.download(id)?.replacementPath)

        // Finished, the new file is the copy, and the old one goes.
        assertEquals(ReplaceStart.STARTED, offline.replaceCopy(id))
        runCurrent()
        val replaced = assertNotNull(library.download(id))
        assertEquals(DownloadState.COMPLETED, replaced.state)
        assertContentEquals(newer, bytesOf(copyOf(heat)))
        assertEquals(340L * KB, replaced.totalBytes)
        assertEquals(listOf(DownloadPaths.nameOf(replaced.path)), filesIn(store.directory.path))
        assertTrue(library.staleCopies(device).isEmpty(), "what it was made from is what is there now")
        assertEquals(2, library.versions(heat).size)
    }

    /** DOWN-11: the newer copy is made where the old one is, and a restart in the middle of it leaves the old copy as it was. */
    @Test
    fun aNewerCopyHalfMadeWhenReflusEndedIsForgottenAndTheOldCopyStays() = runTest {
        val (offline, films) = keptTwo()
        offline.enqueue(offline.planFor(listOf(films.first)))
        runCurrent()
        val id = library.downloads().single().id
        val old = bytesOf(copyOf(films.first))
        // As a run that ended leaves it: a path recorded and a half file beside the copy.
        val stray = DownloadPaths.inFolder(null, "$id.r1.mkv")
        library.startReplacing(id, stray)
        File(store.directory, "$stray.part").writeText("half")
        File(store.directory, stray).writeText("whole but not accepted")
        val next = Offline(library, store, WireTransport(wire), sources, { device }, listOf("en"), { registered[it.descriptor.id] = it }, UnconfinedTestDispatcher(testScheduler)) { _, _ -> }
        next.start(backgroundScope)
        assertNull(library.download(id)?.replacementPath)
        assertEquals(listOf(DownloadPaths.nameOf(library.download(id)!!.path)), filesIn(store.directory.path))
        assertContentEquals(old, bytesOf(copyOf(films.first)))
    }

    /** AC-DOWN-12-2: "On this device" lists exactly the works with a finished copy. */
    @Test
    fun onThisDeviceListsExactlyTheWorksWithAFinishedCopy() = runTest {
        server.movie("Heat", 1995, "heat" to stream(170.0))
        server.movie("Alien", 1979, "alien" to stream(117.0))
        for (number in 1..3) server.episode("Severance", 1, number)
        library.scan(server)
        val offline = started()
        val episodes = assertNotNull(library.showDetail(library.shows().single().item.id)).seasons.single().episodes.map { it.item.id }
        offline.enqueue(offline.planFor(listOf(movie("Heat"), episodes[0], episodes[1])))
        runCurrent()
        fun onDevice() = LibraryView(onDevice = true).of(library.libraryWorks()).works.map { it.item.title }.sorted()

        assertEquals(listOf("Heat", "Severance"), onDevice())
        assertEquals(3, LibraryView().of(library.libraryWorks()).works.size, "without the filter every work is there")
        val severance = library.libraryWorks().single { it.entry.item.title == "Severance" }
        assertEquals(2, severance.episodesOnDevice)
        assertEquals(3, severance.episodes)
        val listing = LibraryView(onDevice = true).of(library.libraryWorks())
        assertTrue(listing.onDevice && listing.offersFilters)
        assertEquals(1, listing.view.filterCount)

        // Not finished is not on the device; a copy that is let go is gone from it; a copy whose storage is away is not there now.
        wire.unreachable += "server://"
        offline.enqueue(offline.planFor(listOf(movie("Alien"))))
        runCurrent()
        assertEquals(DownloadState.FAILED, library.downloads().single { it.itemId == movie("Alien") }.state)
        assertEquals(listOf("Heat", "Severance"), onDevice())
        offline.remove(library.downloads().single { it.itemId == movie("Heat") }.id)
        assertEquals(listOf("Severance"), onDevice())
        store.away = true
        library.syncDownloads()
        assertEquals(emptyList(), onDevice())
        assertTrue(LibraryView(onDevice = true).of(library.libraryWorks()).onDevice, "chosen, it is still offered, so that it can be taken back")
        store.away = false
        library.syncDownloads()
        assertEquals(listOf("Severance"), onDevice())

        // It is kept with the page, and cleared with the rest.
        val view = LibraryView(onDevice = true)
        assertEquals(view, LibraryView.decode(view.encode()))
        assertFalse(LibraryView().encode().contains("device"))
        assertFalse(view.cleared().onDevice)
    }
}
