package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.input.InputSignal
import dev.reflux.core.metadata.Credit
import dev.reflux.core.metadata.CreditRole
import dev.reflux.core.metadata.EpisodeMetadata
import dev.reflux.core.metadata.MetadataCandidate
import dev.reflux.core.metadata.MetadataKind
import dev.reflux.core.metadata.MetadataProvider
import dev.reflux.core.metadata.MetadataQuery
import dev.reflux.core.metadata.ProviderAttribution
import dev.reflux.core.metadata.ProviderRef
import dev.reflux.core.metadata.RemoteArtwork
import dev.reflux.core.metadata.SeasonMetadata
import dev.reflux.core.metadata.WorkMetadata
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.CalendarDate
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.AudioStream
import dev.reflux.core.playback.Chapter
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.PlayerTrack
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.TrackType
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.model.Availability
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.DownloadableSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.library.DownloadReceiver
import dev.reflux.library.DownloadTransport
import dev.reflux.library.FileDownloadStore
import dev.reflux.library.Offline
import dev.reflux.library.SourceConnections
import dev.reflux.library.addToCollection
import dev.reflux.library.createCollection
import dev.reflux.library.createProfile
import dev.reflux.library.downloads
import dev.reflux.library.userCollections
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.PlayerMenu
import dev.reflux.ui.state.ViewPanel
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.Assume.assumeTrue

/**
 * The website's pictures of every page but Home (docs/release/WEBSITE.md, "Product images"): the real experience layer over
 * the six films the site may show, in a folder and on a stand-in server, drawn offscreen as a desktop, a tablet, a phone and a
 * television lay it out. Runs only when asked:
 *
 *     ./gradlew :ui:jvmTest --tests '*WebsiteScreensTest*' -Preflux.showcase=<dir>
 *
 * with the artwork in `<dir>/art` (website/pilot/media/manifest.json); writes PNGs to `<dir>/out`.
 */
@OptIn(ExperimentalTestApi::class)
class WebsiteScreensTest {
    private val dir = System.getProperty("reflux.showcase")?.takeIf { it.isNotBlank() }?.let(::File)

    private class Film(val key: String, val title: String, val year: Int, val director: String, val seconds: Int, val genres: List<String>, val overview: String)

    private val films = listOf(
        Film("charge", "Charge", 2022, "Hjalti Hj\u00e1lmarsson", 263, listOf("Action", "Science Fiction"), "An old man breaks into a guarded factory for the one thing that keeps him going: a charged battery."),
        Film("wing-it", "Wing It!", 2023, "Rik Schutte", 238, listOf("Comedy", "Animation"), "A careful cat, a careless dog, and a homemade rocket that was never ready to leave the ground."),
        Film("hero", "Hero", 2018, "Daniel Martinez Lara", 236, listOf("Action", "Animation"), "High above the city, one man chases the spark that could bring his people's world back to life."),
        Film("gran-dillama", "Caminandes: Gran Dillama", 2013, "Pablo Vazquez", 146, listOf("Comedy", "Family"), "Koro the llama finds that the food really is better on the other side of an electric fence."),
        Film("llama-drama", "Caminandes: Llama Drama", 2013, "Pablo Vazquez", 90, listOf("Comedy", "Family"), "Koro the llama only wants to cross the road. The road has other ideas."),
        Film("glass-half", "Glass Half", 2015, "Beorn Leonard", 193, listOf("Comedy", "Animation"), "Two gallery visitors see two different pictures in every frame, and cannot agree on one of them."),
    )

    private fun art(name: String): File? = File(dir, "art").listFiles()?.firstOrNull { it.nameWithoutExtension == name }

