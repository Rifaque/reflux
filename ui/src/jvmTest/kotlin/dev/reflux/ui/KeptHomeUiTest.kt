package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.library.createProfile
import dev.reflux.library.setGuestEnabled
import dev.reflux.library.startGuest
import dev.reflux.library.switchProfile
import dev.reflux.library.keptHomeFeed
import dev.reflux.library.profileSetting
import dev.reflux.core.diagnostics.StartLog
import dev.reflux.core.diagnostics.StartTrace
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.beforeHomeRead
import dev.reflux.ui.state.homeModel
import java.util.concurrent.CountDownLatch
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** HOME-11: a start draws the Home kept from the last time, then the read replaces it in place. */
@OptIn(ExperimentalTestApi::class)
class KeptHomeUiTest {
    private val latch = CountDownLatch(1)

    @AfterTest
    fun release() {
        latch.countDown()
        beforeHomeRead = null
        StartTrace.follow(null)
    }

    private fun holdTheRead() { beforeHomeRead = { latch.await() } }

    private fun DesktopComposeUiTest.shownTitle(): String? =
        onAllNodes(SemanticsMatcher("a suggestion's dot") { it.config.getOrNull(SemanticsProperties.Selected) == true && it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()?.startsWith("Suggestion ") == true })
            .fetchSemanticsNodes().firstOrNull()?.config?.get(SemanticsProperties.ContentDescription)?.first()?.substringAfter(": ")

    private fun DesktopComposeUiTest.focusedName(): String? = runCatching {
        val node = onNode(isFocused()).fetchSemanticsNode()
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()
            ?: node.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text
    }.getOrNull()

    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
    }

    @Test
    fun theKeptHomeIsDrawnWhileTheFullReadIsStillWaiting() {
        val world = populated()
        world.library.homeModel(dev.reflux.library.RowFits(8, 4))
        holdTheRead()
        screen(world) {
            awaitText("Recently Added")
            assertFalse(saysAnywhere("Loading your library"), "no loader: Home is there before any read answers")
            assertNotNull(shownTitle(), "and so is its hero")
        }
    }

    @Test
    fun withNothingKeptTheLoaderShowsAsBefore() {
        holdTheRead()
        screen(populated()) {
            waitUntil("the loader", 10_000) { saysAnywhere("Loading your library") }
            assertFalse(saysAnywhere("Recently Added"))
        }
    }

    @Test
    fun theReadReplacesItInPlaceKeepingFocusAndTheHero() {
        val world = populated()
        world.library.homeModel(dev.reflux.library.RowFits(8, 4))
        // Something the kept Home does not have: the read brings its row.
        world.library.setFavorite(world.library.movies().first().item.id, true)
        holdTheRead()
        screen(world) { app ->
            awaitText("Recently Added")
            assertFalse(saysAnywhere("Favorites"), "the kept Home is from before")
            repeat(3) { press(app, GamepadButton.DPAD_DOWN) }
            val focus = focusedName()
            val hero = shownTitle()
            assertNotNull(focus)
            latch.countDown()
            await("the read's row") { saysAnywhere("Favorites") }
            waitForIdle()
            assertEquals(focus, focusedName(), "focus stays on the same work")
            assertEquals(hero, shownTitle(), "the hero's work is not changed")
        }
    }

    @Test
    fun anotherProfileIsNeverShownWhatWasKeptForThisOne() {
        val world = populated()
        world.library.homeModel(dev.reflux.library.RowFits(8, 4))
        val other = world.library.createProfile("Sam")
        world.library.switchProfile(other)
        holdTheRead()
        screen(world) {
            waitUntil("the loader", 10_000) { saysAnywhere("Loading your library") }
            assertFalse(saysAnywhere("Recently Added"), "Sam has kept nothing; the first profile's Home is not drawn")
        }
    }

    @Test
    fun aGuestsHomeIsNotKept() {
        val world = populated()
        world.library.setGuestEnabled(true)
        assertNotNull(world.library.startGuest())
        world.library.homeModel(dev.reflux.library.RowFits(8, 4))
        assertNull(world.library.profileSetting("home.kept"), "nothing of the guest's Home is written")
        assertNull(world.library.keptHomeFeed())
    }

    @Test
    fun theFullReadBeginsOnlyOnceTheKeptHomeIsDrawn() {
        val world = populated()
        world.library.homeModel(dev.reflux.library.RowFits(8, 4))
        val open = java.util.concurrent.atomic.AtomicReference<AppState?>(null)
        val shownWhenItBegan = java.util.concurrent.atomic.AtomicReference<Boolean?>(null)
        beforeHomeRead = {
            // The test's block gives the state a moment after the first frame; the read is not to be ahead of it.
            val until = System.nanoTime() + 5_000_000_000L
            while (open.get() == null && System.nanoTime() < until) Thread.sleep(2)
            shownWhenItBegan.set(open.get()?.homeIsShown)
        }
        screen(world) { app ->
            open.set(app)
            awaitText("Recently Added")
            await("the full read") { shownWhenItBegan.get() != null }
            assertEquals(true, shownWhenItBegan.get(), "the kept Home was drawn before the full read began")
        }
    }

    @Test
    fun theKeptHomeIsReadOnceInAStart() {
        val world = populated()
        world.library.homeModel(dev.reflux.library.RowFits(8, 4))
        val said = mutableListOf<String>()
        StartTrace.follow(StartLog(0, { 0 }, guard = { it() }, say = { synchronized(said) { said += it } }))
        screen(world) {
            awaitText("Recently Added")
            await("the first frame of Home") { synchronized(said) { said.any { "home=" in it } } }
        }
        val marks = synchronized(said) { said.joinToString(" ") }
        assertEquals(1, Regex("home_kept_read_began").findAll(marks).count(), marks)
    }
}
