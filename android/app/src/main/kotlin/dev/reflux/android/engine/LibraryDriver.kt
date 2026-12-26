package dev.reflux.android.engine

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.reflux.library.db.RefluxDatabase

/**
 * The library's driver on Android: the platform's SQLite, with write-ahead logging, as on the desktop.
 *
 * Without it there is one connection, and whoever reads waits for whoever writes. A scan writes in one transaction, which on a
 * television stick is seconds, and every page stood empty for as long (B-239). With it a read outside a transaction has a
 * connection of its own and sees the library as it was before the write. A transaction takes the write lock as it begins.
 *
 * [name] null keeps the library in memory, where there is nothing to log.
 */
fun libraryDriver(context: Context, name: String?): AndroidSqliteDriver = AndroidSqliteDriver(
    RefluxDatabase.Schema,
    context,
    name,
    callback = object : AndroidSqliteDriver.Callback(RefluxDatabase.Schema) {
        override fun onConfigure(db: SupportSQLiteDatabase) {
            super.onConfigure(db)
            if (name == null) return
            db.enableWriteAheadLogging()
            // What is deleted or replaced is overwritten, so that a connection sealed later is not left in the file (B-302).
            db.query(OVERWRITE_DELETED).use { it.moveToFirst() }
        }
    },
)
