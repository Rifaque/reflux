package dev.reflux.core.settings

import dev.reflux.core.settings.AppBehaviour.AtEnd
import dev.reflux.core.settings.AppBehaviour.Confirmation
import dev.reflux.core.settings.AppBehaviour.StartPage
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** PERS-05 (AC-PERS-05-1): every option is kept, reversible, and leaves nothing behind when turned off. */
class AppBehaviourTest {
    @Test
    fun theDefaultsLeaveNothingBehind() {
        assertEquals("", AppBehaviour.DEFAULT.encode())
        assertEquals(AppBehaviour.DEFAULT, AppBehaviour.decode(""))
        assertEquals(AppBehaviour.DEFAULT, AppBehaviour.decode(null))
    }

    @Test
    fun eachOptionIsKeptAndTurnedBackToItsDefaultLeavesNothing() {
        val changes = listOf(
            AppBehaviour(startPage = StartPage.MOVIES),
            AppBehaviour(asksFirst = setOf(Confirmation.DELETE_DOWNLOAD)),
            AppBehaviour(resumeWindow = false),
            AppBehaviour(atEndOfPlayback = AtEnd.CLOSE_PLAYER),
            AppBehaviour(refreshOnStart = false),
        )
        for (changed in changes) {
            assertTrue(changed.encode().isNotEmpty())
            assertEquals(changed, AppBehaviour.decode(changed.encode()))
            assertEquals("", AppBehaviour().encode(), "turned off, nothing is kept")
        }
        val all = AppBehaviour(StartPage.LAST, emptySet(), false, AtEnd.STAY, false)
        assertEquals(all, AppBehaviour.decode(all.encode()))
        assertFalse(all.asks(Confirmation.REMOVE_SOURCE), "asking can be turned off, even for what cannot be taken back")
    }

    @Test
    fun whatCannotBeTakenBackAsksUnlessToldNotTo() {
        for (action in listOf(Confirmation.REMOVE_SOURCE, Confirmation.SIGN_OUT, Confirmation.CLEAR_HISTORY)) assertTrue(AppBehaviour.DEFAULT.asks(action), action.name)
        assertFalse(AppBehaviour.DEFAULT.asks(Confirmation.MARK_WATCHED))
    }

    @Test
    fun aValueFromAnotherVersionOrADamagedOneChangesNothing() {
        assertEquals(AppBehaviour.DEFAULT, AppBehaviour.decode("startPage=THE_MOON\nresumeWindow=maybe\natEndOfPlayback=\nasksFirst=NOPE\nfuture=1"))
        assertEquals(StartPage.SHOWS, AppBehaviour.decode("startPage=SHOWS\nstartPage=THE_MOON").startPage, "what is understood is kept")
        assertEquals(AppBehaviour.DEFAULT, AppBehaviour.decode("x".repeat(100_000)))
    }

    @Test
    fun anyTextAtAllIsReadAndWhatIsReadIsKeptAsItIs() {
        val random = Random(5)
        val pieces = listOf("startPage", "asksFirst", "resumeWindow", "atEndOfPlayback", "refreshOnStart", "=", "\n", ",", "HOME", "MOVIES", "true", "false", "STAY", "SIGN_OUT", "\u0000", " ")
        repeat(5_000) {
            val text = buildString { repeat(random.nextInt(0, 16)) { append(pieces.random(random)) } }
            val read = AppBehaviour.decode(text)
            assertEquals(read, AppBehaviour.decode(read.encode()), text)
        }
    }
}
