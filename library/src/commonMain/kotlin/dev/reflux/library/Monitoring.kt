package dev.reflux.library

import dev.reflux.core.model.ProfileId

/** What a notification tells (NOTIF-02 to NOTIF-04). */
enum class NewsKind(
    /** Whether it is about media; the others are about a source and are off until the viewer asks (NOTIF-04). */
    val aboutMedia: Boolean,
    /** Whether a viewer who has notifications on hears of it before choosing otherwise. */
    val onByDefault: Boolean,
) {
    EPISODE_ADDED(true, true),
    MOVIE_ADDED(true, true),
    SEASON_ADDED(true, true),
    LIBRARY_UPDATED(true, true),
    DOWNLOAD_COMPLETED(false, true),
    DOWNLOAD_FAILED(false, true),
    SOURCE_UNAVAILABLE(false, false),
    SOURCE_RESTORED(false, false),
    SIGN_IN_ENDED(false, false),
}

/** Where an event stands: the outbox and the history are the same rows (NOTIF-07). */
enum class Delivery {
    /** Found and not yet told. */
    PENDING,

    /** Handed to the system. */
    DELIVERED,

    /** The system did not allow it; the history has it (AC-NOTIF-01-2). */
    BLOCKED,

    /** Not told outside Reflux because the profile has a PIN (D-29); the history has it. */
    WITHHELD,

    /** Not told because the viewer muted its kind or its source; the history has it (AC-NOTIF-06-2). */
    MUTED,
}

/** One profile's news. */
data class NewsEvent(
    val id: String,
    val profile: ProfileId,
    val kind: NewsKind,
    val groupKey: String,
    val sourceId: String,
    /** The show, film or source it is about. */
    val subject: String,
    /** More for the line: up to three film titles, one to a line; the source's name for a library or source event. */
    val detail: String,
    val season: Int?,
    val firstNumber: Int?,
    val lastNumber: Int?,
    val count: Int,
    val itemId: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val delivery: Delivery,
    val deliveredAt: Long?,
    val readAt: Long?,
) {
    val unread: Boolean get() = readAt == null
}

/** The words of a notification: what happened, then to what (NOTIF-01). English here; the shells translate by [kind]. */
data class NewsText(val title: String, val line: String) {
    companion object {
        fun of(event: NewsEvent): NewsText = with(event) {
            val seasonPart = season?.let { " for Season $it" }.orEmpty()
            when (kind) {
                NewsKind.EPISODE_ADDED ->
                    if (count <= 1) NewsText("Episode added", "$subject - Episode ${firstNumber ?: lastNumber ?: ""} added$seasonPart".replace("Episode  ", "Episode "))
                    else NewsText("Episodes added", "$subject - $count new episodes${season?.let { " for Season $it" }.orEmpty()}")
                NewsKind.SEASON_ADDED -> NewsText("Season added", "$subject - Season ${season ?: ""} added ($count episodes)".replace("Season  ", "Season "))
                NewsKind.MOVIE_ADDED -> {
                    val titles = detail.lines().filter { it.isNotBlank() }.ifEmpty { listOf(subject) }
                    if (count <= 1) NewsText("Movie added", titles.first())
                    else NewsText("Movies added", titles.take(MAX_TITLES).joinToString(", ") + if (count > MAX_TITLES) " and ${count - MAX_TITLES} more" else "")
                }
                NewsKind.LIBRARY_UPDATED -> NewsText("Library updated", "$count new titles in ${detail.ifBlank { subject }}")
                NewsKind.DOWNLOAD_COMPLETED -> NewsText("Download finished", subject)
                NewsKind.DOWNLOAD_FAILED -> NewsText("Download failed", if (detail.isBlank()) subject else "$subject - $detail")
                NewsKind.SOURCE_UNAVAILABLE -> NewsText("Source unavailable", "$subject is not answering")
                NewsKind.SOURCE_RESTORED -> NewsText("Source available again", "$subject answers again")
                NewsKind.SIGN_IN_ENDED -> NewsText("Sign-in ended", "$subject needs you to sign in again")
            }
        }

        const val MAX_TITLES = 3
    }
}

/**
 * One profile's choices about notifications (NOTIF-06). Off until turned on: nothing runs, and nothing is scheduled, before that
 * (AC-NOTIF-06-1).
 */
