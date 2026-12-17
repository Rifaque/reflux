package dev.reflux.library

import dev.reflux.sources.local.LocalFolderSource
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertTrue

/** AC-HOME-01-3: a library without genres shows none of the genre rows, and no row is left empty in their place. */
class HomeWithoutGenresTest {
    private val day = 86_400_000L
    private val root: Path = Files.createTempDirectory("reflux-nogenres")
    private var clock = 1_790_000_000_000L
    private val library = Library(testDatabase()) { clock }
    private val source = LocalFolderSource(root)

    init {
        library.addSource(source, root.toString())
    }

    @AfterTest
    fun cleanUp() {
        root.toFile().deleteRecursively()
    }

    @Test
    fun aLibraryWithoutGenresShowsNoGenreRowAndNoGap() = runTest {
        // Twelve films read from their names alone: no provider, so no genre.
        repeat(12) { index ->
            root.resolve("Film $index (${1980 + index}).mkv").also { it.parent.createDirectories(); it.writeBytes(ByteArray(8)); it.toFile().setLastModified(clock - index * day) }
        }
        library.scan(source)
        val home = library.home()
        assertTrue(library.movies().all { it.metadata?.genres.isNullOrEmpty() }, "the fixture has no genres")
        assertTrue(home.rows.none { it.id.startsWith("genre:") }, "no genre row: ${home.rows.map { it.id }}")
        assertTrue(home.rows.all { it.entries.isNotEmpty() }, "no empty row stands in for one: ${home.rows.map { it.id to it.entries.size }}")
        assertTrue(home.rows.isNotEmpty(), "the rest of Home is there")
    }
}
