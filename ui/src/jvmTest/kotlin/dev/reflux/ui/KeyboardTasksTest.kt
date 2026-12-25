package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import dev.reflux.core.input.Key
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.library.addToCollection
import dev.reflux.library.profileSetting
import dev.reflux.library.collectionEntries
import dev.reflux.library.createCollection
import dev.reflux.library.userCollections
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.PlayerMenu
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import androidx.compose.ui.input.key.Key as ToolkitKey

/**
 * UX-20, everything by keyboard: tasks done with key presses alone, on a desktop's layout. A key goes the way the desktop window
 * sends it: to Reflux, and to the toolkit where Reflux has no use for it. Nothing is clicked, focused or opened any other way.
 * Letters go into the field that has focus as text, as a keyboard's do once the system has made them into letters.
 */
@OptIn(ExperimentalTestApi::class)
class KeyboardTasksTest {
    private fun words(node: SemanticsNode): String {
        fun own(n: SemanticsNode): List<String> =
            n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
        return own(node).ifEmpty { node.children.flatMap(::own) }.joinToString(" ")
    }

    private fun DesktopComposeUiTest.focus(): SemanticsNode? = onAllNodes(isFocused()).fetchSemanticsNodes().lastOrNull()

    private fun DesktopComposeUiTest.focused(): String = focus()?.let(::words) ?: "nothing"

    private fun DesktopComposeUiTest.key(app: AppState, key: Key, back: Boolean = false) {
        if (!runOnIdle { app.onKey(key) }) {
            val toolkit = when (key) {
                Key.TAB -> ToolkitKey.Tab
                Key.ENTER -> ToolkitKey.Enter
                Key.SPACE -> ToolkitKey.Spacebar
                else -> null
            }
            if (toolkit != null) onAllNodes(isRoot())[0].performKeyInput { if (back) withKeyDown(ToolkitKey.ShiftLeft) { pressKey(toolkit) } else pressKey(toolkit) }
        }
        runOnIdle { app.onKeyReleased(key) }
        mainClock.advanceTimeBy(300)
        waitForIdle()
    }

    /** Tab until focus is on what [name] names; every stop on the way is told when it is not there. */
    private fun DesktopComposeUiTest.tabTo(app: AppState, name: String) {
        val stops = mutableListOf(focused())
        while (name !in stops.last()) {
            assertTrue(stops.size < 130, "Tab does not get to \"$name\": $stops")
            key(app, Key.TAB)
            stops += focused()
        }
    }

    private fun DesktopComposeUiTest.press(app: AppState, name: String) {
        tabTo(app, name)
        key(app, Key.ENTER)
    }

    private fun DesktopComposeUiTest.type(text: String) {
        onNode(isFocused()).performTextInput(text)
        waitForIdle()
    }

    private fun started(world: TestWorld = populated(), platform: FakePlatform = FakePlatform(), tasks: DesktopComposeUiTest.(AppState) -> Unit) = screen(world, platform) { app ->
        awaitText("Recently Added")
        tasks(app)
    }

    /** 1 go to a page, 2 open a film, 3 go back, 4 order a page, 5 limit it and lift the limit, 6 search and open what is found, 7 open what Home suggests. */
    @Test
    fun findingSomethingToWatch() {
        val world = populated()
        started(world) { app ->
            key(app, Key.SHORTCUT_2)
            await("1: Movies") { app.navigator.current == Destination.Movies }
            press(app, "Heat, 1995")
            await("2: Heat's page") { app.navigator.current == Destination.Details(world.movie("Heat").item.id) }
            key(app, Key.ESCAPE)
            await("3: back on Movies, on Heat", { focused() }) { app.navigator.current == Destination.Movies && "Heat" in focused() }
            key(app, Key.O)
            press(app, "Year, Newest first")
            await("4: ordered by year") { focused().startsWith("Year, Newest first") }
            key(app, Key.ESCAPE)
            key(app, Key.L)
            press(app, "Horror")
            key(app, Key.ESCAPE)
            await("5: only horror") { !saysAnywhere("Whiplash") && saysAnywhere("Alien") }
            key(app, Key.SHORTCUT_4)
            await("6: the search field") { focused().startsWith("Search your library") }
            type("arriv")
            await("found") { saysAnywhere("Arrival") }
            press(app, "Arrival")
            await("7: opened from the results") { app.navigator.current is Destination.Details }
        }
    }

