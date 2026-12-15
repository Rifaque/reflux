package dev.reflux.ui

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import dev.reflux.core.input.Key
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Left at the beginning of a field's text leaves the field toward the navigation, with a remote as from any other control; a
 * keyboard's caret keeps what it does (the Fire TV walk, 2026-12-14: with focus in the empty search field Left did nothing).
 */
@OptIn(ExperimentalTestApi::class)
class SearchFieldLeftTest {
    private fun androidx.compose.ui.test.DesktopComposeUiTest.inNavigation() =
        onAllNodes(isFocused() and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun leftInTheEmptyFieldReachesTheNavigationOnATelevision() = television { app ->
        awaitText("Recently Added")
        runOnIdle { app.navigator.show(Destination.Search) }
        await("the field") { app.textInputActive }
        remote(app, Key.ARROW_LEFT)
        await("the navigation") { !app.textInputActive && inNavigation() }
    }

    @Test
    fun leftWithTextBeforeTheCaretMovesTheCaretNotTheFocus() = television { app ->
        awaitText("Recently Added")
        runOnIdle { app.navigator.show(Destination.Search) }
        await("the field") { app.textInputActive }
        runOnIdle { app.searchQuery = "heat" }
        waitForIdle()
        remote(app, Key.ARROW_LEFT)
        assertTrue(app.textInputActive, "the caret is after the text: Left is the caret's")
        assertEquals(Destination.Search, app.navigator.current)
    }

    @Test
    fun aKeyboardsLeftInTheEmptyFieldIsStillTheCarets() = screen(populated()) { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Search) }
        await("the field") { app.textInputActive }
        runOnIdle { assertTrue(!app.onKey(Key.ARROW_LEFT), "the toolkit's, as a caret's") }
        assertTrue(app.textInputActive)
    }
}
