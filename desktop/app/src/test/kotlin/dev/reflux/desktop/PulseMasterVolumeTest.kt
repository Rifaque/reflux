package dev.reflux.desktop

import dev.reflux.core.playback.MasterVolume
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PulseMasterVolumeTest {
    private val pulse = """
        Volume: front-left: 42598 /  65% / -11.50 dB,   front-right: 42598 /  65% / -11.50 dB
                balance 0.00
    """.trimIndent()

    @Test
    fun parsesWhatPulseAudioAndPipewirePrint() {
        assertEquals(listOf(42598L, 42598L), PactlParsing.volumes(pulse))
        assertEquals(listOf(65536L), PactlParsing.volumes("Volume: mono: 65536 / 100% / 0.00 dB\n        balance 0.00"))
        assertEquals(listOf(19661L, 26214L), PactlParsing.volumes("Volume: front-left: 19661 /  30% / -31.37 dB,   front-right: 26214 /  40% / -23.98 dB\n        balance 0.14"))
        assertEquals(listOf(98304L), PactlParsing.volumes("Volume: mono: 98304 / 150% / 10.57 dB"))
        assertEquals(emptyList(), PactlParsing.volumes("Connection failure: Connection refused"))
        assertEquals(true, PactlParsing.muted("Mute: yes"))
        assertEquals(false, PactlParsing.muted("Mute: no\n"))
        assertNull(PactlParsing.muted("Stumm: ja"))
    }

    @Test
    fun recognisesTheEventsThatCanChangeTheDefaultSink() {
        assertTrue(PactlParsing.concernsDefaultSink("Event 'change' on sink #57"))
        assertTrue(PactlParsing.concernsDefaultSink("Event 'change' on server"))
        assertTrue(PactlParsing.concernsDefaultSink("Event 'new' on sink #61"))
        assertTrue(PactlParsing.concernsDefaultSink("Event 'remove' on sink #57"))
        assertTrue(!PactlParsing.concernsDefaultSink("Event 'change' on source #3"))
        assertTrue(!PactlParsing.concernsDefaultSink("Event 'new' on sink-input #12"))
        assertTrue(!PactlParsing.concernsDefaultSink("Event 'change' on client #4"))
    }

    private class FakeTool : PulseTool {
        var sink: SinkReading? = SinkReading("sink-a", listOf(32768L, 32768L), false)
        val writes = mutableListOf<List<Long>>()
        val mutes = mutableListOf<Boolean>()

        override fun readDefaultSink() = sink
        override fun writeVolumes(channels: List<Long>): Boolean {
            writes += channels
            sink = sink?.let { SinkReading(it.name, channels, it.muted) }
            return true
        }
        override fun writeMute(muted: Boolean): Boolean {
            mutes += muted
            sink = sink?.let { SinkReading(it.name, it.channels, muted) }
            return true
        }
        override fun subscribe(onEvent: (String) -> Unit, onEnd: () -> Unit): AutoCloseable? = null
    }

    private var now = 0L

    private fun model(tool: FakeTool) = PulseSinkVolume(tool, WriteEchoes({ now }))

    @Test
    fun readsTheDefaultSinkAndNothingIsWrittenByReading() {
        val tool = FakeTool()
        val model = model(tool)
        model.refresh()
        assertEquals(MasterVolume(50, false), model.flows.volume.value)
        assertTrue(tool.writes.isEmpty() && tool.mutes.isEmpty())
    }

    @Test
    fun noSoundServerMeansNullAndWritingDoesNothing() {
        val tool = FakeTool().also { it.sink = null }
        val model = model(tool)
        model.refresh()
        assertNull(model.flows.volume.value)
        model.noteLevel(30)
        model.writeLevel(30)
        model.writeMuted(true)
        assertNull(model.flows.volume.value)
        assertTrue(tool.writes.isEmpty())
    }

    @Test
    fun anOwnWriteIsNotAnOutsideChangeAndAnOutsideOneIs() = runTest(UnconfinedTestDispatcher()) {
        val tool = FakeTool()
        val model = model(tool)
        model.refresh()
        val outside = mutableListOf<MasterVolume>()
        val job = launch { model.flows.outsideChanges.toList(outside) }
        model.noteLevel(60)
        model.writeLevel(60)
        now += 40
        model.refresh()
        assertEquals(MasterVolume(60, false), model.flows.volume.value)
        assertTrue(outside.isEmpty(), "own echo reported: $outside")
        tool.sink = SinkReading("sink-a", listOf(MasterVolumeScale.toPulse(25), MasterVolumeScale.toPulse(25)), false)
        model.refresh()
        assertEquals(listOf(MasterVolume(25, false)), outside)
        assertEquals(MasterVolume(25, false), model.flows.volume.value)
        job.cancel()
    }

    @Test
    fun aLateEchoOfAnOlderWriteDoesNotRevertTheNewerOne() {
        val tool = FakeTool()
        val model = model(tool)
        model.refresh()
        model.noteLevel(70)
        model.noteLevel(80)
        tool.sink = SinkReading("sink-a", List(2) { MasterVolumeScale.toPulse(70) }, false)
        model.refresh()
        assertEquals(MasterVolume(80, false), model.flows.volume.value)
    }

    @Test
    fun aWriteKeepsTheBalanceBetweenChannels() {
        val tool = FakeTool().also { it.sink = SinkReading("sink-a", listOf(10000L, 20000L), false) }
        val model = model(tool)
        model.refresh()
        model.writeLevel(40) // from 22.9 % to 40 %
        val written = tool.writes.single()
        assertEquals(MasterVolumeScale.toPulse(40), written.average().toLong())
        assertEquals(2.0, written[1].toDouble() / written[0], 0.01)
        assertTrue(written.all { it <= MasterVolumeScale.PULSE_NORM })
        tool.sink = SinkReading("sink-a", listOf(0L, 0L), false)
        model.writeLevel(10)
        assertEquals(List(2) { MasterVolumeScale.toPulse(10) }, tool.writes.last())
    }

    @Test
    fun aNewDefaultSinkIsAnOutsideChangeWithItsOwnVolume() = runTest(UnconfinedTestDispatcher()) {
        val tool = FakeTool()
        val model = model(tool)
        model.refresh()
        val outside = mutableListOf<MasterVolume>()
        val job = launch { model.flows.outsideChanges.toList(outside) }
        tool.sink = SinkReading("sink-b", listOf(MasterVolumeScale.toPulse(50), MasterVolumeScale.toPulse(50)), false) // same level, another device
        model.refresh()
        assertEquals(listOf(MasterVolume(50, false)), outside)
        tool.sink = null
        model.refresh()
        assertNull(model.flows.volume.value)
        tool.sink = SinkReading("sink-b", listOf(MasterVolumeScale.toPulse(50), MasterVolumeScale.toPulse(50)), false)
        model.refresh()
        assertEquals(2, outside.size, "a reading that comes back is told")
        job.cancel()
    }

    @Test
    fun theAdapterWithoutPactlIsUnreachableAndSilent() {
        val said = mutableListOf<String>()
        val missing = object : PulseTool {
            override fun readDefaultSink(): SinkReading? = null
            override fun writeVolumes(channels: List<Long>) = false
            override fun writeMute(muted: Boolean) = false
            override fun subscribe(onEvent: (String) -> Unit, onEnd: () -> Unit): AutoCloseable? = null
        }
        val adapter = LinuxMasterVolume({ said += it }, missing)
        adapter.setLevel(10)
        adapter.setMuted(true)
        Thread.sleep(200)
        adapter.close()
        assertNull(adapter.volume.value)
        assertEquals(1, said.size, said.toString())
    }
}
