package dev.reflux.android

import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.reflux.android.playback.AndroidMediaProber
import dev.reflux.android.playback.Media3Player
import dev.reflux.core.net.LocalStreamServer
import dev.reflux.core.net.PlayerAddresses
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.playback.SubtitleAttachment
import dev.reflux.core.playback.TrackType
import dev.reflux.core.source.PlaybackTarget
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** B-326 with Android's own player and reader: a server that sends its files on to another one keeps its sign-in. */
@RunWith(AndroidJUnit4::class)
class SignInStaysWithItsServerOnDeviceTest {
    @get:org.junit.Rule
    val inFront = InFront()

    private val open = ArrayList<AutoCloseable>()

    @After
    fun cleanUp() = open.asReversed().forEach(AutoCloseable::close)

    @Test
    fun aStreamThatLiesElsewherePlaysJumpsAndLeavesTheSignInBehind() {
        val world = DeviceWorld("sign-in").also { open += AutoCloseable(it::close) }
        val clip = world.clip("clip.mp4").readBytes()
        val words = "1\n00:00:01,000 --> 00:00:30,000\nA line that lasts half a minute.\n\n".toByteArray()
        val storage = Server { path -> if (path.endsWith(".srt")) words else clip }.also { open += it }
        val plex = Server(sendTo = storage.address).also { open += it }
        val relay = LocalStreamServer().also { open += it }
        val addresses = PlayerAddresses({ relay }, "Reflux test")
        val signIn = mapOf("X-Plex-Token" to "secret")
        val film = runBlocking { addresses.media(PlaybackTarget("${plex.address}/clip.mp4", signIn)) }
        val line = addresses.subtitle(PlaybackTarget("${plex.address}/clip.srt", signIn))

        val player = Media3Player(context, world.environment.capabilities).also { open += AutoCloseable(it::close) }
        player.load(PlaybackRequest(film, "Clip", subtitles = listOf(SubtitleAttachment(line, "en"))))
        player.await("playback to start") { it.status == PlayerStatus.PLAYING && it.positionMs > 300 }
        player.await("the subtitle") { state -> state.subtitleTracks.any { it.type == TrackType.SUBTITLE } }
        player.seekTo(40_000)
        player.await("the jump") { it.positionMs > 40_000 && it.status == PlayerStatus.PLAYING }
        assertNotNull(runBlocking { AndroidMediaProber(context).probe(film) }?.video, "the reader of tracks opens it too")

        assertTrue(storage.tokens.isNotEmpty())
        assertEquals(emptyList(), storage.tokens.filterNotNull(), "the other server is never given the sign-in")
        assertTrue(plex.tokens.all { it == "secret" }, "its own server always is")
    }

    /** Sends every request on to [sendTo], or answers with [file]; keeps the token of each. */
    private class Server(private val sendTo: String? = null, private val file: (String) -> ByteArray = { ByteArray(0) }) : AutoCloseable {
        private val socket = ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"))
        val address = "http://127.0.0.1:${socket.localPort}"
        val tokens = CopyOnWriteArrayList<String?>()

        init {
            thread(isDaemon = true) { runCatching { while (true) socket.accept().let { client -> thread(isDaemon = true) { runCatching { client.use(::answer) } } } } }
        }

        private fun answer(client: Socket) {
            val reader = client.getInputStream().bufferedReader()
            val lines = generateSequence { reader.readLine()?.takeIf(String::isNotEmpty) }.toList()
            val (method, path) = lines.first().split(' ')
            fun header(name: String) = lines.firstOrNull { it.startsWith("$name:", ignoreCase = true) }?.substringAfter(':')?.trim()
            tokens += header("X-Plex-Token")
            val out = client.getOutputStream()
            if (sendTo != null) {
                out.write("HTTP/1.1 302 Found\r\nLocation: $sendTo$path\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray())
                return
            }
            val bytes = file(path)
            val from = header("Range")?.substringAfter("bytes=")?.substringBefore('-')?.toInt()
            val status = if (from != null) "206 Partial Content\r\nContent-Range: bytes $from-${bytes.size - 1}/${bytes.size}" else "200 OK"
            out.write("HTTP/1.1 $status\r\nContent-Length: ${bytes.size - (from ?: 0)}\r\nConnection: close\r\n\r\n".toByteArray())
            if (method != "HEAD") out.write(bytes, from ?: 0, bytes.size - (from ?: 0))
            out.flush()
        }

        override fun close() = socket.close()
    }
}
