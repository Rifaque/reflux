package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performMouseInput
import dev.reflux.ui.state.AccessibilityPreferences
import dev.reflux.ui.screens.HERO_DWELL_MS
import dev.reflux.ui.state.Destination
import dev.reflux.library.profileSetting
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** RC 1 Part 2: Home's hero suggestions (K), a profile's Home rows (L), the interface size (O), and a card's heart (P1). */
@OptIn(ExperimentalTestApi::class)
class HomeChoicesTest {
    /** The hero's dots, as a screen reader has them: "Suggestion i of n: title", the one on show selected. */
    private fun DesktopComposeUiTest.dots(): List<Pair<String, Boolean>> =
        onAllNodes(androidx.compose.ui.test.SemanticsMatcher("a suggestion's dot") { node ->
            node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Suggestion ") == true
        }).fetchSemanticsNodes().map { node ->
            node.config[SemanticsProperties.ContentDescription].first() to (node.config.getOrNull(SemanticsProperties.Selected) == true)
        }

    private fun DesktopComposeUiTest.shown(): Int = dots().indexOfFirst { it.second }

    @Test
    fun theHeroTurnsThroughItsSuggestionsAndStopsWhenAsked() = screen(populated()) { _ ->
        awaitText("Recently Added")
        await("the hero's dots", state = { dots() }) { dots().size >= 2 }
        val count = dots().size
        assertTrue(count <= 10, "at most ten suggestions: $count")
        assertEquals(0, shown(), "Home opens on the featured work")
        assertEquals(count, dots().map { it.first.substringAfter(": ") }.toSet().size, "each work once")

        save("k-hero")
        mainClock.advanceTimeBy(HERO_DWELL_MS + 500)
        await("the next suggestion, by itself", state = { shown() }) { shown() == 1 }

        onNodeWithContentDescription("Next suggestion").performClick()
        await("a step on", state = { shown() }) { shown() == 2 }
        onNodeWithContentDescription("Previous suggestion").performClick()
        await("a step back", state = { shown() }) { shown() == 1 }
        onNodeWithContentDescription(dots().last().first).performClick()
        await("straight to the last", state = { shown() }) { shown() == count - 1 }
        onNodeWithContentDescription("Next suggestion").performClick()
        await("round to the first", state = { shown() }) { shown() == 0 }

        onNodeWithContentDescription("Stop moving through suggestions").performClick()
        mainClock.advanceTimeBy(HERO_DWELL_MS * 3)
        waitForIdle()
        assertEquals(0, shown(), "paused, it stays")
        assertTrue(onAllNodesWithContentDescription("Move through suggestions").fetchSemanticsNodes().isNotEmpty())
    }

    /**
     * B-138's finding: the crossfade drew the new picture in both layers, so the old one never faded out. A quarter of the way through a step,
     * the hero's picture (top right, clear of its words) is fitted as a mix of the old picture, the new one and a constant; the old
     * one must count in it. Drawn twice, the new picture alone explains it.
     */
    @Test
    fun theHerosPictureFadesFromTheOldSuggestionToTheNew() = screen(populated()) { _ ->
        awaitText("Recently Added")
        await("the hero's dots", state = { dots() }) { dots().size >= 2 }
        onNodeWithContentDescription("Stop moving through suggestions").performClick()
        waitForIdle()
        fun picture(): DoubleArray {
            val pixels = onRoot().captureToImage().toPixelMap()
            return buildList {
                for (y in (pixels.height * 5 / 100) until (pixels.height * 35 / 100) step 7)
                    for (x in (pixels.width * 60 / 100) until (pixels.width * 95 / 100) step 7)
                        pixels[x, y].let { add(it.red.toDouble()); add(it.green.toDouble()); add(it.blue.toDouble()) }
            }.toDoubleArray()
        }
        // The suggestions' order is shuffled for each session, and two neighbours can have test pictures of nearly the
        // same hue: step on until a suggestion's picture differs from the one before it, and measure that change.
        var old = picture()
        var measured = false
        for (step in 1 until dots().size) {
            mainClock.autoAdvance = false
            onNodeWithContentDescription("Next suggestion").performClick()
            mainClock.advanceTimeBy(150)
            val during = picture()
            mainClock.autoAdvance = true
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
            val new = picture()
            if (old.indices.none { kotlin.math.abs(old[it] - new[it]) > 0.05 }) {
                old = new
                continue
            }
            val share = oldShare(old, new, during)
            println("B-138 crossfade (step $step): the old picture's share = $share")
            assertTrue(share > 0.1, "part way, the old picture still shows through the new: its share is $share")
            measured = true
            break
        }
        assertTrue(measured, "two neighbouring suggestions' pictures differ")
    }

