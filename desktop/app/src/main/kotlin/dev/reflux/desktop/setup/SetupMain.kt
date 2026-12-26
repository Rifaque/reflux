package dev.reflux.desktop.setup

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.reflux.core.RefluxBuild
import dev.reflux.desktop.AppIcon
import dev.reflux.desktop.AtDisplayScale
import dev.reflux.desktop.FolderPicker
import dev.reflux.desktop.LinuxDesktopEntry
import dev.reflux.desktop.LinuxDisplayScale
import dev.reflux.desktop.engine.AppDirectories
import dev.reflux.desktop.engine.CommandRunner
import dev.reflux.desktop.engine.monitor.SystemdUserTimer
import dev.reflux.desktop.followCompositorResizes
import dev.reflux.desktop.nameTheWindowClass
import java.awt.Dimension
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.nio.file.Files
import java.nio.file.Path
import javax.swing.SwingUtilities
import kotlin.concurrent.thread
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Reflux Setup for Linux (LINUX-04, docs/release/LINUX-SETUP.md): `Reflux --setup`, which is how the Setup AppImage starts the Reflux in it.
 * With `--install`, `--uninstall --yes` or `--status` it does the same without a window.
 */
internal object SetupMain {
    const val ARGUMENT = "--setup"

    fun wants(args: Array<String>): Boolean = ARGUMENT in args || SetupTrial.ARGUMENT in args

    /** The exit code. Returns once Setup's window is closed. */
    fun run(args: Array<String>): Int {
        if (SetupTrial.ARGUMENT in args) { println("${SetupTrial.ANSWER}: ${RefluxBuild.VERSION}"); return 0 }
        if (!System.getProperty("os.name").orEmpty().startsWith("Linux")) { System.err.println("Reflux Setup is for Linux."); return 2 }
        val asked = args.filter { it != ARGUMENT }
        val places = places()
        val engine = SetupEngine(places, unschedule = ::unschedule)
        val payload = LinuxDesktopEntry.launcher()?.toRealPath()?.parent?.parent
        val removing = "--uninstall" in asked
        if (asked.isNotEmpty() && asked != listOf("--uninstall")) return SetupCommand(engine, places, payload, RefluxBuild.VERSION, SetupComputer.read()).run(asked)
        window(engine, places, payload, removing)
        return 0
    }

    private fun places(env: Map<String, String> = System.getenv()): SetupPlaces {
        val home = Path.of(System.getProperty("user.home"))
        val config = env["XDG_CONFIG_HOME"]?.takeIf { it.isNotBlank() }?.let(Path::of) ?: home.resolve(".config")
        return SetupPlaces(home, LinuxDesktopEntry.dataHome(), AppDirectories.data(), DesktopShortcut.folder(home, config))
    }

    /** The scheduled check names the launcher that goes. Turned on again, it is made again. */
    private fun unschedule() {
        val directory = SystemdUserTimer.defaultDirectory()
        val runner = CommandRunner { command, _ -> SetupPrograms.run(*command.toTypedArray()).let { CommandRunner.Result(it?.first ?: 127, it?.second.orEmpty(), "") } }
        val timer = SystemdUserTimer(runner, null, directory)
        if (timer.exists()) timer.remove()
    }

    private fun window(engine: SetupEngine, places: SetupPlaces, payload: Path?, removing: Boolean) {
        nameTheWindowClass()
        followCompositorResizes()
        val computer = SetupComputer.read()
        // Asked before Compose starts: it sets the property that tells of a scale the user chose, and the desktop's would then be passed over.
        val scale = LinuxDisplayScale.extra
        application {
            val flow = androidx.compose.runtime.remember {
                SetupFlow(
                    engine, places, payload, RefluxBuild.VERSION, computer, others = { SetupOther.find(places, engine.installed()?.folder) },
                    library = SetupLibrary.of(computer), libraryWorks = SetupLibrary::works, packages = SetupPackage.of(computer), runAsked = { SetupPrograms.run(*it.toTypedArray(), seconds = 1800) },
                    removing = removing, desktopHasIcons = desktopShowsIcons(computer.desktop),
                    work = { thread(name = "setup", block = it) }, ui = { SwingUtilities.invokeLater(it) }, close = ::exitApplication,
                    openReflux = SetupPrograms::open, copyText = { Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(it), null) }, space = ::spaceWords,
                )
            }
            val state = rememberWindowState(size = DpSize(PAGE_WIDTH * scale, PAGE_HEIGHT * scale), position = WindowPosition.Aligned(Alignment.Center))
            Window(onCloseRequest = { flow.actions.cancel() }, title = "Reflux Setup", icon = AppIcon, state = state) {
                LaunchedEffect(Unit) {
                    window.minimumSize = Dimension((360 * scale).toInt(), (320 * scale).toInt())
                    flow.start()
                    // The size asked for is the page's. Java guesses the frame until the window manager has told it, and then takes the
                    // difference from the page: what the page lacks once it has settled is added.
                    withTimeoutOrNull(FRAME_WAIT_MS) { while (window.rootPane.height == 0) delay(FRAME_STEP_MS) }
                    repeat(FRAME_TRIES) {
                        delay(FRAME_STEP_MS)
                        val width = frameShare((PAGE_WIDTH.value * scale).toInt(), window.rootPane.width)
                        val height = frameShare((PAGE_HEIGHT.value * scale).toInt(), window.rootPane.height)
                        if (width + height > 0) state.size = DpSize((window.width + width).dp, (window.height + height).dp)
                    }
                    LinuxDisplayScale.settle { }
                }
                val browse: () -> Unit = {
                    CoroutineScope(Dispatchers.Main).launch {
                        FolderPicker.choose(window, "Choose a folder for Reflux")?.let { flow.actions.folder(chosen(it).toString()) }
                    }
                }
                AtDisplayScale { SetupScreen(flow.view, flow.actions.copy(browse = browse)) }
            }
        }
    }

    /** A folder with other things in it is where a folder for Reflux is made, as the Windows installer does. */
    internal fun chosen(folder: Path): Path {
        val mine = Files.exists(folder.resolve(SetupEngine.MANIFEST))
        val empty = runCatching { Files.newDirectoryStream(folder).use { !it.iterator().hasNext() } }.getOrDefault(true)
        return if (mine || empty) folder else folder.resolve("reflux")
    }
}

