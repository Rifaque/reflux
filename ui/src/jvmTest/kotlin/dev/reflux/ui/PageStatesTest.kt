package dev.reflux.ui

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.model.MediaId
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.CoroutineContext
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Every page in its empty, loading and error states (UX-19): each is reached the way a person reaches it, drawn (`save`), says what
 * it is, and has its action where one exists, which takes focus where the page has nothing else to start from. Where a page has
 * no such state the table says why, so a missing one is a decision and not an oversight.
 *
 * Movies and Shows draw the shape of their posters only when the first read takes long (`LoadingPosters`); a quick read draws none
 * (`aQuickReadDrawsNoPlaceholders`).
 *
 * A source's page (reading, away, gone, signed out, empty) is in `LibraryPagesUiTest.everyStateOfASourcesPageHasItsWordsAndItsAction`,
 * and Downloads (loading, empty, unreadable) in `DownloadsUiTest`; both render and name their action.
 */
@OptIn(ExperimentalTestApi::class)
class PageStatesTest {
    private class PageState(
        val page: String, val state: String, val words: List<String>, val action: String?,
        /** The action is where focus starts: the page has no other control to start from. */
        val takesFocus: Boolean = action != null,
        val world: () -> TestWorld = { TestWorld(metadata = false) },
        val platform: () -> FakePlatform = { FakePlatform() },
        val background: CoroutineDispatcher = Dispatchers.Default,
        val reach: DesktopComposeUiTest.(AppState, TestWorld) -> Unit,
    )

    /** Every library read waits until [ms] after the first one began: a large library's first reads. */
    private class SlowFirstRead(private val ms: Long) : CoroutineDispatcher() {
        private val start = AtomicLong(0)
        override fun dispatch(context: CoroutineContext, block: Runnable) = Dispatchers.Default.dispatch(context, Runnable {
            start.compareAndSet(0, System.currentTimeMillis())
            val wait = start.get() + ms - System.currentTimeMillis()
            if (wait > 0) Thread.sleep(wait)
            block.run()
        })
    }

    private fun DesktopComposeUiTest.opens(app: AppState, where: Destination) = runOnIdle { app.navigator.open(where) }

    /** Every source is there and none can be reached, with nothing read from any before: Home has nothing to show, and says why. */
    private fun awayWorld(): TestWorld {
        HomeNetwork.serverUp = true
        val server = HomeServer("http://home.local")
        return TestWorld(metadata = false).also { world ->
            world.library.removeSource(world.source.descriptor.id)
            world.factories["home"] = { HomeNetwork.recreate(it.config) }
            world.library.addSource(server, "address=http://home.local\nuser=alex\ntoken=t0k1")
            world.registry.register(server)
            HomeNetwork.serverUp = false
            // Two misses, apart from each other (PERF-05).
            repeat(2) { runBlocking { world.library.scan(server) }; world.clock += 600_000 }
            HomeNetwork.serverUp = true
        }
    }

