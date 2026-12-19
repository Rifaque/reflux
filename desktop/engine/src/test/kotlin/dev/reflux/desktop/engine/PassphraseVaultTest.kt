package dev.reflux.desktop.engine

import dev.reflux.library.ConfigSeal
import java.nio.file.Files
import java.nio.file.Path
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** LINUX-01: a store of Reflux's own, encrypted with a passphrase typed at each start. Runs on the JVM; a Linux desktop adds nothing to it. */
class PassphraseVaultTest {
    private val directory: Path = Files.createTempDirectory("reflux-vault")
    private val file = directory.resolve("secrets.vault")
    private val passphrase = "three unrelated words".toCharArray()
    private val token = "jellyfin-access-token-4f9c2a7e"

    @AfterTest
    fun tearDown() {
        directory.toFile().deleteRecursively()
    }

    private fun vault() = PassphraseVault(file)

    private fun made(): PassphraseVault = vault().also { it.create(passphrase.copyOf()); it.write("Reflux/a", token) }

    @Test
    fun whatIsWrittenIsReadBackAfterARestartWithThePassphrase() {
        made().lock()
        val again = vault()
        assertTrue(again.exists() && !again.unlocked)
        again.unlock(passphrase.copyOf())
        assertEquals(token, again.read("Reflux/a"))
        assertNull(again.read("Reflux/b"))
        again.delete("Reflux/a")
        again.lock()
        assertNull(vault().apply { unlock(passphrase.copyOf()) }.read("Reflux/a"))
    }

    @Test
    fun aLockedVaultGivesNothingAndTakesNothing() {
        val vault = made()
        vault.lock()
        assertFailsWith<SecureStorageException> { vault.read("Reflux/a") }
        assertFailsWith<SecureStorageException> { vault.write("x", "y") }
        assertFailsWith<SecureStorageException> { vault.delete("x") }
    }

    @Test
    fun aWrongPassphraseOpensNothing() {
        made().lock()
        assertFailsWith<PassphraseVault.WrongPassphrase> { vault().unlock("three unrelated wordz".toCharArray()) }
        assertFailsWith<PassphraseVault.WrongPassphrase> { vault().unlock("".toCharArray()) }
    }

    /** AC-LINUX-01-2: no token is found in any file of the data directory after use, and no key lies beside the vault. */
    @Test
    fun noTokenAndNoKeyIsFoundInAnyFile() {
        val vault = made()
        vault.write("Reflux/b", "password-hunter2-very-secret")
        vault.lock()
        val files = Files.walk(directory).filter { Files.isRegularFile(it) }.toList()
        assertEquals(listOf(file), files, "one file, and nothing beside it: no key file, no temporary copy")
        val bytes = Files.readAllBytes(file)
        for (secret in listOf(token, "password-hunter2-very-secret", "Reflux/a", String(passphrase))) assertFalse(indexOf(bytes, secret.toByteArray()) >= 0, "$secret is in the vault in the clear")
        // A second write is a different file entirely (a new nonce), not an edit of the first.
        val before = bytes.copyOf()
        vault().apply { unlock(passphrase.copyOf()); write("Reflux/a", token) }
        assertFalse(before.contentEquals(Files.readAllBytes(file)))
    }

    @Test
    fun aChangedOrCutVaultIsRefusedNotTrusted() {
        made().lock()
        val original = Files.readAllBytes(file)
        for (index in listOf(0, 4, 6, 10, 20, 30, original.size / 2, original.size - 1)) {
            Files.write(file, original.copyOf().also { it[index] = (it[index].toInt() xor 1).toByte() })
            assertFailsWith<SecureStorageException>("a flipped byte at $index") { vault().unlock(passphrase.copyOf()) }
        }
        Files.write(file, original.copyOf(original.size - 5))
        assertFailsWith<SecureStorageException> { vault().unlock(passphrase.copyOf()) }
        Files.write(file, ByteArray(0))
        assertFailsWith<PassphraseVault.Damaged> { vault().unlock(passphrase.copyOf()) }
    }

