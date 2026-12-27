package dev.reflux.core.source

/** What the user is connecting to, in their terms. Which adapter serves it is not their concern. */
enum class ConnectionKind {
    /** A media server that already knows what its media is and who is watching. */
    SERVER,

    /** A folder shared on the network, by a computer, a NAS, or web storage. */
    SHARE,
}

/** What the user fills in to connect. [username] and [password] are null when left empty. */
data class ConnectionRequest(val address: String, val username: String? = null, val password: String? = null)

/** Why a connection could not be made, in terms of what the user can do about it. */
enum class ConnectionProblem {
    /** What was typed is not an address of this kind. Nothing was contacted. */
    INVALID_ADDRESS,

    /** Nothing answered: the device is off, on another network, or the address is wrong. */
    UNREACHABLE,

    /** Something answered, but it is not what was asked for: no such server, or no such shared folder. */
    NOT_FOUND,

    /** It needs a name and password, and none was given. */
    SIGN_IN_REQUIRED,

    /** The name or password was not accepted. */
    AUTHENTICATION,

    /** The account is known but may not read this. */
    PERMISSION_DENIED,

    /** It answered, and could not serve the request (a server that is starting up, or failing). */
    SERVER_ERROR,

    /**
     * Signing in worked, but the connection could not be kept in the system's secure storage (a keyring that is not set up,
     * is locked, or was not answered when it asked for its password), so it was not kept at all.
     */
    SECURE_STORAGE,

    /** Signing in worked, but not to the server and account this was to be another address of. Nothing was changed. */
    ANOTHER_ACCOUNT,
    UNKNOWN,
}

/** Why an address was not added to a source, in terms of what the user can do about it. */
enum class AddressProblem {
    /** What was typed is not an address of this kind. Nothing was contacted. */
    INVALID_ADDRESS,

    /** The source is reached there already. */
    KNOWN,

    /** Nothing answered there. */
    UNREACHABLE,

    /** It only sends on to somewhere else, which was not followed ([AddedAddress.Refused.leadsTo]). */
    LEADS_ELSEWHERE,

    /** Something answered, but not a server of this kind. */
    NOT_FOUND,

    /** A server of this kind, and not this one: by what it says of itself, or because it did not know what this one knows. */
    ANOTHER_SERVER,

    /** None of the addresses the source has answers now, so there is nothing to compare the new one with. Signing in there still adds it. */
    HOME_AWAY,

    /** The server offers no way to tell without a sign-in. Signing in there still adds it. */
    CANNOT_TELL,

    /** The connection could not be kept in the system's secure storage. */
    SECURE_STORAGE,
    UNKNOWN,
}

/** What came of adding an address to a source without signing in there. */
sealed interface AddedAddress {
    /** It is the same server: [config] is the connection with the address in it. */
    class Added(val config: String) : AddedAddress

    /** [detail] is for diagnostics, never for the screen, and carries no credentials. */
    data class Refused(val problem: AddressProblem, val leadsTo: String? = null, val detail: String? = null) : AddedAddress
}

/** What came of trying to connect. */
sealed interface Connection {
    /**
     * It worked. [source] is ready to use, and [config] is what recreates it later (see `SourceRegistry`).
     * A password that was only needed to sign in is not part of it.
     */
    class Established(val source: MediaSource, val config: String) : Connection

    /** [detail] is for diagnostics, never for the screen, and carries no credentials. */
    data class Failed(val problem: ConnectionProblem, val detail: String? = null) : Connection
}

/**
 * How a kind of source is added by someone typing an address: the one thing every adapter that is reached
 * over a network has to offer for the experience layer to set it up, without that layer knowing the adapter.
 *
 * A connector validates, contacts, and signs in; it registers nothing. A platform offers the connectors it
 * has; one that is not offered is simply a kind of source that cannot be added there.
 */
interface SourceConnector {
    /** The adapter type its sources carry (see [SourceDescriptor.type]). */
    val type: String

    val kind: ConnectionKind

    /** The product's own name where it has one ("Jellyfin"); null for something generic, such as a shared folder. */
    val product: String?

