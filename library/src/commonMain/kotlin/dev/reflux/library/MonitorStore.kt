package dev.reflux.library

import dev.reflux.core.model.ProfileId
import dev.reflux.core.model.SourceId
import dev.reflux.library.db.Monitor_event
import dev.reflux.library.db.Monitor_state

/** How long a message keeps growing when more of the same arrives (NOTIF-05): later news of it is a new message. */
const val GROUPING_WINDOW_MS = 6L * 60 * 60 * 1000

/** How many events a profile's history keeps, and for how long (NOTIF-07). */
const val HISTORY_LIMIT = 500
const val HISTORY_DAYS = 90L

private val Library.monitor get() = database.monitorQueries

/** Where a source stands for the monitor (BG-01, BG-06). */
data class MonitorState(
    val sourceId: String,
    val baselineAt: Long?,
    val watermark: String?,
    val lastCheckAt: Long?,
    val lastFullReadAt: Long?,
    val lastChangedAt: Long?,
    val failures: Int,
    val outageStartedAt: Long?,
    val outageTold: Boolean,
)

private fun Monitor_state.toModel() = MonitorState(source_id, baseline_at, watermark, last_check_at, last_full_read_at, last_changed_at, failures.toInt(), outage_started_at, outage_told != 0L)

private fun Monitor_event.toModel() = NewsEvent(
    id, ProfileId(profile_id), NewsKind.valueOf(kind), group_key, source_id, subject, detail, season?.toInt(), first_number?.toInt(), last_number?.toInt(),
    count.toInt(), item_id, created_at, updated_at, Delivery.valueOf(delivery), delivered_at, read_at,
)

internal fun Library.monitorState(id: SourceId): MonitorState? = monitor.stateOf(id.value).executeAsOneOrNull()?.toModel()

internal fun Library.putMonitorState(state: MonitorState) = monitor.putState(
    state.sourceId, state.baselineAt, state.watermark, state.lastCheckAt, state.lastFullReadAt, state.lastChangedAt, state.failures.toLong(),
    state.outageStartedAt, if (state.outageTold) 1 else 0,
)

