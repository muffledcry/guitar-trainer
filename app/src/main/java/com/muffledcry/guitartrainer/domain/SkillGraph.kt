package com.muffledcry.guitartrainer.domain

/**
 * Minimal, versioned prerequisite graph for Issue #22 integration inside Today (#23).
 * Preserves all 58 existing lesson IDs and reuses #10 SpacedRepetitionScheduler —
 * never creates a competing mastery score or duplicate scheduling authority.
 */
data class SkillNode(
    val id: String,
    val title: String,
    val stage: Int,
    val prerequisites: List<String>,
    val goals: Set<LearnerGoal>,
    val linkedTaskId: String,
    val transferTaskId: String,
    val practiceHint: String,
    val standardTuningPlayable: Boolean = true,
    val assessedMode: String? = null,
)

data class SkillWeaknessDiagnosis(
    val skill: SkillNode,
    val reason: String,
    val evidenceBasis: String,
    val isPrerequisiteGap: Boolean,
)

object SkillGraph {
    const val GRAPH_VERSION = 1

    val nodes: List<SkillNode> = listOf(
        SkillNode(
            id = "INST.TUNE",
            title = "Open-string reference & relaxed pulse",
            stage = 1,
            prerequisites = emptyList(),
            goals = LearnerGoal.entries.toSet(),
            linkedTaskId = "starter_01_open_pulse",
            transferTaskId = "starter_04_call_response",
            practiceHint = "Play one open string steady with the click before fretting.",
        ),
        SkillNode(
            id = "HARM.CHORD.OPEN",
            title = "Clean open chord downbeat",
            stage = 1,
            prerequisites = listOf("INST.TUNE"),
            goals = setOf(LearnerGoal.GENERAL_FOUNDATION, LearnerGoal.SONGS_AND_STRUM, LearnerGoal.WRITE_ARRANGE),
            linkedTaskId = "starter_02_em_downbeats",
            transferTaskId = "starter_03_em_am_switch",
            practiceHint = "Fret close to the wire with light pressure and let Em ring cleanly.",
            assessedMode = "Lesson",
        ),
        SkillNode(
            id = "TECH.CHORD.SWITCH",
            title = "Two-chord transition timing",
            stage = 1,
            prerequisites = listOf("HARM.CHORD.OPEN"),
            goals = setOf(LearnerGoal.GENERAL_FOUNDATION, LearnerGoal.SONGS_AND_STRUM, LearnerGoal.PLAY_WITH_OTHERS),
            linkedTaskId = "starter_03_em_am_switch",
            transferTaskId = "starter_05_compound_six_eight",
            practiceHint = "Isolate the Em→Am shape move one beat early before rejoining 4 bars.",
            assessedMode = "Lesson",
        ),
        SkillNode(
            id = "EAR.DEGREE",
            title = "Call-and-response pitch & phrase",
            stage = 1,
            prerequisites = listOf("INST.TUNE"),
            goals = setOf(LearnerGoal.ELECTRIC_LEAD, LearnerGoal.WRITE_ARRANGE, LearnerGoal.PLAY_WITH_OTHERS, LearnerGoal.GENERAL_FOUNDATION),
            linkedTaskId = "starter_04_call_response",
            transferTaskId = "starter_06_full_study",
            practiceHint = "Match one call note by ear, then answer using C, E, or G.",
            assessedMode = "Ear Training",
        ),
        SkillNode(
            id = "TIME.COMPOUND",
            title = "Compound 6/8 pulse & accents",
            stage = 2,
            prerequisites = listOf("INST.TUNE"),
            goals = setOf(LearnerGoal.FINGERSTYLE_SOLO, LearnerGoal.PLAY_WITH_OTHERS, LearnerGoal.SONGS_AND_STRUM, LearnerGoal.GENERAL_FOUNDATION),
            linkedTaskId = "starter_05_compound_six_eight",
            transferTaskId = "starter_06_full_study",
            practiceHint = "Feel two swaying pulses (1• 2 3, 4• 5 6) rather than six flat hits.",
            assessedMode = "Drill",
        ),
        SkillNode(
            id = "PERF.STUDY.D",
            title = "Standard-tuning D-major bass/melody study",
            stage = 2,
            prerequisites = listOf("HARM.CHORD.OPEN", "TIME.COMPOUND"),
            goals = setOf(LearnerGoal.FINGERSTYLE_SOLO, LearnerGoal.WRITE_ARRANGE, LearnerGoal.GENERAL_FOUNDATION),
            linkedTaskId = "starter_06_full_study",
            transferTaskId = "starter_04_call_response",
            practiceHint = "Play open D3 (string 4) in standard tuning under the D–F#–A melody.",
            assessedMode = "Fretboard Mastery",
        ),
    )

