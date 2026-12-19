package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import dev.reflux.ui.state.PlayerMenu
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * J3 (RC 1 Part 2): subtitles are kept above the player's bar while it shows, by the bar's own measured height and no more. What
 * is playing above the bar, and a list opened beside it, come and go without moving them: before, the whole block (title, open
 * list, bar) was measured, so opening a list threw the subtitles up the picture and closing it dropped them again.
 */
@OptIn(ExperimentalTestApi::class)
class SubtitlePlacementTest {
    @Test
    fun openingAListLeavesTheSubtitlesWhereTheBarPutThem() {
        val platform = FakePlatform()
        screen(populated(), platform, width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            runOnIdle { app.play(app.library.movies().first { it.item.title == "Heat" }.item.id) }
            await("the player's bar") { saysAnywhere("Timeline") }
            mainClock.advanceTimeBy(600)
            waitForIdle()
            val player = platform.players.last()
            val withBar = player.clearance
            // The bar alone: a desktop's bar is under a fifth of a 900-pixel window, and it is above the bottom.
            assertTrue(withBar in 0.05f..0.2f, "the bar's share of the window, with a little air: $withBar")
            save("subtitles-bar")
            runOnIdle { app.playback!!.toggleMenu(PlayerMenu.SUBTITLES) }
            await("the subtitles list") { saysAnywhere("Subtitle appearance") }
            mainClock.advanceTimeBy(600)
            waitForIdle()
            assertEquals(withBar, player.clearance, "a list opening does not move the subtitles")
            onNodeWithText("Subtitle appearance").assertExists()
            runOnIdle { app.playback!!.choose(PlayerMenu.SUBTITLES, app.playback!!.options(PlayerMenu.SUBTITLES).lastIndex) }
            await("the appearance list") { saysAnywhere("Back to Subtitles") }
            mainClock.advanceTimeBy(600)
            waitForIdle()
            save("subtitles-appearance")
            assertEquals(withBar, player.clearance, "nor does going a level down")
            runOnIdle { app.playback!!.toggleMenu(PlayerMenu.SUBTITLE_STYLE) }
            mainClock.advanceTimeBy(600)
            waitForIdle()
            assertEquals(withBar, player.clearance, "nor closing it")
        }
    }

    /** SUB-04: the lists this programme adds (Picture, Subtitle timing, behind Advanced) are lists like the others: the subtitles stay where the bar put them. */
    @Test
    fun thePictureAndTimingListsLeaveTheSubtitlesWhereTheBarPutThem() {
        val platform = FakePlatform()
        screen(populated(), platform, width = 1440, height = 900) { app ->
            awaitText("Recently Added")
            runOnIdle { app.play(app.library.movies().first { it.item.title == "Heat" }.item.id) }
            await("the player's bar") { saysAnywhere("Timeline") }
            mainClock.advanceTimeBy(600)
            waitForIdle()
            val player = platform.players.last()
            val withBar = player.clearance
            runOnIdle { app.playback!!.selectSubtitle("1") }
            for (target in listOf(PlayerMenu.PICTURE, PlayerMenu.SUBTITLE_DELAY)) {
                runOnIdle {
                    val session = app.playback!!
                    session.toggleMenu(PlayerMenu.ADVANCED)
                    session.choose(PlayerMenu.ADVANCED, session.options(PlayerMenu.ADVANCED).indexOfFirst { it.label == target.title })
                }
                await("the ${target.title} list") { saysAnywhere("Back to Advanced") }
                mainClock.advanceTimeBy(600)
                waitForIdle()
                save("subtitles-" + target.name.lowercase())
                assertEquals(withBar, player.clearance, "${target.title} opening does not move the subtitles")
                runOnIdle { app.playback!!.closeMenu() }
                mainClock.advanceTimeBy(600)
                waitForIdle()
                assertEquals(withBar, player.clearance, "nor closing it")
            }
        }
    }
}
