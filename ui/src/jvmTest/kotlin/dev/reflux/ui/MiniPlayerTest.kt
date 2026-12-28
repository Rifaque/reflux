package dev.reflux.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.graphics.toPixelMap
import dev.reflux.ui.player.VideoStage
import dev.reflux.ui.player.rememberVideoPlacement
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.Key
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.design.AdaptiveLayout
import dev.reflux.design.DockStyle
import dev.reflux.design.NavigationStyle
import dev.reflux.library.createProfile
import dev.reflux.ui.state.AccessibilityPreferences
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.PlayerPresentation
import dev.reflux.ui.state.VideoFrame
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The mini-player on screen (docs/product/NAVIGATION.md, section 8): what is playing, in the navigation's dock, while the
 * page stays the viewer's. One session's other presentation, in every window that has a dock, with a meaning to
 * assistive technology and to a keyboard, and nowhere a device has no dock.
 */
@OptIn(ExperimentalTestApi::class)
class MiniPlayerTest {
    private fun docking() = FakePlatform(docksVideo = true)

    private val dock = SemanticsMatcher("the mini-player") { it.config.getOrNull(SemanticsProperties.PaneTitle) == "Mini player" }
    private fun inDock(description: String) = hasContentDescription(description) and hasAnyAncestor(dock)

    private fun DesktopComposeUiTest.exists(matcher: SemanticsMatcher) = onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.exists(description: String) = onAllNodesWithContentDescription(description).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.node(matcher: SemanticsMatcher): SemanticsNode = onNode(matcher).fetchSemanticsNode()

    /**
     * B-370: one movement, however the dock is laid out meanwhile: the system's bars that come back beside a mini-player move it at every
     * frame of their own, and each time the picture set out anew, slowly, as if it had stopped on the way.
     */
    @Test
    fun aDockThatIsLaidOutAgainMeanwhileDoesNotHoldThePictureUp() = screen(populated(), docking()) { app ->
        awaitText("Recently Added")
        val platform = app.platform as FakePlatform
        playing(app, platform)
        fun followed(moves: Boolean, change: () -> Unit): List<Rect> {
            mainClock.autoAdvance = false
            runOnUiThread(change)
            val seen = mutableListOf(video())
            repeat(26) { frame ->
                mainClock.advanceTimeByFrame()
                if (moves && frame in 4..14) runOnUiThread { app.dockSlot = app.dockSlot?.translate(0f, -3f) }
                seen += video()
            }
            mainClock.autoAdvance = true
            waitForIdle()
            return seen
        }
        for (moves in listOf(false, true)) {
            val away = followed(moves) { assertTrue(app.playback!!.collapse()) }
            // As wide as it is between the window and the dock, which is as far along as it is.
            val steps = away.map { it.width }.zipWithNext { a, b -> a - b }
            assertTrue(steps.all { it >= -0.5f }, "one way (moves $moves): ${away.map { it.width }}")
            assertTrue(away.map { it.width }.takeLast(4).distinct().size == 1, "and there in its own time (moves $moves): ${away.map { it.width }}")
            val going = steps.dropWhile { it < 1f }.dropLastWhile { it < 1f }
            assertTrue(going.all { it > 0.5f }, "without stopping on the way (moves $moves): $steps")
            val back = followed(moves = false) { app.playback!!.expand() }
            assertTrue(back.map { it.width }.zipWithNext().all { (a, b) -> b >= a - 0.5f } && back.last().width == 1440f, "back (moves $moves): ${back.map { it.width }}")
            assertTrue(back.count { it.width > 420f && it.width < 1439f } > 5, "and it is seen to come: ${back.map { it.width }}")
        }
    }

    /** Where the stand-in for the shell's video surface is, whether or not it is inside the window. */
    private fun DesktopComposeUiTest.video(): Rect = onNode(hasTestTag(VIDEO_SURFACE)).fetchSemanticsNode().let { Rect(it.positionInRoot, androidx.compose.ui.geometry.Size(it.size.width.toFloat(), it.size.height.toFloat())) }

    private fun DesktopComposeUiTest.playing(app: AppState, platform: FakePlatform, title: String = "Heat") {
        runOnIdle { app.play(app.library.movies().first { it.item.title == title }.item.id) }
        await("the player") { platform.players.isNotEmpty() && app.playback != null }
        await("the timeline") { exists("Timeline") }
    }

    private fun DesktopComposeUiTest.docked(app: AppState, platform: FakePlatform, title: String = "Heat") {
        playing(app, platform, title)
        runOnIdle { assertTrue(app.playback!!.collapse()) }
        await("the mini-player") { exists(dock) && app.videoFrame is VideoFrame.Docked }
        waitForIdle()
    }

    private fun near(a: Rect, b: Rect, tolerance: Float = 1.5f) =
        kotlin.math.abs(a.left - b.left) <= tolerance && kotlin.math.abs(a.top - b.top) <= tolerance && kotlin.math.abs(a.right - b.right) <= tolerance && kotlin.math.abs(a.bottom - b.bottom) <= tolerance

