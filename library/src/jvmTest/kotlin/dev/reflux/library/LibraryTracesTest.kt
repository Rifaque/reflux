package dev.reflux.library

import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val TOKEN = "made-up-token-7f3a9c51d2e8b046"

/** Cleans the library `args[0]` in a process of its own, which is ended without a word at the point `args[1]`. */
object DiesWhileCleaning {
    @JvmStatic
    fun main(args: Array<String>) {
        val library = File(args[0])
        val (point, delay) = args[1].split(':').let { it[0] to it[1].toLong() }
        fun die() = Runtime.getRuntime().halt(9)
        fun dieLater() = thread(isDaemon = true) { Thread.sleep(delay); die() }
        val files = object : LibraryFiles by DesktopLibraryFiles {
            override fun settled(file: File, copying: () -> Unit) = DesktopLibraryFiles.settled(file) { copying(); if (point == "copied") die() }
            override fun compact(file: File) {
                val here = if (file == library) "library" else "copy"
                if (point == "before-$here") die()
                if (point == here) dieLater()
                DesktopLibraryFiles.compact(file)
                if (point == "after-$here") die()
            }
        }
        LibraryTraces(library, files).erase()
    }
}

/** B-302: what was deleted from the library before the drivers overwrote it is taken out of the files, and nothing else is. */
class LibraryTracesTest {
    private val file = Beta3Library.unpack().also(::leaveTraces)
    private val library = file.toFile()
    private val directory = library.parentFile
    private val said = mutableListOf<String>()
    private var clock = 1_000L
    private fun traces(files: LibraryFiles = DesktopLibraryFiles, free: () -> Long = { Long.MAX_VALUE }) = LibraryTraces(library, files, { said += it }, { clock++ }, free)
    private fun holding(where: File = directory) = where.listFiles()!!.filter { TOKEN in it.readText(Charsets.ISO_8859_1) }.map { it.name }.toSet()

    /** A token written and deleted as an earlier version did: in the file, in no row. */
    private fun leaveTraces(file: Path) {
        DriverManager.getConnection("jdbc:sqlite:$file").use { db ->
            db.createStatement().use { sql ->
                sql.execute("CREATE TABLE left_over(id INTEGER PRIMARY KEY, config TEXT)")
                repeat(400) { sql.execute("INSERT INTO left_over VALUES($it, 'token=$TOKEN ${"x".repeat(500)}')") }
                sql.execute("DROP TABLE left_over")
            }
        }
        assertTrue(TOKEN in file.toFile().readText(Charsets.ISO_8859_1), "the fault")
    }

    @Test
    fun nothingDeletedIsLeftAndEveryRowIs() {
        val before = rowsOf(file)
        assertEquals(LibraryTraces.Outcome.ERASED, traces().erase())
        assertEquals(before, rowsOf(file))
        assertEquals(emptySet(), holding())
        assertEquals(setOf("library.db"), directory.names(), "and no copy stays")
        assertTrue(said.isEmpty(), "$said")
    }

    @Test
    fun theCopiesFromBeforeAnUpdateAreCleanedTooAndKeepWhatTheyHold() {
        val copy = LibraryBackup(library, DesktopLibraryFiles, { 5L }, { Long.MAX_VALUE }).beforeChangeTo(9)!!.file
        // As the version before made it: nothing was unsealed, so the copy was not rewritten.
        val before = rowsOf(copy.toPath())
        assertEquals(setOf("library.db", copy.name), holding())
        assertEquals(LibraryTraces.Outcome.ERASED, traces().erase())
        assertEquals(emptySet(), holding())
        assertEquals(before, rowsOf(copy.toPath()))
        assertEquals(setOf("library.db", copy.name), directory.names())
    }

