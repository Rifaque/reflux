package dev.reflux.ui

import androidx.compose.ui.test.click
import androidx.compose.ui.test.performMouseInput
import dev.reflux.library.PinIcon
import kotlinx.coroutines.asCoroutineDispatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.reflux.core.input.Key
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.model.Availability
import dev.reflux.core.model.SourceId
import dev.reflux.library.LibraryScope
import dev.reflux.library.Pin
import dev.reflux.library.PinnedPlace
import dev.reflux.library.SourceConnections
import dev.reflux.library.createCollection
import dev.reflux.library.createProfile
import dev.reflux.library.pinList
import dev.reflux.library.pinnedPlaces
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import dev.reflux.library.setPinList
import dev.reflux.library.userCollections
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.shownName
import dev.reflux.ui.state.spokenName
import kotlinx.coroutines.runBlocking
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction

/** SRC-01, SRC-12 and LIB-02: pinned places in the navigation, in every form it has. */
@OptIn(ExperimentalTestApi::class)
class PinsUiTest {
    private val server = HomeServer("http://home.local")
    private val films = LibraryScope.OfSource(server.descriptor.id, "lib-m")
    private val kids = LibraryScope.OfSource(server.descriptor.id, "lib-k")

    @BeforeTest
    fun up() {
        HomeNetwork.serverUp = true
    }

    private fun world() = populated().also { world ->
        world.factories["home"] = { HomeNetwork.recreate(it.config) }
        world.library.addSource(server, "address=http://home.local\nuser=alex\ntoken=t0k1")
        world.registry.register(server)
        runBlocking { world.library.scan(server) }
    }

