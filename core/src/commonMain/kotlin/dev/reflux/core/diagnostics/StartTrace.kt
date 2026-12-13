package dev.reflux.core.diagnostics

import kotlin.concurrent.Volatile

/**
 * Where a start's time goes (PERF-01, PERF-04): steps named by the code that takes them, wherever it is. Nobody listens
 * unless a shell was asked to ([follow]); then a step costs a clock read. A name is a fixed word of the code's own, never a
 * title, an address or an account.
 */
object StartTrace {
    @Volatile
    private var log: StartLog? = null

    fun follow(log: StartLog?) {
        this.log = log
    }

    /** A step is done. */
    fun mark(name: String) {
        log?.mark(name)
    }

    /** What the person waits for is on screen: the steps so far are said, and later ones as they come. */
    fun usable(name: String) {
        log?.usable(name)
    }
}

/** The steps of one start, in milliseconds after [zero] on the clock [now]. [say] gets one line; the calls come from several threads, so [guard] runs each alone. */
class StartLog(
    private val zero: Long,
    private val now: () -> Long,
    private val guard: (() -> Unit) -> Unit,
    private val say: (String) -> Unit,
) {
    private val steps = mutableListOf<String>()
    private var said = false

    fun mark(name: String) {
        val at = now() - zero
        guard {
            val step = "${name.replace(' ', '_')}=$at"
            if (said) say("later $step") else steps += step
        }
    }

    fun usable(name: String) {
        mark(name)
        guard {
            if (!said) say(steps.joinToString(" "))
            said = true
        }
    }
}
