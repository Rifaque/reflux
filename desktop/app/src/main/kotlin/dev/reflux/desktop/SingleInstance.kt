package dev.reflux.desktop

import com.sun.jna.Library
import com.sun.jna.Native
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.channels.FileChannel
import java.nio.channels.FileLock
import java.nio.channels.OverlappingFileLockException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.nio.file.attribute.PosixFilePermissions
import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.concurrent.thread

/**
 * One Reflux for one library (B-103, the owner's decision OD-2): launching Reflux while it runs brings its window forward
 * and opens no second one.
 *
 * The first holds a lock on a file beside the library for as long as it runs; the system lets go of it when the process
 * ends, however it ends, so nothing stale can keep Reflux from opening. It listens on the loopback address, on a port and
 * with a secret it writes beside the lock, for the one thing that can be asked of it. The lock says who is first; the file
 * only says where they are. Another data folder (`REFLUX_HOME`, another account) is another Reflux.
 */
internal class SingleInstance private constructor(private val channel: FileChannel, private val lock: FileLock, private val server: ServerSocket, private val secret: String) : AutoCloseable {
    private val guard = Any()
    private var raise: (() -> Unit)? = null
    private var asked = false
    private var leaving = false

    init {
        thread(isDaemon = true, name = "reflux-instance") {
            while (!server.isClosed) {
                val socket = try { server.accept() } catch (_: IOException) { break }
                runCatching { socket.use(::answer) }
            }
        }
    }

    private fun answer(socket: Socket) {
        socket.soTimeout = ANSWER_MS
        val said = socket.getInputStream().readNBytes(secret.length)
        if (!MessageDigest.isEqual(said, secret.toByteArray())) return
        val (how, stays) = synchronized(guard) {
            if (!leaving && raise == null) asked = true
            raise to !leaving
        }
        // Said before the window moves: whoever asked may go, and waits for nothing on the interface's thread.
        socket.getOutputStream().apply { write(if (stays) HERE else LEAVING); flush() }
        if (stays) how?.invoke()
    }

    /** How this Reflux comes forward, once it has a window; at once, if that was asked before it had one. */
    fun onAsked(raise: () -> Unit) {
        val now = synchronized(guard) { this.raise = raise; asked.also { asked = false } }
        if (now) raise()
    }

    /** From here on this Reflux is closing: whoever is launched now waits for it to have gone, and opens. */
    fun leaving() = synchronized(guard) { leaving = true }

    override fun close() {
        leaving()
        runCatching { server.close() }
        runCatching { lock.release() }
        runCatching { channel.close() }
    }

    /** What being launched comes to. */
    sealed interface Launch {
        /** The only one for this library: it opens. [instance] is null where the folder takes no lock, and it opens as it always did. */
        data class Opens(val instance: SingleInstance?, val why: String? = null) : Launch

        /** There is one already, and it was asked forward. */
        data object Already : Launch
    }

    companion object {
        /** Another Reflux that holds the lock and does not answer is waited for this long, as one that is closing is. */
        const val PATIENCE_MS = 10_000L
        private const val ANSWER_MS = 1_000
        private const val HERE = 1
        private const val LEAVING = 2

        fun launch(directory: Path, patienceMs: Long = PATIENCE_MS, allowForeground: (Long) -> Unit = ::letForward): Launch {
            val channel = try {
                Files.createDirectories(directory)
                FileChannel.open(directory.resolve("instance.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE)
            } catch (e: IOException) {
                return Launch.Opens(null, "The folder takes no lock, so a second Reflux would not be noticed: $e")
            }
            val where = directory.resolve("instance")
            val deadline = System.nanoTime() + patienceMs * 1_000_000
            while (true) {
                val lock = try {
                    channel.tryLock()
                } catch (_: OverlappingFileLockException) {
                    null
                } catch (e: IOException) {
                    runCatching { channel.close() }
                    return Launch.Opens(null, "The folder takes no lock, so a second Reflux would not be noticed: $e")
                }
                if (lock != null) {
                    return try {
                        Launch.Opens(first(channel, lock, where))
                    } catch (e: IOException) {
                        runCatching { lock.release() }; runCatching { channel.close() }
                        Launch.Opens(null, "Reflux could not listen for a second launch: $e")
                    }
                }
                if (ask(where, allowForeground)) {
                    runCatching { channel.close() }
                    return Launch.Already
                }
                // It is opening, or closing, or stuck. One that is stuck (B-101) must not keep Reflux from opening at all.
                if (System.nanoTime() >= deadline) {
                    runCatching { channel.close() }
                    return Launch.Opens(null, "Another Reflux holds this library and did not answer in ${patienceMs / 1000} s; this one opens as well")
                }
                Thread.sleep(100)
            }
        }

        private fun first(channel: FileChannel, lock: FileLock, where: Path): SingleInstance {
            val server = ServerSocket()
            try {
                server.bind(InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 8)
                val secret = ByteArray(16).also(SecureRandom()::nextBytes).joinToString("") { "%02x".format(it) }
                // Owner-only where the system says so in permissions; on Windows the folder is the account's own.
                val posix = "posix" in where.fileSystem.supportedFileAttributeViews()
                val own = if (posix) arrayOf(PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------"))) else emptyArray()
                val new = where.resolveSibling("instance.new")
                Files.deleteIfExists(new)
                Files.createFile(new, *own)
                Files.writeString(new, "${server.localPort} $secret ${ProcessHandle.current().pid()}")
                Files.move(new, where, StandardCopyOption.REPLACE_EXISTING)
                return SingleInstance(channel, lock, server, secret)
            } catch (e: Throwable) {
                runCatching { server.close() }
                throw e
            }
        }

        /** Whether the Reflux [where] names was there and stays, and so comes forward. */
        private fun ask(where: Path, allowForeground: (Long) -> Unit): Boolean = try {
            val (port, secret, pid) = Files.readString(where).trim().split(' ').also { if (it.size != 3) throw IOException("not written yet") }
            // Windows lets a process come forward only where the one in front, the one just launched, allows it.
            pid.toLongOrNull()?.let(allowForeground)
            Socket().use { socket ->
                socket.connect(InetSocketAddress(InetAddress.getByName("127.0.0.1"), port.toInt()), ANSWER_MS)
                socket.soTimeout = ANSWER_MS
                socket.getOutputStream().apply { write(secret.toByteArray()); flush() }
                socket.getInputStream().read() == HERE
            }
        } catch (_: IOException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }

        private fun letForward(pid: Long) {
            if (!System.getProperty("os.name").orEmpty().startsWith("Windows")) return
            runCatching { Foreground.INSTANCE.AllowSetForegroundWindow(pid.toInt()) }
        }
    }

    @Suppress("FunctionName")
    private interface Foreground : Library {
        fun AllowSetForegroundWindow(process: Int): Boolean

        companion object {
            val INSTANCE: Foreground by lazy { Native.load("user32", Foreground::class.java) }
        }
    }
}

/** Brings [window] in front of the person: out of the taskbar if it is there, and focused. On the interface's thread. */
internal fun bringForward(window: java.awt.Frame) {
    if (window.extendedState and java.awt.Frame.ICONIFIED != 0) window.extendedState = window.extendedState and java.awt.Frame.ICONIFIED.inv()
    window.toFront()
    window.requestFocus()
}
