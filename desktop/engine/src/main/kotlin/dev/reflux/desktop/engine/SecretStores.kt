package dev.reflux.desktop.engine

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.Structure
import com.sun.jna.WString
import com.sun.jna.ptr.PointerByReference
import dev.reflux.core.model.SourceId
import dev.reflux.library.ConfigSeal
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.Base64
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread

/** A place the operating system keeps secrets for the signed-in user. Every call may throw. */
interface SecretStore {
    fun write(name: String, secret: String)

    /** Null when there is nothing under [name]. */
    fun read(name: String): String?

    fun delete(name: String)

    /** Whether using it can put a question to the person, and wait for the answer: nothing does that before Reflux's window is there. */
    val asks: Boolean get() = false

    /** Whether the store says it is locked. False where that cannot be told. */
    fun locked(): Boolean = false

    /** Has the person asked to unlock the store, and waits for the answer. True when it is open afterwards. */
    fun askToUnlock(): Boolean = !locked()
}

/**
 * Source connections kept in the system's credential store. The library database holds only a reference
 * (`keychain:v1:<source id>`), so a copy of the database carries no token and no password.
 *
 * Entries are named after the data directory as well as the source, so two Reflux libraries on one account
 * (a test run beside the real one) never share an entry.
 */
class KeychainSeal(
    private val store: SecretStore,
    dataDirectory: Path,
    /** Told, once per source, when the store could not be read (a locked keyring, one that does not answer). */
    private val report: (String) -> Unit = {},
) : ConfigSeal {
    /** Sources whose last [open] could not ask the store, as opposed to the store having nothing for them. */
    private val unread = ConcurrentHashMap.newKeySet<String>()

    private val scope: String = MessageDigest.getInstance("SHA-256")
        .digest(dataDirectory.toAbsolutePath().normalize().toString().toByteArray(StandardCharsets.UTF_8))
        .take(6).joinToString("") { "%02x".format(it) }

    internal fun name(id: SourceId) = "Reflux/$scope/${id.value}"

    override fun seal(id: SourceId, config: String): String {
        store.write(name(id), config)
        return PREFIX + id.value
    }

    override fun open(id: SourceId, stored: String): String {
        // Kept for a session without a store (A-09): that session is over, and its connection with it.
        if (SessionSeal.isReference(stored)) return ""
        if (!sealed(stored)) return stored
        // An entry the store no longer has opens as nothing: the source asks to be signed in to again. Nothing else
        // about it is lost. One the store could not be asked for also opens as nothing, but is not taken for lost
        // ([couldNotRead]): it is there once the keyring answers.
        return try {
            store.read(name(id)).orEmpty().also { unread.remove(id.value) }
        } catch (_: DamagedSecretException) {
            unread.remove(id.value)
            report("A source's connection came back damaged from the keyring; it asks to be signed in to again")
            ""
        } catch (e: Exception) {
            if (unread.add(id.value)) report("The keyring could not be read for a source's connection, so it is not connected for now: ${e.message}")
            ""
        }
    }

    override fun couldNotRead(id: SourceId): Boolean = id.value in unread

    /** See [SecretStore.asks]. */
    val asks: Boolean get() = store.asks

    /** See [SecretStore.locked] and [SecretStore.askToUnlock]. */
    fun locked(): Boolean = store.locked()
    fun askToUnlock(): Boolean = store.askToUnlock()

    // A session's reference is not a secret to move into the store: there is nothing behind it any more.
    override fun sealed(stored: String): Boolean = stored.startsWith(PREFIX) || SessionSeal.isReference(stored)

    override fun forget(id: SourceId) = store.delete(name(id))

    internal companion object {
        const val PREFIX = "keychain:v1:"
    }
}

/**
 * Connections kept for this session only, in memory (A-09; DECISIONS.md, 2026-12-04): what a Linux desktop without a Secret
 * Service uses instead of writing new tokens and passwords into the library database as they are. The database keeps only a
 * reference (`session:v1:<source id>`); when Reflux closes the connection is gone, and the source asks to be signed in to
 * again, as one whose keyring entry was removed does.
 *
 * Nothing already stored is touched. A connection an earlier version wrote into the database as it is stays there and keeps
 * working ([sealed] is true for it, so nothing moves it, rewrites it or deletes it); signing in to that source again replaces
 * it with a reference, as any new sign-in does. Sources says so and offers to forget it ([SourceConnections.forgetOpen]). Once a Secret Service answers at start, [KeychainSeal] is used again, and
 * moves such a connection into it as it always has.
 *
 * Not a cipher with its key beside the database: that would only look like protection.
 */
