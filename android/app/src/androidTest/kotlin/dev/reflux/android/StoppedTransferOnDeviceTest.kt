package dev.reflux.android

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.reflux.android.download.BackgroundDownloads
import dev.reflux.android.download.DownloadRetryJobService
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.offline.Download
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.offline.WaitReason
import dev.reflux.core.source.DownloadableSource
import dev.reflux.core.source.FileEnumeratingSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceFile
import dev.reflux.core.source.SourceLocality
import dev.reflux.library.download
import dev.reflux.library.downloads
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.net.InetAddress
import java.net.ServerSocket
import kotlin.concurrent.thread
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What becomes of a download when Android stops its transfer job (B-310), with the application's own library and the real job, stopped by the
 * system's own command. The film is bytes of nothing from this device to itself, slowly; it and its source are removed afterwards.
 */
@RunWith(AndroidJUnit4::class)
class StoppedTransferOnDeviceTest {
    @get:Rule
    val inFront = InFront()

    private val application get() = context.applicationContext as RefluxApplication
    private val environment get() = application.environment
    private val server = SlowBytes(SIZE)
    private val film = OneFilm(server.address, SIZE)
    private lateinit var id: String

    @Before
    fun aCopyUnderWayInItsJob() = runBlocking {
        assumeTrue("the transfer job is of Android 14 and later", Build.VERSION.SDK_INT >= 34)
        assumeTrue("the application's own downloads are left alone", environment.library.downloads().isEmpty())
        environment.library.addSource(film, server.address)
        environment.registry.register(film)
        environment.pipeline.refresh()
        await("the film to be in the library") { environment.library.movies().any { it.item.title == TITLE } }
        environment.startOffline(application.scope)
        val item = environment.library.movies().single { it.item.title == TITLE }.item.id
        val plan = environment.offline.planFor(listOf(item))
        id = checkNotNull(environment.offline.enqueue(plan).singleOrNull()) { "nothing to download: $plan" }.id
        await("the job to run") { "active" in jobState(BackgroundDownloads.JOB_ID) }
        await("the copy to advance") { copy().state == DownloadState.DOWNLOADING && copy().bytesDownloaded > 0 }
    }

    @After
    fun cleanUp() {
        if (::id.isInitialized) runBlocking { environment.offline.remove(id) }
        server.close()
        runBlocking { environment.removeSource(film.descriptor.id).await() }
        context.getSystemService(JobScheduler::class.java).run { cancel(BackgroundDownloads.JOB_ID); cancel(BackgroundDownloads.RETRY_JOB_ID) }
    }

    @Test
    fun inViewTheCopyGoesOnAndIsHandedToAJobAgainWhenRefluxIsLeft() {
        stopTheJob()
        advances("after the job was stopped in view")
        home()
        await("the job to run again, asked for on the way out") { "active" in jobState(BackgroundDownloads.JOB_ID) }
        advances("out of sight, in its new job")
    }

    @Test
    fun outOfSightItIsPausedForTheSystemAndGoesOnWhenRefluxIsOpened() {
        home()
        stopTheJob()
        await("the copy to be paused, and by whom") { copy().state == DownloadState.PAUSED && copy().waiting == WaitReason.SYSTEM_STOPPED }
        open()
        await("the copy to go on without being asked") { copy().state == DownloadState.DOWNLOADING }
        advances("in view again")
    }

