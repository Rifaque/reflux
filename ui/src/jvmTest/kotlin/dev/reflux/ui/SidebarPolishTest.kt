package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import dev.reflux.core.input.Key
import dev.reflux.library.LibraryScope
import dev.reflux.library.Pin
import dev.reflux.library.SourceConnections
import dev.reflux.library.pinList
import dev.reflux.library.setPinList
import dev.reflux.ui.screens.SORT_BUTTON
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.NoticeAction
import kotlinx.coroutines.runBlocking
import kotlin.math.abs
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** What stands in the navigation, and beside what: names, marks, buttons and Reflux's own name keep clear of one another. */
@OptIn(ExperimentalTestApi::class)
class SidebarPolishTest {
    private val server = HomeServer("http://home.local")
    private val films = LibraryScope.OfSource(server.descriptor.id, "lib-m")
    private val kids = LibraryScope.OfSource(server.descriptor.id, "lib-k")

    @BeforeTest
    fun up() {
        HomeNetwork.serverUp = true
    }

    private fun world(vararg pins: LibraryScope.OfSource) = populated().also { world ->
        world.factories["home"] = { HomeNetwork.recreate(it.config) }
        world.library.addSource(server, "address=http://home.local\nuser=alex\ntoken=t0k1")
        world.registry.register(server)
        runBlocking { world.library.scan(server) }
        world.library.setPinList(pins.fold(world.library.pinList()) { list, at -> list.with(Pin(at.sourceId, at.section, at.folder, "")) })
    }

