package dev.reflux.desktop

import dev.reflux.core.playback.MasterVolume
import dev.reflux.core.playback.SystemVolume
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong

/** The default sink as one read of `pactl`: its name, each channel's volume (65536 is 100 %) and whether it is muted. */
internal class SinkReading(val name: String, val channels: List<Long>, val muted: Boolean) {
    val average: Long get() = if (channels.isEmpty()) 0 else channels.sum() / channels.size
    val volume: MasterVolume get() = MasterVolume(MasterVolumeScale.fromPulse(average), muted)
}

/** What `pactl` prints, read tolerantly: PulseAudio 8 and later, and PipeWire's pipewire-pulse, word it alike. */
internal object PactlParsing {
    private val channel = Regex("""(\d+)\s*/\s*\d+%""")

    /** The channel volumes of `pactl get-sink-volume`'s "Volume: front-left: 42598 /  65% / -11.50 dB, front-right: ..."; empty when none are. */
    fun volumes(text: String): List<Long> =
        text.lineSequence().firstOrNull { it.trimStart().startsWith("Volume:") }?.let { line -> channel.findAll(line).map { it.groupValues[1].toLong() }.toList() }.orEmpty()

    /** The answer of `pactl get-sink-mute` ("Mute: yes"), null when it is not one. */
    fun muted(text: String): Boolean? =
        when (text.lineSequence().firstOrNull { it.trimStart().startsWith("Mute:") }?.substringAfter(':')?.trim()?.lowercase()) {
            "yes", "true" -> true
            "no", "false" -> false
            else -> null
        }

    /** Whether a line of `pactl subscribe` says something that may change the default sink's volume, mute or identity. */
    fun concernsDefaultSink(line: String): Boolean {
        val event = line.trim().removePrefix("Event ")
        return Regex("""'(change|new|remove)' on (sink #\d+|server)\b""").containsMatchIn(event)
    }
}

/**
 * One way to reach the default sink, as the adapter uses it: libpulse, `pactl`, `wpctl` or `amixer` (see
 * [LinuxVolumeBackends]); a fake in tests. Every backend reports in PulseAudio's scale (65536 is 100 %) so that the model
 * and its echo handling are the same for all of them. Methods are called from the adapter's worker thread only.
 */
internal interface PulseTool : AutoCloseable {
    /** What the backend is called in the diagnostics. */
    val label: String get() = "pulse"

    /** The default sink now, or null when there is no sound server or no default sink. */
    fun readDefaultSink(): SinkReading?

    /** Sets each channel of the default sink to [channels] (65536 is 100 %); false when it was refused. */
    fun writeVolumes(channels: List<Long>): Boolean

    fun writeMute(muted: Boolean): Boolean

    /**
     * Calls [onChange] whenever the default sink may have changed (an event, or a poll where the backend has no events)
     * until it is closed or the source ends ([onEnd]); returns the way to stop it, or null when it cannot be started.
     */
    fun subscribe(onChange: () -> Unit, onEnd: () -> Unit): AutoCloseable?

    override fun close() {}
}

/** [PulseTool] over the `pactl` program, which pipewire-pulse answers as PulseAudio does. */
internal class PactlTool(private val program: String = "pactl") : PulseTool {
    override val label: String get() = "pactl"

    override fun readDefaultSink(): SinkReading? {
        val name = run("get-default-sink")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val volumes = PactlParsing.volumes(run("get-sink-volume", "@DEFAULT_SINK@") ?: return null).takeIf { it.isNotEmpty() } ?: return null
        val muted = PactlParsing.muted(run("get-sink-mute", "@DEFAULT_SINK@") ?: return null) ?: return null
        return SinkReading(name, volumes, muted)
    }

    override fun writeVolumes(channels: List<Long>) = run(listOf("set-sink-volume", "@DEFAULT_SINK@") + channels.map { it.toString() }) != null

