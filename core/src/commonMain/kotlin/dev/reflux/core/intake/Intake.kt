package dev.reflux.core.intake

/**
 * What every way into Reflux from outside shares (SEC-04): a deep link, a file handed over by the system, an address typed
 * or pasted, a link a server sends. Such text is hostile until it has passed here: bounded in size, free of characters that
 * hide or change what a person reads, and read only against an allow-list, never passed on as it came.
 */
object Intake {
    /** The longest address, path or link that is read. Longer is refused whole, never cut. */
    const val MAX_TEXT = 4096

    /** The longest single piece of a link (an item or a profile). */
    const val MAX_PART = 512

    /**
     * [raw] without the white space around it, or null when it is missing, empty, longer than [max], or holds a control
     * character, a line or paragraph separator, an unpaired surrogate, or a character that reorders text (a name that reads
     * as another).
     */
    fun text(raw: String?, max: Int = MAX_TEXT): String? {
        if (raw == null || raw.length > max * 2) return null
        val text = raw.trim()
        if (text.isEmpty() || text.length > max) return null
        var index = 0
        while (index < text.length) {
            val c = text[index]
            when {
                c.code < 0x20 || c.code == 0x7F || c.code in 0x80..0x9F -> return null
                c == '\u2028' || c == '\u2029' || c == '\u200E' || c == '\u200F' || c == '\uFEFF' -> return null
                c.code in 0x202A..0x202E || c.code in 0x2066..0x2069 -> return null
                c.isHighSurrogate() -> if (index + 1 >= text.length || !text[index + 1].isLowSurrogate()) return null else index++
                c.isLowSurrogate() -> return null
            }
            index++
        }
        return text
    }

    /** Whether [text] is a bounded host name or address: letters, digits, `.`, `-`, `_`, or a bracketed IPv6 address. */
    fun isHost(text: String): Boolean {
        if (text.isEmpty() || text.length > MAX_HOST) return false
        if (text.startsWith("[")) {
            return text.endsWith("]") && text.length > 2 && text.substring(1, text.length - 1).all { it.isHexDigit() || it == ':' || it == '.' }
        }
        if (text.startsWith(".") || text.endsWith(".") || ".." in text) return false
        return text.all { it.isAsciiLetterOrDigit() || it == '.' || it == '-' || it == '_' }
    }

    private const val MAX_HOST = 253

    internal fun Char.isAsciiLetterOrDigit() = this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'

    internal fun Char.isHexDigit() = this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'
}
