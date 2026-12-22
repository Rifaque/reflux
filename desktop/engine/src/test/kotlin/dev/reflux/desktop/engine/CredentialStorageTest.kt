package dev.reflux.desktop.engine

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpResult
import dev.reflux.library.ConfigSeal
import dev.reflux.sources.jellyfin.JellyfinCredentials
import dev.reflux.sources.jellyfin.JellyfinSource
import org.junit.Assume.assumeTrue
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** A credential store in memory, which can be told to refuse. */
private class MemoryStore : SecretStore {
    val entries = HashMap<String, String>()
    var refuse = false

    /** A keyring that is locked, or does not answer, when read. */
    var unreadable = false
    override fun write(name: String, secret: String) {
        check(!refuse) { "refused" }
        entries[name] = secret
    }
    override fun read(name: String): String? {
        check(!unreadable) { "secret-tool lookup failed (-1): timed out" }
        return entries[name]
    }
    override fun delete(name: String) {
        entries.remove(name)
    }
}

/** Where desktop source connections are kept: the system's credential store, with only a reference in the database. */
class CredentialStorageTest {
    private val data: Path = Files.createTempDirectory("reflux-credentials").also { it.toFile().deleteOnExit() }
    private val credentials = JellyfinCredentials("http://jf.local:8096", "srv1", "u1", "secret-token", "dev1", "alex")

    /** As an earlier version left it: the connection written into the library database as it is. */
    private fun plaintextLibrary(): Path {
        DesktopEnvironment(data, sealFor = { _, _ -> ConfigSeal.None }).apply {
            library.addSource(JellyfinSource(credentials, HttpFetcher { HttpResult(503, ByteArray(0)) }, "RS-X1"), credentials.encode())
        }
        return data
    }

    private fun stored(environment: DesktopEnvironment) = environment.library.sources().single { it.type == JellyfinSource.TYPE }

    @Test
    fun aConnectionStoredInTheOpenIsMovedToTheCredentialStoreAtStart() {
        plaintextLibrary()
        val store = MemoryStore()
        val environment = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        val record = stored(environment)
        assertTrue(record.config.startsWith("keychain:v1:"), "the database now holds a reference")
        assertFalse("secret-token" in record.config)
        assertEquals(credentials.encode(), store.entries.values.single(), "and the store holds the connection, unchanged")
        // The source still works: it is recreated from the store, and still says where it is and who is signed in.
        assertNotNull(environment.source(record.id), "the adapter is recreated through the seal")
        assertEquals("alex", environment.connections.describe(record)?.request?.username)
        // A second start finds nothing left to move.
        DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        assertEquals(1, store.entries.size)
    }

    @Test
    fun aStoreThatRefusesLeavesTheWorkingConnectionAsItWas() {
        plaintextLibrary()
        val store = MemoryStore().apply { refuse = true }
        val environment = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        assertEquals(credentials.encode(), stored(environment).config, "never thrown away")
        assertNotNull(environment.source(stored(environment).id))
        assertTrue(Files.readString(data.resolve("reflux.log")).contains("could not be moved to secure storage"))
        assertFalse(Files.readString(data.resolve("reflux.log")).contains("secret-token"), "and the log does not repeat it")
    }

    @Test
    fun removingASourceRemovesItsEntry() = kotlinx.coroutines.runBlocking {
        plaintextLibrary()
        val store = MemoryStore()
        val environment = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        val id = stored(environment).id
        // jf.local is no server here: the removal does not wait for one, and does not claim the session ended.
        val signOut = environment.removeSource(id)
        assertTrue(store.entries.isEmpty())
        assertNull(environment.library.source(id))
        assertEquals(dev.reflux.library.SignOut.UNCONFIRMED, signOut.await())
        assertFalse(Files.readString(data.resolve("reflux.log")).contains("secret-token"), "the log does not carry the token")
    }

