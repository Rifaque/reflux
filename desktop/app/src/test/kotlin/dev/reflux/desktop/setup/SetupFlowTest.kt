package dev.reflux.desktop.setup

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.jetbrains.skia.EncodedImageFormat

/** Setup's course from page to page, with the real engine under it and a home folder of its own; and a picture of every page it shows. */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
class SetupFlowTest {
    private val root: Path = Files.createTempDirectory("setup-flow").toRealPath()
    private val home = root.resolve("home").createDirectories()
    private val library = home.resolve(".local/share/reflux").createDirectories().also { it.resolve("library.db").writeText("the library") }
    private val places = SetupPlaces(home, home.resolve(".local/share"), library, home.resolve("Desktop").createDirectories())
    private val computer = SetupComputer("Ubuntu 26.04 LTS", listOf("ubuntu", "debian"), "ID=ubuntu\nVERSION_ID=\"26.04\"\nID_LIKE=debian", readOnly = false, desktop = "ubuntu:GNOME", session = "wayland", asRoot = false)
    private var open = false
    private var libmpv = true
    private var others: List<SetupOther> = emptyList()
    private var packages: SetupPackage? = null
    private var answer: Pair<Int, String>? = 0 to ""
    private val ran = mutableListOf<List<String>>()
    private val opened = mutableListOf<Path>()
    private val copied = mutableListOf<String>()
    private var closed = 0

    @AfterTest
    fun clear() { root.toFile().deleteRecursively() }

    private fun image(version: String): Path = root.resolve("image-$version").also { image ->
        for (name in listOf("bin/Reflux", "lib/Reflux.png")) image.resolve(name).also { it.parent.createDirectories() }.writeText("$name of $version")
    }

    private fun flow(version: String = "0.9.0-beta.5", removing: Boolean = false, computer: SetupComputer = this.computer, pkexec: Boolean = true): SetupFlow {
        val engine = SetupEngine(places, isOpen = { open }, starts = { null })
        return SetupFlow(
            engine, places, image(version), version, computer, others = { others }, library = SetupLibrary.of(computer) { pkexec }, libraryWorks = { libmpv },
            packages = packages, runAsked = {
                ran.add(it)
                if (answer?.first == 0) libmpv = true
                answer
            },
            removing = removing, desktopHasIcons = true, work = { it() }, ui = { it() }, close = { closed++ },
            openReflux = { opened.add(it) }, copyText = { copied += it }, space = { "Needs about 190 MB. 57 GB free." },
        ).also { it.start() }
    }

    private fun SetupFlow.on(page: SetupPage, title: String) {
        assertEquals(page to title, view.page to view.title.replace('\n', ' '), view.words)
    }

    private fun installed(version: String = "0.9.0-beta.5") = flow(version).also {
        it.actions.goOn()
        if (it.view.page == SetupPage.FOLDER) it.actions.goOn()
        it.on(SetupPage.READY, "Reflux is ready")
    }

    @Test
    fun aNewRefluxIsInstalledAndOpened() {
        val flow = flow()
        flow.on(SetupPage.WELCOME, "Your media, played well.")
        flow.actions.goOn()
        flow.on(SetupPage.FOLDER, "Install Reflux")
        flow.actions.back()
        flow.on(SetupPage.WELCOME, "Your media, played well.")
        flow.actions.goOn(); flow.actions.goOn()
        flow.on(SetupPage.READY, "Reflux is ready")
        flow.actions.goOn()
        assertEquals(listOf(places.usualFolder), opened)
        assertEquals(1, closed)
    }

    @Test
    fun theOrderOfTheVersionsDecidesWhatIsOffered() {
        installed("0.9.0-beta.5")
        flow("0.9.0-beta.5").on(SetupPage.WELCOME, "Reflux is already installed")
        val update = flow("0.9.0-rc.1")
        update.on(SetupPage.WELCOME, "Update Reflux")
        update.actions.goOn()
        update.on(SetupPage.READY, "Reflux is ready")
        val older = flow("0.9.0-beta.5")
        older.on(SetupPage.WELCOME, "This is an older Reflux")
        assertTrue(older.view.buttons.leaveFirst, "going away is what is offered first")
    }

    @Test
    fun anotherInstallersRefluxIsNotTouched() {
        others = listOf(SetupOther.Package("APT", "sudo apt remove reflux"))
        val flow = flow()
        flow.on(SetupPage.SAYS, "Reflux is already installed")
        assertEquals("sudo apt remove reflux", flow.view.command)
        flow.actions.copyCommand()
        assertEquals(listOf("sudo apt remove reflux"), copied)
        flow.actions.goOn()
        flow.on(SetupPage.SAYS, "Reflux is already installed")
        assertFalse(places.usualFolder.exists())
    }

