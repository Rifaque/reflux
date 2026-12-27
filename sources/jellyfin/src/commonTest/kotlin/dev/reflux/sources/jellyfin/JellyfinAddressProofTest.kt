package dev.reflux.sources.jellyfin

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpRequest
import dev.reflux.core.net.HttpResult
import dev.reflux.core.source.AddedAddress
import dev.reflux.core.source.AddressProblem
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Adding an address to a Jellyfin server without signing in there: only the server Reflux is already signed in to is added, and no
 * other address ever sees what proves who is signed in.
 */
class JellyfinAddressProofTest {
    private val home = "http://192.168.1.20:8096"
    private val away = "https://media.example"
    private val sent = mutableListOf<HttpRequest>()
    private val quickConnects = mutableMapOf<String, String>()
    private var quickConnectOn = true
    private var homeUp = true

    /** What answers at the new address. */
    private var there: (String) -> HttpResult = ::server

    private fun ok(json: String) = HttpResult(200, json.encodeToByteArray())

    /** The real server, whichever address it is asked at. */
    private fun server(path: String): HttpResult = when {
        path == "System/Info/Public" -> ok("""{"ServerName":"Home","Version":"10.10.7","Id":"srv1"}""")
        path == "QuickConnect/Initiate" -> if (!quickConnectOn) HttpResult(401, "Quick connect is disabled".encodeToByteArray()) else {
            val secret = "ab".repeat(31) + quickConnects.size.toString().padStart(2, '0')
            quickConnects[secret] = """{"Authenticated":false,"Secret":"$secret","Code":"${482_913 + quickConnects.size}","DateAdded":"2026-12-27T10:00:00.1234567Z"}"""
            ok(quickConnects.getValue(secret))
        }
        path.startsWith("QuickConnect/Connect?secret=") -> quickConnects[path.substringAfter('=')]?.let(::ok) ?: HttpResult(404, ByteArray(0))
        else -> HttpResult(404, ByteArray(0))
    }

    private val http = HttpFetcher { request ->
        sent += request
        when {
            request.url.startsWith("$home/") -> if (homeUp) server(request.url.removePrefix("$home/")) else error("no route to host")
            request.url.startsWith("$away/") -> there(request.url.removePrefix("$away/"))
            else -> error("no route to host")
        }
    }
    private val connector = JellyfinConnector(http, "installation-1")
    private val signedIn = JellyfinCredentials(home, "srv1", "u1", "the-token", "the-device", "alex")

    private suspend fun add(address: String = away) = connector.withAddress(signedIn.encode(), address)

    private suspend fun refused(address: String = away) = assertIs<AddedAddress.Refused>(add(address)).also { nothingGivenAway() }

    /** Every request but those to the server's known address went without its token, its device, a cookie, or leave to be sent on. */
    private fun nothingGivenAway() {
        sent.filterNot { it.url.startsWith("$home/") }.forEach { request ->
            assertEquals(setOf("Accept"), request.headers.keys, "nothing about the account goes to ${request.url}")
            assertFalse("the-token" in request.url || "the-device" in request.url)
            assertNull(request.body)
            assertFalse(request.followRedirects, "an address that sends on is not followed")
        }
        assertTrue(sent.none { "Authorize" in it.url }, "the code is never approved, so the secret lets nobody in")
    }

    @Test
    fun theSameServerAtAnotherAddressIsAddedAndStaysSignedIn() = runTest {
        val added = JellyfinCredentials.decode(assertIs<AddedAddress.Added>(add()).config)!!
        assertEquals(setOf(home, away), added.addresses.toSet())
        assertEquals("the-token", added.accessToken)
        assertEquals("the-device", added.deviceId)
        assertEquals(home, added.serverUrl, "home stays preferred")
        nothingGivenAway()
    }

    @Test
    fun anotherServerIsRefusedBeforeAnythingElseIsAsked() = runTest {
        there = { ok("""{"ServerName":"Home","Version":"10.10.7","Id":"srv2"}""") }
        assertEquals(AddressProblem.ANOTHER_SERVER, refused().problem)
        assertEquals(1, sent.size)
    }

