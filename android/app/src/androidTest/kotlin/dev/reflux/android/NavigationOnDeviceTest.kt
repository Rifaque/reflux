package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.core.input.InputSignal
import dev.reflux.library.BarChoice
import dev.reflux.library.LibraryScope
import dev.reflux.library.navigationChoices
import dev.reflux.library.setBarChoice
import dev.reflux.library.Pin
import dev.reflux.library.PinIcon
import dev.reflux.library.PinList
import dev.reflux.library.pinList
import dev.reflux.library.setPinList
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertTrue

/**
 * D-83 as the system draws it, on a phone or a tablet: two pinned folders of a scratch source, a phone bar's fifth place (or a
 * tablet rail's pins), a pin's own mark, a hidden pin, and the bar holding none. Screenshots of each step are kept in the
 * application's external files, under `walks/`, for the developer to look at. The profile's pins and choices are put back.
 */
@RunWith(AndroidJUnit4::class)
class NavigationOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val shots = File(context.getExternalFilesDir(null), "walks").also { it.mkdirs() }

    private fun until(what: String, timeoutMs: Long = 20_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what; on screen: ${said()}")
            Thread.sleep(50)
        }
    }

    private fun nodes(): List<AccessibilityNodeInfo> = buildList {
        fun walk(node: AccessibilityNodeInfo?) {
            if (node == null) return
            add(node)
            for (i in 0 until node.childCount) walk(node.getChild(i))
        }
        // The tree as it is: what was last read is kept until an event says it changed, and not every change sends one in time
        // (B-095). Without this the Pad 7 still listed a pin hidden 20 s before, while its screen showed it gone (2026-12-19).
        instrumentation.uiAutomation.forgetTree()
        walk(instrumentation.uiAutomation.rootInActiveWindow)
    }

    private fun AccessibilityNodeInfo.words() = (contentDescription ?: text)?.toString().orEmpty()

    private fun said() = nodes().map { it.words() }.filter { it.isNotEmpty() }.distinct().take(40).joinToString(" | ")

    /** A television's closed rail shows a pin's mark alone, and says its name and where it is: "Walk Films, folder of Navigation walk". */
    private fun visible(words: String) = nodes().any { it.isVisibleToUser && (it.words() == words || it.words().startsWith("$words, folder of ")) }

    private fun shot(name: String) {
        Thread.sleep(600)
        val bitmap: Bitmap = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
        File(shots, "d83-${android.os.Build.MODEL}-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun pinnedFoldersReachTheNavigationWithTheirMarksAndTheBarsFifthPlace() {
        val environment = (context.applicationContext as RefluxApplication).environment
        val library = environment.library
        val directory = File(context.filesDir, "navwalk-${System.nanoTime()}").also { it.mkdirs() }
        for (path in listOf("Walk Films/Arrival (2016)/Arrival.2016.mp4", "Walk Kids/Paddington (2014)/Paddington.2014.mp4")) {
            val file = File(directory, path).also { it.parentFile.mkdirs() }
            instrumentation.context.assets.open("red.mp4").use { input -> file.outputStream().use(input::copyTo) }
        }
        val folder = DocumentTreeSource(FolderTree(directory), "test://navwalk", "Navigation walk")
        val keptPins = library.pinList()
        val keptBar = library.navigationChoices().let { if (it.barChosen) it.bar else null }
        var activity: Activity? = null
        try {
            library.addSource(folder, "test://navwalk")
            environment.registry.register(folder)
            runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
            val films = LibraryScope.OfSource(folder.descriptor.id, folder = "Walk Films")
            val kids = LibraryScope.OfSource(folder.descriptor.id, folder = "Walk Kids")
            library.setPinList(PinList.decode(null).with(Pin(films.sourceId, folder = films.folder, name = "Walk Films")).with(Pin(kids.sourceId, folder = kids.folder, name = "Walk Kids")))
            library.setBarChoice(null)
            val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            activity = started
            val app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
            instrumentation.runOnMainSync { app.onSignal(InputSignal.Touch); app.go(Destination.Home) }
            until("the pins") { app.pins.size == 2 }
            // A television is 540 dp high, as narrow as a phone by that measure, and has a rail.
            val phone = context.resources.configuration.smallestScreenWidthDp < 600 && !context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
            if (phone) {
                until("the first pin in the bar") { app.barDestination == Destination.Pinned(films) }
                until("drawn") { visible("Walk Films") }
            } else {
                until("both pins in the rail") { visible("Walk Films") && visible("Walk Kids") }
            }
            shot("1-pins")
            instrumentation.runOnMainSync { app.setPinIcon(films, PinIcon.STAR); app.setPinHidden(kids, true) }
            until("hidden") { app.pins.first { it.pin.scope == kids }.pin.hidden }
            until("out of the navigation") { !visible("Walk Kids") }
            shot("2-mark-and-hidden")
            if (phone) {
                instrumentation.runOnMainSync { app.setBarChoice(BarChoice.None) }
                until("the four alone") { app.barDestination == null && !visible("Walk Films") }
                shot("3-bar-none")
                instrumentation.runOnMainSync { app.setBarChoice(BarChoice.Collections) }
                until("Collections in the bar") { visible("Collections") }
                shot("4-bar-collections")
            }
            instrumentation.runOnMainSync { app.go(Destination.Movies) }
            until("Movies' own heading") { visible("Movies") }
            assertTrue(nodes().none { it.words() == "TV Shows" && it.isVisibleToUser && it.isSelected }, "no Movies | TV Shows | Collections selector")
            shot("5-movies")
            instrumentation.runOnMainSync { app.navigator.open(Destination.NavigationLayout) }
            until("the Navigation page") { visible("Pinned places") || nodes().any { it.words().startsWith("Pinned places") } }
            shot("6-navigation-page")
            println("D-83 on ${android.os.Build.MODEL}: ${if (phone) "phone bar" else "rail"} walk done; screenshots in ${shots.path}")
        } finally {
            runCatching { instrumentation.runOnMainSync { activity?.finish() } }
            library.setPinList(keptPins)
            library.setBarChoice(keptBar)
            runCatching { library.removeSource(folder.descriptor.id) }
            directory.deleteRecursively()
        }
    }
}
