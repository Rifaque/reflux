package dev.reflux.android.engine

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteDatabaseCorruptException
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteReadOnlyDatabaseException
import dev.reflux.library.LibraryFiles
import java.io.File

/** The library's file, seen by Android's SQLite, for the copy made before its format changes (UPD-09; [dev.reflux.library.LibraryBackup]). */
internal object AndroidLibraryFiles : LibraryFiles {
    /**
     * Read without writing, so that a newer library is left as it is. Where Reflux was ended in the middle of a write, SQLite has
     * to undo that write before anything can be read, and a connection that only reads may not: the library could then never be
     * opened again (B-233). Opening it to write undoes it, as the Reflux that was writing would have.
     */
    override fun format(file: File): Long = try {
        open(file, SQLiteDatabase.OPEN_READONLY).use { it.version.toLong() }
    } catch (_: SQLiteReadOnlyDatabaseException) {
        open(file, SQLiteDatabase.OPEN_READWRITE).use { it.version.toLong() }
    }

    // With write-ahead logging, as the library is opened: without it Android would first try to change the library's journal.
    override fun settled(file: File, copying: () -> Unit) = open(file, SQLiteDatabase.OPEN_READWRITE or SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING).use { database ->
        database.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() }
        // The write lock: what is copied is one moment of the library.
        database.beginTransactionNonExclusive()
        try {
            copying()
        } finally {
            database.endTransaction()
        }
    }

    override fun rewrite(copy: File, change: String) = open(copy, SQLiteDatabase.OPEN_READWRITE).use { database ->
        if (database.compileStatement(change).use { it.executeUpdateDelete() } > 0) database.execSQL("VACUUM")
        database.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() }
        Unit
    }

    override fun formatIfWhole(copy: File): Long? = open(copy, SQLiteDatabase.OPEN_READONLY).use { database ->
        val whole = database.rawQuery("PRAGMA integrity_check", null).use { it.moveToFirst() && it.getString(0) == "ok" }
        if (whole) database.version.toLong() else null
    }

    override fun compact(file: File) = open(file, SQLiteDatabase.OPEN_READWRITE or SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING).use { database ->
        database.overwriteDeleted()
        database.execSQL("VACUUM")
        // The first column says whether someone kept it from emptying the journal.
        val emptied = database.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() && it.getInt(0) == 0 }
        if (!emptied) throw SQLiteException("the journal is in use")
        // Left by a version that kept another kind of journal. With this kind SQLite reads no other.
        val logged = database.rawQuery("PRAGMA journal_mode", null).use { it.moveToFirst() && it.getString(0) == "wal" }
        if (logged) File(file.path + "-journal").delete()
        Unit
    }

    override fun damaged(file: File): Boolean = try {
        open(file, SQLiteDatabase.OPEN_READWRITE or SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING).use { database ->
            database.rawQuery("PRAGMA integrity_check", null).use { !it.moveToFirst() || it.getString(0) != "ok" }
        }
    } catch (_: SQLiteDatabaseCorruptException) {
        true // also a file that is no library at all
    }

    /** With a handler that does nothing about damage: the platform's own deletes the file. */
    private fun open(file: File, mode: Int): SQLiteDatabase =
        SQLiteDatabase.openDatabase(file.path, null, mode or SQLiteDatabase.NO_LOCALIZED_COLLATORS) { }
}

/** What is deleted or replaced on the connection that writes is overwritten. Set on it after write-ahead logging, which makes it anew. */
internal fun SQLiteDatabase.overwriteDeleted() = rawQuery(OVERWRITE_DELETED, null).use { it.moveToFirst(); Unit }

internal const val OVERWRITE_DELETED = "PRAGMA secure_delete = ON"
