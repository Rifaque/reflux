package dev.reflux.ui

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpResult
import dev.reflux.core.update.Ed25519Verifier
import dev.reflux.core.update.InstallKind
import dev.reflux.core.update.ReleaseChannel
import dev.reflux.core.update.ReleaseFile
import dev.reflux.core.update.ReleaseVersion
import dev.reflux.core.update.TrustedKeys
import dev.reflux.ui.state.UpdateController
import dev.reflux.ui.state.UpdateInstaller
import dev.reflux.ui.state.UpdateProblem
import dev.reflux.ui.state.UpdateStatus
import dev.reflux.ui.state.UpdateStore
import dev.reflux.ui.state.UpdateSupport
import dev.reflux.ui.state.UpdateWork
import dev.reflux.ui.state.kindSentence
import dev.reflux.ui.state.lastCheckedText
import dev.reflux.ui.state.sentence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import java.io.IOException
import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** UPD-02, UPD-07, UPD-10, UPD-11 in the application: off means silence, then each state, kept across a restart. */
@OptIn(ExperimentalCoroutinesApi::class)
class UpdateControllerTest {
    private val keys = UpdateFixtures.keys
    private fun release(version: String, channel: String, security: String? = null) = UpdateFixtures.release(version, channel, security)
    private fun feed(vararg releases: String, generatedAt: String = "2026-12-19T00:00:00Z") = UpdateFixtures.feed(*releases, generatedAt = generatedAt)

    private class MapStore(val values: MutableMap<String, String> = mutableMapOf()) : UpdateStore {
        override suspend fun get(key: String) = values[key]
        override suspend fun set(key: String, value: String?) { if (value == null) values.remove(key) else values[key] = value }
    }

    private val base = 1_797_760_800_000L // 2026-12-20T10:00:00Z

    private fun TestScope.controller(site: HttpFetcher?, store: MapStore, version: String = "0.9.0-beta.4", install: InstallKind = InstallKind.WINDOWS_SETUP, whatsNew: String? = null, installer: UpdateInstaller? = null, close: () -> Unit = {}) =
        UpdateController(
            UpdateSupport(install, site, "https://example.test/releases", keys, Ed25519Verifier, whatsNew, installer, close),
            ReleaseVersion.parse(version), store, { base + testScheduler.currentTime }, this,
        )

    private val offered = feed(release("0.9.0-beta.4", "beta"), release("1.0.0", "stable"))

