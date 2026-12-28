package dev.reflux.ui

import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.testTag
import dev.reflux.ui.player.PlayerOverlay
import dev.reflux.ui.player.VideoStage
import dev.reflux.ui.player.rememberVideoPlacement
import dev.reflux.ui.state.PlayerPresentation
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.LocalNowMs
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import java.io.File
import kotlin.test.assertNotNull

/** The stand-in for a shell's video surface, for tests that ask where it is. */
internal const val VIDEO_SURFACE = "video-surface"

/** Where `-Preflux.screenshots=<dir>` asks rendered screens to be saved for visual review, if anywhere. */
private val screenshots: File? = System.getProperty("reflux.screenshots")?.takeIf { it.isNotBlank() }?.let(::File)

/**
 * Renders the real experience layer offscreen over [world], the way a shell does: the browsing screens,
 * and the player overlay above a stand-in for the video surface while something plays.
 */
@OptIn(ExperimentalTestApi::class)
internal fun screen(
    world: TestWorld,
    platform: FakePlatform = FakePlatform(),
    width: Int = 1440,
    height: Int = 900,
    density: Float = 1f,
    /** The system's text size, as Android hands it to the toolkit. */
    fontScale: Float = 1f,
    /** Around the whole application, for what a shell would provide: the system keyboard, for one. */
    around: @Composable (@Composable () -> Unit) -> Unit = { it() },
    /** The system's bars around the window, as an edge-to-edge shell passes them. */
    bars: SystemBars = SystemBars.None,
    /** What keeps the player's controls clear of a cutout, as an Android shell passes it (`PlayerOverlay`'s `safe`). */
    playerSafe: Modifier = Modifier,
    /** The on-screen keyboard's room, as an Android shell passes it (`RefluxApp`'s `keyboard`). */
    keyboard: Modifier = Modifier,
    /** Where library reads run: a slow one shows what a large library looks like while it is read. */
    background: kotlinx.coroutines.CoroutineDispatcher = kotlinx.coroutines.Dispatchers.Default,
    /** A flat colour for the stand-in video, where a render wants a known bright or dark frame; null is the usual gradient. */
    frame: Color? = null,
    /** What the stand-in video shows, where a render wants a film's picture behind the player; null is [frame] or the gradient. */
    picture: androidx.compose.ui.graphics.ImageBitmap? = null,
    block: DesktopComposeUiTest.(AppState) -> Unit,
) = runDesktopComposeUiTest((width * density).toInt(), (height * density).toInt()) {
    val work = BackgroundWork(background)
    paintsWhenRead(work)
    var app: AppState? = null
    setContent {
        val scope = rememberCoroutineScope()
        val state = remember { AppState(world.library, world.pipeline, world.registry::resolve, platform, scope, work).also { app = it } }
        // [width] and [height] are the canvas the layout sees; a denser screen only draws it with more pixels.
        CompositionLocalProvider(
            LocalDensity provides Density(density, fontScale),
            // What waits on the test's clock reads the test's clock (B-044).
            LocalNowMs provides { mainClock.currentTime },
        ) {
            around {
                Box(Modifier.fillMaxSize()) {
                    RefluxApp(state, bars = bars, keyboard = keyboard)
                    state.playback?.let { session ->
                        // As a shell does: one video surface, placed where the experience layer says, with the full
                        // player's controls over it only while it is the whole window.
                        val placement = rememberVideoPlacement(state)
                        VideoStage(placement, Modifier.fillMaxSize()) {
                            Box(Modifier.fillMaxSize().background(Brush.linearGradient(if (picture != null) listOf(Color.Black, Color.Black) else if (frame != null) listOf(frame, frame) else listOf(Color(0xFF5A3E2B), Color(0xFF0E1A2B)))).testTag(VIDEO_SURFACE)) {
                                picture?.let { androidx.compose.foundation.Image(it, null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Fit) }
                            }
                        }
                        if (session.presentation == PlayerPresentation.FULL && placement.full) PlayerOverlay(state, session, safe = playerSafe)
                    }
                }
            }
        }
    }
    waitForIdle()
    block(app!!)
}

/**
 * The six sizes a page is reviewed at (UX-22, accepted 2026-12-13), in dp, with the form factor Reflux lays each out for. A large
 * tablet is as wide as a small desktop and has its layout, the sidebar; what tells them apart here is only the size. A render is
 * the toolkit's own drawing on a computer: it shows layout, not a device's screen, its fonts, its bars or its speed.
 */
internal enum class ReviewSize(val width: Int, val height: Int, val form: dev.reflux.design.FormFactor, val density: Float = 1f) {
    PHONE(360, 780, dev.reflux.design.FormFactor.PHONE),
    PHONE_ON_ITS_SIDE(780, 360, dev.reflux.design.FormFactor.PHONE),
    SMALL_TABLET(960, 600, dev.reflux.design.FormFactor.TABLET),
    LARGE_TABLET(1280, 800, dev.reflux.design.FormFactor.DESKTOP),
    DESKTOP(1440, 900, dev.reflux.design.FormFactor.DESKTOP),
    TELEVISION(960, 540, dev.reflux.design.FormFactor.TV, density = 2f);

    val television: Boolean get() = this == TELEVISION

    /** Pixels to one of Reflux's own dp at 100 %. */
    val dp: Float get() = if (television) TV_DP else density
}

