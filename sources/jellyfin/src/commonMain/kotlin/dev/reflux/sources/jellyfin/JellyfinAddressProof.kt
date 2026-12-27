package dev.reflux.sources.jellyfin

import dev.reflux.core.net.EndpointSelector
import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpRequest
import dev.reflux.core.net.HttpResult
import dev.reflux.core.source.AddedAddress
import dev.reflux.core.source.AddressProblem
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Whether a new address leads to the Jellyfin server Reflux is signed in to, found out without a password and without giving the new
 * address anything worth having.
 *
 * A server's id proves nothing: every server tells it to anyone who asks. So the signed-in server is asked, at an address already in
 * use, to begin a Quick Connect: it makes up a long secret and a code, which only it knows together. The new address is then asked
 * for the code of that secret. Only the same server has the answer. The Quick Connect itself is never approved, so the secret lets
 * nobody in, and the server forgets it within minutes.
 *
 * It is done this way round on purpose. Beginning at the new address and approving its code at the known one would let an address that
 * passes on a code of its own sign itself in.
 *
 * What it cannot tell is a server in between that passes everything on, which is what a reverse proxy is. That one is trusted by whoever
 * types its address, as it is when signing in there with a password, which it would then be given as well.
 */
internal class JellyfinAddressProof(private val http: HttpFetcher, private val deviceName: String) {
    suspend fun ask(credentials: JellyfinCredentials, address: String): AddedAddress {
        val info = when (val answer = open(address, "System/Info/Public")) {
            is Answer.No -> return answer.refused
            is Answer.Yes -> answer.json
        }
        val id = info.string("Id") ?: return AddedAddress.Refused(AddressProblem.NOT_FOUND, detail = "no server id")
        if (id != credentials.serverId) return AddedAddress.Refused(AddressProblem.ANOTHER_SERVER, detail = "another server id")

        val known = JellyfinApi(EndpointSelector(credentials.addresses, monotonicMs), http, credentials.deviceId, deviceName, credentials.accessToken)
        val asked = try {
            known.post("QuickConnect/Initiate", null).obj()
        } catch (e: CancellationException) {
            throw e
        } catch (e: JellyfinException) {
            // Any answer at all is the server's: Quick Connect is switched off, or this version has none.
            return AddedAddress.Refused(if (e.status == null && e.cause != null) AddressProblem.HOME_AWAY else AddressProblem.CANNOT_TELL, detail = e.message)
        }
        val secret = asked?.string("Secret")?.takeIf { it.length >= SECRET_LEAST }
        val code = asked?.string("Code")?.takeIf { it.isNotBlank() }
        if (secret == null || code == null) return AddedAddress.Refused(AddressProblem.CANNOT_TELL, detail = "no quick connect secret")

        val told = when (val answer = open(address, "QuickConnect/Connect?secret=${JellyfinApi.encode(secret)}")) {
            // It answered a moment ago as this server, and does not know what this server just made up.
            is Answer.No -> return if (answer.refused.problem == AddressProblem.UNREACHABLE) answer.refused else AddedAddress.Refused(AddressProblem.ANOTHER_SERVER, detail = answer.refused.detail)
            is Answer.Yes -> answer.json
        }
        val same = told.string("Secret") == secret && told.string("Code") == code && told.string("DateAdded") == asked.string("DateAdded")
        if (!same) return AddedAddress.Refused(AddressProblem.ANOTHER_SERVER, detail = "another code for the secret")
        return AddedAddress.Added(credentials.at(credentials.addresses + address).encode())
    }

    private sealed interface Answer {
        class Yes(val json: JsonObject) : Answer
        class No(val refused: AddedAddress.Refused) : Answer
    }

    /** Asks [address] as a stranger: no token, no device, nothing of the account; and a redirect is an answer, not a way on. */
    private suspend fun open(address: String, path: String): Answer {
        val result: HttpResult = try {
            http.send(HttpRequest("${address.trimEnd('/')}/$path", headers = mapOf("Accept" to "application/json"), followRedirects = false))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return no(AddressProblem.UNREACHABLE, e::class.simpleName)
        }
        if (result.status in 300..399) {
            val to = result.headers.entries.firstOrNull { it.key.equals("Location", ignoreCase = true) }?.value
            return Answer.No(AddedAddress.Refused(AddressProblem.LEADS_ELSEWHERE, leadsTo = base(to, path), detail = "HTTP ${result.status}"))
        }
        if (result.status >= 500) return no(AddressProblem.UNREACHABLE, "HTTP ${result.status}")
        if (!result.ok) return no(AddressProblem.NOT_FOUND, "HTTP ${result.status}")
        val json = runCatching { Json.parseToJsonElement(result.text()).obj() }.getOrNull() ?: return no(AddressProblem.NOT_FOUND, "not JSON")
        return Answer.Yes(json)
    }

    private fun no(problem: AddressProblem, detail: String?) = Answer.No(AddedAddress.Refused(problem, detail = detail))

    /** The server's address in a redirect to [path] on it; null for a redirect to anything else, which is no address to offer. */
    private fun base(to: String?, path: String): String? =
        to?.takeIf { it.endsWith("/$path") }?.removeSuffix("/$path")?.let { dev.reflux.core.intake.WebAddress.parse(it, defaultScheme = null)?.toString() }

    private companion object {
        /** A secret shorter than this could be guessed, and is not what Jellyfin makes (64 characters). */
        const val SECRET_LEAST = 32
    }
}
