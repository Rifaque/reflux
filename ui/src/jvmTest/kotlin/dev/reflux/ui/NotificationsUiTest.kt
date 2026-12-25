package dev.reflux.ui

import dev.reflux.ui.state.SettingsCategory
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.reflux.library.NewsKind
import dev.reflux.library.NotificationPrefs
import dev.reflux.library.activeProfile
import dev.reflux.library.enableNotifications
import dev.reflux.library.monitoringWanted
import dev.reflux.library.notificationPrefs
import dev.reflux.library.recordDownloadNews
import dev.reflux.ui.screens.WhatsNewScreen
import dev.reflux.ui.screens.dayHeading
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.MonitoringPlatform
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** NOTIF-06 and NOTIF-07 as the viewer meets them: the switch, what the schedule is told, and the history page. */
@OptIn(ExperimentalTestApi::class)
class NotificationsUiTest {
    private class Recording(var allowed: Boolean = true) : MonitoringPlatform {
        override val promise = "Checked about every hour."
        val schedule = mutableListOf<Boolean>()
        var asked = 0
        override fun notificationsAllowed() = allowed
        override fun askForPermission() { asked++ }
        override fun syncSchedule(wanted: Boolean, unmeteredOnly: Boolean) { schedule += wanted }
    }

    @Test
    fun theSwitchIsOffAtFirstAsksForPermissionOnlyWhenTurnedOnAndSchedulesOnlyThen() {
        val monitoring = Recording()
        screen(populated(), FakePlatform(monitoring = monitoring)) { app ->
            awaitText("Recently Added")
            assertFalse(app.library.monitoringWanted(), "a new installation schedules nothing")
            assertEquals(0, monitoring.asked)
            openSettings(app, SettingsCategory.NOTIFICATIONS)
            awaitText("Notify me of new media")
            // Off, the row says what it does in one sentence; how often it checks is said once it is on (NOTIF-06).
            assertTrue(saysAnywhere("Tells you when an episode or a film arrives, even while Reflux is closed."))
            assertFalse(saysAnywhere("Checked about every hour."), "the platform's terms only once it is on")
            onNodeWithText("Notify me of new media").performScrollTo().performClick()
            awaitText("Checked about every hour.")
            await("the choice is kept") { app.library.notificationPrefs(app.library.activeProfile()).enabled }
            await("the schedule is made") { monitoring.schedule == listOf(true) }
            assertEquals(1, monitoring.asked)
            awaitText("Downloads finished or failed")
            onNodeWithText("Notify me of new media").performScrollTo().performClick()
            await("and removed", { Triple(monitoring.schedule.toList(), app.library.notificationPrefs(app.library.activeProfile()), app.library.monitoringWanted()) }) { monitoring.schedule == listOf(true, false) }
            assertFalse(app.library.monitoringWanted())
        }
    }

    @Test
    fun aBlockedSystemIsSaidInSettings() {
        screen(populated(), FakePlatform(monitoring = Recording(allowed = false))) { app ->
            awaitText("Recently Added")
            runOnIdle { app.library.enableNotifications(app.library.activeProfile()) }
            openSettings(app, SettingsCategory.NOTIFICATIONS)
            awaitText("This device is not letting Reflux show notifications. What arrives still appears in New in your library.")
        }
    }

    @Test
    fun theHistoryListsTheOpenProfilesNewsByDayAndClears() {
        component(content = { app -> WhatsNewScreen(app) }) { app ->
            awaitText("Nothing new yet")
            runOnIdle {
                val profile = app.library.activeProfile()
                app.library.enableNotifications(profile)
                app.library.recordDownloadNews(profile, "d1", completed = true, subject = "Heat")
                app.invalidate()
            }
            awaitText("Download finished")
            awaitText("Today")
            onNodeWithText("Clear what's new").performClick()
            awaitText("Nothing new yet")
        }
    }

    @Test
    fun daysAreHeadedInWords() {
        val now = 40L * 86_400_000 + 43_200_000
        assertEquals("Today", dayHeading(now - 3_600_000, now))
        assertEquals("Yesterday", dayHeading(now - 86_400_000, now))
        assertEquals("Earlier this week", dayHeading(now - 4 * 86_400_000, now))
        assertEquals("Earlier", dayHeading(now - 90L * 86_400_000, now))
        assertTrue(NotificationPrefs().kinds.contains(NewsKind.EPISODE_ADDED) && NewsKind.SOURCE_UNAVAILABLE !in NotificationPrefs().kinds)
    }
}