class SessionSeal : ConfigSeal {
    private val held = java.util.concurrent.ConcurrentHashMap<String, String>()

    override fun seal(id: SourceId, config: String): String {
        held[id.value] = config
        return PREFIX + id.value
    }

    override fun open(id: SourceId, stored: String): String =
        if (isReference(stored)) held[stored.removePrefix(PREFIX)].orEmpty() else stored

    override fun sealed(stored: String): Boolean = true

    /** Not one an earlier version left as it is: a reference, its own or a keyring's that does not answer now, is no secret. */
    override fun inTheOpen(stored: String): Boolean = stored.isNotEmpty() && !isReference(stored) && !stored.startsWith(KeychainSeal.PREFIX)

    override fun forget(id: SourceId) {
        held.remove(id.value)
    }

    override val keepsAcrossRestarts: Boolean get() = false

    companion object {
        private const val PREFIX = "session:v1:"

        fun isReference(stored: String): Boolean = stored.startsWith(PREFIX)
    }
}

/** The Windows Credential Manager, through its own API: generic credentials for the signed-in user. */
class WindowsCredentials : SecretStore {
    /** `CREDENTIALW`, as `wincred.h` lays it out. */
    @Structure.FieldOrder(
        "flags", "type", "targetName", "comment", "lastWrittenLow", "lastWrittenHigh", "credentialBlobSize",
        "credentialBlob", "persist", "attributeCount", "attributes", "targetAlias", "userName",
    )
    class Credential() : Structure() {
        @JvmField var flags = 0
        @JvmField var type = 0
        @JvmField var targetName: WString? = null
        @JvmField var comment: WString? = null
        @JvmField var lastWrittenLow = 0
        @JvmField var lastWrittenHigh = 0
        @JvmField var credentialBlobSize = 0
        @JvmField var credentialBlob: Pointer? = null
        @JvmField var persist = 0
        @JvmField var attributeCount = 0
        @JvmField var attributes: Pointer? = null
        @JvmField var targetAlias: WString? = null
        @JvmField var userName: WString? = null

        constructor(pointer: Pointer) : this() {
            useMemory(pointer)
            read()
        }
    }

    @Suppress("FunctionName")
    private interface Api : Library {
        fun CredWriteW(credential: Credential, flags: Int): Boolean
        fun CredReadW(targetName: WString, type: Int, flags: Int, credential: PointerByReference): Boolean
        fun CredDeleteW(targetName: WString, type: Int, flags: Int): Boolean
        fun CredFree(buffer: Pointer)
    }

    private val api: Api by lazy { Native.load("Advapi32", Api::class.java) }

    override fun write(name: String, secret: String) {
        val bytes = secret.toByteArray(StandardCharsets.UTF_8)
        require(bytes.size <= MAX_BLOB) { "a connection of ${bytes.size} bytes is larger than Windows keeps" }
        val blob = Memory(bytes.size.toLong().coerceAtLeast(1)).apply { write(0, bytes, 0, bytes.size) }
        val credential = Credential().apply {
            type = CRED_TYPE_GENERIC
            targetName = WString(name)
            userName = WString("Reflux")
            credentialBlobSize = bytes.size
            credentialBlob = blob
            persist = CRED_PERSIST_LOCAL_MACHINE
        }
        try {
            check(api.CredWriteW(credential, 0)) { "CredWrite failed: ${Native.getLastError()}" }
        } finally {
            blob.clear()
        }
    }

    override fun read(name: String): String? {
        val result = PointerByReference()
        if (!api.CredReadW(WString(name), CRED_TYPE_GENERIC, 0, result)) {
            val error = Native.getLastError()
            if (error == ERROR_NOT_FOUND) return null
            throw IllegalStateException("CredRead failed: $error")
        }
        try {
            val credential = Credential(result.value)
            return String(credential.credentialBlob!!.getByteArray(0, credential.credentialBlobSize), StandardCharsets.UTF_8)
        } finally {
            api.CredFree(result.value)
        }
    }

    override fun delete(name: String) {
        if (!api.CredDeleteW(WString(name), CRED_TYPE_GENERIC, 0)) {
            val error = Native.getLastError()
            check(error == ERROR_NOT_FOUND) { "CredDelete failed: $error" }
        }
    }

