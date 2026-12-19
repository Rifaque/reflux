package dev.reflux.library

import dev.reflux.core.model.MediaId
import java.nio.file.Files
import java.security.MessageDigest
import java.sql.DriverManager
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** A library from a newer Reflux is refused, untouched; the current one opens; an older one is migrated. */
class LibraryDowngradeTest {
    private val directory = Files.createTempDirectory("reflux-downgrade")
    private val file = directory.resolve("library.db")

    private fun setVersion(version: Long) = DriverManager.getConnection("jdbc:sqlite:$file").use { it.createStatement().use { sql -> sql.execute("PRAGMA user_version = $version") } }

    private fun sha() = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))

    @Test
    fun theCurrentLibraryOpensAndOpensAgain() {
        Library(LibraryDatabase.open(file)) { 1 }.setSetting("kept", "yes")
        assertEquals("yes", Library(LibraryDatabase.open(file)) { 2 }.setting("kept"))
    }

    @Test
    fun anOlderLibraryIsMigrated() {
        LibraryDatabase.open(file)
        DriverManager.getConnection("jdbc:sqlite:$file").use { connection ->
            connection.createStatement().use { sql ->
                shapeBeforeProfiles { sql.execute(it) }
                sql.execute("INSERT INTO item(id, kind, title, title_key, sort_key, added_at) VALUES ('m', 'MOVIE', 'Heat', 'heat', 'heat', 1)")
                sql.execute("INSERT INTO watch_state(item_id, position_ms, duration_ms, completed, play_count) VALUES ('m', 5, 10, 0, 1)")
                sql.execute("PRAGMA user_version = 7")
            }
        }
        assertEquals(5, Library(LibraryDatabase.open(file)) { 1 }.watchState(MediaId("m"))?.positionMs)
    }

    /** Migration 10 (background monitoring) adds its tables to a format-10 library and changes nothing that was there. */
    @Test
    fun aLibraryOfFormatTenGainsMonitoringAndKeepsItsRows() {
        Library(LibraryDatabase.open(file)) { 1 }.setSetting("kept", "yes")
        DriverManager.getConnection("jdbc:sqlite:$file").use { connection ->
            connection.createStatement().use { sql ->
                shapeBeforeMonitoring { sql.execute(it) }
                sql.execute("PRAGMA user_version = 10")
            }
        }
        assertEquals("yes", Library(LibraryDatabase.open(file)) { 2 }.setting("kept"))
        DriverManager.getConnection("jdbc:sqlite:$file").use { connection ->
            val tables = connection.createStatement().executeQuery("SELECT name FROM sqlite_master WHERE type = 'table' AND name LIKE 'monitor_%'").use { rows ->
                buildSet { while (rows.next()) add(rows.getString(1)) }
            }
            assertEquals(setOf("monitor_state", "monitor_known", "monitor_event", "monitor_event_key"), tables)
        }
    }

    @Test
    fun aNewerLibraryIsRefusedAndLeftExactlyAsItWas() {
        Library(LibraryDatabase.open(file)) { 1 }.setSetting("kept", "yes")
        setVersion(LibraryDatabase.schemaVersion + 1)
        // Settle the file (the write above may leave a journal to fold in) before taking its fingerprint.
        DriverManager.getConnection("jdbc:sqlite:$file").use { it.createStatement().use { sql -> sql.execute("PRAGMA wal_checkpoint(TRUNCATE)") } }
        val before = sha()
        val refused = assertFailsWith<NewerLibraryException> { LibraryDatabase.open(file) }
        assertEquals(LibraryDatabase.schemaVersion + 1, refused.found)
        assertEquals(LibraryDatabase.schemaVersion, refused.supported)
        assertTrue("newer version of Reflux" in refused.message!! && "untouched" in refused.message!!, refused.message)
        assertContentEquals(before, sha(), "not a byte of it changed")
        // And it still opens once this build is the newer one again.
        setVersion(LibraryDatabase.schemaVersion)
        assertEquals("yes", Library(LibraryDatabase.open(file)) { 2 }.setting("kept"))
    }
}