data class NotificationPrefs(
    val enabled: Boolean = false,
    /** The kinds it hears of outside Reflux; the others are still in the history. */
    val kinds: Set<NewsKind> = NewsKind.entries.filter { it.onByDefault }.toSet(),
    /** Sources it muted: they give no message and still appear in the history. */
    val mutedSources: Set<String> = emptySet(),
)

/** What is about this device, not a viewer (NOTIF-06): networks, quiet hours, how often. */
data class DeviceNotificationPrefs(
    /** Only on a network that is not metered. */
    val unmeteredOnly: Boolean = true,
    /** Minutes after midnight, local time, when nothing is told; null for none. May cross midnight. */
    val quietFromMinute: Int? = null,
    val quietToMinute: Int? = null,
) {
    fun quiet(minuteOfDay: Int): Boolean {
        val from = quietFromMinute ?: return false
        val to = quietToMinute ?: return false
        return if (from <= to) minuteOfDay in from until to else minuteOfDay >= from || minuteOfDay < to
    }
}

private const val ENABLED = "notify.on"
private const val KINDS = "notify.kinds"
private const val MUTED = "notify.muted"
private const val UNMETERED = "notify.unmetered"
private const val QUIET = "notify.quiet"

fun Library.notificationPrefs(profile: ProfileId): NotificationPrefs {
    fun read(key: String) = queries.profileSettingValue(profile.value, key).executeAsOneOrNull()
    return NotificationPrefs(
        enabled = read(ENABLED) == "1",
        kinds = read(KINDS)?.split(',')?.mapNotNull { name -> NewsKind.entries.firstOrNull { it.name == name } }?.toSet() ?: NotificationPrefs().kinds,
        mutedSources = read(MUTED)?.split(',')?.filter { it.isNotBlank() }?.toSet().orEmpty(),
    )
}

/** Keeps [prefs] for [profile]. Turning notifications on has to go through [enableNotifications], which sets the baseline. */
fun Library.setNotificationPrefs(profile: ProfileId, prefs: NotificationPrefs) {
    fun keep(key: String, value: String?) = if (value == null) queries.deleteProfileSetting(profile.value, key) else queries.setProfileSetting(profile.value, key, value)
    keep(ENABLED, "1".takeIf { prefs.enabled })
    keep(KINDS, prefs.kinds.takeIf { it != NotificationPrefs().kinds }?.joinToString(",") { it.name })
    keep(MUTED, prefs.mutedSources.takeIf { it.isNotEmpty() }?.joinToString(","))
}

fun Library.deviceNotificationPrefs(): DeviceNotificationPrefs {
    val quiet = setting(QUIET)?.split('-')?.mapNotNull { it.toIntOrNull() }
    return DeviceNotificationPrefs(
        unmeteredOnly = setting(UNMETERED) != "0",
        quietFromMinute = quiet?.getOrNull(0),
        quietToMinute = quiet?.getOrNull(1),
    )
}

fun Library.setDeviceNotificationPrefs(prefs: DeviceNotificationPrefs) {
    setSetting(UNMETERED, "0".takeIf { !prefs.unmeteredOnly })
    setSetting(QUIET, if (prefs.quietFromMinute != null && prefs.quietToMinute != null) "${prefs.quietFromMinute}-${prefs.quietToMinute}" else null)
}

/**
 * Whether any profile asked to be told. Nothing is scheduled or run while this is false (AC-NOTIF-06-1): the shells schedule
 * on true and remove their schedule on false.
 */
fun Library.monitoringWanted(): Boolean = profiles().any { notificationPrefs(it.id).enabled }

/**
 * Turns notifications on for [profile]: every source is read as it stands and what it holds is taken as known, so that what is
 * already in the library is not announced (AC-BG-01-2).
 */
fun Library.enableNotifications(profile: ProfileId) {
    setNotificationPrefs(profile, notificationPrefs(profile).copy(enabled = true))
    baselineSources()
}

/** Turns them off for [profile]; its history stays until it is cleared. */
fun Library.disableNotifications(profile: ProfileId) = setNotificationPrefs(profile, notificationPrefs(profile).copy(enabled = false))

/** The library's own clock, which the history's days are counted on (a test's, or the wall clock's). */
fun Library.newsClock(): Long = now()