    private val table = listOf(
        PageState("Home", "empty: a first run", listOf("Point Reflux at your media"), "Choose a folder", world = { TestWorld(metadata = false).also { it.library.removeSource(it.source.descriptor.id) } }) { _, _ -> },
        PageState("Home", "empty: sources with nothing in them", listOf("Nothing to watch here yet"), "Add another folder", world = { TestWorld(metadata = false).also { runBlocking { it.pipeline.refresh() } } }) { _, _ -> },
        PageState("Home", "loading", listOf("Loading your library"), null, takesFocus = false, world = { populated() }, background = SlowFirstRead(2_500)) { _, _ -> },
        PageState("Home", "empty: every source is away", listOf("Your media isn't connected"), "Add another folder", world = { awayWorld() }) { _, _ -> },
        PageState("Movies", "loading", listOf("Loading"), null, takesFocus = false, world = { populated() }, background = SlowFirstRead(2_500)) { app, _ -> opens(app, Destination.Movies) },
        PageState("Shows", "loading", listOf("Loading"), null, takesFocus = false, world = { populated() }, background = SlowFirstRead(2_500)) { app, _ -> opens(app, Destination.Shows) },
        PageState("Movies", "empty", listOf("No movies yet", "None were found"), "Add media") { app, _ -> opens(app, Destination.Movies) },
        PageState("Shows", "empty", listOf("No shows yet", "None were found"), "Add media") { app, _ -> opens(app, Destination.Shows) },
        PageState("A listing", "nothing matches", listOf("Nothing here is called “zzqx”."), "Show everything", takesFocus = false, world = { populated() }) { app, world ->
            runOnIdle { app.navigator.open(Destination.SourceLibrary(world.source.descriptor.id, folder = "Breaking Bad")) }
            await("the folder page") { says("Folder of Media") }
            onNodeWithTag("library:find-button").performClick()
            await("the field") { onAllNodes(hasTestTag("library:find-field")).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithTag("library:find-field").performTextInput("zzqx")
        },
        PageState("Sources", "empty", listOf("Nothing has been added yet"), "Add media", takesFocus = true, world = { TestWorld(metadata = false).also { it.library.removeSource(it.source.descriptor.id) } }) { app, _ ->
            opens(app, Destination.Sources)
        },
        PageState("Search", "no results", listOf("No matches for “zzzz”"), "Clear search", takesFocus = false, world = { populated() }) { app, _ ->
            opens(app, Destination.Search)
            await("the page") { says("Genres") }
            onAllNodes(hasSetTextAction()).onFirst().performTextInput("zzzz")
        },
        PageState("Details", "a work that is not in the library", listOf("This is no longer in your library"), "Back", world = { populated() }) { app, _ ->
            runOnIdle { app.navigator.open(Destination.Details(MediaId("movie/not-there"))) }
        },
        PageState("Identify", "nothing found", listOf("Nothing was found for “Nothing Like It At All”."), null, world = { populated() }) { app, world ->
            runOnIdle { app.navigator.open(Destination.Identify(world.movie("Dune").item.id)) }
            await("results") { says("1984") }
            onNodeWithContentDescription("Title").performTextReplacement("Nothing Like It At All")
            onNode(hasText("Search") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)).performClick()
        },
        PageState("Identify", "the catalog is out of reach", listOf("The catalog couldn't be reached"), "Try again", world = { populated() }) { app, world ->
            runOnIdle { app.navigator.open(Destination.Identify(world.movie("Dune").item.id)) }
            await("results") { says("1984") }
            FakeCatalog.unreachable = true
            onNodeWithContentDescription("Title").performTextReplacement("Dune 1984")
            onNode(hasText("Search") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)).performClick()
        },
        PageState("Settings' search", "nothing matches", listOf("No setting matches “zzqx”."), "Clear search", takesFocus = false, world = { populated() }, platform = { FakePlatform() }) { app, _ ->
            await("home") { says("Recently Added") }
            runOnIdle { app.go(Destination.Settings) }
            await("settings") { says("Appearance") }
            onAllNodes(hasSetTextAction()).onFirst().performTextInput("zzqx")
        },
    )

    /** Pages that cannot be empty, or cannot fail, and why. */
    private val none = mapOf(
        "Profiles" to "there is always at least one profile, so the page is never empty; a wrong PIN is said at its field (FieldsTest)",
        "Downloads" to "empty, loading and unreadable are in DownloadsUiTest, each with its action",
        "A source's page" to "reading, away, gone, signed out and empty are in LibraryPagesUiTest, each with its action",
        "About, Notices, Credits" to "fixed text read from the build: nothing to load, nothing to fail, nothing to be empty",
        "Settings" to "every setting always has a value; only its search can come up empty, and that is in the table",
        "Quick View, the view panel" to "they open over a page that is already there and never wait for anything of their own",
    )

    private fun DesktopComposeUiTest.says(words: String) = onAllNodesWithText(words, substring = true).fetchSemanticsNodes().isNotEmpty() ||
        onAllNodesWithContentDescription(words, substring = true).fetchSemanticsNodes().isNotEmpty()

    private fun androidx.compose.ui.semantics.SemanticsNode.mentions(words: String): Boolean =
        config.getOrNull(SemanticsProperties.Text)?.any { it.text == words } == true || config.getOrNull(SemanticsProperties.ContentDescription)?.any { it == words } == true ||
            children.any { it.mentions(words) }

    private fun androidx.compose.ui.test.SemanticsNodeInteractionCollection.onFirst() = get(0)
    private fun androidx.compose.ui.test.SemanticsNodeInteractionCollection.onLast() = get(fetchSemanticsNodes().size - 1)

    @Test
    fun everyPageInEveryStateSaysWhatItIsAndLeadsSomewhere() {
        val failures = mutableListOf<String>()
        for (case in table) {
            val name = "${case.page} - ${case.state}"
            FakeCatalog.unreachable = false
            try {
                val world = case.world()
                screen(world, case.platform(), background = case.background) { app -> reachAndCheck(case, app, world, name) }
            } catch (e: Throwable) {
                failures += "$name: ${e.message?.take(300)}"
            } finally {
                FakeCatalog.unreachable = false
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
        assertTrue(none.keys.isNotEmpty())
    }

    @Test
    fun aQuickReadDrawsNoPlaceholders() = screen(populated()) { app ->
        awaitText("Recently Added")
        for (destination in listOf(Destination.Movies, Destination.Shows)) {
            runOnIdle { app.go(destination) }
            awaitText(if (destination == Destination.Movies) "Heat" else "Breaking Bad")
            mainClock.advanceTimeBy(1_000)
            assertTrue(!says("Loading"), "$destination has its posters and no placeholders")
        }
    }

    private fun DesktopComposeUiTest.reachAndCheck(case: PageState, app: AppState, world: TestWorld, name: String) {
        case.reach(this, app, world)
        for (words in case.words) await("“$words” on $name") { says(words) }
        waitForIdle()
        save("page-state-" + name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-'))
        val action = case.action
        if (action != null) {
            val buttons = onAllNodesWithText(action).fetchSemanticsNodes().filter { it.config.getOrNull(SemanticsActions.OnClick) != null || it.parent?.config?.getOrNull(SemanticsActions.OnClick) != null }
            assertTrue(buttons.isNotEmpty(), "$name offers “$action”")
            if (case.takesFocus) {
                // The page's start is where the first directional input lands (`initialFocus`): a controller's or a remote's first press.
                runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX) }
                waitForIdle()
                await("focus on “$action” in $name") {
                    onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes().any { it.mentions(action) }
                }
            }
        }
    }
}
