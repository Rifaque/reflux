package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.click
import dev.reflux.core.input.Key
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.update.InstallKind
import dev.reflux.ui.screens.RELEASE_NOTES
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.UpdateController
import dev.reflux.ui.state.UpdateSupport
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What a viewer sees of an update that has happened: a notice on Home, and what changed behind it. */
@OptIn(ExperimentalTestApi::class)
class UpdatedNoticeUiTest {
    private val notes = "### Home\n\n" + (1..14).joinToString("\n") { "- Change number $it, in words long enough to go on to a second line on a phone." } + "\n\n### Downloads\n\n- The last change of all."

    private fun updated(from: String? = "0.1.0") = populated().also { world -> from?.let { runBlocking { world.library.setSetting(UpdateController.LAST_RUN, it) } } }
    private fun platform(television: Boolean = false) = FakePlatform(television = television, updates = UpdateSupport(if (television) InstallKind.AMAZON_APPSTORE else InstallKind.WINDOWS_SETUP, whatsNew = notes))

    private fun DesktopComposeUiTest.says(text: String) = onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun theNoticeLeadsToWhatChangedAndIsSaidOnce() {
        for ((width, height) in listOf(1440 to 900, 412 to 915)) screen(updated(), platform(), width = width, height = height) { app ->
            await("the notice") { app.notice?.startsWith("Reflux was updated to") == true }
            mainClock.advanceTimeBy(600)
            save("updated-notice-$width")
            onNodeWithTag(NOTICE, useUnmergedTree = true).performMouseInput { click() }
            await("what changed") { onAllNodesWithTag(RELEASE_NOTES).fetchSemanticsNodes().isNotEmpty() && says("Change number 1,") }
            mainClock.advanceTimeBy(600)
            save("updated-notes-$width")
            assertNull(app.notice, "the notice has done what it was for")
            assertNull(app.updates.upgradedFrom, "read: not offered again")
            assertEquals(Destination.Home, app.navigator.current, "over the page, not in place of it")
            onNode(hasText("Close")).performClick()
            await("closed") { onAllNodesWithTag(RELEASE_NOTES).fetchSemanticsNodes().isEmpty() }
            mainClock.advanceTimeBy(5_000)
            assertNull(app.notice)
        }
    }

    @Test
    fun itLeavesByItselfAndSettingsStillOffersIt() = screen(updated(), platform()) { app ->
        await("the notice") { app.notice != null }
        mainClock.advanceTimeBy(9_000)
        assertNotNull(app.notice, "about ten seconds")
        mainClock.advanceTimeBy(3_000)
        assertNull(app.notice)
        assertFalse(app.releaseNotesOpen)
        assertNotNull(app.updates.upgradedFrom, "Settings has it")
    }

    @Test
    fun aRemoteReachesItReadsAllOfItAndIsBackOnThePage() = television(updated(), platform(television = true)) { app ->
        await("the notice") { app.notice != null }
        mainClock.advanceTimeBy(600)
        save("updated-notice-TV")
        remote(app, Key.DPAD_CENTER)
        await("what changed") { onAllNodesWithTag(RELEASE_NOTES).fetchSemanticsNodes().isNotEmpty() }
        mainClock.advanceTimeBy(600)
        save("updated-notes-TV")
        repeat(20) { remote(app, Key.ARROW_DOWN) }
        assertTrue(says("The last change of all."), "the end is come to by moving")
        save("updated-notes-TV-end")
        runOnIdle { app.dispatch(SemanticAction.BACK) }
        await("closed") { !app.releaseNotesOpen }
        assertEquals(Destination.Home, app.navigator.current)
        await("focus on the page") { runCatching { onNode(androidx.compose.ui.test.isFocused()).fetchSemanticsNode() }.isSuccess }
    }

    @Test
    fun itWaitsForAnotherNoticeAndNeverComesToANewInstallation() {
        screen(updated(), platform()) { app ->
            awaitText("Recently Added")
            runOnIdle { app.notify("Something else") }
            mainClock.advanceTimeBy(2_000)
            assertEquals("Something else", app.notice)
            await("its turn") { app.notice?.startsWith("Reflux was updated to") == true }
        }
        screen(updated(from = null), platform()) { app: AppState ->
            awaitText("Recently Added")
            mainClock.advanceTimeBy(5_000)
            assertNull(app.notice)
        }
    }
}
