package dev.reflux.library

import dev.reflux.core.model.SourceId
import dev.reflux.core.source.AddedAddress
import dev.reflux.core.source.AddressProblem
import dev.reflux.core.source.Connection
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionProblem
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.core.source.SectionedSource
import dev.reflux.core.source.SourceConnector
import dev.reflux.core.source.WatchStateSyncSource
import dev.reflux.core.source.CatalogSource

import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.CoroutineContext

/** What came of connecting a server or a share. */
sealed interface ConnectResult {
    /** It is a source now. [updated] when it already was one and was only signed in again or changed. */
    data class Connected(val sourceId: SourceId, val name: String, val updated: Boolean) : ConnectResult

    data class Failed(val problem: ConnectionProblem) : ConnectResult

    /**
     * The account is already signed in on this device, in profile [profileName]: an account is one viewer's, so
     * another profile cannot share it (docs/product/WATCH_STATE.md, "Profiles"). Nothing was added; the sign-in just made
     * was ended again.
     */
    data class InAnotherProfile(val profileName: String) : ConnectResult
}

/** What came of asking the other side to end a connection that was removed or replaced. */
enum class SignOut {
    /** The other side ended it, or already no longer accepted it. */
    ENDED,

    /**
     * Not confirmed: the other side was not reached in time, refused, or answered something unexpected. The
     * connection is forgotten here all the same; the other side may go on listing this device until it
     * expires the session itself.
     */
    UNCONFIRMED,

    /** There was nothing to end: a folder, or a share, which keeps no session. */
    NONE,
}

/** A source as its connection describes it: what kind of thing it is, and where (never with a password). */
data class SourceConnectionInfo(val kind: ConnectionKind, val product: String?, val request: ConnectionRequest?)

/**
 * Keeps what a connection needs (tokens, passwords) out of the library database, where the platform can:
 * on Android, encrypted with a key in the system's keystore; on a desktop, in the system's own credential
 * store, with only a reference left in the database. [open] also accepts what was stored before sealing
 * existed, and [ConfigSeal.sealStored] moves that into the seal. Adapters only ever see the opened form, and
 * nothing in the Media Core sees either.
 *
 * Failing to seal throws: a connection is then not kept at all, rather than kept in the open.
 */
interface ConfigSeal {
    /** Keeps [config], the connection of source [id], and returns what the database stores in its place. */
    fun seal(id: SourceId, config: String): String

    /** The connection [stored] stands for. Something that can no longer be opened opens as nothing. */
    fun open(id: SourceId, stored: String): String

    /** Whether [stored] is already sealed, as opposed to kept from before sealing existed. */
    fun sealed(stored: String): Boolean

    /** Whether [stored] is a connection as it is, token or password included, that anyone who can read the library can use. */
    fun inTheOpen(stored: String): Boolean = stored.isNotEmpty() && !sealed(stored)

    /** Lets go of whatever was kept for [id], when the source is removed. */
    fun forget(id: SourceId) {}

    /**
     * Whether the last [open] of [id] opened as nothing because the store could not be asked (a keyring that is locked or
     * does not answer), as opposed to holding nothing, or something incomplete, for it. Such a connection is not lost.
     */
    fun couldNotRead(id: SourceId): Boolean = false

    /**
     * Whether what is sealed is still there after Reflux restarts. False where the platform has no secure store and new
     * connections are kept for the session only (A-09: a Linux desktop without a Secret Service): a sign-in then lasts
     * until Reflux closes, and the connect screen says so.
     */
    val keepsAcrossRestarts: Boolean get() = true

    /** Stored as it is; used where the platform has nothing better (see docs/release/RELEASE.md). */
    object None : ConfigSeal {
        override fun seal(id: SourceId, config: String) = config
        override fun open(id: SourceId, stored: String) = stored
        override fun sealed(stored: String) = true
    }
}

/** How many movies and shows a source holds. */
data class SourceContents(val movies: Int, val shows: Int)

fun Library.sourceContents(id: SourceId): SourceContents =
    queries.sourceContents(id.value).executeAsOne().let { SourceContents(it.movies.toInt(), it.shows.toInt()) }