    @Test
    fun aFolderThatCannotBeUsedSaysWhy() {
        val flow = flow()
        flow.actions.goOn()
        flow.actions.folder(library.toString())
        flow.actions.goOn()
        assertTrue("your library" in flow.view.problem!!)
        flow.actions.folder("films")
        assertEquals(null, flow.view.problem)
        flow.actions.goOn()
        assertTrue("whole path" in flow.view.problem!!)
        flow.on(SetupPage.FOLDER, "Install Reflux")
    }

    /** AC-LINUX-04-9: the one package, by the system's own manager after the system's own question. */
    @Test
    fun aMissingLibmpvIsOfferedAndNotForced() {
        libmpv = false
        val flow = flow()
        flow.actions.goOn(); flow.actions.goOn()
        flow.on(SetupPage.SAYS, "Reflux needs libmpv")
        assertEquals("/usr/bin/apt-get install -y libmpv2", flow.view.command)
        answer = 126 to ""
        flow.actions.goOn()
        flow.on(SetupPage.SAYS, "libmpv wasn't installed")
        assertTrue("password was closed" in flow.view.words)
        assertFalse(places.usualFolder.exists(), "refused, nothing has changed")
        answer = 0 to ""
        flow.actions.back()
        flow.on(SetupPage.READY, "Reflux is ready")
        assertEquals(List(2) { listOf("/usr/bin/pkexec", "/usr/bin/apt-get", "install", "-y", "libmpv2") }, ran)
    }

    @Test
    fun withoutAWayToAskTheCommandIsShownAndRefluxStillInstalls() {
        libmpv = false
        val flow = flow(pkexec = false)
        flow.actions.goOn(); flow.actions.goOn()
        assertEquals("sudo apt install libmpv2", flow.view.command)
        flow.actions.goOn()
        flow.on(SetupPage.READY, "Reflux is ready")
        assertTrue(ran.isEmpty())
    }

    @Test
    fun anOpenRefluxIsWaitedFor() {
        installed()
        open = true
        val flow = flow("0.9.0-rc.1")
        flow.actions.goOn()
        flow.on(SetupPage.SAYS, "Reflux is open")
        flow.actions.goOn()
        flow.on(SetupPage.SAYS, "Reflux is open")
        open = false
        flow.actions.goOn()
        flow.on(SetupPage.READY, "Reflux is ready")
    }

    /** AC-LINUX-04-12: for everyone, by the system's own package manager, from a package made here. */
    @Test
    fun forEveryoneThePackageManagerInstallsIt() {
        packages = SetupPackage.APT
        val flow = flow()
        flow.actions.goOn()
        assertEquals("APT" to false, flow.view.manager to flow.view.everyone, "for one person unless asked")
        flow.actions.everyone(true)
        answer = 126 to ""
        flow.actions.goOn()
        flow.on(SetupPage.SAYS, "Reflux wasn't installed")
        assertTrue("password was closed" in flow.view.words)
        answer = 100 to "Reading\nE: Unmet dependencies.\n"
        flow.actions.goOn()
        assertTrue("E: Unmet dependencies." in flow.view.words, flow.view.words)
        answer = 0 to ""
        flow.actions.goOn()
        flow.on(SetupPage.READY, "Reflux is ready")
        flow.actions.goOn()
        assertEquals(listOf(Path.of("/opt/reflux")), opened)
        val asked = ran.last()
        assertEquals(listOf("/usr/bin/pkexec", "/usr/bin/apt-get", "install", "-y"), asked.dropLast(1))
        assertFalse(Path.of(asked.last()).parent.exists(), "the package made here is gone again")
        assertFalse(places.usualFolder.exists())
    }

    @Test
    fun aPackageIsUpdatedByItsOwnManagerAndOnlyByIt() {
        packages = SetupPackage.APT
        others = listOf(SetupOther.Package("APT", "sudo apt remove reflux", "0.9.0~beta.4"))
        val flow = flow("0.9.0-beta.5")
        flow.on(SetupPage.WELCOME, "Update Reflux")
        assertTrue(ran.isEmpty(), "not before it is asked for")
        flow.actions.goOn()
        flow.on(SetupPage.READY, "Reflux is ready")
        flow("0.9.0-beta.4").let { it.on(SetupPage.WELCOME, "Reflux is already installed"); it.actions.goOn(); assertTrue("--reinstall" in ran.last()) }
        flow("0.9.0-beta.3").on(SetupPage.SAYS, "This is an older Reflux")
        others = listOf(SetupOther.Package("Pacman", "sudo pacman -R reflux", "0.9.0beta.4-1"))
        flow("0.9.0-beta.5").on(SetupPage.SAYS, "Reflux is already installed")
        assertEquals("0.9.0-beta.4", SetupPackage.PACMAN.upstream("0.9.0beta.4-1"))
        assertEquals("1.0.0", SetupPackage.DNF.upstream("1.0.0-1"))
    }

