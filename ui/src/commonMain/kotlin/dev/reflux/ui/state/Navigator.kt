package dev.reflux.ui.state

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.SourceId
import dev.reflux.core.source.ConnectionKind
import dev.reflux.library.LibraryScope

/** A place in the browsing experience. Playback is not a destination: it sits above whatever is open. */
sealed interface Destination {
    /** The global destinations (docs/product/NAVIGATION.md, section 1): each is reached from the navigation, everywhere. */
    sealed interface Section : Destination

    data object Home : Section
    data object Movies : Section
    data object Shows : Section

    /**
     * The collections of the open profile and the franchises Reflux found (LIB-08). Not a destination every profile passes
     * through (D-83): it is in the navigation, beside the pinned places, once the profile has collections of its own or chose
     * to show it, and otherwise reached from Home's collection rows, a work's page and the navigation's settings.
     */
    data object Collections : Section
    data object Search : Section

    /** Every copy kept on this device, or on its way, with what can be done about each. */
    data object Downloads : Section

    /** Where the library comes from: every source, whether it can be reached, what of it is in the library, and its own pages. */
    data object Sources : Section

    /** Reflux's settings, by category (docs/product/SETTINGS.md). Part of the utility area (docs/product/NAVIGATION.md, section 1). */
    data object Settings : Section

    /**
     * Who is watching: the profiles of this installation, switching between them, adding one. The profile entry of the
     * utility area; on a phone, where the utility area is this one entry, it also leads to Downloads, Sources, and
     * Settings.
     */
    data object Profiles : Section

    /**
     * A place the viewer pinned (SRC-01): a source, one of its libraries or one of its folders, as a destination of its own.
     * Back from it leads Home, and it is not part of Sources.
     */
    data class Pinned(val scope: LibraryScope.OfSource) : Section

    /**
     * A work's page. [scope] is where it was opened from: the unified library, or a source's own library, whose
     * page lists and plays only that source's copies (docs/product/NAVIGATION.md, section 4).
     *
     * A show's page opens at [season] (its number; 0 is the specials) or at the season of [episode], when a link names them (a
     * notification, Home). What the show does not have is not an error: the page opens where it usually does.
     */
    data class Details(
        val itemId: MediaId,
        val scope: LibraryScope = LibraryScope.Unified,
        val season: Int? = null,
        val episode: MediaId? = null,
    ) : Destination

    /** One collection's page: its works in the standard grid, with the ways to manage it (LIB-08, LIB-09). */
    data class Collection(val id: String) : Destination

    /** Telling Reflux what a movie or show is ("Identify"), reached from its details page. */
    data class Identify(val itemId: MediaId) : Destination

    /** The complete contents of a Home row: the results of a smart search, under the row's title. */
    data class Listing(val title: String, val query: String) : Destination

    /**
     * What one source holds, or one of its libraries ([section]) or folders ([folder]), whether or not it takes part in the
     * unified library: "show me what is on this source".
     */
    data class SourceLibrary(val sourceId: SourceId, val section: String? = null, val folder: String? = null) : Destination

    /** Choosing what kind of media to add: a folder, a server, a network share. */
    data object AddSource : Destination

    /**
     * Connecting a server or a share; with [editing], signing in again or changing where it is. [type] is the
     * product chosen, where there is more than one of [kind] (Jellyfin, Plex). With [adding], another address of [editing]'s
     * server, which needs no sign-in where the server can be told by itself.
     */
    data class Connect(val kind: ConnectionKind, val editing: SourceId? = null, val type: String? = null, val adding: Boolean = false) : Destination

    /** What changed in this version, from the changelog built in (UPD-10). Reached from Settings, About, and from the line after an upgrade. */
    data object ReleaseNotes : Destination

    /** The third-party software in this build, each with its license. */
    data object Notices : Destination

    /** What Reflux is built on and works with, by name and role (About, "Credits and technology"). */
    data object Credits : Destination

    /** One component's notice and license texts, by its [name] in the notices (or Reflux's own license). */
    data class Notice(val name: String) : Destination

    /** One category of Settings: a page above it, so that Back comes back to the categories. [at] is the setting to begin at, by its key. */
    data class SettingsPage(val category: SettingsCategory, val at: String? = null) : Destination

    /** The languages of the sound, or of the [subtitles], in the open profile's order (PROF-04). Reached from Settings, Audio and Subtitles. */
    data class Languages(val subtitles: Boolean) : Destination

    /** Which of Home's rows the open profile shows, and in what order (RC 1 Part 2, L). Reached from the profile's settings. */
    data object HomeLayout : Destination

    /**
     * How the open profile's navigation is arranged (D-83): its pinned places' order, marks and visibility, Collections' place,
     * and a phone bar's fifth destination. Reached from Settings, Sources and a phone's Profile.
     */
    data object NavigationLayout : Destination

