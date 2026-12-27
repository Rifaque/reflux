package dev.reflux.ui.state

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.reflux.core.model.Availability
import dev.reflux.core.model.SourceId
import dev.reflux.core.net.LocalNetworkAccess
import dev.reflux.core.source.AddedAddress
import dev.reflux.core.source.AddressProblem
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionProblem
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.library.ConnectResult
import dev.reflux.library.Library
import dev.reflux.library.SourceConnections
import dev.reflux.library.SourceRecord
import dev.reflux.library.currentTime
import dev.reflux.library.SourceLibrary
import dev.reflux.library.inclusion
import dev.reflux.library.sourceContents
import dev.reflux.library.userSources
import dev.reflux.library.activeProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext

/** One source as the sources page shows it: what it is and whether it is there, then what there is to know. */
@Immutable
data class SourceRow(
    val id: SourceId,
    val name: String,
    /** "Folder", "Jellyfin", "Network share". */
    val kindLabel: String,
    /** Null for a folder, which is not connected by address. */
    val kind: ConnectionKind?,
    val connected: Boolean,
    /** "12 movies · 3 shows". */
    val contents: String?,
    /** "Updated 5 minutes ago", or when it was last there. */
    val updated: String?,
    /** Where it is, as it would be typed, without any password. */
    val address: String?,
    val account: String?,
    /** Every address of its server where it can have more than one (B-003), most preferred first: the one in use is marked. */
    val addresses: List<SourceAddress> = emptyList(),
    /** Made of libraries (a server's), whether or not they have been read yet. */
    val sectioned: Boolean = false,
    /** Not asked yet, or it missed one check: neither there nor away (PERF-05). */
    val checking: Boolean = false,
    /** It answered, and no longer accepts Reflux's sign-in. */
    val signInRequired: Boolean = false,
    /** Its own switch: whether it takes part in the unified library. */
    val included: Boolean = true,
    /** Its libraries as last read, each with its own switch. */
    val libraries: List<SourceLibrary> = emptyList(),
    /** On, with every library off: it contributes nothing, which is said. */
    val noLibraryIncluded: Boolean = false,
    /** Its stored settings could not be opened at start, so Reflux has nothing to reach it with (B-196). */
    val notMade: Boolean = false,
    /** Its sign-in lies in the library as an earlier version wrote it, with nowhere secure to move it (B-303). */
    val keptOpen: Boolean = false,
    /** Its [dev.reflux.library.SourceRecord.type], for the mark it is drawn with. */
    val type: String? = null,
) {
    /** What it is to the unified library, in words, when that is anything but "in it". */
    val inclusionLabel: String?
        get() = when {
            !included -> "Not in your library"
            noLibraryIncluded -> "No libraries in your library"
            else -> null
        }

    /** Whether it is there, in words. */
    val statusLabel: String
        get() = when {
            signInRequired -> "Sign in again"
            checking -> "Checking…"
            !connected -> if (kind == null) "Not connected" else "Can't be reached"
            else -> contents ?: if (kind == null) "On this device" else "Connected"
        }
}

/** Every source, in the order they were added, and whether anything can be connected by address here. */
@Immutable
data class SourcesModel(val rows: List<SourceRow>, val canConnect: Boolean)

/** One of a server's addresses, and whether Reflux reaches it there now. */
@Immutable
data class SourceAddress(val address: String, val inUse: Boolean)

/** The names of the sources that are reached, or may be, at an address of the home network. */
internal fun Library.homeNetworkSources(connections: SourceConnections?): List<String> = if (connections == null) emptyList() else userSources().filter { record ->
    val known = connections.addresses(record.id).ifEmpty { listOfNotNull(connections.describe(record)?.request?.address) }
    known.any(LocalNetworkAccess::atHome)
}.map { it.displayName }

