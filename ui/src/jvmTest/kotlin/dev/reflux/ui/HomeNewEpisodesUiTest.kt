package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import dev.reflux.core.model.Episode
import dev.reflux.library.HomeLayout
import dev.reflux.library.HomeSection
import dev.reflux.library.setProfileSetting
import dev.reflux.ui.components.NEW_EPISODE_SHOWS_POSTER
import dev.reflux.ui.components.NEW_EPISODE_STILL
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * HOME-12, D-61 and D-72: New Episodes draws each new episode as its own landscape card, naming the show and the episode, several
 * to a show; Home's row headings have no line of explanation under them, which a screen reader still has.
 */
@OptIn(ExperimentalTestApi::class)
class HomeNewEpisodesUiTest {
    /**
     * The fixtures' episodes air when their catalog says: Breaking Bad's first season in February 2008, with stills; Severance's in
     * February 2022, with none. The clock is set a week after, so the season is new; the first episode is watched, so the show is started.
     */
    private fun world(show: String, year: Int): TestWorld = populated().also { world ->
        world.clock = java.time.LocalDate.of(year, 2, 25).toEpochDay() * 86_400_000L + 43_200_000L
        val episodes = world.episodes(show).map { it.item as Episode }.filter { it.seasonNumber == 1 }.sortedBy { it.episodeNumber }
        world.library.setWatched(episodes.first().id, true)
        // Only New Episodes is shown, so it is near the top at every size.
        world.library.setProfileSetting(HomeLayout.KEY, HomeLayout(hidden = HomeSection.entries.toSet() - HomeSection.NEW_EPISODES).encode())
    }

    @Test
    fun eachNewEpisodeIsItsOwnLandscapeCardAndTheHeadingHasNoLineUnderIt() {
        for (size in ReviewSize.entries) {
            val world = world("Breaking Bad", 2008)
            screen(world, FakePlatform(television = size.television), width = size.width, height = size.height, density = size.density) { _ ->
                await("New Episodes (${size.name})") { onAllNodes(hasText("New Episodes")).fetchSemanticsNodes().isNotEmpty() }
                await("its cards") {
                    onAllNodes(hasTestTag(NEW_EPISODE_STILL) or hasTestTag(NEW_EPISODE_SHOWS_POSTER), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
                }
                // The words: the show, then the episode's number and title; a card says both to a screen reader.
                assertTrue(saysAnywhere("Breaking Bad"), "the show's name")
                assertTrue(saysAnywhere("S1 · E2") || saysAnywhere("S1 · E3") || saysAnywhere("S1 · E4"), "an episode's number")
                // No line of explanation: the reason is not drawn as text...
                assertTrue(onAllNodes(hasText("released in the last", substring = true)).fetchSemanticsNodes().isEmpty(), "no subtitle under the heading (${size.name})")
                // ...and is still what a screen reader hears with the heading.
                val said = onAllNodes(SemanticsMatcher("heading with its reason") { node ->
                    node.config.getOrNull(SemanticsProperties.StateDescription)?.contains("released in the last") == true
                }, useUnmergedTree = true).fetchSemanticsNodes()
                assertTrue(said.isNotEmpty(), "the heading carries its reason (${size.name})")
                assertTrue(onAllNodes(hasTestTag(NEW_EPISODE_STILL), useUnmergedTree = true).fetchSemanticsNodes().size >= (if (size.width >= 960) 3 else 1), "each new episode is a card of its own, with its still (${size.name})")
                if (size == ReviewSize.DESKTOP || size == ReviewSize.TELEVISION || size == ReviewSize.PHONE) save("home12-new-episodes-${size.name.lowercase()}")
            }
        }
    }

    /** B-204's convention: an episode without a still shows its show's poster upright in the 16:9 frame. */
    @Test
    fun anEpisodeWithoutAStillShowsItsShowsPosterInTheFrame() {
        val world = world("Severance", 2022)
        screen(world, width = 1440, height = 900) { _ ->
            await("its cards") { onAllNodes(hasTestTag(NEW_EPISODE_SHOWS_POSTER), useUnmergedTree = true).fetchSemanticsNodes().size >= 3 }
            assertTrue(onAllNodes(hasTestTag(NEW_EPISODE_STILL), useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
            assertTrue(saysAnywhere("Severance"))
            save("home12-new-episodes-no-still")
        }
    }
}