    @Test
    fun anEntryTheStoreLostOpensAsNothingAndTheSourceWaitsForASignIn() {
        plaintextLibrary()
        val store = MemoryStore()
        DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        store.entries.clear()
        val environment = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        assertNull(environment.source(stored(environment).id), "no adapter without its connection")
        assertEquals(1, environment.library.sources().count { it.type == JellyfinSource.TYPE }, "but the source and its library stay")
    }

    @Test
    fun twoLibrariesOnOneAccountNeverShareAnEntry() {
        val store = MemoryStore()
        val id = dev.reflux.core.model.SourceId("same")
        KeychainSeal(store, data.resolve("one")).seal(id, "a")
        KeychainSeal(store, data.resolve("two")).seal(id, "b")
        assertEquals(2, store.entries.size)
    }

    @Test
    fun theSecretServiceGetsSecretsOnItsInputNeverInItsArguments() {
        val calls = mutableListOf<Pair<List<String>, String?>>()
        val runner = CommandRunner { command, input ->
            calls += command to input
            when (command[1]) {
                "lookup" -> if (calls.any { it.first[1] == "store" }) CommandRunner.Result(0, "the-connection", "") else CommandRunner.Result(1, "", "")
                else -> CommandRunner.Result(0, "", "")
            }
        }
        val store = SecretServiceStore(runner)
        assertTrue(store.available())
        assertNull(store.read("entry"))
        store.write("entry", "the-connection")
        assertTrue(calls.none { (command, _) -> command.any { "the-connection" in it } })
        // On its input, as one line (B-171): what the keyring keeps is decoded back to exactly what was given.
        val input = calls.single { it.first[1] == "store" }.second!!
        assertTrue(input.startsWith("reflux-b64:v1:") && '\n' !in input, input)
        assertEquals("the-connection", store.read("entry"), "an entry written before encoding is read as it is")
        // No keyring running in the session: not available, and the desktop says so instead of pretending.
        assertFalse(SecretServiceStore({ _, _ -> CommandRunner.Result(1, "", "Cannot autolaunch D-Bus without X11") }).available())
        assertFalse(SecretServiceStore({ _, _ -> throw java.io.IOException("secret-tool: not found") }).available())
    }

    @Test
    fun theWindowsCredentialManagerKeepsAndLetsGo() {
        assumeTrue("Windows only", System.getProperty("os.name").startsWith("Windows"))
        val store = WindowsCredentials()
        val name = "Reflux/test/${UUID.randomUUID()}"
        try {
            assertNull(store.read(name))
            store.write(name, "server=x\ntoken=t0k ü")
            assertEquals("server=x\ntoken=t0k ü", store.read(name))
            store.write(name, "token=changed")
            assertEquals("token=changed", store.read(name))
        } finally {
            store.delete(name)
        }
        assertNull(store.read(name))
        store.delete(name) // deleting what is not there is fine
    }

    // A-09: a Linux desktop without a Secret Service ---------------------------------------------------------------------------

    @Test
    fun withoutASecretServiceLinuxKeepsNewSignInsForTheSessionOnly() {
        val reports = mutableListOf<String>()
        val seal = DesktopSecrets.seal(data, os = "Linux", report = { reports += it }, secretService = { false })
        assertTrue(seal is SessionSeal, "no plaintext seal on Linux any more")
        assertFalse(seal.keepsAcrossRestarts)
        assertTrue(reports.single().contains("kept until Reflux closes"), "the diagnostics say what happens, once: $reports")
        assertFalse(reports.single().contains("secret-token"))

        val environment = DesktopEnvironment(data, sealFor = { _, _ -> seal })
        assertFalse(environment.connections.keepsSignIns, "the connect screen is told")
        // As the connect flow stores a new connection: through the seal, the database given what the seal returns.
        val source = JellyfinSource(credentials, HttpFetcher { HttpResult(503, ByteArray(0)) }, "RS-X1")
        environment.library.addSource(source, seal.seal(source.descriptor.id, credentials.encode()))
        val record = stored(environment)
        assertTrue(record.config.startsWith("session:v1:"), "the database holds a reference: ${record.config}")
        assertFalse("secret-token" in record.config)
        assertFalse(Files.readAllBytes(data.resolve("library.db")).toString(Charsets.ISO_8859_1).contains("secret-token"), "nothing of the token in the database file")
        assertEquals(credentials.encode(), environment.connections.open(record), "it works for this session")

        // After a restart the session's connection is gone: the source asks to be signed in to again, and nothing is thrown.
        val restarted = DesktopEnvironment(data, sealFor = { _, _ -> SessionSeal() })
        assertEquals("", restarted.connections.open(stored(restarted)))
        assertNull(restarted.source(stored(restarted).id), "not connected until signed in again")
        assertTrue(stored(restarted).config.startsWith("session:v1:"), "and its record is kept")
    }

