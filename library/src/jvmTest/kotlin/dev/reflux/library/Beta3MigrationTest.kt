package dev.reflux.library

import dev.reflux.core.model.MediaId
import dev.reflux.core.model.ProfileId
import dev.reflux.core.offline.OfflineReason
import dev.reflux.core.profile.PinCheck
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * QA-01: the library the published Beta 3 wrote, brought to this build's format. Every row of it is expected again, column by
 * column. A migration that means to change one says so in [meant], so that nothing changes by accident.
 */
class Beta3MigrationTest {
    private val file = Beta3Library.unpack()
    private val before = rowsOf(file)
    private val library = Library(LibraryDatabase.open(file)) { 1_800_000_000_000 }

    /** `table.column` whose values a migration changes on purpose, each with the migration that does. */
    private val meant = emptySet<String>()

    @Test
    fun everyRowOfItComesThrough() {
        val after = rowsOf(file)
        assertTrue(before.values.sumOf { it.size } > 150, "the fixture is not empty")
        for ((table, rows) in before) {
            val columns = rows.firstOrNull()?.keys.orEmpty().filter { "$table.$it" !in meant }
            fun List<Map<String, Any?>>.compared() = map { row -> columns.map { it to row[it] } }.sortedBy { it.toString() }
            assertEquals(rows.compared(), assertNotNull(after[table], "the table $table is still there").compared(), table)
        }
    }

    @Test
    fun eachProfileHasWhatWasItsOwnAndNothingElse() {
        assertEquals(listOf("Alex", "Sam"), library.profiles().map { it.name })
        assertEquals(Beta3Library.ALEX, library.activeProfile().value)
        val alex = seen()
        library.switchProfile(ProfileId(Beta3Library.SAM))
        val sam = seen()
        assertEquals(listOf("copper\n4k movies", "orchard"), listOf(alex.searches, sam.searches))
        assertEquals(setOf("Rainy evenings", "Unwatched 4K"), alex.collections)
        assertEquals(setOf("Sam's list"), sam.collections)
        assertTrue(alex.favorites.isNotEmpty() && sam.favorites.isNotEmpty() && alex.favorites != sam.favorites)
        assertTrue(alex.servers.single() != sam.servers.single(), "each has its own account on the server")
        val copperSky = MediaId("me839f38dbf7a310c")
        assertEquals(2_460_000L, library.watchState(copperSky, ProfileId(Beta3Library.ALEX))?.positionMs)
        assertEquals(420_000L, library.watchState(copperSky, ProfileId(Beta3Library.SAM))?.positionMs)
        assertNull(library.watchState(MediaId("m78579593b3b7cae6"), ProfileId(Beta3Library.SAM)), "Alex watched it, Sam did not")
    }

    /** PROF-09: both copies in the fixture are Alex's account's, one of them of a film Sam has from the shared folder. */
    @Test
    fun anothersDownloadsAreNotSeen() {
        val (alex, sam) = ProfileId(Beta3Library.ALEX) to ProfileId(Beta3Library.SAM)
        library.queries.setDownloadState("DOWNLOADING", null, 1, library.downloads().first().id)
        val works = library.downloads().map { it.itemId }.distinct()
        assertEquals(2, library.visibleDownloads().size)
        assertTrue(works.all { library.downloadsOf(it).isNotEmpty() })
        assertTrue(library.offlineRequest(works.first(), OfflineReason.CHOSEN, { null }).pending)
        library.switchProfile(sam)
        assertEquals(emptyList(), library.visibleDownloads())
        assertTrue(works.all { library.downloadsOf(it).isEmpty() })
        for (work in works) assertTrue(library.offlineRequest(work, OfflineReason.CHOSEN, { null }).pending.not(), "that $alex is fetching it is not told")
    }

    /** LIB-01 and LIB-11: each version keeps the one library that was known, and gets the server's date from what was stored. */
    @Test
    fun whatWasStoredSaysTheLibraryAndTheDate() {
        val after = rowsOf(file)
        val versions = after.getValue("version")
        val sections = after.getValue("version_section").map { it["version_id"] to it["section_id"] }.toSet()
        assertEquals(before.getValue("version").filter { it["library_section"] != null }.map { it["id"] to it["library_section"] }.toSet(), sections)
        assertTrue(sections.isNotEmpty())
        val jellyfin = before.getValue("source").filter { it["type"] == "jellyfin" }.map { it["id"] }
        val copies = before.getValue("source").filter { it["type"] == "downloads" }.map { it["id"] }
        val served = versions.filter { it["source_id"] in jellyfin && (it["modified_at"] as Number).toLong() > 0 }
        assertTrue(served.isNotEmpty())
        assertTrue(served.all { it["source_added_at"] == it["modified_at"] })
        assertTrue(versions.filter { it["source_id"] in copies }.all { it["source_added_at"] == null })
    }

    /** AC-LIB-11-4: the newest by the server's own date comes first, with no server to ask. */
    @Test
    fun recentlyAddedIsInTheServersOrderWithoutAskingIt() {
        val dates = library.queries.datesAdded(null, null, null, -1).executeAsList()
        val dated = dates.mapNotNull { it.dated_at }
        assertTrue(dated.size > 2 && dated.distinct().size > 1, "the fixture has dates: $dates")
        assertEquals(dated.sortedDescending(), dated)
        assertEquals(dates.map { it.owner }, library.recentlyAdded(100).map { it.item.id.value })
    }

    private class Seen(val collections: Set<String>, val favorites: List<String>, val searches: String?, val servers: List<String>)

    private fun seen() = Seen(
        library.userCollections().map { it.name }.toSet(),
        library.favorites().map { it.item.id.value },
        library.profileSetting("recent_searches"),
        library.visibleSources().filter { it.type == "jellyfin" }.map { it.id.value },
    )

    @Test
    fun thePinIsStillTheSame() {
        val sam = ProfileId(Beta3Library.SAM)
        assertTrue(library.checkPin(sam, "0000", Beta3Library.Key) != PinCheck.Accepted)
        assertTrue(library.checkPin(sam, Beta3Library.SAM_PIN, Beta3Library.Key) == PinCheck.Accepted)
    }
}