    private fun platform(world: TestWorld, television: Boolean = false) =
        FakePlatform(television = television, connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server, HomeNetwork.share)))

    private fun TestWorld.pin(vararg scopes: LibraryScope.OfSource) =
        library.setPinList(scopes.fold(library.pinList()) { pins, at -> pins.with(Pin(at.sourceId, at.section, at.folder, "")) })

    private fun TestWorld.six() {
        val media = source.descriptor.id
        pin(LibraryScope.OfSource(server.descriptor.id), films, kids, LibraryScope.OfSource(media, folder = "Breaking Bad"), LibraryScope.OfSource(media, folder = "Severance"), LibraryScope.OfSource(media, folder = "Dune (2021)"))
    }

    private fun DesktopComposeUiTest.has(description: String) = onAllNodes(hasContentDescription(description, substring = true)).fetchSemanticsNodes().isNotEmpty()

    private fun DesktopComposeUiTest.focusSays(): String = runCatching {
        onNode(isFocused()).fetchSemanticsNode().config.let { it.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + it.getOrNull(SemanticsProperties.Text).orEmpty().map { text -> text.text } }.joinToString(" ")
    }.getOrDefault("nothing")

    @Test
    fun aLibraryIsPinnedFromItsSourcesListAndOpensInOneActionFromAnywhere() {
        val world = world()
        screen(world, platform(world)) { app ->
            runOnIdle { app.go(Destination.Sources) }
            await("the server") { has("Living Room") || saysAnywhere("Living Room") }
            onAllNodes(hasText("Living Room", substring = true) or hasContentDescription("Living Room", substring = true))[0].performClick()
            await("its libraries") { has("Pin Films to the sidebar") }
            onNodeWithContentDescription("Pin Films to the sidebar").performClick()
            await("the pin in the sidebar") { has("Films, library of Living Room") }
            save("pins-sources")
            runOnIdle { app.go(Destination.Search) }
            onAllNodes(hasContentDescription("Films, library of Living Room"))[0].performClick()
            await("its page") { app.navigator.current == Destination.Pinned(films) }
            await("its films and no other library's") { saysAnywhere("Ronin") }
            assertFalse(saysAnywhere("Paddington"))
            save("pins-page")
            assertTrue(onAllNodes(hasContentDescription("Films, library of Living Room") and isSelected()).fetchSemanticsNodes().isNotEmpty(), "the sidebar shows where the viewer is")
            runOnIdle { app.dispatch(SemanticAction.BACK) }
            await("Home") { app.navigator.current == Destination.Home }
        }
        // Reflux started again.
        screen(world, platform(world)) { _ -> await("the pin again") { has("Films, library of Living Room") } }
    }

    @Test
    fun pinsAreMovedAndUnpinnedInSources() {
        val world = world().also { it.pin(films, kids) }
        screen(world, platform(world)) { app ->
            runOnIdle { app.go(Destination.Sources) }
            await("the pins") { has("Move Kids up") }
            onNodeWithContentDescription("Move Kids up").performClick()
            await("Kids first") { app.pins.map { it.name } == listOf("Kids", "Films") }
            onNodeWithContentDescription("Unpin Kids").performClick()
            await("Films alone") { world.library.pinnedPlaces().map { it.name } == listOf("Films") && !has("Kids, library of Living Room") }
        }
    }

    /** B-314: the page of a pin goes with it. Undo brings the pin back to its place, and the viewer stays on Home. */
    @Test
    fun unpinningTheLibraryThatIsOpenGoesHomeAndUndoStaysThere() {
        for (television in listOf(false, true)) {
            val world = world().also { it.pin(films, kids) }
            val walk: DesktopComposeUiTest.(AppState) -> Unit = { app ->
                await("the pins") { has("Films, library of Living Room") }
                runOnIdle { app.go(Destination.Pinned(films)) }
                await("its films") { saysAnywhere("Ronin") }
                // From its row's menu in the navigation, which is where a pinned library is unpinned while it is open.
                remote(app, Key.ARROW_LEFT)
                onAllNodes(hasContentDescription("Films, library of Living Room"))[0].performSemanticsAction(SemanticsActions.RequestFocus)
                waitForIdle()
                runOnIdle { app.dispatch(SemanticAction.MENU) }
                await("its menu") { has("Change icon") }
                onNodeWithContentDescription("Unpin").performSemanticsAction(SemanticsActions.RequestFocus)
                remote(app, Key.DPAD_CENTER)
                await("Home") { app.navigator.current == Destination.Home && app.pins.map { it.name } == listOf("Kids") }
                await("nothing of it in the navigation") { !has("Films, library of Living Room") }
                await("focus on something of Home", { focusSays() }) { focusSays() != "nothing" }
                save(if (television) "unpin-open-TV" else "unpin-open")
                runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.CONTEXT) }
                await("Films back, first") { app.pins.map { it.name } == listOf("Films", "Kids") }
                assertEquals(Destination.Home, app.navigator.current, "Undo does not go back to its page")
            }
            if (television) television(world, platform(world, television = true), block = walk) else screen(world, platform(world), block = walk)
        }
    }

    /** Another pin, or a page elsewhere, is not left. */
    @Test
    fun unpinningAnotherLibraryLeavesTheViewerWhereTheyAre() {
        val world = world().also { it.pin(films, kids) }
        screen(world, platform(world)) { app ->
            await("the pins") { has("Kids, library of Living Room") }
            runOnIdle { app.go(Destination.Pinned(films)) }
            await("its films") { saysAnywhere("Ronin") }
            runOnIdle { app.setPinned(kids, false) }
            await("Films alone") { app.pins.map { it.name } == listOf("Films") }
            assertEquals(Destination.Pinned(films), app.navigator.current)
        }
    }

    /** UX-06: the row that was focused goes with its pin, so focus is on Undo; and Undo puts the pin back in its place. */
    @Test
    fun anUnpinCanBeUndoneWithARemoteAndAKeyboard() {
        for (television in listOf(true, false)) {
            val world = world().also { it.pin(films, kids) }
            val walk: DesktopComposeUiTest.(AppState) -> Unit = { app ->
                runOnIdle { app.go(Destination.Sources) }
                await("the pins") { has("Unpin Films") }
                if (!television) remote(app, Key.ARROW_DOWN)
                onNodeWithContentDescription("Unpin Films").performSemanticsAction(SemanticsActions.RequestFocus)
                await("focus on it", { focusSays() }) { "Unpin Films" in focusSays() }
                remote(app, Key.DPAD_CENTER)
                await("Kids alone") { world.library.pinnedPlaces().map { it.name } == listOf("Kids") }
                // The notice is one thing to a screen reader, so its button is not a node of its own: pressing it is what shows focus is there.
                await("the notice") { app.notice == "Unpinned" }
                repeat(30) { mainClock.advanceTimeByFrame() }
                assertEquals("nothing", focusSays(), "on no control of the page")
                save(if (television) "unpin-undo-TV" else "unpin-undo")
                remote(app, Key.DPAD_CENTER)
                await("Films back, first") { world.library.pinnedPlaces().map { it.name } == listOf("Films", "Kids") }
                // Left alone, the notice goes by itself, and focus is on the page again.
                await("the row again") { has("Unpin Films") }
                onNodeWithContentDescription("Unpin Kids").performSemanticsAction(SemanticsActions.RequestFocus)
                remote(app, Key.DPAD_CENTER)
                await("the notice again") { app.notice == "Unpinned" }
                await("it gone") { app.notice == null }
                await("focus on the page", { focusSays() }) { focusSays() != "nothing" }
                assertEquals(listOf("Films"), world.library.pinnedPlaces().map { it.name })
            }
            if (television) television(world, platform(world, television = true), block = walk) else screen(world, platform(world), block = walk)
        }
    }

    @Test
    fun anotherProfileHasNoneOfThem() {
        val world = world().also { it.pin(films) }
        world.library.createProfile("Sam")
        screen(world, platform(world)) { app ->
            await("the pin") { has("Films, library of Living Room") }
            runOnIdle { app.go(Destination.Profiles) }
            await("the profiles") { app.profiles.size == 2 }
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
            await("none of them") { app.activeProfile?.name == "Sam" && !has("Films, library of Living Room") }
            assertEquals(emptyList(), app.pins)
        }
    }

    @Test
    fun aRemoteReachesEveryPinAndEverythingBelowThem() {
        val world = world().also { it.six() }
        television(world, platform(world, television = true)) { app ->
            await("the pins") { app.pins.size == 6 }
            await("focus on the page") { focusSays() != "nothing" }
            repeat(4) { if (runCatching { onNode(isFocused() and isSelected()).fetchSemanticsNode() }.isFailure) remote(app, Key.ARROW_LEFT) }
            save("pins-TV")
            for (name in listOf("Living Room, pinned source", "Films, library", "Kids, library", "Breaking Bad, folder of Media", "Severance, folder of Media", "Dune (2021), folder of Media", "Sources", "Settings", "Profiles")) {
                var presses = 0
                while (name !in focusSays()) {
                    check(presses++ < 12) { "never reached $name, at ${focusSays()}" }
                    remote(app, Key.ARROW_DOWN)
                }
                val at = onNode(isFocused()).fetchSemanticsNode().boundsInRoot
                assertTrue(at.top >= 0f && at.bottom <= TV_HEIGHT * 0.95f * TV_DENSITY + 1 && at.height >= 32 * TV_DENSITY, "$name is in sight: $at")
            }
            save("pins-TV-end")
        }
    }

    @Test
    fun aShortWindowScrollsToEveryPinAndAPhoneHasThemInProfile() {
        val world = world().also { it.six() }
        for ((width, height) in listOf(1440 to 600, 1164 to 600)) screen(world, platform(world), width = width, height = height) { app ->
            await("the pins") { has("Dune (2021), folder of Media") }
            save("pins-$width")
            val pin = onNodeWithContentDescription("Dune (2021), folder of Media").performScrollTo()
            val pressed = pin.fetchSemanticsNode().boundsInRoot
            pin.performClick()
            // Failed once on hosted Windows (B-257): the message says where the press went.
            await("its page", { "at $width: ${app.navigator.current}, gate ${app.profileGate}, pressed at $pressed, now at ${runCatching { pin.fetchSemanticsNode().boundsInRoot }.getOrNull()}" }) { app.navigator.current is Destination.Pinned }
        }
        for ((width, height) in listOf(412 to 915, 360 to 640, 915 to 412)) screen(world, platform(world), width = width, height = height) { app ->
            await("the pins") { app.pins.size == 6 }
            runOnIdle { app.go(Destination.Profiles) }
            await("the page") { app.navigator.current == Destination.Profiles && onAllNodes(hasTestTag(dev.reflux.ui.screens.PAGE_LIST)).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithTag(dev.reflux.ui.screens.PAGE_LIST).performScrollToNode(hasContentDescription("Dune (2021), folder of Media"))
            save("pins-$width")
            onNodeWithContentDescription("Dune (2021), folder of Media").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            await("its page") { app.navigator.current is Destination.Pinned }
            // Its own name first, and no row of places above it (B-343).
            waitForIdle()
            assertFalse(has("Films, library of Living Room") && app.barDestination != Destination.Pinned(films))
        }
    }

    @Test
    fun aPinWhoseLibraryIsGoneSaysSoAndNeverShowsTheWholeSource() {
        val world = world().also { it.pin(LibraryScope.OfSource(server.descriptor.id, "lib-gone")) }
        screen(world, platform(world)) { app ->
            await("the pin") { app.pins.singleOrNull()?.gone == true }
            runOnIdle { app.go(Destination.Pinned(app.pins.single().pin.scope)) }
            await("why") { onAllNodes(hasText("Nothing else is shown in its place", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            assertFalse(saysAnywhere("Ronin"))
            save("pins-gone")
            onNode(hasText("Unpin") or hasContentDescription("Unpin", substring = true)).performClick()
            await("unpinned") { world.library.pinnedPlaces().isEmpty() }
        }
    }

    @Test
    fun aSourcesPageOfAShowNamesTheEpisodesThatAreElsewhere() {
        val world = world()
        screen(world, platform(world)) { app: AppState ->
            val show = world.show("Breaking Bad").item.id
            runOnIdle { app.navigator.open(Destination.Details(show, LibraryScope.OfSource(world.source.descriptor.id, folder = "Breaking Bad/Season 1"))) }
            await("the note") { saysAnywhere("3 more episodes are elsewhere on this source.") }
            save("show-elsewhere")
            runOnIdle { app.navigator.open(Destination.Details(show)) }
            await("no note") { !saysAnywhere("3 more episodes are elsewhere on this source.") }
        }
    }

    @Test
    fun twoPinsOfOneNameShowTheirSourcesAndSayTheirKind() {
        fun place(source: String, section: String?, folder: String? = null) =
            PinnedPlace(Pin(SourceId(source), section, folder, "Movies"), "Movies", source, gone = false, availability = Availability.AVAILABLE, signInRequired = false)
        val places = listOf(place("Attic", "1"), place("Cellar", "1"), place("Share", null, "Movies"))
        assertEquals(listOf("Movies · Attic", "Movies · Cellar", "Movies · Share"), places.map(places::shownName))
        assertEquals(listOf("Movies, library of Attic", "Movies, library of Cellar", "Movies, folder of Share"), places.map { it.spokenName() })
        assertEquals("Movies", places.take(1).let { it.shownName(it.single()) })
    }

    /**
     * D-83 on a desktop: a pin's own mark, hiding a pin from the sidebar without unpinning it, and Collections beside the pins once
     * shown, all from the Navigation page.
     */
    @Test
    fun theNavigationPageGivesAPinItsMarkHidesItAndShowsCollections() {
        val world = world().also { it.pin(films, kids) }
        screen(world, platform(world)) { app ->
            await("the pins") { app.pins.size == 2 }
            val kidsName = app.pins.first { it.pin.scope == kids }.spokenName()
            await("both in the sidebar") { has(kidsName) }
            runOnIdle { app.navigator.open(Destination.NavigationLayout) }
            await("the page") { saysAnywhere("Pinned places") }
            assertFalse(has("Between Shows and Search"), "no bar on a desktop, so no bar to arrange")
            // A mark of its own.
            onNodeWithContentDescription("Icon of Films: choose another").performClick()
            await("the marks") { has("Star") }
            onNodeWithContentDescription("Star").performScrollTo().performClick()
            await("kept") { world.library.pinList().pins.first { it.scope == films }.icon == "star" }
            // Hidden: out of the sidebar, still pinned and still on this page.
            onNodeWithContentDescription("Hide Kids from the navigation", substring = true).performScrollTo().performClick()
            await("hidden") { world.library.pinList().pins.first { it.scope == kids }.hidden }
            await("not in the sidebar") { onAllNodes(destination(kidsName)).fetchSemanticsNodes().isEmpty() }
            assertTrue(app.pins.any { it.pin.scope == kids }, "still pinned")
            assertTrue(Destination.Pinned(kids) !in app.navigationDestinations && Destination.Pinned(kids) in app.destinations, "still reachable from Sources")
            // Collections, which this profile has none of, joins the sidebar when shown.
            assertFalse(Destination.Collections in app.navigationDestinations)
            onNode(hasText("Collections page")).performScrollTo().performClick()
            await("Collections in the sidebar") { onAllNodes(destination("Collections")).fetchSemanticsNodes().isNotEmpty() }
            save("navigation-layout-desktop")
        }
    }

    /**
     * Two changes to the pins at once both hold (D-83; found on the Pad 7, where giving one pin a mark and hiding another in the same
     * moment kept only one of them). Each change reads the list and writes it back on the background threads; two of them at once
     * must not write over each other. The background here has two threads, each task starting a moment late, so the two overlap.
     */
    @Test
    fun twoChangesToThePinsAtOnceBothHold() {
        val world = world().also { it.pin(films, kids) }
        val pool = java.util.concurrent.Executors.newFixedThreadPool(2)
        val overlapping = java.util.concurrent.Executor { task -> pool.execute { Thread.sleep(20); task.run() } }.asCoroutineDispatcher()
        try {
            screen(world, platform(world), background = overlapping) { app ->
                await("the pins") { app.pins.size == 2 }
                repeat(3) { round ->
                    val hide = round % 2 == 0
                    val jobs = runOnIdle { listOf(app.setPinIcon(films, if (hide) PinIcon.STAR else null), app.setPinHidden(kids, hide)) }
                    // Waited for through the harness, which keeps the UI going: the jobs finish on its dispatcher.
                    await("round $round: both changes done") { jobs.all { it.isCompleted } }
                    val kept = world.library.pinList().pins
                    assertEquals(if (hide) "star" else null, kept.first { it.scope == films }.icon, "round $round: the mark")
                    assertEquals(hide, kept.first { it.scope == kids }.hidden, "round $round: hidden")
                    await("round $round shown") { app.pins.first { it.pin.scope == kids }.pin.hidden == hide && Destination.Pinned(kids) in app.navigationDestinations != hide }
                }
            }
        } finally {
            pool.shutdownNow()
        }
    }

    /** D-83 on a phone: the bar holds Home, Movies, Shows and Search, and a fifth place the profile chooses, or none. */
    @Test
    fun aPhonesBarHoldsTheFifthPlaceTheProfileChoosesOrNone() {
        val world = world()
        screen(world, platform(world), width = 412, height = 915) { app ->
            awaitText("Recently Added")
            assertEquals(null, app.barDestination, "nothing pinned: the four destinations alone")
            assertFalse(has("Films"))
            runOnIdle { world.pin(films, kids); kotlinx.coroutines.runBlocking { app.loadPins() } }
            await("the first pinned place in the bar") { app.barDestination == Destination.Pinned(films) }
            await("drawn in the bar") { onAllNodes(destination("Films")).fetchSemanticsNodes().isNotEmpty() }
            save("navigation-phone-bar-five")
            runOnIdle { app.navigator.open(Destination.NavigationLayout) }
            await("the bar's choices") { has("None, Home, Movies, Shows and Search only") }
            onAllNodes(hasContentDescription("Kids, Library of", substring = true))[0].performScrollTo().performClick()
            await("Kids in the bar") { app.barDestination == Destination.Pinned(kids) && app.navigation.barChosen }
            onNodeWithContentDescription("None, Home, Movies, Shows and Search only").performScrollTo().performClick()
            await("the four alone") { app.barDestination == null }
            runOnIdle { app.go(Destination.Home) }
            await("no fifth tab") { onAllNodes(destination("Kids")).fetchSemanticsNodes().isEmpty() && onAllNodes(destination("Films")).fetchSemanticsNodes().isEmpty() }
            // Movies begins with its own name (B-343); both pins are one press away in Profile.
            runOnIdle { app.go(Destination.Movies) }
            await("Movies") { app.navigator.current == Destination.Movies && saysAnywhere("Movies") }
            assertFalse(has("Films, library of Living Room") || has("Kids, library of Living Room"), "nothing above the page's name")
            save("navigation-phone-bar-four")
            runOnIdle { app.go(Destination.Profiles) }
            await("the places in Profile") { has("Films, library of Living Room") && has("Kids, library of Living Room") }
        }
    }

    /** B-343: Collections is a page a profile turns on and off; on a phone it is in the bar, or in Profile, and never above Movies' name. */
    @Test
    fun onAPhoneTheCollectionsPageIsInTheBarOrInProfileAndTurnedOffKeepsEverything() {
        val world = world()
        val kept = world.library.createCollection("Weekend")
        screen(world, platform(world), width = 412, height = 915) { app ->
            awaitText("Recently Added")
            await("nothing pinned: Collections has the bar's own place") { app.barDestination == Destination.Collections }
            // B-343: with the rest of the library; Search ends the bar.
            fun left(name: String) = onAllNodes(destination(name)).fetchSemanticsNodes().maxBy { it.boundsInRoot.top }.boundsInRoot.left
            await("the bar's order", { "${app.barDestinations}" }) { runCatching { listOf("Home", "Movies", "Shows", "Collections", "Search").map(::left).zipWithNext().all { (a, b) -> a < b } }.getOrDefault(false) }
            for (page in listOf(Destination.Movies, Destination.Shows)) {
                runOnIdle { app.go(page) }
                waitForIdle()
                assertEquals(1, onAllNodes(hasContentDescription("Collections") or hasText("Collections")).fetchSemanticsNodes().size, "$page: the bar's and no other")
            }
            // The four alone: Collections is in Profile.
            runOnIdle { app.setBarChoice(dev.reflux.library.BarChoice.None) }
            await("the four alone") { app.barDestination == null }
            runOnIdle { app.go(Destination.Profiles) }
            await("in Profile") { onAllNodes(hasText("Collections")).fetchSemanticsNodes().isNotEmpty() }
            runOnIdle { app.setBarChoice(dev.reflux.library.BarChoice.Collections) }
            await("in the bar") { app.barDestination == Destination.Collections }
            runOnIdle { app.navigator.open(Destination.NavigationLayout) }
            await("the switch") { onAllNodes(hasText("Collections page")).fetchSemanticsNodes().isNotEmpty() }
            save("navigation-page-phone")
            onNode(hasText("Collections page")).performScrollTo().performClick()
            await("gone from the bar") { app.barDestination == null && !app.navigation.collectionsShown }
            runOnIdle { app.go(Destination.Profiles) }
            await("and from Profile") { app.navigator.current == Destination.Profiles && onAllNodes(hasText("Collections")).fetchSemanticsNodes().isEmpty() }
            assertEquals(listOf(kept.id), world.library.userCollections().map { it.id }, "nothing was deleted")
        }
        // Kept for the next start.
        screen(world, platform(world), width = 412, height = 915) { app ->
            awaitText("Recently Added")
            assertEquals(null, app.barDestination)
            runOnIdle { app.setCollectionsShown(true) }
            await("back where it was") { app.barDestination == Destination.Collections }
        }
    }

    /** A pinned row has a menu of its own, and a picture from its titles that stays after a restart and can be taken back. */
    @Test
    fun aPinnedRowsMenuGivesItAPictureAndTakesItBack() {
        val world = world().also { it.pin(films, kids) }
        fun DesktopComposeUiTest.menu() {
            onAllNodes(hasContentDescription("Films, library of Living Room"))[0].performMouseInput { click(button = androidx.compose.ui.test.MouseButton.Secondary) }
            await("its menu") { has("Change icon") }
        }
        screen(world, platform(world)) { app ->
            await("the pins") { has("Films, library of Living Room") }
            menu()
            assertTrue(has("Unpin") && has("Hide from navigation") && has("Move down"))
            save("pin-menu")
            onNodeWithContentDescription("Change icon").performClick()
            await("its titles' artwork") { has("Artwork of ") }
            save("pin-artwork")
            onAllNodes(hasContentDescription("Artwork of ", substring = true))[0].performClick()
            await("the picture chosen") { app.pins.first().pin.art != null }
            assertEquals(null, app.pins.last().pin.art, "the other one keeps its mark")
        }
        screen(world, platform(world)) { app ->
            await("the picture again") { app.pins.firstOrNull()?.pin?.art != null && has("Films, library of Living Room") }
            menu()
            onNodeWithContentDescription("Change icon").performClick()
            await("the way back") { has("Default icon") }
            onNodeWithContentDescription("Default icon").performClick()
            await("its own mark") { app.pins.first().pin.let { it.art == null && it.icon == null } }
            menu()
            onNodeWithContentDescription("Unpin").performClick()
            await("Kids alone") { app.pins.map { it.name } == listOf("Kids") }
        }
    }

    /** Found on a Fire TV: Back from a pinned row's menu left focus on the page the viewer was in, not on the row. */
    @Test
    fun backFromAPinnedRowsMenuIsOnThatRowAgain() {
        val world = world().also { it.pin(films, kids) }
        screen(world, platform(world, television = true), TV_WIDTH, TV_HEIGHT, TV_DENSITY) { app ->
            await("the pins") { has("Films, library of Living Room") }
            // As far as the navigation from wherever Home, which fills itself, has put focus.
            await("focus on the page") { focusSays() != "nothing" }
            repeat(12) { if (runCatching { onNode(isFocused() and isSelected()).fetchSemanticsNode() }.isFailure) remote(app, Key.ARROW_LEFT) }
            repeat(8) { if ("Kids, library" !in focusSays()) remote(app, Key.ARROW_DOWN) }
            assertTrue("Kids, library" in focusSays(), "on ${focusSays()}")
            repeat(2) { round ->
                remote(app, Key.MENU)
                await("its menu, round $round") { "Change icon" in focusSays() }
                if (round == 1) {
                    remote(app, Key.DPAD_CENTER)
                    await("the icons") { "Default icon" in focusSays() }
                    remote(app, Key.BACK)
                    await("the menu again") { "Change icon" in focusSays() }
                }
                remote(app, Key.BACK)
                await("the row again, round $round; focus is on ${focusSays()}") { "Kids, library" in focusSays() }
            }
            // The next way into the navigation lands where the viewer is, as ever.
            remote(app, Key.ARROW_RIGHT)
            remote(app, Key.ARROW_LEFT)
            assertTrue("Home" in focusSays(), "on ${focusSays()}")
        }
    }
}
