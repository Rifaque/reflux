package dev.reflux.desktop

import com.sun.net.httpserver.HttpServer
import dev.reflux.core.update.ReleaseFile
import dev.reflux.ui.state.UpdateProblem
import java.net.InetSocketAddress
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.HexFormat
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

/** The download of an update against a server on this computer that breaks off, lies, and refuses. */
class UpdateDownloadsTest {
    private val content = Random(7).nextBytes(3_000_000)
    private val asked = mutableListOf<String?>()
    private var answers = ArrayDeque<(from: Int) -> Answer>()
    private class Answer(val status: Int, val body: ByteArray, val cutAt: Int = body.size)

    private lateinit var folder: Path
    private lateinit var server: HttpServer

    @BeforeTest
    fun start() {
        folder = Files.createTempDirectory("reflux-update")
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val range = exchange.requestHeaders.getFirst("Range"); asked += range
            val from = range?.substringAfter("bytes=")?.substringBefore('-')?.toInt() ?: 0
            val answer = (answers.removeFirstOrNull() ?: ::right)(from)
            if (answer.status == 206) exchange.responseHeaders.add("Content-Range", "bytes $from-${content.size - 1}/${content.size}")
            exchange.sendResponseHeaders(answer.status, answer.body.size.toLong().takeIf { it > 0 } ?: -1)
            runCatching { exchange.responseBody.write(answer.body, 0, answer.cutAt); exchange.responseBody.flush() }
            exchange.close()
        }
        server.start()
    }

    @AfterTest
    fun stop() {
        server.stop(0)
        folder.toFile().deleteRecursively()
    }

    private fun right(from: Int) = Answer(if (from > 0) 206 else 200, content.copyOfRange(from, content.size))
    private fun file(bytes: ByteArray = content, size: Long = bytes.size.toLong()) =
        ReleaseFile("windows", "x64", "setup", "reflux-1.0.0-windows-x64-setup.exe", "https://example.test/f", size, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)))

    private fun downloads(free: Long = Long.MAX_VALUE / 2, waits: List<Long> = listOf(1, 1)) =
        UpdateDownloads(folder, freeBytes = { free }, route = { URI("http://127.0.0.1:${server.address.port}/f") }, waits = waits)

    private fun UpdateDownloads.take(file: ReleaseFile, seen: (Long) -> Unit = {}) = runBlocking { fetch(file, seen) {} }

    @Test
    fun aWholeFileIsCheckedAndReady() {
        val seen = mutableListOf<Long>()
        val downloads = downloads()
        downloads.take(file()) { seen += it }
        assertTrue(downloads.ready(file()))
        assertEquals(content.size.toLong(), seen.last())
        assertEquals(seen.sorted(), seen, "it only goes forward")
        downloads.take(file())
        assertEquals(1, asked.size, "what is here is not asked for again")
    }

    @Test
    fun aConnectionThatBreaksIsGoneOnWithFromWhereItWas() {
        answers += { from -> Answer(200, content, cutAt = 1_000_000) }
        answers += { from -> Answer(206, content.copyOfRange(from, content.size), cutAt = 500_000) }
        val downloads = downloads()
        downloads.take(file())
        assertTrue(downloads.ready(file()))
        assertEquals(3, asked.size)
        assertEquals(null, asked[0]); assertTrue(asked[1]!!.startsWith("bytes=")); assertTrue(asked[2]!!.startsWith("bytes="))
    }

    @Test
    fun aServerThatKnowsNoRangesBeginsAgain() {
        answers += { _ -> Answer(200, content, cutAt = 1_000_000) }
        answers += { _ -> Answer(200, content) }
        val downloads = downloads()
        downloads.take(file())
        assertTrue(downloads.ready(file()))
    }

    @Test
    fun whatIsNotThePublishedFileIsDeletedAndNeverReady() {
        val other = content.copyOf().also { it[5] = (it[5] + 1).toByte() }
        for (wrong in listOf(Answer(200, other), Answer(200, content + 1))) {
            answers += { _ -> wrong }
            val downloads = downloads()
            val problem = assertFailsWith<UpdateProblem> { downloads.take(file()) }
            assertTrue(problem.verification)
            assertFalse(downloads.ready(file()))
            assertEquals(0, downloads.begun(file()))
            assertEquals(0, Files.list(folder).use { it.count() })
        }
    }

    @Test
    fun aFileChangedAfterItWasCheckedIsNotReady() {
        val downloads = downloads()
        downloads.take(file())
        Files.write(downloads.whole(file()), content.copyOf().also { it[0] = (it[0] + 1).toByte() })
        assertFalse(downloads.ready(file()))
    }

    @Test
    fun aRefusalAndALostConnectionAreSaidAndWhatIsHereStays() {
        repeat(3) { answers += { _ -> Answer(503, ByteArray(0)) } }
        assertTrue("503" in assertFailsWith<UpdateProblem> { downloads().take(file()) }.message!!)
        answers += { _ -> Answer(200, content, cutAt = 1_000_000) }
        repeat(3) { answers += { _ -> Answer(503, ByteArray(0)) } }
        assertFailsWith<UpdateProblem> { downloads().take(file()) }
        val kept = downloads().begun(file())
        assertTrue(kept in 1..1_000_000, "$kept")
        downloads().take(file())
        assertTrue(downloads().ready(file()))
    }

    @Test
    fun withoutRoomNothingIsAsked() {
        val problem = assertFailsWith<UpdateProblem> { downloads(free = 1_000_000).take(file()) }
        assertTrue("not enough space" in problem.message!!)
        assertEquals(0, asked.size)
    }

    @Test
    fun onlyASecureAddressIsAskedAndOnlyAReleasesFileIsKept() {
        assertFailsWith<UpdateProblem> { UpdateDownloads.httpsOnly("http://example.test/f") }
        assertFailsWith<IllegalArgumentException> { downloads().whole(file().copy(name = "../reflux-1.exe")) }
        Files.writeString(folder.resolve("handed"), "x"); Files.writeString(folder.resolve("reflux-0.9.0-linux-x64.tar.gz"), "x")
        downloads().discard(file())
        assertEquals(listOf("handed"), Files.list(folder).use { all -> all.map { it.fileName.toString() }.toList() })
    }
}
