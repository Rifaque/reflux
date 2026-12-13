package dev.reflux.android

import android.database.sqlite.SQLiteDatabase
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
