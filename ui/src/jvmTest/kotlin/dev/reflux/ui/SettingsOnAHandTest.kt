package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import dev.reflux.library.createCollection
import dev.reflux.library.createProfile
import dev.reflux.ui.screens.PAGE_LIST
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SettingsCategory
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Settings held in a hand (B-344): every page on a phone and on a tablet, upright and on its side, from its start to its end.
 * What can be pressed is large enough for a finger, and nothing is wider than the page.
 */
@OptIn(ExperimentalTestApi::class)
class SettingsOnAHandTest {
    private val pages: List<Pair<String, Destination>> =
        SettingsCategory.entries.filter { it != SettingsCategory.SOURCES }.map { it.name.lowercase() to Destination.SettingsPage(it) } + listOf(
            "home-layout" to Destination.HomeLayout, "navigation" to Destination.NavigationLayout,
            "languages-sound" to Destination.Languages(false), "languages-subtitles" to Destination.Languages(true),
            "sources" to Destination.Sources, "profiles" to Destination.Profiles,
        )

    private fun walk(name: String, width: Int, height: Int) {
        val downloads = DownloadsWorld()
        downloads.world.library.createProfile("Sam")
        downloads.world.library.createCollection("Weekend")
        val platform = FakePlatform(offline = downloads.offline, startsWithTouch = true, fullscreenMode = dev.reflux.ui.state.FullscreenMode.NONE)
        platform.heard = mutableListOf()
        val small = mutableListOf<String>()
        screen(downloads.world, platform, width, height) { app ->
            with(downloads) { begin(app) }
            runOnIdle { app.go(Destination.Settings) }
            await("Settings") { onAllNodes(hasTestTag(PAGE_LIST)).fetchSemanticsNodes().isNotEmpty() }
            for ((page, destination) in listOf("settings" to Destination.Settings) + pages) {
                runOnIdle { if (destination is Destination.Section) app.go(destination) else app.navigator.open(destination) }
                await(page) { app.navigator.current == destination }
                mainClock.advanceTimeBy(1_000)
                waitForIdle()
                var part = 0
                var before: Any? = null
                while (part < 8) {
                    save("hand-$name-$page-$part")
                    small += tooSmall(page)
                    val now = onAllNodes(hasClickAction()).fetchSemanticsNodes().map { it.id to it.boundsInRoot.top }
                    if (now == before) break
                    before = now
                    onNodeWithTag(PAGE_LIST).performTouchInput { swipeUp(startY = bottom * 0.75f, endY = bottom * 0.2f, durationMillis = 600) }
                    mainClock.advanceTimeBy(1_500)
                    waitForIdle()
                    part++
                }
            }
        }
        assertEquals(emptyList(), small.distinct(), name)
    }

    /** What is wholly in sight, can be pressed, and is smaller than a finger needs. */
    private fun DesktopComposeUiTest.tooSmall(page: String): List<String> {
        val list = onNodeWithTag(PAGE_LIST).fetchSemanticsNode().boundsInRoot
        return onAllNodes(SemanticsMatcher("pressed") { it.config.contains(SemanticsActions.OnClick) }).fetchSemanticsNodes()
            .filter { node -> node.boundsInRoot.let { it.top > list.top && it.bottom < list.bottom && it.left >= list.left && it.right <= list.right } }
            .filter { it.size.height < 44 || it.size.width < 44 }
            .map { node -> "$page: ${node.config.getOrNull(SemanticsProperties.ContentDescription) ?: node.config.getOrNull(SemanticsProperties.Text)} ${node.size}" }
    }

    @Test fun onAPhone() = walk("phone", 412, 915)

    @Test fun onASmallPhone() = walk("small", 360, 640)

    @Test fun onAPhoneOnItsSide() = walk("phone-side", 915, 412)

    @Test fun onATablet() = walk("tablet", 777, 1164)

    @Test fun onATabletOnItsSide() = walk("tablet-side", 1164, 777)
}
