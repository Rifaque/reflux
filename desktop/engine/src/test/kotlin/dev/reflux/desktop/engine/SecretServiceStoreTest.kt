package dev.reflux.desktop.engine

import dev.reflux.core.model.SourceId
import dev.reflux.sources.jellyfin.JellyfinCredentials
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * `secret-tool` in front of a keyring, by its command protocol. [firstLineOnly] is GNOME Keyring's unencrypted keyring
 * (B-171): its file holds each secret as one `secret=` line, so a value with several lines comes back as its first.
 * Reproduced on Ubuntu 24.04 and 26.04, Debian 13, Fedora 45 and Arch with GNOME Keyring 46.1 to 51.1.
 */
private class FakeKeyring(var firstLineOnly: Boolean = false) : CommandRunner {
    val items = HashMap<String, String>()
    val calls = mutableListOf<Pair<List<String>, String?>>()

    /** What a store does instead of keeping what it was given, when set. */
    var change: ((String) -> String)? = null

    /** Locked the way Fedora's oo7 is: entries are hidden without a word, and only the keyring's own property says why. */
    var locked = false

    /** Whether it says nothing of what is locked, as oo7 does; GNOME Keyring tells which entries are. */
    var hidesLocked = false

    /** What a command answers instead, when set: a keyring that is locked, not set up, or not answering. */
    var failing: ((List<String>) -> CommandRunner.Result?)? = null

    override fun run(command: List<String>, input: String?): CommandRunner.Result {
        calls += command to input
        failing?.invoke(command)?.let { return it }
        if (command[0] == "busctl") return when {
            "SearchItems" in command -> {
                val entry = command.indexOf("entry").takeIf { it >= 0 }?.let { command[it + 1] }
                val found = if (hidesLocked && locked) 0 else items.keys.count { entry == null || it == entry }
                val paths = (1..found).joinToString("") { " \"/org/freedesktop/secrets/collection/Default_5fkeyring/$it\"" }
                CommandRunner.Result(0, if (locked) "aoao 0 $found$paths\n" else "aoao $found$paths 0\n", "")
            }
            "status" in command -> CommandRunner.Result(0, if (hidesLocked) "PID=1\nComm=oo7-daemon\n" else "PID=1\nComm=gnome-keyring-d\nCommandLine=/usr/bin/gnome-keyring-daemon\n", "")
            else -> CommandRunner.Result(0, "b $locked\n", "")
        }
        if (locked) return CommandRunner.Result(1, "", "")
        val name = command.last()
        return when (command[1]) {
            "store" -> {
                val kept = change?.invoke(input!!) ?: input!!
                items[name] = if (firstLineOnly) kept.substringBefore('\n') else kept
                CommandRunner.Result(0, "", "")
            }
            "lookup" -> items[name]?.let { CommandRunner.Result(0, it, "") } ?: CommandRunner.Result(1, "", "")
            "clear" -> {
                items.remove(name)
                CommandRunner.Result(0, "", "")
            }
            else -> CommandRunner.Result(2, "", "usage")
        }
    }
}

/** How the Linux store keeps a connection whole, and what it does when the keyring does not (B-171, B-172). */
class SecretServiceStoreTest {
    private val data = Files.createTempDirectory("reflux-secret-service").also { it.toFile().deleteOnExit() }

    /** Synthetic connections of every shape Reflux keeps: none is a real credential. */
    private val connections = mapOf(
        "jellyfin" to JellyfinCredentials("http://jf.example.invalid:8096", "srv1", "user-1", "SYNTHETIC-TOKEN-0001", "device-1", "alex").encode(),
        "plex" to "server=https://plex.example.invalid:32400\nmachine=m1\ntoken=SYNTHETIC-PLEX\ndevice=d1\naccount=alex\nidentity=i1",
        "smb" to "host=nas.example.invalid\nshare=Movies\npath=\nport=445\nuser=alex\npassword=SYNTHETIC pass=word \"quoted\" \\back",
        "webdav" to "url=https://dav.example.invalid/films\nuser=alex\npassword=SYNTHETIC",
        "json" to "{\n  \"server\": \"https://example.invalid\",\n  \"token\": \"SYNTHETIC_TOKEN_LINE_1\\nSYNTHETIC_TOKEN_LINE_2\",\n  \"username\": \"synthetic-user\"\n}",
        "unicode" to "name=naïve 日本語 🎬\nx=ü",
        "tabs" to "a\tb\tc\nd",
        "crlf" to "a=1\r\nb=2\r\n",
        "trailing newline" to "single\n",
        "leading newline" to "\nsecond-line-only",
        "empty" to "",
        "long" to "token=" + "x".repeat(4000),
    )

