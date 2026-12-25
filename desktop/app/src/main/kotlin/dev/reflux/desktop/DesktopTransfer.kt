package dev.reflux.desktop

import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.library.transfer.ExportBatch
import dev.reflux.library.transfer.ExportDestination
import dev.reflux.library.transfer.ExportItem
import dev.reflux.library.transfer.ExportState
import dev.reflux.library.transfer.FolderExports
import dev.reflux.ui.state.TransferPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.Window
import java.io.File
import java.util.concurrent.TimeUnit

/** Copies taken elsewhere on a computer: a folder chosen in the system's own dialog, and the system's file manager. */
internal class DesktopTransfer(private val environment: DesktopEnvironment, private val window: () -> Window?) : TransferPlatform {
    override val exporter get() = environment.exporter
    override val offersExport: Boolean get() = true
    override val showsFiles: Boolean get() = true

    override suspend fun chooseDestination(): ExportDestination? =
        FolderPicker.choose(window(), "Choose where the copies go")?.let { FolderExports(it.toFile()) }

    override suspend fun showCopy(item: ExportItem): Boolean = withContext(Dispatchers.IO) {
        val file = environment.exports.file(item.path)
        file.isFile && FileManager.show(listOf(file))
    }

    override suspend fun showExported(batch: ExportBatch): Boolean = withContext(Dispatchers.IO) {
        val folder = File(batch.destination)
        val files = batch.lines.mapNotNull { (it.state as? ExportState.Done)?.name }.map { File(folder, it) }.filter { it.isFile }
        if (files.isEmpty()) folder.isDirectory && FileManager.open(folder) else FileManager.show(files)
    }
}

/** The system's file manager, asked to show files with them selected, or at least the folder they are in. */
internal object FileManager {
    private val windows = System.getProperty("os.name").startsWith("Windows")

    fun show(files: List<File>): Boolean {
        val first = files.firstOrNull() ?: return false
        if (windows) return started(explorer(first))
        return ran(showItems(files)) || open(first.parentFile)
    }

    fun open(folder: File): Boolean = if (windows) started(listOf("explorer.exe", folder.path)) else ran(listOf("xdg-open", folder.path))

    /** Explorer selects one file, and takes the path after the comma as one argument whatever is in it. */
    internal fun explorer(file: File): List<String> = listOf("explorer.exe", "/select,", file.path)

    /** What GNOME's, KDE's and most other file managers answer on the session bus (org.freedesktop.FileManager1). */
    internal fun showItems(files: List<File>): List<String> = listOf(
        "gdbus", "call", "--session", "--dest", "org.freedesktop.FileManager1", "--object-path", "/org/freedesktop/FileManager1",
        "--method", "org.freedesktop.FileManager1.ShowItems", files.joinToString(", ", "[", "]") { "'" + address(it) + "'" }, "",
    )

    /** A file's address with everything but plain letters escaped, so that a name with a quote in it stays one name. */
    private fun address(file: File): String = file.toPath().toUri().toASCIIString().replace("'", "%27")

    /** Explorer's exit code says nothing (it is 1 when it worked), so that it began is what is known. */
    private fun started(command: List<String>): Boolean = runCatching { ProcessBuilder(command).start() }.isSuccess

    private fun ran(command: List<String>): Boolean = runCatching {
        val process = ProcessBuilder(command).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start()
        process.waitFor(5, TimeUnit.SECONDS) && process.exitValue() == 0
    }.getOrDefault(false)
}
