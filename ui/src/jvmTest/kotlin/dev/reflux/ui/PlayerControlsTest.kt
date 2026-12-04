package dev.reflux.ui

import dev.reflux.core.input.InputModality
import dev.reflux.design.FormFactor
import dev.reflux.ui.player.PlayerControlSet
import dev.reflux.ui.player.PlayerControls
import dev.reflux.ui.player.Transport
import dev.reflux.ui.state.FullscreenMode
import dev.reflux.ui.state.PlayerMenu
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Which player controls each kind of device shows, and why: the policy itself, without drawing anything. */
class PlayerControlsTest {
    /** Every list a session can offer (PlaybackSession.menus): the playback details are never among them. */
    private val allLists = PlayerMenu.entries.filter { it != PlayerMenu.INFO }

    private fun controls(
        formFactor: FormFactor,
        modality: InputModality,
        systemVolume: Boolean,
        mode: FullscreenMode,
        fullscreen: Boolean = false,
        portrait: Boolean = false,
        previous: Boolean = true,
        next: Boolean = true,
        menus: List<PlayerMenu> = allLists,
    ): PlayerControlSet = PlayerControls.of(formFactor, modality, systemVolume, mode, fullscreen, portrait, previous, next, menus)

    private fun phone(portrait: Boolean = true, fullscreen: Boolean = false, menus: List<PlayerMenu> = allLists) =
        controls(FormFactor.PHONE, InputModality.TOUCH, systemVolume = true, mode = FullscreenMode.LANDSCAPE, fullscreen = fullscreen, portrait = portrait, menus = menus)

    private fun tablet(portrait: Boolean = false) =
        controls(FormFactor.TABLET, InputModality.TOUCH, systemVolume = true, mode = FullscreenMode.LANDSCAPE, portrait = portrait)

    private fun desktop(modality: InputModality = InputModality.POINTER, formFactor: FormFactor = FormFactor.DESKTOP) =
        controls(formFactor, modality, systemVolume = false, mode = FullscreenMode.WINDOW)

    private fun television() =
        controls(FormFactor.TV, InputModality.DIRECTIONAL, systemVolume = true, mode = FullscreenMode.NONE)

    @Test
    fun aTelevisionShowsWhereItIsAndLeavesTheRestToTheRemote() {
        val tv = television()
        assertEquals(Transport.REMOTE, tv.transport)
        assertFalse(tv.back || tv.previous || tv.next || tv.volume || tv.fullscreen, "every one of these is a key on the remote: $tv")
        assertTrue(tv.lists.isEmpty() && tv.more == null)
        assertTrue(tv.listHints, "the lists are named, as what Down opens")
    }

    @Test
    fun aPhoneKeepsTheTransportUnderTheThumbsAndTheFewListsItNeeds() {
        val upright = phone()
        assertEquals(Transport.CENTRE, upright.transport)
        assertTrue(upright.back)
        assertFalse(upright.volume, "its own keys are the volume")
        assertEquals(listOf(PlayerMenu.EPISODES, PlayerMenu.SUBTITLES), upright.lists, "the episodes and the subtitles keep a button")
        assertEquals(PlayerMenu.CHAPTERS, upright.more, "the rest wait behind More, which opens on the first of them")
        assertFalse(upright.previous, "the episode before is in the Episodes list: one button fewer in a narrow bar")
        assertTrue(upright.next, "the next one keeps its button")
        // With only subtitles and speed, speed is still behind More rather than given a button of its own.
        assertEquals(PlayerMenu.SPEED, phone(menus = listOf(PlayerMenu.SUBTITLES, PlayerMenu.SPEED, PlayerMenu.ADVANCED)).more)
        // A film: no episodes, so Previous is not in question; More holds what has no button.
        val film = phone(menus = listOf(PlayerMenu.AUDIO, PlayerMenu.SUBTITLES, PlayerMenu.SPEED, PlayerMenu.ADVANCED))
        assertEquals(listOf(PlayerMenu.SUBTITLES), film.lists)
        assertEquals(PlayerMenu.AUDIO, film.more)
    }

