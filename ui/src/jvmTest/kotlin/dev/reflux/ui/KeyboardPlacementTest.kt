package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onRoot
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputSignal
import dev.reflux.core.source.ConnectionKind
import dev.reflux.library.SourceConnections
import dev.reflux.library.createProfile
import dev.reflux.library.setPin
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.KeyboardPlacement
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * RC 1 Part 2, C1: the docked keyboard (the product's) measured beside the keyboard placed under its field (a prototype,
 * [KeyboardPlacement.BELOW_FIELD], reachable only from tests). The same keys, focus and buttons in both: only where the
 * panel is differs. Each case says what stays in sight; the table is written to `ui/build/keyboard-placement.md`, and
 * `-Preflux.screenshots=<dir>` saves each render as `placement-<case>-<placement>.png`. The placement stays docked; the
 * choice between them is the developer's (docs/history/RC1-REHEARSAL.md, "Part 2").
 */
@OptIn(ExperimentalTestApi::class)
class KeyboardPlacementTest {
    private class Measure(
        val case: String, val placement: KeyboardPlacement, val window: Rect, val panel: Rect, val field: Rect?,
        val results: Int, val resultsInSight: Int, val firstInSight: Boolean?, val filtersInSight: Boolean?, val completions: Int,
    ) {
        val fieldInSight get() = field != null && field.bottom <= panel.top + 0.5f || field != null && field.top >= panel.bottom - 0.5f
        val panelInWindow get() = panel.top >= window.top - 0.5f && panel.bottom <= window.bottom + 0.5f
        val pageInSight get() = ((window.height - panel.height) / window.height * 100).toInt()
    }

    private val measured = mutableListOf<Measure>()

    private fun DesktopComposeUiTest.panel(): Rect =
        onAllNodes(SemanticsMatcher("the keyboard's pane") { it.config.getOrNull(SemanticsProperties.PaneTitle)?.startsWith("Keyboard") == true })
            .fetchSemanticsNodes().single().boundsInRoot

    private fun walk(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::walk)

    private val navigation = setOf("Home", "Movies", "Shows", "Search", "Downloads", "Sources", "Settings", "Profiles", "Profile and settings", "Clear search")

    private fun inKeyboard(node: SemanticsNode): Boolean {
        var at: SemanticsNode? = node
        while (at != null) {
            if (at.config.getOrNull(SemanticsProperties.PaneTitle)?.startsWith("Keyboard") == true) return true
            at = at.parent
        }
        return false
    }

    /**
     * Search's results: what can be chosen under the field and its filters, beside the navigation (a card says its title as
     * its description), in reading order.
     */
    private fun DesktopComposeUiTest.results(field: Rect): List<Rect> =
        walk(onRoot().fetchSemanticsNode()).filter { node ->
            val said = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
            val words = node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
            node.config.contains(SemanticsActions.OnClick) && said.isNotEmpty() && (said + words).none { it in navigation } &&
                node.config.getOrNull(SemanticsProperties.Role) != androidx.compose.ui.semantics.Role.Tab &&
                node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("scope:") != true && !inKeyboard(node) &&
                node.boundsInRoot.top > field.bottom
        }.map { it.boundsInRoot }.distinct().sortedWith(compareBy({ it.top }, { it.left }))

