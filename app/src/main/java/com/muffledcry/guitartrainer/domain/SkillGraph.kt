package com.muffledcry.guitartrainer.domain

import com.muffledcry.guitartrainer.data.PracticeLogEntity

/**
 * Versioned prerequisite competency graph (v2) covering all 58 lessons in LessonCatalog.
 * Preserves all existing lesson IDs and reuses #10 SpacedRepetitionScheduler as the sole
 * spaced-review authority (never introduces a competing mastery score or scheduler).
 */
enum class SkillEvidenceStatus {
    UNKNOWN,
    EXPOSURE,
    LESSON_ONLY,
    SELF_REPORTED,
    INSUFFICIENT,
    STALE,
    AMBIGUOUS,
    NEEDS_WORK,
    DEMONSTRATED,
    RETAINED,
}

enum class ReadinessPolicy {
    /** Exposure or lesson completion satisfies this instructional prerequisite. */
    LESSON_OR_DEMONSTRATED,
    /** Requires fresh demonstrated (or retained) evidence; lesson completion alone is insufficient. */
    DEMONSTRATED_ONLY,
}

enum class LearningCycleStage(val label: String) {
    DIAGNOSE("Diagnose"),
    ISOLATE("Isolate"),
    CLEAN_REPS("Clean reps"),
    REJOIN_PHRASE("Rejoin phrase"),
    TRANSFER("Transfer"),
    RETENTION_CHECK("Retention check"),
}

enum class CycleStepOutcome(val label: String) {
    COMPLETED_ACTION("Completed"),
    LEARNER_CONFIRMED("Self-confirmed"),
    REPEATED("Repeated"),
    SKIPPED("Skipped"),
    DEFERRED("Deferred"),
}

data class SkillEvidence(
    val skillId: String,
    val status: SkillEvidenceStatus,
    val accuracyPercent: Int? = null,
    val attempts: Int = 0,
    val lastEvidenceEpochMs: Long = 0L,
    val source: String = "none",
    val isAmbiguous: Boolean = false,
)

data class SkillNode(
    val id: String,
    val title: String,
    val domain: String,
    val stage: Int,
    val prerequisites: List<String>,
    val readinessPolicy: ReadinessPolicy,
    val goals: Set<LearnerGoal>,
    val linkedTaskId: String,
    val transferTaskId: String,
    val practiceHint: String,
    val lessonIds: List<String>,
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
    val unmappedDueReviewCount: Int = 0,
)

data class PlacementResult(
    val startingSkillId: String,
    val readySkillIds: List<String>,
    val missingPrerequisiteIds: List<String>,
    val skippedBeginnerIds: List<String>,
    val rationale: String,
    val strictlyReadySkillIds: List<String> = readySkillIds,
    val provisionalEligibleSkillIds: List<String> = emptyList(),
)

data class CurriculumCoverageReport(
    val totalCatalogLessons: Int,
    val mappedLessonCount: Int,
    val unmappedLessonIds: List<String>,
    val unknownLessonRefs: List<String>,
    val orphanCompetencyIds: List<String>,
    val graphErrors: List<String>,
) {
    val isComplete: Boolean
        get() = unmappedLessonIds.isEmpty() &&
            unknownLessonRefs.isEmpty() &&
            orphanCompetencyIds.isEmpty() &&
            graphErrors.isEmpty()
}

object SkillGraph {
    const val GRAPH_VERSION = 2
    const val DEFAULT_STALE_AFTER_MS: Long = 30L * SpacedRepetitionScheduler.DAY_MS