internal fun Library.sourcesModel(
    connections: SourceConnections?,
    /** The live adapter of a source, for which of its addresses is in use. */
    adapters: (SourceId) -> dev.reflux.core.source.MediaSource? = { null },
): SourcesModel {
    val now = currentTime()
    return SourcesModel(
        rows = userSources().map { record ->
            val info = connections?.describe(record)
            val contents = sourceContents(record.id)
            val inclusion = inclusion(record.id)
            SourceRow(
                id = record.id,
                name = record.displayName,
                kindLabel = when (info?.kind) {
                    ConnectionKind.SERVER -> info.product ?: "Media server"
                    ConnectionKind.SHARE -> "Network share"
                    null -> "Folder"
                },
                kind = info?.kind,
                connected = record.availability != Availability.UNAVAILABLE,
                checking = record.availability == Availability.UNKNOWN || (!askedOf(record.id) && adapters(record.id) != null),
                contents = Formatting.contents(contents.movies, contents.shows),
                updated = record.lastScanAtEpochMs?.let { "${if (record.availability == Availability.UNAVAILABLE) "Last updated" else "Updated"} ${Formatting.ago(now - it)}" }
                    ?: record.lastAvailableAtEpochMs?.let { "Last connected ${Formatting.ago(now - it)}" },
                address = info?.request?.address,
                account = info?.request?.username,
                addresses = connections?.addresses(record.id)?.takeIf { it.size > 1 || (it.isNotEmpty() && connections.severalAddresses(record.id)) }?.let { all ->
                    val inUse = (adapters(record.id) as? dev.reflux.core.source.MultiAddressSource)?.addressHealth()?.firstOrNull { it.inUse }?.address
                    all.map { SourceAddress(it, it == inUse) }
                }.orEmpty(),
                sectioned = connections?.sectioned(record.id) == true || inclusion?.libraries?.isNotEmpty() == true,
                signInRequired = record.signInRequired,
                included = record.included,
                libraries = inclusion?.libraries.orEmpty(),
                noLibraryIncluded = inclusion?.noLibraryIncluded == true,
                notMade = record.availability == Availability.UNAVAILABLE && !record.signInRequired && adapters(record.id) == null,
                keptOpen = connections?.keptOpen(record) == true,
                type = record.type,
            )
        },
        canConnect = connections?.kinds?.isNotEmpty() == true,
    )
}

internal fun Formatting.contents(movies: Int, shows: Int): String? = listOfNotNull(
    movies.takeIf { it > 0 }?.let { if (it == 1) "1 movie" else "$it movies" },
    shows.takeIf { it > 0 }?.let { if (it == 1) "1 show" else "$it shows" },
).joinToString(" · ").ifEmpty { null }

/** How long ago, in the words a person would use. */
internal fun Formatting.ago(ms: Long): String {
    val minutes = ms / 60_000
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> if (minutes == 1L) "a minute ago" else "$minutes minutes ago"
        minutes < 24 * 60 -> (minutes / 60).let { if (it == 1L) "an hour ago" else "$it hours ago" }
        else -> (minutes / (24 * 60)).let { if (it == 1L) "yesterday" else "$it days ago" }
    }
}

/**
 * Connecting a server or a network share: what has been typed, whether it is being tried, and what went
 * wrong. The password lives here only for as long as the form does.
 */
