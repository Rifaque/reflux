package dev.reflux.android.engine

import android.database.sqlite.SQLiteDatabase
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

    override fun settled(file: File, copying: () -> Unit) = open(file, SQLiteDatabase.OPEN_READWRITE).use { database ->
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

    /** With a handler that does nothing about damage: the platform's own deletes the file. */
    private fun open(file: File, mode: Int): SQLiteDatabase =
        SQLiteDatabase.openDatabase(file.path, null, mode or SQLiteDatabase.NO_LOCALIZED_COLLATORS) { }
}
