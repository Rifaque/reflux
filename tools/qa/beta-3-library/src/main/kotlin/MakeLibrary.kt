import dev.reflux.core.identify.IdentityOverride
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.metadata.EpisodeMetadata
import dev.reflux.core.metadata.MetadataCandidate
import dev.reflux.core.metadata.MetadataKind
import dev.reflux.core.metadata.MetadataProvider
import dev.reflux.core.metadata.MetadataQuery
import dev.reflux.core.metadata.ProviderRef
import dev.reflux.core.metadata.SeasonMetadata
import dev.reflux.core.metadata.WorkMetadata
import dev.reflux.core.model.CalendarDate
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.SourceId
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.library.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.nio.file.Path
import java.sql.DriverManager
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** Keeps connections in memory: the library is left with a reference, as it is with a real credential store, and no token. */
private object MemorySeal : ConfigSeal {
    private val kept = HashMap<SourceId, String>()
    override fun seal(id: SourceId, config: String) = "fixture:${id.value}".also { kept[id] = config }
    override fun open(id: SourceId, stored: String) = kept[id].orEmpty()
    override fun sealed(stored: String) = true
}

/** The key the fixture's PIN is checked with. It protects nothing; the test that checks the PIN has the same one. */
private object FixturePinKey : PinKey {
    private var next = 0
    override fun mac(data: ByteArray): ByteArray = Mac.getInstance("HmacSHA256").apply { init(SecretKeySpec("reflux-fixture".toByteArray(), "HmacSHA256")) }.doFinal(data)
    override fun randomBytes(count: Int) = ByteArray(count) { (next++).toByte() }
}

/** Made-up descriptions of made-up works, through Beta 3's own matching. */
private object Catalog : MetadataProvider {
    override val id = "trakt"
    private val works = listOf(
        work(MetadataKind.MOVIE, "101", "Copper Sky", 1994, listOf("Drama", "Western"), 112, 7.4),
        work(MetadataKind.MOVIE, "102", "Night Ferry", 2011, listOf("Thriller"), 98, 6.1),
        work(MetadataKind.MOVIE, "103", "The Paper Moon Affair", 2018, listOf("Comedy", "Romance"), 104, 6.8),
        work(MetadataKind.MOVIE, "104", "Quiet Orbit", 2014, listOf("Science Fiction"), 131, 8.2),
        work(MetadataKind.SHOW, "201", "Salt & Cedar", 2016, listOf("Drama"), 45, 7.9),
    ).associateBy { it.ref }

    private fun work(kind: MetadataKind, id: String, title: String, year: Int, genres: List<String>, runtime: Int, rating: Double) =
        WorkMetadata(ProviderRef("trakt", kind, id), title, overview = "About $title.", genres = genres, runtimeMinutes = runtime, releaseDate = CalendarDate(year, 3, 1), rating = rating)

    override suspend fun search(query: MetadataQuery) = works.values.filter { it.ref.kind == query.kind }
        .map { MetadataCandidate(it.ref, it.title, it.originalTitle, it.releaseDate?.year, popularity = 10.0) }
    override suspend fun findByExternalId(kind: MetadataKind, source: String, id: String): ProviderRef? = null
    override suspend fun details(ref: ProviderRef, language: String) = works[ref]
    override suspend fun season(ref: ProviderRef, seasonNumber: Int, language: String) =
        SeasonMetadata(number = seasonNumber, title = "Season $seasonNumber", episodes = (1..3).map { EpisodeMetadata(seasonNumber, it, "Chapter $it") })
}

