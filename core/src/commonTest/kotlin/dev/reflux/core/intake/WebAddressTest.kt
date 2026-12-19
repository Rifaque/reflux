package dev.reflux.core.intake

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/** SEC-04: addresses typed or pasted by a person, and links a server sends. */
class WebAddressTest {
    @Test
    fun addressesAsPeopleTypeThemAreRead() {
        assertEquals("http://192.168.1.20:8096", WebAddress.parse("192.168.1.20:8096")?.toString())
        assertEquals("http://nas", WebAddress.parse(" nas/ ")?.toString())
        assertEquals("https://jelly.example.org/emby", WebAddress.parse("HTTPS://Jelly.Example.org/emby/")?.toString())
        assertEquals("http://[fd12::1]:8096", WebAddress.parse("[fd12::1]:8096")?.toString())
        assertEquals("http://[::1]", WebAddress.parse("[::1]")?.toString())
        assertEquals("https://x.org/a%20b/ü?q=1&r=2#top", WebAddress.parse("https://x.org/a%20b/ü?q=1&r=2#top")?.toString())
        assertEquals("http://host:1", WebAddress.parse("http://host:1")?.toString())
        assertEquals("http://host:65535", WebAddress.parse("host:65535")?.toString())
    }

    @Test
    fun aTableOfHostileAddressesIsRefused() {
        val hostile = listOf(
            null, "", " ", "file:///etc/passwd", "file://host/share", "javascript:alert(1)", "data:text/html,<script>", "mailto:a@b", "ftp://host/x",
            "smb://host/share", "content://x/y", "vbscript:x", "\\\\host\\share", "C:\\Windows", "http://user:pass@host/", "http://user@host", "http://:80", "http://",
            "http://host:0", "http://host:65536", "http://host:99999999999", "http://host:-1", "http://host:80a", "http://ho st", "http://host/a b",
            "http://host/\u0000", "http://host/a\nb", "http://host/%zz", "http://host/%", "http://host/%4", "http://ho\u202Est", "http://ex\u00E4\u0301mple.org\u0000",
            "http://host/<script>", "http://host/\"x\"", "http://host/{x}", "http://host/|x", "http://host/^x", "http://host/`x`", "http://[::1", "http://[zz]/",
            "http://.host", "http://host..org", "http://host_$", "ht tp://host", "//host/x", "://host", "http:///x", "https:/x", "http:host",
            "http://" + "a".repeat(300), "http://host/" + "a".repeat(Intake.MAX_TEXT), "x".repeat(1_000_000), "http://host\\x", "http://host\t/",
        )
        for (address in hostile) assertNull(WebAddress.parse(address), address?.take(40).orEmpty().replace("\u0000", "<NUL>"))
    }

    @Test
    fun aLinkNeedsItsSchemeAndIsShorter() {
        assertEquals("https://example.org/help", WebAddress.link("https://example.org/help"))
        assertNull(WebAddress.link("example.org"))
        assertNull(WebAddress.link("file:///C:/Windows/System32/calc.exe"))
        assertNull(WebAddress.link("https://example.org/" + "a".repeat(WebAddress.MAX_LINK)))
        assertNotNull(WebAddress.link("http://127.0.0.1:8096/x"))
    }

    @Test
    fun aServersReferenceIsAPathOnThatServerOrNothing() {
        assertEquals("videos/1/master.m3u8?MediaSourceId=a&api_key=k", WebAddress.serverPath("/videos/1/master.m3u8?MediaSourceId=a&api_key=k"))
        assertEquals("Items/1/Images/Primary", WebAddress.serverPath("Items/1/Images/Primary"))
        for (
            reference in listOf(
                null, "", "/", "http://evil.example/x", "https://evil.example", "//evil.example/x", "file:///etc/passwd", "javascript:x", "a:b/c", "../x", "a/../x", "a/%2e%2e/x", "a/%2E%2E%2Fx",
                "a/./x", "a\\b", "a b", "a/\u0000", "a\nb", "a/%00", "x".repeat(Intake.MAX_TEXT + 1),
            )
        ) assertNull(WebAddress.serverPath(reference), reference?.take(40).orEmpty().replace("\u0000", "<NUL>"))
    }

    @Test
    fun anyTextAtAllIsAnsweredWithoutAFailureOrAWait() {
        val random = Random(8096)
        val pieces = listOf("http", "https", "file", "://", ":", "/", "\\", ".", "..", "%", "%2f", "%00", "@", "?", "#", "[", "]", "::1", "host", "192.168.0.1", "8096", "\u0000", " ", "ü", "😀", "<", ">", "\"", "a", "0")
        val began = TimeSource.Monotonic.markNow()
        repeat(30_000) {
            val text = buildString { repeat(random.nextInt(0, 14)) { append(pieces.random(random)) } }
            val address = WebAddress.parse(text)
            if (address != null) {
                // What is accepted is stable: read again, it is the same, and it is a web address and nothing else.
                assertEquals(address.toString(), WebAddress.parse(address.toString())?.toString(), text)
                assertTrue(address.scheme == "http" || address.scheme == "https", text)
                assertTrue('@' !in address.host && address.host.isNotEmpty(), text)
                assertTrue(address.toString().length <= Intake.MAX_TEXT, text)
            }
            WebAddress.link(text)
        }
        assertTrue(began.elapsedNow() < 20.seconds)
    }
}
