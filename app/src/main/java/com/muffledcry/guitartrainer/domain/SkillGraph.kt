package com.muffledcry.guitartrainer.domain

import com.muffledcry.guitartrainer.data.PracticeLogEntity

/**
 * Versioned prerequisite graph for Issue #22 integration inside Today (#23).
 * Preserves all 58 existing lesson IDs and reuses #10 SpacedRepetitionScheduler as the
 * sole spaced-review authority (never introduces a competing mastery score or scheduler).
 */
enum class SkillEvidenceStatus {
    UNKNOWN,
    INSUFFICIENT,
    STALE,
    LESSON_ONLY,
    NEEDS_WORK,
    DEMONSTRATED,
}

enum class LearningCycleStage(val label: String) {
    DIAGNOSE("Diagnose"),
    ISOLATE("Isolate"),
    CLEAN_REPS("Clean reps"),
    REJOIN_PHRASE("Rejoin phrase"),
    TRANSFER("Transfer"),
    RETENTION_CHECK("Retention check"),
}

data class SkillEvidence(
    val skillId: String,
    val status: SkillEvidenceStatus,
    val accuracyPercent: Int? = null,
    val attempts: Int = 0,
    val lastEvidenceEpochMs: Long = 0L,
    val source: String = "none",
)

data class SkillNode(
    val id: String,
    val title: String,
    val stage: Int,
    val prerequisites: List<String>,
    val goals: Set<LearnerGoal>,
    val linkedTaskId: String,
    val transferTaskId: String,
    val practiceHint: String,
    val lessonIds: List<String> = emptyList(),
    val supportedTunings: Set<GuitarTuning> = GuitarTuning.entries.toSet(),
    val assessedMode: String? = null,
    val summaryKeywords: List<String> = emptyList(),
)

data class SkillWeaknessDiagnosis(
    val skill: SkillNode,
    val reason: String,
    val evidenceBasis: String,
    val isPrerequisiteGap: Boolean,
    val missingPrerequisites: List<String> = emptyList(),
    val cycleStage: LearningCycleStage = LearningCycleStage.DIAGNOSE,
)

data class PlacementResult(
    val startingSkillId: String,
    val readySkillIds: List<String>,
    val missingPrerequisiteIds: List<String>,
    val skippedBeginnerIds: List<String>,
    val rationale: String,
)

