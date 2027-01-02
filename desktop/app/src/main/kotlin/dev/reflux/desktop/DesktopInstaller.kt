package dev.reflux.desktop

import dev.reflux.core.update.InstallKind
import dev.reflux.core.update.ReleaseFile
import dev.reflux.ui.state.UpdateInstaller
import dev.reflux.ui.state.UpdateProblem
import java.io.IOException
import java.io.StringReader
import java.nio.file.Files
import java.nio.file.Path
import java.util.Properties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Updates this installation by the way it was installed (UPD-03, UPD-04; docs/release/UPDATES.md). One that Reflux Setup made, from its
 * window or from the command on the website, is updated by the new Reflux Setup, the same program with the same records; one from an archive by
 * [PortableUpdate]. Anything else has no [DesktopInstaller]. What did the work leaves a report, which the Reflux that opens next reads.
 */
internal class DesktopInstaller(
    private val kind: InstallKind,
    /** The folder Reflux runs from. */
    private val folder: Path,
    private val work: Path,
    private val running: String,
    private val downloads: UpdateDownloads,
    private val record: (String) -> Unit = {},
    private val portable: PortableUpdate = PortableUpdate(folder, PortableUpdate.launcherName(), record),
    private val start: (ProcessBuilder) -> Unit = { it.start() },
) : UpdateInstaller {
    private val handed = work.resolve("handed")
    private val report = work.resolve("report")
    private val unpacked = work.resolve("setup")
    private val isPortable = kind == InstallKind.WINDOWS_ZIP || kind == InstallKind.LINUX_TARBALL

    override suspend fun problem(): String? = withContext(Dispatchers.IO) { if (isPortable) portable.problem() else null }
    override suspend fun begun(file: ReleaseFile): Long = withContext(Dispatchers.IO) { downloads.begun(file) }
    override suspend fun ready(file: ReleaseFile): Boolean = withContext(Dispatchers.IO) { downloads.ready(file) }
    override suspend fun fetch(file: ReleaseFile, onProgress: (Long) -> Unit, onVerifying: () -> Unit) = downloads.fetch(file, onProgress, onVerifying)
    override suspend fun discard(keep: ReleaseFile?) = withContext(Dispatchers.IO) { downloads.discard(keep) }

    override suspend fun handOver(file: ReleaseFile, version: String) = withContext(Dispatchers.IO) {
        val from = downloads.whole(file)
        try {
            Files.deleteIfExists(report)
            Files.writeString(handed, "version=$version\nfrom=$running\n")
            when (kind) {
                // Setup waits for Reflux to close, shows how far it is, writes its report and opens Reflux again (install.iss).
                InstallKind.WINDOWS_SETUP -> start(PortableUpdate.quiet(from.toString(), "/SP-", "/SILENT", "/SUPPRESSMSGBOXES", "/NORESTART", "/OPERATION=update", "/AFTERCLOSE=1", "/REPORT=$report"))
                InstallKind.LINUX_SETUP -> {
                    if (!from.toFile().setExecutable(true, true)) throw UpdateProblem("The update can't be run from Reflux's folder. Nothing was changed.")
                    Files.createDirectories(unpacked)
                    start(PortableUpdate.quiet(from.toString(), "--update", "--after-close", "--report=$report").also { it.environment() += mapOf("TMPDIR" to unpacked.toString(), "APPIMAGE_EXTRACT_AND_RUN" to "1") })
                }
                InstallKind.WINDOWS_ZIP, InstallKind.LINUX_TARBALL -> portable.begin(from, report, start)
                else -> throw UpdateProblem("This installation is not updated from inside Reflux.")
            }
            record("The update to $version was handed over (${kind.name}); Reflux closes for it")
            Unit
        } catch (e: IOException) {
            Files.deleteIfExists(handed)
            throw UpdateProblem("The update could not be started: ${e.javaClass.simpleName}. Nothing was changed.", cause = e)
        } catch (e: UpdateProblem) {
            Files.deleteIfExists(handed)
            throw e
        }
    }

    override suspend fun outcome(running: String): String? = withContext(Dispatchers.IO) {
        val asked = read(handed)
        if (isPortable) portable.clear()
        if (asked == null) return@withContext null
        val said = read(report)
        listOf(handed, report).forEach { runCatching { Files.deleteIfExists(it) } }
        if (Files.exists(unpacked)) runCatching { PortableUpdate.deleteTree(unpacked) }
        val wanted = asked.getProperty("version")
        if (wanted == running) { record("Reflux was updated from ${asked.getProperty("from")} to $running"); downloads.discard(null); return@withContext null }
        val why = said?.getProperty("problem")
        record("The update to $wanted was not installed: ${why ?: "nothing was reported"}")
        why ?: "The update was not installed. This is still Reflux $running, and your library is as it was."
    }

    private fun read(file: Path): Properties? = runCatching {
        // Lines of name=value, whose values are paths and sentences as they are: a backslash in them means itself.
        Properties().apply { load(StringReader(Files.readString(file).removePrefix("\uFEFF").replace("\\", "\\\\"))) }
    }.getOrNull()

    companion object {
        /** Null where this kind of installation is not updated from inside Reflux. */
        fun of(kind: InstallKind, launcher: Path?, data: Path, running: String, route: ((String) -> java.net.URI)?, record: (String) -> Unit): DesktopInstaller? {
            val beside = launcher?.toAbsolutePath()?.parent ?: return null
            val folder = when (kind) {
                InstallKind.WINDOWS_SETUP, InstallKind.WINDOWS_ZIP -> beside
                InstallKind.LINUX_SETUP, InstallKind.LINUX_TARBALL -> beside.parent ?: return null
                else -> return null
            }
            val work = data.resolve("updates")
            return DesktopInstaller(kind, folder, work, running, if (route == null) UpdateDownloads(work, record = record) else UpdateDownloads(work, route = route, record = record), record)
        }
    }
}
