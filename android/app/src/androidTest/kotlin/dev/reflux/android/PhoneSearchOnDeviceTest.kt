package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.core.input.InputSignal
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertTrue

/**
 * B-169 and SEARCH-06 on a phone as the system draws it: a film plays in the mini-player while a search is typed with the
 * system's keyboard. The film is one red picture, so how much of the screen it covers is read off a screenshot. It plays in
 * the application's own library, so it belongs to a scratch (debug) build.
 */
@RunWith(AndroidJUnit4::class)
class PhoneSearchOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val shots = File(context.getExternalFilesDir(null), "walks").also { it.mkdirs() }

    private fun until(what: String, timeoutMs: Long = 20_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what")
            Thread.sleep(50)
        }
    }

    private fun nodes(): List<AccessibilityNodeInfo> = buildList {
        fun walk(node: AccessibilityNodeInfo?) {
            if (node == null) return
            add(node)
            for (i in 0 until node.childCount) walk(node.getChild(i))
        }
        walk(instrumentation.uiAutomation.rootInActiveWindow)
    }

    private fun AccessibilityNodeInfo.words() = (text ?: contentDescription)?.toString().orEmpty()

    /** The share of the screen that shows the film's red. */
    private fun film(name: String): Float {
        val bitmap: Bitmap = checkNotNull(instrumentation.uiAutomation.takeScreenshot()).copy(Bitmap.Config.ARGB_8888, false)
        File(shots, "b169-${android.os.Build.MODEL}-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        var red = 0
        var all = 0
        for (y in 0 until bitmap.height step 8) for (x in 0 until bitmap.width step 8) {
            val c = bitmap.getPixel(x, y)
            all++
            if (Color.red(c) > 150 && Color.green(c) < 70 && Color.blue(c) < 70) red++
        }
        return red.toFloat() / all
    }

    @Test
    fun typingWithAFilmInTheMiniPlayerShowsTheResultsAndNotTheFilm() {
        // A Fire TV stick at 1080p is 540 dp high: narrower than a tablet, and no phone.
        val television = context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
        assumeTrue("a phone", !television && context.resources.configuration.smallestScreenWidthDp < 600)
        val environment = (context.applicationContext as RefluxApplication).environment
        val directory = File(context.filesDir, "search-${System.nanoTime()}").also { it.mkdirs() }
        for (title in listOf("Scarlet Dawn", "Scarlet Night", "Scarlet Harbour", "Scarlet Winter", "Scarlet Road")) {
            val film = File(directory, "$title (2016)/${title.replace(' ', '.')}.2016.mp4").also { it.parentFile.mkdirs() }
            instrumentation.context.assets.open("red.mp4").use { input -> film.outputStream().use(input::copyTo) }
        }
        val folder = DocumentTreeSource(FolderTree(directory), "test://search", "Search walk")
        environment.library.addSource(folder, "test://search")
        environment.registry.register(folder)
        var activity: Activity? = null
        try {
            runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
            val film = environment.library.movies().single { it.item.title == "Scarlet Dawn" }.item.id
            val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            activity = started
            val app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
            instrumentation.runOnMainSync { app.onSignal(InputSignal.Touch); app.play(film) }
            until("the film to play") { app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 300 } == true }
            val whole = film("player")
            assertTrue(whole > 0.1f, "the film is seen in the full player: $whole")
            instrumentation.runOnMainSync { app.playback!!.collapse(); app.go(Destination.Search) }
            until("the mini-player") { app.docked != null }
            until("the field") { nodes().any { it.isEditable } }
            Thread.sleep(800)

            val field = nodes().first { it.isEditable }
            field.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            until("the system's keyboard") { app.systemKeyboardShown }
            nodes().first { it.isEditable }.performAction(
                AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "scarlet") },
            )
            fun results() = nodes().filter { !it.isEditable && it.isVisibleToUser && it.words().startsWith("Scarlet ") }.distinctBy { it.words() }
            runCatching { until("the results") { results().size >= 3 } }.onFailure {
                film("no-results")
                throw AssertionError("Three results in sight; instead: " + nodes().filter { node -> node.words().isNotEmpty() }.joinToString { node -> "${node.words()} (${node.isVisibleToUser}, ${node.isClickable})" })
            }
            Thread.sleep(800)
            assertTrue(app.docked != null && app.systemKeyboardShown, "still typing, with the film in the mini-player")
            val typing = film("typing")
            assertTrue(typing < 0.02f, "the film is not over the results: $typing of the screen")
            val fieldAt = Rect().also(nodes().first { it.isEditable }::getBoundsInScreen)
            assertTrue(results().all { Rect().also(it::getBoundsInScreen).bottom > fieldAt.bottom }, "the results are under the field")
            println("B-169 on ${android.os.Build.MODEL}: film on ${"%.3f".format(whole)} of the screen in the player, ${"%.3f".format(typing)} while typing, ${results().size} results in sight")
        } finally {
            runCatching { instrumentation.runOnMainSync { activity?.finish() } }
            runCatching { environment.library.removeSource(folder.descriptor.id) }
            directory.deleteRecursively()
        }
    }
}
