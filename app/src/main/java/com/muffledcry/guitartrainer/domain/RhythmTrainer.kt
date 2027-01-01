package com.muffledcry.guitartrainer.domain

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

fun interface RhythmClock {
    fun nowNanos(): Long
}

enum class TempoUnit(val label: String, val symbol: String, val quarterMultiplier: Double) {
    QUARTER("Quarter", "♩", 1.0),
    DOTTED_QUARTER("Dotted quarter", "♩.", 1.5),
}

enum class SevenEightGrouping(val label: String, val groups: List<Int>) {
    TWO_TWO_THREE("2+2+3", listOf(2, 2, 3)),
    TWO_THREE_TWO("2+3+2", listOf(2, 3, 2)),
    THREE_TWO_TWO("3+2+2", listOf(3, 2, 2)),
}

enum class TimeSignature(
    val label: String,
    val beatsPerMeasure: Int,
    val denominator: Int,
    val defaultGrouping: List<Int>,
) {
    FOUR_FOUR("4/4", 4, 4, listOf(4)),
    THREE_FOUR("3/4", 3, 4, listOf(3)),
    FIVE_FOUR("5/4", 5, 4, listOf(3, 2)),
    SIX_EIGHT("6/8", 6, 8, listOf(3, 3)),
    SEVEN_EIGHT("7/8", 7, 8, listOf(2, 2, 3)),
    ;

    val isCompound: Boolean get() = this == SIX_EIGHT
    val isAsymmetric: Boolean get() = this == FIVE_FOUR || this == SEVEN_EIGHT
    val unitName: String get() = if (denominator == 8) "eighth" else "quarter"

    fun groupingFor(sevenEightGrouping: SevenEightGrouping): List<Int> =
        if (this == SEVEN_EIGHT) sevenEightGrouping.groups else defaultGrouping
}

enum class RhythmSubdivision(val label: String, val stepsPerUnit: Int) {
    PULSE("Pulse", 1),
    TWO("×2", 2),
    THREE("×3", 3),
    FOUR("×4", 4),
}

data class TapTempoResult(
    val bpm: Int,
    val intervalCount: Int,
)

data class DeadlineAdvance(
    val nextStep: Long,
    val nextDeadlineNanos: Long,
    val skippedSteps: Long,
    val measuresCrossed: Long,
)

/**
 * Pure Kotlin monotonic metronome and rhythm-drill engine.
 * Models written meter denominators, compound 6/8 grouping, odd 7/8 groupings, and absolute nanosecond deadlines.
 */
object RhythmTrainer {
    const val MIN_BPM: Int = 40
    const val MAX_BPM: Int = 220
    const val NANOS_PER_MS: Long = 1_000_000L
    const val ON_BEAT_TOLERANCE_MS: Long = 35L
    const val MAX_TAP_GAP_MS: Long = 3_000L
    const val MAX_RETAINED_TAPS: Int = 8

    fun clampBpm(bpm: Int): Int = bpm.coerceIn(MIN_BPM, MAX_BPM)

    /** Effective quarter-note BPM accounting for the selected tempo unit (e.g., dotted quarter = 120 -> quarter = 180). */
    fun effectiveQuarterBpm(bpm: Int, tempoUnit: TempoUnit): Double =
        clampBpm(bpm) * tempoUnit.quarterMultiplier

    /** Duration of one written meter denominator unit (quarter for /4, eighth for /8) in nanoseconds. */
    fun unitIntervalNanos(
        bpm: Int,
        timeSignature: TimeSignature,
        tempoUnit: TempoUnit = TempoUnit.QUARTER,
    ): Long {
        val quarterBpm = effectiveQuarterBpm(bpm, tempoUnit)
        val unitScale = 4.0 / timeSignature.denominator.toDouble()
        return ((60_000_000_000.0 / quarterBpm) * unitScale).roundToLong().coerceAtLeast(NANOS_PER_MS)
    }

    /** Duration of one subdivision step in nanoseconds. */
    fun stepIntervalNanos(
        bpm: Int,
        timeSignature: TimeSignature,
        subdivision: RhythmSubdivision,
        tempoUnit: TempoUnit = TempoUnit.QUARTER,
    ): Long = (unitIntervalNanos(bpm, timeSignature, tempoUnit) / subdivision.stepsPerUnit)
        .coerceAtLeast(NANOS_PER_MS)

    /** Exact measure duration in milliseconds for the written meter and tempo unit. */
    fun measureDurationMs(
        bpm: Int,
        timeSignature: TimeSignature,
        tempoUnit: TempoUnit = TempoUnit.QUARTER,
    ): Long = ((unitIntervalNanos(bpm, timeSignature, tempoUnit) * timeSignature.beatsPerMeasure) / NANOS_PER_MS)

    fun totalStepsPerMeasure(timeSignature: TimeSignature, subdivision: RhythmSubdivision): Int =
        timeSignature.beatsPerMeasure * subdivision.stepsPerUnit

    fun isDownbeat(stepIndex: Int, timeSignature: TimeSignature, subdivision: RhythmSubdivision): Boolean {
        val total = totalStepsPerMeasure(timeSignature, subdivision)
        return total > 0 && (stepIndex % total) == 0
    }

    fun isUnitPulse(stepIndex: Int, subdivision: RhythmSubdivision): Boolean =
        (stepIndex % subdivision.stepsPerUnit) == 0

