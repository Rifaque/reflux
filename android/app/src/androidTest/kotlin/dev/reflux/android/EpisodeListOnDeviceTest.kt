package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.SystemClock
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.core.input.InputSignal
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.source.DownloadableSource
import dev.reflux.core.source.FileEnumeratingSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceFile
import dev.reflux.core.source.SourceLocality
import dev.reflux.library.downloads
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A share on the network, stood in for by a folder of the test's own, which offers its files to be kept. */
private class WalkShare(private val root: File) : FileEnumeratingSource, DownloadableSource {
    override val descriptor = SourceDescriptor(
        StableIds.sourceId("share", root.path), "share", "Episode walk", SourceLocality.LOCAL_NETWORK,
        setOf(SourceCapability.ENUMERATE_FILES, SourceCapability.DOWNLOAD),
    )

    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget(File(root, path).toURI().toString().replace("file:/", "file:///").replace("file:////", "file:///"))
    override suspend fun downloadTarget(path: String) = playbackTarget(path)
    override fun files(): Flow<SourceFile> = flow {
        root.walkTopDown().filter { it.isFile }.forEach { emit(SourceFile(it.relativeTo(root).invariantSeparatorsPath, it.length(), it.lastModified())) }
    }
}

/**
 * A phone's episode list by a finger (DETAIL-04, AC-DETAIL-04-3; FR-01): the page does not move under the finger once its
 * episodes are drawn, a tap on an episode's button the moment it is there opens its sheet, and an episode is kept from that sheet
 * with the page staying where it is and the row saying so. A show of the test's own on a share of its own, in the installed
 * application; the source, the copy and its file are taken away after. Screenshots under `walks/`.
 */
