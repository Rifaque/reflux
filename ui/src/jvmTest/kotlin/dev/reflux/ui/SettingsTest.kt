package dev.reflux.ui

import dev.reflux.ui.state.SettingsCategory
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
import androidx.compose.ui.test.isFocused
import dev.reflux.ui.screens.SettingScope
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
        awaitText("Appearance")
    }

    /** The settings there were before the page had groups (docs/product/SETTINGS.md): each is in the one list. */
    @Test
    fun everySettingHasItsPlaceAndItsNameFindsItFirst() = screen(populated(), everything()) { app ->
        open(app)
        runOnIdle { app.toggleHints() }
        val all = runOnIdle { settings(app) }
        assertEquals(
            setOf(
                "name", "pin", "home-layout", "navigation", "collections-page", "next-episode", "clear", "subtitles", "look-presentation", "hero-interval", "look-contrast", "look-motion",
                "lang-audio-1", "lang-subs-1", "lang-when", "lang-captions", "sources", "guests", "ask-at-start", "source-guests",
                "online", "ui-scale", "atmosphere", "hints", "menu-sounds", "menu-sounds-volume", "controller-rumble", "steam", "about",
            ),
            all.map { it.key }.toSet() - setOf("support-report", "interface-haptics"),
        )
        for (setting in all) assertEquals(setting.key, all.found(setting.title).first().key, "“${setting.title}” finds it first")
        for ((word, key) in listOf("text size" to "ui-scale", "vibration" to "controller-rumble", "sound" to "menu-sounds", "captions" to "subtitles", "password" to "pin", "posters" to "look-presentation", "big picture" to "steam", "privacy" to "online")) {
            assertTrue(all.found(word).any { it.key == key }, "“$word” finds $key: ${all.found(word).map { it.key }}")
        }
        assertTrue(all.found("zzqx").isEmpty())
        // Whose each is: what is kept for the profile is the profile's, wherever it stands.
        assertEquals(
            setOf("name", "pin", "home-layout", "navigation", "collections-page", "next-episode", "clear", "subtitles", "atmosphere", "look-presentation", "hero-interval", "look-contrast", "look-motion", "lang-audio-1", "lang-subs-1", "lang-when", "lang-captions"),
            all.filter { it.scope == SettingScope.PROFILE }.map { it.key }.toSet(),
        )
    }

    /** The categories there are for this device, each led to and come back from, with focus where it was left. */
    @Test
    fun eachCategoryIsAPageAndBackComesBackToItsRow() = television(populated(), FakePlatform(television = true, steam = steam).apply { rumble = RecordingRumble(); heard = mutableListOf() }) { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Settings) }
        awaitText("Appearance")
        assertTrue(!saysAnywhere("Notifications"), "a category with nothing for this device is not shown")
        val offered = runOnIdle { settings(app) }.filter { it.onPage || it.key == "about" }.map { it.category }.distinct().sorted()
        for (category in offered) {
            fun on() = onAllNodes(isFocused() and hasText(category.title)).fetchSemanticsNodes().isNotEmpty()
            repeat(12) { if (!on()) { runOnIdle { app.dispatch(SemanticAction.NAVIGATE_DOWN) }; waitForIdle() } }
            assertTrue(on(), "${category.title} is reached")
            runOnIdle { app.dispatch(SemanticAction.SELECT) }
            await("${category.title}'s page") { app.navigator.current == Destination.SettingsPage(category) }
            waitForIdle()
            save("settings-tv-${category.name.lowercase()}")
            runOnIdle { app.dispatch(SemanticAction.BACK) }
            await("back on ${category.title}'s row") { app.navigator.current == Destination.Settings && on() }
        }
    }

    /** The formats a receiver decodes are one closed part of Audio, with what it is for said before it is opened. */
    @Test
    fun soundForAReceiverIsGroupedExplainedAndClosed() = screen(populated(), everything().apply { offersPassthroughChoice = true }, height = 1600) { app ->
        awaitText("Recently Added")
        openSettings(app, SettingsCategory.AUDIO)
        awaitText("Sound for a receiver")
        assertTrue(!saysAnywhere("Pass Dolby"), "closed until asked for")
        onNodeWithText("Sound for a receiver").performClick()
        await("the formats") { saysAnywhere("Off until you turn it on.") }
        assertTrue(onAllNodes(hasText("turn on only the formats it lists", substring = true)).fetchSemanticsNodes().isNotEmpty())
        save("settings-audio-receiver")
        for (format in dev.reflux.core.playback.PassthroughPolicy.OFFERED) assertTrue(saysAnywhere("Pass ${dev.reflux.ui.state.PictureMenu.formatName(format)} to the receiver"), "$format")
    }

    @Test
    fun aSearchSaysItsCountChangesTheSettingWhereItIsFoundAndBackClearsIt() = screen(populated(), everything()) { app ->
        open(app)
        onNode(hasSetTextAction()).performTextInput("atmosphere")
        awaitText("1 setting")
        awaitText("Appearance  ·  This profile")
        save("settings-found")
        onNodeWithText("Media Atmosphere").performClick()
        await("it to be on") { app.mediaAtmosphere }
        onNode(hasSetTextAction()).performTextReplacement("zzqx")
        awaitText("No setting matches “zzqx”.")
        // The first Back lets go of the field, as everywhere; the next clears the search.
        repeat(2) { runOnIdle { app.dispatch(SemanticAction.BACK) }; waitForIdle() }
        awaitText("Appearance")
        assertEquals(Destination.Settings, app.navigator.current)
    }

    /** The button that clears the search goes with it; focus is in the field, not lost. */
    @Test
    fun clearingASearchThatFoundNothingGoesBackToTheField() = screen(populated(), everything()) { app ->
        open(app)
        onNode(hasSetTextAction()).performTextInput("zzqx")
        awaitText("No setting matches “zzqx”.")
        onNodeWithText("Clear search").performClick()
        awaitText("Appearance")
        await("focus in the field") { onNode(hasSetTextAction()).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Focused) == true }
    }

    /** AC-PERS-06-3: down a category's page with a remote and up again; and the search over the categories. */
    @Test
    fun aRemoteReachesEveryRow() = television(populated(), FakePlatform(television = true, steam = steam).apply { rumble = RecordingRumble(); heard = mutableListOf() }) { app ->
        awaitText("Recently Added")
        val expected = mapOf(
            SettingsCategory.APPEARANCE to listOf("Home", "Navigation", "Media Atmosphere", "More contrast", "Less motion", "Interface size", "Controller rumble"),
            SettingsCategory.AUDIO to listOf("Audio languages", "Menu sounds", "Menu sounds volume"),
            SettingsCategory.SUBTITLES to listOf("Subtitle languages", "Captions for the hard of hearing", "Subtitle appearance"),
            SettingsCategory.PRIVACY to listOf("Clear watch history", "Online metadata & artwork", "Guests", "Ask who is watching at start"),
            SettingsCategory.INTEGRATIONS to listOf("Add Reflux to Steam"),
            SettingsCategory.ABOUT to listOf("Help and feedback", "Copyright and license"),
        )
        fun focused(): String = onAllNodes(SemanticsMatcher("focused") { it.config.getOrNull(SemanticsProperties.Focused) == true }).fetchSemanticsNodes()
            .joinToString(" ") { node -> node.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text } + node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString(" ") }
        for ((category, rows) in expected) {
            openSettings(app, category)
            waitForIdle()
            val met = mutableListOf(focused())
            repeat(20) { runOnIdle { app.dispatch(SemanticAction.NAVIGATE_DOWN) }; waitForIdle(); met += focused() }
            for (row in rows) assertTrue(met.any { row in it }, "“$row” is reached: $met")
            repeat(22) { runOnIdle { app.dispatch(SemanticAction.NAVIGATE_UP) }; waitForIdle() }
            assertTrue(onAllNodes(hasText(category.title)).fetchSemanticsNodes().any { it.boundsInRoot.top >= 0f }, "up again, ${category.title} is at its start")
        }
        runOnIdle { app.go(Destination.Settings) }
        awaitText("Appearance")
        waitForIdle()
        runOnIdle { app.dispatch(SemanticAction.NAVIGATE_UP) }
        waitForIdle()
        assertTrue(onAllNodes(hasSetTextAction()).fetchSemanticsNodes().any { it.config.getOrNull(SemanticsProperties.Focused) == true } || "Search settings" in focused(), "and the search: ${focused()}")
    }

    /** The name is part of who is watching, on the Profile page: a search leads there. */
    @Test
    fun aProfilesSettingIsLedToOnItsOwnPage() {
        for ((width, height) in listOf(1440 to 900, 360 to 640)) screen(populated(), width = width, height = height) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Settings) }
            await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
            onNode(hasSetTextAction()).performTextInput("rename")
            awaitText("Rename this profile, on your profile page")
            onNodeWithText("Name").performClick()
            await("the profile page") { app.navigator.current == Destination.Profiles && app.profileSettingAsked == null }
            waitForIdle()
            val row = onNodeWithText("Name").fetchSemanticsNode().boundsInRoot
            assertTrue(row.top >= 0f && row.bottom <= height, "in sight: $row")
        }
    }
}
