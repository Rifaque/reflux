package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import dev.reflux.library.createProfile
import dev.reflux.library.profiles
import dev.reflux.library.setGuestEnabled
import dev.reflux.library.setSourceForGuests
import dev.reflux.ui.state.Destination
import kotlin.test.Test

/**
 * The renders of the Profile pages for the review sheet: the list with its folded groups, one opened, the question of who is watching,
 * a guest's page, and the list at 200 % text. Saved as `review-profiles-<state>-<size>` where `-Preflux.screenshots` says; a render is
 * the toolkit's drawing on a computer, not a device's screen.
 */
@OptIn(ExperimentalTestApi::class)
class ProfileRendersTest {
    @Test
    fun theProfilePagesAtTheReviewedSizes() {
        for (size in ReviewSize.entries) {
            val two = twoSources()
            val library = two.world.library
            library.createProfile("Sam")
            library.createProfile("Robin")
            library.setGuestEnabled(true)
            library.setSourceForGuests(two.other.descriptor.id, true)
            val name = size.name.lowercase()
            for ((suffix, scale) in listOf("" to 1f, "-text200" to 2f)) {
                if (scale > 1f && size != ReviewSize.PHONE && size != ReviewSize.DESKTOP) continue
                screen(two.world, FakePlatform(television = size.television), width = size.width, height = size.height, density = size.density, fontScale = scale) { app ->
                    await("the profiles") { app.profiles.size >= 3 }
                    runOnIdle { app.go(Destination.Profiles) }
                    awaitText("Who's watching")
                    save("review-profiles-list-$name$suffix")
                    if (scale == 1f) {
                        onNode(androidx.compose.ui.test.hasScrollToNodeAction()).performScrollToNode(androidx.compose.ui.test.hasText("Shared device"))
                        onNodeWithText("Shared device").performClick()
                        onNode(androidx.compose.ui.test.hasScrollToNodeAction()).performScrollToNode(androidx.compose.ui.test.hasText("Guests"))
                        save("review-profiles-shared-$name")
                        runOnIdle { app.askWhoIsWatching() }
                        awaitText("Who's watching?")
                        save("review-profiles-gate-$name")
                        runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
                        runOnIdle { app.startGuestVisit() }
                        await("the guest") { app.isGuest }
                        runOnIdle { app.go(Destination.Profiles) }
                        awaitText("End guest visit")
                        save("review-profiles-guest-$name")
                    }
                }
            }
        }
    }
}
