package dev.reflux.ui.state

import dev.reflux.core.intake.OpenTarget
import dev.reflux.library.setPin
import dev.reflux.ui.FakePlatform
import dev.reflux.ui.TestWorld
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** SRC-08: a file handed over by the system is held for whoever plays it, writes nothing to the library, and waits for a PIN. */
@OptIn(ExperimentalCoroutinesApi::class)
class OpenFromOutsideTest {
    private val file = OpenTarget.LocalFile("/home/a/Videos/Heat (1995).mkv")

    @Test
    fun aFileIsHeldAndTheLibraryIsUntouched() = runTest {
        val world = TestWorld().apply { populate() }
        val app = appState(world, FakePlatform())
        val before = world.library.movies().map { it.item.id to world.library.watchState(it.item.id) }
        assertNull(app.opening)

        app.openFromOutside(file)

        assertEquals(file, app.opening)
        assertEquals(before, world.library.movies().map { it.item.id to world.library.watchState(it.item.id) }, "nothing was written to the library")
        app.openingTaken()
        assertNull(app.opening)
    }

    @Test
    fun theLatestFileReplacesTheEarlier() = runTest {
        val app = appState(TestWorld().apply { populate() })
        app.openFromOutside(file)
        app.openFromOutside(OpenTarget.ContentUri("content://media/external/video/media/7"))
        assertEquals(OpenTarget.ContentUri("content://media/external/video/media/7"), app.opening)
    }

    @Test
    fun nothingIsOfferedBeforeThePinOfALockedProfile() = runTest {
        val world = TestWorld().apply { populate() }
        val platform = FakePlatform()
        val app = appState(world, platform)
        app.start()
        runCurrent()
        val main = app.profiles.first().id
        world.library.setPin(main, "4321", platform.pinKey!!)
        app.openFromOutside(file)
        // The profile has a PIN now and has not been opened with it: it is locked.
        app.loadProfiles()
        assertNull(app.opening, "nothing is offered to play before the PIN")
    }

    /** Until a file from outside can be played, it is answered in words with the way to Sources, once, and is not offered again. */
    @Test
    fun aFileFromOutsideIsAnsweredInWordsAndLeadsToSources() = runTest {
        val app = appState(TestWorld().apply { populate() })
        app.openFromOutside(file)
        app.answerOpening()
        assertNull(app.opening, "taken")
        assertEquals("Reflux can't play a file opened from outside yet. Add its folder in Sources to play it.", app.notice)
        assertEquals("Sources", app.noticeAction?.label)
        app.noticeAction!!.run()
        assertEquals(Destination.Sources, app.navigator.current)
    }
}