internal fun Library.knownWork(): KnownWork = object : KnownWork {
    override fun has(key: String) = monitor.isKnown(key).executeAsOne() > 0
    override fun hasPrefix(prefix: String) = monitor.knownWithPrefix(prefix.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%").executeAsOne() > 0
}

/** What [id] holds now, as the monitor looks at it. */
internal fun Library.monitorFacts(id: SourceId): List<WorkFact> = monitor.versionFactsOfSource(id.value).executeAsList().map { row ->
    val episode = row.kind == "EPISODE"
    val showKey = if (row.show_title_key == null) null else row.show_identity ?: row.show_title_key
    WorkFact(
        row.version_id, row.size_bytes, row.modified_at, row.item_id, episode, row.title, row.year?.toInt(),
        EventDetector.workKey(episode, row.identity_key, row.title_key, row.year?.toInt(), showKey, row.season_number?.toInt(), row.episode_number?.toInt()),
        row.show_title, showKey, row.season_number?.toInt(), row.episode_number?.toInt(),
    )
}

private fun Library.accountFor(facts: List<WorkFact>, source: SourceId) {
    for (fact in facts) for (key in listOf(fact.versionKey, fact.signature, fact.workKnownKey)) monitor.addKnown(source.value, key)
    // A file that is gone is forgotten as a file, so that one that returns is seen as the file it is; the works stay known.
    monitor.forgetKnownNotIn(source.value, source.value)
}

/**
 * Reads what every source holds as it stands and takes it as known, silently (AC-BG-01-2): the first pass of a source, a source
 * whose connection was replaced, an upgrade. A source that already has a standing is left as it is.
 */
fun Library.baselineSources() = database.transaction {
    for (source in sources()) {
        if (source.type == "downloads" || monitorState(source.id) != null) continue
        accountFor(monitorFacts(source.id), source.id)
        putMonitorState(MonitorState(source.id.value, now(), null, null, null, null, 0, null, false))
    }
}

/** Forgets a source's standing, so that its next reading is a baseline again (its connection was replaced). */
fun Library.forgetMonitoring(id: SourceId) = database.transaction {
    monitor.deleteStateOf(id.value)
    monitor.deleteKnownOf(id.value)
}

/**
 * Writes what a reading found, for every profile that is told of this source, and accounts for the files, in one transaction: a
 * process that ends before it loses nothing (the next pass finds the same files new again) and one that ends after it tells
 * nothing twice (AC-BG-01-1).
 */
internal fun Library.commitFinding(source: SourceId, facts: List<WorkFact>, drafts: List<NewsDraft>, state: MonitorState) = database.transaction {
    val at = now()
    for (profile in monitor.profilesSeeing(source.value).executeAsList().map(::ProfileId)) {
        val prefs = notificationPrefs(profile)
        if (!prefs.enabled) continue
        for (draft in drafts) if (draft.kind.aboutMedia || draft.kind in prefs.kinds) recordNews(profile, source.value, draft, at)
    }
    accountFor(facts, source)
    putMonitorState(state)
}

/** Writes one draft for [profile], or grows the open message it belongs to; keys already told are not told again (AC-NOTIF-05-1). */
internal fun Library.recordNews(profile: ProfileId, source: String, draft: NewsDraft, at: Long): Boolean {
    val fresh = draft.keys.filter { monitor.eventKeyCount(profile.value, it).executeAsOne() == 0L }
    if (fresh.isEmpty()) return false
    val works = fresh.count { it.startsWith("w:") }.coerceAtLeast(1)
    val added = if (draft.kind == NewsKind.EPISODE_ADDED || draft.kind == NewsKind.MOVIE_ADDED) works else draft.count
    val open = monitor.growableEvent(profile.value, draft.groupKey, at - GROUPING_WINDOW_MS).executeAsOneOrNull()
    val id = open?.id ?: "${profile.value}:${draft.keys.first()}"
    if (open == null) {
        monitor.insertEvent(
            id, profile.value, draft.kind.name, draft.groupKey, source, draft.subject, draft.detail, draft.season?.toLong(), draft.firstNumber?.toLong(),
            draft.lastNumber?.toLong(), added.toLong(), draft.itemId, at, at, Delivery.PENDING.name,
        )
    } else {
        val kind = if (draft.kind == NewsKind.SEASON_ADDED) draft.kind else NewsKind.valueOf(open.kind)
        val titles = (open.detail.lines() + draft.detail.lines()).filter { it.isNotBlank() }.distinct().take(NewsText.MAX_TITLES).joinToString("\n")
        monitor.growEvent(
            (open.count + added), listOfNotNull(open.first_number?.toInt(), draft.firstNumber).minOrNull()?.toLong(),
            listOfNotNull(open.last_number?.toInt(), draft.lastNumber).maxOrNull()?.toLong(), if (draft.kind == NewsKind.MOVIE_ADDED) titles else open.detail,
            at, Delivery.PENDING.name, kind.name, if (open.count + added == 1L) draft.itemId else null, id,
        )
    }
    for (key in fresh) monitor.insertEventKey(profile.value, key, id)
    return true
}

/** The history of [profile], newest first (NOTIF-07). Only its own. */
fun Library.newsHistory(profile: ProfileId, limit: Int = HISTORY_LIMIT): List<NewsEvent> = monitor.eventsOfProfile(profile.value, limit.toLong()).executeAsList().map { it.toModel() }

fun Library.unreadNewsCount(profile: ProfileId): Int = monitor.unreadCount(profile.value).executeAsOne().toInt()

fun Library.markNewsRead(profile: ProfileId, id: String? = null) {
    if (id == null) monitor.markRead(now(), profile.value) else monitor.markOneRead(now(), profile.value, id)
}

/** Clears [profile]'s history, with what it told (AC-NOTIF-07-2). Should be called wherever the profile's watch history is cleared. */
fun Library.clearNews(profile: ProfileId) = database.transaction {
    monitor.clearEventsOf(profile.value)
    monitor.clearEventKeysOf(profile.value)
}

/** Keeps the history within its limits, so that it stays bounded. */
fun Library.trimNews(profile: ProfileId) = database.transaction {
    monitor.trimEvents(profile.value, now() - HISTORY_DAYS * 86_400_000L, HISTORY_LIMIT.toLong())
    monitor.trimEventKeys(profile.value, profile.value)
}

internal fun Library.pendingNews(): List<NewsEvent> = monitor.pendingEvents().executeAsList().map { it.toModel() }

internal fun Library.setNewsDelivery(id: String, delivery: Delivery) = monitor.setDelivery(delivery.name, if (delivery == Delivery.DELIVERED) now() else null, id)

/** Download events (NOTIF-03): written by whoever finishes or fails a copy, told like the others. [reason] is in words. */
fun Library.recordDownloadNews(profile: ProfileId, downloadId: String, completed: Boolean, subject: String, reason: String = "", itemId: String? = null) = database.transaction {
    val kind = if (completed) NewsKind.DOWNLOAD_COMPLETED else NewsKind.DOWNLOAD_FAILED
    val prefs = notificationPrefs(profile)
    if (prefs.enabled && kind in prefs.kinds) recordNews(profile, "downloads", NewsDraft(kind, "dl:$downloadId:${kind.name}", subject, reason, null, null, null, 1, itemId, listOf("dl:$downloadId:${kind.name}")), now())
}
