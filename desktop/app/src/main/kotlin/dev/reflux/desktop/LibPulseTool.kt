package dev.reflux.desktop

import com.sun.jna.Callback
import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.Structure
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * The libpulse client library's calls that [LibPulseTool] uses. The library is PulseAudio's own client, and PipeWire's
 * `pipewire-pulse` answers it too; it is also what a sandbox that grants the pulse socket gives. Loaded by its soname,
 * so that the development symlink (`libpulse.so`) is not needed.
 */
internal interface LibPulse : Library {
    fun pa_threaded_mainloop_new(): Pointer?
    fun pa_threaded_mainloop_free(m: Pointer)
    fun pa_threaded_mainloop_start(m: Pointer): Int
    fun pa_threaded_mainloop_stop(m: Pointer)
    fun pa_threaded_mainloop_lock(m: Pointer)
    fun pa_threaded_mainloop_unlock(m: Pointer)
    fun pa_threaded_mainloop_get_api(m: Pointer): Pointer?

    fun pa_context_new(api: Pointer, name: String): Pointer?
    fun pa_context_unref(c: Pointer)
    fun pa_context_set_state_callback(c: Pointer, cb: StateCallback?, userdata: Pointer?)
    fun pa_context_connect(c: Pointer, server: String?, flags: Int, spawn: Pointer?): Int
    fun pa_context_disconnect(c: Pointer)
    fun pa_context_get_state(c: Pointer): Int
    fun pa_context_get_sink_info_by_name(c: Pointer, name: String, cb: SinkInfoCallback, userdata: Pointer?): Pointer?
    fun pa_context_set_sink_volume_by_name(c: Pointer, name: String, volume: Pointer, cb: SuccessCallback, userdata: Pointer?): Pointer?
    fun pa_context_set_sink_mute_by_name(c: Pointer, name: String, mute: Int, cb: SuccessCallback, userdata: Pointer?): Pointer?
    fun pa_context_set_subscribe_callback(c: Pointer, cb: SubscribeCallback?, userdata: Pointer?)
    fun pa_context_subscribe(c: Pointer, mask: Int, cb: SuccessCallback?, userdata: Pointer?): Pointer?
    fun pa_operation_unref(o: Pointer)

    fun interface StateCallback : Callback {
        fun invoke(context: Pointer?, userdata: Pointer?)
    }

    fun interface SinkInfoCallback : Callback {
        fun invoke(context: Pointer?, info: Pointer?, eol: Int, userdata: Pointer?)
    }

    fun interface SuccessCallback : Callback {
        fun invoke(context: Pointer?, success: Int, userdata: Pointer?)
    }

    fun interface SubscribeCallback : Callback {
        fun invoke(context: Pointer?, type: Int, index: Int, userdata: Pointer?)
    }
}

/** `pa_sample_spec`. */
@Structure.FieldOrder("format", "rate", "channels")
internal class PaSampleSpec : Structure() {
    @JvmField var format: Int = 0
    @JvmField var rate: Int = 0
    @JvmField var channels: Byte = 0
}

/** `pa_channel_map`. */
@Structure.FieldOrder("channels", "map")
internal class PaChannelMap : Structure() {
    @JvmField var channels: Byte = 0
    @JvmField var map: IntArray = IntArray(PA_CHANNELS_MAX)
}

/** `pa_cvolume`: [channels] volumes, 65536 being 100 %. */
@Structure.FieldOrder("channels", "values")
internal class PaCvolume : Structure() {
    @JvmField var channels: Byte = 0
    @JvmField var values: IntArray = IntArray(PA_CHANNELS_MAX)
}

/** The head of `pa_sink_info` as far as Reflux reads it; the rest of the structure is left unread. */
@Structure.FieldOrder("name", "index", "description", "sampleSpec", "channelMap", "ownerModule", "volume", "mute")
internal class PaSinkInfo(pointer: Pointer) : Structure(pointer) {
    @JvmField var name: Pointer? = null
    @JvmField var index: Int = 0
    @JvmField var description: Pointer? = null
    @JvmField var sampleSpec: PaSampleSpec = PaSampleSpec()
    @JvmField var channelMap: PaChannelMap = PaChannelMap()
    @JvmField var ownerModule: Int = 0
    @JvmField var volume: PaCvolume = PaCvolume()
    @JvmField var mute: Int = 0

    init {
        read()
    }

    fun reading(): SinkReading? {
        val sink = name?.getString(0, "UTF-8") ?: return null
        val count = volume.channels.toInt() and 0xFF
        if (count == 0 || count > PA_CHANNELS_MAX) return null
        return SinkReading(sink, List(count) { volume.values[it].toLong() and 0xFFFFFFFFL }, mute != 0)
    }
}