    @Test
    fun fullscreenIsOfferedOnlyWhereItChangesSomething() {
        // A handheld already fills its screen: fullscreen turns an upright picture sideways, and back.
        assertTrue(phone(portrait = true).fullscreen)
        assertFalse(phone(portrait = false).fullscreen, "held sideways already")
        assertTrue(phone(portrait = false, fullscreen = true).fullscreen, "but the way back stays while it is on")
        assertFalse(tablet(portrait = false).fullscreen, "a tablet on its side is already all picture")
        assertTrue(tablet(portrait = true).fullscreen)
        // A desktop window always can, and a television never.
        assertTrue(desktop().fullscreen)
        assertFalse(television().fullscreen)
    }

    @Test
    fun aTabletIsATouchDeviceNotAStretchedDesktop() {
        val tablet = tablet()
        assertEquals(Transport.CENTRE, tablet.transport, "the transport is where the hands are")
        assertFalse(tablet.volume, "its keys are the volume")
        assertEquals(listOf(PlayerMenu.EPISODES, PlayerMenu.CHAPTERS, PlayerMenu.AUDIO, PlayerMenu.SUBTITLES, PlayerMenu.SPEED), tablet.lists, "room for every list")
        assertNull(tablet.more)
        // The same tablet with a mouse and keyboard attached is driven like a desktop, with its own volume keys still.
        val docked = controls(FormFactor.TABLET, InputModality.POINTER, systemVolume = true, mode = FullscreenMode.LANDSCAPE)
        assertEquals(Transport.BAR, docked.transport)
        assertFalse(docked.volume)
    }

    @Test
    fun aDesktopHasThePointersBarWithVolumeAndTheWindow() {
        for (modality in listOf(InputModality.POINTER, InputModality.KEYBOARD)) {
            val desktop = desktop(modality)
            assertEquals(Transport.BAR, desktop.transport)
            assertTrue(desktop.back && desktop.volume && desktop.fullscreen)
            assertEquals(listOf(PlayerMenu.EPISODES, PlayerMenu.CHAPTERS, PlayerMenu.AUDIO, PlayerMenu.SUBTITLES, PlayerMenu.SPEED), desktop.lists)
            assertNull(desktop.more, "every list has its button; Advanced is reached from the lists' own tabs")
        }
        // A small desktop window is laid out as a tablet, but it is still a desktop: a pointer, a window, no volume keys.
        val small = desktop(formFactor = FormFactor.TABLET)
        assertEquals(Transport.BAR, small.transport)
        assertTrue(small.volume && small.fullscreen)
    }

    @Test
    fun previousAndNextAppearOnlyWhereThereIsSomewhereToGo() {
        for (set in listOf(tablet(), desktop())) {
            assertTrue(set.previous && set.next)
        }
        // A phone's episode before is in its Episodes list (aPhoneKeeps...); without that list it keeps its button.
        assertTrue(phone().next)
        assertTrue(phone(menus = listOf(PlayerMenu.SUBTITLES, PlayerMenu.SPEED)).previous)
        val film = controls(FormFactor.DESKTOP, InputModality.POINTER, systemVolume = false, mode = FullscreenMode.WINDOW, previous = false, next = false)
        assertFalse(film.previous || film.next, "a film's start is on its timeline; there is no episode either side")
        val first = controls(FormFactor.DESKTOP, InputModality.POINTER, systemVolume = false, mode = FullscreenMode.WINDOW, previous = false, next = true)
        assertFalse(first.previous)
        assertTrue(first.next)
    }

    @Test
    fun theEpisodeBrowserHasAButtonAndThePlaybackDetailsNever() {
        // RC 1 Part 2, B: the season's episodes are a list worth a button wherever there are buttons; the playback details
        // are behind Advanced, which is a tab only, never a button and never what More opens.
        for (set in listOf(phone(), tablet(), desktop())) {
            assertTrue(PlayerMenu.EPISODES in set.lists, "$set")
            assertFalse(PlayerMenu.ADVANCED in set.lists || PlayerMenu.INFO in set.lists, "$set")
            assertTrue(set.more != PlayerMenu.ADVANCED && set.more != PlayerMenu.INFO)
        }
        assertTrue(television().lists.isEmpty(), "a remote opens the lists with Down")
    }
}