fun main(args: Array<String>): Unit = runBlocking {
    val (data, media, server) = args
    val env = DesktopEnvironment(Path.of(data), sealFor = { _, _ -> MemorySeal })
    val library = env.library
    val pipeline = LibraryPipeline(library, env.registry, prober = env.prober?.let { probe -> dev.reflux.core.playback.MediaProber { probe.probe(it) } }, metadata = Catalog)
    fun movie(title: String): MediaId = library.movies().single { it.item.title == title }.item.id
    fun episodes(show: String): List<MediaId> =
        library.showDetail(library.shows().single { it.item.title == show }.item.id)!!.seasons.flatMap { s -> s.episodes.map { it.item.id } }

    // The first viewer: two folders, a server account, history, favorites, collections, choices.
    val main = library.activeProfile()
    env.addLocalFolder(Path.of(media, "Films"), "Films")
    env.addLocalFolder(Path.of(media, "Series"), "Series")
    check(env.connections.connect(ConnectionKind.SERVER, ConnectionRequest(server, "reflux", System.getenv("FIXTURE_PASSWORD"))) is ConnectResult.Connected)
    pipeline.refresh()
    val misnamed = library.movies().flatMap { library.versions(it.item.id) }.single { "nf_rip" in it.version.location.path }
    library.identify(misnamed.version.location, IdentityOverride(ParsedKind.MOVIE, "Night Ferry", 2011))
    library.stopped(movie("Copper Sky"), 41 * 60_000L, 112 * 60_000L, library.versions(movie("Copper Sky")).first().version)
    library.setWatched(movie("Quiet Orbit"), true)
    episodes("Salt & Cedar").take(2).forEach { library.setWatched(it, true) }
    library.setFavorite(movie("Copper Sky"), true)
    library.setFavorite(library.shows().single { it.item.title == "Harbour Street" }.item.id, true)
    library.createCollection("Rainy evenings").let { library.addToCollection(it.id, movie("Copper Sky")); library.addToCollection(it.id, movie("Paper Lanterns")) }
    library.createCollection("Unwatched 4K", "4k movies i haven't watched")
    library.setPreferredVersion(movie("Copper Sky"), library.versions(movie("Copper Sky")).last().version.id)
    library.setProfileSetting("recent_searches", "copper\n4k movies")
    library.setSetting("navigation_collapsed", "collapsed")
    val jellyfin = library.sources().single { it.type == "jellyfin" && it.profileId == main }
    library.setLibraryIncluded(jellyfin.id, library.sourceLibraries(jellyfin.id).single { it.name == "Family" }.id, false)

    // Copies for offline: one from the server, one from a show.
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    env.startOffline(scope)
    env.offline.enqueue(env.offline.planFor(listOf(movie("Paper Lanterns")) + episodes("Harbour Street").take(1)))
    withTimeout(120_000) { while (library.downloads().any { it.state != DownloadState.COMPLETED }) delay(200) }
    scope.cancel()

    // A second viewer with a PIN, an account of their own, and a different history of the same works.
    library.renameProfile(main, "Alex")
    val sam = library.createProfile("Sam")
    library.switchProfile(sam)
    check(env.connections.connect(ConnectionKind.SERVER, ConnectionRequest(server, "sam", System.getenv("FIXTURE_PASSWORD"))) is ConnectResult.Connected)
    pipeline.refresh()
    library.stopped(movie("Copper Sky"), 7 * 60_000L, 112 * 60_000L, library.versions(movie("Copper Sky")).first().version)
    library.setWatched(movie("Night Ferry"), true)
    library.setFavorite(movie("The Glass Orchard"), true)
    library.createCollection("Sam's list").let { library.addToCollection(it.id, movie("The Glass Orchard")) }
    library.setProfileSetting("recent_searches", "orchard")
    check(library.setPin(sam, "2468", FixturePinKey))
    library.switchProfile(main)

    // One file, with nothing left in a journal beside it.
    DriverManager.getConnection("jdbc:sqlite:${Path.of(data, "library.db")}").use { it.createStatement().use { sql -> sql.execute("PRAGMA wal_checkpoint(TRUNCATE)"); sql.execute("PRAGMA journal_mode=DELETE"); sql.execute("VACUUM") } }
    println("made: ${library.movies().size} films, ${library.shows().size} shows, ${library.profiles().size} profiles, ${library.downloads().size} copies, ${library.sources().size} sources")
    kotlin.system.exitProcess(0)
}
