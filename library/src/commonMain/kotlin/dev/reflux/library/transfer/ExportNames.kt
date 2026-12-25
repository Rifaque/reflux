package dev.reflux.library.transfer

/** What exported files are called: names a person knows them by, which Windows, Linux and a camera's memory card all accept. */
object ExportNames {
    fun film(title: String, year: Int?, extension: String): String = join(if (year == null) title else "$title ($year)", extension)

    fun episode(show: String, season: Int?, episode: Int?, title: String?, extension: String): String {
        val number = listOfNotNull(season?.let { "S" + it.toString().padStart(2, '0') }, episode?.let { "E" + it.toString().padStart(2, '0') }).joinToString("")
        return join(listOfNotNull(show, number.takeIf { it.isNotEmpty() }, title?.takeIf { it.isNotBlank() }).joinToString(" - "), extension)
    }

    /** [name], or the first of "name (2)", "name (3)" that is not in [taken] (lower case: Windows takes "A" and "a" for one). */
    fun free(name: String, taken: Set<String>): String {
        if (name.lowercase() !in taken) return name
        val (stem, extension) = split(name)
        var number = 2
        while (true) {
            val next = "$stem ($number)$extension"
            if (next.lowercase() !in taken) return next
            number++
        }
    }

    /** The name without its extension, and the extension with its dot, or empty. */
    fun split(name: String): Pair<String, String> {
        val dot = name.lastIndexOf('.')
        return if (dot <= 0 || name.length - dot > 6) name to "" else name.substring(0, dot) to name.substring(dot)
    }

    private fun join(stem: String, extension: String): String {
        val ending = extension.trimStart('.').filter { it.isLetterOrDigit() }.take(5)
        return clean(stem) + if (ending.isEmpty()) "" else ".$ending"
    }

    /** What no file system Reflux writes to takes is a space or left out; a name Windows keeps for itself gets an underscore. */
    private fun clean(stem: String): String {
        val spaced = buildString {
            for (c in stem) when {
                c == ':' -> append(" -")
                c == '/' || c == '\\' || c == '|' -> append('-')
                c in "<>\"?*" || c.code < 32 || c.code == 127 -> Unit
                else -> append(c)
            }
        }.replace(Regex("\\s+"), " ").trim().trimEnd('.', ' ').trimStart('.')
        // 255 bytes is the most a name may be on ext4; room is kept for the number, the extension and the mark of an unfinished file.
        var short = spaced
        while (short.encodeToByteArray().size > MOST_BYTES) short = short.dropLast(if (short.last().isLowSurrogate()) 2 else 1)
        short = short.trimEnd('.', ' ')
        return when {
            short.isEmpty() -> "Video"
            short.substringBefore('.').uppercase() in RESERVED -> "_$short"
            else -> short
        }
    }

    private const val MOST_BYTES = 200
    private val RESERVED = setOf("CON", "PRN", "AUX", "NUL") + (1..9).flatMap { listOf("COM$it", "LPT$it") }
}
