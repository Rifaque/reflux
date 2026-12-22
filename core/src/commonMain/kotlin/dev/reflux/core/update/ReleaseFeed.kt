package dev.reflux.core.update

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull

/**
 * The release information (UPD-01): what versions exist, on which channel, what changed, which files they are, and whether one
 * is a security fix. A static `releases.json` on the website, signed by a key kept offline (docs/release/UPDATES.md); the
 * application reads it only through [FeedVerifier].
 */
data class ReleaseFeed(
    /** When it was made, `YYYY-MM-DDTHH:MM:SSZ`. An older one than one already accepted is refused. */
    val generatedAt: String,
    /** After this it is no longer believed, so a withheld file cannot freeze people on an old answer; null for none. */
    val validUntil: String?,
    val releases: List<FeedRelease>,
) {
    companion object {
        const val SCHEMA = 1
        const val SIGNATURE_FILE = "releases.json.sig"
        const val FILE = "releases.json"
    }
}

/** One published version in the release information. */
data class FeedRelease(
    val version: ReleaseVersion,
    val channel: ReleaseChannel,
    val publishedAt: String,
    /** The advisory: a security fix says so, with one paragraph (UPD-11). */
    val security: SecurityAdvisory?,
    /** The library format of this release, where known; a patch never changes it (UPD-08). */
    val libraryFormat: Int?,
    /** The changelog's section for this version, as plain text (UPD-10). */
    val notes: String,
    val notesUrl: String?,
    val files: List<ReleaseFile>,
)

/** A fix for a dangerous fault: one paragraph, in words people read. */
data class SecurityAdvisory(val summary: String)

/** A file of a release, named by the signed information: only such a file is ever downloaded or run (SEC-03). */
data class ReleaseFile(
    val platform: String,
    val arch: String,
    /**
     * `setup`, `zip`, `deb`, `rpm`, `pacman`, `tar.gz`, `appimage`, `flatpak`, as the published record names them. A kind
     * this build does not know is read and never chosen, so a later release may add one.
     */
    val kind: String,
    val name: String,
    val url: String,
    val size: Long,
    val sha256: String,
)

/** Why release information was not believed. Every one is silent to the viewer except in Settings' own words. */
enum class FeedRefusal(val reason: String) {
    NO_SIGNATURE("The release information came without a signature."),
    BAD_SIGNATURE_FILE("The signature file could not be read."),
    SIGNATURE_DOES_NOT_MATCH("The release information is not signed by a key Reflux trusts."),
    NOT_CANONICAL("The release information is not in the one form that is signed."),
    MALFORMED("The release information could not be read."),
    UNSUPPORTED_SCHEMA("The release information is from a newer kind than this Reflux reads."),
    OLDER_THAN_SEEN("The release information is older than what Reflux has already seen."),
    EXPIRED("The release information has expired."),
    INCONSISTENT("The release information contradicts itself."),
}

/** Reads the parsed, already verified and canonical release information; null for anything that is not exactly the schema. */
internal object ReleaseFeedReader {
    private val TIME = Regex("""\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z""")
    private val HEX = Regex("[0-9a-f]{64}")

    fun read(root: JsonElement): ReleaseFeed? {
        val feed = root as? JsonObject ?: return null
        if (feed.keys.any { it !in setOf("schema", "generatedAt", "validUntil", "releases") }) return null
        if (feed.int("schema") != ReleaseFeed.SCHEMA) return null
        val generated = feed.time("generatedAt") ?: return null
        val until = feed["validUntil"]?.let { (it as? JsonPrimitive)?.contentOrNull?.takeIf(TIME::matches) ?: return null }
        val releases = (feed["releases"] as? JsonArray)?.map { release(it) ?: return null } ?: return null
        return ReleaseFeed(generated, until, releases)
    }

    private fun release(element: JsonElement): FeedRelease? {
        val o = element as? JsonObject ?: return null
        val version = o.text("version")?.let(ReleaseVersion::parse) ?: return null
        val channel = ReleaseChannel.of(o.text("channel")) ?: return null
        val security = when (o.text("urgency")) {
            "normal" -> null
            "security" -> SecurityAdvisory(o.text("securitySummary")?.takeIf { it.isNotBlank() } ?: return null)
            else -> return null
        }
        val files = (o["files"] as? JsonArray)?.map { file(it) ?: return null } ?: return null
        return FeedRelease(
            version, channel, o.time("publishedAt") ?: return null, security,
            o["libraryFormat"]?.let { (it as? JsonPrimitive)?.intOrNull ?: return null },
            o.text("notes") ?: return null, o["notesUrl"]?.let { (it as? JsonPrimitive)?.contentOrNull?.takeIf { u -> u.startsWith("https://") } ?: return null },
            files,
        )
    }

    private fun file(element: JsonElement): ReleaseFile? {
        val o = element as? JsonObject ?: return null
        val url = o.text("url")?.takeIf { it.startsWith("https://") } ?: return null
        val name = o.text("name")?.takeIf { it.isNotEmpty() && '/' !in it && '\\' !in it && ".." !in it } ?: return null
        val sha = o.text("sha256")?.takeIf(HEX::matches) ?: return null
        val size = (o["size"] as? JsonPrimitive)?.longOrNull?.takeIf { it > 0 } ?: return null
        return ReleaseFile(o.text("platform") ?: return null, o.text("arch") ?: return null, o.text("kind") ?: return null, name, url, size, sha)
    }

    private fun JsonObject.text(key: String): String? = (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content
    private fun JsonObject.int(key: String): Int? = (this[key] as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull
    private fun JsonObject.time(key: String): String? = text(key)?.takeIf(TIME::matches)
}
