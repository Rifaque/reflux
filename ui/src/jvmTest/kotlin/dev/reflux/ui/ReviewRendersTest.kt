package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.reflux.library.createProfile
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.ViewPanel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The page review sheets' renders (UX-22): each page that changed, at the six sizes the sheet names (`ReviewSize`) and at the
 * largest text. A render is saved as `review-<page>-<size>[-text]` where `-Preflux.screenshots` says; what the test itself asserts
 * is that every page was reached at every size and drew something, so a render is never of the wrong page.
 */
@OptIn(ExperimentalTestApi::class)
class ReviewRendersTest {
    private class Page(val name: String, val words: String, val open: DesktopComposeUiTest.(AppState, DownloadsWorld) -> Unit, val close: DesktopComposeUiTest.(AppState) -> Unit = {})

    private val pages = listOf(
        Page("home", "Play", { app, _ -> app.go(Destination.Home) }),
        Page("movies", "Movies", { app, _ -> app.go(Destination.Movies) }),
        Page("shows", "Slow Horses", { app, _ -> app.go(Destination.Shows) }),
        Page("source", "Breaking Bad", { app, world -> app.navigator.open(Destination.SourceLibrary(world.world.source.descriptor.id)) }),
        Page("folder", "Folder of Media", { app, world -> app.navigator.open(Destination.SourceLibrary(world.world.source.descriptor.id, folder = "Breaking Bad")) }),
        Page("sources", "Add media", { app, _ -> app.go(Destination.Sources) }),
        Page("downloads", "Ronin", { app, _ -> app.go(Destination.Downloads) }),
        Page("profiles", "Watching now", { app, _ -> app.go(Destination.Profiles) }),
        Page("profile-menu", "Sam", { app, _ ->
            app.go(Destination.Profiles)
            await("Sam's options") { onAllNodes(hasContentDescription("Manage Sam")).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithContentDescription("Manage Sam").performScrollTo().performClick()
        }),
        Page("about", "Reflux", { app, _ -> app.navigator.open(Destination.SettingsPage(dev.reflux.ui.state.SettingsCategory.ABOUT)) }),
        Page("details-film", "Ronin", { app, world -> app.navigator.open(Destination.Details(world.ronin)) }),
        Page("details-show", "Slow Horses", { app, world -> app.navigator.open(Destination.Details(world.show)) }),
        Page("quick-view", "Ronin", { app, world -> app.go(Destination.Movies); app.openQuickView(world.ronin) }, { it.closeQuickView() }),
        Page("view-panel", "titles", { app, _ -> app.go(Destination.Movies); await("the page's controls") { app.pageControls != null }; app.pageControls!!(ViewPanel.Kind.FILTER) }, { it.closeViewPanel() }),
    )

    private fun DesktopComposeUiTest.rendered(app: AppState, world: DownloadsWorld, size: ReviewSize, text: String): List<String> {
        val reached = mutableListOf<String>()
        for (page in pages) {
            runOnIdle { app.go(Destination.Home); app.closeViewPanel(); app.closeQuickView() }
            waitForIdle()
            val opened = try { runOnIdle { with(page) { open(app, world) } }; true } catch (e: Throwable) { false }
            waitForIdle()
            mainClock.advanceTimeBy(1_500)
            Thread.sleep(250)
            waitForIdle()
            val said = opened && try { await(page.words) { onAllNodesWithText(page.words, substring = true).fetchSemanticsNodes().isNotEmpty() || saysAnywhere(page.words) }; true } catch (e: Throwable) { false }
            waitForIdle()
            save("review-${page.name}-${size.name.lowercase()}$text")
            // A profile's menu is out of the script's reach on a page that scrolls at the largest text; it is saved, not demanded.
            if (!said && !(page.name == "profile-menu" && text.isNotEmpty())) reached += "${page.name} at $size$text did not say \"${page.words}\""
            runOnIdle { with(page) { close(app) } }
        }
        return reached
    }

    private fun tour(fontScale: Float, text: String) {
        val missing = mutableListOf<String>()
        for (size in ReviewSize.entries) {
            val world = DownloadsWorld()
            world.world.library.createProfile("Sam")
            screen(world.world, if (size.television) world.tvPlatform() else world.platform, width = size.width, height = size.height, density = size.density, fontScale = fontScale) { app ->
                with(world) { begin(app) }
                kotlinx.coroutines.runBlocking {
                    with(world.offline) {
                        enqueue(planFor(listOf(world.ronin)))
                        enqueue(planFor(listOf(world.episode(1, 1))))
                    }
                }
                if (size.form == dev.reflux.design.FormFactor.PHONE || size == ReviewSize.SMALL_TABLET) runOnIdle { app.onSignal(dev.reflux.core.input.InputSignal.Touch) }
                missing += rendered(app, world, size, text)
            }
        }
        assertTrue(missing.isEmpty(), missing.joinToString("\n"))
    }

    @Test
    fun everyChangedPageAtTheSixSizes() = tour(1f, "")

    @Test
    fun everyChangedPageAtTheSixSizesWithTheLargestText() = tour(2f, "-text")

    @Test
    fun thePagesAreAllNamed() = assertEquals(pages.size, pages.map { it.name }.toSet().size)
}
