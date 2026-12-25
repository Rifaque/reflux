package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import dev.reflux.core.input.Key
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaKind
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.SectionedSource
import dev.reflux.core.source.SourceSignInRequiredException
import dev.reflux.library.LibrarySort
import dev.reflux.library.LibraryView
import dev.reflux.library.Resolution
import dev.reflux.library.WatchedFilter
import dev.reflux.library.libraryView
import dev.reflux.library.setLibraryView
import dev.reflux.ui.screens.FILTER_BUTTON
import dev.reflux.ui.screens.SORT_BUTTON
import dev.reflux.ui.screens.VIEW_PANEL
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** LIB-03 to LIB-07, LIB-11, SRC-02 to SRC-04 and UX-26 as the viewer meets them. */
@OptIn(ExperimentalTestApi::class)
class LibraryPagesUiTest {
    private enum class Form(val width: Int, val height: Int) { PHONE(412, 915), PHONE_SIDE(915, 412), TABLET(1164, 777), TABLET_UP(777, 1164), DESKTOP(1440, 900), TV(TV_WIDTH, TV_HEIGHT) }

    private fun on(form: Form, world: TestWorld = populated(), block: DesktopComposeUiTest.(AppState) -> Unit) =
        if (form == Form.TV) television(world, block = block) else screen(world, width = form.width, height = form.height, block = block)

    private fun DesktopComposeUiTest.panelIsOpen() = onAllNodesWithTag(VIEW_PANEL).fetchSemanticsNodes().isNotEmpty()

    /** The titles on the page's cards, in the order they are laid out. */
    private fun DesktopComposeUiTest.focusSays(): String = runCatching {
        onNode(isFocused()).fetchSemanticsNode().config.let { (it.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + it.getOrNull(SemanticsProperties.Text).orEmpty().map { text -> text.text }).joinToString(" ") }
    }.getOrDefault("nothing")

