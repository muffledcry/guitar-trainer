package com.muffledcry.guitartrainer.domain

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class EarTrainingDifficultyTest {
    @Test
    fun beginnerChordTrainingOnlyUsesMajorAndMinor() {
        repeat(30) { seed ->
            val q = EarTrainingEngine.generateQuestion(EarTrainingMode.CHORD, KeySignature.C_MAJOR,
                random = Random(seed), difficulty = EarTrainingDifficulty.BEGINNER)
            assertEquals(setOf(ChordQuality.MAJOR.displayName, ChordQuality.MINOR.displayName), q.options.toSet())
        }
    }
    @Test
    fun intervalAndDirectionActivitiesHaveAudiblyCorrectAnswers() {
        repeat(40) { seed ->
            val direction = EarTrainingEngine.generateQuestion(EarTrainingMode.DIRECTION, KeySignature.C_MAJOR,
                random = Random(seed), difficulty = EarTrainingDifficulty.BEGINNER)
            val delta = direction.midiSequence[1] - direction.midiSequence[0]
            assertEquals(if (delta > 0) "Higher" else if (delta < 0) "Lower" else "Same pitch", direction.correctAnswer)
            val interval = EarTrainingEngine.generateQuestion(EarTrainingMode.INTERVAL, KeySignature.C_MAJOR,
                random = Random(seed), difficulty = EarTrainingDifficulty.BEGINNER)
            val distance = kotlin.math.abs(interval.midiSequence[1] - interval.midiSequence[0])
            assertEquals(mapOf(0 to "Unison", 4 to "Major third", 7 to "Perfect fifth", 12 to "Octave")[distance], interval.correctAnswer)
            assertEquals(4, interval.options.distinct().size)
        }
    }
}
