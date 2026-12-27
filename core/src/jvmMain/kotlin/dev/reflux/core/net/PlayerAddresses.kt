package dev.reflux.core.net

import dev.reflux.core.source.PlayableAddresses
import dev.reflux.core.source.PlaybackTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import java.io.ByteArrayInputStream
import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI

/**
 * What a player is given to open, so that a server's sign-in stays with that server (B-326). libmpv and Android's player follow
 * redirects by themselves and send the headers of the file along, whatever host the redirect names. So Reflux asks first where an
 * address with a sign-in leads: one that answers itself is played as it is; one that leads to another server is streamed through
 * the loopback server, which follows each request there without the sign-in. Every request starts at the server's own address, so
 * a jump or a long pause also works where the other address is only valid for a while.
 */
class PlayerAddresses(private val relay: () -> LocalStreamServer, private val userAgent: String) : PlayableAddresses {
    /** The streams registered last, oldest first: a player keeps the ones of its title, and no sign-in is held longer than that. */
    private val kept = LinkedHashSet<String>()

    /** What to open for a film or an episode. */
    override suspend fun media(target: PlaybackTarget): PlaybackTarget {
        if (!signedIn(target)) return target
        val led = runInterruptible(Dispatchers.IO) { runCatching { lead(target) }.getOrNull() }
        return when {
            led is Lead.Here -> led.target
            // A playlist names its parts beside itself, which a stream of one file cannot give; its parts need no sign-in elsewhere.
            led is Lead.Elsewhere && playlist(target) -> led.target
            // Elsewhere; or it did not answer, and the player will learn that from the loopback server, without the sign-in.
            else -> relayed(target)
        }
    }

    /** What to open for a subtitle beside it: always through Reflux, as asking first would take as long as reading it. */
    override fun subtitle(target: PlaybackTarget): PlaybackTarget = if (signedIn(target)) relayed(target) else target

    private fun relayed(target: PlaybackTarget): PlaybackTarget {
        val name = URI(target.uri).path.orEmpty().substringAfterLast('/').ifEmpty { "stream" }
        val key = "signed-in/${target.uri}"
        synchronized(kept) {
            kept -= key
            kept += key
            while (kept.size > MOST_KEPT) kept.first().let { relay().unregister(it); kept -= it }
        }
        return PlaybackTarget(relay().register(key, name) { HttpRange(target) })
    }

    private sealed interface Lead {
        val target: PlaybackTarget

        /** The server itself answers, at this address of its own. */
        data class Here(override val target: PlaybackTarget) : Lead

        /** Another server would answer, at this address and without the sign-in. */
        data class Elsewhere(override val target: PlaybackTarget) : Lead
    }

    /** Where [target] leads, asked without reading any of it. */
    private fun lead(target: PlaybackTarget): Lead {
        var now = target
        repeat(Redirects.MOST + 1) {
            val connection = connect(now, "HEAD", null).let { asked ->
                // A server that does not know the question is asked for the first byte.
                if (asked.responseCode in NO_HEAD) asked.disconnect().let { connect(now, "GET", 0) } else asked
            }
            val next = try {
                Redirects.next(connection.responseCode, now.uri, connection.getHeaderField("Location"), now.headers)
            } finally {
                connection.disconnect()
            } ?: return Lead.Here(now)
            now = PlaybackTarget(next.first, next.second)
            if (next.second.size < target.headers.size) return Lead.Elsewhere(now)
        }
        throw IOException("too many redirects")
    }

    private fun connect(target: PlaybackTarget, method: String, from: Long?): HttpURLConnection {
        val connection = URI(target.uri).toURL().openConnection() as HttpURLConnection
        connection.requestMethod = method
        connection.instanceFollowRedirects = false
        connection.connectTimeout = CONNECT_MS
        connection.readTimeout = if (method == "HEAD") CONNECT_MS else READ_MS
        connection.setRequestProperty("User-Agent", userAgent)
        connection.setRequestProperty("Accept-Encoding", "identity")
        target.headers.forEach { (name, value) -> connection.setRequestProperty(name, value) }
        from?.let { connection.setRequestProperty("Range", "bytes=$it-") }
        return connection
    }

    /**
     * One request of a player: read on from where it began, with a request of its own at each new place. A file whose length the
     * server does not say (a subtitle it makes) is read whole, up to [LARGEST_WHOLE].
     */
    private inner class HttpRange(private val target: PlaybackTarget) : RangeReader, Closeable {
        private var connection: HttpURLConnection? = null
        private var body: InputStream? = null
        private var at = 0L
        private var whole: ByteArray? = null
        override val length: Long

        init {
            var known = -1L
            try {
                known = open(0)
                if (known < 0) {
                    val bytes = readWhole(body!!)
                    whole = bytes
                    known = bytes.size.toLong()
                    body = ByteArrayInputStream(bytes)
                }
            } catch (e: IOException) {
                close()
                throw e
            }
            length = known
        }

        /** Opens the file at [offset]; returns its whole length, or -1 where the server does not say. */
        private fun open(offset: Long): Long {
            close()
            var now = target
            repeat(Redirects.MOST + 1) {
                val asked = connect(now, "GET", offset).also { connection = it }
                val status = asked.responseCode
                val next = Redirects.next(status, now.uri, asked.getHeaderField("Location"), now.headers)
                if (next == null) {
                    if (status != HttpURLConnection.HTTP_PARTIAL && status != HttpURLConnection.HTTP_OK) throw IOException("HTTP $status")
                    // A server without ranges starts over: what lies before the place is read past.
                    body = asked.inputStream.also { if (status == HttpURLConnection.HTTP_OK) pass(it, offset) }
                    at = offset
                    return if (status == HttpURLConnection.HTTP_PARTIAL) asked.getHeaderField("Content-Range")?.substringAfterLast('/')?.toLongOrNull() ?: -1
                    else asked.contentLengthLong
                }
                asked.disconnect()
                now = PlaybackTarget(next.first, next.second)
            }
            throw IOException("too many redirects")
        }

        override fun read(offset: Long, buffer: ByteArray, count: Int): Int {
            if (offset >= length) return -1
            if (offset != at || body == null) whole?.let {
                body = ByteArrayInputStream(it, offset.toInt(), it.size - offset.toInt())
                at = offset
            } ?: open(offset)
            return body!!.read(buffer, 0, count).also { if (it > 0) at += it }
        }

        override fun close() {
            connection?.disconnect()
            connection = null
            body = null
        }
    }

    private fun pass(input: InputStream, bytes: Long) {
        val buffer = ByteArray(64 * 1024)
        var left = bytes
        while (left > 0) {
            val read = input.read(buffer, 0, minOf(left, buffer.size.toLong()).toInt())
            if (read < 0) throw IOException("the file ended early")
            left -= read
        }
    }

    private fun readWhole(input: InputStream): ByteArray {
        val bytes = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) return bytes.toByteArray()
            bytes.write(buffer, 0, read)
            if (bytes.size() > LARGEST_WHOLE) throw IOException("a file of unknown length is too large")
        }
    }

    private companion object {
        val NO_HEAD = setOf(400, 403, 404, 405, 501)
        const val CONNECT_MS = 10_000
        const val READ_MS = 60_000
        const val LARGEST_WHOLE = 32 * 1024 * 1024
        const val MOST_KEPT = 128

        fun signedIn(target: PlaybackTarget) = target.uri.startsWith("http", ignoreCase = true) && Redirects.signedIn(target.headers)
        fun playlist(target: PlaybackTarget) = URI(target.uri).path.orEmpty().endsWith(".m3u8", ignoreCase = true)
    }
}
