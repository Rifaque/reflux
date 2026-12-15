package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.rememberSearch
import kotlin.test.Test

/**
 * The renders of the Search page for its review sheet (UX-22): the idle page with suggestions, a result and nothing found, at the
 * sizes the sheet looks at. Saved as `review-search-<state>-<size>` where `-Preflux.screenshots` says; a render is the toolkit's
 * drawing on a computer, not a device's screen.
 */
@OptIn(ExperimentalTestApi::class)
class SearchRendersTest {
    @Test
    fun theIdleResultAndEmptyPagesAtTheReviewedSizes() {
        for (size in listOf(ReviewSize.PHONE, ReviewSize.PHONE_ON_ITS_SIDE, ReviewSize.LARGE_TABLET, ReviewSize.TELEVISION)) {
            val world = populated()
            for (title in listOf("Arrival", "Blade Runner 2049", "Interstellar")) world.library.setWatched(world.movie(title).item.id, true)
            world.library.rememberSearch("villeneuve")
            world.library.rememberSearch("heat")
            screen(world, FakePlatform(television = size.television), width = size.width, height = size.height, density = size.density) { app ->
                waitForIdle()
                runOnIdle { app.go(Destination.Search) }
                awaitText("Genres")
                awaitText("Suggested")
                save("review-search-idle-${size.name.lowercase()}")
                onNode(hasSetTextAction()).performTextInput("villeneuve")
                awaitText("Arrival")
                save("review-search-results-${size.name.lowercase()}")
                onNode(hasSetTextAction()).performTextReplacement("zzzz")
                awaitText("No matches for “zzzz”")
                save("review-search-empty-${size.name.lowercase()}")
            }
        }
    }
}
