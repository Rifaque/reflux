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
        val asked = java.util.concurrent.atomic.AtomicInteger()
        override fun locked() = locked
        override fun askToUnlock(): Boolean { asked.incrementAndGet(); return !locked }
        override fun write(name: String, secret: String) { entries[name] = secret }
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
            // A start with the keyring in place: the connection moves into it.
            DesktopEnvironment(data, sealFor = { directory, _ -> KeychainSeal(store, directory) })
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
}