    /** An address as a user would type one, to show what is expected. */
    val addressExample: String

    /** Whether a connection can be made without a name and password. */
    val anonymous: Boolean

    /** Whether [address] is of the form this connector handles. Decides between connectors of one [kind]. */
    fun accepts(address: String): Boolean

    /** Never throws for anything a user can cause: every such outcome is a [Connection.Failed]. */
    suspend fun connect(request: ConnectionRequest): Connection

    /** What a stored [config] connects to, for showing it and for changing it. Never the password or a token. */
    fun describe(config: String): ConnectionRequest?

    /**
     * Whose account [config] signs in as, when it is one person's account on a server (a Jellyfin user, a Plex
     * account or token): such a connection belongs to the profile that made it and is never seen by another
     * (docs/product/WATCH_STATE.md, "Profiles"). Null for a connection everyone on the device shares: a folder, a share,
     * a server that lets the local network in without signing in. Never a password or a token.
     */
    fun account(config: String): String? = null

    /**
     * Libraries a connection stored before M3 left out of reading altogether. Inclusion now belongs to the library
     * (docs/product/NAVIGATION.md), so these are moved there once and cleared with [withoutExcludedSections].
     */
    fun excludedSections(config: String): Set<String> = emptySet()

    /** [config] without the libraries it used to leave out (see [excludedSections]); null when nothing changes. */
    fun withoutExcludedSections(config: String): String? = null

    /**
     * Ends what [config] signed in to on the other side, so that what it holds stops working there: this
     * device's session on a server, and nothing else of the account's. Returns false when there is nothing
     * of the kind to end (the default: a share keeps no session). [keeping] is a connection that stays in
     * use; whatever it shares with [config] is left open.
     *
     * Throws when it could not be confirmed (unreachable, refused, an unexpected answer).
     */
    suspend fun signOut(config: String, keeping: String? = null): Boolean = false

    /** Every address [config] reaches its server at, most preferred first: one, for most connections. */
    fun addresses(config: String): List<String> = listOfNotNull(describe(config)?.address)

    /**
     * The one connection to keep when [established], a new sign-in, is to the account [existing] already connects
     * to: by default the new one, replacing the old. A connector whose servers can be reached at several addresses
     * keeps [existing]'s addresses with it, so that signing in at a second address adds it rather than losing the
     * first (B-003). Never a second source: the account is one.
     */
    fun combine(existing: String, established: String): String = established

    /** Whether a source of this type can be reached at more than one address. */
    val severalAddresses: Boolean get() = false

    /**
     * [config] reaching its server at [address] as well, without signing in there. What proves who is signed in is not sent to
     * [address], or to anywhere it leads, before that has shown it is the server [config] is already signed in to; what the
     * address says of itself is not enough, since anyone can say it. Never throws for anything a user or a server can cause.
     */
    suspend fun withAddress(config: String, address: String): AddedAddress = AddedAddress.Refused(AddressProblem.CANNOT_TELL)

    /** [config] reaching its server at every address but [address]; null when that would leave none, or it has one. */
    fun withoutAddress(config: String, address: String): String? = null
}

/** A source reached at several addresses of one server (B-003): what is known of each, most preferred first. */
interface MultiAddressSource {
    fun addressHealth(): List<dev.reflux.core.net.EndpointHealth>
}

/** What a part of a source holds, in the user's terms. */
enum class SectionKind { MOVIES, SHOWS, MIXED }

/** A part of a source that can be included or left out on its own, such as one of a media server's libraries. */
data class SourceSection(val id: String, val name: String, val kind: SectionKind)

/**
 * A source made of libraries (a media server's). Every library is read, so each can be browsed on its own;
 * which of them take part in the unified library is the library's to decide, never the adapter's
 * (docs/product/NAVIGATION.md). A catalog source says which library each entry is in ([CatalogEntry.section]).
 */
interface SectionedSource : MediaSource {
    /** The libraries there are now. Throws [SourceUnavailableException] when the source cannot be reached. */
    suspend fun sections(): List<SourceSection>
}
