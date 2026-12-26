package dev.reflux.desktop

import dev.reflux.desktop.engine.monitor.appImageFile
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

/**
 * Reflux's own desktop entry on Linux, kept by Reflux itself (the owner's request in the final CachyOS session, 2026-11-25):
 * a dock or task bar on Wayland finds a window's icon only through a desktop entry named for its app id ([LINUX_WINDOW_CLASS]),
 * never from the window, and a file manager shows no icon for a Linux executable. Without the entry the dock showed a generic
 * icon for Reflux until `bin/install-desktop-entry` had been run (measured on Hyprland with Noctalia's dock). So a packaged
 * Reflux writes the same entry that script writes, at every start:
 *
 * - `<data home>/applications/reflux.desktop`, for menus, docks and launchers: written when there is none and Reflux has not
 *   written one before, or rewritten when it is Reflux's own ([MANAGED], the script writes it too) and the folder has moved.
 *   An entry without [MANAGED] (made or edited by someone) is left as it is; one Reflux wrote and someone then removed
 *   (`install-desktop-entry --remove`) is not put back ([INSTALLED_MARK] in Reflux's data folder says it was written once).
 * - `Reflux.desktop` in the extracted folder itself, beside `bin`, so the file manager shows Reflux's logo where it was unpacked
 *   (a folder that cannot be written, such as one installed by a package, is left alone).
 *
 * Only a packaged Reflux does this (`jpackage.app-path` is the launcher's path); a build run from Gradle or a test never writes
 * outside its own data folder. Everything is written atomically; a failure is only logged.
 *
 * Installed by the Ubuntu package ([PACKAGED_MARK] in its `lib`), Reflux writes nothing: the package puts the system's entry in
 * place, and a user's own would shadow it and outlive `apt remove` as a launcher to nothing (RC 1 Part 2, E). An entry Reflux
 * wrote from an archive earlier ([MANAGED]) is taken away then, so the package's is the one menus show; one made or edited by
 * someone is left as it is.
 */
internal object LinuxDesktopEntry {
    const val MANAGED = "X-Reflux-Managed=true"
    const val INSTALLED_MARK = "desktop-entry-installed"

    /** In an installed image's `lib`: a package installed it (desktop/app/build.gradle.kts, packageLinuxDeb). */
    const val PACKAGED_MARK = "installed-by-package"

    /** What was done, for the log; null when nothing was written. */
    fun keep(
        launcher: Path?,
        dataHome: Path,
        refluxData: Path,
        os: String = System.getProperty("os.name").orEmpty(),
        appImage: String? = appImageFile(launcher?.toString()),
        flatpak: Boolean = System.getenv("FLATPAK_ID") != null || Files.exists(Path.of("/.flatpak-info")),
    ): String? {
        // A Flatpak's menu entry is the one Flatpak exports; a path inside the sandbox starts nothing outside it.
        if (!os.startsWith("Linux") || launcher == null || flatpak) return null
        val folder = launcher.toAbsolutePath().parent?.parent ?: return null
        val icon = folder.resolve("lib/Reflux.png")
        if (!Files.isRegularFile(icon)) return null
        // Reflux Setup writes the entry of what it installs, and takes it away.
        if (Files.exists(folder.resolve("lib/${dev.reflux.desktop.setup.SetupEngine.SETUP_MARK}"))) return null
        if (Files.exists(folder.resolve("lib/$PACKAGED_MARK"))) return yieldToPackage(dataHome.resolve("applications/$LINUX_WINDOW_CLASS.desktop"))
        // An AppImage's folder is gone when it exits: the entry starts the file, with a copy of the icon that stays.
        val started = appImage?.let { Path.of(it) }
        val kept = started?.let { keptIcon(icon, refluxData) }
        val text = (if (started == null) entry(folder) else kept?.let { entry(started, it) })
            ?: return "Reflux's desktop entry was not written: its path (${started ?: folder}) cannot be started from a menu"
        val done = mutableListOf<String>()
        val applications = dataHome.resolve("applications")
        val target = applications.resolve("$LINUX_WINDOW_CLASS.desktop")
        val mark = refluxData.resolve(INSTALLED_MARK)
        val existing = runCatching { Files.readString(target) }.getOrNull()
        when {
            existing == text -> {}
            existing == null && Files.exists(mark) -> {}
            existing != null && MANAGED !in existing -> {}
            else -> runCatching {
                write(target, text)
                Files.writeString(mark, folder.toString())
                done += if (existing == null) "added $target" else "updated $target for $folder"
            }.onFailure { done += "could not write $target: ${it.message}" }
        }
        val beside = folder.resolve("Reflux.desktop")
        if (started == null && runCatching { Files.readString(beside) }.getOrNull() != text && Files.isWritable(folder)) {
            runCatching { write(beside, text); beside.toFile().setExecutable(true, false) }
                .onSuccess { done += "added $beside" }
        }
        return done.takeIf { it.isNotEmpty() }?.joinToString("; ", prefix = "Reflux's desktop entry: ")
    }

