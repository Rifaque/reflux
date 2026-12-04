package dev.reflux.cli

import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.library.ConfigSeal
import dev.reflux.library.NewerLibraryException
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The developer CLI's public behaviour (A-10): what each command prints, where, and the exit code a script sees. It runs the
 * real engine on a library in a temporary directory; nothing reaches the network (no source is a server, and no Trakt ID is
 * given to these environments).
 */
class CliTest {
    private val home: Path = Files.createTempDirectory("reflux-cli")
    private var opened = 0

    private fun environment(): DesktopEnvironment {
        opened++
        return DesktopEnvironment(home.resolve("data").also(Files::createDirectories), sealFor = { _, _ -> ConfigSeal.None })
    }

    /**
     * One run: its exit code, standard output and standard error. The engine writes its own diagnostics to standard error as
     * well (a line with a time stamp, such as the display it found), so a command's message is its last line there.
     */
    private data class Outcome(val code: Int, val out: String, val err: String) {
        val message: String get() = err.lines().map { it.trim() }.lastOrNull { it.isNotEmpty() }.orEmpty()
    }

    private fun cli(vararg args: String, environment: () -> DesktopEnvironment = ::environment): Outcome {
        val out = ByteArrayOutputStream()
        val err = ByteArrayOutputStream()
        val (stdout, stderr) = System.out to System.err
        System.setOut(PrintStream(out, true, Charsets.UTF_8))
        System.setErr(PrintStream(err, true, Charsets.UTF_8))
        val code = try {
            run(arrayOf(*args), environment)
        } finally {
            System.setOut(stdout)
            System.setErr(stderr)
        }
        return Outcome(code, out.toString(Charsets.UTF_8), err.toString(Charsets.UTF_8))
    }

    @AfterTest
    fun cleanUp() {
        home.toFile().deleteRecursively()
    }

    @Test
    fun withoutACommandOrWithHelpItPrintsTheUsageAndSucceedsWithoutOpeningTheLibrary() {
        for (args in listOf(arrayOf(), arrayOf("help"), arrayOf("--help"), arrayOf("-h"))) {
            val outcome = cli(*args)
            assertEquals(0, outcome.code, args.joinToString())
            assertTrue(outcome.out.contains("Usage: reflux <command> [arguments]"), outcome.out)
            for (command in COMMANDS) assertTrue(outcome.out.contains("  $command"), "the usage lists $command")
            assertEquals("", outcome.err)
        }
        assertEquals(0, opened, "no library is opened, or created, to print help")
    }

    @Test
    fun anUnknownCommandFailsOnStandardErrorWithoutOpeningTheLibrary() {
        val outcome = cli("frobnicate", "x")
        assertEquals(1, outcome.code)
        assertTrue(outcome.err.startsWith("Unknown command 'frobnicate'."), outcome.err)
        assertTrue(outcome.err.contains("Usage: reflux"), "the usage follows")
        assertEquals("", outcome.out)
        assertEquals(0, opened)
    }

    @Test
    fun aLibraryFromANewerReflux_isAFailure() {
        val outcome = cli("library", environment = { throw NewerLibraryException(home.resolve("library.db"), 99, 1) })
        assertEquals(1, outcome.code, "a script can tell it did not work")
        assertTrue(outcome.err.contains("created by a newer version of Reflux"), outcome.err)
    }

    @Test
    fun missingArgumentsAreUsageErrors() {
        val cases = mapOf(
            arrayOf("add") to "Usage: reflux add <folder> [name]",
            arrayOf("jellyfin", "http://server") to "Usage: reflux jellyfin <server> <user>",
            arrayOf("webdav") to "Usage: reflux webdav <url> [user]",
            arrayOf("smb") to "Usage: reflux smb <host[:port]/share[/folder]> [user]",
            arrayOf("search") to "Usage: reflux search <query>",
        )
        for ((args, message) in cases) {
            val outcome = cli(*args)
            assertEquals(1, outcome.code, args.joinToString())
            assertEquals(message, outcome.message, args.joinToString())
        }
    }

    @Test
    fun anEmptyLibraryIsListedAsSuch() {
        val sources = cli("sources")
        assertEquals(0, sources.code)
        assertTrue(sources.out.contains("No sources yet. Add one with: reflux add <folder>"), sources.out)
        val library = cli("library")
        assertEquals(0, library.code)
        assertTrue(library.out.contains("Movies (0)") && library.out.contains("Shows (0)"), library.out)
        val search = cli("search", "anything", "at", "all")
        assertEquals(0, search.code)
        assertTrue(search.out.contains("Nothing found."), search.out)
        val info = cli("info", "nothing", "here")
        assertEquals(1, info.code)
        assertEquals("Nothing matches \"nothing here\".", info.message)
        val play = cli("play", "nothing", "--from-start")
        assertEquals(1, play.code)
        assertEquals("Nothing matches \"nothing\".", play.message, "the flag is not part of the query")
    }

    @Test
    fun addingAFolderScansItAndItsFilmIsThenListedFoundAndDiagnosed() {
        val media = home.resolve("media").also(Files::createDirectories)
        Files.write(media.resolve("Zzqx Test Film (1999).mkv"), ByteArray(2048))
        val added = cli("add", media.toString(), "Films")
        assertEquals(0, added.code, added.err)
        assertTrue(added.out.contains("Added Films"), added.out)
        assertTrue(added.out.contains("1 added"), "the scan's report: ${added.out}")
        assertTrue(Files.exists(media.resolve("Zzqx Test Film (1999).mkv")), "the file is never touched")

        val sources = cli("sources")
        assertTrue(sources.out.lines().any { it.startsWith("Films  [") }, sources.out)
        val library = cli("library")
        assertTrue(library.out.contains("Movies (1)"), library.out)
        assertTrue(library.out.contains("Zzqx Test Film (1999)"), library.out)
        val search = cli("search", "zzqx")
        assertEquals(0, search.code)
        assertTrue(search.out.contains("Zzqx Test Film (1999)"), search.out)

        // The same folder again: already covered, not added twice.
        val again = cli("add", media.toString())
        assertEquals(0, again.code)
        assertTrue(again.out.contains("Already in the library"), again.out)

        val doctor = cli("doctor")
        assertEquals(0, doctor.code)
        assertTrue(doctor.out.contains("Offline sources (0)"), doctor.out)
    }

    @Test
    fun addingSomethingThatIsNotAFolderFails() {
        val file = home.resolve("a file.txt").also { Files.writeString(it, "x") }
        val outcome = cli("add", file.toString())
        assertEquals(1, outcome.code)
        assertTrue(outcome.message.startsWith("Not a folder: "), outcome.err)
        assertFalse(cli("sources").out.contains("a file"), "nothing was added")
    }
}
