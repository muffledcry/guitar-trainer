package com.muffledcry.guitartrainer.domain

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class IncrementalCurriculumTest {
    private val lessons = LessonCatalog.allLessons
    private fun lesson(id: String) = lessons.single { it.id == id }
    private fun exercise(id: String, hand: RightHandStyle) = LessonExercises.forLesson(lesson(id), hand)

    @Test fun pathIsProgressiveAndPreservesOriginalIds() {
        assertEquals(58, lessons.size)
        assertEquals(58, lessons.map { it.id }.toSet().size)
        assertEquals((1..58).toList(), lessons.map { it.number })
        assertEquals("lesson_01_open_strings", lessons.first().id)
        assertEquals("lesson_02_natural_notes", lessons[1].id)
        val originalIds = lessons.filter { it.id.matches(Regex("lesson_\\d\\d_.*")) }
        assertEquals(24, originalIds.size)
        assertTrue(lessons.zipWithNext().all { (a, b) -> a.tier.order <= b.tier.order })
        LessonTier.entries.forEach { tier ->
            val items = lessons.filter { it.tier == tier }
            assertTrue("At least ten lessons in ${tier.name}", items.size >= 10)
            assertTrue(items.any { it.focus == LessonFocus.SIGHT_READING })
            assertTrue(items.any { it.focus == LessonFocus.EAR_TRAINING || (tier == LessonTier.MASTERY && it.id == "lesson_ear_harmonic_function") })
            assertTrue(items.any { it.focus == LessonFocus.RHYTHM })
            assertTrue(items.any { it.focus == LessonFocus.TECHNIQUE })
        }
        assertEquals(EarTrainingMode.DIRECTION, lesson("lesson_ear_direction").earMode)
        assertEquals(EarTrainingMode.INTERVAL, lesson("lesson_ear_intervals").earMode)
        assertEquals(EarTrainingMode.CHORD, lesson("lesson_ear_major_minor").earMode)
        assertEquals(EarTrainingMode.MELODY, lesson("lesson_ear_transcription").earMode)
        lessons.forEach { item ->
            assertTrue(item.quizQuestions.isNotEmpty())
            item.quizQuestions.forEach { q ->
                assertTrue(q.correctIndex in q.options.indices)
                assertEquals(q.options.size, q.options.toSet().size)
                assertTrue(q.explanation.isNotBlank())
            }
        }
    }

    @Test fun naturalNotesUseStandardTuningAndExactOpenWindow() {
        val preset = lesson("lesson_02_natural_notes").preset
        assertEquals(GuitarTuning.STANDARD, preset.tuning)
        assertEquals(0..4, preset.fretRange)
        assertEquals(0, preset.positionIndex)
        val tones = exercise("lesson_02_natural_notes", RightHandStyle.PICK).steps.flatMap { it.tones }
        assertEquals(48, tones.first().midi)
        assertEquals(67, tones.maxOf { it.midi })
        assertTrue(tones.all { it.fret in 0..4 && it.midi % 12 in listOf(0,2,4,5,7,9,11) })
        assertEquals(GuitarTuning.DROP_D, lesson("lesson_20_alternate_tunings").preset.tuning)
        assertEquals(GuitarTuning.DADGAD, lesson("lesson_dadgad_drone").preset.tuning)
    }

    @Test fun everyExerciseUsesValidDistinctStringsAndTuningExactPitch() {
        lessons.forEach { lesson ->
            RightHandStyle.entries.forEach { hand ->
                val item = LessonExercises.forLesson(lesson, hand)
                assertEquals(lesson.preset.tuning, item.tuning)
                assertTrue("${lesson.id} is playable", item.steps.isNotEmpty() && item.steps.any { it.tones.isNotEmpty() })
                assertTrue(item.bpm in 30..140)
                val meter = item.meter.split("/").map(String::toInt)
                val bars = item.steps.sumOf { it.durationBeats.toDouble() } / (meter[0] * 4.0 / meter[1])
                assertEquals("Complete measures for ${lesson.id}", kotlin.math.round(bars), bars, .001)
                item.steps.forEach { step ->
                    assertTrue(step.durationBeats.isFinite() && step.durationBeats > 0)
                    val strings = step.tones.map { it.stringIndex }
                    assertEquals(strings.size, strings.distinct().size)
                    step.tones.forEach { tone ->
                        assertTrue(tone.stringIndex in 0..5)
                        assertTrue(tone.fret in 0..15)
                        assertEquals("${lesson.id} ${hand.name}", item.tuning.midiAt(tone.stringIndex, tone.fret), tone.midi)
                        assertEquals(NoteSpelling.spellPitchClassWithOctave(tone.midi, lesson.preset.keySignature), tone.label)
                        if (hand == RightHandStyle.FINGERSTYLE)
                            assertTrue(tone.rightHand in listOf("P","I","M","A") || tone.rightHand.startsWith("—"))
                        else
                            assertTrue(tone.rightHand in listOf("↓","↑") || tone.rightHand.startsWith("—"))
                    }
                    if (hand == RightHandStyle.FINGERSTYLE) {
                        assertTrue(step.tones.size <= 4)
                        assertEquals(step.tones.size, step.tones.map { it.rightHand }.distinct().size)
                    } else if (step.tones.size > 1) {
                        assertEquals(1, step.tones.map { it.rightHand }.distinct().size)
                        assertTrue(strings.sorted().zipWithNext().all { (a,b) -> b == a + 1 })
                    }
                }
            }
        }
    }

    @Test fun handNotationMatchesActualAttacksAndLegato() {
        val picked = exercise("lesson_rh_foundations", RightHandStyle.PICK).steps.flatMap { it.tones }.map { it.rightHand }
        assertEquals(List(8) { if (it % 2 == 0) "↓" else "↑" }, picked)
        val fingerstyle = exercise("lesson_rh_foundations", RightHandStyle.FINGERSTYLE).steps.flatMap { it.tones }.map { it.rightHand }
        assertEquals(listOf("P","I","M","A","P","A","M","I"), fingerstyle)
        RightHandStyle.entries.forEach { hand ->
            val legato = exercise("lesson_18_legato_techniques", hand).steps.flatMap { it.tones }.map { it.rightHand }
            assertEquals(listOf("— (H)", "— (P-off)", "— (H)", "— (P-off)"), legato.filter { it.startsWith("—") })
        }
    }

    @Test fun restsAndMeterDurationsSurviveBothHandStyles() {
        RightHandStyle.entries.forEach { hand ->
            val pulse = exercise("lesson_pulse_rests", hand)
            assertEquals(8f, pulse.steps.sumOf { it.durationBeats.toDouble() }.toFloat(), .0001f)
            assertTrue(pulse.steps.any { it.tones.isEmpty() && it.durationBeats == 1f })
            val compound = exercise("lesson_compound_meter", hand)
            assertEquals("6/8", compound.meter)
            assertEquals(6f, compound.steps.sumOf { it.durationBeats.toDouble() }.toFloat(), .0001f)
            val odd = exercise("lesson_24_odd_meters_ear_mastery", hand)
            assertEquals("7/8", odd.meter)
            assertEquals(7f, odd.steps.sumOf { it.durationBeats.toDouble() }.toFloat(), .0001f)
        }
        val rhythm = exercise("lesson_sixteenths", RightHandStyle.PICK)
        // The silent e-subdivision still counts: the following and is down.
        assertEquals("↓", rhythm.steps[2].tones.single().rightHand)
        assertEquals("↑", rhythm.steps[4].tones.single().rightHand)
    }

    @Test fun styleVariantsPreserveTotalTimeAndFingerstyleDoesNotFakeStrums() {
        lessons.forEach { lesson ->
            val p = LessonExercises.forLesson(lesson, RightHandStyle.PICK)
            val f = LessonExercises.forLesson(lesson, RightHandStyle.FINGERSTYLE)
                assertTrue(lesson.id, abs(p.steps.sumOf { it.durationBeats.toDouble() } - f.steps.sumOf { it.durationBeats.toDouble() }) < .001)
        }
        val chord = exercise("lesson_03_open_chords", RightHandStyle.FINGERSTYLE).steps.first().tones
        assertTrue(chord.size >= 3)
        assertEquals(chord.size, chord.map { it.rightHand }.distinct().size)
        assertEquals(ChordQuality.MAJOR.intervals.toSet(), chord.map { it.midi % 12 }.toSet())
    }
}
