package dev.reflux.core.intake

import dev.reflux.core.intake.Intake.isAsciiLetterOrDigit
import dev.reflux.core.intake.Intake.isHexDigit

/**
 * An address that leads to a web server: a server typed or pasted by a person (SEC-04), a link a server sends, a link
 * Reflux is asked to open. Only `http` and `https` are accepted, never credentials inside the address (they belong in
 * their own fields, and an address is shown and logged), never a host or port that makes no sense.
 */
class WebAddress private constructor(val scheme: String, val host: String, val port: Int?, val rest: String) {
    /** The address as one string, with the scheme and the host in lower case. */
    override fun toString(): String = scheme + "://" + host + (port?.let { ":$it" } ?: "") + rest

    companion object {
        /** The longest link a server may send or Reflux may open. */
        const val MAX_LINK = 2048

        /**
         * [input] as an address. With [defaultScheme] a bare `host` or `host:8096` is read as that scheme's address, as a
         * person types it; without, the scheme is required. A trailing `/` is dropped. Null for anything else.
         */
        fun parse(input: String?, defaultScheme: String? = "http", max: Int = Intake.MAX_TEXT): WebAddress? {
            val text = Intake.text(input, max) ?: return null
            if (text.any { it == ' ' || it == '\\' }) return null
            val scheme: String
            val afterScheme: String
            val separator = text.indexOf("://")
            if (separator >= 0) {
                scheme = text.substring(0, separator).lowercase()
                afterScheme = text.substring(separator + 3)
            } else {
                // `javascript:alert(1)`, `mailto:x`, `file:/x`: a scheme that is not `host:port`.
                val colon = text.indexOf(':')
                if (colon >= 0 && !text.startsWith("[") && !text.substring(colon + 1).takeWhile { it != '/' }.all { it in '0'..'9' }) return null
                scheme = defaultScheme ?: return null
                afterScheme = text
            }
            if (scheme != "http" && scheme != "https") return null
            val authorityEnd = afterScheme.indexOfAny(charArrayOf('/', '?', '#')).let { if (it < 0) afterScheme.length else it }
            val authority = afterScheme.substring(0, authorityEnd)
            if ('@' in authority) return null
            val (host, port) = hostAndPort(authority) ?: return null
            val rest = afterScheme.substring(authorityEnd).trimEnd('/')
            if (!path(rest)) return null
            return WebAddress(scheme, host.lowercase(), port, rest)
        }

        /** [url] when it is a link that may be opened in a browser, or null. */
        fun link(url: String?): String? = parse(url, defaultScheme = null, max = MAX_LINK)?.toString()

        /**
         * A reference a server sent for one of its own resources (a stream's path, an image's): a path on that server, which is
         * appended to the address in use and never replaces it. Null for a reference that names another place (a scheme, `//host`,
         * a backslash), climbs out with `..` (even encoded), or has a control character; one leading `/` is dropped.
         */
        fun serverPath(reference: String?, max: Int = Intake.MAX_TEXT): String? {
            val whole = Intake.text(reference, max) ?: return null
            if (whole.startsWith("//")) return null
            val text = whole.trimStart('/')
            if (text.isEmpty() || '\\' in text || ' ' in text) return null
            val path = text.substringBefore('?').substringBefore('#')
            if (':' in path || path.startsWith("/")) return null
            val segments = path.split('/').map { OpenRequests.decode(it) }
            if (segments.any { it == ".." || it == "." || '/' in it || '\\' in it || '\u0000' in it }) return null
            return text
        }

        private fun hostAndPort(authority: String): Pair<String, Int?>? {
            val ipv6 = authority.startsWith("[")
            val hostEnd = if (ipv6) authority.indexOf(']') + 1 else authority.indexOf(':').let { if (it < 0) authority.length else it }
            if (hostEnd <= 0) return null
            val host = authority.substring(0, hostEnd)
            if (!Intake.isHost(host)) return null
            val tail = authority.substring(hostEnd)
            if (tail.isEmpty()) return host to null
            if (!tail.startsWith(":") || tail.length !in 2..6 || !tail.drop(1).all { it in '0'..'9' }) return null
            val port = tail.drop(1).toInt()
            return if (port in 1..65535) host to port else null
        }

        /** A path, query and fragment of letters, digits and the marks of an address, or `%` followed by two hex digits. */
        private fun path(rest: String): Boolean {
            var index = 0
            while (index < rest.length) {
                val c = rest[index]
                when {
                    c == '%' -> if (index + 2 < rest.length && rest[index + 1].isHexDigit() && rest[index + 2].isHexDigit()) index += 2 else return false
                    c.isAsciiLetterOrDigit() || c in "-._~:/?#[]@!$&'()*+,;=" -> Unit
                    // Names are typed as they read: letters of any language, and a space is `%20` where it matters.
                    c.code > 0x7F -> Unit
                    else -> return false
                }
                index++
            }
            return true
        }
    }
}