    fun byId(id: String): SkillNode? = nodes.firstOrNull { it.id == id }

    /**
     * Deterministically selects one actionable priority weakness from the versioned graph,
     * respecting prerequisites, learner goal, recent assessed mode accuracy, and overdue review count.
     */
    fun diagnosePriorityWeakness(
        goal: LearnerGoal,
        completedLessonsCount: Int,
        recentAccuracyByMode: Map<String, Int>,
        dueReviewCount: Int,
    ): SkillWeaknessDiagnosis {
        // 1. Overdue spaced-review items (#10) take priority for retention stability.
        if (dueReviewCount >= 3) {
            val node = nodes.first { it.id == "HARM.CHORD.OPEN" }
            return SkillWeaknessDiagnosis(
                skill = node,
                reason = "$dueReviewCount review items are due — reinforce ${node.title.lowercase()} before adding new material.",
                evidenceBasis = "$dueReviewCount overdue #10 spaced-review items",
                isPrerequisiteGap = false,
            )
        }

        // 2. Weakest assessed mode mapped to a goal-relevant skill node.
        val weakestEntry = recentAccuracyByMode
            .filterValues { it in 0..79 }
            .minByOrNull { it.value }
        if (weakestEntry != null) {
            val matching = nodes.firstOrNull { it.assessedMode == weakestEntry.key && goal in it.goals }
                ?: nodes.firstOrNull { it.assessedMode == weakestEntry.key }
            if (matching != null) {
                // Respect prerequisites: if a weak stage-2 node is encountered before stage-1 foundations,
                // prescribe the calm stage-1 foundation node instead of jumping ahead.
                val resolved = if (matching.stage > 1 && completedLessonsCount < 2) {
                    byId("HARM.CHORD.OPEN") ?: matching
                } else {
                    matching
                }
                return SkillWeaknessDiagnosis(
                    skill = resolved,
                    reason = "Recent ${weakestEntry.key} evidence (${weakestEntry.value}%) points to ${resolved.title.lowercase()}.",
                    evidenceBasis = "${weakestEntry.key} recent accuracy ${weakestEntry.value}%",
                    isPrerequisiteGap = resolved.id != matching.id,
                )
            }
        }

        // 3. No prior lessons -> start cleanly at stage 1 prerequisite INST.TUNE.
        if (completedLessonsCount == 0) {
            val start = nodes.first { it.id == "INST.TUNE" }
            return SkillWeaknessDiagnosis(
                skill = start,
                reason = "Begin with ${start.title.lowercase()} for an easy first musical win (no mic required).",
                evidenceBasis = "No prior lesson completions recorded",
                isPrerequisiteGap = true,
            )
        }

        // 4. Goal-aware progression respecting prerequisites.
        val candidates = nodes.filter { goal in it.goals }
        val chosen = when (goal) {
            LearnerGoal.FINGERSTYLE_SOLO -> if (completedLessonsCount >= 4) byId("PERF.STUDY.D") else byId("TIME.COMPOUND")
            LearnerGoal.ELECTRIC_LEAD, LearnerGoal.WRITE_ARRANGE -> byId("EAR.DEGREE")
            LearnerGoal.PLAY_WITH_OTHERS -> byId("TIME.COMPOUND")
            LearnerGoal.SONGS_AND_STRUM -> if (completedLessonsCount >= 3) byId("TECH.CHORD.SWITCH") else byId("HARM.CHORD.OPEN")
            LearnerGoal.GENERAL_FOUNDATION -> if (completedLessonsCount >= 6) byId("PERF.STUDY.D") else byId("HARM.CHORD.OPEN")
        } ?: candidates.first()

        return SkillWeaknessDiagnosis(
            skill = chosen,
            reason = "Next prerequisite-ready skill for your ${goal.label} goal: ${chosen.title.lowercase()}.",
            evidenceBasis = "$completedLessonsCount lessons completed · goal ${goal.label}",
            isPrerequisiteGap = false,
        )
    }
}
