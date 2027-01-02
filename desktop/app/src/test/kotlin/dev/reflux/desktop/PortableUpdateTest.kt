package dev.reflux.desktop

import dev.reflux.core.update.InstallKind
import dev.reflux.core.update.ReleaseFile
import dev.reflux.ui.state.UpdateProblem
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

/** An update puts the new Reflux in the old one's place, or leaves the old one whole; and each kind of installation is handed to its own way. */
class PortableUpdateTest {
    private val root = Files.createTempDirectory("reflux-portable")
    private val folder = root.resolve("My Reflux")
    private val report = root.resolve("report")
    private val started = mutableListOf<ProcessBuilder>()

    @AfterTest
    fun clean() { root.toFile().deleteRecursively() }

    private fun put(path: String, text: String) { val file = folder.resolve(path); Files.createDirectories(file.parent); Files.writeString(file, text) }
    private fun said(path: String) = folder.resolve(path).let { if (Files.exists(it)) Files.readString(it) else null }

    private fun archive(vararg files: Pair<String, String>): Path = root.resolve("reflux-1.0.0-windows-x64.zip").also { target ->
        ZipOutputStream(Files.newOutputStream(target)).use { zip -> files.forEach { (name, text) -> zip.putNextEntry(ZipEntry(name)); zip.write(text.toByteArray()); zip.closeEntry() } }
    }

    private fun theOldOne() {
        put("Reflux.exe", "old program"); put("app/old.jar", "old"); put("runtime/java.dll", "old"); put("library/reflux.db", "a library someone keeps here"); put("notes.txt", "mine")
    }

    private val theNewOne = arrayOf("reflux-1.0.0-windows-x64/Reflux.exe" to "new program", "reflux-1.0.0-windows-x64/app/new.jar" to "new", "reflux-1.0.0-windows-x64/runtime/java.dll" to "new", "reflux-1.0.0-windows-x64/NOTICE.txt" to "notice")

    private fun portable() = PortableUpdate(folder, "Reflux.exe")

    @Test
    fun theNewOneTakesItsPlaceAndWhatIsNotRefluxStays() {
        theOldOne()
        assertNull(portable().problem())
        portable().begin(archive(*theNewOne), report) { started += it }
        assertEquals("old program", said("Reflux.exe"), "nothing is touched while Reflux runs")
        assertEquals(listOf("--finish-update", "--folder=$folder", "--report=$report"), started.single().command().drop(1).filter { !it.startsWith("--after=") })
        assertTrue(Path.of(started.single().command().first()).startsWith(folder.resolve(".update").resolve("helper")))
        assertTrue(portable().finish(null, report) { started += it })
        assertEquals("new program", said("Reflux.exe")); assertEquals("new", said("app/new.jar")); assertNull(said("app/old.jar")); assertEquals("notice", said("NOTICE.txt"))
        assertEquals("a library someone keeps here", said("library/reflux.db")); assertEquals("mine", said("notes.txt"))
        assertTrue(Files.readString(report).startsWith("done="))
        assertEquals(listOf(folder.resolve("Reflux.exe").toString()), started.last().command())
        portable().clear()
        assertFalse(Files.exists(folder.resolve(".update")))
    }

    @Test
    fun aStepThatFailsIsTakenBackWhole() {
        theOldOne()
        portable().begin(archive(*theNewOne), report) { started += it }
        // Something in the way of the runtime, after the application has changed places already.
        put(".update/old/runtime/in the way", "x")
        assertFalse(portable().finish(null, report, patienceMs = 300) { started += it })
        assertEquals("old program", said("Reflux.exe")); assertEquals("old", said("app/old.jar")); assertEquals("old", said("runtime/java.dll")); assertNull(said("app/new.jar"))
        assertTrue("Nothing was changed" in Files.readString(report))
        assertEquals(listOf(folder.resolve("Reflux.exe").toString()), started.last().command(), "the one that was there opens")
    }