    /** Installed by a package: no entry of Reflux's own, and an archive's earlier one ([MANAGED]) removed so the package's shows. */
    private fun yieldToPackage(target: Path): String? {
        val existing = runCatching { Files.readString(target) }.getOrNull() ?: return null
        if (MANAGED !in existing) return null
        return runCatching { Files.delete(target); "Reflux's desktop entry: removed $target, an archive's, so the package's entry is the one shown" }
            .getOrElse { "Reflux's desktop entry: could not remove $target: ${it.message}" }
    }

    /** The entry for Reflux unpacked in [folder], as `bin/install-desktop-entry` writes it; null where a menu could not start it. */
    fun entry(folder: Path): String? = entry(folder.resolve("bin/Reflux"), folder.resolve("lib/Reflux.png"))

    /** The entry Reflux Setup writes for what it installed in [folder]: the same, and a way to uninstall it. */
    fun setupEntry(folder: Path): String? = entry(folder)?.let { entry ->
        entry + "Actions=uninstall;\n\n[Desktop Action uninstall]\nName=Uninstall Reflux\nExec=${startLine(folder)} --setup --uninstall\n"
    }

    /** Whether an entry's text starts the Reflux in [folder]. */
    fun starts(text: String, folder: Path): Boolean = text.lineSequence().any { it == "Exec=${startLine(folder)}" }

    /** The program an entry of Reflux's own starts, or null where its line is not one Reflux writes. */
    fun program(text: String): Path? {
        val line = text.lineSequence().firstOrNull { it.startsWith("Exec=\"") }?.removePrefix("Exec=\"")?.substringBeforeLast('"') ?: return null
        val path = line.replace("\\\\\\\\", "\u0000").replace("\\\\", "").replace('\u0000', '\\')
        return runCatching { Path.of(path) }.getOrNull()?.takeIf { it.isAbsolute && quote(path) == "\"$line\"" }
    }

    private fun startLine(folder: Path) = quote(folder.resolve("bin/Reflux").toString().replace(File.separatorChar, '/'))

    /** The entry that starts [program] and shows [icon]; null where a menu could not start it. */
    private fun entry(program: Path, icon: Path): String? {
        // Only the separator becomes a slash: on Linux a backslash is a character of the name.
        val path = program.toString().replace(File.separatorChar, '/')
        if ('%' in path || '\n' in path || '\r' in path) return null
        return """
            [Desktop Entry]
            Type=Application
            Name=Reflux
            GenericName=Media Player
            Comment=Play and organise your own films and shows
            Exec=${quote(path)}
            Icon=${plain(icon.toString().replace(File.separatorChar, '/'))}
            Terminal=false
            StartupNotify=false
            StartupWMClass=$LINUX_WINDOW_CLASS
            Categories=AudioVideo;Video;Player;
            Keywords=movies;films;shows;tv;player;jellyfin;plex;
            $MANAGED
        """.trimIndent() + "\n"
    }

    private fun keptIcon(icon: Path, refluxData: Path): Path? = runCatching {
        val copy = refluxData.resolve("desktop-icon.png")
        Files.createDirectories(refluxData)
        Files.copy(icon, copy, StandardCopyOption.REPLACE_EXISTING)
        copy
    }.getOrNull()

    /**
     * The Desktop Entry Specification's quoting for Exec, as the script has it: in double quotes; `"`, `` ` ``, `$` and `\` escaped
     * with a backslash, itself written twice because a string's own escapes are read first.
     */
    internal fun quote(value: String): String = "\"" + buildString {
        for (c in value) when (c) {
            '\\' -> append("\\\\\\\\")
            '"', '`', '$' -> append("\\\\").append(c)
            else -> append(c)
        }
    } + "\""

    /** Icon is a plain string: only a backslash is escaped. */
    internal fun plain(value: String): String = value.replace("\\", "\\\\")

    private fun write(target: Path, text: String) {
        Files.createDirectories(target.parent)
        val temporary = target.resolveSibling(target.fileName.toString() + ".tmp")
        Files.writeString(temporary, text)
        Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }

    /** `$XDG_DATA_HOME`, or `~/.local/share`. */
    fun dataHome(): Path = System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() }?.let(Path::of)
        ?: Path.of(System.getProperty("user.home"), ".local", "share")

    /** The packaged launcher's path, set by jpackage's launcher; null when not run from a package. */
    fun launcher(): Path? = System.getProperty("jpackage.app-path")?.takeIf { it.isNotBlank() }?.let(Path::of)
}
