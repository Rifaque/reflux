package dev.reflux.core.update

import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** A signing key made inside a test and thrown away with it: no real key exists in this repository (D-85, D-37). */
class TestKey {
    private val pair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair()

    /** The raw 32 bytes, the end of the X.509 form. */
    val publicKey: ByteArray = pair.public.encoded.takeLast(32).toByteArray()

    fun sign(message: ByteArray): ByteArray = Signature.getInstance("Ed25519").run { initSign(pair.private); update(message); sign() }

    fun signatureFile(message: ByteArray, id: String = TrustedKeys.idOf(publicKey)): ByteArray =
        "ed25519 $id ${Base64.getEncoder().encodeToString(sign(message))}\n".encodeToByteArray()
}

object TestFeeds {
    const val NOW = "2026-12-20T10:00:00Z"
    const val HASH = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"

    fun file(kind: String, platform: String = "windows", name: String = "reflux-$kind", sha: String = HASH): JsonObject = obj(
        "platform" to str(platform), "arch" to str("x64"), "kind" to str(kind), "name" to str(name),
        "url" to str("https://example.test/releases/$name"), "size" to num(1000), "sha256" to str(sha),
    )

    fun release(
        version: String,
        channel: String? = null,
        security: String? = null,
        files: List<JsonObject> = listOf(file("setup", name = "reflux-$version-setup.exe"), file("zip", name = "reflux-$version.zip"), file("deb", "linux", "reflux_$version.deb")),
        notes: String = "Notes for $version.",
        libraryFormat: Int? = null,
    ): JsonObject {
        val parsed = ReleaseVersion.parse(version)!!
        val own = channel ?: ReleaseChannel.ofVersion(parsed)!!.key
        return JsonObject(buildMap {
            put("version", str(version)); put("channel", str(own)); put("publishedAt", str("2026-12-01T00:00:00Z"))
            put("urgency", str(if (security == null) "normal" else "security"))
            if (security != null) put("securitySummary", str(security))
            if (libraryFormat != null) put("libraryFormat", num(libraryFormat))
            put("notes", str(notes)); put("notesUrl", str("https://example.test/releases/$version"))
            put("files", JsonArray(files))
        })
    }

    fun feed(vararg releases: JsonObject, generatedAt: String = "2026-12-19T00:00:00Z", validUntil: String? = "2027-03-01T00:00:00Z", schema: Int = 1): JsonObject =
        JsonObject(buildMap {
            put("schema", num(schema)); put("generatedAt", str(generatedAt))
            if (validUntil != null) put("validUntil", str(validUntil))
            put("releases", JsonArray(releases.toList()))
        })

    fun bytes(feed: JsonElement): ByteArray = CanonicalJson.write(feed)!!.encodeToByteArray()

    fun obj(vararg pairs: Pair<String, JsonElement>) = JsonObject(mapOf(*pairs))
    fun str(s: String): JsonElement = JsonPrimitive(s)
    fun num(n: Int): JsonElement = JsonPrimitive(n)
}
