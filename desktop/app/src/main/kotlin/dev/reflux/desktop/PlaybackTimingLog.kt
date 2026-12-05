package dev.reflux.desktop

import dev.reflux.playback.mpv.MpvPlayer

/**
 * An opt-in record of how playback keeps time (RC 1 Part 2, B-139: a tester saw the picture slow down and the sound run ahead of
 * it as a film went on). Off unless `REFLUX_PLAYBACK_TIMING` is set in the environment; then, every [intervalMs] while a film
 * plays, one line in the diagnostics log: where playback is, how far the picture is from the sound, what libmpv dropped or showed
 * late, the rates it measured, the integrated renderer's draws (Linux), and the process's memory and processor time. Nothing that
 * names a file, a server or a person. The log is bounded ([dev.reflux.desktop.engine.DiagnosticLog]).
 */
internal class PlaybackTimingLog(
    private val engine: MpvPlayer,
    private val renderer: LinuxGlVideo?,
    private val record: (String) -> Unit,
    private val intervalMs: Long = INTERVAL_MS,
) {
    @Volatile private var running = true
    private val started = System.nanoTime()
    private val cpuAtStart = processCpuNanos()

    private val thread = Thread({
        record("Playback timing: on, every ${intervalMs / 1000} s (REFLUX_PLAYBACK_TIMING)")
        while (running) {
            try {
                Thread.sleep(intervalMs)
            } catch (_: InterruptedException) {
                break
            }
            if (!running) break
            runCatching { record("Playback timing: ${sample()}") }
        }
    }, "reflux-playback-timing").apply { isDaemon = true }

    fun start() = thread.start()

    fun stop() {
        if (!running) return
        running = false
        thread.interrupt()
        runCatching { record("Playback timing: at the end: ${sample()}") }
    }

    private fun sample(): String {
        val p = { name: String -> engine.property(name) ?: "-" }
        val wall = (System.nanoTime() - started) / 1_000_000_000.0
        val cpu = (processCpuNanos() - cpuAtStart) / 1_000_000_000.0
        val runtime = Runtime.getRuntime()
        val heapMb = (runtime.totalMemory() - runtime.freeMemory()) / 1_048_576
        return buildString {
            append("t=%.0fs pos=%s pause=%s speed=%s ".format(wall, p("time-pos"), p("pause"), p("speed")))
            append("avsync=${p("avsync")} total-avsync-change=${p("total-avsync-change")} ")
            append("dropped(vo)=${p("frame-drop-count")} dropped(decoder)=${p("decoder-frame-drop-count")} ")
            append("delayed=${p("vo-delayed-frame-count")} mistimed=${p("mistimed-frame-count")} ")
            append("fps(container)=${p("container-fps")} fps(estimated)=${p("estimated-vf-fps")} ")
            append("display-fps=${p("display-fps")} estimated-display-fps=${p("estimated-display-fps")} vsync-ratio=${p("vsync-ratio")} ")
            append("video-sync=${p("video-sync")} display-sync-active=${p("display-sync-active")} ")
            append("cache=${p("demuxer-cache-duration")} paused-for-cache=${p("paused-for-cache")} ")
            append("vo=${p("current-vo")} hwdec=${p("hwdec-current")} ao=${p("current-ao")} audio-rate=${p("audio-params/samplerate")} ")
            renderer?.let { append(it.timingSample()).append(' ') }
            append("heapMb=$heapMb rssMb=${residentMb() ?: "-"} cpuS=%.1f".format(cpu))
        }
    }

    companion object {
        const val INTERVAL_MS = 10_000L
        val enabled: Boolean get() = System.getenv("REFLUX_PLAYBACK_TIMING") != null

        /**
         * The process's processor time, from `java.base` alone: the packaged runtime is linked without `java.management`, and
         * reaching for it there ended Reflux as playback started (found in the QA VM, 2026-12-05).
         */
        private fun processCpuNanos(): Long =
            runCatching { ProcessHandle.current().info().totalCpuDuration().orElse(null)?.toNanos() }.getOrNull() ?: 0L

        /** Resident memory, on Linux from the kernel; null elsewhere. */
        private fun residentMb(): Long? = runCatching {
            java.io.File("/proc/self/status").takeIf { it.exists() }?.useLines { lines ->
                lines.firstOrNull { it.startsWith("VmRSS:") }?.filter(Char::isDigit)?.toLong()?.div(1024)
            }
        }.getOrNull()
    }
}
