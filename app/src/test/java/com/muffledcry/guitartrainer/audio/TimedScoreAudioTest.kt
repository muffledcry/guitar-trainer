package com.muffledcry.guitartrainer.audio

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class TimedScoreAudioTest {
    @Test fun chordPitchesStartAtSameSampleAndKeepIndependentDurations() {
        val notes = listOf(48 to 100L, 55 to 300L)
        val synth = KarplusStrongSynthesizer
        val mixed = synth.synthesizeSimultaneous(notes)
        val shorter = synth.synthesizeNote(48, 100, .4f)
        val longer = synth.synthesizeNote(55, 300, .4f)
        assertEquals(longer.size, mixed.size)
        mixed.indices.forEach { i ->
            val expected = (shorter.getOrNull(i)?.toInt() ?: 0) + longer[i].toInt()
            assertTrue(abs(mixed[i].toInt() - expected.coerceIn(-32768, 32767)) <= 1)
        }
    }

    @Test fun recordingPlayerRetainsSimultaneousAttackLengthsForTransport() {
        val player = NoOpGuitarAudioPlayer()
        player.playTimedPitches(listOf(48 to 700L, 55 to 350L))
        assertEquals(listOf(listOf(48 to 700L, 55 to 350L)), player.playedTimedPitches)
        assertEquals(listOf(listOf(48,55)), player.playedChords)
    }
}
