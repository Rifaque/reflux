package dev.reflux.sources.jellyfin

import dev.reflux.core.intake.WebAddress
import dev.reflux.core.net.EndpointSelector
import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.profile.AccountDevices
import dev.reflux.core.source.AddedAddress
import dev.reflux.core.source.AddressProblem
import dev.reflux.core.source.Connection
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionProblem
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.core.source.SourceConnector
import kotlinx.coroutines.CancellationException

/**
 * Signing in to a Jellyfin server from an address, a name, and a password. The password is used for the
 * one request that signs in and goes no further; what is kept is the server's access token.
 *
 * Each account signs in as a device of its own ([AccountDevices]), derived from [installation]: the server keeps
 * sessions and tokens per device, and Reflux finds its own playback session by that identity.
 */
class JellyfinConnector(
    private val http: HttpFetcher,
    /** This installation's own identifier, from which each account's device identity is derived. */
    private val installation: String,
    private val deviceName: String = "Reflux",
) : SourceConnector {
    override val type: String = JellyfinSource.TYPE
    override val kind: ConnectionKind = ConnectionKind.SERVER
    override val product: String = "Jellyfin"
    override val addressExample: String = "http://192.168.1.10:8096"
    override val anonymous: Boolean = false

    /** SEC-04: a bounded web address of the form people type, nothing else (no other scheme, no credentials in it). */
    override fun accepts(address: String): Boolean = WebAddress.parse(address) != null

    override suspend fun connect(request: ConnectionRequest): Connection {
        val url = JellyfinSource.normalizeUrl(request.address)
        if (!address.matches(url) || WebAddress.parse(url, defaultScheme = null) == null) return Connection.Failed(ConnectionProblem.INVALID_ADDRESS)
        val username = request.username?.takeIf { it.isNotBlank() } ?: return Connection.Failed(ConnectionProblem.SIGN_IN_REQUIRED)
        val (credentials, serverName) = try {
            JellyfinSource.signIn(url, username, request.password.orEmpty(), http, AccountDevices.id(installation, type, url, username), deviceName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: JellyfinException) {
            return Connection.Failed(problemOf(e), e.message)
        } catch (e: Exception) {
            return Connection.Failed(ConnectionProblem.UNKNOWN, e.message)
        }
        return Connection.Established(JellyfinSource(credentials, http, nameOf(serverName), deviceName), credentials.encode())
    }

    override fun excludedSections(config: String): Set<String> = JellyfinCredentials.decode(config)?.excludedLibraries.orEmpty()

    override fun withoutExcludedSections(config: String): String? =
        JellyfinCredentials.decode(config)?.takeIf { it.excludedLibraries.isNotEmpty() }?.copy(excludedLibraries = emptySet())?.encode()

    override fun describe(config: String): ConnectionRequest? =
        JellyfinCredentials.decode(config)?.let { ConnectionRequest(it.serverUrl, it.userName) }

    /** Every Jellyfin connection is one user's: the server's own user ID. */
    override fun account(config: String): String? = JellyfinCredentials.decode(config)?.userId

    /** Ends the session of [config]'s access token, and no other (see [JellyfinSource.signOut]). */
    override suspend fun signOut(config: String, keeping: String?): Boolean {
        val credentials = JellyfinCredentials.decode(config) ?: return false
        // A server may hand the same token out again to a sign-in from this device; ending it would end both.
        if (keeping?.let(JellyfinCredentials::decode)?.let { it.serverId == credentials.serverId && it.accessToken == credentials.accessToken } == true) return false
        JellyfinSource.signOut(credentials, http, deviceName)
        return true
    }

    override fun addresses(config: String): List<String> = JellyfinCredentials.decode(config)?.addresses.orEmpty()

    /**
     * A sign-in at another address of the server and account [existing] connects to adds that address (B-003). The new
     * sign-in's token and device are the ones kept (it has just been accepted; the old session is ended as a replaced
     * one is), with every address of both, the home network's first. Another server or another user is not combined.
     */
    override fun combine(existing: String, established: String): String {
        val old = JellyfinCredentials.decode(existing) ?: return established
        val new = JellyfinCredentials.decode(established) ?: return established
        if (old.serverId != new.serverId || old.userId != new.userId) return established
        return new.at(old.addresses + new.addresses).encode()
    }

    override val severalAddresses: Boolean get() = true

    override suspend fun withAddress(config: String, address: String): AddedAddress {
        val credentials = JellyfinCredentials.decode(config) ?: return AddedAddress.Refused(AddressProblem.UNKNOWN, detail = "unreadable connection")
        val url = JellyfinSource.normalizeUrl(address)
        val typed = WebAddress.parse(url, defaultScheme = null)
        if (!Companion.address.matches(url) || typed == null) return AddedAddress.Refused(AddressProblem.INVALID_ADDRESS)
        if (credentials.addresses.any { EndpointSelector.same(it) == EndpointSelector.same(url) }) return AddedAddress.Refused(AddressProblem.KNOWN)
        return JellyfinAddressProof(http, deviceName).ask(credentials, url)
    }

    override fun withoutAddress(config: String, address: String): String? {
        val credentials = JellyfinCredentials.decode(config) ?: return null
        val left = credentials.addresses.filterNot { EndpointSelector.same(it) == EndpointSelector.same(address) }
        if (left.isEmpty() || left.size == credentials.addresses.size) return null
        return credentials.at(left).encode()
    }

    internal companion object {
        private val address = Regex("""^https?://[^\s/?#@]+(/[^\s?#]*)?$""", RegexOption.IGNORE_CASE)

        /**
         * What the server calls itself, unless that is not a name: a server in a container is called by the
         * container's generated host name ("4f2331b42400") unless someone named it, and that says nothing.
         */
        fun nameOf(serverName: String?): String =
            serverName?.trim()?.takeUnless { it.isEmpty() || generatedHost.matches(it) } ?: "Jellyfin"

        private val generatedHost = Regex("""^[0-9a-f]{12}$""")

        /**
         * A wrong password is the server's 401. Anything else that is not Jellyfin's answer means the
         * address leads somewhere, but not to a Jellyfin server.
         */
        fun problemOf(e: JellyfinException): ConnectionProblem = when {
            e.status == 401 -> ConnectionProblem.AUTHENTICATION
            e.status == 403 -> ConnectionProblem.PERMISSION_DENIED
            e.status != null && e.status >= 500 -> ConnectionProblem.SERVER_ERROR
            e.status != null -> ConnectionProblem.NOT_FOUND
            e.cause != null -> ConnectionProblem.UNREACHABLE
            else -> ConnectionProblem.NOT_FOUND
        }
    }
}
