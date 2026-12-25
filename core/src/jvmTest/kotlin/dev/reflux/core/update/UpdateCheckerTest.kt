package dev.reflux.core.update

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpRequest
import dev.reflux.core.net.HttpResult
import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** UPD-02, UPD-05 to UPD-08, UPD-11: what a check answers and asks, against a fake website. */
class UpdateCheckerTest {
    private val key = TestKey()
    private val verifier = FeedVerifier(TrustedKeys(listOf(key.publicKey)), Ed25519Verifier)
    private val now = 1_797_760_800_000L
    private val sent = mutableListOf<HttpRequest>()

    private fun site(feed: ByteArray, signature: ByteArray? = key.signatureFile(feed)) = HttpFetcher { request ->
        sent += request
        when {
            request.url.endsWith("/releases.json") -> HttpResult(200, feed)
            request.url.endsWith("/releases.json.sig") && signature != null -> HttpResult(200, signature)
            else -> HttpResult(404, ByteArray(0))
        }
    }

    private fun checker(fetcher: HttpFetcher, current: String = "0.9.0-beta.4", install: InstallKind = InstallKind.WINDOWS_SETUP) =
        UpdateChecker(fetcher, verifier, "https://example.test/", ReleaseVersion.parse(current)!!, install)

    private val feed = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("0.9.0-beta.4"), TestFeeds.release("1.0.0-rc.1"), TestFeeds.release("1.0.0"), TestFeeds.release("1.0.1", security = "A flaw lets a server read files.")))

    @Test
    fun anUpdateIsOfferedWithItsFileAndKind() = runTest {
        val outcome = checker(site(feed)).check(ReleaseChannel.STABLE, now, null)
        assertIs<CheckOutcome.Available>(outcome)
        assertEquals("1.0.1", outcome.offer.release.version.text)
        assertEquals(UpdateKind.MAJOR, outcome.offer.kind) // 0.9.0-beta.4 to 1.0.1 changes the major number
        assertEquals("reflux-1.0.1-setup.exe", outcome.offer.file?.name)
        assertEquals("A flaw lets a server read files.", outcome.offer.security?.summary)
    }

    @Test
    fun theRequestsCarryNothingAboutThePersonOrTheirDevice() = runTest {
        checker(site(feed)).check(ReleaseChannel.BETA, now, null)
        assertEquals(listOf("https://example.test/releases.json", "https://example.test/releases.json.sig"), sent.map { it.url })
        assertTrue(sent.all { it.method == "GET" && it.headers.isEmpty() && it.body == null })
    }

    @Test
    fun theNewestVersionAlreadyRunningIsUpToDate() = runTest {
        val outcome = checker(site(feed), current = "1.0.1").check(ReleaseChannel.STABLE, now, null)
        assertIs<CheckOutcome.UpToDate>(outcome)
        assertEquals("2026-12-19T00:00:00Z", outcome.generatedAt)
    }

    @Test
    fun noNetworkIsOffline() = runTest {
        assertEquals(CheckOutcome.Offline, checker({ throw IOException("no route") }).check(ReleaseChannel.STABLE, now, null))
    }

    @Test
    fun aWebsiteThatAnswersBadlyIsAFailureWithAReason() = runTest {
        val outcome = checker({ HttpResult(503, ByteArray(0)) }).check(ReleaseChannel.STABLE, now, null)
        assertEquals("The website answered with status 503.", (outcome as CheckOutcome.Failed).reason)
    }

    @Test
    fun aFileWithoutAValidSignatureGivesNoOfferAndSaysWhy() = runTest {
        assertEquals(FeedRefusal.NO_SIGNATURE, (checker(site(feed, signature = null)).check(ReleaseChannel.STABLE, now, null) as CheckOutcome.Failed).refusal)
        val outcome = checker(site(feed, TestKey().signatureFile(feed))).check(ReleaseChannel.STABLE, now, null)
        assertEquals(FeedRefusal.SIGNATURE_DOES_NOT_MATCH, (outcome as CheckOutcome.Failed).refusal)
    }

    @Test
    fun anOlderFileThanTheLastSeenGivesNoOffer() = runTest {
        val outcome = checker(site(feed)).check(ReleaseChannel.STABLE, now, lastGeneratedAt = "2026-12-20T00:00:00Z")
        assertEquals(FeedRefusal.OLDER_THAN_SEEN, (outcome as CheckOutcome.Failed).refusal)
    }

    @Test
    fun anOversizedAnswerIsNotRead() = runTest {
        val outcome = checker({ HttpResult(200, ByteArray(300 * 1024)) }).check(ReleaseChannel.STABLE, now, null)
        assertIs<CheckOutcome.Failed>(outcome)
    }

    @Test
    fun aStoreBuildNeverAsksTheNetwork() = runTest {
        for (install in listOf(InstallKind.GOOGLE_PLAY, InstallKind.AMAZON_APPSTORE)) {
            val outcome = checker({ error("no request may be made") }, install = install).check(ReleaseChannel.STABLE, now, null)
            assertEquals(CheckOutcome.ManagedElsewhere(install.store!!), outcome)
        }
        assertEquals("Updated through Google Play.", InstallKind.GOOGLE_PLAY.updatedThrough)
        assertEquals("Updated through the Amazon Appstore.", InstallKind.AMAZON_APPSTORE.updatedThrough)
        assertTrue(sent.isEmpty())
    }

    @Test
    fun aDevelopmentBuildIsNotChecked() = runTest {
        assertIs<CheckOutcome.Failed>(checker({ error("no request may be made") }, install = InstallKind.DEVELOPMENT).check(ReleaseChannel.STABLE, now, null))
    }

    @Test
    fun eachLinuxFormatShowsItsOwnFileAndCommand() = runTest {
        val rpm = TestFeeds.file("rpm", "linux", "reflux-1.0.1.rpm")
        val bytes = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("1.0.1", files = listOf(TestFeeds.file("deb", "linux", "reflux_1.0.1.deb"), rpm, TestFeeds.file("pacman", "linux", "reflux-1.0.1.pkg.tar.zst"), TestFeeds.file("tar.gz", "linux", "reflux-1.0.1.tar.gz"), TestFeeds.file("setup", "windows", "reflux-1.0.1-setup.exe"), TestFeeds.file("setup", "linux", "reflux-1.0.1-linux-x64-setup.AppImage")))))
        val expected = mapOf(
            InstallKind.LINUX_DEB to ("reflux_1.0.1.deb" to "sudo apt install ./reflux_1.0.1.deb"),
            InstallKind.LINUX_RPM to ("reflux-1.0.1.rpm" to "sudo dnf install ./reflux-1.0.1.rpm"),
            InstallKind.LINUX_ARCH to ("reflux-1.0.1.pkg.tar.zst" to "sudo pacman -U ./reflux-1.0.1.pkg.tar.zst"),
            InstallKind.LINUX_TARBALL to ("reflux-1.0.1.tar.gz" to null),
            // Windows's installer is of the same kind of file, and is not this one's.
            InstallKind.LINUX_SETUP to ("reflux-1.0.1-linux-x64-setup.AppImage" to null),
        )
        for ((install, want) in expected) {
            val offer = (checker(site(bytes), install = install).check(ReleaseChannel.STABLE, now, null) as CheckOutcome.Available).offer
            assertEquals(want.first, offer.file?.name, install.name)
            assertEquals(want.second, install.command(offer.file!!.name), install.name)
        }
    }

    @Test
    fun linuxFormatsAreToldApartByTheirDistribution() {
        assertEquals(InstallKind.LINUX_TARBALL, InstallKind.linux(false, "ID=ubuntu"))
        assertEquals(InstallKind.LINUX_DEB, InstallKind.linux(true, "ID=ubuntu\nID_LIKE=debian"))
        assertEquals(InstallKind.LINUX_RPM, InstallKind.linux(true, "ID=\"fedora\""))
        assertEquals(InstallKind.LINUX_ARCH, InstallKind.linux(true, "ID=cachyos\nID_LIKE=\"arch\""))
        assertEquals(InstallKind.LINUX_DEB, InstallKind.linux(true, null))
    }

    @Test
    fun aReleaseWithoutAFileForThisInstallStillGetsANotice() = runTest {
        val bytes = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("1.0.0", files = listOf(TestFeeds.file("deb", "linux", "x.deb")))))
        val offer = (checker(site(bytes)).check(ReleaseChannel.STABLE, now, null) as CheckOutcome.Available).offer
        assertNull(offer.file)
    }

    @Test
    fun noticesComeBackAsTheRulesSay() {
        val plain = UpdateOffer(TestFeeds.release("1.0.0").let { ReleaseFeedReader.read(CanonicalJson.parse(CanonicalJson.write(TestFeeds.feed(it))!!)!!)!!.releases[0] }, UpdateKind.MAJOR, null, null)
        val urgent = plain.copy(security = SecurityAdvisory("A flaw."))
        val day = Dismissal.DAY_MS
        val later = Dismissal("1.0.0", 0, skipped = false)
        val skip = Dismissal("1.0.0", 0, skipped = true)
        assertTrue(later.hides(plain, day - 1)); assertTrue(!later.hides(plain, day))
        assertTrue(skip.hides(plain, 400 * day), "a skipped version stays skipped")
        // A security fix returns after seven days, skipped or not (AC-UPD-11-2).
        assertTrue(skip.hides(urgent, 6 * day)); assertTrue(!skip.hides(urgent, 7 * day))
        assertTrue(later.hides(urgent, 6 * day)); assertTrue(!later.hides(urgent, 7 * day))
        assertTrue(!Dismissal("0.9.9", 0, true).hides(plain, 1), "another version is not hidden")
        assertEquals(skip, Dismissal.decode(skip.encode()))
        assertNull(Dismissal.decode("junk"))
    }
    @Test
    fun aMissingSignatureFileIsAFailureAndNothingIsKept() = runTest {
        var kept = false
        val outcome = checker(site(TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("1.0.0"))), signature = null))
            .check(ReleaseChannel.STABLE, 0, null) { _, _ -> kept = true }
        assertEquals(FeedRefusal.NO_SIGNATURE, (outcome as CheckOutcome.Failed).refusal)
        assertEquals(false, kept)
    }

    @Test
    fun aKeptFileOlderThanTheNewestSeenIsNotUsedAgain() {
        val older = TestFeeds.bytes(TestFeeds.feed(TestFeeds.release("1.0.0"), generatedAt = "2026-12-01T00:00:00Z", validUntil = null))
        val checker = checker(site(older))
        assertTrue(checker.recall(older, key.signatureFile(older), ReleaseChannel.STABLE, 0, "2026-12-01T00:00:00Z") is CheckOutcome.Available)
        assertEquals(null, checker.recall(older, key.signatureFile(older), ReleaseChannel.STABLE, 0, "2026-12-19T00:00:00Z"))
    }

    @Test
    fun appImageAndFlatpakSayHowEachIsUpdated() {
        val appImage = InstallKind.LINUX_APPIMAGE.howTo("Reflux.AppImage")
        assertTrue("chmod +x Reflux.AppImage" in appImage && "flatpak" !in appImage, appImage)
        val flatpak = InstallKind.LINUX_FLATPAK.howTo("reflux.flatpak")
        assertTrue("repository, run: flatpak update dev.rsxdevelops.reflux" in flatpak, flatpak)
        assertTrue("bundle file instead, download reflux.flatpak" in flatpak && "flatpak install --reinstall reflux.flatpak" in flatpak, flatpak)
        assertEquals(null, InstallKind.LINUX_FLATPAK.command("reflux.flatpak"))
        assertTrue("open" in InstallKind.LINUX_SETUP.howTo("reflux-setup.AppImage") && "keeps your library" in InstallKind.LINUX_SETUP.howTo("reflux-setup.AppImage"))
        // A release without this format says what to do instead, with the person's own package manager's command.
        for ((kind, words) in mapOf(InstallKind.LINUX_DEB to "sudo apt remove reflux", InstallKind.LINUX_RPM to "sudo dnf remove reflux", InstallKind.LINUX_ARCH to "sudo pacman -R reflux", InstallKind.LINUX_APPIMAGE to "Reflux Setup")) {
            assertTrue(words in kind.withoutFile!! && "library" in kind.withoutFile!!, kind.name)
        }
        assertEquals(null, InstallKind.LINUX_SETUP.withoutFile)
        assertTrue("flatpak update" in InstallKind.LINUX_FLATPAK.withoutFile!!)
    }

}
