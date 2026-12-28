package dev.reflux.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import dev.reflux.core.input.Key
import dev.reflux.library.LibraryScope
import dev.reflux.library.Pin
import dev.reflux.library.SourceConnections
import dev.reflux.library.pinList
import dev.reflux.library.setPinList
import dev.reflux.ui.components.LocalButtonTextGrows
import dev.reflux.ui.screens.PAGE_LIST
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** SRC-13: Sources and the arrangement of the navigation keep to four text styles, cut nothing, and lose no function. */
@OptIn(ExperimentalTestApi::class)
class SourcesStyleTest {
    private val server = HomeServer("http://home.local")

    private fun world(): TestWorld {
        HomeNetwork.serverUp = true
        return populated().also { world ->
            world.factories["home"] = { HomeNetwork.recreate(it.config) }
            world.library.addSource(server, "address=http://home.local\nuser=alex\ntoken=t0k1")
            world.registry.register(server)
            runBlocking { world.library.scan(server) }
            val pins = listOf(LibraryScope.OfSource(server.descriptor.id, "lib-m"), LibraryScope.OfSource(server.descriptor.id, "lib-k"), LibraryScope.OfSource(world.source.descriptor.id, folder = "Breaking Bad"))
            world.library.setPinList(pins.fold(world.library.pinList()) { list, at -> list.with(Pin(at.sourceId, at.section, at.folder, "")) })
        }
    }

