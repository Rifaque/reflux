package dev.reflux.ui

import dev.reflux.ui.state.SettingsCategory
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key as ComposeKey
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import dev.reflux.core.BuildIdentity
import dev.reflux.core.RefluxBuild
import dev.reflux.core.input.Key
import dev.reflux.ui.legal.NoticeTarget
import dev.reflux.ui.legal.Notices
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import java.io.File
import kotlin.test.Test
import org.junit.Assume.assumeFalse
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The About page and the legal pages behind it: which build this is, who is credited and how, what Reflux
 * sends where, and every third-party license, reachable with a pointer, a keyboard, and a remote, and back.
 */
@OptIn(ExperimentalTestApi::class)
class AboutUiTest {
    private fun DesktopComposeUiTest.shows(text: String, substring: Boolean = false) =
        onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty()

    private fun DesktopComposeUiTest.focusedText(): String? = runCatching {
        onNode(isFocused()).fetchSemanticsNode().let { node ->
            (node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
                node.children.flatMap { child -> child.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }).joinToString(" ")
        }
    }.getOrNull()

    private fun DesktopComposeUiTest.awaitFocusOn(text: String) =
        await("focus on \"$text\"", { focusedText() }) { onAllNodes(isFocused() and hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }

    private fun DesktopComposeUiTest.openAbout(app: AppState) {
        runOnIdle { app.navigator.open(Destination.About) }
        awaitText("Privacy")
    }

    @Test
    fun aboutIsReachedFromSettingsAndSaysWhichBuildThisIs() {
        for ((width, height) in listOf(1440 to 900, 412 to 915)) screen(populated(), width = width, height = height) { app ->
            awaitText("Recently Added")
            // About is in the utility area, under Settings (docs/product/NAVIGATION.md, section 1).
            openSettings(app, SettingsCategory.ABOUT)
            // The version alone on the way there; the build on the page.
            awaitText("Version ${RefluxBuild.VERSION}, privacy, help, licenses, and credits")
            onNodeWithText("About Reflux").performScrollTo().performClick()
            awaitText("Version ${RefluxBuild.VERSION} (8bd4bba)")
            assertEquals(Destination.About, app.navigator.current)
            // Settings stays the destination the viewer is in.
            assertEquals(Destination.Settings, app.navigator.highlighted)
            save("about-${width}x$height")
            runOnIdle { app.navigator.back() }
            awaitText("About Reflux")
            assertEquals(Destination.SettingsPage(SettingsCategory.ABOUT), app.navigator.current)
        }
    }

    @Test
    fun theVersionIsTheOneTheBuildDeclaresAndAModifiedTreeSaysSo() {
        screen(populated(), FakePlatform(build = BuildIdentity(commit = "abc1234", modified = true))) { app ->
            openAbout(app)
            awaitText("Version ${RefluxBuild.VERSION} (abc1234, modified)")
        }
        // Where the build could not tell its commit, the version stands alone.
        screen(populated(), FakePlatform(build = BuildIdentity())) { app ->
            openAbout(app)
            awaitText("Version ${RefluxBuild.VERSION}")
        }
    }

    @Test
    fun theMetadataProviderIsCreditedAsItsTermsAsk() = screen(populated()) { app ->
        openAbout(app)
        // Word for word, as Trakt's API use policy asks, on the About page.
        awaitText("Reflux uses Trakt but is not endorsed or certified by Trakt.")
        assertTrue(shows("Titles, artwork, and details come from Trakt (trakt.tv)."))
        // No Trakt mark: the logo is optional, and Reflux draws none of Trakt's marks.
        assertEquals(0, onAllNodesWithContentDescription("Trakt", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertTrue(shows("Reflux sends Trakt their titles, never where your files are", substring = true), "the privacy note says what Trakt is sent")
        assertTrue(shows("\"Online metadata & artwork\" in Settings turns it off", substring = true))
        assertFalse(shows("TMDB", substring = true))
    }

    @Test
    fun withoutAProviderNothingIsCreditedOrClaimed() = screen(TestWorld(metadata = false)) { app ->
        openAbout(app)
        assertFalse(shows("Trakt", substring = true))
        assertTrue(shows("Reflux has no account", substring = true))
    }

    @Test
    fun theNoticesAreThoseOfThisBuild() {
        // Tall enough for the whole list: a lazy list composes only what is on screen.
        screen(populated(), FakePlatform(notices = NoticeTarget.DESKTOP), height = 2400) { app ->
            runOnIdle { app.navigator.open(Destination.Notices) }
            awaitText("Skia")
            assertTrue(shows("mpv (libmpv)") && shows("FFmpeg") && shows("Java Native Access (JNA)"))
            assertFalse(shows("AndroidX Media3") || shows("OkHttp and Okio"))
            save("notices-desktop")
        }
        screen(populated(), FakePlatform(notices = NoticeTarget.ANDROID), height = 2400) { app ->
            runOnIdle { app.navigator.open(Destination.Notices) }
            awaitText("AndroidX Media3")
            assertTrue(shows("OkHttp and Okio") && shows("Bouncy Castle"))
            // FFmpeg's sound decoders are in no Android build that is given to anyone (B-230), so nothing says they are.
            assertFalse(shows("FFmpeg", substring = true) || shows("Skia") || shows("mpv (libmpv)"))
        }
    }

    @Test
    fun aLicenseIsShownAsItIs() = screen(populated()) { app ->
        runOnIdle { app.navigator.open(Destination.Notice("Bouncy Castle")) }
        awaitText("MIT")
        await("its text") { shows("Copyright (c) 2000-2026 The Legion of the Bouncy Castle Inc.", substring = true) }
        save("notice-bouncy-castle")
        // libmpv is in the Windows build (with its LGPL text and source offer) and the distribution's on Linux: both said.
        runOnIdle { app.navigator.open(Destination.Notice("mpv (libmpv)")) }
        await("the LGPL text") { shows("GNU LESSER GENERAL PUBLIC LICENSE", substring = true) }
        assertTrue(shows("On Windows, Reflux includes libmpv-2.dll", substring = true))
        assertTrue(shows("On Linux, Reflux uses the libmpv your distribution installs.", substring = true))
    }

    @Test
    fun refluxIsFreeSoftwareUnderTheGplAndItsOwnTermsStandApartFromTheThirdParties() = screen(populated(), height = 2400) { app ->
        val notice = assertNotNull(Notices.refluxLicense)
        // Reflux's NOTICE first, then the GNU GPL version 3 whole: the license is the one the repository states.
        assertTrue(notice.startsWith("Copyright © 2026 RSX Develops"), notice.take(80))
        assertTrue("either version 3 of the License, or (at your option) any later version" in notice, "the notice says GPL-3.0-or-later")
        assertTrue("GNU GENERAL PUBLIC LICENSE" in notice && "Version 3, 29 June 2007" in notice, "the license itself follows")
        assertTrue("https://github.com/Rifaque/reflux" in notice, "where the source is")
        assertTrue("section 7, item e" in notice, "no right to the name or the logo")
        // The copyright line is Reflux's, never the Free Software Foundation's from the license text below it.
        assertEquals("Copyright © 2026 RSX Develops", Notices.refluxCopyright)
        openAbout(app)
        // The copyright with the build, and Reflux's own terms a row of their own, before the software it is built with.
        assertTrue(shows("Copyright © 2026 RSX Develops"))
        assertFalse(shows("Free Software Foundation", substring = true), "the license's own copyright is not shown as Reflux's")
        // The maker is read in its place within the one identity stop, after the product: as text, not as an image
        // description that a merged stop would announce before "Reflux".
        val identity = onNode(hasText("Made by RSX Develops"), useUnmergedTree = false).fetchSemanticsNode()
        assertEquals("Reflux", identity.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text)
        assertTrue(identity.config.getOrNull(SemanticsProperties.ContentDescription).isNullOrEmpty(), "no image description leads the stop")
        val own = onNode(hasText("Copyright and license") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)).fetchSemanticsNode()
        val others = onNode(hasText("Third-party software") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)).fetchSemanticsNode()
        assertTrue(own.boundsInRoot.bottom <= others.boundsInRoot.top, "Reflux's own row comes first")
        assertTrue(shows("Free software · GPL-3.0-or-later"))
        assertFalse(shows("proprietary", substring = true), "no proprietary wording is left")
        onNodeWithText("Copyright and license").performClick()
        await("the notice") { shows("Reflux is free software: you can redistribute it and/or modify it", substring = true) }
        assertTrue(shows("GPL-3.0-or-later"), "the page names its license, as each third party's page does")
        assertTrue(shows("nothing in this notice changes or restricts them", substring = true), "third-party licenses stay their own")
        await("the license itself, after the notice") { shows("Preamble", substring = true) }
        save("about-license")
        // The third-party list is the third parties': Reflux is not among them, and each keeps its own license.
        runOnIdle { app.navigator.open(Destination.Notices) }
        awaitText("Kotlin and kotlinx libraries")
        assertTrue(shows("which Reflux's own copyright does not change", substring = true))
        assertTrue(Notices.components(NoticeTarget.DESKTOP).none { it.name == "Reflux" || "RSX Develops" in it.license })
    }

    @Test
    fun aKeyboardGoesInAndComesBackToWhereItWas() = screen(populated()) { app ->
        // In the headless Linux run (the tools/ci container, CI's Ubuntu job) the first arrow focuses nothing here, as
        // since M2P, cause not yet found; it passes on Windows and the real-window keyboard tests pass on Linux.
        // Skipped there and said so, not failed: VERIFICATION.md, M7; ROADMAP.md, M8 (carried).
        assumeFalse("headless Linux: the first arrow focuses nothing (VERIFICATION.md, M7)", System.getProperty("os.name") == "Linux" && System.getenv("REFLUX_REQUIRE_ENGINE_TESTS") == "true")
        openAbout(app)
        // The first arrow starts on the page's first stop: who and what this is.
        runOnIdle { app.onKey(Key.ARROW_DOWN) }
        awaitFocusOn("Version ${RefluxBuild.VERSION}")
        repeat(3) { runOnIdle { app.onKey(Key.ARROW_DOWN) } }
        awaitFocusOn("Copyright and license")
        runOnIdle { app.onKey(Key.ARROW_DOWN) }
        awaitFocusOn("Third-party software")
        onNode(isFocused()).performKeyInput { pressKey(ComposeKey.Enter) }
        await("the notices") { app.navigator.current == Destination.Notices }
        runOnIdle { app.onKey(Key.ARROW_DOWN) }
        awaitFocusOn("Kotlin and kotlinx libraries")
        runOnIdle { app.onKey(Key.ARROW_DOWN) }
        awaitFocusOn("JetBrains Java Annotations")
        onNode(isFocused()).performKeyInput { pressKey(ComposeKey.Enter) }
        await("its notice") { app.navigator.current == Destination.Notice("JetBrains Java Annotations") }
        runOnIdle { app.onKey(Key.ARROW_DOWN) }
        awaitFocusOn("Apache License")
        // Escape goes back a page at a time, each time to the control that led on.
        runOnIdle { app.onKey(Key.ESCAPE) }
        awaitFocusOn("JetBrains Java Annotations")
        runOnIdle { app.onKey(Key.ESCAPE) }
        awaitFocusOn("Third-party software")
    }

    @Test
    fun aRemoteReadsALicenseLongerThanTheScreenAndFindsItsWayBack() = television { app ->
        awaitText("Recently Added")
        openSettings(app, SettingsCategory.ABOUT)
        awaitText("About Reflux")
        // Down the settings page to Reflux itself.
        repeat(12) { if (focusedText()?.contains("About Reflux") != true) remote(app, Key.ARROW_DOWN) }
        awaitFocusOn("About Reflux")
        remote(app, Key.DPAD_CENTER)
        // A television arrives on the page's first stop, not on the navigation above it.
        awaitFocusOn("Version ${RefluxBuild.VERSION}")
        repeat(4) { remote(app, Key.ARROW_DOWN) }
        awaitFocusOn("Third-party software")
        remote(app, Key.DPAD_CENTER)
        awaitFocusOn("Kotlin and kotlinx libraries")
        remote(app, Key.DPAD_CENTER)
        awaitFocusOn("Apache License")
        // Paragraph by paragraph through the Apache License, every stop on screen and inside the safe area.
        val seen = mutableListOf<String>()
        repeat(40) {
            remote(app, Key.ARROW_DOWN)
            val focused = onNode(isFocused()).fetchSemanticsNode().boundsInRoot.onCanvas()
            assertTrue(focused.top >= 0f && focused.bottom <= TV_HEIGHT.toFloat(), "the focused paragraph is on screen: $focused")
            assertTrue(focused.left >= 0f && focused.right <= TV_WIDTH.toFloat(), "and inside the screen's width: $focused")
            seen += focusedText().orEmpty()
        }
        assertTrue(seen.distinct().size >= 30, "focus moved through the text: ${seen.distinct().size} paragraphs")
        assertTrue(seen.any { "Grant of Copyright License" in it }, "it reached the license's terms")
        save("tv-license")
        // Back, a page at a time, to the control each page was left by.
        remote(app, Key.BACK)
        awaitFocusOn("Kotlin and kotlinx libraries")
        remote(app, Key.BACK)
        awaitFocusOn("Third-party software")
        remote(app, Key.BACK)
        awaitFocusOn("About Reflux")
        assertEquals(Destination.SettingsPage(SettingsCategory.ABOUT), app.navigator.current)
    }

    @Test
    fun theLegalPagesReadWellToAssistiveTechnology() = screen(populated()) { app ->
        openAbout(app)
        val headings = onAllNodes(isHeading(), useUnmergedTree = true).fetchSemanticsNodes().flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { text -> text.text } }
        assertTrue("Reflux" in headings && "Privacy" in headings, "headings: $headings")
        // A row that leads on is a button with its words as its name.
        val row = onNode(hasText("Third-party software") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)).fetchSemanticsNode()
        assertNotNull(row)
        // While the page gives way to the next, only one of them is there to be read.
        mainClock.autoAdvance = false
        runOnUiThread { app.navigator.open(Destination.Notices) }
        mainClock.advanceTimeBy(64)
        assertFalse(shows("Privacy"), "About, leaving, is not read out")
        assertTrue(shows("Third-party software"), "the notices, arriving, are")
        mainClock.autoAdvance = true
        awaitText("Kotlin and kotlinx libraries")
    }

    @Test
    fun everyNoticeHasItsTexts() {
        for (target in NoticeTarget.entries) {
            val components = Notices.components(target)
            assertTrue(components.size > 10, "$target lists its components")
            for (component in components) for (file in component.texts) {
                assertNotNull(Notices.text(file), "${component.name}: $file")
            }
        }
        // Reflux's own notice and license are the repository's, word for word: NOTICE, then LICENSE (the GPL, unmodified).
        assertEquals(File("../NOTICE").readText().trim() + "\n\n" + File("../LICENSE").readText().trim(), assertNotNull(Notices.refluxLicense))
    }

    @Test
    fun aLicenseReflowsWithoutChangingAWord() {
        val text = "Licensed under the Apache License, Version 2.0 (the \"License\");\nyou may not use this file except\r\nin compliance with the License.\n\n   \n  2. Grant   of Copyright License.\n"
        assertEquals(
            listOf("Licensed under the Apache License, Version 2.0 (the \"License\"); you may not use this file except in compliance with the License.", "2. Grant of Copyright License."),
            Notices.paragraphs(text),
        )
        val apache = assertNotNull(Notices.text("apache-2.0.txt"))
        val words = { s: String -> s.split(Regex("\\s+")).filter(String::isNotEmpty) }
        assertEquals(words(apache), Notices.paragraphs(apache).flatMap(words))
    }

    private fun Rect.onCanvas() = Rect(left / 2f, top / 2f, right / 2f, bottom / 2f)
}
