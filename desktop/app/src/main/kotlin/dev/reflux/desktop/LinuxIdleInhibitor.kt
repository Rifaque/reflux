package dev.reflux.desktop

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.Structure
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.PointerByReference
import dev.reflux.core.playback.PlayerStatus

/**
 * Keeps a Linux desktop from dimming, blanking and locking the screen while a film plays (B-158). mpv does this itself
 * (`stop-screensaver`) only through a window of its own; the integrated picture (`vo=libmpv`, B-084) has none, so on GNOME the
 * screen went dark five minutes into a film nobody touched (found on the physical Ubuntu laptop, RC 1 Part 3).
 *
 * Asks the session's `org.freedesktop.ScreenSaver` service over D-Bus, as browsers and other players do: GNOME (through its
 * screen-saver proxy), KDE and the other freedesktop sessions provide it. libdbus is already in every process that plays, being
 * one of libmpv's own libraries. The request is made on a private connection of Reflux's own, so the session forgets it the
 * moment that connection goes, a crash included. Nothing here may stop playback: a session without the service, or a library
 * that cannot be loaded, is recorded once and the film plays as before.
 */
internal class LinuxIdleInhibitor(
    private val record: (String) -> Unit,
    /** The session bus to ask; the session's own by default ([sessionBus]). */
    private val address: String? = sessionBus(),
) {
    private var bus: DBus? = null
    private var connection: Pointer? = null
    private var cookie: Int? = null
    private var unavailable = false

    /** Holds the screen on ([on]: a film is under way, see [wanted]), or lets it go. Blocks for at most a D-Bus call. */
    @Synchronized
    fun hold(on: Boolean) {
        if (on) inhibit() else release()
    }

    /** Lets the screen go, and closes the connection. */
    @Synchronized
    fun close() {
        release()
        connection?.let { c -> runCatching { bus?.dbus_connection_close(c); bus?.dbus_connection_unref(c) } }
        connection = null
    }

    private fun inhibit() {
        if (cookie != null || unavailable) return
        val made = runCatching { call("Inhibit", APPLICATION, REASON) }
        val reply = made.getOrNull()
        if (reply == null) {
            unavailable = true
            record("The screen may dim while a film plays: the session's screen saver could not be asked to wait (${made.exceptionOrNull()?.message ?: "no reply"})")
            return
        }
        cookie = reply
    }

    private fun release() {
        val held = cookie ?: return
        cookie = null
        runCatching { call("UnInhibit", held) }
    }

    /** Calls the screen saver's [method] with [args] (strings or one uint32); its uint32 reply, or null for none. */
    private fun call(method: String, vararg args: Any): Int? {
        val api = bus ?: Native.load("dbus-1", DBus::class.java).also { bus = it }
        val error = DBusError().also(api::dbus_error_init)
        val c = connection ?: run {
            val bus = address ?: throw IllegalStateException("no session bus")
            val opened = api.dbus_connection_open_private(bus, error) ?: throw IllegalStateException(describe(api, error) ?: "no session bus")
            api.dbus_connection_set_exit_on_disconnect(opened, false)
            if (!api.dbus_bus_register(opened, error)) {
                val why = describe(api, error)
                api.dbus_connection_close(opened)
                api.dbus_connection_unref(opened)
                throw IllegalStateException(why ?: "not registered on the session bus")
            }
            opened.also { connection = it }
        }
        val message = api.dbus_message_new_method_call(SERVICE, PATH, INTERFACE, method) ?: throw IllegalStateException("no message")
        try {
            val appended = args.all { arg ->
                when (arg) {
                    is String -> {
                        // libdbus copies the string while appending; the memory is held here until then.
                        val text = Memory(arg.toByteArray(Charsets.UTF_8).size + 1L).apply { setString(0, arg, "UTF-8") }
                        api.dbus_message_append_args(message, DBUS_TYPE_STRING, PointerByReference(text), DBUS_TYPE_INVALID).also { text.size() }
                    }
                    is Int -> api.dbus_message_append_args(message, DBUS_TYPE_UINT32, IntByReference(arg), DBUS_TYPE_INVALID)
                    else -> false
                }
            }
            if (!appended) throw IllegalStateException("arguments not added")
            val reply = api.dbus_connection_send_with_reply_and_block(c, message, TIMEOUT_MS, error)
                ?: throw IllegalStateException(describe(api, error) ?: "no reply")
            try {
                val value = IntByReference()
                if (api.dbus_message_get_args(reply, error, DBUS_TYPE_UINT32, value, DBUS_TYPE_INVALID)) return value.value
                describe(api, error)
                return null
            } finally {
                api.dbus_message_unref(reply)
            }
        } finally {
            api.dbus_message_unref(message)
        }
    }

    /** The error's text, if one is set, and the error cleared. */
    private fun describe(api: DBus, error: DBusError): String? {
        error.read()
        val name = error.name?.getString(0, "UTF-8") ?: return null
        val said = "$name: ${error.message?.getString(0, "UTF-8").orEmpty()}"
        runCatching { api.dbus_error_free(error) }
        return said
    }

    @Suppress("FunctionName")
    private interface DBus : Library {
        fun dbus_error_init(error: DBusError)
        fun dbus_error_free(error: DBusError)
        fun dbus_connection_open_private(address: String, error: DBusError): Pointer?
        fun dbus_bus_register(connection: Pointer, error: DBusError): Boolean
        fun dbus_connection_set_exit_on_disconnect(connection: Pointer, exit: Boolean)
        fun dbus_connection_close(connection: Pointer)
        fun dbus_connection_unref(connection: Pointer)
        fun dbus_message_new_method_call(destination: String, path: String, iface: String, method: String): Pointer?
        fun dbus_message_append_args(message: Pointer, firstType: Int, vararg rest: Any): Boolean
        fun dbus_connection_send_with_reply_and_block(connection: Pointer, message: Pointer, timeoutMs: Int, error: DBusError): Pointer?
        fun dbus_message_get_args(message: Pointer, error: DBusError, firstType: Int, vararg rest: Any): Boolean
        fun dbus_message_unref(message: Pointer)
    }

    companion object {
        /** A film is under way: playing, or about to (loading, waiting for its cache). Paused, ended, stopped or failed: not. */
        internal fun wanted(status: PlayerStatus): Boolean =
            status == PlayerStatus.PLAYING || status == PlayerStatus.BUFFERING || status == PlayerStatus.LOADING

        /** The session bus's address as libdbus finds it: the environment's, else the one systemd's user session puts in place. */
        internal fun sessionBus(env: (String) -> String? = System::getenv): String? =
            env("DBUS_SESSION_BUS_ADDRESS")?.takeIf { it.isNotBlank() }
                ?: env("XDG_RUNTIME_DIR")?.let { java.io.File(it, "bus") }?.takeIf { it.exists() }?.let { "unix:path=${it.path}" }

        private const val SERVICE = "org.freedesktop.ScreenSaver"
        private const val PATH = "/org/freedesktop/ScreenSaver"
        private const val INTERFACE = "org.freedesktop.ScreenSaver"
        private const val APPLICATION = "Reflux"
        private const val REASON = "Playing a film"
        private const val TIMEOUT_MS = 2_000
        private const val DBUS_TYPE_INVALID = 0
        private const val DBUS_TYPE_STRING = 's'.code
        private const val DBUS_TYPE_UINT32 = 'u'.code
    }
}

/**
 * libdbus's `DBusError` (`dbus-errors.h`): two strings libdbus owns, a word of flags and padding. Its strings are read as
 * pointers, so that nothing of the JVM's is ever written into it for libdbus to free. Top-level and public in the bytecode: JNA
 * reads its fields by reflection.
 */
@Structure.FieldOrder("name", "message", "flags", "padding")
internal class DBusError : Structure() {
    @JvmField var name: Pointer? = null
    @JvmField var message: Pointer? = null
    @JvmField var flags: Int = 0
    @JvmField var padding: Pointer? = null
}
