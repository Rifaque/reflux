package dev.reflux.library

import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.db.use
import java.io.File
import java.nio.file.Path
import java.util.Properties
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A change of format that touches tables people's data is in, one statement at a time; [before] is told of each. */
private class Change(private val before: (Int) -> Unit = {}) : SqlSchema<QueryResult.Value<Unit>> {
    override val version = Beta3Library.FORMAT + 1
    override fun create(driver: SqlDriver) = error("the library is there")
    override fun migrate(driver: SqlDriver, oldVersion: Long, newVersion: Long, vararg callbacks: AfterVersion): QueryResult.Value<Unit> {
        STATEMENTS.forEachIndexed { index, sql -> before(index); driver.execute(null, sql, 0) }
        before(STATEMENTS.size)
        return QueryResult.Unit
    }

    companion object {
        val STATEMENTS = listOf(
            "CREATE TABLE kept_state AS SELECT * FROM watch_state",
            "DROP TABLE watch_state",
            "ALTER TABLE version ADD COLUMN added_later INTEGER",
            "UPDATE version SET added_later = modified_at",
            "DELETE FROM favorite",
        )
    }
}

private fun driver(file: Path) = LibraryDriver("jdbc:sqlite:$file", Properties().apply { setProperty("journal_mode", "WAL"); setProperty("busy_timeout", "5000") })

/** Changes the library's format in a process of its own, which is ended, without a word, before step `args[1]`. */
object DiesWhileChanging {
    @JvmStatic
    fun main(args: Array<String>) {
        driver(Path.of(args[0])).use { LibraryDatabase.bringUpToDate(it, Change { step -> if (step == args[1].toInt()) Runtime.getRuntime().halt(9) }) }
    }
}

/** UPD-09: the library is copied before its format changes, and an interrupted change leaves what there was. */
class LibraryBackupTest {
    private val file = Beta3Library.unpack()
    private val directory = file.parent.toFile()
    private var clock = 1_000L
    private fun backup(files: LibraryFiles = DesktopLibraryFiles, free: () -> Long = { Long.MAX_VALUE }) = LibraryBackup(file.toFile(), files, { clock++ }, free)

    @Test
    fun theCopyIsWholeNamedAndLeavesNothingElse() {
        val before = rowsOf(file)
        val made = assertNotNull(backup().beforeChangeTo(9)).file
        assertEquals("library.db.format-8-1000.backup", made.name)
        assertEquals(before, rowsOf(made.toPath()), "everything that is in the library is in its copy")
        assertEquals(setOf("library.db", made.name), directory.names())
    }

    @Test
    fun whatIsStillInTheJournalIsInTheCopy() {
        val library = driver(file)
        library.execute(null, "INSERT INTO setting(key, value) VALUES ('written', 'just now')", 0)
        val made = backup().beforeChangeTo(9)!!.file
        assertTrue(rowsOf(made.toPath()).getValue("setting").any { it["key"] == "written" })
    }

    /** SEC-01: a copy outlives signing out, so an unsealed connection from before secure storage is not in it, in any byte. */
    @Test
    fun aConnectionThatWasNeverSealedIsNotInTheCopy() {
        val secret = "a-token-nobody-may-find"
        driver(file).use { it.execute(null, "UPDATE source SET config = '{\"token\":\"$secret\"}' WHERE id = (SELECT min(id) FROM source WHERE type = 'jellyfin')", 0) }
        val before = rowsOf(file)
        val made = backup().beforeChangeTo(9)!!.file
        assertTrue(secret !in made.readText(Charsets.ISO_8859_1))
        val (was, copied) = before.getValue("source") to rowsOf(made.toPath()).getValue("source")
        assertEquals(1, copied.count { it["type"] == "jellyfin" && it["config"] == "" })
        assertEquals(was.filter { it["type"] != "jellyfin" }, copied.filter { it["type"] != "jellyfin" }, "folders keep where they are")
        assertEquals(before - "source", rowsOf(made.toPath()) - "source")
        assertEquals(before, rowsOf(file), "the library itself is not touched")
        assertEquals(setOf("library.db", made.name), directory.names())
    }

    @Test
    fun nothingIsCopiedWhereNoFormatChanges() {
        assertNull(backup().beforeChangeTo(Beta3Library.FORMAT), "it has this format")
        assertNull(backup().beforeChangeTo(Beta3Library.FORMAT - 1), "it has a newer one")
        assertNull(LibraryBackup(File(directory, "none.db"), DesktopLibraryFiles).beforeChangeTo(9), "there is no library yet")
        assertEquals(setOf("library.db"), directory.names())
    }

    @Test
    fun theLastTwoStay() {
        val made = (1..4).map { backup().beforeChangeTo(9)!!.file }
        assertEquals(made.takeLast(2).reversed(), backup().kept().map { it.file })
        assertEquals(made.last(), backup().openableBy(8))
        assertNull(backup().openableBy(7), "an older Reflux still cannot open it")
    }

