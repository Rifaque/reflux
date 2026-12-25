package dev.reflux.sources.jellyfin

import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpResult
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

/** A server's box sets (LIB-13): read with their members in the server's order, a page at a time, and nothing written. */
class JellyfinCollectionsTest {
    private var refuses = false
    private val asked = mutableListOf<Pair<String, String>>()

    private fun items(vararg ids: String, total: Int = ids.size) =
        """{"Items":[${ids.joinToString(",") { """{"Id":"$it","Name":"$it"}""" }}],"TotalRecordCount":$total}"""

    private val http = HttpFetcher { request ->
        val path = request.url.substringAfter("jf.local/").substringBefore('?')
        val query = request.url.substringAfter('?', "")
        asked += request.method to "$path?$query"
        if (refuses) return@HttpFetcher HttpResult(403, ByteArray(0))
        val body = when {
            path != "Items" -> "{}"
            "BoxSet" in query -> """{"Items":[
                {"Id":"box-1","Name":"Space","ImageTags":{"Primary":"abc"}},
                {"Id":"box-2","Name":"Empty"},
                {"Id":"box-3","Name":" "}],"TotalRecordCount":3}"""
            "ParentId=box-1" in query && "StartIndex=0" in query -> items("b", "a", total = 3)
            "ParentId=box-1" in query -> items("c", total = 3)
            else -> items()
        }
        HttpResult(200, body.encodeToByteArray())
    }

    private val source = JellyfinSource(JellyfinCredentials("http://jf.local", "srv1", "u1", "tok", "dev1", "alex"), http)

    @Test
    fun boxSetsComeWithTheirMembersInOrderAndTheirPoster() = runTest {
        val collections = source.collections().toList()
        assertEquals(listOf("box-1" to "Space", "box-2" to "Empty"), collections.map { it.key to it.name }, "one without a name is left out")
        assertEquals(listOf("b", "a", "c"), collections[0].members, "every page, in the server's order")
        assertEquals("items/box-1/images/Primary", collections[0].artwork[ArtworkKind.POSTER])
        assertTrue(collections[1].artwork.isEmpty() && collections[1].members.isEmpty())
        assertTrue(asked.all { it.first == "GET" }, "nothing is written to the server")
    }

    @Test
    fun aRefusedReadFailsRatherThanSayingThereAreNone() = runTest {
        refuses = true
        assertFails { source.collections().toList() }
    }
}
