package dev.reflux.core.playback

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A profile's subtitle style (RC 1 Part 2, J): kept as text, kept inside its steps, and placed by one rule on every engine. */
class SubtitleStyleTest {
    @Test
    fun aStyleIsKeptAndReadBackAsItWas() {
        val style = SubtitleStyle(size = 130, position = 10, text = SubtitleColor.YELLOW, background = SubtitleColor.BLACK, backgroundOpacity = 80, outline = SubtitleOutline.THICK, shadow = false, restyleStyled = true)
        assertEquals(style, SubtitleStyle.decode(style.encode()))
        assertEquals(SubtitleStyle.DEFAULT, SubtitleStyle.decode(SubtitleStyle.DEFAULT.encode()))
    }

    @Test
    fun nothingOrSomethingUnknownIsTheDefaultNeverAGuess() {
        assertEquals(SubtitleStyle.DEFAULT, SubtitleStyle.decode(null))
        assertEquals(SubtitleStyle.DEFAULT, SubtitleStyle.decode(""))
        assertEquals(SubtitleStyle.DEFAULT, SubtitleStyle.decode("v9;size=400"))
        assertEquals(SubtitleColor.WHITE, SubtitleStyle.decode("v1;text=purple").text)
    }

    @Test
    fun valuesOutsideTheStepsAreBroughtToTheNearestOne() {
        val damaged = SubtitleStyle.decode("v1;size=999;pos=-40;opacity=3")
        assertEquals(200, damaged.size)
        assertEquals(0, damaged.position)
        assertEquals(25, damaged.backgroundOpacity)
    }

    @Test
    fun theBarAndTheViewersPlaceAreOneLiftNeverAdded() {
        val low = SubtitleStyle.DEFAULT
        val high = SubtitleStyle(position = 20)
        assertEquals(0f, SubtitleStyle.lift(low, 0f))
        // The controls showing lift subtitles to the top of the bar only.
        assertEquals(0.12f, SubtitleStyle.lift(low, 0.12f))
        // Subtitles already above the bar do not move when it shows.
        assertEquals(0.2f, SubtitleStyle.lift(high, 0f))
        assertEquals(0.2f, SubtitleStyle.lift(high, 0.12f))
        // Whatever is reported, they never leave the lower part of the picture.
        assertEquals(SubtitleStyle.MAX_CLEARANCE, SubtitleStyle.lift(low, 0.6f))
    }

    @Test
    fun whatAppliesFollowsTheKindOfSubtitle() {
        assertEquals(SubtitleKind.TEXT, SubtitleKind.of("subrip"))
        assertEquals(SubtitleKind.TEXT, SubtitleKind.of(null))
        assertEquals(SubtitleKind.STYLED, SubtitleKind.of("ass"))
        assertEquals(SubtitleKind.STYLED, SubtitleKind.of("S_TEXT/ASS".substringAfterLast('/')))
        assertEquals(SubtitleKind.IMAGE, SubtitleKind.of("hdmv_pgs_subtitle"))
        assertEquals(SubtitleKind.IMAGE, SubtitleKind.of("dvd_subtitle"))
        assertTrue(SubtitleKind.TEXT.recolourable(SubtitleStyle.DEFAULT))
        assertFalse(SubtitleKind.STYLED.recolourable(SubtitleStyle.DEFAULT))
        assertTrue(SubtitleKind.STYLED.recolourable(SubtitleStyle(restyleStyled = true)))
        assertFalse(SubtitleKind.IMAGE.recolourable(SubtitleStyle(restyleStyled = true)))
    }

    @Test
    fun coloursAreMpvsAlphaFirstHex() {
        assertEquals("#FFFFFFFF", SubtitleColor.WHITE.mpv())
        assertEquals("#99000000", SubtitleColor.BLACK.mpv(60))
        assertEquals("#00FFE14D", SubtitleColor.YELLOW.mpv(0))
    }
}