    @Test
    fun everyConnectionComesBackWholeFromAKeyringThatKeepsOneLine() {
        val keyring = FakeKeyring(firstLineOnly = true)
        connections.forEach { (shape, config) ->
            val id = SourceId("source-$shape")
            val reference = KeychainSeal(SecretServiceStore(keyring), data).seal(id, config)
            // A new seal, as after a restart: only what the keyring holds is read.
            assertEquals(config, KeychainSeal(SecretServiceStore(keyring), data).open(id, reference), shape)
        }
        assertTrue(keyring.items.values.all { '\n' !in it && it.startsWith("reflux-b64:v1:") }, "every value is kept as one line")
    }

    @Test
    fun beforeTheFixTheSameKeyringLostTheToken() {
        // What the defect was, by the same fake: the connection as it is, kept by its first line.
        val keyring = FakeKeyring(firstLineOnly = true)
        val config = connections.getValue("jellyfin")
        keyring.run(listOf("secret-tool", "store", "--label=old", "application", "reflux", "entry", "old"), config)
        val back = keyring.run(listOf("secret-tool", "lookup", "application", "reflux", "entry", "old"), null).output
        assertEquals("server=http://jf.example.invalid:8096", back)
        assertNull(JellyfinCredentials.decode(back), "a Jellyfin connection without its token cannot be used")
    }

    @Test
    fun anEntryWrittenBeforeEncodingIsReadAsItIs() {
        val keyring = FakeKeyring()
        keyring.items["legacy"] = connections.getValue("plex")
        assertEquals(connections.getValue("plex"), SecretServiceStore(keyring).read("legacy"))
    }

    @Test
    fun aDamagedEncodedEntryIsNeverTakenForAConnection() {
        val keyring = FakeKeyring()
        keyring.items["broken"] = "reflux-b64:v1:not base64!"
        keyring.items["not text"] = "reflux-b64:v1:" + java.util.Base64.getEncoder().encodeToString(byteArrayOf(0xC3.toByte(), 0x28))
        assertFailsWith<DamagedSecretException> { SecretServiceStore(keyring).read("broken") }
        assertFailsWith<DamagedSecretException> { SecretServiceStore(keyring).read("not text") }
    }

    @Test
    fun aStoreThatChangesTheSecretFailsTheSignInAndPutsBackWhatWasThere() {
        val keyring = FakeKeyring()
        val store = SecretServiceStore(keyring)
        store.write("entry", "token=FIRST")
        val before = keyring.items.getValue("entry")
        var changed = 0
        keyring.change = { value -> if (changed++ == 0) value.dropLast(4) else value } // the new secret, not what is put back
        val failure = assertFailsWith<SecureStorageException> { store.write("entry", "token=SECOND-SYNTHETIC") }
        assertFalse("SECOND" in failure.message.orEmpty() || "FIRST" in failure.message.orEmpty(), "never the secret: ${failure.message}")
        assertEquals(before, keyring.items["entry"], "the connection that was there is put back")
        assertEquals("token=FIRST", store.read("entry"))
    }

    @Test
    fun aNewEntryThatWasNotKeptWholeIsNotLeftBehind() {
        val keyring = FakeKeyring().apply { change = { "damaged" } }
        assertFailsWith<SecureStorageException> { SecretServiceStore(keyring).write("entry", "token=SYNTHETIC") }
        assertTrue(keyring.items.isEmpty())
    }

