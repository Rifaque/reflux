package dev.reflux.library

import dev.reflux.core.model.SourceId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The navigation a profile arranges (D-83): a pin's own mark and visibility, kept so that Beta 3 still reads the pins, and the
 * phone bar's fifth place and Collections' place, each resolved against what the profile has now.
 */
class NavigationChoicesTest {
    private val library = Library(testDatabase()) { 1_790_000_000_000L }
    private val films = LibraryScope.OfSource(SourceId("attic"), section = "films")
    private val anime = LibraryScope.OfSource(SourceId("attic"), section = "anime")
    private val share = LibraryScope.OfSource(SourceId("share"))

    private fun pins(vararg scopes: LibraryScope.OfSource) =
        library.setPinList(scopes.fold(library.pinList()) { list, at -> list.with(Pin(at.sourceId, at.section, at.folder, at.section ?: "Share")) })

    @Test
    fun aPinWithNothingChosenIsStoredExactlyAsBeta3StoredIt() {
        pins(films)
        assertEquals("v1;library|attic|films|films", library.profileSetting(PinList.KEY))
    }

    @Test
    fun aChosenMarkAndHidingAreKeptAndReadBackAndBeta3ReadsTheRestAsItWas() {
        pins(films, anime)
        library.setPinList(library.pinList().changed(films) { it.copy(icon = PinIcon.STAR.key) }.changed(anime) { it.copy(hidden = true) })
        val again = PinList.decode(library.profileSetting(PinList.KEY))
        assertEquals(PinIcon.STAR.key, again.pins.first { it.scope == films }.icon)
        assertTrue(again.pins.first { it.scope == anime }.hidden)
        assertEquals(listOf(films), again.shown.map { it.scope })
        // Beta 3 reads the first four fields of each entry and ignores the rest: what it would see is the same pins, in order.
        val stored = library.profileSetting(PinList.KEY)!!.removePrefix("v1;").split(';')
        assertEquals(listOf(listOf("library", "attic", "films", "films"), listOf("library", "attic", "anime", "anime")), stored.map { it.split('|').take(4) })
        // Moving keeps what was chosen.
        val moved = again.moved(anime, -1)
        assertEquals(listOf(anime, films), moved.pins.map { it.scope })
        assertEquals(PinIcon.STAR.key, PinList.decode(moved.encode()).pins.first { it.scope == films }.icon)
    }

    @Test
    fun anUnknownMarkIsNotAMarkAndAnUnknownOptionIsIgnored() {
        library.setProfileSetting(PinList.KEY, "v1;library|attic|films|Films|icon%3dlava,glow")
        val pin = library.pinList().pins.single()
        assertEquals("lava", pin.icon)
        assertEquals(null, PinIcon.of(pin.icon))
        assertFalse(pin.hidden)
    }

    @Test
    fun thePhoneBarHoldsTheFirstShownPlaceUntilTheProfileChooses() {
        assertEquals(BarChoice.None, library.navigationChoices().bar)
        pins(films, share)
        assertEquals(BarChoice.Place(films), library.navigationChoices().bar)
        assertFalse(library.navigationChoices().barChosen)
        library.setPinList(library.pinList().changed(films) { it.copy(hidden = true) })
        assertEquals(BarChoice.Place(share), library.navigationChoices().bar, "a hidden place is not in the bar")
        library.setBarChoice(BarChoice.None)
        assertEquals(BarChoice.None, library.navigationChoices().bar, "the four destinations alone, when chosen")
        library.setBarChoice(BarChoice.Place(share))
        assertEquals(BarChoice.Place(share), library.navigationChoices().bar)
        assertTrue(library.navigationChoices().barChosen)
        // Unpinned: the bar falls back to the rule rather than to a place that is no longer pinned.
        library.setPinList(library.pinList().without(share))
        assertEquals(BarChoice.None, library.navigationChoices().bar)
        library.setBarChoice(BarChoice.Collections)
        assertEquals(BarChoice.Collections, library.navigationChoices().bar)
        assertTrue(library.navigationChoices().collectionsShown, "in the bar, it is in the navigation")
        library.setCollectionsShown(false)
        assertEquals(BarChoice.None, library.navigationChoices().bar, "turned off, it is in the bar no more")
        library.setCollectionsShown(true)
        assertEquals(BarChoice.Collections, library.navigationChoices().bar)
        // Never chosen: the first place pinned, and with none pinned Collections.
        library.setBarChoice(null)
        assertEquals(BarChoice.Collections, library.navigationChoices().bar)
        library.setPinList(library.pinList().changed(films) { it.copy(hidden = false) })
        assertEquals(BarChoice.Place(films), library.navigationChoices().bar)
    }

    @Test
    fun collectionsIsInTheNavigationOnceTheProfileHasSomeUnlessItChose() {
        assertFalse(library.navigationChoices().collectionsShown, "no collections: no empty destination")
        library.createCollection("Weekend")
        assertTrue(library.navigationChoices().collectionsShown, "made collections: the way to them is kept")
        library.setCollectionsShown(false)
        assertFalse(library.navigationChoices().collectionsShown)
        library.setCollectionsShown(true)
        assertTrue(library.navigationChoices().collectionsShown)
        library.setCollectionsShown(null)
        assertTrue(library.navigationChoices().collectionsShown)
    }

    /** B-348: Collections has a place among the pins, wherever it is put, after a restart too; and Beta 5 reads the pins as they are. */
    @Test
    fun collectionsHasAPlaceAmongThePinsThatIsKept() {
        pins(films, anime)
        assertEquals(listOf(films, anime, null), library.pinList().places, "last until it is put somewhere")
        library.setPinList(library.pinList().arranged(listOf(films, null, anime)))
        assertEquals(listOf(films, null, anime), library.pinList().places)
        assertEquals(listOf(films, anime), library.pinList().pins.map { it.scope })
        // What a Reflux that does not know of it does: leaves out what is not a pin, and keeps it where it is.
        val stored = library.profileSetting(PinList.KEY)!!
        assertEquals(listOf(4, 1, 4), stored.removePrefix("v1;").split(';').map { it.split('|').size })
        // A pin added, hidden or taken away leaves its place alone.
        library.setPinList(library.pinList().with(Pin(share.sourceId, null, null, "Share")).changed(anime) { it.copy(hidden = true) })
        assertEquals(listOf(films, null, anime, share), library.pinList().places)
        library.setPinList(library.pinList().without(films))
        assertEquals(listOf(null, anime, share), library.pinList().places)
        library.setPinList(library.pinList().arranged(listOf(share, anime, null)))
        assertEquals(listOf(share, anime, null), library.pinList().places)
    }

    @Test
    fun choicesAreTheProfilesOwn() {
        pins(films)
        library.setBarChoice(BarChoice.None)
        val other = library.createProfile("Other")
        library.switchProfile(other)
        assertEquals(BarChoice.None, library.navigationChoices().bar)
        assertFalse(library.navigationChoices().barChosen)
        pins(share)
        assertEquals(BarChoice.Place(share), library.navigationChoices().bar)
    }
}
