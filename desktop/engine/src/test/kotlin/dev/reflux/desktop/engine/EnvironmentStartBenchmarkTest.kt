package dev.reflux.desktop.engine

import dev.reflux.core.diagnostics.StartLog
import dev.reflux.core.diagnostics.StartTrace
import dev.reflux.library.ConfigSeal
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * PERF-02: where the part of a desktop start that happens before the window goes, measured on the JVM with the steps of
 * [StartTrace] around [DesktopEnvironment]'s construction, in a library of its own in a temporary folder (never the person's).
 * It is a measurement, not a gate, unless `REFLUX_BENCHMARK=1` asks for the figures: then each of [RUNS] constructions prints
 * one line, `env-start run=N total=ms step=ms ...`, for the record. The first run is the one that pays for class loading.
 */
class EnvironmentStartBenchmarkTest {
    private fun construct(): Pair<Long, String> {
        val steps = StringBuilder()
        val zero = System.nanoTime()
        var last = zero
        StartTrace.follow(
            StartLog(0, { (System.nanoTime() - zero) / 1_000 }, guard = { it() }) { line -> steps.append(line) },
        )
        val data = Files.createTempDirectory("reflux-start-bench")
        try {
            DesktopEnvironment(data, sealFor = { _, _ -> ConfigSeal.None })
            StartTrace.usable("done")
        } finally {
            StartTrace.follow(null)
            data.toFile().deleteRecursively()
        }
        last = System.nanoTime()
        return (last - zero) / 1_000_000 to steps.toString()
    }

    @Test
    fun theEnvironmentComesUpAndEachStepIsNamed() {
        val (total, steps) = construct()
        // Microseconds in the trace. Every step the start-up trace names is there, in order.
        val names = steps.split(' ').map { it.substringBefore('=') }
        for (expected in listOf("library_open", "sources_made", "connections_checked", "done")) assertTrue(expected in names, "$expected in $steps")
        assertTrue(names.indexOf("library_open") < names.indexOf("sources_made"))
        // PERF-02: the playback engine's library is not loaded before the window needs anything of it.
        assertTrue("libmpv_loaded" !in names, "libmpv is loaded when the first file is probed, not by the environment: $steps")
        println("env-start first total=${total}ms $steps")
        if (System.getenv("REFLUX_BENCHMARK") == "1") repeat(RUNS) { run -> construct().let { (ms, s) -> println("env-start run=${run + 1} total=${ms}ms $s") } }
    }

    private companion object {
        const val RUNS = 9
    }
}
