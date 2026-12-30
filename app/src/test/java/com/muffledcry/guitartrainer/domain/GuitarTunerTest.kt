package com.muffledcry.guitartrainer.domain

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

class GuitarTunerTest {
    private fun signal(hz: Double, rate: Int = 44100, harmonic: Boolean = true): ShortArray =
        ShortArray(rate * GuitarPitchDetector.FRAME_MS / 1000) { index ->
            val seconds = index.toDouble() / rate
            val phase = 2 * PI * hz * seconds
            // Deterministic damped string-like signal with multiple partials.
            val fundamental = 0.28 * sin(phase)
            val partials = if (harmonic) 0.16 * sin(2 * phase) + 0.08 * sin(3 * phase) else 0.0
            ((fundamental + partials) * exp(-seconds * 4.0) * Short.MAX_VALUE).toInt().toShort()
        }

    @Test
    fun detectsAllOpenStringsInEveryTuningAtPhoneSampleRates() {
        for (rate in listOf(44100, 48000, 22050)) {
            for (tuning in GuitarTuning.entries) for (target in GuitarTuner.targets(tuning)) {
                val pitch = GuitarPitchDetector.detect(signal(target.frequencyHz, rate), rate)
                assertNotNull("No pitch: ${tuning.name} ${target.label} at $rate", pitch)
                assertTrue("Wrong pitch: ${target.label} at $rate: $pitch", abs(GuitarTuner.cents(pitch!!.frequencyHz, target.frequencyHz)) < 4.0)
                assertTrue(pitch.confidence >= 0.78)
            }
        }
    }

    @Test
    fun detectsDropDDetunedWithStrongHarmonicAndCorrectSigns() {
        val target = GuitarTuner.targets(GuitarTuning.DROP_D)[0]
        for (cents in listOf(-24.0, 17.0)) {
            val hz = target.frequencyHz * 2.0.pow(cents / 1200.0)
            val rate = 48000
            val samples = ShortArray(rate * GuitarPitchDetector.FRAME_MS / 1000) {
                val phase = 2.0 * PI * hz * it / rate
                // Fundamental is weaker than the octave.
                ((0.16 * sin(phase) + 0.30 * sin(2 * phase) + 0.06 * sin(3 * phase)) * Short.MAX_VALUE).toInt().toShort()
            }
            val estimate = GuitarPitchDetector.detect(samples, rate)
            assertNotNull(estimate)
            val reading = GuitarTuner.reading(estimate!!.frequencyHz, GuitarTuning.DROP_D)!!
            assertEquals(0, reading.target!!.stringIndex)
            assertEquals("D2", reading.target!!.label)
            assertEquals(cents, reading.cents!!, 4.0)
            assertFalse(reading.inTune)
        }
    }

    @Test
    fun rejectsSilenceUnpitchedNoiseAndInvalidInput() {
        val rate = 48000
        val n = rate * GuitarPitchDetector.FRAME_MS / 1000
        assertNull(GuitarPitchDetector.detect(ShortArray(n), rate))
        assertNull(GuitarPitchDetector.detect(ShortArray(n) { 300 }, rate)) // DC does not count as signal
        val random = Random(11)
        assertNull(GuitarPitchDetector.detect(ShortArray(n) { random.nextInt(-13000, 13001).toShort() }, rate))
        assertNull(GuitarPitchDetector.detect(ShortArray(4), rate))
        assertNull(GuitarTuner.reading(Double.NaN, GuitarTuning.STANDARD))
        assertNull(GuitarTuner.reading(-1.0, GuitarTuning.STANDARD))
    }

    @Test
    fun targetsHonorTuningStringOctaveAndCalibration() {
        val drop = GuitarTuner.targets(GuitarTuning.DROP_D)
        assertEquals(listOf("D2", "A2", "D3", "G3", "B3", "E4"), drop.map { it.label })
        assertEquals(listOf(6, 5, 4, 3, 2, 1), drop.map { it.stringNumber })
        assertEquals(73.416, drop[0].frequencyHz, 0.01)
        assertEquals(146.832, drop[2].frequencyHz, 0.01)
        assertEquals(442.0 / 440.0, GuitarTuner.targets(GuitarTuning.STANDARD, 442.0)[0].frequencyHz / GuitarTuner.targets(GuitarTuning.STANDARD)[0].frequencyHz, 1e-9)
        assertEquals("Eb2", GuitarTuner.targets(GuitarTuning.HALF_STEP_DOWN)[0].label)
        assertEquals(2, GuitarTuner.reading(146.832, GuitarTuning.DROP_D)!!.target!!.stringIndex)
        assertTrue(GuitarTuner.reading(73.416, GuitarTuning.DROP_D)!!.inTune)
        assertEquals(0, GuitarTuner.reading(73.416, GuitarTuning.DROP_D, manualString = 0)!!.target!!.stringIndex)
        assertNull(GuitarTuner.reading(92.499, GuitarTuning.STANDARD)!!.target) // F#2, too far from either nearest open string
        assertTrue(abs(GuitarTuner.reading(146.832, GuitarTuning.DROP_D, manualString = 0)!!.cents!!) > 1100.0)
    }

    @Test
    fun smoothingRequiresConsistencyAndClearsStaleReadingOnSilence() {
        val smoother = TunerPitchSmoother()
        assertNull(smoother.update(PitchEstimate(73.4, .9)))
        assertNotNull(smoother.update(PitchEstimate(73.5, .9)))
        assertNull(smoother.update(PitchEstimate(110.0, .9)))
        assertNotNull(smoother.update(PitchEstimate(110.1, .9)))
        assertNull(smoother.update(null))
        assertNull(smoother.update(PitchEstimate(110.0, .9)))
        assertNull(smoother.update(PitchEstimate(110.0, .2)))
        assertNull(smoother.update(PitchEstimate(110.0, .9)))
    }
}
