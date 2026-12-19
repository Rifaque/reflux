package dev.reflux.desktop.engine.monitor

import dev.reflux.desktop.engine.AppDirectories
import dev.reflux.desktop.engine.CommandRunner
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.desktop.engine.ProcessRunner
import dev.reflux.library.FilePassLock
import dev.reflux.library.MonitorRunner
import dev.reflux.library.NotificationSink
import dev.reflux.library.RunConditions
import kotlinx.coroutines.runBlocking
import java.util.TimeZone

/**
 * The run a schedule starts (BG-03, BG-04): the library's own [MonitorRunner] over the same library, sources and credential store as the
 * application, with this system's notifications and the lock that keeps it from writing beside an application. It checks and ends; it
 * opens no window and stays nowhere. Returns the process's exit code: 0 whenever it ran or had nothing to do.
 */
object BackgroundCheck {
    fun run(
        environment: DesktopEnvironment,
        sink: NotificationSink = notificationsOfThisSystem(),
        conditions: RunConditions = RunConditions(metered = LinuxMetered.now(), utcOffsetMs = TimeZone.getDefault().getOffset(System.currentTimeMillis()).toLong()),
    ): Int {
        val runner = MonitorRunner(
            library = environment.library,
            registry = environment.registry,
            sink = sink,
            lock = FilePassLock(AppDirectories.data().toFile()),
            locked = environment::sourceLocked,
            report = { problem, cause -> environment.diagnostics.record(problem, cause) },
        )
        val result = runBlocking { runner.runOnce(conditions) }
        environment.diagnostics.record("Background check: ${result.skipped ?: "ran"}, read ${result.read}, unchanged ${result.unchanged}, locked ${result.locked}, events ${result.events}, told ${result.told}")
        return 0
    }

    /** What shows notifications here: toasts on Windows, the freedesktop service on Linux. */
    fun notificationsOfThisSystem(runner: CommandRunner = ProcessRunner(), os: String = System.getProperty("os.name").orEmpty()): NotificationSink =
        if (os.startsWith("Windows")) WindowsToasts(runner) else LinuxNotifications(runner, AppDirectories.data().resolve("notification-ids").toFile())
}

/** Whether the network is metered, where the desktop can tell: NetworkManager's `Metered` property on Linux. Windows cannot be asked from here, so it is never. */
object LinuxMetered {
    fun now(runner: CommandRunner = ProcessRunner(), os: String = System.getProperty("os.name").orEmpty()): Boolean {
        if (!os.startsWith("Linux")) return false
        val answer = runner.runCatchingProcess(listOf("busctl", "--system", "get-property", "org.freedesktop.NetworkManager", "/org/freedesktop/NetworkManager", "org.freedesktop.NetworkManager", "Metered"))
        // 1 is "yes" and 3 is "guessed yes"; 0 and 2 are unknown and not.
        return answer?.takeIf { it.exitCode == 0 }?.output?.trim()?.removePrefix("u")?.trim() in setOf("1", "3")
    }
}
