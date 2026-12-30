package com.muffledcry.guitartrainer.domain

import kotlin.random.Random

/** Explicit, reversible practice goals; a round's instrument and key never drift. */
enum class MasteryMode(val label: String, val usesStaff: Boolean, val expectsPosition: Boolean) {
    STAFF_TO_FRET("Staff → fret", true, true),
    NAME_TO_FRET("Note → fret", false, true),
    FRET_TO_NAME("Fret → note", false, false),
    STAFF_TO_NAME("Staff → note", true, false),
}

data class MasteryConfig(
    val tuning: GuitarTuning = GuitarTuning.STANDARD,
    val keySignature: KeySignature = KeySignature.C_MAJOR,
    val mode: MasteryMode = MasteryMode.STAFF_TO_FRET,
    val firstFret: Int = 0,
    val lastFret: Int = 5,
    /** Index 0 is low E / string 6, matching the existing fretboard. */
    val stringMask: Int = 0b111111,
    val naturalsOnly: Boolean = true,
    val questionCount: Int = 10,
    val adaptive: Boolean = true,
) {
    init {
        require(firstFret in 0..15 && lastFret in firstFret..15) { "Select frets from 0 to 15." }
        val allStrings = (1 shl tuning.openStringMidi.size) - 1
        require(stringMask != 0 && (stringMask and allStrings) == stringMask) { "Select at least one string." }
        require(questionCount in 1..100) { "Choose 1–100 questions." }
    }

    fun includes(position: FretPosition): Boolean =
        position.stringIndex in tuning.openStringMidi.indices &&
            (stringMask and (1 shl position.stringIndex)) != 0 &&
            position.fret in firstFret..lastFret

    fun positions(): List<FretPosition> = tuning.openStringMidi.indices.flatMap { string ->
        (firstFret..lastFret).map { fret -> FretPosition(string, fret) }.filter(::includes)
    }

    fun midiAt(position: FretPosition): Int? =
        if (includes(position)) tuning.midiAt(position.stringIndex, position.fret) else null

    fun locations(midi: Int): List<FretPosition> = positions().filter { midiAt(it) == midi }
}

data class MasteryQuestion(val midi: Int, val position: FretPosition? = null, val options: List<Int> = emptyList())
enum class MasteryOutcome { CORRECT, INCORRECT, REVEALED }

data class MasteryFeedback(
    val outcome: MasteryOutcome,
    val chosenPosition: FretPosition? = null,
    val chosenMidi: Int? = null,
)

data class PitchReview(val attempts: Int = 0, val correct: Int = 0) {
    val misses: Int get() = attempts - correct
    val weight: Int get() = if (attempts == 0) 6 else 1 + 8 * misses / attempts
}

/** Immutable round: invalid or duplicate actions return the same instance. */
@ConsistentCopyVisibility
data class MasteryRound internal constructor(
    val config: MasteryConfig,
    val question: MasteryQuestion?,
    val feedback: MasteryFeedback? = null,
    val answered: Int = 0,
    val correct: Int = 0,
    val revealed: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val review: Map<Int, PitchReview> = emptyMap(),
) {
    val finished: Boolean get() = question == null
    val complete: Boolean get() = answered == config.questionCount
    val accuracy: Int get() = if (answered == 0) 0 else correct * 100 / answered
    val weakNotes: List<Pair<Int, PitchReview>>
        get() = review.entries.filter { it.value.misses > 0 }
            .sortedWith(compareByDescending<Map.Entry<Int, PitchReview>> { it.value.misses }
                .thenBy { it.key }).map { it.key to it.value }

    fun answerPosition(position: FretPosition): MasteryRound {
        val q = question ?: return this
        if (!config.mode.expectsPosition || feedback != null) return this
        val midi = config.midiAt(position) ?: return this
        return record(MasteryFeedback(
            if (midi == q.midi) MasteryOutcome.CORRECT else MasteryOutcome.INCORRECT,
            chosenPosition = position, chosenMidi = midi,
        ))
    }

    fun answerPitch(midi: Int): MasteryRound {
        val q = question ?: return this
        if (config.mode.expectsPosition || feedback != null || midi !in q.options) return this
        return record(MasteryFeedback(
            if (midi == q.midi) MasteryOutcome.CORRECT else MasteryOutcome.INCORRECT, chosenMidi = midi,
        ))
    }

    fun reveal(): MasteryRound = if (question != null && feedback == null) {
        record(MasteryFeedback(MasteryOutcome.REVEALED))
    } else this

    private fun record(result: MasteryFeedback): MasteryRound {
        val q = question ?: return this
        if (feedback != null || complete) return this
        val hit = result.outcome == MasteryOutcome.CORRECT
        val old = review[q.midi] ?: PitchReview()
        val nextStreak = if (hit) streak + 1 else 0
        return copy(
            feedback = result, answered = answered + 1, correct = correct + if (hit) 1 else 0,
            revealed = revealed + if (result.outcome == MasteryOutcome.REVEALED) 1 else 0,
            streak = nextStreak, bestStreak = maxOf(bestStreak, nextStreak),
            review = review + (q.midi to PitchReview(old.attempts + 1, old.correct + if (hit) 1 else 0)),
        )
    }

    fun advance(
        random: Random = Random.Default,
        persistentCards: Map<Int, SpacedRepetitionCard> = emptyMap(),
        nowMs: Long = 0L,
    ): MasteryRound {
        if (feedback == null || finished) return this
        if (complete) return copy(question = null, feedback = null)
        return copy(
            question = FretboardMastery.nextQuestion(config, question, review, random, persistentCards, nowMs),
            feedback = null,
        )
    }
}