    private companion object {
        const val CRED_TYPE_GENERIC = 1
        const val CRED_PERSIST_LOCAL_MACHINE = 2
        const val ERROR_NOT_FOUND = 1168

        /** CRED_MAX_CREDENTIAL_BLOB_SIZE. */
        const val MAX_BLOB = 5 * 512
    }
}

/** Runs a command with [input] on its standard input; the secret never appears on a command line. */
fun interface CommandRunner {
    data class Result(val exitCode: Int, val output: String, val error: String)

    fun run(command: List<String>, input: String?): Result

    /** Whether a command left running past its deadline still is, after waiting up to [upToMs] for it to end. */
    fun waiting(upToMs: Long): Boolean = false

    /** Whether the last command that may be left running ended without an answer: the person, or the desktop, refused it. */
    val refused: Boolean get() = false
}

/** The credential store did not keep, give back or let go of a secret. Its message never carries the secret. */
open class SecureStorageException(message: String, cause: Throwable? = null) : IllegalStateException(message, cause)

/** The store gave back an entry Reflux wrote, but not whole: what it held is lost, and the source is signed in to again. */
class DamagedSecretException : SecureStorageException("an entry Reflux wrote came back damaged")

/**
 * The freedesktop Secret Service (GNOME Keyring, KWallet, KeePassXC) through `secret-tool`, which Linux
 * desktops ship with libsecret. Secrets go in on standard input and come out on standard output, never in
 * arguments that other users could read from the process list.
 *
 * Every secret is written as one line: `reflux-b64:v1:` and the Base64 of its UTF-8 bytes (B-171). A keyring GNOME
 * Keyring keeps unencrypted, the one made when its new-keyring prompt is given an empty password, is a text file holding
 * each secret as a `secret=` line, and keeps only the first line of a value that has several: a connection's token was
 * lost that way. What is read back is compared with what was written, so a store that changes a secret fails the
 * sign-in instead of keeping something else. Entries written before (the connection as it is) are read as they are.
 *
 * A keyring that says it is locked is not looked into: `secret-tool` answers a locked entry by having the desktop ask for the
 * keyring's password, each time, and whoever reads waits for the answer (B-264, B-265). It is asked for by [askToUnlock] alone.
 *
 * In a Flatpak nothing can be asked but the desktop's portal, which has the person unlock the keyring before it answers at all, and
 * GNOME Keyring's serves nothing more in that session once a request was given up (B-268). So [ProcessRunner] leaves a question
 * that is still open to be answered, and until it is the keyring is [locked].
 */
