package dev.reflux.desktop

import dev.reflux.core.metadata.MetadataCandidate
import dev.reflux.core.metadata.MetadataKind
import dev.reflux.core.metadata.MetadataProvider
import dev.reflux.core.metadata.MetadataQuery
import dev.reflux.core.metadata.ProviderRef
import dev.reflux.core.metadata.RemoteArtwork
import dev.reflux.core.metadata.SeasonMetadata
import dev.reflux.core.metadata.WorkMetadata
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.CalendarDate
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.library.MetadataRefresh
import dev.reflux.library.refreshDetails
import dev.reflux.library.setOnlineMetadata
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The first run, end to end, in the real window with the platform's real folder dialog: launch, choose a
 * folder, and arrive at a populated Home; then launch again and find everything still there.
 *
 * It opens windows, so it only runs on request: `./gradlew :desktop:app:test -Preflux.windowTests=true`.
 */
class FirstRunTest {
    private val root: Path = Files.createTempDirectory("reflux-first-run")
    private val media: Path = root.resolve("My Media")
    private val data: Path = root.resolve("data")

    private fun file(relative: String) = media.resolve(relative).also { it.parent.createDirectories() }.writeBytes(ByteArray(8))

    @Test
    fun choosingAFolderBuildsTheLibraryAndTheNextLaunchRemembersIt() {
        assumeTrue("window tests not requested", windowTestsRequested)
        file("Night Drive (2021)/Night.Drive.2021.1080p.mkv")
        file("The.Long.Road.1998.720p.BluRay.x264-GROUP.mkv")
        for (episode in 1..3) file("Harbour Lights/Season 1/Harbour.Lights.S01E0$episode.mkv")
        media.addedOneAfterAnother()

        try {
            firstLaunch()
            secondLaunch()
            launchWithoutTheFolder()
            launchWithoutTheFolderWithAFilmDescribed()
        } finally {
            root.toFile().deleteRecursively()
        }
    }

    private fun firstLaunch() {
        val environment = DesktopEnvironment(data)
        // These films are made up. Where the build carries a provider's identifier, what the internet says of their
        // names would choose what Home features (B-110).
        environment.library.setOnlineMetadata(false)
        Shell(environment).use { shell ->
            shell.awaitShown("Point Reflux at your media")
            shell.capture("first-run-window")
            assertTrue(environment.library.sources().isEmpty())

            // Closing the dialog is not an error and changes nothing.
            shell.click("Choose a folder")
            NativeDialogs.answer(FolderPicker.TITLE, folder = null)
            shell.await("the dialog to close") { !NativeDialogs.isOpen(FolderPicker.TITLE) }
            Thread.sleep(500)
            assertTrue(environment.library.sources().isEmpty())
            assertNull(shell.ui { shell.app.notice })
            assertTrue(shell.shows("Point Reflux at your media"))

            // Choosing a folder is all it takes: Reflux scans it and Home appears.
            shell.click("Choose a folder")
            NativeDialogs.answer(FolderPicker.TITLE, media)
            shell.awaitShown("Recently Added")
            val source = environment.library.sources().single()
            assertEquals("My Media", source.displayName)
            assertEquals(media.toRealPath(), Path.of(source.config).toRealPath())
            assertEquals(Destination.Home, shell.ui { shell.app.navigator.current })
            shell.await("the library to be complete") {
                environment.library.movies().map { it.item.title }.toSet() == setOf("Night Drive", "The Long Road") &&
                    environment.library.shows().map { it.item.title } == listOf("Harbour Lights")
            }
            assertFalse(shell.shows("Point Reflux at your media"))
            shell.capture("first-run-library")

            // Choosing the same folder again says so instead of adding it twice.
            shell.click("Sources")
            shell.click("Add media")
            shell.click("A folder on this device")
            NativeDialogs.answer(FolderPicker.TITLE, media)
            shell.await("the duplicate to be explained") { shell.app.notice?.contains("already in your library") == true }
            assertEquals(1, environment.library.sources().size)
        }
    }

