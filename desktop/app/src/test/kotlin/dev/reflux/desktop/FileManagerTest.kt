package dev.reflux.desktop

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** DOWN-10: what the system's file manager is asked. Nothing is opened here. */
class FileManagerTest {
    @Test
    fun aNameWithAQuoteStaysOneNameOnTheSessionBus() {
        val asked = FileManager.showItems(listOf(File("/films/It's a Film (2001).mkv"), File("/films/B.mkv")))
        val names = asked[asked.size - 2]
        assertTrue(names.startsWith("['file:/") && names.endsWith("B.mkv']"), names)
        assertTrue("It%27s%20a%20Film" in names, names)
        assertEquals(4, names.count { it == '\'' }, "two names, each between its own quotes")
        assertEquals("", asked.last(), "no start-up id")
    }

    @Test
    fun explorerIsGivenThePathByItself() {
        val asked = FileManager.explorer(File("C:/Films/A, B & C.mkv"))
        assertEquals("/select,", asked[1])
        assertFalse(asked[2].contains("select"))
        assertTrue(asked[2].endsWith("A, B & C.mkv"))
    }
}
