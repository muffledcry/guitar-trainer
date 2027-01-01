package com.muffledcry.guitartrainer.domain

import kotlinx.serialization.Serializable
import kotlin.math.floor
import kotlin.math.roundToInt

@Serializable
enum class LearnerGoal(val label: String, val focusHint: String) {
    SONGS_AND_STRUM("Songs & Strum", "Comfortable chord switches, steady groove, and musical phrasing."),
    ELECTRIC_LEAD("Electric Lead", "Clean articulation, call-and-response phrasing, and fretboard positions."),
    FINGERSTYLE_SOLO("Fingerstyle Solo", "Independent bass/melody voice control and relaxed tone."),
    PLAY_WITH_OTHERS("Play With Others", "Pocket, time feel, active listening, and comping choices."),
    WRITE_ARRANGE("Write & Arrange", "Simple motifs, voice leading, and personal song sketches."),
    GENERAL_FOUNDATION("General Foundation", "Balanced fretboard reading, ear, technique, and repertoire."),
}

@Serializable
enum class PracticePhase(val label: String) {
    WARM_UP("Warm-up"),
    TARGETED_REVIEW("Spaced Review"),
    EAR_READING("Ear & Reading"),
    APPLICATION_PLAY("Play & Apply"),
    REFLECTION("Reflection"),
}

@Serializable
enum class SessionStatus(val label: String) {
    PROPOSED("Ready"),
    ACTIVE("In progress"),
    PAUSED("Paused"),
    COMPLETED("Completed"),
    DISCARDED("Discarded"),
}

@Serializable
enum class PracticeEvidenceSource(val label: String) {
    NOT_MEASURED("Not measured"),
    USER_SELF_CHECK("Self-check"),
    SCHEDULED_TAP_TIMING("Scheduled tap timing"),
    QUIZ_SCORE("Quiz score"),
}

enum class StarterTaskMode(val label: String, val guidanceNote: String) {
    FREE_EXPLORE("Free Explore", "Ungraded exploration — no score, no streak, stop whenever you like."),
    GUIDED_CHALLENGE("Guided", "Full cues, coaching prompts, and steady backing."),
    PERFORMANCE("Perform", "Minimal scaffolding for continuous musical play-through."),
}

/** Executable musical event inside a playable starter task (all original, rights-cleared material). */
data class StarterPlayEvent(
    val beatOffset: Float,
    val durationBeats: Float,
    val bassMidi: Int? = null,
    val chordMidis: List<Int> = emptyList(),
    val guideMidi: Int? = null,
    val cueLabel: String,
    val isResponseSpace: Boolean = false,
)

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
    val countInBeats: Int = 4,
    val totalBeats: Float = 8f,
    val events: List<StarterPlayEvent> = emptyList(),
    val isOriginal: Boolean = true,
)

@Serializable
data class StarterPlaybackMix(
    val backingEnabled: Boolean = true,
    val guideEnabled: Boolean = true,
    val clickEnabled: Boolean = true,
    val loopEnabled: Boolean = true,
    val hideHints: Boolean = false,
)

@Serializable
data class PersistedStarterConfig(
    val selectedTaskId: String = "starter_01_open_pulse",
    val bpm: Int = 64,
    val mode: StarterTaskMode = StarterTaskMode.FREE_EXPLORE,
    val mix: StarterPlaybackMix = StarterPlaybackMix(),
)

@Serializable
data class TodayPlanStep(
    val id: String,
    val phase: PracticePhase,
    val title: String,
    val prescription: String,
    val minutes: Int,
    val targetReps: Int,
    val completed: Boolean = false,
    val skipped: Boolean = false,
    /** Stable identity of the concrete musical activity (e.g. "play:starter_03_em_am_switch"). */
    val taskKey: String = id,
    /** Historical completion timestamp (null until completed). */
    val completedAtEpochMs: Long? = null,
)

