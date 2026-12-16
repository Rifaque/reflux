package dev.reflux.desktop

import dev.reflux.core.playback.MasterVolume
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MasterVolumeSupportTest {
    @Test
    fun scalarsAndLevelsMapBothWays() {
        assertEquals(0, MasterVolumeScale.fromScalar(0f))
        assertEquals(100, MasterVolumeScale.fromScalar(1f))
        assertEquals(50, MasterVolumeScale.fromScalar(0.5f))
        assertEquals(37, MasterVolumeScale.fromScalar(0.374f))
        assertEquals(38, MasterVolumeScale.fromScalar(0.376f))
        assertEquals(100, MasterVolumeScale.fromScalar(1.7f))
        assertEquals(0, MasterVolumeScale.fromScalar(-0.2f))
        assertEquals(0, MasterVolumeScale.fromScalar(Float.NaN))
        for (level in 0..100) {
            assertEquals(level, MasterVolumeScale.fromScalar(MasterVolumeScale.toScalar(level)), "scalar $level")
            assertEquals(level, MasterVolumeScale.fromPulse(MasterVolumeScale.toPulse(level)), "pulse $level")
        }
        assertEquals(65536, MasterVolumeScale.toPulse(100))
        assertEquals(100, MasterVolumeScale.fromPulse(98304)) // 150 %
    }

    private class Clock(var now: Long = 0)

    private fun echoes(clock: Clock) = WriteEchoes({ clock.now })

    @Test
    fun theEchoOfTheNewestWriteIsOursAndAnOlderOneIsIgnored() {
        val clock = Clock()
        val echoes = echoes(clock)
        val known = MasterVolume(40, false)
        echoes.wrote(level = 41)
        clock.now += 10
        echoes.wrote(level = 45)
        clock.now += 10
        assertEquals(WriteEchoes.Verdict.STALE, echoes.judge(MasterVolume(41, false), known), "late echo of the older write")
        assertEquals(WriteEchoes.Verdict.OWN, echoes.judge(MasterVolume(45, false), known))
    }

    @Test
    fun aChangeElsewhereDuringADragIsOutside() {
        val clock = Clock()
        val echoes = echoes(clock)
        echoes.wrote(level = 50)
        echoes.wrote(level = 55)
        assertEquals(WriteEchoes.Verdict.OUTSIDE, echoes.judge(MasterVolume(20, false), MasterVolume(55, false)))
        assertEquals(WriteEchoes.Verdict.OUTSIDE, echoes.judge(MasterVolume(55, true), MasterVolume(55, false)), "mute changed elsewhere")
    }

    @Test
    fun writesAreForgottenAfterTheWindow() {
        val clock = Clock()
        val echoes = echoes(clock)
        val known = MasterVolume(60, false)
        echoes.wrote(level = 60)
        clock.now += 400
        assertEquals(WriteEchoes.Verdict.OUTSIDE, echoes.judge(MasterVolume(30, false), known))
        assertEquals(WriteEchoes.Verdict.OWN, echoes.judge(MasterVolume(60, false), known), "no change from what is known")
    }

    @Test
    fun aMuteWriteAndALevelWriteAreJudgedApart() {
        val clock = Clock()
        val echoes = echoes(clock)
        val known = MasterVolume(30, false)
        echoes.wrote(muted = true)
        assertEquals(WriteEchoes.Verdict.OWN, echoes.judge(MasterVolume(30, true), known))
        assertEquals(WriteEchoes.Verdict.OUTSIDE, echoes.judge(MasterVolume(80, true), known), "level moved elsewhere")
    }

    @Test
    fun aLateReportOfAnOlderWriteIsStaleOnlyByNumber() {
        val sequence = WriteSequence()
        val first = sequence.next()
        assertTrue(!sequence.isStale(first))
        val second = sequence.next()
        assertTrue(sequence.isStale(first))
        assertTrue(!sequence.isStale(second))
    }

    @Test
    fun theFlowsKeepOwnChangesOutOfTheOutsideOnes() {
        val flows = MasterVolumeFlows()
        assertNull(flows.volume.value)
        flows.own(MasterVolume(10, false))
        assertEquals(MasterVolume(10, false), flows.volume.value)
        flows.unreachable()
        assertNull(flows.volume.value)
    }
}