    /** A page's line of facts holds more than one of them. */
    private fun DesktopComposeUiTest.awaitPart(text: String) = await(text) { onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private val wanted = LibraryView(LibrarySort.YEAR, true, resolutions = setOf(Resolution.UHD), decades = setOf(2010))

    @Test
    fun theSameThreeChoicesGiveTheSameViewInEveryForm() {
        for (form in Form.entries) on(form) { app ->
            runOnIdle { app.go(Destination.Movies) }
            awaitText("10 titles")
            save("library-$form")
            if (form == Form.TV) {
                fun choose(row: String, choice: String) {
                    await("focus in the panel") { focusSays() != "nothing" && panelIsOpen() }
                    for (at in listOf(row, choice)) {
                        var presses = 0
                        while (at !in focusSays()) {
                            check(presses++ < 12) { "never reached $at, at ${focusSays()}" }
                            remote(app, Key.ARROW_DOWN)
                        }
                        remote(app, Key.DPAD_CENTER)
                        waitForIdle()
                    }
                }
                await("focus on the first film") { "Alien" in focusSays() }
                remote(app, Key.ARROW_UP)
                assertTrue("Sort and filter" in focusSays(), focusSays())
                remote(app, Key.DPAD_CENTER)
                await("the panel") { "Sort by" in focusSays() }
                save("library-$form-steps")
                choose("Sort by", "Year")
                choose("Years", "2010s")
                choose("Picture", "4K")
                save("library-$form-chosen")
                remote(app, Key.BACK)
                await("the button again") { !panelIsOpen() && "Sort and filter" in focusSays() }
            } else {
                onNodeWithTag(SORT_BUTTON).performClick()
                await("the orders") { panelIsOpen() }
                save("library-$form-sort")
                onNode(hasContentDescription("Year, ", substring = true)).performClick()
                runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
                await("the page again") { !panelIsOpen() }
                onNodeWithTag(FILTER_BUTTON).performClick()
                await("the filters") { panelIsOpen() }
                onNodeWithText("2010s").performClick()
                onNodeWithText("4K").performClick()
                save("library-$form-filter")
                onNode(hasText("Show 3 titles") or hasText("Show", substring = true)).performClick()
                await("the page again") { !panelIsOpen() }
            }
            await("the view", { app.library.libraryView("movies") }) { app.library.libraryView("movies") == wanted }
            awaitText("3 of 10 titles")
            save("library-$form-narrowed")
        }
    }

    @Test
    fun aFilterIsSixPressesOfARemoteFromTheFirstRow() = on(Form.TV) { app ->
        runOnIdle { app.go(Destination.Movies) }
        await("focus on the first film") { "Alien" in focusSays() }
        // AC-UX-26-3, for the kind of filter a film library always has.
        for (key in listOf(Key.ARROW_UP, Key.DPAD_CENTER, Key.ARROW_DOWN, Key.DPAD_CENTER, Key.DPAD_CENTER)) {
            remote(app, key)
            waitForIdle()
        }
        await("one filter", { focusSays() }) { app.library.libraryView("movies").filterCount == 1 }
    }

    @Test
    fun clearingBringsEverythingBackAndFocusStaysOnThePage() = on(Form.DESKTOP) { app ->
        runOnIdle { runBlocking { app.read { setLibraryView("movies", wanted) } }; app.go(Destination.Movies) }
        awaitText("3 of 10 titles")
        onNodeWithText("Clear all").performClick()
        awaitText("10 titles")
        assertEquals(LibraryView(LibrarySort.YEAR), app.library.libraryView("movies"), "the order stays")
        // A letter does not show focus; someone who browses by keys has pressed an arrow.
        remote(app, Key.ARROW_DOWN)
        runOnIdle { app.onKey(Key.L) }
        await("the filters, by their key") { panelIsOpen() }
        runOnIdle { app.onKey(Key.ESCAPE) }
        await("closed") { !panelIsOpen() }
        await("focus on the button", { onAllNodes(isFocused()).fetchSemanticsNodes().map { it.config.toString() } to app.library.libraryView("movies") }) { "Filter" in focusSays() }
        runOnIdle { app.go(Destination.Home) }
        waitForIdle()
        assertFalse(runOnIdle { app.onKey(Key.L) }, "a page without filters has no such key")
    }

    @Test
    fun nothingThatMatchesSaysWhyAndOffersTheWayOut() {
        val world = populated()
        world.library.setLibraryView("movies", LibraryView(decades = setOf(1970), resolutions = setOf(Resolution.UHD)))
        on(Form.PHONE, world) { app ->
            runOnIdle { app.go(Destination.Movies) }
            awaitText("0 of 10 titles")
            onNodeWithText("Nothing here is 1970s, 4K all at once.").assertExists()
            save("library-nothing")
            onNodeWithText("Clear filters").performClick()
            awaitText("10 titles")
        }
    }

    @Test
    fun aStartedShowSaysHowManyEpisodesAreWatched() {
        val world = populated()
        world.library.setWatched(world.episodes("Breaking Bad").first().item.id, true)
        on(Form.DESKTOP, world) { app ->
            runOnIdle { app.go(Destination.Shows) }
            awaitText("1 of 8 episodes watched")
            onNodeWithTag(FILTER_BUTTON).performClick()
            awaitText("In progress")
            onNodeWithText("A watched show with a new episode is in progress again.").assertExists()
            onNodeWithText("In progress").performClick()
            await("one show") { app.library.libraryView("shows").watched == setOf(WatchedFilter.STARTED) }
            onNodeWithText("Has 4K").assertExists()
            save("library-shows-filter")
        }
    }

    @Test
    fun aPageOfBothTellsFilmsFromSeriesAndOffersEither() {
        val world = populated()
        world.file("Severance (2006)/Severance (2006).mkv")
        runBlocking { world.pipeline.refresh() }
        on(Form.DESKTOP, world) { app ->
            val id = world.source.descriptor.id
            runOnIdle { app.navigator.open(Destination.SourceLibrary(id)) }
            awaitPart("13 titles")
            await("the film and the series by name") { saysAnywhere("Severance, Film") && saysAnywhere("Severance, Series") }
            save("source-mixed")
            onNodeWithText("Films").performClick()
            awaitPart("11 titles")
            await("no series") { !saysAnywhere("Series") }
            onNodeWithTag(SORT_BUTTON).performClick()
            awaitText("Date added")
            runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
            onNodeWithText("Shows", useUnmergedTree = false).let { _ -> runOnIdle { app.setPageView("source:${id.value}", app.library.libraryView("source:${id.value}").copy(kind = MediaKind.SHOW)) } }
            awaitPart("2 titles")
        }
    }

    @Test
    fun aSearchInThePageFindsNothingFromOutsideIt() {
        val world = populated()
        on(Form.TABLET, world) { app ->
            runOnIdle { app.navigator.open(Destination.SourceLibrary(world.source.descriptor.id, folder = "Breaking Bad")) }
            awaitPart("Folder of Media")
            save("folder-page")
            onNodeWithTag("library:find-button").performClick()
            await("the field") { onAllNodes(hasTestTag("library:find-field")).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithTag("library:find-field").performTextInput("heat")
            awaitText("Nothing here is called “heat”.")
            onNodeWithText("Show everything").performClick()
            await("the show again") { saysAnywhere("Breaking Bad, ") }
        }
    }

    @Test
    fun aSourcesPageHasItsFoldersWithTheirCounts() = on(Form.PHONE) { app ->
        val id = app.library.sources().first().id
        runOnIdle { app.navigator.open(Destination.SourceLibrary(id)) }
        await("a folder") { saysAnywhere("Folder Breaking Bad, 1 show") }
        save("source-folders")
        onNodeWithContentDescription("Folder Breaking Bad, 1 show").performClick()
        await("its page") { app.navigator.current == Destination.SourceLibrary(id, folder = "Breaking Bad") }
        awaitPart("Folder of ${app.library.source(id)!!.displayName}")
    }

    /** AC-SRC-02-3: the six states, each with its own words and its own way out. */
    @Test
    fun everyStateOfASourcesPageHasItsWordsAndItsAction() {
        HomeNetwork.serverUp = true
        val server = HomeServer("http://home.local")
        fun world(read: Boolean) = TestWorld().also { world ->
            world.factories["home"] = { HomeNetwork.recreate(it.config) }
            world.library.addSource(server, "address=http://home.local\nuser=alex\ntoken=t0k1")
            world.registry.register(server)
            if (read) runBlocking { world.pipeline.refresh() }
        }
        val connections = { world: TestWorld -> FakePlatform(connections = dev.reflux.library.SourceConnections(world.library, world.registry, listOf(HomeNetwork.server, HomeNetwork.share))) }
        fun state(name: String, world: TestWorld, section: String?, words: String, action: String) =
            screen(world, connections(world), width = 1164, height = 777) { app ->
                runOnIdle { app.navigator.open(Destination.SourceLibrary(server.descriptor.id, section)) }
                await(words) { onAllNodes(hasText(words, substring = true)).fetchSemanticsNodes().isNotEmpty() }
                assertTrue(onAllNodes(hasText(action)).fetchSemanticsNodes().isNotEmpty(), "$name offers $action")
                save("source-state-$name")
            }
        state("reading", world(false), null, "Reading Living Room…", "Sources")
        state("away", world(true).also { world ->
            // Two misses, apart from each other (PERF-05).
            HomeNetwork.serverUp = false
            repeat(2) { runBlocking { world.library.scan(server) }; world.clock += 600_000 }
            assertEquals(Availability.UNAVAILABLE, world.library.source(server.descriptor.id)!!.availability)
        }, null, "can't reach Living Room", "Try again")
        HomeNetwork.serverUp = true
        state("gone", world(true), "lib-x", "no longer has the library", "Show all of Living Room")
        state("signed-out", world(true).also { world ->
            runBlocking { world.library.scan(answering(server) { throw SourceSignInRequiredException(server.descriptor.id) }) }
        }, null, "no longer accepts Reflux's sign-in", "Sign in again")
        state("empty", world(false).also { world -> runBlocking { world.library.scan(answering(server) { }) } }, null, "There are no films or shows here yet.", "Check again")
    }

    /** [server] with another catalogue. */
    private fun answering(server: HomeServer, reading: suspend () -> Unit): CatalogSource =
        object : CatalogSource, SectionedSource by server {
            override fun catalog(): Flow<CatalogEntry> = flow { reading() }
        }

    @Test
    fun aFileRefluxCannotPlaceIsListedPlayableAndOfferedToIdentify() {
        val world = TestWorld()
        world.file("movie.mkv")
        runBlocking { world.pipeline.refresh() }
        on(Form.DESKTOP, world) { app ->
            runOnIdle { app.navigator.open(Destination.SourceLibrary(world.source.descriptor.id)) }
            awaitText("Reflux isn't sure what 1 title here is. It's listed by its file name and can be played.")
            save("source-unsure")
            val work = app.library.movies().single().item.id
            onNodeWithText("Identify it").performClick()
            await("Identify") { app.navigator.current == Destination.Identify(work) }
        }
    }
}
