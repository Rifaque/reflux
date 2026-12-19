package dev.reflux.core.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** UPD-02 (AC-UPD-02-2) and UPD-07 (AC-UPD-07-1): the order of versions, and what each channel offers. */
class ReleaseVersionTest {
    private fun v(text: String) = ReleaseVersion.parse(text)!!

    @Test
    fun theVersioningPolicysOrderHolds() {
        val ordered = listOf("0.9.0-alpha.2", "0.9.0-beta.3", "0.9.0-beta.4", "1.0.0-rc.1", "1.0.0", "1.0.1", "1.1.0-beta.1", "1.1.0", "2.0.0").map(::v)
        for (i in ordered.indices) for (j in ordered.indices) assertEquals(i.compareTo(j), ordered[i].compareTo(ordered[j]).coerceIn(-1, 1), "${ordered[i].text} vs ${ordered[j].text}")
        assertTrue(v("0.9.0-beta.9") < v("0.9.0-beta.10"), "numbers compare as numbers")
    }

    @Test
    fun buildMetadataNeverTakesPart() {
        assertEquals(v("1.0.0"), v("1.0.0+abc1234"))
        assertEquals(0, v("1.0.0+1").compareTo(v("1.0.0+2")))
    }

    @Test
    fun malformedNamesDoNotParse() {
        listOf("", "1", "1.0", "1.0.0-beta", "1.0.0-beta.0", "1.0.0-gamma.1", "01.0.0", "v1.0.0", "1.0.0-rc.1-x", " 1.0.0", "1.0.0 ", "-1.0.0", "1.0.0.0").forEach { assertNull(ReleaseVersion.parse(it), "'$it'") }
    }

    @Test
    fun kindsFollowThePolicy() {
        val now = v("1.0.0")
        assertEquals(UpdateKind.PATCH, now.kindOf(v("1.0.1")))
        assertEquals(UpdateKind.MINOR, now.kindOf(v("1.1.0")))
        assertEquals(UpdateKind.MAJOR, now.kindOf(v("2.0.0")))
        assertEquals(UpdateKind.PRE_RELEASE, now.kindOf(v("1.1.0-beta.1")))
    }

    @Test
    fun aTableOfCurrentVersionAndChannelGivesTheExpectedOffer() {
        val all = listOf("0.9.0-beta.3", "0.9.0-beta.4", "1.0.0-rc.1", "1.0.0", "1.0.1", "1.1.0-beta.1").map { TestFeeds.release(it) }
        val feed = ReleaseFeedReader.read(CanonicalJson.parse(CanonicalJson.write(TestFeeds.feed(*all.toTypedArray()))!!)!!)!!
        // (current, channel, expected offer or null)
        val table = listOf(
            Triple("0.9.0-beta.3", ReleaseChannel.BETA, "1.1.0-beta.1"),
            Triple("0.9.0-beta.3", ReleaseChannel.RC, "1.0.1"),
            Triple("0.9.0-beta.3", ReleaseChannel.STABLE, "1.0.1"),
            Triple("0.9.0-beta.4", ReleaseChannel.BETA, "1.1.0-beta.1"),
            Triple("1.0.0-rc.1", ReleaseChannel.RC, "1.0.1"),
            Triple("1.0.0", ReleaseChannel.STABLE, "1.0.1"),
            Triple("1.0.0", ReleaseChannel.BETA, "1.1.0-beta.1"),
            Triple("1.0.1", ReleaseChannel.STABLE, null),
            Triple("1.0.1", ReleaseChannel.RC, null),
            Triple("1.1.0-beta.1", ReleaseChannel.BETA, null),
            Triple("1.2.0", ReleaseChannel.BETA, null),
            Triple("1.0.1", ReleaseChannel.BETA, "1.1.0-beta.1"),
        )
        for ((current, channel, expected) in table) {
            val offer = UpdateDecision.offer(feed, v(current), channel, InstallKind.WINDOWS_SETUP)?.release?.version?.text
            assertEquals(expected, offer, "$current on ${channel.key}")
        }
    }

    @Test
    fun aPreReleaseBuildStartsOnItsOwnChannel() {
        assertEquals(ReleaseChannel.BETA, ReleaseChannel.defaultFor(v("0.9.0-beta.4")))
        assertEquals(ReleaseChannel.RC, ReleaseChannel.defaultFor(v("1.0.0-rc.1")))
        assertEquals(ReleaseChannel.STABLE, ReleaseChannel.defaultFor(v("1.0.0")))
    }

    @Test
    fun timesAreWrittenAsTheReleaseInformationWritesThem() {
        assertEquals("1970-01-01T00:00:00Z", isoUtc(0))
        assertEquals("2026-12-20T10:00:00Z", isoUtc(1_797_760_800_000))
        assertEquals("2024-02-29T23:59:59Z", isoUtc(1_709_251_199_000))
    }
}