    override fun writeMute(muted: Boolean) = run("set-sink-mute", "@DEFAULT_SINK@", if (muted) "1" else "0") != null

    override fun subscribe(onChange: () -> Unit, onEnd: () -> Unit): AutoCloseable? {
        val process = try {
            Subprocess.builder(listOf(program, "subscribe")).start()
        } catch (_: IOException) {
            return null
        }
        val reader = Thread({
            try {
                BufferedReader(InputStreamReader(process.inputStream)).forEachLine { if (PactlParsing.concernsDefaultSink(it)) onChange() }
            } catch (_: IOException) {
                // The process was stopped.
            } finally {
                onEnd()
            }
        }, "reflux-pactl-subscribe").apply { isDaemon = true; start() }
        return AutoCloseable {
            process.destroy()
            reader.join(1000)
        }
    }

    private fun run(vararg args: String) = run(args.toList())

    private fun run(args: List<String>): String? = Subprocess.run(listOf(program) + args)
}

/** Runs the audio tools: English and plain whatever the session's locale, bounded in time, never throwing. */
internal object Subprocess {
    fun builder(command: List<String>) = ProcessBuilder(command).also {
        it.environment()["LC_ALL"] = "C"
        it.environment()["LANG"] = "C"
        it.redirectError(ProcessBuilder.Redirect.DISCARD)
    }

    /** The output of [command], or null when it is not installed, exits with an error or does not answer within three seconds. */
    fun run(command: List<String>): String? = try {
        val process = builder(command).start()
        process.outputStream.close()
        val output = process.inputStream.bufferedReader().readText()
        if (!process.waitFor(3, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            null
        } else if (process.exitValue() == 0) output else null
    } catch (_: IOException) {
        null
    }
}

/**
 * The default sink's volume, as pure logic over a [PulseTool]: every method runs on one thread at a time (the
 * [LinuxMasterVolume] worker, or the test).
 */
internal class PulseSinkVolume(private val tool: PulseTool, private val echoes: WriteEchoes) {
    val flows = MasterVolumeFlows()
    private var sink: String? = null
    private var everRead = false

    /** Reads the default sink and tells what changed: another output device or another party's change is an outside change. */
    fun refresh() {
        val reading = tool.readDefaultSink()
        if (reading == null) {
            sink = null
            echoes.reset()
            flows.unreachable()
            return
        }
        val volume = reading.volume
        if (reading.name != sink) {
            val first = !everRead
            everRead = true
            sink = reading.name
            echoes.reset()
            if (first) flows.own(volume) else flows.outside(volume)
            return
        }
        when (echoes.judge(volume, flows.volume.value)) {
            WriteEchoes.Verdict.OUTSIDE -> flows.outside(volume)
            WriteEchoes.Verdict.OWN -> flows.own(volume)
            WriteEchoes.Verdict.STALE -> Unit
        }
    }

    /** Makes the written level the state at once, so the control does not wait for the server. Call before [writeLevel]. */
    fun noteLevel(level: Int) {
        val known = flows.volume.value ?: return
        echoes.wrote(level = level)
        flows.own(known.copy(level = level))
    }

    fun noteMuted(muted: Boolean) {
        val known = flows.volume.value ?: return
        echoes.wrote(muted = muted)
        flows.own(known.copy(muted = muted))
    }

    /** Sets every channel to [level], keeping the balance between them. */
    fun writeLevel(level: Int) {
        val current = tool.readDefaultSink() ?: return refresh()
        val target = MasterVolumeScale.toPulse(level)
        val average = current.average
        // Above 100 % the port shows 100: asking for 100 again is no reason to turn the system down to 100 %.
        if (average > MasterVolumeScale.PULSE_NORM && level >= 100) return
        val channels = if (average == 0L) current.channels.map { target } else current.channels.map { (it * target.toDouble() / average).roundToLong().coerceIn(0, MasterVolumeScale.PULSE_NORM) }
        tool.writeVolumes(channels)
    }

