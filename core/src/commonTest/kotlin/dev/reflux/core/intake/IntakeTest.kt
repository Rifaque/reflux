package dev.reflux.core.intake

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/** SEC-04: what every way in from outside shares, and the hostile table of each entry point's addresses. */
class IntakeTest {
    @Test
    fun plainTextPassesAndIsTrimmed() {
        assertEquals("a b", Intake.text("  a b \t".trimEnd('\t')))
        assertEquals("Ünï ✓ 日本語", Intake.text("Ünï ✓ 日本語"))
        assertEquals("😀", Intake.text("😀"))
    }

    @Test
    fun hostileTextIsRefused() {
        val hostile = listOf(
            null, "", "   ", "a\u0000b", "a\nb", "a\rb", "a\tb", "\u001b[31m", "\u007f", "\u0085", "a\u2028b", "a\u2029b",
            "evil\u202Egpj.exe", "\u2066x", "\u200Fx", "\uFEFFx", "\uD800", "a\uDC00b", "\uD83D", "x".repeat(Intake.MAX_TEXT + 1), "x".repeat(1_000_000),
        )
        for (text in hostile) assertNull(Intake.text(text), text?.take(30).orEmpty().replace("\u0000", "<NUL>"))
        assertNotNull(Intake.text("x".repeat(Intake.MAX_TEXT)))
    }

    @Test
    fun hostsAreNamesAndAddressesOnly() {
        for (host in listOf("nas", "nas.local", "192.168.1.20", "a-b_c.example.org", "[::1]", "[fd12:3456::1]", "[::ffff:1.2.3.4]")) assertTrue(Intake.isHost(host), host)
        for (host in listOf("", ".", "a..b", ".a", "a.", "a b", "a/b", "a@b", "[]", "[zz]", "[::1", "::1", "a\u0000", "ä.org", "x".repeat(254))) assertTrue(!Intake.isHost(host), host)
    }

    @Test
    fun anyTextWhatsoeverIsAnsweredWithoutAFailureOrAWait() {
        val random = Random(20261219)
        val alphabet = "ab:/\\.%@?#[]<>\"' \u0000\n\u202E😀é0123456789-_~&=+;,!*()".toList()
        val began = TimeSource.Monotonic.markNow()
        repeat(20_000) {
            val text = buildString { repeat(random.nextInt(0, 120)) { append(alphabet.random(random)) } }
            val clean = Intake.text(text)
            if (clean != null) assertEquals(clean, Intake.text(clean), "cleaning twice changes nothing")
        }
        assertTrue(began.elapsedNow() < 20.seconds)
    }
}