    val nodes: List<SkillNode> = listOf(
        SkillNode(
            id = "INST.TUNE",
            title = "Open-string reference & tuning",
            domain = "Instrument & tuning",
            stage = 1,
            prerequisites = emptyList(),
            readinessPolicy = ReadinessPolicy.LESSON_OR_DEMONSTRATED,
            goals = LearnerGoal.entries.toSet(),
            linkedTaskId = "starter_01_open_pulse",
            transferTaskId = "starter_04_call_response",
            practiceHint = "Play one open string steady with the click before fretting.",
            lessonIds = listOf("lesson_01_open_strings"),
            summaryKeywords = listOf("open string", "open pulse", "tuning", "lesson 1:"),
        ),
        SkillNode(
            id = "TECH.FRET.RH",
            title = "Fretting, picking & hand technique",
            domain = "Technique",
            stage = 1,
            prerequisites = listOf("INST.TUNE"),
            readinessPolicy = ReadinessPolicy.LESSON_OR_DEMONSTRATED,
            goals = LearnerGoal.entries.toSet(),
            linkedTaskId = "starter_01_open_pulse",
            transferTaskId = "starter_02_em_downbeats",
            practiceHint = "Fret just behind the wire with relaxed thumb pressure and even attack.",
            lessonIds = listOf(
                "lesson_rh_foundations",
                "lesson_string_crossing",
                "lesson_15_power_chords_palm_muting",
                "lesson_18_legato_techniques",
                "lesson_19_bends_double_stops",
                "lesson_position_shifts",
            ),
            summaryKeywords = listOf("fretting", "palm mut", "legato", "bend", "position shift", "string crossing"),
        ),
        SkillNode(
            id = "READ.POS1",
            title = "Sight-reading & treble staff",
            domain = "Reading",
            stage = 1,
            prerequisites = listOf("INST.TUNE"),
            readinessPolicy = ReadinessPolicy.DEMONSTRATED_ONLY,
            goals = setOf(LearnerGoal.GENERAL_FOUNDATION, LearnerGoal.FINGERSTYLE_SOLO, LearnerGoal.WRITE_ARRANGE),
            linkedTaskId = "starter_01_open_pulse",
            transferTaskId = "starter_06_full_study",
            practiceHint = "Read natural notes on strings 1–3 slowly without relying on fret labels.",
            lessonIds = listOf(
                "lesson_02_natural_notes",
                "lesson_read_top_strings",
                "lesson_accidentals",
                "lesson_read_open_register",
                "lesson_read_g_f",
                "lesson_read_minor",
                "lesson_read_guide_tones",
                "lesson_transposition_reading",
            ),
            assessedMode = "Drill",
            summaryKeywords = listOf("sight-reading", "natural notes", "accidental", "transposition", "lesson 2:"),
        ),
        SkillNode(
            id = "TIME.PULSE",
            title = "Rhythm, pulse & subdivisions",
            domain = "Rhythm",
            stage = 1,
            prerequisites = listOf("INST.TUNE"),
            readinessPolicy = ReadinessPolicy.LESSON_OR_DEMONSTRATED,
            goals = LearnerGoal.entries.toSet(),
            linkedTaskId = "starter_02_em_downbeats",
            transferTaskId = "starter_05_compound_six_eight",
            practiceHint = "Keep steady pulse through rests before adding eighth or sixteenth subdivisions.",
            lessonIds = listOf(
                "lesson_pulse_rests",
                "lesson_steady_eighths",
                "lesson_eighth_rests",
                "lesson_16_rhythm_subdivisions",
                "lesson_dotted_tied",
                "lesson_sixteenths",
            ),
            summaryKeywords = listOf("pulse", "subdivision", "eighth", "sixteenth", "dotted", "tied", "lesson 16:"),
        ),
        SkillNode(
            id = "HARM.CHORD.OPEN",
            title = "Chord construction & transitions",
            domain = "Chords",
            stage = 1,
            prerequisites = listOf("INST.TUNE", "TECH.FRET.RH"),
            readinessPolicy = ReadinessPolicy.LESSON_OR_DEMONSTRATED,
            goals = setOf(LearnerGoal.GENERAL_FOUNDATION, LearnerGoal.SONGS_AND_STRUM, LearnerGoal.PLAY_WITH_OTHERS, LearnerGoal.WRITE_ARRANGE),
            linkedTaskId = "starter_02_em_downbeats",
            transferTaskId = "starter_03_em_am_switch",
            practiceHint = "Prepare fingers one beat early so Em→Am lands cleanly on beat 1.",
            lessonIds = listOf(
                "lesson_03_open_chords",
                "lesson_17_triads_inversions",
                "lesson_07_caged_chords",
                "lesson_09_progressions_in_position",
            ),
            assessedMode = "Lesson",
            summaryKeywords = listOf("open chord", "em downbeat", "triad", "caged chord", "chord switch", "lesson 3:"),
        ),
        SkillNode(
            id = "EAR.DEGREE",
            title = "Ear training & pitch recognition",
            domain = "Ear training",
            stage = 1,
            prerequisites = listOf("INST.TUNE"),
            readinessPolicy = ReadinessPolicy.DEMONSTRATED_ONLY,
            goals = setOf(LearnerGoal.ELECTRIC_LEAD, LearnerGoal.WRITE_ARRANGE, LearnerGoal.PLAY_WITH_OTHERS, LearnerGoal.GENERAL_FOUNDATION),
            linkedTaskId = "starter_04_call_response",
            transferTaskId = "starter_06_full_study",
            practiceHint = "Match one call note by ear, then answer using C, E, or G.",
            lessonIds = listOf(
                "lesson_ear_direction",
                "lesson_ear_intervals",
                "lesson_ear_major_minor",
                "lesson_ear_inversions",
                "lesson_ear_sevenths",
                "lesson_ear_transcription",
                "lesson_ear_harmonic_function",
            ),
            assessedMode = "Ear Training",
            summaryKeywords = listOf("ear training", "interval", "transcription", "call & response"),
        ),
        SkillNode(
            id = "FRET.NAV",
            title = "Fretboard knowledge & navigation",
            domain = "Fretboard",
            stage = 2,
            prerequisites = listOf("READ.POS1"),
            readinessPolicy = ReadinessPolicy.DEMONSTRATED_ONLY,
            goals = setOf(LearnerGoal.GENERAL_FOUNDATION, LearnerGoal.ELECTRIC_LEAD, LearnerGoal.WRITE_ARRANGE),
            linkedTaskId = "starter_04_call_response",
            transferTaskId = "starter_06_full_study",
            practiceHint = "Locate the same pitch across octaves and CAGED positions before shifting.",
            lessonIds = listOf(
                "lesson_04_octaves_unisons",
                "lesson_08_caged_scales",
                "lesson_13_three_nps",
                "lesson_14_random_mastery",
                "lesson_20_alternate_tunings",
                "lesson_dadgad_drone",
            ),
            assessedMode = "Fretboard Mastery",
            summaryKeywords = listOf("fretboard mastery", "octave", "caged scale", "3-notes", "dadgad", "alternate tuning"),
        ),
        SkillNode(
            id = "SCALES.IMPROV",
            title = "Scales, modes & improvisation",
            domain = "Scales & improvisation",
            stage = 2,
            prerequisites = listOf("HARM.CHORD.OPEN", "EAR.DEGREE"),
            readinessPolicy = ReadinessPolicy.DEMONSTRATED_ONLY,
            goals = setOf(LearnerGoal.ELECTRIC_LEAD, LearnerGoal.PLAY_WITH_OTHERS, LearnerGoal.WRITE_ARRANGE, LearnerGoal.GENERAL_FOUNDATION),
            linkedTaskId = "starter_04_call_response",
            transferTaskId = "starter_05_compound_six_eight",
            practiceHint = "Target chord tones (1–3–5) over the backing pulse instead of running scales flat.",
            lessonIds = listOf(
                "lesson_05_key_signatures",
                "lesson_06_pentatonic_blues",
                "lesson_11_modes",
                "lesson_21_phrygian_dominant",
                "lesson_23_arpeggios_chord_tones",
            ),
            summaryKeywords = listOf("pentatonic", "blues", "mode", "phrygian", "arpeggio", "key signature"),
        ),
        SkillNode(
            id = "TIME.COMPOUND",
            title = "Compound & odd meters (6/8, 5/4, 7/8)",
            domain = "Rhythm",
            stage = 2,
            prerequisites = listOf("TIME.PULSE"),
            readinessPolicy = ReadinessPolicy.DEMONSTRATED_ONLY,
            goals = setOf(LearnerGoal.FINGERSTYLE_SOLO, LearnerGoal.PLAY_WITH_OTHERS, LearnerGoal.SONGS_AND_STRUM, LearnerGoal.GENERAL_FOUNDATION),
            linkedTaskId = "starter_05_compound_six_eight",
            transferTaskId = "starter_06_full_study",
            practiceHint = "Feel two swaying pulses (1• 2 3, 4• 5 6) rather than six flat hits.",
            lessonIds = listOf(
                "lesson_compound_meter",
                "lesson_24_odd_meters_ear_mastery",
                "lesson_odd_meter_etude",
            ),
            summaryKeywords = listOf("6/8", "compound", "odd meter"),
        ),
        SkillNode(
            id = "TECH.FINGERSTYLE",
            title = "Fingerstyle & independent bass",
            domain = "Fingerstyle",
            stage = 2,
            prerequisites = listOf("TECH.FRET.RH", "TIME.PULSE"),
            readinessPolicy = ReadinessPolicy.DEMONSTRATED_ONLY,
            goals = setOf(LearnerGoal.FINGERSTYLE_SOLO, LearnerGoal.WRITE_ARRANGE, LearnerGoal.GENERAL_FOUNDATION),
            linkedTaskId = "starter_06_full_study",
            transferTaskId = "starter_05_compound_six_eight",
            practiceHint = "Balance steady thumb bass against a singing treble melody.",
            lessonIds = listOf(
                "lesson_arpeggio_basics",
                "lesson_independent_bass",
                "lesson_advanced_arpeggio_crossings",
                "lesson_counterpoint",
            ),
            summaryKeywords = listOf("fingerstyle", "independent bass", "counterpoint", "arpeggio crossing"),
        ),
        SkillNode(
            id = "HARM.THEORY",
            title = "Harmony, extensions & voice leading",
            domain = "Harmony & theory",
            stage = 3,
            prerequisites = listOf("HARM.CHORD.OPEN", "SCALES.IMPROV"),
            readinessPolicy = ReadinessPolicy.DEMONSTRATED_ONLY,
            goals = setOf(LearnerGoal.WRITE_ARRANGE, LearnerGoal.PLAY_WITH_OTHERS, LearnerGoal.GENERAL_FOUNDATION),
            linkedTaskId = "starter_03_em_am_switch",
            transferTaskId = "starter_06_full_study",
            practiceHint = "Move common tones smoothly between chords when voice-leading progressions.",
            lessonIds = listOf(
                "lesson_relative_minor",
                "lesson_10_seventh_chords",
                "lesson_extended_harmony",
                "lesson_12_jazz_251",
                "lesson_22_modal_interchange",
            ),
            summaryKeywords = listOf("relative minor", "seventh", "extended harmony", "jazz", "modal interchange"),
        ),
        SkillNode(
            id = "PERF.REPERTOIRE",
            title = "Repertoire, chord-melody & capstone",
            domain = "Repertoire & performance",
            stage = 3,
            prerequisites = listOf("HARM.CHORD.OPEN", "TECH.FINGERSTYLE", "TIME.COMPOUND"),
            readinessPolicy = ReadinessPolicy.DEMONSTRATED_ONLY,
            goals = setOf(LearnerGoal.FINGERSTYLE_SOLO, LearnerGoal.WRITE_ARRANGE, LearnerGoal.GENERAL_FOUNDATION),
            linkedTaskId = "starter_06_full_study",
            transferTaskId = "starter_04_call_response",
            practiceHint = "Play open D3 (string 4) in standard tuning under the D–F#–A melody from start to finish.",
            lessonIds = listOf(
                "lesson_chord_melody_intro",
                "lesson_chord_melody_advanced",
                "lesson_capstone",
            ),
            supportedTunings = setOf(GuitarTuning.STANDARD, GuitarTuning.DROP_D),
            summaryKeywords = listOf("chord melody", "capstone", "complete original study", "d major study"),
        ),
    )

