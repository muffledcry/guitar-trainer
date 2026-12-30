package com.muffledcry.guitartrainer.domain

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

enum class TimeSignature(val label: String, val beatsPerMeasure: Int) {
    FOUR_FOUR("4/4", 4),
    THREE_FOUR("3/4", 3),
    SIX_EIGHT("6/8", 6),
    FIVE_FOUR("5/4", 5),
    SEVEN_EIGHT("7/8", 7),
}

enum class RhythmSubdivision(val label: String, val stepsPerBeat: Int) {
    QUARTER("Quarter", 1),
    EIGHTH("8th", 2),
    TRIPLET("Triplet", 3),
    SIXTEENTH("16th", 4),
}

data class TapTempoResult(
    val bpm: Int,
    val intervalCount: Int,
)

/**
 * Pure Kotlin metronome and rhythm-drill calculations.
 * Uses Karplus-Strong compatible MIDI pitches for warm acoustic clicks.
 */
object RhythmTrainer {
    const val MIN_BPM: Int = 40
    const val MAX_BPM: Int = 220
    const val ON_BEAT_TOLERANCE_MS: Long = 35L
    const val MAX_TAP_GAP_MS: Long = 3_000L
    const val MAX_RETAINED_TAPS: Int = 8

    fun clampBpm(bpm: Int): Int = bpm.coerceIn(MIN_BPM, MAX_BPM)

    fun beatIntervalMs(bpm: Int): Long =
        (60_000.0 / clampBpm(bpm)).roundToLong().coerceAtLeast(1L)

    fun stepIntervalMs(bpm: Int, subdivision: RhythmSubdivision): Long =
        (60_000.0 / (clampBpm(bpm) * subdivision.stepsPerBeat)).roundToLong().coerceAtLeast(1L)

    fun totalStepsPerMeasure(timeSignature: TimeSignature, subdivision: RhythmSubdivision): Int =
        timeSignature.beatsPerMeasure * subdivision.stepsPerBeat

    fun isDownbeat(stepIndex: Int, timeSignature: TimeSignature, subdivision: RhythmSubdivision): Boolean {
        val total = totalStepsPerMeasure(timeSignature, subdivision)
        return total > 0 && (stepIndex % total) == 0
    }

    fun isQuarterBeat(stepIndex: Int, subdivision: RhythmSubdivision): Boolean =
        (stepIndex % subdivision.stepsPerBeat) == 0

    fun currentBeatNumber(stepIndex: Int, timeSignature: TimeSignature, subdivision: RhythmSubdivision): Int {
        val total = totalStepsPerMeasure(timeSignature, subdivision)
        val normalized = if (total > 0) stepIndex % total else 0
        return (normalized / subdivision.stepsPerBeat) + 1
    }

    /** Acoustic click pitches for downbeat accent, main beat, and subdivision tick. */
    fun clickMidi(isDownbeat: Boolean, isBeat: Boolean, accentDownbeat: Boolean = true): Int = when {
        isDownbeat && accentDownbeat -> 76 // E5
        isBeat -> 69 // A4
        else -> 64 // E4
    }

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

    /** Returns signed timing offset in ms relative to the nearest expected beat. */
    fun measureBeatTimingOffset(nowMs: Long, lastBeatEpochMs: Long, beatIntervalMs: Long): Long {
        if (beatIntervalMs <= 0L || lastBeatEpochMs <= 0L) return 0L
        val elapsed = ((nowMs - lastBeatEpochMs) % beatIntervalMs + beatIntervalMs) % beatIntervalMs
        return if (elapsed <= beatIntervalMs / 2L) elapsed else elapsed - beatIntervalMs
    }

    fun isOnBeat(offsetMs: Long): Boolean = abs(offsetMs) <= ON_BEAT_TOLERANCE_MS

    fun timingOffsetLabel(offsetMs: Long): String = when {
        isOnBeat(offsetMs) -> "On beat (${if (offsetMs >= 0) "+$offsetMs" else "$offsetMs"} ms)"
        offsetMs < 0 -> "Early ($offsetMs ms)"
        else -> "Late (+$offsetMs ms)"
    }
}
