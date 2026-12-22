package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.core.source.SourceConnector
import dev.reflux.library.ConnectResult
import dev.reflux.library.LibraryScope
import dev.reflux.library.Pin
import dev.reflux.library.userCollections
import dev.reflux.library.SourceConnections
import dev.reflux.library.addToCollection
import dev.reflux.library.createCollection
import dev.reflux.library.createProfile
import dev.reflux.library.pinList
import dev.reflux.library.profiles
import dev.reflux.library.setPinList
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.rememberSearch
import kotlinx.coroutines.runBlocking
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * PROF-09: one profile walks through every page after another has used Reflux, and nothing on any of them, read or spoken,
 * is the other's: the films of its server, the server's name, its pins, searches, collection, or its place in a film both
 * have. `ProfileIsolationTest` holds the library's reads to the same rule; this one holds the pages.
 */
@OptIn(ExperimentalTestApi::class)
class ProfileWalkTest {
    private val server = HomeServer("http://home.local")
    private val films = LibraryScope.OfSource(server.descriptor.id, "lib-m")

    /** The tests' server with people's own accounts on it, as Jellyfin and Plex have. */
    private val accounts = object : SourceConnector by HomeNetwork.server {
        override fun account(config: String): String? = describe(config)?.username
    }

    /** Words that only the first profile may meet. */
    private val private = listOf("Ronin", "Sicario", "Paddington", "Living Room", "home.local", "Rainy evenings", "slow burning thrillers")

    @BeforeTest
    fun up() {
        HomeNetwork.serverUp = true
    }

    private fun world() = populated().also { world ->
        val library = world.library
        world.factories["home"] = { HomeNetwork.recreate(it.config) }
        // Signed in to as a person does it: that is what makes the server this profile's and not everyone's.
        runBlocking {
            assertTrue(SourceConnections(library, world.registry, listOf(accounts)).connect(ConnectionKind.SERVER, ConnectionRequest("http://home.local", "alex", "secret")) is ConnectResult.Connected)
            library.scan(world.registry.all().single { it.descriptor.id == server.descriptor.id })
        }
        val ronin = world.movie("Ronin").item.id
        library.setFavorite(ronin, true)
        library.progress(ronin, 1_200_000, 7_200_000)
        library.progress(world.movie("Dune").item.id, 1_500_000, 9_000_000)
        library.addToCollection(library.createCollection("Rainy evenings").id, ronin)
        library.setPinList(library.pinList().with(Pin(films.sourceId, films.section, films.folder, "")))
        library.rememberSearch("slow burning thrillers")
        library.createProfile("Sam")
    }

    /** Everything on the screen that can be read or is spoken. */
    private fun DesktopComposeUiTest.words(): List<String> = onAllNodes(SemanticsMatcher("anything") { true }, useUnmergedTree = true).fetchSemanticsNodes().flatMap { node ->
        node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
            listOfNotNull(node.config.getOrNull(SemanticsProperties.StateDescription), node.config.getOrNull(SemanticsProperties.EditableText)?.text)
    }

    /** Which of the pages a walk goes through: a television's take the longest to draw, and a test body has five minutes (ui/build.gradle.kts). */
    private enum class Part(val meets: List<String>) {
        ALL(listOf("Ronin", "Sicario", "Living Room", "Rainy evenings", "slow burning thrillers")),
        SECTIONS(ALL.meets),
        TITLES_AND_LISTS(listOf("Ronin", "Sicario")),
    }

    private fun walk(size: ReviewSize, part: Part = Part.ALL) {
        val world = world()
        val ronin = world.movie("Ronin").item.id
        val dune = world.movie("Dune").item.id
        val rainy = world.library.userCollections().first { it.name == "Rainy evenings" }.id
        val platform = FakePlatform(television = size.television, connections = SourceConnections(world.library, world.registry, listOf(accounts, HomeNetwork.share)))
        screen(world, platform, width = (size.width * size.density).toInt(), height = (size.height * size.density).toInt(), density = size.density) { app ->
            val sections = listOf(
                Destination.Home, Destination.Movies, Destination.Shows, Destination.Collections, Destination.Collection(rainy), Destination.Search, Destination.Downloads, Destination.Sources, Destination.Settings, Destination.Profiles,
            )
            val titlesAndLists = listOf(
                Destination.Details(dune), Destination.Details(ronin), Destination.Identify(ronin), Destination.Pinned(films), Destination.Pinned(LibraryScope.OfSource(server.descriptor.id)),
                Destination.Listing("Crime", "crime films"),
            )
            val pages: List<Destination> = when (part) {
                Part.ALL -> sections + titlesAndLists
                Part.SECTIONS -> sections
                Part.TITLES_AND_LISTS -> titlesAndLists
            }
            val met = mutableMapOf<String, List<String>>()
            fun visit(): Map<String, List<String>> = pages.associate { page ->
                runOnIdle { if (page is Destination.Section) app.go(page) else app.navigator.open(page) }
                waitForIdle()
                mainClock.advanceTimeBy(2_000)
                // Reads answer on another thread than the clock's.
                Thread.sleep(250)
                waitForIdle()
                page.toString().take(60) to words()
            }
            await("the first profile's library") { saysAnywhere("Recently Added") || app.navigator.current == Destination.Home }
            visit().forEach { (page, words) -> met[page] = private.filter { secret -> words.any { secret.lowercase() in it.lowercase() } } }
            // The walk can only show an absence if it sees these words where they belong.
            // The others are in a form, or below what a small screen composes.
            assertEquals(emptyList(), part.meets - met.values.flatten().toSet(), "$size: the first profile meets its own")

            runOnIdle { app.chooseProfile(world.library.profiles().first { it.name == "Sam" }) }
            await("Sam") { app.activeProfile?.name == "Sam" }
            val seen = visit()
            val leaked = seen.mapValues { (_, words) -> words.filter { line -> private.any { it.lowercase() in line.lowercase() } } }.filterValues { it.isNotEmpty() }
            assertEquals(emptyMap(), leaked, "$size: nothing of the first profile's on any of Sam's pages")
            if (part == Part.TITLES_AND_LISTS) return@screen
            assertTrue(seen.getValue(Destination.Home.toString()).none { "Continue Watching" in it }, "$size: nor its place in a film both have")
            assertTrue(seen.getValue(Destination.Movies.toString()).any { "Dune" in it }, "$size: what both share is there")
        }
    }

    @Test
    fun onAComputerNoPageShowsAnythingOfAnotherProfile() = walk(ReviewSize.DESKTOP)

    @Test
    fun onAPhoneNoPageShowsAnythingOfAnotherProfile() = walk(ReviewSize.PHONE)

    @Test
    fun onATabletNoPageShowsAnythingOfAnotherProfile() = walk(ReviewSize.SMALL_TABLET)

    @Test
    fun onATelevisionNoSectionShowsAnythingOfAnotherProfile() = walk(ReviewSize.TELEVISION, Part.SECTIONS)

    @Test
    fun onATelevisionNoTitleOrListShowsAnythingOfAnotherProfile() = walk(ReviewSize.TELEVISION, Part.TITLES_AND_LISTS)
}
