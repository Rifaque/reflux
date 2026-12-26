package dev.reflux.desktop.setup

import dev.reflux.desktop.LinuxDesktopEntry
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.deleteExisting
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Reflux Setup's work on files, against a home folder of its own (AC-LINUX-04-5 to 8). */
class SetupEngineTest {
    private val root: Path = Files.createTempDirectory("setup-engine").toRealPath()
    private val home = root.resolve("home").createDirectories()
    private val data = home.resolve(".local/share")
    private val library = data.resolve("reflux").createDirectories()
    private val desktop = home.resolve("Desktop").createDirectories()
    private val places = SetupPlaces(home, data, library, desktop)
    private val folder = places.usualFolder
    private val steps = mutableListOf<String>()

    init {
        library.resolve("library.db").writeText("the library")
        library.resolve("downloads").createDirectories().resolve("film.mkv").writeText("a film")
    }

    @AfterTest
    fun clear() { root.toFile().deleteRecursively() }

    private fun image(version: String, vararg only: String): Path {
        val image = root.resolve("image-$version")
        val files = listOf("bin/Reflux", "lib/Reflux.png", "lib/app/reflux.jar", "lib/runtime/lib/libjvm.so") + only
        for (name in files) image.resolve(name).also { it.parent.createDirectories() }.writeText("$name of $version")
        image.resolve("bin/Reflux").toFile().setExecutable(true)
        return image
    }

    private fun engine(stopAt: String? = null, open: Boolean = false, free: Long = Long.MAX_VALUE, starts: String? = null) = SetupEngine(
        places, isOpen = { open }, starts = { starts }, freeBytes = { free },
        reached = { steps += it; if (it == stopAt) throw SetupEngine.StoppedDead() },
    )

    private fun put(version: String, engine: SetupEngine = engine(), choices: SetupChoices = SetupChoices()) = engine.install(image(version, "lib/app/only-in-$version.jar"), version, folder, choices)

    private fun works(version: String) {
        assertEquals("bin/Reflux of $version", folder.resolve("bin/Reflux").readText())
        assertTrue(folder.resolve("bin/Reflux").toFile().canExecute())
        assertTrue(folder.resolve("lib/app/only-in-$version.jar").exists())
        assertEquals(version, engine().installed()?.version)
        val sums = Files.readAllLines(folder.resolve(SetupEngine.MANIFEST)).associate { it.substringAfter("  ") to it.substringBefore("  ") }
        val there = SetupEngine.filesOf(folder).map { folder.relativize(it).joinToString("/") }.toSet() - SetupEngine.MANIFEST
        assertEquals(there, sums.keys, "every file is listed, and nothing else is there")
    }

    private fun nothingLeft() {
        assertEquals(emptyList(), Files.list(folder.parent).use { all -> all.map { it.fileName.toString() }.filter { it.startsWith(".reflux-") }.toList() })
        assertFalse(places.journal.exists())
        libraryUntouched()
    }

    private fun libraryUntouched() {
        assertEquals("the library", library.resolve("library.db").readText())
        assertEquals("a film", library.resolve("downloads/film.mkv").readText())
    }

    @Test
    fun aNewRefluxIsThereWithItsMenuEntry() {
        assertNull(engine().installed())
        put("1")
        works("1")
        nothingLeft()
        val entry = places.entry.readText()
        assertTrue(LinuxDesktopEntry.starts(entry, folder), entry)
        assertTrue("Actions=uninstall;" in entry && "--setup --uninstall" in entry)
        assertFalse(desktop.resolve("reflux.desktop").exists(), "a shortcut only where it was asked for")
    }

    @Test
    fun anUpdateLeavesNothingOfTheOldOneButWhatIsSomebodys() {
        put("1")
        folder.resolve("lib/notes.txt").writeText("mine")
        folder.resolve("lib/app/only-in-2.jar").writeText("mine too")
        engine().install(image("2", "lib/app/only-in-2.jar"), "2", folder, SetupChoices())
        assertFalse(folder.resolve("lib/app/only-in-1.jar").exists())
        assertEquals("mine", folder.resolve("lib/notes.txt").readText())
        assertEquals("lib/app/only-in-2.jar of 2", folder.resolve("lib/app/only-in-2.jar").readText())
        val kept = Files.list(folder.resolve("lib/app")).use { all -> all.filter { ".kept-" in it.fileName.toString() }.toList() }
        assertEquals("mine too", kept.single().readText())
        nothingLeft()
    }

