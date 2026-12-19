package dev.reflux.ui.state

import dev.reflux.core.model.ProfileId
import dev.reflux.library.DeviceNotificationPrefs
import dev.reflux.library.NewsEvent
import dev.reflux.library.NewsKind
import dev.reflux.library.NotificationPrefs
import dev.reflux.library.activeProfile
import dev.reflux.library.clearNews
import dev.reflux.library.deviceNotificationPrefs
import dev.reflux.library.disableNotifications
import dev.reflux.library.enableNotifications
import dev.reflux.library.markNewsRead
import dev.reflux.library.monitoringWanted
import dev.reflux.library.newsHistory
import dev.reflux.library.notificationPrefs
import dev.reflux.library.setDeviceNotificationPrefs
import dev.reflux.library.setNotificationPrefs
import dev.reflux.library.unreadNewsCount
import kotlinx.coroutines.Job

// Notifications (NOTIF-06, NOTIF-07, BG-02 to BG-04): what the open profile chose and the history it keeps. Reads go through
// libraryState as everything else does; writes through attempt, and each ends by making the schedule say what is wanted.

/** The open profile's choices about being told. Off until turned on. */
fun AppState.notificationPrefsOf(profile: ProfileId): NotificationPrefs = library.notificationPrefs(profile)

private suspend fun AppState.synced() {
    val (wanted, device) = read { monitoringWanted() to deviceNotificationPrefs() }
    platform.monitoring?.syncSchedule(wanted, device.unmeteredOnly)
    invalidate()
}

/** Turns notifications on or off for the open profile; the system's permission is asked for now, and only now (NOTIF-06). */
fun AppState.setNotificationsOn(on: Boolean): Job = attempt("That couldn't be saved. Try again.") {
    read { activeProfile().let { if (on) enableNotifications(it) else disableNotifications(it) } }
    if (on) platform.monitoring?.askForPermission()
    synced()
}

fun AppState.setNotificationKind(kind: NewsKind, on: Boolean): Job = attempt("That couldn't be saved. Try again.") {
    read { activeProfile().let { setNotificationPrefs(it, notificationPrefs(it).let { prefs -> prefs.copy(kinds = if (on) prefs.kinds + kind else prefs.kinds - kind) }) } }
    invalidate()
}

fun AppState.setSourceMuted(sourceId: String, muted: Boolean): Job = attempt("That couldn't be saved. Try again.") {
    read { activeProfile().let { setNotificationPrefs(it, notificationPrefs(it).let { prefs -> prefs.copy(mutedSources = if (muted) prefs.mutedSources + sourceId else prefs.mutedSources - sourceId) }) } }
    invalidate()
}

fun AppState.setDeviceNotifications(prefs: DeviceNotificationPrefs): Job = attempt("That couldn't be saved. Try again.") {
    read { setDeviceNotificationPrefs(prefs) }
    synced()
}

/** The open profile's history, newest first; only its own. */
fun AppState.newsOfOpenProfile(): List<NewsEvent> = library.newsHistory(library.activeProfile())

fun AppState.unreadNews(): Int = library.unreadNewsCount(library.activeProfile())

fun AppState.markNewsRead(): Job = attempt("That couldn't be saved. Try again.") {
    read { markNewsRead(activeProfile()) }
    invalidate()
}

/** Empties the open profile's history (AC-NOTIF-07-2). */
fun AppState.clearNewsHistory(): Job = attempt("That couldn't be cleared. Try again.") {
    read { clearNews(activeProfile()) }
    invalidate()
}

/**
 * Makes the schedule say what is wanted, once the app is up: a device that was set up on an older build, or restored, has the
 * schedule it should (AC-NOTIF-06-1). Called at start.
 */
fun AppState.syncMonitoringSchedule(): Job = attempt("Background checks could not be set up.") { synced() }
