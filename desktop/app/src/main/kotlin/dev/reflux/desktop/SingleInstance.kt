package dev.reflux.desktop

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.ptr.IntByReference
import dev.reflux.core.intake.OpenRequests
import dev.reflux.core.intake.OpenTarget
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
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
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import javax.swing.SwingUtilities
import kotlin.concurrent.thread

/**
 * One Reflux for one library (B-103, the owner's decision OD-2): launching Reflux while it runs brings its window forward
 * and opens no second one.
 *
 * The first holds a lock on a file beside the library for as long as it runs; the system lets go of it when the process
 * ends, however it ends, so nothing stale can keep Reflux from opening. It listens on the loopback address, on a port and
 * with a secret it writes beside the lock, for the one thing that can be asked of it. The lock says who is first; the file
 * only says where they are. Another data folder (`REFLUX_HOME`, another account) is another Reflux.
 *
 * Holding the lock, or taking a connection, is not being well: it says it stays only once the thread its window is on has
 * answered, so that a Reflux with a window that is stuck, or with none, never makes a launch end with nothing to see.
 */
internal class SingleInstance private constructor(private val channel: FileChannel, private val lock: FileLock, private val server: ServerSocket, private val secret: String) : AutoCloseable {
    private val guard = Any()
    private var forward: Forward? = null
    private var leaving = false
    private val answering = Semaphore(MOST_AT_ONCE)

    /**
     * What is done with a file a second launch brings (SRC-08), on the thread the window is on and before the window comes
     * forward. It is only ever a value of [OpenTarget]: what was said is read again here, as hostile (SEC-04).
     */
    @Volatile
    var onOpened: (OpenTarget) -> Unit = {}

    /** How this Reflux comes forward: [raise], on the thread its window is on, which [post] hands it to. */
    private class Forward(val post: (Runnable) -> Unit, val raise: () -> Unit)

    init {
        thread(isDaemon = true, name = "reflux-instance") {
            while (!server.isClosed) {
                val socket = try { server.accept() } catch (_: IOException) { break }
                // Each on its own, so that one that says nothing holds up no other; more than these at once ask again.
                if (!answering.tryAcquire()) { runCatching { socket.close() }; continue }
                thread(isDaemon = true, name = "reflux-instance-answer") {
                    try { runCatching { socket.use(::answer) } } finally { answering.release() }
                }
            }
        }
    }

    private fun answer(socket: Socket) {
        val deadline = System.nanoTime() + ANSWER_MS * 1_000_000L
        if (!MessageDigest.isEqual(hear(socket, deadline) ?: return, secret.toByteArray())) return
        // What the one launched brought, if anything. Only one who has the secret is listened to at all.
        val brought = hearRequest(socket, deadline)
        val (way, going) = synchronized(guard) { forward to leaving }
        val said = when {
            going -> LEAVING
            way == null -> STARTING
            else -> {
                val done = CountDownLatch(1)
                // Asked again while it was stuck, it comes forward once for each when it is no longer: the same place.
                way.post {
                    if (synchronized(guard) { !leaving }) {
                        brought?.let { target -> runCatching { onOpened(target) } }
                        way.raise()
                    }
                    done.countDown()
                }
                if (done.await(WELL_MS, TimeUnit.MILLISECONDS)) (if (synchronized(guard) { leaving }) LEAVING else HERE) else STUCK
            }
        }
        socket.getOutputStream().apply { write(said); flush() }
    }

    /** What was said, whole and within [ANSWER_MS] in all: a byte now and then does not draw it out. */
    private fun hear(socket: Socket, deadline: Long): ByteArray? {
        val said = ByteArray(secret.length)
        var heard = 0
        while (heard < said.size) {
            val left = (deadline - System.nanoTime()) / 1_000_000
            if (left <= 0) return null
            socket.soTimeout = left.toInt()
            val read = socket.getInputStream().read(said, heard, said.size - heard)
            if (read < 0) return null
            heard += read
        }
        return said
    }

