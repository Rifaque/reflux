package dev.reflux.desktop.engine

import dev.reflux.core.model.SourceId
import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpResult
import dev.reflux.library.ConfigSeal
import dev.reflux.sources.jellyfin.JellyfinCredentials
import dev.reflux.sources.jellyfin.JellyfinSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.nio.file.Files
import java.util.concurrent.ConcurrentHashMap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** B-174, AC-LINUX-01-1: the sign-ins return when a keyring is unlocked while Reflux runs, with no restart. */
class KeyringWatchTest {
    private class Store : SecretStore {
        val entries = ConcurrentHashMap<String, String>()
        @Volatile var locked = false
        /** A keyring of the desktop, which can wait for its password at every write. */
        override val asks = true
        /** Writes wait for this, as `secret-tool store` waits for the person. */
        @Volatile var answer: CompletableDeferred<Boolean>? = null
        val writes = java.util.concurrent.atomic.AtomicInteger()
        val asked = java.util.concurrent.atomic.AtomicInteger()
        override fun locked() = locked
        override fun askToUnlock(): Boolean { asked.incrementAndGet(); return !locked }
        override fun write(name: String, secret: String) {
            writes.incrementAndGet()
            answer?.let { check(runBlocking { it.await() }) { "the question was dismissed" } }
            entries[name] = secret
        }
        override fun read(name: String): String? {
            check(!locked) { "the keyring is locked" }
            return entries[name]
        }
        override fun delete(name: String) { entries.remove(name) }
    }

