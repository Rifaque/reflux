package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.library.onlineMetadata
import dev.reflux.library.setOnlineMetadata
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * B2-010: how long Quick View takes to open on this device for a show of 171 episodes in 8 seasons, the shape of the library
 * B-082 was measured on. A measurement, not a check of a number, so it is opt-in: `-e quickViewTiming true`. Once cold (the
 * first opening of this process) and ten times warm; run it ten times for ten cold ones. It plays in the application's own
 * library, so it belongs to a build installed for it. `-e quickViewMetadata true` measures with lookups allowed.
 */
@RunWith(AndroidJUnit4::class)
class QuickViewTimingOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private lateinit var directory: File
    private lateinit var folder: DocumentTreeSource
    private var activity: Activity? = null
    private var onlineBefore: Boolean? = null
    private var online = false

    @Before
    fun setUp() {
        assumeTrue("measurement not requested", InstrumentationRegistry.getArguments().getString("quickViewTiming") == "true")
        // Whether anything is looked up is part of what is measured, and is said with it (L7): nothing, unless it is asked for
        // with `-e quickViewMetadata true`. The library is put back as it was.
        onlineBefore = environment.library.onlineMetadata
        online = InstrumentationRegistry.getArguments().getString("quickViewMetadata") == "true"
        environment.library.setOnlineMetadata(online)
        directory = File(context.filesDir, "quickview-${System.nanoTime()}").also { it.mkdirs() }
        val bytes = instrumentation.context.assets.open("red.mp4").use { it.readBytes() }
        for (episode in 0 until EPISODES) {
            val season = episode / PER_SEASON + 1
            val name = "Long Show S%02dE%02d.mp4".format(season, episode % PER_SEASON + 1)
            File(directory, "Long Show/Season %02d/$name".format(season)).also { it.parentFile?.mkdirs() }.writeBytes(bytes)
        }
        folder = DocumentTreeSource(FolderTree(directory), "test://quickview", "Quick View")
        environment.library.addSource(folder, "test://quickview")
        environment.registry.register(folder)
        runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
    }

    @After
    fun tearDown() {
        onlineBefore?.let { before ->
            environment.library.setOnlineMetadata(before)
            assertEquals(before, environment.library.onlineMetadata, "the library's own setting is as it was")
        }
        if (!::directory.isInitialized) return
        runCatching { instrumentation.runOnMainSync { activity?.finish() } }
        if (::folder.isInitialized) runCatching { environment.library.removeSource(folder.descriptor.id) }
        directory.deleteRecursively()
    }

    private fun until(what: String, timeoutMs: Long = 30_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what")
            Thread.sleep(50)
        }
    }

    /** Quick View's pane is drawn, whole, only once there is something to say. */
    private fun shown(): Boolean {
        if (android.os.Build.VERSION.SDK_INT >= 34) instrumentation.uiAutomation.clearCache()
        fun walk(node: AccessibilityNodeInfo?): Boolean =
            node != null && (node.paneTitle?.toString() == "Quick view" || (0 until node.childCount).any { walk(node.getChild(it)) })
        return walk(instrumentation.uiAutomation.rootInActiveWindow)
    }

    @Test
    fun aLongShow() {
        val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        activity = started
        val app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
        until("Reflux") { app.profileGate == null }
        val show = environment.library.shows().first { it.item.title == "Long Show" }.item.id
        assertEquals(EPISODES, environment.library.showOutline(show)?.seasons?.sumOf { it.second.size })
        instrumentation.runOnMainSync { app.go(Destination.Shows) }
        until("Shows") { app.navigator.current == Destination.Shows }
        Thread.sleep(3_000)
        val warm = mutableListOf<Long>()
        var cold = 0L
        for (round in 0..WARM) {
            val t0 = System.nanoTime()
            instrumentation.runOnMainSync { app.openQuickView(show) }
            val end = System.currentTimeMillis() + 15_000
            while (!shown()) assertTrue(
                System.currentTimeMillis() < end,
                "Quick View never came in round $round: asked for ${app.quickView}, covered by ${listOf(app.watching, app.keyboard, app.profileGate, app.folderPicker)}, " +
                    "in front ${instrumentation.uiAutomation.rootInActiveWindow?.packageName}, finishing ${started.isFinishing}, focus ${started.hasWindowFocus()}",
            )
            val ms = (System.nanoTime() - t0) / 1_000_000
            if (round == 0) cold = ms else warm += ms
            Thread.sleep(600)
            instrumentation.runOnMainSync { app.closeQuickView() }
            until("closed") { !shown() }
            Thread.sleep(400)
        }
        val look = List(10) { val t = System.nanoTime(); shown(); (System.nanoTime() - t) / 1_000_000 }.sorted()
        val outline = List(10) { val t = System.nanoTime(); environment.library.showOutline(show); (System.nanoTime() - t) / 1_000_000 }
        Log.i("QVTIME", "${android.os.Build.MODEL} Android ${android.os.Build.VERSION.RELEASE} episodes=$EPISODES lookups=$online cold=$cold warm=$warm one look costs median=${look[5]} max=${look.last()} outline=$outline (ms)")
    }

    private companion object {
        const val EPISODES = 171
        const val PER_SEASON = 22
        const val WARM = 10
    }
}
