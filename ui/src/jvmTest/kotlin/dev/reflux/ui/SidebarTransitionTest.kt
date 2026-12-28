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
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToIndex
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputSignal
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * B-360 to B-362: the page and the sidebar beside it are one movement. Followed frame by frame, both ways, turned round half-way and
 * asked for again and again, by where things are and not by how long they take: the page fills the room beside the sidebar at every
 * frame, no card jumps or leaves the page, the hero goes with it, and a controller's hints do not move at all.
 */
@OptIn(ExperimentalTestApi::class)
class SidebarTransitionTest {
    private val hands = listOf("a pointer", "a controller")

    private fun library() = populated().also { world ->
        for (i in 10..120) world.file("Film $i (2001).mkv")
        kotlinx.coroutines.runBlocking { world.pipeline.refresh() }
    }

    private fun DesktopComposeUiTest.open(app: AppState, hand: String, page: Destination.Section) {
        awaitText("Recently Added")
        runOnIdle { app.go(page) }
        await("the page") { app.navigator.current == page }
        if (hand == "a controller") runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) } else runOnIdle { app.onSignal(InputSignal.PointerClick) }
        waitForIdle()
    }

    private fun DesktopComposeUiTest.bounds(tag: String): Rect? = onAllNodesWithTag(tag).fetchSemanticsNodes().singleOrNull()?.boundsInRoot

    /** Every film's card in sight, by its name, where it is drawn. */
    private fun DesktopComposeUiTest.cards(): Map<String, Rect> =
        onAllNodes(SemanticsMatcher("a card") { node -> node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.contains(", 2001") == true })
            .fetchSemanticsNodes().associate { it.config[SemanticsProperties.ContentDescription].first() to it.boundsInRoot }.filterValues { it.width > 0f && it.height > 0f }

    /** What [seen] gives at rest and at each frame of the sidebar's change; the clock runs on by itself again afterwards. */
    private fun <T> DesktopComposeUiTest.follow(app: AppState, frames: Int = 24, seen: () -> T): List<T> {
        mainClock.autoAdvance = false
        val all = mutableListOf(seen())
        runOnUiThread { app.toggleNavigationCollapsed() }
        repeat(frames) { mainClock.advanceTimeByFrame(); all += seen() }
        mainClock.autoAdvance = true
        waitForIdle()
        return all + seen()
    }

    private fun List<Float>.oneWay() = zipWithNext { a, b -> b - a }.let { steps -> steps.all { it >= -1f } || steps.all { it <= 1f } }

    @Test
    fun thePageFillsTheRoomBesideTheSidebarAtEveryFrame() {
        for (page in listOf(Destination.Home, Destination.Movies, Destination.Settings)) screen(library()) { app ->
            open(app, "a pointer", page)
            repeat(2) { turn ->
                val seen = follow(app) { bounds(NAVIGATION_COLUMN)!! to bounds(NAVIGATION_PAGE)!! }
                for ((frame, at) in seen.withIndex()) {
                    val (column, beside) = at
                    assertEquals(column.right, beside.left, 1f, "$page, turn $turn, frame $frame: begins at the sidebar's edge")
                    assertEquals(1440f, beside.right, 0.5f, "$page, turn $turn, frame $frame: and ends at the window's")
                }
                assertTrue(seen.map { it.first.right }.oneWay(), "$page: one way: ${seen.map { it.first.right }}")
                assertEquals(140f, abs(seen.first().first.right - seen.last().first.right), 1f)
            }
        }
    }

    /** Cards are as wide as the page allows at each frame, in the same number of columns throughout or going over to another without a jump. */
    @Test
    fun aGridsCardsGoToTheirPlacesWithoutAJump() {
        for (width in listOf(1366, 1440, 1600, 1920)) for (hand in hands) screen(library(), width = width) { app ->
            open(app, hand, Destination.Movies)
            repeat(2) { turn ->
                val seen = follow(app) { cards() to bounds(NAVIGATION_PAGE)!! }
                val where = "$hand at $width, turn $turn"
                val rows = { cards: Map<String, Rect> -> cards.mapValues { it.value.top } }
                val (first, last) = rows(seen.first().first) to rows(seen.last().first)
                val across = 140f / 24
                for ((frame, pair) in seen.zipWithNext().withIndex()) for ((name, before) in pair.first.first) {
                    val after = pair.second.first[name] ?: continue
                    // One that goes to another row leaves past the end of its own and comes in at the start of the other, once, unseen.
                    val moves = first[name] == null || last[name] == null || abs(first.getValue(name) - last.getValue(name)) > 100f
                    if (moves) continue
                    assertTrue(after.left >= pair.second.second.left && after.right <= pair.second.second.right, "$where, frame $frame: $name inside the page: $after")
                    assertTrue(abs(after.left - before.left) < width * 0.34f && abs(after.top - before.top) < 30f, "$where, frame $frame: $name from $before to $after")
                    assertTrue(abs(after.width - before.width) < 12f, "$where, frame $frame: $name from ${before.width} to ${after.width} wide")
                }
                // Those that stay in a row never lie over one another.
                for ((frame, at) in seen.withIndex()) {
                    val stay = at.first.filterKeys { first[it] != null && last[it] != null && abs(first.getValue(it) - last.getValue(it)) < 100f }.values.toList()
                    for (a in stay.indices) for (b in 0 until a) assertTrue(!stay[a].deflate(1f).overlaps(stay[b].deflate(1f)), "$where, frame $frame: ${stay[a]} over ${stay[b]}")
                }
                // The first frame looks as it did, and so does the last: nothing is put right at either end.
                for ((from, to) in listOf(0 to 1, seen.size - 2 to seen.size - 1)) for ((name, before) in seen[from].first) {
                    val after = seen[to].first[name] ?: continue
                    assertTrue(abs(after.left - before.left) < 4 * across && abs(after.top - before.top) < 4 * across && abs(after.width - before.width) < across, "$where: $name is not put right from frame $from to $to: $before, $after")
                }
                val gone = seen[0].first.keys - seen[1].first.keys
                assertTrue(gone.isEmpty(), "$where: still there on the first frame: $gone")
            }
        }
    }

    /**
     * B-368: a card's place, width and height go by the same share of the same way as the sidebar's edge, to less than a pixel. Cards of
     * whole pixels stood still for some frames and then stepped, the last of a row by as many pixels as the row has cards: a tremble.
     */
    @Test
    fun aCardsPlaceAndSizeGoWithTheSidebarsEdge() {
        for ((page, width) in listOf(Destination.Movies to 1280, Destination.Movies to 1366, Destination.Movies to 1440, Destination.Movies to 1920, Destination.Movies to 2560)) screen(library(), width = width) { app ->
            open(app, "a pointer", page)
            repeat(2) { turn ->
                val seen = follow(app) { bounds(NAVIGATION_COLUMN)!!.right to cards() }
                val (from, first) = seen.first()
                val (to, last) = seen.last()
                var off = listOf(0f, 0f, 0f, 0f)
                for ((edge, now) in seen) {
                    val share = (edge - to) / (from - to)
                    for ((name, card) in now) {
                        val was = first[name] ?: continue
                        val will = last[name] ?: continue
                        if (abs(was.top - will.top) > 100f || listOf(card, was, will).any { it.right >= width - 1f || it.bottom >= 899f || it.top <= 1f }) continue
                        fun way(of: (Rect) -> Float) = abs(of(card) - (of(will) + (of(was) - of(will)) * share))
                        off = listOf(maxOf(off[0], way { it.left }), maxOf(off[1], way { it.top }), maxOf(off[2], way { it.width }), maxOf(off[3], abs(card.height / card.width - 1.5f) * card.width))
                    }
                }
                assertTrue(off.all { it < 1.5f }, "$width, turn $turn: off the way by (left, top, width, shape) $off")
            }
        }
    }

    @Test
    fun turnedRoundHalfWayACardGoesBackFromWhereItIs() {
        for (hand in hands) screen(library()) { app ->
            open(app, hand, Destination.Movies)
            val rest = cards()
            mainClock.autoAdvance = false
            for (frames in listOf(5, 3, 7, 1, 4, 6)) {
                runOnUiThread { app.toggleNavigationCollapsed() }
                repeat(frames) {
                    val (before, was) = cards() to bounds(NAVIGATION_PAGE)!!.left
                    mainClock.advanceTimeByFrame()
                    val (after, left) = cards() to bounds(NAVIGATION_PAGE)!!.left
                    for ((name, card) in before) after[name]?.let {
                        // One past the page's edge is cut off there, and has no width to compare.
                        if (it.right >= 1439f || card.right >= 1439f || it.left <= left + 1f || card.left <= was + 1f) return@let
                        assertTrue(abs(it.width - card.width) < 12f, "$hand: $name from $card to $it")
                    }
                    assertEquals(1440f, bounds(NAVIGATION_PAGE)!!.right, 0.5f)
                }
            }
            mainClock.autoAdvance = true
            waitForIdle()
            assertEquals(rest, cards(), "$hand: after an even number of turns, all is where it was")
        }
    }

    /** For the eye: what is on screen at rest and on the way, both ways. */
    @Test
    fun framesToLookAt() {
        for (page in listOf(Destination.Home, Destination.Movies)) for (hand in hands) screen(library()) { app ->
            open(app, hand, page)
            for (way in listOf("shrinking", "widening")) {
                mainClock.autoAdvance = false
                runOnUiThread { app.toggleNavigationCollapsed() }
                for (frame in 1..16) { mainClock.advanceTimeByFrame(); if (frame in listOf(1, 3, 5, 7, 10, 16)) save("sidebar-move-$page-${hand.substringAfter(' ')}-$way-${frame.toString().padStart(2, '0')}") }
                mainClock.autoAdvance = true
                waitForIdle()
            }
        }
    }

    /** Scrolled down, the card with focus stays in sight, and what was at the top of the window is still about there. */
    @Test
    fun aScrolledGridKeepsItsPlace() {
        for (hand in hands) screen(library()) { app ->
            open(app, hand, Destination.Movies)
            if (hand == "a controller") repeat(5) { runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }; waitForIdle() }
            else { onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(40); waitForIdle() }
            repeat(4) { turn ->
                val chosen = runCatching { onNode(isFocused()).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].first() }.getOrNull()
                val seen = follow(app) { cards() }
                if (hand == "a controller") for ((frame, now) in seen.withIndex()) {
                    val card = now[chosen] ?: error("frame $frame of turn $turn: $chosen is out of sight")
                    assertTrue(card.top > 40f && card.bottom <= 900f, "frame $frame of turn $turn: $card")
                }
                val stayed = seen.first().keys intersect seen.last().keys
                assertTrue(stayed.size > seen.first().size / 2, "$hand, turn $turn: ${stayed.size} of ${seen.first().size} still in sight")
            }
        }
    }

    @Test
    fun aControllersHintsDoNotMove() {
        for (page in listOf(Destination.Home, Destination.Movies)) for ((width, height) in listOf(1440 to 900, 1920 to 1080, 1180 to 720)) screen(library(), width = width, height = height) { app ->
            open(app, "a controller", page)
            fun hints() = onAllNodes(SemanticsMatcher("the hints") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("prompts:") == true }).fetchSemanticsNodes().single().boundsInRoot
            repeat(2) { turn ->
                val seen = follow(app, 40) { hints() }
                assertEquals(1, seen.distinct().size, "$page at $width by $height, turn $turn: ${seen.distinct()}")
                assertTrue(seen[0].right <= width && seen[0].left > 216f, "whole, and clear of the sidebar: ${seen[0]}")
            }
        }
    }

    /** The hero's words and buttons keep beside the sidebar's edge, and its dots at the window's, at every frame. */
    /** Far down a grid whole halves of a row change to another one: the page stays full of cards on the way, turned round or not. */
    @Test
    fun aScrolledGridIsNeverHalfEmpty() = screen(library()) { app ->
        open(app, "a pointer", Destination.Movies)
        for (at in listOf(24, 40, 61)) {
            onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(at)
            waitForIdle()
            val y = 450
            fun gap(): Int {
                val picture = onRoot().captureToImage().toPixelMap()
                val page = bounds(NAVIGATION_PAGE)!!
                val empty = picture[page.left.toInt() + 8, y]
                fun far(x: Int) = picture[x, y].let { abs(it.red - empty.red) + abs(it.green - empty.green) + abs(it.blue - empty.blue) }
                var (longest, run) = 0 to 0
                for (x in page.left.toInt() + 4 until 1436) { run = if (far(x) < 0.03f) run + 1 else 0; longest = maxOf(longest, run) }
                return longest
            }
            val rest = gap()
            mainClock.autoAdvance = false
            val gaps = listOf(24, 6, 9, 5, 24).flatMap { frames ->
                runOnUiThread { app.toggleNavigationCollapsed() }
                List(frames) { mainClock.advanceTimeByFrame(); gap() }
            }
            mainClock.autoAdvance = true
            waitForIdle()
            assertTrue(rest < 100 && gaps.all { it < 300 }, "at $at: empty for $gaps px, $rest at rest")
        }
    }

    /** The light behind where the viewer is ends inside the sidebar: a frame late, it lay over the page's edge as the sidebar closed. */
    @Test
    fun theLitDestinationStaysInsideTheSidebar() = screen(library()) { app ->
        open(app, "a pointer", Destination.Settings)
        val middle = onAllNodes(SemanticsMatcher("Settings' entry") { it.config.getOrNull(SemanticsProperties.Selected) == true && it.boundsInRoot.left < 60f }).fetchSemanticsNodes().first().boundsInRoot.center.y.toInt()
        repeat(2) { turn ->
            val seen = follow(app) {
                val picture = captureToImage().toPixelMap()
                val edge = bounds(NAVIGATION_COLUMN)!!.right.toInt()
                // Above the entries nothing is lit: what the sidebar's margin and the page beside it look like.
                (-6..6).filter { x -> x !in -2..1 && picture[edge + x, middle] != picture[edge + x, 4] }
            }
            for ((frame, lit) in seen.withIndex()) assertTrue(lit.isEmpty(), "turn $turn, frame $frame: lit $lit px from the edge")
        }
    }

    @Test
    fun theHeroGoesWithThePage() {
        for (hand in hands) screen(library()) { app ->
            open(app, hand, Destination.Home)
            fun button() = onAllNodes(hasText("Details")).fetchSemanticsNodes().minBy { it.boundsInRoot.top }.boundsInRoot
            fun dots() = onAllNodes(hasContentDescription("Next suggestion")).fetchSemanticsNodes().singleOrNull()?.boundsInRoot
            repeat(2) { turn ->
                val seen = follow(app) { Triple(bounds(NAVIGATION_COLUMN)!!.right, button(), dots()) }
                val beside = seen.map { (edge, button) -> button.left - edge }
                assertTrue(beside.max() - beside.min() <= 1f, "$hand, turn $turn: beside the edge: $beside")
                assertEquals(1, seen.map { it.second.top }.distinct().size, "$hand: on one line: ${seen.map { it.second.top }}")
                assertEquals(1, seen.map { it.third }.distinct().size, "$hand, turn $turn: the dots stay: ${seen.map { it.third }.distinct()}")
            }
        }
    }
}
