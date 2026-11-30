package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onFirst
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.design.FormFactor
import dev.reflux.design.Motion
import dev.reflux.design.PageRelation
import dev.reflux.library.createProfile
import dev.reflux.ui.state.AccessibilityPreferences
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.KeyboardRequest
import dev.reflux.ui.state.InputKind
import kotlin.math.abs
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Motion across the application (F-008, docs/product/MOTION.md): what each change of page is, and that motion never gets in the way. */
@OptIn(ExperimentalTestApi::class)
class PageMotionTest {
    private fun DesktopComposeUiTest.press(app: AppState, b: GamepadButton) {
        runOnIdle { app.onGamepadButton(b, ControllerFamily.XBOX) }
        waitForIdle()
    }

    private fun DesktopComposeUiTest.focused(): Rect? = runCatching { onNode(isFocused()).fetchSemanticsNode().boundsInRoot }.getOrNull()
    private fun at(destination: Destination, depth: Int) = PageAt(destination, depth)

    /** How many pages assistive technology finds: one, at rest. */
    private fun DesktopComposeUiTest.panes(): List<String> = onAllNodes(SemanticsMatcher("a pane") { it.config.getOrNull(SemanticsProperties.PaneTitle) != null })
        .fetchSemanticsNodes().mapNotNull { it.config.getOrNull(SemanticsProperties.PaneTitle) }

    @AfterTest
    fun motionAsItWas() {
        dev.reflux.ui.theme.MotionPolicy.reduced = false
    }

    @Test
    fun everyChangeOfPageIsWhatItIsToTheOther() {
        val card = Destination.Details(dev.reflux.core.model.MediaId("m"))
        val cases = listOf(
            Triple(at(Destination.Home, 1), at(Destination.Movies, 2), PageRelation.ONWARD),
            Triple(at(Destination.Movies, 2), at(Destination.Shows, 2), PageRelation.ONWARD),
            Triple(at(Destination.Shows, 2), at(Destination.Movies, 2), PageRelation.BACKWARD),
            Triple(at(Destination.Search, 2), at(Destination.Home, 1), PageRelation.BACKWARD),
            Triple(at(Destination.Home, 1), at(Destination.Settings, 2), PageRelation.ACROSS),
            Triple(at(Destination.Sources, 2), at(Destination.Settings, 2), PageRelation.ONWARD),
            Triple(at(Destination.Settings, 2), at(Destination.Movies, 2), PageRelation.ACROSS),
            Triple(at(Destination.Home, 1), at(card, 2), PageRelation.DEEPER),
            Triple(PageAt(card, 2, section = Destination.Home), at(Destination.Home, 1), PageRelation.BACK),
            Triple(at(Destination.Settings, 2), at(Destination.About, 3), PageRelation.DEEPER),
            Triple(PageAt(Destination.About, 3, section = Destination.Settings), at(Destination.Settings, 2), PageRelation.BACK),
            Triple(at(Destination.About, 3), at(Destination.Notices, 4), PageRelation.DEEPER),
            Triple(at(Destination.Sources, 2), at(Destination.AddSource, 3), PageRelation.DEEPER),
            // Finished, it is an arrival, wherever it ends; turned back from, it is the way back.
            Triple(at(Destination.AddSource, 3), PageAt(Destination.Home, 1, finished = true), PageRelation.ARRIVAL),
            Triple(at(Destination.AddSource, 3), PageAt(Destination.Sources, 2, finished = true), PageRelation.ARRIVAL),
            Triple(PageAt(Destination.AddSource, 3, section = Destination.Sources), at(Destination.Sources, 2), PageRelation.BACK),
            // Another section, chosen from inside this one, is along the navigation.
            Triple(PageAt(card, 3, section = Destination.Movies), at(Destination.Shows, 2), PageRelation.ONWARD),
            Triple(PageAt(card, 3, section = Destination.Movies), at(Destination.Settings, 2), PageRelation.ACROSS),
            Triple(PageAt(card, 2, section = Destination.Home), at(Destination.Movies, 2), PageRelation.ONWARD),
            Triple(PageAt(card, 3, section = Destination.Movies), at(Destination.Movies, 2), PageRelation.BACK),
            Triple(at(card, 3), at(Destination.Details(dev.reflux.core.model.MediaId("n")), 3), PageRelation.ACROSS),
        )
        for ((from, to, expected) in cases) assertEquals(expected, relation(from, to), "$from to $to")
        // Back is the way in, undone, wherever there is a way in.
        for ((from, to, way) in cases) when (way) {
            PageRelation.ONWARD -> if (from.destination is Destination.Section) assertEquals(PageRelation.BACKWARD, relation(to, from), "$to to $from")
            PageRelation.DEEPER -> assertEquals(PageRelation.BACK, relation(to.copy(section = from.section), from), "$to to $from")
            else -> Unit
        }
    }

