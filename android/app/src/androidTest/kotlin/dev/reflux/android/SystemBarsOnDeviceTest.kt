package dev.reflux.android

import android.accessibilityservice.AccessibilityService
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.core.input.InputSignal
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.PlayerPresentation
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertTrue

/**
 * UX-27: the system's bars on a phone and a tablet as the system draws them. They are away in the full player and back
 * whichever way it is left, also after picture-in-picture and after the application was stopped; and no control of a page lies
 * under them. It plays in the application's own library, so it belongs to a scratch (debug) build.
 */
@RunWith(AndroidJUnit4::class)
class SystemBarsOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private val shots = File(context.getExternalFilesDir(null), "walks").also { it.mkdirs() }
    private val directory = File(context.filesDir, "bars-${System.nanoTime()}")
    private val folder by lazy { DocumentTreeSource(FolderTree(directory), "test://bars", "Bars walk") }
    private var activity: Activity? = null

    @Before
    fun setUp() {
        assumeFalse("a television has no such bars", context.packageManager.hasSystemFeature("android.software.leanback"))
        val film = File(directory, "Scarlet Dawn (2016)/Scarlet.Dawn.2016.mp4").also { it.parentFile.mkdirs() }
        instrumentation.context.assets.open("red.mp4").use { input -> film.outputStream().use(input::copyTo) }
        environment.library.addSource(folder, "test://bars")
        environment.registry.register(folder)
        runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
        activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    @After
    fun tearDown() {
        runCatching { instrumentation.runOnMainSync { activity?.finish() } }
        runCatching { environment.library.removeSource(folder.descriptor.id) }
        directory.deleteRecursively()
    }

    private val app get() = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(activity) as AppState

    private fun until(what: String, timeoutMs: Long = 15_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what")
            Thread.sleep(50)
        }
    }

    private fun insets(): WindowInsetsCompat? {
        var found: WindowInsetsCompat? = null
        instrumentation.runOnMainSync { found = ViewCompat.getRootWindowInsets(activity!!.window.decorView) }
        return found
    }

    private fun bars() = insets()?.isVisible(WindowInsetsCompat.Type.statusBars()) == true

    private fun picture(name: String) {
        val bitmap = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
        File(shots, "ux27-${Build.MODEL}-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun play() {
        val film = environment.library.movies().single { it.item.title == "Scarlet Dawn" }.item.id
        instrumentation.runOnMainSync { app.onSignal(InputSignal.Touch); app.play(film, resume = false) }
        until("the film to play") { app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 200 } == true }
        until("the bars to go") { !bars() }
    }

    private fun leaveForHome() = instrumentation.uiAutomation.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)

    private fun comeBack() = context.startActivity(context.packageManager.getLaunchIntentForPackage(context.packageName)!!)

    @Test
    fun theBarsComeBackWhicheverWayThePlayerIsLeft() {
        until("the page with its bars") { bars() }
        play()
        instrumentation.runOnMainSync { app.playback!!.collapse() }
        until("the bars beside the mini-player") { bars() }
        instrumentation.runOnMainSync { app.playback!!.expand() }
        until("the bars to go again") { !bars() }
        instrumentation.runOnMainSync { app.playback!!.close() }
        until("the bars after closing") { bars() }
    }

    @Test
    fun theBarsComeBackAfterPictureInPicture() {
        play()
        leaveForHome()
        until("picture-in-picture") { activity!!.isInPictureInPictureMode }
        Thread.sleep(1500)
        comeBack()
        until("the whole window again") { !activity!!.isInPictureInPictureMode && app.playback?.presentation == PlayerPresentation.FULL }
        until("the full player without bars") { !bars() }
        instrumentation.runOnMainSync { app.playback!!.close() }
        until("the bars after closing") { bars() }
    }

    @Test
    fun aFullPlayerComesBackWithoutBarsAfterTheApplicationWasStoppedAndLeavingItBringsThem() {
        play()
        instrumentation.runOnMainSync { app.playback!!.handle(dev.reflux.core.input.SemanticAction.PLAY_PAUSE) }
        until("the film to pause") { app.playback?.state?.value?.status == PlayerStatus.PAUSED }
        Thread.sleep(500)
        leaveForHome()
        until("the application to stop") { !(activity as MainActivity).lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED) }
        Thread.sleep(1000)
        comeBack()
        until("the application again") { (activity as MainActivity).lifecycle.currentState == androidx.lifecycle.Lifecycle.State.RESUMED }
        assertTrue(app.playback?.presentation == PlayerPresentation.FULL, "the full player is kept")
        until("the full player without bars") { !bars() }
        instrumentation.runOnMainSync { app.playback!!.close() }
        until("the bars after closing") { bars() }
    }

    @Test
    fun noControlOfAPageLiesUnderTheBarsOrTheCutOut() {
        val film = environment.library.movies().single { it.item.title == "Scarlet Dawn" }.item.id
        val pages = listOf("home" to Destination.Home, "movies" to Destination.Movies, "search" to Destination.Search, "settings" to Destination.Settings, "details" to Destination.Details(film))
        val faults = mutableListOf<String>()
        for ((name, page) in pages) {
            instrumentation.runOnMainSync { app.onSignal(InputSignal.Touch); if (page is Destination.Section) app.go(page) else app.navigator.open(page) }
            Thread.sleep(2000)
            picture(name)
            val top = insets()!!.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()).top
            assertTrue(top > 0, "the system has a bar at the top")
            fun walk(node: AccessibilityNodeInfo?) {
                if (node == null) return
                val at = Rect().also(node::getBoundsInScreen)
                if (node.isClickable && node.isVisibleToUser && at.height() > 0 && at.top < top) faults += "$name: ${node.text ?: node.contentDescription} at $at, bar to $top"
                for (i in 0 until node.childCount) walk(node.getChild(i))
            }
            walk(instrumentation.uiAutomation.rootInActiveWindow)
        }
        assertTrue(faults.isEmpty(), faults.joinToString("\n"))
    }
}
