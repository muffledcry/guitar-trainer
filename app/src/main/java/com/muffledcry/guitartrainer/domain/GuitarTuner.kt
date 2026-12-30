package com.muffledcry.guitartrainer.domain

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

data class PitchEstimate(val frequencyHz: Double, val confidence: Double)

data class TunerTarget(
    val stringIndex: Int,
    val midi: Int,
    val label: String,
    val frequencyHz: Double,
) {
    val stringNumber: Int get() = 6 - stringIndex
}

data class TunerReading(
    val frequencyHz: Double,
    val detectedNote: String,
    val target: TunerTarget?,
    val cents: Double?,
) {
    val inTune: Boolean get() = cents?.let { abs(it) <= 3.0 } ?: false
}

/** Equal-tempered string targets use the selected guitar tuning, not standard tuning. */
object GuitarTuner {
    fun frequency(midi: Int, referenceAHz: Double = 440.0): Double {
        require(referenceAHz.isFinite() && referenceAHz in 430.0..450.0)
        return referenceAHz * 2.0.pow((midi - 69) / 12.0)
    }

    fun cents(measuredHz: Double, targetHz: Double): Double =
        1200.0 * ln(measuredHz / targetHz) / ln(2.0)

    fun targets(tuning: GuitarTuning, referenceAHz: Double = 440.0): List<TunerTarget> =
        tuning.openStringMidi.mapIndexed { index, midi ->
            TunerTarget(
                stringIndex = index,
                midi = midi,
                label = tuning.stringLabels[index].replaceFirstChar { it.uppercase() } + (midi / 12 - 1),
                frequencyHz = frequency(midi, referenceAHz),
            )
        }

    fun reading(
        frequencyHz: Double,
        tuning: GuitarTuning,
        manualString: Int? = null,
        referenceAHz: Double = 440.0,
    ): TunerReading? {
        if (!frequencyHz.isFinite() || frequencyHz !in 45.0..500.0) return null
        val targets = targets(tuning, referenceAHz)
        val midi = floor(69.0 + 12.0 * ln(frequencyHz / referenceAHz) / ln(2.0) + 0.5).toInt()
        val detectedNote = NoteSpelling.spellPitchClassWithOctave(
            midi, if (tuning == GuitarTuning.HALF_STEP_DOWN) KeySignature.EB_MAJOR else KeySignature.C_MAJOR,
        )
        // Auto mode only recommends a string within reasonable tuning distance,
        // not a distant string that could encourage dangerous over-tightening.
        val target = if (manualString != null) targets.getOrNull(manualString)
        else targets.minByOrNull { abs(cents(frequencyHz, it.frequencyHz)) }
            ?.takeIf { abs(cents(frequencyHz, it.frequencyHz)) <= 150.0 }
        return TunerReading(frequencyHz, detectedNote, target, target?.let { cents(frequencyHz, it.frequencyHz) })
    }
}

/**
 * Lightweight YIN-style fundamental detector. The period search uses a fixed
 * comparison window and cumulative mean normalized difference, with sub-
 * sample interpolation. Averaging before decimation keeps this practical at
 * microphone sample rates while retaining low D2 (73.42 Hz) resolution.
 *
 * This estimates a single plucked string, not chords. Confidence and silence
 * rejection avoid reporting a convincing note from unpitched background noise.
 */
object GuitarPitchDetector {
    const val FRAME_MS = 180
    private const val MIN_HZ = 50.0
    private const val MAX_HZ = 460.0

    fun detect(samples: ShortArray, sampleRate: Int): PitchEstimate? {
        if (sampleRate !in 8000..96000 || samples.size !in (sampleRate / 10)..(sampleRate / 2)) return null
        val decimation = (sampleRate / 12000).coerceAtLeast(1)
        val sampleRateReduced = sampleRate.toDouble() / decimation
        val count = samples.size / decimation
        val signal = DoubleArray(count)
        for (i in signal.indices) {
            var sum = 0.0
            for (j in 0 until decimation) sum += samples[i * decimation + j]
            signal[i] = sum / (decimation * 32768.0)
        }
        val mean = signal.average()
        var energy = 0.0
        for (i in signal.indices) {
            signal[i] -= mean
            energy += signal[i] * signal[i]
        }
        if (sqrt(energy / count) < 0.002) return null

        val maxLag = ceil(sampleRateReduced / MIN_HZ).toInt().coerceAtMost(count / 2 - 2)
        val minLag = floor(sampleRateReduced / MAX_HZ).toInt().coerceAtLeast(2)
        if (maxLag <= minLag + 2) return null
        val window = count - maxLag - 2
        val difference = DoubleArray(maxLag + 2)
        difference[0] = 1.0
        var running = 0.0
        for (lag in 1..maxLag + 1) {
            var sum = 0.0
            for (i in 0 until window) {
                val delta = signal[i] - signal[i + lag]
                sum += delta * delta
            }
            running += sum
            difference[lag] = if (running > 1e-12) sum * lag / running else 1.0
        }
        var lag = minLag
        // Find first strong local minimum instead of automatically choosing
        // the deepest (longest) minimum, which can be an octave too low.
        while (lag <= maxLag && difference[lag] >= 0.14) lag++
        if (lag > maxLag) {
            lag = (minLag..maxLag).minByOrNull { difference[it] } ?: return null
            if (difference[lag] > 0.22) return null
        }
        while (lag < maxLag && difference[lag + 1] < difference[lag]) lag++

        // A strong octave harmonic can obscure the fundamental. Accept a
        // longer period only if substantially better than the first minimum.
        val doubled = lag * 2
        if (doubled <= maxLag) {
            val left = (doubled - 2).coerceAtLeast(minLag)
            val right = (doubled + 2).coerceAtMost(maxLag)
            val alternative = (left..right).minByOrNull { difference[it] } ?: lag
            if (difference[alternative] + 0.045 < difference[lag] &&
                difference[alternative] < difference[lag] * 0.55
            ) lag = alternative
        }

        val left = difference[lag - 1]
        val middle = difference[lag]
        val right = difference[lag + 1]
        val denominator = left - 2.0 * middle + right
        val adjustment = if (abs(denominator) > 1e-12) (0.5 * (left - right) / denominator).coerceIn(-0.5, 0.5) else 0.0
        val frequency = sampleRateReduced / (lag + adjustment)
        val confidence = (1.0 - middle).coerceIn(0.0, 1.0)
        return if (frequency in MIN_HZ..MAX_HZ && confidence >= 0.78) PitchEstimate(frequency, confidence) else null
    }
}

/** Requires two consistent windows and clears immediately on silence/unknown pitch. */
class TunerPitchSmoother {
    private val recent = ArrayDeque<Double>()

    fun update(pitch: PitchEstimate?): Double? {
        if (pitch == null || !pitch.frequencyHz.isFinite() || pitch.frequencyHz !in 50.0..460.0 || !pitch.confidence.isFinite() || pitch.confidence < 0.78) {
            recent.clear()
            return null
        }
        val frequency = pitch.frequencyHz
        if (recent.lastOrNull()?.let { abs(GuitarTuner.cents(frequency, it)) > 30.0 } == true) recent.clear()
        recent.addLast(frequency)
        if (recent.size > 3) recent.removeFirst()
        if (recent.size < 2) return null
        val values = recent.sorted()
        return if (values.size == 2) (values[0] + values[1]) / 2.0 else values[1]
    }
}
