package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.library.DeviceNotificationPrefs
import dev.reflux.library.NewsKind
import dev.reflux.library.NotificationPrefs
import dev.reflux.library.activeProfile
import dev.reflux.library.deviceNotificationPrefs
import dev.reflux.library.notificationPrefs
import dev.reflux.library.visibleSources
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.readable
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.SettingsCategory
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.state.setDeviceNotifications
import dev.reflux.ui.state.setNotificationKind
import dev.reflux.ui.state.setNotificationsOn
import dev.reflux.ui.state.setSourceMuted
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text

/** The default quiet hours when the viewer turns them on: 22:00 to 07:00. */
private const val QUIET_FROM = 22 * 60
private const val QUIET_TO = 7 * 60

/**
 * Notifications of new media (NOTIF-06): off until turned on, with one sentence on what it does. Then which kinds, which sources,
 * networks and quiet hours. Shown where the platform can run while Reflux is closed or show a notification ([dev.reflux.ui.state.Platform.monitoring]).
 */
internal fun notificationSettings(app: AppState): List<Setting> = buildList {
    val platform = app.platform.monitoring ?: return@buildList
    val words = "notify notifications alerts new episodes movies background check quiet hours wifi metered mute"
    add(Setting("notifications", "Notify me of new media", words, SettingsCategory.NOTIFICATIONS, SettingScope.PROFILE, group = "news") { modifier ->
        val prefs by app.libraryState { notificationPrefs(activeProfile()) }
        val on = prefs?.enabled == true
        Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
            // One sentence on what it does (NOTIF-06); how often, and what the system may hold back, once it is on.
            SwitchRow("Notify me of new media", "Tells you when an episode or a film arrives, even while Reflux is closed.", on, modifier) {
                // Until the choice is read the switch only looks off: a press then would turn on what the viewer means to turn off.
                prefs?.let { app.setNotificationsOn(!it.enabled) }
            }
            if (on) {
                Text(
                    platform.promise,
                    Modifier.fillMaxWidth().readable().semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp),
                    style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
                )
            }
            if (on && !platform.notificationsAllowed()) {
                Text(
                    "This device is not letting Reflux show notifications. What arrives still appears in New in your library.",
                    Modifier.fillMaxWidth().readable().semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp),
                    style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
                )
                Option(Icon.INFO, "Notification settings", "Where this device lets you allow them", Modifier) { platform.openSystemSettings() }
            }
        }
    })
    add(Setting("notifications-kinds", "What to be told", "$words downloads unavailable sign in", SettingsCategory.NOTIFICATIONS, SettingScope.PROFILE, group = "news") { modifier ->
        val prefs by app.libraryState { notificationPrefs(activeProfile()) }
        val current = prefs ?: return@Setting
        if (!current.enabled) return@Setting
        Column(modifier, verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
            KindRow(app, current, "New episodes, seasons and films", "A show that gains several episodes is one message that grows.", listOf(NewsKind.EPISODE_ADDED, NewsKind.SEASON_ADDED, NewsKind.MOVIE_ADDED, NewsKind.LIBRARY_UPDATED))
            KindRow(app, current, "Downloads finished or failed", "Told once, with the reason when one fails.", listOf(NewsKind.DOWNLOAD_COMPLETED, NewsKind.DOWNLOAD_FAILED))
            KindRow(app, current, "A source stops answering, or comes back", "After several missed checks, once for each outage. Off until you turn it on.", listOf(NewsKind.SOURCE_UNAVAILABLE, NewsKind.SOURCE_RESTORED, NewsKind.SIGN_IN_ENDED))
        }
    })
    add(Setting("notifications-sources", "Sources to hear about", "$words source server folder", SettingsCategory.NOTIFICATIONS, SettingScope.PROFILE, group = "news") { modifier ->
        val prefs by app.libraryState { notificationPrefs(activeProfile()) }
        val sources by app.libraryState { visibleSources().filter { it.type != "downloads" } }
        val current = prefs ?: return@Setting
        val shown = sources.orEmpty()
        if (!current.enabled || shown.size < 2) return@Setting
        Column(modifier, verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
            shown.forEach { source ->
                val heard = source.id.value !in current.mutedSources
                SwitchRow(source.displayName, "A source you mute gives no message; what arrives still appears in New in your library.", heard) { app.setSourceMuted(source.id.value, heard) }
            }
        }
    })
    add(Setting("notifications-network", "Only on unmetered networks", "$words wifi data mobile", SettingsCategory.NOTIFICATIONS, SettingScope.DEVICE) { modifier ->
        val device by app.libraryState { deviceNotificationPrefs() }
        val current = device ?: DeviceNotificationPrefs()
        // Nothing is written from the defaults drawn before the device's own choices are read.
        fun change(next: DeviceNotificationPrefs) { if (device != null) app.setDeviceNotifications(next) }
        Column(modifier, verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
            if (platform.supportsUnmeteredOnly) SwitchRow("Only on unmetered networks", "Check only on Wi-Fi or a wired network, never on mobile data.", current.unmeteredOnly) {
                change(current.copy(unmeteredOnly = !current.unmeteredOnly))
            }
            val quiet = current.quietFromMinute != null
            SwitchRow("Quiet hours", "Nothing is shown from 22:00 to 07:00; it waits in New in your library and is told after.", quiet) {
                change(if (quiet) current.copy(quietFromMinute = null, quietToMinute = null) else current.copy(quietFromMinute = QUIET_FROM, quietToMinute = QUIET_TO))
            }
        }
    })
    app.whatsNewOpener?.let { open ->
        add(Setting("whats-new", "New in your library", "history notifications news unread", SettingsCategory.NOTIFICATIONS, SettingScope.PROFILE) { modifier ->
            Option(Icon.INFO, "New in your library", "Everything Reflux found while it was closed, for this profile", modifier) { open() }
        })
    }
}

@Composable
private fun KindRow(app: AppState, prefs: NotificationPrefs, title: String, body: String, kinds: List<NewsKind>) {
    val on = kinds.any { it in prefs.kinds }
    SwitchRow(title, body, on) { kinds.forEach { app.setNotificationKind(it, !on) } }
}
