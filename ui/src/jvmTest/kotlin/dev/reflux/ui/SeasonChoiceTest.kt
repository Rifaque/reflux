package dev.reflux.ui

import dev.reflux.core.model.MediaId
import dev.reflux.library.createProfile
import dev.reflux.library.switchProfile
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.EpisodeActivity
import dev.reflux.ui.state.detailsModel
import dev.reflux.ui.state.seasonBeingWatched
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** The season a show's page opens at (DETAIL-05): the one of the episode watched last, whatever was finished before it. */
class SeasonChoiceTest {
    private fun at(season: Int, episode: Int, time: Long) = EpisodeActivity(season, episode, time)

    // The page's order: the regular seasons, then the specials.
    private val seasons = listOf(1, 2, 3, 0)

    @Test
    fun theSeasonOfTheLatestEpisodeWinsEvenWhenTheEarlierSeasonWasNeverMarked() {
        // Season 1 has nothing; season 2's fourth episode was the last watched.
        assertEquals(1, seasonBeingWatched(seasons, listOf(at(2, 1, 100), at(2, 4, 400), at(2, 2, 200))))
    }

    @Test
    fun anEarlierSeasonWatchedAgainIsTheOneBeingWatched() {
        assertEquals(0, seasonBeingWatched(seasons, listOf(at(1, 2, 900), at(2, 4, 400), at(3, 1, 300))))
    }

    @Test
    fun withoutHistoryItIsTheFirstRegularSeasonAndNeverTheSpecials() {
        assertEquals(0, seasonBeingWatched(seasons, emptyList()))
        assertEquals(1, seasonBeingWatched(listOf(0, 2, 3), emptyList()), "the first regular one, when there is no season 1")
    }

    @Test
    fun theSpecialsAreSkippedEvenWhenTheyWereWatchedLast() {
        assertEquals(1, seasonBeingWatched(seasons, listOf(at(2, 1, 100), at(0, 1, 500))))
        assertEquals(0, seasonBeingWatched(seasons, listOf(at(0, 1, 500))), "only the specials watched: still the first season")
    }

    @Test
    fun theSpecialsAreTheChoiceOnlyWhenTheyAreAllThereIs() {
        assertEquals(0, seasonBeingWatched(listOf(0), emptyList()))
        assertEquals(0, seasonBeingWatched(listOf(0), listOf(at(0, 1, 5))))
    }

    @Test
    fun activityInASeasonTheShowDoesNotHaveIsIgnored() {
        assertEquals(0, seasonBeingWatched(seasons, listOf(at(9, 1, 900))))
    }

    @Test
    fun aTieGoesToTheLaterSeasonThenTheLaterEpisodeWhateverTheOrder() {
        val tied = listOf(at(1, 1, 100), at(2, 3, 100), at(2, 7, 100), at(1, 9, 100))
        assertEquals(1, seasonBeingWatched(seasons, tied))
        assertEquals(1, seasonBeingWatched(seasons, tied.reversed()))
        assertEquals(1, seasonBeingWatched(seasons, tied.shuffled(java.util.Random(7))))
        // A whole show marked at once opens at its last season.
        assertEquals(2, seasonBeingWatched(seasons, listOf(at(1, 1, 50), at(2, 1, 50), at(3, 1, 50))))
    }

    private fun world() = TestWorld(metadata = false).also {
        for (season in 1..3) for (episode in 1..4) it.file("Show/Season $season/Show.S%02dE%02d.mkv".format(season, episode))
        it.file("Show/Season 0/Show.S00E01.mkv")
        runBlocking { it.pipeline.refresh() }
    }

    @Test
    fun theModelOpensAtTheSeasonOfTheLastEpisodePlayedForTheActiveProfileAlone() {
        val world = world()
        val show = world.library.shows().single().item.id
        fun episode(season: Int, number: Int) = world.library.showDetail(show)!!.seasons.single { it.season.number == season }.episodes[number - 1].item.id
        fun opensAt() = assertNotNull(world.library.detailsModel(show, testDevice)).let { it.seasons[it.initialSeason].season.number }
        assertEquals(1, opensAt(), "no history")

        // The first profile watched the fourth episode of season 2 last, with season 1 never marked.
        world.clock += 1000
        world.library.progress(episode(1, 1), 60_000, 3_000_000)
        world.clock += 1000
        world.library.setWatched(episode(2, 4), true)
        assertEquals(2, opensAt())

        // Another profile has its own history.
        val sam = world.library.createProfile("Sam")
        world.library.switchProfile(sam)
        assertEquals(1, opensAt(), "Sam has watched nothing")
        world.clock += 1000
        world.library.progress(episode(3, 2), 90_000, 3_000_000)
        assertEquals(3, opensAt())
    }

    @Test
    fun anEpisodeMarkedUnwatchedNoLongerCounts() {
        val world = world()
        val show = world.library.shows().single().item.id
        val third = world.library.showDetail(show)!!.seasons.single { it.season.number == 3 }.episodes[0].item.id
        world.clock += 1000
        world.library.setWatched(third, true)
        world.clock += 1000
        world.library.setWatched(third, false)
        val model = assertNotNull(world.library.detailsModel(show, testDevice))
        assertEquals(1, model.seasons[model.initialSeason].season.number)
    }

    @Test
    fun aLinkNeverFallsBackToTheFirstSeasonAndAnOldDestinationStillMeansTheSame() {
        // A destination written before seasons could be named is the same as one that names none.
        assertEquals(Destination.Details(MediaId("a")), Destination.Details(MediaId("a"), season = null, episode = null))
        assertEquals(null, Destination.Details(MediaId("a")).season)
    }
}
