package dev.reflux.desktop.setup

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Setup in a terminal: what it asks, what it does without anybody to ask, and that nothing is replaced or removed unasked. */
class SetupCommandTest {
    private val root: Path = Files.createTempDirectory("setup-command").toRealPath()
    private val home = root.resolve("home").createDirectories()
    private val library = home.resolve(".local/share/reflux").createDirectories().also { it.resolve("library.db").writeText("the library") }
    private val places = SetupPlaces(home, home.resolve(".local/share"), library, null)
    private val computer = SetupComputer("Fedora 45", listOf("fedora"), "ID=fedora", readOnly = false, desktop = "", session = "tty", asRoot = false)
    private var others: List<SetupOther> = emptyList()
    private var packages: SetupPackage? = null
    private var libmpv = true
    private var open = false
    private val said = mutableListOf<String>()
    private val ran = mutableListOf<List<String>>()
    private val file = places.usualFolder.resolve("lib/Reflux.png")

    @AfterTest
    fun clear() { root.toFile().deleteRecursively() }

    private fun image(version: String): Path = root.resolve("image-$version").also { image ->
        for (name in listOf("bin/Reflux", "lib/Reflux.png")) image.resolve(name).also { it.parent.createDirectories() }.writeText("$name of $version")
    }

    /** Setup of [version], asked [arguments]; [answers] is what the person types, or null for nobody there. */
    private fun setup(version: String, arguments: String, answers: List<String>? = null): Int {
        said.clear()
        val left = answers?.toMutableList()
        val terminal = SetupTerminal(said::add, ask = left?.let { { question -> said.add(question); it.removeFirstOrNull() } }, run = { ran.add(it); 0 to "" })
        val engine = SetupEngine(places, isOpen = { open }, starts = { null })
        return SetupCommand(engine, places, image(version), version, computer, terminal, { others }, { libmpv }, { packages }).run(arguments.split(' '))
    }

    private fun words() = said.joinToString("\n")

    @Test
    fun aNewOneIsInstalledWithEnterOrWithNobodyThere() {
        assertEquals(0, setup("1.0.0", "--terminal", listOf("q")))
        assertFalse(places.usualFolder.exists(), "left, nothing has changed")
        assertEquals(0, setup("1.0.0", "--terminal", listOf("")))
        assertTrue(file.exists(), words())
        setup("1.0.0", "--uninstall --yes")
        assertEquals(0, setup("1.0.0", "--terminal"))
        assertTrue(file.exists())
    }

    @Test
    fun whatIsThereIsNeverReplacedUnasked() {
        setup("1.0.0", "--install")
        assertEquals(1, setup("1.1.0", "--terminal"))
        assertTrue(listOf("--update", "--repair", "--reinstall", "--uninstall").all { it in words() }, words())
        assertEquals("lib/Reflux.png of 1.0.0", file.readText())
        assertEquals(0, setup("1.1.0", "--terminal", listOf("what", "q")))
        assertEquals("lib/Reflux.png of 1.0.0", file.readText())
        assertEquals(0, setup("1.1.0", "--terminal", listOf("")))
        assertEquals("lib/Reflux.png of 1.1.0", file.readText(), "Enter updates")
    }

    @Test
    fun theFourByNumberAndByName() {
        for ((first, repair, reinstall, uninstall) in listOf(listOf("", "2", "3", "4"), listOf("", "--repair", "--reinstall", "--uninstall --yes"))) {
            fun ask(what: String) = if (what.startsWith("--")) setup("1.0.0", what) else setup("1.0.0", "--terminal", listOf(what, "yes"))
            assertEquals(0, setup("1.0.0", "--install"))
            file.writeText("broken")
            assertEquals(0, ask(first.ifEmpty { "--update" }))
            assertTrue("nothing to update" in words())
            assertEquals("broken", file.readText(), "an update to the same version changes nothing")
            assertEquals(0, ask(repair))
            assertTrue("1 file was missing or changed" in words(), words())
            assertEquals("lib/Reflux.png of 1.0.0", file.readText())
            assertEquals(0, ask(repair))
            assertTrue("as it should be" in words(), words())
            file.writeText("broken")
            assertEquals(0, ask(reinstall))
            assertEquals("lib/Reflux.png of 1.0.0", file.readText())
            assertEquals(0, ask(uninstall))
            assertFalse(places.usualFolder.exists(), words())
            assertEquals("the library", library.resolve("library.db").readText())
        }
    }

