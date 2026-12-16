package dev.reflux.library

import dev.reflux.library.db.RefluxDatabase
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** HOME-12, D-62, D-68, D-70, D-71: the recommended order, and what happens to a layout stored before it. */
class HomeLayoutMigrationTest {
    private val database: RefluxDatabase = testDatabase()
    private val library = Library(database) { 1_790_000_000_000L }

    private fun v1(order: List<HomeSection>, hidden: Set<HomeSection> = emptySet()) =
        "v1;" + order.joinToString(",") { (if (it in hidden) "-" else "") + it.key }

    private val oldDefault = v1(HomeSection.VERSION_1_ORDER)

    @Test
    fun theRecommendedOrderIsWrittenOutAndNamesEverySectionOnce() {
        assertEquals(
            listOf("continue", "recent", "latest", "because", "gems", "unwatched", "episodes", "favorites", "waiting", "quality", "franchise", "genre", "shows", "movies", "watched"),
            HomeLayout.DEFAULT.order.map { it.key },
        )
        assertEquals(HomeSection.entries.toSet(), HomeSection.RECOMMENDED_ORDER.toSet())
        assertEquals(HomeSection.entries.size, HomeSection.RECOMMENDED_ORDER.size)
        assertEquals(HomeSection.entries.toSet(), HomeSection.VERSION_1_ORDER.toSet())
        assertEquals(HomeSection.entries.size, HomeSection.VERSION_1_ORDER.size)
        assertEquals("Highly Rated Unwatched", HomeSection.READY.title)
        assertEquals("unwatched", HomeSection.READY.key, "the key stored layouts use does not change")
    }