    @Test
    fun thePlayerStepsAsideIntoTheDockAndComesBack() {
        val platform = docking()
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            playing(app, platform)
            val session = app.playback!!
            assertTrue(near(video(), Rect(0f, 0f, 1440f, 900f)), "the picture is the whole window: ${video()}")
            assertFalse(saysAnywhere("Recently Added"), "and the page behind the player is not there")
            save("mini-player-full")

            onNodeWithContentDescription("Minimize player").performClick()
            await("the mini-player") { exists(dock) && app.videoFrame is VideoFrame.Docked }
            waitForIdle()
            assertSame(session, app.playback)
            assertEquals(PlayerPresentation.MINI, session.presentation)
            assertEquals(1, platform.players.size)
            // The picture is where the dock's picture box is, in the page's bottom corner, and the page is back.
            val picture = node(inDock("Heat, 1995")).boundsInRoot
            assertTrue(near(video(), picture), "the picture ${video()} is in the dock's box $picture")
            assertTrue(picture.left > 1440 / 2 && picture.top > 900 / 2 && picture.right < 1440 && picture.bottom < 900, "in the bottom corner: $picture")
            assertTrue(saysAnywhere("Recently Added"), "the page is the viewer's again")
            assertFalse(exists("Timeline"), "the full player's controls are gone with it")
            save("mini-player-desktop")

            // The picture is the way back.
            onNode(inDock("Heat, 1995")).performSemanticsAction(SemanticsActions.OnClick)
            await("the player back") { exists("Timeline") }
            assertSame(session, app.playback)
            assertEquals(PlayerPresentation.FULL, session.presentation)
            assertTrue(near(video(), Rect(0f, 0f, 1440f, 900f)))
            assertFalse(exists(dock))
            assertEquals(1, platform.players.size, "one engine throughout")
        }
    }

    @Test
    fun theDockOperatesTheSessionItShows() {
        val platform = docking()
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            docked(app, platform)
            val player = platform.players.single()
            onNode(inDock("Pause")).performClick()
            await("paused") { player.state.value.status == PlayerStatus.PAUSED }
            await("the button to say Play") { exists(inDock("Play")) }
            // How it stands is part of what the one stop says.
            assertEquals("Paused", node(inDock("Heat, 1995")).config.getOrNull(SemanticsProperties.StateDescription))
            onNode(inDock("Play")).performClick()
            await("playing") { player.state.value.status == PlayerStatus.PLAYING }
            onNode(inDock("Stop playing")).performClick()
            await("the player to be gone") { app.playback == null && !exists(dock) }
            // The engine is let go after the session has gone, off the interface's thread (B-113): waited for, not assumed.
            await("the engine closed") { player.closed }
        }
    }

    /** B-090: the page's Back, clicked as soon as anyone can after the dock's Stop, is not lost to what is still going. */
    @Test
    fun backRightAfterTheDocksStopGoesBack() {
        val platform = docking()
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            val film = app.library.movies().first { it.item.title == "Heat" }.item.id
            for (frames in listOf(0, 1, 2, 3, 5, 8, 12, 16, 24, 40)) {
                runOnIdle { app.navigator.open(Destination.Details(film)) }
                await("details") { onAllNodesWithContentDescription("Back").fetchSemanticsNodes().isNotEmpty() && app.navigator.current is Destination.Details }
                docked(app, platform)
                mainClock.advanceTimeBy(1_000)
                waitForIdle()
                mainClock.autoAdvance = false
                onNode(inDock("Stop playing")).performMouseInput { moveTo(center); press(); release() }
                repeat(frames) { mainClock.advanceTimeByFrame() }
                onAllNodesWithContentDescription("Back")[0].performMouseInput { moveTo(center); press(); release() }
                mainClock.autoAdvance = true
                await("Home, Back clicked $frames frames after Stop") { app.playback == null && app.navigator.current == Destination.Home }
            }
        }
    }

    /** Another film played from the dock: the one that ends is out of sight until its engine has gone, and only the new one is across the window (V4). */
    @Test
    fun aDockedFilmThatGivesWayToAnotherIsNotOverThePageAsItGoes() {
        val platform = docking()
        var shell by mutableStateOf<AppState?>(null)
        val seen = mutableListOf<Pair<Boolean, Rect>>()
        screen(populated(), platform, around = { content ->
            content()
            shell?.let { app ->
                VideoStage(rememberVideoPlacement(app, travels = false), Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().onGloballyPositioned { seen += (app.playback == null) to Rect(it.positionInWindow(), it.size.toSize()) })
                }
            }
        }) { app ->
            val whole = Rect(0f, 0f, 1440f, 900f) // the harness's window
            awaitText("Recently Added")
            runOnIdle { shell = app }
            docked(app, platform)
            waitForIdle()
            seen.clear()
            val gate = kotlinx.coroutines.CompletableDeferred<Unit>().also { platform.releaseGate = it }
            runOnIdle { app.play(app.library.movies().first { it.item.title == "Dune" }.item.id) }
            await("the first to be ending") { app.playback == null }
            mainClock.advanceTimeBy(600)
            waitForIdle()
            val over = seen.filter { (ended, at) -> ended && at.overlaps(whole) }
            assertTrue(over.isEmpty(), "over the page while its engine goes: $over")
            runOnIdle { gate.complete(Unit) }
            await("the other") { app.playback != null && platform.players.size == 2 }
            await("the timeline") { exists("Timeline") }
            waitForIdle()
            assertEquals(whole, seen.last().second, "and the other is across the window")
        }
    }

    /** B-115: Quick View is over the page, and over the dock on it: the picture, a surface above everything, is not over Quick View. */
    @Test
    fun thePictureIsNotOverQuickView() {
        val platform = docking()
        screen(populated(), platform, width = 900, height = 600) { app ->
            awaitText("Recently Added")
            docked(app, platform)
            val slot = app.videoFrame
            runOnIdle { app.openQuickView(app.library.movies().first { it.item.title == "Dune" }.item.id) }
            await("Quick View") { onAllNodes(SemanticsMatcher("Quick view") { it.config.getOrNull(SemanticsProperties.PaneTitle) == "Quick view" }).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            assertEquals(VideoFrame.Hidden, app.videoFrame)
            assertFalse(video().overlaps(Rect(0f, 0f, 900f, 600f)), "the picture is out of sight: ${video()}")
            assertEquals(PlayerStatus.PLAYING, platform.players.single().state.value.status, "and plays on")
            runOnIdle { app.closeQuickView() }
            waitForIdle()
            assertEquals(slot, app.videoFrame, "in the dock again")
            assertTrue(video().overlaps(Rect(0f, 0f, 900f, 600f)))
        }
    }

    /**
     * B-113: the same at the end of a full player, which nothing puts in a dock first. Closed by the viewer, or its film over:
     * the surface is out of sight from the first layout the page is back in, and never over it.
     */
    @Test
    fun theSurfaceOfAFullPlayerThatEndedIsNeverOverThePage() {
        val platform = docking()
        var shell by mutableStateOf<AppState?>(null)
        val seen = mutableListOf<Pair<Boolean, Rect>>()
        screen(populated(), platform, around = { content ->
            content()
            shell?.let { app ->
                VideoStage(rememberVideoPlacement(app, travels = false), Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().onGloballyPositioned { seen += (app.playback != null || app.makingEngine) to Rect(it.positionInWindow(), it.size.toSize()) })
                }
            }
        }) { app ->
            val whole = Rect(0f, 0f, 1440f, 900f) // the harness's window
            awaitText("Recently Added")
            runOnIdle { shell = app }
            for (way in listOf("closed", "its film over")) {
                playing(app, platform)
                waitForIdle()
                assertEquals(whole, seen.last().second, "across the window while it plays ($way)")
                seen.clear()
                mainClock.autoAdvance = false
                when (way) {
                    "closed" -> runOnUiThread { app.playback!!.close() }
                    else -> runOnUiThread { platform.players.last().end() }
                }
                repeat(60) { mainClock.advanceTimeByFrame() }
                mainClock.autoAdvance = true
                await("the playback to end ($way)") { app.playback == null }
                waitForIdle()
                val over = seen.filter { (plays, at) -> !plays && at.overlaps(whole) }
                assertTrue(over.isEmpty(), "$way: over the page after it ended: $over")
                assertTrue(seen.isNotEmpty() && !seen.last().second.overlaps(whole), "$way: out of sight: ${seen.lastOrNull()}")
                seen.clear()
            }
        }
    }

    /**
     * B-090: a shell keeps its video surface until the engine has let go of it, a moment after the dock's Stop, and a native one
     * takes every click where it is. It stays in the dock or goes out of sight: never over the page. The next playback is across
     * the whole window from its first layout, as ever.
     */
    @Test
    fun theSurfaceOfAPlaybackEndedInTheDockIsNeverOverThePage() {
        val platform = docking()
        var shell by mutableStateOf<AppState?>(null)
        val seen = mutableListOf<Rect>()
        screen(populated(), platform, around = { content ->
            content()
            shell?.let { app ->
                // As the desktop's: kept whatever plays, and put where it belongs in one move.
                VideoStage(rememberVideoPlacement(app, travels = false), Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().onGloballyPositioned { seen += Rect(it.positionInWindow(), it.size.toSize()) })
                }
            }
        }) { app ->
            awaitText("Recently Added")
            runOnIdle { shell = app }
            for (round in 1..3) {
                docked(app, platform)
                mainClock.advanceTimeBy(1_000)
                waitForIdle()
                val dock = runOnIdle { app.dockSlot }!!
                val whole = Rect(0f, 0f, 1440f, 900f) // the harness's window
                assertEquals(dock.width, seen.last().width, 1.5f, "in the dock before Stop, round $round")
                seen.clear()
                mainClock.autoAdvance = false
                onNode(inDock("Stop playing")).performMouseInput { moveTo(center); press(); release() }
                repeat(60) { mainClock.advanceTimeByFrame() }
                mainClock.autoAdvance = true
                await("the playback to end") { app.playback == null }
                waitForIdle()
                val over = seen.filter { it.overlaps(whole) && it.width > dock.width + 2 }
                assertTrue(over.isEmpty(), "round $round: over the page after Stop: $over (dock $dock)")
                assertTrue(seen.isNotEmpty() && !seen.last().overlaps(whole), "round $round: out of sight after Stop: ${seen.lastOrNull()}")
                seen.clear()
                val film = app.library.movies().first { it.item.title == "Heat" }.item.id
                runOnIdle { app.play(film) }
                await("a new playback") { app.playback != null }
                waitForIdle()
                assertTrue(seen.isNotEmpty() && seen.all { it == whole }, "round $round: a new playback is across the window: $seen")
                runOnIdle { app.playback?.close() }
                await("it to end") { app.playback == null }
                seen.clear()
            }
        }
    }

    @Test
    fun itMeansSomethingToAssistiveTechnology() {
        val platform = docking()
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            docked(app, platform)
            // One named part of the screen, with three stops: what is playing (the way back), play or pause, stop.
            val picture = node(inDock("Heat, 1995"))
            assertEquals(Role.Button, picture.config.getOrNull(SemanticsProperties.Role))
            assertEquals("return to the player", picture.config.getOrNull(SemanticsActions.OnClick)?.label)
            for (name in listOf("Pause", "Stop playing")) {
                assertEquals(Role.Button, node(inDock(name)).config.getOrNull(SemanticsProperties.Role), name)
            }
            val stops = onAllNodes(hasAnyAncestor(dock)).fetchSemanticsNodes().filter { it.config.contains(SemanticsActions.OnClick) }
            assertEquals(3, stops.size, "three stops: ${stops.map { it.config.getOrNull(SemanticsProperties.ContentDescription) }}")
            // Every one of them takes a keyboard's and a controller's focus.
            assertTrue(stops.all { it.config.contains(SemanticsProperties.Focused) }, "each can be focused")
            // The page beside it is not inert, and the navigation is where it was.
            assertTrue(exists(destination("Movies")))

            // What needs the viewer is said as it happens, from a node that was already there.
            runOnIdle { platform.players.single().fail("boom") }
            val said = SemanticsMatcher("says Playback stopped") {
                it.config.getOrNull(SemanticsProperties.LiveRegion) != null && it.config.getOrNull(SemanticsProperties.Text)?.any { text -> text.text == "Playback stopped" } == true
            }
            await("the failure to be said") { exists(said and hasAnyAncestor(dock)) }
            assertEquals("Playback stopped", node(inDock("Heat, 1995")).config.getOrNull(SemanticsProperties.StateDescription))
        }
    }

    @Test
    fun aDeviceWithoutADockHasNoMiniPlayer() {
        val plain = FakePlatform()
        screen(populated(), plain) { app ->
            awaitText("Recently Added")
            playing(app, plain)
            assertFalse(exists("Minimize player"), "nothing offers what the shell cannot do")
        }
        // A television's player is the whole screen, whatever its shell can do with a surface.
        val tv = FakePlatform(television = true, docksVideo = true)
        television(populated(), tv) { app ->
            awaitText("Recently Added")
            runOnIdle { app.play(app.library.movies().first { it.item.title == "Heat" }.item.id) }
            await("the player") { app.playback != null && exists("Timeline") }
            assertFalse(exists("Minimize player"))
            runOnIdle { app.onKey(Key.I) }
            waitForIdle()
            assertEquals(PlayerPresentation.FULL, app.playback?.presentation)
            assertFalse(exists(dock))
        }
    }

    @Test
    fun everyWindowWithADockShowsItClearOfTheNavigation() {
        // By window class, not by device: a phone upright and on its side, a tablet, a small and a large desktop window.
        for ((width, height) in listOf(412 to 915, 915 to 412, 640 to 800, 800 to 1280, 1100 to 800, 1280 to 720, 1920 to 1080)) {
            val platform = docking()
            screen(populated(), platform, width = width, height = height) { app ->
                await("the library") { exists(destination("Home")) }
                runOnIdle { app.onSignal(InputSignal.Touch) }
                docked(app, platform)
                val layout = AdaptiveLayout.profile(width.toFloat(), height.toFloat(), false, app.input.modality)
                val spec = assertNotNull(layout.dock)
                val whole = Rect(0f, 0f, width.toFloat(), height.toFloat())
                val box = node(dock).boundsInRoot
                val picture = node(inDock("Heat, 1995")).boundsInRoot
                val what = "${width}x$height (${layout.navigation})"
                assertTrue(box.left >= 0 && box.top >= 0 && box.right <= whole.right && box.bottom <= whole.bottom, "the dock is inside the window at $what: $box")
                assertTrue(near(video(), picture), "the picture is in its box at $what: ${video()} against $picture")
                assertEquals(16f / 9f, picture.width / picture.height, 0.02f, "the box is the shape of a picture at $what")
                // Never over the destinations, wherever they are.
                val destinations = listOf("Home", "Movies", "Shows", "Search").map { node(destination(it)).boundsInRoot }
                assertTrue(destinations.none { it.overlaps(box) }, "the dock is clear of the destinations at $what: $box against $destinations")
                if (layout.navigation == NavigationStyle.BOTTOM_BAR) {
                    assertEquals(DockStyle.BAR, spec.style)
                    assertTrue(box.bottom <= destinations.minOf { it.top }, "above the phone's bar: $box")
                } else {
                    assertTrue(box.left > destinations.maxOf { it.right }, "beside the navigation, in the page: $box")
                    assertTrue(whole.right - box.right <= 32f && whole.bottom - box.bottom <= 32f, "in the bottom corner at $what: $box")
                }
                // A finger gets 48 dp.
                for (name in listOf("Pause", "Stop playing")) {
                    val button = node(inDock(name)).boundsInRoot
                    assertTrue(button.width >= 48f && button.height >= 48f, "$name is ${button.width} x ${button.height} at $what")
                    assertTrue(button.right <= box.right && button.bottom <= box.bottom, "$name is inside the dock at $what")
                }
                save("mini-player-${width}x$height")
            }
        }
    }

    @Test
    fun aLargeTextSizeGrowsTheDockInsideTheWindow() {
        for ((width, height) in listOf(412 to 915, 1440 to 900)) {
            val platform = docking()
            screen(populated(), platform, width = width, height = height, fontScale = 2f) { app ->
                await("the library") { exists(destination("Home")) }
                docked(app, platform)
                val box = node(dock).boundsInRoot
                assertTrue(box.left >= 0 && box.right <= width && box.top >= 0 && box.bottom <= height, "inside the window at 200%: $box")
                for (name in listOf("Heat, 1995", "Pause", "Stop playing")) assertTrue(exists(inDock(name)), "$name is still there at 200%")
                assertTrue(near(video(), node(inDock("Heat, 1995")).boundsInRoot), "and the picture is still in its box")
                save("mini-player-${width}x$height-text-200")
            }
        }
    }

    @Test
    fun withMotionReducedThePictureIsWhereItBelongsAtOnce() {
        val platform = docking()
        platform.accessibility = AccessibilityPreferences(reduceMotion = true)
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            playing(app, platform)
            mainClock.autoAdvance = false
            runOnIdle { app.playback!!.collapse() }
            // A few frames: enough for the dock to be laid out, far too few for anything to travel.
            repeat(4) { mainClock.advanceTimeByFrame() }
            waitForIdle()
            assertTrue(app.videoFrame is VideoFrame.Docked)
            assertTrue(near(video(), node(inDock("Heat, 1995")).boundsInRoot), "no journey: ${video()}")
            runOnIdle { app.playback!!.expand() }
            repeat(4) { mainClock.advanceTimeByFrame() }
            waitForIdle()
            assertTrue(near(video(), Rect(0f, 0f, 1440f, 900f)), "and none back: ${video()}")
        }
    }

    @Test
    fun whatCoversThePageTakesThePictureOutOfSight() {
        val offline = OfflineWorld()
        val platform = FakePlatform(docksVideo = true, offline = offline.offline)
        screen(offline.world, platform) { app ->
            await("the library") { exists(destination("Home")) }
            runOnIdle { app.play(app.library.movies().first().item.id) }
            await("the player") { app.playback != null && exists("Timeline") }
            runOnIdle { app.playback!!.collapse() }
            await("the mini-player") { exists(dock) && app.videoFrame is VideoFrame.Docked }
            val player = platform.players.single()

            // A sheet over the page: a native surface would show through it, so the surface leaves the window. The
            // dock stays, without its picture, and is not there for assistive technology while the sheet has the screen.
            runOnIdle { app.offlineOpen = true }
            await("the picture out of sight") { app.videoFrame == VideoFrame.Hidden && video().right <= 0f }
            assertEquals(PlayerStatus.PLAYING, player.state.value.status, "it plays on")
            assertFalse(exists(inDock("Stop playing")), "what is under the sheet is not a stop")
            runOnIdle { app.offlineOpen = false }
            await("the picture back in its box") { app.videoFrame is VideoFrame.Docked && exists(inDock("Stop playing")) }
            waitForIdle()
            assertTrue(near(video(), node(inDock(app.playback!!.title + ", " + app.playback!!.subtitle)).boundsInRoot))
            assertEquals(1, platform.players.size)
        }
    }

    @Test
    fun askingWhoIsWatchingCoversTheDockToo() {
        val world = populated()
        world.library.createProfile("Sam")
        val platform = docking()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            docked(app, platform)
            runOnIdle { app.askWhoIsWatching() }
            awaitText("Who's watching?")
            await("the dock to be gone") { !exists(dock) && app.videoFrame == VideoFrame.Hidden }
            assertTrue(video().right <= 0f, "the picture is not left showing through the question")
            assertNotNull(app.playback)
        }
    }

    @Test
    fun aPageEndsClearOfTheDock() {
        val platform = docking()
        screen(populated(), platform, width = 412, height = 915) { app ->
            await("the library") { exists(destination("Home")) }
            runOnIdle { app.navigator.show(Destination.Movies) }
            await("the films") { onAllNodes(hasText("Movies") and SemanticsMatcher("a heading") { SemanticsProperties.Heading in it.config }).fetchSemanticsNodes().isNotEmpty() }
            docked(app, platform)
            // Notices are said above it, never over it.
            runOnIdle { app.notify("Its source isn't connected") }
            awaitText("Its source isn't connected")
            val notice = onAllNodesWithText("Its source isn't connected").fetchSemanticsNodes().first().boundsInRoot
            val box = node(dock).boundsInRoot
            assertFalse(notice.overlaps(box), "the notice $notice is clear of the dock $box")
            assertNull(app.watching)
        }
    }

    // A back gesture on its way (docs/engineering/PLAYER-SPEC.md, section 4.4) ---------------------------------------

    @Test
    fun aBackGestureInProgressShrinksThePictureAndNothingElseAndCancellingLetsItGo() {
        val platform = docking()
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            playing(app, platform)
            val session = app.playback!!
            val whole = Rect(0f, 0f, 1440f, 900f)
            assertTrue(near(video(), whole))

            runOnIdle { app.backPreview = 0.5f }
            waitForIdle()
            val half = video()
            assertTrue(half.width < whole.width && half.width > whole.width * 0.9f, "on its way: $half")
            assertTrue(kotlin.math.abs((half.left + half.right) / 2 - 720f) < 2f && kotlin.math.abs((half.top + half.bottom) / 2 - 450f) < 2f, "about its middle: $half")
            assertEquals(PlayerPresentation.FULL, session.presentation, "the session moves when the gesture completes")
            assertSame(session, app.watching)

            runOnIdle { app.backPreview = 1f }
            waitForIdle()
            assertTrue(near(video(), Rect(72f, 45f, 1368f, 855f)), "the end of the preview is the window at 90%: ${video()}")

            // Taken back: nothing was changed but the preview, so the picture is the whole window again and nothing else moved.
            runOnIdle { app.backPreview = null }
            waitForIdle()
            assertTrue(near(video(), whole), "restored: ${video()}")
            assertEquals(PlayerPresentation.FULL, session.presentation)
            assertSame(session, app.watching)
            assertEquals(1, platform.players.size)
        }
    }

    @Test
    fun aBackGestureThatIsCompletedStepsAsideIntoTheDock() {
        val platform = docking()
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            playing(app, platform)
            val session = app.playback!!
            runOnIdle {
                app.backPreview = 1f
                app.backPreview = null
                app.dispatch(SemanticAction.BACK)
            }
            await("the mini-player") { exists(dock) && app.videoFrame is VideoFrame.Docked }
            assertSame(session, app.playback)
            assertEquals(PlayerPresentation.MINI, session.presentation)
            assertEquals(1, platform.players.size)
        }
    }

    @Test
    fun withAControllerBMinimisesAndRtOrAHeldBClosesForGood() {
        // B-052, the owner's decision (2026-11-19): B in the full player still steps aside into the mini-player; then RT, or
        // B held, closes what plays (stopped, not hidden), the mini-player goes, and the page and its focus stay.
        val platform = docking()
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
            playing(app, platform)
            assertFalse(app.backWaitsForRelease, "in the full player, B is the player's at once")
            runOnIdle { app.onGamepadButton(GamepadButton.FACE_EAST, ControllerFamily.XBOX) }
            await("the mini-player") { exists(dock) && app.docked != null }
            waitForIdle()
            await("both ways to close it offered") { prompted("RT Close player") && prompted("old to close player") }
            assertTrue(app.backWaitsForRelease, "with the mini-player up, Back waits to see if it is held")
            // B's prompt is marked as one to hold, its ring empty; held, the ring fills over the hold; let go, it empties.
            assertTrue(prompted("|hold:B:0"), "B marked for holding, its ring empty")
            mainClock.autoAdvance = false
            runOnIdle { app.backHold(true) }
            mainClock.advanceTimeBy(dev.reflux.ui.state.BACK_HOLD_MS / 2)
            assertTrue(prompted("|hold:B:") && !prompted("|hold:B:0") && !prompted("|hold:B:100"), "half way, the ring part filled")
            save("mini-player-hold-half")
            mainClock.advanceTimeBy(dev.reflux.ui.state.BACK_HOLD_MS)
            mainClock.autoAdvance = true
            await("the ring full") { prompted("|hold:B:100") }
            save("mini-player-hold-full")
            runOnIdle { app.backHold(false) }
            await("the ring empty again") { prompted("|hold:B:0") }
            val page = app.navigator.current
            val player = platform.players.single()
            runOnIdle { assertTrue(app.onGamepadButton(GamepadButton.TRIGGER_RIGHT, ControllerFamily.XBOX)) }
            await("closed") { app.playback == null && !exists(dock) }
            // The session goes first and its engine is let go after, off this thread (B-113), as in B-120.
            await("playback stopped and the player released, not hidden") { player in platform.released }
            assertEquals(page, app.navigator.current, "the page is unchanged")
            assertFalse(prompted("Close player"))
            // Again, and a held B this time; a short B before it was only Back.
            playing(app, platform)
            runOnIdle { app.onGamepadButton(GamepadButton.FACE_EAST, ControllerFamily.XBOX) }
            await("the mini-player again") { app.docked != null }
            runOnIdle { assertTrue(app.onGamepadHold(GamepadButton.FACE_EAST, ControllerFamily.XBOX)) }
            await("closed by holding B") { app.playback == null && !exists(dock) }
            assertEquals(page, app.navigator.current)
            assertFalse(app.onGamepadHold(GamepadButton.FACE_EAST, ControllerFamily.XBOX), "with nothing playing, holding B is nothing")
            // A remote's Back held, on a device with a dock.
            playing(app, platform)
            runOnIdle { app.playback!!.collapse() }
            await("docked") { app.docked != null }
            runOnIdle { assertTrue(app.onBackHeld()) }
            await("closed by a held Back") { app.playback == null }
        }
    }

    @Test
    fun theRightStickBringsTheMiniPlayerBackToTheFullPlayer_andLtHidesThePlayersHintsToo() {
        // The owner's walk (2026-11-20): one press, from wherever focus is, back to the full player; offered as a hint, and
        // hidden with every other hint by LT, a preference kept across restarts.
        val platform = docking()
        val world = populated()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
            playing(app, platform)
            val session = app.playback!!
            repeat(3) { round ->
                runOnIdle { app.onGamepadButton(GamepadButton.FACE_EAST, ControllerFamily.XBOX) }
                await("the mini-player ($round)") { app.docked != null && exists(dock) }
                await("offered") { prompted("RS Full player") }
                // Focus somewhere else on the page first: the press works from wherever it is.
                runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
                runOnIdle { assertTrue(app.onGamepadButton(GamepadButton.STICK_RIGHT, ControllerFamily.XBOX)) }
                await("the full player ($round)") { app.watching != null && app.docked == null }
                assertSame(session, app.playback, "the same playback, never a new one")
                assertEquals(1, platform.players.size)
            }
            // In the full player, the press is nothing of the mini-player's.
            runOnIdle { assertFalse(app.miniPlayerExpands) }
            // LT hides the player's hints, its own included, and the choice is kept.
            runOnIdle { app.dispatch(SemanticAction.NAVIGATE_UP) }
            runOnIdle { app.onGamepadButton(GamepadButton.TRIGGER_LEFT, ControllerFamily.XBOX) }
            await("hidden") { app.hintsHidden && world.library.setting("controller_hints") == "hidden" }
            assertTrue(app.watching != null, "LT changed nothing of what plays")
            assertFalse(prompted("Hide hints"))
            runOnIdle { app.onGamepadButton(GamepadButton.FACE_EAST, ControllerFamily.XBOX) }
            await("the mini-player") { app.docked != null }
            waitForIdle()
            assertFalse(prompted("Full player"), "hidden hints hide the mini-player's too")
            runOnIdle { assertTrue(app.onGamepadButton(GamepadButton.STICK_RIGHT, ControllerFamily.XBOX)) }
            await("still works with the hints hidden") { app.watching != null }
        }
        screen(world, platform) { app ->
            awaitText("Recently Added")
            await("still hidden after a restart") { app.hintsHidden }
        }
    }

    // B-125 ----------------------------------------------------------------------------------------------------------------

    private fun DesktopComposeUiTest.closeHold(): Int? =
        onAllNodes(SemanticsMatcher("the Close hold ring") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("mini-close-hold:") == true })
            .fetchSemanticsNodes().singleOrNull()?.config?.get(SemanticsProperties.TestTag)?.removePrefix("mini-close-hold:")?.toInt()

    @Test
    fun theMiniPlayersCloseShowsAHeldBWhetherOrNotTheHintsAreShown() {
        // The developer's report (B-125): with LT's hints hidden nothing showed that B was being held. Close itself now does.
        val platform = docking()
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
            for (hidden in listOf(false, true)) {
                if (hidden) {
                    runOnIdle { app.onGamepadButton(GamepadButton.TRIGGER_LEFT, ControllerFamily.XBOX) }
                    await("hints hidden") { app.hintsHidden }
                }
                playing(app, platform)
                runOnIdle { app.onGamepadButton(GamepadButton.FACE_EAST, ControllerFamily.XBOX) }
                await("the mini-player (hints hidden: $hidden)") { app.docked != null && exists(dock) }
                waitForIdle()
                assertNull(closeHold(), "nothing drawn at rest")
                // A short B: down and up again before the hold. The ring never gets far, and is gone at once.
                mainClock.autoAdvance = false
                runOnIdle { app.backHold(true) }
                mainClock.advanceTimeBy(dev.reflux.ui.state.BACK_HOLD_MS / 7)
                runOnIdle { app.backHold(false) }
                mainClock.advanceTimeBy(32)
                assertNull(closeHold(), "a tap leaves no ring")
                // Held part of the way: the ring part filled, and focus moving meanwhile does not take it away.
                runOnIdle { app.backHold(true) }
                mainClock.advanceTimeBy(dev.reflux.ui.state.BACK_HOLD_MS / 2)
                val half = assertNotNull(closeHold(), "the ring shows while B is held (hints hidden: $hidden)")
                assertTrue(half in 30..70, "half way, half filled: $half")
                runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
                mainClock.advanceTimeBy(32)
                assertNotNull(closeHold(), "focus moving does not cancel what the ring shows")
                if (!hidden) save("mini-player-close-hold-half")
                // Let go below the threshold: cancelled, the ring gone, and the mini-player still there.
                runOnIdle { app.backHold(false) }
                mainClock.advanceTimeBy(32)
                assertNull(closeHold(), "let go, the ring is gone")
                assertNotNull(app.docked)
                // Held through: the ring fills, and at the threshold the hold closes the mini-player, ring and all.
                runOnIdle { app.backHold(true) }
                mainClock.advanceTimeBy(dev.reflux.ui.state.BACK_HOLD_MS - 16)
                assertTrue((closeHold() ?: 0) >= 90, "nearly full just before the threshold: ${closeHold()}")
                mainClock.autoAdvance = true
                runOnIdle { assertTrue(app.onGamepadHold(GamepadButton.FACE_EAST, ControllerFamily.XBOX)) }
                await("closed by the hold") { app.playback == null && !exists(dock) }
                assertNull(closeHold())
            }
            // Reopened: at rest again, with nothing left over from the last hold.
            playing(app, platform)
            runOnIdle { app.onGamepadButton(GamepadButton.FACE_EAST, ControllerFamily.XBOX) }
            await("the mini-player once more") { app.docked != null && exists(dock) }
            waitForIdle()
            assertNull(closeHold())
        }
    }

    // B-126 ----------------------------------------------------------------------------------------------------------------

    /**
     * How far, in pixels, what a change draws around [node] reaches past its own edge: the largest distance outside its bounds
     * of any pixel that differs between [before] and [after], within [window] pixels of its centre.
     */
    private fun reach(node: SemanticsNode, before: androidx.compose.ui.graphics.ImageBitmap, after: androidx.compose.ui.graphics.ImageBitmap, window: Int): Int {
        val a = before.toPixelMap()
        val b = after.toPixelMap()
        val bounds = node.boundsInRoot
        val cx = bounds.center.x.toInt()
        val cy = bounds.center.y.toInt()
        var reach = 0
        for (y in (cy - window).coerceAtLeast(0) until (cy + window).coerceAtMost(a.height)) {
            for (x in (cx - window).coerceAtLeast(0) until (cx + window).coerceAtMost(a.width)) {
                if (a[x, y] == b[x, y]) continue
                val outside = maxOf(bounds.left - x, x - bounds.right, bounds.top - y, y - bounds.bottom).toInt()
                reach = maxOf(reach, outside)
            }
        }
        return reach
    }

    @Test
    fun theMiniPlayersButtonsShowFocusAndHoverWithoutCrowdingTheDock() {
        // The developer's report (B-126): the outlines around Play/Pause and Close were too large for the mini-player.
        for ((width, height) in listOf(1440 to 900, 1024 to 640)) {
            for (density in listOf(1f, 1.5f)) {
                val platform = docking()
                screen(populated(), platform, width = width, height = height, density = density) { app ->
                    awaitText("Recently Added")
                    playing(app, platform)
                    runOnIdle { app.playback!!.collapse() }
                    await("docked") { exists(dock) && app.videoFrame is VideoFrame.Docked }
                    runOnIdle { app.playback!!.handle(SemanticAction.PLAY_PAUSE) } // paused, so the picture holds still
                    waitForIdle()
                    for (name in listOf("Play", "Stop playing")) {
                        // A controller's focus: the ring alone, just outside the button, at the button's own size.
                        // From focus on the page, so nothing in the dock is focused in the picture before.
                        runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
                        val dockAt = node(dock).boundsInRoot.center
                        val far = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.RequestFocus) and androidx.compose.ui.test.hasClickAction() and hasAnyAncestor(dock).not())
                            .fetchSemanticsNodes().maxBy { (it.boundsInRoot.center - dockAt).getDistance() }
                        runOnIdle { far.config[SemanticsActions.RequestFocus].action?.invoke() }
                        mainClock.advanceTimeBy(600)
                        waitForIdle()
                        for (other in listOf("Play", "Stop playing")) {
                            assertFalse(node(inDock(other)).config.getOrNull(SemanticsProperties.Focused) == true, "$other unfocused before")
                        }
                        val before = captureToImage()
                        onNode(inDock(name)).performSemanticsAction(SemanticsActions.RequestFocus)
                        mainClock.advanceTimeBy(600)
                        waitForIdle()
                        val node = node(inDock(name))
                        assertEquals(40f * density, node.size.width.toFloat(), 0.5f, "$name keeps its size under a controller (${width}x$height @$density)")
                        val ring = reach(node, before, captureToImage(), window = (60 * density).toInt())
                        val allowed = ((dev.reflux.ui.components.FocusRingReach.value + 1f) * density).toInt()
                        assertTrue(ring in 1..allowed, "$name: the focus indicator reaches $ring px past the button, at most $allowed (${width}x$height @$density)")
                        if (density == 1f && width == 1440) save("mini-player-focus-${name.replace(' ', '-')}")
                    }
                    // A pointer's hover: the button's own surface lit, nothing outside it.
                    onNode(inDock("Stop playing")).performMouseInput { moveTo(androidx.compose.ui.geometry.Offset(-200f, -200f)) }
                    waitForIdle()
                    val rest = captureToImage()
                    val close = node(inDock("Stop playing"))
                    assertEquals(40f * density, close.size.width.toFloat(), 0.5f)
                    onNode(inDock("Stop playing")).performMouseInput { moveTo(center) }
                    mainClock.advanceTimeBy(600)
                    waitForIdle()
                    val hover = reach(close, rest, captureToImage(), window = (24 * density).toInt())
                    assertTrue(hover <= 1, "hover stays inside the button: $hover px past it")
                }
            }
        }
    }
}