    /** AC-UPD-09-3. */
    @Test
    fun withTooLittleRoomNothingStartsAndWhatIsNeededIsSaid() {
        val before = rowsOf(file)
        val refused = assertFailsWith<LibraryBackupException> { backup(free = { 5_000_000 }).beforeChangeTo(9) }
        val room = refused.reason as LibraryBackupException.Reason.NoRoom
        assertTrue(room.neededBytes > file.toFile().length() * 2)
        assertTrue("9 MB of free space, and there are 5 MB" in refused.message!! && "Nothing in your library was changed" in refused.message!!, refused.message)
        assertEquals(before, rowsOf(file))
        assertEquals(setOf("library.db"), directory.names())
    }

    /** AC-UPD-09-4. */
    @Test
    fun aDamagedCopyStopsTheChangeBeforeItBegins() {
        val before = rowsOf(file)
        val damaging = object : LibraryFiles by DesktopLibraryFiles {
            override fun settled(file: File, copying: () -> Unit) = DesktopLibraryFiles.settled(file) {
                copying()
                val part = directory.listFiles()!!.single { it.name.endsWith(".part") }
                java.io.RandomAccessFile(part, "rw").use { it.seek(part.length() / 2); it.write(ByteArray(8192) { 0x5a }) }
            }
        }
        val refused = assertFailsWith<LibraryBackupException> { backup(damaging).beforeChangeTo(9) }
        assertEquals(LibraryBackupException.Reason.Damaged, refused.reason)
        assertEquals(before, rowsOf(file))
        assertEquals(setOf("library.db"), directory.names(), "a copy that is not whole does not stay")
    }

    @Test
    fun aCopyThatCannotBeWrittenStopsItToo() {
        val failing = object : LibraryFiles by DesktopLibraryFiles {
            override fun settled(file: File, copying: () -> Unit) = throw java.io.IOException("the disk is full after all")
        }
        assertEquals(LibraryBackupException.Reason.NotWritten, assertFailsWith<LibraryBackupException> { backup(failing).beforeChangeTo(9) }.reason)
    }

    @Test
    fun aCopyCutShortIsClearedAwayTheNextTime() {
        File(directory, "library.db.format-8-1.backup.part").writeText("half")
        backup().beforeChangeTo(9)
        assertTrue(directory.names().none { it.endsWith(".part") })
    }

    /** AC-UPD-09-1: a step that fails, whichever it is. */
    @Test
    fun aChangeThatFailsAtAnyStepLeavesWhatThereWas() {
        val before = rowsOf(file)
        for (step in 0..Change.STATEMENTS.size) {
            assertFailsWith<IllegalStateException> {
                driver(file).use { LibraryDatabase.bringUpToDate(it, Change { at -> if (at == step) error("step $at") }) }
            }
            assertEquals(before, rowsOf(file), "after failing before step $step")
            assertEquals(Beta3Library.FORMAT, formatOf(file))
        }
        driver(file).use { LibraryDatabase.bringUpToDate(it, Change()) }
        assertEquals(Beta3Library.FORMAT + 1, formatOf(file), "and the next start finishes it")
    }

    /** AC-UPD-09-1: the process is ended, whenever it is, as a battery or a task manager ends it. */
    @Test
    fun aProcessThatEndsInTheMiddleLeavesWhatThereWas() {
        val before = rowsOf(file)
        for (step in 0..Change.STATEMENTS.size) {
            val child = ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-cp", System.getProperty("java.class.path"),
                DiesWhileChanging::class.java.name, file.toString(), step.toString(),
            ).redirectErrorStream(true).start()
            val said = child.inputStream.bufferedReader().readText()
            assertTrue(child.waitFor(60, TimeUnit.SECONDS))
            assertEquals(9, child.exitValue(), "it was ended before step $step, not earlier: $said")
            assertEquals(Beta3Library.FORMAT, formatOf(file))
            assertEquals(before, rowsOf(file), "after ending before step $step")
            assertEquals(Beta3Library.FORMAT, DesktopLibraryFiles.formatIfWhole(file.toFile()))
        }
    }

    @Test
    fun anOlderVersionMeetingANewerLibraryNamesTheCopy() {
        val made = backup().beforeChangeTo(LibraryDatabase.schemaVersion + 1)!!.file
        driver(file).use { it.execute(null, "PRAGMA user_version = ${LibraryDatabase.schemaVersion + 1}", 0) }
        val refused = assertFailsWith<NewerLibraryException> { LibraryDatabase.open(file) }
        assertEquals(made.toPath().toAbsolutePath(), refused.backup)
        assertTrue(made.name in refused.message!!)
    }
}