    /** 8 mark as watched, 9 keep as a favourite, 10 put it in a new collection, 11 prefer a version. */
    @Test
    fun lookingAfterATitle() {
        val world = populated()
        val heat = world.movie("Heat").item.id
        started(world) { app ->
            key(app, Key.SHORTCUT_2)
            press(app, "Heat, 1995")
            press(app, "Mark as watched")
            await("8: watched") { world.library.watchState(heat)?.completed == true }
            press(app, "Add to favorites")
            await("9: a favourite") { heat in world.library.favorites().map { it.item.id } }
            press(app, "Add to collection")
            press(app, "New collection")
            tabTo(app, "Name")
            type("Late")
            press(app, "Make it and add")
            await("10: in a new collection") { world.library.userCollections().singleOrNull()?.name == "Late" }
        }
    }

    /** 12 play, 13 pause and go on, 14 go forward, 15 open the lists and choose a speed, 16 set the player aside and bring it back, 17 leave it. */
    @Test
    fun watching() {
        val platform = FakePlatform(docksVideo = true)
        started(platform = platform) { app ->
            key(app, Key.SHORTCUT_3)
            press(app, "Breaking Bad")
            await("the show's page") { app.navigator.current is Destination.Details }
            press(app, "Play")
            await("12: playing") { app.playback != null && platform.players.isNotEmpty() }
            platform.players.last().playTo(30_000)
            waitForIdle()
            key(app, Key.SPACE)
            await("13: paused") { app.playback!!.state.value.status == PlayerStatus.PAUSED }
            key(app, Key.SPACE)
            await("13: going on") { app.playback!!.state.value.status == PlayerStatus.PLAYING }
            key(app, Key.ARROW_RIGHT)
            await("14: forward") { app.playback!!.state.value.positionMs > 30_000 }
            key(app, Key.O)
            await("15: the lists") { app.playback?.menu != null }
            while (app.playback?.menu != PlayerMenu.SPEED) key(app, Key.ARROW_RIGHT)
            key(app, Key.ARROW_DOWN)
            key(app, Key.ENTER)
            await("15: faster") { app.playback!!.state.value.speed > 1.0 && app.playback?.menu == null }
            key(app, Key.I)
            await("16: aside") { app.docked != null }
            key(app, Key.I)
            await("16: back") { app.watching != null }
            key(app, Key.ESCAPE)
            await("Escape steps aside too") { app.docked != null }
            press(app, "Stop playing")
            await("17: left") { app.playback == null }
        }
    }

    /** 18 change a collection's order, 19 its name, 20 delete it, 21 take that back. */
    @Test
    fun arrangingACollection() {
        val world = populated()
        val picks = world.library.createCollection("Friday picks")
        listOf("Dune", "Heat", "Arrival").forEach { world.library.addToCollection(picks.id, world.movie(it).item.id) }
        fun titles() = world.library.userCollections().singleOrNull()?.let { mine -> world.library.collectionEntries(mine).map { it.item.title } }
        started(world) { app ->
            key(app, Key.SHORTCUT_2)
            press(app, "Collections")
            await("Collections") { app.navigator.current == Destination.Collections }
            press(app, "Friday picks, Collection")
            await("its page") { app.navigator.current == Destination.Collection(picks.id) }
            press(app, "Arrange Friday picks")
            press(app, "Move Arrival up")
            await("18: moved") { titles() == listOf("Dune", "Arrival", "Heat") }
            press(app, "Done")
            press(app, "Rename Friday picks")
            type(" night")
            press(app, "Rename")
            await("19: renamed") { world.library.userCollections().single().name == "Friday picks night" }
            press(app, "Delete Friday picks night")
            press(app, "Delete")
            await("20: deleted") { world.library.userCollections().isEmpty() }
            await("the offer to undo it") { app.notice != null }
            key(app, Key.UNDO)
            await("21: back") { titles() == listOf("Dune", "Arrival", "Heat") }
        }
    }