    /**
     * A file the one launched asks to have played: `O`, then its address and a line end, within the same time and at most
     * [MOST_REQUEST_BYTES]. Nothing at all (the launch only wants the window) is the usual case, and does not wait: the one
     * launched says it has finished writing. A request that is too long, too slow or not a video's address is nothing.
     */
    private fun hearRequest(socket: Socket, deadline: Long): OpenTarget? {
        val input = socket.getInputStream()
        socket.soTimeout = REQUEST_WAIT_MS
        val first = try { input.read() } catch (_: SocketTimeoutException) { return null }
        if (first != 'O'.code) return null
        val said = ByteArrayOutputStream()
        while (said.size() <= MOST_REQUEST_BYTES) {
            val left = (deadline - System.nanoTime()) / 1_000_000
            if (left <= 0) return null
            socket.soTimeout = left.toInt()
            val read = input.read()
            // A request is whole only with its line end; one that stops short is nothing.
            if (read < 0) return null
            if (read == '\n'.code) return OpenRequests.parse(said.toString(Charsets.UTF_8))
            said.write(read)
        }
        return null
    }

    /** How this Reflux comes forward, once it has something to bring. Until then whoever is launched waits for it to. */
    fun onAsked(post: (Runnable) -> Unit = SwingUtilities::invokeLater, raise: () -> Unit) {
        synchronized(guard) { forward = Forward(post, raise) }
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

        /** There is one already, and it came forward. */
        data object Already : Launch
    }

    companion object {
        /** Another Reflux that holds the lock and is stuck, closing, or not heard from is waited for this long. */
        const val PATIENCE_MS = 10_000L

        /** One that answers that it is still starting is waited for longer: a first start on a slow disk takes a while. */
        const val STARTING_PATIENCE_MS = 30_000L

        private const val ANSWER_MS = 1_000

        /** How long the thread a window is on may take to answer before it counts as stuck. */
        private const val WELL_MS = 2_000L
        private const val MOST_AT_ONCE = 8

        /** The longest address of a file taken from a second launch, in bytes (UTF-8). */
        private const val MOST_REQUEST_BYTES = 4 * 4096

        /** How long a launch that said only the secret is waited on for a request: it ends its writing, so this is a ceiling. */
        private const val REQUEST_WAIT_MS = 100
        private const val ELSEWHERE_MS = 500L
        private const val HERE = 1
        private const val LEAVING = 2
        private const val STARTING = 3
        private const val STUCK = 4
        private const val SILENT = 0

        fun launch(
            directory: Path,
            patienceMs: Long = PATIENCE_MS,
            startingPatienceMs: Long = STARTING_PATIENCE_MS,
            here: Place = Place.here,
            allowForeground: (Long) -> Unit = ::letForward,
            /** A video this launch was asked to open (SRC-08): given to the Reflux that is already there, if there is one. */
            open: OpenTarget? = null,
        ): Launch {
            val channel = try {
                Files.createDirectories(directory)
                FileChannel.open(directory.resolve("instance.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE)
            } catch (e: IOException) {
                return Launch.Opens(null, "The folder takes no lock, so a second Reflux would not be noticed: $e")
            }
            val where = directory.resolve("instance")
            val began = System.nanoTime()
            var started = began
            fun opensAsWell(why: String): Launch {
                runCatching { channel.close() }
                return Launch.Opens(null, "$why; this one opens as well")
            }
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
                        Launch.Opens(first(channel, lock, where, here))
                    } catch (e: IOException) {
                        runCatching { lock.release() }; runCatching { channel.close() }
                        Launch.Opens(null, "Reflux could not listen for a second launch: $e")
                    }
                }
                val note = Note.read(where)
                // One on another computer, or in another session of this one, cannot come forward here, however well it is.
                val elsewhere = note?.place?.elsewhere(here)
                val said = note?.takeIf { elsewhere == null }?.let { ask(it, allowForeground, open) } ?: SILENT
                if (said == HERE) {
                    runCatching { channel.close() }
                    return Launch.Already
                }
                // It is opening, or closing, or stuck. One that is stuck (B-101) must not keep Reflux from opening at all.
                // Patience with one that is stuck, or closing, begins where it was last still starting.
                if (said == STARTING) started = System.nanoTime()
                val waited = (System.nanoTime() - if (said == STARTING) began else started) / 1_000_000
                // Not at once: what it wrote outlives it, and its lock may be about to go.
                if (elsewhere != null && waited >= ELSEWHERE_MS) return opensAsWell(elsewhere)
                if (waited >= (if (said == STARTING) startingPatienceMs else patienceMs)) {
                    val how = when (said) {
                        STARTING -> "was still starting after"
                        LEAVING -> "was still closing after"
                        STUCK -> "was stuck, its window not answering, for"
                        else -> "did not answer in"
                    }
                    return opensAsWell("Another Reflux holds this library and $how ${waited / 1000} s")
                }
                Thread.sleep(100)
            }
        }

