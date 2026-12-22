package dev.reflux.ui

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpResult
import dev.reflux.core.update.Ed25519Verifier
import dev.reflux.core.update.InstallKind
import dev.reflux.core.update.ReleaseChannel
import dev.reflux.core.update.ReleaseVersion
import dev.reflux.core.update.TrustedKeys
import dev.reflux.ui.state.UpdateController
import dev.reflux.ui.state.UpdateStatus
import dev.reflux.ui.state.UpdateStore
import dev.reflux.ui.state.UpdateSupport
import dev.reflux.ui.state.kindSentence
import dev.reflux.ui.state.lastCheckedText
import dev.reflux.ui.state.sentence
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

    private fun TestScope.controller(site: HttpFetcher?, store: MapStore, version: String = "0.9.0-beta.4", install: InstallKind = InstallKind.WINDOWS_SETUP, whatsNew: String? = null) =
        UpdateController(
            UpdateSupport(install, site, "https://example.test/releases", keys, Ed25519Verifier, whatsNew),
            ReleaseVersion.parse(version), store, { base + testScheduler.currentTime }, this,
        )

    private val offered = feed(release("0.9.0-beta.4", "beta"), release("1.0.0", "stable"))

    @Test
    fun withChecksOffNoRequestEverLeaves() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val c = controller(site, MapStore())
        backgroundScope.launch { c.start() }
        runCurrent(); advanceTimeBy(3 * 24 * 3_600_000L); runCurrent()
        c.checkNow(); runCurrent()
        assertEquals(0, site.requests)
        assertEquals(UpdateStatus.Off, c.status)
        assertNull(c.quietLine)
    }

    @Test
    fun turningItOnAsksOnceAndAnUpdateGivesTheQuietLine() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val c = controller(site, MapStore())
        backgroundScope.launch { c.start() }
        runCurrent()
        c.turn(true); runCurrent()
        assertEquals(2, site.requests, "the file and its signature, once")
        assertIs<UpdateStatus.Available>(c.status)
        assertEquals("Reflux 1.0.0 is available", c.quietLine)
        assertTrue(c.status.sentence(c.lastCheckedMs, base).startsWith("Reflux 1.0.0 is available."))
    }

    @Test
    fun itChecksAtMostOnceADayAndNotWhenStartedAgainTheSameDay() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val store = MapStore()
        val c = controller(site, store)
        backgroundScope.launch { c.start() }
        runCurrent(); c.turn(true); runCurrent()
        advanceTimeBy(23 * 3_600_000L); runCurrent()
        assertEquals(2, site.requests, "not again within the day")
        advanceTimeBy(2 * 3_600_000L); runCurrent()
        assertEquals(4, site.requests, "once the day has passed")
        // A restart the same day asks nothing and still knows the update, from the kept signed file.
        val again = controller(site, store)
        backgroundScope.launch { again.start() }
        runCurrent()
        assertEquals(4, site.requests)
        assertEquals("Reflux 1.0.0 is available", again.quietLine)
    }

    @Test
    fun aKeptFileChangedOnTheDiskGivesNothing() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val store = MapStore()
        val c = controller(site, store)
        backgroundScope.launch { c.start() }
        runCurrent(); c.turn(true); runCurrent()
        store.values[UpdateController.FEED] = store.values.getValue(UpdateController.FEED).replace("1.0.0", "9.9.9")
        val again = controller(site, store)
        backgroundScope.launch { again.start() }
        runCurrent()
        assertNull(again.quietLine)
        assertEquals(UpdateStatus.Idle, again.status)
    }

    @Test
    fun theChannelDecidesAndAChangeNeedsNoRequest() = runTest {
        val site = UpdateFixtures.Site(feed(release("0.9.0-beta.4", "beta"), release("1.0.0-rc.1", "rc"), release("1.1.0-beta.1", "beta")), UpdateFixtures::sign)
        val c = controller(site, MapStore())
        assertEquals(ReleaseChannel.BETA, c.channel, "a beta build starts on beta")
        backgroundScope.launch { c.start() }
        runCurrent(); c.turn(true); runCurrent()
        assertEquals("1.1.0-beta.1", (c.status as UpdateStatus.Available).offer.release.version.text)
        val before = site.requests
        c.choose(ReleaseChannel.RC); runCurrent()
        assertEquals("1.0.0-rc.1", (c.status as UpdateStatus.Available).offer.release.version.text)
        c.choose(ReleaseChannel.STABLE); runCurrent()
        assertEquals(UpdateStatus.UpToDate, c.status)
        assertEquals(before, site.requests)
    }

    @Test
    fun everyStateIsReached() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val c = controller(site, MapStore())
        backgroundScope.launch { c.start() }
        runCurrent()
        assertEquals(UpdateStatus.Off, c.status)
        site.offline = true
        c.turn(true); runCurrent()
        assertEquals(UpdateStatus.Offline, c.status)
        site.offline = false
        c.checkNow(); runCurrent()
        assertIs<UpdateStatus.Available>(c.status)
        site.feed = feed(release("0.9.0-beta.4", "beta")); c.checkNow(); runCurrent()
        // Older than the file already seen: refused, in words.
        site.feed = feed(release("0.9.0-beta.4", "beta"), generatedAt = "2026-01-01T00:00:00Z"); c.checkNow(); runCurrent()
        assertEquals(UpdateStatus.Failed("The release information is older than what Reflux has already seen."), c.status)
        site.feed = feed(release("0.9.0-beta.4", "beta")); c.checkNow(); runCurrent()
        assertEquals(UpdateStatus.UpToDate, c.status)
    }

    @Test
    fun aFileSignedByAnotherKeyIsRefusedInWords() = runTest {
        val other = KeyPairGenerator.getInstance("Ed25519").generateKeyPair()
        val site = UpdateFixtures.Site(offered) { bytes ->
            "ed25519 00000000 ${Base64.getEncoder().encodeToString(Signature.getInstance("Ed25519").run { initSign(other.private); update(bytes); sign() })}\n"
        }
        val c = controller(site, MapStore())
        backgroundScope.launch { c.start() }
        runCurrent(); c.turn(true); runCurrent()
        assertEquals(UpdateStatus.Failed("The release information is not signed by a key Reflux trusts."), c.status)
        assertNull(c.quietLine)
    }

    @Test
    fun laterAndSkipPutTheLineAwayAndSecurityComesBackInAWeek() = runTest {
        val site = UpdateFixtures.Site(feed(release("0.9.0-beta.4", "beta"), release("1.0.0", "stable", security = "A flaw lets a server read files.")), UpdateFixtures::sign)
        val store = MapStore()
        val c = controller(site, store)
        backgroundScope.launch { c.start() }
        runCurrent(); c.turn(true); runCurrent()
        assertEquals("A security update is available: Reflux 1.0.0", c.quietLine)
        c.dismiss(skip = true); runCurrent()
        assertNull(c.quietLine)
        // Skipped, a security fix is back after seven days (AC-UPD-11-2), as the next day's check finds it.
        advanceTimeBy(6 * 24 * 3_600_000L); runCurrent()
        assertNull(c.quietLine, "still put away on the sixth day")
        advanceTimeBy(2 * 24 * 3_600_000L); runCurrent()
        assertEquals("A security update is available: Reflux 1.0.0", c.quietLine)
        // It was kept, so a restart knows.
        assertTrue(store.values.getValue(UpdateController.DISMISSED).startsWith("1.0.0|"))
    }

    @Test
    fun aSkippedOrdinaryVersionStaysSkippedAndALaterOneComesBackTomorrow() = runTest {
        val site = UpdateFixtures.Site(offered, UpdateFixtures::sign)
        val c = controller(site, MapStore())
        backgroundScope.launch { c.start() }
        runCurrent(); c.turn(true); runCurrent()
        c.dismiss(skip = false); runCurrent()
        assertNull(c.quietLine)
        advanceTimeBy(25 * 3_600_000L); runCurrent()
        assertEquals("Reflux 1.0.0 is available", c.quietLine)
        c.dismiss(skip = true); runCurrent()
        advanceTimeBy(40 * 24 * 3_600_000L); runCurrent()
        assertNull(c.quietLine)
        assertIs<UpdateStatus.Available>(c.status, "still known in Settings")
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
        assertEquals("You're offline, or the website can't be reached. Reflux will try again tomorrow.", UpdateStatus.Offline.sentence(null, base))
    }

    @Test
    fun eachKindSaysItsOwnThing() = runTest {
        val kinds = mapOf("0.9.0-beta.4" to listOf("1.0.1", "A major version"), "1.0.0" to listOf("1.0.1", "A small fix"), "1.0.1" to listOf("1.1.0", "A new version with new things"))
        for ((current, expected) in kinds) {
            val site = UpdateFixtures.Site(feed(release(expected[0], "stable")), UpdateFixtures::sign)
            val c = controller(site, MapStore(), version = current)
            backgroundScope.launch { c.start() }
            runCurrent(); c.turn(true); runCurrent()
            val offer = (c.status as UpdateStatus.Available).offer
            assertTrue(offer.kindSentence().startsWith(expected[1]), "$current: ${offer.kindSentence()}")
        }
    }

    @Test
    fun aPreReleaseIsMarkedAsOne() = runTest {
        val site = UpdateFixtures.Site(feed(release("1.1.0-beta.1", "beta")), UpdateFixtures::sign)
        val c = controller(site, MapStore(), version = "1.0.0")
        backgroundScope.launch { c.start() }
        runCurrent(); c.choose(ReleaseChannel.BETA); c.turn(true); runCurrent()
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