    @Test
    fun theDiagnosticsSayWhetherSecretToolOrTheKeyringIsMissing() {
        // Ubuntu's desktop runs GNOME Keyring without installing secret-tool (found in the QA VM, 2026-12-04): what to install
        // differs, so the log says which.
        val withoutTool = mutableListOf<String>()
        assertTrue(DesktopSecrets.seal(data, os = "Linux", report = { withoutTool += it }, secretService = { false }, secretTool = { false }) is SessionSeal)
        assertTrue(withoutTool.single().contains("libsecret-tools"), "$withoutTool")
        val withoutKeyring = mutableListOf<String>()
        assertTrue(DesktopSecrets.seal(data, os = "Linux", report = { withoutKeyring += it }, secretService = { false }, secretTool = { true }) is SessionSeal)
        assertTrue(withoutKeyring.single().contains("no Secret Service"), "$withoutKeyring")
        assertFalse(withoutKeyring.single().contains("libsecret-tools"))
    }

    @Test
    fun aMissingSecretToolIsToldApartFromOneThatRuns() {
        val missing = SecretServiceStore({ _, _ -> throw java.io.IOException("Cannot run program \"secret-tool\"") })
        assertFalse(missing.installed())
        assertFalse(missing.available())
        val present = SecretServiceStore({ _, _ -> CommandRunner.Result(2, "", "usage: secret-tool ...") })
        assertTrue(present.installed())
    }

    @Test
    fun withoutASecretServiceAConnectionStoredByAnEarlierVersionIsLeftAsItWasAndWorks() {
        plaintextLibrary()
        val before = Files.readAllBytes(data.resolve("library.db"))
        val environment = DesktopEnvironment(data, sealFor = { _, _ -> SessionSeal() })
        val record = stored(environment)
        assertEquals(credentials.encode(), record.config, "not moved, rewritten or deleted")
        assertNotNull(environment.source(record.id), "and still connected")
        assertEquals(credentials.encode(), environment.connections.open(record))
        assertTrue(before.isNotEmpty())
    }

    @Test
    fun whenASecretServiceAnswersAgainNewSignInsAreStoredSecurelyAndAnOldSessionsReferenceIsNotMoved() {
        val sessionSeal = SessionSeal()
        val first = DesktopEnvironment(data, sealFor = { _, _ -> sessionSeal })
        val source = JellyfinSource(credentials, HttpFetcher { HttpResult(503, ByteArray(0)) }, "RS-X1")
        first.library.addSource(source, sessionSeal.seal(source.descriptor.id, credentials.encode()))
        val id = source.descriptor.id

        val store = MemoryStore()
        val reports = mutableListOf<String>()
        val seal = DesktopSecrets.seal(data, os = "Linux", report = { reports += it }, secretService = { true })
        assertTrue(seal is KeychainSeal)
        assertTrue(reports.isEmpty())
        val environment = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        assertTrue(environment.connections.keepsSignIns)
        assertTrue(store.entries.isEmpty(), "a session's reference is not a secret, and is not moved into the store")
        assertEquals("", environment.connections.open(stored(environment)), "signed in to again")
        // Signed in to again, the connection goes to the store and the database gets a reference, as on any desktop with one.
        val reference = KeychainSeal(store, data).seal(id, credentials.encode())
        assertTrue(reference.startsWith("keychain:v1:"))
        assertEquals(credentials.encode(), store.entries.values.single())
    }

