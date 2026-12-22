package dev.reflux.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.platform.SystemFont
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.reflux.ui.theme.TABULAR_FIGURES
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.shortenedInMiddle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * UX-15: a file name or an address loses its middle, so its end stays readable (TY-13); a number that changes in place asks
 * for figures of one width (TA-01).
 */
@OptIn(ExperimentalTestApi::class, androidx.compose.ui.text.ExperimentalTextApi::class)
class FiguresAndMiddleTest {
    private val name = "Holiday-in-Cyprus-2019-final-cut-director.mkv"

    @Test
    fun aLongNameKeepsItsEndAndAShortOneIsLeftAlone() {
        val wide = { text: String -> text.length * 10 }
        assertEquals(name, shortenedInMiddle(name, 1000, wide))
        val shown = shortenedInMiddle(name, 200, wide)
        assertTrue(shown.length * 10 <= 200 && "\u2026" in shown && shown.endsWith("director.mkv") && shown.startsWith("Holid"), shown)
        assertEquals("\u2026", shortenedInMiddle(name, 10, wide))
    }

    /** The toolkit's own MiddleEllipsis is not drawn by the desktop renderer (it ended the name), which is why Text does it. */
    @Test
    fun aNameIsShortenedInTheMiddleWhereItIsDrawn() = runDesktopComposeUiTest(600, 200) {
        var layout: TextLayoutResult? = null
        setContent {
            Column {
                Box(Modifier.width(160.dp)) { Text(name, maxLines = 1, shortenInMiddle = true, onTextLayout = { layout = it }) }
            }
        }
        waitForIdle()
        val drawn = layout!!.layoutInput.text.text
        assertTrue("\u2026" in drawn && drawn.endsWith(".mkv") && drawn != name, "what is drawn: $drawn")
        assertTrue(layout!!.size.width <= 160, "it fits: ${layout!!.size}")
        // A screen reader, and a test, still get the whole name.
        onNodeWithText(name).assertExists()
    }

    @Test
    fun figuresAskForTabularDigitsAndTheDefaultFontKeepsThemOneWidth() = runDesktopComposeUiTest(600, 200) {
        var layout: TextLayoutResult? = null
        setContent { Text("12:34", figures = true, onTextLayout = { layout = it }) }
        waitForIdle()
        assertEquals(TABULAR_FIGURES, layout!!.layoutInput.style.fontFeatureSettings)
        // Reflux bundles no font: the platform's is used. This is what the desktop's does; a font without the features ignores them. Arial
        // (Liberation Sans, with the same measures, on Linux) kerns two 1s, which tabular figures alone do not stop.
        val measurer = TextMeasurer(createFontFamilyResolver(), Density(1f), LayoutDirection.Ltr)
        for (family in listOf(FontFamily.Default, FontFamily(SystemFont("Arial")))) {
            val style = TextStyle(fontFamily = family, fontFeatureSettings = TABULAR_FIGURES)
            val widths = ('0'..'9').map { measurer.measure("$it$it$it$it", style).size.width }.toSet()
            assertEquals(1, widths.size, "digits of one width in $family: $widths")
        }
    }
}