    /** Least squares of during = a·old + b·new + c; returns a. */
    private fun oldShare(old: DoubleArray, new: DoubleArray, during: DoubleArray): Double {
        val m = Array(3) { DoubleArray(3) }
        val v = DoubleArray(3)
        for (i in old.indices) {
            val row = doubleArrayOf(old[i], new[i], 1.0)
            for (r in 0..2) {
                v[r] += row[r] * during[i]
                for (c in 0..2) m[r][c] += row[r] * row[c]
            }
        }
        // Cramer's rule.
        fun det(a: Array<DoubleArray>) = a[0][0] * (a[1][1] * a[2][2] - a[1][2] * a[2][1]) -
            a[0][1] * (a[1][0] * a[2][2] - a[1][2] * a[2][0]) + a[0][2] * (a[1][0] * a[2][1] - a[1][1] * a[2][0])
        val d = det(m)
        val withV = Array(3) { r -> doubleArrayOf(v[r], m[r][1], m[r][2]) }
        return det(withV) / d
    }

    @Test
    fun withReducedMotionOrAScreenReaderItNeverMovesByItself() {
        for (preferences in listOf(AccessibilityPreferences(reduceMotion = true), AccessibilityPreferences(screenReader = true))) {
            val platform = FakePlatform().apply { accessibility = preferences }
            screen(populated(), platform) { _ ->
                awaitText("Recently Added")
                await("the hero's dots", state = { dots() }) { dots().size >= 2 }
                mainClock.advanceTimeBy(HERO_DWELL_MS * 3)
                waitForIdle()
                assertEquals(0, shown(), "$preferences: still the first")
                onNodeWithContentDescription("Next suggestion").performClick()
                await("$preferences: a step on when asked", state = { shown() }) { shown() == 1 }
            }
        }
    }