    fun byId(id: String, graph: List<SkillNode> = nodes): SkillNode? =
        graph.firstOrNull { it.id == id }

    /** Maps an existing LessonCatalog ID to its primary competency ID. */
    fun skillIdForLesson(lessonId: String): String? =
        nodes.firstOrNull { lessonId in it.lessonIds }?.id

    /** Validates duplicate IDs, missing prerequisite references, and cycles (3-color DFS). */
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

    /** Produces an auditable coverage report reconciling SkillGraph against the real LessonCatalog. */
    fun auditCurriculumCoverage(
        catalogLessonIds: Set<String> = LessonCatalog.allLessons.map { it.id }.toSet(),
        graph: List<SkillNode> = nodes,
    ): CurriculumCoverageReport {
        val mappedLessons = graph.flatMap { it.lessonIds }.toSet()
        val unmapped = (catalogLessonIds - mappedLessons).sorted()
        val unknownRefs = (mappedLessons - catalogLessonIds).sorted()
        val orphans = graph.filter { it.lessonIds.isEmpty() }.map { it.id }.sorted()
        return CurriculumCoverageReport(
            totalCatalogLessons = catalogLessonIds.size,
            mappedLessonCount = (mappedLessons intersect catalogLessonIds).size,
            unmappedLessonIds = unmapped,
            unknownLessonRefs = unknownRefs,
            orphanCompetencyIds = orphans,
            graphErrors = validateGraph(graph),
        )
    }

