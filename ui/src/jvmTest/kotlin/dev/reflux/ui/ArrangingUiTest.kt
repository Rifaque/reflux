package dev.reflux.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.Key
import dev.reflux.core.input.SemanticAction
import dev.reflux.library.HomeLayout
import dev.reflux.library.HomeSection
import dev.reflux.library.LibraryScope
import dev.reflux.library.Pin
import dev.reflux.library.SourceConnections
import dev.reflux.library.createCollection
import dev.reflux.library.homeChoices
import dev.reflux.library.homeGenres
import dev.reflux.library.navigationChoices
import dev.reflux.library.pinList
import dev.reflux.library.profileSetting
import dev.reflux.library.setPinList
import dev.reflux.ui.screens.DETAILS_SHEET
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

/** B-348 to B-350: Home's rows, its genres and the navigation's places are put in order by dragging, and by the directions. */
@OptIn(ExperimentalTestApi::class)
class ArrangingUiTest {
    private val server = HomeServer("http://home.local")
    private val films = LibraryScope.OfSource(server.descriptor.id, "lib-m")
    private val kids = LibraryScope.OfSource(server.descriptor.id, "lib-k")

    @BeforeTest
    fun up() { HomeNetwork.serverUp = true }

    private fun pinned() = populated().also { world ->
        world.factories["home"] = { HomeNetwork.recreate(it.config) }
        world.library.addSource(server, "address=http://home.local\nuser=alex\ntoken=t0k1")
        world.registry.register(server)
        runBlocking { world.library.scan(server) }
        world.library.setPinList(listOf(films, kids).fold(world.library.pinList()) { pins, at -> pins.with(Pin(at.sourceId, at.section, at.folder, "")) })
        world.library.createCollection("Weekend")
    }

    private fun platform(world: TestWorld, television: Boolean = false) =
        FakePlatform(television = television, connections = SourceConnections(world.library, world.registry, listOf(HomeNetwork.server, HomeNetwork.share)))

    private fun DesktopComposeUiTest.there(tag: String) = onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.has(words: String) = onAllNodes(hasContentDescription(words, substring = true) or hasText(words, substring = true)).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.top(tag: String) = onAllNodes(hasTestTag(tag))[0].fetchSemanticsNode().boundsInRoot.top
    private fun order(world: TestWorld) = world.library.homeChoices().arrangement(HomeLayout.decode(world.library.profileSetting(HomeLayout.KEY))).map { it.key }

    private fun DesktopComposeUiTest.homePage(world: TestWorld, app: AppState, touch: Boolean = false) {
        runOnIdle { if (touch) app.onSignal(InputSignal.Touch); app.navigator.open(Destination.HomeLayout) }
        await("the page") { has("in their order") && there("row:" + order(world)[0]) }
        waitForIdle()
        mainClock.advanceTimeBy(800)
    }

    /** Drags the grip [tag] by [by] in steps, looking at the page [halfway]; a finger's, as a touch. */
    private fun DesktopComposeUiTest.drag(tag: String, by: Float, halfway: () -> Unit = {}) {
        onAllNodes(hasTestTag(tag))[0].performTouchInput { down(center); moveBy(Offset(0f, if (by > 0) 20f else -20f)) }
        repeat(10) { onAllNodes(hasTestTag(tag))[0].performTouchInput { moveBy(Offset(0f, by / 10)) }; mainClock.advanceTimeBy(48); waitForIdle() }
        halfway()
        onAllNodes(hasTestTag(tag))[0].performTouchInput { up() }
        waitForIdle()
        mainClock.advanceTimeBy(600)
        waitForIdle()
    }

