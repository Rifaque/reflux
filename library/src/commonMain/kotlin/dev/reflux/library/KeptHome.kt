package dev.reflux.library

import dev.reflux.core.model.MediaId

/**
 * The last Home of a profile, kept on the device (HOME-11, B-206): what is needed to draw its first frame without reading the
 * whole library again, which is the rows' ids, titles and reasons, the works in them by id, and the hero's picks. The works
 * themselves are read again by id ([Library.keptHomeFeed]), so what they show (availability, watch state, artwork) is what the
 * library says now; the full read that follows replaces the rest.
 *
 * It is a preference of the profile, in the library's own storage, and so goes with the profile. It is never shown when its
 * [signature] is not the current one: another library format, a source removed or hidden, a layout or card choice changed.
 */
internal data class KeptHome(val signature: String, val savedAt: Long, val rows: List<KeptRow>, val picks: List<KeptPick>, val awayOnly: Boolean) {
    /** [counts]: a show's count of new episodes in Latest (B-210), by item, so the kept Home says it at once. */
    data class KeptRow(val id: String, val title: String, val reason: String, val seeAll: String?, val wide: Boolean?, val items: List<String>, val counts: Map<String, Int> = emptyMap())
    data class KeptPick(val id: String, val reason: HeroReason)

    fun encode(): String = buildString {
        append("v").append(FORMAT).append('\t').append(esc(signature)).append('\t').append(savedAt).append('\t').append(if (awayOnly) 1 else 0).append('\n')
        for (row in rows) {
            append("R\t").append(esc(row.id)).append('\t').append(esc(row.title)).append('\t').append(esc(row.reason)).append('\t')
                .append(row.seeAll?.let { "+" + esc(it) } ?: "-").append('\t')
                .append(when (row.wide) { true -> "w"; false -> "p"; null -> "-" }).append('\t')
                .append(row.items.joinToString(",") { esc(it) })
            // Optional, after the items and in their order: a value kept before it was written reads as no counts.
            if (row.counts.isNotEmpty()) append('\t').append(row.items.joinToString(",") { row.counts[it]?.toString().orEmpty() })
            append('\n')
        }
        for (pick in picks) append("H\t").append(esc(pick.id)).append('\t').append(pick.reason.name).append('\n')
        // The end, so that what was cut short is not taken for a smaller Home.
        append("E\n")
    }

    companion object {
        const val KEY = "home.kept"

        /** Changes when what is written changes. */
        const val FORMAT = 1

        /** A kept Home older than this is not shown. */
        const val MAX_AGE_MS = 30L * 24 * 60 * 60 * 1000

        private fun esc(text: String) = buildString {
            for (c in text) when (c) {
                '%' -> append("%25"); '\t' -> append("%09"); '\n' -> append("%0A"); '\r' -> append("%0D"); ',' -> append("%2C")
                else -> append(c)
            }
        }

        private fun unesc(text: String) = if ('%' !in text) text else text.replace("%2C", ",").replace("%0D", "\r").replace("%0A", "\n").replace("%09", "\t").replace("%25", "%")

        /** What was kept, or null for anything that is not exactly what [encode] writes. */
        fun decode(text: String?): KeptHome? {
            if (text.isNullOrEmpty()) return null
            return runCatching {
                val lines = text.split('\n').filter { it.isNotEmpty() }
                val head = lines.first().split('\t')
                if (head[0] != "v$FORMAT") return null
                val rows = mutableListOf<KeptRow>()
                val picks = mutableListOf<KeptPick>()
                if (lines.last() != "E") return null
                for (line in lines.drop(1).dropLast(1)) {
                    val f = line.split('\t')
                    when (f[0]) {
                        "R" -> rows += KeptRow(
                            unesc(f[1]), unesc(f[2]), unesc(f[3]), f[4].takeIf { it.startsWith("+") }?.let { unesc(it.drop(1)) },
                            when (f[5]) { "w" -> true; "p" -> false; else -> null },
                            f[6].split(',').filter { it.isNotEmpty() }.map(::unesc),
                            f.getOrNull(7)?.let { counts -> f[6].split(',').filter { it.isNotEmpty() }.map(::unesc).zip(counts.split(',')).mapNotNull { (id, n) -> n.toIntOrNull()?.let { id to it } }.toMap() }.orEmpty(),
                        )
                        "H" -> picks += KeptPick(unesc(f[1]), HeroReason.valueOf(f[2]))
                        else -> return null
                    }
                }
                KeptHome(unesc(head[1]), head[2].toLong(), rows, picks, head[3] == "1")
            }.getOrNull()
        }

        fun of(feed: HomeFeed, signature: String, at: Long) = KeptHome(
            signature, at,
            feed.rows.map { row -> KeptRow(row.id, row.title, row.reason, row.seeAll, row.wide, row.entries.map { it.item.id.value }, row.entries.mapNotNull { e -> e.newEpisodes?.let { e.item.id.value to it } }.toMap()) },
            feed.hero.picks.map { KeptPick(it.entry.item.id.value, it.reason) }, feed.hero.awayOnly,
        )
    }
}

