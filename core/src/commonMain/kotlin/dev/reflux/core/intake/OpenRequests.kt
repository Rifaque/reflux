package dev.reflux.core.intake

import dev.reflux.core.intake.Intake.isHexDigit

/**
 * Something the system asks Reflux to play (SRC-08): a file chosen in the file manager ("Open with"), a file named on the
 * command line, an Android `VIEW` intent. It names one file and nothing more; it is never a command for the engine.
 */
sealed interface OpenTarget {
    /** A name to show while it loads: the file's own name. */
    val title: String

    /** A file on this computer, as an absolute path. */
    data class LocalFile(val path: String) : OpenTarget {
        override val title: String get() = path.substringAfterLast('/').substringAfterLast('\\')
    }

    /** A file Android hands over by a `content://` address, readable only through the system. */
    data class ContentUri(val uri: String) : OpenTarget {
        override val title: String get() = uri.substringBefore('?').substringAfterLast('/').let(OpenRequests::decode).ifBlank { "Video" }
    }
}

/**
 * Reads what is handed over, as hostile (SEC-04, AC-SRC-08-3). Accepted: an absolute path to a video file, a `file:` address
 * of one on this computer, a `content:` address. Everything else is refused: a web or share address, a path on another
 * computer (`\\server\share`, `file://host/`), a device path (`\\.\`, `\\?\`), a relative path or one with `..`, a stream of a
 * file (`name.mkv:stream`), a reserved device name, anything with a control character, anything longer than
 * [Intake.MAX_TEXT], and any name that is not a video's. What is accepted is a value of [OpenTarget]; the engine never
 * receives the text.
 */
object OpenRequests {
    /** What a video file is called by its extension. Anything else is not opened, whatever it claims to be. */
    val videoExtensions: Set<String> = setOf(
        "mkv", "mp4", "m4v", "mov", "avi", "wmv", "webm", "ts", "m2ts", "mts", "mpg", "mpeg", "flv", "ogv", "3gp", "divx", "vob", "asf",
    )

    /** How many arguments of a command line are looked at. */
    private const val MOST_ARGUMENTS = 16

    private val reserved = setOf("con", "prn", "aux", "nul") + (1..9).flatMap { listOf("com$it", "lpt$it") }

    /**
     * What [raw] asks for, or null. [mimeType] is what the system says the content is, where it says (Android): a content
     * address is accepted only for a video, or for a type the system does not know.
     */
    fun parse(raw: String?, mimeType: String? = null): OpenTarget? {
        val text = Intake.text(raw) ?: return null
        val scheme = scheme(text)
        return when (scheme) {
            null -> path(text)
            "file" -> filePath(text)?.let(::path)
            "content" -> content(text, mimeType)
            else -> null
        }
    }

    /** The first of a command line's arguments that asks for a video; nothing from the rest, and no option is ever read. */
    fun fromArguments(arguments: Array<String>): OpenTarget? =
        arguments.asSequence().take(MOST_ARGUMENTS).filterNot { it.startsWith("-") }.firstNotNullOfOrNull { parse(it) }

    private fun scheme(text: String): String? {
        // `C:\x` and `C:/x` are paths, not schemes.
        if (text.length >= 2 && text[1] == ':' && text[0].isLetter() && (text.length == 2 || text[2] == '\\' || text[2] == '/')) return null
        val colon = text.indexOf(':')
        if (colon <= 0) return null
        val name = text.substring(0, colon)
        if (!name.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '+' || it == '-' || it == '.' }) return null
        return name.lowercase()
    }

    private fun filePath(text: String): String? {
        val rest = text.substring("file:".length)
        val after = when {
            rest.startsWith("///") -> rest.substring(2)
            rest.startsWith("//") -> {
                val host = rest.substring(2).substringBefore('/')
                if (!host.equals("localhost", ignoreCase = true)) return null
                rest.substring(2 + host.length)
            }
            rest.startsWith("/") -> rest
            else -> return null
        }
        val decoded = decodeStrict(after) ?: return null
        // `file:///C:/x` names `C:/x`.
        return if (decoded.length >= 3 && decoded[0] == '/' && decoded[2] == ':') decoded.substring(1) else decoded
    }

    private fun path(path: String): OpenTarget? {
        val windows = path.length >= 3 && path[0].isLetter() && path[1] == ':' && (path[2] == '\\' || path[2] == '/')
        val posix = path.startsWith("/") && !path.startsWith("//")
        if (!windows && !posix) return null
        val body = if (windows) path.substring(2) else path
        // A colon after the drive is a stream of the file, not a part of its name.
        if (windows && body.any { it in ":*?\"<>|" }) return null
        if (path.endsWith("/") || path.endsWith("\\")) return null
        val parts = body.replace('\\', '/').split('/').filter { it.isNotEmpty() }
        if (parts.isEmpty() || parts.any { it == "." || it == ".." }) return null
        if (windows && parts.any { it.substringBefore('.').trimEnd().lowercase() in reserved || it.endsWith(" ") || it.endsWith(".") }) return null
        val name = parts.last()
        val extension = name.substringAfterLast('.', "").lowercase()
        if (extension !in videoExtensions || name.length == extension.length + 1) return null
        return OpenTarget.LocalFile(path)
    }

    private fun content(text: String, mimeType: String?): OpenTarget? {
        val rest = text.substring("content://".length.takeIf { text.startsWith("content://", ignoreCase = true) } ?: return null)
        val authority = rest.substringBefore('/')
        if (authority.isEmpty() || '@' in authority || ':' in authority || !authority.all { it.isLetterOrDigit() || it == '.' || it == '_' || it == '-' }) return null
        if (rest.length == authority.length || '\\' in rest) return null
        val segments = decodeStrict(rest.substringAfter('/').substringBefore('?').substringBefore('#'))?.split('/') ?: return null
        if (segments.any { it == ".." || it == "." } || segments.last().isEmpty()) return null
        val type = mimeType?.trim()?.lowercase()
        if (type != null && type.isNotEmpty() && !type.startsWith("video/") && type != "application/octet-stream" && type != "application/x-matroska") return null
        return OpenTarget.ContentUri("content://$rest")
    }

    /** Percent-escapes decoded; null when one is broken, or hides a control character, a separator or a NUL. */
    private fun decodeStrict(text: String): String? {
        val decoded = decode(text)
        if (decoded.length > Intake.MAX_TEXT) return null
        return Intake.text(decoded, Intake.MAX_TEXT)?.takeIf { '\uFFFD' !in decoded }
    }

    /** Percent-escapes read as UTF-8; a broken escape is left as written. */
    internal fun decode(text: String): String {
        if ('%' !in text) return text
        val bytes = ArrayList<Byte>(text.length)
        var index = 0
        while (index < text.length) {
            val c = text[index]
            val hex = if (c == '%' && index + 2 < text.length && text[index + 1].isHexDigit() && text[index + 2].isHexDigit()) text.substring(index + 1, index + 3).toInt(16) else null
            if (hex != null) { bytes.add(hex.toByte()); index += 3 } else { bytes.addAll(c.toString().encodeToByteArray().toList()); index++ }
        }
        return bytes.toByteArray().decodeToString()
    }
}
