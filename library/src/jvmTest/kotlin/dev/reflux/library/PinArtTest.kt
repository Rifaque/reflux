package dev.reflux.library

import dev.reflux.core.model.MediaId
import dev.reflux.core.model.SourceId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The artwork a pinned place is drawn with is kept with the pin, as its marks are. */
class PinArtTest {
    private val pin = Pin(SourceId("server"), "films", null, "")

    @Test
    fun aTitlesArtworkIsReadBackWhateverIsInItsId() {
        for (id in listOf("m707bfc40c561b57f", "a,b", "100%", "a%2Cb", ",%,")) {
            val drawn = pin.drawnWith(MediaId(id))
            assertEquals(MediaId(id), drawn.art)
            assertEquals(pin.scope, drawn.scope, "the place is the same place")
            assertEquals(false, ',' in drawn.icon.orEmpty(), "options are parted by commas")
        }
    }

    @Test
    fun aMarkIsNoArtworkAndArtworkIsNoMark() {
        assertNull(pin.art)
        assertNull(pin.copy(icon = PinIcon.entries.first().name).art)
        assertNull(PinIcon.of(pin.drawnWith(MediaId("m1")).icon))
    }

    @Test
    fun itSurvivesBeingStored() {
        val list = PinList.decode(null).with(pin.drawnWith(MediaId("a,b%")))
        assertEquals(MediaId("a,b%"), PinList.decode(list.encode()).pins.single().art)
    }
}
