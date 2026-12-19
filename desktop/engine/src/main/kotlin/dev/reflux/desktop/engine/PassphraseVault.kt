package dev.reflux.desktop.engine

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.attribute.PosixFilePermissions
import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * LINUX-01: lasting sign-ins on a Linux desktop without a Secret Service. A store of Reflux's own, one file, encrypted with
 * a key made from a passphrase the person types at each start. Never plaintext, and never a key that lies beside the file: the
 * key exists only in memory, only while the vault is unlocked, and is made again from the passphrase each time.
 *
 * **Not turned on.** D-34 asks for a written security review before this store is used ([docs/product/LINUX-SIGN-INS.md]
 * holds it, with its findings); nothing constructs a vault outside tests until the review is accepted (AC-LINUX-01-3).
 *
 * The file: a magic, a format version, the key derivation's iteration count and salt, a random nonce, and the AES-256-GCM
 * sealed entries (the header is authenticated too, so that a downgrade of the iteration count is found). Every write makes a new
 * nonce and a new file beside the old one, which replaces it whole.
 *
 * The key derivation is PBKDF2-HMAC-SHA256: D-34 names Argon2id, which the JDK does not have, and a library for it is a new
 * dependency that the review has to accept (finding F-3). The count is chosen by [calibrate] to cost about half a second on the
 * machine, and never below [MIN_ITERATIONS].
 */
class PassphraseVault(private val file: Path, private val iterations: Int = DEFAULT_ITERATIONS, private val random: SecureRandom = SecureRandom()) : SecretStore {
    private var key: ByteArray? = null
    private var salt: ByteArray? = null
    private var count: Int = iterations
    private var entries: MutableMap<String, String> = LinkedHashMap()

    /** Why a vault was not opened. */
    class WrongPassphrase(cause: Throwable? = null) : SecureStorageException("the passphrase does not open the vault", cause)

    class Damaged(why: String, cause: Throwable? = null) : SecureStorageException("the vault is damaged: $why", cause)

    /** Whether a vault was made here. */
    fun exists(): Boolean = Files.isRegularFile(file)

    @get:Synchronized
    val unlocked: Boolean get() = key != null

    /** Makes a new, empty vault under [passphrase]; an earlier file is replaced only by [destroy] first. */
    @Synchronized
    fun create(passphrase: CharArray) {
        check(!exists()) { "a vault is already here" }
        PassphraseRules.check(passphrase)?.let { throw IllegalArgumentException(it) }
        val newSalt = ByteArray(SALT_BYTES).also(random::nextBytes)
        install(derive(passphrase, newSalt, iterations), newSalt, iterations, LinkedHashMap())
        passphrase.fill('\u0000')
        persist()
    }

    /** Opens the vault with [passphrase]; the key is kept in memory until [lock]. */
    @Synchronized
    fun unlock(passphrase: CharArray) {
        val bytes = try {
            Files.size(file).takeIf { it in 1..MAX_FILE_BYTES } ?: throw Damaged("its size is not one a vault has")
            Files.readAllBytes(file)
        } catch (e: IOException) {
            throw Damaged("it cannot be read", e)
        }
        try {
            val header = Header.read(bytes)
            val derived = derive(passphrase, header.salt, header.iterations)
            val plain = open(derived, header, bytes)
            install(derived, header.salt, header.iterations, decode(plain))
        } finally {
            passphrase.fill('\u0000')
        }
    }

    /** Forgets the key and every entry held in memory. */
    @Synchronized
    fun lock() {
        key?.fill(0)
        key = null
        entries = LinkedHashMap()
    }

    /** Changes the passphrase: every entry is sealed again under a new salt. [old] must open the vault. */
    @Synchronized
    fun change(old: CharArray, new: CharArray) {
        PassphraseRules.check(new)?.let { throw IllegalArgumentException(it) }
        lock()
        unlock(old)
        val newSalt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val held = entries
        key?.fill(0)
        install(derive(new, newSalt, iterations), newSalt, iterations, held)
        new.fill('\u0000')
        persist()
    }

    /** A forgotten passphrase cannot be recovered: the file goes, and the sources it held ask to be signed in to again. */
    @Synchronized
    fun destroy() {
        lock()
        Files.deleteIfExists(file)
    }

    @Synchronized
    override fun write(name: String, secret: String) {
        requireUnlocked()
        entries[name] = secret
        persist()
    }

    @Synchronized
    override fun read(name: String): String? {
        requireUnlocked()
        return entries[name]
    }

    @Synchronized
    override fun delete(name: String) {
        requireUnlocked()
        if (entries.remove(name) != null) persist()
    }

    private fun requireUnlocked() {
        if (key == null) throw SecureStorageException("the vault is locked")
    }

    private fun install(newKey: ByteArray, newSalt: ByteArray, newCount: Int, held: MutableMap<String, String>) {
        key = newKey
        salt = newSalt
        count = newCount
        entries = held
    }