class SecretServiceStore(
    private val runner: CommandRunner = ProcessRunner(leaveOpen = ::leftOpen, deadlineMs = ::deadline),
    /** Where GNOME Keyring keeps its keyrings, one file each. */
    private val keyrings: Path = keyringDirectory(),
    private val pause: (Long) -> Unit = Thread::sleep,
) : SecretStore {
    private fun attributes(name: String) = listOf("application", "reflux", "entry", name)

    override fun write(name: String, secret: String) {
        // What is there now, as stored, to put back should the new secret not be kept whole.
        val previous = runCatching { lookup(name) }
        store(name, encode(secret))
        val back = runCatching { read(name) }
        if (back.getOrNull() == secret) return
        // Never leave a damaged secret in place of a good one, or in place of nothing. What could not be read before is
        // left alone: it may be good.
        previous.onSuccess { before -> runCatching { if (before != null) store(name, before) else delete(name) } }
        throw SecureStorageException(
            back.exceptionOrNull()?.let { "the keyring kept the connection but could not give it back: ${it.message}" }
                ?: "the keyring did not keep the connection whole; it was not kept",
        )
    }

    override val asks: Boolean get() = true

    override fun read(name: String): String? = lookup(name)?.let(::decode)

    override fun delete(name: String) {
        // Nothing stored under it is not a failure; a keyring that could not be asked is.
        val result = runner.run(listOf("secret-tool", "clear") + attributes(name), null)
        if (result.exitCode != 0 && result.error.isNotBlank()) {
            throw SecureStorageException("secret-tool clear failed (${result.exitCode}): ${result.error.trim()}")
        }
        if (result.exitCode != 0 && locked(attributes(name))) throw SecureStorageException("the keyring is locked")
    }

    private fun store(name: String, value: String) {
        val result = runner.run(listOf("secret-tool", "store", "--label=Reflux ($name)") + attributes(name), value)
        if (result.exitCode != 0) throw SecureStorageException("secret-tool store failed (${result.exitCode}): ${result.error.trim()}")
    }

    /** What the store holds under [name], as it holds it. */
    private fun lookup(name: String): String? {
        if (locked(attributes(name))) throw SecureStorageException("the keyring is locked")
        val result = runner.run(listOf("secret-tool", "lookup") + attributes(name), null)
        return when {
            result.exitCode == 0 -> result.output
            // Nothing stored under it. A locked keyring can say the same (oo7, on Fedora, hides its entries), which is why it was asked first.
            result.error.isBlank() -> null
            else -> throw SecureStorageException("secret-tool lookup failed (${result.exitCode}): ${result.error.trim()}")
        }
    }

    /** Whether anything Reflux keeps is in a keyring that is locked. False when that cannot be found out. */
    override fun locked(): Boolean = locked(OURS)

    /**
     * Whether what has [attributes] is in a locked keyring. `secret-tool` cannot ask; systemd's `busctl` can, without unlocking
     * anything or showing a prompt, by a search, whose answer is the entries that are open and then those that are locked.
     *
     * Not by reading whether the keyring is locked: GNOME Keyring 50 ends itself now and then when a property of its is read by a
     * program that is gone again at once (B-269), and comes back locked. Only a store that hides what is locked (oo7) is asked that.
     */
    private fun locked(attributes: List<String>): Boolean {
        if (runner.waiting(0) || runner.refused) return true
        val found = search(attributes) ?: return false
        val words = found.substringAfter("aoao ", "").split(' ')
        val counts = words.mapNotNull(String::toIntOrNull)
        if (counts.any { it > 0 }) return words.takeLast(counts.last()).any { !opensUnasked(it.trim('"')) }
        if (ask(SERVICE)?.contains("gnome-keyring") != false) return false
        return ask(LOCKED) == "b true"
    }

    /**
     * What a search answers. GNOME Keyring 50 answers one in ten or so, at random, that it has no such method (B-269), and the
     * next one as it should: so a search that failed is tried again, [SEARCHES] times in all.
     */
    private fun search(attributes: List<String>): String? {
        repeat(SEARCHES) { tried ->
            if (tried > 0) pause(SEARCH_PAUSE_MS)
            val result = runCatching { runner.run(SEARCH + "${attributes.size / 2}" + attributes, null) }.getOrNull() ?: return null
            if (result.exitCode == 0) return result.output.trim()
            if (result.exitCode == ProcessRunner.TIMED_OUT) return null
        }
        return null
    }

    /**
     * Whether the locked [entry] is in a keyring without a password. It too is locked until something first looks into it, at each
     * login, and that opens it with no question to anybody. Such a keyring's file is plain text; one with a password is not.
     */
    private fun opensUnasked(entry: String): Boolean = runCatching {
        val name = Regex("_([0-9a-f]{2})").replace(entry.substringBeforeLast('/').substringAfterLast('/')) { it.groupValues[1].toInt(16).toChar().toString() }
        Files.newInputStream(keyrings.resolve("$name.keyring")).use { String(it.readNBytes(PLAIN.length), StandardCharsets.UTF_8) } == PLAIN
    }.getOrDefault(false)

    private fun ask(command: List<String>): String? =
        runCatching { runner.run(command, null) }.getOrNull()?.takeIf { it.exitCode == 0 }?.output?.trim()

    /** `secret-tool` unlocks what it looks up, which has the desktop ask; what it finds is not looked at. */
    override fun askToUnlock(): Boolean {
        // Asked already: the desktop's question is on the screen, and its answer is what is waited for. One that was refused is
        // asked again only from the next call.
        if (runner.waiting(0)) return !runner.waiting(STORE_DEADLINE_MS) && !runner.refused
        if (runner.refused) {
            runner.run(PROBE, null)
            return !runner.waiting(STORE_DEADLINE_MS) && !runner.refused
        }
        if (locked()) runCatching { runner.run(listOf("secret-tool", "lookup") + OURS, null) }
        return !locked()
    }

    /**
     * Whether `secret-tool` can be started at all. Ubuntu's desktop runs GNOME Keyring but does not install `secret-tool`
     * (the `libsecret-tools` package), so a keyring can be there and still unreachable (A-09).
     */
    fun installed(): Boolean = runCatching { runner.run(listOf("secret-tool"), null); true }.getOrDefault(false)

    /** Whether `secret-tool` is installed and a Secret Service answers it in this session. */
    fun available(): Boolean = runCatching {
        val probe = runner.run(PROBE, null)
        probe.exitCode == 0 || (probe.exitCode == 1 && probe.error.isBlank()) || runner.waiting(0)
    }.getOrDefault(false)

    private companion object {
        const val SEARCHES = 8
        const val SEARCH_PAUSE_MS = 100L
        const val PLAIN = "[keyring]"
        val OURS = listOf("application", "reflux")
        val SEARCH = listOf(
            "busctl", "--user", "call", "org.freedesktop.secrets", "/org/freedesktop/secrets", "org.freedesktop.Secret.Service",
            "SearchItems", "a{ss}",
        )
        val SERVICE = listOf("busctl", "--user", "status", "org.freedesktop.secrets")
        val PROBE = listOf("secret-tool", "lookup", "application", "reflux", "entry", "reflux-probe")
        val LOCKED = listOf(
            "busctl", "--user", "get-property", "org.freedesktop.secrets", "/org/freedesktop/secrets/aliases/default",
            "org.freedesktop.Secret.Collection", "Locked",
        )
    }
}

