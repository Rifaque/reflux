package dev.reflux.core.update

import java.math.BigInteger
import kotlin.io.encoding.Base64
import kotlin.system.exitProcess

/**
 * The signing gate (SEC-03, D-37): what is wrong with the pair of update keys a release would carry. Run by
 * `:core:verifyReleaseKeys`. No message repeats a value, since a value pasted by mistake may be a private key.
 * `tools/release/check_update_keys.py` applies the same rules before the keys are put into [ReleaseKeys].
 */
object ReleaseKeysCheck {
    /** Problems in words; empty when a release may be packaged. [allowPlaceholders] lets a rehearsal pass with both unset. */
    fun problems(current: String, next: String, allowPlaceholders: Boolean): List<String> {
        val unset = listOf(current, next).count { it == ReleaseKeys.PLACEHOLDER }
        if (unset == 2) {
            return if (allowPlaceholders) emptyList()
            else listOf("CURRENT and NEXT are still the placeholders: no public update key has been put in ReleaseKeys.kt.")
        }
        val found = mutableListOf<String>()
        if (unset == 1) found += "One of CURRENT and NEXT is a key and the other is still the placeholder; a release needs both."
        for ((name, value) in listOf("CURRENT" to current, "NEXT" to next)) {
            if (value != ReleaseKeys.PLACEHOLDER) problemWith(value)?.let { found += "$name $it" }
        }
        if (unset == 0 && current == next) found += "CURRENT and NEXT are the same key; the second must be another one."
        return found
    }

    private fun problemWith(text: String): String? {
        if ("PRIVATE" in text || "BEGIN" in text) return "holds PEM text. $PUBLIC_ONLY"
        val bytes = runCatching { Base64.decode(text) }.getOrNull() ?: return "is not base64."
        val hex = bytes.joinToString("") { "%02x".format(it) }
        return when {
            hex.startsWith(PKCS8_HEAD) -> "is a PRIVATE key. $PUBLIC_ONLY"
            hex.startsWith(SPKI_HEAD) -> "is the whole PEM body of a public key; put only its last 32 bytes, as check_update_keys.py prints them."
            bytes.size != 32 -> "is ${bytes.size} bytes; an Ed25519 public key is 32."
            hex in TEST_VECTORS -> "is a published test key (RFC 8032): its private half is known to everyone."
            !isUsablePoint(bytes) -> "is not a usable Ed25519 public key."
            else -> null
        }
    }

    private val P = BigInteger.ONE.shiftLeft(255) - BigInteger.valueOf(19)
    private val D = (BigInteger.valueOf(-121665) * BigInteger.valueOf(121666).modInverse(P)).mod(P)
    private val TWO = BigInteger.valueOf(2)

    /** Whether the 32 bytes name a point of the curve (RFC 8032, 5.1.3) that is not one of the eight of small order. */
    private fun isUsablePoint(encoded: ByteArray): Boolean {
        val number = BigInteger(1, encoded.reversedArray())
        var y = number.clearBit(255)
        if (y >= P) return false
        val x2 = ((y * y - BigInteger.ONE) * (D * y * y + BigInteger.ONE).modInverse(P)).mod(P)
        var x = x2.modPow((P + BigInteger.valueOf(3)).shiftRight(3), P)
        if ((x * x - x2).mod(P).signum() != 0) x = (x * TWO.modPow((P - BigInteger.ONE).shiftRight(2), P)).mod(P)
        if ((x * x - x2).mod(P).signum() != 0) return false
        // Three doublings reach the neutral point (0, 1) only from a point of order 1, 2, 4 or 8. The sign of x cannot matter.
        repeat(3) {
            val xx = x * x
            val yy = y * y
            val doubled = (TWO * x * y * (yy - xx).mod(P).modInverse(P)).mod(P)
            y = ((yy + xx) * (TWO - yy + xx).mod(P).modInverse(P)).mod(P)
            x = doubled
        }
        return !(x.signum() == 0 && y == BigInteger.ONE)
    }

    private const val PKCS8_HEAD = "302e020100300506032b6570"
    private const val SPKI_HEAD = "302a300506032b6570"
    private const val PUBLIC_ONLY = "Only public keys belong here: take it out, treat that key as exposed, and make a new one."

    /** RFC 8032, 7.1: TEST 1, 2, 3, 1024 and SHA(abc). */
    private val TEST_VECTORS = setOf(
        "d75a980182b10ab7d54bfed3c964073a0ee172f3daa62325af021a68f707511a",
        "3d4017c3e843895a92b70aa74d1b7ebc9c982ccf2ec4968cc0cd55f12af4660c",
        "fc51cd8e6218a1a38da47ed00230f0580816ed13ba3303ac5deb911548908025",
        "278117fc144c72340f67d0f2316e8386ceffbf2b2428c9c51fef7c597f1d426e",
        "ec172b93ad5e563bf4932c70e1245034c35467ef2efd4d64ebf819683467e2bf",
    )

    @JvmStatic
    fun main(args: Array<String>) {
        val found = problems(ReleaseKeys.CURRENT, ReleaseKeys.NEXT, args.firstOrNull() == "true")
        if (found.isEmpty()) return
        System.err.println("This desktop release cannot be packaged: its update keys are not ready.")
        found.forEach { System.err.println("  - $it") }
        System.err.println("What to do: docs/release/UPDATES.md, \"What the developer does\".")
        System.err.println("A rehearsal that goes to no one passes -Preflux.allowPlaceholderUpdateKey=true while both are placeholders.")
        exitProcess(1)
    }
}
