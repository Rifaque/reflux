package dev.reflux.library

import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Movie
import dev.reflux.core.model.WatchState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * What the hero features (HOME-06): by claims on the viewer's attention, then a pick of the day and the profile, never by
 * title; works that can be played now while there are any; a reason for each that its rule makes true.
 */
class FeaturedTest {
    private fun movie(
        title: String,
        id: String = "m-${title.hashCode().toUInt()}",
        backdrop: Boolean = true,
        watched: Boolean = false,
        away: Boolean = false,
        rating: Double? = 8.0,
    ) = LibraryEntry(
        item = Movie(MediaId(id), title, 2000),
        artwork = if (backdrop) mapOf(ArtworkKind.BACKDROP to ArtworkLocator.Remote("https://img/$id.jpg")) else emptyMap(),
        watchState = if (watched) WatchState(MediaId(id), completed = true) else null,
        availability = if (away) Availability.UNAVAILABLE else Availability.AVAILABLE,
        favorite = false,
        metadata = rating?.let { rated(it) },
    )

    private fun rated(rating: Double) = ItemMetadata(
        ref = null, title = null, originalTitle = null, overview = null, tagline = null, genres = emptyList(), runtimeMinutes = null,
        releaseDate = null, rating = rating, contentRating = null, externalIds = emptyMap(),
    )

    private fun select(inputs: HeroInputs, day: Long = 1, viewer: String = "main") = Hero.select(inputs, day, viewer)
    private fun titles(selection: HeroSelection) = selection.picks.map { it.entry.item.title }

    // The tester's library began with "2 Fast 2 Furious": alphabetical order is what must not decide.
    private val library = listOf("2 Fast 2 Furious", "Alien", "Blade Runner", "Casablanca", "Dune", "Heat", "Jaws", "Memento", "Psycho", "Rocky", "Se7en", "Up")
        .map { movie(it) }

    @Test
    fun whatTheViewerIsInTheMiddleOfComesFirst() {
        val halfway = movie("Zodiac")
        val picks = select(HeroInputs(continuing = listOf(halfway), library = library)).picks
        assertEquals(halfway, picks.first().entry)
        assertEquals(HeroReason.CONTINUE, picks.first().reason)
        // One without a backdrop gives way to the next thing to continue.
        assertEquals(halfway, select(HeroInputs(continuing = listOf(movie("Bare", backdrop = false), halfway), library = library)).picks.first().entry)
    }

    @Test
    fun theOrderHoldsThroughADayAndChangesFromDayToDay_neverAlphabetically() {
        val picks = (0L until 30L).map { day -> titles(select(HeroInputs(library = library), day)) }
        assertEquals(picks, (0L until 30L).map { day -> titles(select(HeroInputs(library = library.shuffled()), day)) }, "the order things are listed in decides nothing")
        assertTrue(picks.map { it.first() }.toSet().size >= 6, "a month opens on many works: ${picks.map { it.first() }}")
        assertTrue(picks.count { it.first() == "2 Fast 2 Furious" } < 8, "the alphabetically first is no more likely than any other")
        assertEquals(picks.first(), titles(select(HeroInputs(library = library), 0)), "the same day is the same all day, however often it is read")
        assertTrue(picks.toSet().size > 10, "the next day's order is another")
    }

    @Test
    fun twoProfilesDoNotSeeTheSameHeroEveryDay() {
        val differs = (0L until 30L).count { day -> titles(select(HeroInputs(library = library), day, "main")) != titles(select(HeroInputs(library = library), day, "sam")) }
        assertTrue(differs > 20, "two profiles' heroes differ on most days: $differs of 30")
    }

    @Test
    fun watchedWorksStepAsideWhileAnythingIsUnwatched() {
        val watched = library.map { movie(it.item.title, it.item.id.value, watched = it.item.title != "Heat") }
        repeat(10) { day -> assertEquals("Heat", titles(select(HeroInputs(library = watched), day.toLong())).first()) }
        val allWatched = library.map { movie(it.item.title, it.item.id.value, watched = true) }
        // D-77 (AC-HOME-10-2): what the profile finished is never suggested again, even when nothing else is left.
        assertEquals(0, select(HeroInputs(library = allWatched)).picks.size, "with everything finished, the library suggests nothing")
        assertEquals(listOf("Heat"), titles(select(HeroInputs(library = watched))), "only the unfinished one")
    }

    @Test
    fun withTiesTheLowerIdentityGoesFirstAndTheTitleNeverDecides() {
        val ties = listOf(movie("Zulu", id = "a", rating = 7.5), movie("Aardvark", id = "b", rating = 7.5), movie("Mid", id = "c", rating = 7.5))
        val one = titles(select(HeroInputs(library = ties)))
        assertEquals(one, titles(select(HeroInputs(library = ties.reversed()))))
        assertEquals(3, one.size)
    }

