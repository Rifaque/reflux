package dev.reflux.library

import dev.reflux.sources.local.LocalFolderSource
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** HOME-11: the last Home of a profile is kept on the device and rebuilt from ids, never shown when it is no longer true. */
class KeptHomeTest {
    private val root: Path = Files.createTempDirectory("reflux-kept")
    private var clock = 1_790_000_000_000L
    private val library = Library(testDatabase()) { clock }
    private val source = LocalFolderSource(root)

    @AfterTest
    fun cleanUp() {
        root.toFile().deleteRecursively()
    }

    private fun films(count: Int) {
        repeat(count) { i ->
            val title = "Film ${i + 1}"
            root.resolve("Movies/$title (${1960 + i % 60}).mkv").also { it.parent.createDirectories(); it.writeBytes(ByteArray(8)) }
        }
        library.addSource(source, root.toString())
        runBlocking { library.scan(source) }
    }

    private fun shape(feed: HomeFeed) = feed.rows.map { it.id to it.entries.map { e -> e.item.id } } to feed.hero.picks.map { it.entry.item.id to it.reason }

    @Test
    fun whatIsKeptComesBackAsTheSameHomeFromIdsAlone() {
        films(60)
        val feed = library.home()
        library.keepHome(feed)
        val kept = assertNotNull(library.keptHomeFeed())
        assertEquals(shape(feed), shape(kept))
        assertEquals(feed.rows.map { it.title to it.reason to (it.seeAll to it.wide) }, kept.rows.map { it.title to it.reason to (it.seeAll to it.wide) })
        assertEquals(feed.hero.awayOnly, kept.hero.awayOnly)
    }

    @Test
    fun noHomeKeptYetIsNothing() {
        films(10)
        assertNull(library.keptHomeFeed())
    }

    @Test
    fun aProfileNeverSeesAnotherProfilesKeptHome() {
        films(40)
        library.keepHome(library.home())
        assertNotNull(library.keptHomeFeed())
        val other = library.createProfile("Sam")
        library.switchProfile(other)
        assertNull(library.keptHomeFeed(), "Sam has kept nothing, and does not get the first profile's")
        library.keepHome(library.home())
        assertNotNull(library.keptHomeFeed())
        library.switchProfile(dev.reflux.core.model.ProfileId.DEFAULT)
        assertNotNull(library.keptHomeFeed())
        library.deleteProfile(other, null, null)
        assertNull(library.queries.profileSettingValue(other.value, KeptHome.KEY).executeAsOneOrNull(), "it goes with its profile")
    }

    @Test
    fun aGuestsHomeIsNeverKept() {
        films(40)
        library.setGuestEnabled(true)
        library.setSourceForGuests(source.descriptor.id, true)
        val guest = assertNotNull(library.startGuest())
        library.keepHome(library.home())
        assertNull(library.queries.profileSettingValue(guest.value, KeptHome.KEY).executeAsOneOrNull(), "nothing was written")
        assertNull(library.keptHomeFeed())
        // Not even something written for it is shown.
        library.setProfileSetting(KeptHome.KEY, "v1\tx\t1\t0\n")
        assertNull(library.keptHomeFeed())
        library.endGuest()
        assertEquals(0, library.queries.profileSettingsCalled(KeptHome.KEY).executeAsList().count { it.profile_id == guest.value })
    }

    @Test
    fun aSourceHiddenOrRemovedDropsIt() {
        films(40)
        library.keepHome(library.home())
        val profile = library.activeProfile()
        assertTrue(library.setSourceHidden(source.descriptor.id, profile, true))
        assertNull(library.keptHomeFeed(), "hidden from the profile")
        library.setSourceHidden(source.descriptor.id, profile, false)
        assertNotNull(library.keptHomeFeed(), "shown again, and the same library as when it was kept")
        library.removeSource(source.descriptor.id)
        assertNull(library.keptHomeFeed(), "removed")
    }

