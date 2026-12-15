package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import dev.reflux.core.playback.ProfilePlayback
import dev.reflux.core.playback.SubtitleMode
import dev.reflux.library.createProfile
import dev.reflux.library.guest
import dev.reflux.library.guestEnabled
import dev.reflux.library.manages
import dev.reflux.library.mayTellServers
import dev.reflux.library.profiles
import dev.reflux.library.setGuestEnabled
import dev.reflux.library.setProfileManages
import dev.reflux.library.setSourceForGuests
import dev.reflux.library.setSourceHidden
import dev.reflux.library.sharedSources
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val MINUTE = 60_000L

/**
 * A device shared by several people (PROF-01, PROF-02, PROF-10) at the level of the pages: what a profile that hides a source,
 * a guest and a profile that does not manage the device can see and do. `SharedDeviceTest` holds the library's reads to the same rules.
 * Media is on the first source; Dune, Interstellar, Mad Max, The Matrix and Blade Runner 2049 are on the second ("Other").
 */
@OptIn(ExperimentalTestApi::class)
class ProfileSharingTest {
    private val onOther = listOf("Dune", "Interstellar", "Mad Max", "The Matrix", "Blade Runner")
    private val onMedia = listOf("Heat", "Arrival", "Alien", "Parasite", "Whiplash")

    private fun DesktopComposeUiTest.words(): List<String> = onAllNodes(SemanticsMatcher("anything") { true }, useUnmergedTree = true).fetchSemanticsNodes().flatMap { node ->
        node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
            listOfNotNull(node.config.getOrNull(SemanticsProperties.StateDescription))
    }

    /** The titles on screen as works. What a page says about the search itself ("No matches for “Dune”"). */
    private fun DesktopComposeUiTest.met(titles: List<String>): Set<String> = words().filter { !it.startsWith("No matches for") }.let { all -> titles.filter { title -> all.any { title.lowercase() in it.lowercase() } }.toSet() }

    /** [link]: opened the way a link or a button on another page does, which no list of destinations is asked. */
    private fun DesktopComposeUiTest.pageWords(app: dev.reflux.ui.state.AppState, page: Destination, link: Boolean = false): List<String> {
        runOnIdle { if (page is Destination.Section && !link) app.go(page) else app.navigator.open(page) }
        waitForIdle()
        mainClock.advanceTimeBy(2_000)
        Thread.sleep(300)
        waitForIdle()
        return words()
    }

    private fun DesktopComposeUiTest.search(app: dev.reflux.ui.state.AppState, query: String): List<String> {
        runOnIdle { app.go(Destination.Search); app.searchQuery = query }
        waitForIdle()
        mainClock.advanceTimeBy(2_000)
        Thread.sleep(400)
        waitForIdle()
        return words()
    }

    @Test
    fun aSourceHiddenFromAProfileIsAbsentFromEveryPageOfThatProfile() {
        val two = twoSources()
        val world = two.world
        val library = world.library
        val sam = library.createProfile("Sam")
        val other = two.other.descriptor.id
        assertTrue(library.setSourceHidden(other, sam, true))
        screen(world, width = 1440, height = 1000) { app ->
            awaitText("Recently Added")
            // The profile that did not hide it meets its works: the walk can show an absence only where it can show a presence.
            assertTrue(met(onOther).isNotEmpty(), "Main sees the second source on Home")
            assertEquals(onOther.toSet(), pageWords(app, Destination.Movies).let { met(onOther) }, "and all of it in Movies")
            assertTrue("Dune" in search(app, "Dune").let { met(listOf("Dune")) }, "and finds it in Search")
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
            await("Sam") { app.activeProfile?.name == "Sam" }
            val leaked = mutableMapOf<String, Set<String>>()
            for (page in listOf(Destination.Home, Destination.Movies, Destination.Shows, Destination.Downloads)) {
                pageWords(app, page)
                met(onOther).takeIf { it.isNotEmpty() }?.let { leaked[page.toString()] = it }
            }
            search(app, "Dune").also { met(listOf("Dune")).takeIf { it.isNotEmpty() }?.let { leaked["search Dune"] = it } }
            search(app, "Interstellar").also { met(listOf("Interstellar")).takeIf { it.isNotEmpty() }?.let { leaked["search Interstellar"] = it } }
            assertEquals(emptyMap(), leaked, "nothing of the hidden source on any page, search results and Home's hero included")
            pageWords(app, Destination.Movies)
            assertTrue("Heat" in met(onMedia), "what is not hidden is there")
        }
    }