    /** Deterministic topological order (prerequisites strictly before dependents). */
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

    private fun isPrerequisiteSatisfied(
        prereqNode: SkillNode,
        evidence: SkillEvidence?,
        nowMs: Long,
        staleAfterMs: Long,
    ): Boolean {
        if (evidence == null) return false
        val isStale = evidence.lastEvidenceEpochMs > 0L && (nowMs - evidence.lastEvidenceEpochMs) > staleAfterMs
        if (isStale) return false
        return when (prereqNode.readinessPolicy) {
            ReadinessPolicy.LESSON_OR_DEMONSTRATED ->
                evidence.status == SkillEvidenceStatus.DEMONSTRATED ||
                    evidence.status == SkillEvidenceStatus.RETAINED ||
                    evidence.status == SkillEvidenceStatus.LESSON_ONLY
            ReadinessPolicy.DEMONSTRATED_ONLY ->
                evidence.status == SkillEvidenceStatus.DEMONSTRATED ||
                    evidence.status == SkillEvidenceStatus.RETAINED
        }
    }

    /** Returns direct unmet prerequisites respecting each prerequisite's readinessPolicy. */
    fun missingPrerequisites(
        node: SkillNode,
        evidenceBySkill: Map<String, SkillEvidence>,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS,
        graph: List<SkillNode> = nodes,
    ): List<String> {
        val byId = graph.associateBy { it.id }
        return node.prerequisites.filter { prereqId ->
            val prereqNode = byId[prereqId] ?: return@filter true
            !isPrerequisiteSatisfied(prereqNode, evidenceBySkill[prereqId], nowMs, staleAfterMs)
        }
    }

    /** Recursively resolves the earliest actionable unmet prerequisite in the DAG. */
    fun earliestUnmetPrerequisite(
        node: SkillNode,
        evidenceBySkill: Map<String, SkillEvidence>,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS,
        graph: List<SkillNode> = nodes,
    ): SkillNode? {
        val byId = graph.associateBy { it.id }
        val visited = mutableSetOf<String>()
        fun findEarliest(current: SkillNode): SkillNode? {
            if (!visited.add(current.id)) return null
            val directMissing = missingPrerequisites(current, evidenceBySkill, nowMs, staleAfterMs, graph)
            for (prereqId in directMissing.sorted()) {
                val prereqNode = byId[prereqId] ?: continue
                return findEarliest(prereqNode) ?: prereqNode
            }
            return null
        }
        return findEarliest(node)
    }

