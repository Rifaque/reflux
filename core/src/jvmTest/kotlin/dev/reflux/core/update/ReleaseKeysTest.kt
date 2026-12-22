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
