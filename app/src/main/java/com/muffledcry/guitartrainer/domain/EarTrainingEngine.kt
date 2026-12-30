package com.muffledcry.guitartrainer.domain

import kotlin.random.Random

enum class EarTrainingMode(val label: String) {
    CHORD("Identify Chord"),
    MELODY("Identify Scale / Melody"),
}

data class EarTrainingQuestion(
    val mode: EarTrainingMode,
    val prompt: String,
    val keySignature: KeySignature,
    val midiSequence: List<Int>,
    val isChord: Boolean,
    val correctAnswer: String,
    val options: List<String>,
    val explanation: String,
    val revealScaleType: ScaleType? = null,
    val revealChordQuality: ChordQuality? = null,
)

object EarTrainingEngine {

    private val chordPool = listOf(
        ChordQuality.MAJOR,
        ChordQuality.MINOR,
        ChordQuality.DOMINANT_7,
        ChordQuality.MAJOR_7,
        ChordQuality.MINOR_7,
        ChordQuality.DIMINISHED,
        ChordQuality.AUGMENTED,
        ChordQuality.SUS2,
        ChordQuality.SUS4,
    )

    private val scalePool = listOf(
        ScaleType.MAJOR,
        ScaleType.NATURAL_MINOR,
        ScaleType.MINOR_PENTATONIC,
        ScaleType.BLUES,
        ScaleType.DORIAN,
        ScaleType.LYDIAN,
        ScaleType.MIXOLYDIAN,
        ScaleType.PHRYGIAN_DOMINANT,
        ScaleType.HARMONIC_MINOR,
    )

    fun generateQuestion(
        mode: EarTrainingMode,
        keySignature: KeySignature,
        tuning: GuitarTuning = GuitarTuning.STANDARD,
        random: Random = Random.Default,
    ): EarTrainingQuestion {
        return when (mode) {
            EarTrainingMode.CHORD -> {
                val target = chordPool[random.nextInt(chordPool.size)]
                val voicing = ChordCatalog.generateVoicings(keySignature.rootPitchClass, target, tuning).first()
                val midiNotes = voicing.soundedNotes(tuning, keySignature).map { it.midi }
                val options = (listOf(target) + (chordPool - target).shuffled(random).take(3))
                    .shuffled(random)
                    .map { it.displayName }

                EarTrainingQuestion(
                    mode = EarTrainingMode.CHORD,
                    prompt = "Listen to the chord in ${keySignature.displayName} and identify its quality",
                    keySignature = keySignature,
                    midiSequence = midiNotes,
                    isChord = true,
                    correctAnswer = target.displayName,
                    options = options,
                    explanation = "${voicing.symbol(keySignature)} uses intervals ${target.formula} (${voicing.name}).",
                    revealChordQuality = target,
                )
            }
            EarTrainingMode.MELODY -> {
                val target = scalePool[random.nextInt(scalePool.size)]
                val baseMidi = 48 + keySignature.rootPitchClass
                val scaleMidis = (target.intervals + 12).map { baseMidi + it }
                // A complete ascending scale is a basic ear exercise. The
                // previous truncated form omitted degree 7, so Major and
                // Mixolydian could present identical audible questions.
                val phrase = scaleMidis
                val options = (listOf(target) + (scalePool - target).shuffled(random).take(3))
                    .shuffled(random)
                    .map { it.displayName }

                EarTrainingQuestion(
                    mode = EarTrainingMode.MELODY,
                    prompt = "Listen to the complete scale exercise in ${keySignature.displayName} and identify the scale or mode",
                    keySignature = keySignature,
                    midiSequence = phrase,
                    isChord = false,
                    correctAnswer = target.displayName,
                    options = options,
                    explanation = "${target.displayName} (${target.degreeLabels.joinToString("–")}): ${target.characterDescription}",
                    revealScaleType = target,
                )
            }
        }
    }
}
