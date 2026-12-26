package dev.reflux.android

import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.engine.AndroidEnvironment
import dev.reflux.android.engine.AndroidLibraryFiles
import dev.reflux.library.LibraryFiles
import dev.reflux.library.LibraryTraces
import dev.reflux.library.profiles
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * B-302 with Android's own SQLite and keystore: a token an earlier version wrote as it is, moved or not, is in none of the
 * library's files after one start. The token is made up, in a database of the test's own, never Reflux's.
 */
@RunWith(AndroidJUnit4::class)
class LibraryTracesOnDeviceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val directory = File(context.cacheDir, "library-traces-test")
    private val name = "library-traces-test.db"
    private val file: File = context.getDatabasePath(name)
    private val live = "made-up-live-4c1f0a97"
    private val old = "made-up-old-b85e2d36"
    private val tables = listOf("item", "version", "watch_state", "favorite", "user_collection", "download", "profile", "source")

    @Before
    fun libraryWithTokens() {
        clear()
        directory.mkdirs()
        file.parentFile!!.mkdirs()
        InstrumentationRegistry.getInstrumentation().context.assets.open("library.db").use { input -> file.outputStream().use(input::copyTo) }
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
            // An earlier version's leftovers, whatever this device's SQLite does by itself.
            db.rawQuery("PRAGMA secure_delete = OFF", null).use { it.moveToFirst() }
            db.execSQL("CREATE TABLE left_over(id INTEGER PRIMARY KEY, config TEXT)")
            repeat(200) { db.execSQL("INSERT INTO left_over VALUES($it, 'token=$old ${"x".repeat(500)}')") }
            db.execSQL("DROP TABLE left_over")
            db.execSQL("UPDATE source SET config = ? WHERE id = (SELECT min(id) FROM source WHERE type = 'jellyfin')", arrayOf("server=http://example.invalid:8096\nserverId=s\nuser=u\ntoken=$live\ndevice=d\nname=Alex"))
        }
        assertTrue("the fault: deleted, and still in the file", file.name in holding(old))
        assertTrue(file.name in holding(live))
    }

    @After
    fun clear() {
        file.parentFile?.listFiles { candidate -> candidate.name.startsWith(name) }?.forEach { it.delete() }
        directory.deleteRecursively()
    }

    private fun mine() = file.parentFile!!.listFiles { candidate -> candidate.name.startsWith(name) }!!.toList()
    private fun holding(text: String) = (mine() + directory.walk().filter { it.isFile }).filter { text in it.readText(Charsets.ISO_8859_1) }.map { it.name }

    private fun counts() = tables.associateWith { table ->
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY or SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING).use { db -> db.rawQuery("SELECT count(*) FROM $table", null).use { it.moveToFirst(); it.getInt(0) } }
    }

    @Test
    fun oneStartSealsTheSignInAndLeavesNoTraceInAnyFile() {
        val before = counts()
        val environment = AndroidEnvironment(context, directory, name)
        assertEquals("nothing of a token moved earlier", emptyList<String>(), holding(old))
        assertEquals("nor of the one moved now, journals and copies included", emptyList<String>(), holding(live))
        val sealed = environment.library.sources().filter { it.config.startsWith("sealed:v1:") }
        assertTrue("and the sign-in is kept", sealed.any { live in environment.connections.open(it) })
        assertEquals("1", environment.library.setting("traces.erased"))
        assertEquals(before, counts())
        assertEquals(listOf("Alex", "Sam"), environment.library.profiles().map { it.name })
        assertTrue("${mine().map { it.name }}", mine().none { ".cleaning" in it.name })
        // From now on the library's own connection overwrites what it deletes, in use as well.
        environment.library.setSetting("t", "token=$old")
        environment.library.setSetting("t", null)
        LibraryTraces(file, AndroidLibraryFiles).settle()
        assertEquals(emptyList<String>(), holding(old))
    }

    @Test
    fun withoutRoomOrWhenItFailsTheLibraryIsAsItWas() {
        val before = counts()
        assertEquals(LibraryTraces.Outcome.NO_ROOM, LibraryTraces(file, AndroidLibraryFiles, free = { 1L }).erase())
        val failing = object : LibraryFiles by AndroidLibraryFiles {
            override fun compact(file: File) = if (file == this@LibraryTracesOnDeviceTest.file) throw android.database.sqlite.SQLiteFullException("full") else AndroidLibraryFiles.compact(file)
        }
        assertEquals(LibraryTraces.Outcome.FAILED, LibraryTraces(file, failing).erase())
        assertEquals(before, counts())
        assertFalse(AndroidLibraryFiles.damaged(file))
        assertTrue(mine().none { ".cleaning" in it.name })
        assertEquals(LibraryTraces.Outcome.ERASED, LibraryTraces(file, AndroidLibraryFiles).erase())
        assertEquals(emptyList<String>(), holding(old))
    }

    @Test
    fun aDamagedLibraryIsReplacedByTheCopyOfAnInterruptedCleaning() {
        val before = counts()
        val copy = File(file.path + ".cleaning").also { file.copyTo(it) }
        java.io.RandomAccessFile(file, "rw").use { it.write(ByteArray(4096) { 0x5a }) }
        val environment = AndroidEnvironment(context, directory, name)
        assertEquals(before, counts())
        assertFalse(copy.exists())
        assertNull(environment.library.setting("traces.tried"))
        assertTrue(mine().any { ".damaged-" in it.name })
    }

    /** What it costs, once: the library made some 80 MB large, to measure it. */
    @Test
    fun aLargeLibraryIsCleanedInReasonableTime() {
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { it.execSQL("CREATE TABLE filler AS WITH RECURSIVE n(i) AS (SELECT 1 UNION ALL SELECT i + 1 FROM n WHERE i < 20000) SELECT i, hex(randomblob(1500)) AS b FROM n") }
        val began = System.nanoTime()
        assertEquals(LibraryTraces.Outcome.ERASED, LibraryTraces(file, AndroidLibraryFiles).erase())
        val ms = (System.nanoTime() - began) / 1_000_000
        android.util.Log.i("RefluxTraces", "cleaned ${file.length() / 1_000_000} MB in $ms ms")
        assertTrue("$ms ms", ms < 60_000)
    }
}
