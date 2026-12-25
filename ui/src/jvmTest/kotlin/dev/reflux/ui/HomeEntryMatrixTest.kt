package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performScrollToIndex
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.model.SourceId
import dev.reflux.library.createProfile
import dev.reflux.library.setPin
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.CoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * B2-018: Right from the sidebar into Home, whatever was left there, wherever the viewer comes from, however long the
 * library takes to be read and however many frames the display draws meanwhile. What a page was left on is found again.
 */
@OptIn(ExperimentalTestApi::class)
class HomeEntryMatrixTest {
    /** Reads that take a while, in real time, as a large library's do. */
    private class SlowReads : CoroutineDispatcher() {
        val delayMs = AtomicLong()
        private val pool = Executors.newScheduledThreadPool(8) { Thread(it).apply { isDaemon = true } }
        override fun dispatch(context: CoroutineContext, block: Runnable) {
            pool.schedule(block, delayMs.get(), TimeUnit.MILLISECONDS)
        }
    }

    private fun DesktopComposeUiTest.press(app: AppState, b: GamepadButton) {
        runOnIdle { app.onGamepadButton(b, ControllerFamily.XBOX) }
        waitForIdle()
    }

    private fun DesktopComposeUiTest.focused(): Rect? = runCatching { onNode(isFocused()).fetchSemanticsNode().boundsInRoot }.getOrNull()
    private fun DesktopComposeUiTest.name(): String? = runCatching {
        val node = onNode(isFocused()).fetchSemanticsNode()
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()
            ?: node.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text
            ?: node.children.firstNotNullOfOrNull { it.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text }
    }.getOrNull()

    /** The sidebar's width at 1440: the page starts after it. */
    private fun DesktopComposeUiTest.inPage() = focused()?.let { it.left > 220f } == true

    /** Frames as a display of [hz] draws them, beside real time. */
    private fun DesktopComposeUiTest.frames(ms: Long, hz: Int, until: () -> Boolean = { false }) {
        mainClock.autoAdvance = false
        val began = System.nanoTime()
        var drawn = 0L
        var done = false
        fun elapsed() = (System.nanoTime() - began) / 1_000_000
        while (!done && elapsed() < ms) {
            done = runOnUiThread { until() }
            // A machine too slow to draw [hz] draws what it can: catching up would take longer than what it catches up with.
            val due = elapsed() * hz / 1_000
            while (!done && drawn < due && elapsed() < ms) {
                mainClock.advanceTimeByFrame()
                drawn++
                done = runOnUiThread { until() }
            }
            Thread.sleep(2)
        }
        mainClock.autoAdvance = true
    }

    private fun world(inProgress: Boolean = true) = populated().apply {
        if (inProgress) for (title in listOf("Arrival", "Dune", "Alien")) {
            val film = library.movies().single { it.item.title == title }.item.id
            clock += 60_000
            library.stopped(film, 1_800_000, 7_200_000)
        }
    }

    /** Home by the sidebar, and Right at once. */
    private fun DesktopComposeUiTest.homeAndRight(app: AppState, hz: Int, reads: SlowReads?, delayMs: Long): Long {
        // The rail, on the destination the viewer is in; up to Home.
        repeat(3) { if (inPage() || focused() == null) press(app, GamepadButton.DPAD_LEFT) }
        repeat(9) { if (name() != "Home") press(app, GamepadButton.DPAD_UP) }
        assertEquals("Home", name(), "the sidebar's Home, to begin with")
        // With slow reads Home is read anew, as the first time; kept, it would not wait for them (HOME-07).
        if (reads != null) runOnIdle { app.keptPages.clear() }
        reads?.delayMs?.set(delayMs)
        mainClock.autoAdvance = false
        runOnUiThread { app.onGamepadButton(GamepadButton.FACE_SOUTH, ControllerFamily.XBOX) }
        mainClock.advanceTimeByFrame()
        runOnUiThread { app.onGamepadButton(GamepadButton.DPAD_RIGHT, ControllerFamily.XBOX) }
        mainClock.autoAdvance = true
        val began = System.nanoTime()
        var entered = Long.MAX_VALUE
        frames(delayMs * 4 + 1_500, hz) {
            val now = (System.nanoTime() - began) / 1_000_000
            if (entered == Long.MAX_VALUE && app.focusInPageForTest?.invoke() == true) entered = now
            // Entered, and every read answered: half a second more, to see that it stays there.
            entered != Long.MAX_VALUE && now > entered + 500 && now > delayMs * 2 + 500
        }
        reads?.delayMs?.set(0)
        waitForIdle()
        return entered
    }

