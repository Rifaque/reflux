package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.IntSize
import dev.reflux.core.input.Key
import dev.reflux.library.createProfile
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Acceptance criteria of everyday use that no other test names. */
@OptIn(ExperimentalTestApi::class, androidx.compose.ui.InternalComposeUiApi::class)
class EverydayCriteriaTest {
    private fun SemanticsNode.words(): String =
        (config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString() ?: "") + "|" +
            (config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text } ?: "")

    private fun DesktopComposeUiTest.focusedCard(): SemanticsNode = onNode(isFocused()).fetchSemanticsNode()

    /** AC-PROF-06-1: from any page a switch takes two actions: the profile entry of the navigation, then the profile. */
    @Test
    fun fromEveryPageAProfileIsTwoClicksAway() {
        val world = populated()
        world.library.createProfile("Sam")
        screen(world, height = 1000) { app ->
            await("both profiles") { app.profiles.size == 2 }
            val film = world.movie("Heat").item.id
            val pages = listOf(
                Destination.Home, Destination.Movies, Destination.Shows, Destination.Search, Destination.Downloads,
                Destination.Collections, Destination.Sources, Destination.Settings, Destination.Details(film),
            )
            for (page in pages) {
                val watching = app.activeProfile!!.name
                val other = app.profiles.first { it.name != watching }.name
                runOnIdle { app.navigator.open(page) }
                await("$page") { app.navigator.current == page }
                // The entry carries the name of whoever is watching.
                onNode(destination(watching)).performClick()
                await("the profiles, from $page") { app.navigator.current == Destination.Profiles }
                onNode(hasText(other) and hasClickAction()).performScrollTo().performClick()
                await("$other watching, from $page") { app.activeProfile?.name == other && app.profileGate == null }
            }
        }
    }

    /** AC-HOME-02-2: a work without artwork or a year stands in Recently Added like any other, and the row stays whole. */
    @Test
    fun aWorkWithoutArtworkOrYearStandsInTheRowLikeAnyOther() {
        val world = populated()
        world.file("Zebra Crossing.mkv")
        runBlocking { world.pipeline.refresh() }
        assertEquals(null, (world.movie("Zebra Crossing").item as dev.reflux.core.model.Movie).year)
        screen(world, height = 1400) { _ ->
            awaitText("Recently Added")
            awaitText("Zebra Crossing")
            waitForIdle()
            fun card(words: String) = (hasText(words, substring = true) or hasContentDescription(words, substring = true)) and hasClickAction()
            // The card in Recently Added, the last of its name on the page (the hero may say it above).
            val bare = onAllNodes(card("Zebra Crossing")).fetchSemanticsNodes().maxBy { it.boundsInRoot.top }.boundsInRoot
            val row = onAllNodes(hasClickAction()).fetchSemanticsNodes().map { it.boundsInRoot }
                .filter { it != bare && abs(it.top - bare.top) < 1f && it.height > 100f && it.right < 1430f }
            assertTrue(row.isNotEmpty(), "other works stand beside it")
            assertTrue(row.all { abs(it.width - bare.width) < 1f && abs(it.height - bare.height) < 1f }, "one size: $bare beside $row")
        }
    }

    /** AC-PERF-03-2: a window that passes from one layout class to another keeps focus on its card, and the card in sight. */
    @Test
    fun aChangeOfLayoutClassKeepsTheCardInFocusAndInSight() {
        val world = populated()
        for (i in 10..90) world.file("Film $i (2001).mkv")
        runBlocking { world.pipeline.refresh() }
        screen(world, width = 1400, height = 900) { app ->
            runOnIdle { app.go(Destination.Movies) }
            await("Movies") { app.navigator.current == Destination.Movies }
            waitForIdle()
            repeat(5) { remote(app, Key.ARROW_DOWN); mainClock.advanceTimeBy(300); waitForIdle() }
            val card = focusedCard().words()
            assertTrue(card.contains("Film") || card.length > 1, "a card has focus: $card")
            for ((width, height) in listOf(1000 to 900, 700 to 900, 412 to 915, 700 to 900, 1000 to 900, 1400 to 900)) {
                scene.size = IntSize(width, height)
                waitForIdle()
                mainClock.advanceTimeBy(1_000)
                waitForIdle()
                assertEquals(card, focusedCard().words(), "focus at $width x $height")
                val bounds = focusedCard().boundsInRoot
                assertTrue(bounds.bottom > 0f && bounds.top < height && bounds.height > 0f, "in sight at $width x $height: $bounds")
            }
        }
    }
}