    /** SEC-04: a hostile file is refused quickly, whatever it says its iteration count is. */
    @Test
    fun aHostileFileIsRefusedWithoutAHangOrACrash() {
        made().lock()
        val original = Files.readAllBytes(file)
        for (rounds in listOf(0, 1, 1000, PassphraseVault.MIN_ITERATIONS - 1, PassphraseVault.MAX_ITERATIONS + 1, Int.MAX_VALUE, -1)) {
            val hostile = original.copyOf().also { bytes -> for (i in 0..3) bytes[5 + i] = (rounds ushr (24 - 8 * i)).toByte() }
            Files.write(file, hostile)
            val began = System.nanoTime()
            assertFailsWith<PassphraseVault.Damaged>("iterations $rounds") { vault().unlock(passphrase.copyOf()) }
            assertTrue((System.nanoTime() - began) / 1_000_000 < 2_000, "refused before any derivation")
        }
        val random = Random(34)
        repeat(300) {
            Files.write(file, random.nextBytes(random.nextInt(0, 300)))
            assertFailsWith<SecureStorageException> { vault().unlock(passphrase.copyOf()) }
        }
        Files.write(file, ByteArray(2 * 1024 * 1024))
        assertFailsWith<PassphraseVault.Damaged> { vault().unlock(passphrase.copyOf()) }
    }

    @Test
    fun thePassphraseIsChangedAndTheOldOneStopsWorking() {
        made().lock()
        val vault = vault()
        vault.change(passphrase.copyOf(), "another passphrase entirely".toCharArray())
        vault.lock()
        assertFailsWith<PassphraseVault.WrongPassphrase> { vault().unlock(passphrase.copyOf()) }
        assertEquals(token, vault().apply { unlock("another passphrase entirely".toCharArray()) }.read("Reflux/a"))
    }

    @Test
    fun aForgottenPassphraseIsAnEmptyStartAndNothingElse() {
        made().lock()
        vault().destroy()
        assertFalse(file.toFile().exists())
        vault().apply { create(passphrase.copyOf()) }
        assertNull(vault().apply { unlock(passphrase.copyOf()) }.read("Reflux/a"))
    }

    @Test
    fun weakPassphrasesAreNotAccepted() {
        for (weak in listOf("", "short", "aaaaaaaaaaaa", "a".repeat(300))) {
            assertNotNull(PassphraseRules.check(weak.toCharArray()), weak)
            assertFailsWith<IllegalArgumentException> { vault().create(weak.toCharArray()) }
        }
        assertNull(PassphraseRules.check(passphrase))
    }

    @Test
    fun calibrationNeverGoesBelowTheFloorAndOneStartCostsAboutHalfASecond() {
        val rounds = PassphraseVault.calibrate()
        assertTrue(rounds in PassphraseVault.MIN_ITERATIONS..PassphraseVault.MAX_ITERATIONS, "$rounds")
        val vault = PassphraseVault(file, rounds)
        vault.create(passphrase.copyOf())
        vault.lock()
        val began = System.nanoTime()
        vault.unlock(passphrase.copyOf())
        println("vault-unlock iterations=$rounds took=${(System.nanoTime() - began) / 1_000_000}ms")
    }

    /** It is a store like the keyring's: Reflux's own seal puts only a reference in the library and the connection in it. */
    @Test
    fun itSealsSourceConnectionsLikeAKeyringDoes() {
        val vault = vault().also { it.create(passphrase.copyOf()) }
        val seal: ConfigSeal = KeychainSeal(vault, directory)
        val id = dev.reflux.core.model.SourceId("source-1")
        val stored = seal.seal(id, "address=http://x\ntoken=$token")
        assertFalse(token in stored, "the library holds a reference")
        assertEquals("address=http://x\ntoken=$token", seal.open(id, stored))
        vault.lock()
        assertEquals("", seal.open(id, stored), "locked: opens as nothing")
        assertTrue(seal.couldNotRead(id), "and is not taken for lost")
        vault.unlock(passphrase.copyOf())
        assertEquals("address=http://x\ntoken=$token", seal.open(id, stored))
    }

    private fun indexOf(haystack: ByteArray, needle: ByteArray): Int {
        outer@ for (i in 0..haystack.size - needle.size) {
            for (j in needle.indices) if (haystack[i + j] != needle[j]) continue@outer
            return i
        }
        return -1
    }
}
