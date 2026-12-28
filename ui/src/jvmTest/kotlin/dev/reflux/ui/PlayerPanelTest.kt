package dev.reflux.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.InputSignal
import dev.reflux.ui.player.BOTTOM_SCRIM
import dev.reflux.ui.player.MENU_LIST
import dev.reflux.ui.player.PLAYER_MENU
import dev.reflux.ui.player.TOP_SCRIM
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.FullscreenMode
import dev.reflux.ui.state.PlayerMenu
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The panel of the player's lists keeps to itself (B-379), and the shade behind the controls reaches the screen's edges (B-378). */
@OptIn(ExperimentalTestApi::class)
class PlayerPanelTest {
    private fun DesktopComposeUiTest.opened(app: AppState, platform: FakePlatform, touch: Boolean) {
        awaitText("Recently Added")
        runOnIdle { app.play(app.library.shows().first { it.item.title == "Breaking Bad" }.item.id) }
        awaitText("S1 · E1 · Pilot")
        platform.players.last().apply { playTo(30_000) }.pause()
        if (touch) runOnIdle { app.onSignal(InputSignal.Touch) }
        waitForIdle()
    }

    private fun DesktopComposeUiTest.wayOut() = onNode(hasContentDescription("Minimize player") or hasContentDescription("Back to library"))

    private fun DesktopComposeUiTest.box(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun DesktopComposeUiTest.inPanel(role: Role): List<Rect> =
        onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, role) and hasAnyAncestor(hasTestTag(PLAYER_MENU))).fetchSemanticsNodes().map { it.boundsInRoot }.filter { it.height > 0f && it.width > 0f }

    @Test
    fun aListScrollsBeneathItsTabsAndLeavesTheBarWhereItIs() {
        for ((width, height, touch) in listOf(Triple(919, 413, true), Triple(412, 915, true), Triple(1280, 800, true), Triple(600, 400, false), Triple(1280, 800, false), Triple(2560, 1440, false))) {
            val platform = if (touch) FakePlatform(systemVolume = true, fullscreenMode = FullscreenMode.LANDSCAPE) else FakePlatform()
            screen(populated(), platform, width, height) { app ->
                opened(app, platform, touch)
                val at = "$width x $height"
                val timeline = onNodeWithContentDescription("Timeline").fetchSemanticsNode().boundsInRoot
                val way = wayOut().fetchSemanticsNode().boundsInRoot
                val menus = listOf(PlayerMenu.EPISODES, PlayerMenu.CHAPTERS, PlayerMenu.AUDIO, PlayerMenu.SUBTITLES, PlayerMenu.SPEED, PlayerMenu.ADVANCED)
                for (menu in menus) {
                    runOnIdle { app.playback!!.toggleMenu(menu) }
                    await("$menu") { app.playback?.menu == menu && onAllNodes(hasTestTag(PLAYER_MENU)).fetchSemanticsNodes().isNotEmpty() }
                    waitForIdle()
                    fun check(moment: String) {
                        val panel = box(PLAYER_MENU)
                        assertEquals(timeline, onNodeWithContentDescription("Timeline").fetchSemanticsNode().boundsInRoot, "$at, $menu: the timeline has not moved")
                        assertTrue(panel.top >= way.bottom - 0.5f, "$at, $menu $moment: $panel is over the way out $way")
                        assertTrue(panel.bottom <= timeline.top + 0.5f && panel.right <= width && panel.left >= 0f, "$at, $menu $moment: $panel, the timeline at $timeline")
                        val tabs = inPanel(Role.Tab)
                        assertTrue(tabs.isNotEmpty() && tabs.all { it.left >= panel.left && it.right <= panel.right }, "$at, $menu $moment: $tabs in $panel")
                        if (menu == PlayerMenu.SPEED && touch) return
                        val list = box(MENU_LIST)
                        assertTrue(list.top >= tabs.maxOf { it.bottom } - 0.5f, "$at, $menu $moment: the list $list begins under the tabs")
                        val lines = inPanel(Role.Button) + inPanel(Role.RadioButton)
                        assertTrue(lines.all { it.top >= list.top - 0.5f && it.bottom <= list.bottom + 0.5f }, "$at, $menu $moment: $lines leave $list")
                    }
                    check("opened")
                    save("panel-${menu.name.lowercase()}-${width}x$height${if (touch) "-touch" else ""}")
                    if (menu != PlayerMenu.SPEED || !touch) {
                        // A finger on a desktop's list would make it a finger's player.
                        if (touch) onNodeWithTag(MENU_LIST).performTouchInput { swipeUp(startY = this.bottom - 4f, endY = this.top + 30f, durationMillis = 300) }
                        else onNodeWithTag(MENU_LIST).performMouseInput { moveTo(center); scroll(3f) }
                        waitForIdle()
                        if (app.playback?.menu == menu) check("scrolled")
                    }
                    runOnIdle { app.playback!!.closeMenu() }
                    waitForIdle()
                }
            }
        }
    }

    @Test
    fun theShadeReachesTheEdgesAndTheControlsStayClearOfACutout() {
        val platform = FakePlatform(systemVolume = true, fullscreenMode = FullscreenMode.LANDSCAPE)
        screen(populated(), platform, 919, 413, playerSafe = Modifier.padding(start = 40.dp, bottom = 10.dp)) { app ->
            opened(app, platform, touch = true)
            assertEquals(0f, box(TOP_SCRIM).left)
            assertEquals(Rect(0f, 413f - box(BOTTOM_SCRIM).height, 919f, 413f), box(BOTTOM_SCRIM))
            for (control in listOf(wayOut(), onNodeWithContentDescription("Timeline"), onNodeWithContentDescription("Next episode"))) assertTrue(control.fetchSemanticsNode().boundsInRoot.let { it.left >= 40f && it.bottom <= 403f })
            save("player-cutout")
        }
    }
}