    /** A hundred times by the sidebar, with a controller, and each time it is in, without waiting. */
    @Test
    fun aHundredEntries() {
        val away = listOf<Destination.Section>(Destination.Movies, Destination.Shows, Destination.Settings, Destination.Search, Destination.Profiles)
        var missed = 0
        // Ten at a time: a screen of its own for each ten keeps one slow machine's test within its time.
        for (ten in 0 until 10) screen(world(), height = 640) { app ->
            awaitText("Continue Watching")
            press(app, GamepadButton.DPAD_DOWN)
            for (i in ten * 10 until ten * 10 + 10) {
                runOnIdle { app.go(away[i % away.size]) }
                waitForIdle()
                runOnIdle { app.clearFocus?.invoke() }
                runOnIdle { app.toggleNavigation?.invoke() }
                waitForIdle()
                repeat(9) { if (name() != "Home") press(app, GamepadButton.DPAD_UP) }
                mainClock.autoAdvance = false
                runOnUiThread { app.onGamepadButton(GamepadButton.FACE_SOUTH, ControllerFamily.XBOX) }
                repeat(i % 12) { mainClock.advanceTimeByFrame() }
                runOnUiThread { app.onGamepadButton(GamepadButton.DPAD_RIGHT, ControllerFamily.XBOX) }
                mainClock.autoAdvance = true
                frames(1_500, 60) { app.focusInPageForTest?.invoke() == true && app.navigator.current == Destination.Home }
                waitForIdle()
                if (!(inPage() && app.navigator.current == Destination.Home)) { missed++; println("home entry: missed $i from ${away[i % away.size]}: ${name()} at ${focused()}") }
            }
        }
        assertEquals(0, missed, "of 100")
    }

    private fun many() = populated().apply {
        for (i in 10..70) file("Film $i (2001).mkv")
        kotlinx.coroutines.runBlocking { pipeline.refresh() }
    }