/** GNOME itself, and compositors that tile, show no files on the desktop; Ubuntu's GNOME and the others here do. [desktop] is XDG_CURRENT_DESKTOP. */
internal fun desktopShowsIcons(desktop: String): Boolean =
    desktop.split(':').any { it.lowercase() in setOf("kde", "xfce", "x-cinnamon", "cinnamon", "mate", "ubuntu", "lxqt", "budgie") }

/** The room Reflux takes and the room there is, on the drive the nearest folder that exists is on. Reads, and writes nothing. */
internal fun spaceWords(folder: Path): String {
    val free = runCatching { Files.getFileStore(SetupEngine.nearest(folder)).usableSpace }.getOrNull() ?: return "Needs about $NEEDS_MB MB."
    return "Needs about $NEEDS_MB MB. ${free / 1_073_741_824} GB free."
}

private const val NEEDS_MB = 190
private const val FRAME_WAIT_MS = 1_500L
private const val FRAME_STEP_MS = 100L
private const val FRAME_TRIES = 8
private const val FRAME_MOST = 80

/** What a page of [has] pixels lacks of [wanted] because of the window's frame. More than a frame can take is a tile or a small screen, and is left so. */
internal fun frameShare(wanted: Int, has: Int): Int = (wanted - has).takeIf { it in 1..FRAME_MOST } ?: 0

