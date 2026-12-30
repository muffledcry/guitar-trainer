package com.muffledcry.guitartrainer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RhythmTrainerTest {

    @Test
    fun clampBpm_andStepIntervals_followSubdivisions() {
        assertEquals(40, RhythmTrainer.clampBpm(10))
        assertEquals(220, RhythmTrainer.clampBpm(300))
        assertEquals(500L, RhythmTrainer.stepIntervalMs(120, RhythmSubdivision.QUARTER))
        assertEquals(250L, RhythmTrainer.stepIntervalMs(120, RhythmSubdivision.EIGHTH))
        assertEquals(167L, RhythmTrainer.stepIntervalMs(120, RhythmSubdivision.TRIPLET))
        assertEquals(125L, RhythmTrainer.stepIntervalMs(120, RhythmSubdivision.SIXTEENTH))
    }

    @Test
    fun downbeatAndQuarterBeat_trackMeasuresAcrossTimeSignatures() {
        assertEquals(8, RhythmTrainer.totalStepsPerMeasure(TimeSignature.FOUR_FOUR, RhythmSubdivision.EIGHTH))
        assertTrue(RhythmTrainer.isDownbeat(0, TimeSignature.FOUR_FOUR, RhythmSubdivision.EIGHTH))
        assertTrue(RhythmTrainer.isDownbeat(8, TimeSignature.FOUR_FOUR, RhythmSubdivision.EIGHTH))
        assertFalse(RhythmTrainer.isDownbeat(4, TimeSignature.FOUR_FOUR, RhythmSubdivision.EIGHTH))
        assertTrue(RhythmTrainer.isQuarterBeat(2, RhythmSubdivision.EIGHTH))
        assertFalse(RhythmTrainer.isQuarterBeat(3, RhythmSubdivision.EIGHTH))
        assertEquals(3, RhythmTrainer.currentBeatNumber(4, TimeSignature.FOUR_FOUR, RhythmSubdivision.EIGHTH))
        assertEquals(1, RhythmTrainer.currentBeatNumber(8, TimeSignature.FOUR_FOUR, RhythmSubdivision.EIGHTH))
    }

    @Test
    fun clickMidi_distinguishesAccentBeatAndSubdivision() {
        assertEquals(76, RhythmTrainer.clickMidi(isDownbeat = true, isBeat = true, accentDownbeat = true))
        assertEquals(69, RhythmTrainer.clickMidi(isDownbeat = true, isBeat = true, accentDownbeat = false))
        assertEquals(69, RhythmTrainer.clickMidi(isDownbeat = false, isBeat = true))
        assertEquals(64, RhythmTrainer.clickMidi(isDownbeat = false, isBeat = false))
    }

    @Test
    fun evaluateTapTempo_averagesRecentTapsAndIgnoresStaleGaps() {
        assertNull(RhythmTrainer.evaluateTapTempo(listOf(1000L)))
        val steady = RhythmTrainer.evaluateTapTempo(listOf(1000L, 1500L, 2000L, 2500L))
        assertNotNull(steady)
        assertEquals(120, steady!!.bpm)
        assertEquals(3, steady.intervalCount)

        // Old tap > 3s earlier should be ignored.
        val afterGap = RhythmTrainer.evaluateTapTempo(listOf(0L, 5000L, 6000L, 7000L))
        assertNotNull(afterGap)
        assertEquals(60, afterGap!!.bpm)
        assertEquals(2, afterGap.intervalCount)
    }

    @Test
    fun measureBeatTimingOffset_reportsOnBeatEarlyAndLate() {
        assertEquals(0L, RhythmTrainer.measureBeatTimingOffset(1000L, 1000L, 500L))
        assertEquals(20L, RhythmTrainer.measureBeatTimingOffset(1520L, 1000L, 500L))
        assertTrue(RhythmTrainer.isOnBeat(20L))
        assertTrue(RhythmTrainer.timingOffsetLabel(20L).startsWith("On beat"))

        assertEquals(-40L, RhythmTrainer.measureBeatTimingOffset(1460L, 1000L, 500L))
        assertTrue(RhythmTrainer.timingOffsetLabel(-40L).startsWith("Early"))

        assertEquals(60L, RhythmTrainer.measureBeatTimingOffset(1560L, 1000L, 500L))
        assertTrue(RhythmTrainer.timingOffsetLabel(60L).startsWith("Late"))
    }
}
