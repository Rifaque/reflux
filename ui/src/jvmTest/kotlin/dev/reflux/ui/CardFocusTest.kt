package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performMouseInput
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.ui.components.CARD_CAPTION
import dev.reflux.ui.components.CARD_PICTURE
import dev.reflux.ui.components.FocusRingReach
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * A focused card is all of it: in sight with its words, wherever it was reached from (B2-017), and a Continue Watching
 * card's picture, words and ring are one thing that moves as one (B2-019).
 */
@OptIn(ExperimentalTestApi::class)
class CardFocusTest {
    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
        mainClock.advanceTimeBy(700)
        waitForIdle()
    }

    private fun DesktopComposeUiTest.focused(): Rect? = runCatching { onNode(isFocused()).fetchSemanticsNode().boundsInRoot }.getOrNull()
    private fun DesktopComposeUiTest.unclipped(tag: String): List<Rect> =
        onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().map { Rect(it.positionInRoot, androidx.compose.ui.geometry.Size(it.size.width.toFloat(), it.size.height.toFloat())) }

    private fun world() = populated().apply {
        for (title in listOf("Arrival", "Dune", "Alien")) {
            clock += 60_000
            library.stopped(library.movies().single { it.item.title == title }.item.id, 1_800_000, 7_200_000)
        }
    }

    /** The words under the focused card, as laid out whether or not they are on screen; null where what has focus is not a card. */
    private fun DesktopComposeUiTest.words(): Rect? {
        val card = focused()?.takeIf { it.height > 90f && it.width > 60f } ?: return null
        return unclipped(CARD_CAPTION).filter { it.left < card.right && card.left < it.right && it.bottom > card.top && it.top < card.bottom + 60f }.minByOrNull { abs(it.top - card.bottom) + abs(it.center.x - card.center.x) }
    }

    private val sizes = listOf(1440 to 900, 1920 to 1080, 1280 to 800, 1024 to 768, 960 to 540)

    private fun walk(television: Boolean, fontScale: Float, sizes: List<Pair<Int, Int>>) {
        val problems = mutableListOf<String>()
        var looked = 0
        for ((width, height) in sizes) for (page in listOf<Destination.Section>(Destination.Home, Destination.Movies)) {
            screen(world(), FakePlatform(television = television), width = width, height = height, fontScale = fontScale) { app ->
                awaitText("Continue Watching")
                runOnIdle { app.go(page) }
                await("$page") { app.navigator.current == page }
                press(app, GamepadButton.DPAD_DOWN)
                val way = List(7) { GamepadButton.DPAD_DOWN } + List(if (television) 6 else 1) { GamepadButton.DPAD_RIGHT } + List(7) { GamepadButton.DPAD_UP } + List(3) { GamepadButton.DPAD_DOWN }
                for ((step, button) in way.withIndex()) {
                    press(app, button)
                    val card = focused() ?: continue
                    val words = words() ?: continue
                    looked++
                    // Where the page ends for what is read: above a controller's prompts, where they are.
                    val prompts = onAllNodes(SemanticsMatcher("prompts") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("prompts:") == true })
                        .fetchSemanticsNodes().map { it.boundsInRoot }.filter { it.height > 0 && it.top > height / 2 && it.left < words.right && words.left < it.right }
                    val end = minOf(height.toFloat(), prompts.minOfOrNull { it.top } ?: height.toFloat())
                    val where = "$width×$height${if (television) " television" else ""} text $fontScale $page step $step $button"
                    if (words.bottom > end + 0.5f) problems += "$where: the words end at ${words.bottom}, the room at $end (card $card)"
                    // Nor under the prompts at its top (a television's controller, B2-017): what is over a card is over all it reaches.
                    val over = onAllNodes(SemanticsMatcher("prompts") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("prompts:") == true })
                        .fetchSemanticsNodes().map { it.boundsInRoot }.filter { it.height > 0 && it.top < height / 2 && it.left < card.right && card.left < it.right }
                    over.firstOrNull { it.bottom > card.top && card.bottom > it.top }?.let { problems += "$where: the card begins at ${card.top}, the prompts end at ${it.bottom}" }
                    if (card.top < (if (television) 0f else 8f)) problems += "$where: the card begins at ${card.top}"
                }
            }
        }
        println("card focus: looked at $looked focused cards, ${problems.size} not whole")
        assertTrue(looked >= sizes.size * 10, "only $looked cards were reached")
        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
    }

    @Test
    fun theWordsOfAFocusedCardAreInSightBothWays() = walk(television = false, fontScale = 1f, sizes)

    @Test
    fun andWithLargeText() = walk(television = false, fontScale = 1.5f, listOf(1440 to 900, 1024 to 768))

    @Test
    fun andOnATelevision() = walk(television = true, fontScale = 1f, listOf(960 to 540, 1920 to 1080))

    /** Bringing a card whole into view moves the page no further than that takes. */
    @Test
    fun nothingIsScrolledThatWasAlreadyInSight() {
        screen(world()) { app ->
            awaitText("Continue Watching")
            runOnIdle { app.go(Destination.Movies) }
            await("movies") { app.navigator.current == Destination.Movies }
            press(app, GamepadButton.DPAD_DOWN)
            val first = focused()!!
            press(app, GamepadButton.DPAD_RIGHT)
            val second = focused()!!
            assertTrue(abs(first.top - second.top) < 1f, "along the row nothing moves up or down: $first, $second")
            press(app, GamepadButton.DPAD_DOWN)
            val words = words()!!
            // The row below came up just far enough: its words are near the end of the room, not in the middle of it.
            assertTrue(focused()!!.top < 60f + 64f || words.bottom > 900f * 0.6f, "over-scrolled: card ${focused()}, words $words")
        }
    }

    @Test
    fun aContinueWatchingCardMovesAsOne() {
        for (hover in listOf(false, true)) screen(world()) { app ->
            awaitText("Continue Watching")
            // The mouse is the input in use from the start, or the controller is.
            if (!hover) press(app, GamepadButton.DPAD_DOWN)
            val wide = { unclippedBounds(CARD_PICTURE).filter { it.width > it.height }.sortedBy { it.left } }
            await("the cards") { wide().isNotEmpty() }
            if (hover) {
                val target = wide().first().center
                onRoot().performMouseInput { moveTo(Offset(target.x, target.y - 300f)); moveBy(Offset(4f, 4f)) }
                waitForIdle()
                mainClock.advanceTimeBy(800)
                waitForIdle()
            }
            val picture = wide().first()
            val words = wordsUnder(picture)
            val gap = words.top - picture.bottom
            val resting = wide().drop(1).first() to wordsUnder(wide().drop(1).first())
            mainClock.autoAdvance = false
            if (hover) onRoot().performMouseInput { moveTo(picture.center) }
            else runOnUiThread { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
            var most = 1f
            repeat(24) { frame ->
                mainClock.advanceTimeByFrame()
                val now = wide().minBy { abs(it.center.x - picture.center.x) + 0f }
                val under = wordsUnder(now)
                val scale = now.width / picture.width
                most = maxOf(most, scale)
                val how = if (hover) "hover" else "focus"
                assertTrue(abs(under.width / words.width - scale) < 0.01f, "$how frame $frame: the picture is at $scale, its words at ${under.width / words.width}")
                assertTrue(abs((under.top - now.bottom) - gap * scale) < 1.5f, "$how frame $frame: ${under.top - now.bottom} between them, $gap at rest and $scale")
                assertTrue(abs((under.left - now.left) - (words.left - picture.left) * scale) < 1.5f, "$how frame $frame: the words keep their place along the picture")
            }
            mainClock.autoAdvance = true
            waitForIdle()
            assertTrue(most > 1.01f, "the card was lifted at all ($most)")
            if (!hover) {
                // The ring is round all of the card.
                val card = focused()!!
                val now = wide().first()
                val under = wordsUnder(now)
                assertTrue(card.top <= now.top + 1f && card.bottom >= under.bottom - 1f && card.left <= now.left + 1f && card.right >= now.right - 1f, "the ring's card $card holds the picture $now and the words $under")
                assertTrue(card.inflate(FocusRingReach.value).bottom < 900f)
            }
            // Nothing beside it moved.
            val beside = wide().drop(1).first()
            assertTrue(abs(beside.left - resting.first.left) < 1f && abs(wordsUnder(beside).top - beside.bottom - (resting.second.top - resting.first.bottom)) < 1f, "the next card stayed as it was")
        }
    }

    private fun DesktopComposeUiTest.unclippedBounds(tag: String): List<Rect> =
        onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot }.filter { it.width > 0 }

    private fun DesktopComposeUiTest.wordsUnder(picture: Rect): Rect =
        unclippedBounds(CARD_CAPTION).filter { abs(it.center.x - picture.center.x) < picture.width * 0.3f && it.top > picture.center.y }.minBy { it.top }
}