    @Test
    fun withEveryWorkAvailableNoneIsMarkedAway() {
        val selection = select(HeroInputs(library = library))
        assertEquals(false, selection.awayOnly)
        assertEquals(Hero.MAX, selection.picks.size)
        assertTrue(selection.picks.all { it.entry.availability == Availability.AVAILABLE })
    }

    @Test
    fun withSomeAwayTheyAreLeftOutWhileOneCanBePlayed() {
        // B-062, AC-HOME-06-6: a work whose source is away offers nothing to press.
        val mostlyAway = library.map { movie(it.item.title, it.item.id.value, away = it.item.title != "Jaws") }
        repeat(10) { day -> assertEquals(listOf("Jaws"), titles(select(HeroInputs(library = mostlyAway), day.toLong()))) }
        val awayHalfway = movie("Zodiac", away = true)
        val readyHalfway = movie("Heat")
        assertEquals(listOf("Heat"), titles(select(HeroInputs(continuing = listOf(awayHalfway, readyHalfway), library = emptyList()))), "what is being continued is not exempt")
        assertEquals(false, select(HeroInputs(continuing = listOf(awayHalfway, readyHalfway))).awayOnly)
    }

    @Test
    fun withAllAwayThereAreAtMostThreeAndTheSelectionSaysSo() {
        val away = library.map { movie(it.item.title, it.item.id.value, away = true) }
        val selection = select(HeroInputs(library = away))
        assertEquals(true, selection.awayOnly)
        assertEquals(Hero.AWAY_MAX, selection.picks.size)
        val continuingAway = movie("Zodiac", away = true)
        assertEquals(continuingAway, select(HeroInputs(continuing = listOf(continuingAway), library = away)).picks.first().entry, "with nothing playable, what is continued still leads")
    }

    @Test
    fun withoutABackdropNothingIsShown() {
        assertEquals(HeroSelection.NONE, select(HeroInputs(library = library.map { movie(it.item.title, it.item.id.value, backdrop = false) })))
        assertEquals(HeroSelection.NONE, select(HeroInputs()))
        // Works without a backdrop are not counted as playable ones either: the rest is still all away.
        val mixed = listOf(movie("Bare", backdrop = false), movie("Gone", away = true))
        assertEquals(true, select(HeroInputs(library = mixed)).awayOnly)
    }

    @Test
    fun theClaimsComeInTheirOrderEachWorkOnceWithItsOwnReason() {
        val continuing = movie("Cont")
        val episodes = listOf(movie("Ep1"), movie("Ep2"), movie("Ep3"))
        val added = listOf(movie("Add1"), movie("Add2"), movie("Add3"), episodes[0])
        val favorite = movie("Fav", rating = null)
        val selection = select(HeroInputs(listOf(continuing), episodes, added, listOf(favorite, library[0]), library + continuing + episodes + added + favorite))
        val reasons = selection.picks.map { it.entry.item.title to it.reason }
        assertEquals(listOf("Cont" to HeroReason.CONTINUE, "Ep1" to HeroReason.NEW_EPISODE, "Ep2" to HeroReason.NEW_EPISODE, "Add1" to HeroReason.ADDED, "Add2" to HeroReason.ADDED), reasons.take(5))
        assertEquals(selection.picks.size, selection.picks.map { it.entry.item.id }.toSet().size, "none twice")
        assertTrue(selection.picks.size <= Hero.MAX)
        val rated = selection.picks.filter { it.reason == HeroReason.RATED }
        assertTrue(rated.isNotEmpty() && rated.all { !it.entry.watched && (it.entry.metadata?.rating ?: 0.0) >= Hero.RATING_FLOOR }, "a work that says it is high rated is")
        assertTrue(selection.picks.any { it.entry == favorite && it.reason == HeroReason.FAVORITE }, "a favorite keeps its place among the rest")
    }

    @Test
    fun aWorkWithoutAHighRatingNeverSaysItIsHighRated() {
        val poor = (1..12).map { movie("Poor $it", rating = 5.0) } + movie("Unrated", rating = null)
        val picks = select(HeroInputs(library = poor)).picks
        assertTrue(picks.isNotEmpty() && picks.none { it.reason == HeroReason.RATED })
        assertTrue(picks.all { it.reason == HeroReason.LIBRARY })
    }

    @Test
    fun aNewDayChangesTheOrderOfTheRatedButNotWhatItIsMadeOf() {
        val one = select(HeroInputs(library = library), day = 10)
        val other = select(HeroInputs(library = library), day = 11)
        assertEquals(one.picks.map { it.entry.item.id }.toSet().size, one.picks.size)
        assertNotEquals(titles(one), titles(other))
    }
}
