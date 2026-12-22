package dev.reflux.desktop

import dev.reflux.desktop.engine.CommandRunner
import dev.reflux.desktop.engine.ProcessRunner
import dev.reflux.desktop.engine.monitor.BackgroundSchedule
import dev.reflux.desktop.engine.monitor.DESKTOP_INTERVAL_MINUTES
import dev.reflux.desktop.engine.monitor.SystemdUserTimer
import dev.reflux.desktop.engine.monitor.WindowsTaskSchedule
import dev.reflux.desktop.engine.monitor.installedLauncher
import dev.reflux.ui.state.MonitoringPlatform
import java.nio.file.Files
import java.nio.file.Path

/**
 * Background checks on the desktop (BG-03, BG-04, D-28): a task of the Windows Task Scheduler or a systemd user timer, made when the viewer
 * turns notifications on and removed when they turn them off. Each run is a short start of this program that checks, tells and ends.
 */
internal class DesktopMonitoring(private val schedule: BackgroundSchedule?, private val windows: Boolean, private val runner: CommandRunner = ProcessRunner()) : MonitoringPlatform {
    override val promise: String = if (schedule == null) {
        "Background checks need the installed Reflux; this one is run from a build, so nothing is scheduled."
    } else {
        "Reflux is started for a moment every $DESKTOP_INTERVAL_MINUTES minutes while you are signed in, checks, and closes. Turning this off removes it."
    }

    override val supportsUnmeteredOnly: Boolean get() = !windows

    override fun notificationsAllowed(): Boolean = windows || runCatching { runner.run(listOf("notify-send", "--version"), null).exitCode == 0 }.getOrDefault(false)

    override fun syncSchedule(wanted: Boolean, unmeteredOnly: Boolean) {
        val schedule = schedule ?: return
        if (wanted) schedule.create() else schedule.remove()
    }

    override fun openSystemSettings(): Boolean = windows && runCatching { ProcessBuilder("cmd.exe", "/c", "start", "ms-settings:notifications").start(); true }.getOrDefault(false)

    companion object {
        /**
         * Null in a Flatpak: its sandbox reaches neither the person's systemd nor a unit folder systemd reads, so a check with Reflux
         * closed cannot be promised, and Settings does not offer one (B-260).
         */
        fun forThisSystem(
            os: String = System.getProperty("os.name").orEmpty(),
            runner: CommandRunner = ProcessRunner(),
            flatpak: Boolean = System.getenv("FLATPAK_ID") != null || Files.exists(Path.of("/.flatpak-info")),
        ): DesktopMonitoring? {
            val windows = os.startsWith("Windows")
            if (flatpak && !windows) return null
            val launcher = installedLauncher()
            val schedule = when {
                windows -> WindowsTaskSchedule(runner, launcher)
                os.startsWith("Linux") -> SystemdUserTimer(runner, launcher, SystemdUserTimer.defaultDirectory())
                else -> null
            }.takeIf { launcher != null }
            return DesktopMonitoring(schedule, windows, runner)
        }
    }
}