    /** 1-based written unit index inside the measure (e.g., 1..6 for 6/8, 1..7 for 7/8). */
    fun currentUnitNumber(stepIndex: Int, timeSignature: TimeSignature, subdivision: RhythmSubdivision): Int {
        val total = totalStepsPerMeasure(timeSignature, subdivision)
        val normalized = if (total > 0) ((stepIndex % total) + total) % total else 0
        return (normalized / subdivision.stepsPerUnit) + 1
    }

    /** Returns the 1-based indices that begin a rhythmic group (e.g., [1, 4] for 6/8, [1, 3, 5] for 7/8 2+2+3). */
    fun groupAccentUnits(
        timeSignature: TimeSignature,
        sevenEightGrouping: SevenEightGrouping = SevenEightGrouping.TWO_TWO_THREE,
    ): Set<Int> {
        val result = linkedSetOf<Int>()
        var cursor = 1
        for (size in timeSignature.groupingFor(sevenEightGrouping)) {
            result.add(cursor)
            cursor += size
        }
        return result
    }

    /**
     * Advances the musical step index and absolute monotonic deadline together.
     * Skips expired ticks without firing catch-up bursts and tracks crossed measure boundaries accurately.
     */
    fun advanceSchedule(
        currentStep: Long,
        currentDeadlineNanos: Long,
        nowNanos: Long,
        stepIntervalNanos: Long,
        stepsPerMeasure: Int,
    ): DeadlineAdvance {
        if (stepIntervalNanos <= 0L) {
            return DeadlineAdvance(
                nextStep = currentStep + 1L,
                nextDeadlineNanos = nowNanos,
                skippedSteps = 0L,
                measuresCrossed = 0L,
            )
        }
        val candidate = currentDeadlineNanos + stepIntervalNanos
        val stepsToAdvance = if (candidate > nowNanos) {
            1L
        } else {
            ((nowNanos - currentDeadlineNanos) / stepIntervalNanos) + 1L
        }
        val nextStep = currentStep + stepsToAdvance
        val nextDeadline = currentDeadlineNanos + stepsToAdvance * stepIntervalNanos
        val measuresCrossed = if (stepsPerMeasure > 0) {
            (nextStep / stepsPerMeasure) - (currentStep / stepsPerMeasure)
        } else 0L
        return DeadlineAdvance(
            nextStep = nextStep,
            nextDeadlineNanos = nextDeadline,
            skippedSteps = (stepsToAdvance - 1L).coerceAtLeast(0L),
            measuresCrossed = measuresCrossed.coerceAtLeast(0L),
        )
    }

    /**
     * Computes the next absolute monotonic deadline without accumulating relative drift
     * or firing catch-up bursts after late scheduler wakeups.
     */
    fun advanceDeadlineNanos(currentDeadlineNanos: Long, nowNanos: Long, stepIntervalNanos: Long): Long =
        advanceSchedule(
            currentStep = 0L,
            currentDeadlineNanos = currentDeadlineNanos,
            nowNanos = nowNanos,
            stepIntervalNanos = stepIntervalNanos,
            stepsPerMeasure = 1,
        ).nextDeadlineNanos

    fun evaluateTapTempo(tapTimesMs: List<Long>): TapTempoResult? {
        if (tapTimesMs.size < 2) return null
        val sorted = tapTimesMs.sorted()
        val recent = mutableListOf(sorted.last())
        for (i in sorted.lastIndex - 1 downTo 0) {
            if (recent.first() - sorted[i] > MAX_TAP_GAP_MS) break
            recent.add(0, sorted[i])
            if (recent.size >= MAX_RETAINED_TAPS) break
        }
        if (recent.size < 2) return null
        val intervals = recent.zipWithNext { a, b -> b - a }.filter { it > 0L }
        if (intervals.isEmpty()) return null
        val avgMs = intervals.average()
        val bpm = clampBpm((60_000.0 / avgMs).roundToInt())
        return TapTempoResult(bpm = bpm, intervalCount = intervals.size)
    }

    /** Returns signed timing offset in ms relative to the nearest scheduled pulse timestamp. */
    fun measurePulseTimingOffsetMs(nowNanos: Long, lastPulseNanos: Long, pulseIntervalNanos: Long): Long {
        if (pulseIntervalNanos <= 0L || lastPulseNanos <= 0L) return 0L
        val elapsedNanos = ((nowNanos - lastPulseNanos) % pulseIntervalNanos + pulseIntervalNanos) % pulseIntervalNanos
        val offsetNanos = if (elapsedNanos <= pulseIntervalNanos / 2L) elapsedNanos else elapsedNanos - pulseIntervalNanos
        return (offsetNanos.toDouble() / NANOS_PER_MS.toDouble()).roundToLong()
    }

    fun isOnBeat(offsetMs: Long): Boolean = abs(offsetMs) <= ON_BEAT_TOLERANCE_MS

    fun timingOffsetLabel(offsetMs: Long): String {
        val signed = if (offsetMs >= 0) "+$offsetMs" else "$offsetMs"
        return when {
            isOnBeat(offsetMs) -> "On pulse ($signed ms vs scheduled)"
            offsetMs < 0 -> "Early ($signed ms vs scheduled)"
            else -> "Late ($signed ms vs scheduled)"
        }
    }
}
