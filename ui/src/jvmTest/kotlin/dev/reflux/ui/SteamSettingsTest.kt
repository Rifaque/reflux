package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SteamChange
import dev.reflux.ui.state.SteamLibrary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** P3: Settings adds Reflux to Steam and takes it out, says what happened, and changes nothing while Steam runs. */
@OptIn(ExperimentalTestApi::class)
class SteamSettingsTest {
    private class FakeSteam : SteamLibrary {
        var inLibrary = false
        var running = false
        var calls = 0

        override fun present() = inLibrary

        override fun add(): SteamChange {
            calls++
            if (running) return SteamChange(false, "Close Steam first, then try again. Steam keeps its library open while it runs.")
            inLibrary = true
            return SteamChange(true, "Reflux is in Steam's library, with its artwork. Start Steam to see it.")
        }

        override fun remove(): SteamChange {
            calls++
            inLibrary = false
            return SteamChange(true, "Reflux is no longer in Steam's library. Its backup is kept beside Steam's file.")
        }
    }

    @Test
    fun settingsAddsRefluxToSteamAndTakesItOut() {
        val steam = FakeSteam().apply { running = true }
        screen(populated(), FakePlatform(steam = steam)) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Settings) }
            // Under Advanced, closed until it is opened (PERS-06).
            onNodeWithText("Advanced").performScrollTo().performClick()
            onNodeWithText("Add Reflux to Steam").performScrollTo().performClick()
            awaitText("Close Steam first, then try again. Steam keeps its library open while it runs.")
            assertFalse(steam.inLibrary, "nothing changed while Steam ran")
            steam.running = false
            onNodeWithText("Add Reflux to Steam").performClick()
            awaitText("Remove Reflux from Steam")
            awaitText("Reflux is in Steam's library, with its artwork. Start Steam to see it.")
            save("settings-steam-added")
            onNodeWithText("Remove Reflux from Steam").performClick()
            awaitText("Add Reflux to Steam")
            assertFalse(steam.inLibrary)
            assertEquals(3, steam.calls)
        }
    }

    @Test
    fun withoutSteamThereIsNoRow() {
        screen(populated()) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Settings) }
            awaitText("Interface size")
            assertFalse(saysAnywhere("Add Reflux to Steam"))
        }
    }
}
