package dev.reflux.playback.mpv

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.Structure

/**
 * The subset of the libmpv client API Reflux uses (`mpv/client.h`, API 2.x).
 *
 * Only stable, string-based entry points are bound so the binding works across libmpv versions.
 */
@Suppress("FunctionName", "ktlint:standard:function-naming")
internal interface LibMpv : Library {
    fun mpv_client_api_version(): Long
    fun mpv_create(): Pointer?
    fun mpv_initialize(ctx: Pointer): Int
    fun mpv_terminate_destroy(ctx: Pointer)
    fun mpv_set_option_string(ctx: Pointer, name: String, data: String): Int
    fun mpv_set_property_string(ctx: Pointer, name: String, data: String): Int
    fun mpv_get_property_string(ctx: Pointer, name: String): Pointer?
    fun mpv_command(ctx: Pointer, args: Array<String?>): Int
    fun mpv_command_async(ctx: Pointer, replyUserdata: Long, args: Array<String?>): Int
    fun mpv_observe_property(ctx: Pointer, replyUserdata: Long, name: String, format: Int): Int
    fun mpv_wait_event(ctx: Pointer, timeout: Double): Pointer
    fun mpv_wakeup(ctx: Pointer)
    fun mpv_free(data: Pointer)
    fun mpv_error_string(error: Int): String
    fun mpv_request_log_messages(ctx: Pointer, minLevel: String): Int

    companion object {
        /** Loads libmpv, or returns null when it is not installed. */
        fun loadOrNull(): LibMpv? {
            // A packaged Windows build carries libmpv in its own resources folder (docs/release/RELEASE.md, "libmpv on
            // Windows"); it is found there first, and anywhere else JNA looks (a developer's copy, the system's).
            System.getProperty("compose.application.resources.dir")?.let { dir ->
                for (name in NAMES) com.sun.jna.NativeLibrary.addSearchPath(name, dir)
            }
            for (name in NAMES) {
                val library = runCatching { Native.load(name, LibMpv::class.java) }.getOrNull()
                if (library != null) {
                    loadedName = name
                    return library
                }
            }
            return null
        }

        private val NAMES = listOf("mpv", "mpv-2", "libmpv-2", "libmpv.so.2", "libmpv.so.1")

        /** The name libmpv was last loaded by, for other bindings to the same library (MpvGlRender). */
        @Volatile
        internal var loadedName: String = NAMES.first()

        const val FORMAT_NONE = 0
        const val FORMAT_STRING = 1
        const val FORMAT_FLAG = 3
        const val FORMAT_INT64 = 4
        const val FORMAT_DOUBLE = 5
        const val FORMAT_NODE_MAP = 8
        const val FORMAT_BYTE_ARRAY = 9

        const val EVENT_NONE = 0
        const val EVENT_SHUTDOWN = 1
        const val EVENT_LOG_MESSAGE = 2
        const val EVENT_COMMAND_REPLY = 5
        const val EVENT_START_FILE = 6
        const val EVENT_END_FILE = 7
        const val EVENT_FILE_LOADED = 8
        const val EVENT_VIDEO_RECONFIG = 17
        const val EVENT_PLAYBACK_RESTART = 21
        const val EVENT_PROPERTY_CHANGE = 22

        const val END_FILE_REASON_EOF = 0
        const val END_FILE_REASON_STOP = 2
        const val END_FILE_REASON_QUIT = 3
        const val END_FILE_REASON_ERROR = 4

        const val ERROR_LOADING_FAILED = -13
        const val ERROR_AO_INIT_FAILED = -14
        const val ERROR_VO_INIT_FAILED = -15
        const val ERROR_NOTHING_TO_PLAY = -16
        const val ERROR_UNKNOWN_FORMAT = -17
        const val ERROR_UNSUPPORTED = -18
        const val ERROR_GENERIC = -20
    }
}

/** `mpv_event` */
@Structure.FieldOrder("eventId", "error", "replyUserdata", "data")
internal class MpvEvent(pointer: Pointer) : Structure(pointer) {
    @JvmField var eventId: Int = 0
    @JvmField var error: Int = 0
    @JvmField var replyUserdata: Long = 0
    @JvmField var data: Pointer? = null

    init {
        read()
    }
}

/** `mpv_event_property` */
@Structure.FieldOrder("name", "format", "data")
internal class MpvEventProperty(pointer: Pointer) : Structure(pointer) {
    @JvmField var name: String? = null
    @JvmField var format: Int = 0
    @JvmField var data: Pointer? = null

    init {
        read()
    }
}

/** `mpv_node`: eight bytes of value and what they are. */
internal class MpvNode(private val at: Pointer) {
    val format: Int get() = at.getInt(8)
    val number: Long get() = at.getLong(0)
    val text: String? get() = if (format == LibMpv.FORMAT_STRING) at.getPointer(0)?.getString(0, "UTF-8") else null

    /** What a `mpv_byte_array` holds, copied: the engine frees it with the event it came in. */
    val bytes: ByteArray? get() = if (format == LibMpv.FORMAT_BYTE_ARRAY) at.getPointer(0)?.let { it.getPointer(0).getByteArray(0, it.getLong(8).toInt()) } else null

    /** The value kept under [key] in a map. */
    operator fun get(key: String): MpvNode? {
        if (format != LibMpv.FORMAT_NODE_MAP) return null
        val list = at.getPointer(0) ?: return null
        val values = list.getPointer(8)
        val keys = list.getPointer(16)
        return (0 until list.getInt(0)).firstOrNull { keys.getPointer(it * 8L).getString(0, "UTF-8") == key }?.let { MpvNode(values.share(it * 16L)) }
    }
}

/** `mpv_event_log_message` */
@Structure.FieldOrder("prefix", "level", "text", "logLevel")
internal class MpvEventLogMessage(pointer: Pointer) : Structure(pointer) {
    @JvmField var prefix: String? = null
    @JvmField var level: String? = null
    @JvmField var text: String? = null
    @JvmField var logLevel: Int = 0

    init {
        read()
    }
}

/** `mpv_event_end_file` (leading fields only). */
@Structure.FieldOrder("reason", "error")
internal class MpvEventEndFile(pointer: Pointer) : Structure(pointer) {
    @JvmField var reason: Int = 0
    @JvmField var error: Int = 0

    init {
        read()
    }
}

/** Reads a string property and frees the libmpv allocation. */
internal fun LibMpv.getString(ctx: Pointer, name: String): String? {
    val pointer = mpv_get_property_string(ctx, name) ?: return null
    return try {
        pointer.getString(0, "UTF-8")
    } finally {
        mpv_free(pointer)
    }
}
