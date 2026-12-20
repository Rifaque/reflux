package dev.reflux.android

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteReadOnlyDatabaseException
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.engine.AndroidEnvironment
import dev.reflux.library.LibraryBackup
import dev.reflux.library.LibraryBackupException
import dev.reflux.library.NewerLibraryException
import dev.reflux.library.profiles
import dev.reflux.library.db.RefluxDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * UPD-09 and QA-01 with Android's own SQLite: the library the published Beta 3 wrote is copied before its format changes and
 * comes through. In a database of the test's own, never Reflux's.
 */
@RunWith(AndroidJUnit4::class)
class LibraryBackupOnDeviceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val directory = File(context.cacheDir, "library-backup-test")
    private val name = "library-backup-test.db"
    private val file: File = context.getDatabasePath(name)

    @Before
    fun beta3Library() {
        clear()
        directory.mkdirs()
        file.parentFile!!.mkdirs()
        // library.db.gz in the repository: packaging unpacks a compressed asset.
        InstrumentationRegistry.getInstrumentation().context.assets.open("library.db").use { input -> file.outputStream().use(input::copyTo) }
    }

    @After
    fun clear() {
        file.parentFile?.listFiles { candidate -> candidate.name.startsWith(name) }?.forEach { it.delete() }
        directory.deleteRecursively()
    }

    private fun copies() = file.parentFile!!.listFiles { candidate -> candidate.name.startsWith("$name.format-") }!!.map { it.name }

    private fun count(database: File, table: String): Int = SQLiteDatabase.openDatabase(database.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
        db.rawQuery("SELECT count(*) FROM $table", null).use { it.moveToFirst(); it.getInt(0) }
    }

    @Test
    fun theLibraryOfBetaThreeComesThrough() {
        val tables = listOf("item", "version", "watch_state", "favorite", "user_collection", "download", "profile", "source")
        val before = tables.associateWith { count(file, it) }
        val environment = AndroidEnvironment(context, directory, name)
        assertEquals(listOf("Alex", "Sam"), environment.library.profiles().map { it.name })
        assertEquals(before, tables.associateWith { count(file, it) })
        val copied = copies()
        if (RefluxDatabase.Schema.version > 8) {
            assertEquals("one copy and nothing beside it: $copied", 1, copied.size)
            assertEquals(before, tables.associateWith { count(File(file.parentFile, copied.single()), it) })
        } else assertTrue("$copied", copied.isEmpty())
    }

    /** B-233: Reflux ended in the middle of a write (the system does that to a television's apps) opens again, with what it had before. */
    @Test
    fun aWriteThatWasCutShortIsUndoneAndTheLibraryOpens() {
        val tables = listOf("item", "version", "watch_state", "profile", "source")
        val before = tables.associateWith { count(file, it) }
        leaveAWriteUnfinished()
        assertThrows("the library is in the state the fault needs", SQLiteReadOnlyDatabaseException::class.java) {
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { it.version }
        }
        val environment = AndroidEnvironment(context, directory, name)
        assertEquals(listOf("Alex", "Sam"), environment.library.profiles().map { it.name })
        assertEquals(before, tables.associateWith { count(file, it) })
    }

    /** The library as a process that was ended while writing leaves it: some of the write in the file, and the journal to undo it with. */
    private fun leaveAWriteUnfinished() {
        val writing = File(directory, "writing.db").also { file.copyTo(it, overwrite = true) }
        val journal = File(writing.path + "-journal")
        SQLiteDatabase.openDatabase(writing.path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
            db.rawQuery("PRAGMA journal_mode=DELETE", null).use { it.moveToFirst() }
            db.rawQuery("PRAGMA cache_size=5", null).use { it.moveToFirst() }
            db.beginTransaction()
            try {
                db.execSQL("DELETE FROM watch_state")
                // More than the cache holds, so that the file itself is written before the end.
                db.execSQL("CREATE TABLE filler AS WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i + 1 FROM n WHERE i < 500) SELECT randomblob(2000) AS b FROM n")
                writing.copyTo(file, overwrite = true)
                journal.copyTo(File(file.path + "-journal"), overwrite = true)
            } finally {
                db.endTransaction()
            }
        }
    }

    @Test
    fun aCopyIsMadeCheckedAndAlone() {
        // The format after this one: a copy is asked for whatever this build's own format is.
        val made = LibraryBackup(file, dev.reflux.android.engine.AndroidLibraryFiles).beforeChangeTo(9)!!
        assertEquals(listOf(made.file.name), copies())
        assertEquals(count(file, "item"), count(made.file, "item"))
    }

    @Test
    fun withoutRoomItIsNotTouched() {
        val refused = assertThrows(LibraryBackupException::class.java) { LibraryBackup(file, dev.reflux.android.engine.AndroidLibraryFiles, free = { 1L }).beforeChangeTo(9) }
        assertTrue(refused.reason is LibraryBackupException.Reason.NoRoom)
        assertTrue(copies().isEmpty())
    }

    @Test
    fun aNewerLibraryIsRefused() {
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { it.version = 99 }
        assertThrows(NewerLibraryException::class.java) { AndroidEnvironment(context, directory, name) }
    }
}
