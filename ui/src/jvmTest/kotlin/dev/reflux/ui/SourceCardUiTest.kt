package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import dev.reflux.core.input.Key
import dev.reflux.core.source.AddedAddress
import dev.reflux.core.source.AddressProblem
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.library.SourceConnections
import dev.reflux.ui.screens.DETAILS_SHEET
import dev.reflux.ui.screens.SOURCE_ADDRESSES
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A source's card: lit as one, its actions, being asked before it goes, and where it is reached. */
@OptIn(ExperimentalTestApi::class)
class SourceCardUiTest {
    private val second = "https://media.example.com/jellyfin"

    /** The folder every test world has, and the server, reached at one address or [addresses] more. */
    private fun world(addresses: Int = 0): Triple<TestWorld, SourceConnections, dev.reflux.core.model.SourceId> {
        HomeNetwork.serverUp = true
        HomeNetwork.signOutHangs = false
        HomeNetwork.addressProblem = null
        HomeNetwork.signedOut.clear()
        val world = populated()
        world.factories["home"] = { record -> HomeNetwork.recreate(record.config) }
        val connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server, HomeNetwork.share))
        val id = runBlocking {
            val id = (connections.connect(ConnectionKind.SERVER, ConnectionRequest("http://home.local:8096", "alex", "secret")) as dev.reflux.library.ConnectResult.Connected).sourceId
            world.library.scan(world.registry.resolve(id)!!)
            listOf(second, "http://100.101.102.103:8096").take(addresses).forEach { assertEquals(null, connections.addAddress(id, it)) }
            id
        }
        return Triple(world, connections, id)
    }

    private fun platform(connections: SourceConnections, television: Boolean = false) =
        FakePlatform(television = television, connections = connections).also { it.remove = { id -> connections.remove(id) } }

    private fun DesktopComposeUiTest.there(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.focusedOn(text: String) =
        onAllNodes(isFocused() and (hasText(text, substring = true) or hasContentDescription(text, substring = true))).fetchSemanticsNodes().isNotEmpty()

    private fun DesktopComposeUiTest.openCard(app: AppState, name: String = "Living Room") {
        runOnIdle { app.navigator.open(Destination.Sources) }
        awaitText(name)
        onNodeWithText(name).performClick()
        awaitText("Remove")
    }

    private fun DesktopComposeUiTest.pointAt(at: Offset) {
        onRoot().performMouseInput { moveTo(at) }
        waitForIdle()
    }

    @Test
    fun thePointerAnywhereOnTheHeadOfACardLightsAllOfIt() {
        val (world, connections) = world()
        screen(world, platform(connections)) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Sources) }
            awaitText("Living Room")
            await("the first checks") { app.checking.isEmpty() }
            mainClock.advanceTimeBy(1_000)
            val name = onNodeWithText("Living Room").fetchSemanticsNode().boundsInRoot
            val switch = onNodeWithContentDescription("In your library, Living Room").fetchSemanticsNode().boundsInRoot
            val refresh = onNodeWithContentDescription("Refresh Living Room").fetchSemanticsNode().boundsInRoot
            // Plain parts of the card: after the name, between the two controls, and beyond the last.
            val spots = listOf(Offset(name.right - 60f, name.center.y), Offset((switch.right + refresh.left) / 2, refresh.center.y), Offset(refresh.right + 6f, refresh.center.y))
            fun light(): List<Float> = onRoot().captureToImage().toPixelMap().let { map -> spots.map { map[it.x.toInt(), it.y.toInt()].red } }
            pointAt(Offset(4f, 4f))
            val rest = light()
            for (where in listOf("the name" to name.center, "the switch" to switch.center, "Refresh" to refresh.center)) {
                pointAt(where.second)
                val lit = light()
                assertTrue(lit.zip(rest).all { (now, before) -> now > before + 0.02f }, "the pointer on ${where.first} lights the whole head: $rest, then $lit")
                if (where.first == "Refresh") save("source-card-pointed")
            }
            pointAt(Offset(4f, 4f))
            assertEquals(rest, light(), "and nothing stays lit")
            // Each still does only its own.
            onNodeWithContentDescription("In your library, Living Room").performClick()
            await("out of the library") { world.library.sources().single { it.type == "home" }.included.not() }
            assertFalse(there("Sign in again"), "the switch does not open the card")
        }
    }

    @Test
    fun removingAsksInFrontOfThePageAndTakesOnlyTheOneItNames() {
        val (world, connections, id) = world()
        screen(world, platform(connections)) { app ->
            awaitText("Recently Added")
            openCard(app)
            onNodeWithText("Remove").performClick()
            awaitText("Remove Living Room?")
            save("source-remove-desktop")
            val asked = onNodeWithTag(DETAILS_SHEET).fetchSemanticsNode().boundsInRoot
            assertEquals(720f, asked.center.x, 2f, "in the middle of the window")
            assertEquals(1, onAllNodesWithText("Remove").fetchSemanticsNodes().size, "what is behind the question is not offered to a screen reader")
            // Outside it is Keep.
            onRoot().performMouseInput { moveTo(Offset(20f, 880f)); press(); release() }
            await("the question to go") { !there("Remove Living Room?") }
            assertEquals(2, world.library.sources().size)
            // The other one, asked about and answered: that one goes, and no other.
            onNodeWithText("Media").performClick()
            await("the other card alone to be open") { onAllNodesWithText("Remove").fetchSemanticsNodes().size == 1 && !there("Signed in as alex") }
            onNodeWithText("Remove").performClick()
            awaitText("Remove Media?")
            onNodeWithText("Remove").performClick()
            await("it to go") { world.library.sources().map { it.id } == listOf(id) }
            assertTrue(HomeNetwork.signedOut.isEmpty())
        }
    }

    /** B-289, in the new question: a press too many keeps the source, and focus is back on what asked. */
    @Test
    fun withARemoteTheQuestionStartsOnKeepAndGivesFocusBack() {
        val (world, connections) = world()
        television(world, platform(connections, television = true)) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Sources) }
            await("focus on Add media") { focusedOn("Add media") }
            repeat(8) { if (!focusedOn("Living Room")) remote(app, Key.ARROW_DOWN) }
            remote(app, Key.DPAD_CENTER)
            awaitText("Sign in again")
            // Down through the card to its first action, then along: as a person does.
            fun on(words: String) = onAllNodes(isFocused() and hasText(words)).fetchSemanticsNodes().isNotEmpty()
            repeat(12) { if (!on("Open")) remote(app, Key.ARROW_DOWN) }
            assertTrue(on("Open"), "down from the switches is Open")
            // At the end of the line, or, with a font too wide for all of them, below Open.
            fun placed(words: String) = onNode(hasText(words) and androidx.compose.ui.test.hasClickAction()).fetchSemanticsNode().boundsInRoot
            if (placed("Remove").top >= placed("Open").bottom) remote(app, Key.ARROW_DOWN) else repeat(8) { if (!on("Remove")) remote(app, Key.ARROW_RIGHT) }
            assertTrue(on("Remove"), "Remove is reached")
            for (back in listOf(false, true, false)) {
                remote(app, Key.DPAD_CENTER)
                awaitText("Remove Living Room?")
                await("focus on Keep") { focusedOn("Keep") }
                if (!back) save("source-remove-tv")
                remote(app, if (back) Key.BACK else Key.DPAD_CENTER)
                await("the question to go") { !there("Remove Living Room?") }
                await("focus back on Remove") { on("Remove") }
            }
            assertEquals(Destination.Sources, app.navigator.current)
            assertEquals(2, world.library.sources().size, "nothing went")
            remote(app, Key.DPAD_CENTER)
            await("focus on Keep") { focusedOn("Keep") }
            remote(app, Key.ARROW_RIGHT)
            remote(app, Key.DPAD_CENTER)
            await("the server to go") { world.library.sources().none { it.type == "home" } }
            await("focus somewhere on the page") { onAllNodes(isFocused()).fetchSemanticsNodes().isNotEmpty() }
        }
    }

    @Test
    fun anotherAddressIsAddedWithoutAPassword() {
        val (world, connections, id) = world()
        val token = world.library.source(id)!!.config.lines().last()
        screen(world, platform(connections)) { app ->
            awaitText("Recently Added")
            openCard(app)
            onNodeWithContentDescription("Add another address for Living Room").performClick()
            awaitText("Add an address for Living Room")
            assertFalse(there("Password"), "no sign-in is asked for")
            save("source-address-form")
            onNodeWithText("Add").performClick()
            await("Enter") { there("Enter") }
            onNodeWithContentDescription("Server address", substring = true).performTextReplacement(second)
            onNodeWithText("Add").performClick()
            await("back on the sources") { app.navigator.current == Destination.Sources }
            assertEquals(listOf("http://home.local:8096", second), connections.addresses(id))
            assertEquals(token, world.library.source(id)!!.config.lines().last(), "signed in as before")
            await("both listed") { there(second) && there("In use") }
        }
    }

    @Test
    fun anAddressThatIsNotTheServerIsRefusedInWords() {
        val (world, connections, id) = world()
        screen(world, platform(connections)) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER, id, adding = true)) }
            awaitText("Add an address for Living Room")
            onNodeWithContentDescription("Server address", substring = true).performTextReplacement(second)
            fun refused(with: AddedAddress.Refused, says: String) {
                HomeNetwork.addressProblem = with
                onNodeWithText("Add").performClick()
                await(says) { there(says) }
                assertEquals(1, connections.addresses(id).size)
                assertFalse(there("Password"), "nobody is asked to sign in to what is not their server")
            }
            refused(AddedAddress.Refused(AddressProblem.ANOTHER_SERVER), "your sign-in wasn't sent there")
            refused(AddedAddress.Refused(AddressProblem.UNREACHABLE), "Nothing answered at that address from here")
            refused(AddedAddress.Refused(AddressProblem.LEADS_ELSEWHERE, leadsTo = "https://jf.example.com"), "only sends on to https://jf.example.com")
            save("source-address-leads-on")
            HomeNetwork.addressProblem = null
            onNodeWithText("Use https://jf.example.com").performClick()
            await("that one added") { connections.addresses(id) == listOf("http://home.local:8096", "https://jf.example.com") }
        }
    }

    @Test
    fun whereItCannotBeToldTheSignInIsAskedForAndAddsIt() {
        val (world, connections, id) = world()
        screen(world, platform(connections), width = 412, height = 915) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER, id, adding = true)) }
            awaitText("Add an address for Living Room")
            HomeNetwork.addressProblem = AddedAddress.Refused(AddressProblem.CANNOT_TELL)
            onNodeWithContentDescription("Server address", substring = true).performTextReplacement("http://home.local:9000")
            onNodeWithText("Add").performClick()
            await("why a sign-in is needed") { there("Quick Connect, which Reflux uses") }
            save("source-address-sign-in")
            // Another account or server signs in to a source of its own; this one is not to be replaced by it.
            onNodeWithContentDescription("Password", substring = true).performTextReplacement("secret")
            onNodeWithText("Sign in and add").performScrollTo().performClick()
            await("another server or another account") { there("another server or another account") }
            assertEquals(listOf("http://home.local:8096"), connections.addresses(id))
            assertEquals(2, world.library.sources().size)
        }
    }

    @Test
    fun takingAnAddressOutIsAskedAboutAndKeepsTheRest() {
        val (world, connections, id) = world(addresses = 2)
        screen(world, platform(connections)) { app ->
            awaitText("Recently Added")
            openCard(app)
            onNodeWithContentDescription("Remove the address $second").performClick()
            awaitText("Stop using this address?")
            onNodeWithText("Keep").performClick()
            await("the question to go") { !there("Stop using") }
            assertEquals(3, connections.addresses(id).size)
            onNodeWithContentDescription("Remove the address $second").performClick()
            awaitText("Stop using this address?")
            onNodeWithText("Remove").performClick()
            await("it to go") { connections.addresses(id) == listOf("http://home.local:8096", "http://100.101.102.103:8096") }
        }
    }

    @Test
    fun aCardIsReadableAtEverySizeAndItsAddressesAreCompact() {
        for (size in ReviewSize.entries) for (text in listOf(1f, 1.5f)) {
            val (world, connections) = world(addresses = 2)
            screen(world, platform(connections, size.television), size.width, size.height, density = size.density, fontScale = text) { app ->
                waitForIdle()
                runOnIdle { app.navigator.open(Destination.Sources) }
                awaitText("Living Room")
                onNodeWithText("Living Room").performScrollTo()
                if (size.television) { repeat(8) { if (!focusedOn("Living Room")) remote(app, Key.ARROW_DOWN) }; remote(app, Key.DPAD_CENTER) } else onNodeWithText("Living Room").performClick()
                awaitText("Sign in again")
                val block = onNodeWithTag(SOURCE_ADDRESSES)
                block.performScrollTo()
                val name = "${size.name.lowercase()}${if (text > 1f) "-text" else ""}"
                save("source-card-$name")
                val height = block.fetchSemanticsNode().size.height / size.density / text
                assertTrue(height < 230f, "three addresses, their heading and the way to add one take $height dp at $name")
                onNodeWithText("Remove").performScrollTo()
                save("source-card-actions-$name")
            }
        }
    }
}
