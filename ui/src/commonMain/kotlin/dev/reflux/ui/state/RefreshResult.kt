package dev.reflux.ui.state

import dev.reflux.library.Library
import dev.reflux.library.ScanReport
import dev.reflux.library.currentTime
import dev.reflux.library.userSources

/** What a refresh someone asked for came to, in words; [canRetry] when asking again may help. */
internal data class RefreshResult(val message: String, val canRetry: Boolean = false)

/**
 * The result of [reports] as the profile that asked is told it: only of the sources it sees on Sources, and never a name of
 * another profile's. A source that could not be reached is named with the last time it was read (AC-UX-23-4).
 */
internal fun Library.refreshResult(reports: List<ScanReport>): RefreshResult {
    val seen = userSources().associateBy { it.id }
    val mine = reports.filter { it.sourceId in seen }
    val missing = mine.filter { it.status == ScanReport.Status.UNAVAILABLE || it.status == ScanReport.Status.EMPTY_KEPT }.map { seen.getValue(it.sourceId) }
    val refusing = missing.filter { it.signInRequired }
    if (refusing.isNotEmpty() && refusing.size == missing.size) {
        return RefreshResult("Sign in to ${refusing.names()} again, in Sources.")
    }
    if (missing.isNotEmpty()) {
        val last = missing.mapNotNull { it.lastScanAtEpochMs }.maxOrNull()?.let { " Last updated ${Formatting.ago(currentTime() - it)}." }.orEmpty()
        val all = missing.size == mine.size && missing.size > 2
        return RefreshResult("Couldn't reach ${if (all) "any of your ${missing.size} sources" else missing.names()}.$last", canRetry = true)
    }
    val added = mine.sumOf { it.added }
    return RefreshResult(
        when (added) {
            0 -> "Your library is up to date."
            1 -> "Found 1 new file."
            else -> "Found $added new files."
        },
    )
}

private fun List<dev.reflux.library.SourceRecord>.names(): String = map { it.displayName }.let { names ->
    when (names.size) {
        1 -> names.single()
        2 -> "${names[0]} and ${names[1]}"
        else -> "${names[0]}, ${names[1]} and ${names.size - 2} more"
    }
}
