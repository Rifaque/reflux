package dev.reflux.desktop.setup

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import dev.reflux.desktop.LinuxDisplayScale
import dev.reflux.desktop.followCompositorResizes
import dev.reflux.desktop.nameTheWindowClass
import java.awt.Dimension
import java.nio.file.Files
import java.nio.file.Path
import kotlinx.coroutines.delay

/**
 * Three pages of Reflux Setup for Linux to look at and to walk through (LINUX-04, Phase 1). **It installs nothing**: no file is
 * written, no command is run, and what "Installing" shows is a clock. Not part of any release.
 */
fun main() {
    nameTheWindowClass()
    followCompositorResizes()
    val home = Path.of(System.getProperty("user.home"))
    application {
        var view by remember { mutableStateOf(prototypeView(home, System.getenv("XDG_CURRENT_DESKTOP").orEmpty())) }
        val scale = LinuxDisplayScale.extra
        Window(
            onCloseRequest = ::exitApplication, title = "Reflux Setup", icon = AppIcon,
            state = rememberWindowState(size = DpSize((745 * scale).dp, (540 * scale).dp), position = WindowPosition.Aligned(Alignment.Center)),
        ) {
            LaunchedEffect(Unit) {
                window.minimumSize = Dimension((360 * scale).toInt(), (320 * scale).toInt())
                // The size asked for is the page's; the frame, where there is one, is known only once the window is up.
                val frame = window.insets
                window.setSize(window.width + frame.left + frame.right, window.height + frame.top + frame.bottom)
                LinuxDisplayScale.settle { }
            }
            LaunchedEffect(view.page) {
                if (view.page != SetupPage.INSTALLING) return@LaunchedEffect
                for (percent in 0..100) {
                    view = view.copy(done = percent / 100f, step = pretendStep(percent))
                    delay(60)
                }
            }
            val actions = SetupActions(
                goOn = {
                    if (view.page == SetupPage.WELCOME) view = view.copy(page = SetupPage.FOLDER)
                    else if (view.page == SetupPage.FOLDER) view = view.copy(page = SetupPage.INSTALLING, done = 0f, step = pretendStep(0))
                },
                back = { view = view.copy(page = SetupPage.WELCOME) },
                cancel = { if (view.page == SetupPage.INSTALLING) view = view.copy(page = SetupPage.FOLDER) else exitApplication() },
                folder = { view = view.copy(folder = it, space = spaceWords(Path.of(it.ifBlank { "/" }))) },
                inMenu = { view = view.copy(inMenu = it) },
                onDesktop = { view = view.copy(onDesktop = it) },
            )
            AtDisplayScale { SetupScreen(view, actions) }
        }
    }
}

internal fun prototypeView(home: Path, desktop: String): SetupView {
    val folder = home.resolve(".local/opt/reflux")
    return SetupView(
        version = RefluxBuild.VERSION, folder = folder.toString(), space = spaceWords(folder), library = "~/.local/share/reflux",
        desktopHasIcons = desktopShowsIcons(desktop), prototype = true,
    )
}

private fun pretendStep(percent: Int) = when {
    percent < 10 -> "Checking the files"
    percent < 85 -> "Copying Reflux"
    percent < 100 -> "Adding Reflux to the applications menu"
    else -> "The prototype ends here. Nothing was installed."
}

/** GNOME itself, and compositors that tile, show no files on the desktop; Ubuntu's GNOME and the others here do. [desktop] is XDG_CURRENT_DESKTOP. */
internal fun desktopShowsIcons(desktop: String): Boolean =
    desktop.split(':').any { it.lowercase() in setOf("kde", "xfce", "x-cinnamon", "cinnamon", "mate", "ubuntu", "lxqt", "budgie") }

private const val NEEDS_MB = 190

/** The room Reflux takes and the room there is, on the drive the nearest folder that exists is on. Reads, and writes nothing. */
internal fun spaceWords(folder: Path): String {
    val there = generateSequence(folder.toAbsolutePath()) { it.parent }.firstOrNull { Files.isDirectory(it) }
    val free = there?.let { runCatching { Files.getFileStore(it).usableSpace }.getOrNull() } ?: return "Needs about $NEEDS_MB MB."
    return "Needs about $NEEDS_MB MB. ${free / 1_073_741_824} GB free."
}