    fun writeMuted(muted: Boolean) {
        tool.writeMute(muted)
    }
}

/**
 * The master volume on a Linux desktop (PLAY-17, D-58, D-74): the default sink of the session's sound server, reached
 * by the first of libpulse, `pactl`, `wpctl` and `amixer` that works ([LinuxVolumeBackends]). A thread of its own reads,
 * writes and follows the backend's events; nothing is called on the caller's thread but a handover. Where none works
 * [volume] stays null and nothing is written.
 */
internal class LinuxMasterVolume(
    private val record: (String) -> Unit,
    private val tool: PulseTool = LinuxVolumeBackends.chain(record),
    clock: () -> Long = { System.nanoTime() / 1_000_000 },
) : SystemVolume {
    private val model = PulseSinkVolume(tool, WriteEchoes(clock))
    private val lock = Object()
    private var level: Int? = null
    private var muted: Boolean? = null
    private var refresh = true
    private var closed = false
    @Volatile private var subscription: AutoCloseable? = null
    private var said = false

    override val volume: StateFlow<MasterVolume?> get() = model.flows.volume
    override val outsideChanges: Flow<MasterVolume> get() = model.flows.outsideChanges

    private val worker = Thread(::work, "reflux-master-volume").apply { isDaemon = true; start() }

    override fun setLevel(level: Int) {
        if (volume.value == null) return
        synchronized(lock) {
            if (closed) return
            model.noteLevel(level.coerceIn(0, 100))
            this.level = level.coerceIn(0, 100)
            lock.notifyAll()
        }
    }

    override fun setMuted(muted: Boolean) {
        if (volume.value == null) return
        synchronized(lock) {
            if (closed) return
            model.noteMuted(muted)
            this.muted = muted
            lock.notifyAll()
        }
    }

    override fun close() {
        synchronized(lock) {
            closed = true
            lock.notifyAll()
        }
        runCatching { subscription?.close() }
        worker.join(2000)
        runCatching { tool.close() }
    }

    private fun wake() = synchronized(lock) {
        refresh = true
        lock.notifyAll()
    }

    private fun work() {
        var resubscribeAt = 0L
        while (true) {
            var writeLevel: Int?
            var writeMuted: Boolean?
            var read: Boolean
            synchronized(lock) {
                while (!closed && level == null && muted == null && !refresh) {
                    lock.wait(RETRY_MS)
                    if (volume.value == null) refresh = true // unreachable: look again now and then
                }
                if (closed) return
                writeLevel = level.also { level = null }
                writeMuted = muted.also { muted = null }
                read = refresh.also { refresh = false }
            }
            try {
                resubscribeAt = followEvents(resubscribeAt)
                writeMuted?.let(model::writeMuted)
                writeLevel?.let(model::writeLevel)
                if (!read) Thread.sleep(ECHO_SETTLE_MS) // the server reports a write a moment later; one read after it
                model.refresh()
                resubscribeAt = followEvents(resubscribeAt) // a backend may have been chosen by this read
                if (model.flows.volume.value == null && !said) {
                    said = true
                    record("The system volume could not be reached: no sound server answered to libpulse, pactl, wpctl or amixer")
                }
            } catch (e: InterruptedException) {
                return
            } catch (e: Exception) {
                if (!said) {
                    said = true
                    record("The system volume could not be read (${e::class.simpleName})")
                }
                model.flows.unreachable()
            }
        }
    }

    /** Starts following the backend's events when that is not done; returns when to try again. */
    private fun followEvents(retryAt: Long): Long {
        if (subscription != null || System.currentTimeMillis() < retryAt) return retryAt
        subscription = tool.subscribe({ wake() }, { subscription = null; wake() })
        return if (subscription == null) System.currentTimeMillis() + RETRY_MS else retryAt
    }

    private companion object {
        const val RETRY_MS = 5000L
        const val ECHO_SETTLE_MS = 40L
    }
}
