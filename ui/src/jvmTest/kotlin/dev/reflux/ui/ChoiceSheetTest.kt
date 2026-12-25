package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.SemanticAction
import dev.reflux.ui.screens.DETAILS_SHEET
import dev.reflux.ui.screens.SHEET_HANDLE
import dev.reflux.ui.screens.SORT_BUTTON
import dev.reflux.ui.screens.VIEW_PANEL
import dev.reflux.ui.state.BackRoute
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The one frame of choices over a page on a phone: a show's seasons and an episode's actions are the sheet Sort and Filter are,
 * from the bottom edge and over the navigation; a pull down, a tap outside it and Back close it, and it can be opened again on
 * its way out.
 */
@OptIn(ExperimentalTestApi::class)
class ChoiceSheetTest {
    private val world = populated()
    private val show = world.show("Breaking Bad").item.id
    private val pageList = SemanticsMatcher("the page's list") { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null && it.config.getOrNull(SemanticsProperties.CollectionInfo) != null }
    private val pilotRow = hasText("1. Pilot", substring = true) and hasClickAction()

    private fun DesktopComposeUiTest.sheets() = onAllNodes(hasTestTag(DETAILS_SHEET)).fetchSemanticsNodes().size

    private fun DesktopComposeUiTest.pilotSheet(app: dev.reflux.ui.state.AppState) {
        runOnIdle { app.onSignal(InputSignal.Touch) }
        runOnIdle { app.navigator.open(Destination.Details(show)) }
        await("the page") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
        onNode(pageList).performScrollToNode(hasContentDescription("More for 1. Pilot"))
        waitForIdle()
        // A finger, as on a phone: a click here would be a mouse's that never moved, and the header, smaller for a mouse, takes the button from under it.
        onNodeWithContentDescription("More for 1. Pilot").performTouchInput { click() }
        await("the sheet") { sheets() == 1 }
    }

    @Test
    fun anEpisodesSheetComesFromTheBottomEdgeOverTheNavigation() = screen(world, FakePlatform(), 360, 780) { app ->
        pilotSheet(app)
        val sheet = onNodeWithTag(DETAILS_SHEET).fetchSemanticsNode().boundsInRoot
        assertEquals(0f, sheet.left, 1f, "edge to edge: $sheet")
        assertEquals(360f, sheet.right, 1f, "edge to edge: $sheet")
        assertEquals(780f, sheet.bottom, 1f, "down to the bottom edge, over the navigation: $sheet")
        // Headed by the episode: its picture's facts and the actions beneath.
        assertTrue(onAllNodes(hasAnyAncestor(hasTestTag(DETAILS_SHEET)) and hasText("S1 E1", substring = true)).fetchSemanticsNodes().isNotEmpty(), "the episode's facts head it")
        assertEquals(BackRoute.DISMISS, app.backRoute, "a Back gesture previews it giving way")
        runOnIdle { app.dispatch(SemanticAction.BACK) }
        await("the sheet to close on Back") { sheets() == 0 }
        assertEquals(Destination.Details(show), app.navigator.current, "Back closed the sheet, not the page")
    }

    /** A mouse at a phone's page: it moves first, the page answers it, and then it presses. */
    @Test
    fun aMouseThatComesToTheButtonOpensTheSheetToo() = screen(world, FakePlatform(), 360, 780) { app ->
        runOnIdle { app.onSignal(InputSignal.Touch) }
        runOnIdle { app.navigator.open(Destination.Details(show)) }
        await("the page") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
        onNode(pageList).performScrollToNode(hasContentDescription("More for 1. Pilot"))
        waitForIdle()
        runOnIdle { app.onSignal(InputSignal.PointerMove(30f, 0f)) }
        waitForIdle()
        onNodeWithContentDescription("More for 1. Pilot").performMouseInput { click() }
        await("the sheet") { sheets() == 1 }
    }

