package dev.reflux.library

import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.db.use
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.reflux.library.db.RefluxDatabase
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.util.Properties
import org.sqlite.SQLiteErrorCode
import org.sqlite.SQLiteException

/**
 * The library at [file] was written by a newer Reflux than this one ([found] is its schema, [supported] the newest
 * this build understands). It is not opened: nothing in it is read as something else, migrated, or changed.
 */
class NewerLibraryException(
    val file: Path,
    val found: Long,
    val supported: Long,
    /** A copy this version can open, made before the library went to its newer format ([LibraryBackup]); null where there is none. */
    val backup: Path? = null,
) : IllegalStateException(
    "This library was created by a newer version of Reflux (library format $found; this version understands up to $supported). " +
        "This version cannot open it safely, and has left it untouched. Install the newer Reflux to use it." +
        backup?.let { " A copy from before the change, which this version can open, is $it." }.orEmpty(),
)

/** Opens the library database on desktop JVMs. Creates or migrates the schema as needed. */
object LibraryDatabase {
    /**
     * A file-backed database; parent directories are created. An older library is migrated; one from a newer
     * Reflux is refused ([NewerLibraryException]) before anything is written to it, as Android refuses a downgrade. Before
     * a migration the library is copied beside itself, and without a whole copy it is not migrated ([LibraryBackupException]);
     * [copied] is told of the copy.
     */
    fun open(file: Path, busyTimeoutMs: Int = BUSY_TIMEOUT_MS, copied: (LibraryBackup.Made) -> Unit = {}, report: (String) -> Unit = {}): RefluxDatabase {
        file.toAbsolutePath().parent?.let(Files::createDirectories)
        traces(file, report).recover()
        LibraryBackup(file.toFile(), DesktopFiles(report)).run {
            refuseNewerThan(schemaVersion)
            beforeChangeTo(schemaVersion)?.let(copied)
        }
        val properties = Properties().apply {
            // WAL keeps the UI responsive while scans write.
            setProperty("journal_mode", "WAL")
            setProperty("synchronous", "NORMAL")
            setProperty("busy_timeout", busyTimeoutMs.toString())
            // What is deleted or replaced is overwritten, so that a connection moved to secure storage is not left in the file.
            setProperty("secure_delete", "true")
        }
        val url = "jdbc:sqlite:${file.toAbsolutePath()}"
        // The library's own driver makes or migrates the schema in one transaction: whatever ends it, it is done or not begun.
        whileFilesAreReleased(report) { LibraryDriver(url, properties).use { bringUpToDate(it) } }
        return RefluxDatabase(LibraryDriver(url, properties))
    }

    /** What takes deleted data out of the library at [file] ([eraseTraces]). */
    fun traces(file: Path, report: (String) -> Unit = {}): LibraryTraces = LibraryTraces(file.toFile(), DesktopFiles(report), report)

    /** How long a write waits for another to finish: a large library's scan writes in one transaction, seconds long on a slow machine. */
    private const val BUSY_TIMEOUT_MS = 15_000

    /** The schema version this build writes and understands. */
    val schemaVersion: Long get() = RefluxDatabase.Schema.version

    /**
     * Makes the schema, or migrates it to this build's, in one transaction with the number that says which it is. A process
     * that ends in the middle, a full disk or a failing step leaves the library as it was.
     */
    internal fun bringUpToDate(driver: SqlDriver, schema: SqlSchema<QueryResult.Value<Unit>> = RefluxDatabase.Schema) {
        object : TransacterImpl(driver) {}.transaction {
            val found = driver.executeQuery(null, "PRAGMA user_version", { cursor -> QueryResult.Value(if (cursor.next().value) cursor.getLong(0) ?: 0L else 0L) }, 0).value
            when {
                found == 0L -> schema.create(driver)
                found < schema.version -> schema.migrate(driver, found, schema.version)
                else -> return@transaction
            }
            driver.execute(null, "PRAGMA user_version = ${schema.version}", 0)
        }
    }

    /**
     * An in-memory database for UI previews. It uses a single shared connection, so it does not enforce the
     * connection-threading rules of [open]; tests should use a file-backed database instead.
     */
    fun inMemory(): RefluxDatabase =
        RefluxDatabase(JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, Properties(), RefluxDatabase.Schema))
}

/**
 * Runs [block] again, a few times and shortly apart, when it ends with `SQLITE_IOERR_TRUNCATE`: right after a process that was
 * ended by force (a crash, the task manager), Windows can still hold the files it had open, and SQLite's recovery of the
 * library's journal cannot cut them to size (B-193). Seen once in about a hundred such openings under heavy disk load, and
 * gone at the next attempt, 73 ms later. Nothing else is retried, and what still fails after [attempts] is thrown as it was.
 * [report] is told of each wait, without any path.
 */
