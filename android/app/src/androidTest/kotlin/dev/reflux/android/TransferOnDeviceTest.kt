package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.OpenableColumns
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.transfer.CopyProvider
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.downloads
import dev.reflux.library.transfer.ExportItem
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.exportCopies
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.security.MessageDigest
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Taking a copy elsewhere, on a real Android (DOWN-10). Another application is stood in for by the system's own `content` command, which
 * runs as another user than Reflux and gets no more than what is handed to it. The folder is chosen in the system's real picker.
 */
@RunWith(AndroidJUnit4::class)
class TransferOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private lateinit var remote: File
    private lateinit var share: NetworkShare
    private var activity: Activity? = null
    private var exported: String? = null

    @Before
    fun setUp() = runBlocking {
        remote = File(context.filesDir, "transfer-${System.nanoTime()}").also { it.mkdirs() }
        TITLES.forEachIndexed { at, title ->
            val file = File(remote, "$title (${2001 + at})/$title (${2001 + at}).mp4").also { it.parentFile!!.mkdirs() }
            instrumentation.context.assets.open("clip.mp4").use { input -> file.outputStream().use { input.copyTo(it); it.write(ByteArray(at + 1) { 7 }) } }
        }
        share = NetworkShare(remote)
        environment.library.addSource(share, remote.path)
        environment.registry.register(share)
        environment.pipeline.refresh(share.descriptor.id)
        val works = environment.library.movies().filter { it.item.title in TITLES }.map { it.item.id }
        assertEquals(TITLES.size, works.size)
        environment.startOffline(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO))
        val plan = environment.offline.planFor(works)
        assertEquals(TITLES.size, plan.downloads.size, "room for them: $plan")
        environment.offline.enqueue(plan)
        val end = SystemClock.uptimeMillis() + 60_000
        while (kept().size < TITLES.size) {
            assertTrue(SystemClock.uptimeMillis() < end, "kept: ${environment.library.downloads()}")
            delay(200)
        }
        Unit
    }

    @After
    fun tearDown() {
        runCatching { instrumentation.runOnMainSync { activity?.finish() } }
        runBlocking { kept().forEach { runCatching { environment.offline.remove(it.id) } } }
        runCatching { environment.library.removeSource(share.descriptor.id) }
        remote.deleteRecursively()
        exported?.let { shell("rm -r /sdcard/Documents/$it") }
    }

    private fun kept() = environment.library.downloads().filter { copy ->
        copy.state == DownloadState.COMPLETED && environment.library.movies().any { it.item.id == copy.itemId && it.item.title in TITLES }
    }

    /** What [command] writes, and its complaints. Nothing is typed to it, and both are read at once, so that it waits for neither. */
    private fun run(command: String): Pair<ByteArray, String> {
        val (out, typed, error) = instrumentation.uiAutomation.executeShellCommandRwe(command)
        typed.close()
        var complaints = ""
        val reading = kotlin.concurrent.thread { complaints = ParcelFileDescriptor.AutoCloseInputStream(error).use { String(it.readBytes()) } }
        val said = ParcelFileDescriptor.AutoCloseInputStream(out).use { it.readBytes() }
        reading.join()
        return said to complaints
    }

    private fun shell(command: String): String = run(command).let { (said, complaints) -> String(said) + complaints }

    private fun ByteArray.sum() = MessageDigest.getInstance("SHA-256").digest(this).joinToString("") { "%02x".format(it) }

    /** What another application reads at [uri], or null where it is refused. */
    private fun readElsewhere(uri: Uri): ByteArray? {
        val (read, refused) = run("content read --uri $uri")
        return read.takeIf { "SecurityException" !in refused && it.isNotEmpty() }
    }

    @Test
    fun aSharedCopyIsReadByAnotherApplicationAndNoOtherCopyIs() {
        assumeTrue("the test reads the command's errors, which needs Android 14", android.os.Build.VERSION.SDK_INT >= 34)
        val (shared, other) = kept().map { ExportItem(it.id, "A film", it.path, "A film.mp4", it.totalBytes) }
        val uri = CopyProvider.uriFor(context.packageName, shared)
        assertEquals(null, readElsewhere(uri), "nothing is read before it is shared")
        context.grantUriPermission("com.android.shell", uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            val read = assertNotNull(readElsewhere(uri), "the shared one is read")
            assertEquals(environment.exports.file(shared.path).readBytes().sum(), read.sum())
            assertEquals(null, readElsewhere(CopyProvider.uriFor(context.packageName, other)), "no other copy is")
            for (mode in listOf("w", "rw", "wt")) assertFails("not opened to be written ($mode)") { context.contentResolver.openFileDescriptor(uri, mode)!!.close() }
            assertFails { context.contentResolver.delete(uri, null, null) }
        } finally {
            context.revokeUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        assertEquals(null, readElsewhere(uri), "nor when the permission has ended")
    }

    @Test
    fun anAddressLeadsToNoFileButAFinishedCopy() {
        val copy = kept().first()
        val good = CopyProvider.uriFor(context.packageName, ExportItem(copy.id, "A film", copy.path, "A film.mp4", copy.totalBytes))
        context.contentResolver.query(good, null, null, null, null)!!.use {
            assertTrue(it.moveToFirst())
            assertEquals("A film.mp4", it.getString(it.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)))
            assertEquals(copy.totalBytes, it.getLong(it.getColumnIndexOrThrow(OpenableColumns.SIZE)))
            assertEquals(2, it.columnCount, "its name and size, and no path")
        }
        val base = "content://${context.packageName}.copies"
        for (wrong in listOf("$base/unknown/A.mp4", "$base/..%2F..%2Fdatabases/reflux.db", "$base/${copy.id}", "$base/${copy.id}/a/b", "$base/")) {
            assertFails(wrong) { context.contentResolver.openFileDescriptor(Uri.parse(wrong), "r")!!.close() }
        }
    }

    private fun nodes(): List<AccessibilityNodeInfo> {
        val out = ArrayList<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo?) { node ?: return; out += node; for (i in 0 until node.childCount) walk(node.getChild(i)) }
        walk(instrumentation.uiAutomation.rootInActiveWindow)
        return out
    }

    /** Presses the first of [names] that the system's picker shows. */
    private fun press(vararg names: String, timeoutMs: Long = 15_000): Boolean {
        val end = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < end) {
            var at = nodes().firstOrNull { node -> node.isVisibleToUser && names.any { it.equals((node.text ?: node.contentDescription)?.toString(), ignoreCase = true) } }
            while (at != null && !at.isClickable) at = at.parent
            if (at != null && at.isEnabled && at.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
            Thread.sleep(300)
        }
        return false
    }

    private fun export(app: AppState): dev.reflux.library.transfer.ExportBatch = runBlocking<dev.reflux.library.transfer.ExportBatch> {
        instrumentation.runOnMainSync { app.exportCopies(kept().map { it.id }) }
        assertTrue(press("Use this folder"), "the system's picker offers the folder: ${nodes().mapNotNull { it.text }}")
        press("Allow", timeoutMs = 8_000)
        withTimeout(60_000) { while (environment.exporter.state.value?.running != true && environment.exporter.state.value?.lines.isNullOrEmpty()) delay(50) }
        // Out of sight at once: the copies go on.
        instrumentation.uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME)
        withTimeout(120_000) { while (environment.exporter.state.value?.running == true) delay(100) }
        environment.exporter.state.value!!
    }

    @Test
    fun copiesAreExportedToAFolderChosenInTheSystemsPicker() {
        // Asked of the system itself, which tells an application only of what its manifest says it looks for.
        assumeTrue("the system has no folder picker", "No activity" !in shell("cmd package resolve-activity -a ${Intent.ACTION_OPEN_DOCUMENT_TREE}"))
        assumeTrue("the picker is walked on Android 14 and later", android.os.Build.VERSION.SDK_INT >= 34)
        val name = "RefluxExport${System.nanoTime() % 100_000}"
        shell("mkdir -p /sdcard/Documents/$name")
        exported = name
        val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        activity = started
        val app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
        Thread.sleep(2_000)
        assertTrue(app.platform.transfer!!.offersExport, "Export is offered where the system has a picker")
        // The picker opens where it was last; a folder given with the test stands for the viewer's way there.
        val root = android.provider.DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Documents/$name")
        PICKER_START.set(root)
        instrumentation.addMonitor(object : android.app.Instrumentation.ActivityMonitor() {
            override fun onStartActivity(intent: Intent): android.app.Instrumentation.ActivityResult? {
                if (intent.action == Intent.ACTION_OPEN_DOCUMENT_TREE) intent.putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI, PICKER_START.get())
                return null
            }
        })
        val originals = kept().map { environment.exports.file(it.path).readBytes().sum() }.sorted()
        val batch = export(app)
        assertEquals(TITLES.size, batch.done, batch.toString())
        fun there() = shell("find /sdcard/Documents/$name -type f -exec sha256sum {} ;").lines().filter { it.isNotBlank() }.map { it.substringBefore(' ') to it.substringAfterLast('/') }.sortedBy { it.second }
        assertEquals(listOf("Paper Harbor (2001).mp4", "Quiet Orchard (2002).mp4"), there().map { it.second })
        assertEquals(originals, there().map { it.first }.sorted(), "the same bytes")
        // Once more to the same place: a taken name gets another, and what is there stays.
        val first = there()
        instrumentation.runOnMainSync { environment.exporter.dismiss() }
        shell("am start -n ${context.packageName}/dev.reflux.android.MainActivity")
        Thread.sleep(3_000)
        assertEquals(TITLES.size, export(app).done)
        assertEquals(4, there().size, there().toString())
        assertTrue(there().containsAll(first))
        assertEquals(TITLES.size, kept().size, "the copies in Reflux stay")
        instrumentation.runOnMainSync { environment.exporter.dismiss() }
    }

    private companion object {
        val TITLES = listOf("Paper Harbor", "Quiet Orchard")
        val PICKER_START = java.util.concurrent.atomic.AtomicReference<Uri>()
    }
}
