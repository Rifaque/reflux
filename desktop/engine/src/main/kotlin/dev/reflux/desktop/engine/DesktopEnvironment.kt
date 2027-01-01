package dev.reflux.desktop.engine

import dev.reflux.library.migrateHomeLayouts
import dev.reflux.library.PinKey
import dev.reflux.library.SealedPinKey
import dev.reflux.core.diagnostics.StartTrace
import dev.reflux.core.RefluxBuild
import dev.reflux.core.metadata.MetadataProvider
import dev.reflux.core.model.SourceId
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.source.MediaSource
import dev.reflux.library.ArtworkCache
import dev.reflux.library.ConfigSeal
import dev.reflux.library.DownloadsSource
import dev.reflux.library.FileDownloadStore
import dev.reflux.library.HttpDownloadTransport
import dev.reflux.library.Library
import dev.reflux.library.LibraryDatabase
import dev.reflux.library.eraseTraces
import dev.reflux.library.eraseTracesAgain
import dev.reflux.library.LibraryPipeline
import dev.reflux.library.onlineMetadata
import dev.reflux.library.Offline
import dev.reflux.library.SourceConnections
import dev.reflux.library.SourceRecord
import dev.reflux.library.SignOut
import dev.reflux.library.SourceRegistry
import dev.reflux.library.net.JdkHttpFetcher
import dev.reflux.metadata.trakt.TraktProvider
import dev.reflux.playback.mpv.DecodeEvidence
import dev.reflux.playback.mpv.MpvDecodeProbe
import dev.reflux.playback.mpv.MpvPlayer
import dev.reflux.playback.mpv.MpvProbe
import dev.reflux.sources.jellyfin.JellyfinConnector
import dev.reflux.sources.jellyfin.JellyfinCredentials
import dev.reflux.sources.jellyfin.JellyfinSource
import dev.reflux.sources.plex.PlexConnector
import dev.reflux.sources.plex.PlexCredentials
import dev.reflux.sources.plex.PlexSource
import dev.reflux.sources.local.LocalFolderSource
import dev.reflux.core.net.LocalStreamServer
import dev.reflux.sources.smb.SmbConnector
import dev.reflux.sources.smb.SmbShareConfig
import dev.reflux.sources.smb.SmbSource
import dev.reflux.sources.webdav.WebDavConfig
import dev.reflux.sources.webdav.WebDavConnector
import dev.reflux.sources.webdav.WebDavSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import java.nio.file.Path
import java.util.Locale

/** Where Reflux keeps its own state on desktop platforms. Never inside the user's media folders. */
object AppDirectories {
    fun data(env: Map<String, String> = System.getenv(), os: String = System.getProperty("os.name"), home: String = System.getProperty("user.home")): Path {
        env["REFLUX_HOME"]?.let { return Path.of(it) }
        return when {
            os.startsWith("Windows") -> Path.of(env["LOCALAPPDATA"] ?: "$home\\AppData\\Local", "Reflux")
            os.startsWith("Mac") -> Path.of(home, "Library", "Application Support", "Reflux")
            else -> Path.of(env["XDG_DATA_HOME"]?.takeIf { it.isNotBlank() } ?: "$home/.local/share", "reflux")
        }
    }
}

/** What happened when a folder was offered as a media source. */
sealed interface FolderAddition {
    /** The folder is now a source. [replaced] are narrower folder sources it took over. */
    data class Added(val source: MediaSource, val replaced: List<SourceRecord> = emptyList()) : FolderAddition

    /** The folder, or a folder containing it, is already a source. */
    data class AlreadyCovered(val by: SourceRecord) : FolderAddition

    data class NotAFolder(val path: Path) : FolderAddition

    /** The folder exists but its contents cannot be listed (permissions, a disconnected mount). */
    data class Unreadable(val path: Path) : FolderAddition
}

/**
 * The Reflux engine wired for a desktop machine: library database, artwork cache, source adapters, metadata,
 * probing, and the background pipeline. Shared by the desktop shell and the developer CLI, so both exercise
 * exactly the same engine.
 */