object SkillGraph {
    const val GRAPH_VERSION = 1
    const val DEFAULT_STALE_AFTER_MS: Long = 30L * SpacedRepetitionScheduler.DAY_MS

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
            lessonIds = listOf("lesson_01_open_strings"),
            summaryKeywords = listOf("open string", "open pulse", "tuning", "lesson 1:"),
        ),
        SkillNode(
            id = "READ.POS1",
            title = "First-position reading & natural notes",
            stage = 1,
            prerequisites = listOf("INST.TUNE"),
            goals = setOf(LearnerGoal.GENERAL_FOUNDATION, LearnerGoal.FINGERSTYLE_SOLO, LearnerGoal.WRITE_ARRANGE),
            linkedTaskId = "starter_01_open_pulse",
            transferTaskId = "starter_06_full_study",
            practiceHint = "Read natural notes on strings 1–3 slowly without relying on fret labels.",
            lessonIds = listOf("lesson_02_natural_notes", "lesson_05_key_signatures"),
            assessedMode = "Drill",
            summaryKeywords = listOf("sight-reading", "natural notes", "reading", "lesson 2:"),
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
            lessonIds = listOf("lesson_03_open_chords"),
            assessedMode = "Lesson",
            summaryKeywords = listOf("open chord", "em downbeat", "lesson 3:"),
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
            lessonIds = listOf("lesson_07_caged_chords", "lesson_09_progressions_in_position"),
            summaryKeywords = listOf("chord switch", "transition", "em → am", "em-am", "caged"),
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
            summaryKeywords = listOf("ear training", "call & response", "interval", "pitch"),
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
            lessonIds = listOf("lesson_16_rhythm_subdivisions"),
            summaryKeywords = listOf("6/8", "compound", "rhythm", "subdivision", "lesson 16:"),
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
            supportedTunings = setOf(GuitarTuning.STANDARD, GuitarTuning.DROP_D),
            assessedMode = "Fretboard Mastery",
            summaryKeywords = listOf("fretboard mastery", "fingerstyle", "study", "d major"),
        ),
    )

    fun byId(id: String, graph: List<SkillNode> = nodes): SkillNode? =
        graph.firstOrNull { it.id == id }

    /**
     * Validates skill graph integrity: duplicate IDs, missing prerequisite references, and cycles.
     * Returns an empty list for a valid DAG.
     */
    fun validateGraph(graph: List<SkillNode> = nodes): List<String> {
        val errors = mutableListOf<String>()
        val ids = mutableSetOf<String>()
        graph.forEach { node ->
            if (!ids.add(node.id)) errors += "Duplicate skill ID: ${node.id}"
        }
        val byId = graph.associateBy { it.id }
        graph.forEach { node ->
            node.prerequisites.forEach { prereq ->
                if (prereq !in byId) {
                    errors += "Missing prerequisite '$prereq' referenced by '${node.id}'"
                }
            }
        }
        // 3-color DFS cycle detection: 0 = unvisited, 1 = visiting, 2 = visited.
        val color = mutableMapOf<String, Int>()
        fun dfs(id: String, path: List<String>) {
            color[id] = 1
            val node = byId[id] ?: return
            for (prereq in node.prerequisites) {
                if (prereq !in byId) continue
                when (color[prereq] ?: 0) {
                    1 -> errors += "Cycle detected: ${(path + prereq).joinToString(" -> ")}"
                    0 -> dfs(prereq, path + prereq)
                }
            }
            color[id] = 2
        }
        graph.sortedBy { it.id }.forEach { node ->
            if ((color[node.id] ?: 0) == 0) dfs(node.id, listOf(node.id))
        }
        return errors
    }

    /**
     * Deterministic topological order (prerequisites strictly before dependents).
     */
    fun topologicalOrder(graph: List<SkillNode> = nodes): List<SkillNode> {
        val byId = graph.associateBy { it.id }
        val visited = mutableSetOf<String>()
        val ordered = mutableListOf<SkillNode>()
        fun visit(node: SkillNode) {
            if (!visited.add(node.id)) return
            node.prerequisites.sorted().forEach { prereqId ->
                byId[prereqId]?.let(::visit)
            }
            ordered += node
        }
        graph.sortedWith(compareBy<SkillNode> { it.stage }.thenBy { it.id }).forEach(::visit)
        return ordered
    }

    /** Returns prerequisite IDs that lack fresh, passing evidence (does NOT accept UNKNOWN/STALE/NEEDS_WORK). */
    fun missingPrerequisites(
        node: SkillNode,
        evidenceBySkill: Map<String, SkillEvidence>,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS,
    ): List<String> = node.prerequisites.filter { prereqId ->
        val ev = evidenceBySkill[prereqId]
        if (ev == null) {
            true
        } else {
            val isStale = ev.lastEvidenceEpochMs > 0L && (nowMs - ev.lastEvidenceEpochMs) > staleAfterMs
            isStale || (ev.status != SkillEvidenceStatus.DEMONSTRATED && ev.status != SkillEvidenceStatus.LESSON_ONLY)
        }
    }

    /** Maps a #10 SpacedRepetitionCard's scopeKey to the skill node it genuinely exercises. */
    fun skillIdForScopeKey(scopeKey: String): String {
        val mode = scopeKey.split(':').getOrNull(2).orEmpty()
        return when (mode) {
            MasteryMode.STAFF_TO_FRET.name, MasteryMode.STAFF_TO_NAME.name -> "READ.POS1"
            MasteryMode.NAME_TO_FRET.name, MasteryMode.FRET_TO_NAME.name -> "PERF.STUDY.D"
            "EAR_TO_FRETBOARD" -> "EAR.DEGREE"
            else -> "PERF.STUDY.D"
        }
    }

    /**
     * Builds granular per-skill evidence from actual lesson completions, practice log summaries/modes,
     * and #10 spaced-repetition cards without fabricating skill mastery from unrelated records.
     */
    fun buildSkillEvidenceMap(
        completedLessonIds: Set<String>,
        practiceLogs: List<PracticeLogEntity>,
        spacedCards: List<SpacedRepetitionCard>,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS,
    ): Map<String, SkillEvidence> {
        val result = mutableMapOf<String, SkillEvidence>()

        // 1. Completed lessons map ONLY to the exact skills they teach as LESSON_ONLY (not DEMONSTRATED).
        nodes.forEach { node ->
            val matchedLesson = node.lessonIds.firstOrNull { it in completedLessonIds }
            if (matchedLesson != null) {
                result[node.id] = SkillEvidence(
                    skillId = node.id,
                    status = SkillEvidenceStatus.LESSON_ONLY,
                    source = "lesson:$matchedLesson",
                )
            }
        }

        // 2. Assessed practice logs map to the specific skill exercised (by summary keywords first, then mode).
        val assessedModes = setOf("Drill", "Fretboard Mastery", "Ear Training", "Lesson")
        val groupedLogs = mutableMapOf<String, MutableList<PracticeLogEntity>>()
        practiceLogs
            .filter { it.mode in assessedModes && it.scorePercent in 0..100 }
            .forEach { log ->
                val lower = log.summary.lowercase()
                val byKeyword = nodes.firstOrNull { node ->
                    node.summaryKeywords.any { kw -> lower.contains(kw) }
                }
                val target = byKeyword ?: nodes.firstOrNull { it.assessedMode == log.mode }
                if (target != null) {
                    groupedLogs.getOrPut(target.id) { mutableListOf() }.add(log)
                }
            }

        groupedLogs.forEach { (skillId, logs) ->
            val recent = logs.sortedByDescending { it.timestampEpochMs }.take(3)
            val avg = recent.map { it.scorePercent }.average().toInt()
            val latestMs = recent.maxOfOrNull { it.timestampEpochMs } ?: 0L
            val isStale = latestMs > 0L && (nowMs - latestMs) > staleAfterMs
            val status = when {
                isStale -> SkillEvidenceStatus.STALE
                avg < 75 -> SkillEvidenceStatus.NEEDS_WORK
                recent.size >= 1 && avg >= 75 -> SkillEvidenceStatus.DEMONSTRATED
                else -> SkillEvidenceStatus.INSUFFICIENT
            }
            result[skillId] = SkillEvidence(
                skillId = skillId,
                status = status,
                accuracyPercent = avg,
                attempts = logs.size,
                lastEvidenceEpochMs = latestMs,
                source = "logs:${recent.first().mode}",
            )
        }

        // 3. Overdue #10 spaced-repetition cards mark the ACTUAL skill associated with that scopeKey.
        spacedCards
            .filter { it.isDue(nowMs) && it.attempts > 0 }
            .groupBy { skillIdForScopeKey(it.scopeKey) }
            .forEach { (skillId, dueCards) ->
                val existing = result[skillId]
                val avg = dueCards.map { (it.correct * 100) / it.attempts.coerceAtLeast(1) }.average().toInt()
                val latestMs = dueCards.maxOfOrNull { it.lastReviewedEpochMs } ?: 0L
                result[skillId] = SkillEvidence(
                    skillId = skillId,
                    status = SkillEvidenceStatus.NEEDS_WORK,
                    accuracyPercent = existing?.accuracyPercent ?: avg,
                    attempts = dueCards.sumOf { it.attempts },
                    lastEvidenceEpochMs = maxOf(existing?.lastEvidenceEpochMs ?: 0L, latestMs),
                    source = "sr_due:${dueCards.size}",
                )
            }

        return result
    }

    /**
     * Deterministically selects one actionable priority weakness using actual prerequisite evaluation,
     * skill-specific evidence, #10 due-review identity, tuning compatibility, and learner goal.
     */
    fun diagnosePriorityWeakness(
        goal: LearnerGoal,
        evidenceBySkill: Map<String, SkillEvidence>,
        tuning: GuitarTuning = GuitarTuning.STANDARD,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS,
    ): SkillWeaknessDiagnosis {
        val compatible = topologicalOrder(nodes).filter { tuning in it.supportedTunings }

        // 1. Specific skill with overdue #10 review evidence takes priority (never hardcoded to HARM.CHORD.OPEN).
        val overdueSkill = compatible.firstOrNull { node ->
            evidenceBySkill[node.id]?.source?.startsWith("sr_due:") == true
        }
        if (overdueSkill != null) {
            val ev = evidenceBySkill.getValue(overdueSkill.id)
            val missing = missingPrerequisites(overdueSkill, evidenceBySkill, nowMs, staleAfterMs)
            return SkillWeaknessDiagnosis(
                skill = overdueSkill,
                reason = "Overdue review on ${overdueSkill.title.lowercase()} (${ev.source.removePrefix("sr_due:")} due item(s)).",
                evidenceBasis = ev.source,
                isPrerequisiteGap = missing.isNotEmpty(),
                missingPrerequisites = missing,
                cycleStage = LearningCycleStage.RETENTION_CHECK,
            )
        }

        // 2. Weakest skill with direct NEEDS_WORK or STALE evidence, resolving unmet prerequisites first.
        val weakNode = compatible
            .filter { node ->
                val st = evidenceBySkill[node.id]?.status
                st == SkillEvidenceStatus.NEEDS_WORK || st == SkillEvidenceStatus.STALE
            }
            .minByOrNull { node ->
                val ev = evidenceBySkill[node.id]
                val goalPenalty = if (goal in node.goals) 0 else 10
                goalPenalty + (ev?.accuracyPercent ?: 50)
            }
        if (weakNode != null) {
            val ev = evidenceBySkill.getValue(weakNode.id)
            val missing = missingPrerequisites(weakNode, evidenceBySkill, nowMs, staleAfterMs)
            if (missing.isNotEmpty()) {
                val prereqNode = byId(missing.first()) ?: weakNode
                return SkillWeaknessDiagnosis(
                    skill = prereqNode,
                    reason = "Build prerequisite '${prereqNode.title}' before revisiting '${weakNode.title}'.",
                    evidenceBasis = "Missing prerequisite ${prereqNode.id} for ${weakNode.id}",
                    isPrerequisiteGap = true,
                    missingPrerequisites = missing,
                    cycleStage = LearningCycleStage.ISOLATE,
                )
            }
            val label = if (ev.status == SkillEvidenceStatus.STALE) "stale evidence" else "${ev.accuracyPercent ?: 0}% recent"
            return SkillWeaknessDiagnosis(
                skill = weakNode,
                reason = "Targeted work on ${weakNode.title.lowercase()} ($label).",
                evidenceBasis = "${weakNode.id}: ${ev.source} ($label)",
                isPrerequisiteGap = false,
                cycleStage = LearningCycleStage.ISOLATE,
            )
        }

        // 3. First goal-relevant skill whose prerequisites are satisfied and isn't yet DEMONSTRATED.
        val nextGoalReady = compatible.firstOrNull { node ->
            goal in node.goals &&
                evidenceBySkill[node.id]?.status != SkillEvidenceStatus.DEMONSTRATED &&
                missingPrerequisites(node, evidenceBySkill, nowMs, staleAfterMs).isEmpty()
        }
        if (nextGoalReady != null) {
            val ev = evidenceBySkill[nextGoalReady.id]
            return SkillWeaknessDiagnosis(
                skill = nextGoalReady,
                reason = "Next prerequisite-ready skill for ${goal.label}: ${nextGoalReady.title.lowercase()}.",
                evidenceBasis = ev?.source ?: "Prerequisites satisfied; no prior attempt yet",
                isPrerequisiteGap = false,
                cycleStage = if (ev == null) LearningCycleStage.DIAGNOSE else LearningCycleStage.CLEAN_REPS,
            )
        }

        // 4. Fallback to root INST.TUNE when nothing else applies.
        val root = compatible.first()
        return SkillWeaknessDiagnosis(
            skill = root,
            reason = "Begin with ${root.title.lowercase()} for a calm first musical win (no mic required).",
            evidenceBasis = "New-learner baseline",
            isPrerequisiteGap = true,
            cycleStage = LearningCycleStage.DIAGNOSE,
        )
    }

    /**
     * Placement evaluator for Issue #22: supports beginners and experienced learners without
     * forcing unnecessary beginner lessons or fabricating unverified mastery.
     */
    fun evaluatePlacement(
        goal: LearnerGoal,
        probeResults: Map<String, Boolean>,
        completedLessonIds: Set<String>,
        tuning: GuitarTuning = GuitarTuning.STANDARD,
        nowMs: Long = System.currentTimeMillis(),
    ): PlacementResult {
        val baseEvidence = buildSkillEvidenceMap(completedLessonIds, emptyList(), emptyList(), nowMs).toMutableMap()
        probeResults.forEach { (skillId, passed) ->
            if (byId(skillId) != null) {
                baseEvidence[skillId] = SkillEvidence(
                    skillId = skillId,
                    status = if (passed) SkillEvidenceStatus.DEMONSTRATED else SkillEvidenceStatus.NEEDS_WORK,
                    accuracyPercent = if (passed) 100 else 0,
                    attempts = 1,
                    lastEvidenceEpochMs = nowMs,
                    source = "placement_probe",
                )
            }
        }
        val compatible = topologicalOrder(nodes).filter { tuning in it.supportedTunings }
        val ready = compatible
            .filter { missingPrerequisites(it, baseEvidence, nowMs).isEmpty() && baseEvidence[it.id]?.status != SkillEvidenceStatus.DEMONSTRATED }
            .map { it.id }
        val diagnosis = diagnosePriorityWeakness(goal, baseEvidence, tuning, nowMs)
        val skipped = compatible
            .filter { it.stage == 1 && baseEvidence[it.id]?.status == SkillEvidenceStatus.DEMONSTRATED }
            .map { it.id }
        return PlacementResult(
            startingSkillId = diagnosis.skill.id,
            readySkillIds = ready,
            missingPrerequisiteIds = diagnosis.missingPrerequisites,
            skippedBeginnerIds = skipped,
            rationale = diagnosis.reason,
        )
    }
}
