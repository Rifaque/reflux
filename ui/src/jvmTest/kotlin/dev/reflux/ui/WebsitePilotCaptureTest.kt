package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import dev.reflux.core.metadata.Credit
import dev.reflux.core.metadata.CreditRole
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
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.library.DownloadReceiver
import dev.reflux.library.DownloadTransport
import dev.reflux.library.FileDownloadStore
import dev.reflux.library.Offline
import dev.reflux.ui.state.Destination
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.Assume.assumeTrue

/**
 * The website pilot's product images: the real experience layer, rendered offscreen over a library of the Blender
 * Foundation's open films with their own artwork. Runs only when asked:
 *
 *     ./gradlew :ui:jvmTest --tests '*WebsitePilotCaptureTest*' -Preflux.showcase=<dir>
 *
 * with the artwork in `<dir>/art` (website/pilot/media/manifest.json names each file, its source and its license);
 * writes PNGs to `<dir>/out`.
 */
@OptIn(ExperimentalTestApi::class)
class WebsitePilotCaptureTest {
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

    /** The films as a catalog: each has its own description, credits, and the artwork in `<dir>/art`. */
    private val catalog = object : MetadataProvider {
        override val id = "showcase"
        override val attribution: ProviderAttribution? = null
        private fun ref(film: Film) = ProviderRef(id, MetadataKind.MOVIE, film.key)
        private fun norm(t: String) = t.lowercase().filter(Char::isLetterOrDigit)
        override suspend fun search(query: MetadataQuery) = films.filter { norm(it.title) == norm(query.title) }
            .map { MetadataCandidate(ref(it), it.title, year = it.year, overview = it.overview, popularity = 50.0) }
        override suspend fun findByExternalId(kind: MetadataKind, source: String, id: String): ProviderRef? = null
        override suspend fun season(ref: ProviderRef, seasonNumber: Int, language: String): SeasonMetadata? = null
        override suspend fun details(ref: ProviderRef, language: String): WorkMetadata? {
            val film = films.firstOrNull { ref(it) == ref } ?: return null
            return WorkMetadata(
                ref = ref, title = film.title, overview = film.overview, genres = film.genres, runtimeMinutes = film.seconds / 60,
                releaseDate = CalendarDate(film.year, 4, 10), contentRating = null,
                credits = listOf(Credit(film.director, CreditRole.DIRECTOR)),
                artwork = listOfNotNull(
                    RemoteArtwork(ArtworkKind.POSTER, "art://poster-${film.key}").takeIf { art("poster-${film.key}") != null },
                    RemoteArtwork(ArtworkKind.BACKDROP, "art://backdrop-${film.key}").takeIf { art("backdrop-${film.key}") != null },
                ),
            )
        }
    }

    private fun art(name: String): File? = File(dir, "art").listFiles()?.firstOrNull { it.nameWithoutExtension == name }

    private val worlds = mutableListOf<TestWorld>()

    @org.junit.After
    fun deleteWorlds() = worlds.forEach { it.delete() }

    /** The library, with [latest] the film watched last: Home opens on it, and Continue Watching begins with it. */
    private fun world(latest: String = "Charge") = TestWorld(catalog = catalog).also { world ->
        worlds += world
        runBlocking {
            for (film in films) world.file("${film.title.replace(":", " -")} (${film.year})/${film.title.replace(":", " -")} (${film.year}) 1080p.mkv", 240_000_000)
            world.file("Charge (2022)/Charge (2022) 2160p HDR x265.mkv", 890_000_000)
            world.pipeline.refresh()
        }
        val id = { title: String -> world.movie(title).item.id }
        for ((title, at) in listOf("Glass Half" to 70, "Hero" to 95, "Wing It!" to 150, "Charge" to 104).sortedBy { it.first == latest }) {
            val film = films.first { it.title == title }
            world.library.stopped(id(title), at * 1000L, film.seconds * 1000L)
            world.clock += 60_000
        }
        world.library.setFavorite(id("Caminandes: Gran Dillama"), true)
    }

