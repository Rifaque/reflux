package dev.reflux.sources.plex

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpRequest
import dev.reflux.core.source.Connection
import dev.reflux.core.source.ConnectionProblem
import dev.reflux.core.source.ConnectionRequest
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** SEC-04: an address pasted into the form is hostile until read. */
class PlexHostileAddressTest {
    private val requests = mutableListOf<HttpRequest>()
    private val connector = PlexConnector(HttpFetcher { request -> requests += request; error("offline") }, "dev-1", "Reflux on test")

    @Test
    fun aHostileAddressIsRefusedWithoutARequest() = runTest {
        val hostile = listOf(
            "file:///etc/passwd", "javascript:alert(1)", "ftp://host/x", "http://user:pass@host:32400", "http://host:99999", "http://", "http://ho st",
            "http://host/\nX-Plex-Token: x", "http://host/\u0000", "x".repeat(100_000), "http://" + "a".repeat(5000), "\\\\host\\share",
        )
        for (address in hostile) {
            assertTrue(!connector.accepts(address), address.take(40))
            assertEquals(ConnectionProblem.INVALID_ADDRESS, assertIs<Connection.Failed>(connector.connect(ConnectionRequest(address))).problem, address.take(40))
        }
        assertTrue(requests.isEmpty(), "nothing was asked of anyone")
    }

    @Test
    fun theAddressesPeopleTypeAreStillAccepted() {
        for (address in listOf("192.168.1.20", "192.168.1.20:32400", "http://plex.local:32400/", "https://plex.example.org")) assertTrue(connector.accepts(address), address)
    }
}
