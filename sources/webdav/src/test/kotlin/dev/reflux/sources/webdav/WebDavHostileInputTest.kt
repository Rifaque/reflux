package dev.reflux.sources.webdav

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpResult
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/** SEC-04: a share's answer, and an address typed for one, are hostile until read. */
class WebDavHostileInputTest {
    private fun share(body: ByteArray, requests: MutableList<String> = mutableListOf()) =
        WebDavSource(WebDavConfig("http://nas.local/dav", "alex", "s3cr3t"), HttpFetcher { request -> requests += request.url; HttpResult(207, body) })

    private val bomb = """<?xml version="1.0"?><!DOCTYPE d [<!ENTITY a "aaaaaaaaaa"><!ENTITY b "&a;&a;&a;&a;&a;&a;&a;&a;&a;&a;">]><D:multistatus xmlns:D="DAV:">&b;</D:multistatus>"""
    private val xxe = """<?xml version="1.0"?><!DOCTYPE d [<!ENTITY x SYSTEM "file:///etc/passwd">]><D:multistatus xmlns:D="DAV:"><D:response><D:href>&x;</D:href></D:response></D:multistatus>"""
    private val deep = "<D:multistatus xmlns:D=\"DAV:\">" + "<a>".repeat(100_000) + "</a>".repeat(100_000) + "</D:multistatus>"
    private val wide = "<D:multistatus xmlns:D=\"DAV:\">" + "<D:response/>".repeat(400_000) + "</D:multistatus>"

    @Test
    fun aHostileListingIsRefusedWithoutAHangOrACrash() = runTest {
        val began = TimeSource.Monotonic.markNow()
        for (xml in listOf(bomb, xxe, deep, wide, "", "<", "<<<<", "\u0000\u0000\u0000", "not xml at all")) {
            assertFailsWith<Exception>(xml.take(30)) { share(xml.encodeToByteArray()).files().toList() }
        }
        assertTrue(began.elapsedNow() < 30.seconds)
    }

    @Test
    fun randomBytesAreNeverALegitimateListing() = runTest {
        val random = Random(207)
        repeat(300) { assertFailsWith<Exception> { share(random.nextBytes(random.nextInt(1, 5000))).files().toList() } }
    }

    @Test
    fun aHostileAddressIsNotAShare() {
        val hostile = listOf(
            "", "file:///etc/passwd", "ftp://nas/x", "javascript:x", "http://user:pass@nas/dav", "http://", "http://nas/\u0000", "http://nas/\nX: y",
            "x".repeat(100_000), "http://nas/" + "a".repeat(5000), "dav://", "http://nas\u202E/dav",
        )
        for (address in hostile) assertNull(WebDavConnector.normalize(address), address.take(40).replace("\u0000", "<NUL>"))
        assertNotNull(WebDavConnector.normalize("https://nas.local/My Folder"))
    }
}