    /** The films, and the two Caminandes films as the episodes of a series, as some people keep them. */
    private val catalog = object : MetadataProvider {
        override val id = "showcase"
        override val attribution: ProviderAttribution? = null
        private val series = ProviderRef(id, MetadataKind.SHOW, "caminandes")
        private fun ref(film: Film) = ProviderRef(id, MetadataKind.MOVIE, film.key)
        private fun norm(t: String) = t.lowercase().filter(Char::isLetterOrDigit)
        private fun artwork(key: String) = listOf(RemoteArtwork(ArtworkKind.POSTER, "art://poster-$key"), RemoteArtwork(ArtworkKind.BACKDROP, "art://backdrop-$key"))
        override suspend fun search(query: MetadataQuery) = if (query.kind == MetadataKind.SHOW) {
            listOf(MetadataCandidate(series, "Caminandes", year = 2013, overview = "", popularity = 50.0)).filter { norm(query.title) == "caminandes" }
        } else {
            films.filter { norm(it.title) == norm(query.title) }.map { MetadataCandidate(ref(it), it.title, year = it.year, overview = it.overview, popularity = 50.0) }
        }
        override suspend fun findByExternalId(kind: MetadataKind, source: String, id: String): ProviderRef? = null
        override suspend fun season(ref: ProviderRef, seasonNumber: Int, language: String): SeasonMetadata? = SeasonMetadata(
            number = 1, title = "Season 1",
            episodes = listOf("llama-drama", "gran-dillama").mapIndexed { index, key ->
                val film = films.first { it.key == key }
                EpisodeMetadata(1, index + 1, film.title.substringAfter(": "), film.overview, CalendarDate(film.year, 4, 10), film.seconds / 60, "art://backdrop-$key")
            },
        ).takeIf { ref == series && seasonNumber == 1 }
        override suspend fun details(ref: ProviderRef, language: String): WorkMetadata? {
            if (ref == series) return WorkMetadata(
                ref = ref, title = "Caminandes", overview = "Koro the llama against the road, the fence, and everything else Patagonia puts in the way.", genres = listOf("Comedy", "Family"),
                releaseDate = CalendarDate(2013, 4, 10), credits = listOf(Credit("Pablo Vazquez", CreditRole.CREATOR)), artwork = artwork("gran-dillama"),
            )
            val film = films.firstOrNull { ref(it) == ref } ?: return null
            return WorkMetadata(
                ref = ref, title = film.title, overview = film.overview, genres = film.genres, runtimeMinutes = film.seconds / 60,
                releaseDate = CalendarDate(film.year, 4, 10), contentRating = null, credits = listOf(Credit(film.director, CreditRole.DIRECTOR)), artwork = artwork(film.key),
            )
        }
    }

    /** A server at home with some of the films, one of them in 4K; what it hands out can be held half-way. */
    private inner class Server : CatalogSource, DownloadableSource {
        var held: CompletableDeferred<Unit>? = null
        override val descriptor = SourceDescriptor(
            dev.reflux.core.model.StableIds.sourceId("jellyfin", "living-room"), "jellyfin", "Living Room", SourceLocality.LOCAL_NETWORK,
            setOf(SourceCapability.PROVIDES_CATALOG, SourceCapability.DOWNLOAD),
        )
        private fun entry(key: String, bytes: Long, video: VideoStream): CatalogEntry {
            val film = films.first { it.key == key }
            return CatalogEntry(
                ParsedMedia(ParsedKind.MOVIE, film.title, film.year),
                listOf(CatalogVersion("items/$key", bytes, 1, StreamInfo(Container.MATROSKA, video, listOf(AudioStream(AudioCodec.AAC, 2, "eng")), durationMs = film.seconds * 1000L))),
            )
        }
        override suspend fun availability() = Availability.AVAILABLE
        override suspend fun playbackTarget(path: String) = PlaybackTarget("server://$path")
        override suspend fun downloadTarget(path: String) = playbackTarget(path)
        override fun catalog(): Flow<CatalogEntry> = listOf(
            entry("charge", 890_000_000, VideoStream(VideoCodec.HEVC, 3840, 2160, 10, dev.reflux.core.playback.DynamicRange.HDR10)),
            entry("glass-half", 212_000_000, VideoStream(VideoCodec.H264, 1920, 1080, 8)),
            entry("gran-dillama", 164_000_000, VideoStream(VideoCodec.H264, 1920, 1080, 8)),
            entry("llama-drama", 98_000_000, VideoStream(VideoCodec.H264, 1920, 1080, 8)),
        ).asFlow()
        val transport = object : DownloadTransport {
            override suspend fun fetch(target: PlaybackTarget, offset: Long, receiver: DownloadReceiver) {
                val bytes = ByteArray(64 * 1024)
                receiver.started(0, bytes.size.toLong())
                receiver.bytes(bytes, bytes.size * 5 / 8)
                if ("gran" in target.uri) held?.await()
                receiver.bytes(bytes, bytes.size * 3 / 8)
            }
        }
    }