internal fun <T> whileFilesAreReleased(
    report: (String) -> Unit = {},
    attempts: Int = RELEASE_ATTEMPTS,
    pauseMs: Long = RELEASE_PAUSE_MS,
    pause: (Long) -> Unit = Thread::sleep,
    block: () -> T,
): T {
    var attempt = 1
    while (true) {
        try {
            return block()
        } catch (e: SQLException) {
            if (!e.isCutShort() || attempt >= attempts) throw e
            report("The library's files were not yet released after the process that had them ended; trying again ($attempt of ${attempts - 1})")
            pause(pauseMs * attempt)
            attempt++
        }
    }
}

/**
 * SQLite could not cut a file to a smaller size. The driver's [SQLException.getErrorCode] is the primary code alone (10, any
 * input or output error), so the kind is read from its own exception: compared with the extended code, 1546, it never matched.
 */
private fun SQLException.isCutShort(): Boolean = this is SQLiteException && resultCode == SQLiteErrorCode.SQLITE_IOERR_TRUNCATE

private const val RELEASE_ATTEMPTS = 6
private const val RELEASE_PAUSE_MS = 100L

/** The library's file, seen by the desktop's SQLite. */
internal object DesktopLibraryFiles : DesktopFiles()

/** The library's file, seen by the desktop's SQLite; [report] is told of a wait for files that were not released yet. */
internal open class DesktopFiles(private val report: (String) -> Unit = {}) : LibraryFiles {
    override fun format(file: File): Long = whileFilesAreReleased(report) {
        connect(file.absolutePath, Properties().apply { setProperty("open_mode", "1") }).use { it.one("PRAGMA user_version")?.toLong() ?: 0L }
    }

    override fun settled(file: File, copying: () -> Unit) = connect(file.absolutePath, Properties().apply { setProperty("busy_timeout", "15000") }).use { connection ->
        connection.createStatement().use { it.execute("PRAGMA wal_checkpoint(TRUNCATE)") }
        // The write lock: what is copied is one moment of the library, also while another Reflux (the CLI) is at work.
        connection.createStatement().use { it.execute("BEGIN IMMEDIATE") }
        try {
            copying()
        } finally {
            connection.createStatement().use { it.execute("ROLLBACK") }
        }
    }

    override fun rewrite(copy: File, change: String) = connect(copy.absolutePath).use { connection ->
        connection.createStatement().use { if (it.executeUpdate(change) > 0) it.execute("VACUUM") }
        // Folds the journal in, and ends it: the copy is one file.
        connection.createStatement().use { it.execute("PRAGMA wal_checkpoint(TRUNCATE)") }
        Unit
    }

    // `immutable`: nothing writes to a copy, so SQLite makes no journal beside it to look at one.
    override fun formatIfWhole(copy: File): Long? = whileFilesAreReleased(report) {
        connect("${copy.absoluteFile.toURI()}?immutable=1").use { connection ->
            if (connection.one("PRAGMA integrity_check") == "ok") connection.one("PRAGMA user_version")?.toLong() else null
        }
    }

    override fun compact(file: File) = whileFilesAreReleased(report) {
        connect(file.absolutePath, forWriting()).use { connection ->
            connection.createStatement().use { it.execute("VACUUM") }
            // The first column says whether someone kept it from emptying the journal.
            if (connection.one("PRAGMA wal_checkpoint(TRUNCATE)") != "0") throw SQLException("the journal is in use")
            // Left by a version that kept another kind of journal. With this kind SQLite reads no other.
            if (connection.one("PRAGMA journal_mode") == "wal") File(file.path + "-journal").delete()
            Unit
        }
    }

    override fun damaged(file: File): Boolean = whileFilesAreReleased(report) {
        try {
            connect(file.absolutePath, forWriting()).use { it.one("PRAGMA integrity_check") != "ok" }
        } catch (e: SQLiteException) {
            if (e.errorCode != SQLiteErrorCode.SQLITE_CORRUPT.code && e.errorCode != SQLiteErrorCode.SQLITE_NOTADB.code) throw e
            true
        }
    }

    private fun forWriting() = Properties().apply { setProperty("busy_timeout", "15000"); setProperty("secure_delete", "true") }

    private fun connect(file: String, properties: Properties = Properties()): Connection = DriverManager.getConnection("jdbc:sqlite:$file", properties)

    private fun Connection.one(sql: String): String? = createStatement().use { statement -> statement.executeQuery(sql).use { if (it.next()) it.getString(1) else null } }
}
