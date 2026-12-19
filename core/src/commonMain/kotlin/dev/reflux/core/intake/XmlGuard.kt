package dev.reflux.core.intake

/**
 * The limits an XML document from outside is read under (SEC-04): a server's listing, and later a device's description. It
 * is looked at once, before any parser is given it, in one pass over the bytes and with nothing built, so that what is
 * refused costs nothing: a size, a depth, a count of elements and attributes, and no document type or entity at all (no
 * external entity, no entity that grows, whatever the parser would do with it).
 */
object XmlGuard {
    /** What a document may be: all of these are bounds, none is a target. */
    data class Limits(val bytes: Int = 8 * 1024 * 1024, val depth: Int = 48, val elements: Int = 200_000, val attributes: Int = 64)

    /** Why a document is refused; null from [check] where it is not. */
    enum class Refusal(val reason: String) {
        TOO_LARGE("is larger than allowed"),
        TOO_DEEP("is nested deeper than allowed"),
        TOO_MANY_ELEMENTS("has more elements than allowed"),
        TOO_MANY_ATTRIBUTES("has an element with more attributes than allowed"),
        DECLARES_TYPE("declares a document type or an entity"),
        NOT_UTF8("is not in UTF-8"),
        BROKEN("is not well formed"),
    }

    /** Null where [xml] may be given to a parser; otherwise why not. */
    fun check(xml: ByteArray, limits: Limits = Limits()): Refusal? {
        if (xml.size > limits.bytes) return Refusal.TOO_LARGE
        if (xml.size >= 2 && (xml[0] == 0xFE.toByte() && xml[1] == 0xFF.toByte() || xml[0] == 0xFF.toByte() && xml[1] == 0xFE.toByte())) return Refusal.NOT_UTF8
        if (xml.size >= 4 && xml.take(4).any { it == 0.toByte() }) return Refusal.NOT_UTF8
        val scan = Scan(xml, limits)
        return scan.run()
    }

    private class Scan(private val xml: ByteArray, private val limits: Limits) {
        private var at = 0
        private var depth = 0
        private var elements = 0

        fun run(): Refusal? {
            while (at < xml.size) {
                if (xml[at] != LT) { at++; continue }
                val refusal = markup()
                if (refusal != null) return refusal
            }
            return if (depth == 0) null else Refusal.BROKEN
        }

        private fun starts(text: String) = at + text.length <= xml.size && text.indices.all { xml[at + it].toInt().toChar() == text[it] }

        private fun skipPast(end: String): Boolean {
            while (at < xml.size) {
                if (starts(end)) { at += end.length; return true }
                at++
            }
            return false
        }

        private fun markup(): Refusal? {
            when {
                starts("<!--") -> { at += 4; if (!skipPast("-->")) return Refusal.BROKEN }
                starts("<![CDATA[") -> { at += 9; if (!skipPast("]]>")) return Refusal.BROKEN }
                starts("<?") -> { at += 2; if (!skipPast("?>")) return Refusal.BROKEN }
                starts("<!") -> return Refusal.DECLARES_TYPE
                starts("</") -> {
                    depth--
                    if (depth < 0) return Refusal.BROKEN
                    at += 2
                    if (!skipPast(">")) return Refusal.BROKEN
                }
                else -> return startTag()
            }
            return null
        }

        private fun startTag(): Refusal? {
            at++
            if (++elements > limits.elements) return Refusal.TOO_MANY_ELEMENTS
            var attributes = 0
            var quote = 0.toByte()
            while (at < xml.size) {
                val b = xml[at]
                when {
                    quote != 0.toByte() -> if (b == quote) quote = 0
                    b == '"'.code.toByte() || b == '\''.code.toByte() -> quote = b
                    b == '='.code.toByte() -> { attributes++; if (attributes > limits.attributes) return Refusal.TOO_MANY_ATTRIBUTES }
                    b == LT -> return Refusal.BROKEN
                    b == GT -> {
                        val selfClosing = xml[at - 1] == '/'.code.toByte()
                        at++
                        if (!selfClosing && ++depth > limits.depth) return Refusal.TOO_DEEP
                        if (selfClosing && depth + 1 > limits.depth) return Refusal.TOO_DEEP
                        return null
                    }
                }
                at++
            }
            return Refusal.BROKEN
        }

        private companion object {
            val LT = '<'.code.toByte()
            val GT = '>'.code.toByte()
        }
    }
}
