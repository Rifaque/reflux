package dev.reflux.desktop

import dev.reflux.core.update.Ed25519Verifier
import dev.reflux.core.update.InstallKind
import dev.reflux.core.update.ReleaseKeys
import dev.reflux.core.update.TrustedKeys
import dev.reflux.core.RefluxBuild
import dev.reflux.desktop.engine.AppDirectories
import dev.reflux.library.net.JdkHttpFetcher
import dev.reflux.ui.state.UpdateSupport
import java.nio.file.Files
import java.nio.file.Path

/**
 * How this desktop Reflux was installed, and with it who updates it (UPD-03, UPD-04): the Windows installer's own folder, a
 * Windows archive, a Flatpak (its sandbox), an AppImage (`APPIMAGE`), a Linux package (a marker in `lib`, with the family read
 * from `/etc/os-release`), or a Linux archive. A build
 * run from Gradle or a test is a development build and asks nothing. Reflux reads the website's signed release information
 * and tells; what Setup or an archive installed it also updates, when asked ([DesktopInstaller]), and it runs no package manager
 * (UPD-04). A build made without the update keys is given no way to the website at all, and says it cannot check.
 */
internal object DesktopUpdates {
    /** Files the Windows installer leaves in its folder: Inno Setup's own uninstaller and the installer's list of files. */
    private val SETUP_FILES = listOf("unins000.exe", "install-manifest.txt")

    fun install(
        os: String,
        launcher: Path?,
        osRelease: String?,
        env: (String) -> String? = System::getenv,
        exists: (Path) -> Boolean = { Files.exists(it) },
    ): InstallKind {
        launcher ?: return InstallKind.DEVELOPMENT
        val folder = launcher.toAbsolutePath().parent ?: return InstallKind.DEVELOPMENT
        return when {
            os.startsWith("Windows") -> if (SETUP_FILES.any { exists(folder.resolve(it)) }) InstallKind.WINDOWS_SETUP else InstallKind.WINDOWS_ZIP
            os.startsWith("Linux") -> {
                if (!env("FLATPAK_ID").isNullOrBlank() || exists(Path.of("/.flatpak-info"))) return InstallKind.LINUX_FLATPAK
                if (isAppImage(folder, env)) return InstallKind.LINUX_APPIMAGE
                if (folder.parent?.let { exists(it.resolve("lib/${dev.reflux.desktop.setup.SetupEngine.SETUP_MARK}")) } == true) return InstallKind.LINUX_SETUP
                // The launcher is `<image>/bin/Reflux`; a package puts its marker in `<image>/lib`.
                val packaged = folder.parent?.let { exists(it.resolve("lib/${LinuxDesktopEntry.PACKAGED_MARK}")) } == true
                InstallKind.linux(packaged, osRelease)
            }
            else -> InstallKind.DEVELOPMENT
        }
    }

    /**
     * The AppImage runtime sets `APPIMAGE` (the file) and `APPDIR` (where it is mounted). Every child inherits both, so a
     * Reflux installed another way and started from some other AppImage is told apart by not running from inside `APPDIR`.
     */
    private fun isAppImage(folder: Path, env: (String) -> String?): Boolean {
        if (env("APPIMAGE").isNullOrBlank()) return false
        val mounted = env("APPDIR")?.takeIf { it.isNotBlank() } ?: return true
        return folder.startsWith(Path.of(mounted).toAbsolutePath())
    }

    fun support(record: (String) -> Unit, close: () -> Unit): UpdateSupport {
        val os = System.getProperty("os.name").orEmpty()
        val launcher = LinuxDesktopEntry.launcher()
        val osRelease = if (os.startsWith("Linux")) runCatching { Files.readString(Path.of("/etc/os-release")) }.getOrNull() else null
        val kind = install(os, launcher, osRelease)
        // This version's changelog section, built in (generateWhatsNew), so it reads offline.
        val whatsNew = DesktopUpdates::class.java.getResource("/dev/reflux/desktop/whats-new.md")?.readText(Charsets.UTF_8)
        val trial = UpdateTrial.read()
        trial?.let { record("This build tries updates: it believes a key made for that, and asks ${it.from}") }
        val installer = DesktopInstaller.of(kind, launcher, AppDirectories.data(), RefluxBuild.VERSION, trial?.let { it::route }, record)
        return support(kind, trial?.keys ?: ReleaseKeys.trusted(), whatsNew, trial?.from, installer, close)
    }

    fun support(kind: InstallKind, keys: TrustedKeys, whatsNew: String?, from: String? = null, installer: DesktopInstaller? = null, close: () -> Unit = {}): UpdateSupport {
        if (!kind.checks || keys.keys.isEmpty()) return UpdateSupport(kind, whatsNew = whatsNew)
        return UpdateSupport(
            kind,
            // A fixed name and nothing else about this Reflux or this computer: the request is the same for everyone (UPD-02).
            fetcher = JdkHttpFetcher(userAgent = "Reflux-update-check"),
            baseUrl = from ?: ReleaseKeys.FEED_BASE_URL,
            keys = keys,
            signatures = Ed25519Verifier,
            whatsNew = whatsNew,
            installer = installer,
            close = close,
        )
    }
}