    /**
     * Maps a #10 SpacedRepetitionCard's scopeKey to its genuine competency ID, or NULL if
     * unknown/unparseable (never defaults unknown scopes to a performance study!).
     */
    fun skillIdForScopeKey(scopeKey: String): String? {
        if (!SpacedRepetitionScheduler.isValidScopeKey(scopeKey) && !scopeKey.contains("EAR_TO_FRETBOARD")) {
            return null
        }
        val mode = scopeKey.split(':').getOrNull(2).orEmpty()
        return when (mode) {
            MasteryMode.STAFF_TO_FRET.name, MasteryMode.STAFF_TO_NAME.name -> "READ.POS1"
            MasteryMode.NAME_TO_FRET.name, MasteryMode.FRET_TO_NAME.name -> "FRET.NAV"
            "EAR_TO_FRETBOARD" -> "EAR.DEGREE"
            else -> null
        }
    }

    private fun parseStructuredSkillTag(summary: String): String? {
        val match = Regex("""\[skill:([A-Z0-9.]+)]""").find(summary) ?: return null
        val id = match.groupValues[1]
        return if (byId(id) != null) id else null
    }

    /**
     * Builds granular per-skill evidence with structured-tag priority, conservative legacy fallback,
     * sufficiency checks (contradictory results & recency), and honest #10 scope-key attribution.
     */
    fun buildSkillEvidenceMap(
        completedLessonIds: Set<String>,
        practiceLogs: List<PracticeLogEntity>,
        spacedCards: List<SpacedRepetitionCard>,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS,
    ): Map<String, SkillEvidence> {
        val result = mutableMapOf<String, SkillEvidence>()

        // 1. Completed lessons record LESSON_ONLY exposure (never DEMONSTRATED performance mastery).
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

        // 2. Assessed logs: ONLY explicit [skill:ID] tags count as reliable attribution.
        //    Legacy keyword matches are conservatively marked ambiguous (and skipped if >1 skill matches).
        val assessedModes = setOf("Drill", "Fretboard Mastery", "Ear Training", "Lesson")
        val groupedLogs = mutableMapOf<String, MutableList<Pair<PracticeLogEntity, Boolean>>>()
        practiceLogs
            .filter { it.mode in assessedModes && it.scorePercent in 0..100 }
            .forEach { log ->
                val structured = parseStructuredSkillTag(log.summary)
                if (structured != null) {
                    groupedLogs.getOrPut(structured) { mutableListOf() }.add(log to false)
                } else {
                    val lower = log.summary.lowercase()
                    val keywordMatches = nodes.filter { node ->
                        node.summaryKeywords.any { kw -> lower.contains(kw) }
                    }
                    when {
                        keywordMatches.size == 1 ->
                            groupedLogs.getOrPut(keywordMatches.single().id) { mutableListOf() }.add(log to true)
                        keywordMatches.size > 1 -> Unit // Ambiguous multi-skill match: never guess first entry.
                        else -> {
                            val byMode = nodes.firstOrNull { it.assessedMode == log.mode }
                            if (byMode != null) {
                                groupedLogs.getOrPut(byMode.id) { mutableListOf() }.add(log to true)
                            }
                        }
                    }
                }
            }

        groupedLogs.forEach { (skillId, entries) ->
            val sortedAll = entries.sortedByDescending { it.first.timestampEpochMs }.take(5)
            val reliableEntries = sortedAll.filter { !it.second }
            val evalPool = if (reliableEntries.isNotEmpty()) reliableEntries else sortedAll
            val scores = evalPool.map { it.first.scorePercent }
            val avg = scores.average().toInt()
            val latestMs = evalPool.maxOfOrNull { it.first.timestampEpochMs } ?: 0L
            val isStale = latestMs > 0L && (nowMs - latestMs) > staleAfterMs
            val hasContradiction = scores.any { it < 65 } && scores.any { it >= 85 }
            val onlyAmbiguous = reliableEntries.isEmpty()
            val onlyLessonQuiz = evalPool.all { it.first.mode == "Lesson" }
            val node = byId(skillId)
            val status = when {
                isStale -> SkillEvidenceStatus.STALE
                hasContradiction -> SkillEvidenceStatus.NEEDS_WORK
                avg < 75 -> SkillEvidenceStatus.NEEDS_WORK
                onlyAmbiguous -> SkillEvidenceStatus.AMBIGUOUS
                // A theoretical Lesson quiz alone cannot establish DEMONSTRATED performance on DEMONSTRATED_ONLY skills.
                onlyLessonQuiz && node?.readinessPolicy == ReadinessPolicy.DEMONSTRATED_ONLY -> SkillEvidenceStatus.LESSON_ONLY
                evalPool.size >= 2 && avg >= 80 -> SkillEvidenceStatus.DEMONSTRATED
                evalPool.size == 1 && avg >= 90 -> SkillEvidenceStatus.DEMONSTRATED
                else -> SkillEvidenceStatus.INSUFFICIENT
            }
            result[skillId] = SkillEvidence(
                skillId = skillId,
                status = status,
                accuracyPercent = avg,
                attempts = evalPool.size,
                lastEvidenceEpochMs = latestMs,
                source = "logs:${evalPool.first().first.mode}",
                isAmbiguous = onlyAmbiguous,
            )
        }

        // 3. #10 spaced-repetition cards:
        //    - Non-due cards successfully reassessed after >=3 days & streak>=2 establish RETAINED.
        //    - Overdue cards mark review-due status WITHOUT ever establishing RETAINED.
        val mappedCards = spacedCards
            .filter { it.attempts > 0 }
            .mapNotNull { card -> skillIdForScopeKey(card.scopeKey)?.let { it to card } }
            .groupBy({ it.first }, { it.second })

        mappedCards.forEach { (skillId, cards) ->
            val dueCards = cards.filter { it.isDue(nowMs) }
            val retainedCards = cards.filter { card ->
                val acc = (card.correct * 100) / card.attempts.coerceAtLeast(1)
                !card.isDue(nowMs) && card.intervalDays >= 3 && card.streak >= 2 && acc >= 80
            }
            val existing = result[skillId]
            if (dueCards.isNotEmpty()) {
                val avg = dueCards.map { (it.correct * 100) / it.attempts.coerceAtLeast(1) }.average().toInt()
                val latestMs = dueCards.maxOfOrNull { it.lastReviewedEpochMs } ?: 0L
                val status = if (avg < 75) SkillEvidenceStatus.NEEDS_WORK else (existing?.status ?: SkillEvidenceStatus.INSUFFICIENT)
                result[skillId] = SkillEvidence(
                    skillId = skillId,
                    status = status,
                    accuracyPercent = existing?.accuracyPercent ?: avg,
                    attempts = dueCards.sumOf { it.attempts },
                    lastEvidenceEpochMs = maxOf(existing?.lastEvidenceEpochMs ?: 0L, latestMs),
                    source = "sr_due:${dueCards.size}",
                )
            } else if (retainedCards.isNotEmpty() && existing?.status != SkillEvidenceStatus.NEEDS_WORK) {
                val avg = retainedCards.map { (it.correct * 100) / it.attempts.coerceAtLeast(1) }.average().toInt()
                val latestMs = retainedCards.maxOfOrNull { it.lastReviewedEpochMs } ?: 0L
                result[skillId] = SkillEvidence(
                    skillId = skillId,
                    status = SkillEvidenceStatus.RETAINED,
                    accuracyPercent = avg,
                    attempts = retainedCards.sumOf { it.attempts },
                    lastEvidenceEpochMs = maxOf(existing?.lastEvidenceEpochMs ?: 0L, latestMs),
                    source = "sr_retained:${retainedCards.size}",
                )
            }
        }

        return result
    }

