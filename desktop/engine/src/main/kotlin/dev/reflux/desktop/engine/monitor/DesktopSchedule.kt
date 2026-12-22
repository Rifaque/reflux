package dev.reflux.desktop.engine.monitor

import dev.reflux.desktop.engine.CommandRunner
import java.io.File
import java.nio.file.Files
import java.nio.file.Path

/** The argument that makes Reflux check its sources without a window and end (BG-03, BG-04). */
const val BACKGROUND_CHECK_ARGUMENT = "--background-check"

/** How often the desktop checks (D-30). */
const val DESKTOP_INTERVAL_MINUTES = 30

/**
 * A schedule of the person's own that starts a short run of Reflux while it is closed: made when they turn notifications on and removed
 * when they turn them off (D-28). No tray, no service, no startup entry, nothing resident. [launcher] is the installed Reflux; where it is
 * not known (a development run) nothing can be scheduled.
 */
interface BackgroundSchedule {
    /** Whether a schedule exists now. */
    fun exists(): Boolean

    /** Makes it, or makes it again. False where it could not be made. */
    fun create(): Boolean

    /** Removes it, wholly. */
    fun remove(): Boolean
}

/**
 * The Windows Task Scheduler (BG-03): a task of the signed-in person, every [DESKTOP_INTERVAL_MINUTES] minutes, that runs only while they are
 * signed in and needs no administrator. Removed with [remove], and the installer's uninstall removes it too (AC-BG-03-2).
 */
class WindowsTaskSchedule(private val runner: CommandRunner, private val launcher: String?) : BackgroundSchedule {
    override fun exists(): Boolean = runner.runCatchingProcess(listOf("schtasks.exe", "/Query", "/TN", TASK))?.exitCode == 0

    override fun create(): Boolean {
        val exe = launcher ?: return false
        val run = "\"$exe\" $BACKGROUND_CHECK_ARGUMENT"
        return runner.runCatchingProcess(listOf("schtasks.exe", "/Create", "/TN", TASK, "/SC", "MINUTE", "/MO", "$DESKTOP_INTERVAL_MINUTES", "/TR", run, "/F"))?.exitCode == 0
    }

    override fun remove(): Boolean {
        if (!exists()) return true
        return runner.runCatchingProcess(listOf("schtasks.exe", "/Delete", "/TN", TASK, "/F"))?.exitCode == 0
    }

    companion object {
        const val TASK = "Reflux\\Background check"
    }
}

/**
 * A systemd user timer (BG-04): two unit files in the person's own `~/.config/systemd/user`, written when notifications are turned on and
 * deleted when they are turned off (AC-BG-04-3). The service runs once and ends; the timer starts it five minutes after sign-in and every
 * [DESKTOP_INTERVAL_MINUTES] minutes after. Where there is no user systemd, nothing is made.
 */
class SystemdUserTimer(private val runner: CommandRunner, private val launcher: String?, private val directory: Path) : BackgroundSchedule {
    private val service: Path get() = directory.resolve("$UNIT.service")
    private val timer: Path get() = directory.resolve("$UNIT.timer")

    override fun exists(): Boolean = Files.exists(timer)

    override fun create(): Boolean {
        val exe = launcher ?: return false
        Files.createDirectories(directory)
        Files.writeString(service, serviceUnit(exe))
        Files.writeString(timer, timerUnit())
        val reloaded = systemctl("daemon-reload")
        return reloaded && systemctl("enable", "--now", "$UNIT.timer")
    }

    override fun remove(): Boolean {
        if (Files.exists(timer)) systemctl("disable", "--now", "$UNIT.timer")
        Files.deleteIfExists(timer)
        Files.deleteIfExists(service)
        systemctl("daemon-reload")
        return !Files.exists(timer) && !Files.exists(service)
    }

    private fun systemctl(vararg arguments: String): Boolean = runner.runCatchingProcess(listOf("systemctl", "--user") + arguments)?.exitCode == 0

    companion object {
        const val UNIT = "reflux-background-check"

        fun defaultDirectory(env: Map<String, String> = System.getenv(), home: String = System.getProperty("user.home")): Path =
            Path.of(env["XDG_CONFIG_HOME"]?.takeIf { it.isNotBlank() } ?: "$home/.config", "systemd", "user")

        fun serviceUnit(launcher: String): String = """
            [Unit]
            Description=Reflux: check the media sources for new media
            ConditionPathExists=$launcher

            [Service]
            Type=oneshot
            ExecStart="$launcher" $BACKGROUND_CHECK_ARGUMENT
            Nice=10
            TimeoutStartSec=10min
        """.trimIndent() + "\n"

        fun timerUnit(): String = """
            [Unit]
            Description=Reflux: check the media sources every $DESKTOP_INTERVAL_MINUTES minutes

            [Timer]
            OnBootSec=5min
            OnUnitActiveSec=${DESKTOP_INTERVAL_MINUTES}min
            AccuracySec=1min

            [Install]
            WantedBy=timers.target
        """.trimIndent() + "\n"
    }
}

/**
 * The installed Reflux's own executable, which a schedule starts; null while running from a build (the JVM's own `java`),
 * where nothing can be scheduled. From an AppImage it is the AppImage file itself ([appImageFile]).
 */
fun installedLauncher(
    command: String? = ProcessHandle.current().info().command().orElse(null),
    environment: Map<String, String> = System.getenv(),
): String? {
    appImageFile(command, environment)?.let { return it }
    val name = command?.substringAfterLast('/')?.substringAfterLast('\\')?.lowercase() ?: return null
    return command.takeUnless { name.startsWith("java") || name.startsWith("gradle") }
}

/**
 * The AppImage file Reflux was started from, when [command] runs from inside its mounted (or extracted) folder; null
 * otherwise. The command's own path is gone once the AppImage exits, so anything kept for later (a menu entry, a timer, a
 * Steam shortcut) names this instead. `APPIMAGE` alone is not enough: a program started by another AppImage inherits it.
 */
fun appImageFile(command: String?, environment: Map<String, String> = System.getenv()): String? {
    val file = environment["APPIMAGE"]?.takeIf { it.isNotBlank() } ?: return null
    val folder = environment["APPDIR"]?.trimEnd('/')?.takeIf { it.isNotBlank() } ?: return null
    return file.takeIf { command?.startsWith("$folder/") == true }
}
