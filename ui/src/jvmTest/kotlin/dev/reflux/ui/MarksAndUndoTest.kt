package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.performClick
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.model.Availability
import dev.reflux.core.playback.Container
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.WatchStateSyncSource
import dev.reflux.library.createProfile
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import java.sql.DriverManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Watched and favorite (UX-02, UX-03), and what can be taken back (UX-06): the answer, the failure, the way back. */
@OptIn(ExperimentalTestApi::class)
class MarksAndUndoTest {
    private fun DesktopComposeUiTest.there(name: String) = onAllNodesWithContentDescription(name).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.film(app: AppState, world: TestWorld, title: String = "Arrival") {
        runOnIdle { app.navigator.open(Destination.Details(world.movie(title).item.id)) }
        await("the page") { there("Mark as watched") }
    }

    /** The notice, which a screen reader hears as one thing with one action: here, Undo. */
    private fun DesktopComposeUiTest.undoNotice() = onNode(SemanticsMatcher("a notice that can be undone") { it.config.getOrNull(SemanticsActions.OnClick)?.label == "Undo" })
    private fun DesktopComposeUiTest.offersUndo() = onAllNodes(SemanticsMatcher("a notice that can be undone") { it.config.getOrNull(SemanticsActions.OnClick)?.label == "Undo" }).fetchSemanticsNodes().isNotEmpty()

    /** Has the database refuse writes to [table], as a full or failing disk would. */
    private fun TestWorld.refuses(table: String) = DriverManager.getConnection("jdbc:sqlite:" + mediaRoot().parentFile.resolve("data/library.db")).use { connection ->
        connection.createStatement().use { it.execute("CREATE TRIGGER refused BEFORE INSERT ON $table BEGIN SELECT RAISE(ABORT, 'refused'); END") }
    }