    @Test
    fun aDamagedCopyFromBeforeAnUpdateIsLeftAndDoesNotStopTheRest() {
        val copy = File(directory, "library.db.format-7-5.backup").apply { writeText("no library") }
        assertEquals(LibraryTraces.Outcome.ERASED, traces().erase(), "$said")
        assertEquals("no library", copy.readText())
        assertTrue(said.single().contains("is damaged, and was left"))
    }

    @Test
    fun theJournalsAreEmptiedAndAnOldKindOfJournalGoes() {
        File("$library-journal").writeBytes(ByteArray(512) + "token=$TOKEN".toByteArray())
        DriverManager.getConnection("jdbc:sqlite:$library").use { db ->
            db.createStatement().use { sql ->
                sql.executeQuery("PRAGMA journal_mode=WAL").close()
                sql.execute("INSERT INTO setting(key, value) VALUES ('t', 'token=$TOKEN')")
                sql.execute("DELETE FROM setting WHERE key = 't'")
                assertTrue("library.db-wal" in holding(), "the write-ahead log has it")
                // Open meanwhile, as the library is: the log is there to be emptied, not deleted with the last connection.
                assertEquals(LibraryTraces.Outcome.ERASED, traces().erase())
                assertEquals(0L, File("$library-wal").length())
                assertEquals(emptySet(), holding())
            }
        }
        assertFalse(File("$library-journal").exists())
    }

    @Test
    fun withTooLittleRoomNothingIsBegunAndItIsTriedAgain() {
        val before = library.readBytes()
        val open = Library(LibraryDatabase.open(file)) { 0L }
        repeat(5) { open.eraseTraces(traces(free = { 5_000_000 }), moved = false) { said += it } }
        assertNull(open.setting("traces.erased"))
        assertTrue(said.size == 5 && said.all { "MB of free space" in it }, "$said")
        assertTrue(before.isNotEmpty() && "library.db" in holding())
        open.eraseTraces(traces(), moved = false)
        assertEquals("1", open.setting("traces.erased"))
        assertEquals(emptySet(), holding())
    }

    @Test
    fun aCleaningThatFailsLeavesTheLibraryAsItWasAndIsTriedThreeTimes() {
        val open = Library(LibraryDatabase.open(file)) { 0L }
        val before = rowsOf(file) - "setting"
        var asked = 0
        val full = object : LibraryFiles by DesktopLibraryFiles {
            override fun compact(file: File) = if (file == library) { asked++; throw IOException("database or disk is full: $file") } else DesktopLibraryFiles.compact(file)
        }
        repeat(5) { open.eraseTraces(traces(full), moved = false) { said += it } }
        assertEquals(3, asked, "a device on which it always fails is left alone")
        assertEquals(before, rowsOf(file) - "setting")
        assertTrue(directory.names().none { ".cleaning" in it }, "${directory.names()}")
        assertTrue(said.none { directory.name in it || TOKEN in it }, "the log names no path and no token: $said")
        open.eraseTraces(traces(), moved = true)
        assertEquals(emptySet(), holding(), "a connection moved later has it done again")
    }

    @Test
    fun itIsDoneOnce() {
        val open = Library(LibraryDatabase.open(file)) { 0L }
        var times = 0
        val counting = object : LibraryFiles by DesktopLibraryFiles {
            override fun compact(file: File) { if (file == library) times++; DesktopLibraryFiles.compact(file) }
        }
        repeat(3) { open.eraseTraces(traces(counting), moved = false) }
        assertEquals(1, times)
    }

    /** What the drivers do from now on: a row replaced or deleted leaves nothing. */
    @Test
    fun theLibrarysOwnDriverOverwritesWhatItDeletes() {
        traces().erase()
        val open = Library(LibraryDatabase.open(file)) { 0L }
        repeat(40) { open.setSetting("k$it", "token=$TOKEN-$it") }
        repeat(40) { if (it % 2 == 0) open.setSetting("k$it", "x") else open.setSetting("k$it", null) }
        traces().settle()
        assertEquals(emptySet(), holding())
    }

