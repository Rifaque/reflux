package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.toSize
import dev.reflux.library.FolderSuggestion
import kotlinx.coroutines.runBlocking
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import dev.reflux.core.input.Key
import dev.reflux.core.offline.FinishedPolicy
import dev.reflux.library.CaptionStyle
import dev.reflux.library.CardShape
import dev.reflux.library.PosterSize
import dev.reflux.library.createProfile
import dev.reflux.library.libraryPresentation
import dev.reflux.ui.screens.PAGE_LIST
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SettingsCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Settings' pages as Beta 6 draws them: cards, pictured choices, languages on a page of their own, and what went elsewhere. */
@OptIn(ExperimentalTestApi::class)
class SettingsPagesUiTest {
    private fun DesktopComposeUiTest.there(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.focusedOn(text: String) = onAllNodes(isFocused() and (hasText(text) or hasContentDescription(text))).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.chosen(text: String) = onNodeWithText(text).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Selected) == true

    @Test
    fun eachWayALibraryCanLookIsAPictureThatIsChosen() {
        val world = populated()
        screen(world, height = 1200) { app ->
            awaitText("Recently Added")
            openSettings(app, SettingsCategory.APPEARANCE)
            await("the choices") { there("Poster size") && chosen("Medium") }
            fun now() = world.library.libraryPresentation()
            onNodeWithText("Large").performScrollTo().performClick()
            await("large") { now().size == PosterSize.LARGE && chosen("Large") && !chosen("Medium") }
            onNodeWithText("Wide").performScrollTo().performClick()
            await("wide") { now().shape == CardShape.WIDE && chosen("Wide") }
            // All the ways a caption can be stay offered.
            for ((words, style) in listOf("Title" to CaptionStyle.TITLE, "When pointed at" to CaptionStyle.NONE_ON_HOVER, "Title and year" to CaptionStyle.TITLE_AND_YEAR)) {
                onNodeWithText(words).performScrollTo().performClick()
                await(words) { now().captions == style && chosen(words) }
            }
        }
    }

    @Test
    fun languagesArePutInOrderOnAPageOfTheirOwn() {
        val world = populated()
        screen(world, height = 1200) { app ->
            awaitText("Recently Added")
            openSettings(app, SettingsCategory.AUDIO)
            awaitText("The device's languages")
            onNodeWithText("Audio languages").performClick()
            await("the page") { app.navigator.current == Destination.Languages(subtitles = false) && there("In this order") }
            onNodeWithText("Japanese").performClick()
            await("one") { app.playbackLanguages.audio == listOf("ja") }
            onNodeWithText("English").performScrollTo().performClick()
            await("two") { app.playbackLanguages.audio == listOf("ja", "en") }
            save("settings-languages")
            onNodeWithContentDescription("Move English up").performScrollTo().performClick()
            await("English first") { app.playbackLanguages.audio == listOf("en", "ja") }
            onNode(hasText("German") and tickable).performScrollTo().performClick()
            await("three") { app.playbackLanguages.audio == listOf("en", "ja", "de") }
            assertTrue(there("3 at most."))
            onNode(hasText("Korean") and tickable).performScrollTo().performClick()
            waitForIdle()
            assertEquals(listOf("en", "ja", "de"), app.playbackLanguages.audio, "a fourth pushes none out")
            onNode(hasText("Japanese") and tickable).performScrollTo().performClick()
            await("taken out, the gap closed") { app.playbackLanguages.audio == listOf("en", "de") }
            assertTrue(app.playbackLanguages.subtitles.isEmpty(), "the subtitles' are their own")
            runOnIdle { app.navigator.back() }
            awaitText("English, then German")
            onNodeWithText("Use the device's languages").performClick()
            await("as before") { app.playbackLanguages.isDefault }
        }
    }

    private val tickable = SemanticsMatcher("can be ticked") { it.config.getOrNull(SemanticsProperties.ToggleableState).let { state -> state == ToggleableState.On || state == ToggleableState.Off } }

    @Test
    fun aRemoteChoosesALanguageAndComesBackToItsRow() = television(populated()) { app ->
        awaitText("Recently Added")
        openSettings(app, SettingsCategory.SUBTITLES)
        await("focus on the row") { focusedOn("Subtitle languages") }
        remote(app, Key.DPAD_CENTER)
        await("the page, on its first language") { app.navigator.current == Destination.Languages(subtitles = true) && focusedOn("Arabic") }
        remote(app, Key.ARROW_DOWN)
        remote(app, Key.DPAD_CENTER)
        await("Chinese, with focus still on it") { app.playbackLanguages.subtitles == listOf("zh") && focusedOn("Chinese") }
        save("settings-tv-languages")
        remote(app, Key.BACK)
        await("back on the row, which says so") { focusedOn("Subtitle languages") && there("Chinese") }
    }