    @Test
    fun aGuestSeesOnlyWhatIsMarkedForGuestsAndKeepsNothing() {
        val two = twoSources()
        val world = two.world
        val library = world.library
        val main = library.profiles().single().id
        library.stopped(world.movie("Heat").item.id, 40 * MINUTE, 170 * MINUTE)
        library.setGuestEnabled(true)
        assertTrue(library.setSourceForGuests(two.other.descriptor.id, true))
        screen(world, width = 1440, height = 1000) { app ->
            awaitText("Continue Watching")
            runOnIdle { app.startGuestVisit() }
            await("the guest") { app.isGuest }
            pageWords(app, Destination.Home)
            assertFalse(saysAnywhere("Continue Watching"), "no Continue Watching of anyone's")
            assertTrue("Heat" !in met(onMedia), "nothing of the sources not marked for guests")
            pageWords(app, Destination.Movies)
            assertTrue(met(onOther).isNotEmpty(), "what is marked for guests is there")
            assertEquals(emptySet(), met(onMedia), "and nothing else")
            search(app, "Heat")
            assertEquals(emptySet(), met(listOf("Heat")), "not in a search either")
            // Not the pages of the device, by any route.
            assertFalse(Destination.Sources in app.destinations || Destination.Settings in app.destinations)
            for (page in listOf(Destination.Sources, Destination.AddSource, Destination.Settings)) {
                val seen = pageWords(app, page, link = true)
                assertTrue(seen.any { "Only for the profile that manages this device" in it }, "$page is not opened by a guest")
            }
            val profilesPage = pageWords(app, Destination.Profiles)
            assertTrue(profilesPage.any { it == "End guest visit" }, "the guest's page is the way out")
            assertTrue(profilesPage.none { it.contains("Add a profile") || it.contains("Main") }, "and nothing of the household's profiles")
            // Nothing is told to a server, and nothing is kept: ending it erases it.
            assertFalse(library.mayTellServers(library.guest()!!.id), "nothing of a guest is sent to a server")
            runOnIdle { app.endGuestVisit() }
            await("the guest has gone") { !app.isGuest && app.activeProfile?.id == main }
            assertNull(library.guest())
            assertEquals(listOf(main), library.profiles().map { it.id })
        }
        // The next start, after a visit that ended with the process, shows nothing of it either.
        screen(world) { app -> await("Main open") { app.activeProfile?.name == "Main" } }
        screen(world, width = 1440, height = 1000) { app ->
            await("Main open") { app.activeProfile?.name == "Main" }
            runOnIdle { app.startGuestVisit() }
            await("the guest again") { app.isGuest }
        }
        assertNotNull(library.guest(), "the process ended during the visit")
        screen(world, width = 1440, height = 1000) { app ->
            await("the profile that was open") { app.activeProfile?.let { !it.isGuest } == true }
            assertNull(library.guest(), "a restart leaves nothing of the guest")
            assertEquals(1, library.profiles().size)
            assertFalse(app.isGuest)
        }
    }

    @Test
    fun guestsAreOffByDefaultAndOfferedOnlyWhenTurnedOn() {
        val world = populated()
        world.library.createProfile("Sam")
        screen(world) { app ->
            awaitText("Recently Added")
            assertFalse(app.guestOffered)
            runOnIdle { app.startGuestVisit() }
            waitForIdle()
            assertFalse(app.isGuest, "nothing starts a guest that was not turned on")
            runOnIdle { app.askWhoIsWatching() }
            awaitText("Who's watching?")
            assertFalse(saysAnywhere("Guest"))
            runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
            runOnIdle { app.setGuestOffered(true) }
            await("guests offered") { app.guestOffered }
            runOnIdle { app.askWhoIsWatching() }
            awaitText("Guest")
            onNodeWithText("Guest").performClick()
            await("the guest") { app.isGuest }
            assertTrue(app.profiles.any { it.isGuest })
        }
    }