    private fun persist() {
        val header = Header(count, salt!!, ByteArray(NONCE_BYTES).also(random::nextBytes))
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, header.nonce))
            updateAAD(header.bytes())
        }
        val sealed = cipher.doFinal(encode(entries))
        val out = ByteArrayOutputStream().apply { write(header.bytes()); write(sealed) }.toByteArray()
        Files.createDirectories(file.toAbsolutePath().parent)
        val next = file.resolveSibling(file.fileName.toString() + ".new")
        Files.deleteIfExists(next)
        val posix = "posix" in file.fileSystem.supportedFileAttributeViews()
        if (posix) Files.createFile(next, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------"))) else Files.createFile(next)
        Files.write(next, out)
        Files.move(next, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }

    private class Header(val iterations: Int, val salt: ByteArray, val nonce: ByteArray) {
        fun bytes(): ByteArray = ByteArrayOutputStream().also { buffer ->
            DataOutputStream(buffer).apply {
                write(MAGIC); writeByte(VERSION); writeInt(iterations); write(salt); write(nonce)
            }
        }.toByteArray()

        companion object {
            const val SIZE = 4 + 1 + 4 + SALT_BYTES + NONCE_BYTES

            fun read(bytes: ByteArray): Header {
                if (bytes.size < SIZE + TAG_BITS / 8) throw Damaged("it is too short")
                val input = DataInputStream(ByteArrayInputStream(bytes))
                val magic = ByteArray(MAGIC.size).also { input.readFully(it) }
                if (!magic.contentEquals(MAGIC)) throw Damaged("it is not a vault")
                if (input.readUnsignedByte() != VERSION) throw Damaged("it is of a version this Reflux does not know")
                val rounds = input.readInt()
                // A hostile file cannot make Reflux compute for minutes, nor accept a weakened derivation.
                if (rounds !in MIN_ITERATIONS..MAX_ITERATIONS) throw Damaged("its key derivation is not within what Reflux accepts")
                return Header(rounds, ByteArray(SALT_BYTES).also { input.readFully(it) }, ByteArray(NONCE_BYTES).also { input.readFully(it) })
            }
        }
    }

    private fun open(derived: ByteArray, header: Header, bytes: ByteArray): ByteArray = try {
        Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.DECRYPT_MODE, SecretKeySpec(derived, "AES"), GCMParameterSpec(TAG_BITS, header.nonce))
            updateAAD(header.bytes())
        }.doFinal(bytes, Header.SIZE, bytes.size - Header.SIZE)
    } catch (e: GeneralSecurityException) {
        // A wrong passphrase and a changed file are the same to GCM; the person is told the first, which is the likely one.
        derived.fill(0)
        throw WrongPassphrase(e)
    }

    companion object {
        private val MAGIC = "RFXV".toByteArray(StandardCharsets.US_ASCII)
        private const val VERSION = 1
        private const val SALT_BYTES = 16
        private const val NONCE_BYTES = 12
        private const val TAG_BITS = 128
        private const val MAX_FILE_BYTES = 1L shl 20
        private const val MAX_ENTRIES = 10_000

        /** OWASP's figure for PBKDF2-HMAC-SHA256 (2023); below it a vault is not accepted, whatever it says. */
        const val MIN_ITERATIONS = 600_000

        /** Above this a file is refused rather than computed. */
        const val MAX_ITERATIONS = 20_000_000
        const val DEFAULT_ITERATIONS = MIN_ITERATIONS

        /** The iteration count that costs about [targetMs] on this machine, for a new vault, never below [MIN_ITERATIONS]. */
        fun calibrate(targetMs: Long = 500): Int {
            val probe = 100_000
            val began = System.nanoTime()
            derive("calibration".toCharArray(), ByteArray(SALT_BYTES), probe).fill(0)
            val perIteration = (System.nanoTime() - began).coerceAtLeast(1) / probe.toDouble()
            return (targetMs * 1_000_000 / perIteration).toLong().coerceIn(MIN_ITERATIONS.toLong(), MAX_ITERATIONS.toLong()).toInt()
        }

        private fun derive(passphrase: CharArray, salt: ByteArray, rounds: Int): ByteArray {
            val spec = PBEKeySpec(passphrase, salt, rounds, 256)
            try {
                return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            } finally {
                spec.clearPassword()
            }
        }

        private fun encode(entries: Map<String, String>): ByteArray = ByteArrayOutputStream().also { buffer ->
            DataOutputStream(buffer).apply {
                writeInt(entries.size)
                for ((name, secret) in entries) { writeUTF2(name); writeUTF2(secret) }
            }
        }.toByteArray()

        private fun DataOutputStream.writeUTF2(text: String) {
            val bytes = text.toByteArray(StandardCharsets.UTF_8)
            writeInt(bytes.size); write(bytes)
        }

        private fun decode(plain: ByteArray): MutableMap<String, String> {
            try {
                val input = DataInputStream(ByteArrayInputStream(plain))
                val size = input.readInt()
                if (size !in 0..MAX_ENTRIES) throw Damaged("it holds more entries than Reflux makes")
                val map = LinkedHashMap<String, String>()
                repeat(size) { map[readText(input, plain.size)] = readText(input, plain.size) }
                return map
            } catch (e: IOException) {
                throw Damaged("an entry is cut short", e)
            }
        }

        private fun readText(input: DataInputStream, limit: Int): String {
            val length = input.readInt()
            if (length !in 0..limit) throw Damaged("an entry is longer than the vault")
            return ByteArray(length).also { input.readFully(it) }.toString(StandardCharsets.UTF_8)
        }
    }
}

/** What a passphrase must be before a vault is made under it. */
object PassphraseRules {
    const val MIN_LENGTH = 10
    private const val MAX_LENGTH = 256

    /** Why [passphrase] is not accepted, or null. Reflux asks for length, not for kinds of characters. */
    fun check(passphrase: CharArray): String? = when {
        passphrase.size < MIN_LENGTH -> "Use at least $MIN_LENGTH characters. A few unrelated words make a good passphrase."
        passphrase.size > MAX_LENGTH -> "Use at most $MAX_LENGTH characters."
        passphrase.all { it == passphrase[0] } -> "Use more than one repeated character."
        else -> null
    }
}
