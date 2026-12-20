package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.engine.libraryDriver
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.SourceUserState
import dev.reflux.library.Library
import dev.reflux.library.db.LibraryQueries
import dev.reflux.library.db.RefluxDatabase
import dev.reflux.library.setSourceIncluded
import dev.reflux.library.unifyWorks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A server whose shelf changes from scan to scan, so that every scan has something to write (as in LibraryConcurrencyTest). */
private class ChangingShelf(name: String) : CatalogSource {
    val scans = AtomicInteger()
    override val descriptor = SourceDescriptor(
        StableIds.sourceId("server", name), "server", name, SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG),
    )

    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("https://media.example/$path")
    override fun catalog(): Flow<CatalogEntry> {
        val turn = scans.incrementAndGet()
        return (0 until SHELF).map { i ->
            CatalogEntry(
                identity = ParsedMedia(ParsedKind.MOVIE, "Stress Film $i", 1950 + i % 70),
                versions = listOf(CatalogVersion("items/$i/sources/$i", 1_000L + turn, turn.toLong(), StreamInfo(container = Container.MATROSKA, durationMs = 6_000_000))),
                userState = SourceUserState(played = false, positionMs = 60_000L * (1 + (turn + i) % 60), playCount = 0, lastPlayedAtEpochMs = turn.toLong(), favorite = false),
            )
        }.asFlow()
    }

    companion object {
        const val SHELF = 60
    }
}

/**
 * B2-008 on Android's SQLite, in a database file, opened as `AndroidEnvironment` opens it: the workload of the desktop's
 * `LibraryConcurrencyTest`, with as many writers at once. Android's driver has always taken the write lock as a transaction
 * begins; this says whether that is enough here. `-e refluxStressRounds <n>` (40) is how often each of the two servers is
 * scanned; what was counted is in the instrumentation's output and the log (`RefluxStress`).
 *
 * [theInstalledLibraryUnderTheRunningApplication] works on the application's own library, with its window open, and
 * [writeUntilKilled] with [theLibraryOfAKilledProcessIsWhole] are for a host that kills the process; all three only on
 * request (`-e refluxStressInstalled true`), since they write to that library: for an emulator, or clean data.
 */
