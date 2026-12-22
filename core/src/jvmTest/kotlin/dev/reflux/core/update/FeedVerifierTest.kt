package dev.reflux.core.update

import dev.reflux.core.update.TestFeeds.NOW
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** SEC-03 (AC-SEC-03-1, AC-SEC-03-2) and UPD-01 (AC-UPD-01-1): every refusal, one test each, with keys made here. */
class FeedVerifierTest {
    private val key = TestKey()
    private val next = TestKey()
    private val verifier = FeedVerifier(TrustedKeys(listOf(key.publicKey, next.publicKey)), Ed25519Verifier)
    private val feed = TestFeeds.feed(TestFeeds.release("0.9.0-beta.4"), TestFeeds.release("1.0.0"))
    private val bytes = TestFeeds.bytes(feed)

    private fun refusal(bytes: ByteArray, signature: ByteArray?, last: String? = null, now: String = NOW) =
        (verifier.verify(bytes, signature, now, last) as? FeedResult.Refused)?.why

    @Test
    fun aSignedFileIsBelieved() {
        val result = verifier.verify(bytes, key.signatureFile(bytes), NOW, null)
        assertIs<FeedResult.Believed>(result)
        assertEquals(listOf("0.9.0-beta.4", "1.0.0"), result.feed.releases.map { it.version.text })
        assertEquals("Notes for 1.0.0.", result.feed.releases[1].notes)
    }

    @Test
    fun aChangedFileIsRefused() {
        val signature = key.signatureFile(bytes)
        val changed = bytes.decodeToString().replace("1.0.0", "1.0.9").encodeToByteArray()
        assertEquals(FeedRefusal.SIGNATURE_DOES_NOT_MATCH, refusal(changed, signature))
        val flipped = bytes.copyOf().also { it[it.size / 2] = (it[it.size / 2].toInt() xor 1).toByte() }
        assertEquals(FeedRefusal.SIGNATURE_DOES_NOT_MATCH, refusal(flipped, signature))
    }

    @Test
    fun anUnsignedFileIsRefused() {
        assertEquals(FeedRefusal.NO_SIGNATURE, refusal(bytes, null))
    }

    @Test
    fun aSignatureFileThatIsNotOneIsRefused() {
        listOf("", "garbage", "ed25519 abcdef12 AAAA", "ed25519 zz 123", "rsa abcdef12 ${"A".repeat(88)}", "ed25519 abcdef12 ${"A".repeat(88)} extra")
            .forEach { assertEquals(FeedRefusal.BAD_SIGNATURE_FILE, refusal(bytes, it.encodeToByteArray()), it) }
    }

    @Test
    fun aWrongKeyIsRefused() {
        val stranger = TestKey()
        assertEquals(FeedRefusal.SIGNATURE_DOES_NOT_MATCH, refusal(bytes, stranger.signatureFile(bytes)))
        // Even carrying a trusted key's name.
        assertEquals(FeedRefusal.SIGNATURE_DOES_NOT_MATCH, refusal(bytes, stranger.signatureFile(bytes, TrustedKeys.idOf(key.publicKey))))
    }

