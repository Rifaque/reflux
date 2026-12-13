package dev.reflux.desktop.engine

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpResult
import dev.reflux.core.source.MediaSource
import dev.reflux.library.ConfigSeal
import dev.reflux.library.SignOut
import dev.reflux.sources.jellyfin.JellyfinCredentials
import dev.reflux.sources.jellyfin.JellyfinSource
import dev.reflux.sources.plex.PlexCredentials
import dev.reflux.sources.plex.PlexSource
import dev.reflux.sources.smb.SmbShareConfig
import dev.reflux.sources.smb.SmbSource
import dev.reflux.sources.webdav.WebDavConfig
import dev.reflux.sources.webdav.WebDavSource
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.isRegularFile
import kotlin.io.path.readBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * SEC-01: for every kind of connection there is, its secret is in no file Reflux writes, whatever happens to the connection, and
 * gone from the credential store when it is removed. A new kind of connection is added to [kinds]; [everyKindIsHere]
 * fails until it is.
 */
class SecretsLeaveNoTraceTest {
    private class Kind(val type: String, val config: String, val source: (DesktopEnvironment) -> MediaSource)

    private val refused = HttpFetcher { HttpResult(503, ByteArray(0)) }

    /** Nothing listens on this port, so every request fails, and is written down. */
    private val nowhere = "http://127.0.0.1:9"

    private val kinds = listOf(
        JellyfinCredentials(nowhere, "srv1", "u1", SECRET, "dev1", "alex").let { Kind(JellyfinSource.TYPE, it.encode()) { _ -> JellyfinSource(it, refused, "Server") } },
        PlexCredentials(nowhere, "machine1", SECRET, "client1").let { Kind(PlexSource.TYPE, it.encode()) { _ -> PlexSource(it, refused, "Server", "Reflux") } },
        WebDavConfig("$nowhere/dav", "alex", SECRET).let { Kind(WebDavSource.TYPE, it.encode()) { _ -> WebDavSource(it, refused, "Share") } },
        SmbShareConfig("127.0.0.1", "films", "", "alex", SECRET, port = 9).let { Kind(SmbSource.TYPE, it.encode()) { environment -> SmbSource(it, environment.streams, "Share") } },
    )

    private class Store : SecretStore {
        val entries = HashMap<String, String>()
        override fun write(name: String, secret: String) { entries[name] = secret }
        override fun read(name: String): String? = entries[name]
        override fun delete(name: String) { entries.remove(name) }
    }

    private fun filesWithTheSecret(directory: Path): List<String> = Files.walk(directory).use { paths ->
        paths.filter { it.isRegularFile() && String(it.readBytes(), Charsets.ISO_8859_1).let { text -> PIECES.any(text::contains) } }.map { directory.relativize(it).toString() }.toList()
    }

    @Test
    fun everyKindIsHere() {
        val environment = DesktopEnvironment(Files.createTempDirectory("reflux-kinds"), sealFor = { _, _ -> ConfigSeal.None })
        assertEquals(environment.connections.connectors.map { it.type }.toSet(), kinds.map { it.type }.toSet())
    }

    @Test
    fun aSecretIsInNoFileLogOrReportAndGoesWithItsConnection() = runBlocking {
        for (kind in kinds) {
            val data = Files.createTempDirectory("reflux-secret-${kind.type}")
            val store = Store()
            // As the earliest version left it, in the open: the start that follows moves it.
            DesktopEnvironment(data, sealFor = { _, _ -> ConfigSeal.None }).apply { library.addSource(kind.source(this), kind.config) }
            val environment = DesktopEnvironment(data, sealFor = { directory, report -> KeychainSeal(store, directory, report) })
            val id = environment.library.sources().single { it.type == kind.type }.id
            assertTrue(store.entries.values.any { SECRET in it }, "${kind.type}: it is kept, in the credential store")

            // The server is not there: what fails is written down, with whatever it quotes.
            runCatching { environment.pipeline.refresh() }.onFailure { environment.diagnostics.record("A refresh failed", it) }
            environment.diagnostics.record("Connecting with ${kind.config} failed", IllegalStateException("for ${kind.config}"))
            assertEquals(emptyList(), filesWithTheSecret(data), "${kind.type}: in use")
            assertTrue("Connecting with" in Files.readString(environment.diagnostics.file), "${kind.type}: and the failure is written down")

            assertTrue(environment.connections.remove(id).await() in SignOut.entries)
            assertTrue(store.entries.values.none { SECRET in it }, "${kind.type}: it went with its connection")
            assertEquals(emptyList(), filesWithTheSecret(data), "${kind.type}: removed")
        }
    }

    private companion object {
        /** With a space and the signs that end a value in an address, as a person's password can have. */
        val PIECES = listOf("zq1hunter", "zq2two", "zq3three", "zq4four")
        val SECRET = "${PIECES[0]} ${PIECES[1]}&\"${PIECES[2]}'<${PIECES[3]}>"
    }
}
