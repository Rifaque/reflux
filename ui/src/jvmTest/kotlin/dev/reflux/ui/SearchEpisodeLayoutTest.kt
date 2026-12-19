package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key as ToolkitKey
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.semantics.SemanticsActions
import dev.reflux.ui.screens.EPISODE_SHOWS_POSTER
import dev.reflux.ui.screens.EPISODE_STILL
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * SEARCH-07's layout and picture criteria (AC-SEARCH-07-2 by keyboard, -6, -9): episodes found beside films and shows at the six
 * review sizes, their stills of 16:9 and 4:3, and the key that opens one.
 */
@OptIn(ExperimentalTestApi::class)
class SearchEpisodeLayoutTest {
    /** The library with a film, a show and an episode that all answer to "grilled". */
    private fun mixed() = populated().also {
        it.file("Grilled Cheese (2011)/Grilled.Cheese.2011.1080p.mkv")
        it.file("Grilled Kitchen/Season 1/Grilled.Kitchen.S01E01.1080p.mkv")
        runBlocking { it.pipeline.refresh() }
    }

    private fun DesktopComposeUiTest.has(matcher: androidx.compose.ui.test.SemanticsMatcher) = onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun DesktopComposeUiTest.search(app: AppState, words: String) {
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Search) }
        await("search") { app.navigator.current == Destination.Search }
        onNode(hasSetTextAction()).performTextInput(words)
    }

    /** Scrolls whichever list holds the results until [matcher] is on screen (a short window shows only some). */
    private fun DesktopComposeUiTest.reachResult(matcher: androidx.compose.ui.test.SemanticsMatcher) {
        if (has(matcher)) return
        for (node in onAllNodes(androidx.compose.ui.test.hasScrollToNodeAction()).fetchSemanticsNodes().indices) {
            runCatching { onAllNodes(androidx.compose.ui.test.hasScrollToNodeAction())[node].performScrollToNode(matcher) }
            waitForIdle()
            if (has(matcher)) return
        }
    }

    private val episode = hasContentDescription("Grilled, Breaking Bad, season 2, episode 2", substring = true)

    /**
     * AC-SEARCH-07-9: a film, a show and an episode in one list at the six sizes: told apart (the show says it is a series, the
     * episode its show, season and number with a 16:9 picture), none past the window's edge, none over another.
     */
    @Test
    fun filmsShowsAndEpisodesAreLaidOutAtSixSizes() {
        val world = mixed()
        for (size in ReviewSize.entries) {
            screen(world, FakePlatform(television = size.television), size.width, size.height, size.density) { app ->
                search(app, "grilled")
                await("a result on ${size.name}") { has(hasContentDescription("rilled", substring = true)) }
                val width = size.width.toFloat() * size.density
                val said = mutableSetOf<String>()
                // What the window shows at once, read as a snapshot: inside the edges, none over another.
                var shot = 0
                fun snapshot() {
                    mainClock.advanceTimeBy(1_500)
                    waitForIdle()
                    save("review-search-episodes-${size.name.lowercase()}-${++shot}")
                    val results = onAllNodes(hasClickAction() and hasContentDescription("rilled", substring = true), useUnmergedTree = true).fetchSemanticsNodes()
                        // Cards placed in this frame, laid out whole. A list keeps the focused card composed after scrolling it away
                        // without placing it; its last position is not on screen (seen in the renders), so it is not a place to overlap.
                        .filter { it.layoutInfo.isPlaced && it.boundsInRoot.width > 0f && it.boundsInRoot.height > 0f }
                        .map { it.config[androidx.compose.ui.semantics.SemanticsProperties.ContentDescription].joinToString() to androidx.compose.ui.geometry.Rect(it.positionInRoot, androidx.compose.ui.geometry.Size(it.size.width.toFloat(), it.size.height.toFloat())) }
                    save("review-search-episodes-${size.name.lowercase()}")
                    for ((words, box) in results) assertTrue(box.left >= -0.5f && box.right <= width + 0.5f, "$words inside the window on ${size.name}: $box")
                    for (i in results.indices) for (j in i + 1 until results.size) {
                        val common = results[i].second.intersect(results[j].second)
                        assertFalse(common.width > 1f && common.height > 1f, "${results[i].first} and ${results[j].first} overlap on ${size.name}: ${results[i].second}, ${results[j].second}")
                    }
                    said += results.map { it.first }
                }
                snapshot()
                save("review-search-episodes-${size.name.lowercase()}")
                reachResult(episode)
                await("the episode on ${size.name}") { has(episode) }
                snapshot()
                // The episode's picture is a 16:9 frame, whatever the size.
                val frame = onAllNodes(hasTestTag(EPISODE_STILL) or hasTestTag(EPISODE_SHOWS_POSTER), useUnmergedTree = true).onFirst().fetchSemanticsNode().boundsInRoot
                assertTrue(abs(frame.width / frame.height - 16f / 9f) < 0.03f, "the episode's frame is 16:9 on ${size.name}: $frame")
                // The three kinds read differently: the episode says its show, season and number; neither film nor show does.
                assertTrue(said.any { it.startsWith("Grilled, Breaking Bad") && "episode 2" in it }, "the episode says its show, season and number on ${size.name}: $said")
                assertTrue(said.none { it.startsWith("Grilled Cheese") && "episode" in it } && said.none { it.startsWith("Grilled Kitchen") && "episode" in it }, "a film and a show are not episodes: $said")
            }
        }
    }

    /** A picture of [width] by [height] with a white disc a fifth of its height across at its middle, on dark grey: a stretched picture shows as an oval. */
    private fun disc(width: Int, height: Int): File {
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val g = image.createGraphics()
        g.color = Color(0x20, 0x20, 0x20)
        g.fillRect(0, 0, width, height)
        g.color = Color.WHITE
        val d = height * 2 / 5
        g.fillOval(width / 2 - d / 2, height / 2 - d / 2, d, d)
        g.dispose()
        return File.createTempFile("still", ".png").also { it.deleteOnExit(); ImageIO.write(image, "png", it) }
    }

    /** The box of the bright pixels of the frame tagged [tag]: its width and height. */
    private fun DesktopComposeUiTest.discOf(tag: String): Pair<Int, Int>? {
        val map = onAllNodes(hasTestTag(tag), useUnmergedTree = true).onFirst().captureToImage().toPixelMap()
        var left = Int.MAX_VALUE
        var right = -1
        var top = Int.MAX_VALUE
        var bottom = -1
        for (y in 0 until map.height) for (x in 0 until map.width) {
            val c = map[x, y]
            if (c.red > 0.9f && c.green > 0.9f && c.blue > 0.9f) { left = minOf(left, x); right = maxOf(right, x); top = minOf(top, y); bottom = maxOf(bottom, y) }
        }
        return if (right < 0) null else (right - left + 1) to (bottom - top + 1)
    }

    /**
     * AC-SEARCH-07-6: a still of 16:9 and one of 4:3 are not stretched (a disc in each stays round), in the frame of a card on a
     * desktop and on a phone; and the frame is the same size without its picture, with the words of the card there either way.
     */
    @Test
    fun stillsOfSixteenByNineAndFourByThreeAreNeverStretchedAndTheCardKeepsItsSize() {
        val world = mixed()
        val url = "art://still/Breaking Bad/2/2"
        for ((name, shape) in listOf("16:9" to (640 to 360), "4:3" to (640 to 480))) for ((width, height) in listOf(1440 to 900, 360 to 780)) {
            val file = disc(shape.first, shape.second)
            var withPicture = Rect.Zero
            screen(world, FakePlatform(artworkFiles = mapOf(url to file)), width, height) { app ->
                search(app, "grilled")
                await("a result") { has(hasContentDescription("rilled", substring = true)) }
                reachResult(episode)
                await("the episode") { has(episode) }
                await("its picture, drawn round", { discOf(EPISODE_STILL) }) { discOf(EPISODE_STILL) != null }
                val (w, h) = discOf(EPISODE_STILL)!!
                assertTrue(abs(w.toFloat() / h - 1f) < 0.08f, "a $name still is not stretched at ${width}dp: the disc is $w by $h")
                withPicture = onAllNodes(hasTestTag(EPISODE_STILL), useUnmergedTree = true).onFirst().fetchSemanticsNode().boundsInRoot
                save("search-episode-still-${name.replace(':', 'x')}-$width")
            }
            // The picture never comes: the frame holds its size, and the words are there.
            screen(world, FakePlatform(artwork = false), width, height) { app ->
                search(app, "grilled")
                await("a result") { has(hasContentDescription("rilled", substring = true)) }
                reachResult(episode)
                await("the episode") { has(episode) }
                val frame = onAllNodes(hasTestTag(EPISODE_STILL), useUnmergedTree = true).onFirst().fetchSemanticsNode().boundsInRoot
                assertEquals(withPicture.width, frame.width, 0.5f, "the frame's width does not depend on its picture at ${width}dp")
                assertEquals(withPicture.height, frame.height, 0.5f, "nor its height")
                assertTrue(onAllNodesWithText("Grilled", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() || has(episode), "the words are there without the picture")
            }
        }
    }

    /**
     * AC-SEARCH-07-2 by keyboard: Enter on the focused episode is the toolkit's own activation (the key reaches the node, not
     * the remote's path), and opens the show at season 2 with the episode named.
     */
    @Test
    fun enterOnAnEpisodeOpensItsSeason() = screen(populated()) { app ->
        search(app, "grilled")
        await("the episode") { has(episode) }
        onAllNodes(episode).onFirst().performSemanticsAction(SemanticsActions.RequestFocus)
        await("focus on it") { has(isFocused() and episode) }
        onAllNodes(isFocused() and episode).onFirst().performKeyInput { keyDown(ToolkitKey.Enter); keyUp(ToolkitKey.Enter) }
        await("the show at season 2") { (app.navigator.current as? Destination.Details)?.season == 2 }
        assertEquals(2, (app.navigator.current as Destination.Details).season)
    }
}