    @Test
    fun uninstalledTheLibraryStays() {
        flow(removing = true).on(SetupPage.SAYS, "Reflux isn't installed")
        installed()
        open = true
        val flow = flow(removing = true)
        flow.on(SetupPage.SAYS, "Uninstall Reflux?")
        assertTrue(flow.view.buttons.leaveFirst)
        flow.actions.goOn()
        flow.on(SetupPage.SAYS, "Reflux is open")
        open = false
        flow.actions.goOn()
        flow.on(SetupPage.SAYS, "Reflux is uninstalled")
        assertFalse(places.usualFolder.exists())
        assertEquals("the library", library.resolve("library.db").toFile().readText())
    }

    /** The four, from the first page: what each leaves, and that the library stays through all of them. */
    @Test
    fun theFourAreOnTheFirstPage() {
        installed("0.9.0-beta.5")
        val file = places.usualFolder.resolve("lib/Reflux.png")
        assertEquals(listOf("Repair", "Reinstall", "Uninstall"), flow("0.9.0-rc.1").view.buttons.also)
        val again = flow("0.9.0-beta.5")
        assertEquals("Repair" to listOf("Reinstall", "Uninstall"), again.view.buttons.main to again.view.buttons.also, "there is nothing to update to")
        again.actions.goOn()
        again.on(SetupPage.READY, "Reflux is ready")
        assertTrue("as it should be" in again.view.words, again.view.words)
        file.writeText("broken")
        val repair = flow("0.9.0-beta.5").also { it.actions.goOn() }
        assertTrue("1 file was missing or changed" in repair.view.words, repair.view.words)
        assertEquals("lib/Reflux.png of 0.9.0-beta.5", file.toFile().readText())
        file.writeText("broken")
        flow("0.9.0-beta.5").also { it.actions.also(0) }.on(SetupPage.READY, "Reflux is ready")
        assertEquals("lib/Reflux.png of 0.9.0-beta.5", file.toFile().readText())
        flow("0.9.0-rc.1").also { it.actions.also(0) }.on(SetupPage.READY, "Reflux is ready")
        assertEquals("lib/Reflux.png of 0.9.0-rc.1", file.toFile().readText(), "over an older one, repairing brings this one")
        val older = flow("0.9.0-beta.5")
        assertEquals(listOf("Uninstall"), older.view.buttons.also)
        older.actions.also(0)
        older.on(SetupPage.SAYS, "Uninstall Reflux?")
        assertTrue(older.view.buttons.leaveFirst)
        older.actions.goOn()
        older.on(SetupPage.SAYS, "Reflux is uninstalled")
        assertEquals("the library", library.resolve("library.db").toFile().readText())
    }

    @Test
    fun forEveryoneTheManagerDoesTheFour() {
        packages = SetupPackage.DNF
        others = listOf(SetupOther.Package("DNF", "sudo dnf remove reflux", "0.9.0~beta.5-1"))
        val flow = flow("0.9.0-beta.5")
        assertEquals("Repair" to listOf("Reinstall", "Uninstall"), flow.view.buttons.main to flow.view.buttons.also)
        flow.actions.goOn()
        assertEquals("reinstall", ran.last()[2])
        val gone = flow("0.9.0-beta.5").also { it.actions.also(1) }
        gone.on(SetupPage.SAYS, "Uninstall Reflux?")
        answer = 126 to ""
        gone.actions.goOn()
        gone.on(SetupPage.SAYS, "Reflux wasn't uninstalled")
        answer = 0 to ""
        gone.actions.goOn()
        gone.on(SetupPage.SAYS, "Reflux is uninstalled")
        assertEquals(listOf("/usr/bin/pkexec", "/usr/bin/dnf", "remove", "-y", "--setopt=clean_requirements_on_remove=False", "reflux"), ran.last())
        assertEquals(listOf("Uninstall"), flow("0.9.0-beta.4").view.buttons.also, "an older one is not put in its place")
    }