    /** Pages whose own start has scrolled away: entered where they are, at once or nearly, held or pressed again and again. */
    @Test
    fun aPageScrolledAwayFromItsStartIsEnteredWhereItIs() {
        for (held in listOf(false, true)) screen(many(), width = 760, height = 430) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Movies) }
            await("movies") { app.navigator.current == Destination.Movies && onAllNodes(androidx.compose.ui.test.hasContentDescription("Alien, 1979", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            onNode(androidx.compose.ui.test.hasScrollToIndexAction()).performScrollToIndex(45)
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
            assertEquals(null, focused(), "nothing has focus to begin with")
            assertTrue(onAllNodes(androidx.compose.ui.test.hasContentDescription("Alien, 1979", substring = true)).fetchSemanticsNodes().isEmpty(), "and the page's start is out of sight")
            val began = System.nanoTime()
            mainClock.autoAdvance = false
            var entered = -1L
            runOnUiThread { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
            while (entered < 0 && (System.nanoTime() - began) / 1_000_000 < 3_000) {
                mainClock.advanceTimeByFrame()
                Thread.sleep(16)
                if (held) runOnUiThread { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
                if (runOnUiThread { app.focusInPageForTest?.invoke() == true }) entered = (System.nanoTime() - began) / 1_000_000
            }
            mainClock.autoAdvance = true
            waitForIdle()
            println("home entry: scrolled away, held=$held: in after $entered ms, at ${focused()}")
            assertTrue(entered in 0..1_200, "held=$held: $entered ms")
        }
    }

    /** A page with nothing to go to does not keep the navigation from being reached. */
    @Test
    fun anEmptyPageDoesNotHoldFocusBack() {
        screen(TestWorld(metadata = false)) { app ->
            waitForIdle()
            // A listing nothing answers to. An empty Movies is not one: it offers to add media.
            val empty = Destination.Listing("Nothing", "zzqx")
            runOnIdle { app.navigator.open(empty) }
            await("the empty page") { app.navigator.current == empty && saysAnywhere("Nothing here yet") }
            waitForIdle()
            runOnIdle { app.clearFocus?.invoke() }
            mainClock.autoAdvance = false
            runOnUiThread { app.onGamepadButton(GamepadButton.DPAD_LEFT, ControllerFamily.XBOX) }
            repeat(6) { mainClock.advanceTimeByFrame() }
            assertTrue(focused()?.let { it.left < 220f } == true, "in the sidebar at once: ${focused()}")
            mainClock.autoAdvance = true
        }
    }

    /** A library page without works starts at its way on, and the navigation is one press from there. */
    @Test
    fun anEmptyLibraryPageStartsAtAddMediaAndLeavesToTheSidebar() {
        screen(TestWorld(metadata = false)) { app ->
            waitForIdle()
            runOnIdle { app.go(Destination.Movies) }
            await("movies") { app.navigator.current == Destination.Movies && saysAnywhere("Add media") }
            waitForIdle()
            runOnIdle { app.clearFocus?.invoke() }
            mainClock.autoAdvance = false
            runOnUiThread { app.onGamepadButton(GamepadButton.DPAD_LEFT, ControllerFamily.XBOX) }
            repeat(6) { mainClock.advanceTimeByFrame() }
            assertTrue(focused()?.let { it.left >= 220f } == true, "on the page's way on: ${focused()}")
            runOnUiThread { app.onGamepadButton(GamepadButton.DPAD_LEFT, ControllerFamily.XBOX) }
            repeat(6) { mainClock.advanceTimeByFrame() }
            assertTrue(focused()?.let { it.left < 220f } == true, "then in the sidebar: ${focused()}")
            mainClock.autoAdvance = true
        }
    }

    /** A question over the page, the PIN's or who is watching, is gone into at once: there is no page under it to wait for. */
    @Test
    fun aQuestionOverThePageIsEnteredAtOnce() {
        val moves = listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_RIGHT, GamepadButton.DPAD_UP, GamepadButton.DPAD_LEFT)
        // Asked from the page, and from the navigation beside it, whose focus is gone with it (S2, S3).
        for (question in listOf("the PIN", "who is watching")) for (move in moves) for (fromRail in listOf(false, true)) {
            val world = populated()
            val platform = FakePlatform()
            val sam = world.library.createProfile("Sam")
            world.library.setPin(sam, "2580", platform.pinKey!!)
            screen(world, platform) { app ->
                awaitText("Recently Added")
                await("the profiles") { app.profiles.size == 2 }
                if (fromRail) {
                    runOnIdle { app.onGamepadButton(GamepadButton.FACE_NORTH, ControllerFamily.XBOX) }
                    waitForIdle()
                    assertEquals(false, app.focusInPageForTest?.invoke(), "in the navigation")
                }
                runOnIdle { if (question == "the PIN") app.chooseProfile(app.profiles.first { it.name == "Sam" }) else app.askWhoIsWatching() }
                await(question) { app.profileGate != null }
                waitForIdle()
                runOnIdle { app.clearFocus?.invoke() }
                assertEquals(null, focused(), "$question: nothing has focus to begin with")
                mainClock.autoAdvance = false
                runOnUiThread { app.onGamepadButton(move, ControllerFamily.XBOX) }
                repeat(60) { mainClock.advanceTimeByFrame() }
                val at = focused()
                mainClock.autoAdvance = true
                assertTrue(at != null, "$question: entered within a second")
            }
        }
    }

    /** A viewer who takes the mouse, or opens something else, while the page is read is not pulled into it. */
    @Test
    fun neitherIsOneWhoTakesTheMouseOrGoesToAnotherPage() {
        for (elsewhere in listOf("mouse", "page")) {
            val reads = SlowReads()
            screen(world(), background = reads) { app ->
                awaitText("Continue Watching")
                runOnIdle { app.go(Destination.Movies) }
                await("movies") { app.navigator.current == Destination.Movies }
                waitForIdle()
                // Read anew, as the first time: a Home that was kept is there at once, with nothing to wait for (HOME-07).
                runOnIdle { app.keptPages.clear() }
                reads.delayMs.set(900)
                mainClock.autoAdvance = false
                runOnUiThread { app.go(Destination.Home) }
                repeat(2) { mainClock.advanceTimeByFrame() }
                runOnUiThread { app.clearFocus?.invoke() }
                runOnUiThread { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
                frames(120, 60)
                if (elsewhere == "mouse") runOnUiThread { app.onSignal(dev.reflux.core.input.InputSignal.PointerClick) } else runOnUiThread { app.go(Destination.Settings) }
                frames(3_200, 60)
                reads.delayMs.set(0)
                waitForIdle()
                // The page gone to gives a controller its own first row (B-293); Home gives it nothing there.
                val settings = elsewhere == "page" && app.navigator.current == Destination.Settings && name()?.startsWith("Appearance") == true
                assertTrue(settings || focused()?.let { it.left < 220f } != false, "$elsewhere: focus was put on \"${name()}\" at ${focused()}")
            }
        }
    }

    /** A viewer who goes on elsewhere while Home is read is not pulled into it when it arrives. */
    @Test
    fun aViewerWhoMovesOnIsNotPulledIn() {
        val reads = SlowReads()
        screen(world(), background = reads) { app ->
            awaitText("Continue Watching")
            press(app, GamepadButton.DPAD_DOWN)
            runOnIdle { app.go(Destination.Movies) }
            await("movies") { app.navigator.current == Destination.Movies }
            repeat(3) { if (inPage() || focused() == null) press(app, GamepadButton.DPAD_LEFT) }
            repeat(9) { if (name() != "Home") press(app, GamepadButton.DPAD_UP) }
            assertEquals("Home", name())
            runOnIdle { app.keptPages.clear() } // read anew, as the first time (HOME-07)
            reads.delayMs.set(900)
            mainClock.autoAdvance = false
            runOnUiThread { app.onGamepadButton(GamepadButton.FACE_SOUTH, ControllerFamily.XBOX) }
            runOnUiThread { app.onGamepadButton(GamepadButton.DPAD_RIGHT, ControllerFamily.XBOX) }
            frames(150, 60)
            runOnUiThread { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
            frames(3_500, 60)
            reads.delayMs.set(0)
            waitForIdle()
            assertTrue(focused()?.let { it.left < 220f } == true, "still where the viewer went: \"${name()}\" at ${focused()}")
        }
    }

    private val problems = mutableListOf<String>()
    private fun expect(cell: String, holds: Boolean, was: () -> String) {
        println("home entry: ${if (holds) "ok  " else "FAIL"} $cell${if (holds) "" else ": " + was()}")
        if (!holds) problems += "$cell: ${was()}"
    }

    @Test
    fun whateverWasLeftOnHomeIsFoundAgain() {
        // How to get to each place from Home's first focus (its main action).
        val places = listOf(
            "the main action" to listOf(GamepadButton.DPAD_DOWN),
            "Details beside it" to listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_RIGHT),
            "a Continue Watching card" to listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_DOWN, GamepadButton.DPAD_RIGHT),
            "a See all" to listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_DOWN, GamepadButton.DPAD_DOWN),
            "a poster" to listOf(GamepadButton.DPAD_DOWN, GamepadButton.DPAD_DOWN, GamepadButton.DPAD_DOWN, GamepadButton.DPAD_DOWN, GamepadButton.DPAD_RIGHT),
            "a poster far down" to List(8) { GamepadButton.DPAD_DOWN },
        )
        for (away in listOf<Destination>(Destination.Movies, Destination.Settings, Destination.Sources)) for ((place, way) in places) {
            screen(world()) { app ->
                awaitText("Continue Watching")
                way.forEach { press(app, it) }
                val left = name()
                val begun = inPage()
                runOnIdle { app.go(away as Destination.Section) }
                await("$away") { app.navigator.current == away }
                val took = homeAndRight(app, 60, null, 0)
                expect("$place, back from $away", begun && inPage() && name() == left && took < 700, { "left \"$left\", now \"${name()}\" at ${focused()} after $took ms" })
            }
        }
        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
    }

    @Test
    fun howeverLongTheLibraryTakesAndHoweverFastTheDisplayIs() {
        for (hz in listOf(60, 144, 240)) for (delayMs in listOf(0L, 100L, 300L, 700L, 1_200L, 2_000L)) {
            val reads = SlowReads()
            screen(world(), background = reads) { app ->
                awaitText("Continue Watching")
                press(app, GamepadButton.DPAD_DOWN)
                runOnIdle { app.go(Destination.Movies) }
                await("movies") { app.navigator.current == Destination.Movies }
                waitForIdle()
                homeAndRight(app, hz, reads, delayMs)
                expect("$hz Hz, reads of $delayMs ms", app.navigator.current == Destination.Home && inPage(), { "\"${name()}\" at ${focused()} on ${app.navigator.current}" })
            }
        }
        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
    }

    /** Home while it is read, without work in progress, and with a source away (the hero cannot play). */
    @Test
    fun whateverHomeHoldsItCanBeEntered() {
        for (collapsed in listOf(false, true)) for (content in listOf("in progress", "nothing in progress", "away", "empty")) {
            val world = when (content) {
                "empty" -> TestWorld(metadata = false)
                else -> world(inProgress = content == "in progress")
            }
            if (content == "away") world.library.queriesForTest(world.source.descriptor.id)
            screen(world) { app ->
                waitForIdle()
                if (collapsed) runOnIdle { app.toggleNavigationCollapsed() }
                runOnIdle { app.go(Destination.Settings) }
                await("settings") { app.navigator.current == Destination.Settings }
                press(app, GamepadButton.DPAD_DOWN)
                homeAndRightOf(app, collapsed)
                val edge = if (collapsed) 80f else 220f
                expect("$content${if (collapsed) ", sidebar shrunk" else ""}", focused()?.let { it.left > edge } == true, { "\"${name()}\" at ${focused()}" })
            }
        }
        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
    }

    private fun DesktopComposeUiTest.homeAndRightOf(app: AppState, collapsed: Boolean) {
        val edge = if (collapsed) 80f else 220f
        repeat(4) { if (focused()?.let { it.left > edge } != false) press(app, GamepadButton.DPAD_LEFT) }
        repeat(9) { if (name() != "Home") press(app, GamepadButton.DPAD_UP) }
        press(app, GamepadButton.FACE_SOUTH)
        await("home") { app.navigator.current == Destination.Home }
        press(app, GamepadButton.DPAD_RIGHT)
        frames(1_800, 60) { false }
        waitForIdle()
    }

    private fun dev.reflux.library.Library.queriesForTest(id: SourceId) = kotlinx.coroutines.runBlocking {
        refreshAvailability(object : dev.reflux.core.source.MediaSource by dev.reflux.sources.local.LocalFolderSource(java.nio.file.Path.of("gone"), "Media") {
            override val descriptor = dev.reflux.core.source.SourceDescriptor(id, "local", "Media", dev.reflux.core.source.SourceLocality.DEVICE, emptySet())
            override suspend fun availability() = dev.reflux.core.model.Availability.UNAVAILABLE
        })
    }
}
