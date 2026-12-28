package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithText
import dev.reflux.core.input.InputSignal
import dev.reflux.design.FormFactor
import dev.reflux.design.NavigationStyle
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * UX-30 as D-67 sets it: the navigation is a solid column attached to the window's left edge, a part of the layout. These
 * measure where it stands against the window and the page, in each layout and at rest and open; the renders
 * ([SidebarRendersTest]) are for the eye. Bounds are in dp.
 */
@OptIn(ExperimentalTestApi::class)
class SidebarLayoutTest {
    private fun DesktopComposeUiTest.column(size: ReviewSize): Rect = onAllNodes(hasTestTag(NAVIGATION_COLUMN)).fetchSemanticsNodes().single().boundsInRoot.inDp(size)

    private fun DesktopComposeUiTest.page(size: ReviewSize): Rect =
        onAllNodes(hasTestTag(NAVIGATION_PAGE)).fetchSemanticsNodes().single().boundsInRoot.inDp(size)

    private fun Rect.inDp(size: ReviewSize) = Rect(left / size.dp, top / size.dp, right / size.dp, bottom / size.dp)

    private fun DesktopComposeUiTest.homeUp(app: AppState, size: ReviewSize) {
        waitUntil(timeoutMillis = 60_000) { onAllNodes(hasText("Details") or hasContentDescription("Details")).fetchSemanticsNodes().isNotEmpty() }
        if (size.form != FormFactor.DESKTOP && !size.television) runOnIdle { app.onSignal(InputSignal.Touch) }
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
    }

    private fun DesktopComposeUiTest.detailsUp(app: AppState, world: TestWorld) {
        runOnIdle { app.navigator.open(Destination.Details(world.movie("Heat").item.id)) }
        await("details") { onAllNodesWithText("Heat", substring = true).fetchSemanticsNodes().isNotEmpty() }
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
    }

    private fun run(size: ReviewSize, block: DesktopComposeUiTest.(AppState, TestWorld) -> Unit) {
        val world = populated()
        screen(world, FakePlatform(television = size.television), width = size.width, height = size.height, density = size.density) { app -> block(app, world) }
    }

    /** The column touches the window's left, top and bottom edges, and the page begins where it ends: nothing is beside it but the hairline. */
    private fun DesktopComposeUiTest.assertAttached(size: ReviewSize, width: Float, what: String) {
        val column = column(size)
        assertEquals(0f, column.left, 0.5f, "$what: no margin at the window's left")
        assertEquals(0f, column.top, 0.5f, "$what: no margin at the top")
        assertEquals(size.height * size.density / size.dp, column.bottom, 0.5f, "$what: it runs to the bottom")
        assertEquals(width, column.width, 0.5f, "$what: its width")
        val page = page(size)
        assertEquals(column.right, page.left, 0.5f, "$what: the page, and its artwork, begin at the column's right edge")
        assertEquals(size.width * size.density / size.dp, page.right, 0.5f, "$what: and run to the window's right")
    }

    @Test
    fun aDesktopSidebarIsFlushAndThePageBeginsAtItsEdge() = run(ReviewSize.DESKTOP) { app, world ->
        homeUp(app, ReviewSize.DESKTOP)
        assertAttached(ReviewSize.DESKTOP, NavigationStyle.SIDEBAR.widthDp, "Home")
        detailsUp(app, world)
        assertAttached(ReviewSize.DESKTOP, NavigationStyle.SIDEBAR.widthDp, "Details")
    }

    @Test
    fun aShrunkSidebarKeepsItsEdgeAndThePageFollows() = run(ReviewSize.DESKTOP) { app, world ->
        homeUp(app, ReviewSize.DESKTOP)
        runOnIdle { app.toggleNavigationCollapsed() }
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        assertAttached(ReviewSize.DESKTOP, NavigationStyle.COLLAPSED_SIDEBAR_DP, "Home, shrunk")
        detailsUp(app, world)
        assertAttached(ReviewSize.DESKTOP, NavigationStyle.COLLAPSED_SIDEBAR_DP, "Details, shrunk")
        runOnIdle { app.toggleNavigationCollapsed() }
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        assertAttached(ReviewSize.DESKTOP, NavigationStyle.SIDEBAR.widthDp, "Details, widened again")
    }

    @Test
    fun theSmallTabletsRailIsFixedAndFlush() = run(ReviewSize.SMALL_TABLET) { app, world ->
        homeUp(app, ReviewSize.SMALL_TABLET)
        assertAttached(ReviewSize.SMALL_TABLET, NavigationStyle.RAIL.widthDp, "Home")
        detailsUp(app, world)
        assertAttached(ReviewSize.SMALL_TABLET, NavigationStyle.RAIL.widthDp, "Details")
        // It does not collapse by itself, whatever the window.
        assertFalse(NavigationStyle.RAIL.collapsible)
    }

    @Test
    fun aPhoneKeepsItsBarAndHasNoColumn() = run(ReviewSize.PHONE) { app, _ ->
        homeUp(app, ReviewSize.PHONE)
        assertTrue(onAllNodes(hasTestTag(NAVIGATION_COLUMN)).fetchSemanticsNodes().isEmpty())
        assertEquals(0f, page(ReviewSize.PHONE).left, 0.5f)
    }

    @Test
    fun aPhoneOnItsSideIsAsItWas() = run(ReviewSize.PHONE_ON_ITS_SIDE) { app, _ ->
        homeUp(app, ReviewSize.PHONE_ON_ITS_SIDE)
        // D-67 leaves the phone alone: its floating rail is 72 dp wide, and Home's artwork still runs under it.
        assertEquals(NavigationStyle.COMPACT_RAIL.widthDp, column(ReviewSize.PHONE_ON_ITS_SIDE).width, 0.5f)
        assertEquals(0f, page(ReviewSize.PHONE_ON_ITS_SIDE).left, 0.5f)
    }

    @Test
    fun theTelevisionsRailIsNarrowAtRestAndOpensOverThePageWithoutMovingIt() = run(ReviewSize.TELEVISION) { app, world ->
        val size = ReviewSize.TELEVISION
        for (details in listOf(false, true)) {
            if (details) detailsUp(app, world) else homeUp(app, size)
            runOnIdle { app.focusPage?.invoke() }
            waitForIdle()
            mainClock.advanceTimeBy(1_500)
            assertAttached(size, NavigationStyle.TV_RAIL.widthDp, if (details) "Details at rest" else "Home at rest")
            val resting = page(size)

            runOnIdle { app.focusNavigation?.invoke() }
            waitForIdle()
            mainClock.advanceTimeBy(1_500)
            val open = column(size)
            assertEquals(0f, open.left, 0.5f, "open, it is still at the window's edge")
            assertTrue(open.width > NavigationStyle.TV_RAIL.widthDp + 100f, "open, it shows the names: ${open.width}")
            assertEquals(resting, page(size), "the page did not move or change size while the rail opened")

            runOnIdle { app.focusPage?.invoke() }
            waitForIdle()
            mainClock.advanceTimeBy(1_500)
            assertEquals(NavigationStyle.TV_RAIL.widthDp, column(size).width, 0.5f, "closed again")
            assertEquals(resting, page(size))
        }
    }
}
