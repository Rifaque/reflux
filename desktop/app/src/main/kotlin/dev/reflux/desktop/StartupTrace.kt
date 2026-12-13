package dev.reflux.desktop

import dev.reflux.core.diagnostics.StartLog
import dev.reflux.core.diagnostics.StartTrace
import java.lang.management.ManagementFactory

/**
 * Where a desktop start's time goes (B-022, B-041, PERF-01): the steps of [StartTrace] from the JVM's own start, printed once
 * Home has its content (or the question of who is watching is there), only when `REFLUX_STARTUP_TRACE=1` (or
 * `-Dreflux.startupTrace=true`) asks for them, and appended to the file `REFLUX_STARTUP_TRACE_FILE` names, if any (a packaged
 * app's launcher does not pass its child's output on). `jvm` is when the JVM started, as a time of day in milliseconds, so
 * that whoever started the process can see what came before it. It changes nothing else.
 */
internal object StartupTrace {
    fun begin() {
        val file = System.getenv("REFLUX_STARTUP_TRACE_FILE")
        if (System.getenv("REFLUX_STARTUP_TRACE") != "1" && System.getProperty("reflux.startupTrace") != "true" && file == null) return
        val jvm = runCatching { ManagementFactory.getRuntimeMXBean().startTime }.getOrDefault(System.currentTimeMillis())
        StartTrace.follow(
            StartLog(jvm, System::currentTimeMillis, guard = { synchronized(this, it) }) { steps ->
                val line = "reflux-startup jvm=$jvm $steps"
                System.err.println(line)
                file?.let { runCatching { java.io.File(it).appendText(line + System.lineSeparator()) } }
            },
        )
    }
}
