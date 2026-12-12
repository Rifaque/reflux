package dev.reflux.desktop.engine

import dev.reflux.core.model.SourceId
import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpResult
import dev.reflux.sources.jellyfin.JellyfinCredentials
import dev.reflux.sources.jellyfin.JellyfinSource
import org.junit.Assume.assumeTrue
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The real Secret Service through the real `secret-tool`, across a restart (B-171). Run by tools/ci/secret-service-check.sh,
 * which starts a throwaway GNOME Keyring on a private D-Bus session, encrypted and then unencrypted, and runs this twice:
 * phase `store` in one process, then, after the keyring daemon has restarted and read its file again (as at the next login),
 * phase `read` in another. Between them, for the encrypted keyring, phase `locked` runs while it has not been unlocked. Skipped unless REFLUX_SECRET_SERVICE_TEST is set: it writes to the session's keyring.
 *
 * Every value is synthetic.
 */
class SecretServiceLiveTest {
    private val phase = System.getenv("REFLUX_SECRET_SERVICE_TEST")
    private val data: Path by lazy { Path.of(System.getenv("REFLUX_SECRET_SERVICE_DATA")) }

    /** `plain` for an unencrypted keyring, which kept only the first line of a value before the fix. */
    private val unencrypted get() = System.getenv("REFLUX_SECRET_SERVICE_KEYRING") == "plain"

    private val credentials = JellyfinCredentials("http://jf.example.invalid:8096", "srv1", "user-1", "SYNTHETIC-TOKEN-LIVE", "device-1", "alex")

    private val payloads = mapOf(
        "three-lines" to "line1=a\nline2=b\nline3=c",
        "json" to "{\n  \"server\": \"https://example.invalid\",\n  \"token\": \"SYNTHETIC_1\\nSYNTHETIC_2\"\n}",
        "unicode" to "name=naïve 日本語 🎬\nx=ü",
        "quotes" to "a\tb \"q\" \\back\\slash",
        "crlf" to "a=1\r\nb=2",
        "trailing newline" to "single\n",
        "empty" to "",
        "long" to "token=" + "x".repeat(4000),
    )

    private fun seal(report: (String) -> Unit = {}) = KeychainSeal(SecretServiceStore(), data, report)

    @Test
    fun aConnectionIsKeptWholeAcrossARestart() {
        assumeTrue("writes to the session's keyring; run by tools/ci/secret-service-check.sh", phase != null)
        val seal = seal()
        val store = SecretServiceStore()
        when (phase) {
            "store" -> {
                val environment = DesktopEnvironment(data, sealFor = { _, _ -> seal })
                val source = JellyfinSource(credentials, HttpFetcher { HttpResult(503, ByteArray(0)) }, "Live")
                environment.library.addSource(source, seal.seal(source.descriptor.id, credentials.encode()))
                payloads.forEach { (shape, value) -> store.write("reflux-live/$shape", value) }
                // A connection the way 1.0.0-rc.1 stored it, without encoding, and a source that refers to it.
                val legacyCredentials = credentials.copy(serverUrl = "http://jf2.example.invalid:8096", serverId = "srv2")
                val legacySource = JellyfinSource(legacyCredentials, HttpFetcher { HttpResult(503, ByteArray(0)) }, "Legacy")
                val old = ProcessRunner().run(
                    listOf("secret-tool", "store", "--label=Reflux live legacy", "application", "reflux", "entry", seal.name(legacySource.descriptor.id)),
                    legacyCredentials.encode(),
                )
                assertEquals(0, old.exitCode, old.error)
                environment.library.addSource(legacySource, "keychain:v1:${legacySource.descriptor.id.value}")
                Files.writeString(data.resolve("legacy-id"), legacySource.descriptor.id.value)
            }
            "locked" -> {
                // The keyring has a password nobody has given yet, as after an automatic login: not lost, only not connected.
                val environment = DesktopEnvironment(data, sealFor = { _, report -> seal(report) })
                val record = environment.library.sources().single { it.displayName == "Live" }
                assertNull(environment.source(record.id), "nothing to connect with while it is locked")
                assertFalse(record.signInRequired, "and the sign-in is not taken for lost")
            }
            "read" -> {
                val reports = mutableListOf<String>()
                val environment = DesktopEnvironment(data, sealFor = { _, report -> seal { reports += it; report(it) } })
                val record = environment.library.sources().single { it.displayName == "Live" }
                assertEquals(credentials.encode(), environment.connections.open(record), "the whole connection, token included")
                assertNotNull(environment.source(record.id), "and the source connects")
                assertFalse(record.signInRequired)
                payloads.forEach { (shape, value) -> assertEquals(value, store.read("reflux-live/$shape"), shape) }

                val legacyId = SourceId(Files.readString(data.resolve("legacy-id")))
                val old = environment.library.source(legacyId)!!
                if (unencrypted) {
                    assertTrue(old.signInRequired, "an unencrypted keyring kept the old connection's first line: it asks for a sign-in")
                } else {
                    assertFalse(old.signInRequired, "an encrypted keyring kept the old connection whole, and it is read as it is")
                    assertNotNull(environment.source(legacyId))
                }
                assertTrue(reports.none { "SYNTHETIC" in it }, "$reports")
                // Leave the keyring as it was found.
                payloads.keys.forEach { store.delete("reflux-live/$it") }
                environment.connections.remove(record.id)
                store.delete(seal.name(legacyId))
            }
            else -> error("REFLUX_SECRET_SERVICE_TEST is store, locked or read, not $phase")
        }
    }
}
