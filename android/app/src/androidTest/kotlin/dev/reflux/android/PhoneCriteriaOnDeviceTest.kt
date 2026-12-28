package dev.reflux.android

import android.app.Activity
import android.app.UiAutomation
import android.content.Intent
import android.graphics.Bitmap
import android.provider.Settings
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.metadata.Description
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.SubtitleColor
import dev.reflux.core.playback.SubtitleStyle
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertTrue

/** A server with one show, whose episodes say what they are about. */
private class DescribedShow : CatalogSource {
    override val descriptor = SourceDescriptor(
        StableIds.sourceId("server", "described-show"), "server", "Described show", SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG),
    )

    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("https://media.example/$path")
    override fun catalog(): Flow<CatalogEntry> = (1..3).map { n ->
        CatalogEntry(
            identity = ParsedMedia(ParsedKind.EPISODE, "Harbour Wall", season = 1, episode = n, episodeTitle = "Tide $n"),
            versions = listOf(CatalogVersion("items/$n", 1_000L, 1L, StreamInfo(durationMs = 2_400_000))),
            description = Description(overview = "Tide $n comes in further than anybody in the harbour has seen it, and what it leaves behind on the wall is not theirs. ".repeat(3).trim()),
        )
    }.asFlow()
}

/**
 * Two criteria that only the application on a device can show, in its own window: an episode's open sheet, with its description,
 * after the device is turned (AC-DETAIL-04-4), and the background chosen for subtitles, in a capture of the screen (AC-SUB-01-1). It adds sources of its own to the installed library and takes them away again: for the debug build.
 */
