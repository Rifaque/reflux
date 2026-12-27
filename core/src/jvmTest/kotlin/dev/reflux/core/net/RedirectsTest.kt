package dev.reflux.core.net

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A token goes to the server it is for and nowhere a redirect leads. */
class RedirectsTest {
    private val sent = mutableListOf<HttpRequest>()

    private fun go(from: String, vararg hops: Pair<String, String>, status: Int = 302, method: String = "GET", body: ByteArray? = null): HttpResult = runBlocking {
        val next = hops.toMap()
        Redirects.follow(HttpRequest(from, method, mapOf("X-Plex-Token" to "t", "Authorization" to "a", "Content-Type" to "text/plain", "Accept" to "*/*"), body)) {
            sent += it
            next[it.url]?.let { to -> HttpResult(status, ByteArray(0), mapOf("location" to to)) } ?: HttpResult(200, ByteArray(0))
        }
    }

    private fun HttpRequest.carries() = "X-Plex-Token" in headers || "Authorization" in headers

    @Test
    fun anotherHostGetsNeitherToken() {
        go("https://plex.home/library", "https://plex.home/library" to "https://evil.example/library")
        assertTrue(sent.first().carries())
        assertEquals("https://evil.example/library", sent.last().url)
        assertFalse(sent.last().carries())
        assertEquals("*/*", sent.last().headers["Accept"])
    }

    @Test
    fun anotherPortIsAnotherServerAndTheWayBackDoesNotBringItBack() {
        go("http://home:32400/a", "http://home:32400/a" to "http://home:9999/b", "http://home:9999/b" to "http://home:32400/c")
        assertEquals(listOf(true, false, false), sent.map { it.carries() })
    }

    @Test
    fun theSameServerKeepsThem() {
        go("http://home:32400/a", "http://home:32400/a" to "/b")
        assertEquals("http://home:32400/b", sent.last().url)
        assertTrue(sent.last().carries())
        sent.clear()
        go("http://media.example/a", "http://media.example/a" to "https://media.example/a")
        assertTrue(sent.last().carries(), "from its plain address to its secure one")
    }

    @Test
    fun aSecureAddressIsNotLeftForAPlainOneAndOtherSchemesAreNotFollowed() {
        assertEquals(302, go("https://plex.home/a", "https://plex.home/a" to "http://plex.home/a").status)
        assertEquals(302, go("http://plex.home/a", "http://plex.home/a" to "file:///etc/passwd").status)
        assertEquals(2, sent.size)
    }

    @Test
    fun aPostGoesOnAsTheStatusSays() {
        go("http://h/a", "http://h/a" to "/b", method = "POST", body = byteArrayOf(1))
        assertEquals("GET", sent.last().method)
        assertEquals(null, sent.last().body)
        assertFalse("Content-Type" in sent.last().headers)
        go("http://h/a", "http://h/a" to "/b", method = "POST", body = byteArrayOf(1), status = 307)
        assertEquals("POST", sent.last().method)
        assertEquals(1, sent.last().body?.size)
    }

    @Test
    fun aCircleEnds() {
        assertFailsWith<java.io.IOException> { go("http://h/a", "http://h/a" to "http://h/a") }
    }

    @Test
    fun onlyWhatCarriesCredentialsIsFollowedByHand() {
        assertTrue(Redirects.byHand(HttpRequest("http://h", headers = mapOf("x-plex-token" to "t"))))
        assertFalse(Redirects.byHand(HttpRequest("http://h", headers = mapOf("Accept" to "t"))))
        assertFalse(Redirects.byHand(HttpRequest("http://h", headers = mapOf("Authorization" to "t"), followRedirects = false)))
    }
}