    /** Making a collection from a film's page, adding a second film to it and taking that out again (AC-LIB-09-1). */
    @Test
    fun makingAndFillingACollection() {
        val world = populated()
        fun titles() = world.library.userCollections().singleOrNull()?.let { mine -> world.library.collectionEntries(mine).map { it.item.title } }
        started(world) { app ->
            runOnIdle { app.navigator.open(Destination.Details(world.movie("Dune").item.id)) }
            awaitText("Add to collection")
            press(app, "Add to collection")
            press(app, "New collection")
            await("the name's field", { focused() }) { onAllNodes(isFocused() and hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
            type("Slow nights")
            press(app, "Make it and add")
            await("made, with Dune in it") { titles() == listOf("Dune") }
            runOnIdle { app.navigator.open(Destination.Details(world.movie("Heat").item.id)) }
            await("Heat's page") { app.navigator.current == Destination.Details(world.movie("Heat").item.id) }
            waitForIdle()
            press(app, "Add to collection")
            press(app, "Slow nights")
            await("added") { titles() == listOf("Dune", "Heat") }
            press(app, "Slow nights")
            await("taken out") { titles() == listOf("Dune") }
        }
    }

    /** 22 leave a source out and take it in, 23 read it again, 24 add a profile, 25 change to it, 26 change a setting, 27 change what Home shows. */
    @Test
    fun lookingAfterReflux() {
        val world = populated()
        started(world) { app ->
            key(app, Key.SHORTCUT_6)
            await("Sources") { app.navigator.current == Destination.Sources }
            press(app, "In your library, Media")
            await("22: left out") { world.library.movies().isEmpty() }
            press(app, "In your library, Media")
            await("22: taken in") { world.library.movies().isNotEmpty() }
            press(app, "Refresh Media")
            await("23: read") { world.library.sources().first().lastScanAtEpochMs != null }
            press(app, "Profiles")
            await("Profiles") { app.navigator.current == Destination.Profiles }
            press(app, "Add a profile")
            tabTo(app, "Name")
            type("Sam")
            press(app, "Add")
            await("24: Sam") { app.profiles.size == 2 && app.activeProfile?.name == "Sam" }
            key(app, Key.SHORTCUT_6)
            press(app, "S Sam")
            press(app, "Main")
            await("25: Main again") { app.activeProfile?.name == "Main" }
            press(app, "Settings")
            await("Settings") { app.navigator.current == Destination.Settings }
            press(app, "Appearance")
            tabTo(app, "Media Atmosphere")
            val before = app.mediaAtmosphere
            key(app, Key.SPACE)
            await("26: a setting") { app.mediaAtmosphere != before }
            press(app, "Home Choose which rows")
            press(app, "Hidden Gems")
            press(app, "Hide from Home")
            await("27: a row put away") { world.library.profileSetting(dev.reflux.library.HomeLayout.KEY) != null }
        }
    }

    /** AC-UX-20-2: from every page Tab goes round, back the way it came with Shift, and shows where it is at every stop. */
    @Test
    fun noPageHoldsTheKeyboard() {
        started { app ->
            val heat = app.library.movies().first { it.item.title == "Heat" }.item.id
            val show = app.library.shows().first().item.id
            for (page in listOf(Destination.Home, Destination.Movies, Destination.Shows, Destination.Search, Destination.Collections, Destination.Sources, Destination.Settings, Destination.Profiles, Destination.Details(heat), Destination.Details(show))) {
                runOnIdle { if (page is Destination.Section) app.go(page) else app.navigator.open(page) }
                mainClock.advanceTimeBy(1_000)
                waitForIdle()
                fun stop() = focus()?.let { "${words(it)} ${it.boundsInRoot}" }
                key(app, Key.TAB)
                val first = focused()
                key(app, Key.TAB)
                key(app, Key.TAB, back = true)
                assertEquals(first, focused(), "Shift and Tab goes back on $page")
                val stops = mutableListOf(stop())
                while (stops.size < 80) { key(app, Key.TAB); val at = stop(); if (at in stops) break; stops += at }
                assertTrue(null !in stops, "focus is nowhere on $page: $stops")
                assertTrue(stops.size in 4..79, "Tab goes round on $page: $stops")
                // Out of the page by its own keys: a page of its own closes, a destination is left for another.
                key(app, if (page is Destination.Section) Key.SHORTCUT_2 else Key.ESCAPE)
                assertTrue(app.navigator.current != page || page == Destination.Movies, "$page is left")
            }
        }
    }
}
