package dev.reflux.library

import java.sql.SQLException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** B-193: opening the library right after a process that was ended by force can meet files that are not released yet. */
class ReleasedFilesTest {
    private fun truncate() = SQLException("I/O error in the VFS layer while trying to truncate a file", null, 1546)

    @Test
    fun anOpeningThatCouldNotCutAFileToSizeIsTriedAgainShortly() {
        var calls = 0
        val waited = mutableListOf<Long>()
        val told = mutableListOf<String>()
        val result = whileFilesAreReleased(told::add, pause = waited::add) { if (++calls < 3) throw truncate() else "opened" }
        assertEquals("opened", result)
        assertEquals(3, calls)
        assertEquals(2, waited.size)
        assertTrue(waited.sum() < 1_000, "a person waits well under a second: $waited")
        assertEquals(2, told.size)
        assertTrue(told.none { "/" in it || "\\" in it }, "no path is logged: $told")
    }

    @Test
    fun whatKeepsFailingIsThrownAsItWasAfterAFewTries() {
        var calls = 0
        val pauses = mutableListOf<Long>()
        assertFailsWith<SQLException> { whileFilesAreReleased(pause = pauses::add) { calls++; throw truncate() } }
        assertEquals(6, calls)
        assertTrue(pauses.sum() <= 2_000, "bounded: $pauses")
    }

    @Test
    fun noOtherErrorIsTriedAgain() {
        var calls = 0
        assertFailsWith<SQLException> { whileFilesAreReleased(pause = { }) { calls++; throw SQLException("busy", null, 5) } }
        assertFailsWith<IllegalStateException> { whileFilesAreReleased(pause = { }) { calls++; error("other") } }
        assertEquals(2, calls)
    }

    @Test
    fun theLibraryOpensThroughIt() {
        val file = java.nio.file.Files.createTempDirectory("reflux-released").resolve("library.db")
        val told = mutableListOf<String>()
        LibraryDatabase.open(file, report = told::add)
        assertTrue(told.isEmpty())
    }
}
