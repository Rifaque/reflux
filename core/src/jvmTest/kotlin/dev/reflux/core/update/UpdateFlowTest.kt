package dev.reflux.core.update

import com.sun.net.httpserver.HttpServer
import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpResult
import kotlinx.coroutines.test.runTest
import org.junit.Assume.assumeTrue
import java.io.File
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.URI
import java.util.Base64
import java.util.concurrent.TimeUnit
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * UPD-01, UPD-02, SEC-03, from end to end: the release tool writes the feed from published records and signs it with keys made here,
 * a web server gives it out, and the application's own check decides on it. The keys are thrown away with the folder.
 */
class UpdateFlowTest {
    private val folder = createTempDirectory("reflux-update-flow").toFile()
    private val repository = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "tools/release/release_feed.py").isFile }
    private val tool = File(repository, "tools/release/release_feed.py").path
    private val python = listOf("python3", "python").firstOrNull { works(it, "-I", "-c", "import sys; sys.exit(sys.version_info < (3, 9))") }
    private val site = File(folder, "site").also { it.mkdirs() }
    private val published = File(folder, "published").also { it.mkdirs() }
    private val advisories = File(folder, "advisories").also { it.mkdirs() }
    private val changelog = File(folder, "CHANGELOG.md")
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/") { exchange ->
            val file = File(site, exchange.requestURI.path.substringAfterLast('/')).takeIf { it.isFile }
            val body = file?.readBytes() ?: ByteArray(0)
            exchange.sendResponseHeaders(if (file == null) 404 else 200, if (body.isEmpty()) -1 else body.size.toLong())
            exchange.responseBody.use { if (body.isNotEmpty()) it.write(body) }
        }
        start()
    }
    private val web = HttpFetcher { request ->
        val connection = URI(request.url).toURL().openConnection() as HttpURLConnection
        val status = connection.responseCode
        HttpResult(status, (if (status == 200) connection.inputStream else connection.errorStream)?.use { it.readBytes() } ?: ByteArray(0))
    }

    @AfterTest
    fun away() {
        server.stop(0)
        folder.deleteRecursively()
    }

    private fun works(vararg command: String): Boolean = runCatching { run(*command) }.isSuccess

    private fun run(vararg command: String): String {
        val process = ProcessBuilder(*command).redirectErrorStream(true).start()
        process.outputStream.close()
        val said = process.inputStream.bufferedReader().readText()
        check(process.waitFor(60, TimeUnit.SECONDS) && process.exitValue() == 0) { "${command.take(5)}: $said" }
        return said
    }

    private fun key(name: String): File = File(folder, "$name.pem").also { run("openssl", "genpkey", "-algorithm", "ED25519", "-out", it.path) }

    private fun publicOf(key: File): ByteArray {
        val der = File(folder, key.name + ".der")
        run("openssl", "pkey", "-in", key.path, "-pubout", "-outform", "DER", "-out", der.path)
        return der.readBytes().takeLast(32).toByteArray()
    }

    private fun publish(version: String) = File(published, "$version.json").writeText(
        """{"version":"$version","channel":"beta","tag":"v$version","repository":"https://github.com/example/reflux","builtAt":"2026-12-01T00:00:00Z","artifacts":[
        {"name":"reflux-$version-windows-x64-setup.exe","platform":"windows","arch":"x64","kind":"setup","size":1234,"sha256":"${"a".repeat(64)}","distribution":"github-release"},
        {"name":"reflux-$version-linux-x64.AppImage","platform":"linux","arch":"x64","kind":"appimage","size":1235,"sha256":"${"b".repeat(64)}","distribution":"github-release"}]}""",
    )

    /** Built, signed and put on the site as a release does it, and checked by the tool against [key]'s public half. */
    private fun release(at: String, key: File) {
        val out = File(folder, "out-${at.filter { it.isDigit() }}")
        run(python!!, "-I", tool, "build", "--out", out.path, "--published", published.path, "--advisories", advisories.path, "--changelog", changelog.path, "--generated-at", at)
        val feed = File(out, ReleaseFeed.FILE)
        run(python, "-I", tool, "sign", feed.path, "--key", key.path)
        run(
            python, "-I", tool, "check", feed.path, "--published", published.path, "--advisories", advisories.path,
            "--signature", File(out, ReleaseFeed.SIGNATURE_FILE).path, "--public", Base64.getEncoder().encodeToString(publicOf(key)),
        )
        for (name in listOf(ReleaseFeed.FILE, ReleaseFeed.SIGNATURE_FILE)) File(out, name).copyTo(File(site, name), overwrite = true)
    }

    @Test
    fun aSignedReleaseIsOfferedAndAnythingElseIsRefused() = runTest {
        assumeTrue("Python 3 and OpenSSL", python != null && works("openssl", "version"))
        val current = key("current")
        val next = key("next")
        changelog.writeText("# Changelog\n\n" + listOf("0.9.0-beta.5", "0.9.0-beta.4").joinToString("\n") { "## $it — 2026-12-01\n\n### Look & Feel\n\n- Change in $it.\n" })
        fun build(version: String, install: InstallKind = InstallKind.WINDOWS_SETUP) = UpdateChecker(
            web, FeedVerifier(TrustedKeys(listOf(publicOf(current), publicOf(next))), Ed25519Verifier),
            "http://127.0.0.1:${server.address.port}/releases/", ReleaseVersion.parse(version)!!, install,
        )
        val now = 1_797_760_800_000L
        suspend fun ask(checker: UpdateChecker, seen: String? = null) = checker.check(ReleaseChannel.BETA, now, seen)

        // Before the first signed file there is none, and that is what is said.
        assertEquals("The website answered with status 404.", assertIs<CheckOutcome.Failed>(ask(build("0.9.0-beta.4"))).reason)

        publish("0.9.0-beta.4")
        release("2026-12-18T00:00:00Z", current)
        assertIs<CheckOutcome.UpToDate>(ask(build("0.9.0-beta.4")))

        // A newer version, for the install that asks.
        publish("0.9.0-beta.5")
        release("2026-12-19T00:00:00Z", current)
        val offer = assertIs<CheckOutcome.Available>(ask(build("0.9.0-beta.4"))).offer
        assertEquals("0.9.0-beta.5", offer.release.version.text)
        assertEquals("https://github.com/example/reflux/releases/download/v0.9.0-beta.5/reflux-0.9.0-beta.5-windows-x64-setup.exe", offer.file?.url)
        assertEquals("a".repeat(64), offer.file?.sha256)
        assertEquals("reflux-0.9.0-beta.5-linux-x64.AppImage", assertIs<CheckOutcome.Available>(ask(build("0.9.0-beta.4", InstallKind.LINUX_APPIMAGE))).offer.file?.name)

        // One byte changed on the way, then a signature of a key this build does not hold.
        val feed = File(site, ReleaseFeed.FILE)
        val signed = feed.readBytes()
        feed.writeBytes(signed.copyOf().also { it[signed.size / 2] = (it[signed.size / 2] + 1).toByte() })
        assertEquals(FeedRefusal.SIGNATURE_DOES_NOT_MATCH, assertIs<CheckOutcome.Failed>(ask(build("0.9.0-beta.4"))).refusal)
        release("2026-12-19T00:00:00Z", key("stranger"))
        assertEquals(FeedRefusal.SIGNATURE_DOES_NOT_MATCH, assertIs<CheckOutcome.Failed>(ask(build("0.9.0-beta.4"))).refusal)

        // The second built-in key is as good, and an older file than one already believed is not.
        release("2026-12-20T00:00:00Z", next)
        assertIs<CheckOutcome.Available>(ask(build("0.9.0-beta.4")))
        release("2026-12-18T12:00:00Z", current)
        assertEquals(FeedRefusal.OLDER_THAN_SEEN, assertIs<CheckOutcome.Failed>(ask(build("0.9.0-beta.4"), seen = "2026-12-20T00:00:00Z")).refusal)

        // A version stopped after it was out is no longer offered.
        File(advisories, "0.9.0-beta.5.json").writeText("""{"version":"0.9.0-beta.5","withdrawn":{"at":"2026-12-20T10:00:00Z","reason":"It does not start."}}""")
        release("2026-12-20T12:00:00Z", current)
        assertIs<CheckOutcome.UpToDate>(ask(build("0.9.0-beta.4"), seen = "2026-12-20T00:00:00Z"))
        assertTrue("0.9.0-beta.5" !in feed.readText())
    }
}