/**
 * What a kept Home is only good for: this library format, these sources as the profile sees them, this layout and these card
 * choices. Anything else changes what Home would show, so what was kept is dropped.
 */
internal fun Library.keptHomeSignature(): String = listOf(
    "db${dev.reflux.library.db.RefluxDatabase.Schema.version}",
    userSources().map { it.id.value }.sorted().joinToString(","),
    profileSetting(HomeLayout.KEY).orEmpty(),
    profileSetting(HomeChoices.KEY).orEmpty(),
).joinToString("|")

/** Keeps [feed] as the active profile's last Home. A guest's is never kept: a guest leaves nothing behind (AC-HOME-11-6). */
fun Library.keepHome(feed: HomeFeed) {
    if (activeIsGuest()) return
    val signature = keptHomeSignature()
    val kept = KeptHome.of(feed, signature, now())
    // The time moves on every read, so a Home that is the same is written again only when its time is a day old.
    val before = KeptHome.decode(profileSetting(KeptHome.KEY))
    if (before != null && before.copy(savedAt = kept.savedAt) == kept && kept.savedAt - before.savedAt in 0 until DAY_MS) return
    val text = kept.encode()
    setProfileSetting(KeptHome.KEY, text)
}

/** Forgets the active profile's kept Home. */
fun Library.forgetKeptHome() = setProfileSetting(KeptHome.KEY, null)

/**
 * The active profile's last Home, rebuilt from the works' ids with a few reads of the library instead of the whole of [home]
 * (HOME-11); null when there is none, or when it is not for this library as it is now, or is too old, or the viewer is a guest.
 * Works that are gone are left out, and a row left with none is too.
 */
fun Library.keptHomeFeed(): HomeFeed? {
    if (activeIsGuest()) return null
    val kept = KeptHome.decode(profileSetting(KeptHome.KEY)) ?: return null
    if (kept.signature != keptHomeSignature() || now() - kept.savedAt !in 0..KeptHome.MAX_AGE_MS) return null
    val ids = (kept.rows.flatMap { it.items } + kept.picks.map { it.id }).distinct()
    val byId = entries(itemsByIds(ids)).associateBy { it.item.id.value }
    val rows = kept.rows.mapNotNull { row ->
        row.items.mapNotNull { id -> byId[id]?.let { e -> row.counts[id]?.let { e.copy(newEpisodes = it) } ?: e } }.takeIf { it.isNotEmpty() }?.let { HomeRow(row.id, row.title, it, row.seeAll, row.reason, row.wide) }
    }
    val picks = kept.picks.mapNotNull { pick -> byId[pick.id]?.let { HeroPick(it, pick.reason) } }
    if (rows.isEmpty()) return null
    return HomeFeed(HeroSelection(picks, kept.awayOnly && picks.isNotEmpty()), rows)
}
