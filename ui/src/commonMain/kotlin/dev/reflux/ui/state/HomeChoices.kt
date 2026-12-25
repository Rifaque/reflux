package dev.reflux.ui.state

import dev.reflux.library.ChosenRow
import dev.reflux.library.HomeChoices
import dev.reflux.library.HomeGenre
import dev.reflux.library.HomeLayout
import dev.reflux.library.Library
import dev.reflux.library.MediaCollection
import dev.reflux.library.PinnedPlace
import dev.reflux.library.listedCollections
import dev.reflux.library.named
import dev.reflux.library.homeChoices
import dev.reflux.library.homeGenres
import dev.reflux.library.pinnedPlaces
import dev.reflux.library.placeName
import dev.reflux.library.profileSetting
import dev.reflux.library.setHomeChoices
import dev.reflux.library.setProfileSetting
import dev.reflux.library.userCollection
import dev.reflux.library.userCollections
import kotlinx.coroutines.Job
import kotlinx.coroutines.sync.withLock

/** What Home's layout page shows: the layout, what the profile chose besides, and what could still be chosen (HOME-03). */
internal class HomeLayoutModel(
    val layout: HomeLayout,
    val choices: HomeChoices,
    val genres: List<HomeGenre>,
    /** The collections that are not a row of Home yet: those listed, and the profile's from an earlier version. */
    val collections: List<MediaCollection>,
    /** The pinned places that are not a row yet and are there. */
    val places: List<PinnedPlace>,
    /** What each chosen row is called, and whether what it shows is gone. */
    val names: Map<String, Pair<String, Boolean>>,
)

internal fun Library.homeLayoutModel(): HomeLayoutModel {
    val layout = HomeLayout.decode(profileSetting(HomeLayout.KEY))
    val choices = homeChoices()
    val chosen = choices.rows.map { it.key }.toSet()
    val own = userCollections()
    val listed = listedCollections()
    val pins = pinnedPlaces()
    val names = choices.rows.associate { row ->
        row.key to when (row.kind) {
            ChosenRow.Kind.COLLECTION -> (own.firstOrNull { it.id == row.ref } ?: listed.named(row.ref)).let { (it?.name ?: "A collection that is gone") to (it == null) }
            ChosenRow.Kind.PLACE -> row.place.let { scope -> (scope?.let { placeName(it) } ?: scope?.let { place -> pins.firstOrNull { it.pin.scope == place }?.name } ?: "A place that is gone") to (scope == null || placeName(scope) == null) }
        }
    }
    return HomeLayoutModel(
        layout, choices, homeGenres(),
        (own + listed).filter { collection ->
            val names = (collection as? MediaCollection.Server)?.ids ?: setOf(collection.id)
            names.none { ChosenRow.collection(it, null).key in chosen }
        },
        pins.filter { !it.gone && ChosenRow.place(it.pin.scope, null).key !in chosen },
        names,
    )
}

/**
 * Changes Home's layout and what was chosen besides, for the open profile; the default of either is kept as nothing. [change] is given
 * what is kept now, not what the page last showed (B-227): two presses before the page is read again are both made, in their order.
 */
internal fun AppState.changeHome(change: (HomeLayout, HomeChoices) -> Pair<HomeLayout, HomeChoices>): Job = attempt("That couldn't be saved. Try again.") {
    homeEditing.withLock {
        read {
            val (layout, choices) = change(HomeLayout.decode(profileSetting(HomeLayout.KEY)), homeChoices())
            setProfileSetting(HomeLayout.KEY, if (layout.isDefault) null else layout.encode())
            setHomeChoices(choices)
        }
    }
    invalidate()
}

/** Where a Home row's "See all" leads: a collection's page, a place's page, or the results of a smart search. */
internal fun seeAllDestination(title: String, seeAll: String): Destination = when {
    seeAll.startsWith("collection:") -> Destination.Collection(seeAll.removePrefix("collection:"))
    seeAll.startsWith("place:") -> ChosenRow(ChosenRow.Kind.PLACE, seeAll.removePrefix("place:"), null).place?.let { Destination.SourceLibrary(it.sourceId, it.section, it.folder) } ?: Destination.Listing(title, seeAll)
    else -> Destination.Listing(title, seeAll)
}
