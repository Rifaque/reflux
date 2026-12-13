package dev.reflux.library

import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.util.zip.GZIPInputStream
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * A library written by the published Beta 3 (QA-01; tools/qa/beta-3-library makes it): two profiles, one with a PIN, two folders,
 * a Jellyfin server each profile has its own account on, a film in two of its libraries, history, favorites, collections, a
 * correction, a pinned version and copies for offline. The media is made up.
 */
object Beta3Library {
    /** The format the published Beta 3 writes. */
    const val FORMAT = 8L

    const val ALEX = "default"
    const val SAM = "pc473f0facc25c79f"
    const val SAM_PIN = "2468"

    fun unpack(directory: Path = Files.createTempDirectory("reflux-beta-3")): Path = directory.resolve("library.db").also { file ->
        Beta3Library::class.java.getResourceAsStream("/beta-3/library.db.gz")!!.use { packed -> GZIPInputStream(packed).use { Files.copy(it, file) } }
        // The generator's seal stands in for Windows' credential store; the published Beta 3 writes this reference there.
        DriverManager.getConnection("jdbc:sqlite:$file").use { db -> db.createStatement().use { it.executeUpdate("UPDATE source SET config = replace(config, 'fixture:', 'keychain:v1:')") } }
    }

    /** What the fixture's PIN is checked with (the generator's FixturePinKey). */
    object Key : PinKey {
        override fun mac(data: ByteArray): ByteArray = Mac.getInstance("HmacSHA256").apply { init(SecretKeySpec("reflux-fixture".toByteArray(), "HmacSHA256")) }.doFinal(data)
        override fun randomBytes(count: Int) = ByteArray(count)
    }
}

/** Every row of every table of a library, read as it lies in the file: table, then rows, each a map of column to value. */
fun rowsOf(file: Path): Map<String, List<Map<String, Any?>>> = DriverManager.getConnection("jdbc:sqlite:$file").use { connection ->
    connection.createStatement().use { sql ->
        val tables = sql.executeQuery("SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' ORDER BY name").use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        tables.associateWith { table ->
            sql.executeQuery("SELECT * FROM \"$table\"").use { rows ->
                val columns = (1..rows.metaData.columnCount).map(rows.metaData::getColumnName)
                buildList { while (rows.next()) add(columns.associateWith { rows.getObject(it) }) }.sortedBy { it.toString() }
            }
        }
    }
}

fun formatOf(file: Path): Long = DesktopLibraryFiles.format(file.toFile())

/** What is in a directory, without the journal SQLite keeps beside the library itself. */
fun File.names(): Set<String> = listFiles().orEmpty().map { it.name }.toSet() - setOf("library.db-wal", "library.db-shm")