    /** The connectors the Add media page and a source's row name, as the shells have them. */
    private fun connector(kind: String, name: String) = object : dev.reflux.core.source.SourceConnector by HomeNetwork.server {
        override val type = kind
        override val product = name
        override fun describe(config: String) = dev.reflux.core.source.ConnectionRequest("http://media.home:8096", "sam")
    }
    private val jellyfin = connector("jellyfin", "Jellyfin")
    private val plex = connector("plex", "Plex")

    private inner class Stage(val television: Boolean, handheld: Boolean, series: Boolean) {
        val server = Server()
        val world = TestWorld(catalog = catalog)
        init {
            world.library.addSource(server, "living-room")
            world.registry.register(server)
            runBlocking {
                for (film in films) if (film.key in setOf("charge", "wing-it", "hero") || (!series && film.key == "llama-drama")) {
                    world.file("${film.title.replace(":", " -")} (${film.year})/${film.title.replace(":", " -")} (${film.year}) 1080p.mkv", 240_000_000)
                }
                if (series) listOf("Llama Drama", "Gran Dillama").forEachIndexed { index, title -> world.file("Caminandes/Season 1/Caminandes S01E0${index + 1} $title 1080p.mkv", 140_000_000) }
                world.pipeline.refresh()
            }
            for ((title, at) in listOf("Glass Half" to 70, "Hero" to 95, "Charge" to 104, "Wing It!" to 150)) {
                world.library.stopped(id(title), at * 1000L, films.first { it.title == title }.seconds * 1000L)
                world.clock += 60_000
            }
            world.library.setFavorite(id("Caminandes: Gran Dillama"), true)
            val llamas = world.library.createCollection("Llama night")
            world.library.addToCollection(llamas.id, id("Caminandes: Gran Dillama"))
            world.library.addToCollection(llamas.id, id("Caminandes: Llama Drama"))
            val short = world.library.createCollection("Friday shorts")
            for (title in listOf("Wing It!", "Charge", "Hero")) world.library.addToCollection(short.id, id(title))
            for (name in listOf("Sam", "Robin")) world.library.createProfile(name)
        }
        val offline = Offline(
            world.library, RoomyStore(FileDownloadStore(Files.createTempDirectory("reflux-site").toFile().also { it.deleteOnExit() })), server.transport,
            world.registry::resolve, { testDevice }, listOf("en"), world.registry::register, Dispatchers.Default,
        )
        val platform = FakePlatform(
            television = television, systemVolume = television || handheld, offline = offline,
            fullscreenMode = if (television) dev.reflux.ui.state.FullscreenMode.NONE else if (handheld) dev.reflux.ui.state.FullscreenMode.LANDSCAPE else dev.reflux.ui.state.FullscreenMode.WINDOW,
            connections = SourceConnections(world.library, world.registry, listOf(jellyfin, plex, HomeNetwork.share)),
            artworkFiles = File(dir, "art").listFiles().orEmpty().associateBy { "art://" + it.nameWithoutExtension },
        ).also {
            it.preparePlayer = { player ->
                player.durationMs = 238_000
                player.tracks = listOf(
                    PlayerTrack("1", TrackType.AUDIO, language = "en", channels = 6, default = true, position = 0),
                    PlayerTrack("2", TrackType.AUDIO, language = "en", channels = 2, position = 1),
                    PlayerTrack("1", TrackType.SUBTITLE, language = "en"),
                    PlayerTrack("2", TrackType.SUBTITLE, language = "es"),
                    PlayerTrack("3", TrackType.SUBTITLE, language = "de"),
                )
                player.chapters = listOf(Chapter("The checklist", 0), Chapter("Lift-off", 62_000), Chapter("Out of control", 131_000), Chapter("Landing", 196_000))
            }
        }

        fun id(title: String) = world.movie(title).item.id
    }

