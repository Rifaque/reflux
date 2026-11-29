package dev.reflux.library

import app.cash.sqldelight.Query
import app.cash.sqldelight.driver.jdbc.ConnectionManager
import app.cash.sqldelight.driver.jdbc.JdbcDriver
import java.sql.Connection
import java.sql.DriverManager
import java.util.Properties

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
 */
internal class LibraryDriver(private val url: String, private val properties: Properties) : JdbcDriver() {
    private val connections = ThreadLocal<Connection>()
    private val open = ThreadLocal<ConnectionManager.Transaction?>()
    private val listeners = LinkedHashMap<String, MutableSet<Query.Listener>>()

    override fun getConnection(): Connection = connections.get() ?: DriverManager.getConnection(url, properties).also(connections::set)

    /** A connection is kept while its thread is in a transaction, and closed after. */
    override fun closeConnection(connection: Connection) {
        check(connections.get() === connection) { "connections must be closed on the thread that opened them" }
        if (open.get() != null) return
        connections.remove()
        connection.close()
    }

    override var transaction: ConnectionManager.Transaction?
        get() = open.get()
        set(value) {
            val ended = open.get()
            if (value == null) open.remove() else open.set(value)
            if (value == null && ended != null) closeConnection(ended.connection)
        }

    override fun Connection.beginTransaction() {
        try {
            run("BEGIN IMMEDIATE")
        } catch (e: Throwable) {
            // JdbcDriver has already made this the thread's transaction. Left so, its later ones would be taken as nested
            // in one that never began: each statement on its own, nothing undone when they fail.
            transaction = null
            throw e
        }
    }

    override fun Connection.endTransaction() = run("COMMIT")

    override fun Connection.rollbackTransaction() = run("ROLLBACK")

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
}
