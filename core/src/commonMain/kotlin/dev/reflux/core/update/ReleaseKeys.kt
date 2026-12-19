package dev.reflux.core.update

import kotlin.io.encoding.Base64

/**
 * The public keys release information is checked against (SEC-03, D-37): the current one and a second, for a change of key.
 *
 * **No real key is in this repository.** Both constants are placeholders, and while they are, [trusted] is empty and nothing is
 * ever believed: update checks then fail safe, with "not signed by a key Reflux trusts". A release replaces them with the
 * base64 of the two raw 32-byte Ed25519 public keys (docs/release/UPDATES.md, "Making the keys"); the build task
 * `verifyReleaseKeys` fails a packaged release while the marker below is still in this file. The private keys are never in the
 * repository or in CI.
 */
object ReleaseKeys {
    /** What a constant says while it is not a key. The release check looks for this text in this file. */
    const val PLACEHOLDER = "PLACEHOLDER-NOT-A-KEY-REPLACE-AT-RELEASE"

    /** The key releases are signed with now. */
    const val CURRENT = PLACEHOLDER

    /** The key that takes over when the current one is retired or lost; kept offline apart from it. */
    const val NEXT = PLACEHOLDER

    /** Where the release information is, on the website; the signature is beside it (docs/release/UPDATES.md). Not published yet. */
    const val FEED_BASE_URL = "https://reflux.rsxdevelops.dev/releases"

    fun trusted(vararg encoded: String = arrayOf(CURRENT, NEXT)): TrustedKeys =
        TrustedKeys(encoded.mapNotNull { decode(it) }.distinctBy { TrustedKeys.idOf(it) })

    /** A key, or null for a placeholder or anything that is not 32 bytes of base64. */
    fun decode(text: String): ByteArray? = text.takeIf { it != PLACEHOLDER }?.let { runCatching { Base64.decode(it) }.getOrNull() }?.takeIf { it.size == 32 }
}
