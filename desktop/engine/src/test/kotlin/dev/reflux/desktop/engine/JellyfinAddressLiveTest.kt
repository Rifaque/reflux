package dev.reflux.desktop.engine

import com.sun.net.httpserver.HttpServer
import dev.reflux.core.source.AddressProblem
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.library.ConnectResult
import dev.reflux.library.SignOut
import dev.reflux.sources.jellyfin.JellyfinCredentials
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URI
import java.nio.file.Files
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Another address for a signed-in server, against a real one (see [LiveJellyfin]): it is added without a password when it leads to the
 * same server, and an address that only copies what the server tells everyone is refused and is given nothing of the account.
 *
 * The second address is a relay on this computer. Nothing it saw is printed.
 */
class JellyfinAddressLiveTest {
    /** Passes everything on to [to], as a reverse proxy or a forwarded port does, and keeps what was sent until [asking] ends. */
    private class Relay(private val to: URI) : AutoCloseable {
        private val server = ServerSocket(0, 50, InetAddress.getLoopbackAddress())
        val address = "http://127.0.0.1:${server.localPort}${to.path.trimEnd('/')}"
        val seen = CopyOnWriteArrayList<String>()
        @Volatile var asking = true

        init {
            thread(isDaemon = true) {
                while (!server.isClosed) {
                    val near = runCatching { server.accept() }.getOrNull() ?: break
                    val far = Socket(to.host, to.port)
                    pass(near, far) { if (asking) seen += it }
                    pass(far, near) {}
                }
            }
        }

        private fun pass(from: Socket, into: Socket, tell: (String) -> Unit) = thread(isDaemon = true) {
            runCatching {
                val buffer = ByteArray(8_192)
                while (true) {
                    val size = from.getInputStream().read(buffer)
                    if (size < 0) break
                    tell(String(buffer, 0, size, Charsets.ISO_8859_1))
                    into.getOutputStream().write(buffer, 0, size)
                    into.getOutputStream().flush()
                }
            }
            runCatching { into.close() }
        }

        override fun close() = server.close()
    }

    @Test
    fun theSameServerIsAddedWithoutAPasswordAndACopyOfItIsNot() = runBlocking {
        val live = LiveJellyfin.settings()
        assumeTrue("no Jellyfin server named (see LiveJellyfin)", live != null)
        live!!
        val known = URI(live.url.trimEnd('/'))
        assumeTrue("the relay speaks plain HTTP", known.scheme == "http" && known.port > 0)
        val data = Files.createTempDirectory("reflux-address-live")
        val asked = CopyOnWriteArrayList<String>()
        // What anyone can copy: the server's public page, its id included. It knows nothing else.
        val copy = known.resolve("${known.path}/System/Info/Public").toURL().readBytes()
        val impostor = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
            createContext("/") { exchange ->
                asked += exchange.requestHeaders.entries.joinToString { "${it.key}: ${it.value}" } + exchange.requestURI
                if (exchange.requestURI.path == "/System/Info/Public") {
                    exchange.responseHeaders.add("Content-Type", "application/json")
                    exchange.sendResponseHeaders(200, copy.size.toLong())
                    exchange.responseBody.use { it.write(copy) }
                } else exchange.sendResponseHeaders(404, -1)
                exchange.close()
            }
            start()
        }
        val relay = Relay(known)
        try {
            val environment = DesktopEnvironment(data)
            val connected = assertIs<ConnectResult.Connected>(environment.connections.connect(ConnectionKind.SERVER, ConnectionRequest(live.url, live.user, live.password)))
            fun credentials() = JellyfinCredentials.decode(environment.connections.open(environment.library.source(connected.sourceId)!!))!!
            val before = credentials()
            try {
                val refused = environment.connections.addAddress(connected.sourceId, "http://127.0.0.1:${impostor.address.port}")
                assertEquals(AddressProblem.ANOTHER_SERVER, refused?.problem, "a copy of the public page is not the server")
                assertTrue(asked.size >= 2, "it was asked")
                assertTrue(asked.none { before.accessToken in it || before.deviceId in it }, "and told nothing of the account")
                assertEquals(1, credentials().addresses.size)

                assertNull(environment.connections.addAddress(connected.sourceId, relay.address)?.problem, "the same server is added")
                relay.asking = false
                val after = credentials()
                assertEquals(2, after.addresses.size)
                assertTrue(after.accessToken == before.accessToken, "with the sign-in it had")
                assertTrue(relay.seen.isNotEmpty())
                assertTrue(relay.seen.none { before.accessToken in it || before.deviceId in it }, "which was not sent there to find out")
            } finally {
                assertEquals(SignOut.ENDED, environment.removeSource(connected.sourceId).await())
            }
        } finally {
            relay.close()
            impostor.stop(0)
            data.toFile().deleteRecursively()
        }
    }
}
