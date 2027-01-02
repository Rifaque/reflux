package dev.reflux.ui

import dev.reflux.ui.state.SettingsCategory
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.requestFocus
import dev.reflux.core.input.Key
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
                assertEquals(1, onAllNodes(androidx.compose.ui.test.hasText("Updated through $words", substring = true)).fetchSemanticsNodes().size, "said once")
            }
        }
    }

    @Test
    fun aDevelopmentBuildShowsNothingAboutUpdates() = screen(populated(), FakePlatform(updates = UpdateSupport(InstallKind.DEVELOPMENT)), height = 2400) { app ->
        awaitText("Recently Added")
        openSettings(app, SettingsCategory.ABOUT)
        awaitText("Help and feedback")
        assertFalse(shows("Software updates") || shows("Check for updates") || shows("Updated through", substring = true))
    }

    @Test
    fun aNoticeLeadsToTheUpdateWhichIsDownloadedAndInstalledOnlyWhenAsked() {
        for ((width, height) in listOf(1440 to 900, 412 to 915)) {
            val site = UpdateFixtures.Site(UpdateFixtures.feed(UpdateFixtures.release("1.0.0", "stable")), UpdateFixtures::sign)
            val hands = Hands(); var closed = 0
            val support = UpdateSupport(InstallKind.WINDOWS_SETUP, site, "https://example.test/releases", UpdateFixtures.keys, Ed25519Verifier, installer = hands, close = { closed++ })
            screen(populated(), FakePlatform(updates = support), width = width, height = height) { app ->
                await("the notice") { app.notice == "Reflux 1.0.0 is available" }
                mainClock.advanceTimeBy(600); save("update-notice-$width")
                onNode(androidx.compose.ui.test.hasText("See update"), useUnmergedTree = true).performClick()
                await("its place in Settings") { app.navigator.current is Destination.SettingsPage && shows("Software updates") && shows("Download") }
                onNodeWithText("Download").performScrollTo(); mainClock.advanceTimeBy(600); save("update-available-$width")
                assertFalse(shows("Update now"))
                onNodeWithText("Download").performClick()
                await("its progress") { shows("Downloading: 400 MB of 1", substring = true) || shows("Downloading:", substring = true) }
                mainClock.advanceTimeBy(600); save("update-downloading-$width")
                hands.step.complete(Unit)
                await("ready") { shows("Update now") && shows("Later") }
                mainClock.advanceTimeBy(600); save("update-ready-$width")
                assertEquals(0, closed)
                onNodeWithText("Update now").performScrollTo().performClick()
                await("handed over") { closed == 1 }
            }
        }
    }

    /** The page's widest row is above the buttons: its middle is nearer to "What changes", which is not what one came for. */
    @Test
    fun theArrowKeysArriveAtTheDownloadAndNotBesideIt() {
        val site = UpdateFixtures.Site(UpdateFixtures.feed(UpdateFixtures.release("1.0.0", "stable")), UpdateFixtures::sign)
        val support = UpdateSupport(InstallKind.WINDOWS_SETUP, site, "https://example.test/releases", UpdateFixtures.keys, Ed25519Verifier, installer = Hands(), close = {})
        screen(populated(), FakePlatform(updates = support)) { app ->
            awaitText("Recently Added")
            openSettings(app, SettingsCategory.ABOUT)
            await("the version") { shows("Download") && shows("Check for updates") }
            fun inFocus(text: String) = onAllNodes(androidx.compose.ui.test.hasText(text) and androidx.compose.ui.test.isFocused()).fetchSemanticsNodes().isNotEmpty()
            onNodeWithText("Check for updates").performScrollTo().requestFocus()
            remote(app, Key.ARROW_UP)
            await("the download, from below") { inFocus("Download") }
            remote(app, Key.ARROW_RIGHT)
            await("its neighbour") { inFocus("What changes") }
            remote(app, Key.ARROW_UP)
            await("out of the row") { !inFocus("What changes") }
            remote(app, Key.ARROW_DOWN)
            await("the download, from above") { inFocus("Download") }
        }
    }

    private class Hands : dev.reflux.ui.state.UpdateInstaller {
        val step = kotlinx.coroutines.CompletableDeferred<Unit>()
        private var here = false
        override suspend fun problem(): String? = null
        override suspend fun begun(file: dev.reflux.core.update.ReleaseFile) = 0L
        override suspend fun ready(file: dev.reflux.core.update.ReleaseFile) = here
        override suspend fun fetch(file: dev.reflux.core.update.ReleaseFile, onProgress: (Long) -> Unit, onVerifying: () -> Unit) { onProgress(4); step.await(); here = true }
        override suspend fun handOver(file: dev.reflux.core.update.ReleaseFile, version: String) = Unit
        override suspend fun outcome(running: String): String? = null
        override suspend fun discard(keep: dev.reflux.core.update.ReleaseFile?) = Unit
    }

    @Test
    fun aPersonAsksAndIsToldThatItIsUpToDate() {
        val site = UpdateFixtures.Site(UpdateFixtures.feed(), UpdateFixtures::sign)
        screen(populated(), FakePlatform(updates = desktopSupport(site, InstallKind.WINDOWS_SETUP)), height = 2400) { app ->
            awaitText("Recently Added")
            openSettings(app, SettingsCategory.ABOUT)
            await("the answer of the start's check") { shows("Reflux is up to date.", substring = true) }
            val before = site.requests
            onNodeWithText("Check for updates").performScrollTo().performClick()
            await("asked again") { site.requests > before && shows("Reflux is up to date.", substring = true) }
            save("update-none")
            onNodeWithText("Look for updates automatically").performScrollTo().performClick()
            await("turned off") { !app.updates.enabled }
        }
    }

    @Test
    fun whereRefluxDoesNotInstallItTheDownloadIsALinkWithWhatToDo() {
        val site = UpdateFixtures.Site(UpdateFixtures.feed(UpdateFixtures.release("1.0.0", "stable")), UpdateFixtures::sign)
        screen(populated(), FakePlatform(updates = desktopSupport(site, InstallKind.LINUX_DEB)), height = 2400) { app ->
            awaitText("Recently Added")
            openSettings(app, SettingsCategory.ABOUT)
            await("what to do") { shows("This version comes as Reflux Setup.", substring = true) && shows("Download") }
            assertFalse(shows("Update now"))
        }
    }

    @Test
    fun itIsToldOnlyWhereAPersonBrowses() {
        val site = UpdateFixtures.Site(UpdateFixtures.feed(UpdateFixtures.release("1.0.0", "stable")), UpdateFixtures::sign)
        screen(populated(), FakePlatform(updates = desktopSupport(site, InstallKind.WINDOWS_SETUP))) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Settings) }
            mainClock.advanceTimeBy(6_000); waitForIdle()
            assertEquals(null, app.notice, "not over a page of settings")
        }
    }

    @Test
    fun aBuildWithoutTheUpdateKeysSaysItCannotCheckAndHasNoSwitch() =
        screen(populated(), FakePlatform(updates = UpdateSupport(InstallKind.WINDOWS_SETUP)), height = 2400) { app ->
            awaitText("Recently Added")
            openSettings(app, SettingsCategory.ABOUT)
            await("the reason") { shows("This build can't check for updates", substring = true) }
            assertFalse(shows("Check for updates") || shows("Look for updates automatically"))
        }

}
