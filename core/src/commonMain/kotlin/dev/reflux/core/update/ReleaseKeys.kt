package dev.reflux.core.update

import kotlin.io.encoding.Base64

/**
 * The public keys release information is checked against (SEC-03, D-37): the current one and a second, for a change of key.
 *
 * Each is the base64 of a raw 32-byte Ed25519 public key; the developer made the pair on 2026-12-22 and holds the private halves,
 * which are never in the repository or in CI (docs/release/UPDATES.md). A build with [PLACEHOLDER] in their place trusts nothing
 * and says it cannot check; the build task `verifyReleaseKeys` lets no release be packaged like that.
 */
object ReleaseKeys {
    /** What a constant says while it is not a key. */
    const val PLACEHOLDER = "PLACEHOLDER-NOT-A-KEY-REPLACE-AT-RELEASE"

    /** The key releases are signed with now. */
    const val CURRENT = "XedB5lUCyeMP3aB1UJkXoUWlOXUbhK+xUNhi0gpHx2Y="

    /** The key that takes over when the current one is retired or lost; kept offline apart from it. */
    const val NEXT = "s5s2uXTTD4qEEbVOjzvPtwA0gesnLuQI8K/2bGGirXA="

    /** Where the release information is, on the website; the signature is beside it (docs/release/UPDATES.md). Not published yet. */
    const val FEED_BASE_URL = "https://reflux.rsxdevelops.dev/releases"

    fun trusted(vararg encoded: String = arrayOf(CURRENT, NEXT)): TrustedKeys =
        TrustedKeys(encoded.mapNotNull { decode(it) }.distinctBy { TrustedKeys.idOf(it) })

    /** A key, or null for a placeholder or anything that is not 32 bytes of base64. */
    fun decode(text: String): ByteArray? = text.takeIf { it != PLACEHOLDER }?.let { runCatching { Base64.decode(it) }.getOrNull() }?.takeIf { it.size == 32 }
}
