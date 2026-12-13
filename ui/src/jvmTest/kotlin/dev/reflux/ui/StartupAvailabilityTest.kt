package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.SourceUnavailableException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A server as a test needs it at start: what it says when asked whether it is there, and when its shelf can be read. */
private class StartServer(name: String = "Living Room") : CatalogSource {
    @Volatile var probe: suspend (attempt: Int) -> Availability = { Availability.AVAILABLE }
    @Volatile var shelf: suspend (read: Int) -> Unit = {}
    val probes = AtomicInteger()
    val reads = AtomicInteger()

    override val descriptor = SourceDescriptor(
        StableIds.sourceId("server", name), "server", name, SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG),
    )

    override suspend fun availability(): Availability = probe(probes.incrementAndGet())
    override suspend fun playbackTarget(path: String) = PlaybackTarget("https://media.example/$path")
    override fun catalog(): Flow<CatalogEntry> = flow {
        shelf(reads.incrementAndGet())
        for (i in 1..4) {
            emit(
                CatalogEntry(
                    identity = ParsedMedia(ParsedKind.MOVIE, "Film $i", 2000 + i),
                    versions = listOf(CatalogVersion("items/$i/sources/$i", 1_000, 1, StreamInfo(container = Container.MATROSKA, durationMs = 6_000_000))),
                ),
            )
        }
    }
}

/**
 * What Home says of a server as Reflux starts (B2-016): a server that answers is never shown as not connected because it
 * was away when Reflux last ended, because its library takes a while to read, or because one request was not answered.
 */
@OptIn(ExperimentalTestApi::class)
class StartupAvailabilityTest {
    /**
     * A library read from [server] in an earlier session, which ended with the server [left]. The server is its only source,
     * as the owner's: another one's scan would have Home read again for reasons of its own.
     */
    private fun world(server: StartServer, left: Availability = Availability.UNAVAILABLE, before: StartServer? = null) = TestWorld(metadata = false).apply {
        registry.unregister(source.descriptor.id)
        library.removeSource(source.descriptor.id)
        before?.let {
            registry.register(it)
            library.addSource(it, "test")
        }
        registry.register(server)
        runBlocking {
            library.addSource(server, "test")
            library.scan(server)
            val probe = server.probe
            server.probe = { left }
            library.refreshAvailability(server)
            server.probe = probe
        }
        server.probes.set(0)
        server.reads.set(0)
    }

    private fun DesktopComposeUiTest.saysNotConnected() =
        onAllNodesWithContentDescription("not connected", substring = true).fetchSemanticsNodes().isNotEmpty() || saysAnywhere("Not connected")

    /** The first miss says nothing yet; time goes by, and Reflux asks again by itself (PERF-05). */
    private fun DesktopComposeUiTest.missesTwice(world: TestWorld, server: StartServer) {
        await("the first miss") { server.probes.get() > 0 && world.library.source(server.descriptor.id)?.availability == Availability.UNKNOWN }
        assertTrue(!saysNotConnected(), "one miss is not away")
        world.clock += 3_000
    }

    private fun DesktopComposeUiTest.showsFilms() = onAllNodesWithContentDescription("Film", substring = true).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun aServerThatAnswersIsNotShownAwayWhileItsLibraryIsRead() {
        val server = StartServer()
        val slow = CompletableDeferred<Unit>()
        val world = world(server)
        server.shelf = { slow.await() }
        screen(world) { app ->
            runOnIdle { app.start() }
            await("the films") { showsFilms() }
            await("the server's library to be asked for") { server.reads.get() > 0 }
            await("Home to say the server is there, its library still being read", { world.library.sources().map { it.availability } }) { !saysNotConnected() }
            assertEquals(Availability.AVAILABLE, world.library.source(server.descriptor.id)?.availability)
            assertTrue(!slow.isCompleted, "still reading")
            slow.complete(Unit)
        }
    }

    @Test
    fun aServerIsNotSaidToBeAwayBeforeItHasBeenAskedThisTime() {
        val server = StartServer()
        val asked = CompletableDeferred<Unit>()
        val world = world(server)
        server.probe = { asked.await(); Availability.UNAVAILABLE }
        screen(world) { app ->
            runOnIdle { app.start() }
            await("the films") { showsFilms() }
            await("no word of it being away before it has answered or not") { server.probes.get() > 0 && !saysNotConnected() }
            // It is away after all, and then that is said.
            asked.complete(Unit)
            missesTwice(world, server)
            await("Home to say it is away") { saysNotConnected() }
        }
    }

    @Test
    fun aRequestThatWasNotAnsweredDoesNotMakeAServerThatAnswersAway() {
        val server = StartServer()
        val world = world(server, left = Availability.AVAILABLE)
        // A cold server: the first long read is not answered in time, though the server is there.
        server.shelf = { read -> if (read == 1) { delay(1_000); throw SourceUnavailableException(server.descriptor.id) } }
        screen(world) { app ->
            runOnIdle { app.start() }
            await("the films") { showsFilms() }
            await("the first read") { server.reads.get() > 0 }
            // Nothing pressed.
            waitUntil("the server's library to be read again, by itself", 90_000) { server.reads.get() > 1 }
            assertTrue(!saysNotConnected())
            assertEquals(Availability.AVAILABLE, world.library.source(server.descriptor.id)?.availability)
        }
    }

    @Test
    fun aServerThatIsAwayIsSaidToBeAndComesBackByItself() {
        val server = StartServer()
        val world = world(server, left = Availability.AVAILABLE)
        // The network is not there yet as Reflux starts, and then it is.
        val network = CompletableDeferred<Unit>()
        server.probe = { if (network.isCompleted) Availability.AVAILABLE else Availability.UNAVAILABLE }
        screen(world) { app ->
            runOnIdle { app.start() }
            missesTwice(world, server)
            await("Home to say it is away") { saysNotConnected() }
            network.complete(Unit)
            await("Home to say it is back, nothing pressed", { server.probes.get() }) { !saysNotConnected() }
            await("and its library to be read") { server.reads.get() > 0 }
        }
    }

    @Test
    fun oneSourceThatHangsDoesNotKeepAnotherFromBeingAsked() {
        val server = StartServer()
        val hanging = StartServer("Attic")
        hanging.probe = { awaitCancellation() }
        val world = world(server, before = hanging)
        screen(world) { app ->
            runOnIdle { app.start() }
            await("the films") { showsFilms() }
            await("the server to be asked, and shown as there", { world.library.sources().map { it.displayName to it.availability } }) {
                world.library.source(server.descriptor.id)?.availability == Availability.AVAILABLE && !saysNotConnected()
            }
        }
    }
}
