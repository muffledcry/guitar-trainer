package com.muffledcry.guitartrainer.domain

import kotlin.math.abs
import kotlin.math.floor

/** Original study mapped to the same timed score renderer as imported music. */
fun LessonExercise.asPracticeScore(lesson: Lesson): SheetPiece {
    val parts = meter.split("/")
    val beatsPerMeasure = ((parts.getOrNull(0)?.toFloatOrNull() ?: 4f) * 4f /
        (parts.getOrNull(1)?.toFloatOrNull()?.takeIf { it > 0f } ?: 4f))
    var onset = 0f
    val events = steps.map { step ->
        val measure = floor((onset + 0.0001f) / beatsPerMeasure).toInt() + 1
        val measureStart = abs(onset - (measure - 1) * beatsPerMeasure) < 0.0001f
        val pitches = step.tones.sortedBy { it.midi }.map {
            SheetPitch(it.midi, "${it.label} ${it.rightHand}", step.durationBeats, true, it.stringIndex, it.fret)
        }
        val first = pitches.firstOrNull()
        val event = SheetNoteEvent(first?.midi, step.durationBeats,
            pitches.joinToString(" + ") { it.label }.ifEmpty { "Rest" },
            first?.stringIndex, first?.fret, pitches, onset, measure, measureStart)
        onset += step.durationBeats
        event
    }
    return SheetPiece("exercise-${lesson.id}", title, "FretSight original exercise", "Study",
        lesson.preset.keySignature, meter, bpm, tuning, events)
}