    /** Search's filters (All, Movies, Shows), which sit right under the field. */
    private fun DesktopComposeUiTest.filters(): List<Rect> =
        onAllNodes(SemanticsMatcher("a filter") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("scope:") == true }).fetchSemanticsNodes().map { it.boundsInRoot }

    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
    }

    private fun DesktopComposeUiTest.settle() {
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
    }

    private fun DesktopComposeUiTest.record(app: AppState, case: String, placement: KeyboardPlacement, width: Int, height: Int, search: Boolean = false) {
        val window = Rect(0f, 0f, width.toFloat(), height.toFloat())
        val panel = panel()
        val field = app.keyboard?.request?.bounds()
        // In sight: on screen, and no more than a quarter of it under the panel (a card's empty corner is not its picture).
        fun clear(r: Rect): Boolean {
            if (r.top < 0f || r.top >= height) return false
            val shown = r.intersect(window)
            val under = shown.intersect(panel)
            val covered = if (under.width <= 0f || under.height <= 0f) 0f else under.width * under.height
            return covered <= 0.25f * shown.width * shown.height
        }
        val results = if (search && field != null) results(field).filter { it.top < height } else emptyList()
        val filters = if (search) filters() else emptyList()
        val completions = app.keyboard?.completions?.size ?: 0
        measured += Measure(
            case, placement, window, panel, field, results.size, results.count(::clear),
            firstInSight = results.firstOrNull()?.let(::clear), filtersInSight = filters.takeIf { it.isNotEmpty() }?.all(::clear), completions = completions,
        )
        save("placement-$case-${placement.name.lowercase()}")
    }

    private fun search(case: String, width: Int, height: Int, television: Boolean = false, fontScale: Float = 1f) {
        for (placement in KeyboardPlacement.entries) {
            screen(populated(), FakePlatform(television = television), width = width, height = height, fontScale = fontScale) { app ->
                runOnIdle { app.keyboardPlacement = placement }
                awaitText("Recently Added")
                runOnIdle { app.onSignal(InputSignal.GamepadButtonPress(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX)) }
                runOnIdle { app.go(Destination.Search) }
                await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
                runOnIdle { app.searchQuery = "the" }
                await("the field has focus") { app.textInputActive }
                press(app, GamepadButton.FACE_SOUTH)
                await("the keyboard") { app.keyboard != null }
                settle()
                record(app, case, placement, width, height, search = true)
            }
        }
    }

    private fun signIn(case: String, width: Int, height: Int, television: Boolean = false, last: Boolean) {
        for (placement in KeyboardPlacement.entries) {
            val world = populated()
            val platform = FakePlatform(television = television, connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server)))
            screen(world, platform, width = width, height = height) { app ->
                runOnIdle { app.keyboardPlacement = placement }
                awaitText("Recently Added")
                runOnIdle { app.onSignal(InputSignal.GamepadButtonPress(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX)) }
                runOnIdle { app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }
                await("the form") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
                if (!app.textInputActive) press(app, GamepadButton.DPAD_DOWN)
                await("the first field") { app.textInputActive }
                if (last) {
                    // Down through the form to its last field (the password, where the server asks for one).
                    val fields = onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size
                    repeat(fields * 2) {
                        val lastField = onAllNodes(hasSetTextAction()).fetchSemanticsNodes().last()
                        if (onAllNodes(isFocused() and hasSetTextAction()).fetchSemanticsNodes().singleOrNull()?.id == lastField.id) return@repeat
                        press(app, GamepadButton.DPAD_DOWN)
                    }
                }
                press(app, GamepadButton.FACE_SOUTH)
                await("the keyboard") { app.keyboard != null }
                settle()
                record(app, case, placement, width, height)
            }
        }
    }

    private fun pin(case: String, width: Int, height: Int, television: Boolean = false) {
        for (placement in KeyboardPlacement.entries) {
            val world = populated()
            val platform = FakePlatform(television = television)
            val sam = world.library.createProfile("Placement test")
            world.library.setPin(sam, "2580", platform.pinKey!!)
            screen(world, platform, width = width, height = height) { app ->
                runOnIdle { app.keyboardPlacement = placement }
                awaitText("Recently Added")
                await("the profiles") { app.profiles.size == 2 }
                runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Placement test" }) }
                awaitText("Enter this profile's PIN.")
                press(app, GamepadButton.DPAD_DOWN)
                await("the field") { app.textInputActive }
                press(app, GamepadButton.FACE_SOUTH)
                await("the keypad") { app.keyboard != null }
                settle()
                record(app, case, placement, width, height)
            }
        }
    }

    @Test
    fun comparePlacements() {
        search("search-desk", 1440, 900)
        search("search-desk-small", 1024, 640)
        search("search-tablet", 1280, 800)
        search("search-tablet-rail", 960, 600)
        search("search-phone", 412, 915)
        search("search-phone-sideways", 915, 412)
        search("search-tv", 960, 540, television = true)
        search("search-desk-large-text", 1440, 900, fontScale = 1.5f)
        search("search-tv-large-text", 960, 540, television = true, fontScale = 1.5f)
        signIn("sign-in-first-field-desk", 1440, 900, last = false)
        signIn("sign-in-last-field-desk", 1440, 900, last = true)
        signIn("sign-in-last-field-tv", 960, 540, television = true, last = true)
        signIn("sign-in-last-field-phone", 412, 915, last = true)
        pin("pin-desk", 1440, 900)
        pin("pin-tv", 960, 540, television = true)
        pin("pin-phone", 412, 915)

        fun yes(b: Boolean?) = when (b) { null -> "–"; true -> "yes"; false -> "no" }
        val table = buildString {
            appendLine("| Case | Placement | Panel (dp) | Window not covered | Field in sight | Filters in sight | Results on screen | Results not covered | First result in sight | Completions |")
            appendLine("| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |")
            for (m in measured) {
                val p = m.panel
                appendLine("| ${m.case} | ${m.placement.name.lowercase()} | ${p.width.toInt()} × ${p.height.toInt()} at y ${p.top.toInt()} | ${m.pageInSight}% | ${yes(m.fieldInSight)} | ${yes(m.filtersInSight)} | ${if (m.field == null || m.filtersInSight == null && m.results == 0) "–" else m.results} | ${if (m.results == 0) "–" else m.resultsInSight} | ${yes(m.firstInSight)} | ${m.completions} |")
            }
        }
        File("build").mkdirs()
        File("build/keyboard-placement.md").writeText(table)
        println(table)

        // What holds for both: the whole panel is in the window. Docked, the panel is at the window's foot; under the field,
        // its top is under the field wherever there is room for it.
        val problems = mutableListOf<String>()
        for (m in measured) {
            if (!m.panelInWindow) problems += "${m.case} ${m.placement}: the panel leaves the window: ${m.panel}"
            if (m.placement == KeyboardPlacement.DOCKED && m.panel.bottom < m.window.bottom - 40f) problems += "${m.case}: docked is not at the foot: ${m.panel}"
            val field = m.field
            if (m.placement == KeyboardPlacement.BELOW_FIELD && field != null && field.bottom + 8f + m.panel.height <= m.window.bottom - 12f && m.panel.top < field.bottom) {
                problems += "${m.case}: under the field, the panel covers it though there is room: ${m.panel} under $field"
            }
        }
        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
    }
}
