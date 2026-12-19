package dev.reflux.core.update

/** What a newer version means for this install: the release, its kind, the file for this install, and whether it is a security fix. */
data class UpdateOffer(
    val release: FeedRelease,
    val kind: UpdateKind,
    /** The file of this install's kind, or null when the release has none for it (the notice then links to the notes). */
    val file: ReleaseFile?,
    /** Set when this version, or one between it and the running one, is a security fix (UPD-11). */
    val security: SecurityAdvisory?,
)

/** Which offer, if any, the release information has for a build (UPD-02, UPD-07; AC-UPD-02-2, AC-UPD-07-1). */
object UpdateDecision {
    /**
     * The newest version above [current] that [channel] carries, or null. A lower or equal version is never offered, whatever
     * the information says; the channel only ever narrows what is offered.
     */
    fun offer(feed: ReleaseFeed, current: ReleaseVersion, channel: ReleaseChannel, install: InstallKind): UpdateOffer? {
        val newer = feed.releases.filter { it.version > current && channel.carries(it.version.stage) }
        val best = newer.maxByOrNull { it.version } ?: return null
        val advisory = newer.filter { it.security != null }.maxByOrNull { it.version }?.security
        val file = install.fileKind?.let { kind -> best.files.firstOrNull { it.platform == install.platform && it.kind == kind && it.arch == "x64" } }
        return UpdateOffer(best, current.kindOf(best.version), file, advisory)
    }
}

/**
 * That the person put a notice away (UPD-02, UPD-11): "Later" or "Skip", for [version], at [atMs]. A notice returns by itself:
 * a plain "Later" after a day, a skipped version never, and a security fix a week after either, because it is the one thing
 * that may not be forgotten (AC-UPD-11-2).
 */
data class Dismissal(val version: String, val atMs: Long, val skipped: Boolean) {
    fun hides(offer: UpdateOffer, nowMs: Long): Boolean {
        if (offer.release.version.text != version) return false
        val age = nowMs - atMs
        return when {
            offer.security != null -> age < WEEK_MS
            skipped -> true
            else -> age < DAY_MS
        }
    }

    /** The text kept for this device: `version|atMs|skip` or `later`. */
    fun encode(): String = "$version|$atMs|${if (skipped) "skip" else "later"}"

    companion object {
        const val DAY_MS = 86_400_000L
        const val WEEK_MS = 7 * DAY_MS
        fun decode(text: String?): Dismissal? {
            val parts = text?.split('|') ?: return null
            if (parts.size != 3 || ReleaseVersion.parse(parts[0]) == null) return null
            return Dismissal(parts[0], parts[1].toLongOrNull() ?: return null, parts[2] == "skip")
        }
    }
}

/** A time as the release information writes it, `YYYY-MM-DDTHH:MM:SSZ`, from milliseconds since 1970 (UTC). */
fun isoUtc(epochMs: Long): String {
    val seconds = epochMs.floorDiv(1000L)
    val days = seconds.floorDiv(86_400L)
    val rest = seconds.mod(86_400L)
    // Days since 1970-01-01 to a civil date (Howard Hinnant's algorithm).
    val z = days + 719_468
    val era = z.floorDiv(146_097L)
    val doe = z - era * 146_097
    val yoe = (doe - doe / 1_460 + doe / 36_524 - doe / 146_096) / 365
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val day = doy - (153 * mp + 2) / 5 + 1
    val month = if (mp < 10) mp + 3 else mp - 9
    val year = yoe + era * 400 + if (month <= 2) 1 else 0
    fun two(n: Long) = n.toString().padStart(2, '0')
    return "${year.toString().padStart(4, '0')}-${two(month)}-${two(day)}T${two(rest / 3600)}:${two(rest % 3600 / 60)}:${two(rest % 60)}Z"
}