    @Test
    fun whatCouldNotBeReadBeforeAFailedWriteIsLeftAlone() {
        // A locked keyring that would not answer the first lookup may still hold a good connection: it is not removed.
        val keyring = FakeKeyring()
        keyring.items["entry"] = "reflux-b64:v1:" + java.util.Base64.getEncoder().encodeToString("token=GOOD".toByteArray())
        val good = keyring.items.getValue("entry")
        var lookups = 0
        keyring.failing = { command -> if (command[1] == "lookup" && lookups++ == 0) CommandRunner.Result(1, "", "Cannot unlock") else null }
        keyring.change = { "damaged" }
        assertFailsWith<SecureStorageException> { SecretServiceStore(keyring).write("entry", "token=NEW") }
        assertTrue(keyring.calls.none { it.first[1] == "clear" }, "nothing removed")
        assertTrue(keyring.items["entry"] == "damaged" || keyring.items["entry"] == good)
    }

    @Test
    fun aKeyringThatIsNotSetUpOrNotAnsweredFailsTheWriteWithWhatItSaid() {
        val keyring = FakeKeyring()
        keyring.failing = { command ->
            if (command[1] == "store") CommandRunner.Result(1, "", "secret-tool: CLI prompter failed: org.freedesktop.DBus.Error.NameHasNoOwner") else null
        }
        val noPrompter = assertFailsWith<SecureStorageException> { SecretServiceStore(keyring).write("entry", "token=SYNTHETIC") }
        assertTrue("NameHasNoOwner" in noPrompter.message.orEmpty())
        keyring.failing = { command -> if (command[1] == "store") CommandRunner.Result(ProcessRunner.TIMED_OUT, "", "timed out") else null }
        val unanswered = assertFailsWith<SecureStorageException> { SecretServiceStore(keyring).write("entry", "token=SYNTHETIC") }
        assertTrue("timed out" in unanswered.message.orEmpty())
        assertFalse("SYNTHETIC" in noPrompter.message.orEmpty() + unanswered.message.orEmpty())
    }

    @Test
    fun storingWaitsLongEnoughForTheKeyringToAskForItsPassword() {
        // B-172: GNOME Keyring asks for a new keyring's password while `secret-tool store` waits; 10 s was not enough to answer.
        assertEquals(STORE_DEADLINE_MS, deadline(listOf("secret-tool", "store", "--label=x", "application", "reflux")))
        assertTrue(STORE_DEADLINE_MS >= 60_000)
        assertEquals(STORE_DEADLINE_MS, deadline(listOf("secret-tool", "lookup", "application", "reflux")), "unlocking")
        assertEquals(ProcessRunner.DEADLINE_MS, deadline(listOf("secret-tool", "lookup", "application", "reflux", "entry", "x")))
        assertEquals(ProcessRunner.DEADLINE_MS, deadline(listOf("secret-tool", "clear", "application", "reflux")))
    }

    @Test
    fun aSandboxesQuestionIsLeftToBeAnsweredAndAskedAgainOnlyOnRequest() {
        // B-268: given up while the desktop asks for the keyring's password, GNOME Keyring serves a Flatpak nothing more that session.
        assertTrue(leftOpen(listOf("secret-tool", "lookup", "application", "reflux"), flatpak = true))
        assertFalse(leftOpen(listOf("secret-tool", "lookup", "application", "reflux"), flatpak = false))
        assertFalse(leftOpen(listOf("secret-tool", "store", "--label=x"), flatpak = true))

        var open = false
        var refuses = false
        val asked = mutableListOf<String>()
        val portal = object : CommandRunner {
            override var refused = false
            override fun run(command: List<String>, input: String?): CommandRunner.Result {
                if (command.first() != "secret-tool") return CommandRunner.Result(1, "", "no such name in a sandbox")
                asked += command[1]
                open = true
                return CommandRunner.Result(ProcessRunner.TIMED_OUT, "", "timed out")
            }
            override fun waiting(upToMs: Long): Boolean {
                if (open && upToMs > 0) { open = false; refused = refuses }
                return open
            }
        }
        val store = SecretServiceStore(portal)
        assertTrue(store.available(), "a question on the screen is a keyring that answers")
        assertTrue(store.locked())
        assertFailsWith<SecureStorageException> { store.read("entry") }
        assertEquals(1, asked.size, "one question, and nothing more is asked for while it is open: $asked")

        refuses = true
        assertFalse(store.askToUnlock(), "refused")
        assertTrue(store.locked())
        assertFailsWith<SecureStorageException> { store.read("entry") }
        assertEquals(1, asked.size, "a refusal is not answered with the question again: $asked")

        refuses = false
        assertTrue(store.askToUnlock(), "asked again by the person, and answered")
        assertEquals(2, asked.size)
        assertFalse(store.locked())
    }