    @Test
    fun turnedOffRefluxAsksNothingByItselfButThePersonStillCan() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val c = controller(site, MapStore(mutableMapOf(UpdateController.ENABLED to "off")))
        backgroundScope.launch { c.start() }
        runCurrent(); advanceTimeBy(3 * 24 * 3_600_000L); runCurrent()
        assertEquals(0, site.requests)
        assertEquals(UpdateStatus.Off, c.status)
        assertNull(c.toTell)
        c.checkNow(); runCurrent()
        assertIs<UpdateStatus.Available>(c.status, "a press is asked for, whatever the switch says")
    }

    @Test
    fun itAsksAtTheStartAndTellsOfAnUpdateOnceAWeek() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val store = MapStore()
        val c = controller(site, store)
        backgroundScope.launch { c.start() }
        runCurrent()
        assertEquals(2, site.requests, "the file and its signature, once")
        assertIs<UpdateStatus.Available>(c.status)
        assertEquals("Reflux 1.0.0 is available", c.toTell)
        assertTrue(c.status.sentence(c.lastCheckedMs, base).startsWith("Reflux 1.0.0 is available."))
        c.told(); runCurrent()
        assertNull(c.toTell)
        assertIs<UpdateStatus.Available>(c.status, "Settings has it all the while")
        val again = controller(site, store)
        backgroundScope.launch { again.start() }
        runCurrent()
        assertNull(again.toTell, "nor after a restart")
        advanceTimeBy(8 * 24 * 3_600_000L); runCurrent()
        assertEquals("Reflux 1.0.0 is available", again.toTell)
        site.feed = feed(release("1.0.1", "stable"), generatedAt = "2026-12-20T00:00:00Z"); again.told(); again.checkNow(); runCurrent()
        assertEquals("Reflux 1.0.1 is available", again.toTell, "another version is told at once")
    }

    @Test
    fun itChecksOnceADayWhileItRunsAndNeverTwiceAtOnce() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val c = controller(site, MapStore())
        backgroundScope.launch { c.start() }
        runCurrent()
        advanceTimeBy(23 * 3_600_000L); runCurrent()
        assertEquals(2, site.requests, "not again within the day")
        advanceTimeBy(2 * 3_600_000L); runCurrent()
        assertEquals(4, site.requests, "once the day has passed")
        site.answersAfterMs = 100
        c.checkNow(); runCurrent(); c.checkNow(); runCurrent(); advanceTimeBy(1_000); runCurrent()
        assertEquals(6, site.requests, "two presses are one check")
    }

    @Test
    fun withoutTheWebsiteAnUpdateFoundBeforeIsStillThere() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val store = MapStore()
        controller(site, store).also { c -> backgroundScope.launch { c.start() }; runCurrent() }
        site.offline = true
        val c = controller(site, store)
        backgroundScope.launch { c.start() }
        runCurrent()
        assertIs<UpdateStatus.Available>(c.status)
        assertEquals(UpdateStatus.Offline, c.problem)
        site.offline = false
        advanceTimeBy(3_600_000L * 25); runCurrent()
        assertNull(c.problem)
    }

    @Test
    fun aKeptFileChangedOnTheDiskGivesNothing() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val store = MapStore()
        controller(site, store).also { c -> backgroundScope.launch { c.start() }; runCurrent() }
        store.values[UpdateController.FEED] = store.values.getValue(UpdateController.FEED).replace("1.0.0", "9.9.9")
        site.offline = true
        val again = controller(site, store)
        backgroundScope.launch { again.start() }
        runCurrent()
        assertNull(again.toTell)
        assertEquals(UpdateStatus.Offline, again.status)
    }

    @Test
    fun whatIsInstalledDecidesWhatIsOffered() = runTest {
        val all = feed(release("0.9.0-beta.4", "beta"), release("1.0.0-rc.1", "rc"), release("1.0.0-rc.2", "rc"), release("1.1.0-beta.1", "beta"))
        suspend fun offeredTo(version: String, feed: String): String? {
            val c = controller(UpdateFixtures.Site(feed, UpdateFixtures::sign), MapStore(), version = version)
            c.load(); c.check()
            return (c.status as? UpdateStatus.Available)?.offer?.release?.version?.text
        }
        assertEquals("1.1.0-beta.1", offeredTo("0.9.0-beta.4", all), "a beta: betas, candidates and releases")
        assertEquals("1.0.0-rc.2", offeredTo("1.0.0-rc.1", all), "a candidate: candidates and releases")
        assertNull(offeredTo("1.0.0", all), "a release: only releases")
        assertNull(offeredTo("1.2.0-beta.1", all), "never an older one")
        assertEquals("1.2.0", offeredTo("1.0.0-rc.1", feed(release("1.2.0", "stable"), release("1.3.0-beta.1", "beta"))))
        assertEquals(ReleaseChannel.STABLE, controller(null, MapStore(), version = "1.0.0").channel)
    }

    @Test
    fun everyStateOfACheckIsReached() = runTest {
        val site = UpdateFixtures.Site(feed(release("0.9.0-beta.4", "beta")), UpdateFixtures::sign)
        site.offline = true
        val c = controller(site, MapStore())
        assertEquals(UpdateStatus.Idle, c.status)
        backgroundScope.launch { c.start() }
        runCurrent()
        assertEquals(UpdateStatus.Offline, c.status)
        site.offline = false
        c.checkNow(); runCurrent()
        assertEquals(UpdateStatus.UpToDate, c.status)
        // Older than the file already seen: refused, in words.
        site.feed = feed(release("0.9.0-beta.4", "beta"), generatedAt = "2026-01-01T00:00:00Z"); c.checkNow(); runCurrent()
        assertEquals(UpdateStatus.Failed("The release information is older than what Reflux has already seen."), c.status)
        site.feed = offered; c.checkNow(); runCurrent()
        assertIs<UpdateStatus.Available>(c.status)
        c.turn(false); runCurrent()
        assertIs<UpdateStatus.Available>(c.status, "what was found stays")
    }

    @Test
    fun aFileSignedByAnotherKeyIsRefusedInWords() = runTest {
        val other = KeyPairGenerator.getInstance("Ed25519").generateKeyPair()
        val site = UpdateFixtures.Site(offered) { bytes ->
            "ed25519 00000000 ${Base64.getEncoder().encodeToString(Signature.getInstance("Ed25519").run { initSign(other.private); update(bytes); sign() })}\n"
        }
        val c = controller(site, MapStore())
        backgroundScope.launch { c.start() }
        runCurrent()
        assertEquals(UpdateStatus.Failed("The release information is not signed by a key Reflux trusts."), c.status)
        assertNull(c.toTell)
    }

    @Test
    fun aSecurityFixSaysSo() = runTest {
        val site = UpdateFixtures.Site(feed(release("0.9.0-beta.4", "beta"), release("1.0.0", "stable", security = "A flaw lets a server read files.")), UpdateFixtures::sign)
        val c = controller(site, MapStore())
        backgroundScope.launch { c.start() }
        runCurrent()
        assertEquals("A security update is available: Reflux 1.0.0", c.toTell)
    }

    // --- Download, and Update now ---

    private class Hands : UpdateInstaller {
        var here = false
        var already = 0L
        var problem: String? = null
        var last: String? = null
        var step = CompletableDeferred<Throwable?>()
        val did = mutableListOf<String>()
        override suspend fun problem() = problem
        override suspend fun begun(file: ReleaseFile) = already
        override suspend fun ready(file: ReleaseFile) = here
        override suspend fun fetch(file: ReleaseFile, onProgress: (Long) -> Unit, onVerifying: () -> Unit) {
            did += "fetch"; already = 4; onProgress(4)
            step.await()?.let { throw it }
            here = true
        }
        override suspend fun handOver(file: ReleaseFile, version: String) { did += "hand over $version"; step.await()?.let { throw it } }
        override suspend fun outcome(running: String) = last
        override suspend fun discard(keep: ReleaseFile?) { did += "keep ${keep?.name}" }
    }

    @Test
    fun nothingIsDownloadedOrInstalledUntilItIsAskedFor() = runTest {
        val hands = Hands(); var closed = 0
        val c = controller(UpdateFixtures.Site(offered, UpdateFixtures::sign), MapStore(), installer = hands, close = { closed++ })
        backgroundScope.launch { c.start() }
        runCurrent(); advanceTimeBy(3 * 24 * 3_600_000L); runCurrent()
        val progress = c.progress!!
        assertEquals(UpdateWork.Waiting(0), progress.work)
        assertTrue("fetch" !in hands.did)
        progress.press(); progress.download(); runCurrent()
        assertEquals(UpdateWork.Downloading(4, 10), progress.work)
        assertEquals(1, hands.did.count { it == "fetch" }, "one download at a time")
        hands.step.complete(null); runCurrent()
        assertEquals(UpdateWork.Ready, progress.work)
        assertEquals("Reflux 1.0.0 is ready to install", c.toTell)
        c.told(); assertNull(c.toTell, "once")
        advanceTimeBy(3 * 24 * 3_600_000L); runCurrent()
        assertEquals(0, closed); assertTrue(hands.did.none { it.startsWith("hand over") }, "downloaded is not installed")
        progress.press(); runCurrent()
        assertEquals(UpdateWork.Installing, progress.work)
        assertTrue("hand over 1.0.0" in hands.did)
        assertEquals(1, closed)
    }

    @Test
    fun aDownloadIsPausedGoneOnWithAndTriedAgain() = runTest {
        val hands = Hands()
        val c = controller(UpdateFixtures.Site(offered, UpdateFixtures::sign), MapStore(), installer = hands)
        backgroundScope.launch { c.start() }
        runCurrent()
        val progress = c.progress!!
        progress.press(); runCurrent(); progress.press(); runCurrent()
        assertEquals(UpdateWork.Waiting(4), progress.work, "paused, and what is here is kept")
        progress.press(); runCurrent()
        hands.step.complete(UpdateProblem("The connection was lost.")); runCurrent()
        assertEquals(UpdateWork.DownloadFailed("The connection was lost."), progress.work)
        hands.step = CompletableDeferred(UpdateProblem("Not the published file.", verification = true)); progress.press(); runCurrent()
        assertEquals(UpdateWork.VerificationFailed("Not the published file."), progress.work)
        hands.problem = "Reflux can't write to its own folder."; progress.press(); runCurrent()
        assertEquals(UpdateWork.DownloadFailed("Reflux can't write to its own folder."), progress.work)
    }

    @Test
    fun whatWasDownloadedIsThereAfterARestartAndAFailedInstallIsTold() = runTest {
        val store = MapStore(); val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val ready = controller(site, store, installer = Hands().apply { here = true })
        backgroundScope.launch { ready.start() }
        runCurrent()
        assertEquals(UpdateWork.Ready, ready.progress!!.work, "Later leaves it in Settings")
        val failed = Hands().apply { here = true; last = "Reflux was open." }
        val c = controller(site, store, installer = failed)
        backgroundScope.launch { c.start() }
        runCurrent()
        assertEquals(UpdateWork.InstallFailed("Reflux was open."), c.progress!!.work)
        assertEquals("Reflux 1.0.0 was not installed", c.toTell)
        failed.step = CompletableDeferred(UpdateProblem("It could not be started.")); c.progress!!.press(); runCurrent()
        assertEquals(UpdateWork.InstallFailed("It could not be started."), c.progress!!.work)
    }

    @Test
    fun aNewerVersionTakesTheOthersPlace() = runTest {
        val hands = Hands().apply { here = true }
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val c = controller(site, MapStore(), installer = hands)
        backgroundScope.launch { c.start() }
        runCurrent()
        hands.here = false
        site.feed = feed(release("1.0.1", "stable"), generatedAt = "2026-12-20T00:00:00Z"); c.checkNow(); runCurrent()
        assertEquals(UpdateWork.Waiting(0), c.progress!!.work)
        assertEquals("keep reflux-1.0.1-setup.exe", hands.did.last())
    }

    @Test
    fun aStoreBuildNeverAsksAndSaysWhoUpdatesIt() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val c = controller(site, MapStore(), install = InstallKind.GOOGLE_PLAY)
        backgroundScope.launch { c.start() }
        runCurrent()
        c.turn(true); c.checkNow(); runCurrent()
        assertEquals(0, site.requests)
        assertEquals(UpdateStatus.Store("Google Play"), c.status)
        assertEquals("Updated through Google Play.", c.updatedThrough)
        assertEquals(false, c.enabled)
    }

    @Test
    fun anUpgradeIsNoticedOnceAndANewInstallationNever() = runTest {
        val store = MapStore()
        val first = controller(null, store, version = "0.9.0-beta.3", whatsNew = "- Something")
        first.load()
        assertNull(first.upgradedFrom, "a new installation never shows it")
        val same = controller(null, store, version = "0.9.0-beta.3", whatsNew = "- Something")
        same.load()
        assertNull(same.upgradedFrom)
        val upgraded = controller(null, store, version = "0.9.0-beta.4", whatsNew = "- Something")
        upgraded.load()
        assertEquals("0.9.0-beta.3", upgraded.upgradedFrom)
        upgraded.whatsNewSeen()
        assertNull(upgraded.upgradedFrom)
        val afterwards = controller(null, store, version = "0.9.0-beta.4", whatsNew = "- Something")
        afterwards.load()
        assertNull(afterwards.upgradedFrom, "the line appears once")
    }

    @Test
    fun wordsForTimesAndKinds() {
        assertEquals("Not checked yet.", lastCheckedText(null, base))
        assertEquals("Last checked just now.", lastCheckedText(base - 5_000, base))
        assertEquals("Last checked today.", lastCheckedText(base - 3_600_000, base))
        assertEquals("Last checked 2026-12-19.", lastCheckedText(base - 30 * 3_600_000L, base))
        assertEquals("Checking…", UpdateStatus.Checking.sentence(null, base))
        assertEquals("You're offline, or the website can't be reached. Reflux will try again later.", UpdateStatus.Offline.sentence(null, base))
    }

    @Test
    fun eachKindSaysItsOwnThing() = runTest {
        val kinds = mapOf("0.9.0-beta.4" to listOf("1.0.1", "A major version"), "1.0.0" to listOf("1.0.1", "A small fix"), "1.0.1" to listOf("1.1.0", "A new version with new things"))
        for ((current, expected) in kinds) {
            val site = UpdateFixtures.Site(feed(release(expected[0], "stable")), UpdateFixtures::sign)
            val c = controller(site, MapStore(), version = current)
            backgroundScope.launch { c.start() }
            runCurrent()
            val offer = (c.status as UpdateStatus.Available).offer
            assertTrue(offer.kindSentence().startsWith(expected[1]), "$current: ${offer.kindSentence()}")
        }
    }

    @Test
    fun aPreReleaseIsMarkedAsOne() = runTest {
        val site = UpdateFixtures.Site(feed(release("1.1.0-beta.1", "beta")), UpdateFixtures::sign)
        val c = controller(site, MapStore(), version = "1.0.0-beta.9")
        backgroundScope.launch { c.start() }
        runCurrent()
        assertTrue((c.status as UpdateStatus.Available).offer.kindSentence().startsWith("A pre-release"))
    }
    @Test
    fun aBuildWithoutTheUpdateKeysOffersNothingAndAsksNothing() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        // Checks were turned on by a build that could check, on the same library.
        val store = MapStore(mutableMapOf(UpdateController.ENABLED to "on"))
        val c = UpdateController(
            UpdateSupport(InstallKind.WINDOWS_SETUP, site, "https://example.test/releases", TrustedKeys(emptyList()), Ed25519Verifier),
            ReleaseVersion.parse("0.9.0-beta.4"), store, { base }, this,
        )
        backgroundScope.launch { c.start() }
        runCurrent(); c.turn(true); c.checkNow(); runCurrent()
        assertEquals(UpdateStatus.NoKey, c.status)
        assertEquals(false, c.canCheck)
        assertEquals(false, c.enabled)
        assertEquals("on", store.values[UpdateController.ENABLED], "the choice is kept for a build that can")
        assertEquals(0, site.requests)
        assertTrue(c.status.sentence(null, base).startsWith("This build can't check for updates"))
    }

}
