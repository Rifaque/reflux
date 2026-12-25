package dev.reflux.desktop.setup

import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit

/** Programs running from a folder, read from `/proc`: this person's own, which are the only ones that can be. Setup itself is not one. */
internal object RunningPrograms {
    fun anyIn(folder: Path): Boolean {
        val proc = Path.of("/proc")
        if (!Files.isDirectory(proc)) return false
        val inside = SetupEngine.real(folder)
        val me = ProcessHandle.current().pid().toString()
        return Files.newDirectoryStream(proc, "[0-9]*").use { all ->
            all.any { process ->
                process.fileName.toString() != me &&
                    runCatching { Files.readSymbolicLink(process.resolve("exe")).startsWith(inside) }.getOrDefault(false)
            }
        }
    }
}

/** Programs that Setup starts, without what the AppImage's runtime put in the environment: it names a folder that goes when Setup ends. */
internal object SetupPrograms {
    private val RUNTIMES_OWN = listOf("APPIMAGE", "APPDIR", "ARGV0", "OWD", "APPIMAGE_EXTRACT_AND_RUN", "_JPACKAGE_LAUNCHER")

    fun builder(vararg command: String): ProcessBuilder = ProcessBuilder(*command).also { it.environment().keys.removeAll(RUNTIMES_OWN.toSet()) }

    /** The end of what [command] said and its exit code; null where it is not there or does not end in time. */
    fun run(vararg command: String, seconds: Long = 15): Pair<Int, String>? = runCatching {
        val out = Files.createTempFile("reflux-setup", ".txt")
        try {
            val process = builder(*command).redirectErrorStream(true).redirectOutput(out.toFile()).redirectInput(ProcessBuilder.Redirect.from(java.io.File("/dev/null"))).start()
            if (!process.waitFor(seconds, TimeUnit.SECONDS)) { process.destroyForcibly(); return null }
            process.exitValue() to Files.readString(out).trim()
        } finally {
            Files.deleteIfExists(out)
        }
    }.getOrNull()

    /** Opens the installed Reflux, which stays open when Setup has ended. */
    fun open(folder: Path) {
        val nothing = ProcessBuilder.Redirect.DISCARD
        builder(folder.resolve("bin/Reflux").toString()).directory(folder.parent.toFile()).redirectOutput(nothing).redirectError(nothing).start()
    }
}

/** Whether a copy of Reflux starts where it lies: a drive that lets nothing run, or a system it is not for, is found before the old one goes. */
internal object SetupTrial {
    const val ARGUMENT = "--setup-trial"
    const val ANSWER = "Reflux starts"

    fun problem(folder: Path): String? {
        val launcher = folder.resolve("bin/Reflux").toString()
        val said = SetupPrograms.run(launcher, ARGUMENT, seconds = 60) ?: return "it can't be run there. The drive may not allow programs."
        return if (said.first == 0 && ANSWER in said.second) null else said.second.lines().lastOrNull { it.isNotBlank() }?.take(200)?.plus(".") ?: "it ended with ${said.first}."
    }
}

/** A shortcut on the desktop is a program to start only once the desktop has been told that it may be; each has its own way, and none is needed to install. */
internal object DesktopShortcut {
    fun allow(shortcut: Path) {
        shortcut.toFile().setExecutable(true, false)
        SetupPrograms.run("gio", "set", shortcut.toString(), "metadata::trusted", "true", seconds = 5)
        val sum = runCatching { java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(shortcut))) }.getOrNull() ?: return
        SetupPrograms.run("gio", "set", "-t", "string", shortcut.toString(), "metadata::xfce-exe-checksum", sum, seconds = 5)
    }

    /** `XDG_DESKTOP_DIR` from `user-dirs.dirs`, if that folder is there and is not the home folder itself (which is how it is said that there is none). */
    fun folder(home: Path, configHome: Path): Path? {
        val said = runCatching { Files.readAllLines(configHome.resolve("user-dirs.dirs")) }.getOrNull()
            ?.firstOrNull { it.trim().startsWith("XDG_DESKTOP_DIR=") }?.substringAfter('=')?.trim()?.trim('"')
        val path = when {
            said == null -> home.resolve("Desktop")
            said.startsWith("\$HOME") -> home.resolve(said.removePrefix("\$HOME").trimStart('/'))
            said.startsWith("/") -> Path.of(said)
            else -> return null
        }
        return path.takeIf { it.normalize() != home.normalize() && Files.isDirectory(it) }
    }
}