class DesktopEnvironment(
    dataDirectory: Path = AppDirectories.data(),
    /** Where source connections are kept; by default the system's credential store (see [DesktopSecrets]). */
    sealFor: (Path, (String) -> Unit) -> ConfigSeal = { directory, report -> DesktopSecrets.seal(directory, report = report) },
    /** Narrows what this machine is said to play. For tests that need a plan a desktop would not otherwise make. */
    private val deviceFilter: (DeviceCapabilities) -> DeviceCapabilities = { it },
    /** The room for copies; by default that of the disk. For tests, which must not depend on the machine's own disk. */
    room: ((java.io.File) -> dev.reflux.core.offline.StorageSnapshot)? = null,
) {
    val http = JdkHttpFetcher(userAgent = USER_AGENT)

    /** Problems worth a developer's attention, kept next to the library. */
    val diagnostics = DiagnosticLog(dataDirectory.resolve("reflux.log"))
    private val traces = LibraryDatabase.traces(dataDirectory.resolve("library.db")) { diagnostics.record(it) }
    val library = Library(LibraryDatabase.open(dataDirectory.resolve("library.db"), copied = { diagnostics.record(it.toString()) }, report = { diagnostics.record(it) })) { System.currentTimeMillis() }
        .also { StartTrace.mark("library open") }
    // Provider pictures are fetched only while the viewer allows online lookups; what is kept is always shown.
    val artwork = ArtworkCache(dataDirectory.resolve("artwork"), http, remoteAllowed = { library.onlineMetadata })
    val language: String = Locale.getDefault().toLanguageTag().takeIf { it != "und" } ?: "en-US"
    val deviceId: String = dataDirectory.resolve("device-id").let { file ->
        if (Files.exists(file)) Files.readString(file).trim()
        else java.util.UUID.randomUUID().toString().also { Files.writeString(file, it) }
    }

    /** Keeps source connections out of the library database: the database holds only a reference. */
    private val seal: ConfigSeal = sealFor(dataDirectory) { diagnostics.record(it) }

    /** Streams to players over loopback HTTP what they cannot open themselves: SMB files, and a server's file that lies elsewhere (B-326). */
    val streams by lazy { LocalStreamServer() }

    /** Where copies for offline are kept: Reflux's own data directory, never one of the user's folders. */
    private val downloads = FileDownloadStore(dataDirectory.resolve("downloads").toFile(), room, folders = true)

    /** Copies taken elsewhere (DOWN-13): they go on whatever page is open, and end with Reflux. */
    val exports = dev.reflux.library.transfer.StoredCopies(downloads)
    val exporter = dev.reflux.library.transfer.Exporter(exports, kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO), kotlinx.coroutines.Dispatchers.IO)

    init {
        library.playable = dev.reflux.core.net.PlayerAddresses({ streams }, USER_AGENT)
    }

    val registry = SourceRegistry(
        mapOf(
            DownloadsSource.TYPE to { _ -> DownloadsSource(downloads) },
            LocalFolderSource.TYPE to { record -> LocalFolderSource.fromConfig(record.config, record.displayName) },
            JellyfinSource.TYPE to { record ->
                JellyfinCredentials.decode(seal.open(record.id, record.config))?.let { JellyfinSource(it, http, record.displayName) }
            },
            PlexSource.TYPE to { record -> PlexCredentials.decode(seal.open(record.id, record.config))?.let { PlexSource(it, http, record.displayName, "Reflux on ${hostName()}") } },
            WebDavSource.TYPE to { record -> WebDavConfig.decode(seal.open(record.id, record.config))?.let { WebDavSource(it, http, record.displayName) } },
            SmbSource.TYPE to { record -> SmbShareConfig.decode(seal.open(record.id, record.config))?.let { SmbSource(it, streams, record.displayName) } },
        ),
    ).apply { library.leaveAway(load(library.sources()) { diagnostics.record(it) }) }.also { StartTrace.mark("sources made") }

    /** Servers and shares, added by their address: a Jellyfin or Plex server, a web share, a Windows or NAS share. */
    val connections: SourceConnections by lazy {
        SourceConnections(
            library,
            registry,
            listOf(
                JellyfinConnector(http, deviceId, deviceName = "Reflux on ${hostName()}"),
                PlexConnector(http, deviceId, deviceName = "Reflux on ${hostName()}"),
                SmbConnector(streams),
                WebDavConnector(http),
            ),
            report = diagnostics::record,
            seal = seal,
            leftTheOpen = traces::settle,
        )
    }

    /** Whether the credential store can put a question to the person: what it is to be given at start then waits for the window ([startKeyringWatch]). */
    private val storeAsks = (seal as? KeychainSeal)?.asks == true

    init {
        // A connection an earlier version wrote into the database is moved into the credential store first. A keyring can ask for
        // its password and be waited for, two minutes at a time, so there it is moved once the window is shown (B-382).
        val moved = !storeAsks && connections.sealStored() > 0
        // Then what it, or an earlier version, left of them in the file goes (B-302).
        library.eraseTraces(traces, moved) { diagnostics.record(it) }
        connections.migrateExcludedSections(sealedOnly = storeAsks)
        // Home layouts written before HOME-12 changed the default order (D-71).
        library.migrateHomeLayouts()
        // Sources from before profiles become the first profile's or shared (docs/product/WATCH_STATE.md, "Profiles").
        connections.adoptProfiles()
        // A connection the keyring did not give back whole asks for a sign-in, instead of the source just not connecting (B-171).
        connections.askForLostSignIns()
        StartTrace.mark("connections checked")
    }

    /** What profile PINs are checked with: a key kept in the system's credential store, like the connections. */
    val pinKey: PinKey by lazy { SealedPinKey(library, DesktopSecrets.forPinKey(seal)) }

    /**
     * Trakt is enabled when the environment or the build provides its Client ID: the environment first (a
     * developer's REFLUX_TRAKT_CLIENT_ID or `-Dreflux.trakt.clientId`), then what the build packed in
     * (`provider.properties`, from the build's REFLUX_TRAKT_CLIENT_ID). Without one, names come from files and sources.
     */
    val metadata: MetadataProvider? = TraktProvider.fromClientId(
        System.getenv("REFLUX_TRAKT_CLIENT_ID")?.takeIf { it.isNotBlank() }
            ?: System.getProperty("reflux.trakt.clientId")?.takeIf { it.isNotBlank() }
            ?: packedCredential(),
        http,
    )

    /**
     * The probe of the playback engine's library, loaded when the first file is to be probed and not before (PERF-02): the
     * load was about a seventh of the environment's start and nothing before the window needs it.
     */
    val prober: MpvProbe? by lazy { MpvProbe.createOrNull().also { StartTrace.mark("libmpv loaded") } }

    val pipeline = LibraryPipeline(
        library = library,
        registry = registry,
        laterProber = { prober?.let { probe -> dev.reflux.core.playback.MediaProber { target -> kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { probe.probe(target) } } } },
        metadata = metadata,
        language = language,
        prefetchArtwork = { locators -> artwork.prefetch(locators, registry::resolve) },
        report = { problem, cause -> diagnostics.record(problem, cause) },
    )

    fun source(id: SourceId): MediaSource? = registry.resolve(id)

    /** Whether the credential store that holds [id]'s sign-in cannot be asked now (a locked keyring); a background check leaves such a source alone (SEC-02). */
    fun sourceLocked(id: SourceId): Boolean = seal.couldNotRead(id)

    /**
     * What this machine can show and decode, as observed (docs/decisions/DECISIONS.md, "Desktop capabilities are observed,
     * not declared"). Starts from the default screen and nothing known of hardware decoding; the shell tells it
     * which display the window is on, and [probeDecoding] and every playback what the engine decodes.
     */
    val capabilities = ObservedCapabilities(report = diagnostics::record).also { it.observeDisplay(null) }

    /** What Best Version is told now. */
    fun deviceCapabilities(): DeviceCapabilities = deviceFilter(capabilities.current())

    /**
     * Asks the engine which codecs this machine's hardware decodes ([MpvDecodeProbe]), once. Blocking, about a
     * second or two; run it in the background after start. Without libmpv nothing is learned, and decoding stays
     * unknown.
     */
    fun probeDecoding() {
        val probe = MpvDecodeProbe.createOrNull() ?: return capabilities.probed(DecodeEvidence.UNKNOWN, 0).let { }
        val started = System.nanoTime()
        val evidence = try {
            probe.run()
        } catch (e: Exception) {
            diagnostics.record("The hardware decoding probe failed; decoding stays unknown", e)
            DecodeEvidence.UNKNOWN
        }
        capabilities.probed(evidence, (System.nanoTime() - started) / 1_000_000)
    }

    /**
     * Smart Offline on this machine, with the same planner and rules as everywhere (docs/product/OFFLINE.md). Copies are
     * made while Reflux is running; one that was cut short continues from where it was the next time Reflux
     * starts (see [startOffline]).
     */
    val offline: Offline by lazy {
        Offline(
            library = library,
            store = downloads,
            transport = HttpDownloadTransport(USER_AGENT),
            sources = registry::resolve,
            device = { deviceCapabilities() },
            preferredLanguages = listOf(Locale.getDefault().language).filter { it.isNotBlank() },
            register = registry::register,
            dispatcher = Dispatchers.IO,
            // The drives that are there, to choose a folder on without typing it (DOWN-05).
            suggestFolders = { java.io.File.listRoots().filter { it.canWrite() }.map { dev.reflux.library.FolderSuggestion(it.path, it.path) } },
            report = diagnostics::record,
        )
    }

    private var offlineJob: Job? = null

    /** Starts making copies in [scope], once: it should live as long as the application does. */
    @Synchronized
    fun startOffline(scope: CoroutineScope) {
        if (offlineJob == null) offlineJob = offline.start(scope)
    }

    /**
     * B-174 (AC-LINUX-01-1): a keyring that answers after the start (unlocked by the person, or by the desktop's own login) gives
     * the sign-ins back without a restart. A locked one is first asked for, once ([askForKeyring]): the start did not wait for it
     * (B-265). Sources whose connection could not be read are then tried again, [waitsMs] apart and without a question, and
     * read; [onReconnected] is told which, on a background thread. Ends when nothing waits for the keyring any more, or the
     * waits are used up. Once, for as long as Reflux runs.
     *
     * Before that, the sign-ins an earlier version left unprotected are given to the keyring (B-382). Each works as it is until the
     * keyring has it. One that is not taken stays, and is tried at the next start.
     */
    @Synchronized
    fun startKeyringWatch(scope: CoroutineScope, waitsMs: List<Long> = KEYRING_WAITS_MS, onReconnected: (List<SourceId>) -> Unit = {}) {
        val unsealed = storeAsks && connections.hasUnsealed()
        if (keyringJob != null || !(unsealed || connections.hasUnread() || SealedPinKey.kept(library))) return
        keyringJob = scope.launch(Dispatchers.IO) {
            val answered = askForKeyring()
            // Refused just now: it is not asked a second time for the same thing.
            if (unsealed && (seal as KeychainSeal).let { answered || !it.locked() }) moveIntoTheKeyring()
            for (wait in if (answered) listOf(0L) + waitsMs else waitsMs) {
                kotlinx.coroutines.delay(wait)
                if (!connections.hasUnread()) return@launch
                val back = connections.reconnectUnread()
                if (back.isEmpty()) continue
                diagnostics.record("The keyring answered after the start: ${back.size} source(s) connected without a restart")
                library.sources().filter { it.id in back }.forEach { runCatching { pipeline.refresh(it.id) } }
                onReconnected(back)
            }
        }
    }

    private fun moveIntoTheKeyring() {
        val moved = connections.sealStored(asks = true)
        if (moved == 0) return
        diagnostics.record("$moved source(s) an earlier version kept unprotected moved into the keyring after the start")
        traces.settle()
        library.eraseTracesAgain()
        connections.migrateExcludedSections()
    }

    private var keyringJob: Job? = null

    /**
     * Has a locked keyring asked for its password, and waits, up to minutes, for the answer: for the start's one question and for
     * what a person asks for themselves (Try again on a source). True when it was locked and is open now. Blocking.
     */
    fun askForKeyring(): Boolean = (seal as? KeychainSeal)?.let { it.locked() && it.askToUnlock() } ?: false

    /** Whether a playback engine is installed. Without one the library still works; only playback is unavailable. */
    val canPlay: Boolean get() = MpvPlayer.isAvailable

    /**
     * Offers a local folder as a media source. The folder is only ever read. A folder that is already
     * covered by a source is not added twice, and a folder that contains existing folder sources takes them
     * over, so the same files never appear as two sources. Call [LibraryPipeline.refresh] afterwards to scan.
     */
    fun addLocalFolder(folder: Path, displayName: String? = null): FolderAddition {
        val root = folder.toAbsolutePath().normalize()
        if (!Files.isDirectory(root)) return FolderAddition.NotAFolder(root)
        val canonical = try {
            Files.newDirectoryStream(root).use { }
            root.toRealPath()
        } catch (_: IOException) {
            return FolderAddition.Unreadable(root)
        } catch (_: SecurityException) {
            return FolderAddition.Unreadable(root)
        }
        val folders = library.sources().filter { it.type == LocalFolderSource.TYPE }.associateWith { canonical(Path.of(it.config)) }
        folders.entries.firstOrNull { (_, existing) -> canonical.startsWith(existing) }?.let { return FolderAddition.AlreadyCovered(it.key) }
        val narrower = folders.filterValues { it.startsWith(canonical) }.keys.toList()
        narrower.forEach { removeSource(it.id) }
        val source = LocalFolderSource(root, displayName ?: root.fileName?.toString() ?: root.toString())
        library.addSource(source, root.toString())
        registry.register(source)
        return FolderAddition.Added(source, narrower)
    }

    /** The real location of a folder source, or its normalized path while it cannot be reached. */
    private fun canonical(path: Path): Path = try {
        path.toRealPath()
    } catch (_: IOException) {
        path.toAbsolutePath().normalize()
    }

    /**
     * Removes a source and what Reflux derived from it. Watch history is kept; files are never touched. A
     * server's session is then ended without holding the removal up ([SourceConnections.remove]).
     */
    fun removeSource(id: SourceId): Deferred<SignOut> = connections.remove(id)

    /**
     * Creates a playback engine with Reflux's defaults plus [options], or null when libmpv is not installed.
     * Setting `REFLUX_MPV_LOG` to a file makes the engine write its own verbose log there, for diagnosing
     * playback problems that Reflux only sees the outcome of; set to a directory, every engine gets a file.
     */
    fun createPlayer(options: Map<String, String> = emptyMap()): MpvPlayer? {
        val log = System.getenv("REFLUX_MPV_LOG")?.takeIf { it.isNotBlank() }?.let { Path.of(it) }?.let { target ->
            val file = if (Files.isDirectory(target)) target.resolve("mpv-${System.currentTimeMillis()}.log") else target
            // Written by Reflux, through the same redaction as its own log: the engine's own log file records the
            // stream's HTTP headers, a server's access token among them.
            val sink: (String) -> Unit = { line ->
                Files.writeString(file, line + System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)
            }
            sink
        }
        return MpvPlayer.create(deviceCapabilities(), options, log, onDecode = { capabilities.decoded(it) }, onAudioOutput = { source, output -> capabilities.audioOutput(source, output) }, onOutput = { capabilities.outputSeen(it) })
    }

    private fun hostName(): String = runCatching { java.net.InetAddress.getLocalHost().hostName }.getOrNull()?.takeIf { it.isNotBlank() } ?: "desktop"
}

/** How Reflux names itself to the servers it talks to, with the one product version (docs/release/VERSIONING.md). */
private val USER_AGENT = "Reflux/${RefluxBuild.VERSION}"

/** How long to wait between asking a keyring again for the connections it could not give at the start (B-174): about an hour in all. */
internal val KEYRING_WAITS_MS: List<Long> = listOf(30_000L, 60_000L, 120_000L) + List(10) { 300_000L }

/** The metadata provider's Client ID the build packed in, if it did. */
private fun packedCredential(): String? = runCatching {
    DesktopEnvironment::class.java.getResourceAsStream("/dev/reflux/desktop/provider.properties")?.use { stream ->
        java.util.Properties().apply { load(stream) }.getProperty("trakt.clientId")
    }
}.getOrNull()
