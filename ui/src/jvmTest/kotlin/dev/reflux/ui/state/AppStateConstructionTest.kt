package dev.reflux.ui.state

import dev.reflux.ui.FakePlatform
import dev.reflux.ui.TestWorld
import dev.reflux.ui.populated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What [AppState] reads as it starts finds all of it there (B-106): on a scope that does not share the constructing thread, a
 * read can be answered before the constructor has ended.
 */
class AppStateConstructionTest {
    private val escaped = ConcurrentLinkedQueue<Throwable>()

    private fun made(world: TestWorld, on: CoroutineDispatcher, background: CoroutineDispatcher, look: (AppState) -> Unit = {}) {
        val scope = CoroutineScope(SupervisorJob() + on + CoroutineExceptionHandler { _, e -> escaped += e })
        try {
            val app = AppState(world.library, world.pipeline, world.registry::resolve, FakePlatform(), scope, background)
            runBlocking { scope.coroutineContext.job.children.toList().joinAll() }
            look(app)
        } finally {
            scope.cancel()
        }
    }

    private fun chosen(): TestWorld = populated().apply {
        library.setSetting(Haptics.INTERFACE_HAPTICS, "on")
        library.setSetting(Haptics.CONTROLLER_RUMBLE, "on")
        library.setSetting(MenuSounds.MENU_SOUNDS, "off")
        library.setSetting(MEDIA_ATMOSPHERE, "on")
    }

    /** Everything answered at once: the hazard, every time. */
    @Test
    fun whatIsReadAtStartIsKeptHoweverSoonItIsAnswered() {
        made(chosen(), Dispatchers.Unconfined, Dispatchers.Unconfined) { app ->
            assertEquals(emptyList(), escaped.map { it.toString() })
            assertTrue(app.haptics.interfaceOn && app.haptics.rumbleOn, "the viewer's haptics")
            assertEquals(false, app.sounds.on, "the viewer's menu sounds")
            assertTrue(app.mediaAtmosphere, "the viewer's atmosphere")
            assertEquals(1, app.profiles.size)
        }
    }

    /** As it was met (VisualSystemTest on hosted CI): on other threads, with every processor busy. */
    @Test
    fun manyConstructionsUnderLoadLoseNothing() {
        val world = chosen()
        val busy = java.util.concurrent.atomic.AtomicBoolean(true)
        val load = List(Runtime.getRuntime().availableProcessors()) { thread(isDaemon = true) { while (busy.get()) Thread.onSpinWait() } }
        try {
            repeat(400) { made(world, Dispatchers.Default, Dispatchers.IO) }
        } finally {
            busy.set(false)
            load.forEach { it.join() }
        }
        assertEquals(emptyMap(), escaped.groupingBy { it.toString().take(120) }.eachCount())
    }
}
