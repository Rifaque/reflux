package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performMouseInput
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

    /** What became of a change of page: how long what left stayed, and where the arriving page was, a frame at a time. */
    private class Passage(val stayed: Long, val places: List<Rect>) {
        val stops: Int get() = places.distinct().size

        /** How long until the arriving page was where it stays. */
        val settled: Long get() = places.indexOfFirst { it == places.last() } * FRAME
        override fun toString() = "stayed $stayed ms, $stops places in $settled ms"
    }

    private fun page(title: String) = SemanticsMatcher("the page \"$title\"") { it.config.getOrNull(SemanticsProperties.PaneTitle) == title }

    /** Goes from [from] to [to], both of which must be there: [from] before, and [to] as a page that is the only one after. */
    private fun DesktopComposeUiTest.passage(from: String, to: String, go: () -> Unit): Passage {
        val leaving = onAllNodes(page(from)).fetchSemanticsNodes().single().layoutInfo
        assertTrue(onAllNodes(page(to)).fetchSemanticsNodes().isEmpty(), "$to is not there before")
        mainClock.autoAdvance = false
        runOnUiThread(go)
        val began = mainClock.currentTime
        var stayed = -1L
        val places = mutableListOf<Rect>()
        repeat(90) {
            mainClock.advanceTimeByFrame()
            if (stayed < 0 && !leaving.isAttached) stayed = mainClock.currentTime - began
            onAllNodes(page(to)).fetchSemanticsNodes().firstOrNull()?.let { places += it.boundsInRoot }
        }
        mainClock.autoAdvance = true
        waitForIdle()
        assertTrue(stayed >= 0, "$from never left")
        assertTrue(places.isNotEmpty(), "$to never came")
        assertEquals(1, panes().count { it == to }, "$to is there: ${panes()}")
        assertEquals(0, panes().count { it == from }, "$from is not: ${panes()}")
        return Passage(stayed, places)
    }

    /** Every relation of pages there is, made as the viewer makes it. */
    private fun DesktopComposeUiTest.everyPassage(app: AppState): Map<PageRelation, Passage> {
        awaitText("Recently Added")
        val film = app.libraryForTest().movies().first { it.item.title == "Heat" }.item.id
        val seen = linkedMapOf<PageRelation, Passage>()
        fun rest(title: String) { await(title) { panes().contains(title) }; waitForIdle(); mainClock.advanceTimeBy(800); waitForIdle() }
        rest("Home")
        seen[PageRelation.ONWARD] = passage("Home", "Movies") { app.go(Destination.Movies) }
        rest("Movies")
        seen[PageRelation.DEEPER] = passage("Movies", "Heat") { app.navigator.open(Destination.Details(film)) }
        rest("Heat")
        seen[PageRelation.BACK] = passage("Heat", "Movies") { app.navigator.back() }
        rest("Movies")
        seen[PageRelation.BACKWARD] = passage("Movies", "Home") { app.go(Destination.Home) }
        rest("Home")
        seen[PageRelation.ACROSS] = passage("Home", "Settings") { app.go(Destination.Settings) }
        rest("Settings")
        runOnIdle { app.go(Destination.Home) }
        rest("Home")
        runOnIdle { app.navigator.open(Destination.AddSource) }
        rest("Add media")
        seen[PageRelation.ARRIVAL] = passage("Add media", "Home") { app.sourceConnected(app.libraryForTest().sources().first().id, "Media", updated = false) }
        assertEquals(PageRelation.entries.toSet(), seen.keys, "every relation there is")
        return seen
    }

    /** N4: each is seen to happen, for as long as it is to: what leaves goes first, and what arrives travels to its place. */
    @Test
    fun everyChangeOfPageIsSeenAndEndsInTime() {
        // What a page reads it has read as it is made: the motion is on the test's clock, and a slow machine's reading is not.
        screen(populated(), background = kotlinx.coroutines.Dispatchers.Unconfined) { app ->
            val seen = everyPassage(app)
            println("passages $seen")
            for ((relation, passage) in seen) {
                assertTrue(passage.stayed in Motion.pageLeave.durationMs - 2 * FRAME..Motion.pageLeave.durationMs + 5 * FRAME, "$relation: $passage")
                assertTrue(passage.stops > 3, "$relation: the arriving page travels: $passage")
                val most = if (relation == PageRelation.ARRIVAL) Motion.arrival.durationMs else Motion.profile(FormFactor.DESKTOP).pageEnter.durationMs
                assertTrue(passage.settled in 5 * FRAME..most + 10 * FRAME, "$relation: $passage, of $most ms")
            }
        }
    }

    /** N4: with motion reduced each page is there, whole and in its place, and the one before it is gone, at once. */
    @Test
    fun withMotionReducedEveryPageIsThereAtOnce() {
        screen(populated(), FakePlatform().apply { accessibility = AccessibilityPreferences(reduceMotion = true) }, background = kotlinx.coroutines.Dispatchers.Unconfined) { app ->
            val seen = everyPassage(app)
            println("passages, reduced $seen")
            for ((relation, passage) in seen) {
                assertTrue(passage.stayed <= 4 * FRAME, "$relation: $passage")
                assertEquals(1, passage.stops, "$relation: the arriving page does not travel: ${passage.places.distinct()}")
            }
        }
    }

    /** N5: nor does the keyboard's panel as its keys change, nor a key as it is pressed; a pressed key is still seen to be. */
    @Test
    fun withMotionReducedTheKeyboardDoesNotTravelAndAPressIsStillSeen() {
        for (reduced in listOf(false, true)) screen(populated(), FakePlatform().apply { accessibility = AccessibilityPreferences(reduceMotion = reduced) }) { app ->
            awaitText("Recently Added")
            runOnIdle { app.openKeyboard(KeyboardRequest(this, "Name", InputKind.NAME, { "" }, { }, {})) }
            await("the keyboard") { app.keyboard != null }
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
            val key = SemanticsMatcher("the key 1") { it.config.getOrNull(SemanticsProperties.TestTag) == "key:1" }
            val at = onNode(key).fetchSemanticsNode().boundsInRoot
            fun look() = onNode(key).captureToImage().toPixelMap().let { it[it.width / 2, 3] }
            val before = look()
            onNode(key).performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(400)
            mainClock.autoAdvance = false
            onNode(key).performMouseInput { press() }
            repeat(8) { mainClock.advanceTimeByFrame() }
            val pressed = onNode(key).fetchSemanticsNode().boundsInRoot
            val lit = look()
            onNode(key).performMouseInput { release() }
            mainClock.autoAdvance = true
            waitForIdle()
            if (reduced) assertEquals(at, pressed, "it stays where it is") else assertTrue(pressed.width < at.width - 1f, "it sinks: $at, $pressed")
            assertTrue(lit != before, "and is seen to be pressed (reduced $reduced): $before, $lit")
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

    private companion object {
        /** A frame of the test's clock. */
        const val FRAME = 16L
    }
}
