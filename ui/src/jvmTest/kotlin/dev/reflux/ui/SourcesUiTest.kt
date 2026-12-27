package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.click
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.input.Key
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.AudioStream
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.source.AddedAddress
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.Connection
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionProblem
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceConnector
import dev.reflux.core.source.SectionKind
import dev.reflux.core.source.SectionedSource
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceSection
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.SourceUnavailableException
import dev.reflux.library.SourceConnections
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher
import dev.reflux.core.input.SemanticAction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val MINUTE = 60_000L

/**
 * A media server on the home network that lets in alex with "secret": a Movies library with two films of
 * its own and a copy of one the local folder has too, and a Kids library.
 */
internal class HomeServer(val address: String, private val others: List<String> = emptyList()) : CatalogSource, SectionedSource, dev.reflux.core.source.MultiAddressSource {
    override fun addressHealth() = (listOf(address) + others).mapIndexed { at, it -> dev.reflux.core.net.EndpointHealth(it, inUse = at == 0, null, null) }

    override suspend fun sections(): List<SourceSection> {
        if (!HomeNetwork.serverUp) throw SourceUnavailableException(descriptor.id)
        return listOf(SourceSection("lib-m", "Films", SectionKind.MOVIES), SourceSection("lib-k", "Kids", SectionKind.MOVIES))
    }

    override val descriptor = SourceDescriptor(StableIds.sourceId("home", address), "home", "Living Room", SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG))
    override suspend fun availability() = if (HomeNetwork.serverUp) Availability.AVAILABLE else Availability.UNAVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("http://home.local/$path")

    private fun film(title: String, year: Int, library: String) = CatalogEntry(
        ParsedMedia(ParsedKind.MOVIE, title, year),
        listOf(CatalogVersion("items/${title.lowercase()}", 3_000_000_000, 1, StreamInfo(Container.MATROSKA, VideoStream(VideoCodec.H264, 1920, 1080, 8), listOf(AudioStream(AudioCodec.AAC, 2, "eng")), durationMs = 120 * MINUTE))),
        sections = listOf(library),
    )

    override fun catalog(): Flow<CatalogEntry> = if (!HomeNetwork.serverUp) {
        flow { throw SourceUnavailableException(descriptor.id) }
    } else {
        listOf(film("Ronin", 1998, "lib-m"), film("Sicario", 2015, "lib-m"), film("Heat", 1995, "lib-m"), film("Paddington", 2014, "lib-k")).asFlow()
    }
}

/** The network the tests' sources live on: a server that can be switched off, and a share that is never there. */
internal object HomeNetwork {
    @Volatile var serverUp = true

    /** Whether the server stops answering in the middle of being signed out of, as a network that drops does. */
    @Volatile var signOutHangs = false

    /** The tokens the server was asked to end. */
    val signedOut = java.util.concurrent.CopyOnWriteArrayList<String>()

    /** Why another address is not added; null when it is. */
    @Volatile var addressProblem: AddedAddress.Refused? = null

    private var sessions = 0

    val server = object : SourceConnector {
        override val type = "home"
        override val kind = ConnectionKind.SERVER
        override val product = "Jellyfin"
        override val addressExample = "http://192.168.1.10:8096"
        override val anonymous = false
        override fun accepts(address: String) = address.isNotBlank()
        override suspend fun connect(request: ConnectionRequest): Connection = when {
            !request.address.startsWith("http://home.local") -> Connection.Failed(ConnectionProblem.UNREACHABLE)
            !serverUp -> Connection.Failed(ConnectionProblem.UNREACHABLE)
            request.password != "secret" -> Connection.Failed(ConnectionProblem.AUTHENTICATION, "HTTP 401")
            else -> Connection.Established(HomeServer(request.address), "address=${request.address}\nuser=${request.username}\ntoken=t0k${++sessions}")
        }
        override suspend fun signOut(config: String, keeping: String?): Boolean {
            val token = config.lines().single { it.startsWith("token=") }.substringAfter('=')
            if (keeping?.lines()?.contains("token=$token") == true) return false
            if (signOutHangs) awaitCancellation()
            if (!serverUp) error("no route to host")
            signedOut += token
            return true
        }
        override fun describe(config: String) = config.lines().associate { it.substringBefore('=') to it.substringAfter('=') }.let { ConnectionRequest(it.getValue("address"), it["user"]) }
        override val severalAddresses = true
        override fun addresses(config: String) = listOf(config.lines().first().substringAfter('=')) + config.lines().filter { it.startsWith("other=") }.map { it.substringAfter('=') }
        override suspend fun withAddress(config: String, address: String): AddedAddress =
            addressProblem ?: AddedAddress.Added(config.replaceFirst("\n", "\nother=$address\n"))
        override fun withoutAddress(config: String, address: String) = config.replace("other=$address\n", "").takeIf { it != config }
        override fun combine(existing: String, established: String) =
            existing.lines().dropLast(1).plus(established.lines().last()).joinToString("\n").replaceFirst("\n", "\nother=${established.lines().first().substringAfter('=')}\n")
    }

