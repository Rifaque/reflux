package dev.reflux.ui

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpResult
import dev.reflux.core.update.TrustedKeys
import java.io.IOException
import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64

/** A signing key made here and thrown away with the test run, and a website that serves canonical release information signed with it. */
object UpdateFixtures {
    val pair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair() // made here, gone with the test
    val publicKey = pair.public.encoded.takeLast(32).toByteArray()
    val keys = TrustedKeys(listOf(publicKey))

    fun sign(bytes: ByteArray) = "ed25519 ${TrustedKeys.idOf(publicKey)} ${Base64.getEncoder().encodeToString(Signature.getInstance("Ed25519").run { initSign(pair.private); update(bytes); sign() })}\n"

    fun release(version: String, channel: String, security: String? = null) =
        """{"channel":"$channel","files":[{"arch":"x64","kind":"setup","name":"reflux-$version-setup.exe","platform":"windows","sha256":"${"a".repeat(64)}","size":10,"url":"https://example.test/$version.exe"}],"notes":"• Notes of $version","notesUrl":"https://example.test/r/$version","publishedAt":"2026-12-01T00:00:00Z","${if (security != null) "securitySummary\":\"$security\",\"urgency\":\"security" else "urgency\":\"normal"}","version":"$version"}"""

    fun feed(vararg releases: String, generatedAt: String = "2026-12-19T00:00:00Z") =
        """{"generatedAt":"$generatedAt","releases":[${releases.joinToString(",")}],"schema":1,"validUntil":"2027-06-01T00:00:00Z"}"""

    class Site(var feed: String, val sign: (ByteArray) -> String) : HttpFetcher {
        var requests = 0
        var offline = false
        var answersAfterMs = 0L
        override suspend fun send(request: dev.reflux.core.net.HttpRequest): HttpResult {
            requests++
            if (answersAfterMs > 0) kotlinx.coroutines.delay(answersAfterMs)
            if (offline) throw IOException("no route")
            return if (request.url.endsWith(".sig")) HttpResult(200, sign(feed.encodeToByteArray()).encodeToByteArray()) else HttpResult(200, feed.encodeToByteArray())
        }
    }
}
