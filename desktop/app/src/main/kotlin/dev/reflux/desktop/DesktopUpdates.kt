package dev.reflux.desktop

import dev.reflux.core.update.Ed25519Verifier
import dev.reflux.core.update.InstallKind
import dev.reflux.core.update.ReleaseKeys
import dev.reflux.library.net.JdkHttpFetcher
import dev.reflux.ui.state.UpdateSupport
import java.nio.file.Files
import java.nio.file.Path

/**
 * How this desktop Reflux was installed, and with it who updates it (UPD-03, UPD-04): the Windows installer's own folder, a
 * Windows archive, a Linux package (a marker in `lib`, with the family read from `/etc/os-release`), or a Linux archive. A build
 * run from Gradle or a test is a development build and asks nothing. Reflux reads the website's signed release information
 * and tells; it runs no installer and no package manager (UPD-04, D-37: link first).
 */
internal object DesktopUpdates {
    /** Files the Windows installer leaves in its folder: Inno Setup's own uninstaller and the installer's list of files. */
    private val SETUP_FILES = listOf("unins000.exe", "install-manifest.txt")

    fun install(
        os: String,
        launcher: Path?,
        osRelease: String?,
        exists: (Path) -> Boolean = { Files.exists(it) },
    ): InstallKind {
        launcher ?: return InstallKind.DEVELOPMENT
        val folder = launcher.toAbsolutePath().parent ?: return InstallKind.DEVELOPMENT
        return when {
            os.startsWith("Windows") -> if (SETUP_FILES.any { exists(folder.resolve(it)) }) InstallKind.WINDOWS_SETUP else InstallKind.WINDOWS_ZIP
            os.startsWith("Linux") -> {
                // The launcher is `<image>/bin/Reflux`; a package puts its marker in `<image>/lib`.
                val packaged = folder.parent?.let { exists(it.resolve("lib/${LinuxDesktopEntry.PACKAGED_MARK}")) } == true
                InstallKind.linux(packaged, osRelease)
            }
            else -> InstallKind.DEVELOPMENT
        }
    }

    fun support(): UpdateSupport {
        val os = System.getProperty("os.name").orEmpty()
        val launcher = LinuxDesktopEntry.launcher()
        val osRelease = if (os.startsWith("Linux")) runCatching { Files.readString(Path.of("/etc/os-release")) }.getOrNull() else null
        val kind = install(os, launcher, osRelease)
        // This version's changelog section, built in (generateWhatsNew), so it reads offline.
        val whatsNew = DesktopUpdates::class.java.getResource("/dev/reflux/desktop/whats-new.md")?.readText(Charsets.UTF_8)
        if (!kind.checks) return UpdateSupport(kind, whatsNew = whatsNew)
        return UpdateSupport(
            kind,
            // A fixed name and nothing else about this Reflux or this computer: the request is the same for everyone (UPD-02).
            fetcher = JdkHttpFetcher(userAgent = "Reflux-update-check"),
            baseUrl = ReleaseKeys.FEED_BASE_URL,
            keys = ReleaseKeys.trusted(),
            signatures = Ed25519Verifier,
            whatsNew = whatsNew,
        )
    }
}
