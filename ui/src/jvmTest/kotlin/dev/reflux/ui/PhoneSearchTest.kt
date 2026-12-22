package dev.reflux.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.SemanticAction
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.VideoFrame
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Search on a phone (SEARCH-03, SEARCH-06), with the system's keyboard up as an Android shell says it, and the mini-player open (B-169). */
@OptIn(ExperimentalTestApi::class)
class PhoneSearchTest {
    private var keyboardUp by mutableStateOf(false)
    private var hidden = 0

    private fun library() = TestWorld(metadata = false).apply {
        repeat(60) { file("Movies/Star Story ${it + 1} (20${10 + it % 15})/Star Story ${it + 1} (20${10 + it % 15}).mkv") }
        kotlinx.coroutines.runBlocking { populate() }
    }

    /** What a 360 by 740 dp phone shows; the keyboard takes [KEYBOARD] of it, its room given to the page. */
    private fun phone(block: DesktopComposeUiTest.(AppState, FakePlatform) -> Unit) {
        val platform = FakePlatform(docksVideo = true)
        val room = Modifier.composed { padding(bottom = if (keyboardUp) KEYBOARD.dp else 0.dp) }
        val system = object : SoftwareKeyboardController {
            override fun show() = Unit
            override fun hide() { hidden++ }
        }
        screen(library(), platform, width = 360, height = 740, keyboard = room, around = { CompositionLocalProvider(LocalSoftwareKeyboardController provides system) { it() } }) { app -> block(app, platform) }
    }

    private fun DesktopComposeUiTest.type(app: AppState, words: String) {
        onNode(hasSetTextAction()).performTouchInput { click() }
        runOnIdle { keyboardUp = true; app.systemKeyboardShown = true }
        onNode(hasSetTextAction()).performTextInput(words)
        await("results") { rows().isNotEmpty() }
        waitForIdle()
    }

