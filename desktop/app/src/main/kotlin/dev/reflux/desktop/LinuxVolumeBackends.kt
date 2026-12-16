package dev.reflux.desktop

import java.util.Locale
import kotlin.math.roundToLong

/** What `wpctl get-volume` and `wpctl inspect` print (WirePlumber, PipeWire without its PulseAudio layer). */
internal object WpctlParsing {
    private val volume = Regex("""Volume:\s*(\d+(?:\.\d+)?|\.\d+)(\s*\[MUTED\])?""")
    private val nodeName = Regex("""node\.name\s*=\s*"([^"]*)"""")
    private val objectId = Regex("""^\s*id\s+(\d+)""", RegexOption.MULTILINE)

    /** "Volume: 0.45" or "Volume: 0.45 [MUTED]" as the raw PulseAudio volume and the mute; null when it is neither. */
    fun volume(text: String): Pair<Long, Boolean>? {
        val match = volume.find(text) ?: return null
        val scalar = match.groupValues[1].toDoubleOrNull() ?: return null
        return (scalar * MasterVolumeScale.PULSE_NORM).roundToLong() to match.groupValues[2].isNotEmpty()
    }

    /** The default sink's identity from `wpctl inspect`: its node name, else its object id. */
    fun sinkName(text: String): String? = nodeName.find(text)?.groupValues?.get(1) ?: objectId.find(text)?.groupValues?.get(1)?.let { "node $it" }
}

/** What `amixer sget <control>` prints. */
internal object AmixerParsing {
    private val channel = Regex("""^\s*[^:\n]+:\s*Playback\s+-?\d+\s*\[(\d+)%\](?:\s*\[-?[\d.]+dB\])?(?:\s*\[(on|off)\])?""", RegexOption.MULTILINE)

    class Reading(val percents: List<Int>, val muted: Boolean)

    /**
     * Each playback channel's percentage ("Front Left: Playback 52 [60%] [-27.00dB] [on]", or "Mono: ..."); capture
     * lines and the capability and limit lines are not channels. Muted when every channel that has a switch says off;
     * a control without a switch is never muted. Null when there is no playback channel.
     */
    fun reading(text: String): Reading? {
        val channels = channel.findAll(text).toList()
        if (channels.isEmpty()) return null
        val switches = channels.map { it.groupValues[2] }.filter { it.isNotEmpty() }
        return Reading(channels.map { it.groupValues[1].toInt() }, switches.isNotEmpty() && switches.all { it == "off" })
    }
}

/** Follows a backend that has no events by asking again every [intervalMs]; the adapter's read tells whether anything changed. */
internal class PollingSubscription(intervalMs: Long, onChange: () -> Unit) : AutoCloseable {
    private val thread = Thread({
        try {
            while (true) {
                Thread.sleep(intervalMs)
                onChange()
            }
        } catch (_: InterruptedException) {
            // Closed.
        }
    }, "reflux-master-volume-poll").apply { isDaemon = true; start() }

    override fun close() {
        thread.interrupt()
        thread.join(1000)
    }
}

/**
 * [PulseTool] over `wpctl`, for PipeWire with WirePlumber where the PulseAudio layer is absent. It has no event stream:
 * [subscribe] polls every [POLL_MS]. wpctl has one volume for the sink, so [writeVolumes] writes the channels' average
 * (balance is not kept) and caps it at 100 % (`-l 1.0`).
 */
internal class WpctlTool(private val program: String = "wpctl", private val run: (List<String>) -> String? = Subprocess::run) : PulseTool {
    override val label: String get() = "wpctl"

    override fun readDefaultSink(): SinkReading? {
        val (raw, muted) = WpctlParsing.volume(run(listOf(program, "get-volume", SINK) ) ?: return null) ?: return null
        val name = run(listOf(program, "inspect", SINK))?.let(WpctlParsing::sinkName) ?: SINK
        return SinkReading(name, listOf(raw), muted)
    }

    override fun writeVolumes(channels: List<Long>): Boolean {
        if (channels.isEmpty()) return false
        val scalar = channels.sum() / channels.size.toDouble() / MasterVolumeScale.PULSE_NORM
        return run(listOf(program, "set-volume", "-l", "1.0", SINK, String.format(Locale.ROOT, "%.2f", scalar))) != null
    }

    override fun writeMute(muted: Boolean) = run(listOf(program, "set-mute", SINK, if (muted) "1" else "0")) != null

    override fun subscribe(onChange: () -> Unit, onEnd: () -> Unit): AutoCloseable = PollingSubscription(POLL_MS, onChange)

