package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import dev.reflux.core.input.SemanticAction
import dev.reflux.ui.screens.SettingGroup
import dev.reflux.ui.screens.found
import dev.reflux.ui.screens.settings
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SteamChange
import dev.reflux.ui.state.SteamLibrary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** PERS-06: where each setting is, whose it is, and a search that finds it. */
@OptIn(ExperimentalTestApi::class)
class SettingsTest {
    private val steam = object : SteamLibrary {
        override fun present() = false
        override fun add() = SteamChange(false, "")
        override fun remove() = SteamChange(false, "")
    }

    private fun everything() = FakePlatform(steam = steam).apply { rumble = RecordingRumble(); heard = mutableListOf() }

    private fun DesktopComposeUiTest.open(app: AppState) {
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Settings) }
        awaitText("Interface size")
    }

    /** The settings there were before the page had groups (HOUSEHOLD-AND-PERSONALISATION-RESEARCH.md, section 12): each is in the one list. */
    @Test
    fun everySettingHasItsPlaceAndItsNameFindsItFirst() = screen(populated(), everything()) { app ->
        open(app)
        runOnIdle { app.toggleHints() }
        val all = runOnIdle { settings(app) }
        assertEquals(
            setOf(
                "profile/name", "profile/pin", "profile/home-layout", "profile/navigation", "profile/clear", "subtitles",
                "online", "ui-scale", "atmosphere", "hints", "menu-sounds", "menu-sounds-volume", "controller-rumble", "steam", "about",
            ),
            all.map { it.key }.toSet() - setOf("support-report", "interface-haptics"),
        )
        for (setting in all) assertEquals(setting.key, all.found(setting.title).first().key, "“${setting.title}” finds it first")
        for ((word, key) in listOf("text size" to "ui-scale", "vibration" to "controller-rumble", "sound" to "menu-sounds", "captions" to "subtitles", "password" to "profile/pin", "posters" to "online", "big picture" to "steam", "privacy" to "online")) {
            assertTrue(all.found(word).any { it.key == key }, "“$word” finds $key: ${all.found(word).map { it.key }}")
        }
        assertTrue(all.found("zzqx").isEmpty())
        assertTrue(all.filter { it.key.startsWith("profile/") }.all { it.group == SettingGroup.PROFILE })
    }

    @Test
    fun thePageSaysWhoseASettingIsAndKeepsAdvancedClosed() = screen(populated(), everything()) { app ->
        open(app)
        save("settings-groups")
        awaitText("This profile")
        awaitText("This device")
        onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Advanced"))
        assertTrue(!saysAnywhere("Add Reflux to Steam"), "closed until asked for")
        onNodeWithText("Advanced").performClick()
        awaitText("Add Reflux to Steam")
        assertEquals("Expanded", onNodeWithText("Advanced").fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription))
    }

    @Test
    fun aSearchSaysItsCountChangesTheSettingWhereItIsFoundAndBackClearsIt() = screen(populated(), everything()) { app ->
        open(app)
        onNode(hasSetTextAction()).performTextInput("atmosphere")
        awaitText("1 setting")
        awaitText("This device: Appearance")
        save("settings-found")
        onNodeWithText("Media Atmosphere").performClick()
        await("it to be on") { app.mediaAtmosphere }
        onNode(hasSetTextAction()).performTextReplacement("zzqx")
        awaitText("No setting matches “zzqx”.")
        // The first Back lets go of the field, as everywhere; the next clears the search.
        repeat(2) { runOnIdle { app.dispatch(SemanticAction.BACK) }; waitForIdle() }
        awaitText("This device")
        assertEquals(Destination.Settings, app.navigator.current)
    }

    /** The button that clears the search goes with it; focus is in the field, not lost. */
    @Test
    fun clearingASearchThatFoundNothingGoesBackToTheField() = screen(populated(), everything()) { app ->
        open(app)
        onNode(hasSetTextAction()).performTextInput("zzqx")
        awaitText("No setting matches “zzqx”.")
        onNodeWithText("Clear search").performClick()
        awaitText("This device")
        await("focus in the field") { onNode(hasSetTextAction()).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Focused) == true }
    }

    /** AC-PERS-06-3: down the page with a remote, the closed part opened on the way, and up again to the search. */
    @Test
    fun aRemoteReachesEveryRow() = television(populated(), FakePlatform(television = true, steam = steam).apply { rumble = RecordingRumble(); heard = mutableListOf() }) { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Settings) }
        awaitText("Online metadata & artwork")
        waitForIdle()
        fun focused(): String = onAllNodes(SemanticsMatcher("focused") { it.config.getOrNull(SemanticsProperties.Focused) == true }).fetchSemanticsNodes()
            .joinToString(" ") { node -> node.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text } + node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString(" ") }
        val met = mutableListOf(focused())
        fun go(action: SemanticAction) { runOnIdle { app.dispatch(action) }; waitForIdle(); met += focused() }
        repeat(12) {
            go(SemanticAction.NAVIGATE_DOWN)
            if (met.last().startsWith("Advanced") && met.none { "Add Reflux to Steam" in it }) go(SemanticAction.SELECT)
        }
        repeat(14) { go(SemanticAction.NAVIGATE_UP) }
        save("settings-tv")
        assertTrue(onNodeWithText("Settings").fetchSemanticsNode().boundsInRoot.top >= 0f, "up at the search, the page is at its start")
        for (row in listOf("Your settings", "Online metadata & artwork", "Interface size", "Media Atmosphere", "Menu sounds", "Controller rumble", "Advanced", "Add Reflux to Steam", "About Reflux")) {
            assertTrue(met.any { row in it }, "“$row” is reached: $met")
        }
        assertTrue(onAllNodes(hasSetTextAction()).fetchSemanticsNodes().any { it.config.getOrNull(SemanticsProperties.Focused) == true } || met.any { "Search settings" in it }, "and the search: $met")
    }

    @Test
    fun aProfilesSettingIsLedToOnItsOwnPage() {
        for ((width, height) in listOf(1440 to 900, 360 to 640)) screen(populated(), width = width, height = height) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Settings) }
            await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
            onNode(hasSetTextAction()).performTextInput("watch history")
            awaitText("Clear watch history")
            onNodeWithText("Clear watch history").performClick()
            await("the profile page") { app.navigator.current == Destination.Profiles && app.profileSettingAsked == null }
            waitForIdle()
            val row = onNodeWithText("Clear watch history").fetchSemanticsNode().boundsInRoot
            assertTrue(row.top >= 0f && row.bottom <= height, "in sight: $row")
        }
    }
}