    @Test
    fun aTelevisionDoesNotTravelAndNothingIsLong() {
        val tv = Motion.profile(FormFactor.TV)
        assertEquals(0f, tv.sectionTravelDp)
        assertEquals(0f, tv.sheetTravel)
        assertTrue(tv.pageDepth < Motion.profile(FormFactor.DESKTOP).pageDepth / 2)
        for (spec in listOf(Motion.navigation, Motion.pageLeave, Motion.fadeThrough, Motion.arrival, Motion.sheetEnter, Motion.sheetExit, Motion.posterToDetails, tv.pageEnter)) assertTrue(spec.durationMs in 1..420, "$spec")
        assertTrue(Motion.pageLeave.durationMs < Motion.navigation.durationMs / 2, "what leaves is gone before it is in the way")
    }

    @Test
    fun rapidAndInterruptedNavigationEndsInOnePageWithFocusInReach() {
        screen(populated()) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            mainClock.autoAdvance = false
            val pages = listOf<Destination.Section>(Destination.Movies, Destination.Settings, Destination.Shows, Destination.Home, Destination.Sources, Destination.Search, Destination.Movies)
            repeat(4) { for (page in pages) { runOnUiThread { app.go(page) }; repeat(2) { mainClock.advanceTimeByFrame() } } }
            // In and back out before either has ended.
            val film = app.libraryForTest().movies().first().item.id
            repeat(6) {
                runOnUiThread { app.navigator.open(Destination.Details(film)) }
                repeat(3) { mainClock.advanceTimeByFrame() }
                runOnUiThread { app.navigator.back() }
                repeat(3) { mainClock.advanceTimeByFrame() }
            }
            mainClock.autoAdvance = true
            waitForIdle()
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            assertEquals(Destination.Movies, app.navigator.current)
            assertEquals(1, panes().count { it == "Movies" || it == "Home" || it == "Settings" || it == "Search" || it == "Sources" || it == "TV Shows" }, "one page: ${panes()}")
            press(app, GamepadButton.DPAD_DOWN)
            assertTrue(focused() != null, "focus is in reach")
        }
    }

    @Test
    fun withMotionReducedEveryPageIsThereAtOnce() {
        screen(populated(), FakePlatform().apply { accessibility = AccessibilityPreferences(reduceMotion = true) }) { app ->
            awaitText("Recently Added")
            for (page in listOf<Destination.Section>(Destination.Movies, Destination.Settings, Destination.Home)) {
                mainClock.autoAdvance = false
                runOnUiThread { app.go(page) }
                repeat(4) { mainClock.advanceTimeByFrame() }
                assertTrue(panes().size <= 1, "$page: ${panes()}")
                mainClock.autoAdvance = true
                waitForIdle()
            }
            val film = app.libraryForTest().movies().first().item.id
            runOnIdle { app.navigator.open(Destination.Details(film)) }
            await("details") { onAllNodes(hasText("Play")).fetchSemanticsNodes().isNotEmpty() }
        }
    }

    /** The sidebar and the page are moved by one thing: at every frame the page begins where the sidebar ends. */
    @Test
    fun theSidebarAndThePageMoveTogether() {
        screen(populated()) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Movies) }
            await("movies") { onAllNodes(hasText("Movies")).fetchSemanticsNodes().size >= 2 }
            waitForIdle()
            fun heading() = onAllNodes(hasText("Movies")).fetchSemanticsNodes().filter { it.config.contains(SemanticsProperties.Heading) }.map { it.boundsInRoot }.first().left
            fun rail() = onAllNodes(hasContentDescription("Movies", substring = true)).fetchSemanticsNodes().map { it.boundsInRoot }.filter { it.left < 60f }.maxOfOrNull { it.right } ?: 0f
            val wide = heading()
            mainClock.autoAdvance = false
            runOnUiThread { app.toggleNavigationCollapsed() }
            val places = mutableListOf<Float>()
            repeat(24) { mainClock.advanceTimeByFrame(); places += heading() }
            mainClock.autoAdvance = true
            waitForIdle()
            val narrow = heading()
            assertTrue(wide - narrow > 80f, "the page took the room ($wide to $narrow)")
            assertTrue(places.any { it < wide - 8f && it > narrow + 8f }, "on the way, not at once: $places")
            assertTrue(places.zipWithNext().all { (a, b) -> b <= a + 0.5f }, "one way, without a jump back: $places")
            assertTrue(places.zipWithNext().maxOf { (a, b) -> a - b } < (wide - narrow) * 0.6f, "no jump: $places")
            assertEquals(rail() > 0f, true)
        }
    }

    /** A poster chosen on its card is drawn from that card as its page appears, and ends in its own place. */
    @Test
    fun aPosterGoesWithTheViewerToItsPage() = aPosterGoes(frameMs = 4)

    /** On a busy machine, as hosted Linux is: the page is there while it is still coming nearer. */
    @Test
    fun aPosterGoesWithTheViewerOnASlowMachine() = aPosterGoes(frameMs = 40)

    private fun aPosterGoes(frameMs: Long) {
        screen(populated(), width = 1920, height = 1080) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Movies) }
            await("the films") { onAllNodes(hasContentDescription("Heat, 1995", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            press(app, GamepadButton.DPAD_DOWN)
            repeat(12) { if (runCatching { onNode(isFocused()).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)?.first()?.startsWith("Heat") }.getOrNull() != true) press(app, GamepadButton.DPAD_RIGHT) }
            val card = focused()!!
            mainClock.autoAdvance = false
            runOnUiThread { app.onGamepadButton(GamepadButton.FACE_SOUTH, ControllerFamily.XBOX) }
            val way = mutableListOf<Rect>()
            repeat(120) {
                mainClock.advanceTimeByFrame()
                // Slow until the poster is there; what follows is the same motion however long its frames take.
                Thread.sleep(if (way.isEmpty()) frameMs else 4)
                onAllNodes(androidx.compose.ui.test.hasTestTag(dev.reflux.ui.screens.DETAILS_POSTER), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.let { way += it.boundsInRoot }
            }
            mainClock.autoAdvance = true
            waitForIdle()
            assertTrue(way.size > 20, "the page's poster was seen (${way.size})")
            val first = way.first()
            val rest = way.last()
            println("poster: from card $card, first at $first, at rest $rest; ${way.take(6).map { it.left }}")
            assertTrue(abs(first.left - card.left) < abs(rest.left - card.left) * 0.35f + 12f && abs(first.width - card.width) < abs(rest.width - card.width) * 0.5f + 30f, "it begins on the card: $card, $first, $rest")
            assertTrue(way.zipWithNext().all { (a, b) -> abs(b.left - rest.left) <= abs(a.left - rest.left) + 1f }, "and goes straight to its place")
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
            assertTrue(onAllNodes(hasText("Play")).fetchSemanticsNodes().isNotEmpty())
            // And its focus and its Back are what they were without it.
            assertTrue(focused() != null)
            press(app, GamepadButton.FACE_EAST)
            await("movies") { app.navigator.current == Destination.Movies }
            mainClock.advanceTimeBy(600)
            waitForIdle()
            assertTrue(runCatching { onNode(isFocused()).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)?.first()?.startsWith("Heat") }.getOrNull() == true, "back on the card it was opened from")
        }
    }

    /** A page that leaves is gone when it is out of sight, whatever the arriving one has left to do (P23): unseen, it could still be pressed. */
    @Test
    fun aPageThatLeavesIsGoneWhenItIsOutOfSight() {
        screen(populated()) { app ->
            awaitText("Recently Added")
            fun staysFor(page: String, leave: () -> Unit): Long {
                val node = onAllNodes(SemanticsMatcher("the page") { it.config.getOrNull(SemanticsProperties.PaneTitle) == page }).fetchSemanticsNodes().single().layoutInfo
                mainClock.autoAdvance = false
                runOnUiThread(leave)
                val from = mainClock.currentTime
                while (node.isAttached && mainClock.currentTime - from < 2_000) mainClock.advanceTimeByFrame()
                val stayed = mainClock.currentTime - from
                mainClock.autoAdvance = true
                waitForIdle()
                return stayed
            }
            val film = app.libraryForTest().movies().first().item.id
            runOnIdle { app.go(Destination.Movies) }
            await("movies") { panes().contains("Movies") }
            waitForIdle()
            val stays = mutableMapOf<String, Long>()
            stays["along"] = staysFor("Movies") { app.go(Destination.Shows) }
            stays["across"] = staysFor("TV Shows") { app.go(Destination.Settings) }
            stays["back"] = staysFor("Settings") { app.go(Destination.Movies) }
            stays["deeper"] = staysFor("Movies") { app.navigator.open(Destination.Details(film)) }
            await("details") { onAllNodes(hasText("Play")).fetchSemanticsNodes().isNotEmpty() }
            println("pages stayed $stays")
            assertTrue(stays.values.all { it <= Motion.pageLeave.durationMs + 80 }, "$stays")
        }
    }

    /** Panels, the keyboard and the question of who is watching come and go without taking focus or leaving anything behind. */
    @Test
    fun panelsComeAndGoAndLeaveNothingBehind() {
        val world = populated().apply { library.createProfile("Sam") }
        screen(world) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            val before = focused()
            repeat(3) {
                press(app, GamepadButton.FACE_WEST)
                await("quick view") { app.quickView != null }
                mainClock.advanceTimeBy(400)
                press(app, GamepadButton.FACE_EAST)
                await("closed") { app.quickView == null }
                mainClock.advanceTimeBy(500)
                waitForIdle()
            }
            val after = focused()
            assertTrue(before != null && after != null && abs(before.left - after.left) < 2f, "focus is where it was: $before, $after")
            assertTrue(panes().none { it == "Quick view" }, "${panes()}")
            runOnIdle { app.openKeyboard(KeyboardRequest(this, "Name", InputKind.NAME, { "" }, { }, {})) }
            await("the keyboard") { app.keyboard != null }
            press(app, GamepadButton.FACE_EAST)
            mainClock.advanceTimeBy(600)
            waitForIdle()
            assertTrue(panes().none { it.startsWith("Keyboard") }, "${panes()}")
        }
    }

    private fun AppState.libraryForTest() = library
}
