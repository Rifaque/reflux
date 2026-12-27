package dev.reflux.core.net

import java.io.IOException
import java.net.URI

/**
 * Following redirects for a request that carries credentials. The HTTP clients know only the `Authorization` header as one: a
 * server's own token header (Plex's `X-Plex-Token`) went along to whatever other host a redirect named. Here every header that lets
 * someone in stays with the server it is for.
 */
object Redirects {
    /** How many redirects are followed for one request. */
    const val MOST = 5
    private val statuses = setOf(301, 302, 303, 307, 308)
    private val credentials = setOf("authorization", "x-plex-token", "x-emby-token", "x-emby-authorization", "x-mediabrowser-token", "cookie")

    /** Whether [request] has to be sent one address at a time ([follow]) rather than by a client that follows redirects itself. */
    fun byHand(request: HttpRequest): Boolean = request.followRedirects && signedIn(request.headers)

    /** Whether [headers] hold what lets someone in. */
    fun signedIn(headers: Map<String, String>): Boolean = headers.keys.any { it.lowercase() in credentials }

    /**
     * Sends [request] with [once], which follows nothing, and goes on where the answer says. A secure address is never left for a plain
     * one; credentials go on only to the same server ([sameServer]); a form or a POST answered with 301, 302 or 303 goes on as a GET.
     */
    suspend fun follow(request: HttpRequest, once: suspend (HttpRequest) -> HttpResult): HttpResult {
        var now = request
        repeat(MOST + 1) {
            val answer = once(now)
            val (to, carried) = next(answer.status, now.url, location(answer), now.headers) ?: return answer
            val keeps = answer.status >= 307 || now.method == "GET" || now.method == "HEAD"
            now = HttpRequest(to, if (keeps) now.method else "GET", carried.filterKeys { keeps || !it.equals("Content-Type", true) }, now.body.takeIf { keeps })
        }
        throw IOException("too many redirects")
    }

    /**
     * Where an answer of [status] from [address] sends on to, and what of [headers] goes along; null where it is no redirect to be
     * followed. For a caller that reads the answer as it comes, as a download does.
     */
    fun next(status: Int, address: String, location: String?, headers: Map<String, String>): Pair<String, Map<String, String>>? {
        if (status !in statuses || location.isNullOrBlank()) return null
        val from = URI(address)
        val to = runCatching { from.resolve(location) }.getOrNull() ?: return null
        if (to.scheme?.lowercase() !in setOf("http", "https") || (from.scheme.equals("https", true) && to.scheme.equals("http", true))) return null
        return to.toString() to headers.filterKeys { sameServer(from, to) || it.lowercase() !in credentials }
    }

    /** Where [answer] sends on to; null when it does not say. */
    fun location(answer: HttpResult): String? = answer.headers.entries.firstOrNull { it.key.equals("Location", ignoreCase = true) }?.value?.takeIf { it.isNotBlank() }

    /** The same host and port; or the same host going from its plain address to its secure one, as a server behind a proxy sends on. */
    private fun sameServer(from: URI, to: URI): Boolean {
        if (!from.host.equals(to.host, ignoreCase = true)) return false
        if (from.scheme.equals(to.scheme, ignoreCase = true)) return port(from) == port(to)
        return from.scheme.equals("http", true) && port(from) == 80 && port(to) == 443
    }

    private fun port(at: URI): Int = if (at.port >= 0) at.port else if (at.scheme.equals("https", true)) 443 else 80
}