    private fun page(world: TestWorld, destination: Destination, width: Int, height: Int, television: Boolean = false, fontScale: Float = 1f, block: DesktopComposeUiTest.(AppState) -> Unit) {
        val platform = FakePlatform(television = television, connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server, HomeNetwork.share)))
        // A button's own words grow with its height (D-40), which is the button's size and not a style of the page's.
        screen(world, platform, width, height, if (television) 2f else 1f, fontScale, around = { content -> CompositionLocalProvider(LocalButtonTextGrows provides false) { content() } }) { app ->
            runOnIdle { if (destination == Destination.NavigationLayout) app.navigator.open(destination) else app.go(Destination.Sources) }
            await("the page") { onAllNodes(hasText("Living Room", substring = true) and hasAnyAncestor(hasTestTag(PAGE_LIST)), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            block(app)
        }
    }

    private fun DesktopComposeUiTest.open() {
        onAllNodes(hasText("Living Room", substring = true) and hasClickAction() and hasAnyAncestor(hasTestTag(PAGE_LIST)))[0].performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
    }

    private fun DesktopComposeUiTest.texts(): List<Pair<SemanticsNode, TextLayoutResult>> =
        onAllNodes(hasAnyAncestor(hasTestTag(PAGE_LIST)), useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { node ->
            val layouts = mutableListOf<TextLayoutResult>()
            node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
            layouts.firstOrNull()?.let { node to it }
        }

    private val sizes = listOf(Triple(360, 800, 1f), Triple(800, 360, 1f), Triple(960, 600, 1f), Triple(1280, 800, 1f), Triple(1920, 1080, 1f), Triple(360, 800, 2f), Triple(1280, 800, 2f))

    /** AC-SRC-13-1: heading, name, description and value, and no fifth. AC-SRC-13-3: nothing cut and nothing on top of anything. */
    @Test
    fun fourStylesAndNothingCutOrOverlapping() {
        val world = world()
        for (destination in listOf(Destination.Sources, Destination.NavigationLayout)) for ((width, height, scale) in sizes + Triple(960, 540, 1f)) {
            val television = height == 540
            page(world, destination, width, height, television, scale) { _ ->
                if (destination == Destination.Sources) open()
                val texts = texts()
                val styles = texts.map { it.second.layoutInput.style.let { style -> style.fontSize to style.fontWeight } }.toSet()
                assertTrue(styles.size <= 4, "$destination at $width x$scale: $styles in " + texts.joinToString { it.second.layoutInput.text.text })
                texts.forEach { (_, layout) ->
                    assertTrue(!layout.multiParagraph.didExceedMaxLines && (0 until layout.lineCount).none(layout::isLineEllipsized), "$destination at $width x$scale cuts: ${layout.layoutInput.text}")
                }
                val boxes = texts.map { (node, layout) -> layout.layoutInput.text.text to node.boundsInRoot }.filter { it.second.width > 0f && it.second.height > 0f }
                for (i in boxes.indices) for (j in i + 1 until boxes.size) {
                    val shared: Rect = boxes[i].second.intersect(boxes[j].second)
                    assertTrue(shared.width <= 1f || shared.height <= 1f, "$destination at $width x$scale: ${boxes[i].first} over ${boxes[j].first}")
                }
                assertTrue(boxes.all { it.second.left >= 0f && it.second.right <= width * (if (television) 2f else 1f) + 0.5f }, "$destination at $width x$scale runs past the edge")
            }
        }
    }

    /** The names of everything on the page that the directions lead to, from where the page puts focus, one step at a time. */
    private fun DesktopComposeUiTest.reachable(app: AppState): Set<String> {
        val inPage = isFocused() and hasAnyAncestor(hasTestTag(PAGE_LIST))
        fun focused(): SemanticsNode? = onAllNodes(inPage).fetchSemanticsNodes().firstOrNull()
        remote(app, Key.ARROW_DOWN)
        val first = checkNotNull(focused()) { "nothing on the page has focus" }
        val names = linkedSetOf<String>()
        val seen = mutableSetOf(first.id)
        val next = ArrayDeque(listOf(first.id))
        fun name(node: SemanticsNode) = (node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }).joinToString(" ")
        names += name(first)
        while (next.isNotEmpty()) {
            val id = next.removeFirst()
            val from = SemanticsMatcher("node") { it.id == id }
            for (key in listOf(Key.ARROW_DOWN, Key.ARROW_RIGHT, Key.ARROW_LEFT, Key.ARROW_UP)) {
                if (onAllNodes(from).fetchSemanticsNodes().isEmpty()) break
                onNode(from).performSemanticsAction(SemanticsActions.RequestFocus)
                waitForIdle()
                remote(app, key)
                val to = focused() ?: continue
                names += name(to)
                if (seen.add(to.id)) next += to.id
            }
        }
        return names
    }

    /** AC-SRC-13-2: every control of a pinned place, and of the page, is reached by the directions, on a desk and a television. */
    @Test
    fun everyActionIsReachedByTheDirections() {
        val world = world()
        val arranged = listOf("Icon of Films", "Move Kids", "Move Films", "Hide Kids from the navigation", "Unpin Breaking Bad", "Sources, where places are pinned", "Collections page")
        val pinned = listOf("Add media", "Arrange navigation", "Films, library of Living Room", "Move Kids up", "Move Films down", "Unpin Breaking Bad")
        for (television in listOf(false, true)) for ((destination, wanted) in listOf(Destination.NavigationLayout to arranged, Destination.Sources to pinned)) {
            page(world, destination, if (television) 960 else 1280, if (television) 540 else 800, television) { app ->
                val reached = reachable(app)
                for (name in wanted) assertTrue(reached.any { name in it }, "$name is not reached on ${if (television) "a television" else "a desk"}: $reached")
            }
        }
    }

    /** Focus stays on a place's own control as the place moves. */
    @Test
    fun focusStaysWithAPlaceThatIsMoved() {
        val world = world()
        page(world, Destination.NavigationLayout, 960, 540, television = true) { app ->
            onNode(androidx.compose.ui.test.hasContentDescription("Move Films")).performSemanticsAction(SemanticsActions.RequestFocus)
            waitForIdle()
            remote(app, Key.DPAD_CENTER)
            await("picked up") { app.arranging != null }
            remote(app, Key.ARROW_DOWN)
            assertTrue(app.pins.first().name == "Films", "nothing is kept until it is put down")
            remote(app, Key.DPAD_CENTER)
            await("Kids first") { app.pins.first().name == "Kids" }
            await("focus with Films") { runCatching { onNode(isFocused()).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { "Films" in it } }.getOrDefault(false) }
        }
    }
}