@Serializable
data class DeliberatePracticeSession(
    val targetBpm: Int,
    val currentLadderIndex: Int = 0,
    /** Cumulative clean reps logged during this session (informational only, NOT readiness). */
    val cleanRepsCompleted: Int = 0,
    /** Consecutive clean reps at the CURRENT consistent challenge level (resets on miss OR rung change). */
    val consecutiveCleanAtCurrentLevel: Int = 0,
    val cleanRepsGoal: Int = 3,
    val consecutiveSuccesses: Int = 0,
    val consecutiveMisses: Int = 0,
    val evidenceSource: PracticeEvidenceSource = PracticeEvidenceSource.USER_SELF_CHECK,
    val retentionCheckScheduled: Boolean = false,
    val coachingNote: String = "Start slow and aim for 3 consecutive clean reps at a steady tempo.",
) {
    val ladderBpms: List<Int> get() = TodayPracticePlanner.tempoLadder(targetBpm)
    val activeBpm: Int get() = ladderBpms[currentLadderIndex.coerceIn(0, ladderBpms.lastIndex)]
    val isReadyToRejoinPhrase: Boolean get() = consecutiveCleanAtCurrentLevel >= cleanRepsGoal
}

@Serializable
data class PersonalSongCard(
    val id: String,
    val title: String,
    val artist: String = "",
    val sectionName: String = "Section A",
    val chordNotes: String = "",
    val targetBpm: Int = 72,
    val personalNotes: String = "",
    val updatedAtEpochMs: Long = 0L,
)

data class TodayRecommendation(
    val taskId: String,
    val headline: String,
    val rationale: String,
    val evidenceBasis: String,
    /** Recommended starting tempo adjusted for recent reliable accuracy (within task min..max). */
    val suggestedBpm: Int,
    /** Suggested starting mode for the recommended task. */
    val suggestedMode: StarterTaskMode,
    /** Related unfamiliar transfer task from SkillGraph (#22). */
    val transferTaskId: String = taskId,
    /** Current executable learning-cycle stage. */
    val cycleStage: LearningCycleStage = LearningCycleStage.DIAGNOSE,
)

data class ActiveVsReviewSummary(
    val plannedActivePlayMinutes: Int,
    val plannedWarmUpMinutes: Int,
    val plannedReviewMinutes: Int,
    val plannedEarReadingMinutes: Int,
    val plannedReflectionMinutes: Int,
    val plannedTotalMinutes: Int,
    val actualElapsedSeconds: Int,
    val completedSteps: Int,
    val skippedSteps: Int,
    val remainingSteps: Int,
) {
    val activeMinutes: Int get() = plannedActivePlayMinutes + plannedWarmUpMinutes
    val reviewMinutes: Int get() = plannedReviewMinutes
    val totalMinutes: Int get() = plannedTotalMinutes
}

/**
 * Pure Kotlin Today practice planner, executable starter-task catalog & deliberate-practice engine (issue #23).
 * Uses only original, rights-cleared starter exercises and local-first deterministic rules.
 */
object TodayPracticePlanner {
    val presetDurationsMinutes: List<Int> = listOf(3, 5, 15, 30, 45)
    const val MIN_CUSTOM_MINUTES: Int = 1
    const val MAX_CUSTOM_MINUTES: Int = 120