    private fun DesktopComposeUiTest.shoot(name: String) {
        waitForIdle()
        mainClock.advanceTimeBy(1_200)
        Thread.sleep(400) // artwork decodes off the UI thread
        waitForIdle()
        mainClock.advanceTimeBy(600)
        waitForIdle()
        val png = Image.makeFromBitmap(captureToImage().asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)!!
        File(dir, "out").apply { mkdirs() }.resolve("$name.png").writeBytes(png.bytes)
    }

    /** One page that will not come up is said at the end, and does not cost the others their pictures. */
    private val missing = mutableListOf<String>()

    private fun tour(form: String, width: Int, height: Int, density: Float, television: Boolean = false, touch: Boolean = false) {
        assumeTrue("-Preflux.showcase=<dir> renders the website's images", dir != null)
        HomeNetwork.serverUp = true
        val stage = Stage(television, touch, series = false)
        val still = Image.makeFromEncoded(art("backdrop-wing-it")!!.readBytes()).toComposeImageBitmap()
        try {
            screen(stage.world, stage.platform, width = width, height = height, density = density, picture = still) { app ->
                awaitText("Continue Watching")
                stage.server.held = CompletableDeferred()
                runOnIdle { app.start(); stage.offline.start(app.scope) }
                if (touch) runOnIdle { app.onSignal(InputSignal.Touch) } else if (!television) onRoot().performMouseInput { moveTo(Offset(width * density * .6f, 40f)) }
                fun page(name: String, words: String, close: AppState.() -> Unit = {}, open: AppState.() -> Unit) {
                    try {
                        runOnIdle { app.go(Destination.Home) }
                        waitForIdle()
                        runOnIdle { app.open() }
                        await(words) { onAllNodesWithText(words, substring = true).fetchSemanticsNodes().isNotEmpty() || saysAnywhere(words) }
                        shoot("$name-$form")
                        runOnIdle { app.close() }
                        waitForIdle()
                    } catch (e: Throwable) {
                        missing += "$name-$form: ${e.message?.take(400)}"
                        runCatching { shoot("failed-$name-$form"); runOnIdle { app.close() } }
                    }
                }
                page("home", "Continue Watching") { }
                page("movies", "Glass Half") { go(Destination.Movies) }
                page("quick-view", films[2].overview, { closeQuickView() }) { go(Destination.Movies); openQuickView(stage.id("Hero")) }
                page("collections", "Llama night") { go(Destination.Collections) }
                page("collection", "Friday shorts") { navigator.open(Destination.Collection(library.userCollections().first { it.name == "Friday shorts" }.id)) }
                for (key in listOf("charge", "wing-it", "hero", "glass-half")) {
                    val film = films.first { it.key == key }
                    page("details-$key", film.overview) { navigator.open(Destination.Details(stage.id(film.title))) }
                }
                page("versions", "Versions") { navigator.open(Destination.Details(stage.id("Charge"))) }
                try {
                    runOnIdle { app.go(Destination.Home); app.navigator.open(Destination.Details(stage.id("Charge"))) }
                    awaitText("Versions")
                    onNodeWithText("Versions").performScrollTo()
                    shoot("versions-$form")
                } catch (e: Throwable) { missing += "versions-$form: ${e.message?.take(300)}" }
                page("sources", "Living Room") { go(Destination.Sources) }
                page("add-source", "Add media") { navigator.open(Destination.AddSource) }
                page("profiles", "Robin") { go(Destination.Profiles) }
                page("settings", "Settings") { go(Destination.Settings) }
                page("home-layout", "Continue Watching") { navigator.open(Destination.HomeLayout) }
                page("search-start", "Search") { go(Destination.Search) }
                try {
                    if (onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()) {
                        onAllNodes(hasSetTextAction())[0].performTextInput("caminandes")
                        await("results") { saysAnywhere("Llama Drama") }
                        shoot("search-$form")
                    }
                } catch (e: Throwable) { missing += "search-$form: ${e.message?.take(300)}" }
                for (kind in listOf(ViewPanel.Kind.SORT, ViewPanel.Kind.FILTER)) try {
                    runOnIdle { app.go(Destination.Movies) }
                    await("the page's controls") { app.pageControls != null }
                    runOnIdle { app.pageControls!!(kind) }
                    waitForIdle()
                    shoot("${kind.name.lowercase()}-$form")
                    runOnIdle { app.closeViewPanel() }
                } catch (e: Throwable) { missing += "$kind-$form: ${e.message?.take(300)}" }
                try {
                    runBlocking {
                        with(stage.offline) {
                            enqueue(planFor(listOf(stage.id("Glass Half"))))
                            enqueue(planFor(listOf(stage.id("Caminandes: Gran Dillama"))))
                        }
                    }
                    await("one kept and one on its way", { stage.world.library.downloads().map { it.state } }) {
                        stage.world.library.downloads().let { all -> all.any { it.state == DownloadState.COMPLETED } && all.any { it.state == DownloadState.DOWNLOADING } }
                    }
                    page("downloads", "Glass Half") { go(Destination.Downloads) }
                } catch (e: Throwable) { missing += "downloads-$form: ${e.message?.take(300)}" }
                stage.server.held?.complete(Unit)
                try {
                    runOnIdle { app.go(Destination.Home); app.play(stage.id("Wing It!")) }
                    await("the player") { stage.platform.players.isNotEmpty() && app.playback != null }
                    runOnIdle { stage.platform.players.last().playTo(104_000); stage.platform.players.last().pause() }
                    shoot("player-$form")
                    for (menu in listOf(PlayerMenu.SUBTITLES, PlayerMenu.CHAPTERS, PlayerMenu.AUDIO)) {
                        runOnIdle { app.playback!!.toggleMenu(menu) }
                        waitForIdle()
                        shoot("player-${menu.name.lowercase()}-$form")
                        runOnIdle { if (app.playback?.menu == menu) app.playback!!.toggleMenu(menu) }
                    }
                } catch (e: Throwable) { missing += "player-$form: ${e.message?.take(300)}" }
            }
        } finally {
            stage.world.delete()
        }
        val shows = Stage(television, touch, series = true)
        try {
            screen(shows.world, shows.platform, width = width, height = height, density = density) { app ->
                awaitText("Continue Watching")
                if (touch) runOnIdle { app.onSignal(InputSignal.Touch) }
                runOnIdle { app.navigator.open(Destination.Details(app.library.shows().first().item.id)) }
                await("the show") { saysAnywhere("Patagonia") }
                shoot("show-$form")
            }
        } catch (e: Throwable) { missing += "show-$form: ${e.message?.take(300)}" } finally {
            shows.world.delete()
        }
        if (missing.isNotEmpty()) File(dir, "out/missing-$form.txt").writeText(missing.joinToString("\n\n"))
    }

    @Test
    fun desktop() = tour("desktop", 1440, 900, 2f)

    @Test
    fun tablet() = tour("tablet", 1164, 777, 2f, touch = true)

    @Test
    fun phone() = tour("phone", 412, 915, 2.625f, touch = true)

    @Test
    fun television() = tour("tv", 960, 540, 2f, television = true)
}