    /** On every screen a hand touches: the row goes where it is dragged, the others make room before it is let go, and it is kept. */
    @Test
    fun aRowIsDraggedByItsGripAndTheOthersMakeRoom() {
        for (size in listOf(ReviewSize.PHONE, ReviewSize.PHONE_ON_ITS_SIDE, ReviewSize.SMALL_TABLET, ReviewSize.DESKTOP)) {
            val world = populated()
            val before = order(world)
            screen(world, width = size.width, height = size.height) { app ->
                homePage(world, app, touch = size != ReviewSize.DESKTOP)
                save("arrange-home-${size.name.lowercase()}")
                val step = top("row:${before[1]}") - top("row:${before[0]}")
                drag("grip:${before[0]}", step * 1.7f) {
                    // On a phone on its side the page has gone on under the hand, and the next row may be out of sight above.
                    if (size != ReviewSize.PHONE_ON_ITS_SIDE) assertTrue(top("row:${before[1]}") < top("row:${before[0]}"), "$size: the next row has made room while the first is held")
                    assertEquals(before, order(world), "nothing is kept until it is let go")
                    save("arrange-home-${size.name.lowercase()}-held")
                }
                await("$size: kept", { "${order(world)}" }) { order(world).indexOf(before[0]) in 1..(if (size == ReviewSize.PHONE_ON_ITS_SIDE) before.lastIndex else 3) }
                val after = order(world)
                assertEquals(before - before[0], after - before[0], "the others are as they were")
                if (size != ReviewSize.PHONE_ON_ITS_SIDE) assertTrue(top("row:${after[0]}") < top("row:${before[0]}"), "$size: and shown so")
                assertFalse(there(DETAILS_SHEET), "$size: a drag opens nothing")
                runOnIdle { app.navigator.back() }
            }
            screen(world, width = size.width, height = size.height) { app ->
                homePage(world, app)
                assertTrue(top("row:${order(world)[0]}") < top("row:${order(world)[1]}"), "$size: after a restart too")
            }
        }
    }

    /** A page scrolled by a finger on a row's name moves the page and no row, and a tap on a grip opens the ways without dragging. */
    @Test
    fun scrollingMovesNoRowAndATapOnAGripOffersTheSame() {
        val world = populated()
        val before = order(world)
        screen(world, width = 360, height = 780) { app ->
            homePage(world, app, touch = true)
            onAllNodes(hasTestTag("row:${before[3]}"))[0].performTouchInput { down(center); repeat(6) { moveBy(Offset(0f, -40f)) }; up() }
            mainClock.advanceTimeBy(800); waitForIdle()
            assertEquals(before, order(world))
            val seen = before.first { there("grip:$it") && top("grip:$it") > 80f }
            onAllNodes(hasTestTag("grip:$seen"))[0].performTouchInput { click() }
            await("its sheet") { there(DETAILS_SHEET) && has("Move down") }
            save("arrange-home-phone-sheet")
        }
    }

    /** With the directions a row is picked up, moved and put down on the page; Back puts it back where it was, and stays on the page. */
    @Test
    fun aRemoteMovesARowAndBackPutsItBack() {
        val world = populated()
        val before = order(world)
        television(world, FakePlatform(television = true)) { app ->
            homePage(world, app)
            save("arrange-home-tv")
            fun press(key: Key) { remote(app, key); mainClock.advanceTimeBy(300); waitForIdle() }
            onAllNodes(hasTestTag("row:${before[1]}"))[0].performSemanticsAction(SemanticsActions.RequestFocus)
            press(Key.DPAD_CENTER)
            await("its sheet") { there(DETAILS_SHEET) }
            save("arrange-home-tv-sheet")
            onAllNodes(hasContentDescription("Move", substring = true) or hasText("Move"))[0].performSemanticsAction(SemanticsActions.OnClick)
            await("picked up") { app.arranging != null && has("2 of ") }
            fun onRow(key: String) = onAllNodes(isFocused() and hasTestTag("row:$key")).fetchSemanticsNodes().isNotEmpty()
            await("the highlight on it") { onRow(before[1]) }
            repeat(3) { press(Key.ARROW_DOWN) }
            await("three down", { "${order(world)}" }) { has("5 of ") }
            save("arrange-home-tv-held")
            assertTrue(onRow(before[1]), "and it goes along")
            press(Key.BACK)
            assertEquals(null, app.arranging)
            assertTrue(onRow(before[1]), "and stays with it")
            assertEquals(Destination.HomeLayout, app.navigator.current, "Back put the row back, and nothing else")
            assertEquals(before, order(world))
            onAllNodes(hasTestTag("row:${before[1]}"))[0].performSemanticsAction(SemanticsActions.OnClick)
            await("its sheet") { there(DETAILS_SHEET) }
            onAllNodes(hasContentDescription("Move", substring = true) or hasText("Move"))[0].performSemanticsAction(SemanticsActions.OnClick)
            await("picked up again") { app.arranging != null }
            press(Key.ARROW_UP)
            press(Key.DPAD_CENTER)
            await("kept") { order(world).first() == before[1] }
            assertEquals(null, app.arranging)
            // Taken off Home from its sheet: the highlight is on the row that takes its place.
            onAllNodes(hasTestTag("row:${before[2]}"))[0].performSemanticsAction(SemanticsActions.RequestFocus)
            onAllNodes(hasTestTag("row:${before[2]}"))[0].performSemanticsAction(SemanticsActions.OnClick)
            await("its sheet") { there(DETAILS_SHEET) }
            onAllNodes(hasContentDescription("Remove from Home", substring = true))[0].performSemanticsAction(SemanticsActions.OnClick)
            await("the next row") { !there("row:${before[2]}") && onRow(before[3]) }
        }
    }

