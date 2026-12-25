package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.rightClick
import dev.reflux.core.input.InputSignal
import dev.reflux.ui.screens.DETAILS_SHEET
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.core.input.SemanticAction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A whole season marked watched or unwatched (DETAIL-01), from the season's own sheet: beside the season on a phone, and the
 * season's tab's own action elsewhere. A season partly seen offers both, and Undo puts each episode back as it was.
 */
@OptIn(ExperimentalTestApi::class)
class SeasonMarksTest {
    private val world = populated()
    private val show = world.show("Breaking Bad").item.id
    private val firstSeason = world.episodes("Breaking Bad").filter { (it.item as dev.reflux.core.model.Episode).seasonNumber == 1 }.map { it.item.id }
    private val inSheet = hasAnyAncestor(hasTestTag(DETAILS_SHEET))

    private fun DesktopComposeUiTest.there(action: String) = onAllNodes(inSheet and hasContentDescription(action, substring = true)).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.undoNotice() = onNode(SemanticsMatcher("a notice that can be undone") { it.config.getOrNull(SemanticsActions.OnClick)?.label == "Undo" })
    private fun DesktopComposeUiTest.offersUndo() = onAllNodes(SemanticsMatcher("a notice that can be undone") { it.config.getOrNull(SemanticsActions.OnClick)?.label == "Undo" }).fetchSemanticsNodes().isNotEmpty()
    // What the library keeps for each episode, not what the screen holds while a mark is saved (that is held under the season's id).
    private fun AppState.seenOfFirst() = firstSeason.count { library.watchState(it)?.completed == true }
    private fun DesktopComposeUiTest.sheetOpen() = onAllNodes(hasTestTag(DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun aPhoneMarksASeasonWatchedFromItsSheetAndUndoPutsItBack() = screen(world, FakePlatform(), 360, 780) { app ->
        runOnIdle { app.onSignal(InputSignal.Touch) }
        runOnIdle { app.navigator.open(Destination.Details(show)) }
        await("the season's actions") { onAllNodes(hasContentDescription("More for Season 1")).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithContentDescription("More for Season 1").performTouchInput { click() }
        await("the season's sheet") { sheetOpen() }
        assertTrue(there("Mark season as watched"), "a season not seen offers to mark it watched")
        assertFalse(there("Mark season as unwatched"), "and nothing to take back")
        assertTrue(there("All ${firstSeason.size} episodes"), "saying what it changes")
        save("season-phone-sheet")
        onNode(inSheet and hasContentDescription("Mark season as watched", substring = true)).performSemanticsAction(SemanticsActions.OnClick)
        await("every episode of the season watched") { app.seenOfFirst() == firstSeason.size }
        await("the sheet to close") { !sheetOpen() }
        await("the notice", { app.notice }) { app.notice == "${firstSeason.size} episodes marked as watched." && offersUndo() }
        undoNotice().performSemanticsAction(SemanticsActions.OnClick)
        await("each episode as it was") { app.seenOfFirst() == 0 }
        assertEquals(Destination.Details(show), app.navigator.current)
    }

    @Test
    fun aSeasonPartlySeenOffersBothAndMarksOnlyWhatItSays() = screen(world, FakePlatform(), 360, 780) { app ->
        runOnIdle { app.onSignal(InputSignal.Touch) }
        runOnIdle { app.setWatched(firstSeason.first(), true) }
        await("one episode seen") { app.seenOfFirst() == 1 }
        runOnIdle { app.navigator.open(Destination.Details(show)) }
        await("the season's actions") { onAllNodes(hasContentDescription("More for Season 1")).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithContentDescription("More for Season 1").performTouchInput { click() }
        await("the season's sheet") { sheetOpen() }
        assertTrue(there("Mark season as watched") && there("The ${firstSeason.size - 1} not yet seen"), "the rest to mark watched")
        assertTrue(there("Mark season as unwatched") && there("The 1 already seen"), "and what was seen to take back")
        save("season-phone-sheet-partly")
        onNode(inSheet and hasContentDescription("Mark season as unwatched", substring = true)).performSemanticsAction(SemanticsActions.OnClick)
        await("nothing of the season watched") { app.seenOfFirst() == 0 }
    }

    @Test
    fun aSeasonTabsOwnActionOpensTheSameChoicesAsAMenu() = screen(world, FakePlatform(), 1440, 900) { app ->
        runOnIdle { app.navigator.open(Destination.Details(show)) }
        val tab = SemanticsMatcher("Season 2's tab") { node ->
            node.config.getOrNull(SemanticsProperties.Role) == androidx.compose.ui.semantics.Role.Tab &&
                node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { it.startsWith("Season 2") }
        }
        // The tab's role and its description meet in the merged tree: the description is said by the tab's content.
        await("the season tabs") { onAllNodes(tab).fetchSemanticsNodes().isNotEmpty() }
        onNode(tab).performMouseInput { rightClick() }
        await("Season 2's sheet") { sheetOpen() }
        assertTrue(there("Mark season as watched"), "the season's own choices")
        assertTrue(onAllNodes(inSheet and hasText("Season 2", substring = true)).fetchSemanticsNodes().isNotEmpty(), "headed by the season whose tab it was")
        save("season-desktop-menu")
        // Without a right-click: the button at the end of the tabs opens the chosen season's sheet.
        runOnIdle { app.dispatch(SemanticAction.BACK) }
        await("closed") { !sheetOpen() }
        onNodeWithContentDescription("More for Season 1").performTouchInput { click() }
        await("Season 1's sheet") { sheetOpen() }
        assertTrue(there("Mark season as watched"))
        assertTrue(onAllNodes(inSheet and hasText("Season 1", substring = true)).fetchSemanticsNodes().isNotEmpty(), "the season chosen")
    }
}