    @Test
    fun aCommandLeftOpenRunsOnToItsAnswer() {
        val java = java.nio.file.Path.of(System.getProperty("java.home"), "bin", "java").toString()
        val runner = ProcessRunner(leaveOpen = { true }) { 1 }
        assertEquals(ProcessRunner.TIMED_OUT, runner.run(listOf(java, "-version"), null).exitCode)
        assertFalse(runner.waiting(60_000), "it ended by itself")
        assertFalse(runner.refused)
        runner.run(listOf(java, "-no-such-option"), null)
        assertFalse(runner.waiting(60_000))
        assertTrue(runner.refused, "it ended with an error")
        runner.run(listOf(java, "-version"), null)
        assertFalse(runner.waiting(60_000))
        assertFalse(runner.refused)
    }

    @Test
    fun removingWhatIsNotThereIsFineAndAKeyringThatCannotBeAskedIsAFailure() {
        val keyring = FakeKeyring()
        SecretServiceStore(keyring).delete("nothing")
        keyring.failing = { CommandRunner.Result(1, "", "Cannot autolaunch D-Bus") }
        assertFailsWith<SecureStorageException> { SecretServiceStore(keyring).delete("entry") }
    }

    @Test
    fun aLockedKeyringThatHidesItsEntriesIsNotTakenForALostSignIn() {
        // Fedora 45 (oo7 0.7.3) after an automatic login: a lookup says only "nothing there" (exit 1, no message).
        val keyring = FakeKeyring()
        val reports = mutableListOf<String>()
        val store = SecretServiceStore(keyring)
        val seal = KeychainSeal(store, data) { reports += it }
        val id = SourceId("s1")
        val reference = seal.seal(id, connections.getValue("jellyfin"))

        keyring.locked = true
        assertEquals("", seal.open(id, reference))
        assertTrue(seal.couldNotRead(id), "$reports")
        assertTrue("the keyring is locked" in reports.single())
        assertFailsWith<SecureStorageException> { store.delete(seal.name(id)) }
        assertTrue(store.available(), "a locked keyring is still the store to use, never a reason for another")

        keyring.locked = false
        assertEquals(connections.getValue("jellyfin"), seal.open(id, reference))
        assertFalse(seal.couldNotRead(id))
    }

    /** B-264, B-265: a lookup of a locked entry has the desktop ask for a password. Reading never causes that; asking is a step of its own. */
    @Test
    fun aLockedKeyringIsNotLookedIntoAndIsAskedForOnlyOnRequest() {
        val keyring = FakeKeyring()
        val id = SourceId("s1")
        val reference = KeychainSeal(SecretServiceStore(keyring), data).seal(id, connections.getValue("jellyfin"))
        val seal = KeychainSeal(SecretServiceStore(keyring), data)

        keyring.locked = true
        keyring.calls.clear()
        assertEquals("", seal.open(id, reference))
        assertTrue(seal.couldNotRead(id), "locked, not lost")
        assertTrue(keyring.calls.none { (command, _) -> command[0] == "secret-tool" }, "${keyring.calls.map { it.first }}")
        // B-269: reading a property of GNOME Keyring's can end it.
        assertTrue(keyring.calls.none { (command, _) -> "get-property" in command }, "${keyring.calls.map { it.first }}")

        assertFalse(seal.askToUnlock(), "asked, and not answered")
        assertEquals(1, keyring.calls.count { (command, _) -> command[0] == "secret-tool" }, "one question")
        keyring.failing = { command -> if (command.getOrNull(1) == "lookup" && "entry" !in command) { keyring.locked = false; null } else null }
        assertTrue(seal.askToUnlock(), "asked, and answered")
        assertEquals(connections.getValue("jellyfin"), seal.open(id, reference))
    }