    @Test
    fun anArchiveThatIsNoRefluxOrLeadsOutIsRefused() {
        theOldOne()
        assertFailsWith<UpdateProblem> { portable().begin(archive("x/readme.txt" to "x"), report) { started += it } }
        assertFailsWith<UpdateProblem> { portable().begin(archive("x/../../out.txt" to "x"), report) { started += it } }
        assertEquals(0, started.size)
        assertFalse(Files.exists(root.resolve("out.txt")))
        assertEquals("old program", said("Reflux.exe"))
    }

    // --- Which way each installation goes ---

    private val file = ReleaseFile("windows", "x64", "setup", "reflux-1.0.0-windows-x64.zip", "https://example.test/f", 1, "a".repeat(64))
    private val data = root.resolve("data")
    private fun installer(kind: InstallKind, running: String = "0.9.0") = DesktopInstaller(
        kind, folder, data, running, UpdateDownloads(data), portable = PortableUpdate(folder, "Reflux.exe"), start = { started += it },
    )

    private fun handed(kind: InstallKind): ProcessBuilder {
        Files.createDirectories(data); Files.writeString(data.resolve(file.name), "program")
        runBlocking { installer(kind).handOver(file, "1.0.0") }
        return started.last()
    }

    @Test
    fun setupOnWindowsIsToldToWaitToUpdateAndToOpenRefluxAgain() {
        val command = handed(InstallKind.WINDOWS_SETUP).command()
        assertEquals(data.resolve(file.name).toString(), command.first())
        assertEquals(listOf("/SP-", "/SILENT", "/SUPPRESSMSGBOXES", "/NORESTART", "/OPERATION=update", "/AFTERCLOSE=1", "/REPORT=${data.resolve("report")}"), command.drop(1))
    }

    @Test
    fun setupOnLinuxIsGivenAFolderOfItsOwn() {
        val asked = handed(InstallKind.LINUX_SETUP)
        assertEquals(listOf("--update", "--after-close", "--report=${data.resolve("report")}"), asked.command().drop(1))
        assertEquals("1", asked.environment()["APPIMAGE_EXTRACT_AND_RUN"])
        assertEquals(data.resolve("setup").toString(), asked.environment()["TMPDIR"])
    }

    @Test
    fun onlyTheVersionThatRunsSaysThatItWorked() = runBlocking {
        handed(InstallKind.WINDOWS_SETUP)
        Files.writeString(data.resolve("report"), "state=update\r\ndone=C:\\Reflux\r\n")
        assertNull(installer(InstallKind.WINDOWS_SETUP, running = "1.0.0").outcome("1.0.0"))
        assertFalse(Files.exists(data.resolve(file.name)), "what was downloaded is no longer needed")
        handed(InstallKind.WINDOWS_SETUP)
        Files.writeString(data.resolve("report"), "state=update\r\nproblem=A file of C:\\Users\\new can't be replaced.\r\n")
        assertEquals("A file of C:\\Users\\new can't be replaced.", installer(InstallKind.WINDOWS_SETUP).outcome("0.9.0"))
        assertTrue(Files.exists(data.resolve(file.name)), "kept, to try again")
        assertNull(installer(InstallKind.WINDOWS_SETUP).outcome("0.9.0"), "told once")
        handed(InstallKind.WINDOWS_SETUP); Files.deleteIfExists(data.resolve("report"))
        assertNotNull(installer(InstallKind.WINDOWS_SETUP).outcome("0.9.0"), "nothing reported is not a success")
        Unit
    }

    @Test
    fun whatAPackageManagerOrASandboxInstalledIsNotTouched() {
        val launcher = root.resolve("reflux/bin/Reflux")
        for (kind in InstallKind.entries) {
            val mine = DesktopInstaller.of(kind, launcher, data, "0.9.0", null) {}
            assertEquals(kind in setOf(InstallKind.WINDOWS_SETUP, InstallKind.WINDOWS_ZIP, InstallKind.LINUX_SETUP, InstallKind.LINUX_TARBALL), mine != null, "$kind")
        }
        assertNull(UpdateTrial.read(), "no build but one made to try updates believes another key")
    }
}
