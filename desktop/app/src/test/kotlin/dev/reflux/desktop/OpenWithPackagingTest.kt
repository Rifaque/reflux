package dev.reflux.desktop

import java.io.File
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * SRC-08: Reflux cannot yet play a file that is not in the library, so no package offers it under "Open with" for one: a
 * registration would promise what the app does not do. A file handed to it anyway is answered in words and leads to Sources
 * (OpenFromOutsideTest).
 */
class OpenWithPackagingTest {
    @Test
    fun theLinuxEntriesOfferNoFileType() {
        val deb = File("packaging/linux/deb/reflux.desktop").readLines()
        val archive = LinuxDesktopEntry.entry(Path.of("/opt/reflux"))!!.lines()
        val script = File("packaging/linux/install-desktop-entry").readLines()
        for (lines in listOf(deb, archive, script)) {
            assertTrue(lines.none { it.trim().startsWith("MimeType=") }, "no file type is claimed")
            val exec = lines.single { it.trim().startsWith("Exec=") }
            assertTrue(listOf("%F", "%f", "%U", "%u").none { it in exec }, "no file is asked for: $exec")
        }
    }

    @Test
    fun theWindowsInstallerRegistersNoVideoType() {
        val script = File("packaging/windows/reflux.iss").readText()
        assertTrue("OpenWithList" !in script && "SupportedTypes" !in script, "no extension lists Reflux")
        assertTrue("UserChoice" !in script)
    }

    @Test
    fun theAndroidAppTakesNoViewOfAVideo() {
        val manifest = File("../../android/app/src/main/AndroidManifest.xml").readText()
        assertTrue("android:mimeType=\"video/" !in manifest && "application/x-matroska" !in manifest, "no video filter")
    }
}