object FretboardMastery {
    private val naturals = setOf(0, 2, 4, 5, 7, 9, 11)

    private fun pool(config: MasteryConfig): List<MasteryQuestion> {
        val all = config.positions().map { pos ->
            MasteryQuestion(config.midiAt(pos)!!, if (config.mode == MasteryMode.FRET_TO_NAME) pos else null)
        }.filter { !config.naturalsOnly || Math.floorMod(it.midi, 12) in naturals }
        return if (config.mode == MasteryMode.FRET_TO_NAME) all else all.distinctBy { it.midi }
    }

    fun poolMidis(config: MasteryConfig): Set<Int> = pool(config).map { it.midi }.toSet()

    fun start(
        config: MasteryConfig,
        random: Random = Random.Default,
        persistentCards: Map<Int, SpacedRepetitionCard> = emptyMap(),
        nowMs: Long = 0L,
    ): MasteryRound {
        require(pool(config).isNotEmpty()) { "No notes match this scope. Widen the range or allow accidentals." }
        return MasteryRound(config, nextQuestion(config, null, emptyMap(), random, persistentCards, nowMs))
    }

    internal fun nextQuestion(
        config: MasteryConfig,
        previous: MasteryQuestion?,
        review: Map<Int, PitchReview>,
        random: Random,
        persistentCards: Map<Int, SpacedRepetitionCard> = emptyMap(),
        nowMs: Long = 0L,
    ): MasteryQuestion {
        val all = pool(config)
        val candidates = all.filter { previous == null || it.midi != previous.midi || it.position != previous.position }
            .ifEmpty { all }
        val weighted = candidates.map { q ->
            val weight = if (!config.adaptive) {
                1
            } else {
                val localWeight = review[q.midi]?.weight ?: 0
                val srsWeight = if (persistentCards.isNotEmpty() || nowMs > 0L) {
                    SpacedRepetitionScheduler.selectionWeight(persistentCards[q.midi], nowMs)
                } else {
                    0
                }
                when {
                    localWeight > 0 && srsWeight > 0 -> maxOf(localWeight, srsWeight)
                    srsWeight > 0 -> srsWeight
                    localWeight > 0 -> localWeight
                    else -> PitchReview().weight
                }
            }
            q to weight
        }
        var pick = random.nextInt(weighted.sumOf { it.second })
        val selected = weighted.first { (_, weight) -> (pick < weight).also { pick -= weight } }.first
        if (config.mode.expectsPosition) return selected

        // Include plausible same-pitch-class wrong octaves and nearby notes.
        // Questions are basic isolated pitches, not songs or pitch-class-only guesses.
        val pitch = selected.midi
        val wrong = listOf(pitch - 12, pitch + 12, pitch - 1, pitch + 1,
            pitch - 2, pitch + 2, pitch - 3, pitch + 3)
            .filter { it in 0..127 && (!config.naturalsOnly || it % 12 in naturals) }.distinct()
        val octaveWrong = wrong.filter { Math.floorMod(it - pitch, 12) == 0 }.shuffled(random).take(1)
        val distractors = octaveWrong + (wrong - octaveWrong.toSet()).shuffled(random).take(3 - octaveWrong.size)
        return selected.copy(options = (listOf(pitch) + distractors).shuffled(random))
    }
}
