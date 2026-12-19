package dev.reflux.core.update

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** UPD-10 (AC-UPD-10-2): the text shown is the changelog's section for that version. */
class ChangelogTest {
    private val text = """
        # Changelog

        ## Unreleased

        - Not yet.

        ## 1.0.0 — 2026-12-20

        ### Look & Feel

        - A calmer **Home**, see [the page](https://example.test/x).
        - Wraps onto
          a second line with `code`.

        A closing paragraph.

        ## 0.9.0-beta.4 — 2026-12-13

        - Older.
    """.trimIndent()

    @Test
    fun theSectionIsFoundByItsHeadingAndIsExactlyTheTextUnderIt() {
        val section = Changelog.section(text, "1.0.0")!!
        assertTrue(section.startsWith("### Look & Feel") && section.endsWith("A closing paragraph."))
        assertNull(Changelog.section(text, "1.0"), "a version is not a prefix")
        assertNull(Changelog.section(text, "2.0.0"))
        assertEquals("- Older.", Changelog.section(text, "0.9.0-beta.4"))
    }

    @Test
    fun theBlocksAreHeadingsAndPlainItems() {
        assertEquals(
            listOf(
                WhatsNewBlock.Heading("Look & Feel"),
                WhatsNewBlock.Item("A calmer Home, see the page."),
                WhatsNewBlock.Item("Wraps onto a second line with code."),
                WhatsNewBlock.Item("A closing paragraph."),
            ),
            Changelog.blocks(Changelog.section(text, "1.0.0")!!),
        )
    }

    @Test
    fun theRepositorysOwnChangelogHasTheDevelopmentVersionsSection() {
        // The build reads this version's section into the application (desktop/app generateWhatsNew); it must exist and have items.
        val changelog = generateSequence(File("").absoluteFile) { it.parentFile }.map { File(it, "CHANGELOG.md") }.first { it.exists() }.readText()
        val section = Changelog.section(changelog, dev.reflux.core.RefluxBuild.VERSION)
        assertTrue(section != null && Changelog.blocks(section).any { it is WhatsNewBlock.Item })
    }
}