@RunWith(AndroidJUnit4::class)
class PhoneCriteriaOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private val about = "comes in further than anybody"
    private val shots = File(context.getExternalFilesDir(null), "walks").also { it.mkdirs() }

    private fun until(what: String, timeoutMs: Long = 30_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what; on screen: ${nodes().mapNotNull { it.contentDescription ?: it.text }.distinct().take(40)}")
            Thread.sleep(100)
        }
    }

    private fun nodes(): List<AccessibilityNodeInfo> {
        val out = ArrayList<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo?) {
            if (node == null) return
            out += node
            for (i in 0 until node.childCount) walk(node.getChild(i))
        }
        instrumentation.uiAutomation.forgetTree()
        walk(instrumentation.uiAutomation.rootInActiveWindow)
        return out
    }

    private fun appOf(activity: Activity) = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(activity) as AppState

    private fun resumed(): Activity? {
        var found: Activity? = null
        instrumentation.runOnMainSync { found = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).firstOrNull() }
        return found
    }

    private fun capture(name: String): Bitmap {
        val picture = checkNotNull(instrumentation.uiAutomation.takeScreenshot()) { "no capture" }
        File(shots, "criteria-${android.os.Build.MODEL}-$name.png").outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return picture.copy(Bitmap.Config.ARGB_8888, false)
    }

    /** The button at the end of the first episode's row. */
    private fun more() = nodes().firstOrNull { it.contentDescription?.startsWith("More for 1.") == true }

    /** The first episode's description, which only its sheet has. */
    private fun described() = nodes().any { it.isVisibleToUser && (it.text ?: it.contentDescription)?.toString().orEmpty().contains(about) }

    /** The first episode's button, scrolled to: it may be below the window's lower edge. */
    private fun reached(): AccessibilityNodeInfo {
        until("the first episode's button") {
            more() != null || run {
                nodes().filter { it.isScrollable }.maxByOrNull { android.graphics.Rect().also(it::getBoundsInScreen).height() }?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
                Thread.sleep(400)
                false
            }
        }
        return more()!!
    }

    @Test
    fun anOpenDescriptionStaysOpenWhenTheDeviceIsTurned() {
        assumeTrue("a phone's list", context.resources.configuration.smallestScreenWidthDp < 600 && !context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK))
        // Read before the test turns it: a phone whose own setting keeps it upright would, unfrozen, follow its sensor for the rest of the run.
        val turns = Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1) == 1
        val server = DescribedShow()
        var activity: Activity? = null
        try {
            environment.library.addSource(server, "described-show")
            environment.registry.register(server)
            runBlocking { environment.pipeline.refresh(server.descriptor.id) }
            val show = environment.library.shows().first { it.item.title == "Harbour Wall" }.item.id
            activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            instrumentation.runOnMainSync { appOf(activity!!).navigator.open(Destination.Details(show)) }
            val button = reached()
            assertTrue(!described(), "what the episode is about is not in the list")
            (if (button.isClickable) button else button.parent).performAction(AccessibilityNodeInfo.ACTION_CLICK)
            until("the sheet with its description") { described() }
            capture("description-upright")

            instrumentation.uiAutomation.setRotation(UiAutomation.ROTATION_FREEZE_90)
            until("the window on its side") { context.resources.displayMetrics.run { widthPixels > heightPixels } || resumed()!!.window.decorView.run { width > height } }
            Thread.sleep(1_000)
            until("the sheet still open on its side") { described() }
            capture("description-on-its-side")
            instrumentation.uiAutomation.setRotation(UiAutomation.ROTATION_FREEZE_0)
            until("the window upright") { resumed()?.window?.decorView?.run { height > width } == true }
            Thread.sleep(1_000)
            until("and upright again") { described() }
        } finally {
            instrumentation.uiAutomation.setRotation(if (turns) UiAutomation.ROTATION_UNFREEZE else UiAutomation.ROTATION_FREEZE_0)
            instrumentation.runOnMainSync { activity?.finish() }
            environment.library.removeSource(server.descriptor.id)
        }
    }

    @Test
    fun theChosenBackgroundIsBehindTheSubtitlesOnTheScreen() {
        val directory = File(context.filesDir, "background-${System.nanoTime()}").also { it.mkdirs() }
        val film = File(directory, "Slate Quarry (2024)/Slate.Quarry.2024.mp4").also { it.parentFile.mkdirs() }
        instrumentation.context.assets.open("clip.mp4").use { input -> film.outputStream().use(input::copyTo) }
        File(film.parentFile, "Slate.Quarry.2024.en.srt").writeText("1\n00:00:01,000 --> 00:02:30,000\nA line that lasts a long while.\n\n")
        val folder = DocumentTreeSource(FolderTree(directory), "test://background", "Background")
        var activity: Activity? = null
        var app: AppState? = null
        try {
            environment.library.addSource(folder, "test://background")
            environment.registry.register(folder)
            runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
            val movie = environment.library.movies().single { it.item.title == "Slate Quarry" }.item.id
            activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            app = appOf(activity)
            instrumentation.runOnMainSync { app.play(movie) }
            until("the film to play") { app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 1_500 && it.subtitleTracks.isNotEmpty() } == true }
            val playback = app.playback!!
            val track = playback.state.value.subtitleTracks.first().id
            instrumentation.runOnMainSync { playback.selectSubtitle(track); app.setSubtitleStyle(SubtitleStyle.DEFAULT) }
            until("the subtitle") { playback.state.value.selectedSubtitleId == track }
            // The player's own bar goes after a few seconds: only the picture and the line are left.
            Thread.sleep(6_000)
            val plain = capture("subtitle-without-background").count(SubtitleColor.CYAN)
            instrumentation.runOnMainSync { app.setSubtitleStyle(SubtitleStyle.DEFAULT.copy(background = SubtitleColor.CYAN, backgroundOpacity = 100)) }
            Thread.sleep(1_500)
            val picture = capture("subtitle-with-background")
            val behind = picture.count(SubtitleColor.CYAN)
            // The film's own picture has a little of the colour.
            assertTrue(behind - plain > picture.width * picture.height / 400, "the background is on the screen: $plain points before, $behind after, of ${picture.width} x ${picture.height}")
        } finally {
            instrumentation.runOnMainSync { app?.setSubtitleStyle(SubtitleStyle.DEFAULT); activity?.finish() }
            Thread.sleep(500)
            environment.library.removeSource(folder.descriptor.id)
            directory.deleteRecursively()
        }
    }

    /** How many of the picture's points are [color], near enough for a screen's own colours. */
    private fun Bitmap.count(color: SubtitleColor): Int {
        val points = IntArray(width * height).also { getPixels(it, 0, width, 0, 0, width, height) }
        fun near(a: Int, shift: Int) = kotlin.math.abs((a shr shift and 0xFF) - (color.argb.toInt() shr shift and 0xFF)) <= 12
        return points.count { near(it, 16) && near(it, 8) && near(it, 0) }
    }
}