    /** Settings has no Sources of its own: the search leads there, and who sees which source is with the device's people, one step from Sources. */
    @Test
    fun sourcesAreInTheNavigationAndWhoSeesThemIsUnderPrivacy() {
        val world = populated().also { it.library.createProfile("Sam") }
        screen(world, height = 700) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Settings) }
            awaitText("Appearance")
            assertEquals(1, onAllNodesWithText("Sources").fetchSemanticsNodes().size, "only the sidebar's")
            onNode(hasSetTextAction()).performTextInput("folder")
            awaitText("Your sources")
            onNodeWithText("Your sources").performClick()
            await("Sources") { app.navigator.current == Destination.Sources }
            awaitText("Who sees which source")
            save("sources-who-sees")
            onNodeWithText("Who sees which source").performScrollTo().performClick()
            await("Privacy") { (app.navigator.current as? Destination.SettingsPage)?.category == SettingsCategory.PRIVACY }
            await("at the sources guests see") {
                onAllNodesWithText("Sources guests see").fetchSemanticsNodes().any { it.boundsInRoot.top in 0f..650f }
            }
            runOnIdle { app.navigator.back() }
            await("Sources again") { app.navigator.current == Destination.Sources }
        }
        // Nobody to choose for: no way to a page that has nothing about it.
        screen(populated()) { app ->
            awaitText("Recently Added")
            runOnIdle { app.setGuestOffered(false); app.go(Destination.Sources) }
            awaitText("Add media")
            assertFalse(there("Who sees which source"))
        }
    }

    /** B-306: the page of downloads' settings is drawn whole, so nothing moves under a finger. */
    @Test
    fun downloadsSettingsAreThereAllAtOnceAndSayWhoseTheyAre() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform, height = 1500) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val all = listOf("Keep what's next ready", "When you've watched a copy", "Storage for automatic downloads", "Offline")
            mainClock.autoAdvance = false
            runOnUiThread { app.go(Destination.Settings); app.navigator.open(Destination.SettingsPage(SettingsCategory.DOWNLOADS)) }
            val seen = mutableSetOf<List<String>>()
            val end = System.nanoTime() + 20_000_000_000
            while (all.any { !there(it) } && System.nanoTime() < end) {
                mainClock.advanceTimeByFrame()
                seen += all.filter { there(it) }
                Thread.sleep(2)
            }
            assertEquals(setOf(emptyList(), all), seen + setOf(emptyList()), "none of them, then every one")
            mainClock.autoAdvance = true
            waitForIdle()
            assertTrue(there("What two profiles keep is stored once"))
            save("settings-downloads")
            onNodeWithText("Ask me").performScrollTo().performClick()
            await("chosen") { chosen("Ask me") }
            assertFalse(there("Room for what Reflux keeps"))
        }
    }

    /** B-355: where copies are kept stood against the edge of its card. Everything in it is as far in as in the card after it, at every size. */
    @Test
    fun whereCopiesAreKeptIsInsetAsItsNeighbors() {
        val sizes = ReviewSize.entries.filter { !it.television }.map { Triple(it.name.lowercase(), it.width, it.height) } + Triple("small_tablet_upright", 600, 960) + Triple("large_tablet_upright", 800, 1280)
        for ((name, width, height) in sizes) {
            val downloads = DownloadsWorld(folders = listOf(FolderSuggestion("D:", "D:"), FolderSuggestion("Media drive", "E:")))
            screen(downloads.world, downloads.platform, width, height) { app ->
                with(downloads) { begin(app) }
                runBlocking { downloads.offline.enqueue(downloads.offline.planFor(listOf(downloads.ronin))) }
                openSettings(app, SettingsCategory.DOWNLOADS)
                fun DesktopComposeUiTest.at(words: String) = onAllNodesWithText(words, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.let { Rect(it.positionInRoot, it.size.toSize()) }
                fun DesktopComposeUiTest.to(words: String) = await(words) { runCatching { onNodeWithTag(PAGE_LIST).performScrollToNode(hasAnyDescendant(hasText(words)) or hasText(words)) }.isSuccess && at(words) != null }
                to("Where your copies are now")
                mainClock.advanceTimeBy(1_000); waitForIdle()
                save("downloads-folder-$name")
                val heading = at("Where copies are kept")!!
                val field = at("A folder on another drive")!!
                val button = at("Use this folder")!!
                val page = onNodeWithTag(PAGE_LIST).fetchSemanticsNode().boundsInRoot
                for (words in listOf("New copies go to", "Another folder", "Where your copies are now", "On this device, where Reflux keeps them")) assertEquals(heading.left, at(words)!!.left, 1f, "$words at $name")
                assertTrue(button.top >= field.bottom || button.left >= field.right, "apart at $name: $button and $field")
                assertTrue(field.width >= 150f, "a path can be read at $name: $field")
                assertTrue(button.right <= page.right - 14f, "inside at $name: $button in $page")
                to("Offline")
                assertEquals(heading.left, at("Offline")!!.left, 1f, "as its neighbor at $name")
                save("downloads-folder-end-$name")
            }
        }
    }

    /** Pictures of every page at the review sizes, looked at by eye; and nothing on any of them is wider than its page. */
    @Test
    fun everyPageIsReadableAtEverySize() {
        for (size in ReviewSize.entries) {
            val downloads = DownloadsWorld()
            val platform = if (size.television) downloads.tvPlatform() else downloads.platform
            platform.rumble = RecordingRumble()
            platform.heard = mutableListOf()
            screen(downloads.world, platform, size.width, size.height, density = size.density) { app ->
                with(downloads) { begin(app) }
                for (category in listOf(SettingsCategory.APPEARANCE, SettingsCategory.AUDIO, SettingsCategory.DOWNLOADS, SettingsCategory.PRIVACY, SettingsCategory.ABOUT)) {
                    openSettings(app, category)
                    mainClock.advanceTimeBy(1_000)
                    waitForIdle()
                    save("settings-${category.name.lowercase()}-${size.name.lowercase()}")
                    val page = onNodeWithTag(PAGE_LIST).fetchSemanticsNode().boundsInRoot
                    onAllNodes(isFocused().let { SemanticsMatcher("has words") { node -> node.config.getOrNull(SemanticsProperties.Text) != null } }).fetchSemanticsNodes()
                        .filter { it.boundsInRoot.overlaps(page) && it.boundsInRoot.left >= page.left }.forEach { assertTrue(it.boundsInRoot.right <= page.right + 1f, "$category at $size: ${it.config.getOrNull(SemanticsProperties.Text)}") }
                }
            }
        }
    }
}
