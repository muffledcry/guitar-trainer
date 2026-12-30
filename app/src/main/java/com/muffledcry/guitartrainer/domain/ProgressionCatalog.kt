package com.muffledcry.guitartrainer.domain

import kotlin.math.abs

enum class PositionZone(val displayName: String, val targetFret: Int) {
    OPEN("Open / Low (0–4)", 1),
    MID_NECK("Mid-Neck (5–8)", 5),
    UPPER_NECK("Upper-Neck (8–12)", 9),
}

data class ProgressionStepTemplate(
    val romanNumeral: String,
    val semitoneOffset: Int,
    val quality: ChordQuality,
    val beats: Int = 4,
)

data class ProgressionTemplate(
    val id: String,
    val name: String,
    val style: String,
    val description: String,
    val steps: List<ProgressionStepTemplate>,
)

data class ResolvedProgressionChord(
    val index: Int,
    val romanNumeral: String,
    val symbol: String,
    val rootPitchClass: Int,
    val quality: ChordQuality,
    val voicing: ChordVoicing,
    val beats: Int,
)

data class ResolvedProgression(
    val template: ProgressionTemplate,
    val keySignature: KeySignature,
    val positionZone: PositionZone,
    val chords: List<ResolvedProgressionChord>,
)

object ProgressionCatalog {

    val all: List<ProgressionTemplate> = listOf(
        ProgressionTemplate(
            id = "pop_axis",
            name = "I – V – vi – IV",
            style = "Pop / Rock",
            description = "The most recognizable four-chord progression in modern songwriting.",
            steps = listOf(
                ProgressionStepTemplate("I", 0, ChordQuality.MAJOR),
                ProgressionStepTemplate("V", 7, ChordQuality.MAJOR),
                ProgressionStepTemplate("vi", 9, ChordQuality.MINOR),
                ProgressionStepTemplate("IV", 5, ChordQuality.MAJOR),
            ),
        ),
        ProgressionTemplate(
            id = "classic_145",
            name = "I – IV – V – I",
            style = "Folk / Rock",
            description = "Essential tonic, subdominant, and dominant cadence.",
            steps = listOf(
                ProgressionStepTemplate("I", 0, ChordQuality.MAJOR),
                ProgressionStepTemplate("IV", 5, ChordQuality.MAJOR),
                ProgressionStepTemplate("V", 7, ChordQuality.MAJOR),
                ProgressionStepTemplate("I", 0, ChordQuality.MAJOR),
            ),
        ),
        ProgressionTemplate(
            id = "jazz_251",
            name = "ii7 – V7 – Imaj7",
            style = "Jazz",
            description = "The cornerstone harmonic cadence of jazz standards and voice leading.",
            steps = listOf(
                ProgressionStepTemplate("ii7", 2, ChordQuality.MINOR_7),
                ProgressionStepTemplate("V7", 7, ChordQuality.DOMINANT_7),
                ProgressionStepTemplate("Imaj7", 0, ChordQuality.MAJOR_7),
            ),
        ),
        ProgressionTemplate(
            id = "blues_12bar",
            name = "I7 – IV7 – I7 – V7 – IV7 – I7",
            style = "Blues",
            description = "Classic dominant-7th blues turnaround for rhythm and soloing.",
            steps = listOf(
                ProgressionStepTemplate("I7", 0, ChordQuality.DOMINANT_7),
                ProgressionStepTemplate("IV7", 5, ChordQuality.DOMINANT_7),
                ProgressionStepTemplate("I7", 0, ChordQuality.DOMINANT_7),
                ProgressionStepTemplate("V7", 7, ChordQuality.DOMINANT_7),
                ProgressionStepTemplate("IV7", 5, ChordQuality.DOMINANT_7),
                ProgressionStepTemplate("I7", 0, ChordQuality.DOMINANT_7),
            ),
        ),
        ProgressionTemplate(
            id = "fifties_doowop",
            name = "I – vi – IV – V",
            style = "50s / Soul",
            description = "Smooth descending bass line into a classic turnaround.",
            steps = listOf(
                ProgressionStepTemplate("I", 0, ChordQuality.MAJOR),
                ProgressionStepTemplate("vi", 9, ChordQuality.MINOR),
                ProgressionStepTemplate("IV", 5, ChordQuality.MAJOR),
                ProgressionStepTemplate("V", 7, ChordQuality.MAJOR),
            ),
        ),
        ProgressionTemplate(
            id = "andalusian",
            name = "i – bVII – bVI – V",
            style = "Flamenco / Minor Rock",
            description = "Descending Phrygian cadence resolving with a dramatic dominant V.",
            steps = listOf(
                ProgressionStepTemplate("i", 0, ChordQuality.MINOR),
                ProgressionStepTemplate("bVII", 10, ChordQuality.MAJOR),
                ProgressionStepTemplate("bVI", 8, ChordQuality.MAJOR),
                ProgressionStepTemplate("V", 7, ChordQuality.MAJOR),
            ),
        ),
        ProgressionTemplate(
            id = "minor_145",
            name = "i – iv – v – i",
            style = "Natural Minor",
            description = "Pure natural minor harmonic cycle.",
            steps = listOf(
                ProgressionStepTemplate("i", 0, ChordQuality.MINOR),
                ProgressionStepTemplate("iv", 5, ChordQuality.MINOR),
                ProgressionStepTemplate("v", 7, ChordQuality.MINOR),
                ProgressionStepTemplate("i", 0, ChordQuality.MINOR),
            ),
        ),
        ProgressionTemplate(
            id = "canon",
            name = "I – V – vi – iii – IV – I – IV – V",
            style = "Classical / Ballad",
            description = "Pachelbel's timeless descending sequence across diatonic triads.",
            steps = listOf(
                ProgressionStepTemplate("I", 0, ChordQuality.MAJOR),
                ProgressionStepTemplate("V", 7, ChordQuality.MAJOR),
                ProgressionStepTemplate("vi", 9, ChordQuality.MINOR),
                ProgressionStepTemplate("iii", 4, ChordQuality.MINOR),
                ProgressionStepTemplate("IV", 5, ChordQuality.MAJOR),
                ProgressionStepTemplate("I", 0, ChordQuality.MAJOR),
                ProgressionStepTemplate("IV", 5, ChordQuality.MAJOR),
                ProgressionStepTemplate("V", 7, ChordQuality.MAJOR),
            ),
        ),
    )

    fun resolveProgression(
        progression: ProgressionTemplate,
        keySignature: KeySignature,
        positionZone: PositionZone = PositionZone.OPEN,
        tuning: GuitarTuning = GuitarTuning.STANDARD,
    ): ResolvedProgression {
        val resolvedChords = progression.steps.mapIndexed { idx, step ->
            val chordRoot = (keySignature.rootPitchClass + step.semitoneOffset) % 12
            val voicings = ChordCatalog.generateVoicings(chordRoot, step.quality, tuning)
            val bestVoicing = voicings.minByOrNull { abs(it.baseFret - positionZone.targetFret) }
                ?: voicings.first()
            ResolvedProgressionChord(
                index = idx,
                romanNumeral = step.romanNumeral,
                symbol = bestVoicing.symbol(keySignature),
                rootPitchClass = chordRoot,
                quality = step.quality,
                voicing = bestVoicing,
                beats = step.beats,
            )
        }
        return ResolvedProgression(
            template = progression,
            keySignature = keySignature,
            positionZone = positionZone,
            chords = resolvedChords,
        )
    }
}