    companion object {
        const val SINK = "@DEFAULT_AUDIO_SINK@"

        /** Two process starts per poll: about 0.5 % of one core at this rate, and a key press shows within two seconds. */
        const val POLL_MS = 2000L
    }
}

/**
 * [PulseTool] over ALSA's `amixer` for systems with no sound server: the first of [CONTROLS] that has a playback volume
 * on the default device. Polls like [WpctlTool]. Each channel is written to its own percentage, so balance is kept; a
 * control without a mute switch cannot be muted (the write is refused or has no effect, and the next read shows it).
 */
internal class AmixerTool(
    private val program: String = "amixer",
    private val run: (List<String>) -> String? = Subprocess::run,
) : PulseTool {
    private var control: String? = null

    override val label: String get() = "amixer"

    override fun readDefaultSink(): SinkReading? {
        for (candidate in listOfNotNull(control) + CONTROLS.filter { it != control }) {
            val reading = run(listOf(program, "sget", candidate))?.let(AmixerParsing::reading) ?: continue
            control = candidate
            return SinkReading("alsa:$candidate", reading.percents.map { (it * MasterVolumeScale.PULSE_NORM / 100.0).roundToLong() }, reading.muted)
        }
        return null
    }

    override fun writeVolumes(channels: List<Long>): Boolean {
        val target = control ?: return false
        val percents = channels.joinToString(",") { "${(it * 100.0 / MasterVolumeScale.PULSE_NORM).roundToLong().coerceIn(0, 100)}%" }
        return run(listOf(program, "-q", "sset", target, percents)) != null
    }

    override fun writeMute(muted: Boolean): Boolean {
        val target = control ?: return false
        return run(listOf(program, "-q", "sset", target, if (muted) "mute" else "unmute")) != null
    }

    override fun subscribe(onChange: () -> Unit, onEnd: () -> Unit): AutoCloseable = PollingSubscription(POLL_MS, onChange)

    companion object {
        val CONTROLS = listOf("Master", "PCM")

        /** One process start per poll. */
        const val POLL_MS = 2000L
    }
}

/**
 * The first backend that can read the default sink, kept until it fails (D-74). Nothing is chosen by distribution or desktop
 * name: each candidate is asked, in order, and the one that answers is used. When the chosen one stops answering the others
 * are asked again, and a subscription of the old choice ends so that the adapter follows the new one. The choice is
 * recorded once per backend.
 */
internal class BackendChain(private val candidates: List<PulseTool>, private val record: (String) -> Unit) : PulseTool {
    private class Following(val tool: PulseTool, val handle: AutoCloseable, val onEnd: () -> Unit)

    private var chosen: PulseTool? = null
    private var announced: PulseTool? = null
    private var following: Following? = null

    override val label: String get() = chosen?.label ?: "none"

    override fun readDefaultSink(): SinkReading? {
        for (tool in listOfNotNull(chosen) + candidates.filter { it !== chosen }) {
            val reading = runCatching { tool.readDefaultSink() }.getOrNull() ?: continue
            choose(tool)
            return reading
        }
        return null
    }

    override fun writeVolumes(channels: List<Long>) = chosen?.let { runCatching { it.writeVolumes(channels) }.getOrDefault(false) } ?: false

    override fun writeMute(muted: Boolean) = chosen?.let { runCatching { it.writeMute(muted) }.getOrDefault(false) } ?: false

    override fun subscribe(onChange: () -> Unit, onEnd: () -> Unit): AutoCloseable? {
        val tool = chosen ?: return null
        val handle = runCatching { tool.subscribe(onChange, onEnd) }.getOrNull() ?: return null
        val mine = Following(tool, handle, onEnd)
        following = mine
        return AutoCloseable {
            if (following === mine) following = null
            handle.close()
        }
    }

    override fun close() {
        following?.handle?.let { runCatching { it.close() } }
        following = null
        candidates.forEach { runCatching { it.close() } }
    }

    private fun choose(tool: PulseTool) {
        if (tool !== chosen) {
            chosen = tool
            val old = following?.takeIf { it.tool !== tool }
            if (old != null) {
                following = null
                runCatching { old.handle.close() }
                old.onEnd()
            }
        }
        if (announced !== tool) {
            announced = tool
            record("The system volume is followed through ${tool.label}")
        }
    }
}

/** The backends in the order they are tried (D-74): libpulse, `pactl`, `wpctl`, `amixer`; none leaves the volume unreachable. */
internal object LinuxVolumeBackends {
    fun chain(record: (String) -> Unit): PulseTool = BackendChain(listOf(LibPulseTool(), PactlTool(), WpctlTool(), AmixerTool()), record)
}