@RunWith(AndroidJUnit4::class)
class LibraryStressOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val arguments get() = InstrumentationRegistry.getArguments()
    private val rounds get() = arguments.getString("refluxStressRounds")?.toInt() ?: 40
    private val installed get() = arguments.getString("refluxStressInstalled") == "true"

    private fun say(line: String) {
        android.util.Log.i("RefluxStress", line)
        instrumentation.sendStatus(0, Bundle().apply { putString("stress", line) })
    }

    private fun <T> ask(file: File, sql: String, read: (android.database.Cursor) -> T): T =
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { database ->
            database.rawQuery(sql, null).use { rows -> rows.moveToFirst(); read(rows) }
        }

    private fun integrity(file: File): String = ask(file, "PRAGMA integrity_check") { it.getString(0) }
    private fun count(file: File, sql: String): Int = ask(file, sql) { it.getInt(0) }

    private fun fresh(block: (File, Library, RefluxDatabase) -> Unit) {
        val name = "stress-${System.nanoTime()}.db"
        val driver = libraryDriver(context, name)
        try {
            val database = RefluxDatabase(driver)
            val clock = AtomicInteger(1)
            block(context.getDatabasePath(name), Library(database) { clock.incrementAndGet().toLong() }, database)
        } finally {
            driver.close()
            context.deleteDatabase(name)
        }
    }

    /** Every writer at once, until both servers have been scanned [rounds] times; then what is in the file. */
    private suspend fun everyWriter(file: File, library: Library, queries: LibraryQueries) {
        val servers = listOf(ChangingShelf("stress-one"), ChangingShelf("stress-two"))
        servers.forEach { library.addSource(it, it.descriptor.displayName) }
        servers.forEach { library.scan(it) }
        val works = library.movies().filter { it.item.title.startsWith("Stress Film") }.map { it.item.id }
        assertEquals(ChangingShelf.SHELF, works.size)
        val failures = ConcurrentLinkedQueue<Throwable>()
        val running = AtomicBoolean(true)
        val done = AtomicInteger()
        val longest = AtomicLong()
        val began = System.nanoTime()

        suspend fun guarded(block: suspend () -> Unit) {
            try {
                val at = System.nanoTime()
                block()
                longest.accumulateAndGet((System.nanoTime() - at) / 1_000_000) { a, b -> maxOf(a, b) }
                done.incrementAndGet()
            } catch (e: Throwable) {
                failures += e
            }
        }
        coroutineScope {
            val scans = servers.map { server -> launch(Dispatchers.IO) { repeat(rounds) { guarded { library.scan(server) } } } }
            val others = listOf<suspend (Int) -> Unit>(
                { i -> library.progress(works[i % works.size], 120_000L + i, 6_000_000) },
                { i -> library.stopped(works[(i + 7) % works.size], 300_000L + i, 6_000_000) },
                { i -> library.setWatched(works[(i + 13) % works.size], i % 2 == 0) },
                { i -> library.refreshAvailability(servers[i % 2]) },
                { i -> library.setSetting("stress-writer", i.toString()) },
                { i -> library.setSourceIncluded(servers[i % 2].descriptor.id, true) },
                { i -> queries.recordMetadataAttempt(works[i % works.size].value, i.toLong(), "UNMATCHED") },
                { library.unifyWorks() },
                { library.movies() },
            ).map { write ->
                launch(Dispatchers.IO) {
                    var i = 0
                    while (running.get()) guarded { write(i++) }
                }
            }
            scans.joinAll()
            running.set(false)
            others.joinAll()
        }
        val kinds = failures.groupingBy { "${it::class.simpleName}: ${it.message?.substringBefore(" while compiling")?.take(90)}" }.eachCount()
        say(
            "rounds=$rounds scans=${2 * rounds} concurrent=11 operations=${done.get() + failures.size} failed=${failures.size} $kinds in ${(System.nanoTime() - began) / 1_000_000} ms, " +
                "longest ${longest.get()} ms, sqlite ${ask(file, "SELECT sqlite_version()") { it.getString(0) }} -wal ${File(file.path + "-wal").exists()} -journal ${File(file.path + "-journal").exists()} size ${file.length()}",
        )
        assertEquals(emptyMap(), kinds)
        assertEquals("ok", integrity(file))
        val ids = servers.joinToString { "'${it.descriptor.id.value}'" }
        assertEquals(2 * ChangingShelf.SHELF, count(file, "SELECT count(*) FROM version WHERE source_id IN ($ids)"))
        assertEquals(0, count(file, "SELECT count(*) FROM (SELECT source_id, path FROM version GROUP BY source_id, path HAVING count(*) > 1)"), "no copy twice")
        // The last scan of each is what the library has: none was rolled back by another writer, none is there by halves.
        for (server in servers) {
            assertEquals(1, count(file, "SELECT count(DISTINCT modified_at) FROM version WHERE source_id = '${server.descriptor.id.value}'"))
            assertEquals(server.scans.get(), count(file, "SELECT max(modified_at) FROM version WHERE source_id = '${server.descriptor.id.value}'"))
        }
        assertEquals(0, count(file, "SELECT count(*) FROM version WHERE item_id NOT IN (SELECT id FROM item)"), "no copy of nothing")
        say("integrity ok, no copy twice, none of nothing, the last scan of each whole")
    }

    @Test
    fun everyWriterAtOnceLosesNothing() = fresh { file, library, database -> runBlocking { everyWriter(file, library, database.libraryQueries) } }

    /** The reported failure without its luck: a transaction reads, another connection commits, the first one writes. */
    @Test
    fun aTransactionThatReadBeforeAnotherOneCommittedCanStillWrite() = fresh { _, library, database ->
        val read = CountDownLatch(1)
        val committed = CountDownLatch(1)
        val executor = Executors.newSingleThreadExecutor()
        val other = executor.submit {
            assertTrue(read.await(10, TimeUnit.SECONDS))
            library.setSetting("other", "written")
            committed.countDown()
        }
        database.transaction {
            database.libraryQueries.allSources().executeAsList()
            read.countDown()
            committed.await(500, TimeUnit.MILLISECONDS)
            library.setSetting("mine", "written")
        }
        other.get(10, TimeUnit.SECONDS)
        executor.shutdown()
        assertEquals("written", library.setting("mine"))
        assertEquals("written", library.setting("other"))
    }

    /**
     * The control, and why this device does not have the desktop's failure: the platform's driver takes the write lock as a
     * transaction begins. A second connection that takes the lock late does fail here, or makes Reflux's write fail, and that
     * is seen: the workload above would have counted it.
     */
    @Test
    fun aSecondConnectionThatTakesTheLockLateIsSeen() = fresh { file, library, _ ->
        library.setSetting("before", "written")
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { late ->
            late.execSQL("SAVEPOINT late")
            late.rawQuery("SELECT count(*) FROM setting", null).use { it.moveToFirst() }
            val here = runCatching { library.setSetting("other", "written") }.exceptionOrNull()
            val there = runCatching { late.execSQL("DELETE FROM setting WHERE key = 'before'") }.exceptionOrNull()
            late.execSQL("ROLLBACK TO late")
            late.execSQL("RELEASE late")
            say("control: Reflux's write $here; the late one's $there")
            assertTrue(listOfNotNull(here, there).any { "SQLITE_BUSY" in it.message.orEmpty() }, "Reflux's write: $here; the late one's: $there")
        }
        library.setSetting("other", "written")
        assertEquals("written", library.setting("before"))
        assertEquals("written", library.setting("other"), "and afterwards it writes")
    }

    /** B-239: a page reads while a scan writes, the library as it was before the write, and does not wait for its end. */
    @Test
    fun aReadIsAnsweredWhileAWriteIsUnderWay() = fresh { file, library, database ->
        library.setSetting("before", "written")
        val executor = Executors.newSingleThreadExecutor()
        try {
            database.transaction {
                library.setSetting("before", "changed")
                val read = executor.submit<String?> { library.setting("before") }
                assertEquals("written", read.get(5, TimeUnit.SECONDS), "what was there before the write")
            }
            assertEquals("changed", executor.submit<String?> { library.setting("before") }.get(5, TimeUnit.SECONDS))
        } finally {
            executor.shutdown()
        }
        assertEquals("wal", ask(file, "PRAGMA journal_mode") { it.getString(0) })
    }

    /** A scan that fails part way through writing leaves the library as it was. */
    @Test
    fun aScanThatFailsPartWayLeavesTheLibraryAsItWas() = fresh { file, library, _ ->
        runBlocking {
            val server = ChangingShelf("stress-one")
            library.addSource(server, "one")
            library.scan(server)
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use {
                it.execSQL("CREATE TRIGGER stop_here BEFORE UPDATE ON version WHEN NEW.path = 'items/40/sources/40' BEGIN SELECT RAISE(ABORT, 'injected'); END")
            }
            val failure = runCatching { library.scan(server) }.exceptionOrNull()
            assertTrue(failure?.message.orEmpty().contains("injected"), "$failure")
            assertEquals(ChangingShelf.SHELF, count(file, "SELECT count(*) FROM version WHERE modified_at = 1"), "nothing of the failed scan stayed")
            assertEquals("ok", integrity(file))
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { it.execSQL("DROP TRIGGER stop_here") }
            library.scan(server)
            assertEquals(0, count(file, "SELECT count(*) FROM version WHERE modified_at = 1"), "and the next scan is whole")
        }
    }

    private val application get() = (context.applicationContext as RefluxApplication).environment
    private val installedFile get() = context.getDatabasePath("library.db")

    /** The library's own queries, which are not the application's to see. */
    private fun queriesOf(library: Library): LibraryQueries =
        Library::class.java.declaredFields.single { it.type == LibraryQueries::class.java }.apply { isAccessible = true }.get(library) as LibraryQueries

    private fun removeShelves() = listOf("stress-one", "stress-two").forEach { application.library.removeSource(ChangingShelf(it).descriptor.id) }

    /** The same on the application's own library, while its window is open: it draws, checks its sources and reads the library. */
    @Test
    fun theInstalledLibraryUnderTheRunningApplication() {
        assumeTrue("writes to the installed application's library (-e refluxStressInstalled true)", installed)
        val activity: Activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            removeShelves()
            runBlocking { everyWriter(installedFile, application.library, queriesOf(application.library)) }
            assertTrue(!activity.isFinishing && !activity.isDestroyed, "the application is still there")
        } finally {
            removeShelves()
            instrumentation.runOnMainSync { activity.finish() }
        }
        assertEquals("ok", integrity(installedFile))
    }

    /** Writes until the host ends the process by force. */
    @Test
    fun writeUntilKilled() {
        assumeTrue("for a host that kills it", installed && arguments.getString("refluxStressKill") == "write")
        val library = application.library
        val server = ChangingShelf("stress-one")
        library.addSource(server, "one")
        runBlocking {
            library.scan(server)
            val works = library.movies().filter { it.item.title.startsWith("Stress Film") }.map { it.item.id }
            say("writing")
            launch(Dispatchers.IO) { while (true) library.scan(server) }
            launch(Dispatchers.IO) { while (true) works.forEach { library.progress(it, 120_000, 6_000_000) } }
        }
    }

    @Test
    fun theLibraryOfAKilledProcessIsWhole() {
        assumeTrue("after a host killed it", installed && arguments.getString("refluxStressKill") == "check")
        val server = ChangingShelf("stress-one")
        val id = server.descriptor.id.value
        assertEquals("ok", integrity(installedFile))
        assertEquals(ChangingShelf.SHELF, count(installedFile, "SELECT count(*) FROM version WHERE source_id = '$id'"))
        assertEquals(1, count(installedFile, "SELECT count(DISTINCT modified_at) FROM version WHERE source_id = '$id'"), "a scan is all there or not there")
        say("after the kill: whole, at scan ${count(installedFile, "SELECT max(modified_at) FROM version WHERE source_id = '$id'")}")
        runBlocking { application.library.scan(server) }
        assertEquals(ChangingShelf.SHELF, count(installedFile, "SELECT count(*) FROM version WHERE source_id = '$id' AND modified_at = 1"), "and the next scan finishes")
        removeShelves()
        assertNull(application.library.source(server.descriptor.id))
    }
}
