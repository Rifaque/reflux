package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import dev.reflux.core.input.Key
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import androidx.compose.ui.input.key.Key as ComposeKey

/** B-271: a page opened by a click leaves no focus behind in the navigation, where a key would act on what nobody sees. */
@OptIn(ExperimentalTestApi::class)
class UnseenFocusTest {
    private val aCard = SemanticsMatcher("a card") { it.boundsInRoot.height > 150f && it.config.getOrNull(SemanticsProperties.ContentDescription) != null }

    /** As the window passes a key on: Reflux first, and the toolkit with what is not Reflux's. */
    private fun DesktopComposeUiTest.key(app: AppState, key: Key) {
        val toolkit = mapOf(Key.ENTER to ComposeKey.Enter, Key.TAB to ComposeKey.Tab, Key.ARROW_DOWN to ComposeKey.DirectionDown).getValue(key)
        if (!runOnIdle { app.onKey(key) }) onRoot().performKeyInput { pressKey(toolkit) }
        mainClock.advanceTimeBy(400)
        waitForIdle()
    }

    private fun DesktopComposeUiTest.focusedLeft(): Float? = onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.boundsInRoot?.left

    /** Home with focus in the navigation, put there by keys, then a film's page opened by a click. */
    private fun DesktopComposeUiTest.openedByAClick(app: AppState): Destination {
        awaitText("Recently Added")
        await("the navigation") { runOnIdle { app.focusNavigation?.invoke() }; (focusedLeft() ?: 999f) < 200f }
        val card = onAllNodes(aCard).fetchSemanticsNodes().first().boundsInRoot
        onRoot().performMouseInput { moveTo(Offset(card.center.x, card.top + 40f)); click(Offset(card.center.x, card.top + 40f)) }
        await("the film's page") { app.navigator.current is Destination.Details }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        return app.navigator.current
    }

    @Test
    fun enterDoesNotOpenWhatShowsNoFocus() = screen(populated(), width = 1440, height = 900) { app ->
        val page = openedByAClick(app)
        key(app, Key.ENTER)
        assertEquals(page, app.navigator.current)
    }

    @Test
    fun tabAndAnArrowBeginOnThePage() {
        for (first in listOf(Key.TAB, Key.ARROW_DOWN)) screen(populated(), width = 1440, height = 900) { app ->
            val page = openedByAClick(app)
            key(app, first)
            assertTrue((focusedLeft() ?: 0f) > 200f, "$first is on the page, not in the navigation: ${focusedLeft()}")
            assertEquals(page, app.navigator.current)
        }
    }
}