private fun keyringDirectory(): Path =
    (System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() }?.let { Path.of(it) } ?: Path.of(System.getProperty("user.home"), ".local", "share"))
        .resolve("keyrings")

/** What [SecretServiceStore] writes before a secret's Base64: one line, never the start of a connection. */
private const val ENCODED = "reflux-b64:v1:"

private fun encode(secret: String): String = ENCODED + Base64.getEncoder().encodeToString(secret.toByteArray(StandardCharsets.UTF_8))

/** A value Reflux encoded comes back exactly, or not at all; anything else was written before encoding, and is as it is. */
private fun decode(stored: String): String {
    if (!stored.startsWith(ENCODED)) return stored
    return try {
        val bytes = Base64.getDecoder().decode(stored.removePrefix(ENCODED))
        StandardCharsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes)).toString()
    } catch (_: IllegalArgumentException) {
        throw DamagedSecretException()
    } catch (_: CharacterCodingException) {
        throw DamagedSecretException()
    }
}

/**
 * How long each `secret-tool` command is given. Storing may wait for the person: a keyring asks for a password when it
 * is created or is locked (B-172), and unlocking (a lookup of no entry in particular) waits for nothing else, so they are given
 * minutes, not the seconds a lookup is.
 */
internal fun deadline(command: List<String>): Long = when {
    command.getOrNull(1) == "store" || command.getOrNull(1) == "lookup" && "entry" !in command -> STORE_DEADLINE_MS
    leftOpen(command) -> SANDBOX_LOOKUP_MS
    else -> ProcessRunner.DEADLINE_MS
}

/** A lookup in a Flatpak is left with the person's answer, not ended (B-268); nothing it finds late is used. */
internal fun leftOpen(command: List<String>, flatpak: Boolean = FLATPAK): Boolean = flatpak && command.getOrNull(1) == "lookup"

private val FLATPAK: Boolean by lazy { System.getenv("FLATPAK_ID") != null || Files.exists(Path.of("/.flatpak-info")) }

/** How long the window waits for a sandbox's keyring before it opens without: an unlocked one answers in well under a second. */
private const val SANDBOX_LOOKUP_MS: Long = 3_000

/** Long enough to answer a keyring's password prompt; a sign-in waits for it. */
internal const val STORE_DEADLINE_MS: Long = 120_000

/**
 * Runs commands as processes, each with a deadline so that a store that hangs cannot hold Reflux up. Its input is written,
 * and both its outputs read, while it runs: one that writes more than a pipe holds, or does not read its input, never
 * waits for Reflux (Process: "failure to promptly write the input stream or read the output stream ... may cause the
 * process to block, or even deadlock"). A command that cannot be started throws; one past its deadline is ended and
 * reported as exit code [TIMED_OUT].
 */