    @Test
    fun anEntryThatIsNotThereIsMissingAndAStoreThatHidesWhatIsLockedIsAsked() {
        val keyring = FakeKeyring()
        val store = SecretServiceStore(keyring)
        store.write("there", "a")
        assertFalse(store.locked())
        assertNull(store.read("nothing"))
        assertTrue(keyring.calls.none { (command, _) -> "get-property" in command }, "GNOME Keyring has said it all")

        keyring.hidesLocked = true
        assertNull(store.read("nothing"), "open: missing")
        keyring.locked = true
        assertTrue(store.locked())
        assertFailsWith<SecureStorageException> { store.read("there") }
    }

    @Test
    fun aSearchThatFailsAtRandomIsAskedAgainAndNeverTakenForAnOpenKeyring() {
        val keyring = FakeKeyring()
        val store = SecretServiceStore(keyring, data, pause = {})
        store.write("there", "a")
        keyring.locked = true
        // GNOME Keyring 50, one time in ten (B-269).
        var failures = 3
        keyring.failing = { command ->
            CommandRunner.Result(1, "", "Call failed: Method SearchItems is not implemented on interface org.freedesktop.Secret.Service\n")
                .takeIf { "SearchItems" in command && failures-- > 0 }
        }
        keyring.calls.clear()
        assertFailsWith<SecureStorageException> { store.read("there") }
        assertTrue(keyring.calls.none { (command, _) -> command[0] == "secret-tool" }, "nothing that has the desktop ask: ${keyring.calls}")
        assertEquals(4, keyring.calls.size)
    }

    @Test
    fun aKeyringWithoutAPasswordIsLookedIntoThoughItSaysItIsLocked() {
        val keyring = FakeKeyring()
        val keyrings = Files.createDirectories(data.resolve("keyrings"))
        val store = SecretServiceStore(keyring, keyrings, pause = {})
        store.write("there", "a")
        keyring.locked = true
        // As after a login: locked until it is first looked into, which asks nobody anything.
        keyring.failing = { command ->
            if ("lookup" in command) keyring.locked = false
            null
        }
        Files.writeString(keyrings.resolve("Default_keyring.keyring"), "GnomeKeyring\n\r\u0000\n")
        assertTrue(store.locked(), "one with a password is asked for")
        Files.writeString(keyrings.resolve("Default_keyring.keyring"), "[keyring]\ndisplay-name=Default keyring\n")
        assertFalse(store.locked())
        assertEquals("a", store.read("there"))
    }

    @Test
    fun withoutAWayToAskWhetherItIsLockedAMissingEntryIsMissing() {
        val noBusctl = CommandRunner { command, _ ->
            if (command[0] == "busctl") throw java.io.IOException("busctl: not found") else CommandRunner.Result(1, "", "")
        }
        assertNull(SecretServiceStore(noBusctl).read("nothing"))
    }

    @Test
    fun aKeychainSealTellsALockedKeyringApartFromALostOrDamagedEntry() {
        val keyring = FakeKeyring()
        val reports = mutableListOf<String>()
        val seal = KeychainSeal(SecretServiceStore(keyring), data) { reports += it }
        val id = SourceId("s1")
        val reference = seal.seal(id, connections.getValue("jellyfin"))

        keyring.failing = { CommandRunner.Result(ProcessRunner.TIMED_OUT, "", "timed out") }
        assertEquals("", seal.open(id, reference))
        assertTrue(seal.couldNotRead(id), "locked or not answering: not lost")
        seal.open(id, reference)
        assertEquals(1, reports.size, "said once: $reports")

        keyring.failing = null
        assertEquals(connections.getValue("jellyfin"), seal.open(id, reference))
        assertFalse(seal.couldNotRead(id), "there again once it answers")

        keyring.items.clear()
        assertEquals("", seal.open(id, reference))
        assertFalse(seal.couldNotRead(id), "an entry the keyring no longer has is lost")

        keyring.items[seal.name(id)] = "reflux-b64:v1:%%%"
        assertEquals("", seal.open(id, reference))
        assertFalse(seal.couldNotRead(id), "a damaged entry is lost too")
        assertTrue(reports.none { "SYNTHETIC" in it })
    }
}