    @Test
    fun aNewLayoutFormatOrAgeDropsIt() {
        films(40)
        library.keepHome(library.home())
        val text = library.profileSetting(KeptHome.KEY)!!
        // A format that is not this one.
        library.setProfileSetting(KeptHome.KEY, text.replaceFirst("v${KeptHome.FORMAT}", "v${KeptHome.FORMAT + 1}"))
        assertNull(library.keptHomeFeed())
        // Another library format.
        library.setProfileSetting(KeptHome.KEY, text.replaceFirst(Regex("db\\d+"), "db0"))
        assertNull(library.keptHomeFeed())
        // Not what was written.
        library.setProfileSetting(KeptHome.KEY, text.take(text.length / 2) + "\tgarbage\n")
        assertNull(library.keptHomeFeed())
        library.setProfileSetting(KeptHome.KEY, text)
        assertNotNull(library.keptHomeFeed())
        // A layout the profile changed since.
        library.setProfileSetting(HomeLayout.KEY, HomeLayout().toggled(HomeSection.MOVIES).encode())
        assertNull(library.keptHomeFeed())
        library.setProfileSetting(HomeLayout.KEY, null)
        assertNotNull(library.keptHomeFeed())
        // Too old.
        clock += KeptHome.MAX_AGE_MS + 1
        assertNull(library.keptHomeFeed())
    }

    @Test
    fun whatIsShownOfAWorkIsReadNowNotFromWhatWasKept() {
        films(40)
        val feed = library.home()
        library.keepHome(feed)
        val victim = feed.rows.first().entries.first().item
        library.setFavorite(victim.id, true)
        val kept = assertNotNull(library.keptHomeFeed())
        val shown = kept.rows.flatMap { it.entries }.first { it.item.id == victim.id }
        assertTrue(shown.favorite, "state is read now, not from what was kept")
    }

    @Test
    fun keepingTheSameHomeAgainWritesNothingMore() {
        films(40)
        val feed = library.home()
        library.keepHome(feed)
        val first = library.profileSetting(KeptHome.KEY)
        clock += 60_000
        library.keepHome(feed)
        assertEquals(first, library.profileSetting(KeptHome.KEY))
        clock += 2 * 86_400_000L
        library.keepHome(feed)
        assertTrue(library.profileSetting(KeptHome.KEY) != first, "a day on, its time is renewed")
    }

    @Test
    fun rebuildingIsFarCheaperThanReadingHomeOnALargeLibrary() {
        films(3_000)
        library.keepHome(library.home())
        fun median(read: () -> Any?): Long { repeat(2) { read() }; return (1..7).map { val t = System.nanoTime(); read(); (System.nanoTime() - t) / 1_000_000 }.sorted()[3] }
        val full = median { library.home() }
        val rebuilt = median { library.keptHomeFeed() }
        println("HOME-11: 3000 films: home() median $full ms, kept rebuild median $rebuilt ms")
        assertTrue(rebuilt * 3 < full, "kept $rebuilt ms against home() $full ms")
    }

    /** B-210: a show's count of new episodes in Latest is kept with it, and a value kept before counts were written still reads. */
    @Test
    fun latestsCountsAreKeptAndAnOlderValueStillReads() {
        val kept = KeptHome("sig", 1L, listOf(KeptHome.KeptRow("latest", "Latest", "why", null, null, listOf("a", "b"), mapOf("a" to 4))), emptyList(), false)
        val back = KeptHome.decode(kept.encode())!!
        kept.rows.single().let { assertEquals(mapOf("a" to 4), back.rows.single().counts, "the count comes back with its show") }
        val older = kept.encode().lines().joinToString("\n") { line -> if (line.startsWith("R\t")) line.substringBeforeLast('\t') else line }
        assertEquals(listOf("a", "b"), KeptHome.decode(older)!!.rows.single().items, "a row written without counts")
        assertEquals(emptyMap(), KeptHome.decode(older)!!.rows.single().counts)
    }
}
