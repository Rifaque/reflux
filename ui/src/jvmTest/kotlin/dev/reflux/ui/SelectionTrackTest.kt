package dev.reflux.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.SelectionTrack
import dev.reflux.ui.components.selectionPlace
import kotlin.test.Test
import kotlin.test.assertEquals

/** B-313: the mark of where the viewer is knows only the destinations that are there. */
@OptIn(ExperimentalTestApi::class)
class SelectionTrackTest {
    @Test
    fun aDestinationTakenOutTakesItsPlaceAlongAndTheOthersMoveUp() = runDesktopComposeUiTest(200, 200) {
        val track = SelectionTrack()
        var shown by mutableStateOf(listOf("Home", "Films", "Kids"))
        setContent { Column { for (name in shown) key(name) { Box(Modifier.selectionPlace(track, name).size(40.dp)) } } }
        waitForIdle()
        assertEquals(setOf<Any>("Home", "Films", "Kids"), track.places.keys.toSet())
        val second = track.places.getValue("Films")
        shown = listOf("Home", "Kids")
        waitForIdle()
        assertEquals(setOf<Any>("Home", "Kids"), track.places.keys.toSet(), "nothing is left where Films was")
        assertEquals(second, track.places.getValue("Kids"))
        shown = listOf("Home", "Films", "Kids")
        waitForIdle()
        assertEquals(second, track.places.getValue("Films"), "put back, it is there again")
    }
}