    /** Six complete, original, rights-cleared playable starter tasks with executable musical events. */
    val starterTasks: List<StarterPlayTask> = listOf(
        StarterPlayTask(
            id = "starter_01_open_pulse",
            title = "Open-String Pulse",
            description = "Play one open string steady with the click; rest on bar 2 and answer with your own note.",
            mode = StarterTaskMode.FREE_EXPLORE,
            timeSignature = TimeSignature.FOUR_FOUR,
            defaultBpm = 64,
            minBpm = 45,
            maxBpm = 90,
            keySignature = KeySignature.G_MAJOR,
            focusHint = "Relaxed wrist, steady quarter-note attack, listen for space.",
            chordCue = "Open low E / A",
            durationSeconds = 45,
            countInBeats = 4,
            totalBeats = 8f,
            events = listOf(
                StarterPlayEvent(0f, 1f, bassMidi = 40, guideMidi = 52, cueLabel = "Bar 1 · Low E (open)"),
                StarterPlayEvent(1f, 1f, bassMidi = 40, cueLabel = "Beat 2 · E"),
                StarterPlayEvent(2f, 1f, bassMidi = 45, guideMidi = 57, cueLabel = "Beat 3 · A (open)"),
                StarterPlayEvent(3f, 1f, bassMidi = 45, cueLabel = "Beat 4 · A"),
                StarterPlayEvent(4f, 2f, bassMidi = 40, cueLabel = "Bar 2 · Rest / Your note", isResponseSpace = true),
                StarterPlayEvent(6f, 2f, bassMidi = 45, cueLabel = "Bar 2 · Answer freely", isResponseSpace = true),
            ),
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
            countInBeats = 4,
            totalBeats = 8f,
            events = listOf(
                StarterPlayEvent(0f, 4f, bassMidi = 40, chordMidis = listOf(40, 47, 52, 55, 59, 64), cueLabel = "Bar 1 · Em (let ring)"),
                StarterPlayEvent(4f, 2f, bassMidi = 40, chordMidis = listOf(47, 52, 55, 59), cueLabel = "Bar 2 · Em (soft)"),
                StarterPlayEvent(6f, 2f, bassMidi = 40, cueLabel = "Bar 2 · Space & breathe", isResponseSpace = true),
            ),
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
            focusHint = "Prepare fingers one beat early during bar 2 and bar 4.",
            chordCue = "Em (2 bars) → Am (2 bars)",
            durationSeconds = 60,
            countInBeats = 4,
            totalBeats = 16f,
            events = listOf(
                StarterPlayEvent(0f, 4f, bassMidi = 40, chordMidis = listOf(40, 47, 52, 55, 59), cueLabel = "Bar 1 · Em"),
                StarterPlayEvent(4f, 4f, bassMidi = 40, chordMidis = listOf(47, 52, 55, 59), cueLabel = "Bar 2 · Em (prep Am)"),
                StarterPlayEvent(8f, 4f, bassMidi = 45, chordMidis = listOf(45, 52, 57, 60, 64), cueLabel = "Bar 3 · Am"),
                StarterPlayEvent(12f, 4f, bassMidi = 45, chordMidis = listOf(52, 57, 60, 64), cueLabel = "Bar 4 · Am (prep Em)"),
            ),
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
            countInBeats = 4,
            totalBeats = 16f,
            events = listOf(
                StarterPlayEvent(0f, 1f, bassMidi = 48, guideMidi = 60, cueLabel = "Call · C"),
                StarterPlayEvent(1f, 1f, guideMidi = 62, cueLabel = "Call · D"),
                StarterPlayEvent(2f, 2f, bassMidi = 48, guideMidi = 64, cueLabel = "Call · E (hold)"),
                StarterPlayEvent(4f, 1f, bassMidi = 48, guideMidi = 67, cueLabel = "Call · G"),
                StarterPlayEvent(5f, 1f, guideMidi = 64, cueLabel = "Call · E"),
                StarterPlayEvent(6f, 2f, bassMidi = 48, guideMidi = 60, cueLabel = "Call · C"),
                StarterPlayEvent(8f, 4f, bassMidi = 48, chordMidis = listOf(48, 52, 55), cueLabel = "Your turn · Bar 3", isResponseSpace = true),
                StarterPlayEvent(12f, 4f, bassMidi = 48, chordMidis = listOf(48, 52, 55), cueLabel = "Your turn · Land on C/E/G", isResponseSpace = true),
            ),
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
            countInBeats = 6,
            totalBeats = 12f,
            events = listOf(
                StarterPlayEvent(0f, 3f, bassMidi = 43, chordMidis = listOf(55, 59, 62), cueLabel = "Bar 1 (1•) · G"),
                StarterPlayEvent(3f, 3f, bassMidi = 43, guideMidi = 59, cueLabel = "Bar 1 (4•) · B"),
                StarterPlayEvent(6f, 3f, bassMidi = 40, chordMidis = listOf(52, 55, 59), cueLabel = "Bar 2 (1•) · Em"),
                StarterPlayEvent(9f, 3f, bassMidi = 40, guideMidi = 55, cueLabel = "Bar 2 (4•) · G"),
            ),
        ),
        StarterPlayTask(
            id = "starter_06_full_study",
            title = "Complete Original Study",
            description = "Play one short self-contained study in 3/4 with bass-and-melody phrasing.",
            mode = StarterTaskMode.PERFORMANCE,
            timeSignature = TimeSignature.THREE_FOUR,
            defaultBpm = 76,
            minBpm = 50,
            maxBpm = 110,
            keySignature = KeySignature.D_MAJOR,
            focusHint = "Keep phrasing musical from first note through the final ring. Standard tuning: play open D3 (4th string) for the bass line.",
            chordCue = "Original 3/4 study in D (standard tuning, open D3 bass)",
            rightHandStyle = RightHandStyle.FINGERSTYLE,
            durationSeconds = 60,
            countInBeats = 3,
            totalBeats = 12f,
            events = listOf(
                StarterPlayEvent(0f, 1f, bassMidi = 50, guideMidi = 62, cueLabel = "Bar 1 · D (open D3 bass)"),
                StarterPlayEvent(1f, 1f, guideMidi = 66, cueLabel = "Bar 1 · F#"),
                StarterPlayEvent(2f, 1f, guideMidi = 69, cueLabel = "Bar 1 · A"),
                StarterPlayEvent(3f, 1f, bassMidi = 43, guideMidi = 67, cueLabel = "Bar 2 · G"),
                StarterPlayEvent(4f, 1f, guideMidi = 66, cueLabel = "Bar 2 · F#"),
                StarterPlayEvent(5f, 1f, guideMidi = 64, cueLabel = "Bar 2 · E"),
                StarterPlayEvent(6f, 1f, bassMidi = 45, guideMidi = 64, cueLabel = "Bar 3 · A"),
                StarterPlayEvent(7f, 1f, guideMidi = 61, cueLabel = "Bar 3 · C#"),
                StarterPlayEvent(8f, 1f, guideMidi = 64, cueLabel = "Bar 3 · E"),
                StarterPlayEvent(9f, 3f, bassMidi = 50, chordMidis = listOf(50, 57, 62), guideMidi = 62, cueLabel = "Bar 4 · D (resolve, standard tuning)"),
            ),
        ),
    )