internal const val PA_CHANNELS_MAX = 32

/**
 * [PulseTool] over libpulse through JNA, the primary backend (D-74). It reads and writes the default sink and follows
 * the server's sink and server events without a subprocess, and needs no `pactl` binary.
 *
 * The library's threaded mainloop runs its own thread; every call into the context is made with the mainloop locked.
 * Answers are not waited for with `pa_threaded_mainloop_wait`: a callback (on the mainloop's thread) completes a future
 * that the caller waits on for at most [TIMEOUT_MS], so a stalled server cannot hold the worker for ever. A timed-out
 * call, a failed or terminated context, or a server that goes away tears the connection down; the next call connects
 * again (the server restarted, or PipeWire's pulse layer was started late). The context never auto-spawns a daemon.
 */
internal class LibPulseTool(private val loader: () -> LibPulse? = ::loadLibPulse) : PulseTool {
    override val label: String get() = "libpulse"

    private var lib: LibPulse? = null
    private var loadFailed = false
    private var mainloop: Pointer? = null
    private var context: Pointer? = null
    private val callbacks = CopyOnWriteArrayList<Any>() // kept reachable while the library may call them
    private val subscribers = CopyOnWriteArrayList<Subscriber>()

    @Volatile private var state = UNCONNECTED
    @Volatile private var ready = CompletableFuture<Boolean>()

    private class Subscriber(val onChange: () -> Unit, val onEnd: () -> Unit)

    override fun readDefaultSink(): SinkReading? {
        val api = connected() ?: return null
        val answer = CompletableFuture<SinkReading?>()
        var reading: SinkReading? = null
        val callback = LibPulse.SinkInfoCallback { _, info, eol, _ ->
            when {
                eol != 0 -> answer.complete(reading)
                info != null -> if (reading == null) reading = runCatching { PaSinkInfo(info).reading() }.getOrNull()
            }
        }
        return ask(api, answer, callback) { l, c -> l.pa_context_get_sink_info_by_name(c, DEFAULT_SINK, callback, null) }
    }

    override fun writeVolumes(channels: List<Long>): Boolean {
        val api = connected() ?: return false
        if (channels.isEmpty() || channels.size > PA_CHANNELS_MAX) return false
        val volume = Memory(4L + 4L * PA_CHANNELS_MAX).also {
            it.clear()
            it.setByte(0, channels.size.toByte())
            channels.forEachIndexed { i, v -> it.setInt(4L + 4L * i, v.coerceIn(0, 0xFFFFFFFFL).toInt()) }
        }
        val answer = CompletableFuture<Boolean?>()
        val callback = LibPulse.SuccessCallback { _, success, _ -> answer.complete(success != 0) }
        return ask(api, answer, callback) { l, c -> l.pa_context_set_sink_volume_by_name(c, DEFAULT_SINK, volume, callback, null) } == true
    }

    override fun writeMute(muted: Boolean): Boolean {
        val api = connected() ?: return false
        val answer = CompletableFuture<Boolean?>()
        val callback = LibPulse.SuccessCallback { _, success, _ -> answer.complete(success != 0) }
        return ask(api, answer, callback) { l, c -> l.pa_context_set_sink_mute_by_name(c, DEFAULT_SINK, if (muted) 1 else 0, callback, null) } == true
    }

    override fun subscribe(onChange: () -> Unit, onEnd: () -> Unit): AutoCloseable? {
        connected() ?: return null
        val subscriber = Subscriber(onChange, onEnd)
        subscribers += subscriber
        return AutoCloseable { subscribers -= subscriber }
    }

    @Synchronized
    override fun close() {
        tearDown()
    }

    /** Issues one request with the mainloop locked and waits for its answer; null (and a fresh connection next time) when there is none in time. */
    private fun <T> ask(api: LibPulse, answer: CompletableFuture<T?>, callback: Any, issue: (LibPulse, Pointer) -> Pointer?): T? {
        val loop = mainloop
        val ctx = context
        if (loop == null || ctx == null) return null
        callbacks += callback
        try {
            api.pa_threaded_mainloop_lock(loop)
            val operation = try {
                issue(api, ctx)
            } finally {
                api.pa_threaded_mainloop_unlock(loop)
            }
            if (operation == null) {
                tearDown()
                return null
            }
            api.pa_threaded_mainloop_lock(loop)
            try {
                api.pa_operation_unref(operation)
            } finally {
                api.pa_threaded_mainloop_unlock(loop)
            }
            return answer.get(TIMEOUT_MS, TimeUnit.MILLISECONDS)
        } catch (_: TimeoutException) {
            tearDown()
            return null
        } finally {
            callbacks -= callback
        }
    }

