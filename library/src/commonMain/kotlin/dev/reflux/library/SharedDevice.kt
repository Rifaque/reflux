package dev.reflux.library

import dev.reflux.core.model.ProfileId
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.StableIds

// What a device shared by several people needs on top of profiles: sources a profile does not see (PROF-02), who manages the device
// (PROF-10) and a guest who leaves nothing behind (PROF-01). Nothing here touches a media file or a server.

// Sources a profile does not see ---------------------------------------------------------------

/**
 * The shared sources [profile] does not see. For that profile none of their works exists: not in a list, a count, a search, a
 * suggestion, a continue row, a next episode, recently added or a copy kept on the device. It is a choice of what a profile
 * is shown on this device, not a protection of the files: a person with the device can still reach them.
 */
fun Library.hiddenSources(profile: ProfileId = activeProfile()): Set<SourceId> =
    queries.hiddenSourcesOf(profile.value).executeAsList().map(::SourceId).toSet()

/**
 * Hides [source] from [profile], or shows it again, for [by] (the active profile unless said): only a profile that manages the device
 * may, and only a source every profile shares, that is not where copies are kept, from a profile that is not a guest (a guest
 * sees what is marked for guests and nothing else). Returns whether it was done. The view is recomputed when it is the active
 * profile's own; another profile's is worked out when it is opened.
 */
fun Library.setSourceHidden(source: SourceId, profile: ProfileId, hidden: Boolean, by: ProfileId = activeProfile()): Boolean = database.transactionWithResult {
    val record = queries.sourceById(source.value).executeAsOneOrNull() ?: return@transactionWithResult false
    val target = queries.profileById(profile.value).executeAsOneOrNull() ?: return@transactionWithResult false
    if (!manages(by) || record.profile_id != null || record.type == DownloadsSource.TYPE || target.is_guest != 0L) return@transactionWithResult false
    if (hidden) queries.hideSource(profile.value, source.value) else queries.showSource(profile.value, source.value)
    if (profile == activeProfile()) writer.recomputeLibraries()
    true
}

/** Whether a guest sees [source]. Only a source every profile shares can be, and only a profile that manages the device chooses. */
fun Library.setSourceForGuests(source: SourceId, forGuests: Boolean, by: ProfileId = activeProfile()): Boolean = database.transactionWithResult {
    val record = queries.sourceById(source.value).executeAsOneOrNull() ?: return@transactionWithResult false
    if (!manages(by) || record.profile_id != null || record.type == DownloadsSource.TYPE) return@transactionWithResult false
    queries.setSourceForGuests(if (forGuests) 1L else 0L, source.value)
    if (activeIsGuest()) writer.recomputeLibraries()
    true
}

/** Of [ids], the works the active profile does not see at all: kept in a favorite or a list, but only on what it hides or may not see. They are left out of those readings. */
internal fun Library.outOfView(ids: List<String>): Set<String> =
    ids.chunked(400).flatMapTo(HashSet()) { queries.outOfView(it).executeAsList() }

// Who manages the device -----------------------------------------------------------------------

/** Whether [profile] may add sources, change what belongs to the device or remove profiles. Every profile may, until told not to; a guest never. */
fun Library.manages(profile: ProfileId = activeProfile()): Boolean = queries.profileById(profile.value).executeAsOneOrNull()?.manages == 1L

/**
 * Lets [profile] manage the device or not, for [by] (a profile that manages). The last profile that manages is never taken off, so that
 * somebody always can; a guest cannot be given it. Returns whether it was done.
 */
fun Library.setProfileManages(profile: ProfileId, manages: Boolean, by: ProfileId = activeProfile()): Boolean = database.transactionWithResult {
    val all = queries.profiles().executeAsList()
    val target = all.firstOrNull { it.id == profile.value } ?: return@transactionWithResult false
    if (target.is_guest != 0L || !manages(by)) return@transactionWithResult false
    if (!manages && all.none { it.id != profile.value && it.manages != 0L && it.is_guest == 0L }) return@transactionWithResult false
    queries.setProfileManages(if (manages) 1L else 0L, profile.value)
    true
}

// A guest ---------------------------------------------------------------------------------------

private const val GUEST_ENABLED = "guest.enabled"
private const val GUEST_RETURN_TO = "guest.returnTo"
private const val GUEST_NAME = "Guest"

