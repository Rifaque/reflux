package dev.reflux.android.engine

import android.database.sqlite.SQLiteDatabase
import dev.reflux.library.LibraryFiles
import java.io.File

/** The library's file, seen by Android's SQLite, for the copy made before its format changes (UPD-09; [dev.reflux.library.LibraryBackup]). */
internal object AndroidLibraryFiles : LibraryFiles {
    override fun format(file: File): Long = open(file, SQLiteDatabase.OPEN_READONLY).use { it.version.toLong() }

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
