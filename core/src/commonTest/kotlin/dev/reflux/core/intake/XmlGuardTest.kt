package dev.reflux.core.intake

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/** SEC-04: a document from outside is refused before a parser sees it, quickly, and with nothing built. */
class XmlGuardTest {
    private fun check(text: String, limits: XmlGuard.Limits = XmlGuard.Limits()) = XmlGuard.check(text.encodeToByteArray(), limits)

    @Test
    fun anOrdinaryListingPasses() {
        val xml = """<?xml version="1.0" encoding="utf-8"?>
            <!-- a comment with <tags> and a > sign -->
            <D:multistatus xmlns:D="DAV:"><D:response><D:href>/a/b%20c.mkv</D:href><D:propstat><D:prop>
            <D:getcontentlength>12</D:getcontentlength><D:resourcetype/><x:y a="1 > 0" b='2'/>
            </D:prop><D:status>HTTP/1.1 200 OK</D:status></D:propstat></D:response><![CDATA[ <not> <markup ]]></D:multistatus>"""
        assertNull(check(xml))
    }

    @Test
    fun documentTypesAndEntitiesAreRefusedWhateverTheyAreFor() {
        val bomb = """<?xml version="1.0"?><!DOCTYPE lolz [<!ENTITY lol "lol"><!ENTITY lol2 "&lol;&lol;&lol;&lol;&lol;&lol;&lol;&lol;&lol;&lol;">]><lolz>&lol2;</lolz>"""
        val xxe = """<?xml version="1.0"?><!DOCTYPE d [<!ENTITY x SYSTEM "file:///etc/passwd">]><d>&x;</d>"""
        val remote = """<!DOCTYPE d SYSTEM "http://169.254.169.254/evil.dtd"><d/>"""
        val entityOnly = """<d><!ENTITY x "y"></d>"""
        for (xml in listOf(bomb, xxe, remote, entityOnly, xxe.lowercase().replace("doctype", "DocType"))) assertEquals(XmlGuard.Refusal.DECLARES_TYPE, check(xml), xml.take(40))
    }

    @Test
    fun aDocumentThatIsTooBigTooDeepOrTooFullIsRefused() {
        assertEquals(XmlGuard.Refusal.TOO_LARGE, check("<a>" + "x".repeat(2000) + "</a>", XmlGuard.Limits(bytes = 1000)))
        assertEquals(XmlGuard.Refusal.TOO_DEEP, check("<a>".repeat(200_000) + "</a>".repeat(200_000)))
        assertNull(check("<a>".repeat(48) + "</a>".repeat(48)))
        assertEquals(XmlGuard.Refusal.TOO_DEEP, check("<a>".repeat(49) + "</a>".repeat(49)))
        assertEquals(XmlGuard.Refusal.TOO_MANY_ELEMENTS, check("<r>" + "<a/>".repeat(300_000) + "</r>"))
        assertEquals(XmlGuard.Refusal.TOO_MANY_ATTRIBUTES, check("<a " + (1..500).joinToString(" ") { "k$it=\"v\"" } + "/>"))
    }

    @Test
    fun brokenAndForeignEncodedDocumentsAreRefused() {
        for (xml in listOf("<a>", "</a>", "<a><b></a>", "<a", "<!-- never closed", "<![CDATA[ never", "<? never", "<a b=\"never></a>", "<<<<", "<a><</a>")) assertTrue(check(xml) != null, xml)
        assertEquals(XmlGuard.Refusal.NOT_UTF8, XmlGuard.check(byteArrayOf(0xFF.toByte(), 0xFE.toByte(), '<'.code.toByte(), 0)))
        assertEquals(XmlGuard.Refusal.NOT_UTF8, XmlGuard.check("<a/>".map { listOf(0, it.code.toByte()) }.flatten().toByteArray()))
    }

    @Test
    fun anyBytesAtAllAreAnsweredQuicklyAndNeverFail() {
        val random = Random(207)
        val pieces = listOf("<", ">", "/", "<a>", "</a>", "<a/>", "<!--", "-->", "<![CDATA[", "]]>", "<?", "?>", "<!DOCTYPE", "<!ENTITY", "=", "\"", "'", " ", "x", "\u0000", "é", "&", ";")
        val began = TimeSource.Monotonic.markNow()
        repeat(30_000) {
            val text = buildString { repeat(random.nextInt(0, 30)) { append(pieces.random(random)) } }
            check(text)
            XmlGuard.check(random.nextBytes(random.nextInt(0, 200)))
        }
        repeat(2000) { XmlGuard.check(random.nextBytes(100_000)) }
        assertTrue(began.elapsedNow() < 30.seconds)
    }

    @Test
    fun aHugeHostileDocumentIsRefusedWithoutAWait() {
        val began = TimeSource.Monotonic.markNow()
        assertEquals(XmlGuard.Refusal.TOO_LARGE, XmlGuard.check(ByteArray(64 * 1024 * 1024) { '<'.code.toByte() }))
        assertEquals(XmlGuard.Refusal.BROKEN, XmlGuard.check(ByteArray(6 * 1024 * 1024) { '<'.code.toByte() }))
        assertTrue(began.elapsedNow() < 5.seconds)
    }
}
