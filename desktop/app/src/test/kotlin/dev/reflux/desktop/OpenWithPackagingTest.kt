package dev.reflux.desktop

import dev.reflux.core.intake.OpenRequests
import java.io.File
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** SRC-08: Reflux is offered under "Open with" for the videos it plays, takes no default, and what is handed over is a video. */
class OpenWithPackagingTest {
    private val mimeTypes = setOf("video/x-matroska", "video/mp4", "video/quicktime", "video/webm", "video/x-msvideo")

    @Test
    fun theLinuxEntriesOfferVideoAndAskForTheFiles() {
        val deb = File("packaging/linux/deb/reflux.desktop").readLines()
        val archive = LinuxDesktopEntry.entry(Path.of("/opt/reflux"))!!.lines()
        val script = File("packaging/linux/install-desktop-entry").readLines()
        for (lines in listOf(deb, archive, script)) {
            val mime = assertNotNull(lines.firstOrNull { it.trim().startsWith("MimeType=") }, "a MIME type line").trim().removePrefix("MimeType=").split(';').filter { it.isNotEmpty() }
            assertTrue(mime.containsAll(mimeTypes), mime.toString())
            assertTrue(mime.all { it.startsWith("video/") }, "only video, never a scheme or a document: $mime")
            assertTrue(lines.single { it.trim().startsWith("Exec=") }.trim().endsWith(" %F"), "the files come as arguments")
        }
    }

    @Test
    fun theWindowsInstallerOffersTheExtensionsAndSetsNoDefault() {
        val script = File("packaging/windows/reflux.iss").readText()
        assertTrue("[Registry]" in script)
        for (extension in OpenRequests.videoExtensions) {
            assertTrue("\\Classes\\.$extension\\OpenWithList\\{#Exe}" in script, extension)
            assertTrue("ValueName: \".$extension\"" in script, extension)
        }
        // A default is the person's choice (UserChoice is theirs alone, and an association written under a class would take it).
        assertTrue("UserChoice" !in script && "ValueData: \"{#Name}File\"" !in script)
        assertEquals(0, Regex("""Subkey: "Software\\Classes\\\.\w+"; ValueType: string; ValueData""").findAll(script).count(), "no extension is given a handler of its own")
    }
}
