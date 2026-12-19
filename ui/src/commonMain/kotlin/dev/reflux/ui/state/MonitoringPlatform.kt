package dev.reflux.ui.state

/**
 * What a platform does for background checks and notifications (BG-02 to BG-05, NOTIF-01): the schedule that wakes Reflux while it
 * is closed, the permission to show notifications, and where the system's own settings for them are. Null on a platform with none
 * ([Platform.monitoring]). The checks themselves are the library's own (`dev.reflux.library.MonitorRunner`); nothing here decides what
 * is news.
 */
interface MonitoringPlatform {
    /** One sentence, for Settings, of what this system promises: how often, and what it may delay. */
    val promise: String

    /** Whether this system can tell a metered network, so that "only on unmetered networks" is a promise it can keep. */
    val supportsUnmeteredOnly: Boolean get() = true

    /** Whether the system lets notifications be shown now; false is said in Settings, and the history still fills (AC-NOTIF-01-2). */
    fun notificationsAllowed(): Boolean = true

    /** Asked for when the viewer turns notifications on, never before; a refusal leaves the history working. */
    fun askForPermission() {}

    /**
     * Makes the schedule while any profile wants to be told ([wanted]) and removes it when none does (AC-NOTIF-06-1, AC-BG-03-2).
     * [unmeteredOnly] is the device's choice about networks.
     */
    fun syncSchedule(wanted: Boolean, unmeteredOnly: Boolean)

    /** Opens the system's notification settings for Reflux; false where there are none. */
    fun openSystemSettings(): Boolean = false
}