class ProcessRunner(
    /** Whether a command past its deadline is left to end by itself ([waiting]) instead of being ended. */
    private val leaveOpen: (List<String>) -> Boolean = { false },
    private val deadlineMs: (List<String>) -> Long = { DEADLINE_MS },
) : CommandRunner {
    override fun waiting(upToMs: Long): Boolean {
        val open = left.get() ?: return false
        if (!open.process.waitFor(upToMs, TimeUnit.MILLISECONDS)) return true
        if (left.compareAndSet(open, null)) refusal = open.process.exitValue() != 0 && text(open.error).isNotBlank()
        return false
    }

    override val refused: Boolean get() = refusal

    override fun run(command: List<String>, input: String?): CommandRunner.Result {
        val process = ProcessBuilder(command).start()
        val output = background { process.inputStream.readBytes() }
        val error = background { process.errorStream.readBytes() }
        background {
            try {
                process.outputStream.use { stream -> input?.let { stream.write(it.toByteArray(StandardCharsets.UTF_8)) } }
            } catch (_: IOException) {
                // It stopped reading, or ended, before taking all of it: its exit code and what it said tell why.
            }
        }
        if (!process.waitFor(deadlineMs(command), TimeUnit.MILLISECONDS)) {
            if (leaveOpen(command)) {
                left.set(Left(process, error))
                return CommandRunner.Result(TIMED_OUT, "", "timed out")
            }
            process.destroyForcibly()
            process.waitFor(AFTER_MS, TimeUnit.MILLISECONDS)
            return CommandRunner.Result(TIMED_OUT, "", "timed out")
        }
        return CommandRunner.Result(process.exitValue(), text(output), text(error))
            .also { if (leaveOpen(command)) refusal = it.exitCode != 0 && it.error.isNotBlank() }
    }

    private fun text(read: CompletableFuture<ByteArray>): String =
        runCatching { read.get(AFTER_MS, TimeUnit.MILLISECONDS) }.getOrDefault(ByteArray(0)).toString(StandardCharsets.UTF_8)

    private fun <T> background(work: () -> T): CompletableFuture<T> = CompletableFuture<T>().also { result ->
        thread(isDaemon = true, name = "reflux-process-io") {
            try {
                result.complete(work())
            } catch (e: Exception) {
                result.completeExceptionally(e)
            }
        }
    }

    private class Left(val process: Process, val error: CompletableFuture<ByteArray>)

    companion object {
        /** What a lookup, a removal or the probe is given. */
        const val DEADLINE_MS: Long = 10_000

        /** The one question a keyring has open: the desktop shows one at a time, whoever asks. Its process ends with the answer. */
        private val left = AtomicReference<Left?>()

        @Volatile
        private var refusal = false

        /** The exit code reported for a command that was ended at its deadline. */
        const val TIMED_OUT = -1

        /** How long an ended process, and the last of its output, is waited for. */
        private const val AFTER_MS: Long = 2_000
    }
}

/** The seal this desktop offers, and what it is, for the diagnostics. */
object DesktopSecrets {
    fun seal(
        dataDirectory: Path,
        os: String = System.getProperty("os.name"),
        report: (String) -> Unit = {},
        secretService: () -> Boolean = { SecretServiceStore().available() },
        secretTool: () -> Boolean = { SecretServiceStore().installed() },
    ): ConfigSeal = when {
        os.startsWith("Windows") -> KeychainSeal(WindowsCredentials(), dataDirectory)
        os.startsWith("Linux") && secretService() -> KeychainSeal(SecretServiceStore(), dataDirectory, report)
        os.startsWith("Linux") -> {
            // A-09: no new token or password is written into the database as it is.
            val why = if (secretTool()) "no Secret Service (a keyring such as GNOME Keyring or KWallet) answers in this session"
            else "secret-tool, which Reflux reaches the keyring through, is not installed (on Debian and Ubuntu: the libsecret-tools package)"
            report("Sign-ins cannot be kept securely: $why. New source sign-ins are kept until Reflux closes, not stored; connections stored by an earlier version are left as they are")
            SessionSeal()
        }
        else -> {
            report("No system credential store is available; source connections are kept in the library database as they are")
            ConfigSeal.None
        }
    }

    /**
     * What the profile PIN key is kept with. Not a session's seal: a key lost at every restart would stop every PIN matching. Where
     * there is no store, the key stays as before, and the PIN locks the interface only (PRIVACY.md).
     */
    fun forPinKey(connections: ConfigSeal): ConfigSeal = if (connections is SessionSeal) ConfigSeal.None else connections
}