    private fun secondLaunch() {
        val environment = DesktopEnvironment(data)
        assertEquals(listOf("My Media"), environment.library.sources().map { it.displayName })
        Shell(environment).use { shell ->
            shell.awaitShown("Recently Added")
            assertFalse(shell.shows("Choose a folder"), "a second launch does not ask again")
            assertEquals(3, environment.library.movies().size + environment.library.shows().size)
        }
    }

    /** The folder went away between launches: the library is still browsable and says what happened. */
    private fun launchWithoutTheFolder() {
        Files.move(media, root.resolve("Moved"))
        val environment = DesktopEnvironment(data)
        Shell(environment).use { shell ->
            shell.awaitShown("Recently Added")
            shell.click("Sources")
            // Sources, with Home gone from under it: Home says the same words.
            shell.awaitShown("Add media")
            shell.awaitGone("Recently Added")
            shell.awaitShown("Not connected", exact = false)
            assertEquals(3, environment.library.movies().size + environment.library.shows().size, "the library is still there")
            shell.capture("first-run-source-missing")

            // Something that cannot be played says why instead of doing nothing.
            shell.ui { shell.app.navigator.back() }
            shell.awaitHomeSaysNotConnected()
            shell.ui { shell.app.play(environment.library.movies().first().item.id) }
            shell.await("the source to be named") { shell.app.notice?.contains("My Media isn't connected") == true }
        }
    }

    /** The same, of a film that is described: what is known of it stands beside the words and does not replace them (B-110). */
    private fun launchWithoutTheFolderWithAFilmDescribed() {
        val environment = DesktopEnvironment(data)
        val film = environment.library.movies().single { it.item.title == "Night Drive" }.item.id
        assertEquals(MetadataRefresh.REFRESHED, runBlocking { environment.library.refreshDetails(film, Described, "en-US") })
        Shell(environment).use { shell ->
            // The only work with a backdrop, so the one Home features, with everything it can say of it.
            shell.awaitShown(Described.OVERVIEW)
            shell.awaitHomeSaysNotConnected("2021", "1h 22m", "★ 6.5")
        }
    }

    /**
     * Home's first work says it is not connected: one of the facts in its line, whatever else is known of the work, and
     * [alsoSaid] among them. Looked for once Sources, which says it too, has gone.
     */
    private fun Shell.awaitHomeSaysNotConnected(vararg alsoSaid: String) {
        awaitShown("Recently Added")
        awaitGone("Add media")
        await("Home to say the first work is not connected") {
            app.navigator.current == Destination.Home &&
                texts().map { it.split(FACTS) }.any { "Not connected" in it && it.containsAll(alsoSaid.toList()) }
        }
    }

    /** One film's details and a backdrop, held here: nothing is asked of the internet, and the picture is never fetched. */
    private object Described : MetadataProvider {
        const val OVERVIEW = "A driver takes one fare too many."
        override val id = "test"
        private val ref = ProviderRef(id, MetadataKind.MOVIE, "1")

        override suspend fun search(query: MetadataQuery) = listOf(MetadataCandidate(ref, "Night Drive", null, 2021, popularity = 1.0))
        override suspend fun findByExternalId(kind: MetadataKind, source: String, id: String): ProviderRef? = null
        override suspend fun season(ref: ProviderRef, seasonNumber: Int, language: String): SeasonMetadata? = null
        override suspend fun details(ref: ProviderRef, language: String) = WorkMetadata(
            ref, "Night Drive", overview = OVERVIEW, runtimeMinutes = 82, releaseDate = CalendarDate(2021, 1, 1), rating = 6.5,
            artwork = listOf(RemoteArtwork(ArtworkKind.BACKDROP, "https://reflux.invalid/backdrop.jpg")),
        )
    }

    private companion object {
        /** What stands between the facts in Home's line. */
        const val FACTS = "  ·  "
    }
}