/** Renders [content] by itself in Reflux's theme, as [platform] and the size would have it: one component, not a page. */
@OptIn(ExperimentalTestApi::class)
internal fun component(
    platform: FakePlatform = FakePlatform(), width: Int = 800, height: Int = 600, density: Float = 1f, fontScale: Float = 1f,
    content: @Composable (AppState) -> Unit, block: DesktopComposeUiTest.(AppState) -> Unit,
) = runDesktopComposeUiTest((width * density).toInt(), (height * density).toInt()) {
    val work = BackgroundWork(kotlinx.coroutines.Dispatchers.Default)
    paintsWhenRead(work)
    val world = TestWorld(metadata = false)
    var app: AppState? = null
    setContent {
        val scope = rememberCoroutineScope()
        val state = remember { AppState(world.library, world.pipeline, world.registry::resolve, platform, scope, work).also { app = it } }
        CompositionLocalProvider(LocalDensity provides Density(density, fontScale), LocalNowMs provides { mainClock.currentTime }) {
            RefluxTheme(state) { content(state) }
        }
    }
    waitForIdle()
    block(app!!)
}

internal fun populated(metadata: Boolean = true) = TestWorld(metadata).also { runBlocking { it.populate() } }

/**
 * How long a screen may take to get somewhere. Generous on purpose: these tests render every frame in
 * software, and a loaded CI machine is many times slower than a desktop. Nothing waits this long when it works.
 */
private const val PATIENCE_MS = 30_000L

@OptIn(ExperimentalTestApi::class)
/** One category of Settings, above the page of categories it is chosen from. */
internal fun DesktopComposeUiTest.openSettings(app: dev.reflux.ui.state.AppState, category: dev.reflux.ui.state.SettingsCategory) {
    runOnIdle {
        app.go(dev.reflux.ui.state.Destination.Settings)
        app.navigator.open(dev.reflux.ui.state.Destination.SettingsPage(category))
    }
    await("${category.title}'s settings") { app.navigator.current == dev.reflux.ui.state.Destination.SettingsPage(category) }
    awaitText(category.title)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
internal fun DesktopComposeUiTest.awaitText(text: String) =
    waitUntil("\"$text\" to appear", PATIENCE_MS) { saysAnywhere(text) }

/** Whether [text] is on a node, or in the description of one (a card says its title and caption as one stop). */
@OptIn(ExperimentalTestApi::class)
internal fun DesktopComposeUiTest.saysAnywhere(text: String): Boolean =
    onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() || onAllNodesWithContentDescription(text, substring = true).fetchSemanticsNodes().isNotEmpty()

/** Whether button prompts are on screen that say [text]; they are for the eye, and are not in the tree as words. */
@OptIn(ExperimentalTestApi::class)
internal fun DesktopComposeUiTest.prompted(text: String): Boolean =
    onAllNodes(SemanticsMatcher("prompts") { it.config.getOrNull(SemanticsProperties.TestTag)?.let { tag -> tag.startsWith("prompts:") && text in tag } == true }).fetchSemanticsNodes().isNotEmpty()

/** Waits for [condition]; [state] describes what was seen instead, for the failure message. */
@OptIn(ExperimentalTestApi::class)
internal fun DesktopComposeUiTest.await(what: String, state: () -> Any? = { null }, condition: () -> Boolean) {
    try {
        waitUntil(what, PATIENCE_MS, condition)
    } catch (e: ComposeTimeoutException) {
        throw AssertionError("Timed out waiting for $what" + (state()?.let { ". Instead: $it" } ?: ""), e)
    }
}

/** Saves what is on screen as `<name>.png` when screenshots were requested. */
@OptIn(ExperimentalTestApi::class)
internal fun DesktopComposeUiTest.save(name: String) {
    waitForIdle()
    val directory = screenshots ?: return
    directory.mkdirs()
    val png = Image.makeFromBitmap(captureToImage().asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)
    File(directory, "$name.png").writeBytes(assertNotNull(png).bytes)
}

/**
 * The first [text], scrolled clear of a phone's navigation bar. A scroll to a node brings it into the page's list, which runs on
 * under the bar (the page is seen through it), and a finger there presses the bar: the page is scrolled on by what the bar covers.
 */
@OptIn(ExperimentalTestApi::class)
internal fun DesktopComposeUiTest.clearOfTheBar(text: String): androidx.compose.ui.test.SemanticsNodeInteraction {
    val pageList = androidx.compose.ui.test.SemanticsMatcher("the page's list") {
        androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange in it.config && androidx.compose.ui.semantics.SemanticsProperties.CollectionInfo in it.config
    }
    fun wanted() = onAllNodes(androidx.compose.ui.test.hasText(text))[0]
    wanted().performScrollTo()
    waitForIdle()
    val list = onNode(pageList).fetchSemanticsNode()
    val barTop = onAllNodes(androidx.compose.ui.test.hasClickAction()).fetchSemanticsNodes()
        .filter { node -> generateSequence(node) { it.parent }.none { it.id == list.id } && node.boundsInRoot.top > list.boundsInRoot.height * 0.8f }
        .minOfOrNull { it.boundsInRoot.top } ?: return wanted()
    val covered = wanted().fetchSemanticsNode().boundsInRoot.bottom - barTop
    if (covered > 0f) {
        onNode(pageList).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.ScrollBy) { it(0f, covered + 16f) }
        waitForIdle()
    }
    return wanted()
}

/** Removal of the finished copy [name], from its menu on the Downloads page; the question it asks is open afterwards. */
@OptIn(ExperimentalTestApi::class)
internal fun DesktopComposeUiTest.askToRemoveCopy(name: String) {
    onNodeWithContentDescription("Options for $name").performScrollTo().performClick()
    waitUntil(timeoutMillis = 30_000) { onAllNodesWithContentDescription("Remove from this device").fetchSemanticsNodes().isNotEmpty() }
    onNodeWithContentDescription("Remove from this device").performClick()
}