    /** The open profile's news from its sources, kept while Reflux was closed (NOTIF-07): "New in your library". */
    data object WhatsNew : Destination
}

/**
 * The categories of Settings, in its order (docs/product/SETTINGS.md). One with nothing for this device is not shown. Sources has none of
 * its own: it is a place in the navigation, which Settings' search leads to.
 */
enum class SettingsCategory(val title: String) {
    APPEARANCE("Appearance"), PLAYBACK("Playback"), AUDIO("Audio"), SUBTITLES("Subtitles"), DOWNLOADS("Downloads"),
    SOURCES("Sources"), NOTIFICATIONS("Notifications"), PRIVACY("Privacy"),
    INTEGRATIONS("Integrations"), ABOUT("About"),
}

/** The primary destinations (docs/product/NAVIGATION.md, section 1): the library itself, in the navigation's order. */
val PrimaryDestinations: List<Destination.Section> = listOf(Destination.Home, Destination.Movies, Destination.Shows, Destination.Search)

/**
 * The library's destinations, each of which can always be gone to: the primary ones and Collections. Collections is drawn in a
 * navigation only where the profile shows it (D-83, which replaced B-214's Movies | TV Shows | Collections selector).
 */
val LibraryDestinations: List<Destination.Section> = PrimaryDestinations + Destination.Collections

/**
 * The utility area (docs/product/NAVIGATION.md, section 1): managing where the library comes from, what is kept on the device,
 * settings, and who is watching. At the foot of a rail or sidebar; on a phone, behind the profile entry at the top.
 */
val UtilityDestinations: List<Destination.Section> = listOf(Destination.Downloads, Destination.Sources, Destination.Settings, Destination.Profiles)

/** Every global destination, in the navigation's order: the primary ones, then the utility area. */
val Destinations: List<Destination.Section> = PrimaryDestinations + UtilityDestinations

/**
 * The pages about where the library comes from, and the About pages reached from them: the Sources destination
 * and what is stacked on it.
 */
val Destination.aboutSources: Boolean
    get() = this is Destination.Sources || this is Destination.AddSource || this is Destination.Connect || this is Destination.SourceLibrary ||
        this is Destination.ReleaseNotes || this is Destination.Notices || this is Destination.Credits || this is Destination.Notice

/**
 * Back-stack navigation (docs/product/NAVIGATION.md, section 2). Home is always the root: another section replaces
 * whatever was above Home, pages (and the sections a phone's Profile leads to) stack on top of what they were opened
 * from, and Back unwinds one step at a time until Home.
 */
@Stable
class Navigator {
    private val stack = mutableStateListOf<Destination>(Destination.Home)

    /** Whether the page on screen was come to by finishing what was above it ([leave]), and not by going back or elsewhere. */
    internal var finished by mutableStateOf(false)
        private set

    val current: Destination get() = stack.last()

    /** The section the current destination was reached from. */
    val section: Destination.Section get() = stack.last { it is Destination.Section } as Destination.Section

    /** The destination to show as current in the navigation: always the section the viewer is in. */
    val highlighted: Destination.Section get() = section

    val canGoBack: Boolean get() = stack.size > 1

    /**
     * Whether the page on screen has a page of its own beneath it to go back to: a page stacked on a section, or a section
     * opened from another one ([nest]), as against a section reached from the navigation, which only Home is beneath.
     */
    val stacked: Boolean get() = current !is Destination.Section || stack.size > 2

    /** The pages from Home to here, for tests and diagnostics. */
    val path: List<Destination> get() = stack.toList()

    fun open(destination: Destination) {
        if (destination is Destination.Section) return show(destination)
        finished = false
        if (current != destination) stack += destination
    }

    /**
     * Switches to a section, dropping whatever was stacked above the previous one. Choosing the section the
     * viewer is already in goes back to its top.
     */
    fun show(section: Destination.Section) {
        finished = false
        stack.clear()
        stack += Destination.Home
        if (section != Destination.Home) stack += section
    }

    /**
     * Opens [section] above the page on screen, so that Back returns to that page rather than to Home: what a phone's
     * Profile leads to (Downloads, Sources, Settings), whose utility area is that one entry (docs/product/NAVIGATION.md,
     * section 2). Choosing a section from the navigation still replaces everything ([show]).
     */
    fun nest(section: Destination.Section) {
        finished = false
        if (current != section) stack += section
    }

    /** Goes back past every destination that is part of a flow the user has just finished. */
    fun leave(flow: (Destination) -> Boolean) {
        val before = stack.size
        while (canGoBack && flow(current)) stack.removeAt(stack.lastIndex)
        finished = stack.size < before
    }

    /** Returns false at the root, where there is nothing to go back to. */
    fun back(): Boolean {
        if (!canGoBack) return false
        finished = false
        stack.removeAt(stack.lastIndex)
        return true
    }
}