    private fun platform(world: TestWorld, television: Boolean = false) =
        FakePlatform(television = television, connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server, HomeNetwork.share)))

    private fun SemanticsNodeInteraction.bounds(): Rect = fetchSemanticsNode().boundsInRoot

    private fun DesktopComposeUiTest.has(description: String) = onAllNodes(hasContentDescription(description, substring = true)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun aNoticeWithSomethingToDoIsAsTallAsOneWithout() {
        for ((width, height) in listOf(1440 to 900, 412 to 915)) screen(world(), width = width, height = height) { app ->
            awaitText("Recently Added")
            fun tall(action: NoticeAction?): Float {
                runOnIdle { app.notify("Unpinned", action) }
                mainClock.advanceTimeBy(1_000)
                return onNodeWithTag(NOTICE, useUnmergedTree = true).bounds().height.also { save("notice-$width-${action != null}") }
            }
            val plain = tall(null)
            runOnIdle { app.notify("Something else", null) }
            mainClock.advanceTimeBy(1_000)
            assertEquals(plain, tall(NoticeAction("Undo", undoes = true) {}), 1f, "at $width")
        }
    }

    @Test
    fun pinToSidebarStandsAtTheStartOfTheControlsAndGoesOncePinned() {
        val world = world()
        screen(world, platform(world)) { app ->
            runOnIdle { app.navigator.open(Destination.SourceLibrary(films.sourceId, films.section)) }
            await("the page") { has("Pin Films to the sidebar") && onAllNodesWithTag(SORT_BUTTON).fetchSemanticsNodes().isNotEmpty() }
            val pin = onNode(hasContentDescription("Pin Films to the sidebar"))
            val sort = onNodeWithTag(SORT_BUTTON).bounds()
            save("pin-control")
            assertTrue(abs(pin.bounds().center.y - sort.center.y) <= 2f, "on one line: ${pin.bounds()} and $sort")
            assertTrue(pin.bounds().right <= sort.left, "before them")
            pin.performClick()
            await("gone") { !has("Pin Films to the sidebar") }
            assertTrue(onAllNodesWithTag(SORT_BUTTON).fetchSemanticsNodes().isNotEmpty())
        }
    }

    @Test
    fun aPinnedRowsMenuButtonIsClearOfItsName() {
        val world = world(LibraryScope.OfSource(server.descriptor.id), films)
        screen(world, platform(world)) { _ ->
            await("the pins") { has("Films, library of Living Room") }
            for (name in listOf("Living Room", "Films")) {
                onAllNodes(hasContentDescription("$name, ", substring = true) and hasAnyAncestor(hasTestTag(NAVIGATION_RAIL)))[0].performMouseInput { moveTo(center) }
                mainClock.advanceTimeBy(600)
                val button = onNodeWithTag(PIN_OPTIONS, useUnmergedTree = true).bounds()
                val words = onNode(hasText(name) and hasAnyAncestor(hasTestTag(NAVIGATION_RAIL)), useUnmergedTree = true).bounds()
                assertEquals(button.width, button.height, 0.5f, "round")
                assertTrue(words.right <= button.left, "$name: $words and $button")
                save("pin-options-$name")
            }
        }
    }

    /** The mark of where the viewer is, on a tablet, never touches a name under its icon, however long. */
    @Test
    fun aTabletsMarkIsClearOfEveryName() {
        val offline = OfflineWorld()
        for ((width, height) in listOf(800 to 1280, 1180 to 820)) screen(offline.world, FakePlatform(offline = offline.offline), width = width, height = height) { app ->
            awaitText("Recently Added")
            for (at in listOf(Destination.Downloads, Destination.Sources)) {
                runOnIdle { app.go(at) }
                mainClock.advanceTimeBy(1_500)
                waitForIdle()
                val name = if (at == Destination.Downloads) "Downloads" else "Sources"
                val words = onAllNodes(hasText(name) and hasAnyAncestor(hasTestTag(NAVIGATION_RAIL)), useUnmergedTree = true)[0].bounds()
                val pixels = onAllNodes(isRoot())[0].captureToImage().toPixelMap()
                // From the rail's edge to the name, along the name's height: nothing as light as the mark.
                val light = (words.top.toInt()..words.bottom.toInt()).flatMap { y -> (0 until words.left.toInt() - 1).map { x -> pixels[x, y] } }.maxOf { minOf(it.red, it.green, it.blue) }
                save("rail-mark-$width-$name")
                assertTrue(light < 0.5f, "$name at $width: $light beside the name")
            }
        }
    }

    /** Ten destinations stand without scrolling, and what is scrolled never reaches Reflux's name. */
    @Test
    fun aTelevisionsNavigationFitsAndGoesUnderTheName() {
        val short = world(films)
        television(short, platform(short, television = true)) { app ->
            await("the pin") { has("Films, library of Living Room") }
            runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.NAVIGATE_LEFT) }
            mainClock.advanceTimeBy(1_500)
            save("tv-rail-short")
            val count = app.navigationDestinations.size
            val list = onNodeWithTag(NAVIGATION_RAIL, useUnmergedTree = true).fetchSemanticsNode()
            val range = list.config[androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange]
            assertEquals(0f, range.maxValue(), "$count destinations, none of them out of sight")
        }
        val full = world(LibraryScope.OfSource(server.descriptor.id), films, kids)
        val media = full.source.descriptor.id
        full.library.setPinList(listOf("Breaking Bad", "Severance", "Dune (2021)").fold(full.library.pinList()) { list, folder -> list.with(Pin(media, null, folder, "")) })
        television(full, platform(full, television = true)) { app ->
            await("the pins") { app.pins.size == 6 }
            repeat(4) { remote(app, Key.ARROW_LEFT) }
            mainClock.advanceTimeBy(1_500)
            val column = onNodeWithTag(NAVIGATION_COLUMN, useUnmergedTree = true).bounds()
            fun name() = onAllNodes(isRoot())[0].captureToImage().toPixelMap().let { p ->
                val foot = (NAME_FOOT * TV_DENSITY).toInt()
                (0 until foot).flatMap { y -> (0 until column.right.toInt()).map { x -> p[x, y] } }
            }
            val before = name()
            save("tv-rail-top")
            repeat(14) { remote(app, Key.ARROW_DOWN) }
            mainClock.advanceTimeBy(1_500)
            save("tv-rail-end")
            val list = onNodeWithTag(NAVIGATION_RAIL, useUnmergedTree = true).fetchSemanticsNode()
            assertTrue(list.config[androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange].value() > 0f, "scrolled")
            assertTrue(before == name(), "Reflux's name as it was")
            val pixels = onAllNodes(isRoot())[0].captureToImage().toPixelMap()
            val under = (NAME_ENDS * TV_DENSITY).toInt()..((NAME_ENDS + 7) * TV_DENSITY).toInt()
            assertEquals(1, under.flatMap { y -> (4 until column.right.toInt() - 4).map { x -> pixels[x, y] } }.distinct().size, "nothing in the room under it")
        }
    }

    private companion object {
        /** Where a television's name ends: its margin and its height. */
        const val NAME_ENDS = 28 + 20

        /** Down to here nothing of the first destination's focus light reaches, while it is at its place. */
        const val NAME_FOOT = NAME_ENDS - 3
    }
}