/** Setup without a window. What it says goes to the terminal; 0 is done, 1 was not done and nothing has changed, 2 was not understood. */
internal class SetupCommand(
    private val engine: SetupEngine, private val places: SetupPlaces, private val payload: Path?, private val version: String, private val computer: SetupComputer,
    private val others: () -> List<SetupOther> = { SetupOther.find(places, engine.installed()?.folder) },
    private val libraryWorks: () -> Boolean = SetupLibrary::works,
    private val say: (String) -> Unit = ::println,
) {
    fun run(asked: List<String>): Int {
        val known = setOf("--install", "--uninstall", "--status", "--yes", "--no-menu", "--desktop-shortcut", "--allow-older", "--everyone", "--help")
        val folder = asked.firstOrNull { it.startsWith("--folder=") }?.substringAfter('=')
        val made = asked.firstOrNull { it.startsWith("--make-package=") }?.substringAfter('=')
        val strange = asked.filter { it !in known && !it.startsWith("--folder=") && !it.startsWith("--make-package=") }
        if (strange.isNotEmpty() || "--help" in asked) { strange.forEach { say("Not understood: $it") }; say(HELP); return if (strange.isEmpty()) 0 else 2 }
        return try {
            if (computer.asRoot) throw SetupProblem("Reflux Setup installs for one person and must not run as root. Run it as yourself, without sudo.")
            when {
                "--status" in asked -> status()
                made != null -> say(make(Path.of(made)).toString())
                "--install" in asked && "--everyone" in asked -> forEveryone()
                "--install" in asked -> engine.alone { install(folder, asked) }
                "--uninstall" in asked && "--yes" in asked -> engine.alone { engine.uninstall(); engine.notes.forEach(say); say("Reflux is uninstalled. Your library, settings and downloads are still in ${places.library}.") }
                "--uninstall" in asked -> throw SetupProblem("Add --yes to uninstall without being asked.")
                else -> { say(HELP); return 2 }
            }
            0
        } catch (e: SetupProblem) {
            say(e.message!!)
            1
        }
    }

    private fun install(folder: String?, asked: List<String>) {
        engine.recover().takeIf { it != SetupRecovery.NOTHING }?.let { say("An earlier Setup did not end; it was put right.") }
        val image = payload ?: throw SetupProblem("This copy of Reflux has no files to install.")
        val there = engine.installed()
        others().filterIsInstance<SetupOther.Package>().firstOrNull()?.let {
            throw SetupProblem("${it.manager} installed Reflux for everyone on this computer, and Setup does not change another installer's files. Remove it first; your library stays: ${it.remove}")
        }
        if (setupMode(there?.version, version) == SetupMode.OLDER && "--allow-older" !in asked) {
            throw SetupProblem("Reflux ${there!!.version} is installed, and this is an older one ($version), which may not open the newer one's library. Nothing was changed. To install it anyway, add --allow-older.")
        }
        val choices = there?.choices ?: SetupChoices()
        val done = engine.install(
            image, version, folder?.let(Path::of) ?: there?.folder ?: places.usualFolder,
            SetupChoices(inMenu = choices.inMenu && "--no-menu" !in asked, onDesktop = choices.onDesktop || "--desktop-shortcut" in asked),
        )
        engine.notes.forEach(say)
        say("Reflux $version is installed in ${done.folder}.")
        if (!libraryWorks()) say("Films need libmpv from your system. " + (SetupLibrary.of(computer)?.let { "Install it with: ${it.shown}" } ?: "Install your distribution's libmpv package, part of mpv."))
    }

    /** The package alone, for whoever installs it in another way. */
    private fun make(folder: Path): Path {
        val kind = SetupPackage.of(computer) { true } ?: throw SetupProblem("Setup makes no package for ${computer.name}. Reflux can be installed for you only.")
        val file = kind.make(payload ?: throw SetupProblem("This copy of Reflux has no files to install."), version, folder)
        return Files.move(file, folder.resolve(file.fileName)).also { file.parent.toFile().deleteRecursively() }
    }

    private fun forEveryone() {
        val kind = SetupPackage.of(computer) ?: throw SetupProblem("Reflux can't be installed for everyone on ${computer.name} by Setup. Without --everyone it is installed for you only.")
        if (engine.installed() != null) throw SetupProblem("Reflux is installed for you only already. Uninstall that one first; your library stays.")
        val there = others().filterIsInstance<SetupOther.Package>().firstOrNull()
        if (there != null && there.manager != kind.manager) throw SetupProblem("${there.manager} installed Reflux. Remove it first: ${there.remove}")
        val old = there?.version?.let(kind::upstream)
        if (setupMode(old, version) == SetupMode.OLDER) throw SetupProblem("Reflux $old is installed, and this is an older one ($version). Nothing was changed. Remove the newer one first: ${there!!.remove}")
        val file = kind.make(payload ?: throw SetupProblem("This copy of Reflux has no files to install."), version)
        try {
            val command = kind.command(file, again = old == version)
            say("Your system asks for your password, then runs: ${command.drop(1).joinToString(" ")}")
            val said = SetupPrograms.run(*command.toTypedArray(), seconds = 1800)
            if (said?.first != 0) throw SetupProblem("${kind.manager} did not install it, and nothing was changed. " + said?.second.orEmpty().lines().filter { it.isNotBlank() }.takeLast(3).joinToString(" "))
            say("Reflux $version is installed for everyone, in ${SetupPackage.FOLDER}.")
        } finally {
            file.parent.toFile().deleteRecursively()
        }
    }

    private fun status() {
        engine.installed()?.let { say("Installed by Reflux Setup: ${it.version} in ${it.folder}") } ?: say("Reflux Setup has not installed Reflux here.")
        others().forEach {
            say(when (it) {
                is SetupOther.Package -> "Installed by ${it.manager}. Removed with: ${it.remove}"
                is SetupOther.Flatpak -> "Installed as a Flatpak. Removed with: ${it.remove}"
                is SetupOther.Portable -> "The menu starts ${it.program}"
            })
        }
        say("Installs into: ${engine.installed()?.folder ?: places.usualFolder}")
        say("libmpv: " + if (libraryWorks()) "found" else "not found")
        say("System: ${computer.name}")
    }

    private companion object {
        val HELP = """
            Reflux Setup. Without anything after it, a window opens.
              --install              install or update Reflux for you, without a password
                --folder=<folder>    where; ~/.local/opt/reflux unless you say
                --no-menu            no entry in the applications menu
                --desktop-shortcut   a shortcut on the desktop
                --allow-older        also over a newer Reflux
              --install --everyone   install or update it for everyone, through APT, DNF or Pacman
              --make-package=<folder> only make that package there
              --uninstall --yes      remove it; your library, settings and downloads stay
              --status               what is installed here
        """.trimIndent()
    }
}
