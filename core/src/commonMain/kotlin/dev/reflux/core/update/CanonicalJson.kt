package dev.reflux.core.update

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * The one text form of the release information that is signed (SEC-03): UTF-8, no insignificant space, object keys in
 * ascending order, whole numbers only, strings escaped by the shortest rule (`\"`, `\\`, `\b \f \n \r \t`, other control
 * characters as lowercase `\u00xx`, everything else as it is). `tools/release/release_feed.py` writes the same form, and the
 * check refuses a file that is not in it, which also refuses repeated keys and any ambiguity between two readers.
 */
object CanonicalJson {
    /** Parses [text], or null when it is not JSON. */
    fun parse(text: String): JsonElement? = runCatching { Json.parseToJsonElement(text) }.getOrNull()

    /** [element] in canonical form; null when it holds a number that is not a whole one. */
    fun write(element: JsonElement): String? = StringBuilder().takeIf { it.put(element) }?.toString()

    private fun StringBuilder.put(element: JsonElement): Boolean {
        when (element) {
            is JsonNull -> append("null")
            is JsonPrimitive -> when {
                element.isString -> quote(element.content)
                element.content == "true" || element.content == "false" -> append(element.content)
                WHOLE.matches(element.content) -> append(element.content)
                else -> return false
            }
            is JsonArray -> {
                append('[')
                element.forEachIndexed { i, item ->
                    if (i > 0) append(',')
                    if (!put(item)) return false
                }
                append(']')
            }
            is JsonObject -> {
                append('{')
                element.keys.sorted().forEachIndexed { i, key ->
                    if (i > 0) append(',')
                    quote(key); append(':')
                    if (!put(element.getValue(key))) return false
                }
                append('}')
            }
        }
        return true
    }

    private fun StringBuilder.quote(text: String) {
        append('"')
        for (c in text) when {
            c == '"' -> append("\\\"")
            c == '\\' -> append("\\\\")
            c == '\b' -> append("\\b")
            c == '\u000c' -> append("\\f")
            c == '\n' -> append("\\n")
            c == '\r' -> append("\\r")
            c == '\t' -> append("\\t")
            c < ' ' -> append("\\u").append(c.code.toString(16).padStart(4, '0'))
            else -> append(c)
        }
        append('"')
    }

    private val WHOLE = Regex("-?(0|[1-9][0-9]*)")
}
