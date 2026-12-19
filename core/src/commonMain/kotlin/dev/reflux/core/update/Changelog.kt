package dev.reflux.core.update

/** One line of "What's new": a category heading, or a change (UPD-10). */
sealed interface WhatsNewBlock {
    val text: String

    data class Heading(override val text: String) : WhatsNewBlock
    data class Item(override val text: String) : WhatsNewBlock
}

/**
 * The changelog's section for one version, which is what "What's new" shows (UPD-10, AC-UPD-10-2): found by its heading
 * `## <version> — <date>`, exactly as `tools/release/release.py` finds it, and read as plain headings and items with no links,
 * code marks or emphasis, as the stores' notes are.
 */
object Changelog {
    /** The section's body (the text under its heading, unchanged), or null when there is none or it is empty. */
    fun section(changelog: String, version: String): String? {
        val lines = changelog.lines()
        val start = lines.indexOfFirst { line -> line.startsWith("## ") && line.drop(3).trim().let { it == version || it.startsWith("$version ") && it.drop(version.length).trimStart().firstOrNull() in setOf('—', '-') } }
        if (start < 0) return null
        val end = (start + 1 until lines.size).firstOrNull { lines[it].startsWith("## ") } ?: lines.size
        return lines.subList(start + 1, end).joinToString("\n").trim().ifEmpty { null }
    }

    /** The section as blocks, in order. A paragraph that is not a list item is an item of its own, as in the stores' notes. */
    fun blocks(section: String): List<WhatsNewBlock> {
        val blocks = mutableListOf<WhatsNewBlock>()
        var open: StringBuilder? = null
        fun close() { open?.let { blocks += WhatsNewBlock.Item(plain(it.toString())) }; open = null }
        for (line in section.lines()) when {
            line.startsWith("#") -> { close(); blocks += WhatsNewBlock.Heading(plain(line.trimStart('#').trim())) }
            line.startsWith("- ") -> { close(); open = StringBuilder(line.drop(2).trim()) }
            line.isBlank() -> close()
            open != null -> open!!.append(' ').append(line.trim())
            else -> open = StringBuilder(line.trim())
        }
        close()
        return blocks
    }

    private val LINK = Regex("""\[([^\]]+)]\([^)]*\)""")
    private val MARKS = Regex("""[`*_]{1,3}(\S(?:.*?\S)?)[`*_]{1,3}""")

    fun plain(markdown: String): String = markdown.replace(LINK, "$1").replace(MARKS, "$1")
}
