package dev.reflux.core.input

/**
 * Keyboard shortcuts of one's own (PERS-03): which key does which command, with what the person changed kept apart from what
 * Reflux ships ([InputMapping]). Only what was changed is stored, so a later default reaches whoever never changed that command.
 *
 * Some keys cannot be taken away: the arrows, Enter, Escape and Back move, choose and go back, and whatever is changed there
 * must leave a way to do all three (AC-PERS-03-2). They are [reserved]: they cannot be assigned to another command, and the
 * commands they carry cannot lose them. Controllers are not part of this (F-005). A keyboard that types ([InputContext.TEXT_ENTRY])
 * is never remapped.
 *
 * Kept per device by whoever stores [encode]'s text; read back by [decode], which takes nothing it does not know.
 */
class KeyBindings private constructor(private val changed: Map<Command, Set<Key>>) {
    /** A thing that can be asked of the keyboard, in the context where it applies. */
    enum class Command(val action: SemanticAction, val contexts: Set<InputContext>, val label: String) {
        PLAY_PAUSE(SemanticAction.PLAY_PAUSE, setOf(InputContext.PLAYBACK), "Play or pause"),
        SEEK_BACKWARD(SemanticAction.SEEK_BACKWARD, setOf(InputContext.PLAYBACK), "Seek back"),
        SEEK_FORWARD(SemanticAction.SEEK_FORWARD, setOf(InputContext.PLAYBACK), "Seek forward"),
        PREVIOUS(SemanticAction.PREVIOUS, setOf(InputContext.PLAYBACK), "Previous"),
        NEXT(SemanticAction.NEXT, setOf(InputContext.PLAYBACK), "Next"),
        SPEED_UP(SemanticAction.SPEED_UP, setOf(InputContext.PLAYBACK), "Faster"),
        SPEED_DOWN(SemanticAction.SPEED_DOWN, setOf(InputContext.PLAYBACK), "Slower"),
        PLAYER_MENU(SemanticAction.MENU, setOf(InputContext.PLAYBACK), "Player options"),
        FULLSCREEN(SemanticAction.FULLSCREEN, setOf(InputContext.BROWSE, InputContext.PLAYBACK), "Full screen"),
        MUTE(SemanticAction.MUTE, setOf(InputContext.BROWSE, InputContext.PLAYBACK), "Mute"),
        MINI_PLAYER(SemanticAction.MINI_PLAYER, setOf(InputContext.BROWSE, InputContext.PLAYBACK), "Mini-player"),
        SORT_PAGE(SemanticAction.SORT_PAGE, setOf(InputContext.BROWSE), "Order of the page"),
        FILTER_PAGE(SemanticAction.FILTER_PAGE, setOf(InputContext.BROWSE), "Filters of the page"),
        GO_HOME(SemanticAction.GO_HOME, setOf(InputContext.BROWSE), "Go to Home"),
        GO_MOVIES(SemanticAction.GO_MOVIES, setOf(InputContext.BROWSE), "Go to Movies"),
        GO_SHOWS(SemanticAction.GO_SHOWS, setOf(InputContext.BROWSE), "Go to TV Shows"),
        GO_SEARCH(SemanticAction.GO_SEARCH, setOf(InputContext.BROWSE), "Go to Search"),
        GO_DOWNLOADS(SemanticAction.GO_DOWNLOADS, setOf(InputContext.BROWSE), "Go to Downloads"),
        GO_SOURCES(SemanticAction.GO_SOURCES, setOf(InputContext.BROWSE), "Go to Sources"),
    }

    /** What an attempt to give [key] to a command came to. */
    sealed interface Result {
        data class Assigned(val bindings: KeyBindings) : Result

        /** [key] already does [by] in the same context: the person is told, and chooses to take it or not ([KeyBindings.assign] with `replace`). */
        data class InUse(val by: Command) : Result

        /** An arrow, Enter, Escape or Back: they keep what they do. */
        data object Reserved : Result

        /** A key that is not one a shortcut can be made of (Tab, one Reflux does not read). */
        data object NotBindable : Result
    }

    /** The keys that do [command] now, in the order of [Key]. */
    fun keysOf(command: Command): List<Key> = (changed[command] ?: defaults[command].orEmpty()).sortedBy { it.ordinal }

    /** What [key] does in [context] now. A reserved key does what it always did; a key given to nothing does nothing. */
    fun action(key: Key, context: InputContext): SemanticAction? {
        if (context == InputContext.TEXT_ENTRY || key in reserved) return InputMapping.map(key, context)
        val owner = Command.entries.firstOrNull { context in it.contexts && key in keysOf(it) }
        if (owner != null) return owner.action
        // A key that is not a shortcut of any command here still does what is not remappable (selecting with Space, say).
        return InputMapping.map(key, context).takeIf { it != null && Command.entries.none { c -> c.action == it && context in c.contexts } }
    }

    /** Whether [command] differs from what Reflux ships. */
    fun isChanged(command: Command): Boolean = command in changed

    /** Gives [key] to [command], besides what it has. [replace] takes it from the command that has it. */
    fun assign(command: Command, key: Key, replace: Boolean = false): Result {
        if (key in reserved) return Result.Reserved
        if (key !in bindable) return Result.NotBindable
        val owners = Command.entries.filter { it != command && it.contexts.any { c -> c in command.contexts } && key in keysOf(it) }
        if (owners.isNotEmpty() && !replace) return Result.InUse(owners.first())
        val next = HashMap(changed)
        for (owner in owners) next[owner] = keysOf(owner).toSet() - key
        next[command] = keysOf(command).toSet() + key
        return Result.Assigned(KeyBindings(next.normalized()))
    }