    /**
     * Exact minute prescriptions honoring short custom sessions and active playing:
     * 1 min: 1 Play
     * 2 min: 1 Warm-up + 1 Play
     * 3 min: 1 Warm-up, 1 Review, 1 Play
     * 5 min: 1 / 1 / 1 / 1 / 1
     * 15 min: 2 / 4 / 3 / 5 / 1
     * 30 min: 4 / 8 / 6 / 10 / 2
     * 45 min: 5 / 12 / 10 / 15 / 3
     * Other N in 4..120 allocates proportionally via largest-remainder rounding so sum == N.
     */
    fun allocateMinutes(totalMinutes: Int): Map<PracticePhase, Int> {
        val clamped = totalMinutes.coerceIn(MIN_CUSTOM_MINUTES, MAX_CUSTOM_MINUTES)
        return when (clamped) {
            1 -> linkedMapOf(
                PracticePhase.WARM_UP to 0,
                PracticePhase.TARGETED_REVIEW to 0,
                PracticePhase.EAR_READING to 0,
                PracticePhase.APPLICATION_PLAY to 1,
                PracticePhase.REFLECTION to 0,
            )
            2 -> linkedMapOf(
                PracticePhase.WARM_UP to 1,
                PracticePhase.TARGETED_REVIEW to 0,
                PracticePhase.EAR_READING to 0,
                PracticePhase.APPLICATION_PLAY to 1,
                PracticePhase.REFLECTION to 0,
            )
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

    /** Deterministic evidence-driven recommendation backed by SkillGraph (#22) + #10 due review. */
    fun recommendTodayActivity(
        goal: LearnerGoal,
        totalMinutes: Int,
        dueReviewCount: Int,
        completedLessonsCount: Int,
        recentAccuracyPercent: Int?,
        recentAccuracyByMode: Map<String, Int> = emptyMap(),
        skillDiagnosis: SkillWeaknessDiagnosis? = null,
    ): TodayRecommendation {
        val preferredTaskId = when {
            skillDiagnosis != null && skillDiagnosis.cycleStage == LearningCycleStage.RETENTION_CHECK -> skillDiagnosis.skill.linkedTaskId
            skillDiagnosis != null && skillDiagnosis.evidenceBasis.contains("logs:") -> skillDiagnosis.skill.linkedTaskId
            recentAccuracyPercent != null && recentAccuracyPercent < 65 -> "starter_02_em_downbeats"
            completedLessonsCount == 0 && totalMinutes <= 5 -> "starter_01_open_pulse"
            dueReviewCount >= 5 && totalMinutes >= 10 -> "starter_03_em_am_switch"
            goal == LearnerGoal.FINGERSTYLE_SOLO -> if (completedLessonsCount >= 4) "starter_06_full_study" else "starter_05_compound_six_eight"
            goal == LearnerGoal.ELECTRIC_LEAD -> "starter_04_call_response"
            goal == LearnerGoal.PLAY_WITH_OTHERS -> "starter_05_compound_six_eight"
            goal == LearnerGoal.SONGS_AND_STRUM -> if (completedLessonsCount >= 2) "starter_03_em_am_switch" else "starter_02_em_downbeats"
            goal == LearnerGoal.WRITE_ARRANGE -> "starter_04_call_response"
            completedLessonsCount >= 6 -> "starter_06_full_study"
            completedLessonsCount >= 2 -> "starter_03_em_am_switch"
            else -> "starter_02_em_downbeats"
        }
        val task = starterTasks.first { it.id == preferredTaskId }
        val suggestedBpm = when {
            recentAccuracyPercent != null && recentAccuracyPercent < 70 -> task.minBpm
            recentAccuracyPercent != null && recentAccuracyPercent >= 90 -> (task.defaultBpm + 4).coerceAtMost(task.maxBpm)
            else -> task.defaultBpm
        }
        val suggestedMode = when {
            completedLessonsCount == 0 -> StarterTaskMode.FREE_EXPLORE
            recentAccuracyPercent != null && recentAccuracyPercent < 75 -> StarterTaskMode.GUIDED_CHALLENGE
            recentAccuracyPercent != null && recentAccuracyPercent >= 90 && completedLessonsCount >= 4 -> StarterTaskMode.PERFORMANCE
            else -> task.mode
        }
        val rationale = when {
            recentAccuracyPercent != null && recentAccuracyPercent < 65 ->
                "Recent assessed accuracy is $recentAccuracyPercent%. Stepping to '${task.title}' at $suggestedBpm BPM builds calm, accurate control first."
            dueReviewCount > 0 ->
                "You have $dueReviewCount pitch(es) due in spaced review. Pair recall with '${task.title}' ($suggestedBpm BPM) to transfer notes into music."
            completedLessonsCount == 0 ->
                "Great first win: '${task.title}' gets real sound under your fingers in under a minute with zero microphone setup."
            recentAccuracyPercent != null && recentAccuracyPercent >= 90 ->
                "Strong recent accuracy ($recentAccuracyPercent%). Try '${task.title}' at $suggestedBpm BPM in ${suggestedMode.label} mode."
            else ->
                "Matched to your ${goal.label} goal (${totalMinutes} min). Focus: ${task.focusHint}"
        }
        val evidence = buildList {
            if (dueReviewCount > 0) add("$dueReviewCount due review")
            if (completedLessonsCount > 0) add("$completedLessonsCount lessons completed")
            if (recentAccuracyPercent != null) add("recent assessed $recentAccuracyPercent%")
        }.joinToString(" · ").ifBlank { "New-learner baseline (no prior assessment recorded)" }

        val transferId = skillDiagnosis?.skill?.transferTaskId ?: task.id
        return TodayRecommendation(
            taskId = task.id,
            headline = task.title,
            rationale = rationale,
            evidenceBasis = evidence,
            suggestedBpm = suggestedBpm,
            suggestedMode = suggestedMode,
            transferTaskId = transferId,
            cycleStage = skillDiagnosis?.cycleStage ?: LearningCycleStage.DIAGNOSE,
        )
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
                        taskKey = "warm_up:standard_pulse",
                    )
                )
            }
            allocation[PracticePhase.TARGETED_REVIEW]?.takeIf { it > 0 }?.let { mins ->
                val reviewCopy = if (dueReviewCount > 0) {
                    "$dueReviewCount pitch(es) due in Fretboard Mastery. Slow, accurate recall before speeding up."
                } else {
                    "No overdue pitches yet — do a light interleaved recall pass."
                }
                add(
                    TodayPlanStep(
                        id = "step_review",
                        phase = PracticePhase.TARGETED_REVIEW,
                        title = "Spaced recall & bottleneck",
                        prescription = reviewCopy,
                        minutes = mins,
                        targetReps = 3,
                        taskKey = if (dueReviewCount > 0) "review:due_pitches" else "review:interleaved",
                    )
                )
            }
            allocation[PracticePhase.EAR_READING]?.takeIf { it > 0 }?.let { mins ->
                val lessonCopy = nextLessonTitle?.let { "Explore '$it' or run an interval ear check." }
                    ?: "Run one short interval or sight-reading check at comfortable tempo."
                add(
                    TodayPlanStep(
                        id = "step_ear_reading",
                        phase = PracticePhase.EAR_READING,
                        title = "Ear & reading check",
                        prescription = lessonCopy,
                        minutes = mins,
                        targetReps = 2,
                        taskKey = "ear_reading:${nextLessonTitle ?: "interval_check"}",
                    )
                )
            }
            allocation[PracticePhase.APPLICATION_PLAY]?.takeIf { it > 0 }?.let { mins ->
                add(
                    TodayPlanStep(
                        id = "step_apply_play_${starterTask.id}",
                        phase = PracticePhase.APPLICATION_PLAY,
                        title = "Play: ${starterTask.title}",
                        prescription = "${starterTask.focusHint} Goal focus: ${goal.label}.",
                        minutes = mins,
                        targetReps = 2,
                        taskKey = "play:${starterTask.id}",
                    )
                )
            }
            allocation[PracticePhase.REFLECTION]?.takeIf { it > 0 }?.let { mins ->
                add(
                    TodayPlanStep(
                        id = "step_reflection",
                        phase = PracticePhase.REFLECTION,
                        title = "Quick note & tomorrow's cue",
                        prescription = "Jot one thing that felt easier and optionally flag tomorrow's retention check.",
                        minutes = mins,
                        targetReps = 1,
                        taskKey = "reflection:session_note",
                    )
                )
            }
        }
    }

    /**
     * Historically faithful reconciliation:
     * - Completed or skipped steps ALWAYS retain their original identity, prescription, minutes, and evidence.
     * - Completion status is NEVER transferred to a different activity merely sharing the same phase.
     * - Only unstarted matching steps (same taskKey) update their proposed prescription/duration.
     * - Reordering of existing steps is preserved; genuinely new proposed tasks are appended as fresh unstarted steps.
     */
    fun reconcilePlanSteps(
        existing: List<TodayPlanStep>,
        proposed: List<TodayPlanStep>,
    ): List<TodayPlanStep> {
        if (existing.isEmpty()) return proposed
        val proposedByTaskKey = proposed.associateBy { it.taskKey }
        val kept = mutableListOf<TodayPlanStep>()
        val satisfiedTaskKeys = mutableSetOf<String>()

        for (old in existing) {
            if (old.completed || old.skipped) {
                // Historical record is immutable — never rewrite title, prescription, minutes, or taskKey.
                kept += old
                satisfiedTaskKeys += old.taskKey
            } else {
                val matching = proposedByTaskKey[old.taskKey]
                if (matching != null) {
                    kept += matching.copy(id = old.id, completed = false, skipped = false)
                    satisfiedTaskKeys += old.taskKey
                }
            }
        }

        val added = proposed.filter { it.taskKey !in satisfiedTaskKeys }
        return kept + added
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
     * Separates:
     * 1. Short-term challenge adjustment (2 consecutive clean -> bump rung; 2 consecutive misses -> step back).
     * 2. Phrase-reintegration readiness (requires cleanRepsGoal CONSECUTIVE clean reps at the SAME rung).
     * Resets consecutiveCleanAtCurrentLevel on any miss or rung change.
     */
    fun recordRepetition(
        session: DeliberatePracticeSession,
        clean: Boolean,
    ): DeliberatePracticeSession {
        val ladder = session.ladderBpms
        return if (clean) {
            val nextConsecutive = session.consecutiveSuccesses + 1
            val nextAtLevel = session.consecutiveCleanAtCurrentLevel + 1
            val shouldAdvance = nextConsecutive >= 2 && session.currentLadderIndex < ladder.lastIndex
            val nextIndex = if (shouldAdvance) session.currentLadderIndex + 1 else session.currentLadderIndex
            val finalAtLevel = if (shouldAdvance) 0 else nextAtLevel
            val nextNote = when {
                shouldAdvance -> "Two clean passes — nudging tempo up to ${ladder[nextIndex]} BPM. Build 3 consecutive clean reps here."
                finalAtLevel >= session.cleanRepsGoal -> "$finalAtLevel consecutive clean reps at ${ladder[nextIndex]} BPM — ready to rejoin the full phrase!"
                else -> "$finalAtLevel/${session.cleanRepsGoal} consecutive clean reps at ${ladder[nextIndex]} BPM."
            }
            session.copy(
                currentLadderIndex = nextIndex,
                cleanRepsCompleted = session.cleanRepsCompleted + 1,
                consecutiveCleanAtCurrentLevel = finalAtLevel,
                consecutiveSuccesses = if (shouldAdvance) 0 else nextConsecutive,
                consecutiveMisses = 0,
                evidenceSource = PracticeEvidenceSource.USER_SELF_CHECK,
                coachingNote = nextNote,
            )
        } else {
            val nextMisses = session.consecutiveMisses + 1
            val shouldBackOff = nextMisses >= 2 && session.currentLadderIndex > 0
            val nextIndex = if (shouldBackOff) session.currentLadderIndex - 1 else session.currentLadderIndex
            val nextNote = if (shouldBackOff) {
                "Stepping back to ${ladder[nextIndex]} BPM. Clean-rep streak reset for this new tempo."
            } else {
                "No penalty — consecutive streak reset. Isolate the tricky transition beat slowly."
            }
            session.copy(
                currentLadderIndex = nextIndex,
                consecutiveCleanAtCurrentLevel = 0,
                consecutiveSuccesses = 0,
                consecutiveMisses = if (shouldBackOff) 0 else nextMisses,
                evidenceSource = PracticeEvidenceSource.USER_SELF_CHECK,
                coachingNote = nextNote,
            )
        }
    }

    /** Manually switching tempo rung resets consecutive clean-rep readiness at the new challenge level. */
    fun selectLadderIndex(session: DeliberatePracticeSession, index: Int): DeliberatePracticeSession {
        val clamped = index.coerceIn(0, session.ladderBpms.lastIndex)
        if (clamped == session.currentLadderIndex) return session
        return session.copy(
            currentLadderIndex = clamped,
            consecutiveCleanAtCurrentLevel = 0,
            consecutiveSuccesses = 0,
            consecutiveMisses = 0,
            coachingNote = "Tempo changed to ${session.ladderBpms[clamped]} BPM — clean-rep streak reset.",
        )
    }

    fun moveStep(steps: List<TodayPlanStep>, fromIndex: Int, toIndex: Int): List<TodayPlanStep> {
        if (fromIndex !in steps.indices || toIndex !in steps.indices || fromIndex == toIndex) return steps
        val mutable = steps.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        return mutable
    }

    /** Honest metrics: separates planned allocations from actual elapsed time; never counts skipped/reflection as active play. */
    fun summarizeActiveVsReview(
        steps: List<TodayPlanStep>,
        actualElapsedSeconds: Int = 0,
    ): ActiveVsReviewSummary {
        var warmUp = 0
        var activePlay = 0
        var review = 0
        var earReading = 0
        var reflection = 0
        var completed = 0
        var skipped = 0
        var remaining = 0
        steps.forEach { step ->
            when (step.phase) {
                PracticePhase.WARM_UP -> warmUp += step.minutes
                PracticePhase.APPLICATION_PLAY -> activePlay += step.minutes
                PracticePhase.TARGETED_REVIEW -> review += step.minutes
                PracticePhase.EAR_READING -> earReading += step.minutes
                PracticePhase.REFLECTION -> reflection += step.minutes
            }
            when {
                step.completed -> completed++
                step.skipped -> skipped++
                else -> remaining++
            }
        }
        return ActiveVsReviewSummary(
            plannedActivePlayMinutes = activePlay,
            plannedWarmUpMinutes = warmUp,
            plannedReviewMinutes = review,
            plannedEarReadingMinutes = earReading,
            plannedReflectionMinutes = reflection,
            plannedTotalMinutes = warmUp + activePlay + review + earReading + reflection,
            actualElapsedSeconds = actualElapsedSeconds.coerceAtLeast(0),
            completedSteps = completed,
            skippedSteps = skipped,
            remainingSteps = remaining,
        )
    }
}