    /** AC-LINUX-04-6: stopped at each step, as by the power. Then the old or the new one works, and the next Setup finishes. */
    @Test
    fun stoppedAtEachStepARefluxThatWorksIsThere() {
        put("1"); steps.clear(); put("2")
        val every = steps.toList()
        assertEquals(10, every.size, every.toString())
        for ((n, step) in every.withIndex()) {
            val old = "old$n"; val new = "new$n"
            put(old)
            assertFailsWith<SetupEngine.StoppedDead>(step) { put(new, engine(stopAt = step)) }
            libraryUntouched()
            val swapped = every.indexOf("new one in place")
            assertEquals(if (n < swapped) SetupRecovery.PUT_BACK else SetupRecovery.FINISHED, engine().recover(), step)
            works(if (n < swapped) old else new)
            nothingLeft()
            assertEquals(SetupRecovery.NOTHING, engine().recover())
        }
    }

    @Test
    fun aFirstInstallationStoppedLeavesNothingOrReflux() {
        put("0"); val every = steps.toList(); engine().uninstall()
        for (step in every) {
            assertFailsWith<SetupEngine.StoppedDead>(step) { put("1", engine(stopAt = step)) }
            if (engine().recover() == SetupRecovery.FINISHED) { works("1"); engine().uninstall() }
            assertFalse(folder.exists(), step)
            nothingLeft()
        }
    }

    @Test
    fun aRemovalStoppedIsFinishedByTheNext() {
        put("0"); steps.clear(); engine().uninstall(); val every = steps.toList()
        assertEquals(3, every.size)
        for (step in every) {
            put("1", choices = SetupChoices(inMenu = true, onDesktop = true))
            assertFailsWith<SetupEngine.StoppedDead>(step) { engine(stopAt = step).uninstall() }
            assertEquals(SetupRecovery.REMOVED, engine().recover(), step)
            assertFalse(folder.exists() || places.entry.exists() || places.record.exists() || desktop.resolve("reflux.desktop").exists(), step)
            libraryUntouched()
        }
    }

    @Test
    fun removedRefluxLeavesTheLibraryAndWhatIsSomebodys() {
        put("1")
        folder.resolve("mine.txt").writeText("mine")
        val engine = engine()
        engine.uninstall()
        assertEquals(listOf("mine.txt"), Files.list(folder).use { all -> all.map { it.fileName.toString() }.toList() })
        assertTrue(engine.notes.single().contains("left in"))
        assertFalse(places.entry.exists())
        libraryUntouched()
        assertNull(engine().installed())
    }

    @Test
    fun cancelledFullOrNotStartingNothingHasChanged() {
        put("1")
        var asked = 0
        assertFailsWith<SetupCancelled> { engine().install(image("2"), "2", folder, SetupChoices(), cancelled = { ++asked > 3 }) }
        works("1"); nothingLeft()
        assertTrue("MB is free" in assertFailsWith<SetupProblem> { put("2", engine(free = 1000)) }.message!!)
        works("1"); nothingLeft()
        assertTrue("does not start" in assertFailsWith<SetupProblem> { put("2", engine(starts = "no.")) }.message!!)
        works("1"); nothingLeft()
        assertTrue("is open" in assertFailsWith<SetupProblem> { put("2", engine(open = true)) }.message!!)
        assertTrue("is open" in assertFailsWith<SetupProblem> { engine(open = true).uninstall() }.message!!)
        works("1"); nothingLeft()
    }

    @Test
    fun aFolderThatIsNotRefluxsIsRefused() {
        val other = home.resolve("films").createDirectories().also { it.resolve("a.mkv").writeText("film") }
        val file = home.resolve("file").also { it.writeText("x") }
        for (wanted in listOf(home, root.root, other, file, library, library.resolve("in"), data, home.resolve("100%"), Path.of("reflux"), places.state)) {
            assertNotNull(engine().folderProblem(wanted), "$wanted")
            assertFailsWith<SetupProblem>("$wanted") { engine().install(image("1"), "1", wanted, SetupChoices()) }
        }
        assertEquals("film", other.resolve("a.mkv").readText())
        assertNull(engine().folderProblem(home.resolve("empty").createDirectories()))
        put("1")
        assertTrue("already installed" in engine().folderProblem(home.resolve("elsewhere"))!!)
        assertNull(engine().folderProblem(folder))
    }