/** The library's clock, for saying how long ago something happened. */
fun Library.currentTime(): Long = now()

/**
 * Adding sources that are reached by an address: servers and network shares. The platform supplies the
 * connectors it has; this decides which one an address is for, and turns a connection into a source the
 * library keeps and the registry can use. Nothing here knows any adapter.
 */
class SourceConnections(
    private val library: Library,
    private val registry: SourceRegistry,
    val connectors: List<SourceConnector>,
    private val report: (String, Throwable?) -> Unit = { _, _ -> },
    private val seal: ConfigSeal = ConfigSeal.None,
    /** Where signing out runs: on its own, so that nothing waits for a server that does not answer. */
    signOutContext: CoroutineContext = Dispatchers.Default,
    /** How long a sign-out is given before it is left unconfirmed. */
    private val signOutWithinMs: Long = SIGN_OUT_WITHIN_MS,
    /** Told after a connection kept in the open ([ConfigSeal.inTheOpen]) was replaced or removed, to take it out of the files too. */
    private val leftTheOpen: () -> Unit = {},
) {
    private val signOuts = CoroutineScope(SupervisorJob() + signOutContext)

    /**
     * Held while a connection is given to the seal and the library told. A move ([sealStored]) can wait minutes for a keyring
     * while Reflux is in use (B-382): without this, a sign-in made meanwhile could be replaced in the keyring by the old one.
     */
    private val sealing = kotlinx.coroutines.sync.Mutex()

    /** Whether a sign-in made now is kept when Reflux restarts ([ConfigSeal.keepsAcrossRestarts]). */
    val keepsSignIns: Boolean get() = seal.keepsAcrossRestarts

    /** The kinds of thing that can be connected here, in the order they are offered. */
    val kinds: List<ConnectionKind> get() = ConnectionKind.entries.filter { kind -> connectors.any { it.kind == kind } }

    fun connector(type: String): SourceConnector? = connectors.firstOrNull { it.type == type }

    /** The connector of [kind] that handles [address], or null when none does. */
    fun route(kind: ConnectionKind, address: String): SourceConnector? = connectors.firstOrNull { it.kind == kind && it.accepts(address) }

    /** The products of [kind] that can be connected here, each its own choice ("Jellyfin", "Plex"), in order. */
    fun products(kind: ConnectionKind): List<SourceConnector> = connectors.filter { it.kind == kind && it.product != null }

    /** Addresses that show what can be typed for [kind]. */
    fun examples(kind: ConnectionKind): List<String> = connectors.filter { it.kind == kind }.map { it.addressExample }

    /** Null for sources that are not connected by address (folders, downloads). */
    fun describe(record: SourceRecord): SourceConnectionInfo? =
        connector(record.type)?.let { SourceConnectionInfo(it.kind, it.product, runCatching { it.describe(seal.open(record.id, record.config)) }.getOrNull()) }

    /**
     * Moves what was stored before sealing existed into the seal, so no secret stays in the open. Run once at
     * start, or, where the seal may ask the person first, once Reflux's window is shown. A connection the seal will not take is
     * left as it was, working, and the problem reported: it is never thrown away, and the library gives it up only once the seal
     * has it. With [asks], the first one refused ends it, so that the person is not asked again for each. Returns how many were moved.
     */
    fun sealStored(asks: Boolean = false): Int {
        var moved = 0
        for (id in library.sources().filter(::waitsForTheSeal).map { it.id }) {
            // Being signed in to at this moment: that puts it into the seal itself.
            if (!sealing.tryLock()) continue
            try {
                // As it is now: it may have been signed in to again, or removed, since.
                val record = library.source(id)?.takeIf(::waitsForTheSeal) ?: continue
                val stored = try {
                    seal.seal(id, record.config)
                } catch (e: Exception) {
                    report("The connection of a ${record.type} source could not be moved to secure storage; it is kept as it was", e)
                    if (asks) return moved
                    continue
                }
                val now = library.source(id)
                if (now == null) {
                    // Removed while the keyring was waited for: nothing of it stays there.
                    forget(id)
                    continue
                }
                library.queries.updateSourceConnection(now.displayName, now.locality.name, stored, id.value)
                moved++
            } finally {
                sealing.unlock()
            }
        }
        return moved
    }

    /** Whether [record]'s connection is in the library as it is, and the seal would take it ([sealStored]). */
    private fun waitsForTheSeal(record: SourceRecord): Boolean = connector(record.type) != null && !seal.sealed(record.config)

    /** Whether [sealStored] has work. */
    fun hasUnsealed(): Boolean = library.sources().any(::waitsForTheSeal)

    /**
     * Whether [record]'s sign-in lies in the library as it is because this device has nowhere secure to move it (A-09: an earlier
     * version wrote it on a Linux desktop without a keyring). It works until the person chooses; Sources says so.
     */
    fun keptOpen(record: SourceRecord): Boolean = !keepsSignIns && connector(record.type) != null && seal.inTheOpen(record.config)

    /**
     * What the database stores for [record] once its connection is [config], the same sign-in with something else about it changed.
     * One that is [keptOpen] stays so: kept for the session only, it would be gone at the next start without the person's word.
     */
    private fun resealed(record: SourceRecord, config: String): String = if (keptOpen(record)) config else seal.seal(record.id, config)

    /**
     * Forgets the sign-in of [id] that is [keptOpen], at the person's word: the source and everything read from it stay, and it
     * asks to be signed in to again. The server is asked to end the session, so that a copy of the library made earlier is worth
     * nothing either; the result says whether it did. Null when there is nothing of the kind to forget.
     */
    fun forgetOpen(id: SourceId): Deferred<SignOut>? {
        val record = library.source(id)?.takeIf(::keptOpen) ?: return null
        val departing = departing(id)
        // A reference to nothing, as one whose keyring entry is gone.
        val reference = seal.seal(id, "")
        library.database.transaction {
            library.queries.updateSourceConnection(record.displayName, record.locality.name, reference, id.value)
            library.queries.setSourceSignInRequired(id.value)
        }
        registry.unregister(id)
        leftTheOpen()
        return signOut(departing, keeping = null)
    }

    /**
     * Asks to be signed in to again for every source whose connection is kept sealed but cannot be opened whole (B-171): the
     * store has nothing for it, or something its connector cannot use, such as a server address without its token. Run once
     * at start, after [adoptProfiles]. The source, its library and its watch history stay, and so does what is stored: a
     * sign-in replaces it. One the store could not be asked for ([ConfigSeal.couldNotRead]) is left as it is, and is there
     * again once the keyring answers.
     */
    fun askForLostSignIns() {
        for (record in library.sources()) {
            val connector = connector(record.type) ?: continue
            if (record.signInRequired || !seal.sealed(record.config)) continue
            val config = runCatching { seal.open(record.id, record.config) }.getOrNull() ?: continue
            if (seal.couldNotRead(record.id)) continue
            if (config.isNotEmpty() && runCatching { connector.describe(config) }.getOrNull() != null) continue
            library.queries.setSourceSignInRequired(record.id.value)
            report("The connection of a ${record.type} source could not be opened whole from secure storage; it asks to be signed in to again", null)
        }
    }

    /** Whether a source's connection is waiting for a keyring that could not be asked (B-174, LINUX-01): [reconnectUnread] has work. */
    fun hasUnread(): Boolean = library.sources().any { seal.sealed(it.config) && seal.couldNotRead(it.id) }

    /**
     * Opens again the sources whose connection could not be read at start because the keyring was locked or did not answer
     * (B-174, AC-LINUX-01-1): once the keyring answers they connect without a restart. Returns the sources that are connected
     * now, for the caller to read again; a store that still does not answer leaves them as they are, to be asked later.
     */
    fun reconnectUnread(): List<SourceId> = library.sources()
        .filter { seal.sealed(it.config) && seal.couldNotRead(it.id) }
        .mapNotNull { record -> record.id.takeIf { registry.retry(record) { report(it, null) } != null } }

    /** What [record] connects with, opened. For the platform's source factories. */
    fun open(record: SourceRecord): String = seal.open(record.id, record.config)

    /**
     * Moves libraries a connection used to leave unread into the library's inclusion (docs/product/NAVIGATION.md): they
     * become excluded libraries, so the viewer's choice holds, and the connection reads every library again, so
     * each can be browsed. Run once at start, after [sealStored]; a connection that cannot be rewritten is left
     * working as it was and the problem reported. With [sealedOnly], one that still waits for [sealStored] is left until after it.
     */
    fun migrateExcludedSections(sealedOnly: Boolean = false) {
        for (record in library.sources()) {
            if (sealedOnly && waitsForTheSeal(record)) continue
            val connector = connector(record.type) ?: continue
            val config = runCatching { seal.open(record.id, record.config) }.getOrNull() ?: continue
            val excluded = connector.excludedSections(config).takeIf { it.isNotEmpty() } ?: continue
            val rewritten = connector.withoutExcludedSections(config) ?: continue
            val stored = try {
                resealed(record, rewritten)
            } catch (e: Exception) {
                report("A ${record.type} source's left-out libraries could not be moved to the library's choices", e)
                continue
            }
            library.excludeLibraries(record.id, excluded)
            library.queries.updateSourceConnection(record.displayName, record.locality.name, stored, record.id.value)
            registry.reload(record.copy(config = stored))
        }
    }

    /**
     * Brings sources from before profiles (M8) into the profile model, once (docs/product/WATCH_STATE.md, "Profiles"). Run at
     * start, after [migrateExcludedSections]:
     * - a server's address becomes a shared endpoint, so another profile can sign in to it without typing it;
     * - a connection that is nobody's account (a Plex server reached without signing in) becomes shared, with its
     *   watch state still compared with the profile it had;
     * - before M8 every account on a device shared one device identity: where two accounts are on the same server,
     *   all but the first are asked to sign in again, which gives each its own identity (AccountDevices).
     * Nothing is signed out, and no watch history moves.
     */
    fun adoptProfiles() {
        if (library.setting(PROFILES_ADOPTED) != null) return
        val firstOnServer = mutableSetOf<String>()
        for (record in library.sources()) {
            val connector = connector(record.type) ?: continue
            val config = runCatching { seal.open(record.id, record.config) }.getOrNull()?.takeIf { it.isNotEmpty() } ?: continue
            val request = runCatching { connector.describe(config) }.getOrNull()
            val account = runCatching { connector.account(config) }.getOrNull()
            val endpoint = if (connector.kind == ConnectionKind.SERVER && request != null) library.endpointFor(record.type, request.address, record.displayName) else record.endpointId
            val owner = if (account != null) record.profileId ?: library.activeProfile() else null
            val sync = library.syncProfileOf(record.id)
            library.queries.setSourceOwnership(endpoint, owner?.value, sync?.value, record.id.value)
            if (account != null && endpoint != null && !firstOnServer.add(endpoint)) library.queries.setSourceSignInRequired(record.id.value)
        }
        library.database.transaction { library.writer.recomputeLibraries() }
        library.setSetting(PROFILES_ADOPTED, "1")
    }

    /** Lets go of what was kept for a source that is being removed. */
    private fun forget(id: SourceId) {
        runCatching { seal.forget(id) }.onFailure { report("Secure storage did not let go of a removed source's connection", it) }
    }

    /**
     * Removes [id] and what Reflux derived from it, and lets go of its connection; watch history stays with
     * its works. That is done when this returns, whatever the network does. What the connection signed in to
     * on the other side (a server's session) is then ended, best-effort and once, without holding the removal
     * up: the result says whether that was confirmed. A failure is reported, never thrown.
     */
    fun remove(id: SourceId): Deferred<SignOut> {
        val departing = departing(id)
        val open = isOpen(id)
        library.removeSource(id)
        registry.unregister(id)
        forget(id)
        if (open) leftTheOpen()
        return signOut(departing, keeping = null)
    }

    private fun isOpen(id: SourceId): Boolean = library.source(id)?.let { connector(it.type) != null && seal.inTheOpen(it.config) } == true

    /** A connection on its way out, opened while it can still be: the record and the seal are about to go. */
    private class Departing(val connector: SourceConnector, val config: String)

    private fun departing(id: SourceId): Departing? {
        val record = library.source(id) ?: return null
        val connector = connector(record.type) ?: return null
        val config = runCatching { seal.open(id, record.config) }.getOrNull()?.takeIf { it.isNotEmpty() } ?: return null
        return Departing(connector, config)
    }

    private fun signOut(departing: Departing?, keeping: String?): Deferred<SignOut> {
        departing ?: return CompletableDeferred(SignOut.NONE)
        val type = departing.connector.type
        return signOuts.async {
            // The attempt runs apart, so a fetcher that cannot be interrupted only keeps itself waiting.
            val attempt = signOuts.async { runCatching { departing.connector.signOut(departing.config, keeping) } }
            val outcome = withTimeoutOrNull(signOutWithinMs) { attempt.await() }
            when {
                outcome == null -> {
                    attempt.cancel()
                    report("Signing out of a $type connection Reflux let go of: no answer in time, not confirmed", null)
                    SignOut.UNCONFIRMED
                }
                outcome.isFailure -> {
                    report("Signing out of a $type connection Reflux let go of was not confirmed", outcome.exceptionOrNull())
                    SignOut.UNCONFIRMED
                }
                outcome.getOrThrow() -> SignOut.ENDED
                else -> SignOut.NONE
            }
        }
    }

    /** Whether [id] is made of libraries (a server's). */
    fun sectioned(id: SourceId): Boolean = registry.resolve(id) is SectionedSource

    /**
     * Connects to what [request] names and makes it a source. With [replacing], the connection replaces
     * that source's: signing in again, or a changed address. Watch history belongs to works and survives
     * either way. Scanning is the caller's to start.
     */
    suspend fun connect(kind: ConnectionKind, request: ConnectionRequest, replacing: SourceId? = null, type: String? = null): ConnectResult =
        connecting(kind, request, replacing, type).first

    /**
     * [connect], and the sign-out of the connection it replaced: signing in again ends the session it
     * replaces, as removing does (best-effort, never holding the new connection up). [SignOut.NONE] when
     * nothing was replaced or it failed.
     */
    suspend fun connecting(
        kind: ConnectionKind,
        request: ConnectionRequest,
        replacing: SourceId? = null,
        /** The product the viewer chose ([products]); otherwise the first connector of [kind] that takes the address. */
        type: String? = null,
        /** The source this is to be another address of: signed in to anything else, nothing is changed and the new session is ended. */
        another: SourceId? = null,
    ): Pair<ConnectResult, Deferred<SignOut>> {
        val previous = replacing?.let(library::source)
        val none: Deferred<SignOut> = CompletableDeferred(SignOut.NONE)
        val connector = if (type != null) {
            connector(type)?.takeIf { it.accepts(request.address) }
        } else {
            previous?.let { connector(it.type) }?.takeIf { it.accepts(request.address) } ?: route(kind, request.address)
        } ?: return ConnectResult.Failed(ConnectionProblem.INVALID_ADDRESS) to none
        val connection = try {
            connector.connect(request)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            report("Connecting a ${connector.type} source failed unexpectedly", e)
            return ConnectResult.Failed(ConnectionProblem.UNKNOWN) to none
        }
        val established = when (connection) {
            is Connection.Failed -> {
                report("Connecting a ${connector.type} source: ${connection.problem}" + connection.detail?.let { " ($it)" }.orEmpty(), null)
                return ConnectResult.Failed(connection.problem) to none
            }
            is Connection.Established -> connection
        }
        val source = established.source
        val id = source.descriptor.id
        if (another != null && id != another) {
            (source as? AutoCloseable)?.let { runCatching { it.close() } }
            report("Adding an address to a ${connector.type} source: it is another server or account", null)
            return ConnectResult.Failed(ConnectionProblem.ANOTHER_ACCOUNT) to signOut(Departing(connector, established.config), keeping = null)
        }
        val existing = library.source(id)
        val profile = library.activeProfile()
        val account = runCatching { connector.account(established.config) }.getOrNull()
        // An account is one viewer's: signed in on this device in another profile, it stays there.
        if (account != null && existing?.profileId != null && existing.profileId != profile) {
            (source as? AutoCloseable)?.let { runCatching { it.close() } }
            val other = library.profile(existing.profileId)?.name ?: "another profile"
            val kept = runCatching { seal.open(existing.id, existing.config) }.getOrNull()
            return ConnectResult.InAnotherProfile(other) to signOut(Departing(connector, established.config), keeping = kept)
        }
        // What this replaces, opened before the seal is given the new connection in its place.
        val replaced = (previous ?: existing)?.let { departing(it.id) }
        val wasOpen = listOfNotNull(previous, existing).any { isOpen(it.id) }
        // A source the user already knows keeps the name it has; only how to reach it changes.
        val name = existing?.displayName ?: previous?.takeIf { it.type == source.descriptor.type }?.displayName ?: source.descriptor.displayName
        // Signing in again keeps the source's identity, and with it what the viewer included (the library's own state).
        // The same account signed in to at another of its server's addresses (at home, then through Tailscale) is the
        // one connection reaching both: the connector combines them, and nothing of the first address is lost (B-003).
        val kept = existing?.takeIf { replacing == null || replacing == id }?.let { runCatching { seal.open(it.id, it.config) }.getOrNull() }?.takeIf { it.isNotEmpty() }
        val config = kept?.let { connector.combine(it, established.config) } ?: established.config
        // Kept securely or not at all: a connection is never written down in the open because the seal failed.
        val stored = sealing.withLock {
            val stored = try {
                seal.seal(id, config)
            } catch (e: Exception) {
                report("Secure storage refused the connection of a ${connector.type} source", e)
                (source as? AutoCloseable)?.let { runCatching { it.close() } }
                // Not kept, so the session just opened would only linger on the server.
                signOut(Departing(connector, established.config), keeping = null)
                return ConnectResult.Failed(ConnectionProblem.SECURE_STORAGE) to none
            }
            registry.register(source)
            if (existing != null) {
                library.queries.updateSourceConnection(name, source.descriptor.locality.name, stored, id.value)
            } else {
                library.addSource(source, stored)
                if (name != source.descriptor.displayName) library.queries.renameSource(name, id.value)
            }
            stored
        }
        // Whose it is (docs/product/WATCH_STATE.md, "Profiles"): an account is the profile's that signed in; anything else is
        // shared. A server's own records are compared with its account's profile, or for a shared server the profile
        // that added it; a share keeps none.
        val endpoint = if (connector.kind == ConnectionKind.SERVER) {
            // Every address is one another profile can sign in at without typing it; the source names its most preferred.
            runCatching { connector.addresses(config) }.getOrDefault(emptyList()).drop(1).forEach { library.endpointFor(connector.type, it, name) }
            runCatching { connector.describe(config) }.getOrNull()?.let { library.endpointFor(connector.type, it.address, name) }
        } else null
        val sync = when {
            source !is CatalogSource && source !is WatchStateSyncSource -> null
            account != null -> profile
            else -> existing?.let { library.syncProfileOf(it.id) } ?: profile
        }
        library.database.transaction {
            library.queries.setSourceOwnership(endpoint, profile.value.takeIf { account != null }, sync?.value, id.value)
            library.writer.recomputeLibraries()
        }
        // A combined connection reaches more than the adapter just made knows of: it is made again from what is kept.
        if (config != established.config) {
            library.source(id)?.let(registry::reload)
            // Where it is, by its most preferred address, not the one just signed in at.
            registry.resolve(id)?.descriptor?.locality?.let { library.queries.updateSourceConnection(name, it.name, stored, id.value) }
        }
        if (replacing != null && replacing != id) {
            library.removeSource(replacing)
            registry.unregister(replacing)
            forget(replacing)
        }
        if (wasOpen) leftTheOpen()
        return ConnectResult.Connected(id, name, updated = existing != null || previous != null) to signOut(replaced, keeping = config)
    }

    /** Every address [id] reaches its server at, most preferred first (B-003). */
    fun addresses(id: SourceId): List<String> {
        val record = library.source(id) ?: return emptyList()
        val connector = connector(record.type) ?: return emptyList()
        return runCatching { connector.addresses(seal.open(id, record.config)) }.getOrDefault(emptyList())
    }

    /**
     * Stops reaching [id] at [address], keeping the source, its account, its library, and its other addresses
     * (B-003). False when it has no other address to keep, or the connection could not be kept securely.
     */
    fun removeAddress(id: SourceId, address: String): Boolean {
        val record = library.source(id) ?: return false
        val connector = connector(record.type) ?: return false
        val config = runCatching { seal.open(id, record.config) }.getOrNull() ?: return false
        val fewer = connector.withoutAddress(config, address) ?: return false
        return keepAt(record, connector, fewer)
    }

    /** Whether [id] can be reached at more than one address. */
    fun severalAddresses(id: SourceId): Boolean = library.source(id)?.let { connector(it.type) }?.severalAddresses == true

    /**
     * Reaches [id] at [address] as well, without signing in there ([SourceConnector.withAddress]): null when it was added, or why not.
     * The connection it already has is not touched unless the address proved to be the same server.
     */
    suspend fun addAddress(id: SourceId, address: String): AddedAddress.Refused? {
        val unknown = AddedAddress.Refused(AddressProblem.UNKNOWN)
        val record = library.source(id) ?: return unknown
        val connector = connector(record.type) ?: return unknown
        if (!connector.accepts(address)) return AddedAddress.Refused(AddressProblem.INVALID_ADDRESS)
        val config = runCatching { seal.open(id, record.config) }.getOrNull()?.takeIf { it.isNotEmpty() } ?: return unknown
        val answer = try {
            connector.withAddress(config, address)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            report("Adding an address to a ${record.type} source failed unexpectedly", e)
            return unknown
        }
        return when (answer) {
            is AddedAddress.Refused -> answer.also { report("Adding an address to a ${record.type} source: ${it.problem}" + it.detail?.let { why -> " ($why)" }.orEmpty(), null) }
            is AddedAddress.Added -> {
                // Signed in to again, or removed, while the address was being asked: what it is now is not written over.
                val now = library.source(id)?.takeIf { runCatching { seal.open(id, it.config) }.getOrNull() == config } ?: return unknown
                if (!keepAt(now, connector, answer.config)) return AddedAddress.Refused(AddressProblem.SECURE_STORAGE)
                runCatching { connector.addresses(answer.config) }.getOrDefault(emptyList()).drop(1).forEach { library.endpointFor(connector.type, it, now.displayName) }
                null
            }
        }
    }

    /** Keeps [config], the same connection at other addresses, as [record]'s. False when it could not be kept securely. */
    private fun keepAt(record: SourceRecord, connector: SourceConnector, config: String): Boolean {
        // The keyring is being waited for (B-382): as one that did not take it, to be tried again.
        if (!sealing.tryLock()) return false
        try {
            return keptAt(record, connector, config)
        } finally {
            sealing.unlock()
        }
    }

    private fun keptAt(record: SourceRecord, connector: SourceConnector, config: String): Boolean {
        val id = record.id
        val stored = try {
            resealed(record, config)
        } catch (e: Exception) {
            report("Secure storage refused a ${record.type} source's connection at other addresses", e)
            return false
        }
        val primary = runCatching { connector.describe(config) }.getOrNull()?.let { library.endpointFor(connector.type, it.address, record.displayName) }
        library.database.transaction {
            library.queries.updateSourceConnection(record.displayName, record.locality.name, stored, id.value)
            library.queries.setSourceOwnership(primary ?: record.endpointId, record.profileId?.value, library.syncProfileOf(id)?.value, id.value)
        }
        library.source(id)?.let(registry::reload)
        return true
    }

    companion object {
        /** Long enough for a server on the network to answer, short enough that nothing lingers on one that cannot. */
        const val SIGN_OUT_WITHIN_MS: Long = 5_000

        /** Set once sources from before profiles were brought into them ([adoptProfiles]). */
        private const val PROFILES_ADOPTED = "profiles.adopted"
    }
}
