package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import dev.reflux.ui.screens.DETAILS_SHEET
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** An episode on a phone (DETAIL-04): numbered title, room for the text, and a sheet for the rest, its description among it. */
@OptIn(ExperimentalTestApi::class)
class PhoneEpisodesTest {
    private val world = populated()
    private val show = world.show("Breaking Bad").item.id
    private val pageList = SemanticsMatcher("the page's list") { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null && it.config.getOrNull(SemanticsProperties.CollectionInfo) != null }
    private fun androidx.compose.ui.test.DesktopComposeUiTest.reach(matcher: SemanticsMatcher) {
        await("the page") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
        onNode(pageList).performScrollToNode(matcher)
        waitForIdle()
    }
    private val pilot = world.episodes("Breaking Bad").first().item.id

    @Test
    fun theTextHasRoomAtNormalSizeAndTheRowHasItsOwnButton() = screen(world, FakePlatform(), 360, 780) { app ->
        runOnIdle { app.navigator.open(Destination.Details(show)) }
        reach(hasText("1. Pilot", substring = true) and hasClickAction())
        val row = onNode(hasText("1. Pilot", substring = true) and hasClickAction()).fetchSemanticsNode().boundsInRoot
        // The row is the picture, a gap and the text: at 360 dp wide the text keeps at least 160 dp.
        assertTrue(row.width - 112f - 8f >= 160f, "room for the text: ${row.width - 120f}")
        val more = onNodeWithContentDescription("More for 1. Pilot").fetchSemanticsNode().boundsInRoot
        assertTrue(more.width >= 48f && more.height >= 48f, "a finger's target: $more")
        save("episode-phone-row")
    }

    @Test
    fun theDescriptionIsNotInTheListAndIsWholeInTheSheet() = screen(world, FakePlatform(), 360, 780) { app ->
        runOnIdle { app.navigator.open(Destination.Details(show)) }
        val description = hasText("In which Pilot happens.", substring = true)
        reach(hasContentDescription("More for 1. Pilot"))
        assertTrue(onAllNodes(description, useUnmergedTree = true).fetchSemanticsNodes().isEmpty(), "nothing stands between one episode and the next")
        onNodeWithContentDescription("More for 1. Pilot").performTouchInput { click() }
        await("the description in the sheet") { onAllNodes(description and hasAnyAncestor(hasTestTag(DETAILS_SHEET))).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun theSheetMarksTheEpisodeWatchedWithoutLeavingTheList() = screen(world, FakePlatform(), 360, 780) { app ->
        runOnIdle { app.navigator.open(Destination.Details(show)) }
        reach(hasContentDescription("More for 1. Pilot"))
        onNodeWithContentDescription("More for 1. Pilot").performTouchInput { click() }
        await("the sheet") { onAllNodes(hasTestTag(DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty() }
        assertTrue(onAllNodes(hasAnyAncestor(hasTestTag(DETAILS_SHEET)) and hasContentDescription("Mark as watched")).fetchSemanticsNodes().isNotEmpty())
        save("episode-phone-sheet")
        onNode(hasAnyAncestor(hasTestTag(DETAILS_SHEET)) and hasContentDescription("Mark as watched")).performSemanticsAction(SemanticsActions.OnClick)
        await("the episode to be watched") { app.isWatched(pilot, false) }
        await("the sheet to close") { onAllNodes(hasTestTag(DETAILS_SHEET)).fetchSemanticsNodes().isEmpty() }
        assertEquals(Destination.Details(show), app.navigator.current)
    }
}
