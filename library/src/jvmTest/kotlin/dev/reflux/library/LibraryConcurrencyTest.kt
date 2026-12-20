@file:JvmName("KilledWriterKt")

package dev.reflux.library

import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.model.Availability
import dev.reflux.core.model.SourceId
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A server whose shelf changes from scan to scan, so that every scan has something to write. */
private class ChangingServer(name: String) : CatalogSource {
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
                identity = ParsedMedia(ParsedKind.MOVIE, "Film $i", 1950 + i % 70),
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
 * Several parts of Reflux writing to one library at once (B2-008): a scan, the saving of progress, availability checks,
 * settings, metadata. On a file, with the connections production opens: an in-memory library has only one connection and
 * cannot show any of this.
 */
class LibraryConcurrencyTest {
    private val directory: Path = Files.createTempDirectory("reflux-concurrency")
    private val file: Path = directory.resolve("library.db")
    private val executor = Executors.newCachedThreadPool()

    @AfterTest
    fun cleanUp() {
        executor.shutdownNow()
        directory.toFile().deleteRecursively()
    }

    /** What the database file itself says: the integrity check, asked on a connection of its own. */
    private fun integrity(): String = DriverManager.getConnection("jdbc:sqlite:$file").use { connection ->
        connection.createStatement().use { it.executeQuery("PRAGMA integrity_check").use { rows -> rows.next(); rows.getString(1) } }
    }

    private fun count(sql: String): Int = DriverManager.getConnection("jdbc:sqlite:$file").use { connection ->
        connection.createStatement().use { it.executeQuery(sql).use { rows -> rows.next(); rows.getInt(1) } }
    }

    /**
     * The reported failure without its luck: a transaction reads, another connection commits, the first one writes. A
     * transaction that only takes the write lock at its first write finds its view of the library out of date there, and no
     * waiting helps it (`SQLITE_BUSY_SNAPSHOT`).
     */
    @Test
    fun aTransactionThatReadBeforeAnotherOneCommittedCanStillWrite() {
        val library = Library(LibraryDatabase.open(file)) { 1L }
        val read = CountDownLatch(1)
        val committed = CountDownLatch(1)
        val other = executor.submit {
            assertTrue(read.await(10, TimeUnit.SECONDS))
            library.setSetting("other", "written")
            committed.countDown()
        }
        library.database.transaction {
            library.queries.allSources().executeAsList()
            read.countDown()
            // The other one commits here if it can; kept out until this one is done, it must not be lost either.
            committed.await(500, TimeUnit.MILLISECONDS)
            library.setSetting("mine", "written")
        }
        other.get(10, TimeUnit.SECONDS)
        assertEquals("written", library.setting("mine"))
        assertEquals("written", library.setting("other"))
    }

