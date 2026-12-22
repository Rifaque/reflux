package dev.reflux.core.update

import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The signing gate: every wrong pair is refused in words that never repeat the value. Keys are made here or are public vectors. */
class ReleaseKeysCheckTest {
    private val placeholder = ReleaseKeys.PLACEHOLDER
    private fun encode(bytes: ByteArray) = Base64.getEncoder().encodeToString(bytes)
    private fun hex(text: String) = ByteArray(text.length / 2) { text.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    private val good = encode(TestKey().publicKey)
    private val other = encode(TestKey().publicKey)

    private fun refused(value: String, words: String) {
        for ((current, next) in listOf(value to other, other to value)) {
            val found = ReleaseKeysCheck.problems(current, next, allowPlaceholders = true)
            assertTrue(found.size == 1 && words in found.single(), "$words: $found")
            assertTrue(value.isEmpty() || value !in found.single(), "the value is never repeated")
        }
    }

    @Test
    fun twoDifferentKeysPass() {
        // Many, so that the point arithmetic is seen to accept both signs of x.
        repeat(64) { assertEquals(emptyList(), ReleaseKeysCheck.problems(encode(TestKey().publicKey), good, false)) }
    }

    @Test
    fun thePlaceholdersPassOnlyARehearsalAndOnlyTogether() {
        assertTrue("placeholders" in ReleaseKeysCheck.problems(placeholder, placeholder, false).single())
        assertEquals(emptyList(), ReleaseKeysCheck.problems(placeholder, placeholder, true))
        for (allowed in listOf(false, true)) {
            assertTrue("needs both" in ReleaseKeysCheck.problems(good, placeholder, allowed).single())
            assertTrue("needs both" in ReleaseKeysCheck.problems(placeholder, good, allowed).single())
        }
    }

    @Test
    fun theSameKeyTwiceIsRefused() {
        assertTrue("same key" in ReleaseKeysCheck.problems(good, good, false).single())
    }

    @Test
    fun aValueThatIsNotAPublicKeyIsRefused() {
        refused("not base64!!", "not base64")
        refused(" $good", "not base64")
        refused(encode(ByteArray(31) { 7 }), "31 bytes")
        refused(encode(ByteArray(64) { 7 }), "64 bytes")
        refused("", "0 bytes")
        // y = 2 names no point of the curve.
        refused(encode(ByteArray(32).also { it[0] = 2 }), "not a usable")
        refused(encode(ByteArray(32) { -1 }), "not a usable")
    }

    @Test
    fun pointsOfSmallOrderAreRefused() {
        listOf(
            "0000000000000000000000000000000000000000000000000000000000000000",
            "0100000000000000000000000000000000000000000000000000000000000000",
            "ecffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff7f",
            "26e8958fc2b227b045c3f489f2ef98f0d5dfac05d3c63339b13802886d53fc05",
            "c7176a703d4dd84fba3c0b760d10670f2a2053fa2c39ccc64ec7fd7792ac037a",
        ).forEach { refused(encode(hex(it)), "not a usable") }
    }

    @Test
    fun aPrivateKeyOrPemPastedByMistakeIsRefused() {
        val pair = java.security.KeyPairGenerator.getInstance("Ed25519").generateKeyPair() // made here, gone with the test
        refused(encode(pair.private.encoded), "PRIVATE key")
        refused("-----BEGIN PRIVATE KEY-----", "PEM text")
        refused("-----BEGIN PUBLIC KEY-----", "PEM text")
        refused(encode(pair.public.encoded), "last 32 bytes")
    }

    @Test
    fun thePublishedTestKeysAreRefused() {
        listOf(
            "d75a980182b10ab7d54bfed3c964073a0ee172f3daa62325af021a68f707511a",
            "3d4017c3e843895a92b70aa74d1b7ebc9c982ccf2ec4968cc0cd55f12af4660c",
            "fc51cd8e6218a1a38da47ed00230f0580816ed13ba3303ac5deb911548908025",
            "278117fc144c72340f67d0f2316e8386ceffbf2b2428c9c51fef7c597f1d426e",
            "ec172b93ad5e563bf4932c70e1245034c35467ef2efd4d64ebf819683467e2bf",
        ).forEach { refused(encode(hex(it)), "published test key") }
    }
}
