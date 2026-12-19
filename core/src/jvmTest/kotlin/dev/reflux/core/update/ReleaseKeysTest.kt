package dev.reflux.core.update

import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The built-in keys: placeholders trust nothing, and a made key is read as the release will write it. */
class ReleaseKeysTest {
    @Test
    fun thePlaceholdersTrustNothing() {
        assertTrue(ReleaseKeys.trusted().keys.isEmpty())
        val key = TestKey()
        val bytes = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("1.0.0")))
        val result = FeedVerifier(ReleaseKeys.trusted(), Ed25519Verifier).verify(bytes, key.signatureFile(bytes), TestFeeds.NOW, null)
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