    @Test
    fun aLongTouchOnAnEpisodeOpensTheSameSheet() = screen(world, FakePlatform(), 360, 780) { app ->
        runOnIdle { app.onSignal(InputSignal.Touch) }
        runOnIdle { app.navigator.open(Destination.Details(show)) }
        await("the page") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
        onNode(pageList).performScrollToNode(pilotRow)
        waitForIdle()
        onNode(pilotRow).performTouchInput { longClick() }
        await("the sheet") { sheets() == 1 }
        assertTrue(onAllNodes(hasAnyAncestor(hasTestTag(DETAILS_SHEET)) and hasContentDescription("Mark as watched")).fetchSemanticsNodes().isNotEmpty())
        assertEquals(null, app.playback, "a long touch does not play")
    }

    @Test
    fun aPullDownClosesItAndAShortOneDoesNot() = screen(world, FakePlatform(), 360, 780) { app ->
        pilotSheet(app)
        val before = onNodeWithTag(DETAILS_SHEET).fetchSemanticsNode().boundsInRoot
        // A short, slow pull: it goes back up.
        onNodeWithTag(SHEET_HANDLE).performTouchInput { swipeDown(startY = centerY, endY = centerY + 12f, durationMillis = 600) }
        waitForIdle()
        assertEquals(1, sheets(), "a short pull leaves it open")
        assertEquals(before.top, onNodeWithTag(DETAILS_SHEET).fetchSemanticsNode().boundsInRoot.top, 1f, "and it went back up")
        // Pulled most of the way down: it closes.
        onNodeWithTag(SHEET_HANDLE).performTouchInput { swipeDown(startY = centerY, endY = centerY + before.height * 0.8f, durationMillis = 400) }
        await("the sheet to close on a pull") { sheets() == 0 }
        assertEquals(Destination.Details(show), app.navigator.current)
    }

    @Test
    fun aTapOutsideClosesItAndItOpensAgainOnItsWayOut() = screen(world, FakePlatform(), 360, 780) { app ->
        pilotSheet(app)
        onRoot().performTouchInput { click(Offset(180f, 60f)) }
        await("the sheet to close on a tap outside") { sheets() == 0 }
        // Opened, closed, and opened again before it has gone: one sheet, open.
        onNodeWithContentDescription("More for 1. Pilot").performTouchInput { click() }
        await("the sheet") { sheets() == 1 }
        mainClock.autoAdvance = false
        runOnIdle { app.dispatch(SemanticAction.BACK) }
        mainClock.advanceTimeBy(48)
        onNodeWithContentDescription("More for 1. Pilot").performSemanticsAction(SemanticsActions.OnClick)
        mainClock.advanceTimeBy(600)
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(1, sheets(), "one sheet")
        assertTrue(app.pageSheet != null, "and it is open")
    }

    @Test
    fun theSeasonsAreTheSameSheetAsSort() = screen(world, FakePlatform(), 412, 915) { app ->
        runOnIdle { app.onSignal(InputSignal.Touch) }
        runOnIdle { app.go(Destination.Movies) }
        awaitText("10 titles")
        onNodeWithTag(SORT_BUTTON).performClick()
        await("the orders") { onAllNodes(hasTestTag(VIEW_PANEL)).fetchSemanticsNodes().isNotEmpty() }
        val sort = onNodeWithTag(VIEW_PANEL).fetchSemanticsNode().boundsInRoot
        onNodeWithTag(SHEET_HANDLE).performTouchInput { swipeDown(startY = centerY, endY = centerY + sort.height * 0.8f, durationMillis = 400) }
        await("Sort to close on a pull") { app.viewPanel == null }
        runOnIdle { app.navigator.open(Destination.Details(show)) }
        await("the season button") { onAllNodes(hasContentDescription("Choose a season", substring = true) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        onNode(hasContentDescription("Choose a season", substring = true) and hasClickAction()).performClick()
        await("the seasons") { sheets() == 1 }
        val seasons = onNodeWithTag(DETAILS_SHEET).fetchSemanticsNode().boundsInRoot
        assertEquals(sort.left, seasons.left, 1f, "the same edges as Sort: $sort, $seasons")
        assertEquals(sort.right, seasons.right, 1f, "the same edges as Sort: $sort, $seasons")
        assertEquals(sort.bottom, seasons.bottom, 1f, "the same edges as Sort: $sort, $seasons")
    }
}
