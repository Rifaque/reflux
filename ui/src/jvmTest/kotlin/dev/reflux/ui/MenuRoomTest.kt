package dev.reflux.ui

import dev.reflux.ui.screens.MenuRoom
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Where a menu opens in the window (B-312). */
class MenuRoomTest {
    private fun room(above: Int, below: Int, height: Int = 1200) = MenuRoom(above, below, height, gap = 8, edge = 16)

    @Test
    fun beneathItsButtonWhereItFitsAndOverItWhereItDoesNot() {
        assertEquals(108, room(60, 100).top(400), "beneath")
        assertEquals(1040 - 8 - 400, room(1040, 1100).top(400), "over it, its foot just above")
    }

    @Test
    fun whereItFitsOnNeitherSideItLiesOverTheButtonInsideTheWindow() {
        val middle = room(250, 300, height = 540)
        assertEquals(360, middle.tallest(360))
        assertEquals(540 - 16 - 360, middle.top(360))
    }

    @Test
    fun itIsNeverOutsideTheWindow() {
        for (height in listOf(200, 540, 720, 1200, 2160)) for (above in 0 until height step 20) for (size in listOf(80, 300, 700, 5000)) {
            val room = room(above, above + 60, height)
            val tall = minOf(size, room.tallest(360))
            val top = room.top(tall)
            assertTrue(top >= 16 && top + tall <= height - 16, "$size tall, its button at $above of $height: from $top, $tall tall")
        }
    }
}