    /** How a restart recreates the server from what was stored. */
    fun recreate(config: String): HomeServer {
        val pairs = config.lines().associate { it.substringBefore('=') to it.substringAfter('=') }
        return HomeServer(pairs.getValue("address"), server.addresses(config).drop(1))
    }

    val share = object : SourceConnector {
        override val type = "share"
        override val kind = ConnectionKind.SHARE
        override val product: String? = null
        override val addressExample = "\\\\nas\\Movies"
        override val anonymous = true
        override fun accepts(address: String) = address.startsWith("\\\\")
        override suspend fun connect(request: ConnectionRequest): Connection = Connection.Failed(ConnectionProblem.NOT_FOUND)
        override fun describe(config: String): ConnectionRequest? = null
    }
}

/**
 * Adding and looking after sources, as the user meets it: a folder first and fastest, a server or a share
 * one step aside, and a source that is away still in the library and still on the list.
 */
@OptIn(ExperimentalTestApi::class)
class SourcesUiTest {
    private fun DesktopComposeUiTest.shows(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()

    private fun world(empty: Boolean = false, seal: dev.reflux.library.ConfigSeal = dev.reflux.library.ConfigSeal.None): Pair<TestWorld, FakePlatform> {
        HomeNetwork.serverUp = true
        HomeNetwork.signOutHangs = false
        HomeNetwork.signedOut.clear()
        val world = if (empty) TestWorld().also { it.library.removeSource(it.source.descriptor.id); it.registry.unregister(it.source.descriptor.id) } else populated()
        world.factories["home"] = { record -> HomeNetwork.recreate(record.config) }
        val connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server, HomeNetwork.share), seal = seal)
        // As the platforms remove: at once, with the server's sign-out left to run on its own.
        return world to FakePlatform(connections = connections).also { it.remove = { id -> connections.remove(id) } }
    }

    /** Fills the form and connects; a television has no pointer, so there the button is activated as such. */
    private fun DesktopComposeUiTest.signIn(password: String, byPointer: Boolean = true) {
        onNodeWithContentDescription("Server address").performTextReplacement("http://home.local:8096")
        onNodeWithContentDescription("User name").performTextReplacement("alex")
        onNodeWithContentDescription("Password").performTextReplacement(password)
        if (byPointer) onNodeWithText("Connect").performClick() else onNodeWithText("Connect").performSemanticsAction(SemanticsActions.OnClick)
    }

    /** A-09: where sign-ins cannot be kept (a Linux desktop without a Secret Service), the form says so before signing in. */
    @Test
    fun whereSignInsCannotBeKeptTheFormSaysSoAndWhereTheyCanItSaysNothing() {
        val forTheSession = object : dev.reflux.library.ConfigSeal {
            override fun seal(id: dev.reflux.core.model.SourceId, config: String) = "session:v1:${id.value}"
            override fun open(id: dev.reflux.core.model.SourceId, stored: String) = stored
            override fun sealed(stored: String) = true
            override val keepsAcrossRestarts = false
        }
        for ((seal, said) in listOf(forTheSession to true, dev.reflux.library.ConfigSeal.None to false)) {
            val (world, platform) = world(empty = true, seal = seal)
            screen(world, platform) { _ ->
                awaitText("Point Reflux at your media")
                onNodeWithText("Connect a server or share").performClick()
                awaitText("Add media")
                onNodeWithText("Jellyfin").performClick()
                awaitText("Connect to Jellyfin")
                waitForIdle()
                assertEquals(said, onAllNodesWithTag("session-only").fetchSemanticsNodes().isNotEmpty(), "the note, where sign-ins are kept: ${!said}")
                if (said) {
                    assertTrue(shows("keeps this one only until it closes"), "in words")
                    save("connect-session-only")
                }
            }
        }
    }

    /** As a Linux desktop without a keyring keeps them: what an earlier version wrote is read as it is. */
    private fun sessionSeal() = object : dev.reflux.library.ConfigSeal {
        override fun seal(id: dev.reflux.core.model.SourceId, config: String) = "session:v1:${id.value}"
        override fun open(id: dev.reflux.core.model.SourceId, stored: String) = if (stored.startsWith("session:v1:")) "" else stored
        override fun sealed(stored: String) = true
        override fun inTheOpen(stored: String) = stored.isNotEmpty() && !stored.startsWith("session:v1:")
        override val keepsAcrossRestarts = false
    }

    /** B-303: a sign-in an earlier version left unprotected is said, works until the person chooses, and both ways out are offered. */
    @Test
    fun anUnprotectedSignInIsSaidAndForgottenOnlyWhenAsked() {
        val (world, platform) = world(seal = sessionSeal())
        val server = HomeServer("http://home.local:8096")
        val id = server.descriptor.id
        world.library.addSource(server, "address=http://home.local:8096\nuser=alex\ntoken=made-up-1")
        world.registry.register(server)
        screen(world, platform) { app ->
            app.navigator.open(Destination.Sources)
            awaitText("A saved sign-in isn't protected")
            assertTrue(shows("saved the sign-in for Living Room"), "which one")
            assertTrue(shows("sign this device out on the server"), "and what a backup needs")
            save("sources-unprotected")
            onNodeWithText("Set up a keyring").performClick()
            awaitText("Hide the steps")
            assertTrue(shows("libsecret-tools on Ubuntu and Debian"))
            save("sources-unprotected-keyring")
            onNodeWithText("Forget the sign-in").performClick()
            awaitText("Forget the saved sign-in for Living Room?")
            save("sources-unprotected-forget")
            onNodeWithText("Keep").performClick()
            awaitText("A saved sign-in isn't protected")
            assertTrue(world.library.source(id)!!.config.contains("made-up-1"), "nothing is done until it is asked for")
            assertTrue(HomeNetwork.signedOut.isEmpty())
            onNodeWithText("Forget the sign-in").performClick()
            awaitText("Forget the saved sign-in for Living Room?")
            onNodeWithText("Forget").performClick()
            awaitText("The saved sign-in is forgotten.")
            assertEquals(listOf("made-up-1"), HomeNetwork.signedOut.toList(), "the server ended the session")
            assertTrue(world.library.source(id)!!.signInRequired)
            assertTrue(onAllNodesWithTag("kept-open").fetchSemanticsNodes().isEmpty(), "and the notice goes")
        }
    }

    /** B-303: a server that does not answer leaves that part to the person, and says so; a protected one has no notice. */
    @Test
    fun whenTheServerDoesNotConfirmThePersonIsToldToSignOutThere() {
        val (world, platform) = world(seal = sessionSeal())
        val server = HomeServer("http://home.local:8096")
        world.library.addSource(server, "address=http://home.local:8096\nuser=alex\ntoken=made-up-2")
        world.registry.register(server)
        HomeNetwork.serverUp = false
        screen(world, platform) { app ->
            app.navigator.open(Destination.Sources)
            awaitText("A saved sign-in isn't protected")
            onNodeWithText("Forget the sign-in").performClick()
            awaitText("Forget the saved sign-in for Living Room?")
            onNodeWithText("Forget").performClick()
            awaitText("The saved sign-in is forgotten. The server didn't confirm signing this device out. Sign it out on the server too.")
        }
    }

    @Test
    fun aFolderIsTheFirstWayInAndAServerIsOneStepAside() {
        val (world, platform) = world(empty = true)
        screen(world, platform) { app ->
            awaitText("Point Reflux at your media")
            assertTrue(shows("Choose a folder"), "the folder is still the main action")
            save("first-run")
            onNodeWithText("Connect a server or share").performClick()
            awaitText("Add media")
            assertEquals(Destination.AddSource, app.navigator.current)
            save("add-media")
            onNodeWithText("Jellyfin").performClick()
            awaitText("Connect to Jellyfin")

            // Nothing typed yet: said before anything is contacted.
            onNodeWithText("Connect").performClick()
            awaitText("Enter the address first.")

            signIn("guess")
            awaitText("That user name or password wasn't accepted.")
            save("connect-error")
            assertTrue(world.library.sources().isEmpty(), "a failed sign-in adds nothing")

            signIn("secret")
            // The flow is left, the server is a source, and its films arrive by themselves. The notice lasts a few
            // seconds of the test's clock, which a slow machine can spend waiting for the flow to be left: it is
            // watched for from the start.
            var noticed = false
            await("the flow to be left") { noticed = noticed || shows("Living Room is connected"); app.navigator.current == Destination.Home }
            await("the notice") { noticed || shows("Living Room is connected") }
            await("the server's films") { world.library.movies().any { it.item.title == "Ronin" } }
            awaitText("Ronin")
            val record = world.library.sources().single()
            assertFalse("secret" in record.config, "the password is not kept")
            save("first-run-connected")
        }
    }

    /** B-265: a locked keyring is asked for by the person's own Try again, and never by the readings Reflux starts itself. */
    @Test
    fun onlyAskingForOneSourceAgainAsksForTheKeyring() {
        val (world, platform) = world()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.refresh() }
            await("read") { app.checking.isEmpty() }
            assertEquals(0, platform.unlocks.get())
            runOnIdle { app.checkSource(world.library.sources().first().id) }
            await("asked") { platform.unlocks.get() == 1 }
        }
    }

    @Test
    fun aShareThatIsNotThereIsSaidSoInWords() {
        val (world, platform) = world()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SHARE)) }
            awaitText("Add a network share")
            onNodeWithContentDescription("Share address").performTextInput("ftp://nas/movies")
            onNodeWithText("Connect").performClick()
            await("the problem") { shows("That isn't a share address Reflux can open here.") }
            onNodeWithContentDescription("Share address").performTextReplacement("\\\\nas\\Movies")
            onNodeWithText("Connect").performClick()
            await("the problem") { shows("couldn't find that shared folder") }
            save("connect-share-error")
            // Focus went to the field that is wrong (UX-07), so the first Back lets go of it and the next leaves the form,
            // without adding anything.
            runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
            assertTrue(app.navigator.current is Destination.Connect)
            runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
            await("the form to be left") { app.navigator.current == Destination.Home }
            assertEquals(1, world.library.sources().size)
        }
    }

    /** B-290: on Android 17 a home address that does not answer may be the system's doing, so the way to its setting is offered. */
    @Test
    fun aHomeAddressThatDoesNotAnswerOnAndroid17LeadsToTheSystemsSetting() {
        val (world, platform) = world()
        platform.homeNetworkMayBeClosed = true
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            HomeNetwork.serverUp = false
            signIn("secret")
            await("the reason") { shows("Nothing answered at that address.") && shows("Nearby devices") }
            onNodeWithText("Open Android's settings").performClick()
            await("the settings") { platform.applicationSettingsOpened == 1 }

            // An address elsewhere is not the home network's, and nothing of it is said.
            onNodeWithContentDescription("Server address").performTextReplacement("https://media.example.org")
            onNodeWithText("Connect").performClick()
            await("the plain reason") { shows("Nothing answered at that address.") && !shows("Nearby devices") }

            // Allowed, the same address is added without a restart.
            HomeNetwork.serverUp = true
            signIn("secret")
            await("the server") { world.library.sources().any { it.type == "home" } }
        }
    }

    @Test
    fun whereTheSystemKeepsNobodyFromTheHomeNetworkNothingIsSaidOfIt() {
        val (world, platform) = world()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            HomeNetwork.serverUp = false
            signIn("secret")
            await("the reason") { shows("Nothing answered at that address.") }
            assertFalse(shows("Nearby devices"))
        }
    }

    @Test
    fun aServerThatIsAwayStaysListedAndInTheLibraryAndCanBeSignedInAgain() {
        val (world, platform) = world()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            signIn("secret")
            await("the server's films") { world.library.movies().any { it.item.title == "Ronin" } }

            onNode(destination("Sources")).performClick()
            awaitText("Living Room")
            await("what is on it") { shows("4 movies") }
            save("sources")

            // The server goes away: nothing is removed, and the page says so plainly.
            HomeNetwork.serverUp = false
            runOnIdle { app.refresh() }
            // Once may be a network that is not up yet; asked again and still silent, it is away (PERF-05).
            await("one miss") { world.library.sources().single { it.type == "home" }.availability == Availability.UNKNOWN }
            world.clock += 3_000
            runOnIdle { app.refresh() }
            await("the server to be seen as away") { shows("Can't be reached") }
            assertTrue(world.library.movies().any { it.item.title == "Ronin" }, "its films stay in the library")
            onNodeWithText("Living Room").performClick()
            awaitText("Try again")
            assertTrue(shows("reconnects by itself"))
            assertTrue(shows("http://home.local:8096") && shows("Signed in as alex"))
            save("sources-disconnected")

            // Trying again while it is still away changes nothing; once it is back, it is connected again.
            // Beside a sidebar, Try again is on the card itself, named with the source.
            onNodeWithContentDescription("Try again Living Room").performClick()
            await("the check to finish") { app.checking.isEmpty() }
            assertTrue(shows("Can't be reached"))
            HomeNetwork.serverUp = true
            onNodeWithContentDescription("Try again Living Room").performClick()
            await("the server to be back") { !shows("Can't be reached") }

            // Signing in again keeps the source, its name, and its library.
            val id = world.library.sources().single { it.type == "home" }.id
            onNodeWithText("Sign in again").performClick()
            awaitText("Sign in to Living Room again")
            assertEquals("http://home.local:8096", app.navigator.current.let { (it as Destination.Connect).editing }?.let { world.library.source(it)?.config?.lines()?.first()?.substringAfter('=') })
            onNodeWithContentDescription("Password").performTextReplacement("secret")
            onNodeWithText("Sign in").performClick()
            await("the notice", { "notice=${app.notice} at ${app.navigator.current}" }) { shows("Living Room is connected again.") }
            assertEquals(Destination.Sources, app.navigator.current, "back where the user started")
            assertEquals(id, world.library.sources().single { it.type == "home" }.id)
        }
    }

    @Test
    fun onAPhoneTheFormIsAPageOfItsOwnWithinTheScreen() {
        val (world, platform) = world()
        screen(world, platform, width = 412, height = 915) { app ->
            awaitText("Recently Added")
            // On a phone, Sources is reached through the utility area's one entry at the top right.
            onNode(destination("Profile and settings")).performTouchInput { click() }
            awaitText("More")
            onNodeWithText("Sources").performScrollTo().performTouchInput { click() }
            awaitText("Add media")
            save("phone-sources")
            onNodeWithText("Add media").performTouchInput { click() }
            awaitText("Network share")
            save("phone-add-media")
            onNodeWithText("Jellyfin").performTouchInput { click() }
            awaitText("Connect to Jellyfin")
            for (field in listOf("Server address", "User name", "Password")) {
                val bounds = onNodeWithContentDescription(field).fetchSemanticsNode().boundsInRoot
                assertTrue(bounds.left >= 0f && bounds.right <= 412f && bounds.bottom < 700f, "$field fits and sits above where a keyboard rises ($bounds)")
            }
            save("phone-connect")
            // The way back is in the top corner, as on every page reached from somewhere.
            onNodeWithContentDescription("Back").performTouchInput { click() }
            await("back to the choice") { app.navigator.current == Destination.AddSource }
        }
    }

    @Test
    fun onATabletTheSamePagesKeepToAReadableColumn() {
        val (world, platform) = world()
        screen(world, platform, width = 1280, height = 800) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Sources) }
            awaitText("Add media")
            val row = onNodeWithText("Media").fetchSemanticsNode().boundsInRoot
            assertTrue(row.left > 280f, "a column in the middle, not a row across the whole screen ($row)")
            save("tablet-sources")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            save("tablet-connect")
        }
    }

    @Test
    fun aRemoteReachesEveryStepAndTheTelevisionKeyboardDoesTheTyping() {
        val (world, _) = world()
        val tv = FakePlatform(television = true, connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server, HomeNetwork.share)))
        television(world, tv) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Sources) }
            await("focus on Add media") { focusedIs("Add media") }
            save("tv-sources")
            remote(app, Key.DPAD_CENTER)
            await("the choice, starting on the folder") { app.navigator.current == Destination.AddSource && focusedIs("A folder on this device") }
            save("tv-add-media")
            remote(app, Key.ARROW_DOWN)
            remote(app, Key.DPAD_CENTER)
            await("the form, on its first field") { app.navigator.current is Destination.Connect && onAllNodes(isFocused() and hasContentDescription("Server address")).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(app.textInputActive)
            // What the television's keyboard types arrives in the field; down goes on to the next one.
            onNodeWithContentDescription("Server address").performTextInput("http://home.local:8096")
            remote(app, Key.ARROW_DOWN)
            await("the name field") { onAllNodes(isFocused() and hasContentDescription("User name")).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithContentDescription("User name").performTextInput("alex")
            remote(app, Key.ARROW_DOWN)
            onNodeWithContentDescription("Password").performTextInput("secret")
            save("tv-connect")
            remote(app, Key.ARROW_DOWN)
            await("focus on Connect", { onAllNodes(isFocused()).fetchSemanticsNodes().map { it.config.toString() + " " + it.boundsInRoot } }) { focusedIs("Connect") }
            remote(app, Key.DPAD_CENTER)
            await("connected, and back on the sources") { app.navigator.current == Destination.Sources }
            await("the server listed") { shows("Living Room") }
            await("focus somewhere on the page") { onAllNodes(isFocused()).fetchSemanticsNodes().isNotEmpty() }
            assertNotNull(world.library.sources().singleOrNull { it.type == "home" })
            // Back, step by step, all the way out: on a destination, first to the navigation, then Home.
            remote(app, Key.BACK)
            await("the navigation, on Sources") { onAllNodes(isFocused() and destination("Sources")).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(Destination.Sources, app.navigator.current)
            remote(app, Key.BACK)
            await("home") { app.navigator.current == Destination.Home }
        }
    }

    private fun switchOf(name: String) =
        (hasText(name, substring = true) or hasContentDescription(name, substring = true)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)

    /** The server's own switch, on its card beside a sidebar. */
    private val SERVER_SWITCH = "In your library, Living Room"

    private fun DesktopComposeUiTest.isOn(name: String) =
        onNode(switchOf(name)).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ToggleableState) == ToggleableState.On

    @Test
    fun aServersLibrariesAreSwitchedOutOfTheLibraryAndStayOnItsPage() {
        val (world, platform) = world()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            signIn("secret")
            await("the server's films") { world.library.movies().any { it.item.title == "Paddington" } }

            // The same film on the server and in the folder is one film, with a version on each.
            assertEquals(1, world.library.movies().count { it.item.title == "Heat" })
            assertEquals(3, world.library.versions(world.movie("Heat").item.id).size)

            runOnIdle { app.go(Destination.Sources) }
            awaitText("Living Room")
            assertEquals(Destination.Sources, app.navigator.highlighted, "Sources is a destination, and says so")
            onNodeWithText("Living Room").performClick()
            awaitText("In your library")
            await("its libraries") { onAllNodes(switchOf("Kids")).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(isOn(SERVER_SWITCH) && isOn("Films") && isOn("Kids"))
            save("library-switches")
            onNode(switchOf("Kids")).performClick()
            await("Paddington to leave the unified library") { world.library.movies().none { it.item.title == "Paddington" } }
            await("Kids off") { !isOn("Kids") }
            assertTrue(world.library.movies().any { it.item.title == "Ronin" }, "the rest of the server stays")
            assertEquals(2, world.library.sources().size, "the connection stays")
            assertFalse("lib-k" in world.library.sources().single { it.type == "home" }.config, "inclusion is not the connection's")

            // The server off keeps the Kids switch as it was, and on again restores it.
            onNode(switchOf(SERVER_SWITCH)).performClick()
            await("Ronin to leave") { world.library.movies().none { it.item.title == "Ronin" } }
            await("said on the card") { shows("Not in your library") }
            assertFalse(isOn("Kids"), "Kids keeps its own switch")
            assertTrue(isOn("Films"), "and so does Films")
            save("library-switches-source-off")
            onNode(switchOf(SERVER_SWITCH)).performClick()
            await("Ronin again") { world.library.movies().any { it.item.title == "Ronin" } }
            assertTrue(world.library.movies().none { it.item.title == "Paddington" }, "Kids is still out")

            // Kids is still there to open, played from the server's copy.
            onNode(hasContentDescription("Open Kids")).performClick()
            await("the Kids page") { app.navigator.current is Destination.SourceLibrary }
            awaitText("Paddington")
            assertTrue(shows("Not in your library"))
            runOnIdle { app.dispatch(SemanticAction.BACK) }
            assertEquals(Destination.Sources, app.navigator.current)
            onNode(switchOf("Kids")).performClick()
            await("Paddington again") { world.library.movies().any { it.item.title == "Paddington" } }
        }
    }

    @Test
    fun aServerThatIsAwayKeepsItsLibrariesAndItsSwitches() {
        val (world, platform) = world()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            signIn("secret")
            await("connected") { world.library.movies().any { it.item.title == "Paddington" } }
            HomeNetwork.serverUp = false
            runOnIdle { app.checkSource(world.library.sources().single { it.type == "home" }.id) }
            // Once may be a network that is not up yet; asked again and still silent, it is away (PERF-05).
            await("one miss") { world.library.sources().single { it.type == "home" }.availability == Availability.UNKNOWN }
            world.clock += 3_000
            runOnIdle { app.refresh() }
            await("away") { world.library.sources().single { it.type == "home" }.availability == Availability.UNAVAILABLE }
            runOnIdle { app.go(Destination.Sources) }
            awaitText("Living Room")
            onNodeWithText("Living Room").performClick()
            await("said") { shows("Can't be reached") }
            await("its libraries, as last read") { onAllNodes(switchOf("Kids")).fetchSemanticsNodes().isNotEmpty() }
            onNode(switchOf("Kids")).performClick()
            await("Paddington to leave, with the server away") { world.library.movies().none { it.item.title == "Paddington" } }
            assertTrue(world.library.sources().single { it.type == "home" }.included, "a server that is away stays in the library")
        }
    }

    @Test
    fun theRemoteSwitchesLibrariesToo() {
        val (world, _) = world()
        val tv = FakePlatform(television = true, connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server, HomeNetwork.share)))
        television(world, tv) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            signIn("secret", byPointer = false)
            await("connected") { world.library.movies().any { it.item.title == "Paddington" } }
            runOnIdle { app.go(Destination.Sources) }
            await("focus on Add media") { focusedIs("Add media") }
            repeat(4) { if (!focusedIs("Living Room")) remote(app, Key.ARROW_DOWN) }
            await("focus on the server") { focusedIs("Living Room") }
            remote(app, Key.DPAD_CENTER)
            remote(app, Key.ARROW_DOWN)
            await("focus on its switch") { focusedIs("In your library") }
            remote(app, Key.ARROW_DOWN, times = 2)
            await("focus on Kids") { focusedIs("Kids") }
            save("tv-library-switches")
            remote(app, Key.DPAD_CENTER)
            await("Paddington to leave") { world.library.movies().none { it.item.title == "Paddington" } }
            assertEquals(Destination.Sources, app.navigator.current, "a switch is not a page: the viewer stays where they are")
            assertTrue(focusedIs("Kids"))
        }
    }

    private fun DesktopComposeUiTest.focusedIs(text: String) = onAllNodes(isFocused() and hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() ||
        onAllNodes(isFocused()).fetchSemanticsNodes().any { node -> node.config.toString().contains(text) }

    private fun DesktopComposeUiTest.removeTheServer() {
        // The page remembers which row was open, also for a server that was removed and added again.
        if (!shows("Sign in again")) onNodeWithText("Living Room").performClick()
        awaitText("Sign in again")
        onNodeWithText("Remove").performClick()
        awaitText("Remove Living Room?")
        assertTrue(shows("signs this device out of the server"), "the question says the server is signed out of")
        assertTrue(shows("What you have watched is remembered"))
        onNodeWithText("Remove").performClick()
    }

    @Test
    fun removingAServerSignsOutOfItAndAddingItAgainSignsInAfresh() {
        val (world, platform) = world()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            signIn("secret")
            await("the server's films") { world.library.movies().any { it.item.title == "Ronin" } }
            val heat = world.library.movies().single { it.item.title == "Heat" }.item.id
            runOnIdle { app.setWatched(heat, true) }
            await("Heat to be watched") { world.library.watchState(heat)?.completed == true }
            val token = world.library.sources().single { it.type == "home" }.config.lines().last().substringAfter('=')

            onNode(destination("Sources")).performClick()
            awaitText("Living Room")
            removeTheServer()
            await("the server to leave the list") { !shows("Living Room") }
            await("the server to be signed out of") { HomeNetwork.signedOut.isNotEmpty() }
            assertEquals(listOf(token), HomeNetwork.signedOut.toList(), "its own session, and only that")
            assertTrue(world.library.sources().none { it.type == "home" })
            assertFalse(world.library.movies().any { it.item.title == "Ronin" }, "its films leave the library")
            assertEquals(true, world.library.watchState(heat)?.completed, "what was watched is remembered")
            assertTrue(world.library.sources().any { it.id == world.source.descriptor.id }, "the folder stays")

            // Adding it again is a new sign-in, which the old session has no part in.
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            signIn("secret")
            await("the server's films again") { world.library.movies().any { it.item.title == "Ronin" } }
            val fresh = world.library.sources().single { it.type == "home" }.config.lines().last().substringAfter('=')
            assertTrue(fresh != token)
            assertEquals(listOf(token), HomeNetwork.signedOut.toList())
        }
    }

    @Test
    fun aServerThatIsAwayOrStopsAnsweringIsRemovedAtOnce() {
        val (world, platform) = world()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            signIn("secret")
            // B-074: this wait has timed out on hosted CI (Linux, 2026-11-24) and nowhere else (8 runs on Windows, loaded and
            // pinned to one or two cores, the films in under 2 s). What the app was doing is said if it does again.
            await("the server's films", { "at ${app.navigator.current}, pipeline ${world.pipeline.activity.value}, sources ${world.library.sources().map { it.displayName + "/" + it.availability }}, films ${world.library.movies().size}, notice ${app.notice}, reports ${platform.causes}" }) {
                world.library.movies().any { it.item.title == "Ronin" }
            }

            // Away: the removal does not depend on it.
            HomeNetwork.serverUp = false
            val refreshing = runOnIdle { app.refresh() }
            // Once may be a network that is not up yet; asked again and still silent, it is away (PERF-05).
            await("one miss") { world.library.sources().single { it.type == "home" }.availability == Availability.UNKNOWN }
            world.clock += 3_000
            runOnIdle { app.refresh() }
            onNode(destination("Sources")).performClick()
            await("the server to be seen as away") { shows("Can't be reached") && refreshing.isCompleted }
            removeTheServer()
            await("the server to leave the list") { !shows("Living Room") }
            assertTrue(world.library.sources().none { it.type == "home" })
            assertTrue(HomeNetwork.signedOut.isEmpty(), "nothing was confirmed")
            assertFalse(platform.reports.any { "couldn" in it }, "removing is not reported as failing")

            // Back, then silent in the middle of signing out: the list does not wait for it.
            HomeNetwork.serverUp = true
            HomeNetwork.signOutHangs = true
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            signIn("secret")
            await("the server's films again", { "at ${app.navigator.current}, sources ${world.library.sources().map { it.displayName + "/" + it.availability }}, notice ${app.notice}, reports ${platform.causes}" }) { world.library.movies().any { it.item.title == "Ronin" } }
            await("the list", { "at ${app.navigator.current}, sources ${world.library.sources().map { it.displayName }}" }) { shows("Living Room") }
            removeTheServer()
            await("the server to leave the list") { !shows("Living Room") }
            assertTrue(world.library.sources().none { it.type == "home" })
        }
    }
}