    /** A server that holds one film and takes as long as it likes to hear that it was watched. */
    private class SlowServer : CatalogSource, WatchStateSyncSource {
        val heard = CompletableDeferred<Boolean>()
        val answers = CompletableDeferred<Unit>()
        override val descriptor = SourceDescriptor(StableIds.sourceId("slow", "server"), "slow", "Attic", SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG))
        override suspend fun availability() = Availability.AVAILABLE
        override suspend fun playbackTarget(path: String) = PlaybackTarget("http://attic.local/$path")
        override fun catalog() = flowOf(CatalogEntry(ParsedMedia(ParsedKind.MOVIE, "Ronin", 1998), listOf(CatalogVersion("items/ronin", 1_000, 1, StreamInfo(container = Container.MATROSKA, durationMs = 6_000_000)))))
        override suspend fun reportProgress(path: String, positionMs: Long, paused: Boolean) = Unit
        override suspend fun reportStopped(path: String, positionMs: Long) = Unit
        override suspend fun setPlayed(path: String, played: Boolean) {
            heard.complete(played)
            answers.await()
        }
    }

    @Test
    fun aSlowServerDoesNotDelayTheAnswer() {
        val server = SlowServer()
        val world = populated().apply {
            registry.register(server)
            library.addSource(server, "test")
            runBlocking { pipeline.refresh(server.descriptor.id) }
        }
        screen(world) { app ->
            awaitText("Recently Added")
            film(app, world, "Ronin")
            onNodeWithContentDescription("Mark as watched").performClick()
            // In the next frame, before anything was kept anywhere.
            mainClock.advanceTimeByFrame()
            assertTrue(there("Mark as unwatched"), "the control says so at once")
            assertEquals("Watched", onNodeWithContentDescription("Mark as unwatched").fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription))
            await("the library to have it, the server still not answering") { world.movie("Ronin").watchState?.completed == true }
            await("the server to be told") { server.heard.isCompleted }
            assertFalse(server.answers.isCompleted)
            assertTrue(there("Mark as unwatched"))
            server.answers.complete(Unit)
            waitForIdle()
            assertTrue(there("Mark as unwatched") && app.notice == null, "nothing more to say: ${app.notice}")
        }
    }

    @Test
    fun aRefusedChangeGoesBackAndSaysSo() {
        val world = populated()
        screen(world) { app ->
            awaitText("Recently Added")
            film(app, world)
            world.refuses("favorite")
            onNodeWithContentDescription("Add to favorites").performClick()
            await("the words for it", { app.notice }) { app.notice == "Your favorites couldn't be updated." }
            await("the heart empty again") { there("Add to favorites") && !there("Remove from favorites") }
            assertNull(app.noticeAction, "nothing to take back")
        }
        val other = populated()
        screen(other) { app ->
            awaitText("Recently Added")
            film(app, other)
            other.refuses("watch_state")
            onNodeWithContentDescription("Mark as watched").performClick()
            await("the words for it", { app.notice }) { app.notice == "That couldn't be marked as watched." }
            await("the mark gone again") { there("Mark as watched") }
        }
    }

    @Test
    fun tenFastPressesEndWhereTheLastOneLeftIt() {
        val world = populated()
        screen(world) { app ->
            awaitText("Recently Added")
            film(app, world)
            repeat(9) {
                onNodeWithContentDescription(if (it % 2 == 0) "Add to favorites" else "Remove from favorites").performClick()
                onNodeWithContentDescription(if (it % 2 == 0) "Mark as watched" else "Mark as unwatched").performClick()
            }
            await("both kept") { world.movie("Arrival").let { it.favorite && it.watchState?.completed == true } }
            waitForIdle()
            assertTrue(there("Remove from favorites") && there("Mark as unwatched"))
            onNodeWithContentDescription("Remove from favorites").performClick()
            await("the tenth kept") { !world.movie("Arrival").favorite }
            assertTrue(there("Add to favorites"))
        }
    }

    /** The heart a pointer is offered shares a card's corner with the mark of a watched film, and covers none of it (B-272). */
    @Test
    fun theHeartStandsClearOfTheWatchedMark() {
        val world = populated()
        world.library.setWatched(world.movie("Heat").item.id, true)
        screen(world) { app ->
            runOnIdle { app.navigator.open(Destination.Movies) }
            fun poster(title: String) = onAllNodes(SemanticsMatcher("$title's card") { node ->
                node.config.getOrNull(SemanticsProperties.ContentDescription)?.any { it.startsWith(title) } == true && node.config.getOrNull(SemanticsActions.OnClick) != null
            }).fetchSemanticsNodes().firstOrNull()?.boundsInRoot
            await("the films") { poster("Heat") != null && poster("Arrival") != null }
            fun heartUnder(title: String): Float {
                onRoot().performMouseInput { moveTo(poster(title)!!.center) }
                waitForIdle()
                return onNodeWithContentDescription("Add to favorites").fetchSemanticsNode().boundsInRoot.top - poster(title)!!.top
            }
            val free = heartUnder("Arrival")
            val beneath = heartUnder("Heat")
            save("heart-on-a-watched-card")
            assertTrue(beneath - free >= 28f, "the heart $beneath from the top of a watched card, $free on another")
        }
    }

    private fun world() = populated().apply {
        for (title in listOf("Heat", "Arrival", "Dune")) {
            clock += 60_000
            library.setFavorite(movie(title).item.id, true)
        }
    }

    private fun TestWorld.favorites() = library.favorites().map { it.item.title }

    @Test
    fun undoPutsAFavoriteBackInItsPlace() {
        val world = world()
        assertEquals(listOf("Dune", "Arrival", "Heat"), world.favorites())
        screen(world) { app ->
            awaitText("Recently Added")
            runOnIdle { app.toggleFavorite(world.movie("Arrival")) }
            awaitText("Removed from your favorites.")
            await("it gone") { world.favorites() == listOf("Dune", "Heat") }
            save("undo-desktop")
            await("the way back") { offersUndo() }
            waitForIdle()
            // Where the button is drawn: at the end of the notice.
            undoNotice().performMouseInput { click(Offset(width - 56f, centerY)) }
            await("it back in its place", { world.favorites() }) { world.favorites() == listOf("Dune", "Arrival", "Heat") }
            await("and said") { saysAnywhere("Back in your favorites.") }
        }
    }

    /** X on a controller and Menu on a remote take it back from wherever focus is; neither opens what it otherwise would. */
    @Test
    fun undoIsReachedByAControllerAndARemote() {
        for (television in listOf(false, true)) {
            val world = world()
            val platform = FakePlatform(television = television)
            screen(world, platform, width = if (television) 960 else 1440, height = if (television) 540 else 900) { app ->
                awaitText("Recently Added")
                if (!television) runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
                runOnIdle { app.toggleFavorite(world.movie("Arrival")) }
                awaitText("Removed from your favorites.")
                await("it gone") { world.favorites().size == 2 }
                await("the way back") { offersUndo() }
                save(if (television) "undo-television" else "undo-controller")
                runOnIdle {
                    if (television) app.dispatch(dev.reflux.core.input.SemanticAction.MENU) else app.onGamepadButton(GamepadButton.FACE_WEST, ControllerFamily.XBOX)
                }
                await("it back") { world.favorites() == listOf("Dune", "Arrival", "Heat") }
                assertNull(app.quickView)
                assertTrue(app.navigator.current == Destination.Home, "Menu took it back and did nothing else")
            }
        }
    }

    /** Another profile neither sees nor can undo what the one before removed. */
    @Test
    fun undoDoesNotCrossProfiles() {
        val world = world()
        val sam = world.library.createProfile("Sam")
        screen(world) { app ->
            awaitText("Recently Added")
            await("the profiles") { app.profiles.size == 2 }
            runOnIdle { app.toggleFavorite(world.movie("Arrival")) }
            awaitText("Removed from your favorites.")
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
            await("Sam's Home") { app.activeProfile?.id == sam }
            waitForIdle()
            assertNull(app.noticeAction)
            assertEquals(emptyList(), world.favorites())
        }
    }
}