    @Test
    fun genresAreOpenedUnderTheirRowOrderedAndTurnedOffAndOn() {
        val world = populated()
        screen(world, width = 1280, height = 2400) { app ->
            homePage(world, app)
            onAllNodes(hasTestTag("row:genre"))[0].performClick()
            val all = world.library.homeGenres()
            await("the genres") { all.any { there("genre:${it.name}") } }
            // Two of them at least, whatever Reflux shows by itself.
            all.filter { !world.library.homeChoices().showsGenre(it.name, it.automatic) }.take(3).forEach { genre ->
                onAllNodes(hasTestTag("genre:${genre.name}"))[0].performClick()
                await("${genre.name} on") { world.library.homeChoices().showsGenre(genre.name, genre.automatic) && there("grip:genre:${genre.name}") }
            }
            fun shown() = world.library.homeChoices().let { c -> c.genresInOrder(all.filter { c.showsGenre(it.name, it.automatic) }) { it.name }.map { it.name } }
            val before = shown()
            assertTrue(before.size >= 2)
            save("arrange-genres")
            val step = top("genre:${before[1]}") - top("genre:${before[0]}")
            drag("grip:genre:${before[0]}", step * 0.9f)
            await("ordered", { "${shown()}" }) { shown().indexOf(before[0]) == 1 }
            onAllNodes(hasTestTag("remove:genre:${before[0]}"))[0].performClick()
            await("off") { before[0] !in shown() && !there("grip:genre:${before[0]}") }
            onAllNodes(hasTestTag("genre:${before[0]}"))[0].performClick()
            await("on again, where it was", { "${shown()}" }) { shown().indexOf(before[0]) == 1 }
        }
    }

    /** B-348: Collections has the menu a pinned place has, takes its place among them, and is there after a restart. */
    @Test
    fun collectionsHasAMenuAndAPlaceAmongThePinnedOnes() {
        val world = pinned()
        val places = listOf(Destination.Pinned(films), Destination.Pinned(kids), Destination.Collections)
        screen(world, platform(world)) { app ->
            await("the places", { "${app.navigationPlaces}" }) { app.navigationPlaces == places }
            fun menu() {
                onAllNodes(destination("Collections"))[0].performMouseInput { click(button = MouseButton.Secondary) }
                await("its menu") { there(DETAILS_SHEET) && has("Arrange navigation") }
            }
            menu()
            assertTrue(has("Unpin") && has("Move up") && !has("Move down") && !has("Change icon"))
            save("collections-menu")
            onAllNodes(hasContentDescription("Move up") or hasText("Move up"))[0].performClick()
            await("above Kids") { app.navigationPlaces.indexOf(Destination.Collections) == 1 }
            runOnIdle { app.dispatch(SemanticAction.BACK) }
            await("closed") { !there(DETAILS_SHEET) }
        }
        screen(world, platform(world)) { app ->
            await("where it was put") { app.navigationPlaces.indexOf(Destination.Collections) == 1 }
            runOnIdle { app.navigator.open(Destination.NavigationLayout) }
            await("the page") { has("Move Collections") }
            waitForIdle(); mainClock.advanceTimeBy(800)
            save("arrange-navigation")
            val grip = hasContentDescription("Move Collections")
            fun y() = onAllNodes(grip)[0].fetchSemanticsNode().boundsInRoot.top
            val step = onAllNodes(hasContentDescription("Move Kids"))[0].fetchSemanticsNode().boundsInRoot.top - y()
            onAllNodes(grip)[0].performTouchInput { down(center); moveBy(Offset(0f, -20f)) }
            repeat(8) { onAllNodes(grip)[0].performTouchInput { moveBy(Offset(0f, -step / 8)) }; mainClock.advanceTimeBy(48); waitForIdle() }
            save("arrange-navigation-held")
            onAllNodes(grip)[0].performTouchInput { up() }
            await("first", { "${app.navigationPlaces}" }) { app.navigationPlaces.first() == Destination.Collections }
            // Unpinned from its own page: Home, its place kept, and Undo brings it back there.
            runOnIdle { app.go(Destination.Collections) }
            waitForIdle()
            onAllNodes(destination("Collections"))[0].performMouseInput { click(button = MouseButton.Secondary) }
            await("its menu") { there(DETAILS_SHEET) }
            onAllNodes(hasContentDescription("Unpin") or hasText("Unpin"))[0].performClick()
            await("Home without it") { app.navigator.current == Destination.Home && Destination.Collections !in app.navigationPlaces }
            assertFalse(world.library.navigationChoices().collectionsShown)
            runOnIdle { app.dispatch(SemanticAction.CONTEXT) }
            await("first again") { app.navigationPlaces.firstOrNull() == Destination.Collections }
        }
    }

