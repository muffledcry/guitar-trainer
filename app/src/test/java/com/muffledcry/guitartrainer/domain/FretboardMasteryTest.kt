package com.muffledcry.guitartrainer.domain

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class FretboardMasteryTest {
    @Test
    fun allModesUseOnlyPlayablePitchesInScopeAcrossEveryTuning() {
        for (tuning in GuitarTuning.entries) for (mode in MasteryMode.entries) {
            val config = MasteryConfig(tuning = tuning, mode = mode, firstFret = 0, lastFret = 12,
                stringMask = 0b101101, questionCount = 25, naturalsOnly = false)
            val random = Random(19)
            var round = FretboardMastery.start(config, random)
            var previous: Pair<Int, FretPosition?>? = null
            while (!round.finished) {
                val q = round.question!!
                assertNotEquals(previous, q.midi to q.position)
                previous = q.midi to q.position
                assertTrue(config.locations(q.midi).isNotEmpty())
                if (q.position != null) assertEquals(q.midi, config.midiAt(q.position))
                if (mode.expectsPosition) {
                    round = round.answerPosition(config.locations(q.midi).last())
                } else {
                    assertEquals(4, q.options.distinct().size)
                    assertTrue(q.midi in q.options)
                    round = round.answerPitch(q.midi)
                }
                assertEquals(MasteryOutcome.CORRECT, round.feedback!!.outcome)
                round = round.advance(random)
            }
            assertEquals(25, round.correct)
            assertEquals(100, round.accuracy)
            assertEquals(25, round.bestStreak)
        }
    }

    @Test
    fun sameMidiAtDifferentPositionsAcceptedButWrongOctaveRejected() {
        val config = MasteryConfig(mode = MasteryMode.STAFF_TO_FRET, firstFret = 0, lastFret = 15, naturalsOnly = false, questionCount = 100)
        val random = Random(41)
        var round = FretboardMastery.start(config, random)
        var multiple = false
        repeat(100) {
            val q = round.question!!
            val matches = config.locations(q.midi)
            if (matches.size > 1) multiple = true
            assertEquals(MasteryOutcome.CORRECT, round.answerPosition(matches.last()).feedback!!.outcome)
            val otherOctave = config.positions().firstOrNull { config.midiAt(it) != q.midi && config.midiAt(it)!! % 12 == q.midi % 12 }
            if (otherOctave != null) assertEquals(MasteryOutcome.INCORRECT, round.answerPosition(otherOctave).feedback!!.outcome)
            round = round.answerPosition(matches.first()).advance(random)
        }
        assertTrue(multiple)
    }

    @Test
    fun revealCountersAndOneUseAnswerAndAdvance() {
        val config = MasteryConfig(firstFret = 0, lastFret = 0, stringMask = 1, questionCount = 2)
        var round = FretboardMastery.start(config, Random(1))
        assertSame(round, round.advance())
        assertSame(round, round.answerPosition(FretPosition(1, 0)))
        assertSame(round, round.answerPitch(round.question!!.midi))
        round = round.reveal()
        assertEquals(1, round.answered)
        assertEquals(1, round.revealed)
        assertEquals(1, round.weakNotes.single().second.misses)
        assertSame(round, round.reveal())
        round = round.advance()
        round = round.answerPosition(FretPosition(0, 0))
        assertEquals(50, round.accuracy)
        assertTrue(round.complete)
        round = round.advance()
        assertTrue(round.finished)
        assertSame(round, round.advance())
        assertSame(round, round.reveal())
    }

    @Test
    fun invalidAndEmptyScopesFailWithoutGeneratingQuestion() {
        assertThrows(IllegalArgumentException::class.java) { MasteryConfig(firstFret = 5, lastFret = 1) }
        assertThrows(IllegalArgumentException::class.java) { MasteryConfig(stringMask = 0) }
        assertThrows(IllegalArgumentException::class.java) { MasteryConfig(stringMask = 64) }
        // Standard low E fret 2 = F# and no natural notes are available.
        assertThrows(IllegalArgumentException::class.java) {
            FretboardMastery.start(MasteryConfig(firstFret = 2, lastFret = 2, stringMask = 1, naturalsOnly = true))
        }
        val q = FretboardMastery.start(MasteryConfig(firstFret = 2, lastFret = 2, stringMask = 1, naturalsOnly = false)).question!!
        assertEquals(42, q.midi)
    }

    @Test
    fun optionsIncludeWrongOctaveAndAdaptiveReviewPrioritizesMisses() {
        val round = FretboardMastery.start(MasteryConfig(mode = MasteryMode.STAFF_TO_NAME), Random(8))
        val q = round.question!!
        val wrong = q.options.first { it != q.midi && it % 12 == q.midi % 12 }
        assertEquals(MasteryOutcome.INCORRECT, round.answerPitch(wrong).feedback!!.outcome)
        assertSame(round, round.answerPitch(127))
        assertTrue(PitchReview(10, 1).weight > PitchReview(10, 10).weight)
    }

    @Test
    fun allAdvertisedChordVoicingsHaveExactPitchClassesInEveryTuning() {
        for (tuning in GuitarTuning.entries) for (root in 0..11) for (quality in ChordQuality.entries) {
            val shapes = ChordCatalog.generateVoicings(root, quality, tuning)
            assertTrue("No voicing for $root $quality $tuning", shapes.isNotEmpty())
            val wanted = quality.intervals.map { (root + it) % 12 }.toSet()
            for (shape in shapes) {
                assertEquals("$root $quality $tuning ${shape.name}", wanted, shape.soundedNotes(tuning).map { it.pitchClass }.toSet())
                assertTrue(shape.frets.filterNotNull().all { it in 0..15 })
                val stopped = shape.frets.filterNotNull().filter { it > 0 }
                assertTrue(stopped.isEmpty() || stopped.max() - stopped.min() <= 4)
                if (shape.cagedShape == "Retuned" || shape.cagedShape == "Alternate") assertTrue(shape.fingers.all { it == null })
            }
        }
    }

    @Test
    fun keySignatureSpellingIncludesEsharpAndDistinctWrittenPitch() {
        assertEquals("E#", NoteSpelling.spellPitchClass(5, KeySignature.F_SHARP_MAJOR))
        assertEquals("E#4", NoteSpelling.spellPitchClassWithOctave(65, KeySignature.F_SHARP_MAJOR))
        val sharp = StaffMapper.mapMidiToStaff(65, KeySignature.F_SHARP_MAJOR)
        val natural = StaffMapper.mapMidiToStaff(64, KeySignature.F_SHARP_MAJOR)
        assertEquals(sharp.diatonicStepFromE4, natural.diatonicStepFromE4)
        assertEquals(Accidental.NONE, sharp.displayedAccidental)
        assertEquals(Accidental.NATURAL, natural.displayedAccidental)
    }

    @Test
    fun earScaleExercisesIncludeDistinguishingDegreesAndChordPromptsSoundTrueQuality() {
        val random = Random(17)
        val seen = mutableSetOf<ScaleType>()
        repeat(250) {
            val q = EarTrainingEngine.generateQuestion(EarTrainingMode.MELODY, KeySignature.C_MAJOR, random = random)
            val scale = q.revealScaleType!!
            seen += scale
            assertEquals(scale.intervals + 12, q.midiSequence.map { it - q.midiSequence.first() })
            assertEquals(4, q.options.distinct().size)
        }
        assertTrue(ScaleType.MAJOR in seen && ScaleType.MIXOLYDIAN in seen)
        for (tuning in GuitarTuning.entries) repeat(30) {
            val key = KeySignature.entries[random.nextInt(KeySignature.entries.size)]
            val q = EarTrainingEngine.generateQuestion(EarTrainingMode.CHORD, key, tuning, random)
            assertEquals(q.revealChordQuality!!.intervals.toSet(),
                q.midiSequence.map { Math.floorMod(it - key.rootPitchClass, 12) }.toSet())
        }
    }
}