    @Test
    fun aProfileThatDoesNotManageTheDeviceCannotChangeIt() {
        val two = twoSources()
        val world = two.world
        val library = world.library
        val main = library.profiles().single().id
        val sam = library.createProfile("Sam")
        assertTrue(library.setProfileManages(sam, false, by = main))
        val platform = FakePlatform()
        screen(world, platform, width = 1440, height = 1000) { app ->
            awaitText("Recently Added")
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
            await("Sam") { app.activeProfile?.name == "Sam" }
            assertFalse(app.mayManage)
            assertFalse(Destination.Sources in app.destinations || Destination.Settings in app.destinations, "not in the navigation")
            for (page in listOf(Destination.Sources, Destination.AddSource, Destination.Settings)) {
                assertTrue(pageWords(app, page, link = true).any { "Only for the profile that manages this device" in it }, "$page is not opened by a link either")
            }
            // No control to delete, to hide, or to share out.
            val seen = pageWords(app, Destination.Profiles)
            assertTrue(seen.none { it.startsWith("Manage ") || it == "Shared device" }, "its page offers none of it")
            // And none of it works when asked for directly.
            val shared = library.sharedSources().map { it.id }
            runOnIdle { app.removeSource(shared.first()); app.removeSourceAddress(shared.first(), "x"); app.deleteProfile(app.profiles.first { it.name == "Main" }) }
            runOnIdle { app.setSourceHiddenFrom(shared.first(), main, true); app.setSourceSeenByGuests(shared.first(), true); app.setGuestOffered(true); app.setManages(main, false) }
            runOnIdle { app.addFolder() }
            Thread.sleep(800)
            waitForIdle()
            assertEquals(emptyList(), platform.removed, "no source was removed")
            assertEquals(shared, library.sharedSources().map { it.id })
            assertEquals(2, library.profiles().size, "no profile was deleted")
            assertTrue(library.sharedSources().none { it.forGuests }, "nothing was marked for guests")
            assertFalse(library.guestEnabled())
            assertTrue(library.manages(main))
        }
    }

    @Test
    fun theLastProfileThatManagesStaysAndAManagerSharesTheDeviceOutFromItsPage() {
        val two = twoSources()
        val library = two.world.library
        val main = library.profiles().single().id
        val sam = library.createProfile("Sam")
        screen(two.world, width = 1440, height = 1000) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Profiles) }
            onNode(androidx.compose.ui.test.hasScrollToNodeAction()).performScrollToNode(androidx.compose.ui.test.hasText("Shared device"))
            onNodeWithText("Shared device").performClick()
            onNode(androidx.compose.ui.test.hasScrollToNodeAction()).performScrollToNode(androidx.compose.ui.test.hasText("Guests"))
            onNodeWithText("Guests").performClick()
            await("guests on") { library.guestEnabled() }
            runOnIdle { app.setManages(sam, false) }
            await("Sam does not manage") { !library.manages(sam) }
            runOnIdle { app.setManages(main, false) }
            Thread.sleep(500)
            waitForIdle()
            assertTrue(library.manages(main), "somebody always manages")
        }
    }

    @Test
    fun nothingOfTheFormerProfileIsOnAnyFrameAfterASwitchAndItsPageIsKept() {
        val two = twoSources()
        val world = two.world
        val library = world.library
        library.stopped(world.movie("Heat").item.id, 40 * MINUTE, 170 * MINUTE)
        library.createProfile("Sam")
        library.setProfileManages(library.profiles().first { it.name == "Sam" }.id, false)
        screen(world, width = 1440, height = 1000) { app ->
            awaitText("Continue Watching")
            runOnIdle { app.go(Destination.Movies) }
            awaitText("Dune")
            runOnIdle { app.askWhoIsWatching() }
            awaitText("Who's watching?")
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
            var after = 0
            repeat(120) {
                mainClock.advanceTimeByFrame()
                if (app.activeProfile?.name == "Sam" && app.profileGate == null) {
                    after++
                    assertFalse(saysAnywhere("Continue Watching"), "frame $it after the switch")
                }
                Thread.sleep(10)
            }
            assertTrue(after > 30, "the switch happened")
            assertEquals(Destination.Movies, app.navigator.current, "back on the page it was asked from")
            assertEquals("Sam", app.profilesByRecent.first().name, "the one used last is first")
            // A page the new profile may not see is not kept.
            runOnIdle { app.go(Destination.Profiles) }
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Main" }) }
            await("Main") { app.activeProfile?.name == "Main" }
            assertEquals(Destination.Home, app.navigator.current)
        }
    }

    @Test
    fun languagesAndLookFollowTheProfileAndAProfileThatSetNothingIsAsBefore() {
        val world = populated()
        world.library.createProfile("Sam")
        val platform = FakePlatform()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            val device = dev.reflux.core.playback.TrackPreferences(platform.preferredLanguages)
            assertEquals(device, app.viewer, "a profile that chose nothing is as before")
            runOnIdle { app.setPlaybackLanguages(ProfilePlayback(audio = listOf("de"), subtitles = listOf("en"), mode = SubtitleMode.ALWAYS)); app.setMoreContrast(true) }
            Thread.sleep(400)
            assertEquals(listOf("de"), app.viewer.languages)
            assertTrue(app.accessibility.highContrast)
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
            await("Sam") { app.activeProfile?.name == "Sam" }
            assertEquals(device, app.viewer, "Sam's own start is the device's")
            assertFalse(app.accessibility.highContrast, "and Sam's look is the device's")
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Main" }) }
            await("Main again") { app.activeProfile?.name == "Main" && app.profileMoreContrast }
            assertEquals(listOf("en"), app.viewer.subtitleLanguages)
        }
    }
}
