package dev.reflux.library

import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.QueryResult
import java.nio.file.Files
import java.sql.Connection
import java.util.Properties
import kotlin.concurrent.thread
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** B-335: what is kept of the library's connections, and what is not. */
class LibraryDriverTest {
    private val directory = Files.createTempDirectory("reflux-driver")
    private val file = directory.resolve("library.db")
    private val driver = LibraryDriver("jdbc:sqlite:$file", Properties().apply { setProperty("journal_mode", "WAL"); setProperty("foreign_keys", "true") }, idleMs = 200)

    init {
        driver.execute(null, "CREATE TABLE t (n INTEGER PRIMARY KEY, of INTEGER REFERENCES t(n) DEFERRABLE INITIALLY DEFERRED)", 0)
    }

    @AfterTest
    fun close() {
        driver.close()
        directory.toFile().deleteRecursively()
    }

    private fun used(): Connection = driver.getConnection().also(driver::closeConnection)
    private fun count(): Long = driver.executeQuery(null, "SELECT count(*) FROM t", { QueryResult.Value(it.next().value.let { _ -> it.getLong(0)!! }) }, 0).value

    @Test
    fun aReadUsesTheConnectionOfTheOneBefore() {
        val first = used()
        assertSame(first, used())
        assertFalse(first.isClosed)
    }

    @Test
    fun theyAreClosedWhenNothingReads() {
        val first = used()
        val deadline = System.nanoTime() + 5_000_000_000
        while ((!first.isClosed || Files.exists(directory.resolve("library.db-wal"))) && System.nanoTime() < deadline) Thread.sleep(20)
        assertTrue(first.isClosed)
        assertFalse(Files.exists(directory.resolve("library.db-wal")), "and the library is one settled file")
        assertEquals(0, count(), "the next read opens one again")
    }

    @Test
    fun onlyAFewAreKept() {
        val open = java.util.concurrent.CopyOnWriteArrayList<Connection>()
        val all = java.util.concurrent.CyclicBarrier(8)
        List(8) { thread { val mine = driver.getConnection(); open += mine; all.await(); driver.closeConnection(mine) } }.forEach(Thread::join)
        assertEquals(8, open.distinct().size, "each thread has its own")
        assertEquals(4, open.count { !it.isClosed })
    }

    @Test
    fun aConnectionInATransactionIsNobodyElses() {
        object : TransacterImpl(driver) {}.transaction {
            driver.execute(null, "INSERT INTO t VALUES (1, NULL)", 0)
            val mine = driver.getConnection()
            var others: Connection? = null
            var seen = -1L
            thread { others = used(); seen = count() }.join()
            assertNotSame(mine, others)
            assertEquals(0, seen, "what is not committed is not seen")
        }
        assertEquals(1, count())
    }

    @Test
    fun oneWhoseCommitFailedIsNotUsedAgain() {
        val transacter = object : TransacterImpl(driver) {}
        var failed: Connection? = null
        assertFailsWith<java.sql.SQLException> {
            transacter.transaction {
                failed = driver.getConnection()
                driver.execute(null, "INSERT INTO t VALUES (7, 8)", 0) // there is no 8, which is noticed at the commit
            }
        }
        assertTrue(failed!!.isClosed, "it was still in its transaction")
        assertEquals(0, count(), "nothing of it stayed")
        transacter.transaction { driver.execute(null, "INSERT INTO t VALUES (7, NULL)", 0) }
        assertEquals(1, count(), "and the library can be written")
    }

    @Test
    fun aWriterWaitsForItsTurnAndNotLonger() {
        val transacter = object : TransacterImpl(driver) {}
        val order = java.util.concurrent.CopyOnWriteArrayList<Int>()
        val writers = ArrayList<Thread>()
        transacter.transaction {
            repeat(5) { n ->
                writers += thread { transacter.transaction { order += n; driver.execute(null, "INSERT INTO t VALUES ($n, NULL)", 0) } }
                Thread.sleep(50)
            }
        }
        writers.forEach(Thread::join)
        assertEquals(listOf(0, 1, 2, 3, 4), order.toList(), "in the order they asked")
        runCatching { transacter.transaction { error("undone") } }
        thread { driver.execute(null, "INSERT INTO t VALUES (9, NULL)", 0) }.join(5_000)
        assertEquals(6, count(), "one that failed lets the next one write")
    }

    @Test
    fun closedItKeepsNothing() {
        val mine = driver.getConnection()
        driver.close()
        driver.closeConnection(mine)
        assertTrue(mine.isClosed)
    }
}
