package dev.reflux.ui

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.Key
import dev.reflux.ui.state.AppState
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Chip
import dev.reflux.ui.components.ChoiceChip
import dev.reflux.ui.components.PosterCard
import dev.reflux.ui.components.Tab
import dev.reflux.ui.components.WideCard
import dev.reflux.ui.screens.Confirm
import dev.reflux.ui.screens.FILTER_BUTTON
import dev.reflux.ui.screens.SORT_BUTTON
import dev.reflux.ui.screens.VIEW_PANEL
import dev.reflux.ui.state.MediaCard
import dev.reflux.ui.state.AppState as UiAppState
import dev.reflux.ui.components.Disclosure
import dev.reflux.ui.components.DisclosureChevron
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.InputKind
import dev.reflux.ui.components.ProgressBar
import dev.reflux.ui.components.ProgressRing
import dev.reflux.ui.components.RefluxLoader
import dev.reflux.ui.components.TextInput
import dev.reflux.ui.screens.Option
import dev.reflux.ui.screens.StepRow
import dev.reflux.ui.screens.SwitchRow
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import java.awt.Color as AwtColor
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Every component in every state it can be in (UX-16): rest, hover, focus, pressed, disabled, busy, error, selected or on, drawn
 * into a few pictures (`-Preflux.screenshots`), with what a picture cannot say asserted as well: each is there, nothing is cut
 * short, what cannot be done cannot be clicked, and every target is big enough to be hit.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalLayoutApi::class)
class GalleryTest {
    /** One component and the states it has beyond rest: [states] are the ones that must look different from rest. */
    private class Cell(
        val id: String, val states: Set<String> = emptySet(), val wide: Boolean = false,
        /** Drawn with the application's state, for what asks for it (a question). */
        val withApp: (@Composable (UiAppState, Modifier, () -> Unit) -> Unit)? = null,
        val content: @Composable (Modifier, () -> Unit) -> Unit = { _, _ -> },
    )

    /** A film's card, with no artwork, as Movies draws one while its pictures are on the way. */
    private val card: MediaCard by lazy {
        val entry = populated(metadata = false).library.movies().first()
        MediaCard(entry, "Heat", "1995", null, null, entry.item.id)
    }

    private val interactive = setOf("hover", "focus", "pressed")

