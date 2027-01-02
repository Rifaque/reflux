package dev.reflux.core.update

import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The built-in keys: the two of a release, believing nobody else; placeholders trust nothing. */
class ReleaseKeysTest {
    @Test
    fun theBuiltInPairIsReadyForAReleaseAndBelievesNoOtherKey() {
        assertEquals(2, ReleaseKeys.trusted().keys.size)
        assertEquals(emptyList(), ReleaseKeysCheck.problems(ReleaseKeys.CURRENT, ReleaseKeys.NEXT, allowPlaceholders = false))
        val stranger = TestKey()
        val bytes = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("1.0.0")))
        assertIs<FeedResult.Refused>(FeedVerifier(ReleaseKeys.trusted(), Ed25519Verifier).verify(bytes, stranger.signatureFile(bytes), TestFeeds.NOW, null))
    }

    /**
     * What the developer's own two private halves signed when they were made (`release_feed.py make`, NAME.proof; public): each
     * built-in key is the other half of a key that exists and signs, and the first is the one releases are signed with.
     */
    @Test
    fun eachBuiltInKeyIsTheOtherHalfOfOneThatSigns() {
        val text = "Reflux: this text shows that an update key works. It is not a list of releases.\n".encodeToByteArray()
        val first = "ed25519 db50dd54 9XPktEV9/WEJqlQXK8nkR4XL+ijpVHvHtSLFpVB+xVTHsfxj4q6CWnq+x3H2gnNNkC4v8NkroE//fpBjzrBsDg=="
        val second = "ed25519 d9d2c016 +QIjxmCr60loOsqYSWWirwUgjXyLcECNTO6cJ7pmwLi89uO/f2nlddC/3rSRIOYtzP1reV2xrw3CznDYPTldBA=="
        val keys = listOf(ReleaseKeys.CURRENT, ReleaseKeys.NEXT).map { ReleaseKeys.decode(it)!! }
        listOf(first, second).forEachIndexed { i, line ->
            val (id, signature) = FeedVerifier.parseSignatureFile(line)!!
            assertEquals(TrustedKeys.idOf(keys[i]), id)
            assertTrue(Ed25519Verifier.verifies(keys[i], text, signature))
            assertTrue(!Ed25519Verifier.verifies(keys[1 - i], text, signature), "a signature holds for its own key only")
            assertTrue(!Ed25519Verifier.verifies(keys[i], text + 0x20, signature), "and for its own text only")
            // Signed and trusted, the text still is no list of releases.
            val read = FeedVerifier(ReleaseKeys.trusted(), Ed25519Verifier).verify(text, line.encodeToByteArray(), TestFeeds.NOW, null)
            assertEquals(FeedRefusal.MALFORMED, assertIs<FeedResult.Refused>(read).why)
        }
    }

    /** The pair of 2026-12-22, whose passphrases were lost, is not trusted any more (docs/release/UPDATES.md). */
    @Test
    fun theLostKeysAreGone() {
        assertEquals(listOf("db50dd54", "d9d2c016"), ReleaseKeys.trusted().keys.map { TrustedKeys.idOf(it) })
    }

    @Test
    fun thePlaceholdersTrustNothing() {
        val placeholders = ReleaseKeys.trusted(ReleaseKeys.PLACEHOLDER, ReleaseKeys.PLACEHOLDER)
        assertTrue(placeholders.keys.isEmpty())
        val key = TestKey()
        val bytes = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("1.0.0")))
        val result = FeedVerifier(placeholders, Ed25519Verifier).verify(bytes, key.signatureFile(bytes), TestFeeds.NOW, null)
        assertEquals(FeedRefusal.SIGNATURE_DOES_NOT_MATCH, (result as FeedResult.Refused).why)
    }

    @Test
    fun aKeyIsTheBase64OfItsRaw32Bytes() {
        val first = TestKey()
        val second = TestKey()
        val encode = { k: TestKey -> Base64.getEncoder().encodeToString(k.publicKey) }
        val trusted = ReleaseKeys.trusted(encode(first), encode(second), ReleaseKeys.PLACEHOLDER, "not base64!!")
        assertEquals(2, trusted.keys.size)
        val bytes = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("1.0.0")))
        assertIs<FeedResult.Believed>(FeedVerifier(trusted, Ed25519Verifier).verify(bytes, second.signatureFile(bytes), TestFeeds.NOW, null))
        assertNull(ReleaseKeys.decode(Base64.getEncoder().encodeToString(ByteArray(31))))
    }
}
