package com.muffledcry.guitartrainer.domain

import kotlin.random.Random

enum class EarTrainingMode(val label: String) {
    CHORD("Identify Chord"),
    MELODY("Identify Scale / Melody"),
    DIRECTION("Pitch Direction"),
    INTERVAL("Identify Interval"),
}

enum class EarTrainingDifficulty(val label: String) {
    BEGINNER("Foundations"),
    INTERMEDIATE("Developing"),
    ADVANCED("Advanced"),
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
        difficulty: EarTrainingDifficulty = EarTrainingDifficulty.ADVANCED,
    ): EarTrainingQuestion {
        return when (mode) {
            EarTrainingMode.CHORD -> {
                val pool = when (difficulty) {
                    EarTrainingDifficulty.BEGINNER -> listOf(ChordQuality.MAJOR, ChordQuality.MINOR)
                    EarTrainingDifficulty.INTERMEDIATE -> chordPool.take(5)
                    EarTrainingDifficulty.ADVANCED -> chordPool
                }
                val target = pool.random(random)
                val voicing = ChordCatalog.generateVoicings(keySignature.rootPitchClass, target, tuning).first()
                val midiNotes = voicing.soundedNotes(tuning, keySignature).map { it.midi }
                val options = (listOf(target) + (pool - target).shuffled(random).take(3))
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
                val pool = when (difficulty) {
                    EarTrainingDifficulty.BEGINNER -> scalePool.take(2)
                    EarTrainingDifficulty.INTERMEDIATE -> scalePool.take(4)
                    EarTrainingDifficulty.ADVANCED -> scalePool
                }
                val target = pool.random(random)
                val baseMidi = 48 + keySignature.rootPitchClass
                val scaleMidis = (target.intervals + 12).map { baseMidi + it }
                // A complete ascending scale is a basic ear exercise. The
                // previous truncated form omitted degree 7, so Major and
                // Mixolydian could present identical audible questions.
                val phrase = scaleMidis
                val options = (listOf(target) + (pool - target).shuffled(random).take(3))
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
            EarTrainingMode.DIRECTION -> {
                val direction = listOf(-1, 0, 1).random(random)
                val distance = when (difficulty) {
                    EarTrainingDifficulty.BEGINNER -> listOf(5, 7, 12).random(random)
                    EarTrainingDifficulty.INTERMEDIATE -> random.nextInt(2, 8)
                    EarTrainingDifficulty.ADVANCED -> random.nextInt(1, 13)
                }
                val first = 52 + random.nextInt(9)
                val second = first + direction * distance
                val answer = when (direction) { -1 -> "Lower"; 1 -> "Higher"; else -> "Same pitch" }
                EarTrainingQuestion(mode, "Is the second pitch higher, lower, or the same?",
                    keySignature, listOf(first, second), false, answer,
                    listOf("Higher", "Lower", "Same pitch"), "Second note: $answer.")
            }
            EarTrainingMode.INTERVAL -> {
                val intervals = mapOf(0 to "Unison", 1 to "Minor second", 2 to "Major second",
                    3 to "Minor third", 4 to "Major third", 5 to "Perfect fourth",
                    6 to "Tritone", 7 to "Perfect fifth", 8 to "Minor sixth",
                    9 to "Major sixth", 10 to "Minor seventh", 11 to "Major seventh", 12 to "Octave")
                val pool = when (difficulty) {
                    EarTrainingDifficulty.BEGINNER -> listOf(0, 4, 7, 12)
                    EarTrainingDifficulty.INTERMEDIATE -> listOf(0, 1, 2, 3, 4, 5, 7, 12)
                    EarTrainingDifficulty.ADVANCED -> intervals.keys.toList()
                }
                val semitones = pool.random(random)
                val first = 48 + keySignature.rootPitchClass + random.nextInt(5)
                val direction = if (difficulty == EarTrainingDifficulty.BEGINNER || random.nextBoolean()) 1 else -1
                val answer = intervals.getValue(semitones)
                EarTrainingQuestion(mode, "Listen to the two notes and name their interval",
                    keySignature, listOf(first, first + direction * semitones), false, answer,
                    (listOf(semitones) + (pool - semitones).shuffled(random).take(3)).shuffled(random).map(intervals::getValue),
                    "$answer spans $semitones semitone${if (semitones == 1) "" else "s"}.")
            }
        }
    }
}