    private fun DesktopComposeUiTest.rows(): List<Rect> =
        onAllNodes(SemanticsMatcher("a result") { node -> node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Star Story") == true }).fetchSemanticsNodes().map { it.boundsInRoot }.filter { it.height > 20f }

    private fun DesktopComposeUiTest.field(): Rect = onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot

    @Test
    fun threeResultsAreInSightWhileTypingWithTheMiniPlayerOpen() {
        for (playing in listOf(false, true)) phone { app, platform ->
            awaitText("Recently Added")
            if (playing) {
                runOnIdle { app.play(app.library.movies().first().item.id) }
                await("the film") { platform.players.isNotEmpty() && app.playback != null }
                runOnIdle { assertTrue(app.playback!!.collapse()) }
                await("the mini-player") { app.docked != null }
            }
            runOnIdle { app.go(Destination.Search) }
            await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
            type(app, "star")
            save("phone-search-typing${if (playing) "-playing" else ""}")
            val top = field().bottom
            val seen = rows().filter { it.top >= top && it.bottom <= 740f - KEYBOARD }
            assertTrue(seen.size >= 3, "at least three whole results between the field and the keyboard: ${seen.size} of ${rows()}")
            if (playing) {
                val video = onNodeWithTag(VIDEO_SURFACE).fetchSemanticsNode().let { Rect(it.positionInRoot, androidx.compose.ui.geometry.Size(it.size.width.toFloat(), it.size.height.toFloat())) }
                assertFalse(video.overlaps(Rect(0f, 0f, 360f, 740f)), "the picture steps aside and is not over the page: $video")
                // Put away, the keyboard gives the mini-player back.
                runOnIdle { keyboardUp = false; app.systemKeyboardShown = false }
                await("the dock again") { onNodeWithTag(VIDEO_SURFACE).fetchSemanticsNode().positionInRoot.x >= 0f }
            }
        }
    }

    /** On a tablet too: held up by the keyboard, the mini-player lay over the field and the results (B-243). */
    @Test
    fun onATabletTheMiniPlayerStepsAsideForTheKeyboard() {
        val platform = FakePlatform(docksVideo = true)
        val room = Modifier.composed { padding(bottom = if (keyboardUp) KEYBOARD.dp else 0.dp) }
        screen(library(), platform, width = 1280, height = 800, keyboard = room) { app ->
            awaitText("Recently Added")
            runOnIdle { app.play(app.library.movies().first().item.id) }
            await("the film") { platform.players.isNotEmpty() && app.playback != null }
            runOnIdle { assertTrue(app.playback!!.collapse()) }
            await("the mini-player") { app.docked != null && app.videoFrame is VideoFrame.Docked }
            runOnIdle { app.go(Destination.Search) }
            await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
            type(app, "star")
            save("tablet-search-typing-playing")
            await("the picture to step aside") { app.videoFrame == VideoFrame.Hidden }
            onAllNodes(SemanticsMatcher("Stop playing") { it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull() == "Stop playing" }).assertCountEquals(0)
            runOnIdle { keyboardUp = false; app.systemKeyboardShown = false }
            await("the dock again") { app.videoFrame is VideoFrame.Docked }
        }
    }

    /** Far down the results the field is where it was, and takes text; moving them by hand had put the keyboard away (AC-SEARCH-03-1). */
    @Test
    fun theFieldStaysInReachAndAScrollPutsTheKeyboardAway() = phone { app, _ ->
        runOnIdle { app.go(Destination.Search) }
        await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        type(app, "star")
        val at = field()
        val first = rows().minOf { it.top }
        assertTrue(first >= at.bottom, "the first result is under the field")
        repeat(12) { onRoot().performTouchInput { swipeUp(startY = 420f, endY = 200f, durationMillis = 80) }; waitForIdle() }
        assertEquals(at, field(), "the field has not moved")
        assertTrue(hidden > 0, "the keyboard was put away")
        assertEquals("star", app.searchQuery, "what was typed is kept")
        assertTrue(onAllNodes(SemanticsMatcher("a late one") { it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Star Story") == true }).fetchSemanticsNodes().isNotEmpty())
        onNode(hasSetTextAction()).performTextInput(" story")
        await("it takes text") { app.searchQuery.length == 10 }
    }

    /** The system takes the first Back for its keyboard; the next clears the search, and the one after that leaves (AC-SEARCH-06-2). */
    @Test
    fun backClearsTheSearchAndThenLeaves() = phone { app, _ ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Search) }
        await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        type(app, "star")
        runOnIdle { keyboardUp = false; app.systemKeyboardShown = false }
        runOnIdle { app.dispatch(SemanticAction.BACK) }
        waitForIdle()
        assertEquals("", app.searchQuery)
        assertEquals(Destination.Search, app.navigator.current)
        runOnIdle { app.dispatch(SemanticAction.BACK) }
        waitForIdle()
        assertTrue(app.navigator.current != Destination.Search)
    }

    /** Back while the results are still fading out behind the page opened from them returns to them as they were (AC-SEARCH-07-3). */
    @Test
    fun aQuickBackFromAResultReturnsToTheSearchAsItWas() = phone { app, _ ->
        runOnIdle { app.go(Destination.Search) }
        await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        type(app, "star")
        runOnIdle { keyboardUp = false; app.systemKeyboardShown = false }
        waitForIdle()
        mainClock.autoAdvance = false
        runOnUiThread { app.navigator.open(Destination.Details(app.library.movies().first().item.id)) }
        repeat(3) { mainClock.advanceTimeByFrame() }
        runOnUiThread { app.dispatch(SemanticAction.BACK) }
        assertEquals(Destination.Search, app.navigator.current, "Back left the page it was pressed on")
        assertEquals("star", app.searchQuery, "what was searched for is kept")
        mainClock.autoAdvance = true
    }

    /** A letter typed in the frame after clearing is there at once, and the picture of the old words is not (AC-UX-08-1). */
    @Test
    fun whatIsTypedRightAfterClearingIsThereAtOnce() = phone { app, _ ->
        runOnIdle { app.go(Destination.Search) }
        await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        type(app, "star")
        mainClock.autoAdvance = false
        onNodeWithContentDescription("Clear search").performTouchInput { click() }
        mainClock.advanceTimeByFrame()
        assertEquals("", app.searchQuery)
        onNode(hasSetTextAction()).performTextInput("d")
        mainClock.advanceTimeByFrame()
        assertEquals("d", onNode(hasSetTextAction()).fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
        mainClock.autoAdvance = true
        waitForIdle()
    }

    private companion object {
        const val KEYBOARD = 290f
    }
}
