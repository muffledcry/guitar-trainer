package com.muffledcry.guitartrainer.domain

import kotlin.math.floor
import kotlin.math.roundToInt

enum class LearnerGoal(val label: String, val focusHint: String) {
    SONGS_AND_STRUM("Songs & Strum", "Comfortable chord switches, steady groove, and musical phrasing."),
    ELECTRIC_LEAD("Electric Lead", "Clean articulation, call-and-response phrasing, and fretboard positions."),
    FINGERSTYLE_SOLO("Fingerstyle Solo", "Independent bass/melody voice control and relaxed tone."),
    PLAY_WITH_OTHERS("Play With Others", "Pocket, time feel, active listening, and comping choices."),
    WRITE_ARRANGE("Write & Arrange", "Simple motifs, voice leading, and personal song sketches."),
    GENERAL_FOUNDATION("General Foundation", "Balanced fretboard reading, ear, technique, and repertoire."),
}

enum class PracticePhase(val label: String, val isReview: Boolean) {
    WARM_UP("Warm-up", false),
    TARGETED_REVIEW("Spaced Review", true),
    EAR_READING("Ear & Reading", true),
    APPLICATION_PLAY("Play & Apply", false),
    REFLECTION("Reflection", false),
}

enum class StarterTaskMode(val label: String) {
    FREE_EXPLORE("Free Explore"),
    GUIDED_CHALLENGE("Guided"),
    PERFORMANCE("Perform"),
}

data class StarterPlayTask(
    val id: String,
    val title: String,
    val description: String,
    val mode: StarterTaskMode,
    val timeSignature: TimeSignature,
    val defaultBpm: Int,
    val minBpm: Int,
    val maxBpm: Int,
    val keySignature: KeySignature,
    val focusHint: String,
    val chordCue: String? = null,
    val rightHandStyle: RightHandStyle = RightHandStyle.PICK,
    val durationSeconds: Int = 60,
    val isOriginal: Boolean = true,
)

data class TodayPlanStep(
    val id: String,
    val phase: PracticePhase,
    val title: String,
    val prescription: String,
    val minutes: Int,
    val targetReps: Int,
    val completed: Boolean = false,
    val skipped: Boolean = false,
)

data class DeliberatePracticeSession(
    val targetBpm: Int,
    val currentLadderIndex: Int = 0,
    val cleanRepsCompleted: Int = 0,
    val cleanRepsGoal: Int = 3,
    val consecutiveSuccesses: Int = 0,
    val consecutiveMisses: Int = 0,
    val coachingNote: String = "Start slow and aim for relaxed, even attacks.",
) {
    val ladderBpms: List<Int> get() = TodayPracticePlanner.tempoLadder(targetBpm)
    val activeBpm: Int get() = ladderBpms[currentLadderIndex.coerceIn(0, ladderBpms.lastIndex)]
    val isReadyToRejoinPhrase: Boolean get() = cleanRepsCompleted >= cleanRepsGoal
}

data class PersonalSongCard(
    val id: String,
    val title: String,
    val artist: String = "",
    val sectionName: String = "Section A",
    val chordNotes: String = "",
    val targetBpm: Int = 72,
    val personalNotes: String = "",
)

data class ActiveVsReviewSummary(
    val activeMinutes: Int,
    val reviewMinutes: Int,
    val totalMinutes: Int,
    val completedSteps: Int,
    val skippedSteps: Int,
    val remainingSteps: Int,
)

/**
 * Pure Kotlin Today practice planner & deliberate-practice engine (issue #23).
 * Uses only original, rights-cleared starter exercises and local-first deterministic rules.
 */
object TodayPracticePlanner {
    val presetDurationsMinutes: List<Int> = listOf(3, 5, 15, 30, 45)
    const val MIN_CUSTOM_MINUTES: Int = 1
    const val MAX_CUSTOM_MINUTES: Int = 120