    /** Counts due #10 spaced-repetition cards that cannot be mapped reliably to a SkillNode. */
    fun countUnmappedDueReviews(
        spacedCards: List<SpacedRepetitionCard>,
        nowMs: Long = System.currentTimeMillis(),
    ): Int = spacedCards.count { it.isDue(nowMs) && it.attempts > 0 && skillIdForScopeKey(it.scopeKey) == null }

    /**
     * Deterministically selects one actionable priority weakness using graph validation,
     * recursive prerequisite resolution, evidence sufficiency, #10 due review prioritization,
     * tuning compatibility, and learner goal.
     */
    fun diagnosePriorityWeakness(
        goal: LearnerGoal,
        evidenceBySkill: Map<String, SkillEvidence>,
        tuning: GuitarTuning = GuitarTuning.STANDARD,
        nowMs: Long = System.currentTimeMillis(),
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS,
        unmappedDueCount: Int = 0,
    ): SkillWeaknessDiagnosis {
        require(validateGraph().isEmpty()) { "Invalid SkillGraph: ${validateGraph().joinToString("; ")}" }
        val compatible = topologicalOrder(nodes).filter { tuning in it.supportedTunings }

        // 1. Overdue #10 review items prioritized by lowest accuracy + goal relevance (not traversal order alone).
        val overdueSkill = compatible
            .filter { evidenceBySkill[it.id]?.source?.startsWith("sr_due:") == true }
            .minByOrNull { node ->
                val acc = evidenceBySkill[node.id]?.accuracyPercent ?: 50
                val goalBonus = if (goal in node.goals) 0 else 15
                acc + goalBonus
            }
        if (overdueSkill != null) {
            val ev = evidenceBySkill.getValue(overdueSkill.id)
            val earliestPrereq = earliestUnmetPrerequisite(overdueSkill, evidenceBySkill, nowMs, staleAfterMs)
            val target = earliestPrereq ?: overdueSkill
            return SkillWeaknessDiagnosis(
                skill = target,
                reason = if (earliestPrereq != null) {
                    "Build prerequisite '${earliestPrereq.title}' before overdue review on '${overdueSkill.title}'."
                } else {
                    "Overdue review on ${overdueSkill.title.lowercase()} (${ev.source.removePrefix("sr_due:")} due item(s))."
                },
                evidenceBasis = ev.source,
                isPrerequisiteGap = earliestPrereq != null,
                missingPrerequisites = missingPrerequisites(overdueSkill, evidenceBySkill, nowMs, staleAfterMs),
                cycleStage = if (earliestPrereq != null) LearningCycleStage.ISOLATE else LearningCycleStage.RETENTION_CHECK,
                unmappedDueReviewCount = unmappedDueCount,
            )
        }

        // 2. Weakest NEEDS_WORK or STALE skill, resolving recursively to earliest actionable prerequisite.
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
            val earliest = earliestUnmetPrerequisite(weakNode, evidenceBySkill, nowMs, staleAfterMs)
            if (earliest != null) {
                return SkillWeaknessDiagnosis(
                    skill = earliest,
                    reason = "Build prerequisite '${earliest.title}' before revisiting '${weakNode.title}'.",
                    evidenceBasis = "Recursive prerequisite ${earliest.id} for ${weakNode.id}",
                    isPrerequisiteGap = true,
                    missingPrerequisites = missingPrerequisites(weakNode, evidenceBySkill, nowMs, staleAfterMs),
                    cycleStage = LearningCycleStage.ISOLATE,
                    unmappedDueReviewCount = unmappedDueCount,
                )
            }
            val label = if (ev.status == SkillEvidenceStatus.STALE) "stale evidence" else "${ev.accuracyPercent ?: 0}% recent"
            return SkillWeaknessDiagnosis(
                skill = weakNode,
                reason = "Targeted work on ${weakNode.title.lowercase()} ($label).",
                evidenceBasis = "${weakNode.id}: ${ev.source} ($label)",
                isPrerequisiteGap = false,
                cycleStage = LearningCycleStage.ISOLATE,
                unmappedDueReviewCount = unmappedDueCount,
            )
        }

