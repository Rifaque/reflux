package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import dev.reflux.core.input.InputModality
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.Key
import dev.reflux.core.model.MediaId
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/** B-297: another kind of input has other sizes, and they wait for its first press to end: what is pressed stays under it. */
@OptIn(ExperimentalTestApi::class)
class PressKeepsThePageTest {
    private val world = populated()
    private val show = world.show("Breaking Bad").item.id
    private val more = "More for 1. Pilot"
    private val pageList = SemanticsMatcher("the page's list") {
        it.config.contains(SemanticsProperties.VerticalScrollAxisRange) && it.config.contains(SemanticsProperties.CollectionInfo) && it.config.contains(SemanticsActions.ScrollToIndex)
    }

    private fun DesktopComposeUiTest.page(app: AppState) {
        runOnIdle { app.navigator.open(Destination.Details(show)) }
        await("the page") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
        onNode(pageList).performScrollToNode(hasContentDescription(more))
        waitForIdle()
    }

    private fun DesktopComposeUiTest.place() = onNodeWithContentDescription(more).fetchSemanticsNode().boundsInRoot

    @Test
    fun aFingerAfterTheKeysFindsWhatItPressedAndTheSizesComeAfterwards() = screen(world, FakePlatform(), 360, 780) { app ->
        page(app)
        runOnIdle { app.onSignal(InputSignal.KeyPress(Key.ARROW_DOWN)) }
        waitForIdle()
        val before = place()
        onNodeWithContentDescription(more).performTouchInput { down(center) }
        waitForIdle()
        assertEquals(InputModality.TOUCH, app.input.modality)
        assertEquals(before, place(), "nothing moves while the finger is down")
        onNodeWithContentDescription(more).performTouchInput { moveBy(androidx.compose.ui.geometry.Offset(0f, 60f)); up() } // let go beside it: nothing opens
        waitForIdle()
        assertNotEquals(before, place(), "then the page has a finger's sizes")
    }

    @Test
    fun aMouseThatPressesWithoutHavingMovedFindsItToo() = screen(world, FakePlatform(), 360, 780) { app ->
        runOnIdle { app.onSignal(InputSignal.Touch) }
        page(app)
        val before = place()
        onNodeWithContentDescription(more).performMouseInput { moveTo(center); press() }
        waitForIdle()
        assertEquals(before, place())
        onNodeWithContentDescription(more).performMouseInput { release() }
    }

    @Test
    fun aPhoneHasAFingersSizesFromTheStart() = screen(world, FakePlatform(startsWithTouch = true), 360, 780) { app ->
        assertEquals(InputModality.TOUCH, app.input.modality)
        page(app)
        val before = place()
        runOnIdle { app.onSignal(InputSignal.Touch) }
        waitForIdle()
        assertEquals(before, place(), "the first touch changes nothing")
    }

    @Test
    fun aKeyEndsAPressTheWindowLost() = screen(world, FakePlatform(), 360, 780) { app ->
        runOnIdle { app.pressing = true; app.onSignal(InputSignal.KeyPress(Key.ARROW_DOWN)) }
        assertEquals(false, app.pressing)
    }
}
