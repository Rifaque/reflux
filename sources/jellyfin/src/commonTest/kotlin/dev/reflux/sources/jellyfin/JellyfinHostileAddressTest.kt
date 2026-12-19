package dev.reflux.sources.jellyfin

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpRequest
import dev.reflux.core.source.Connection
import dev.reflux.core.source.ConnectionProblem
import dev.reflux.core.source.ConnectionRequest
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** SEC-04: an address pasted into the form, and a path the server sends, are hostile until read. */
class JellyfinHostileAddressTest {
    private val requests = mutableListOf<HttpRequest>()
    private val connector = JellyfinConnector(HttpFetcher { request -> requests += request; error("offline") }, "device-1")

    private val hostile = listOf(
        "file:///etc/passwd", "javascript:alert(1)", "ftp://host/x", "http://user:pass@host:8096", "http://host:99999", "http://host:0", "http://",
        "http://ho st", "http://host/\nHost: evil", "http://host/\u0000", "http://[::1", "x".repeat(100_000), "http://" + "a".repeat(5000), "\\\\host\\share",
    )

    @Test
    fun aHostileAddressIsRefusedWithoutARequest() = runTest {
        for (address in hostile) {
            assertTrue(!connector.accepts(address), address.take(40))
            val connection = connector.connect(ConnectionRequest(address, "alex", "secret"))
            assertEquals(ConnectionProblem.INVALID_ADDRESS, assertIs<Connection.Failed>(connection).problem, address.take(40))
        }
        assertTrue(requests.isEmpty(), "nothing was asked of anyone")
    }

    @Test
    fun theAddressesPeopleTypeAreStillAccepted() {
        for (address in listOf("192.168.1.10:8096", "http://nas.local:8096/", "https://jelly.example.org", "nas", "[fd12::1]:8096")) assertTrue(connector.accepts(address), address)
    }

    @Test
    fun aPathTheServerSendsStaysOnTheServer() {
        val server = "http://srv:8096"
        assertEquals("$server/videos/1/master.m3u8?a=b", server + "/" + WebAddressPath.of("/videos/1/master.m3u8?a=b"))
        for (path in listOf("http://evil/x", "//evil/x", "../../x", "a/%2e%2e/b", "a\\b", "a\nb")) assertNull(WebAddressPath.of(path), path.take(30))
    }

    private object WebAddressPath {
        fun of(reference: String) = dev.reflux.core.intake.WebAddress.serverPath(reference)
    }
}
