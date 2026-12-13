package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.reflux.core.model.Availability
import dev.reflux.core.source.MediaSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.sources.local.LocalFolderSource
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val here = listOf("Heat (1995)/Heat.1995.1080p.x264.mkv", "Arrival (2016)/Arrival.2016.1080p.x264.mkv", "Alien (1979).mkv", "Parasite (2019).mkv", "Whiplash (2014).mkv")
private val there = listOf("Dune (2021)/Dune.2021.2160p.mkv", "Interstellar (2014)/Interstellar.2014.2160p.mkv", "Mad Max Fury Road (2015)/Mad.Max.2015.mkv", "The Matrix (1999).mkv", "Blade Runner 2049 (2017)/Blade.Runner.2049.2017.mkv")

/** Two sources, each with films that have a backdrop; [away] says which of them cannot be reached. */
class TwoSources(metadata: Boolean = true) {
    val world = TestWorld(metadata)
    val other: LocalFolderSource
    val otherRoot: java.io.File = world.mediaRoot().resolveSibling("Other").apply { mkdirs() }

    init {
        other = LocalFolderSource(otherRoot.toPath(), "Other")
        world.library.addSource(other, otherRoot.toString())
        world.registry.register(other)
    }

    fun setAway(source: MediaSource, away: Boolean) {
        val seen = if (away) Availability.UNAVAILABLE else Availability.AVAILABLE
        val replacement = object : MediaSource by source {
            override suspend fun availability() = seen
        }
        world.registry.register(replacement)
        runBlocking { world.library.refreshAvailability(replacement) }
    }
}

internal fun twoSources(): TwoSources = TwoSources().also { sources ->
    // The first source's files are made by the world; the second's by hand, with dates of their own.
    here.forEach { sources.world.file(it) }
    there.forEachIndexed { i, relative ->
        java.io.File(sources.otherRoot, relative).apply { parentFile.mkdirs(); writeBytes(ByteArray(8)); setLastModified(sources.world.clock - 5 * 86_400_000L + i * 7_200_000L) }
    }
    runBlocking { sources.world.pipeline.refresh() }
}


/**
 * The hero when sources are away (HOME-06, AC-HOME-06-6 and -7): works that can be played come first and alone while there are
 * any; with none, a few works that are away, said so in words, with the way to Sources; and the hero follows a source going and
 * coming back without a restart, keeping the work on show while it qualifies.
 */
@OptIn(ExperimentalTestApi::class)
class HeroStatesTest {
    private fun DesktopComposeUiTest.dotTitles(): List<String> =
        onAllNodes(SemanticsMatcher("a suggestion's dot") { it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Suggestion ") == true })
            .fetchSemanticsNodes().map { it.config[SemanticsProperties.ContentDescription].first().substringAfter(": ") }

    private fun DesktopComposeUiTest.shownTitle(): String? =
        onAllNodes(SemanticsMatcher("a suggestion's dot") { it.config.getOrNull(SemanticsProperties.Selected) == true && it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Suggestion ") == true })
            .fetchSemanticsNodes().firstOrNull()?.config?.get(SemanticsProperties.ContentDescription)?.first()?.substringAfter(": ")

    private val thereTitles = setOf("Dune", "Interstellar", "Mad Max: Fury Road", "The Matrix", "Blade Runner 2049")

    @Test
    fun withAllSourcesHereBothSourcesAreShownAndNothingIsSaidOfAbsence() {
        val sources = twoSources()
        screen(sources.world) { _ ->
            awaitText("Recently Added")
            await("the hero's dots", state = { dotTitles() }) { dotTitles().size >= 4 }
            assertTrue(dotTitles().any { it in thereTitles } && dotTitles().any { it !in thereTitles })
            assertTrue(onAllNodesWithText("None of your sources is connected", substring = true).fetchSemanticsNodes().isEmpty())
        }
    }

    @Test
    fun whileOneWorkCanBePlayedNoWorkThatIsAwayIsInTheHero() {
        val sources = twoSources()
        sources.setAway(sources.other, true)
        screen(sources.world) { _ ->
            awaitText("Recently Added")
            await("the hero's dots", state = { dotTitles() }) { dotTitles().isNotEmpty() }
            val titles = dotTitles()
            assertTrue(titles.none { it in thereTitles }, "only works that can be played now: $titles")
            assertTrue(titles.isNotEmpty())
            assertTrue(onAllNodesWithText("None of your sources is connected", substring = true).fetchSemanticsNodes().isEmpty())
            onNodeWithText("Play").assertExists()
        }
    }

    @Test
    fun withEverySourceAwayTheHeroSaysSoAndOffersSourcesInsteadOfPlay() {
        val sources = twoSources()
        sources.setAway(sources.other, true)
        sources.setAway(sources.world.source, true)
        screen(sources.world) { app ->
            awaitText("Recently Added")
            await("the hero's dots", state = { dotTitles() }) { dotTitles().isNotEmpty() }
            assertTrue(dotTitles().size <= 3, "at most three: ${dotTitles()}")
            await("the words", state = { null }) { onAllNodesWithText("None of your sources is connected", substring = true).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(onAllNodesWithText("Play").fetchSemanticsNodes().isEmpty(), "nothing to press Play on")
            // The hero's own button, not the navigation's: the one furthest from the window's start.
            val button = onAllNodesWithText("Sources").fetchSemanticsNodes().maxBy { it.boundsInRoot.left }
            runOnIdle { button.config[androidx.compose.ui.semantics.SemanticsActions.OnClick].action?.invoke() }
            await("Sources opens", state = { app.navigator.current }) { app.navigator.current is Destination.Sources }
        }
    }

    @Test
    fun theHeroFollowsASourceGoingAndComingBackAndKeepsTheWorkOnShow() {
        val sources = twoSources()
        screen(sources.world) { app ->
            awaitText("Recently Added")
            await("the hero's dots", state = { dotTitles() }) { dotTitles().size >= 4 }
            onNodeWithContentDescription("Stop moving through suggestions").performClick()
            // Step to a work of the first source, which stays when the other goes.
            var guard = 0
            while (shownTitle() in thereTitles && guard++ < 10) { onNodeWithContentDescription("Next suggestion").performClick(); waitForIdle() }
            val staying = shownTitle()!!
            sources.setAway(sources.other, true)
            runOnIdle { app.invalidate() }
            await("the other source's works leave the hero", state = { dotTitles() }) { dotTitles().none { it in thereTitles } }
            assertEquals(staying, shownTitle(), "the work on show stays while it qualifies")
            sources.setAway(sources.other, false)
            runOnIdle { app.invalidate() }
            await("and they come back", state = { dotTitles() }) { dotTitles().any { it in thereTitles } }
            assertEquals(staying, shownTitle(), "and it is still the one on show")
            // The one on show goes: the first is shown.
            sources.setAway(sources.world.source, true)
            runOnIdle { app.invalidate() }
            await("the first source's works leave", state = { dotTitles() }) { dotTitles().none { it !in thereTitles } }
            assertEquals(dotTitles().first(), shownTitle(), "what was on show is gone, so the first is")
        }
    }
}