@Stable
class SourceSetup internal constructor(
    private val app: AppState,
    private val connections: SourceConnections,
    val kind: ConnectionKind,
    /** The source being signed in to again or changed, if this is not a new one. */
    val editing: SourceRecord?,
    /** The product chosen, where there is more than one of [kind] (Jellyfin, Plex); a source signed in to again keeps its own. */
    val type: String? = editing?.type,
    /** Another address of [editing]'s server, which needs no sign-in where the server can be told by itself ([SourceConnections.addAddress]). */
    val adding: Boolean = false,
) {
    /** Whether the name and password are asked for: always, but for another address, until that turns out to need them. */
    var signsIn by mutableStateOf(!adding)
        private set

    /** Why another address needs a sign-in after all. */
    var whySignIn: String? by mutableStateOf(null)
        private set

    /** Where the address typed sends on to, when that is an address to use instead. */
    var leadsTo: String? by mutableStateOf(null)
        private set

    private val known = editing?.let { connections.describe(it)?.request }

    var address by mutableStateOf(known?.address.orEmpty().takeUnless { adding }.orEmpty())
    var username by mutableStateOf(known?.username.orEmpty())
    var password by mutableStateOf("")

    private val chosen = type?.let(connections::connector)

    /** The product being connected to, when there is one ("Jellyfin", "Plex"). */
    val product: String? = chosen?.product
        ?: connections.connectors.filter { it.kind == kind }.let { of -> of.singleOrNull()?.product ?: of.firstNotNullOfOrNull { it.product }.takeIf { kind == ConnectionKind.SERVER } }

    /** Addresses that show what is expected. */
    val examples: List<String> = chosen?.let { listOf(it.addressExample) } ?: connections.examples(kind)

    /** Whether a name and password may be left out. */
    val anonymous: Boolean = chosen?.anonymous ?: connections.connectors.any { it.kind == kind && it.anonymous }

    var connecting by mutableStateOf(false)
        private set

    /** What went wrong last time, in the user's words; null when nothing did. */
    var problem: String? by mutableStateOf(null)
        private set

    /** Which field [problem] is about, so the form can point there. */
    var problemField: Field? by mutableStateOf(null)
        private set

    /** Whether it was a home address that did not answer: where the system keeps Reflux from the home network, the form then says so. */
    var homeNetworkClosed by mutableStateOf(false)
        private set

    /** Counts each time the form was sent and something in it was wrong: the same mistake twice is said twice. */
    var refusals by mutableStateOf(0)
        private set

    enum class Field { ADDRESS, USERNAME, PASSWORD }

    fun connect(): Job = app.attempt(Problems.connection(ConnectionProblem.UNKNOWN, kind, product, examples)) {
        if (connecting) return@attempt
        val missing = when {
            address.isBlank() -> Field.ADDRESS
            signsIn && !anonymous && username.isBlank() -> Field.USERNAME
            else -> null
        }
        if (missing != null) {
            problemField = missing
            problem = if (missing == Field.ADDRESS) Problems.ENTER_ADDRESS else Problems.ENTER_USERNAME
            refusals++
            return@attempt
        }
        connecting = true
        problem = null
        problemField = null
        homeNetworkClosed = false
        leadsTo = null
        // The form has said why (SRC-10). Refused, the address is tried all the same: a VPN may lead there.
        if (app.platform.homeNetwork?.state == LocalNetworkAccess.State.ASKABLE && LocalNetworkAccess.atHome(address)) {
            var answered = false
            try {
                app.askForHomeNetwork()
                answered = true
            } finally {
                if (!answered) connecting = false
            }
        }
        if (!signsIn && editing != null) return@attempt add(editing)
        val result = try {
            val request = ConnectionRequest(address.trim(), username.trim().ifEmpty { null }, password.ifEmpty { null })
            withContext(app.background) { connections.connecting(kind, request, replacing = editing?.id, type = type?.takeIf { editing == null }, another = editing?.id?.takeIf { adding }).first }
        } finally {
            connecting = false
        }
        when (result) {
            is ConnectResult.Connected -> {
                password = ""
                if (adding) app.addressAdded(result.sourceId, result.name, address.trim()) else app.sourceConnected(result.sourceId, result.name, result.updated)
            }
            is ConnectResult.InAnotherProfile -> {
                problem = "This account is already signed in on this device, in ${result.profileName}'s profile. Each account belongs to one profile."
                problemField = Field.USERNAME
                refusals++
            }
            is ConnectResult.Failed -> {
                problem = Problems.connection(result.problem, kind, product, examples)
                problemField = when (result.problem) {
                    ConnectionProblem.SIGN_IN_REQUIRED -> Field.USERNAME
                    ConnectionProblem.AUTHENTICATION -> Field.PASSWORD
                    ConnectionProblem.INVALID_ADDRESS, ConnectionProblem.UNREACHABLE, ConnectionProblem.NOT_FOUND, ConnectionProblem.ANOTHER_ACCOUNT -> Field.ADDRESS
                    else -> null
                }
                homeNetworkClosed = result.problem == ConnectionProblem.UNREACHABLE && LocalNetworkAccess.atHome(address)
                refusals++
            }
        }
    }

    /** Adds the address without signing in, where it proves to be the same server; where that cannot be told, asks for the sign-in. */
    private suspend fun add(to: SourceRecord) {
        val typed = address.trim()
        val refused = try {
            withContext(app.background) { connections.addAddress(to.id, typed) }
        } finally {
            connecting = false
        }
        if (refused == null) return app.addressAdded(to.id, to.displayName, typed)
        if (refused.problem == AddressProblem.HOME_AWAY || refused.problem == AddressProblem.CANNOT_TELL) {
            whySignIn = Problems.address(refused, to.displayName, kind, product, examples)
            signsIn = true
            return
        }
        problem = Problems.address(refused, to.displayName, kind, product, examples)
        problemField = Field.ADDRESS.takeUnless { refused.problem == AddressProblem.SECURE_STORAGE || refused.problem == AddressProblem.UNKNOWN }
        leadsTo = refused.leadsTo
        homeNetworkClosed = refused.problem == AddressProblem.UNREACHABLE && LocalNetworkAccess.atHome(typed)
        refusals++
    }
}

