package dev.reflux.sources.jellyfin

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpRequest
import dev.reflux.core.net.HttpResult
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What the server is asked of what other devices watched (B2-004), and what is not taken from its answer. */
class JellyfinWatchStateReadTest {
    private val requests = mutableListOf<HttpRequest>()
    private fun item(id: String, minutes: Int, played: String?) =
        """{"Id":"$id","MediaSources":[{"Id":"f-$id"},{"Id":"g-$id"}],"UserData":{"Played":false,"PlaybackPositionTicks":${minutes * 600_000_000L},"PlayCount":1,${played?.let { "\"LastPlayedDate\":\"$it\"," }.orEmpty()}"IsFavorite":false}}"""

    private val http = HttpFetcher { request ->
        requests += request
        val path = request.url.substringBefore('?')
        when {
            path.endsWith("/Items") && "ids=m3" in request.url -> HttpResult(200, """{"Items":[${item("m3", 0, null)}]}""".encodeToByteArray())
            path.endsWith("/Items") -> HttpResult(200, """{"Items":[${item("m1", 30, "2026-11-29T10:00:00Z")},${item("m2", 12, "2026-11-28T10:00:00Z")},${item("m3", 0, null)}]}""".encodeToByteArray())
            path.endsWith("/PlaybackInfo") -> HttpResult(200, """{"PlaySessionId":"ps","MediaSources":[]}""".encodeToByteArray())
            else -> HttpResult(204, ByteArray(0))
        }
    }
    private val source = JellyfinSource(JellyfinCredentials("https://jf.example.com", "srv1", "u1", "tok", "dev1"), http)

    @Test
    fun theLastWatchedAreAskedForInOneShortRequest() = runTest {
        val recent = source.recentUserStates()
        assertEquals(listOf("items/m1/sources/f-m1" to 1_800_000L, "items/m2/sources/f-m2" to 720_000L), recent.map { it.path to it.state.positionMs }, "never watched is nothing to say")
        val asked = requests.single().url
        for (part in listOf("userId=u1", "SortBy=DatePlayed", "SortOrder=Descending", "Limit=30", "EnableUserData=true")) assertTrue(part in asked, asked)
    }

    /** B2-004: five minutes of a long film, which the server's own rule keeps no position of. */
    @Test
    fun aStopTooEarlyForTheServerToKeepIsKept() = runTest {
        source.reportStopped("items/m3/sources/f-m3", 300_000)
        val set = requests.single { "/UserData" in it.url }
        assertTrue("UserItems/m3/UserData?userId=u1" in set.url, set.url)
        assertTrue("\"PlaybackPositionTicks\":3000000000" in set.body!!.decodeToString())
        // Nothing to keep, or kept by the server itself: nothing more is sent.
        requests.clear()
        source.reportStopped("items/m3/sources/f-m3", 20_000)
        source.reportStopped("items/m1/sources/f-m1", 1_800_000)
        assertTrue(requests.none { "/UserData" in it.url })
    }

    @Test
    fun whatIsPlayingHereIsNotNewsFromElsewhere() = runTest {
        source.reportProgress("items/m1/sources/f-m1", 60_000, paused = false)
        assertEquals(listOf("items/m2/sources/f-m2"), source.recentUserStates().map { it.path })
        assertNull(source.userState("items/m1/sources/f-m1"))
        assertNull(source.userState("items/m1/sources/g-m1"), "nor its other file's")
        source.reportStopped("items/m1/sources/f-m1", 120_000)
        assertEquals(listOf("items/m1/sources/f-m1", "items/m2/sources/f-m2"), source.recentUserStates().map { it.path })
        assertEquals(1_800_000L, source.userState("items/m1/sources/f-m1")?.positionMs)
    }
}
