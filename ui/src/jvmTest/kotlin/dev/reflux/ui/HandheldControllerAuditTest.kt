package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.library.DownloadReceiver
import dev.reflux.library.DownloadTransport
import dev.reflux.library.FileDownloadStore
import dev.reflux.library.Offline
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.ui.state.AppState
import kotlinx.coroutines.Dispatchers
import java.nio.file.Files
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * RC 1 Part 2, I1 and I2: a controller on a phone (412 × 915, its bottom bar) and on a tablet (1180 × 820, its rail),
 * screen by screen. On each screen a D-pad press gives something focus; through a walk of the D-pad every focused control
 * is wholly on screen (the window, with the focus lift's few pixels allowed), and the walk reaches more than one control
 * where the screen has more than one; B from a page stacked on another comes back with something focused. The rings
 * themselves (whole, covering no neighbour) are CollisionAuditDevicesTest's; this is reach, visibility and the way back.
 * The platform is a handheld Android's as far as input goes: loudness is the device's own, so in the player down opens
 * its lists (INPUT_MODEL.md, "Playback"); B from the player leaves it playing in the mini-player and RT closes that
 * (B-052); copies are kept, so Downloads is a destination.
 */
@OptIn(ExperimentalTestApi::class)
class HandheldControllerAuditTest {
    private class Form(val name: String, val width: Int, val height: Int)

    private val phone = Form("phone", 412, 915)
    private val tablet = Form("tablet", 1180, 820)

    private val walk = List(5) { GamepadButton.DPAD_DOWN } + List(3) { GamepadButton.DPAD_RIGHT } + List(2) { GamepadButton.DPAD_DOWN } +
        List(3) { GamepadButton.DPAD_LEFT } + List(6) { GamepadButton.DPAD_UP }

    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
        mainClock.advanceTimeBy(700)
        waitForIdle()
    }

    /** What has focus, laid out whether or not a parent clips it; with what it says, for the report. */
    private fun DesktopComposeUiTest.focused(): Pair<Rect, String>? {
        val nodes = onAllNodes(isFocused()).fetchSemanticsNodes()
        val node = nodes.singleOrNull() ?: return null
        val rect = Rect(node.positionInRoot, Size(node.size.width.toFloat(), node.size.height.toFloat()))
        val words = (node.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }
            ?: node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()
            ?: node.config.getOrNull(SemanticsProperties.TestTag)).orEmpty()
        return rect to words
    }

    private fun onScreen(rect: Rect, form: Form, slack: Float = 6f) =
        rect.left >= -slack && rect.top >= -slack && rect.right <= form.width + slack && rect.bottom <= form.height + slack

    private class Page(val name: String, val open: AppState.() -> Unit, val ready: DesktopComposeUiTest.(AppState) -> Boolean, val back: Boolean = false)

    private fun pages(app: AppState): List<Page> {
        val film = app.library.movies().first { it.item.title == "Heat" }.item.id
        val show = app.library.shows().first { it.item.title == "Breaking Bad" }.item.id
        return listOf(
            Page("Home", { go(Destination.Home) }, { saysAnywhere("Recently Added") }),
            Page("Movies", { go(Destination.Movies) }, { onAllNodesWithText(" titles", substring = true).fetchSemanticsNodes().isNotEmpty() && !saysAnywhere("Recently Added") }),
            Page("Shows", { go(Destination.Shows) }, { saysAnywhere("Breaking Bad") && !saysAnywhere("Recently Added") }),
            Page("Search", { go(Destination.Search); searchQuery = "the" }, { saysAnywhere("The Matrix") }),
            Page("Downloads", { go(Destination.Downloads) }, { it.navigator.current == Destination.Downloads }),
            Page("Sources", { go(Destination.Sources) }, { saysAnywhere("Add media") }),
            Page("Profile", { go(Destination.Profiles) }, { saysAnywhere("Add a profile") }),
            Page("Settings", { go(Destination.Settings) }, { saysAnywhere("Appearance") }),
            Page("Details: film", { go(Destination.Home); navigator.open(Destination.Details(film)) }, { saysAnywhere("Mark as watched") }, back = true),
            Page("Details: show", { go(Destination.Home); navigator.open(Destination.Details(show)) }, { saysAnywhere("Season 1") }, back = true),
            Page("Quick View", { go(Destination.Home); openQuickView(film) }, {
                onAllNodes(SemanticsMatcher("Quick view") { it.config.getOrNull(SemanticsProperties.PaneTitle) == "Quick view" }).fetchSemanticsNodes().isNotEmpty()
            }, back = true),
            Page("Player", { go(Destination.Home); play(film) }, { saysAnywhere("Timeline") }, back = true),
        )
    }

    private fun handheld(world: TestWorld): FakePlatform {
        val directory = Files.createTempDirectory("reflux-ui-handheld").toFile().also { it.deleteOnExit() }
        val nothing = object : DownloadTransport {
            override suspend fun fetch(target: PlaybackTarget, offset: Long, receiver: DownloadReceiver) = Unit
        }
        val offline = Offline(world.library, RoomyStore(FileDownloadStore(directory)), nothing, world.registry::resolve, { testDevice }, listOf("en"), world.registry::register, Dispatchers.Default)
        return FakePlatform(systemVolume = true, docksVideo = true, offline = offline)
    }

    private fun audit(form: Form, names: Set<String>) {
        val problems = mutableListOf<String>()
        val walked = mutableListOf<String>()
        val world = populated()
        screen(world, handheld(world), width = form.width, height = form.height) { app ->
            awaitText("Recently Added")
            for (page in pages(app).filter { it.name in names }) {
                runOnIdle { page.open(app) }
                await("${form.name}: ${page.name}") { page.ready(this, app) }
                mainClock.advanceTimeBy(600)
                waitForIdle()
                press(app, if (page.name == "Player") GamepadButton.FACE_NORTH else GamepadButton.DPAD_DOWN)
                if (page.name == "Player") {
                    // The player is worked by its keys, not by toolkit focus (INPUT_MODEL.md, "Desktop"): its lists move a
                    // highlight of their own. Y opens them; the walk moves through lines and lists.
                    await("${form.name}: the player's lists from Y") { app.playback?.menu != null }
                    val seen = linkedSetOf<String>()
                    for (button in walk) {
                        press(app, button)
                        val session = app.watching
                        if (session?.menu == null) { problems += "${form.name} Player: the lists closed after $button"; break }
                        seen += "${session.menu}:${session.highlighted}"
                    }
                    walked += "Player: ${seen.size} lines across ${seen.map { it.substringBefore(':') }.toSet().size} lists"
                    if (seen.size < 2) problems += "${form.name} Player: the D-pad reached only one line in the lists"
                    press(app, GamepadButton.FACE_EAST)
                    await("the lists closed") { app.watching?.menu == null }
                    press(app, GamepadButton.FACE_EAST)
                    await("the mini-player") { app.playback != null && app.watching == null }
                    press(app, GamepadButton.TRIGGER_RIGHT)
                    await("${form.name}: back from the player") { app.playback == null && app.navigator.current == Destination.Home }
                    press(app, GamepadButton.DPAD_DOWN)
                    if (focused() == null) problems += "${form.name} Player: nothing has focus after leaving it and a D-pad press"
                    continue
                }
                val first = focused()
                if (first == null) { problems += "${form.name} ${page.name}: nothing has focus after a D-pad press"; continue }
                val reached = linkedSetOf(first.second + first.first.topLeft)
                for ((step, button) in walk.withIndex()) {
                    press(app, button)
                    val now = focused()
                    if (now == null) { problems += "${form.name} ${page.name}: focus lost after $button (step ${step + 1})"; break }
                    if (!onScreen(now.first, form)) problems += "${form.name} ${page.name}: '${now.second}' focused off screen at ${now.first} after $button (step ${step + 1})"
                    reached += now.second + now.first.topLeft
                }
                walked += "${page.name}: ${reached.size} controls"
                if (reached.size < 2) problems += "${form.name} ${page.name}: the D-pad reached only one control"
                if (page.back) {
                    press(app, GamepadButton.FACE_EAST)
                    await("${form.name}: back from ${page.name}") { app.navigator.current == Destination.Home && app.playback == null && app.quickView == null }
                    press(app, GamepadButton.DPAD_DOWN)
                    if (focused() == null) problems += "${form.name} ${page.name}: nothing has focus after B and a D-pad press"
                }
            }
        }
        println("HANDHELD-CONTROLLER ${form.name}: $walked")
        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
    }

    // Two screens a test: a walk is a few hundred frames, and a test body has five minutes in the harness
    // (kotlinx.coroutines.test.default_timeout), which hosted Linux, about three times slower, must also meet.
    @Test fun aPhoneByControllerHomeAndMovies() = audit(phone, setOf("Home", "Movies"))

    @Test fun aPhoneByControllerShowsAndSearch() = audit(phone, setOf("Shows", "Search"))

    @Test fun aPhoneByControllerDownloadsAndSources() = audit(phone, setOf("Downloads", "Sources"))

    @Test fun aPhoneByControllerProfileAndSettings() = audit(phone, setOf("Profile", "Settings"))

    @Test fun aPhoneByControllerDetailsAndBack() = audit(phone, setOf("Details: film", "Details: show"))

    @Test fun aPhoneByControllerQuickViewThePlayerAndBack() = audit(phone, setOf("Quick View", "Player"))

    @Test fun aTabletByControllerHomeAndMovies() = audit(tablet, setOf("Home", "Movies"))

    @Test fun aTabletByControllerShowsAndSearch() = audit(tablet, setOf("Shows", "Search"))

    @Test fun aTabletByControllerDownloadsAndSources() = audit(tablet, setOf("Downloads", "Sources"))

    @Test fun aTabletByControllerProfileAndSettings() = audit(tablet, setOf("Profile", "Settings"))

    @Test fun aTabletByControllerDetailsAndBack() = audit(tablet, setOf("Details: film", "Details: show"))

    @Test fun aTabletByControllerQuickViewThePlayerAndBack() = audit(tablet, setOf("Quick View", "Player"))
}
