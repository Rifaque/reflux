package dev.reflux.core.update

import dev.reflux.core.profile.Sha256

/** Checks one Ed25519 signature; the JVM's own is [Ed25519Verifier]. Tests may stand a plain one in. */
fun interface SignatureCheck {
    fun verifies(publicKey: ByteArray, message: ByteArray, signature: ByteArray): Boolean
}

/**
 * The keys Reflux trusts for release information (SEC-03, D-37): the current one and a second, kept for a change of key. A
 * file is believed when any of them signed it, so losing one never ends updates and a change of key needs no new build
 * until the first is retired. Keys are raw 32-byte Ed25519 public keys.
 */
class TrustedKeys(val keys: List<ByteArray>) {
    init {
        require(keys.all { it.size == 32 }) { "An Ed25519 public key is 32 bytes" }
    }

    companion object {
        /** A short name for a key, in the signature file, so the right one is tried first: the first 8 hex digits of its SHA-256. */
        fun idOf(key: ByteArray): String = Sha256.digest(key).take(4).joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
    }
}

/** What reading release information gave: the information, or why it was not believed. */
sealed interface FeedResult {
    data class Believed(val feed: ReleaseFeed) : FeedResult
    data class Refused(val why: FeedRefusal) : FeedResult
}

/**
 * Believes release information only when it is whole and signed (SEC-03, AC-UPD-01-1, AC-SEC-03-1). In this order, and each
 * step before the next reads anything: the signature over the file's own bytes; that the bytes are the canonical form; the
 * schema; that it is not older than the last one accepted ([lastGeneratedAt]) nor expired ([nowIso]); that every release's
 * channel is the one its version has.
 */
class FeedVerifier(private val trusted: TrustedKeys, private val check: SignatureCheck) {
    fun verify(bytes: ByteArray, signatureFile: ByteArray?, nowIso: String, lastGeneratedAt: String?): FeedResult {
        signatureFile ?: return refused(FeedRefusal.NO_SIGNATURE)
        val signature = parseSignatureFile(signatureFile.decodeToString()) ?: return refused(FeedRefusal.BAD_SIGNATURE_FILE)
        val ordered = trusted.keys.sortedBy { if (TrustedKeys.idOf(it) == signature.first) 0 else 1 }
        if (ordered.none { check.verifies(it, bytes, signature.second) }) return refused(FeedRefusal.SIGNATURE_DOES_NOT_MATCH)
        val text = runCatching { bytes.decodeToString(throwOnInvalidSequence = true) }.getOrNull() ?: return refused(FeedRefusal.MALFORMED)
        val root = CanonicalJson.parse(text) ?: return refused(FeedRefusal.MALFORMED)
        if (CanonicalJson.write(root) != text) return refused(FeedRefusal.NOT_CANONICAL)
        val schema = (root as? kotlinx.serialization.json.JsonObject)?.get("schema")?.toString()?.toIntOrNull()
        if (schema != null && schema > ReleaseFeed.SCHEMA) return refused(FeedRefusal.UNSUPPORTED_SCHEMA)
        val feed = ReleaseFeedReader.read(root) ?: return refused(FeedRefusal.MALFORMED)
        if (lastGeneratedAt != null && feed.generatedAt < lastGeneratedAt) return refused(FeedRefusal.OLDER_THAN_SEEN)
        if (feed.validUntil != null && feed.validUntil < nowIso) return refused(FeedRefusal.EXPIRED)
        if (feed.releases.any { ReleaseChannel.ofVersion(it.version) != it.channel }) return refused(FeedRefusal.INCONSISTENT)
        if (feed.releases.map { it.version }.toSet().size != feed.releases.size) return refused(FeedRefusal.INCONSISTENT)
        return FeedResult.Believed(feed)
    }

    private fun refused(why: FeedRefusal): FeedResult = FeedResult.Refused(why)

    companion object {
        /** `ed25519 <key id> <base64 of the 64-byte signature>`, one line. Returns the id and the signature. */
        fun parseSignatureFile(text: String): Pair<String, ByteArray>? {
            val parts = text.trim().split(' ', '\t').filter { it.isNotEmpty() }
            if (parts.size != 3 || parts[0] != "ed25519" || !Regex("[0-9a-f]{8}").matches(parts[1])) return null
            val signature = runCatching { kotlin.io.encoding.Base64.decode(parts[2]) }.getOrNull()?.takeIf { it.size == 64 } ?: return null
            return parts[1] to signature
        }
    }
}