    @Test
    fun aKeyringUnlockedLaterConnectsTheSourceWithoutARestart() = runBlocking<Unit> {
        val data = Files.createTempDirectory("reflux-keyring")
        // The watch and the refresh it starts end with the test, before its folder goes: nothing of it reaches a later test.
        val watch = CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob())
        try {
            val credentials = JellyfinCredentials("http://jf.local:8096", "srv1", "u1", "secret-token", "dev1", "alex")
            val store = Store()
            DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) }).apply {
                library.addSource(JellyfinSource(credentials, HttpFetcher { HttpResult(503, ByteArray(0)) }, "RS-X1"), credentials.encode())
            }
            // A start with the keyring in place: the connection moves into it, after the start (B-382).
            DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) }).apply {
                startKeyringWatch(watch, waitsMs = emptyList())
                withTimeout(10_000) { while (connections.hasUnsealed()) kotlinx.coroutines.delay(10) }
            }
            // The next start finds the keyring locked.
            store.locked = true
            val environment = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
            val id = environment.library.sources().single { it.type == JellyfinSource.TYPE }.id
            assertNull(environment.source(id), "locked: not connected")
            assertEquals(0, store.asked.get(), "the start does not wait for an answer (B-265)")
            val told = CompletableDeferred<List<SourceId>>()
            environment.startKeyringWatch(watch, waitsMs = List(40) { 50L }) { told.complete(it) }
            kotlinx.coroutines.delay(300)
            assertNull(environment.source(id), "still locked: nothing connects, and nothing is lost")
            assertEquals(1, store.asked.get(), "asked once, however often it is looked at")
            store.locked = false
            assertEquals(listOf(id), withTimeout(10_000) { told.await() })
            assertNotNull(environment.source(id), "connected with no restart")
        } finally {
            watch.coroutineContext[kotlinx.coroutines.Job]!!.cancelAndJoin()
            data.toFile().deleteRecursively()
        }
    }

    private val answers503 = HttpFetcher { HttpResult(503, ByteArray(0)) }

    private fun credentials(at: Int) = JellyfinCredentials("http://jf$at.local:8096", "srv$at", "u1", "secret-token-$at", "dev1", "alex")

    /** A library whose [count] sign-ins an early version left as they are, and what goes with it. */
    private fun unprotected(count: Int, block: suspend CoroutineScope.(data: java.nio.file.Path, store: Store, watch: CoroutineScope) -> Unit) = runBlocking<Unit> {
        val store = Store()
        val data = Files.createTempDirectory("reflux-keyring")
        val watch = CoroutineScope(Dispatchers.IO + kotlinx.coroutines.SupervisorJob())
        try {
            DesktopEnvironment(data, sealFor = { _, _ -> ConfigSeal.None }).apply {
                repeat(count) { library.addSource(JellyfinSource(credentials(it), answers503, "Server $it"), credentials(it).encode()) }
            }
            block(data, store, watch)
        } finally {
            // A question still open when a test fails would hold the watch.
            store.answer?.complete(false)
            watch.coroutineContext[kotlinx.coroutines.Job]!!.cancelAndJoin()
            data.toFile().deleteRecursively()
        }
    }

    private fun DesktopEnvironment.stored() = library.sources().filter { it.type == JellyfinSource.TYPE }.map { it.config }.sorted()

    private fun holding(data: java.nio.file.Path) = data.toFile().walk().filter { it.isFile && "secret-token" in it.readText(Charsets.ISO_8859_1) }.map { it.name }.toList()

    private suspend fun until(what: String, condition: () -> Boolean) {
        kotlinx.coroutines.withTimeoutOrNull(10_000) { while (!condition()) kotlinx.coroutines.delay(10) } ?: throw AssertionError("timed out: $what")
    }

    /** B-382: the start is over while the keyring's question is open; the sign-in works as it is, and leaves the library once it is answered. */
    @Test
    fun theStartDoesNotWaitForTheQuestionAndTheSignInMovesOnceItIsAnswered() = unprotected(2) { data, store, watch ->
        store.answer = CompletableDeferred()
        val environment = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        assertEquals(0, store.writes.get(), "the start gives the keyring nothing")
        environment.startKeyringWatch(watch, waitsMs = emptyList())
        until("the question") { store.writes.get() == 1 }
        assertEquals(listOf(credentials(0).encode(), credentials(1).encode()), environment.stored(), "as they were until the keyring has them")
        environment.library.sources().filter { it.type == JellyfinSource.TYPE }.forEach { assertNotNull(environment.source(it.id), "and in use") }

        store.answer!!.complete(true)
        until("both to move") { environment.stored().all { it.startsWith("keychain:v1:") } }
        until("the keyring to hold both") { store.entries.size == 2 }
        environment.library.sources().filter { it.type == JellyfinSource.TYPE }.map(environment.connections::open).let { assertEquals(listOf(credentials(0).encode(), credentials(1).encode()), it.sorted()) }
        // What was left of them in the file goes at the next start, as after any move.
        watch.coroutineContext[kotlinx.coroutines.Job]!!.children.forEach { it.join() }
        val next = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        assertEquals(emptyList(), holding(data))
        next.library.sources().filter { it.type == JellyfinSource.TYPE }.forEach { assertNotNull(next.source(it.id)) }
    }

    @Test
    fun aDismissedQuestionLeavesEverythingAsItWasAndIsNotAskedForEachSource() = unprotected(3) { data, store, watch ->
        store.answer = CompletableDeferred(false)
        val environment = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        environment.startKeyringWatch(watch, waitsMs = emptyList())
        until("the question") { store.writes.get() == 1 }
        watch.coroutineContext[kotlinx.coroutines.Job]!!.children.forEach { it.join() }
        assertEquals(1, store.writes.get(), "asked once")
        assertEquals(List(3) { credentials(it).encode() }, environment.stored())
        assertEquals(emptyMap(), store.entries.toMap())
        // The next start tries again.
        store.answer = null
        DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) }).apply {
            startKeyringWatch(watch, waitsMs = emptyList())
            until("all to move") { stored().all { it.startsWith("keychain:v1:") } }
        }
    }

    @Test
    fun aSourceRemovedWhileTheQuestionIsOpenLeavesNothingInTheKeyring() = unprotected(1) { data, store, watch ->
        store.answer = CompletableDeferred()
        val environment = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        environment.startKeyringWatch(watch, waitsMs = emptyList())
        until("the question") { store.writes.get() == 1 }
        environment.connections.remove(environment.library.sources().single { it.type == JellyfinSource.TYPE }.id).await()
        store.answer!!.complete(true)
        watch.coroutineContext[kotlinx.coroutines.Job]!!.children.forEach { it.join() }
        assertEquals(emptyMap(), store.entries.toMap())
        assertEquals(emptyList(), environment.stored())
    }

    /** A scheduled check has nobody there to answer: it makes no watch, so it asks for nothing and moves nothing. */
    @Test
    fun withoutAWindowNothingIsAsked() = unprotected(1) { data, store, _ ->
        store.answer = CompletableDeferred()
        val environment = DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
        assertEquals(0, store.writes.get())
        assertEquals(listOf(credentials(0).encode()), environment.stored())
    }
}