        private fun first(channel: FileChannel, lock: FileLock, where: Path, here: Place): SingleInstance {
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
                Files.writeString(new, "${server.localPort} $secret ${ProcessHandle.current().pid()} ${here.computer} ${here.session}")
                replace(new, where)
                return SingleInstance(channel, lock, server, secret)
            } catch (e: Throwable) {
                runCatching { server.close() }
                throw e
            }
        }

        /** One who waits reads the note every moment, and Windows refuses to replace what is being read: once more, then. */
        private fun replace(new: Path, where: Path) {
            for (left in 9 downTo 0) try {
                Files.move(new, where, StandardCopyOption.REPLACE_EXISTING)
                return
            } catch (e: IOException) {
                if (left == 0) throw e
                Thread.sleep(20)
            }
        }

        /** What the Reflux [note] names says of itself; [SILENT] where nothing was heard. */
        private fun ask(note: Note, allowForeground: (Long) -> Unit, open: OpenTarget?): Int = try {
            // Windows lets a process come forward only where the one in front, the one just launched, allows it.
            allowForeground(note.pid)
            Socket().use { socket ->
                socket.connect(InetSocketAddress(InetAddress.getByName("127.0.0.1"), note.port), ANSWER_MS)
                socket.soTimeout = (WELL_MS + ANSWER_MS).toInt()
                socket.getOutputStream().apply {
                    write(note.secret.toByteArray())
                    when (open) {
                        is OpenTarget.LocalFile -> write(("O" + open.path + "\n").toByteArray())
                        is OpenTarget.ContentUri -> write(("O" + open.uri + "\n").toByteArray())
                        null -> Unit
                    }
                    flush()
                }
                // Finished writing: the one listening need not wait to see whether more comes.
                socket.shutdownOutput()
                socket.getInputStream().read().coerceAtLeast(SILENT)
            }
        } catch (_: IOException) {
            SILENT
        } catch (_: IllegalArgumentException) {
            SILENT
        }

        private fun letForward(pid: Long) {
            if (!System.getProperty("os.name").orEmpty().startsWith("Windows")) return
            runCatching { Foreground.INSTANCE.AllowSetForegroundWindow(pid.toInt()) }
        }
    }

    /** Where the one that holds the lock is, as it wrote it. */
    private class Note(val port: Int, val secret: String, val pid: Long, val place: Place?) {
        companion object {
            /** Null where it is not written yet, or makes no sense. */
            fun read(where: Path): Note? = try {
                val said = Files.readString(where).trim().split(' ')
                if (said.size < 3) null else Note(said[0].toInt(), said[1], said[2].toLong(), said.takeIf { it.size >= 5 }?.let { Place(it[3], it[4]) })
            } catch (_: IOException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }

    /**
     * The computer and the login session a Reflux is in. A library can be on a share that another computer has open too, and
     * one account can be in two sessions of one computer; a window comes forward only within one. Names are kept as digests:
     * they are only compared.
     */
    internal data class Place(val computer: String, val session: String) {
        /** Why the one at this place cannot come forward at [here]; null where it can. */
        fun elsewhere(here: Place): String? = when {
            computer != here.computer -> "Reflux on another computer has this library open"
            session != here.session -> "Reflux has this library open in another session of this computer"
            else -> null
        }

        companion object {
            val here: Place by lazy {
                val windows = System.getProperty("os.name").orEmpty().startsWith("Windows")
                val computer = System.getenv("COMPUTERNAME") ?: runCatching { Files.readString(Path.of("/etc/machine-id")).trim() }.getOrNull()
                    ?: runCatching { InetAddress.getLocalHost().hostName }.getOrNull().orEmpty()
                // Reflux's windows on Linux are X11's: one display is one session, its screen number apart.
                val session = if (windows) runCatching { windowsSession() }.getOrDefault("") else System.getenv("DISPLAY").orEmpty().replace(Regex("""(:\d+)\.\d+$"""), "$1")
                Place(digest(computer), digest(session))
            }

            private fun digest(text: String) = MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).take(8).joinToString("") { "%02x".format(it) }

            private fun windowsSession(): String {
                val session = IntByReference()
                check(Sessions.INSTANCE.ProcessIdToSessionId(ProcessHandle.current().pid().toInt(), session))
                return session.value.toString()
            }
        }
    }

    @Suppress("FunctionName")
    private interface Sessions : Library {
        fun ProcessIdToSessionId(process: Int, session: IntByReference): Boolean

        companion object {
            val INSTANCE: Sessions by lazy { Native.load("kernel32", Sessions::class.java) }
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

/**
 * Brings [window] in front of the person, out of the taskbar if it is there. On the interface's thread. Where the system lets
 * it be the active window, focus is where it was in it, so nobody's typing is moved; where the system does not (Windows' own
 * rule, or a Wayland compositor's), its button asks for attention and whatever has the focus keeps it. Where the window is
 * activated with nothing in it given the focus (GNOME, B-160), the part that had it gets it back ([restoreFocusOnceSettled]).
 */
internal fun bringForward(window: java.awt.Window) {
    if (window is java.awt.Frame && window.extendedState and java.awt.Frame.ICONIFIED != 0) window.extendedState = window.extendedState and java.awt.Frame.ICONIFIED.inv()
    val active = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().focusedWindow
    window.toFront()
    // In front already, it has whatever focus it has; one of its own windows (a dialog) that has it keeps it.
    if (active != null) return
    val owner = window.mostRecentFocusOwner
    (owner ?: window).requestFocus()
    if (owner != null) restoreFocusOnceSettled(window, owner)
}

/**
 * B-160 (RC 1 Part 5, Phase 1): on GNOME (Mutter, Reflux through XWayland), a window brought back from the taskbar this way is
 * made active by the compositor a moment after the request above, and the focus events that follow leave the toolkit with no
 * focus owner at all: the window has the keyboard, but nothing in it takes the keys, so what is typed into the field that was in
 * use goes nowhere until it is clicked. Shown on CachyOS GNOME 51 in a VM with the person's own keys, and by
 * `ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas`. KDE Plasma and GNOME's own restore (Alt+Tab) do not do it. For a
 * few seconds after the request, whenever the window has the focus and nothing in it has, the part that had it before gets it
 * back once that has lasted a moment: what the person has since chosen, or a dialog of its own that has the focus, is never moved.
 */
private fun restoreFocusOnceSettled(window: java.awt.Window, owner: java.awt.Component) {
    stopFocusWatch?.invoke()
    val focus = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager()
    // Looked at once the focus has stayed put a moment: the compositor's events come in a short burst, and the last of them may
    // be the window gaining the focus with nothing in it given it, which is no change of focus owner at all (the trace on GNOME 51).
    val settled = javax.swing.Timer(FOCUS_SETTLE_MS) {
        if (shouldRestoreFocus(window.isFocused, focus.focusOwner, owner.isShowing)) owner.requestFocusInWindow()
    }.apply { isRepeats = false }
    val changed = java.beans.PropertyChangeListener { if (focus.focusOwner == null && window.isFocused) settled.restart() }
    lateinit var deadline: javax.swing.Timer
    fun stop() {
        focus.removePropertyChangeListener("focusOwner", changed); focus.removePropertyChangeListener("focusedWindow", changed)
        settled.stop(); deadline.stop(); stopFocusWatch = null
    }
    // Watched for a bounded time only, and one watch at a time: a window that is never activated leaves nothing behind.
    deadline = javax.swing.Timer(FOCUS_WATCH_MS) { stop() }.apply { isRepeats = false; start() }
    focus.addPropertyChangeListener("focusOwner", changed); focus.addPropertyChangeListener("focusedWindow", changed)
    stopFocusWatch = ::stop
    if (window.isFocused && focus.focusOwner == null) settled.restart()
}

/** Whether the part that had the focus is given it back: only into a window that has the focus, where nothing has it. */
internal fun shouldRestoreFocus(windowFocused: Boolean, focusOwner: java.awt.Component?, ownerShowing: Boolean): Boolean =
    windowFocused && focusOwner == null && ownerShowing

/** The watch in progress, if any (on the interface's thread only). */
private var stopFocusWatch: (() -> Unit)? = null

/** How long the focus owner stays empty before it is restored: the burst on GNOME 51 lasted about 100 ms, its gaps a few. */
private const val FOCUS_SETTLE_MS = 60

/** How long after a bring-forward the focus is watched: activation came about 1.6 s after the request in the trace. */
private const val FOCUS_WATCH_MS = 4_000
