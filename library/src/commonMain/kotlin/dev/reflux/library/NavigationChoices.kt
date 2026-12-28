package dev.reflux.library

/**
 * What a phone's bar holds beside Home, Movies, Shows and Search (the developer's direction of 2026-12-19, D-83): nothing, one
 * of the profile's pinned places, or Collections. The bar never holds more than five.
 */
sealed interface BarChoice {
    /** The four destinations alone. */
    data object None : BarChoice

    /** The profile's collections. */
    data object Collections : BarChoice

    /** One pinned place. */
    data class Place(val scope: LibraryScope.OfSource) : BarChoice
}

/**
 * How a profile arranged its navigation beyond its pins' order, icons and visibility (D-83).
 *
 * [collectionsShown]: whether Collections is a place in the navigation. It is not one every profile must pass through: a
 * profile that never set it sees it only once it has collections of its own, so nobody who made collections loses the way to
 * them, and nobody without any is given an empty destination. [bar] is the phone bar's fifth place, as it is drawn now.
 */
data class NavigationChoices(val collectionsShown: Boolean, val bar: BarChoice, val barChosen: Boolean)

/** The keys of the profile's settings that hold its choices. */
object NavigationKeys {
    const val BAR = "nav.bar"
    const val COLLECTIONS = "nav.collections"
}

/** The active profile's navigation choices, resolved against what it has now. */
fun Library.navigationChoices(): NavigationChoices {
    val stored = profileSetting(NavigationKeys.BAR)
    val collections = when (profileSetting(NavigationKeys.COLLECTIONS)) {
        "on" -> true
        "off" -> false
        // Put in the bar and never turned off: the profile wants it.
        else -> stored == "collections" || userCollections().isNotEmpty() || hasServerCollections()
    }
    val shown = pinList().shown
    val chosen = when {
        stored == null -> null
        stored == "none" -> BarChoice.None
        stored == "collections" -> BarChoice.Collections.takeIf { collections }
        stored.startsWith("place:") -> scopeOf(stored.removePrefix("place:"))?.takeIf { scope -> shown.any { it.scope == scope } }?.let(BarChoice::Place)
        else -> null
    }
    // Unset, or a place since unpinned, hidden or turned off: the first place the profile shows, which is where a pin made on a
    // phone goes; with nothing pinned, Collections where it is shown.
    val bar = chosen ?: shown.firstOrNull()?.let { BarChoice.Place(it.scope) } ?: if (collections) BarChoice.Collections else BarChoice.None
    return NavigationChoices(collections, bar, barChosen = chosen != null)
}

/** Keeps [choice] as the phone bar's fifth place for the active profile; null goes back to the rule for a profile that never chose. */
fun Library.setBarChoice(choice: BarChoice?) = setProfileSetting(
    NavigationKeys.BAR,
    when (choice) {
        null -> null
        BarChoice.None -> "none"
        BarChoice.Collections -> "collections"
        is BarChoice.Place -> "place:" + keyOf(choice.scope)
    },
)

/** Shows or hides Collections in the active profile's navigation; null goes back to the rule for a profile that never chose. */
fun Library.setCollectionsShown(shown: Boolean?) = setProfileSetting(NavigationKeys.COLLECTIONS, shown?.let { if (it) "on" else "off" })

private fun keyOf(scope: LibraryScope.OfSource): String = when {
    scope.section != null -> listOf("library", escaped(scope.sourceId.value), escaped(scope.section))
    scope.folder != null -> listOf("folder", escaped(scope.sourceId.value), escaped(scope.folder))
    else -> listOf("source", escaped(scope.sourceId.value), "")
}.joinToString("|")

private fun scopeOf(key: String): LibraryScope.OfSource? {
    val parts = key.split('|')
    if (parts.size != 3 || parts[1].isEmpty()) return null
    val source = dev.reflux.core.model.SourceId(unescaped(parts[1]))
    val place = unescaped(parts[2])
    return when (parts[0]) {
        "source" -> LibraryScope.OfSource(source)
        "library" -> LibraryScope.OfSource(source, section = place).takeIf { place.isNotEmpty() }
        "folder" -> LibraryScope.OfSource(source, folder = place).takeIf { place.isNotEmpty() }
        else -> null
    }
}