    @Test
    fun onATelevisionCollectionsHasItsMenuFromTheRail() {
        val world = pinned()
        television(world, platform(world, television = true)) { app ->
            await("the places") { Destination.Collections in app.navigationPlaces }
            runOnIdle { app.focusNavigation?.invoke() }
            waitForIdle()
            onAllNodes(destination("Collections"))[0].performSemanticsAction(SemanticsActions.RequestFocus)
            waitForIdle()
            onAllNodes(destination("Collections"))[0].performSemanticsAction(SemanticsActions.OnLongClick)
            await("its menu") { there(DETAILS_SHEET) && has("Unpin") }
            save("collections-menu-tv")
            remote(app, Key.BACK)
            await("the row again") { !there(DETAILS_SHEET) && onAllNodes(isFocused()).fetchSemanticsNodes().any { node -> node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { "Collections" in it } || node.config.getOrNull(SemanticsProperties.Text).orEmpty().any { "Collections" in it.text } } }
        }
    }

    /** Seen on a Fire TV: the menu's row was kept, and took focus again when a page was opened from another row later. */
    @Test
    fun aPageOpenedAfterAMenuWasClosedHasTheFocus() {
        val world = pinned()
        television(world, platform(world, television = true)) { app ->
            await("the places") { Destination.Collections in app.navigationPlaces }
            fun focused() = onAllNodes(isFocused()).fetchSemanticsNodes().firstOrNull()
            fun inNavigation() = focused()?.let { node -> generateSequence(node) { it.parent }.any { it.config.getOrNull(SemanticsProperties.TestTag) == NAVIGATION_COLUMN } }
            remote(app, Key.ARROW_LEFT)
            remote(app, Key.ARROW_DOWN, times = app.navigationDestinations.indexOf(Destination.Collections))
            runOnIdle { app.dispatch(SemanticAction.MENU) }
            await("its menu") { there(DETAILS_SHEET) && has("Unpin") }
            remote(app, Key.BACK)
            await("the navigation again") { !there(DETAILS_SHEET) && inNavigation() == true }
            remote(app, Key.ARROW_DOWN, times = app.navigationDestinations.indexOf(Destination.Settings) - app.navigationDestinations.indexOf(Destination.Collections))
            remote(app, Key.DPAD_CENTER)
            await("Settings") { app.navigator.current == Destination.Settings }
            mainClock.advanceTimeBy(1_500); waitForIdle()
            assertEquals(false, inNavigation(), "focus is on the page: ${focused()?.config}")
        }
    }

    /**
     * B-352: on Windows a letter's curves are smoothed at their tops and feet as at their sides, at the sizes the interface is set in.
     * Hinted, the first row of a curve is as bright as its stroke at once, whatever the size; smoothed, it begins faint at most sizes.
     */
    @Test
    fun smallTextIsSmoothedUpAndDownOnWindows() {
        if (!System.getProperty("os.name").startsWith("Windows")) return
        val sizes = (12..19).toList()
        fun faint(style: androidx.compose.ui.text.PlatformTextStyle?): Int {
            var count = 0
            component(width = 60, height = 400, content = {
                androidx.compose.foundation.layout.Column {
                    for (size in sizes) androidx.compose.foundation.text.BasicText(
                        "o", Modifier.testTag("o$size"),
                        style = dev.reflux.ui.theme.LocalTypography.current.bodyStrong.copy(fontSize = size.sp, color = androidx.compose.ui.graphics.Color.White, platformStyle = style),
                    )
                }
            }) {
                count = sizes.count { size ->
                    val map = onAllNodes(hasTestTag("o$size"))[0].captureToImage().toPixelMap()
                    val rows = (0 until map.height).map { y -> (0 until map.width).maxOf { x -> map[x, y].let { it.red * it.alpha } } }.filter { it > 0.1f }
                    rows.first() < 0.75f || rows.last() < 0.75f
                }
            }
            return count
        }
        val smoothed = faint(dev.reflux.ui.theme.platformTextStyle)
        val hinted = faint(null)
        assertTrue(smoothed >= sizes.size / 2 && smoothed > hinted, "smoothed at $smoothed of ${sizes.size} sizes, and $hinted as the toolkit asks for them")
    }
}
