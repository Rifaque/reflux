@file:OptIn(ExperimentalTestApi::class)

package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import dev.reflux.core.input.Key
import dev.reflux.core.net.LocalNetworkAccess.State
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.library.SourceConnections
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** SRC-10 and B-290: Android 17 keeps Reflux from the home network until it is allowed. */
class HomeNetworkUiTest {
    private val words = "Allow Reflux to reach your home network"

    private fun world(connected: Boolean, television: Boolean = false): Pair<TestWorld, FakePlatform> {
        HomeNetwork.serverUp = true
        val world = populated()
        world.factories["home"] = { record -> HomeNetwork.recreate(record.config) }
        val connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server, HomeNetwork.share))
        if (connected) runBlocking { connections.connecting(ConnectionKind.SERVER, ConnectionRequest("http://home.local:8096", "alex", "secret")) }
        return world to FakePlatform(connections = connections, television = television)
    }

    private fun DesktopComposeUiTest.shows(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()

    private fun DesktopComposeUiTest.on(words: String) = onAllNodes(isFocused() and hasText(words, substring = true)).fetchSemanticsNodes().isNotEmpty()

    private fun DesktopComposeUiTest.signIn(address: String) {
        onNodeWithContentDescription("Server address").performTextReplacement(address)
        onNodeWithContentDescription("User name").performTextReplacement("alex")
        onNodeWithContentDescription("Password").performTextReplacement("secret")
        onNodeWithText("Connect").performClick()
    }

    @Test
    fun anUpdatedInstallationWithAServerAtHomeIsAskedOnHomeAndTheServerIsReadOnceAllowed() {
        val (world, platform) = world(connected = true)
        val permission = FakeHomeNetwork(State.ASKABLE, State.GRANTED).also { platform.homeNetwork = it }
        screen(world, platform, 412, 915) { _ ->
            await("why") { shows(words) }
            assertEquals(0, permission.asked, "the system asks only after Allow")
            save("home-network-home")
            onNodeWithText("Allow").performClick()
            await("the answer") { permission.asked == 1 && !shows(words) }
        }
    }

    @Test
    fun aRefusalForGoodLeadsToTheSettingsAndIsPutAwayOnHomeButNotInSources() {
        val (world, platform) = world(connected = true)
        val permission = FakeHomeNetwork(State.BLOCKED).also { platform.homeNetwork = it }
        screen(world, platform) { app ->
            await("why") { shows(words) }
            onNodeWithText("Open Android's settings").performClick()
            await("the settings") { permission.settingsOpened == 1 }
            onNodeWithText("Not now").performClick()
            await("it gone") { !shows(words) }
            runOnIdle { app.navigator.open(Destination.Sources) }
            await("it in Sources") { shows(words) }
            assertFalse(shows("Not now"))
            // Allowed in the settings, it goes by itself.
            runOnIdle { permission.state = State.GRANTED }
            await("it gone") { !shows(words) }
        }
    }

    @Test
    fun aTelevisionsRemoteReachesTheQuestion() {
        val (world, platform) = world(connected = true, television = true)
        val permission = FakeHomeNetwork(State.ASKABLE, State.GRANTED).also { platform.homeNetwork = it }
        television(world, platform) { app ->
            await("why") { shows(words) }
            await("the page's own start") { on("Play") }
            remote(app, Key.ARROW_DOWN)
            await("Allow, one step below", { runCatching { onNode(isFocused()).fetchSemanticsNode().let { "${it.boundsInRoot} ${it.config}" } }.getOrNull() }) { on("Allow") }
            save("home-network-tv")
            remote(app, Key.DPAD_CENTER)
            await("the answer") { permission.asked == 1 }
        }
    }

    @Test
    fun nothingIsSaidWithoutASourceAtHomeOrWithoutThePermission() {
        val (world, platform) = world(connected = false)
        platform.homeNetwork = FakeHomeNetwork(State.ASKABLE)
        screen(world, platform) { _ ->
            awaitText("Recently Added")
            waitForIdle()
            assertFalse(shows(words))
        }
        val (other, desktop) = world(connected = true)
        screen(other, desktop) { _ ->
            awaitText("Recently Added")
            waitForIdle()
            assertFalse(shows(words))
        }
    }

    @Test
    fun connectingAHomeServerSaysWhyThenAsksThenConnects() {
        val (world, platform) = world(connected = false)
        val permission = FakeHomeNetwork(State.ASKABLE, State.GRANTED).also { platform.homeNetwork = it }
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            await("why, before anything is asked") { shows("Android needs your permission") }
            assertEquals(0, permission.asked)
            save("home-network-connect")
            signIn("http://home.local:8096")
            await("the server") { world.library.sources().any { it.type == "home" } }
            assertEquals(1, permission.asked)
        }
    }

    @Test
    fun refusedTheAddressIsStillTriedAndTheRefusalIsSaidWhereItDoesNotAnswer() {
        val (world, platform) = world(connected = false)
        val permission = FakeHomeNetwork(State.ASKABLE, State.BLOCKED).also { platform.homeNetwork = it }
        screen(world, platform) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            awaitText("Connect to Jellyfin")
            HomeNetwork.serverUp = false
            signIn("http://home.local:8096")
            await("the reason") { shows("Nothing answered at that address.") && shows("access to the local network is turned off") }
            onNodeWithText("Open Android's settings").performClick()
            await("the settings") { permission.settingsOpened == 1 }
            // An address elsewhere is not the home network's, and nothing of it is said or asked.
            signIn("https://media.example.org")
            await("the plain reason") { shows("Nothing answered at that address.") && !shows("local network is turned off") }
            assertEquals(1, permission.asked)
            // Through a VPN a home address answers though the system keeps Reflux from the home network.
            HomeNetwork.serverUp = true
            signIn("http://home.local:8096")
            await("the server") { world.library.sources().any { it.type == "home" } }
        }
    }
}
