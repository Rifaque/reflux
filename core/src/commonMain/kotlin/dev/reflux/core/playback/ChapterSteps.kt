package dev.reflux.core.playback

/**
 * Stepping through chapters (PLAY-10). "Next" is the first chapter that starts after the position; "previous" is the chapter the
 * position is in, unless it is only just into it, and then the one before: like a disc player's, it restarts the chapter first.
 */
object ChapterSteps {
    /** Within this much of a chapter's start, "previous" goes to the chapter before rather than back to this one's start. */
    const val RESTART_WITHIN_MS: Long = 3_000

    /** Where "next" goes from [positionMs], or null in the last chapter (or with no chapters). */
    fun next(chapters: List<Chapter>, positionMs: Long): Chapter? =
        chapters.sortedBy { it.startMs }.firstOrNull { it.startMs > positionMs }

    /**
     * Where "previous" goes from [positionMs]: the start of the chapter being played, or the one before it when the position is
     * within [RESTART_WITHIN_MS] of that start. Null before the first chapter's start or with no chapters; in the first
     * chapter it is that chapter's start, so a step back always lands somewhere.
     */
    fun previous(chapters: List<Chapter>, positionMs: Long): Chapter? {
        val sorted = chapters.sortedBy { it.startMs }
        val index = sorted.indexOfLast { it.startMs <= positionMs }
        if (index < 0) return null
        val current = sorted[index]
        return if (positionMs - current.startMs <= RESTART_WITHIN_MS && index > 0) sorted[index - 1] else current
    }

    /** The place of [positionMs] among [chapters], from 0, or null before the first or with none: for announcing the chapter. */
    fun indexAt(chapters: List<Chapter>, positionMs: Long): Int? =
        chapters.sortedBy { it.startMs }.indexOfLast { it.startMs <= positionMs }.takeIf { it >= 0 }

    /** The chapter's name as it is said: its title, or "Chapter N". */
    fun name(chapters: List<Chapter>, chapter: Chapter): String =
        chapter.title?.takeIf { it.isNotBlank() } ?: "Chapter ${chapters.sortedBy { it.startMs }.indexOf(chapter) + 1}"
}