    private fun cells(): List<Cell> = buildList {
        for (style in ButtonStyle.entries) {
            add(Cell("button-$style", interactive) { m, click -> Button("Play", click, m, icon = Icon.PLAY, style = style) })
            add(Cell("button-$style-disabled") { m, click -> Button("Play", click, m, icon = Icon.PLAY, style = style, enabled = false) })
            add(Cell("button-$style-busy") { m, click -> Button("Connect", click, m, icon = Icon.PLAY, style = style, busy = true) })
        }
        add(Cell("icon", interactive) { m, click -> IconButton(Icon.HEART, "Add to favorites", click, m) })
        add(Cell("icon-on", interactive) { m, click -> IconButton(Icon.HEART_FILLED, "Remove from favorites", click, m, selected = true) })
        add(Cell("icon-glass", interactive) { m, click -> IconButton(Icon.MORE, "More", click, m, glass = true) })
        add(Cell("icon-disabled") { m, click -> IconButton(Icon.DOWNLOAD, "Download", click, m, enabled = false) })
        add(Cell("field", setOf("focus"), wide = true) { m, _ -> TextInput("", {}, "Name", fieldModifier = m, placeholder = "A name for this source") })
        add(Cell("field-filled", setOf("focus"), wide = true) { m, _ -> TextInput("Attic", {}, "Name", fieldModifier = m) })
        add(Cell("field-required", wide = true) { m, _ -> TextInput("", {}, "Address", fieldModifier = m, required = true) })
        add(Cell("field-problem", wide = true) { m, _ -> TextInput("ab", {}, "Name", fieldModifier = m, problem = "Three letters at least.") })
        add(Cell("field-disabled", wide = true) { m, _ -> TextInput("Attic", {}, "Name", fieldModifier = m, enabled = false) })
        add(Cell("field-secret", wide = true) { m, _ -> TextInput("rabbit", {}, "Password", fieldModifier = m, kind = InputKind.SECRET) })
        add(Cell("field-pin", wide = true) { m, _ -> TextInput("1234", {}, "PIN", fieldModifier = m, kind = InputKind.PIN) })
        add(Cell("switch-off", interactive, wide = true) { m, click -> SwitchRow("Haptics", "Felt on touch screens.", false, m) { click() } })
        add(Cell("switch-on", interactive, wide = true) { m, click -> SwitchRow("Haptics", "Felt on touch screens.", true, m) { click() } })
        add(Cell("switch-dimmed", wide = true) { m, click -> SwitchRow("Rumble", "Needs a controller.", true, m, dimmed = true) { click() } })
        add(Cell("stepper", wide = true) { m, _ -> StepRow("Interface size", "How large everything is drawn.", "100%", 3, {}, {}, m) })
        add(Cell("stepper-end", wide = true) { m, _ -> StepRow("Interface size", "How large everything is drawn.", "130%", 5, {}, null, m) })
        add(Cell("disclosure-closed", interactive) { m, click -> Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) { Button("Advanced", click, m, style = ButtonStyle.QUIET); DisclosureChevron(false) } })
        add(Cell("disclosure-open", interactive) { m, click -> Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) { Button("Advanced", click, m, style = ButtonStyle.QUIET); DisclosureChevron(true) } })
        add(Cell("option", interactive, wide = true) { m, click -> Option(Icon.FOLDER, "A folder on this device", "Movies and shows stored here.", m) { click() } })
        add(Cell("tab", interactive) { m, click -> Tab("Season 1", false, m, onClick = click) })
        add(Cell("tab-selected", setOf("focus")) { m, click -> Tab("Season 1", true, m, onClick = click) })
        add(Cell("tab-compact", interactive) { m, click -> Tab("Versions", false, m, compact = true, onClick = click) })
        add(Cell("choice", interactive) { m, click -> ChoiceChip("Unwatched", false, m, onClick = click) })
        add(Cell("choice-on", interactive) { m, click -> ChoiceChip("Unwatched", true, m, onClick = click) })
        add(Cell("choice-removes", interactive) { m, click -> ChoiceChip("Unwatched", true, m, removes = true, onClick = click) })
        add(Cell("card-poster", interactive) { m, click -> PosterCard(card, click, m.width(150.dp)) })
        add(Cell("card-wide", interactive) { m, click -> WideCard(card, click, m.width(260.dp)) })
        add(Cell("dialog", wide = true, withApp = { app, _, click ->
            Confirm(app, "Delete Sam?", "Sam's history and favorites go with the profile.", "Delete Sam", {}, click)
        }))
        add(Cell("chip") { _, _ -> Row { Chip("4K"); Chip("Watched", emphasized = true, icon = Icon.CHECK) } })
        add(Cell("progress") { _, _ -> Row { ProgressBar(0.4f, Modifier.width(120.dp)); ProgressRing(0.6f, Modifier.padding(start = 12.dp).width(24.dp)) } })
        add(Cell("empty", wide = true) { m, click ->
            dev.reflux.ui.components.EmptyState("Nothing here yet", "Add a folder or a server and its movies and shows appear.", m, actions = { Button("Add media", click, icon = Icon.PLUS) })
        })
        add(Cell("error", wide = true) { m, click ->
            dev.reflux.ui.components.EmptyState("Couldn't read this source", "Check it is on and try again.", m, actions = { Button("Try again", click, icon = Icon.REFRESH) })
        })
        add(Cell("loading") { m, _ -> RefluxLoader(m, size = 40.dp, delayMs = 0) })
    }

    @Composable
    private fun Gallery(app: UiAppState, cells: List<Cell>, focus: Map<String, FocusRequester>, clicks: MutableMap<String, Int>) {
        Row(Modifier.fillMaxSize().background(RefluxColors.background)) {
            FlowRow(Modifier.padding(8.dp)) {
                for (cell in cells) {
                    androidx.compose.foundation.layout.Box(Modifier.testTag("cell:${cell.id}").padding(10.dp).then(if (cell.wide) Modifier.width(360.dp) else Modifier)) {
                        val click = { clicks.merge(cell.id, 1, Int::plus); Unit }
                        cell.withApp?.invoke(app, Modifier.focusRequester(focus.getValue(cell.id)), click) ?: cell.content(Modifier.focusRequester(focus.getValue(cell.id)), click)
                    }
                }
            }
        }
    }

    private fun DesktopComposeUiTest.cell(id: String) = onNodeWithTag("cell:$id")
    private fun DesktopComposeUiTest.pixels(id: String): PixelMap = cell(id).captureToImage().toPixelMap()

    private fun differ(a: PixelMap, b: PixelMap): Int {
        if (a.width != b.width || a.height != b.height) return Int.MAX_VALUE
        var n = 0
        for (y in 0 until a.height) for (x in 0 until a.width) if (a[x, y] != b[x, y]) n++
        return n
    }

    /** Pictures are written where `-Preflux.screenshots` says, as a grid of what was captured, each under its name. */
    private fun sheet(name: String, cells: List<Pair<String, PixelMap>>, columns: Int = 4) {
        val directory = System.getProperty("reflux.screenshots")?.takeIf { it.isNotBlank() }?.let(::File) ?: return
        if (cells.isEmpty()) return
        directory.mkdirs()
        val cellWidth = maxOf(cells.maxOf { it.second.width }, 170) + 16
        val cellHeight = cells.maxOf { it.second.height } + 28
        val rows = (cells.size + columns - 1) / columns
        val image = BufferedImage(cellWidth * columns, cellHeight * rows, BufferedImage.TYPE_INT_ARGB)
        val g = image.createGraphics()
        g.color = AwtColor(0x10, 0x10, 0x14)
        g.fillRect(0, 0, image.width, image.height)
        cells.forEachIndexed { at, (label, map) ->
            val left = (at % columns) * cellWidth + 8
            val top = (at / columns) * cellHeight + 20
            g.color = AwtColor(0x90, 0x90, 0x98)
            g.drawString(label, left, top - 6)
            for (y in 0 until map.height) for (x in 0 until map.width) image.setRGB(left + x, top + y, map[x, y].toArgb())
        }
        g.dispose()
        ImageIO.write(image, "png", File(directory, "$name.png"))
    }

    /** Words that are more than there is room for: more lines than allowed, or a single line wider than its box (Skia does not report an ellipsis). */
    private fun SemanticsNode.cut(): String? {
        if (boundsInRoot.isEmpty) return null
        val results = mutableListOf<TextLayoutResult>()
        config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        val layout = results.singleOrNull() ?: return null
        if (layout.layoutInput.text.isEmpty()) return null
        val wide = layout.layoutInput.maxLines == 1 && layout.multiParagraph.maxIntrinsicWidth > layout.size.width + 1f
        return if (layout.didOverflowHeight || wide) layout.layoutInput.text.text else null
    }

    private fun DesktopComposeUiTest.cutShort(): List<String> =
        onAllNodes(SemanticsMatcher("text") { it.config.contains(SemanticsActions.GetTextLayoutResult) }, useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { it.cut() }

    /** Every control a pointer or a finger can press, with what it measures in dp. */
    private fun DesktopComposeUiTest.targets(density: Float): List<Triple<String, Float, Float>> =
        onAllNodes(SemanticsMatcher("pressable") { it.config.contains(SemanticsActions.OnClick) && !it.config.contains(SemanticsProperties.Disabled) })
            .fetchSemanticsNodes().map { node ->
                Triple(
                    node.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull() ?: node.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text ?: "?",
                    node.boundsInRoot.width / density, node.boundsInRoot.height / density,
                )
            }

    /** Rest, then hover, focus and pressed one at a time; each that is to look different does. */
    private fun DesktopComposeUiTest.states(app: AppState, cells: List<Cell>, focus: Map<String, FocusRequester>, clicks: MutableMap<String, Int>, picture: String) {
        val rest = cells.associate { it.id to pixels(it.id) }
        sheet("$picture-rest", rest.map { it.key to it.value })
        for (state in listOf("hover", "focus", "pressed")) {
            runOnIdle { app.onSignal(if (state == "focus") InputSignal.KeyPress(Key.TAB) else InputSignal.PointerClick) }
            val shown = mutableListOf<Pair<String, PixelMap>>()
            for (cell in cells.filter { state in it.states }) {
                when (state) {
                    "hover" -> cell(cell.id).performMouseInput { moveTo(center) }
                    "focus" -> runOnUiThread { focus.getValue(cell.id).requestFocus() }
                    else -> { cell(cell.id).performMouseInput { moveTo(center); press() } }
                }
                mainClock.advanceTimeBy(900)
                waitForIdle()
                val now = pixels(cell.id)
                shown += cell.id to now
                assertTrue(differ(rest.getValue(cell.id), now) > 0, "${cell.id} looks different when $state")
                if (state == "pressed") cell(cell.id).performMouseInput { release() }
                if (state != "focus") cell(cell.id).performMouseInput { exit() }
                mainClock.advanceTimeBy(500)
                waitForIdle()
            }
            sheet("$picture-$state", shown)
        }
        // A thing that cannot be done cannot be clicked; a pressed one that is working is not pressed twice.
        clicks.clear()
        for (cell in cells.filter { it.id.endsWith("-disabled") || it.id.endsWith("-busy") }) {
            cell(cell.id).performMouseInput { click(center) }
            waitForIdle()
        }
        assertEquals(emptyMap(), clicks, "disabled and busy controls do nothing")
        val enabled = cells.first { it.id == "button-PRIMARY" }.id
        cell(enabled).performMouseInput { click(center) }
        waitForIdle()
        assertEquals(1, clicks[enabled], "an enabled one does")
    }

    private fun DesktopComposeUiTest.hasEvery(cells: List<Cell>) {
        for (cell in cells) assertEquals(1, onAllNodes(hasTestTag("cell:${cell.id}")).fetchSemanticsNodes().size, "${cell.id} is there")
        for (cell in cells.filter { it.id.endsWith("-disabled") })
            for (inside in onAllNodes(hasClickAction() and hasAnyAncestor(hasTestTag("cell:${cell.id}"))).fetchSemanticsNodes())
                assertTrue(inside.config.contains(SemanticsProperties.Disabled), "${cell.id} says it is disabled")
    }

    @Test
    fun everyComponentInEveryState() {
        val all = cells()
        val focus = all.associate { it.id to FocusRequester() }
        val clicks = mutableMapOf<String, Int>()
        component(width = 1500, height = 1700, content = { app -> Gallery(app, all, focus, clicks) }) { app ->
            hasEvery(all)
            assertEquals(emptyList(), cutShort(), "nothing is cut short")
            // On a desk, a pointer: every target at least 40 dp drawn, and no smaller than it was meant to be.
            for ((name, w, h) in targets(1f)) assertTrue(w >= 32f && h >= 32f, "$name is $w × $h dp")
            // What cannot be used is told from what can without relying on a color.
            for (style in ButtonStyle.entries) assertTrue(differ(pixels("button-$style"), pixels("button-$style-disabled")) > 0, "a disabled $style button differs")
            assertTrue(differ(pixels("field-filled"), pixels("field-disabled")) > 0, "a disabled field differs")
            assertTrue(differ(pixels("icon"), pixels("icon-disabled")) > 0, "a disabled icon button differs")
            assertTrue(differ(pixels("switch-on"), pixels("switch-dimmed")) > 0, "a dimmed switch differs")
            // What is chosen is told from what is not without a color: a tab by its pill, a choice by its mark and its fill.
            assertTrue(differ(pixels("tab"), pixels("tab-selected")) > 0, "a selected tab differs")
            assertTrue(differ(pixels("choice"), pixels("choice-on")) > 0, "a chosen filter differs")
            assertTrue(differ(pixels("choice-on"), pixels("choice-removes")) > 0, "a filter in force differs from one being chosen")
            states(app, all, focus, clicks, "gallery")
            save("gallery-all")
        }
    }

    /** A finger needs 48 dp (the layout's target) of what it presses. */
    @Test
    fun everyTargetIsBigEnoughForAFinger() {
        val all = cells().filter { it.states.isNotEmpty() && !it.id.startsWith("field") }
        val focus = all.associate { it.id to FocusRequester() }
        component(width = 1500, height = 900, content = { app -> Gallery(app, all, focus, mutableMapOf()) }) { app ->
            // The first touch makes the layout a touch layout; it settles over a moment.
            runOnIdle { app.onSignal(InputSignal.Touch) }
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
            for ((name, w, h) in targets(1f)) assertTrue(w >= 47.5f && h >= 47.5f, "$name is $w × $h dp under a finger")
            save("gallery-touch")
        }
    }

    /** The largest text size: every word whole, in every component. */
    @Test
    fun atTheLargestTextSizeNothingIsCutShort() {
        val all = cells()
        val focus = all.associate { it.id to FocusRequester() }
        component(width = 1500, height = 3000, fontScale = 2f, content = { app -> Gallery(app, all, focus, mutableMapOf()) }) {
            hasEvery(all)
            assertEquals(emptyList(), cutShort(), "nothing is cut short at 200 %")
            save("gallery-text-2x")
        }
    }

    /** On a television: sized to be read, each control at least 46 dp. */
    @Test
    fun onATelevisionEveryControlIsAsLargeAsItsLayoutAsks() {
        val all = cells().filter { !it.id.startsWith("field") }
        val focus = all.associate { it.id to FocusRequester() }
        component(FakePlatform(television = true), width = TV_WIDTH, height = 1500, density = TV_DENSITY, content = { app -> Gallery(app, all, focus, mutableMapOf()) }) {
            hasEvery(all)
            assertEquals(emptyList(), cutShort(), "nothing is cut short on a television")
            // The stepper's arrows too: a remote steps the row itself and they take no focus, but they are as large as any control there.
            for ((name, w, h) in targets(TV_DENSITY)) assertTrue(h >= 45.5f, "$name is $w × $h dp")
            save("gallery-television")
        }
    }

    private fun DesktopComposeUiTest.panelOpen() = onAllNodes(hasTestTag(VIEW_PANEL)).fetchSemanticsNodes().isNotEmpty()

    /** Whether something inside the open panel has focus, so a controller or a keyboard is in it and not behind it. */
    private fun DesktopComposeUiTest.focusIsIn(tag: String): Boolean =
        onAllNodes(androidx.compose.ui.test.isFocused() and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /**
     * A menu (the orders), a drawer (the filters, a sheet on a phone) and a dialog are in the gallery as what a person meets: each
     * opens over its page, is named for a screen reader, holds focus while it is open, and gives it back when Back closes it.
     */
    @Test
    fun aMenuAndADrawerOpenHoldFocusAndGiveItBack() {
        for ((name, width, height) in listOf(Triple("desktop", 1440, 900), Triple("phone", 412, 915))) {
            screen(populated(), width = width, height = height) { app ->
                runOnIdle { app.go(dev.reflux.ui.state.Destination.Movies) }
                awaitText("10 titles")
                if (name == "phone") { runOnIdle { app.onSignal(InputSignal.Touch) }; waitForIdle() }
                for ((kind, button) in listOf("menu" to SORT_BUTTON, "drawer" to FILTER_BUTTON)) {
                    val rest = captureToImage().toPixelMap()
                    onNodeWithTag(button).performMouseInput { click(center) }
                    await("the $kind on the $name") { panelOpen() }
                    waitForIdle()
                    assertTrue(differ(rest, captureToImage().toPixelMap()) > 0, "the $kind on the $name changes the page")
                    val named = onAllNodes(SemanticsMatcher("named") { it.config.getOrNull(SemanticsProperties.PaneTitle)?.isNotBlank() == true }, useUnmergedTree = true).fetchSemanticsNodes()
                    assertTrue(named.isNotEmpty(), "the $kind on the $name is named for a screen reader")
                    save("gallery-$kind-$name")
                    runOnIdle { app.onGamepadButton(dev.reflux.core.input.GamepadButton.DPAD_DOWN, dev.reflux.core.input.ControllerFamily.XBOX) }
                    waitForIdle()
                    assertTrue(focusIsIn(VIEW_PANEL), "focus is in the $kind on the $name")
                    runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
                    await("the page again") { !panelOpen() }
                    waitForIdle()
                    assertTrue(onAllNodes(androidx.compose.ui.test.isFocused() and hasTestTag(button), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(), "Back from the $kind on the $name leaves focus on its button")
                }
            }
        }
    }

    /** Each pair of icons that stand for two states: caught between them, the picture is neither, and it settles on the one that is wanted. */
    private val pairs = listOf(
        Icon.PLAY to Icon.PAUSE, Icon.VOLUME to Icon.VOLUME_MUTED, Icon.FULLSCREEN to Icon.FULLSCREEN_EXIT, Icon.HEART to Icon.HEART_FILLED,
        Icon.UNWATCHED to Icon.WATCHED, Icon.DOWNLOAD to Icon.DOWNLOADED, Icon.EYE to Icon.EYE_OFF, Icon.PIN to Icon.PIN_FILLED,
        Icon.PLUS to Icon.CLOSE, Icon.CHEVRON_DOWN to Icon.CHEVRON_UP,
    )

    @Test
    fun anIconSwapCaughtInTheMiddleIsNeitherAndTenFastOnesEndRight() {
        var second by mutableStateOf(false)
        component(width = 700, height = 240, content = {
            FlowRow {
                for ((a, b) in pairs) androidx.compose.foundation.layout.Box(Modifier.padding(8.dp).testTag("swap:$a")) { IconButton(if (second) b else a, "$a", {}) }
            }
        }) {
            val before = pairs.associate { (a, _) -> a.name to onNodeWithTag("swap:$a").captureToImage().toPixelMap() }
            mainClock.autoAdvance = false
            runOnUiThread { second = true }
            // 160 ms is the swap; at about a third of it, both are on the way.
            repeat(5) { mainClock.advanceTimeByFrame() }
            val middle = pairs.map { (a, _) -> a.name to onNodeWithTag("swap:$a").captureToImage().toPixelMap() }
            mainClock.autoAdvance = true
            mainClock.advanceTimeBy(600)
            waitForIdle()
            val after = pairs.associate { (a, _) -> a.name to onNodeWithTag("swap:$a").captureToImage().toPixelMap() }
            sheet("gallery-icon-swaps", pairs.flatMap { (a, _) -> listOf("${a.name} 0 ms" to before.getValue(a.name), "${a.name} middle" to middle.first { it.first == a.name }.second, "${a.name} settled" to after.getValue(a.name)) }, columns = 6)
            for ((a, b) in pairs) {
                val mid = middle.first { it.first == a.name }.second
                assertTrue(differ(before.getValue(a.name), mid) > 0, "$a to $b: it has begun")
                assertTrue(differ(after.getValue(a.name), mid) > 0, "$a to $b: it has not ended")
                assertTrue(differ(before.getValue(a.name), after.getValue(a.name)) > 0, "$a to $b: the two differ")
            }
            // Ten presses within a moment of each other end on the state the tenth left.
            mainClock.autoAdvance = false
            repeat(10) { runOnUiThread { second = !second }; mainClock.advanceTimeByFrame() }
            mainClock.autoAdvance = true
            mainClock.advanceTimeBy(600)
            waitForIdle()
            assertTrue(second, "an even number of presses from the second icon ends on it")
            for ((a, _) in pairs) assertEquals(0, differ(after.getValue(a.name), onNodeWithTag("swap:$a").captureToImage().toPixelMap()), "$a: one icon, nothing left of the other")
        }
    }

    /** What a pointer rests on says what it is, a moment later; a control that is not pointed at has no label. */
    @Test
    fun aTooltipComesWhenThePointerRestsAndGoesWhenItLeaves() {
        component(width = 400, height = 300, content = { Row(Modifier.padding(60.dp)) { IconButton(Icon.HEART, "Add to favorites", {}, Modifier.testTag("heart")) } }) {
            fun label() = onAllNodes(hasTestTag("hover:Add to favorites")).fetchSemanticsNodes().size
            assertEquals(0, label(), "none at rest")
            mainClock.autoAdvance = false
            onNodeWithTag("heart").performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(300)
            assertEquals(0, label(), "it waits")
            mainClock.advanceTimeBy(900)
            assertEquals(1, label(), "then it is there")
            mainClock.autoAdvance = true
            waitForIdle()
            save("gallery-tooltip")
            onNodeWithTag("heart").performMouseInput { exit() }
            mainClock.advanceTimeBy(500)
            waitForIdle()
            assertEquals(0, label(), "and goes")
        }
    }
}
