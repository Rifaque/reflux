package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import dev.reflux.core.input.InputSignal
import dev.reflux.design.FormFactor
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test

/**
 * The navigation column on Home and Details at the six review sizes, the shrunk sidebar, and the television's rail at rest and
 * focused (UX-30, D-67): saved as `sidebar-<page>-<size>.png` where screenshots are asked for (`-Preflux.screenshots`), to be looked at.
 * What can be measured is measured in [SidebarLayoutTest]. A render is the toolkit's drawing on a computer, not a device.
 */
@OptIn(ExperimentalTestApi::class)
class SidebarRendersTest {
    private fun DesktopComposeUiTest.homeUp(app: AppState, size: ReviewSize) {
        waitUntil(timeoutMillis = 60_000) { onAllNodesWithText("Details").fetchSemanticsNodes().isNotEmpty() || onAllNodesWithText("Recently Added").fetchSemanticsNodes().isNotEmpty() }
        if (size.form != FormFactor.DESKTOP && !size.television) runOnIdle { app.onSignal(InputSignal.Touch) }
        waitForIdle()
        mainClock.advanceTimeBy(1_200)
    }

    private fun page(size: ReviewSize, name: String, details: Boolean = false, shrunk: Boolean = false, focusRail: Boolean = false) {
        val world = populated()
        screen(world, FakePlatform(television = size.television), width = size.width, height = size.height, density = size.density) { app ->
            if (details) {
                runOnIdle { app.navigator.open(Destination.Details(world.movie("Heat").item.id)) }
                await("details") { onAllNodesWithText("Heat", substring = true).fetchSemanticsNodes().isNotEmpty() }
                waitForIdle()
                mainClock.advanceTimeBy(1_200)
            } else {
                homeUp(app, size)
            }
            if (shrunk) {
                runOnIdle { app.toggleNavigationCollapsed() }
                waitForIdle()
                mainClock.advanceTimeBy(1_500)
            }
            if (focusRail) {
                runOnIdle { app.focusNavigation?.invoke() }
                waitForIdle()
                mainClock.advanceTimeBy(1_200)
            }
            save(name)
        }
    }

    @Test
    fun homeAtEverySize() {
        for (size in ReviewSize.entries) page(size, "sidebar-home-${size.name.lowercase()}")
    }

    @Test
    fun detailsAtEverySize() {
        for (size in ReviewSize.entries) page(size, "sidebar-details-${size.name.lowercase()}", details = true)
    }

    @Test
    fun shrunkAndTelevisionFocused() {
        page(ReviewSize.DESKTOP, "sidebar-home-desktop-shrunk", shrunk = true)
        page(ReviewSize.DESKTOP, "sidebar-details-desktop-shrunk", details = true, shrunk = true)
        page(ReviewSize.TELEVISION, "sidebar-home-television-focused", focusRail = true)
        page(ReviewSize.TELEVISION, "sidebar-details-television-focused", details = true, focusRail = true)
    }
}
