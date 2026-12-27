package dev.reflux.core.net

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import dev.reflux.core.source.PlaybackTarget
import kotlinx.coroutines.runBlocking
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.URI
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** B-326: a server's sign-in stays with it, whatever the player follows. Two servers on this computer, told apart by their ports. */
class PlayerAddressesTest {
    private val file = ByteArray(3_000_000) { (it % 253).toByte() }
    private val token = mapOf("X-Plex-Token" to "secret-token")

    /** What each server was asked: method, path, range, and the token that came with it. */
    private data class Asked(val method: String, val path: String, val range: String?, val token: String?)

    private inner class Server(answer: (HttpExchange, Server) -> Unit) {
        val asked = CopyOnWriteArrayList<Asked>()
        private val http = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            executor = Executors.newCachedThreadPool { Thread(it).apply { isDaemon = true } }
            createContext("/") { exchange ->
                asked += Asked(exchange.requestMethod, exchange.requestURI.toString(), exchange.requestHeaders.getFirst("Range"), exchange.requestHeaders.getFirst("X-Plex-Token"))
                runCatching { exchange.use { answer(it, this@Server) } }
            }
            start()
        }
        val base get() = "http://127.0.0.1:${http.address.port}"
        fun stop() = http.stop(0)
    }

    private val made = mutableListOf<Server>()
    private fun server(answer: (HttpExchange, Server) -> Unit) = Server(answer).also(made::add)
    private val relay = LocalStreamServer()
    private val addresses = PlayerAddresses({ relay }, "Reflux test")

    @AfterTest
    fun stop() {
        made.forEach { it.stop() }
        relay.close()
    }

    private fun HttpExchange.file(bytes: ByteArray = file, ranges: Boolean = true) {
        val from = requestHeaders.getFirst("Range")?.takeIf { ranges }?.substringAfter("bytes=")?.substringBefore('-')?.toInt()
        if (requestMethod == "HEAD") return sendResponseHeaders(200, -1)
        if (from != null) {
            responseHeaders.add("Content-Range", "bytes $from-${bytes.size - 1}/${bytes.size}")
            sendResponseHeaders(206, (bytes.size - from).toLong())
        } else sendResponseHeaders(200, bytes.size.toLong())
        responseBody.write(bytes, from ?: 0, bytes.size - (from ?: 0))
    }

    private fun HttpExchange.sendTo(address: String, status: Int = 302) {
        responseHeaders.add("Location", address)
        sendResponseHeaders(status, -1)
    }

    /** What a player does: the headers it was given on the address it was given, following redirects by itself. */
    private fun play(target: PlaybackTarget, from: Int? = null): ByteArray {
        val connection = URI(target.uri).toURL().openConnection() as HttpURLConnection
        target.headers.forEach(connection::setRequestProperty)
        from?.let { connection.setRequestProperty("Range", "bytes=$it-") }
        return connection.inputStream.use { it.readBytes() }
    }

    @Test
    fun aServerThatAnswersItselfIsPlayedAsItIs() = runBlocking {
        val plex = server { exchange, _ -> exchange.file() }
        val target = PlaybackTarget("${plex.base}/library/parts/1/file.mkv", token)
        assertEquals(target, addresses.media(target))
        assertEquals(listOf(Asked("HEAD", "/library/parts/1/file.mkv", null, "secret-token")), plex.asked.toList(), "asked once, and nothing of the file is read")
    }

    @Test
    fun anAddressWithoutASignInIsNotAskedAbout() = runBlocking {
        val open = server { exchange, _ -> exchange.file() }
        val target = PlaybackTarget("${open.base}/film.mkv")
        assertEquals(target, addresses.media(target))
        assertEquals(target, addresses.subtitle(target))
        assertEquals(PlaybackTarget("file:///film.mkv", token), addresses.media(PlaybackTarget("file:///film.mkv", token)))
        assertTrue(open.asked.isEmpty())
    }

    @Test
    fun anotherServerNeverGetsTheSignInAndAJumpStartsAtTheServerAgain() = runBlocking {
        val storage = server { exchange, _ -> exchange.file() }
        var ticket = 0
        val plex = server { exchange, _ -> exchange.sendTo("${storage.base}/bucket/file.mkv?ticket=${++ticket}") }
        val given = addresses.media(PlaybackTarget("${plex.base}/library/parts/1/file.mkv", token))
        assertTrue(given.uri.startsWith("http://127.0.0.1:${relay.port}/") && given.uri.endsWith("/file.mkv"))
        assertTrue(given.headers.isEmpty())
        assertTrue(storage.asked.isEmpty(), "the other server is not asked before something plays")

        assertContentEquals(file, play(given))
        assertContentEquals(file.copyOfRange(2_000_000, file.size), play(given, from = 2_000_000), "a jump")
        assertTrue(storage.asked.isNotEmpty() && storage.asked.all { it.token == null }, "${storage.asked}")
        assertTrue(plex.asked.all { it.token == "secret-token" })
        assertTrue(storage.asked.map { it.path }.distinct().size > 1, "each request has a ticket of its own, so an old one is never used again")
    }

    @Test
    fun aRedirectWithinTheServerKeepsTheSignIn() = runBlocking {
        val plex = server { exchange, self -> if (exchange.requestURI.path == "/old") exchange.sendTo("${self.base}/new.mkv", 301) else exchange.file() }
        assertEquals(PlaybackTarget("${plex.base}/new.mkv", token), addresses.media(PlaybackTarget("${plex.base}/old", token)))
    }

    @Test
    fun aServerThatDoesNotKnowHeadIsAskedForTheFile() = runBlocking {
        val storage = server { exchange, _ -> exchange.file() }
        val plex = server { exchange, _ -> if (exchange.requestMethod == "HEAD") exchange.sendResponseHeaders(405, -1) else exchange.sendTo("${storage.base}/file.mkv") }
        assertContentEquals(file, play(addresses.media(PlaybackTarget("${plex.base}/file.mkv", token))))
        assertTrue(storage.asked.all { it.token == null })
    }

    @Test
    fun aServerThatDoesNotAnswerIsGivenToThePlayerWithoutTheSignIn() = runBlocking {
        val gone = server { exchange, _ -> exchange.file() }.also { it.stop() }
        val given = addresses.media(PlaybackTarget("${gone.base}/file.mkv", token))
        assertTrue(given.headers.isEmpty() && given.uri.startsWith("http://127.0.0.1:${relay.port}/"))
        assertEquals(502, (URI(given.uri).toURL().openConnection() as HttpURLConnection).responseCode)
    }

    @Test
    fun aPlaylistThatLiesElsewhereIsOpenedThereWithoutTheSignIn() = runBlocking {
        val elsewhere = server { exchange, _ -> exchange.file() }
        val server = server { exchange, _ -> exchange.sendTo("${elsewhere.base}/live/main.m3u8") }
        assertEquals(PlaybackTarget("${elsewhere.base}/live/main.m3u8", emptyMap()), addresses.media(PlaybackTarget("${server.base}/videos/master.m3u8?key=1", token)))
    }

    @Test
    fun aSubtitleGoesThroughRefluxWithAndWithoutALength() = runBlocking {
        val words = "1\n00:00:01,000 --> 00:00:02,000\nHello\n".encodeToByteArray()
        val storage = server { exchange, _ ->
            exchange.sendResponseHeaders(200, 0) // no length: sent in pieces, as a server that makes the file does
            exchange.responseBody.write(words)
        }
        val plex = server { exchange, _ -> if (exchange.requestURI.path.endsWith("far.srt")) exchange.sendTo("${storage.base}/far.srt") else exchange.file(words) }
        for (name in listOf("near.srt", "far.srt")) {
            val given = addresses.subtitle(PlaybackTarget("${plex.base}/library/streams/$name", token))
            assertTrue(given.headers.isEmpty() && given.uri.endsWith("/$name"), "the player goes by the name's ending")
            assertContentEquals(words, play(given))
            assertContentEquals(words.copyOfRange(5, words.size), play(given, from = 5))
        }
        assertTrue(storage.asked.all { it.token == null } && plex.asked.all { it.token == "secret-token" })
    }

    @Test
    fun aServerWithoutRangesIsReadPast() = runBlocking {
        val storage = server { exchange, _ -> exchange.file(ranges = false) }
        val plex = server { exchange, _ -> exchange.sendTo("${storage.base}/file.mkv") }
        assertContentEquals(file.copyOfRange(1_500_000, file.size), play(addresses.media(PlaybackTarget("${plex.base}/file.mkv", token)), from = 1_500_000))
    }

    @Test
    fun aRedirectWithoutEndIsNotFollowedForEver() = runBlocking {
        val round = server { exchange, self -> exchange.sendTo("${self.base}/again") }
        val given = addresses.media(PlaybackTarget("${round.base}/file.mkv", token))
        assertEquals(502, (URI(given.uri).toURL().openConnection() as HttpURLConnection).responseCode)
        assertTrue(round.asked.size < 20)
    }

    @Test
    fun oldStreamsAreForgotten() {
        val first = addresses.subtitle(PlaybackTarget("http://127.0.0.1:9/0.srt", token))
        repeat(200) { addresses.subtitle(PlaybackTarget("http://127.0.0.1:9/${it + 1}.srt", token)) }
        assertEquals(404, (URI(first.uri).toURL().openConnection() as HttpURLConnection).responseCode)
        assertFalse("secret-token" in first.toString())
    }
}
