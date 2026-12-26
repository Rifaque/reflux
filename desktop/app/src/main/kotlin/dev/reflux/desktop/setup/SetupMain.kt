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
 * With anything after it ([SetupCommand]) it does the same without a window.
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
        if (asked.isNotEmpty() && asked != listOf("--uninstall")) return SetupCommand(engine, places, payload, RefluxBuild.VERSION, SetupComputer.read(), SetupTerminal.here()).run(asked)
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
