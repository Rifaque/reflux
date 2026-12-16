package dev.reflux.desktop

import dev.reflux.core.playback.MasterVolume
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class LinuxVolumeBackendsTest {
    @Test
    fun parsesWpctl() {
        assertEquals(29491L to false, WpctlParsing.volume("Volume: 0.45\n"))
        assertEquals(29491L to true, WpctlParsing.volume("Volume: 0.45 [MUTED]"))
        assertEquals(65536L to false, WpctlParsing.volume("Volume: 1.00"))
        assertEquals(78643L to false, WpctlParsing.volume("Volume: 1.20"), "above 100 %")
        assertEquals(0L to true, WpctlParsing.volume("Volume: 0.00 [MUTED]"))
        assertNull(WpctlParsing.volume("Could not find node"))
        val inspect = "id 47, type PipeWire:Interface:Node\n    alsa.card = \"0\"\n  * node.name = \"alsa_output.pci-0000_00_1f.3.analog-stereo\"\n    node.nick = \"Speakers\""
        assertEquals("alsa_output.pci-0000_00_1f.3.analog-stereo", WpctlParsing.sinkName(inspect))
        assertEquals("node 47", WpctlParsing.sinkName("id 47, type PipeWire:Interface:Node\n"))
        assertNull(WpctlParsing.sinkName("nothing"))
    }

    @Test
    fun parsesAmixerVariants() {
        val stereo = """
            Simple mixer control 'Master',0
              Capabilities: pvolume pvolume-joined pswitch pswitch-joined
              Playback channels: Front Left - Front Right
              Limits: Playback 0 - 87
              Mono:
              Front Left: Playback 52 [60%] [-27.00dB] [on]
              Front Right: Playback 52 [60%] [-27.00dB] [on]
        """.trimIndent()
        val s = AmixerParsing.reading(stereo)!!
        assertEquals(listOf(60, 60), s.percents)
        assertEquals(false, s.muted)

        val mono = "Simple mixer control 'Master',0\n  Capabilities: pvolume pswitch\n  Playback channels: Mono\n  Limits: Playback 0 - 64\n  Mono: Playback 32 [50%] [-20.00dB] [off]"
        val m = AmixerParsing.reading(mono)!!
        assertEquals(listOf(50), m.percents)
        assertEquals(true, m.muted)

        val unbalanced = "  Front Left: Playback 10 [20%] [on]\n  Front Right: Playback 40 [80%] [on]"
        assertEquals(listOf(20, 80), AmixerParsing.reading(unbalanced)!!.percents)

        val noSwitch = "Simple mixer control 'PCM',0\n  Capabilities: pvolume\n  Front Left: Playback 200 [78%] [-5.00dB]"
        val n = AmixerParsing.reading(noSwitch)!!
        assertEquals(false, n.muted, "no switch: never muted")

        val oneSideOff = "  Front Left: Playback 10 [20%] [off]\n  Front Right: Playback 10 [20%] [on]"
        assertEquals(false, AmixerParsing.reading(oneSideOff)!!.muted)

        val captureOnly = "Simple mixer control 'Capture',0\n  Capabilities: cvolume cswitch\n  Front Left: Capture 10 [20%] [on]"
        assertNull(AmixerParsing.reading(captureOnly))
        assertNull(AmixerParsing.reading("amixer: Unable to find simple control 'Master',0"))
    }

    @Test
    fun wpctlReadsAndWritesWithoutExceedingOneHundredPercent() {
        val calls = mutableListOf<List<String>>()
        val tool = WpctlTool("wpctl") { cmd ->
            calls += cmd
            when (cmd[1]) {
                "get-volume" -> "Volume: 0.45 [MUTED]\n"
                "inspect" -> "id 47, type PipeWire:Interface:Node\n  * node.name = \"sink-x\"\n"
                else -> ""
            }
        }
        val reading = tool.readDefaultSink()!!
        assertEquals("sink-x", reading.name)
        assertEquals(MasterVolume(45, true), reading.volume)
        tool.writeVolumes(listOf(MasterVolumeScale.toPulse(30), MasterVolumeScale.toPulse(50)))
        assertEquals(listOf("wpctl", "set-volume", "-l", "1.0", "@DEFAULT_AUDIO_SINK@", "0.40"), calls.last())
        tool.writeMute(true)
        assertEquals(listOf("wpctl", "set-mute", "@DEFAULT_AUDIO_SINK@", "1"), calls.last())
    }

    @Test
    fun wpctlAbsentOrFailingIsUnreachable() {
        assertNull(WpctlTool("wpctl") { null }.readDefaultSink())
        assertNull(WpctlTool("wpctl") { "garbage" }.readDefaultSink())
    }

    @Test
    fun wpctlAbove100IsShownAs100() {
        val tool = WpctlTool("wpctl") { if (it[1] == "get-volume") "Volume: 1.20" else null }
        assertEquals(MasterVolume(100, false), tool.readDefaultSink()!!.volume)
    }

    @Test
    fun amixerFallsBackToPcmAndKeepsBalanceOnWrite() {
        val calls = mutableListOf<List<String>>()
        val tool = AmixerTool("amixer") { cmd ->
            calls += cmd
            when {
                cmd.contains("sget") && cmd.contains("Master") -> null
                cmd.contains("sget") -> "  Front Left: Playback 10 [20%] [on]\n  Front Right: Playback 40 [80%] [on]"
                else -> ""
            }
        }
        val reading = tool.readDefaultSink()!!
        assertEquals("alsa:PCM", reading.name)
        assertEquals(MasterVolume(50, false), reading.volume)
        tool.writeVolumes(reading.channels.map { it / 2 })
        assertEquals(listOf("amixer", "-q", "sset", "PCM", "10%,40%"), calls.last())
        tool.writeMute(true)
        assertEquals(listOf("amixer", "-q", "sset", "PCM", "mute"), calls.last())
        assertEquals(false, AmixerTool("amixer") { null }.writeMute(true), "nothing was read: nothing is written")
    }

    private class Stub(
        override val label: String,
        var sink: SinkReading? = null,
    ) : PulseTool {
        var subscribed = 0
        var ended: (() -> Unit)? = null
        var closed = false
        val volumes = mutableListOf<List<Long>>()

        override fun readDefaultSink() = sink
        override fun writeVolumes(channels: List<Long>): Boolean = true.also { volumes += channels }
        override fun writeMute(muted: Boolean) = true
        override fun subscribe(onChange: () -> Unit, onEnd: () -> Unit): AutoCloseable {
            subscribed++
            ended = onEnd
            return AutoCloseable { closed = true }
        }
    }

    private fun reading(name: String = "s") = SinkReading(name, listOf(32768L), false)

    @Test
    fun theFirstBackendThatAnswersIsChosenAndRecordedOnce() {
        val a = Stub("libpulse")
        val b = Stub("pactl", reading())
        val c = Stub("wpctl", reading())
        val said = mutableListOf<String>()
        val chain = BackendChain(listOf(a, b, c)) { said += it }
        assertNull(chain.subscribe({}, {}), "nothing chosen yet")
        repeat(3) { assertNotNull(chain.readDefaultSink()) }
        assertEquals("pactl", chain.label)
        assertEquals(1, said.size, said.toString())
        assertTrue("pactl" in said.single())
        chain.writeVolumes(listOf(1L))
        assertEquals(1, b.volumes.size)
        assertTrue(a.volumes.isEmpty() && c.volumes.isEmpty())
    }

    @Test
    fun noBackendMeansNullAndNoWrites() {
        val chain = BackendChain(listOf(Stub("a"), Stub("b"))) { }
        assertNull(chain.readDefaultSink())
        assertEquals(false, chain.writeVolumes(listOf(1L)))
        assertEquals(false, chain.writeMute(true))
        assertNull(chain.subscribe({}, {}))
    }

    @Test
    fun aFailingChoiceFallsBackAndTheOldSubscriptionEnds() {
        val a = Stub("libpulse", reading())
        val b = Stub("pactl", reading())
        val said = mutableListOf<String>()
        val chain = BackendChain(listOf(a, b)) { said += it }
        chain.readDefaultSink()
        var ends = 0
        assertNotNull(chain.subscribe({}, { ends++ }))
        a.sink = null // the server went away, pactl still answers
        assertNotNull(chain.readDefaultSink())
        assertEquals("pactl", chain.label)
        assertEquals(1, ends, "the adapter is told to subscribe again")
        assertTrue(a.closed)
        assertEquals(2, said.size)
        a.sink = reading() // libpulse is back, but the choice is kept until it fails
        chain.readDefaultSink()
        assertEquals("pactl", chain.label)
        b.sink = null
        chain.readDefaultSink()
        assertEquals("libpulse", chain.label)
        assertEquals(3, said.size)
    }

    @Test
    fun aBackendThatThrowsIsSkipped() {
        val broken = object : PulseTool {
            override fun readDefaultSink(): SinkReading? = error("boom")
            override fun writeVolumes(channels: List<Long>) = false
            override fun writeMute(muted: Boolean) = false
            override fun subscribe(onChange: () -> Unit, onEnd: () -> Unit): AutoCloseable? = null
        }
        val ok = Stub("pactl", reading())
        val chain = BackendChain(listOf(broken, ok)) { }
        assertNotNull(chain.readDefaultSink())
        assertEquals("pactl", chain.label)
    }

    @Test
    fun theAdapterFollowsEveryBackendTheSameWayThroughTheChain() {
        // Echo handling lives in the model, not in a backend: the same fake behind the chain gives the same answers.
        val stub = Stub("wpctl", SinkReading("s", listOf(MasterVolumeScale.toPulse(50)), false))
        val model = PulseSinkVolume(BackendChain(listOf(stub)) { }, WriteEchoes({ 0L }))
        model.refresh()
        assertEquals(MasterVolume(50, false), model.flows.volume.value)
        stub.sink = SinkReading("s", listOf(MasterVolumeScale.toPulse(70)), false)
        model.refresh()
        assertEquals(MasterVolume(70, false), model.flows.volume.value)
        assertSame(stub, stub)
    }

    @Test
    fun aSystemAbove100PercentIsShown100AndNotTurnedDown() {
        val stub = Stub("pactl", SinkReading("s", listOf(98304L, 98304L), false)) // 150 %
        val model = PulseSinkVolume(stub, WriteEchoes({ 0L }))
        model.refresh()
        assertEquals(MasterVolume(100, false), model.flows.volume.value)
        model.noteLevel(100)
        model.writeLevel(100)
        assertTrue(stub.volumes.isEmpty(), "asking for 100 again leaves 150 as it is")
        model.writeLevel(80)
        assertEquals(List(2) { MasterVolumeScale.toPulse(80) }, stub.volumes.single())
    }
}
