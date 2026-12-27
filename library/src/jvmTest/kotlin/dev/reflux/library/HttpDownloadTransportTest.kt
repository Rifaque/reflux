package dev.reflux.library

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import dev.reflux.core.offline.DownloadFailure
import dev.reflux.core.source.PlaybackTarget
import kotlinx.coroutines.runBlocking
import java.net.InetSocketAddress
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** B-326: a download goes on where a server sends it, and the server's sign-in stays behind. */
class HttpDownloadTransportTest {
    private val servers = mutableListOf<HttpServer>()

    /** What each request carried: its path, its token, and the part it asked for. */
    private val seen = mutableListOf<Triple<String, String?, String?>>()

    @AfterTest
    fun stop() = servers.forEach { it.stop(0) }

    private fun server(answer: (HttpExchange) -> Unit): String {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            synchronized(seen) { seen += Triple(exchange.requestURI.path, exchange.requestHeaders.getFirst("X-Plex-Token"), exchange.requestHeaders.getFirst("Range")) }
            exchange.use(answer)
        }
        server.start()
        servers += server
        return "http://127.0.0.1:${server.address.port}"
    }

    private fun HttpExchange.sendOn(to: String) {
        responseHeaders.add("Location", to)
        sendResponseHeaders(302, -1)
    }

    private fun HttpExchange.file() {
        val from = requestHeaders.getFirst("Range")?.removePrefix("bytes=")?.removeSuffix("-")?.toInt() ?: 0
        if (from > 0) responseHeaders.add("Content-Range", "bytes $from-${FILE.size - 1}/${FILE.size}")
        sendResponseHeaders(if (from > 0) 206 else 200, (FILE.size - from).toLong())
        responseBody.write(FILE, from, FILE.size - from)
    }

    private fun fetch(uri: String, offset: Long = 0): Pair<ByteArray, Pair<Long, Long?>> = runBlocking {
        val got = java.io.ByteArrayOutputStream()
        var start: Pair<Long, Long?> = 0L to null
        HttpDownloadTransport("Reflux/test").fetch(
            PlaybackTarget(uri, headers = mapOf("X-Plex-Token" to "secret")), offset,
            object : DownloadReceiver {
                override suspend fun started(offset: Long, totalBytes: Long?) { start = offset to totalBytes }
                override suspend fun bytes(chunk: ByteArray, length: Int) { got.write(chunk, 0, length) }
            },
        )
        got.toByteArray() to start
    }

    @Test
    fun anotherServerIsSentNoSignInAndTheFileStillComes() {
        val other = server { it.file() }
        val home = server { it.sendOn("$other/kept") }
        val (bytes, start) = fetch("$home/film", offset = 3)
        assertContentEquals(FILE.copyOfRange(3, FILE.size), bytes)
        assertEquals<Pair<Long, Long?>>(3L to FILE.size.toLong(), start, "it goes on from where it was")
        assertEquals(listOf<Triple<String, String?, String?>>(Triple("/film", "secret", "bytes=3-"), Triple("/kept", null, "bytes=3-")), seen)
    }

    @Test
    fun theSameServerIsStillSignedInTo() {
        val home = server { if (it.requestURI.path == "/film") it.sendOn("/moved") else it.file() }
        assertContentEquals(FILE, fetch("$home/film").first)
        assertEquals(listOf<String?>("secret", "secret"), seen.map { it.second })
    }

    @Test
    fun aCircleOfRedirectsEnds() {
        val home = server { it.sendOn("/again") }
        assertEquals(DownloadFailure.SOURCE_UNAVAILABLE, assertFailsWith<DownloadException> { fetch("$home/film") }.failure)
    }

    private companion object {
        val FILE = "the whole film".toByteArray()
    }
}
