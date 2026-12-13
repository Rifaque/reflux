package dev.reflux.library

import dev.reflux.core.source.MediaSource
import dev.reflux.library.db.RefluxDatabase
import java.nio.file.Files

/**
 * A file-backed database in a temporary directory. Tests use the same driver configuration as production,
 * because the in-memory driver hides connection-threading rules.
 */
fun testDatabase(): RefluxDatabase {
    val directory = Files.createTempDirectory("reflux-db")
    directory.toFile().deleteOnExit()
    return LibraryDatabase.open(directory.resolve("library.db"))
}

/**
 * Asks a server or a share that does not answer until it is away: twice, apart from each other (AC-PERF-05-3). [later]
 * moves the test's clock on.
 */
suspend fun Library.missed(source: MediaSource, later: () -> Unit) {
    scan(source)
    later()
    scan(source)
}

/** Counts the statements a library's reads run, by what is in them, over the same driver as production. */
class ReadCounter(private val driver: app.cash.sqldelight.db.SqlDriver) : app.cash.sqldelight.db.SqlDriver by driver {
    private val ran = java.util.concurrent.ConcurrentLinkedQueue<String>()

    override fun <R> executeQuery(
        identifier: Int?, sql: String, mapper: (app.cash.sqldelight.db.SqlCursor) -> app.cash.sqldelight.db.QueryResult<R>,
        parameters: Int, binders: (app.cash.sqldelight.db.SqlPreparedStatement.() -> Unit)?,
    ): app.cash.sqldelight.db.QueryResult<R> {
        ran += sql
        return driver.executeQuery(identifier, sql, mapper, parameters, binders)
    }

    /** How many statements containing [part] run during [block]. */
    fun during(part: String, block: () -> Unit): Int {
        ran.clear()
        block()
        return ran.count { part in it }
    }

    companion object {
        fun onNewDatabase(): ReadCounter {
            val directory = Files.createTempDirectory("reflux-db")
            directory.toFile().deleteOnExit()
            val file = directory.resolve("library.db")
            LibraryDatabase.open(file)
            return ReadCounter(LibraryDriver("jdbc:sqlite:$file", java.util.Properties()))
        }
    }
}