    @Test
    fun theExactOldDefaultIsTheNewDefault() {
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode(oldDefault))
        assertNull(HomeLayout.upgraded(oldDefault), "the default is kept as nothing")
    }

    @Test
    fun aCustomOrderIsKeptAsItWas() {
        val text = v1(listOf(HomeSection.MOVIES) + HomeSection.VERSION_1_ORDER.filter { it != HomeSection.MOVIES })
        val layout = HomeLayout.decode(text)
        assertEquals(HomeSection.MOVIES, layout.order.first())
        assertEquals(HomeSection.VERSION_1_ORDER.filter { it != HomeSection.MOVIES }, layout.order.drop(1))
        assertTrue(layout.hidden.isEmpty())
        assertEquals(layout, HomeLayout.decode(layout.encode()), "rewritten as the current version it reads the same")
    }

    @Test
    fun customVisibilityIsKeptEvenInTheOldOrder() {
        val layout = HomeLayout.decode(v1(HomeSection.VERSION_1_ORDER, setOf(HomeSection.QUALITY)))
        assertEquals(HomeSection.VERSION_1_ORDER, layout.order)
        assertEquals(setOf(HomeSection.QUALITY), layout.hidden)
    }

    @Test
    fun anOldLayoutThatNamesFewerSectionsIsReadAgainstTheOldDefault() {
        // Written before Latest existed: it names every section but Latest, in the old default order.
        val withoutLatest = v1(HomeSection.VERSION_1_ORDER.filter { it != HomeSection.LATEST })
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode(withoutLatest))
        // A changed one keeps its order and Latest goes where the old default had it.
        val changed = HomeLayout.decode("v1;movies,continue,-recent")
        assertEquals(listOf(HomeSection.MOVIES, HomeSection.CONTINUE, HomeSection.RECENT, HomeSection.LATEST), changed.order.take(4))
        assertEquals(setOf(HomeSection.RECENT), changed.hidden)
    }

    @Test
    fun missingMalformedAndUnknownVersionsAreTheDefault() {
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode(null))
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode(""))
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode("garbage"))
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode("v9;movies"))
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode("v1;,,,nonsense,-also"), "nothing recognised leaves the old default, which is the new one")
        assertEquals("garbage", HomeLayout.upgraded("garbage"), "what is not a layout of version 1 is left")
        assertNull(HomeLayout.upgraded(null))
    }

    @Test
    fun aNewProfileGetsTheNewDefaultAndStoresNothing() {
        val profile = library.createProfile("Second")
        library.switchProfile(profile)
        assertNull(library.profileSetting(HomeLayout.KEY))
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode(library.profileSetting(HomeLayout.KEY)))
        assertEquals(0, library.migrateHomeLayouts())
    }

    @Test
    fun theMigrationRunsOncePerProfileAndTouchesNothingTwice() {
        val first = library.activeProfile()
        val second = library.createProfile("Second")
        val third = library.createProfile("Third")
        val custom = v1(listOf(HomeSection.WATCHED) + HomeSection.VERSION_1_ORDER.filter { it != HomeSection.WATCHED }, setOf(HomeSection.GEMS))
        library.queries.setProfileSetting(first.value, HomeLayout.KEY, oldDefault)
        library.queries.setProfileSetting(second.value, HomeLayout.KEY, custom)
        // A third profile has no stored layout.
        assertEquals(2, library.migrateHomeLayouts())

        assertNull(library.queries.profileSettingValue(first.value, HomeLayout.KEY).executeAsOneOrNull(), "the old default is forgotten")
        val rewritten = library.queries.profileSettingValue(second.value, HomeLayout.KEY).executeAsOne()
        assertTrue(rewritten.startsWith("v2;"))
        assertEquals(HomeLayout.decode(custom), HomeLayout.decode(rewritten), "order and hidden rows exactly as they were")
        assertNull(library.queries.profileSettingValue(third.value, HomeLayout.KEY).executeAsOneOrNull())

        assertEquals(0, library.migrateHomeLayouts(), "a second run changes nothing")
        assertEquals(rewritten, library.queries.profileSettingValue(second.value, HomeLayout.KEY).executeAsOne())
    }

    @Test
    fun aLayoutChosenAfterTheMigrationIsNotMovedEvenIfItIsTheOldDefault() {
        val id = library.activeProfile()
        library.migrateHomeLayouts()
        val chosen = HomeLayout(HomeSection.VERSION_1_ORDER)
        library.setProfileSetting(HomeLayout.KEY, chosen.encode())
        library.migrateHomeLayouts()
        assertEquals(chosen, HomeLayout.decode(library.profileSetting(HomeLayout.KEY)))
        assertNotEquals(HomeLayout.DEFAULT, HomeLayout.decode(library.queries.profileSettingValue(id.value, HomeLayout.KEY).executeAsOne()))
    }

    @Test
    fun restoringTheRecommendedOrderAndVisibilityAreSeparate() {
        val changed = HomeLayout.DEFAULT.moved(HomeSection.MOVIES, -20).toggled(HomeSection.GEMS)
        val order = changed.withRecommendedOrder()
        assertEquals(HomeSection.RECOMMENDED_ORDER, order.order)
        assertEquals(setOf(HomeSection.GEMS), order.hidden, "the order restored, what was hidden still hidden")
        val visibility = changed.withRecommendedVisibility()
        assertTrue(visibility.hidden.isEmpty())
        assertEquals(changed.order, visibility.order, "the visibility restored, the order as it is")
        assertEquals(HomeLayout.DEFAULT, changed.withRecommendedOrder().withRecommendedVisibility())
        assertTrue(HomeLayout.DEFAULT.isDefault)
    }

    @Test
    fun aStoredLayoutSurvivesARestartAndAMigrationOnTheNextStart() {
        val directory = Files.createTempDirectory("reflux-restart")
        directory.toFile().deleteOnExit()
        val path = directory.resolve("library.db")
        val profile: String
        val before = Library(dev.reflux.library.LibraryDatabase.open(path)) { 1L }
        profile = before.activeProfile().value
        before.queries.setProfileSetting(profile, HomeLayout.KEY, v1(listOf(HomeSection.MOVIES) + HomeSection.VERSION_1_ORDER.filter { it != HomeSection.MOVIES }))
        before.migrateHomeLayouts()
        val written = before.profileSetting(HomeLayout.KEY)

        val after = Library(dev.reflux.library.LibraryDatabase.open(path)) { 2L }
        assertEquals(written, after.profileSetting(HomeLayout.KEY), "read again from the file")
        assertEquals(HomeSection.MOVIES, HomeLayout.decode(after.profileSetting(HomeLayout.KEY)).order.first())
        assertEquals(0, after.migrateHomeLayouts(), "the next start has nothing to move")
        // Customising and restoring the default leaves nothing stored, so the profile follows the default it is given.
        after.setProfileSetting(HomeLayout.KEY, null)
        assertEquals(HomeLayout.DEFAULT, HomeLayout.decode(after.profileSetting(HomeLayout.KEY)))
    }
}
