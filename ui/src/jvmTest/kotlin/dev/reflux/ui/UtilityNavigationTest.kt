package dev.reflux.ui

import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasScrollToNodeAction
import dev.reflux.ui.state.SettingsCategory
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.Key
import dev.reflux.core.input.SemanticAction
import dev.reflux.library.createProfile
import dev.reflux.ui.screens.settings
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp

/**
 * The utility area's structure (docs/product/NAVIGATION.md, sections 1 to 3; docs/product/SETTINGS.md): who is watching is the Profile
 * page's, and every setting has one home in Settings, under whose it is; on a phone, where the utility area is
 * the Profile entry alone, what it leads to is stacked above it, so Back comes back to it, with focus and place kept.
 */
@OptIn(ExperimentalTestApi::class)
class UtilityNavigationTest {
    private fun phone(block: androidx.compose.ui.test.DesktopComposeUiTest.(dev.reflux.ui.state.AppState) -> Unit) =
        screen(populated(), width = 412, height = 915, block = block)

    private fun androidx.compose.ui.test.DesktopComposeUiTest.focusedOn(text: String) =
        onAllNodes(isFocused() and hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun aPhonesProfileLeadsToSourcesAndSettingsAndBackComesBackToIt() = phone { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Profiles) }
        awaitText("Add a profile")
        for ((link, page) in listOf("Settings" to Destination.Settings, "Sources" to Destination.Sources)) {
            onNodeWithText(link).performScrollTo().performClick()
            await("$link above Profile") { app.navigator.current == page }
            assertEquals(listOf(Destination.Home, Destination.Profiles, page), app.navigator.path)
            // The way back is drawn, as on any page stacked on another.
            await("$link's Back button") { onAllNodes(hasContentDescription("Back")).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithContentDescription("Back").performClick()
            await("back on Profile from $link") { app.navigator.current == Destination.Profiles }
            // The page is as it was left: still scrolled down to the link, which is on screen.
            awaitText(link)
            val bounds = onNodeWithText(link).fetchSemanticsNode().boundsInRoot
            assertTrue(bounds.top >= 0f && bounds.bottom <= 915f, "$link is still in sight on return: $bounds")
        }
        // The system's Back (a phone's gesture) does the same, and from Profile it goes Home.
        onNodeWithText("Settings").performScrollTo().performClick()
        await("Settings") { app.navigator.current == Destination.Settings }
        assertTrue(runOnIdle { app.dispatch(SemanticAction.BACK) })
        await("Profile again") { app.navigator.current == Destination.Profiles }
        assertTrue(runOnIdle { app.dispatch(SemanticAction.BACK) })
        await("Home") { app.navigator.current == Destination.Home }
    }

