package dev.reflux.library

import app.cash.sqldelight.Query
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlPreparedStatement
import app.cash.sqldelight.driver.jdbc.ConnectionManager
import app.cash.sqldelight.driver.jdbc.JdbcDriver
import java.sql.Connection
import java.sql.DriverManager
import java.util.Properties
import java.util.Timer
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.schedule

/**
 * The library's driver on desktop JVMs: SQLDelight's own (a connection per thread, held only while it is used), but a
 * transaction takes the write lock as it begins (`BEGIN IMMEDIATE`), as Android's driver does (B2-008).
 *
 * SQLDelight's `JdbcSqliteDriver` begins deferred: the lock is taken at the first write. Nearly every transaction of the
 * library reads before it writes, and SQLite cannot turn a read into a write once another connection has committed since
 * (`SQLITE_BUSY_SNAPSHOT`) or is writing (`SQLITE_BUSY`), and does not wait, whatever the busy timeout: a scan, a
 * profile's change, a "watched" failed because progress was saved meanwhile. Taken at the start, the lock is waited for, and
 * what is read inside the transaction is what it is written over. Reads outside a transaction are not held up (WAL).
 *
 * Every transaction in the library writes; one that only reads would keep writers out for nothing.
 *
 * A connection that is no longer used is kept for the next read, a few at most, until nothing has read or written for [idleMs]
 * (B-335). Opening one makes SQLite read the whole schema, about a millisecond, and a page of the library is made of hundreds
 * of reads: it was half of the time Home took. The last ones are closed soon after the work ends, so the library's files are
 * settled and let go of as before. One whose transaction did not end as it should is closed at once and never used again.
 */
internal class LibraryDriver(private val url: String, private val properties: Properties, private val idleMs: Long = IDLE_MS) : JdbcDriver() {
    private val connections = ThreadLocal<Connection>()
    private val open = ThreadLocal<ConnectionManager.Transaction?>()
    private val listeners = LinkedHashMap<String, MutableSet<Query.Listener>>()

    /** Connections nobody uses, the one used last first. Guarded by itself, as are the three below. */
    private val idle = ArrayDeque<Connection>()
    private var lastUsedNs = 0L
    private var closing = false
    private var closed = false

    /**
     * Who writes next, in the order they asked. SQLite itself lets writers look again now and then, and whoever looks at the
     * right moment goes first: one of several that write without a pause waited 16 seconds. Another process is still waited
     * for by SQLite's way, and so is this one's queue in the end: after [QUEUE_MS] a writer tries for itself.
     */
    private val turn = ReentrantLock(true)

    private fun takeTurn(): Boolean = turn.tryLock(QUEUE_MS, TimeUnit.MILLISECONDS)

    /** A write outside a transaction is a transaction of its own to SQLite. */
    override fun execute(identifier: Int?, sql: String, parameters: Int, binders: (SqlPreparedStatement.() -> Unit)?): QueryResult<Long> {
        if (open.get() != null) return super.execute(identifier, sql, parameters, binders)
        val mine = takeTurn()
        try {
            return super.execute(identifier, sql, parameters, binders)
        } finally {
            if (mine) turn.unlock()
        }
    }

    /** The thread's transaction did not begin, or did not end: its connection is not to be trusted. */
    private val broken = ThreadLocal<Boolean>()

    override fun getConnection(): Connection = connections.get() ?: (synchronized(idle) { idle.removeLastOrNull() } ?: DriverManager.getConnection(url, properties)).also(connections::set)

    private fun letGo(connection: Connection) {
        val kept = broken.get() != true && synchronized(idle) {
            if (closed || idle.size >= MOST_IDLE) return@synchronized false
            idle.addLast(connection)
            lastUsedNs = System.nanoTime()
            if (!closing) { closing = true; closeLater(idleMs) }
            true
        }
        broken.remove()
        if (!kept) connection.close()
    }

    private fun closeLater(inMs: Long) {
        clock.schedule(inMs) {
            val unused = synchronized(idle) {
                val left = idleMs - (System.nanoTime() - lastUsedNs) / 1_000_000
                if (left > 0 && !closed) { closeLater(left); return@schedule }
                closing = false
                idle.toList().also { idle.clear() }
            }
            unused.forEach { runCatching { it.close() } }
        }
    }

    override fun close() {
        synchronized(idle) { closed = true; idle.toList().also { idle.clear() } }.forEach(Connection::close)
    }

    /** A connection is kept while its thread is in a transaction. */
    override fun closeConnection(connection: Connection) {
        check(connections.get() === connection) { "connections must be closed on the thread that opened them" }
        if (open.get() != null) return
        connections.remove()
        letGo(connection)
    }

    override var transaction: ConnectionManager.Transaction?
        get() = open.get()
        set(value) {
            val ended = open.get()
            if (value == null) open.remove() else open.set(value)
            if (value == null && ended != null) {
                try {
                    closeConnection(ended.connection)
                } finally {
                    if (turn.isHeldByCurrentThread) turn.unlock()
                }
            }
        }

    override fun Connection.beginTransaction() {
        takeTurn()
        try {
            run("BEGIN IMMEDIATE")
        } catch (e: Throwable) {
            // JdbcDriver has already made this the thread's transaction. Left so, its later ones would be taken as nested
            // in one that never began: each statement on its own, nothing undone when they fail.
            broken.set(true)
            transaction = null
            throw e
        }
    }

    override fun Connection.endTransaction() = end("COMMIT")

    override fun Connection.rollbackTransaction() = end("ROLLBACK")

    private fun Connection.end(sql: String) = try {
        run(sql)
    } catch (e: Throwable) {
        broken.set(true)
        throw e
    }

    private fun Connection.run(sql: String) {
        prepareStatement(sql).use { it.execute() }
    }

    override fun addListener(vararg queryKeys: String, listener: Query.Listener) {
        synchronized(listeners) { queryKeys.forEach { listeners.getOrPut(it) { linkedSetOf() } += listener } }
    }

    override fun removeListener(vararg queryKeys: String, listener: Query.Listener) {
        synchronized(listeners) { queryKeys.forEach { listeners[it]?.remove(listener) } }
    }

    override fun notifyListeners(vararg queryKeys: String) {
        val told = LinkedHashSet<Query.Listener>()
        synchronized(listeners) { queryKeys.forEach { key -> listeners[key]?.let(told::addAll) } }
        told.forEach(Query.Listener::queryResultsChanged)
    }

    private companion object {
        /** One thread for every library, which nothing waits for as Reflux ends. */
        val clock by lazy { Timer("library connections", true) }
        const val IDLE_MS = 250L
        const val QUEUE_MS = 15_000L
        const val MOST_IDLE = 4
    }
}
