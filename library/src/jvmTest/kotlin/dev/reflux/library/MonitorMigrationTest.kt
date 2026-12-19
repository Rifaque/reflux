package dev.reflux.library

import dev.reflux.core.model.ProfileId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** BG-01, AC-BG-01-2: the library the published Beta 3 wrote gains the monitor's tables, empty, and an upgrade announces nothing. */
class MonitorMigrationTest {
    private val file = Beta3Library.unpack()
    private val library = Library(LibraryDatabase.open(file)) { 1_800_000_000_000 }

    @Test
    fun theTablesAreAddedEmptyAndNothingElseChanges() {
        val after = rowsOf(file)
        for (table in listOf("monitor_state", "monitor_known", "monitor_event", "monitor_event_key")) assertEquals(emptyList(), after[table], table)
        assertTrue(formatOf(file) > Beta3Library.FORMAT)
    }

    @Test
    fun turningItOnAfterTheUpgradeTakesTheLibraryAsItIsAndTellsNothing() {
        val alex = ProfileId(Beta3Library.ALEX)
        assertEquals(false, library.monitoringWanted(), "off by default")
        library.enableNotifications(alex)
        assertTrue(library.monitoringWanted())
        val facts = library.sources().filter { it.type != "downloads" }.flatMap { library.monitorFacts(it.id) }
        assertTrue(facts.isNotEmpty())
        val known = library.knownWork()
        assertTrue(facts.all { known.has(it.versionKey) && known.has(it.workKnownKey) })
        assertEquals(emptyList(), library.newsHistory(alex))
    }
}
