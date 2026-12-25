package dev.reflux.ui

import dev.reflux.ui.state.SettingsCategory
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.reflux.core.update.Ed25519Verifier
import dev.reflux.core.update.InstallKind
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.UpdateSupport
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** UPD-02, UPD-05, UPD-06 on the pages: what Settings and About say, that nothing is asked while checks are off, and the notice. */
@OptIn(ExperimentalTestApi::class)
class UpdatesUiTest {
    private fun DesktopComposeUiTest.shows(text: String, substring: Boolean = false) =
        onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty()

    private val desktopSupport = { site: UpdateFixtures.Site, kind: InstallKind ->
        UpdateSupport(kind, site, "https://example.test/releases", UpdateFixtures.keys, Ed25519Verifier)
    }

    @Test
    fun aStoreBuildSaysWhoUpdatesItAndHasNoSwitch() {
        for ((kind, words) in listOf(InstallKind.GOOGLE_PLAY to "Google Play", InstallKind.AMAZON_APPSTORE to "the Amazon Appstore")) {
            screen(populated(), FakePlatform(updates = UpdateSupport(kind)), height = 2400) { app ->
                awaitText("Recently Added")
                openSettings(app, SettingsCategory.ABOUT)
                await("updated through $words") { shows("Updated through $words.", substring = true) }
                assertFalse(shows("Check for updates"))
                runOnIdle { app.navigator.open(Destination.About) }
                awaitText("Privacy")
                assertTrue(shows("Updated through $words."))
            }
        }
    }

    @Test
    fun aDevelopmentBuildShowsNothingAboutUpdates() = screen(populated(), FakePlatform(updates = UpdateSupport(InstallKind.DEVELOPMENT)), height = 2400) { app ->
        awaitText("Recently Added")
        openSettings(app, SettingsCategory.ABOUT)
        awaitText("About Reflux")
        assertFalse(shows("Check for updates") || shows("Updated through", substring = true))
    }

    @Test
    fun checksAreOffUntilTurnedOnAndNothingIsAskedBefore() {
        val site = UpdateFixtures.Site(UpdateFixtures.feed(UpdateFixtures.release("1.0.0", "stable")), UpdateFixtures::sign)
        screen(populated(), FakePlatform(updates = desktopSupport(site, InstallKind.WINDOWS_SETUP)), height = 2400) { app ->
            awaitText("Recently Added")
            openSettings(app, SettingsCategory.ABOUT)
            awaitText("Check for updates")
            onNodeWithText("Check for updates").performScrollTo()
            assertEquals(0, site.requests, "with checks off no request leaves")
            assertFalse(shows("Check now"), "there is nothing to check now while off")
            onNodeWithText("Check for updates").performClick()
            await("the update is shown") { shows("Reflux 1.0.0 is available", substring = true) }
            assertTrue(site.requests > 0)
            await("the rows of an enabled check") { shows("Check now") && shows("Update channel") }
            await("the notice's choices") { shows("Download") && shows("What changes") && shows("Later") && shows("Skip this version") }
            onNodeWithText("Later").performScrollTo().performClick()
            await("the notice is put away") { !shows("Skip this version") }
        }
    }
    @Test
    fun aBuildWithoutTheUpdateKeysSaysItCannotCheckAndHasNoSwitch() =
        screen(populated(), FakePlatform(updates = UpdateSupport(InstallKind.WINDOWS_SETUP)), height = 2400) { app ->
            awaitText("Recently Added")
            openSettings(app, SettingsCategory.ABOUT)
            await("the reason") { shows("This build can't check for updates", substring = true) }
            assertFalse(shows("Check for updates") || shows("Check now"))
            runOnIdle { app.navigator.open(Destination.About) }
            awaitText("Privacy")
            assertTrue(shows("This build can't check for updates", substring = true))
        }

}
