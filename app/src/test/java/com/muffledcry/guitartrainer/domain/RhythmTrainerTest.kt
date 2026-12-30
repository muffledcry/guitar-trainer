package com.muffledcry.guitartrainer.domain

import com.muffledcry.guitartrainer.audio.KarplusStrongSynthesizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RhythmTrainerTest {

    @Test
    fun clampBpm_andMeasureDurations_respectWrittenMeterDenominatorsAndTempoUnit() {
        assertEquals(40, RhythmTrainer.clampBpm(10))
        assertEquals(220, RhythmTrainer.clampBpm(300))

        // Quarter = 120 exact measure durations per review spec (GT-M3-02)
        assertEquals(2000L, RhythmTrainer.measureDurationMs(120, TimeSignature.FOUR_FOUR, TempoUnit.QUARTER))
        assertEquals(1500L, RhythmTrainer.measureDurationMs(120, TimeSignature.THREE_FOUR, TempoUnit.QUARTER))
        assertEquals(2500L, RhythmTrainer.measureDurationMs(120, TimeSignature.FIVE_FOUR, TempoUnit.QUARTER))
        assertEquals(1500L, RhythmTrainer.measureDurationMs(120, TimeSignature.SIX_EIGHT, TempoUnit.QUARTER))
        assertEquals(1750L, RhythmTrainer.measureDurationMs(120, TimeSignature.SEVEN_EIGHT, TempoUnit.QUARTER))

        // Compound 6/8 at dotted quarter = 120 -> 1000 ms/measure
        assertEquals(1000L, RhythmTrainer.measureDurationMs(120, TimeSignature.SIX_EIGHT, TempoUnit.DOTTED_QUARTER))
    }

    @Test
    fun groupAccents_andUnitPulses_modelCompoundSixEightAndOddSevenEight() {
        assertEquals(setOf(1, 4), RhythmTrainer.groupAccentUnits(TimeSignature.SIX_EIGHT))
        assertEquals(setOf(1, 3, 5), RhythmTrainer.groupAccentUnits(TimeSignature.SEVEN_EIGHT, SevenEightGrouping.TWO_TWO_THREE))
        assertEquals(setOf(1, 3, 6), RhythmTrainer.groupAccentUnits(TimeSignature.SEVEN_EIGHT, SevenEightGrouping.TWO_THREE_TWO))
        assertEquals(setOf(1, 4, 6), RhythmTrainer.groupAccentUnits(TimeSignature.SEVEN_EIGHT, SevenEightGrouping.THREE_TWO_TWO))

        assertEquals(12, RhythmTrainer.totalStepsPerMeasure(TimeSignature.SIX_EIGHT, RhythmSubdivision.TWO))
        assertTrue(RhythmTrainer.isDownbeat(0, TimeSignature.SIX_EIGHT, RhythmSubdivision.TWO))
        assertTrue(RhythmTrainer.isDownbeat(12, TimeSignature.SIX_EIGHT, RhythmSubdivision.TWO))
        assertEquals(4, RhythmTrainer.currentUnitNumber(6, TimeSignature.SIX_EIGHT, RhythmSubdivision.TWO))
        assertTrue(RhythmTrainer.isUnitPulse(6, RhythmSubdivision.TWO))
        assertFalse(RhythmTrainer.isUnitPulse(7, RhythmSubdivision.TWO))
    }

    @Test
    fun advanceDeadlineNanos_preventsDriftAndSkipsCatchUpBursts() {
        val step = RhythmTrainer.stepIntervalNanos(120, TimeSignature.FOUR_FOUR, RhythmSubdivision.PULSE)
        assertEquals(500_000_000L, step)

        var deadline = 1_000_000_000L
        repeat(200) {
            deadline = RhythmTrainer.advanceDeadlineNanos(deadline, deadline, step)
        }
        assertEquals(1_000_000_000L + 200L * step, deadline)

        // Late wakeup by 3.2 steps skips directly past now without firing catch-up bursts.
        val lateNow = deadline + (step * 3) + (step / 5)
        val skipped = RhythmTrainer.advanceDeadlineNanos(deadline, lateNow, step)
        assertTrue("Expected next deadline strictly after lateNow", skipped > lateNow)
        assertTrue("Expected next deadline within one step of lateNow", skipped - lateNow <= step)
    }

    @Test
    fun synthesizeClick_generatesShortBoundedPcmBuffer() {
        val click = KarplusStrongSynthesizer.synthesizeClick(1280.0, durationMs = 25)
        assertTrue(click.size in 1000..1200)
        assertTrue(click.any { it != 0.toShort() })
    }

    @Test
    fun evaluateTapTempo_averagesRecentTapsAndIgnoresStaleGaps() {
        assertNull(RhythmTrainer.evaluateTapTempo(listOf(1000L)))
        val steady = RhythmTrainer.evaluateTapTempo(listOf(1000L, 1500L, 2000L, 2500L))
        assertNotNull(steady)
        assertEquals(120, steady!!.bpm)
        assertEquals(3, steady.intervalCount)

        val afterGap = RhythmTrainer.evaluateTapTempo(listOf(0L, 5000L, 6000L, 7000L))
        assertNotNull(afterGap)
        assertEquals(60, afterGap!!.bpm)
        assertEquals(2, afterGap.intervalCount)
    }

    @Test
    fun measurePulseTimingOffsetMs_reportsScheduledPulseLabelsHonestly() {
        val pulse = 500_000_000L
        assertEquals(0L, RhythmTrainer.measurePulseTimingOffsetMs(1_000_000_000L, 1_000_000_000L, pulse))
        assertEquals(20L, RhythmTrainer.measurePulseTimingOffsetMs(1_520_000_000L, 1_000_000_000L, pulse))
        assertTrue(RhythmTrainer.isOnBeat(20L))
        assertTrue(RhythmTrainer.timingOffsetLabel(20L).contains("vs scheduled"))

        assertEquals(-40L, RhythmTrainer.measurePulseTimingOffsetMs(1_460_000_000L, 1_000_000_000L, pulse))
        assertTrue(RhythmTrainer.timingOffsetLabel(-40L).startsWith("Early"))

        assertEquals(60L, RhythmTrainer.measurePulseTimingOffsetMs(1_560_000_000L, 1_000_000_000L, pulse))
        assertTrue(RhythmTrainer.timingOffsetLabel(60L).startsWith("Late"))
    }
}