        // 3. First goal-relevant skill whose prerequisites are satisfied and isn't yet DEMONSTRATED/RETAINED.
        val nextGoalReady = compatible.firstOrNull { node ->
            goal in node.goals &&
                evidenceBySkill[node.id]?.status != SkillEvidenceStatus.DEMONSTRATED &&
                evidenceBySkill[node.id]?.status != SkillEvidenceStatus.RETAINED &&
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
                unmappedDueReviewCount = unmappedDueCount,
            )
        }

        val root = compatible.first()
        return SkillWeaknessDiagnosis(
            skill = root,
            reason = "Begin with ${root.title.lowercase()} for a calm first musical win (no mic required).",
            evidenceBasis = "New-learner baseline",
            isPrerequisiteGap = true,
            cycleStage = LearningCycleStage.DIAGNOSE,
            unmappedDueReviewCount = unmappedDueCount,
        )
    }

    /**
     * Placement evaluator: incorporates existing assessed competency evidence first, keeps
     * self-reported familiarity strictly separate (SELF_REPORTED, never overwriting assessed evidence
     * and never treating unselected familiarity checkboxes as failed assessments), and computes
     * readySkillIds from actual prerequisite readiness.
     */
    fun evaluatePlacement(
        goal: LearnerGoal,
        probeResults: Map<String, Boolean>,
        completedLessonIds: Set<String>,
        tuning: GuitarTuning = GuitarTuning.STANDARD,
        nowMs: Long = System.currentTimeMillis(),
        assessedEvidenceBySkill: Map<String, SkillEvidence> = emptyMap(),
    ): PlacementResult {
        val baseEvidence = buildSkillEvidenceMap(completedLessonIds, emptyList(), emptyList(), nowMs).toMutableMap()
        // Real assessed competency evidence overrides lesson-only exposure.
        assessedEvidenceBySkill.forEach { (id, ev) ->
            if (byId(id) != null) baseEvidence[id] = ev
        }
        val selfReportedPassed = mutableSetOf<String>()
        probeResults.forEach { (skillId, familiar) ->
            if (familiar && byId(skillId) != null) {
                selfReportedPassed += skillId
                // Never overwrite existing assessed evidence with self-report.
                val existing = baseEvidence[skillId]
                if (existing == null || existing.status == SkillEvidenceStatus.UNKNOWN || existing.status == SkillEvidenceStatus.LESSON_ONLY) {
                    baseEvidence[skillId] = SkillEvidence(
                        skillId = skillId,
                        status = SkillEvidenceStatus.SELF_REPORTED,
                        attempts = 1,
                        lastEvidenceEpochMs = nowMs,
                        source = "placement_self_report",
                    )
                }
            }
        }
        val compatible = topologicalOrder(nodes).filter { tuning in it.supportedTunings }
        val assessedWeak = compatible.firstOrNull { node ->
            goal in node.goals && baseEvidence[node.id]?.status == SkillEvidenceStatus.NEEDS_WORK
        }
        val preferredTarget = assessedWeak
            ?: compatible.firstOrNull { node ->
                val st = baseEvidence[node.id]?.status
                goal in node.goals &&
                    st != SkillEvidenceStatus.DEMONSTRATED &&
                    st != SkillEvidenceStatus.RETAINED &&
                    node.id !in selfReportedPassed
            }
            ?: compatible.firstOrNull { node ->
                val st = baseEvidence[node.id]?.status
                st != SkillEvidenceStatus.DEMONSTRATED && st != SkillEvidenceStatus.RETAINED && node.id !in selfReportedPassed
            }
            ?: compatible.last()
        // Strict readiness enforces each prerequisite's ReadinessPolicy.
        // Provisional placement eligibility additionally accepts SELF_REPORTED (never LESSON_ONLY on
        // DEMONSTRATED_ONLY prerequisites, and never NEEDS_WORK) so experienced learners can start
        // higher without fabricating demonstrated mastery.
        fun isStrictPrereqMet(prereqId: String): Boolean {
            val prereqNode = byId(prereqId) ?: return false
            return isPrerequisiteSatisfied(prereqNode, baseEvidence[prereqId], nowMs, DEFAULT_STALE_AFTER_MS)
        }
        fun isProvisionalPrereqMet(prereqId: String): Boolean {
            if (isStrictPrereqMet(prereqId)) return true
            val ev = baseEvidence[prereqId] ?: return false
            return ev.status == SkillEvidenceStatus.SELF_REPORTED
        }
        val visitedBlockers = mutableSetOf<String>()
        fun earliestPlacementBlocker(node: SkillNode): SkillNode? {
            if (!visitedBlockers.add(node.id)) return null
            val direct = node.prerequisites.filter { !isProvisionalPrereqMet(it) }.sorted()
            for (prereqId in direct) {
                val prereqNode = byId(prereqId) ?: continue
                val deeper = earliestPlacementBlocker(prereqNode)
                if (deeper != null) return deeper
                if (tuning in prereqNode.supportedTunings) return prereqNode
            }
            return null
        }
        val earliestPrereq = earliestPlacementBlocker(preferredTarget)
        val placementTarget = earliestPrereq?.takeIf { tuning in it.supportedTunings } ?: preferredTarget
        val strictlyReady = compatible
            .filter { node ->
                val st = baseEvidence[node.id]?.status
                node.prerequisites.all(::isStrictPrereqMet) &&
                    st != SkillEvidenceStatus.DEMONSTRATED &&
                    st != SkillEvidenceStatus.RETAINED &&
                    st != SkillEvidenceStatus.SELF_REPORTED
            }
            .map { it.id }
        val strictlyReadySet = strictlyReady.toSet()
        val provisionalEligible = compatible
            .filter { node ->
                val st = baseEvidence[node.id]?.status
                node.id !in strictlyReadySet &&
                    node.prerequisites.all(::isProvisionalPrereqMet) &&
                    st != SkillEvidenceStatus.DEMONSTRATED &&
                    st != SkillEvidenceStatus.RETAINED &&
                    st != SkillEvidenceStatus.SELF_REPORTED
            }
            .map { it.id }
        val provisionalSet = provisionalEligible.toSet()
        val ready = compatible
            .filter { it.id in strictlyReadySet || it.id in provisionalSet }
            .map { it.id }
        val skipped = compatible
            .filter { node ->
                val st = baseEvidence[node.id]?.status
                node.stage == 1 && (
                    (node.id in selfReportedPassed && st != SkillEvidenceStatus.NEEDS_WORK) ||
                        st == SkillEvidenceStatus.DEMONSTRATED ||
                        st == SkillEvidenceStatus.RETAINED
                    )
            }
            .map { it.id }
        val missingForTarget = missingPrerequisites(placementTarget, baseEvidence, nowMs)
        val isProvisionalTarget = placementTarget.id in provisionalSet || missingForTarget.isNotEmpty()
        val rationale = when {
            earliestPrereq != null && isProvisionalTarget ->
                "Provisional placement at '${earliestPrereq.title}' (self-reported items remain distinct from demonstrated mastery) to satisfy prerequisites for '${preferredTarget.title}' (or override manually)."
            earliestPrereq != null ->
                "Strict readiness requires starting at '${earliestPrereq.title}' first to satisfy prerequisites for '${preferredTarget.title}' (or override manually)."
            assessedWeak != null ->
                "Based on your recent assessed probe, focus first on '${assessedWeak.title}'."
            selfReportedPassed.isEmpty() && assessedEvidenceBySkill.isEmpty() ->
                "Strictly ready at '${placementTarget.title}' (no prior assessment or self-report)."
            isProvisionalTarget ->
                "Provisionally eligible for '${placementTarget.title}' based on self-reported familiarity; self-reported items remain distinct from demonstrated mastery."
            else ->
                "Strictly ready for '${placementTarget.title}' based on verified prerequisite evidence."
        }
        return PlacementResult(
            startingSkillId = placementTarget.id,
            readySkillIds = ready,
            missingPrerequisiteIds = missingForTarget,
            skippedBeginnerIds = skipped,
            rationale = rationale,
            strictlyReadySkillIds = strictlyReady,
            provisionalEligibleSkillIds = provisionalEligible,
        )
    }
}