/** Whether guests are offered. Off until the household turns it on, so that a one-person household is never told of it. */
fun Library.guestEnabled(): Boolean = setting(GUEST_ENABLED) == "on"

/** Turns guests on or off. Off erases a guest that is there. */
fun Library.setGuestEnabled(enabled: Boolean) {
    setSetting(GUEST_ENABLED, if (enabled) "on" else null)
    if (!enabled) removeGuests()
}

/** The guest, while there is one. */
fun Library.guest(): Profile? = profiles().firstOrNull { it.isGuest }

/** Whether the active profile is a guest. */
fun Library.activeIsGuest(): Boolean = queries.activeProfile().executeAsOneOrNull()?.is_guest == 1L

/**
 * Whether anything of [profile]'s viewing may be sent to a server or to Trakt. A guest's never is: whoever sends watch state asks this
 * first (PROF-01). The library keeps nothing of a guest after the visit.
 */
fun Library.mayTellServers(profile: ProfileId = activeProfile()): Boolean = queries.profileById(profile.value).executeAsOneOrNull()?.is_guest != 1L

/**
 * Starts a guest visit: a profile with nothing of anyone's that sees only the sources marked for guests, and becomes the active
 * profile. One guest at a time; one that was there is erased first. Returns null when guests are not turned on. Stopping what plays is
 * the caller's, as it is when a profile is switched.
 */
fun Library.startGuest(): ProfileId? = database.transactionWithResult {
    if (!guestEnabled()) return@transactionWithResult null
    val before = queries.activeProfile().executeAsOneOrNull()
    removeGuests()
    val returnTo = queries.activeProfile().executeAsOneOrNull()?.takeIf { it.is_guest == 0L }?.id ?: before?.id ?: ProfileId.DEFAULT.value
    val id = ProfileId("g" + StableIds.hash("guest:${now()}:${queries.profiles().executeAsList().size}"))
    queries.insertGuestProfile(id.value, GUEST_NAME, (queries.profiles().executeAsList().maxOfOrNull { it.position } ?: -1) + 1, now())
    setSetting(GUEST_RETURN_TO, returnTo)
    switchProfile(id)
    id
}

/** Ends the visit: the guest and everything that names it are erased, and the profile that was open before is open again. */
fun Library.endGuest() {
    removeGuests()
}

/**
 * Erases every guest and every row that names one, in one transaction, and opens the profile that was open before it if the guest was.
 * The next start calls this too ([ensureProfiles]), so that a visit that ended with the process leaves nothing. Returns whether there was one.
 * What the file system may still hold of freed pages is not overwritten.
 */
fun Library.removeGuests(): Boolean = database.transactionWithResult {
    val all = queries.profiles().executeAsList()
    val guests = all.filter { it.is_guest != 0L }
    if (guests.isEmpty()) return@transactionWithResult false
    for (guest in guests) {
        queries.deleteWatchStatesOfProfile(guest.id)
        clearNews(ProfileId(guest.id))
        queries.deleteWatchSyncOfProfile(guest.id)
        queries.deleteFavoritesOfProfile(guest.id)
        queries.deleteCollectionItemsOfProfile(guest.id)
        queries.deleteCollectionsOfProfile(guest.id)
        queries.deletePreferencesOfProfile(guest.id)
        queries.deleteProfileSettingsOf(guest.id)
        forgetKeepingOf(ProfileId(guest.id))
        queries.deleteHiddenOfProfile(guest.id)
        queries.clearSyncProfile(guest.id)
        queries.deleteProfile(guest.id)
    }
    if (guests.any { it.active != 0L }) {
        val back = setting(GUEST_RETURN_TO)?.let { id -> all.firstOrNull { it.id == id && it.is_guest == 0L } } ?: all.firstOrNull { it.is_guest == 0L }
        if (back != null) {
            queries.setActiveProfile(back.id)
            activeProfileCache = ProfileId(back.id)
        }
        writer.recomputeLibraries()
    }
    setSetting(GUEST_RETURN_TO, null)
    true
}

/**
 * The sources every profile shares, whether or not the active profile sees them: what a profile that manages the device chooses
 * from when it decides who sees what. Not where copies are kept, and not an account (those are one profile's own).
 */
fun Library.sharedSources(): List<SourceRecord> =
    queries.allSources().executeAsList().filter { it.profile_id == null && it.type != DownloadsSource.TYPE }.map { it.toModel() }