    /** Six complete, original, rights-cleared playable starter tasks across all three modes. */
    val starterTasks: List<StarterPlayTask> = listOf(
        StarterPlayTask(
            id = "starter_01_open_pulse",
            title = "Open-String Pulse",
            description = "Play one open string steady with the click; add a rest and answer with your own note.",
            mode = StarterTaskMode.FREE_EXPLORE,
            timeSignature = TimeSignature.FOUR_FOUR,
            defaultBpm = 64,
            minBpm = 45,
            maxBpm = 90,
            keySignature = KeySignature.G_MAJOR,
            focusHint = "Relaxed wrist, steady quarter-note attack, listen for space.",
            chordCue = "Open low E / A",
            durationSeconds = 45,
        ),
        StarterPlayTask(
            id = "starter_02_em_downbeats",
            title = "Em Downbeat Groove",
            description = "One easy open Em chord on beat 1 with open space between bars; strum or finger pluck.",
            mode = StarterTaskMode.GUIDED_CHALLENGE,
            timeSignature = TimeSignature.FOUR_FOUR,
            defaultBpm = 60,
            minBpm = 45,
            maxBpm = 84,
            keySignature = KeySignature.G_MAJOR,
            focusHint = "Let the chord ring cleanly across the bar before muting lightly.",
            chordCue = "Em (0-2-2-0-0-0)",
            durationSeconds = 60,
        ),
        StarterPlayTask(
            id = "starter_03_em_am_switch",
            title = "Em → Am Two-Bar Loop",
            description = "Two compatible open chords in 4/4, switching every two bars with root-bass or full strum.",
            mode = StarterTaskMode.GUIDED_CHALLENGE,
            timeSignature = TimeSignature.FOUR_FOUR,
            defaultBpm = 56,
            minBpm = 45,
            maxBpm = 65,
            keySignature = KeySignature.C_MAJOR,
            focusHint = "Prepare fingers one beat early during bar 2.",
            chordCue = "Em (2 bars) → Am (2 bars)",
            durationSeconds = 60,
        ),
        StarterPlayTask(
            id = "starter_04_call_response",
            title = "First-Position Call & Response",
            description = "Hear a short original 2-bar phrase in open position, then improvise your own 2-bar answer.",
            mode = StarterTaskMode.FREE_EXPLORE,
            timeSignature = TimeSignature.FOUR_FOUR,
            defaultBpm = 68,
            minBpm = 48,
            maxBpm = 96,
            keySignature = KeySignature.C_MAJOR,
            focusHint = "End your answer on C, E, or G to feel resolved.",
            chordCue = "C major open box (frets 0–3)",
            durationSeconds = 60,
        ),
        StarterPlayTask(
            id = "starter_05_compound_six_eight",
            title = "Compound 6/8 Pulse Groove",
            description = "Simple 6/8 counted groove grouped 3+3 with reliable downbeat and beat-4 accent.",
            mode = StarterTaskMode.GUIDED_CHALLENGE,
            timeSignature = TimeSignature.SIX_EIGHT,
            defaultBpm = 72,
            minBpm = 48,
            maxBpm = 108,
            keySignature = KeySignature.G_MAJOR,
            focusHint = "Feel two swaying pulses (1–2–3, 4–5–6) instead of six flat hits.",
            chordCue = "G / Em open pulse",
            rightHandStyle = RightHandStyle.FINGERSTYLE,
            durationSeconds = 60,
        ),
        StarterPlayTask(
            id = "starter_06_full_study",
            title = "Complete Original Study",
            description = "Play one short self-contained study with loop, slow rehearsal, and full performance mode.",
            mode = StarterTaskMode.PERFORMANCE,
            timeSignature = TimeSignature.THREE_FOUR,
            defaultBpm = 76,
            minBpm = 50,
            maxBpm = 110,
            keySignature = KeySignature.D_MAJOR,
            focusHint = "Keep phrasing musical from first note through the final ring.",
            chordCue = "Original 3/4 study",
            rightHandStyle = RightHandStyle.FINGERSTYLE,
            durationSeconds = 60,
        ),
    )

