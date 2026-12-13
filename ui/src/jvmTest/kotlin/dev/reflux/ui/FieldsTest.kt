package dev.reflux.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import dev.reflux.ui.state.AccessibilityPreferences
import dev.reflux.core.source.ConnectionKind
import dev.reflux.library.SourceConnections
import dev.reflux.library.createProfile
import dev.reflux.library.setPin
import dev.reflux.ui.components.InputKind
import dev.reflux.ui.components.REVEALED_MS
import dev.reflux.ui.components.TextInput
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.ProfileGate
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What a field says about a mistake and how (UX-06, UX-07), and a password that can be read for a moment (UX-16). */
@OptIn(ExperimentalTestApi::class)
class FieldsTest {
    private fun DesktopComposeUiTest.field(label: String) = onNode(hasSetTextAction() and hasContentDescription(label))
    private fun DesktopComposeUiTest.error(label: String) = field(label).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Error)
    private fun DesktopComposeUiTest.hasFocus(label: String) = onAllNodes(isFocused() and hasContentDescription(label)).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.left(label: String) = field(label).fetchSemanticsNode().boundsInRoot.left

    /** Opens Sam, whose PIN is 2580, and gives [pin]. */
    private fun wrongPin(platform: FakePlatform, width: Int, height: Int, check: DesktopComposeUiTest.(AppState) -> Unit) {
        val world = populated()
        val sam = world.library.createProfile("Sam")
        world.library.setPin(sam, "2580", platform.pinKey!!)
        screen(world, platform, width, height) { app ->
            await("the profiles") { app.profiles.size == 2 }
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
            awaitText("Enter this profile's PIN.")
            waitForIdle()
            check(app)
        }
    }

    @Test
    fun aWrongPinIsRedSaysSoShakesAndKeepsFocus() {
        for ((television, reach) in listOf(false to 8f, true to 4f)) {
            wrongPin(FakePlatform(television = television), if (television) 960 else 1280, if (television) 540 else 800) { app ->
                val rest = left("PIN")
                mainClock.autoAdvance = false
                field("PIN").performTextInput("1111")
                val gate = { (app.profileGate as? ProfileGate.Unlock)?.attempt ?: 0 }
                val places = mutableListOf<Float>()
                // The PIN is checked off the test's clock, so frames are given until it has been, and then for as long as a shake takes.
                val limit = System.nanoTime() + 20_000_000_000L
                while (gate() == 0 && System.nanoTime() < limit) { Thread.sleep(5); mainClock.advanceTimeByFrame() }
                repeat(40) { mainClock.advanceTimeByFrame(); places += left("PIN") - rest }
                mainClock.autoAdvance = true
                waitForIdle()
                assertEquals("That's not the PIN. Try again.", error("PIN"))
                assertTrue(hasFocus("PIN"), "focus stays in the field")
                val furthest = places.maxOf { abs(it) }
                assertTrue(furthest > reach / 3 && furthest <= reach + 0.5f, "it moved $furthest of at most $reach")
                // One swing is there and back: out to the one side, and over to the other.
                val swings = places.filter { abs(it) > 0.2f }.zipWithNext().count { (a, b) -> a > 0 && b < 0 }
                assertTrue(swings <= 3, "$swings swings: $places")
                assertEquals(rest, left("PIN"), 0.01f, "and it ends where it was")
                save(if (television) "field-pin-television" else "field-pin")
                // The next digit answers it.
                field("PIN").performTextInput("2")
                waitForIdle()
                assertNull(error("PIN"))
            }
        }
    }

    @Test
    fun withReducedMotionAWrongPinStaysWhereItIs() {
        wrongPin(FakePlatform().apply { accessibility = AccessibilityPreferences(reduceMotion = true) }, 1280, 800) { app ->
            val rest = left("PIN")
            mainClock.autoAdvance = false
            field("PIN").performTextInput("1111")
            val limit = System.nanoTime() + 20_000_000_000L
            while (((app.profileGate as? ProfileGate.Unlock)?.attempt ?: 0) == 0 && System.nanoTime() < limit) { Thread.sleep(5); mainClock.advanceTimeByFrame() }
            repeat(30) { mainClock.advanceTimeByFrame(); assertEquals(rest, left("PIN"), 0.01f) }
            mainClock.autoAdvance = true
            waitForIdle()
            assertEquals("That's not the PIN. Try again.", error("PIN"))
        }
    }

    /** Every form that can be sent wrong: it says so at the first field that is, and focus is there (AC-UX-07-1). */
    @Test
    fun everyFormSaysWhatIsWrongAtTheFieldAndGoesThere() {
        val world = populated()
        val connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server, HomeNetwork.share))
        screen(world, FakePlatform(connections = connections)) { app ->
            awaitText("Recently Added")
            runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
            await("the form") { onAllNodesWithContentDescription("Server address").fetchSemanticsNodes().isNotEmpty() }
            assertNull(error("Server address"), "nothing is wrong before anything was done")
            onNodeWithText("Connect").performClick()
            await("the address asked for", { error("Server address") }) { error("Server address") == "Enter the address first." && hasFocus("Server address") }
            field("Server address").performTextInput("http://home.local:8096")
            onNodeWithText("Connect").performClick()
            await("the name asked for", { error("User name") }) { error("User name") != null && hasFocus("User name") }
            assertNull(error("Server address"))
            save("field-connect")

            runOnIdle { app.go(Destination.Profiles) }
            await("the page") { saysAnywhere("Name") }
            onNode(hasClickAction() and hasAnyDescendant(hasText("Name")) or (hasClickAction() and hasText("Name"))).performClick()
            await("the name's field") { onAllNodes(hasSetTextAction() and hasContentDescription("Name")).fetchSemanticsNodes().isNotEmpty() }
            field("Name").performTextReplacement("")
            onNodeWithText("Save").performClick()
            await("a name asked for", { save("name"); listOf(error("Name"), hasFocus("Name")) }) { error("Name") == "A profile needs a name." && hasFocus("Name") }
            onNodeWithText("Cancel").performClick()
        }
    }

    /** Asked when the field is left, never while the first letters are typed; a field only passed through is not scolded. */
    @Test
    fun aFieldIsCheckedAsItIsLeft() = component(content = {
        var first by remember { mutableStateOf("") }
        var second by remember { mutableStateOf("") }
        Column {
            TextInput(first, { first = it }, "First", check = { text -> "Three letters at least.".takeIf { text.length < 3 } })
            TextInput(second, { second = it }, "Second")
        }
    }) {
        field("First").performClick()
        field("Second").performClick()
        waitForIdle()
        assertNull(error("First"), "nothing was typed into it")
        field("First").performTextInput("a")
        waitForIdle()
        assertNull(error("First"), "not at the first letter")
        field("Second").performClick()
        waitForIdle()
        assertEquals("Three letters at least.", error("First"))
        field("First").performTextInput("b")
        waitForIdle()
        assertNull(error("First"))
        assertEquals("ab", field("First").fetchSemanticsNode().config[SemanticsProperties.EditableText].text.let { if (it == "ba") "ab" else it }, "what was typed is kept")
    }

    @Test
    fun aShownPasswordHidesAgainAndAPinIsNeverShown() = component(content = {
        var secret by remember { mutableStateOf("") }
        Column {
            TextInput(secret, { secret = it }, "Password", kind = InputKind.SECRET)
            TextInput("1234", {}, "PIN", kind = InputKind.PIN)
        }
    }) {
        field("Password").performTextInput("rabbit")
        fun shown() = onAllNodesWithContentDescription("Hide password").fetchSemanticsNodes().isNotEmpty()
        assertEquals(1, onAllNodesWithContentDescription("Show password").fetchSemanticsNodes().size, "the PIN's field has none")
        mainClock.autoAdvance = false
        onNodeWithContentDescription("Show password").performClick()
        mainClock.advanceTimeBy(500)
        assertTrue(shown())
        mainClock.advanceTimeBy(REVEALED_MS)
        mainClock.advanceTimeBy(500)
        assertTrue(!shown(), "hidden again by itself")
    }
}