    /** Handed the update by a Reflux that closes for it (DesktopInstaller): what came of it is in the report, and Reflux is opened either way. */
    @Test
    fun afterRefluxHasClosedItUpdatesSaysSoAndOpensIt() {
        val engine = SetupEngine(places, isOpen = { open }, starts = { null })
        val report = root.resolve("a report"); val opened = mutableListOf<Path>()
        fun after(version: String, files: Path?) = SetupCommand(
            engine, places, files, version, computer, SetupTerminal(said::add, ask = null, run = { ran.add(it); 0 to "" }), { others }, { true }, { packages }, patienceMs = 100, open = opened::add,
        ).run(listOf("--update", "--after-close", "--report=$report"))
        setup("1.0.0", "--install")
        assertEquals(0, after("1.1.0", image("1.1.0")))
        assertEquals("1.1.0", engine.installed()?.version)
        assertTrue(report.readText().startsWith("done="))
        assertEquals(0, after("1.2.0", null))
        assertTrue(report.readText().startsWith("problem="), report.readText())
        assertEquals("1.1.0", engine.installed()?.version)
        assertEquals(listOf(places.usualFolder, places.usualFolder), opened)
    }

    @Test
    fun uninstallingNeedsAYes() {
        setup("1.0.0", "--install")
        assertEquals(1, setup("1.0.0", "--uninstall"), "nobody to ask")
        assertEquals(0, setup("1.0.0", "--uninstall", listOf("y")))
        assertEquals(0, setup("1.0.0", "--terminal --yes", listOf("4", "")), "chosen from the list it is asked in any case")
        assertTrue(file.exists())
        open = true
        assertEquals(1, setup("1.0.0", "--uninstall --yes"))
        assertTrue("is open" in words())
        assertTrue(file.exists())
    }

    @Test
    fun anOlderOneIsNotPutOverANewer() {
        setup("1.1.0", "--install")
        assertEquals(0, setup("1.0.0", "--update"))
        assertTrue("newer" in words())
        for (task in listOf("--install", "--repair", "--reinstall")) assertEquals(1, setup("1.0.0", task), task)
        assertEquals("lib/Reflux.png of 1.1.0", file.readText())
        assertEquals(0, setup("1.0.0", "--reinstall --allow-older"))
    }

    @Test
    fun whatIsNotThereIsSaid() {
        for (task in listOf("--update", "--repair", "--reinstall", "--uninstall --yes")) assertEquals(1, setup("1.0.0", task), task)
        assertEquals(2, setup("1.0.0", "--update --repair"), "two at once")
        assertEquals(2, setup("1.0.0", "--upgrade"))
        assertEquals(0, setup("1.0.0", "--help"))
        assertFalse(places.usualFolder.exists())
    }

    @Test
    fun forEveryoneThePackageManagerIsAsked() {
        packages = SetupPackage.DNF
        assertEquals(0, setup("1.0.0", "--terminal", listOf("2")))
        assertEquals(listOf("/usr/bin/pkexec", "/usr/bin/dnf", "install", "-y"), ran.last().take(4))
        others = listOf(SetupOther.Package("DNF", "sudo dnf remove reflux", "1.0.0-1"))
        assertEquals(1, setup("1.0.0", "--install"), "two would share one menu entry")
        ran.clear()
        assertEquals(0, setup("1.0.0", "--update"))
        assertEquals(emptyList(), ran, "the same version")
        assertEquals(0, setup("1.1.0", "--update")); assertEquals("install", ran.last()[2])
        assertEquals(0, setup("1.0.0", "--repair")); assertEquals("reinstall", ran.last()[2])
        assertEquals(0, setup("1.0.0", "--reinstall")); assertEquals("reinstall", ran.last()[2])
        assertEquals(1, setup("0.9.0", "--reinstall"))
        assertEquals(0, setup("1.0.0", "--uninstall --yes")); assertEquals("remove", ran.last()[2])
        packages = null
        assertEquals(1, setup("1.0.0", "--uninstall --yes"), "no way to ask it")
        assertFalse(places.usualFolder.exists())
    }

    @Test
    fun libmpvIsOfferedOnceAndNamedOtherwise() {
        libmpv = false
        assertEquals(0, setup("1.0.0", "--install"))
        assertTrue("mpv" in said.last())
        assertEquals(emptyList(), ran, "nothing is installed unasked")
    }
}
