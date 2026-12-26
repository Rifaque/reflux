package dev.reflux.desktop.setup

import dev.reflux.desktop.LINUX_WINDOW_CLASS
import dev.reflux.desktop.LinuxDesktopEntry
import dev.reflux.desktop.LinuxPlaybackSetup
import java.nio.file.Files
import java.nio.file.Path

/** What Setup finds out about the computer before it offers anything. Nothing here changes it. */
internal data class SetupComputer(
    val name: String,
    /** `ID` and `ID_LIKE` of `/etc/os-release`, in that order. */
    val ids: List<String>,
    val osRelease: String?,
    /** `/usr` belongs to an image of the whole system: packages are not added the ordinary way. */
    val readOnly: Boolean,
    val desktop: String,
    val session: String,
    val asRoot: Boolean,
) {
    companion object {
        fun read(env: Map<String, String> = System.getenv(), root: Path = Path.of("/")): SetupComputer {
            val text = listOf("etc/os-release", "usr/lib/os-release").firstNotNullOfOrNull { runCatching { Files.readString(root.resolve(it)) }.getOrNull() }
            val fields = fields(text)
            return SetupComputer(
                name = fields["PRETTY_NAME"] ?: fields["NAME"] ?: "this Linux", osRelease = text,
                ids = (listOfNotNull(fields["ID"]) + fields["ID_LIKE"].orEmpty().split(' ')).map { it.lowercase() }.filter { it.isNotBlank() },
                readOnly = Files.exists(root.resolve("run/ostree-booted")),
                desktop = env["XDG_CURRENT_DESKTOP"].orEmpty(), session = env["XDG_SESSION_TYPE"].orEmpty(),
                asRoot = runCatching { Files.getAttribute(Path.of("/proc/self"), "unix:uid") as Int == 0 }.getOrDefault(false),
            )
        }

        private fun fields(text: String?): Map<String, String> = text.orEmpty().lines().filter { '=' in it && !it.startsWith("#") }
            .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim().trim('"', '\'') }
    }
}

/** A Reflux that Setup did not put there. It is never changed: Setup says whose it is, and what its own way of removing it is. */
internal sealed interface SetupOther {
    /** A package manager's: two of them would fight over one menu entry, so Setup waits until it is gone. */
    data class Package(val manager: String, val remove: String, val version: String? = null) : SetupOther

    /** Flatpak's: its library is apart, in its own folder. */
    data class Flatpak(val remove: String) : SetupOther

    /** An archive or a portable AppImage the menu starts now: it stays where it is, and the menu starts the new one. */
    data class Portable(val program: Path) : SetupOther

    companion object {
        const val FLATPAK = dev.reflux.core.update.InstallKind.FLATPAK_ID
        private val PACKAGED = listOf("/opt/reflux", "/usr/lib/reflux", "/usr/share/reflux")

        fun find(
            places: SetupPlaces, installed: Path?, root: Path = Path.of("/"),
            run: (List<String>) -> Pair<Int, String>? = { SetupPrograms.run(*it.toTypedArray()) },
        ): List<SetupOther> = buildList {
            owner(root, run)?.let(::add)
            // Asked of the files first: a computer without Flatpak has neither, and nothing is started for it.
            val exported = listOf(root.resolve("var/lib/flatpak/app/$FLATPAK"), places.dataHome.resolve("flatpak/app/$FLATPAK"))
            exported.firstOrNull { Files.isDirectory(it) }?.let { add(Flatpak("flatpak uninstall ${if (it.startsWith(places.dataHome)) "--user " else ""}$FLATPAK")) }
            val entry = runCatching { Files.readString(places.entry) }.getOrNull()
            if (entry != null && LinuxDesktopEntry.MANAGED in entry && (installed == null || !LinuxDesktopEntry.starts(entry, installed))) {
                LinuxDesktopEntry.program(entry)?.takeIf { Files.exists(it) }?.let { add(Portable(it)) }
            }
        }

        private fun owner(root: Path, run: (List<String>) -> Pair<Int, String>?): Package? {
            val folder = PACKAGED.map { root.resolve(it.drop(1)) }.firstOrNull { Files.exists(it.resolve("lib/${LinuxDesktopEntry.PACKAGED_MARK}")) }
            val launcher = (folder?.resolve("bin/Reflux") ?: root.resolve("usr/bin/$LINUX_WINDOW_CLASS").takeIf { Files.exists(it) })?.toString() ?: return null
            fun answers(vararg command: String) = run(command.toList())?.first == 0
            fun version(vararg command: String) = run(command.toList())?.takeIf { it.first == 0 }?.second?.trim()?.substringAfterLast(' ')?.takeIf { it.isNotEmpty() }
            return when {
                answers("dpkg", "-S", launcher) -> Package("APT", "sudo apt remove reflux", version("dpkg-query", "-W", "-f", "\${Version}", "reflux"))
                answers("rpm", "-qf", launcher) -> Package("DNF", "sudo dnf remove reflux", version("rpm", "-q", "--qf", "%{VERSION}-%{RELEASE}", "reflux"))
                answers("pacman", "-Qo", launcher) -> Package("Pacman", "sudo pacman -R reflux", version("pacman", "-Q", "reflux"))
                folder != null -> Package("a package manager", "")
                else -> null
            }
        }
    }
}

/**
 * The one package Reflux needs from the system, libmpv, and the command that installs it: fixed here for each distribution, shown before it is
 * run, and run by the system's own package manager after the system's own question (`pkexec`). No repository is added and no list is
 * refreshed by it. Null where the distribution is not known or its packages are not added this way.
 */
internal data class SetupLibrary(val packageName: String, val command: List<String>, val shown: String) {
    companion object {
        fun of(computer: SetupComputer, askers: List<String> = listOf(SetupPackage.PKEXEC), exists: (String) -> Boolean = { Files.isExecutable(Path.of(it)) }): SetupLibrary? {
            val shown = LinuxPlaybackSetup.command(computer.osRelease) ?: return null
            val name = shown.substringAfterLast(' ')
            val command = when (shown.split(' ')[1]) {
                "apt" -> listOf("/usr/bin/apt-get", "install", "-y", name)
                "dnf" -> listOf("/usr/bin/dnf", "install", "-y", name)
                "pacman" -> listOf("/usr/bin/pacman", "-S", "--needed", "--noconfirm", name)
                else -> return SetupLibrary(name, emptyList(), shown)
            }
            val possible = !computer.readOnly && exists(command.first()) && askers.any(exists)
            return SetupLibrary(name, if (possible) listOf(SetupPackage.PKEXEC) + command else emptyList(), shown)
        }

        /** Loaded as Reflux loads it: a list of packages does not say whether it works. */
        fun works(): Boolean = runCatching { dev.reflux.playback.mpv.MpvProbe.createOrNull() != null }.getOrDefault(false)
    }
}
