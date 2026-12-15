package dev.reflux.ui.state

import dev.reflux.core.model.WatchState

/** When one episode was last played or marked, and where it is in the show: all the choice of a season looks at. */
internal class EpisodeActivity(val season: Int, val episode: Int, val at: Long)

/**
 * What an episode's state says about when it was last watched, or null when it says nothing: an episode that is finished or
 * begun counts, one only marked unwatched (or never touched) does not. The time is the last play, else the last change, so a
 * state that came from a server with only one of them still counts.
 */
internal fun WatchState.activityAt(): Long? =
    if (completed || positionMs > 0) lastPlayedAtEpochMs ?: updatedAtEpochMs else null

/**
 * The season a show's page opens at, as an index into [seasons] (their numbers in the page's order; 0 is the specials): the
 * season of the episode watched most recently by the active profile, whether or not the seasons before it were finished.
 *
 * - Only regular seasons are considered, so the specials are never the default unless they are all there is.
 * - Without history for a regular season, the first regular season.
 * - A tie in time (a whole season marked at once) goes to the later season, then the later episode: what was just marked
 *   is further on, and the result never depends on the order the activity was listed in.
 */
internal fun seasonBeingWatched(seasons: List<Int>, activity: List<EpisodeActivity>): Int {
    val regular = seasons.withIndex().filter { it.value > 0 }
    if (regular.isEmpty()) return 0
    val shown = regular.map { it.value }.toSet()
    val latest = activity.asSequence()
        .filter { it.season in shown }
        .maxWithOrNull(compareBy<EpisodeActivity> { it.at }.thenBy { it.season }.thenBy { it.episode })
        ?: return regular.first().index
    return seasons.indexOf(latest.season)
}