    @Test
    fun aProfileChoosesItsRowsAndTheirOrder() {
        val world = populated()
        // Tall enough for every row the page lists, with Reset to default at its end.
        screen(world, height = 3200) { app ->
            awaitText("Recently Added")
            app.navigator.open(Destination.HomeLayout)
            awaitText("Choose which rows Home shows for this profile, in what order, and with which cards. What is in each row of Reflux's own is still chosen for you.")
            assertTrue(SemanticsProperties.Disabled in onNodeWithContentDescription("Reset Home to its default").fetchSemanticsNode().config, "nothing to reset yet")
            val sheet = androidx.compose.ui.test.hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)
            fun inSheet(action: String) = onAllNodes(androidx.compose.ui.test.hasAnyAncestor(sheet) and androidx.compose.ui.test.hasContentDescription(action, substring = true))[0].performClick()
            onAllNodes(androidx.compose.ui.test.hasTestTag("row:recent"))[0].performClick()
            await("the sheet") { onAllNodes(sheet).fetchSemanticsNodes().isNotEmpty() }
            inSheet("Remove from Home")
            await("Recently Added hidden", state = { saysAnywhere("Not on Home") }) { saysAnywhere("Not on Home") }
            await("the sheet closed") { onAllNodes(sheet).fetchSemanticsNodes().isEmpty() }
            onAllNodes(androidx.compose.ui.test.hasTestTag("row:movies"))[0].performClick()
            await("the sheet") { onAllNodes(sheet).fetchSemanticsNodes().isNotEmpty() }
            inSheet("Move up")
            await("Movies moved") { runBlocking { dev.reflux.library.HomeLayout.decode(app.read { profileSetting(dev.reflux.library.HomeLayout.KEY) }) }.order.indexOf(dev.reflux.library.HomeSection.MOVIES) == dev.reflux.library.HomeSection.RECOMMENDED_ORDER.indexOf(dev.reflux.library.HomeSection.MOVIES) - 1 }
            runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
            await("the sheet closed") { onAllNodes(sheet).fetchSemanticsNodes().isEmpty() }
            app.navigator.back()
            awaitText("Movies")
            await("Home without Recently Added", state = { onAllNodesWithText("Recently Added").fetchSemanticsNodes().size }) { !saysAnywhere("Recently Added") }
            val stored = runBlocking { dev.reflux.library.HomeLayout.decode(app.read { profileSetting(dev.reflux.library.HomeLayout.KEY) }) }
            assertTrue(dev.reflux.library.HomeSection.RECENT in stored.hidden)
            assertEquals(dev.reflux.library.HomeSection.RECOMMENDED_ORDER.indexOf(dev.reflux.library.HomeSection.MOVIES) - 1, stored.order.indexOf(dev.reflux.library.HomeSection.MOVIES), "one place up")

            app.navigator.open(Destination.HomeLayout)
            await("the reset") { saysAnywhere("Reset Home") }
            save("l-home-layout")
            onNodeWithContentDescription("Reset Home to its default").performClick()
            app.navigator.back()
            awaitText("Recently Added")
        }
    }

    @Test
    fun theInterfaceSizeScalesWhatRefluxDrawsAndIsKept() {
        val world = populated()
        screen(world) { app ->
            awaitText("Recently Added")
            fun height() = onAllNodesWithText("Recently Added").fetchSemanticsNodes().first().size.height
            val usual = height()
            val saves = mutableListOf(app.setUiScale(125))
            await("larger", state = { height() }) { height() > usual * 1.15 }
            saves += app.setUiScale(130)
            assertEquals(125, app.uiScale, "only the sizes offered")
            saves += app.setUiScale(100)
            await("back to the usual", state = { height() }) { height() == usual }
            saves += app.setUiScale(150)
            // Saved before this screen ends: its scope goes with it, and a save not yet run would go too (hosted Windows,
            // CI 48156441614, found 100 at the next start). waitForIdle does not wait for work on other threads.
            await("saved", state = { saves.count { it.isCompleted } }) { saves.all { it.isCompleted } }
        }
        screen(world) { app ->
            await("kept for the next start", state = { app.uiScale }) { app.uiScale == 150 }
            app.setUiScale(100)
        }
    }

    /** B-342: a television's 100 % is what its 90 % was; what was chosen before is carried over once, and drawn as it was. */
    /** B-342: the page is laid out for the size chosen at once, not from the next start. */
    @Test
    fun anotherInterfaceSizeIsAnotherNumberOfColumnsAtOnce() {
        for (television in listOf(false, true)) screen(populated(), FakePlatform(television = television), 1440, 810) { app ->
            await("the profile") { app.activeProfile != null }
            runOnIdle { app.go(Destination.Movies) }
            fun width() = onAllNodesWithTag(dev.reflux.ui.components.CARD_CAPTION).fetchSemanticsNodes().firstOrNull()?.size?.width ?: 0
            await("films") { width() > 0 }
            fun columns(): Int { val all = onAllNodesWithTag(dev.reflux.ui.components.CARD_CAPTION).fetchSemanticsNodes(); val top = all.minOf { it.boundsInRoot.top }; return all.count { it.boundsInRoot.top < top + 5 } }
            val usual = columns()
            runOnIdle { app.setUiScale(if (television) 80 else app.uiScales.first()) }
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            assertTrue(columns() > usual, "television $television: $usual, then ${columns()}")
        }
    }

    @Test
    fun aTelevisionsHundredIsWhatNinetyWasAndOldChoicesAreCarriedOver() {
        fun start(old: String?, now: Int, zoom: Float, own: String? = null, then: androidx.compose.ui.test.DesktopComposeUiTest.(dev.reflux.ui.state.AppState, dev.reflux.library.Library) -> Unit = { _, _ -> }) {
            val world = populated()
            world.library.setSetting(dev.reflux.ui.state.UI_SCALE, old)
            world.library.setSetting(dev.reflux.ui.state.TV_SCALE, own)
            television(world, FakePlatform(television = true)) { app ->
                // Something has focus: the start is over and the size was read long since.
                await("Home") { onAllNodes(androidx.compose.ui.test.isFocused()).fetchSemanticsNodes().isNotEmpty() }
                await("$old and $own", state = { app.uiScale }) { app.uiScale == now }
                assertEquals(zoom, app.interfaceZoom, 0.03f)
                assertEquals(old, world.library.setting(dev.reflux.ui.state.UI_SCALE), "what was stored is as it was")
                then(app, world.library)
            }
        }
        start(old = null, now = 100, zoom = 0.9f)
        start(old = "90", now = 100, zoom = 0.9f)
        // Who chose larger keeps what they had.
        start(old = "110", now = 125, zoom = 1.1f)
        start(old = "125", now = 140, zoom = 1.25f)
        start(old = "150", now = 165, zoom = 1.5f)
        // 100 chosen on the new scale is not taken for a choice never made.
        start(old = "150", now = 100, zoom = 0.9f, own = "100") { app, library ->
            val saved = app.setUiScale(70)
            await("saved") { saved.isCompleted }
            assertEquals("70", library.setting(dev.reflux.ui.state.TV_SCALE))
            assertEquals(0.63f, app.interfaceZoom, 0.001f)
        }
    }

    @Test
    fun aPointerOnACardOffersItsHeart() {
        val world = populated()
        screen(world) { app ->
            awaitText("Recently Added")
            assertTrue(onAllNodesWithContentDescription("Add to favorites").fetchSemanticsNodes().isEmpty(), "no heart until a pointer rests on a card")
            // A film with a card on Home: which rows hold it is for the rules to say, so any of these will do.
            val films = listOf("Arrival", "Alien", "Parasite", "Whiplash", "Heat", "Dune", "Interstellar", "The Matrix")
            fun titleOf(node: androidx.compose.ui.semantics.SemanticsNode) = films.firstOrNull { node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith(it) == true }
            val card = onAllNodes(androidx.compose.ui.test.SemanticsMatcher("a film's card") { titleOf(it) != null }).onFirst()
            val title = titleOf(card.fetchSemanticsNode())!!
            card.performMouseInput { moveTo(center) }
            await("the heart", state = { onAllNodesWithContentDescription("Add to favorites").fetchSemanticsNodes().size }) {
                onAllNodesWithContentDescription("Add to favorites").fetchSemanticsNodes().isNotEmpty()
            }
            assertFalse(onNodeWithContentDescription("Add to favorites").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Focused) == true)
            onNodeWithContentDescription("Add to favorites").performMouseInput { moveTo(center); click(center) }
            await("$title a favorite", state = { null }) { runBlocking { app.read { favorites().any { it.item.title == title } } } }
            save("p1-heart")
        }
    }
}