    /** The library, with a connected context; null when it cannot be loaded or the server cannot be reached. */
    @Synchronized
    private fun connected(): LibPulse? {
        val l = lib ?: if (loadFailed) return null else (loader()?.also { lib = it } ?: run { loadFailed = true; return null })
        if (context != null && state == READY) return l
        tearDown()
        return if (connect(l)) l else null
    }

    private fun connect(l: LibPulse): Boolean {
        val loop = l.pa_threaded_mainloop_new() ?: return false
        val api = l.pa_threaded_mainloop_get_api(loop)
        val ctx = api?.let { l.pa_context_new(it, "Reflux") }
        if (ctx == null) {
            l.pa_threaded_mainloop_free(loop)
            return false
        }
        mainloop = loop
        context = ctx
        state = UNCONNECTED
        val signal = CompletableFuture<Boolean>()
        ready = signal
        val onState = LibPulse.StateCallback { c, _ -> stateChanged(l, c, signal) }
        val onEvent = LibPulse.SubscribeCallback { _, type, _, _ -> if (type and FACILITY_MASK in WATCHED) subscribers.forEach { runCatching(it.onChange) } }
        callbacks += onState
        callbacks += onEvent
        l.pa_context_set_state_callback(ctx, onState, null)
        l.pa_context_set_subscribe_callback(ctx, onEvent, null)
        if (l.pa_threaded_mainloop_start(loop) != 0) return false.also { tearDown() }
        l.pa_threaded_mainloop_lock(loop)
        val started = try {
            l.pa_context_connect(ctx, null, NO_AUTOSPAWN, null) == 0
        } finally {
            l.pa_threaded_mainloop_unlock(loop)
        }
        val ok = started && runCatching { signal.get(TIMEOUT_MS, TimeUnit.MILLISECONDS) }.getOrDefault(false)
        if (!ok) return false.also { tearDown() }
        l.pa_threaded_mainloop_lock(loop)
        try {
            l.pa_context_subscribe(ctx, SUBSCRIBE_SINK or SUBSCRIBE_SERVER, null, null)?.let(l::pa_operation_unref)
        } finally {
            l.pa_threaded_mainloop_unlock(loop)
        }
        return true
    }

    /** Runs on the mainloop's thread: reads the state and signals; never calls back into the connection's teardown. */
    private fun stateChanged(l: LibPulse, c: Pointer?, signal: CompletableFuture<Boolean>) {
        val current = c?.let { runCatching { l.pa_context_get_state(it) }.getOrNull() } ?: return
        state = current
        when (current) {
            READY -> signal.complete(true)
            FAILED, TERMINATED -> {
                signal.complete(false)
                val ended = subscribers.toList()
                subscribers.clear()
                ended.forEach { runCatching(it.onEnd) }
            }
        }
    }

    private fun tearDown() {
        val l = lib
        val loop = mainloop
        val ctx = context
        mainloop = null
        context = null
        state = UNCONNECTED
        if (l == null || loop == null) return
        runCatching {
            l.pa_threaded_mainloop_lock(loop)
            try {
                if (ctx != null) {
                    l.pa_context_set_state_callback(ctx, null, null)
                    l.pa_context_set_subscribe_callback(ctx, null, null)
                    l.pa_context_disconnect(ctx)
                    l.pa_context_unref(ctx)
                }
            } finally {
                l.pa_threaded_mainloop_unlock(loop)
            }
            l.pa_threaded_mainloop_stop(loop)
            l.pa_threaded_mainloop_free(loop)
        }
        callbacks.clear()
        val ended = subscribers.toList()
        subscribers.clear()
        ended.forEach { runCatching(it.onEnd) }
    }

    companion object {
        private const val DEFAULT_SINK = "@DEFAULT_SINK@"
        private const val TIMEOUT_MS = 3000L
        private const val NO_AUTOSPAWN = 2
        private const val UNCONNECTED = 0
        private const val READY = 4
        private const val FAILED = 5
        private const val TERMINATED = 6
        private const val SUBSCRIBE_SINK = 0x0001
        private const val SUBSCRIBE_SERVER = 0x0010
        private const val FACILITY_MASK = 0x000F
        private val WATCHED = setOf(0 /* sink */, 7 /* server */)
    }
}

/** Loads libpulse by its soname, then by the name JNA searches for; null where it is not installed. */
internal fun loadLibPulse(): LibPulse? {
    for (name in listOf("libpulse.so.0", "pulse")) {
        try {
            return Native.load(name, LibPulse::class.java)
        } catch (_: UnsatisfiedLinkError) {
            // Try the next name.
        } catch (_: Throwable) {
            return null
        }
    }
    return null
}
