package dev.reflux.ui.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import dev.reflux.core.identify.TitleText
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaKind
import dev.reflux.library.Library
import dev.reflux.library.LibraryListing
import dev.reflux.library.LibraryPlace
import dev.reflux.library.LibraryScope
import dev.reflux.library.LibrarySort
import dev.reflux.library.LibraryView
import dev.reflux.library.LibraryWork
import dev.reflux.library.Resolution
import dev.reflux.library.SmartRule
import dev.reflux.library.WatchedFilter
import dev.reflux.library.libraryView
import dev.reflux.library.libraryWorks
import dev.reflux.library.of
import dev.reflux.library.sourceLibraries
import dev.reflux.library.userSources

/** What a library page read: everything of its scope, and how the profile left it. Read off the thread that draws. */
internal class LibraryPageModel(
    val works: List<LibraryWork>,
    val cards: Map<MediaId, MediaCard>,
    val placeNames: Map<LibraryPlace, String>,
    val view: LibraryView,
    /** Its works are collections, each standing for its titles. */
    val collections: Boolean = false,
) {
    /** Films and shows both: the page can be looked at as either, and its cards say which they are. */
    val mixed: Boolean = works.any { it.entry.item.kind == MediaKind.SHOW } && works.any { it.entry.item.kind == MediaKind.MOVIE }

    /** [view] as this page can have it: films or shows alone only where there are both. */
    fun asked(view: LibraryView): LibraryView = if (mixed || view.kind == null) view else view.copy(kind = null)

    /** What it shows first, worked out with the read. */
    val first: LibraryListing = asked(view).of(works)
}

internal fun Library.libraryPageModel(page: String, scope: LibraryScope, kind: MediaKind?): LibraryPageModel {
    val works = libraryWorks(scope, kind)
    val mixed = works.any { it.entry.item.kind == MediaKind.SHOW } && works.any { it.entry.item.kind == MediaKind.MOVIE }
    // The place a page is of is no choice on it, nor are the libraries of other sources.
    val names = if (scope != LibraryScope.Unified) emptyMap() else userSources().flatMap { source ->
        listOf(LibraryPlace(source.id) to source.displayName) + sourceLibraries(source.id).map { LibraryPlace(source.id, it.id) to "${it.name} · ${source.displayName}" }
    }.toMap()
    return LibraryPageModel(
        works = works,
        cards = cards(works.map { it.entry }).map { if (mixed) it.sayingItsKind() else it }.associateBy { it.id },
        placeNames = names,
        view = libraryView(page),
    )
}

/**
 * A page of films, of shows, or of both, with how it is looked at (LIB-03 to LIB-07): Movies, Shows, a source's, a library's and a
 * folder's page alike. Every control that changes it ([ViewPanel], the chips, the keys) changes the one [view].
 */
@Stable
internal class LibraryPage(private val app: AppState, val key: String) {
    var model: LibraryPageModel? by mutableStateOf(null)

    /** Words looked for in this page alone (AC-SRC-02-2); not part of how the page is kept. */
    var query: String by mutableStateOf("")

    /** The field for them is open, with or without words in it. */
    var finding: Boolean by mutableStateOf(false)

    val view: LibraryView get() = model.let { it?.asked(app.pageViews[key] ?: it.view) ?: LibraryView() }

    val listing: LibraryListing? by derivedStateOf {
        val model = model ?: return@derivedStateOf null
        val words = TitleText.keyTokens(query)
        when {
            words.isNotEmpty() -> view.of(model.works.filter { work -> TitleText.keyTokens(work.entry.item.title).let { title -> words.all { word -> title.any { it.startsWith(word) } } } })
            view == model.first.view -> model.first
            else -> view.of(model.works)
        }
    }

    /** What has just changed, in words for a screen reader, when it was changed on the page and not in a panel. */
    var said: String? by mutableStateOf(null)
        private set

    fun change(view: LibraryView, onPage: Boolean = false) {
        app.setPageView(key, view)
        said = if (onPage) count() else null
    }

    /** Only shows are looked at: some words are then about a show. */
    val onlyShows: Boolean get() = view.kind == MediaKind.SHOW || model?.works.orEmpty().let { works -> works.isNotEmpty() && works.all { it.entry.item.kind == MediaKind.SHOW } }

    /** "12 of 340 titles", "1 title", "Nothing here yet". */
    fun count(): String {
        val listing = listing ?: return ""
        val narrowed = listing.works.size != listing.total || view.filterCount > 0
        return when {
            listing.total == 0 && query.isBlank() -> "Nothing here yet"
            narrowed -> "${listing.works.size} of ${counted(listing.total)}"
            else -> counted(listing.total)
        }
    }

    /** [count] of what the page has: titles, or collections. */
    fun counted(count: Int): String = if (model?.collections == true) (if (count == 1) "1 collection" else "$count collections") else titles(count)

    /** What is listed has others within it: shows, or collections. Then a filter says what some of them have. */
    private val holdsOthers: Boolean get() = onlyShows || model?.collections == true

    /** The filters in force, each with how the page is without it. */
    fun active(): List<FilterOption> = options().filter { it.on }