    /** The app's own writers together, as at start: scans of two servers, progress, marks, availability, settings, profiles. */
    @Test
    fun everyWriterAtOnceLosesNothing() = runBlocking {
        val clock = AtomicInteger(1)
        val library = Library(LibraryDatabase.open(file)) { clock.incrementAndGet().toLong() }
        val servers = listOf(ChangingServer("one"), ChangingServer("two"))
        servers.forEach { library.addSource(it, it.descriptor.displayName) }
        servers.forEach { library.scan(it) }
        val works = library.movies().map { it.item.id }
        assertEquals(ChangingServer.SHELF, works.size)
        val failures = ConcurrentLinkedQueue<Throwable>()
        val running = AtomicBoolean(true)
        val done = AtomicInteger()
        val longest = java.util.concurrent.atomic.AtomicLong()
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
        val scans = servers.map { server -> launch(Dispatchers.IO) { repeat(ROUNDS) { guarded { library.scan(server) } } } }
        val others = listOf<suspend (Int) -> Unit>(
            { i -> library.progress(works[i % works.size], 120_000L + i, 6_000_000) },
            { i -> library.stopped(works[(i + 7) % works.size], 300_000L + i, 6_000_000) },
            { i -> library.setWatched(works[(i + 13) % works.size], i % 2 == 0) },
            { i -> library.refreshAvailability(servers[i % 2]) },
            { i -> library.setSetting("writer", i.toString()) },
            { i -> library.setSourceIncluded(SourceId(servers[i % 2].descriptor.id.value), true) },
            { i -> library.queries.recordMetadataAttempt(works[i % works.size].value, i.toLong(), "UNMATCHED") },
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

        println("concurrency: ${done.get()} operations in ${(System.nanoTime() - began) / 1_000_000} ms, the longest ${longest.get()} ms, ${failures.size} failed: ${failures.groupingBy { it.message?.substringBefore(']') }.eachCount()}")
        assertEquals(emptyList(), failures.map { it.toString() }.distinct(), "of ${done.get() + failures.size} operations")
        assertEquals("ok", integrity())
        assertEquals(ChangingServer.SHELF, library.movies().size)
        assertEquals(2 * ChangingServer.SHELF, count("SELECT count(*) FROM version"))
        assertEquals(0, count("SELECT count(*) FROM (SELECT source_id, path FROM version GROUP BY source_id, path HAVING count(*) > 1)"), "no copy twice")
        // The last scan of each is what the library has: none was rolled back by another writer.
        servers.forEach { server -> assertEquals(1, count("SELECT count(DISTINCT modified_at) FROM version WHERE source_id = '${server.descriptor.id.value}'")) }
    }

    /** A transaction that fails leaves nothing of itself, and keeps no one else out afterwards. */
    @Test
    fun aFailedTransactionIsUndoneAndLetsOthersWrite() {
        val library = Library(LibraryDatabase.open(file)) { 1L }
        assertFailsWith<IllegalStateException> {
            library.database.transaction {
                library.setSetting("half", "written")
                // Nested, as many of the library's own are: the failure undoes the whole.
                library.database.transaction { library.setSetting("inner", "written") }
                error("injected")
            }
        }
        assertNull(library.setting("half"))
        assertNull(library.setting("inner"))
        executor.submit { library.setSetting("other", "written") }.get(10, TimeUnit.SECONDS)
        library.setSetting("again", "written")
        assertEquals("written", library.setting("other"))
        assertEquals("written", library.setting("again"))
    }

    /**
     * B-239: a scan works out what it will write before it keeps others from writing, and what another one wrote meanwhile
     * counts: here a correction of the very film that is being planned.
     */
    @Test
    fun aScanPlansWithoutKeepingOthersOutAndHeedsWhatTheyWroteMeanwhile() = runBlocking {
        val library = Library(LibraryDatabase.open(file)) { 1L }
        val server = ChangingServer("one")
        library.addSource(server, "one")
        var readings = 0
        val planning = object : CatalogSource by server {
            override fun catalog(): Flow<CatalogEntry> = server.catalog().map { entry ->
                if (entry.identity.title != "Film 0") entry
                else entry.copy(versions = object : AbstractList<CatalogVersion>() {
                    override val size get() = entry.versions.size
                    override fun get(index: Int) = entry.versions[index]
                    override fun iterator(): Iterator<CatalogVersion> {
                        // Read once as the listing is tidied, and then as it is planned.
                        if (++readings == 2) executor.submit {
                            library.queries.upsertOverride(server.descriptor.id.value, "items/0/sources/0", ParsedKind.MOVIE.name, "Corrected", 2001, null, null, 1L)
                        }.get(3, TimeUnit.SECONDS)
                        return entry.versions.iterator()
                    }
                })
            }
        }
        library.scan(planning)
        assertTrue(readings >= 2, "the film was planned")
        val titles = library.movies().map { it.item.title }
        assertEquals(ChangingServer.SHELF, titles.size)
        assertTrue("Corrected" in titles && "Film 0" !in titles, "the correction counts: ${titles.take(3)}")
        assertEquals("ok", integrity())
    }

    /** A scan that fails part way through writing leaves the library as it was. */
    @Test
    fun aScanThatFailsPartWayLeavesTheLibraryAsItWas() = runBlocking {
        val library = Library(LibraryDatabase.open(file)) { 1L }
        val server = ChangingServer("one")
        library.addSource(server, "one")
        library.scan(server)
        val before = count("SELECT count(*) FROM version WHERE modified_at = 1")
        assertEquals(ChangingServer.SHELF, before)
        DriverManager.getConnection("jdbc:sqlite:$file").use { connection ->
            connection.createStatement().use { it.execute("CREATE TRIGGER stop_here BEFORE UPDATE ON version WHEN NEW.path = 'items/40/sources/40' BEGIN SELECT RAISE(ABORT, 'injected'); END") }
        }
        val failure = runCatching { library.scan(server) }.exceptionOrNull()
        assertTrue(failure?.message.orEmpty().contains("injected"), "the scan failed where it was made to: $failure")
        assertEquals(before, count("SELECT count(*) FROM version WHERE modified_at = 1"), "nothing of the failed scan stayed")
        assertEquals("ok", integrity())
        DriverManager.getConnection("jdbc:sqlite:$file").use { connection -> connection.createStatement().use { it.execute("DROP TRIGGER stop_here") } }
        library.scan(server)
        assertEquals(0, count("SELECT count(*) FROM version WHERE modified_at = 1"), "and the next scan is whole")
    }

    /**
     * Another program (a second Reflux, a backup) holding the library longer than Reflux waits: the write fails, and the
     * thread that failed is not left believing it is still inside a transaction, where later ones would be taken as nested in
     * it: never begun, and so never undone when they fail.
     */
    @Test
    fun aTransactionThatCouldNotBeginIsNotLeftOpen() {
        val library = Library(LibraryDatabase.open(file, busyTimeoutMs = 200)) { 1L }
        DriverManager.getConnection("jdbc:sqlite:$file").use { intruder ->
            intruder.createStatement().use { it.execute("BEGIN IMMEDIATE") }
            assertFailsWith<java.sql.SQLException> { library.database.transaction { library.setSetting("kept out", "written") } }
            intruder.createStatement().use { it.execute("COMMIT") }
        }
        library.database.transaction { library.setSetting("after", "written") }
        val seenElsewhere = executor.submit<String?> { library.setting("after") }.get(10, TimeUnit.SECONDS)
        assertEquals("written", seenElsewhere)
        assertNull(library.setting("kept out"))
        assertFailsWith<IllegalStateException> {
            library.database.transaction {
                library.setSetting("undone", "written")
                error("injected")
            }
        }
        assertNull(library.setting("undone"), "transactions on this thread are still transactions")
    }

    /** Reflux ended by force while it scans and saves progress: the library opens whole, and the next scan finishes. */
    @Test
    fun aLibraryWhoseProcessWasKilledIsWhole() {
        repeat(3) { round ->
            val java = Path.of(System.getProperty("java.home"), "bin", "java").toString()
            val output = directory.resolve("killed-$round.txt").toFile()
            val process = ProcessBuilder(java, "-cp", System.getProperty("java.class.path"), "dev.reflux.library.KilledWriterKt", file.toString())
                .redirectErrorStream(true).redirectOutput(output).start()
            val deadline = System.nanoTime() + 30_000_000_000
            while (process.isAlive && "writing" !in output.readText() && System.nanoTime() < deadline) Thread.sleep(20)
            Thread.sleep(300L + round * 137)
            assertTrue(process.isAlive, "ended by itself: ${output.readText().take(500)}")
            process.destroyForcibly().waitFor()
            assertEquals("ok", integrity())
            val modified = count("SELECT count(DISTINCT modified_at) FROM version")
            assertEquals(1, modified, "a scan is all there or not there")
        }
        val library = Library(LibraryDatabase.open(file)) { 1L }
        val server = ChangingServer("killed")
        runBlocking { library.scan(server) }
        assertEquals(ChangingServer.SHELF, count("SELECT count(*) FROM version WHERE modified_at = 1"))
    }

    private companion object {
        const val ROUNDS = 40
    }
}

/** What [LibraryConcurrencyTest.aLibraryWhoseProcessWasKilledIsWhole] starts and kills. */
fun main(arguments: Array<String>) {
    val library = Library(LibraryDatabase.open(Path.of(arguments.single()))) { System.currentTimeMillis() }
    val server = ChangingServer("killed")
    library.addSource(server, "killed")
    runBlocking {
        library.scan(server)
        val works = library.movies().map { it.item.id }
        println("writing")
        System.out.flush()
        launch(Dispatchers.IO) { while (true) library.scan(server) }
        launch(Dispatchers.IO) { while (true) works.forEach { library.progress(it, 120_000, 6_000_000) } }
    }
}