    @Test
    fun aSessionSealLetsGoOfARemovedSourcesConnection() {
        val seal = SessionSeal()
        val id = dev.reflux.core.model.SourceId("s1")
        val reference = seal.seal(id, "connection")
        assertEquals("connection", seal.open(id, reference))
        seal.forget(id)
        assertEquals("", seal.open(id, reference))
        assertEquals("plain", seal.open(id, "plain"), "what is not a reference is what an earlier version stored, as it is")
    }

    @Test
    fun thePinKeyIsNotKeptForTheSessionOnly() {
        // A key lost at every restart would stop every PIN matching: without a store it is kept as before (PRIVACY.md).
        assertSame(ConfigSeal.None, DesktopSecrets.forPinKey(SessionSeal()))
        val keychain = KeychainSeal(MemoryStore(), data)
        assertSame(keychain, DesktopSecrets.forPinKey(keychain))
        val first = DesktopEnvironment(data, sealFor = { _, _ -> SessionSeal() })
        val mac = first.pinKey.mac(byteArrayOf(1, 2, 3))
        val again = DesktopEnvironment(data, sealFor = { _, _ -> SessionSeal() })
        assertTrue(mac.contentEquals(again.pinKey.mac(byteArrayOf(1, 2, 3))), "the same key after a restart")
    }

    @Test
    fun windowsAndOtherSystemsAreUnchanged() {
        assertTrue(DesktopSecrets.seal(data, os = "Windows 11") is KeychainSeal)
        assertSame(ConfigSeal.None, DesktopSecrets.seal(data, os = "Mac OS X"))
    }

    // B-171: a connection the keyring did not keep whole ----------------------------------------------------------------------

    @Test
    fun aConnectionTheKeyringKeptOnlyTheFirstLineOfAsksToBeSignedInToAgain() {
        plaintextLibrary()
        val store = MemoryStore()
        DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        // What an unencrypted GNOME Keyring gave back of a connection stored by 1.0.0-rc.1: its server address only.
        val name = store.entries.keys.single()
        store.entries[name] = credentials.encode().lines().first()
        val environment = DesktopEnvironment(data, sealFor = { directory, report -> KeychainSeal(store, directory, report) })
        val record = stored(environment)
        assertTrue(record.signInRequired, "it says Sign in again, instead of only not connecting")
        assertNull(environment.source(record.id))
        assertTrue(record.config.startsWith("keychain:v1:"), "the source and its reference are kept")
        val log = Files.readString(data.resolve("reflux.log"))
        assertTrue(log.contains("asks to be signed in to again"), log)
        assertFalse(log.contains("secret-token"))
    }

    @Test
    fun aKeyringThatCannotBeReadAtStartIsNotTakenForLostSignIns() {
        plaintextLibrary()
        val store = MemoryStore()
        DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        store.unreadable = true
        val locked = DesktopEnvironment(data, sealFor = { directory, report -> KeychainSeal(store, directory, report) })
        assertFalse(stored(locked).signInRequired, "not lost: it is there once the keyring answers")
        assertTrue(Files.readString(data.resolve("reflux.log")).contains("The keyring could not be read"))
        store.unreadable = false
        val unlocked = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        assertNotNull(unlocked.source(stored(unlocked).id), "and connects when it answers again")
    }

    @Test
    fun thePinKeyIsNeverReplacedWhileTheKeyringCannotBeRead() {
        val store = MemoryStore()
        val first = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        val mac = first.pinKey.mac(byteArrayOf(1, 2, 3))
        val kept = store.entries.toMap()
        store.unreadable = true
        val locked = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        kotlin.test.assertFailsWith<IllegalStateException> { locked.pinKey.mac(byteArrayOf(1, 2, 3)) }
        assertEquals(kept, store.entries, "the key is not replaced, so no PIN stops matching")
        store.unreadable = false
        val again = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        assertTrue(mac.contentEquals(again.pinKey.mac(byteArrayOf(1, 2, 3))))
    }
}