    @Test
    fun aboutFromSettingsFromProfileUnwindsOneStepAtATime() = phone { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Profiles) }
        awaitText("Add a profile")
        onNodeWithText("Settings").performScrollTo().performClick()
        await("Settings") { app.navigator.current == Destination.Settings }
        repeat(3) { onRoot().performTouchInput { swipeUp(startY = 700f, endY = 250f) }; waitForIdle() }
        onNodeWithText("About").performClick()
        await("About's settings") { app.navigator.current == Destination.SettingsPage(SettingsCategory.ABOUT) }
        // The last row: scrolled to the end by hand, it is whole above the bar, and takes a tap.
        repeat(6) { onRoot().performTouchInput { swipeUp(startY = 700f, endY = 250f) }; waitForIdle() }
        val about = onNodeWithText("About Reflux").fetchSemanticsNode().boundsInRoot
        val bar = onNodeWithContentDescription("Movies").fetchSemanticsNode().boundsInRoot
        assertTrue(about.bottom <= bar.top, "About $about is clear of the bar $bar")
        onNodeWithText("About Reflux").performClick()
        await("About") { app.navigator.current == Destination.About }
        assertEquals(listOf(Destination.Home, Destination.Profiles, Destination.Settings, Destination.SettingsPage(SettingsCategory.ABOUT), Destination.About), app.navigator.path)
        for (expected in listOf(Destination.SettingsPage(SettingsCategory.ABOUT), Destination.Settings, Destination.Profiles, Destination.Home)) {
            runOnIdle { app.dispatch(SemanticAction.BACK) }
            await("back to $expected") { app.navigator.current == expected }
        }
    }

    @Test
    fun aControllerOnAPhoneComesBackToTheLinkItLeftFrom() = phone { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Profiles) }
        awaitText("Add a profile")
        val pad = ControllerFamily.XBOX
        runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, pad) }
        repeat(14) { if (!focusedOn("Sources")) { runOnIdle { app.onGamepadButton(GamepadButton.DPAD_DOWN, pad) }; waitForIdle() } }
        await("focus on the Sources link", { onAllNodes(isFocused()).fetchSemanticsNodes().map { it.config.toString() } }) { focusedOn("Sources") }
        runOnIdle { app.onGamepadButton(GamepadButton.FACE_SOUTH, pad) }
        await("Sources") { app.navigator.current == Destination.Sources }
        runOnIdle { app.onGamepadButton(GamepadButton.FACE_EAST, pad) }
        await("Profile") { app.navigator.current == Destination.Profiles }
        await("focus back on the Sources link") { focusedOn("Sources") }
    }

    @Test
    fun aKeyboardsEscapeIsBackFromWhatProfileOpened() = phone { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Profiles) }
        awaitText("Add a profile")
        onNodeWithText("Settings").performScrollTo().performClick()
        await("Settings") { app.navigator.current == Destination.Settings }
        assertTrue(runOnIdle { app.onKey(Key.ESCAPE) })
        await("Profile") { app.navigator.current == Destination.Profiles }
    }

    @Test
    fun besideASidebarTheUtilityAreaIsInTheNavigationAndItsPagesAreSections() = screen(populated()) { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Profiles) }
        awaitText("Add a profile")
        assertFalse(saysAnywhere("More"), "no links to what the sidebar already has")
        runOnIdle { app.go(Destination.Settings) }
        await("Settings") { app.navigator.current == Destination.Settings }
        assertEquals(listOf(Destination.Home, Destination.Settings), app.navigator.path, "a section from the navigation replaces the one before")
        runOnIdle { app.dispatch(SemanticAction.BACK) }
        await("Home") { app.navigator.current == Destination.Home }
    }

    @Test
    fun aTelevisionsProfilePageHasNoLinksAndItsBackGoesByTheRail() = television { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Profiles) }
        awaitText("Add a profile")
        assertFalse(saysAnywhere("More"))
        assertEquals(listOf(Destination.Home, Destination.Profiles), app.navigator.path)
    }

    @Test
    fun eachSettingHasOneHome() = screen(populated(), FakePlatform().apply { rumble = RecordingRumble(); heard = mutableListOf() }, height = 2400) { app ->
        awaitText("Recently Added")
        val all = runOnIdle { settings(app) }
        assertEquals(all.size, all.map { it.key }.toSet().size, "no key twice")
        assertEquals(all.size, all.map { it.title }.toSet().size, "and no name twice")
        // Every category's page has its own settings, each once, under whose it is, and none of another's.
        val words = mapOf(
            SettingsCategory.APPEARANCE to "Media Atmosphere", SettingsCategory.AUDIO to "First audio language", SettingsCategory.SUBTITLES to "When subtitles show",
            SettingsCategory.SOURCES to "Your sources", SettingsCategory.PRIVACY to "Clear watch history", SettingsCategory.ABOUT to "About Reflux",
        )
        for ((category, own) in words) {
            openSettings(app, category)
            awaitText(own)
            assertEquals(1, onAllNodesWithText(own).fetchSemanticsNodes().size, own)
            for (other in words.values - own) assertFalse(saysAnywhere(other), "${category.title} has \"$other\"")
            save("settings-${category.name.lowercase()}")
        }
        // The Profile page has who is watching, and no setting.
        runOnIdle { app.go(Destination.Profiles) }
        awaitText("Add a profile")
        assertEquals(1, onAllNodesWithText("Name").fetchSemanticsNodes().size)
        for (setting in words.values + listOf("Add a PIN", "More contrast", "Guests", "Home")) assertFalse(onAllNodes(hasText(setting) and androidx.compose.ui.test.hasScrollToNodeAction().not() and androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag(dev.reflux.ui.screens.PAGE_LIST))).fetchSemanticsNodes().isNotEmpty(), "the Profile page has \"$setting\"")
    }

    @Test
    fun withSeveralProfilesTheOpenOneHasNoSecondPlaceForItsSettings() = screen(populated().also { it.library.createProfile("Sam") }) { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Profiles) }
        awaitText("Add a profile")
        await("both profiles") { app.profiles.size == 2 }
        val open = app.activeProfile!!.name
        assertFalse(saysAnywhere("Manage $open"), "the open profile is not managed behind a button")
        assertTrue(saysAnywhere("Manage Sam"), "another profile is managed from its row (deleting it)")
        assertTrue(saysAnywhere("Log out of $open"))
        // Whose each setting is, is said by name over it.
        openSettings(app, SettingsCategory.APPEARANCE)
        awaitText("This profile: $open")
        assertTrue(saysAnywhere("Only for $open. Other profiles keep their own."))
        onNode(hasScrollToNodeAction() and androidx.compose.ui.test.hasTestTag(dev.reflux.ui.screens.PAGE_LIST)).performScrollToNode(hasText("Interface size"))
        awaitText("This device")
        assertTrue(saysAnywhere("The same for everyone who uses Reflux here."))
    }
}