    /** Takes [key] away from [command]. A command may be left with no key; a reserved key stays where it is. */
    fun clear(command: Command, key: Key): KeyBindings =
        if (key in reserved) this else KeyBindings((changed + (command to (keysOf(command).toSet() - key))).normalized())

    /** [command] as Reflux ships it: its own keys back, taken from whatever command has been given them since. */
    fun reset(command: Command): KeyBindings {
        val back = defaults[command].orEmpty()
        val next = HashMap(changed - command)
        for (other in Command.entries) {
            if (other == command || other.contexts.none { it in command.contexts }) continue
            val held = keysOf(other).toSet()
            if (held.any { it in back }) next[other] = held - back
        }
        return KeyBindings(next.normalized())
    }

    fun resetAll(): KeyBindings = KeyBindings(emptyMap())

    /** What is kept: only the commands that differ, one line each (`PLAY_PAUSE=SPACE,K`; none is `PLAY_PAUSE=`). */
    fun encode(): String = Command.entries.filter { it in changed }.joinToString("\n") { c -> "${c.name}=${keysOf(c).joinToString(",") { it.name }}" }

    /** The hint for [command]: its keys as they are named, or null where it has none. */
    fun hint(command: Command): String? = keysOf(command).takeIf { it.isNotEmpty() }?.joinToString(" or ") { name(it) }

    private fun Map<Command, Set<Key>>.normalized(): Map<Command, Set<Key>> = filter { (c, keys) -> keys != defaults[c].orEmpty().toSet() }

    override fun equals(other: Any?): Boolean = other is KeyBindings && Command.entries.all { keysOf(it) == other.keysOf(it) }
    override fun hashCode(): Int = Command.entries.map { keysOf(it) }.hashCode()

    companion object {
        /** What cannot be taken away, or given away: the way to move, to choose and to go back. */
        val reserved: Set<Key> = setOf(
            Key.ARROW_UP, Key.ARROW_DOWN, Key.ARROW_LEFT, Key.ARROW_RIGHT, Key.ENTER, Key.DPAD_CENTER, Key.ESCAPE, Key.BACK, Key.BACKSPACE,
        )

        /** What a shortcut can be made of: the keys that are not reserved, Tab (which moves among the controls) and the unknown. */
        val bindable: Set<Key> = Key.entries.toSet() - reserved - setOf(Key.TAB, Key.UNDO, Key.OTHER)

        val none: KeyBindings = KeyBindings(emptyMap())

        /** What Reflux ships: the keys [InputMapping] gives each command, read from it, so that the two cannot disagree. */
        private val defaults: Map<Command, Set<Key>> = Command.entries.associateWith { command ->
            Key.entries.filter { it !in reserved && InputMapping.map(it, command.contexts.first()) == command.action }.toSet()
        }

        /** The keys Reflux ships for [command]. */
        fun defaultKeys(command: Command): Set<Key> = defaults[command].orEmpty()

        fun decode(text: String?): KeyBindings {
            if (text.isNullOrBlank() || text.length > MAX_TEXT) return none
            val read = LinkedHashMap<Command, Set<Key>>()
            for (line in text.lineSequence().take(Command.entries.size)) {
                if ('=' !in line) continue
                val command = Command.entries.firstOrNull { it.name == line.substringBefore('=') } ?: continue
                if (command in read) continue
                val keys = line.substringAfter('=').split(',').filter { it.isNotEmpty() }.map { name -> Key.entries.firstOrNull { it.name == name } }
                // Whole or not at all: an unknown or reserved key drops the line.
                if (keys.any { it == null || it !in bindable }) continue
                read[command] = keys.filterNotNull().toSet()
            }
            // No key may do two things in one context: while two commands share one, the line that was read is dropped.
            while (true) {
                val table = KeyBindings(read.filter { (c, k) -> k != defaults[c].orEmpty() })
                val clash = Command.entries.flatMap { a -> Command.entries.filter { b -> a < b && a.contexts.any { it in b.contexts } && table.keysOf(a).any { it in table.keysOf(b) } }.map { a to it } }.firstOrNull()
                    ?: return table
                read.remove(if (clash.second in read) clash.second else clash.first)
            }
        }

        private const val MAX_TEXT = 4096

        /** How a key is said in a hint. */
        fun name(key: Key): String = when (key) {
            Key.SPACE -> "Space"; Key.PERIOD -> "."; Key.COMMA -> ","; Key.PAGE_UP -> "Page Up"; Key.PAGE_DOWN -> "Page Down"
            Key.VOLUME_MUTE -> "Mute"; Key.VOLUME_UP -> "Volume up"; Key.VOLUME_DOWN -> "Volume down"
            Key.MEDIA_PLAY_PAUSE -> "Play/Pause"; Key.MEDIA_PLAY -> "Play"; Key.MEDIA_PAUSE -> "Pause"; Key.MEDIA_STOP -> "Stop"
            Key.MEDIA_NEXT -> "Next"; Key.MEDIA_PREVIOUS -> "Previous"; Key.MEDIA_FAST_FORWARD -> "Fast forward"; Key.MEDIA_REWIND -> "Rewind"
            Key.MENU -> "Menu"
            Key.SHORTCUT_1, Key.SHORTCUT_2, Key.SHORTCUT_3, Key.SHORTCUT_4, Key.SHORTCUT_5, Key.SHORTCUT_6 -> "Ctrl+${key.name.last()}"
            else -> key.name.lowercase().replaceFirstChar { it.uppercase() }
        }
    }
}
