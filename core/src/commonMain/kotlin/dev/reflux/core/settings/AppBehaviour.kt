package dev.reflux.core.settings

/**
 * How the application behaves, in the few ways people ask for (PERS-05): the page it opens with, which actions ask first, whether
 * the window comes back where it was, what the player does at the end, and whether Reflux refreshes at the start. Kept per
 * device as one text value; a value it does not know is read as the default, so a setting from a newer Reflux never breaks an older.
 *
 * Every option is reversible, and a default is the same as an absent setting: [encode] of the defaults is empty, so turning an
 * option back to its default leaves nothing behind (AC-PERS-05-1). Starting with the system and closing to the tray are not here:
 * they exist only if a tray is chosen (D-28, scheduled runs instead), and nothing is ever added to the system's start unasked.
 */
data class AppBehaviour(
    val startPage: StartPage = StartPage.HOME,
    /** The actions that ask "are you sure?" first. The defaults are the ones that cannot be taken back. */
    val asksFirst: Set<Confirmation> = Confirmation.entries.filter { it.byDefault }.toSet(),
    val resumeWindow: Boolean = true,
    val atEndOfPlayback: AtEnd = AtEnd.NEXT_EPISODE,
    val refreshOnStart: Boolean = true,
) {
    enum class StartPage(val label: String) { HOME("Home"), MOVIES("Movies"), SHOWS("TV Shows"), SEARCH("Search"), DOWNLOADS("Downloads"), LAST("Where I left off") }

    enum class Confirmation(val label: String, val byDefault: Boolean) {
        REMOVE_SOURCE("Removing a source", true),
        SIGN_OUT("Signing out of a server", true),
        DELETE_DOWNLOAD("Deleting a download", false),
        MARK_WATCHED("Marking as watched", false),
        CLEAR_HISTORY("Clearing history", true),
    }

    enum class AtEnd(val label: String) { NEXT_EPISODE("Play the next episode"), CLOSE_PLAYER("Close the player"), STAY("Stay on the last picture") }

    /** Whether [action] asks first. */
    fun asks(action: Confirmation): Boolean = action in asksFirst

    /** What is kept: only what differs from the default, one `name=value` per line. Nothing at all for the defaults. */
    fun encode(): String = buildList {
        if (startPage != DEFAULT.startPage) add("startPage=${startPage.name}")
        if (asksFirst != DEFAULT.asksFirst) add("asksFirst=${Confirmation.entries.filter { it in asksFirst }.joinToString(",") { it.name }}")
        if (resumeWindow != DEFAULT.resumeWindow) add("resumeWindow=$resumeWindow")
        if (atEndOfPlayback != DEFAULT.atEndOfPlayback) add("atEndOfPlayback=${atEndOfPlayback.name}")
        if (refreshOnStart != DEFAULT.refreshOnStart) add("refreshOnStart=$refreshOnStart")
    }.joinToString("\n")

    companion object {
        val DEFAULT = AppBehaviour()
        private const val MAX_TEXT = 2048

        fun decode(text: String?): AppBehaviour {
            if (text.isNullOrBlank() || text.length > MAX_TEXT) return DEFAULT
            var behaviour = DEFAULT
            for (line in text.lineSequence().take(16)) {
                val name = line.substringBefore('=', "")
                val value = line.substringAfter('=', "").trim()
                behaviour = when (name) {
                    "startPage" -> StartPage.entries.firstOrNull { it.name == value }?.let { behaviour.copy(startPage = it) }
                    "asksFirst" -> value.split(',').filter { it.isNotEmpty() }.map { n -> Confirmation.entries.firstOrNull { it.name == n } }
                        .takeIf { list -> list.none { it == null } }?.let { behaviour.copy(asksFirst = it.filterNotNull().toSet()) }
                    "resumeWindow" -> value.toBooleanStrictOrNull()?.let { behaviour.copy(resumeWindow = it) }
                    "atEndOfPlayback" -> AtEnd.entries.firstOrNull { it.name == value }?.let { behaviour.copy(atEndOfPlayback = it) }
                    "refreshOnStart" -> value.toBooleanStrictOrNull()?.let { behaviour.copy(refreshOnStart = it) }
                    else -> null
                } ?: behaviour
            }
            return behaviour
        }
    }
}