    /** Every choice the page has something for, and any that is in force whether or not it still has. */
    fun options(): List<FilterOption> {
        val listing = listing ?: return emptyList()
        val view = view
        fun <T> some(offered: List<T>, chosen: Set<T>, group: FilterGroup, name: (T) -> String, change: (Set<T>) -> LibraryView) =
            (offered + chosen.filter { it !in offered }).map { FilterOption(group, name(it), it in chosen, change(if (it in chosen) chosen - it else chosen + it)) }
        return some(listing.watched, view.watched, FilterGroup.WATCHED, ::label) { view.copy(watched = it) } +
            (if (listing.favorites || view.favorites) listOf(FilterOption(FilterGroup.FAVORITES, if (model?.collections == true) "Has favorites" else "Favorites", view.favorites, view.copy(favorites = !view.favorites))) else emptyList()) +
            some(listing.genres, view.genres, FilterGroup.GENRE, { it }) { view.copy(genres = it) } +
            some(listing.decades, view.decades, FilterGroup.DECADE, { "${it}s" }) { view.copy(decades = it) } +
            some(listing.resolutions, view.resolutions, FilterGroup.RESOLUTION, { label(it) }) { view.copy(resolutions = it) } +
            (if (listing.hdr || view.hdr) listOf(FilterOption(FilterGroup.HDR, if (holdsOthers) "Has HDR" else "HDR", view.hdr, view.copy(hdr = !view.hdr))) else emptyList()) +
            some(listing.places.filter { it in model?.placeNames.orEmpty() }, view.places, FilterGroup.PLACE, { model?.placeNames?.get(it) ?: "A library that is gone" }) { view.copy(places = it) } +
            // Only where some work has a finished copy (AC-DOWN-12-2): a filter that could only empty the page is not offered.
            (if (listing.onDevice || view.onDevice) listOf(FilterOption(FilterGroup.ON_DEVICE, "On this device", view.onDevice, view.copy(onDevice = !view.onDevice))) else emptyList())
    }

    /** Said where the picture is asked about and some copies have not been looked into (AC-LIB-05-2). */
    fun unchecked(): String? = listing?.unchecked?.takeIf { it > 0 }?.let { if (it == 1) "${counted(1)} hasn't been checked yet" else "${counted(it)} haven't been checked yet" }

    private fun label(resolution: Resolution): String = when (resolution) {
        Resolution.UHD -> "4K"
        Resolution.HD1080 -> "1080p"
        Resolution.HD720 -> "720p"
        Resolution.SD -> "SD"
    }.let { if (holdsOthers) "Has $it" else it }

    fun label(sort: LibrarySort): String = when (sort) {
        LibrarySort.TITLE -> "Title"
        LibrarySort.YEAR -> "Year"
        LibrarySort.ADDED -> if (model?.collections == true) "Latest title added" else if (onlyShows) "Latest episode added" else "Date added"
        LibrarySort.RATING -> "Rating"
        LibrarySort.RUNTIME -> "Running time"
        LibrarySort.PLAYED -> "Recently watched"
        LibrarySort.SIZE -> "Number of titles"
    }

    companion object {
        fun titles(count: Int) = if (count == 1) "1 title" else "$count titles"
    }
}

private fun label(state: WatchedFilter): String = when (state) {
    WatchedFilter.UNWATCHED -> "Unwatched"
    WatchedFilter.STARTED -> "In progress"
    WatchedFilter.WATCHED -> "Watched"
}

/** Which way round [sort] is, in the words of what it orders. */
internal fun direction(sort: LibrarySort, descending: Boolean): String = when (sort) {
    LibrarySort.TITLE -> if (descending) "Z to A" else "A to Z"
    LibrarySort.YEAR, LibrarySort.ADDED -> if (descending) "Newest first" else "Oldest first"
    LibrarySort.RATING -> if (descending) "Highest first" else "Lowest first"
    LibrarySort.RUNTIME -> if (descending) "Longest first" else "Shortest first"
    LibrarySort.PLAYED -> if (descending) "Latest first" else "Longest ago first"
    LibrarySort.SIZE -> if (descending) "Most first" else "Fewest first"
}

/** A kind of filter. Choices of one kind widen the page, kinds narrow each other; [single] is one choice, on or off. */
internal enum class FilterGroup(val title: String, val single: Boolean = false) {
    WATCHED("Watched"),
    FAVORITES("Favorites", single = true),
    GENRE("Genre"),
    DECADE("Years"),
    RESOLUTION("Resolution"),
    HDR("HDR", single = true),
    PLACE("From"),
    ON_DEVICE("On this device", single = true),
}

/** One choice: [toggled] is the page's view with it the other way. */
internal data class FilterOption(val group: FilterGroup, val label: String, val on: Boolean, val toggled: LibraryView)

/** What is open over a library page to change how it is looked at (UX-26). */
@Stable
internal class ViewPanel(val page: LibraryPage, val kind: Kind, /** The button it was opened from, in the window, for a menu beneath it. */ val anchor: Rect?) {
    enum class Kind { SORT, FILTER, BOTH }

    /** On a television the kind of choice being made; null for the list of kinds. */
    var step: ViewStep? by mutableStateOf(null)

    /** The step gone back from, whose row has focus again. */
    var from: ViewStep? = null

    /** Back: out of a step first. False when there is nothing left but to close. */
    fun back(): Boolean {
        from = step ?: return false
        step = null
        return true
    }
}

/** A television's step: the order, or one kind of filter. */
internal sealed interface ViewStep {
    data object Order : ViewStep
    data class Choices(val group: FilterGroup) : ViewStep
}

/** The page called [key] over [scope], read as any main page is ([pageState]). */
@Composable
internal fun AppState.libraryPage(key: String, scope: LibraryScope, kind: MediaKind?): LibraryPage {
    val page = remember(key) { LibraryPage(this, key) }
    val loaded by pageState("library", key, scope, kind) { libraryPageModel(key, scope, kind) }
    // In the frame it is there, not the one after: a page that was kept is whole in its first frame (HOME-07).
    if (page.model !== loaded) page.model = loaded
    return page
}
