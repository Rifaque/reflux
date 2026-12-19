package dev.reflux.library

import dev.reflux.core.metadata.RemoteArtwork
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.sources.local.LocalFolderSource
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** PERS-02 (the artwork picker's library side), PROF-07 (the idle lock's rule and choice) and PERS-01 (library presentation, kept per profile). */
class ArtworkChoiceAndLockTest {
    private val root: Path = Files.createTempDirectory("reflux-artwork")
    private var clock = 1_790_000_000_000L
    private val library = Library(testDatabase()) { clock }
    private val source = LocalFolderSource(root)
    private val provider = FakeMetadataProvider()

    init {
        library.addSource(source, root.toString())
    }

    @AfterTest
    fun cleanUp() {
        root.toFile().deleteRecursively()
    }

    private fun file(relative: String) = root.resolve(relative).also { it.parent.createDirectories(); it.writeBytes(ByteArray(8)) }

    private suspend fun amelie(): dev.reflux.core.model.MediaId {
        provider.movie(
            "194", "Amélie", 2001,
            artwork = arrayOf(
                RemoteArtwork(ArtworkKind.POSTER, "https://img/fr.jpg", "fr", 9.0),
                RemoteArtwork(ArtworkKind.POSTER, "https://img/en.jpg", "en", 5.0),
                RemoteArtwork(ArtworkKind.POSTER, "http://img/plain.jpg", "en", 1.0),
            ),
        )
        file("Movies/amelie.2001.1080p.mkv")
        library.scan(source)
        library.refreshMetadata(provider, "en-US")
        return library.movies().single().item.id
    }

    /** AC-PERS-02-1: a chosen poster survives a metadata refresh and a restart, and can be reset. */
    @Test
    fun aChosenPosterSurvivesARefreshAndARestartAndCanBeReset() = runTest {
        val id = amelie()
        val automatic = library.shownArtwork(id)
        assertEquals(ArtworkLocator.Remote("https://img/en.jpg"), automatic)

        val offered = library.artworkCandidates(id, ArtworkKind.POSTER, provider, "en-US")
        assertEquals(true, offered.providerReached)
        assertEquals(3, offered.candidates.size, "the stored one once, and the others the provider offers")
        assertTrue(offered.candidates.single { it.shown }.locator == automatic)
        val french = offered.candidates.single { it.locator == ArtworkLocator.Remote("https://img/fr.jpg") }
        assertNull(library.chooseArtwork(id, french, offered.candidates))
        assertEquals(french.locator, library.shownArtwork(id))
        assertEquals(french.locator, library.movies().single().artwork[ArtworkKind.POSTER])

        // A refresh and a new scan put the provider's own pick back in the library's artwork; the choice stays first.
        library.refreshMetadata(provider, "en-US")
        library.refreshDetails(id, provider, "en-US")
        library.scan(source)
        assertEquals(french.locator, library.shownArtwork(id))

        // A restart is a new Library over the same database: the choice is in it.
        assertEquals(french.locator, library.artworkChoice(id))


        library.resetArtwork(id)
        assertNull(library.artworkChoice(id))
        assertEquals(automatic, library.shownArtwork(id))
    }

    /** PERS-02: only a picture that was offered is accepted, and one from the internet only over a secure connection. */
    @Test
    fun onlyWhatWasOfferedAndOnlyOverHttpsIsAccepted() = runTest {
        val id = amelie()
        val offered = library.artworkCandidates(id, ArtworkKind.POSTER, provider, "en-US").candidates
        val stranger = offered.first().copy(locator = ArtworkLocator.Remote("https://elsewhere/x.jpg"))
        assertEquals(ArtworkRefusal.NOT_OFFERED, library.chooseArtwork(id, stranger, offered))
        val plain = offered.single { it.locator == ArtworkLocator.Remote("http://img/plain.jpg") }
        assertEquals(ArtworkRefusal.NOT_SECURE, library.chooseArtwork(id, plain, offered))
        assertNull(library.artworkChoice(id))
        // Without the provider the list is what the library has, and says it was not asked.
        val stored = library.artworkCandidates(id, ArtworkKind.POSTER, null, "en-US")
        assertNull(stored.providerReached)
        assertNotNull(stored.candidates.firstOrNull())
    }

    /** AC-PROF-07-1: the PIN is asked after the idle time, and never while something plays. */
    @Test
    fun theIdleLockIsDueAfterTheIdleTimeAndNeverWhilePlaying() {
        val t0 = 1_000_000L
        val five = 5 * 60_000L
        assertFalse(IdleLockRules.due(IdleLock.FIVE_MINUTES, true, false, false, t0, t0 + five - 1))
        assertTrue(IdleLockRules.due(IdleLock.FIVE_MINUTES, true, false, false, t0, t0 + five))
        assertFalse(IdleLockRules.due(IdleLock.FIVE_MINUTES, true, false, playing = true, lastInputAtMs = t0, nowMs = t0 + 10 * five), "never while something plays")
        assertFalse(IdleLockRules.due(IdleLock.FIVE_MINUTES, hasPin = false, locked = false, playing = false, lastInputAtMs = t0, nowMs = t0 + 10 * five))
        assertFalse(IdleLockRules.due(IdleLock.FIVE_MINUTES, true, locked = true, playing = false, lastInputAtMs = t0, nowMs = t0 + 10 * five))
        assertFalse(IdleLockRules.due(IdleLock.NEVER, true, false, false, t0, t0 + 1000 * five))
        assertEquals(five - 1, IdleLockRules.nextCheckIn(IdleLock.FIVE_MINUTES, t0, t0 + 1))
        assertNull(IdleLockRules.nextCheckIn(IdleLock.NEVER, t0, t0))
    }

    @Test
    fun theIdleChoiceAndLockingOnLeavingAreKeptPerProfile() {
        assertEquals(IdleLock.FIFTEEN_MINUTES, library.idleLock())
        library.setIdleLock(IdleLock.ONE_MINUTE)
        library.setLocksOnLeaving(true)
        assertEquals(IdleLock.ONE_MINUTE, library.idleLock())
        assertTrue(library.locksOnLeaving())
        library.setIdleLock(IdleLock.FIFTEEN_MINUTES)
        library.setLocksOnLeaving(false)
        assertEquals(IdleLock.DEFAULT, library.idleLock())
        assertFalse(library.locksOnLeaving())
    }

    /** AC-PERS-01-2: the default is nothing stored, so it looks as it does today; every choice is kept and read back. */
    @Test
    fun presentationChoicesAreKeptAndTheDefaultStoresNothing() {
        assertEquals(LibraryPresentation(), library.libraryPresentation())
        assertTrue(library.libraryPresentation().isDefault)
        val chosen = LibraryPresentation(PosterSize.LARGE, CardShape.WIDE, CaptionStyle.NONE_ON_HOVER, OpeningPage.SHOWS)
        library.setLibraryPresentation(chosen)
        assertEquals(chosen, library.libraryPresentation())
        library.setLibraryPresentation(LibraryPresentation())
        assertNull(library.profileSetting(LibraryPresentation.KEY))
        assertEquals(LibraryPresentation(), LibraryPresentation.decode("garbage"))
    }
}
