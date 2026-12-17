package dev.reflux.library

import dev.reflux.sources.local.LocalFolderSource
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** AC-SEARCH-02-3: a new profile with no viewing sees genres and no invented personal suggestion. */
class SearchOfferNewProfileTest {
    private val root: Path = Files.createTempDirectory("reflux-searchoffer")
    private val library = Library(testDatabase()) { 1_790_000_000_000L }
    private val source = LocalFolderSource(root)
    private val provider = FakeMetadataProvider()

    init {
        library.addSource(source, root.toString())
    }

    @AfterTest
    fun cleanUp() {
        root.toFile().deleteRecursively()
    }

    /** Six Dramas, five Thrillers and four Westerns, each film in one genre. */
    private suspend fun shelves() {
        listOf("Drama" to 6, "Thriller" to 5, "Western" to 4).forEach { (genre, count) ->
            repeat(count) { index ->
                val title = "$genre $index"
                val ref = provider.movie("$genre$index", title, 1980 + index * 3)
                provider.works[ref] = provider.works.getValue(ref).copy(genres = listOf(genre))
                root.resolve("$title (${1980 + index * 3}).mkv").also { it.parent.createDirectories(); it.writeBytes(ByteArray(8)) }
            }
        }
        library.scan(source)
        library.refreshMetadata(provider, "en-US")
    }

    private fun film(title: String) = library.movies().single { it.item.title == title }.item.id

    @Test
    fun aNewProfileSeesTheLibrarysGenresAndNoSuggestion() = runTest {
        shelves()
        // The first profile has a history that would give it suggestions.
        listOf("Western 0", "Western 1", "Thriller 0", "Thriller 1").forEach { library.setWatched(film(it), true) }
        assertTrue(library.smartReading().searchOffer().suggestions.isNotEmpty(), "the profile with a history is offered something")
        // A new profile has watched nothing: the genres are the library's, and nothing is suggested as if it were its own.
        library.switchProfile(library.createProfile("New"))
        val offer = library.smartReading().searchOffer()
        assertEquals(listOf("Drama", "Thriller", "Western"), offer.genres.map { it.name }, "the library's genres, the biggest first")
        assertEquals(listOf(6, 5, 4), offer.genres.map { it.count })
        assertEquals(emptyList(), offer.suggestions, "no personal suggestion is made up for a profile with no viewing")
    }
}
