package dev.reflux.core.intake

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/** SRC-08 and SEC-04 (AC-SRC-08-3): what the system hands over to be played. */
class OpenRequestsTest {
    @Test
    fun aVideoFileIsOpenedHoweverItIsNamed() {
        assertEquals(OpenTarget.LocalFile("C:\\Videos\\Heat (1995).mkv"), OpenRequests.parse("C:\\Videos\\Heat (1995).mkv"))
        assertEquals(OpenTarget.LocalFile("D:/films/a.MP4"), OpenRequests.parse("  D:/films/a.MP4  "))
        assertEquals(OpenTarget.LocalFile("/home/a/Videos/x y.webm"), OpenRequests.parse("/home/a/Videos/x y.webm"))
        assertEquals(OpenTarget.LocalFile("/home/a/Videos/x y.webm"), OpenRequests.parse("file:///home/a/Videos/x%20y.webm"))
        assertEquals(OpenTarget.LocalFile("/mnt/Movie: Title.mkv"), OpenRequests.parse("/mnt/Movie: Title.mkv"))
        assertEquals(OpenTarget.LocalFile("/home/a/ü.mkv"), OpenRequests.parse("file://localhost/home/a/%C3%BC.mkv"))
        assertEquals(OpenTarget.LocalFile("C:/Users/a/v.mkv"), OpenRequests.parse("file:///C:/Users/a/v.mkv"))
        assertEquals("Heat (1995).mkv", OpenRequests.parse("C:\\Videos\\Heat (1995).mkv")?.title)
        assertEquals(OpenTarget.ContentUri("content://media/external/video/media/42"), OpenRequests.parse("content://media/external/video/media/42", "video/x-matroska"))
        assertEquals(OpenTarget.ContentUri("content://com.android.providers.downloads.documents/document/raw%3A%2Fx.mkv"), OpenRequests.parse("content://com.android.providers.downloads.documents/document/raw%3A%2Fx.mkv"))
        assertEquals("x.mkv", OpenRequests.parse("content://a.b/doc/x.mkv")?.title)
    }

    @Test
    fun aTableOfHostileStringsIsRefused() {
        val hostile = listOf(
            null, "", " ", "movie.mkv", "./movie.mkv", "../movie.mkv", "-movie.mkv", "--vo=gpu", "--script=evil.lua", "--include=x.conf",
            "http://example.org/a.mkv", "https://example.org/a.mkv", "ftp://h/a.mkv", "smb://h/s/a.mkv", "rtsp://h/live", "javascript:alert(1)", "data:video/mp4;base64,AAAA",
            "\\\\server\\share\\a.mkv", "//server/share/a.mkv", "file://server/share/a.mkv", "file:////server/share/a.mkv", "file:movie.mkv", "file://", "file:///",
            "\\\\.\\C:\\a.mkv", "\\\\?\\C:\\a.mkv", "\\\\.\\pipe\\x", "C:\\Videos\\..\\Secret\\a.mkv", "/home/a/../b/a.mkv", "/home/a/./a.mkv", "file:///home/a/%2e%2e/b.mkv",
            "C:\\a.mkv:hidden", "C:\\a.mkv::\$DATA", "C:\\CON.mkv", "C:\\Videos\\nul", "C:\\Videos\\NUL.mkv", "C:\\Videos\\com1.mp4", "C:\\Videos\\a.mkv.",
            "C:\\Videos\\a*.mkv", "C:\\Videos\\a?.mkv", "C:\\Videos\\a|b.mkv", "C:\\Videos\\<a>.mkv", "C:\\a.exe", "C:\\a.lnk", "C:\\a.bat", "C:\\a.mkv.exe", "/etc/passwd",
            "/home/a/.mkv", "C:\\Videos\\", "/", "C:", "C:\\", "C:foo.mkv", "C:\\a\u0000.mkv", "/home/a/b\n.mkv", "file:///home/a/%00.mkv", "file:///home/a/b%0A.mkv", "file:///home/a/%FF.mkv",
            "content://", "content:///x", "content://a@b/x", "content://a:1/x", "content://a b/x", "content://a/", "content://a", "content://a/..%2f..%2fb",
            "content://a/../x", "content://a/x\\y", "content://a/x\u0000", "unknown:thing", "x".repeat(1_000_000), "/" + "a/".repeat(3000) + "b.mkv",
        )
        for (request in hostile) assertNull(OpenRequests.parse(request), request?.take(40).orEmpty().replace("\u0000", "<NUL>"))
    }

    @Test
    fun aContentAddressIsOnlyAVideoOrOfUnknownType() {
        assertNull(OpenRequests.parse("content://media/external/images/media/1", "image/jpeg"))
        assertNull(OpenRequests.parse("content://media/x/1", "application/x-sh"))
        assertNull(OpenRequests.parse("content://media/x/1", "text/html"))
        assertEquals(OpenTarget.ContentUri("content://media/x/1"), OpenRequests.parse("content://media/x/1", "application/octet-stream"))
        assertEquals(OpenTarget.ContentUri("content://media/x/1"), OpenRequests.parse("content://media/x/1", null))
        assertEquals(OpenTarget.ContentUri("content://media/x/1"), OpenRequests.parse("content://media/x/1", "VIDEO/mp4"))
    }

    @Test
    fun aCommandLineOpensTheFirstVideoAndReadsNoOption() {
        assertEquals(OpenTarget.LocalFile("/v/a.mkv"), OpenRequests.fromArguments(arrayOf("--vo=gpu", "/v/a.mkv", "/v/b.mkv")))
        assertNull(OpenRequests.fromArguments(arrayOf("--script=x.lua", "-v", "http://a/b.mkv", "movie.mkv")))
        assertNull(OpenRequests.fromArguments(emptyArray()))
        assertNull(OpenRequests.fromArguments(Array(40) { "junk$it" } + "/v/late.mkv"))
    }

    @Test
    fun anyTextAtAllIsAnsweredWithoutAFailureOrAWait() {
        val random = Random(2026)
        val pieces = listOf("C:", "\\", "/", ".", "..", "%", "%2e", "%00", "%2f", ":", "file", "content", "://", "//", "a", "movie", ".mkv", ".mp4", ".exe", " ", "\u0000", "\n", "ü", "😀", "?", "*", "<", "|", "localhost", "host", "CON", "$")
        val began = TimeSource.Monotonic.markNow()
        repeat(40_000) {
            val text = buildString { repeat(random.nextInt(0, 14)) { append(pieces.random(random)) } }
            val target = OpenRequests.parse(text, if (random.nextBoolean()) null else "video/mp4")
            if (target is OpenTarget.LocalFile) {
                assertTrue(".." !in target.path.split('/', '\\'), text)
                assertTrue(target.path.substringAfterLast('.').lowercase() in OpenRequests.videoExtensions, text)
                assertTrue(!target.path.startsWith("//") && !target.path.startsWith("\\\\"), text)
            }
            OpenRequests.fromArguments(arrayOf(text, text))
        }
        assertTrue(began.elapsedNow() < 20.seconds)
    }
}
