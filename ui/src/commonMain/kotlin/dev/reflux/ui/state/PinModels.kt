package dev.reflux.ui.state

import dev.reflux.library.LibraryScope
import dev.reflux.library.PinnedPlace
import dev.reflux.core.model.Availability

/** Where a pin leads. */
internal val PinnedPlace.destination: Destination.Pinned get() = Destination.Pinned(pin.scope)

/** What kind of place it is, in the one word Reflux has for each (SRC-12). */
internal val LibraryScope.OfSource.kindWord: String get() = if (section != null) "library" else if (folder != null) "folder" else "source"

/**
 * What a pin is called in the navigation: its name, with its source's beside it where another pin has the same name
 * (AC-SRC-12-1).
 */
internal fun List<PinnedPlace>.shownName(place: PinnedPlace): String =
    if (count { it.name.equals(place.name, ignoreCase = true) } > 1 && place.name != place.sourceName) "${place.name} · ${place.sourceName}" else place.name

/** All of it, for a screen reader: the name, the kind, whose it is, and whether it is there. */
internal fun PinnedPlace.spokenName(): String = "$name, ${describedAs()}"

/** What kind of place it is, whose, and whether it is there: what stands under its name on its menu. */
internal fun PinnedPlace.describedAs(): String = listOfNotNull(
    if (name == sourceName && pin.scope.kindWord == "source") "pinned source" else "${pin.scope.kindWord} of $sourceName",
    when {
        gone -> "no longer there"
        signInRequired -> "needs signing in again"
        availability == Availability.UNAVAILABLE -> "not connected"
        else -> null
    },
).joinToString(", ")

/**
 * The mark a pin is drawn with: the one the viewer chose for it (D-83), else its kind's (SRC-12). With [marksAway], one that is
 * not there now says so by its mark, as the navigation does; its page says why.
 */
internal fun AppState.pinIcon(place: PinnedPlace, marksAway: Boolean = false): dev.reflux.ui.components.Icon =
    if (marksAway && (place.gone || place.signInRequired || place.availability == Availability.UNAVAILABLE)) dev.reflux.ui.components.Icon.OFFLINE
    else dev.reflux.library.PinIcon.of(place.pin.icon)?.let { with(dev.reflux.ui.components.PinMarksAccess) { it.mark } }
        ?: dev.reflux.ui.screens.iconOf(place.pin.scope, kindOf(place.pin.source), typeOf(place.pin.source))
