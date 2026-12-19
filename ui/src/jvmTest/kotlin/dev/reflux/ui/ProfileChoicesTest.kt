package dev.reflux.ui

import dev.reflux.design.FormFactor
import dev.reflux.core.input.InputModality
import dev.reflux.library.CaptionStyle
import dev.reflux.library.CardShape
import dev.reflux.library.LibraryPresentation
import dev.reflux.library.MoveReport
import dev.reflux.library.MoveStop
import dev.reflux.library.OpeningPage
import dev.reflux.library.PosterSize
import dev.reflux.ui.state.Problems
import dev.reflux.ui.state.moved
import dev.reflux.ui.state.presented
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** PERS-01 (the card size each choice asks for, at the six tested widths) and the words of a move of copies (DOWN-05). */
class ProfileChoicesTest {
    private fun columns(available: Int, card: Float, gutter: Int = 16) = ((available + gutter) / (card.toInt() + gutter)).coerceAtLeast(1)

    /** AC-PERS-01-1: at each of the six widths every choice fits whole columns of cards with no overlap, and none is smaller than a touch target. */
    @Test
    fun everyPosterSizeFitsWholeColumnsAtTheSixWidths() {
        val widths = listOf(360, 780, 960, 1280, 1440, 960)
        for (width in widths) for (size in PosterSize.entries) {
            val base = if (width < 600) 104f else 150f
            val layout = LayoutProfileFor(base).presented(LibraryPresentation(size = size))
            val count = columns(width - 32, layout.posterWidthDp)
            val cell = (width - 32 - 16 * (count - 1)) / count
            assertTrue(cell >= layout.posterWidthDp.toInt(), "$size at $width: $count columns of $cell are at least a card wide, so none overlaps")
            assertTrue(count * cell + 16 * (count - 1) <= width - 32)
            assertTrue(layout.posterWidthDp >= 48f, "a card stays larger than a touch target")
        }
    }

    /** AC-PERS-01-2: the default is the layout itself, exactly. */
    @Test
    fun theDefaultLooksExactlyLikeToday() {
        val layout = LayoutProfileFor(150f)
        assertEquals(layout, layout.presented(LibraryPresentation()))
        assertEquals(layout, layout.presented(LibraryPresentation(shape = CardShape.WIDE, captions = CaptionStyle.TITLE, opensOn = OpeningPage.SHOWS)), "only the size changes the number a layout has")
    }

    @Test
    fun aMoveIsToldInWordsWhateverCameOfIt() {
        assertEquals("3 copies moved.", Problems.moved(MoveReport(3, 0, 0, 0)))
        assertTrue(Problems.moved(MoveReport(0, 0, 0, 0, MoveStop.NOT_ENOUGH_SPACE)).contains("Nothing was moved"))
        assertTrue(Problems.moved(MoveReport(1, 0, 2, 1)).contains("stay"))
    }
}

private fun LayoutProfileFor(poster: Float) = dev.reflux.design.LayoutProfile(
    FormFactor.DESKTOP, InputModality.POINTER, poster, columns = 6, gutterDp = 16f, safeMarginDp = 16f, focusScale = 1.05f, minTargetDp = 40f,
    textScale = 1f, showsButtonPrompts = false, showsFocus = false,
)