    @Test
    fun anEntryThatIsNotRefluxsIsLeft() {
        places.entry.parent.createDirectories()
        places.entry.writeText("[Desktop Entry]\nName=Mine\n")
        val engine = engine()
        put("1", engine)
        assertEquals("[Desktop Entry]\nName=Mine\n", places.entry.readText())
        assertTrue(engine.notes.single().contains("not Reflux's own"))
        engine().uninstall()
        assertTrue(places.entry.exists())
    }

    @Test
    fun theChoicesAreKeptToAndTakenBack() {
        put("1", choices = SetupChoices(inMenu = false, onDesktop = true))
        assertFalse(places.entry.exists())
        assertTrue(desktop.resolve("reflux.desktop").exists())
        assertEquals(SetupChoices(inMenu = false, onDesktop = true), engine().installed()?.choices)
        put("2", choices = SetupChoices(inMenu = true, onDesktop = false))
        assertTrue(places.entry.exists())
        assertFalse(desktop.resolve("reflux.desktop").exists())
    }

    /** A note that does not read as Setup's own is not acted on: nothing is deleted on its word. */
    @Test
    fun aNoteThatIsNotSetupsDeletesNothing() {
        val other = home.resolve("films").createDirectories().also { it.resolve("a.mkv").writeText("film") }
        places.state.createDirectories()
        for (stage in listOf("COPYING", "SWAPPING", "FINISHING")) {
            val at = { path: Path -> path.toString().replace("\\", "\\\\") }
            places.journal.writeText("stage=$stage\nfolder=${at(folder)}\nnew=${at(other)}\nold=${at(other)}\n")
            assertEquals(SetupRecovery.NOTHING, engine().recover())
        }
        assertEquals("film", other.resolve("a.mkv").readText())
        val listed = root.resolve("listed").createDirectories().also { it.resolve(SetupEngine.MANIFEST).writeText("00  ../films/a.mkv\n00  /etc/passwd\n00  a/../../b\n00  ok/file\n") }
        assertEquals(listOf("ok/file"), SetupEngine.listed(listed))
    }

    /** A file gone, one changed, the launcher gone, the list itself gone: each is put right, and what somebody put there stays. */
    @Test
    fun repairingPutsBackWhatIsWrongAndKeepsWhatIsSomebodys() {
        put("1")
        val payload = image("1", "lib/app/only-in-1.jar")
        folder.resolve("mine.txt").writeText("mine")
        assertEquals(0, engine().repair(payload, "1"))
        places.entry.deleteExisting()
        assertEquals(0, engine().repair(payload, "1"))
        assertTrue(places.entry.exists(), "the menu entry is written again")
        for ((what, wrong) in listOf(listOf("lib/app/reflux.jar") to 1, listOf("bin/Reflux", "lib/Reflux.png") to 2, listOf(SetupEngine.MANIFEST) to 1)) {
            what.forEach { folder.resolve(it).deleteExisting() }
            if (SetupEngine.MANIFEST in what) assertTrue("Repair" in assertFailsWith<SetupProblem> { engine().uninstall() }.message!!)
            assertEquals(wrong, engine().repair(payload, "1"), what.toString())
            assertEquals("mine", folder.resolve("mine.txt").readText())
            folder.resolve("mine.txt").deleteExisting()
            works("1")
            folder.resolve("mine.txt").writeText("mine")
            nothingLeft()
        }
        folder.resolve("lib/Reflux.png").writeText("broken")
        assertFailsWith<SetupEngine.StoppedDead> { engine(stopAt = "old one aside").repair(payload, "1") }
        assertEquals(1, engine().repair(payload, "1"), "stopped in the middle, the next one repairs it")
        assertFailsWith<SetupProblem> { engine().repair(image("2"), "2") }
        assertFailsWith<SetupProblem> { engine().repair(folder, "1") }
    }

    @Test
    fun oneSetupAtATime() {
        engine().alone { assertTrue("already open" in assertFailsWith<SetupProblem> { engine().alone { } }.message!!) }
        engine().alone { }
    }
}