    /**
     * Exact research-lead minute prescriptions:
     * 3 min (guitar in hand): 1 warm-up, 1 spaced review, 1 play (0 ear, 0 reflection)
     * 5 min: 1 / 1 / 1 / 1 / 1
     * 15 min: 2 / 4 / 3 / 5 / 1
     * 30 min: 4 / 8 / 6 / 10 / 2
     * 45 min: 5 / 12 / 10 / 15 / 3
     * Any other duration N in 1..120 allocates proportionally using largest-remainder rounding so sum == N.
     */
    fun allocateMinutes(totalMinutes: Int): Map<PracticePhase, Int> {
        val clamped = totalMinutes.coerceIn(MIN_CUSTOM_MINUTES, MAX_CUSTOM_MINUTES)
        return when (clamped) {
            3 -> linkedMapOf(
                PracticePhase.WARM_UP to 1,
                PracticePhase.TARGETED_REVIEW to 1,
                PracticePhase.EAR_READING to 0,
                PracticePhase.APPLICATION_PLAY to 1,
                PracticePhase.REFLECTION to 0,
            )
            5 -> linkedMapOf(
                PracticePhase.WARM_UP to 1,
                PracticePhase.TARGETED_REVIEW to 1,
                PracticePhase.EAR_READING to 1,
                PracticePhase.APPLICATION_PLAY to 1,
                PracticePhase.REFLECTION to 1,
            )
            15 -> linkedMapOf(
                PracticePhase.WARM_UP to 2,
                PracticePhase.TARGETED_REVIEW to 4,
                PracticePhase.EAR_READING to 3,
                PracticePhase.APPLICATION_PLAY to 5,
                PracticePhase.REFLECTION to 1,
            )
            30 -> linkedMapOf(
                PracticePhase.WARM_UP to 4,
                PracticePhase.TARGETED_REVIEW to 8,
                PracticePhase.EAR_READING to 6,
                PracticePhase.APPLICATION_PLAY to 10,
                PracticePhase.REFLECTION to 2,
            )
            45 -> linkedMapOf(
                PracticePhase.WARM_UP to 5,
                PracticePhase.TARGETED_REVIEW to 12,
                PracticePhase.EAR_READING to 10,
                PracticePhase.APPLICATION_PLAY to 15,
                PracticePhase.REFLECTION to 3,
            )
            else -> {
                // Proportional to the 30-min baseline (4 / 8 / 6 / 10 / 2)
                val weights = listOf(
                    PracticePhase.WARM_UP to 4.0,
                    PracticePhase.TARGETED_REVIEW to 8.0,
                    PracticePhase.EAR_READING to 6.0,
                    PracticePhase.APPLICATION_PLAY to 10.0,
                    PracticePhase.REFLECTION to 2.0,
                )
                val weightSum = weights.sumOf { it.second }
                val raw = weights.map { (phase, w) ->
                    val exact = (clamped * w) / weightSum
                    Triple(phase, floor(exact).toInt(), exact - floor(exact))
                }
                val allocated = raw.associate { it.first to it.second }.toMutableMap()
                var remainder = clamped - allocated.values.sum()
                for ((phase, _, _) in raw.sortedByDescending { it.third }) {
                    if (remainder <= 0) break
                    allocated[phase] = (allocated[phase] ?: 0) + 1
                    remainder--
                }
                linkedMapOf<PracticePhase, Int>().apply {
                    weights.forEach { (phase, _) -> put(phase, allocated[phase] ?: 0) }
                }
            }
        }
    }

    fun buildPlan(
        goal: LearnerGoal,
        totalMinutes: Int,
        dueReviewCount: Int,
        nextLessonTitle: String?,
        starterTask: StarterPlayTask = starterTasks.first(),
    ): List<TodayPlanStep> {
        val allocation = allocateMinutes(totalMinutes)
        return buildList {
            allocation[PracticePhase.WARM_UP]?.takeIf { it > 0 }?.let { mins ->
                add(
                    TodayPlanStep(
                        id = "step_warm_up",
                        phase = PracticePhase.WARM_UP,
                        title = "Tune check & relaxed pulse",
                        prescription = "Verify open strings (no mic required using reference tones), then strum loose quarter notes.",
                        minutes = mins,
                        targetReps = 2,
                    )
                )
            }
            allocation[PracticePhase.TARGETED_REVIEW]?.takeIf { it > 0 }?.let { mins ->
                val reviewCopy = if (dueReviewCount > 0) {
                    "$dueReviewCount pitch(es) due in Fretboard Mastery. Slow, accurate recall before speeding up."
                } else {
                    "All due pitches are caught up — do a light interleaved recall pass."
                }
                add(
                    TodayPlanStep(
                        id = "step_review",
                        phase = PracticePhase.TARGETED_REVIEW,
                        title = "Spaced recall & bottleneck",
                        prescription = reviewCopy,
                        minutes = mins,
                        targetReps = 3,
                    )
                )
            }
            allocation[PracticePhase.EAR_READING]?.takeIf { it > 0 }?.let { mins ->
                val lessonCopy = nextLessonTitle?.let { "Touch base with '$it' or run an ear interval check." }
                    ?: "Run one short interval or sight-reading check at comfortable tempo."
                add(
                    TodayPlanStep(
                        id = "step_ear_reading",
                        phase = PracticePhase.EAR_READING,
                        title = "Ear & reading check",
                        prescription = lessonCopy,
                        minutes = mins,
                        targetReps = 2,
                    )
                )
            }
            allocation[PracticePhase.APPLICATION_PLAY]?.takeIf { it > 0 }?.let { mins ->
                add(
                    TodayPlanStep(
                        id = "step_apply_play",
                        phase = PracticePhase.APPLICATION_PLAY,
                        title = "Play: ${starterTask.title}",
                        prescription = "${starterTask.focusHint} Goal focus: ${goal.label}.",
                        minutes = mins,
                        targetReps = 2,
                    )
                )
            }
            allocation[PracticePhase.REFLECTION]?.takeIf { it > 0 }?.let { mins ->
                add(
                    TodayPlanStep(
                        id = "step_reflection",
                        phase = PracticePhase.REFLECTION,
                        title = "Quick note & tomorrow's cue",
                        prescription = "Pick one phrase that felt easier and schedule one optional next-day retention check.",
                        minutes = mins,
                        targetReps = 1,
                    )
                )
            }
        }
    }