@RunWith(AndroidJUnit4::class)
class EpisodeListOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val shots = File(context.getExternalFilesDir(null), "walks").also { it.mkdirs() }
    private val model = android.os.Build.MODEL

    private fun until(what: String, timeoutMs: Long = 20_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what; on screen: ${said()}")
            Thread.sleep(30)
        }
    }

    private fun nodes(): List<AccessibilityNodeInfo> {
        val out = ArrayList<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo?) {
            if (node == null) return
            out += node
            for (i in 0 until node.childCount) walk(node.getChild(i))
        }
        // The tree as it is, not as last told (B-095).
        instrumentation.uiAutomation.forgetTree()
        walk(instrumentation.uiAutomation.rootInActiveWindow)
        return out
    }

    private fun AccessibilityNodeInfo.words() = (contentDescription ?: text)?.toString().orEmpty()
    private fun AccessibilityNodeInfo.bounds() = Rect().also(::getBoundsInScreen)
    private fun said() = nodes().map { it.words() }.filter { it.isNotEmpty() }.distinct().take(40).joinToString(" | ")
    private fun more(): List<AccessibilityNodeInfo> = nodes().filter { it.isVisibleToUser && it.words().startsWith("More for ") && !it.words().startsWith("More for Season ") }

    private fun AppState.sheetOpen(): Boolean {
        var open = false
        instrumentation.runOnMainSync { open = backRoute == dev.reflux.ui.state.BackRoute.DISMISS }
        return open
    }

    /** The sheet's own Download, in the lower half of the window: the page's header has one for the whole show. */
    private fun sheetsDownload(): AccessibilityNodeInfo? =
        nodes().filter { it.isVisibleToUser && it.words() == "Download" && it.bounds().top > context.resources.displayMetrics.heightPixels / 2 }.maxByOrNull { it.bounds().top }

    private fun shot(name: String) {
        val bitmap: Bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return
        File(shots, "episodes-$model-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** A finger's tap, as a touchscreen reports one. */
    private fun tap(r: Rect) {
        val down = SystemClock.uptimeMillis()
        val properties = arrayOf(MotionEvent.PointerProperties().apply { id = 0; toolType = MotionEvent.TOOL_TYPE_FINGER })
        fun send(action: Int, at: Long) {
            val coords = arrayOf(MotionEvent.PointerCoords().apply { x = r.exactCenterX(); y = r.exactCenterY(); pressure = 1f; size = 1f })
            val event = MotionEvent.obtain(down, at, action, 1, properties, coords, 0, 0, 1f, 1f, 0, 0, android.view.InputDevice.SOURCE_TOUCHSCREEN, 0)
            instrumentation.uiAutomation.injectInputEvent(event, true)
            event.recycle()
        }
        send(MotionEvent.ACTION_DOWN, down)
        SystemClock.sleep(60)
        send(MotionEvent.ACTION_UP, SystemClock.uptimeMillis())
    }

    @Test
    fun anEpisodeIsKeptFromTheListWithoutThePageMoving() {
        // A television is under 600 dp too (and its emulator says it has a touchscreen): its list is another one, walked by a remote elsewhere.
        assumeTrue("a phone's list", context.resources.configuration.smallestScreenWidthDp < 600 && !context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK))
        val environment = (context.applicationContext as RefluxApplication).environment
        val library = environment.library
        val directory = File(context.filesDir, "episodewalk-${System.nanoTime()}").also { it.mkdirs() }
        for (n in 1..4) {
            val file = File(directory, "Quarry Lane/Season 1/Quarry.Lane.S01E0$n.mp4").also { it.parentFile.mkdirs() }
            instrumentation.context.assets.open("red.mp4").use { input -> file.outputStream().use(input::copyTo) }
        }
        val share = WalkShare(directory)
        val kept = library.downloads().map { it.id }.toSet()
        // The first copy asks whether Reflux may send notifications: the system's question, over the page. It is answered beforehand.
        if (android.os.Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.grantRuntimePermission(context.packageName, android.Manifest.permission.POST_NOTIFICATIONS)
        var activity: Activity? = null
        try {
            library.addSource(share, directory.path)
            environment.registry.register(share)
            runBlocking { environment.pipeline.refresh(share.descriptor.id) }
            val show = library.shows().first { it.item.title == "Quarry Lane" }.item.id
            val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            activity = started
            val app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
            instrumentation.runOnMainSync { app.onSignal(InputSignal.Touch); app.go(Destination.Home) }
            until("Home") { app.navigator.current == Destination.Home }
            Thread.sleep(800)

            // FR-01: the moment the first episode's button is there, a finger is on it, and its sheet opens. Where it stands is
            // followed for two seconds after: it does not move.
            instrumentation.runOnMainSync { app.navigator.open(Destination.Details(show)) }
            until("an episode's button") { more().isNotEmpty() }
            val first = more().first()
            val firstSeen = first.bounds()
            val name = first.words()
            tap(firstSeen)
            until("the sheet of $name, from a tap the moment it was there", 5_000) { app.sheetOpen() && sheetsDownload() != null }
            shot("1-sheet-at-first-sight")
            instrumentation.uiAutomation.systemBack()
            until("the sheet away") { !app.sheetOpen() }
            assertEquals(Destination.Details(show), app.navigator.current, "Back put the sheet away and stayed on the page")
            val moved = mutableListOf<Rect>()
            val end = System.currentTimeMillis() + 2_000
            while (System.currentTimeMillis() < end) {
                val now = more().firstOrNull { it.words() == name }?.bounds()
                if (now != null && now != firstSeen) moved += now
                Thread.sleep(40)
            }
            assertTrue(moved.isEmpty(), "$name's button stayed at $firstSeen; it was also at ${moved.distinct()}")

            // AC-DETAIL-04-3: kept from the row's sheet, without leaving the list; the row then says it is on the device.
            val second = more().getOrNull(1) ?: more().first()
            val secondName = second.words()
            val episode = secondName.removePrefix("More for ")
            tap(second.bounds())
            until("the sheet of $secondName") { app.sheetOpen() && sheetsDownload() != null }
            Thread.sleep(600)
            tap(sheetsDownload()!!.bounds())
            // A build that asks first ("Watch offline") is answered; one that keeps at once is not asked.
            Thread.sleep(800)
            nodes().firstOrNull { it.isVisibleToUser && it.text?.toString() == "Download" && nodes().any { n -> n.isVisibleToUser && n.words() == "Watch offline" } }
                ?.let { tap(it.bounds()) }
            until("the copy of $episode", 60_000) { library.downloads().any { it.id !in kept && it.state == dev.reflux.core.offline.DownloadState.COMPLETED } }
            if (app.sheetOpen()) {
                instrumentation.uiAutomation.systemBack()
            }
            until("the row to say it is kept") {
                // The state is on the row, its title on a part of it: Android merges the one into the other only for what is spoken.
                val all = nodes()
                val titles = all.filter { it.isVisibleToUser && it.words() == episode }.map { it.bounds() }
                all.any { row -> row.isVisibleToUser && row.stateDescription?.contains("On this device") == true && titles.any { row.bounds().contains(it) } }
            }
            shot("2-kept-in-the-list")
            assertEquals(Destination.Details(show), app.navigator.current, "the page stayed where it was")
        } finally {
            runCatching { instrumentation.runOnMainSync { activity?.finish() } }
            runBlocking { library.downloads().filter { it.id !in kept }.forEach { runCatching { environment.offline.remove(it.id) } } }
            runCatching { library.removeSource(share.descriptor.id) }
            directory.deleteRecursively()
        }
    }
}