/** Why another address of [name] was not added, or needs a sign-in after all. */
internal fun Problems.address(refused: AddedAddress.Refused, name: String, kind: ConnectionKind, product: String?, examples: List<String>): String = when (refused.problem) {
    AddressProblem.INVALID_ADDRESS -> connection(ConnectionProblem.INVALID_ADDRESS, kind, product, examples)
    AddressProblem.KNOWN -> "$name is reached at that address already."
    AddressProblem.UNREACHABLE -> "Nothing answered at that address from here. Check it, and that this device can reach it now."
    AddressProblem.LEADS_ELSEWHERE -> if (refused.leadsTo != null) "That address only sends on to ${refused.leadsTo}." else "That address sends on to another page, so it can't be used."
    AddressProblem.NOT_FOUND -> connection(ConnectionProblem.NOT_FOUND, kind, product, examples)
    AddressProblem.ANOTHER_SERVER -> "Something answered at that address, but it isn't $name. Nothing was added, and your sign-in wasn't sent there."
    AddressProblem.HOME_AWAY -> "$name doesn't answer at the address Reflux knows, so there is nothing to compare this one with. Sign in there to add it."
    AddressProblem.CANNOT_TELL -> "Quick Connect, which Reflux uses to tell that this is the same server, isn't available on $name. Sign in there to add the address."
    AddressProblem.SECURE_STORAGE -> "This device's secure storage didn't keep the change, so the address wasn't added. Try again."
    AddressProblem.UNKNOWN -> "The address couldn't be added. Try again, and if it keeps happening, the details are in Reflux's log."
}

internal fun Problems.connection(problem: ConnectionProblem, kind: ConnectionKind, product: String?, examples: List<String>): String {
    val server = kind == ConnectionKind.SERVER
    val thing = if (server) "the server" else "the computer or NAS"
    return when (problem) {
        ConnectionProblem.INVALID_ADDRESS ->
            (if (server) "That isn't a server address Reflux can use." else "That isn't a share address Reflux can open here.") +
                examples.takeIf { it.isNotEmpty() }?.let { " It looks like ${it.joinToString(" or ")}." }.orEmpty()
        ConnectionProblem.UNREACHABLE ->
            "Nothing answered at that address. Check that $thing is switched on and on the same network as this device, and that the address is right."
        ConnectionProblem.NOT_FOUND ->
            if (server) "Something answered at that address, but it isn't ${product?.let { "a $it server" } ?: "a media server"}. Check the address and its port."
            else "Reflux reached it, but couldn't find that shared folder. Check the folder's name."
        ConnectionProblem.SIGN_IN_REQUIRED -> when {
            product == "Plex" -> "This Plex server asks you to sign in. Enter your Plex account and password, or a Plex token as the password."
            server -> "Enter the user name and password you use for this server."
            else -> "This share needs a user name and password."
        }
        ConnectionProblem.AUTHENTICATION -> if (product == "Plex") "Plex didn't accept that account, password, or token." else "That user name or password wasn't accepted."
        ConnectionProblem.PERMISSION_DENIED -> "This account isn't allowed to read that. Check its permissions on $thing."
        ConnectionProblem.SERVER_ERROR -> "The server answered but couldn't sign you in right now. It may still be starting up; try again in a moment."
        ConnectionProblem.SECURE_STORAGE ->
            "Signed in, but this device's secure storage didn't keep the sign-in, so it wasn't saved. If your keyring asked for a " +
                "password, answer it and try again. If nothing asked, set up a keyring (on GNOME, in Passwords and Keys) and try again."
        ConnectionProblem.ANOTHER_ACCOUNT -> "That is another server or another account, so it wasn't added. Nothing was changed."
        ConnectionProblem.UNKNOWN -> "That couldn't be connected. Try again, and if it keeps happening, the details are in Reflux's log."
    }
}

/**
 * Who the open profile is already signed in as on the server at [address] (of [type]), when that is someone other than
 * [username]: signing in replaces nobody's but this profile's, so the form says so, and that another person wants a
 * profile of their own (docs/product/WATCH_STATE.md, "Profiles").
 */
internal fun Library.otherAccountOfThisProfile(connections: SourceConnections, type: String?, address: String, username: String): String? {
    if (address.isBlank() || username.isBlank()) return null
    val profile = activeProfile()
    val wanted = address.trim().trimEnd('/').lowercase()
    return userSources().asSequence()
        .filter { it.profileId == profile && (type == null || it.type == type) }
        .mapNotNull { connections.describe(it)?.request }
        .firstOrNull { it.address.trim().trimEnd('/').lowercase() == wanted && !it.username.equals(username.trim(), ignoreCase = true) }
        ?.username
}