    @Test
    fun anOlderFileIsRefused() {
        val older = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("0.9.0-beta.4"), generatedAt = "2026-12-01T00:00:00Z"))
        assertEquals(FeedRefusal.OLDER_THAN_SEEN, refusal(older, key.signatureFile(older), last = "2026-12-19T00:00:00Z"))
        // The same moment is not older: a second check on the same file works.
        assertIs<FeedResult.Believed>(verifier.verify(bytes, key.signatureFile(bytes), NOW, "2026-12-19T00:00:00Z"))
    }

    @Test
    fun anExpiredFileIsRefused() {
        assertEquals(FeedRefusal.EXPIRED, refusal(bytes, key.signatureFile(bytes), now = "2027-03-02T00:00:00Z"))
    }

    @Test
    fun aSignedFileThatIsNotJsonIsRefused() {
        val text = "this is signed but not json".encodeToByteArray()
        assertEquals(FeedRefusal.MALFORMED, refusal(text, key.signatureFile(text)))
        val bad = byteArrayOf(0x7b, 0xc3.toByte(), 0x28, 0x7d)
        assertEquals(FeedRefusal.MALFORMED, refusal(bad, key.signatureFile(bad)))
    }

    @Test
    fun aSignedFileInAnotherFormIsRefused() {
        val pretty = "{ \"schema\": 1 }".encodeToByteArray()
        assertEquals(FeedRefusal.NOT_CANONICAL, refusal(pretty, key.signatureFile(pretty)))
        val repeated = bytes.decodeToString().replaceFirst("{", "{\"schema\":1,").encodeToByteArray()
        assertEquals(FeedRefusal.NOT_CANONICAL, refusal(repeated, key.signatureFile(repeated)))
    }

    @Test
    fun aSignedFileOfTheWrongShapeIsRefused() {
        fun signed(feed: kotlinx.serialization.json.JsonObject) = TestFeeds.bytes(feed).let { it to key.signatureFile(it) }
        val noReleases = TestFeeds.obj("schema" to TestFeeds.num(1), "generatedAt" to TestFeeds.str("2026-12-19T00:00:00Z"))
        val badTime = TestFeeds.feed(TestFeeds.release("1.0.0"), generatedAt = "yesterday")
        val badVersion = TestFeeds.feed(TestFeeds.release("1.0.0").let { r -> kotlinx.serialization.json.JsonObject(r + ("version" to TestFeeds.str("one"))) })
        val plainHttp = TestFeeds.feed(TestFeeds.release("1.0.0", files = listOf(kotlinx.serialization.json.JsonObject(TestFeeds.file("setup") + ("url" to TestFeeds.str("http://example.test/x"))))))
        val shortHash = TestFeeds.feed(TestFeeds.release("1.0.0", files = listOf(TestFeeds.file("setup", sha = "abc"))))
        val pathName = TestFeeds.feed(TestFeeds.release("1.0.0", files = listOf(TestFeeds.file("setup", name = "..\\evil.exe"))))
        for (shape in listOf(noReleases, badTime, badVersion, plainHttp, shortHash, pathName)) {
            val (b, s) = signed(shape)
            assertEquals(FeedRefusal.MALFORMED, refusal(b, s), b.decodeToString().take(80))
        }
    }

    @Test
    fun aNewerSchemaIsRefusedAsSuch() {
        val newer = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("1.0.0"), schema = 2))
        assertEquals(FeedRefusal.UNSUPPORTED_SCHEMA, refusal(newer, key.signatureFile(newer)))
    }

    @Test
    fun aWrongChannelIsRefused() {
        val wrong = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("0.9.0-beta.4", channel = "stable")))
        assertEquals(FeedRefusal.INCONSISTENT, refusal(wrong, key.signatureFile(wrong)))
        val twice = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("1.0.0"), TestFeeds.release("1.0.0")))
        assertEquals(FeedRefusal.INCONSISTENT, refusal(twice, key.signatureFile(twice)))
    }

    @Test
    fun aChangeOfKeyWorksWithBothKeysBuiltIn() {
        // Release N is signed with the second key while the first is still trusted, then the first is retired (AC-SEC-03-2).
        val second = FeedVerifier(TrustedKeys(listOf(key.publicKey, next.publicKey)), Ed25519Verifier)
        assertIs<FeedResult.Believed>(second.verify(bytes, next.signatureFile(bytes), NOW, null))
        val retired = FeedVerifier(TrustedKeys(listOf(next.publicKey)), Ed25519Verifier)
        assertIs<FeedResult.Believed>(retired.verify(bytes, next.signatureFile(bytes), NOW, null))
        assertEquals(FeedRefusal.SIGNATURE_DOES_NOT_MATCH, (retired.verify(bytes, key.signatureFile(bytes), NOW, null) as FeedResult.Refused).why)
        // A wrong key id does not stop the right key from being found.
        assertIs<FeedResult.Believed>(verifier.verify(bytes, next.signatureFile(bytes, "00000000"), NOW, null))
    }

    @Test
    fun withNoTrustedKeyNothingIsBelieved() {
        val none = FeedVerifier(TrustedKeys(emptyList()), Ed25519Verifier)
        assertTrue(none.verify(bytes, key.signatureFile(bytes), NOW, null) is FeedResult.Refused)
    }

    @Test
    fun aCutOrGarbledSignatureLineIsRefused() {
        val line = key.signatureFile(bytes).decodeToString().trimEnd()
        // Every cut that loses part of the signature itself (the last characters are only base64 padding).
        for (length in 0..line.length - 4) {
            assertEquals(FeedRefusal.BAD_SIGNATURE_FILE, refusal(bytes, line.take(length).encodeToByteArray()), "cut to $length")
        }
        listOf("$line\n$line", "\uFEFF$line", line.replace("ed25519", "ED25519"), line.dropLast(10) + "!!!!!!!!!!")
            .forEach { assertEquals(FeedRefusal.BAD_SIGNATURE_FILE, refusal(bytes, it.encodeToByteArray()), it) }
        // A line ending a Windows editor adds changes nothing.
        assertIs<FeedResult.Believed>(verifier.verify(bytes, "$line\r\n".encodeToByteArray(), NOW, null))
    }

    @Test
    fun aKindThisBuildDoesNotKnowIsReadAndNeverChosen() {
        val added = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("1.0.0", files = listOf(TestFeeds.file("snap", "linux"), TestFeeds.file("flatpak", "linux"), TestFeeds.file("appimage", "linux")))))
        val read = (verifier.verify(added, key.signatureFile(added), NOW, null) as FeedResult.Believed).feed
        val current = ReleaseVersion.parse("0.9.0-beta.4")!!
        fun chosen(install: InstallKind) = UpdateDecision.offer(read, current, ReleaseChannel.STABLE, install)?.file?.kind
        assertEquals("appimage", chosen(InstallKind.LINUX_APPIMAGE))
        assertEquals("flatpak", chosen(InstallKind.LINUX_FLATPAK))
        assertEquals(null, chosen(InstallKind.LINUX_DEB))
    }

    @Test
    fun canonicalFormIsTheSameAsTheReleaseToolsWrites() {
        // The same literal is asserted by tools/release/test_release_feed.py.
        val value = CanonicalJson.parse("""{"b":[1,"a\u0001\n\"é"],"a":{"z":true,"y":null,"x":-5}}""")!!
        assertEquals("""{"a":{"x":-5,"y":null,"z":true},"b":[1,"a\u0001\n\"é"]}""", CanonicalJson.write(value))
        assertEquals(null, CanonicalJson.write(CanonicalJson.parse("""{"a":1.5}""")!!))
    }
}