    @Test
    fun rootIsRefused() {
        flow(computer = computer.copy(asRoot = true)).let {
            it.on(SetupPage.SAYS, "Reflux can't be installed")
            assertTrue("without sudo" in it.view.words)
        }
        val said = mutableListOf<String>()
        val command = SetupCommand(SetupEngine(places, starts = { null }), places, image("1.0.0"), "1.0.0", computer.copy(asRoot = true), SetupTerminal(said::add), { others }, { true })
        assertEquals(1, command.run(listOf("--install")))
    }

    /** AC-LINUX-04-10: the same from a command line. */
    @Test
    fun theCommandLineDoesTheSame() {
        val said = mutableListOf<String>()
        fun ask(version: String, vararg asked: String): Int { said.clear(); return SetupCommand(SetupEngine(places, isOpen = { false }, starts = { null }), places, image(version), version, computer, SetupTerminal(said::add), { others }, { false }).run(asked.toList()) }
        assertEquals(0, ask("0.9.0-beta.5", "--install", "--no-menu"))
        assertTrue("libmpv2" in said.last())
        assertFalse(places.entry.exists())
        assertEquals(1, ask("0.9.0-beta.4", "--install"))
        assertTrue("--allow-older" in said.single())
        assertEquals(0, ask("0.9.0-beta.4", "--install", "--allow-older"))
        assertEquals(1, ask("0.9.0-beta.4", "--uninstall"))
        assertEquals(0, ask("0.9.0-beta.4", "--status"))
        assertEquals(0, ask("0.9.0-beta.4", "--uninstall", "--yes"))
        assertEquals(1, ask("0.9.0-beta.4", "--uninstall", "--yes"))
        assertEquals(2, ask("0.9.0-beta.4", "--instal"))
        others = listOf(SetupOther.Package("APT", "sudo apt remove reflux"))
        assertEquals(1, ask("0.9.0-beta.5", "--install"))
        assertFalse(places.usualFolder.exists())
    }

    /** Pictures to look at, with `-Preflux.screenshots=<folder>`: each page as Setup comes to it, at three scales and in the shapes a tiling desktop gives. */
    @Test
    fun pictures() {
        val folder = System.getProperty("reflux.screenshots")?.let(::File) ?: return
        folder.mkdirs()
        val views = linkedMapOf<String, SetupView>()
        libmpv = false
        flow().let { views["welcome"] = it.view; it.actions.goOn(); views["folder"] = it.view; it.actions.folder(library.toString()); it.actions.goOn(); views["folder-problem"] = it.view; it.actions.folder(places.usualFolder.toString()); it.actions.goOn(); views["libmpv"] = it.view; answer = 126 to ""; it.actions.goOn(); views["libmpv-refused"] = it.view }
        views["installing"] = views.getValue("folder").copy(page = SetupPage.INSTALLING, title = "Installing Reflux", step = "Copying Reflux", done = 0.46f, buttons = SetupButtons())
        packages = SetupPackage.APT
        flow().let { it.actions.goOn(); views["folder-offered"] = it.view; it.actions.everyone(true); views["everyone"] = it.view }
        packages = null
        libmpv = true
        views["ready"] = installed().view
        views["again"] = flow().view
        flow("0.9.0-rc.1").let { views["update"] = it.view; open = true; it.actions.goOn(); views["open"] = it.view }
        views["older"] = flow("0.9.0-beta.4").view
        flow(removing = true).let { views["uninstall"] = it.view; open = false; it.actions.goOn(); views["uninstalled"] = it.view }
        others = listOf(SetupOther.Package("APT", "sudo apt remove reflux")); views["package"] = flow().view
        packages = SetupPackage.APT
        others = listOf(SetupOther.Package("APT", "sudo apt remove reflux", "0.9.0~beta.4")); flow().let { views["package-update"] = it.view; it.actions.also(2); views["package-uninstall"] = it.view }
        packages = null
        others = listOf(SetupOther.Flatpak("")); views["flatpak"] = flow().view
        val shapes = listOf(Triple("100", 745 to 540, 1f), Triple("150", 1118 to 810, 1.5f), Triple("200", 1490 to 1080, 2f), Triple("narrow", 420 to 900, 1f), Triple("low", 900 to 340, 1f), Triple("small", 360 to 320, 1f), Triple("large", 1600 to 1000, 1f))
        for ((page, view) in views) for ((name, size, density) in shapes) {
            val scene = ImageComposeScene(size.first, size.second, Density(density)) { SetupScreen(view, SetupActions()) }
            val picture = (1..4).map { scene.render(it * 100_000_000L) }.last()
            File(folder, "setup-$page-$name.png").writeBytes(picture.encodeToData(EncodedImageFormat.PNG)!!.bytes)
            scene.close()
        }
    }
}