    /** Out of sight Android starts neither the transfer job nor the service, so the retry's own job has to make the copy. */
    @Test
    fun outOfSightTheJobOfARetryMakesTheCopyItself() {
        home()
        stopTheJob()
        await("the copy to be paused") { copy().state == DownloadState.PAUSED }
        context.getSystemService(JobScheduler::class.java).schedule(
            JobInfo.Builder(BackgroundDownloads.RETRY_JOB_ID, ComponentName(context, DownloadRetryJobService::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).build(),
        )
        shell("cmd jobscheduler run -f ${context.packageName} ${BackgroundDownloads.RETRY_JOB_ID}")
        await("the copy to go on") { copy().state == DownloadState.DOWNLOADING }
        advances("in the job of the retry")
        assertTrue("active" in jobState(BackgroundDownloads.RETRY_JOB_ID), "the job stays while the copy is made")
    }

    private fun copy(): Download = environment.library.download(id)!!

    private fun jobState(job: Int) = shell("cmd jobscheduler get-job-state ${context.packageName} $job")

    private fun stopTheJob() {
        shell("cmd jobscheduler timeout ${context.packageName} ${BackgroundDownloads.JOB_ID}")
        await("the job to have ended") { "active" !in jobState(BackgroundDownloads.JOB_ID) }
    }

    private fun home() {
        shell("input keyevent KEYCODE_HOME")
        await("Reflux to be out of sight") { !application.visible.inFront }
    }

    /** As from the launcher: an application that has just been left may not open its own window. */
    private fun open() {
        shell("am start -W -n ${context.packageManager.getLaunchIntentForPackage(context.packageName)!!.component!!.flattenToString()}")
        await("Reflux to be in view") { application.visible.inFront }
    }

    /** Several looks over some seconds: a copy that is only about to be stopped still advances once. */
    private fun advances(whenItIs: String) {
        var last = copy().bytesDownloaded
        repeat(3) {
            Thread.sleep(3_000)
            val now = copy()
            assertEquals(DownloadState.DOWNLOADING, now.state, "$whenItIs: ${now.waiting}")
            assertTrue(now.bytesDownloaded > last, "$whenItIs it stands still at $last")
            last = now.bytesDownloaded
        }
    }

    private fun await(what: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 20_000
        while (!condition()) {
            check(System.currentTimeMillis() < deadline) { "waited for $what; the copy: ${if (::id.isInitialized) "${copy().state} ${copy().waiting}" else "none"}, the job: ${jobState(BackgroundDownloads.JOB_ID)}" }
            Thread.sleep(200)
        }
    }

    private class OneFilm(private val address: String, private val size: Long) : FileEnumeratingSource, DownloadableSource {
        override val descriptor = SourceDescriptor(
            StableIds.sourceId("share", address), "share", "NAS", SourceLocality.LOCAL_NETWORK,
            setOf(SourceCapability.ENUMERATE_FILES, SourceCapability.DOWNLOAD),
        )

        override suspend fun availability() = Availability.AVAILABLE
        override suspend fun playbackTarget(path: String) = PlaybackTarget(address)
        override suspend fun downloadTarget(path: String) = playbackTarget(path)
        override fun files() = flowOf(SourceFile("Movies/$TITLE (2021)/$TITLE (2021).mkv", size, 1_700_000_000_000))
    }

    /** Answers with zeros up to [size], from where it is asked to continue, at about 2 MB a second. */
    private class SlowBytes(private val size: Long) : AutoCloseable {
        private val socket = ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"))
        val address = "http://127.0.0.1:${socket.localPort}/film.mkv"

        init {
            thread(isDaemon = true) { runCatching { while (true) socket.accept().let { client -> thread(isDaemon = true) { runCatching { client.use(::answer) } } } } }
        }

        private fun answer(client: java.net.Socket) {
            val lines = client.getInputStream().bufferedReader()
            val from = generateSequence { lines.readLine()?.takeIf(String::isNotEmpty) }.toList()
                .firstOrNull { it.startsWith("Range:", ignoreCase = true) }?.substringAfter("bytes=")?.substringBefore('-')?.toLong() ?: 0L
            val out = client.getOutputStream()
            val status = if (from > 0) "206 Partial Content\r\nContent-Range: bytes $from-${size - 1}/$size" else "200 OK"
            out.write("HTTP/1.1 $status\r\nContent-Length: ${size - from}\r\nAccept-Ranges: bytes\r\nConnection: close\r\n\r\n".toByteArray())
            val block = ByteArray(256 * 1024)
            var left = size - from
            while (left > 0) {
                val now = minOf(left, block.size.toLong()).toInt()
                out.write(block, 0, now)
                left -= now
                Thread.sleep(125)
            }
            out.flush()
        }

        override fun close() = socket.close()
    }

    private companion object {
        const val TITLE = "Stopped Transfer"
        const val SIZE = 120L * 1024 * 1024
    }
}