    /** A device that can keep copies, as every shell can, so that the menu lists Downloads. */
    private fun platform(world: TestWorld, television: Boolean, ground: String? = null, film: String = "charge") = FakePlatform(
        television = television,
        artworkFiles = File(dir, "art").listFiles().orEmpty().associateBy { "art://" + it.nameWithoutExtension }
            .let { files -> ground?.let { files + ("art://backdrop-$film" to File(dir, "grounds/$it.png")) } ?: files },
        offline = Offline(
            world.library, RoomyStore(FileDownloadStore(Files.createTempDirectory("reflux-pilot").toFile().also { it.deleteOnExit() })),
            object : DownloadTransport {
                override suspend fun fetch(target: PlaybackTarget, offset: Long, receiver: DownloadReceiver) = Unit
            },
            world.registry::resolve, { testDevice }, listOf("en"), world.registry::register, Dispatchers.Default,
        ),
    )

    private fun DesktopComposeUiTest.shoot(name: String) {
        waitForIdle()
        Thread.sleep(400) // artwork decodes off the UI thread
        waitForIdle()
        val png = Image.makeFromBitmap(captureToImage().asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)!!
        File(dir, "out").apply { mkdirs() }.resolve("$name.png").writeBytes(png.bytes)
    }

    private fun home(name: String, width: Int, height: Int, density: Float, television: Boolean = false, details: Boolean = false) {
        assumeTrue("showcase", dir != null)
        val world = world()
        screen(world, platform(world, television), width = width, height = height, density = density) { app ->
            awaitText("Continue Watching")
            shoot("home-charge-$name")
            for (key in listOf("wing-it", "gran-dillama")) {
                val film = films.first { it.key == key }
                var turns = 0
                while (onAllNodesWithText(film.overview).fetchSemanticsNodes().isEmpty() && turns++ < films.size) {
                    onNodeWithContentDescription("Next suggestion").performClick()
                    mainClock.advanceTimeBy(1_500)
                    waitForIdle()
                }
                awaitText(film.overview)
                onRoot().performMouseInput { moveTo(Offset(width * density * .6f, 60f)) } // off the arrow it pressed
                shoot("home-$key-$name")
            }
            if (details) for (key in listOf("charge", "wing-it", "gran-dillama")) {
                val film = films.first { it.key == key }
                app.navigator.open(Destination.Details(app.library.movies().first { it.item.title == film.title }.item.id))
                awaitText(film.overview)
                shoot("details-$key-$name")
            }
        }
    }

    /**
     * The same Home with a plain black and a plain white picture in the film's place. Against the real one they give each
     * part of the screen its own transparency, for the exploded view (website/pilot/explode/build.py).
     */
    private fun overGround(ground: String) {
        assumeTrue("showcase", dir != null)
        val world = world()
        screen(world, platform(world, television = false, ground), width = 1440, height = 900, density = 2f) {
            awaitText("Continue Watching")
            shoot("home-$ground-desktop")
        }
    }

    @Test
    fun overBlack() = overGround("black")

    @Test
    fun overWhite() = overGround("white")

    /** Wing It! watched last: the real Home, then over plain black and plain white. */
    private fun wingIt(ground: String?) {
        assumeTrue("showcase", dir != null)
        val world = world(latest = "Wing It!")
        screen(world, platform(world, television = false, ground, film = "wing-it"), width = 1440, height = 900, density = 2f) {
            awaitText("Continue Watching")
            shoot("home-${ground ?: "wing-it"}-desktop")
        }
    }

    @Test
    fun wingItLatest() = wingIt(null)

    @Test
    fun wingItOverBlack() = wingIt("black")

    @Test
    fun wingItOverWhite() = wingIt("white")

    @Test
    fun desktop() = home("desktop", 1440, 900, 2f, details = true)

    @Test
    fun television() = home("tv", 960, 540, 2f, television = true, details = true)

    @Test
    fun phone() = home("phone", 412, 915, 2.5f, details = true)
}