    /** Generates a gentle 5-step tempo ladder anchored on the target BPM (50% → 65% → 80% → 95% → 100%). */
    fun tempoLadder(targetBpm: Int): List<Int> {
        val safeTarget = targetBpm.coerceIn(RhythmTrainer.MIN_BPM, RhythmTrainer.MAX_BPM)
        return listOf(0.50, 0.65, 0.80, 0.95, 1.0)
            .map { (safeTarget * it).roundToInt().coerceIn(RhythmTrainer.MIN_BPM, safeTarget) }
            .distinct()
            .sorted()
    }

    /**
     * Adaptive challenge rubric:
     * - 2 consecutive clean repetitions -> advance one tempo rung when available.
     * - 2 consecutive misses -> step back one rung for a smaller, cleaner problem.
     * - Abstentions/skips never call this and never penalize.
     */
    fun recordRepetition(
        session: DeliberatePracticeSession,
        clean: Boolean,
    ): DeliberatePracticeSession {
        val ladder = session.ladderBpms
        return if (clean) {
            val nextConsecutive = session.consecutiveSuccesses + 1
            val shouldAdvance = nextConsecutive >= 2 && session.currentLadderIndex < ladder.lastIndex
            val nextIndex = if (shouldAdvance) session.currentLadderIndex + 1 else session.currentLadderIndex
            val nextNote = when {
                shouldAdvance -> "Two clean passes — nudging tempo up to ${ladder[nextIndex]} BPM."
                session.cleanRepsCompleted + 1 >= session.cleanRepsGoal -> "Clean rep goal met — ready to rejoin the full phrase!"
                else -> "Clean repetition logged. Stay relaxed and aim for one more."
            }
            session.copy(
                currentLadderIndex = nextIndex,
                cleanRepsCompleted = session.cleanRepsCompleted + 1,
                consecutiveSuccesses = if (shouldAdvance) 0 else nextConsecutive,
                consecutiveMisses = 0,
                coachingNote = nextNote,
            )
        } else {
            val nextMisses = session.consecutiveMisses + 1
            val shouldBackOff = nextMisses >= 2 && session.currentLadderIndex > 0
            val nextIndex = if (shouldBackOff) session.currentLadderIndex - 1 else session.currentLadderIndex
            val nextNote = if (shouldBackOff) {
                "Stepping back to ${ladder[nextIndex]} BPM to isolate the tricky shift cleanly."
            } else {
                "No penalty — slow down mentally and isolate just the transition beat."
            }
            session.copy(
                currentLadderIndex = nextIndex,
                consecutiveSuccesses = 0,
                consecutiveMisses = if (shouldBackOff) 0 else nextMisses,
                coachingNote = nextNote,
            )
        }
    }

    fun moveStep(steps: List<TodayPlanStep>, fromIndex: Int, toIndex: Int): List<TodayPlanStep> {
        if (fromIndex !in steps.indices || toIndex !in steps.indices || fromIndex == toIndex) return steps
        val mutable = steps.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        return mutable
    }

    fun summarizeActiveVsReview(steps: List<TodayPlanStep>): ActiveVsReviewSummary {
        var active = 0
        var review = 0
        var completed = 0
        var skipped = 0
        var remaining = 0
        steps.forEach { step ->
            if (step.phase.isReview) review += step.minutes else active += step.minutes
            when {
                step.completed -> completed++
                step.skipped -> skipped++
                else -> remaining++
            }
        }
        return ActiveVsReviewSummary(
            activeMinutes = active,
            reviewMinutes = review,
            totalMinutes = active + review,
            completedSteps = completed,
            skippedSteps = skipped,
            remainingSteps = remaining,
        )
    }
}
