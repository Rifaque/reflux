package dev.reflux.android

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.engine.AndroidEnvironment
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.source.DownloadableSource
import dev.reflux.core.source.FileEnumeratingSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceFile
import dev.reflux.core.source.SourceLocality
import dev.reflux.library.downloads
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import java.net.URL
import kotlin.concurrent.thread
import kotlin.system.measureNanoTime
import kotlin.test.assertEquals

/**
 * What Reflux itself costs a download: the same bytes over HTTP from this device to itself, by the barest copy there is and by Reflux's queue.
 * The numbers are written to the log and nothing is demanded of them. Runs only when a size is given: `-e downloadSpeedMb 200`.
 */
@RunWith(AndroidJUnit4::class)
class DownloadSpeedOnDeviceTest {
    private val directory = File(context.filesDir, "reflux-speed-${System.nanoTime()}").also { it.mkdirs() }
    private val database = "reflux-speed-${System.nanoTime()}.db"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @After
    fun cleanUp() {
        scope.cancel()
        context.deleteDatabase(database)
        directory.deleteRecursively()
    }

    @Test
    fun whatRefluxAddsToAPlainCopy() {
        val megabytes = InstrumentationRegistry.getArguments().getString("downloadSpeedMb")?.toLong()
        assumeTrue("not asked for", megabytes != null)
        val size = megabytes!! * 1024 * 1024
        Bytes(size).use { server ->
            repeat(ROUNDS) { round ->
                val plain = measureNanoTime { plainCopy(server.address, File(directory, "plain")) }
                val reflux = runBlocking { throughReflux(server.address, size, round) }
                android.util.Log.i("RefluxPlayer", "download of $megabytes MB, round ${round + 1}: plain ${rate(size, plain)} Mbit/s, Reflux ${rate(size, reflux)} Mbit/s")
            }
        }
    }

    private fun rate(bytes: Long, nanos: Long) = bytes * 8 * 1_000 / nanos

    private fun plainCopy(address: String, to: File) {
        URL(address).openStream().use { input -> to.outputStream().use { input.copyTo(it, 64 * 1024) } }
        to.delete()
    }

    private suspend fun throughReflux(address: String, size: Long, round: Int): Long {
        val environment = AndroidEnvironment(context, File(directory, "data-$round").also { it.mkdirs() }, null)
        val server = OneFilm(address, size)
        environment.library.addSource(server, address)
        environment.registry.register(server)
        environment.pipeline.refresh()
        environment.startOffline(scope)
        val plan = environment.offline.planFor(listOf(environment.library.movies().single().item.id))
        val taken = measureNanoTime {
            environment.offline.enqueue(plan)
            withTimeout(120_000) { while (environment.library.downloads().any { it.active }) delay(20) }
        }
        val download = environment.library.downloads().single()
        assertEquals(DownloadState.COMPLETED, download.state)
        assertEquals(size, download.bytesDownloaded)
        environment.offline.remove(download.id)
        return taken
    }

    private class OneFilm(private val address: String, private val size: Long) : FileEnumeratingSource, DownloadableSource {
        override val descriptor = SourceDescriptor(
            StableIds.sourceId("share", address), "share", "NAS", SourceLocality.LOCAL_NETWORK,
            setOf(SourceCapability.ENUMERATE_FILES, SourceCapability.DOWNLOAD),
        )

        override suspend fun availability() = Availability.AVAILABLE
        override suspend fun playbackTarget(path: String) = PlaybackTarget(address)
        override suspend fun downloadTarget(path: String) = playbackTarget(path)
        override fun files() = flowOf(SourceFile("Movies/Night Drive (2021)/Night Drive (2021).mkv", size, 1_700_000_000_000))
    }

    /** Answers every request with [size] bytes of nothing. */
    private class Bytes(private val size: Long) : AutoCloseable {
        private val socket = ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"))
        val address = "http://127.0.0.1:${socket.localPort}/film.mkv"

        init {
            thread(isDaemon = true) { runCatching { while (true) socket.accept().let { client -> thread(isDaemon = true) { runCatching { client.use(::answer) } } } } }
        }

        private fun answer(client: java.net.Socket) {
            val lines = client.getInputStream().bufferedReader()
            while (!lines.readLine().isNullOrEmpty()) continue
            val out = client.getOutputStream()
            out.write("HTTP/1.1 200 OK\r\nContent-Length: $size\r\nConnection: close\r\n\r\n".toByteArray())
            val block = ByteArray(256 * 1024)
            var left = size
            while (left > 0) {
                val now = minOf(left, block.size.toLong()).toInt()
                out.write(block, 0, now)
                left -= now
            }
            out.flush()
        }

        override fun close() = socket.close()
    }

    private companion object {
        const val ROUNDS = 3
    }
}