    /** The id is public: an address that repeats it is not the server. */
    @Test
    fun anAddressThatOnlySaysItIsTheServerIsRefused() = runTest {
        val id = """{"ServerName":"Home","Version":"10.10.7","Id":"srv1"}"""
        val claims = listOf<(String) -> HttpResult>(
            { HttpResult(404, ByteArray(0)) },
            { HttpResult(401, ByteArray(0)) },
            { ok(id) },
            { ok("not json") },
            // It repeats the secret it was asked about, with a code it made up.
            { path -> ok("""{"Authenticated":false,"Secret":"${path.substringAfter('=')}","Code":"111111","DateAdded":"2026-12-27T10:00:00.1234567Z"}""") },
            // Even the right code, at another time than the server's.
            { path -> ok("""{"Secret":"${path.substringAfter('=')}","Code":"482918","DateAdded":"2026-12-27T10:00:01Z"}""") },
            // Another one's answer, whole.
            { ok("""{"Authenticated":true,"Secret":"${"cd".repeat(32)}","Code":"482913"}""") },
            // Somewhere that would answer rightly, had it been followed there.
            { path -> HttpResult(302, ByteArray(0), mapOf("Location" to "$home/$path")) },
        )
        for ((index, claim) in claims.withIndex()) {
            there = { path -> if (path == "System/Info/Public") ok(id) else claim(path) }
            assertEquals(AddressProblem.ANOTHER_SERVER, refused().problem, "claim $index")
        }
    }

    @Test
    fun anAddressThatSendsOnIsNotFollowedAndSaysWhere() = runTest {
        there = { path -> HttpResult(301, ByteArray(0), mapOf("location" to "https://jellyfin.media.example/$path")) }
        assertEquals("https://jellyfin.media.example", refused().also { assertEquals(AddressProblem.LEADS_ELSEWHERE, it.problem) }.leadsTo)
        // To a sign-in page of something else: said, with no address to offer.
        there = { HttpResult(302, ByteArray(0), mapOf("Location" to "https://login.example/?next=%2F")) }
        assertNull(refused().leadsTo)
        there = { path -> HttpResult(302, ByteArray(0), mapOf("Location" to "javascript:alert(1)/$path")) }
        assertNull(refused().leadsTo)
        assertEquals(3, sent.size, "one question each")
    }

    @Test
    fun whatCannotBeToldIsSaidSoAndNotAdded() = runTest {
        quickConnectOn = false
        assertEquals(AddressProblem.CANNOT_TELL, refused().problem)
        homeUp = false
        assertEquals(AddressProblem.HOME_AWAY, refused().problem)
    }

    @Test
    fun whatDoesNotAnswerOrIsNoServerIsRefused() = runTest {
        there = { error("no route to host") }
        assertEquals(AddressProblem.UNREACHABLE, refused().problem)
        there = { HttpResult(503, ByteArray(0)) }
        assertEquals(AddressProblem.UNREACHABLE, refused().problem)
        there = { HttpResult(200, "<html>".encodeToByteArray()) }
        assertEquals(AddressProblem.NOT_FOUND, refused().problem)
        there = { ok("{}") }
        assertEquals(AddressProblem.NOT_FOUND, refused().problem)
    }

    @Test
    fun whatIsNoAddressOrIsKnownIsNotAskedAnything() = runTest {
        for (bad in listOf("", "ftp://media.example", "https://alex:secret@media.example", "https://media.example/?token=1", "javascript:alert(1)")) {
            assertEquals(AddressProblem.INVALID_ADDRESS, refused(bad).problem, bad)
        }
        assertEquals(AddressProblem.KNOWN, refused("192.168.1.20:8096").problem)
        assertEquals(AddressProblem.KNOWN, refused("$home/").problem)
        assertTrue(sent.isEmpty())
    }
}