    /** The process is ended, whenever it is: the next start has the whole library, no rest of the cleaning, and can finish it. */
    @Test
    fun aProcessThatEndsInTheMiddleLosesNothing() {
        // Large enough that rewriting it takes a while.
        DriverManager.getConnection("jdbc:sqlite:$library").use { db ->
            db.createStatement().use { it.execute("CREATE TABLE filler AS WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i + 1 FROM n WHERE i < 12000) SELECT i, hex(randomblob(1500)) AS b FROM n") }
        }
        val before = rowsOf(file) - "filler"
        val points = listOf("copied:0", "copy:40", "before-library:0", "after-library:0") + listOf(5, 30, 60, 90, 130, 180, 250).map { "library:$it" }
        val children = points.map { point ->
            val at = Files.createTempDirectory("reflux-dies").resolve("library.db").also { Files.copy(file, it) }
            Triple(
                point, at,
                ProcessBuilder(
                    Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-Xmx128m", "-cp", System.getProperty("java.class.path"),
                    DiesWhileCleaning::class.java.name, at.toString(), point,
                ).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start(),
            )
        }
        var ended = 0
        for ((point, at, child) in children) {
            assertTrue(child.waitFor(60, TimeUnit.SECONDS), point)
            if (child.exitValue() == 9) ended++ else assertEquals(0, child.exitValue(), point)
            val again = LibraryTraces(at.toFile(), DesktopLibraryFiles, { said += it })
            again.recover()
            assertFalse(DesktopLibraryFiles.damaged(at.toFile()), point)
            assertEquals(before, rowsOf(at) - "filler", point)
            assertEquals(setOf("library.db"), at.parent.toFile().names(), point)
            assertEquals(LibraryTraces.Outcome.ERASED, again.erase(), point)
            assertEquals(emptySet(), holding(at.parent.toFile()), point)
            at.parent.toFile().deleteRecursively()
        }
        assertTrue(ended >= 6, "most were ended in the middle: $ended of ${points.size}")
        assertTrue(said.isEmpty(), "the copy was never needed: $said")
    }

    @Test
    fun whereTheLibraryIsDamagedTheCopyTakesItsPlaceAndTheDamagedOneStays() {
        val copy = File(directory, "library.db.cleaning").also { library.copyTo(it) }
        val before = rowsOf(file)
        java.io.RandomAccessFile(library, "rw").use { it.write(ByteArray(4096) { 0x5a }) }
        traces().recover()
        assertEquals(before, rowsOf(file))
        assertFalse(copy.exists())
        assertTrue("library.db.damaged-1000" in directory.names(), "${directory.names()}")
        assertTrue(said.single().contains("took its place"))
    }

    @Test
    fun aLibraryCutDownToNothingIsPutBackToo() {
        val before = rowsOf(file)
        library.copyTo(File(directory, "library.db.cleaning"))
        library.writeText("cut")
        traces().recover()
        assertEquals(before, rowsOf(file))
    }

    @Test
    fun aLibraryThatIsNotThereIsPutBackAndAWholeOneIsLeftAlone() {
        val before = rowsOf(file)
        assertTrue(library.renameTo(File(directory, "library.db.cleaning")))
        traces().recover()
        assertEquals(before, rowsOf(file))
        File(directory, "library.db.cleaning").writeText("an older copy")
        File(directory, "library.db.cleaning-7.part").writeText("half")
        traces().recover()
        assertEquals(before, rowsOf(file))
        assertEquals(setOf("library.db"), directory.names())
    }

    @Test
    fun aLibraryThatCannotBeCheckedNowIsNotTakenForADamagedOne() {
        val copy = File(directory, "library.db.cleaning").also { library.copyTo(it) }
        val before = library.readBytes()
        traces(object : LibraryFiles by DesktopLibraryFiles {
            override fun damaged(file: File): Boolean = throw IOException("in use")
        }).recover()
        assertTrue(before.contentEquals(library.readBytes()) && copy.exists())
    }
}
