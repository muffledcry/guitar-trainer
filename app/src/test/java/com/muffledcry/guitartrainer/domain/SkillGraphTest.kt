package com.muffledcry.guitartrainer.domain

import com.muffledcry.guitartrainer.data.PracticeLogEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillGraphTest {
    private val nowMs = 100L * SpacedRepetitionScheduler.DAY_MS

    @Test
    fun auditCurriculumCoverage_mapsAll58CatalogLessonsWithZeroUnmappedOrOrphans() {
        val report = SkillGraph.auditCurriculumCoverage()
        assertEquals(58, report.totalCatalogLessons)
        assertEquals(58, report.mappedLessonCount)
        assertTrue("Unmapped: ${report.unmappedLessonIds}", report.unmappedLessonIds.isEmpty())
        assertTrue("Unknown refs: ${report.unknownLessonRefs}", report.unknownLessonRefs.isEmpty())
        assertTrue("Orphans: ${report.orphanCompetencyIds}", report.orphanCompetencyIds.isEmpty())
        assertTrue("Graph errors: ${report.graphErrors}", report.graphErrors.isEmpty())
        assertTrue(report.isComplete)
    }

    @Test
    fun validateGraph_detectsMissingPrerequisitesDuplicatesAndCycles() {
        val dummy = SkillNode("A", "A", "d", 1, listOf("B", "MISSING"), ReadinessPolicy.DEMONSTRATED_ONLY, setOf(LearnerGoal.GENERAL_FOUNDATION), "s1", "s2", "h", listOf("l1"))
        val cyclic = SkillNode("B", "B", "d", 1, listOf("A"), ReadinessPolicy.DEMONSTRATED_ONLY, setOf(LearnerGoal.GENERAL_FOUNDATION), "s1", "s2", "h", listOf("l2"))
        val dup1 = SkillNode("C", "C1", "d", 1, emptyList(), ReadinessPolicy.DEMONSTRATED_ONLY, setOf(LearnerGoal.GENERAL_FOUNDATION), "s1", "s2", "h", listOf("l3"))
        val dup2 = SkillNode("C", "C2", "d", 1, emptyList(), ReadinessPolicy.DEMONSTRATED_ONLY, setOf(LearnerGoal.GENERAL_FOUNDATION), "s1", "s2", "h", listOf("l4"))
        val errors = SkillGraph.validateGraph(listOf(dummy, cyclic, dup1, dup2))
        assertTrue(errors.any { it.contains("Duplicate skill ID: C") })
        assertTrue(errors.any { it.contains("Missing prerequisite 'MISSING'") })
        assertTrue(errors.any { it.contains("Cycle detected") })
    }

    @Test
    fun topologicalOrder_placesPrerequisitesStrictlyBeforeDependents() {
        val ordered = SkillGraph.topologicalOrder()
        val indexById = ordered.mapIndexed { idx, node -> node.id to idx }.toMap()
        ordered.forEach { node ->
            node.prerequisites.forEach { prereq ->
                assertTrue(
                    "Expected $prereq before ${node.id}",
                    indexById.getValue(prereq) < indexById.getValue(node.id),
                )
            }
        }
    }

    @Test
    fun readinessPolicy_lessonOnlyDoesNotSatisfyDemonstratedOnlyPrerequisites() {
        val evidence = SkillGraph.buildSkillEvidenceMap(
            completedLessonIds = setOf("lesson_01_open_strings", "lesson_02_natural_notes"),
            practiceLogs = emptyList(),
            spacedCards = emptyList(),
            nowMs = nowMs,
        )
        // INST.TUNE has LESSON_OR_DEMONSTRATED -> satisfied by lesson_01.
        assertTrue(SkillGraph.missingPrerequisites(SkillGraph.byId("READ.POS1")!!, evidence, nowMs).isEmpty())
        // READ.POS1 has DEMONSTRATED_ONLY -> LESSON_ONLY must NOT satisfy FRET.NAV prerequisite!
        assertTrue(SkillGraph.missingPrerequisites(SkillGraph.byId("FRET.NAV")!!, evidence, nowMs).contains("READ.POS1"))
    }

    @Test
    fun earliestUnmetPrerequisite_resolvesRecursivelyToRootDeficiency() {
        // Empty evidence: PERF.REPERTOIRE -> ... -> INST.TUNE (earliest actionable root).
        val earliest = SkillGraph.earliestUnmetPrerequisite(SkillGraph.byId("PERF.REPERTOIRE")!!, emptyMap(), nowMs)
        assertEquals("INST.TUNE", earliest?.id)
    }

    @Test
    fun structuredSkillTag_beatsAmbiguousLegacyFallbackAndDetectsContradictions() {
        val logs = listOf(
            // Assessed Drill log on DEMONSTRATED_ONLY skill -> DEMONSTRATED.
            PracticeLogEntity(1, "Drill", "[skill:TIME.COMPOUND] 6/8 tap window", 92, nowMs - 3_000L),
            // Lesson quiz on DEMONSTRATED_ONLY skill -> LESSON_ONLY (never DEMONSTRATED performance).
            PracticeLogEntity(5, "Lesson", "[skill:READ.POS1] Lesson 2 quiz", 95, nowMs - 2_500L),
            PracticeLogEntity(2, "Lesson", "Generic legacy review", 88, nowMs - 2_000L),
            PracticeLogEntity(3, "Ear Training", "[skill:EAR.DEGREE] pass 1", 92, nowMs - 4_000L),
            PracticeLogEntity(4, "Ear Training", "[skill:EAR.DEGREE] miss 2", 50, nowMs - 1_000L),
        )
        val evidence = SkillGraph.buildSkillEvidenceMap(emptySet(), logs, emptyList(), nowMs)
        assertEquals(SkillEvidenceStatus.DEMONSTRATED, evidence["TIME.COMPOUND"]?.status)
        assertEquals(SkillEvidenceStatus.LESSON_ONLY, evidence["READ.POS1"]?.status)
        assertEquals(SkillEvidenceStatus.AMBIGUOUS, evidence["HARM.CHORD.OPEN"]?.status)
        assertTrue(evidence["HARM.CHORD.OPEN"]?.isAmbiguous == true)
        // Contradictory 92% + 50% on EAR.DEGREE -> NEEDS_WORK (never DEMONSTRATED).
        assertEquals(SkillEvidenceStatus.NEEDS_WORK, evidence["EAR.DEGREE"]?.status)
    }

    @Test
    fun unknownScopeKey_neverDefaultsToPerformanceStudy_andFretboardMapsToFretNav() {
        assertNull(SkillGraph.skillIdForScopeKey("INVALID_SCOPE"))
        assertNull(SkillGraph.skillIdForScopeKey("STANDARD:99-100:UNKNOWN"))
        assertEquals("FRET.NAV", SkillGraph.skillIdForScopeKey("STANDARD:0-5:NAME_TO_FRET"))
        assertEquals("FRET.NAV", SkillGraph.skillIdForScopeKey("STANDARD:0-5:FRET_TO_NAME"))
        assertEquals("READ.POS1", SkillGraph.skillIdForScopeKey("STANDARD:0-5:STAFF_TO_FRET"))

        val unknownDue = SpacedRepetitionCard(
            scopeKey = "CORRUPTED:0-5:UNKNOWN",
            midi = 60,
            attempts = 3,
            correct = 1,
            nextReviewDueEpochMs = nowMs - 1_000L,
            lastReviewedEpochMs = nowMs - 5_000L,
        )
        assertEquals(1, SkillGraph.countUnmappedDueReviews(listOf(unknownDue), nowMs))
        val ev = SkillGraph.buildSkillEvidenceMap(emptySet(), emptyList(), listOf(unknownDue), nowMs)
        assertFalse(ev.containsKey("PERF.REPERTOIRE"))
    }

    @Test
    fun evaluatePlacement_labelsSelfReportedDistinctlyFromDemonstratedMastery() {
        val result = SkillGraph.evaluatePlacement(
            goal = LearnerGoal.FINGERSTYLE_SOLO,
            probeResults = mapOf(
                "INST.TUNE" to true,
                "TECH.FRET.RH" to true,
                "TIME.PULSE" to true,
                "READ.POS1" to true,
                "HARM.CHORD.OPEN" to true,
                "TIME.COMPOUND" to true,
            ),
            completedLessonIds = emptySet(),
            nowMs = nowMs,
        )
        assertTrue("INST.TUNE" in result.skippedBeginnerIds)
        assertTrue(result.rationale.contains("distinct from demonstrated mastery"))
        // Self-reported items must NOT satisfy DEMONSTRATED_ONLY prerequisites silently.
        assertTrue(result.missingPrerequisiteIds.isNotEmpty())
        // readySkillIds MUST reflect actual prerequisite satisfaction (not just !selfReported).
        assertFalse(result.readySkillIds.contains("PERF.REPERTOIRE"))
    }

    @Test
    fun legacyKeywordAndMultiMatch_neverElevateToDemonstrated() {
        val logs = listOf(
            // Single legacy keyword match without [skill:ID] -> AMBIGUOUS (never DEMONSTRATED).
            PracticeLogEntity(1, "Lesson", "Open chord Em downbeat", 95, nowMs - 3_000L),
            // Matches BOTH TIME.COMPOUND ("6/8") and TECH.FINGERSTYLE ("fingerstyle") -> skipped.
            PracticeLogEntity(2, "Lesson", "6/8 fingerstyle study", 98, nowMs - 2_000L),
            // Reliable [skill:READ.POS1] at 76% (1 obs) + ambiguous legacy 99% -> reliable wins (INSUFFICIENT, NOT inflated!).
            PracticeLogEntity(3, "Drill", "[skill:READ.POS1] Sight-reading check", 76, nowMs - 1_500L),
            PracticeLogEntity(4, "Drill", "Legacy sight-reading check", 99, nowMs - 1_000L),
        )
        val evidence = SkillGraph.buildSkillEvidenceMap(emptySet(), logs, emptyList(), nowMs)
        assertEquals(SkillEvidenceStatus.AMBIGUOUS, evidence["HARM.CHORD.OPEN"]?.status)
        assertNull(evidence["TIME.COMPOUND"])
        assertNull(evidence["TECH.FINGERSTYLE"])
        assertEquals(SkillEvidenceStatus.INSUFFICIENT, evidence["READ.POS1"]?.status)
    }

    @Test
    fun overdueCard_neverEstablishesRetained_whileNonDueIntervalCardDoes() {
        val overdueHighAcc = SpacedRepetitionCard(
            scopeKey = "STANDARD:0-5:STAFF_TO_FRET",
            midi = 64,
            attempts = 5,
            correct = 5,
            streak = 3,
            intervalDays = 7,
            lastReviewedEpochMs = nowMs - 10L * SpacedRepetitionScheduler.DAY_MS,
            nextReviewDueEpochMs = nowMs - 1_000L,
        )
        val overdueEv = SkillGraph.buildSkillEvidenceMap(emptySet(), emptyList(), listOf(overdueHighAcc), nowMs)
        assertEquals(SkillEvidenceStatus.INSUFFICIENT, overdueEv["READ.POS1"]?.status)

        val nonDueRetained = overdueHighAcc.copy(
            nextReviewDueEpochMs = nowMs + 5L * SpacedRepetitionScheduler.DAY_MS,
        )
        val retainedEv = SkillGraph.buildSkillEvidenceMap(emptySet(), emptyList(), listOf(nonDueRetained), nowMs)
        assertEquals(SkillEvidenceStatus.RETAINED, retainedEv["READ.POS1"]?.status)
    }

    @Test
    fun recommendTodayActivity_usesSkillDiagnosisAndExposesTransferTask() {
        val node = SkillGraph.byId("EAR.DEGREE")!!
        val diag = SkillWeaknessDiagnosis(
            skill = node,
            reason = "Ear weakness",
            evidenceBasis = "EAR.DEGREE: logs:Ear Training (55% recent)",
            isPrerequisiteGap = false,
            cycleStage = LearningCycleStage.ISOLATE,
        )
        val rec = TodayPracticePlanner.recommendTodayActivity(
            goal = LearnerGoal.GENERAL_FOUNDATION,
            totalMinutes = 15,
            dueReviewCount = 0,
            completedLessonsCount = 3,
            recentAccuracyPercent = 72,
            skillDiagnosis = diag,
        )
        assertEquals("starter_04_call_response", rec.taskId)
        assertEquals("starter_06_full_study", rec.transferTaskId)
        assertEquals(LearningCycleStage.ISOLATE, rec.cycleStage)
    }

    @Test
    fun evaluatePlacement_resolvesBlockedGoalTargetToEarliestActionablePrerequisite() {
        // Without INST.TUNE satisfied, a FINGERSTYLE_SOLO goal must resolve to actionable INST.TUNE,
        // never silently recommending blocked stage-2/3 nodes.
        val blocked = SkillGraph.evaluatePlacement(
            goal = LearnerGoal.FINGERSTYLE_SOLO,
            probeResults = emptyMap(),
            completedLessonIds = emptySet(),
            nowMs = nowMs,
        )
        assertEquals("INST.TUNE", blocked.startingSkillId)
        assertTrue(blocked.startingSkillId in blocked.readySkillIds)
        assertTrue(TimeSignature.SIX_EIGHT.isCompound)
        assertFalse(TimeSignature.FIVE_FOUR.isCompound)
        assertFalse(TimeSignature.SEVEN_EIGHT.isCompound)
        assertTrue(TimeSignature.FIVE_FOUR.isAsymmetric)
        assertTrue(TimeSignature.SEVEN_EIGHT.isAsymmetric)
    }

    @Test
    fun evaluatePlacement_lessonOnlyOnDemonstratedOnlyPrereqRemainsStrictlyUnmet() {
        val result = SkillGraph.evaluatePlacement(
            goal = LearnerGoal.GENERAL_FOUNDATION,
            probeResults = emptyMap(),
            completedLessonIds = setOf("lesson_01_open_strings", "lesson_02_natural_notes"),
            nowMs = nowMs,
        )
        assertTrue("READ.POS1" in result.strictlyReadySkillIds)
        assertFalse("FRET.NAV" in result.strictlyReadySkillIds)
        assertFalse("FRET.NAV" in result.provisionalEligibleSkillIds)
        assertFalse("FRET.NAV" in result.readySkillIds)
    }

    @Test
    fun evaluatePlacement_lessonOnlyOnLessonOrDemonstratedPrereqIsSatisfied() {
        val result = SkillGraph.evaluatePlacement(
            goal = LearnerGoal.SONGS_AND_STRUM,
            probeResults = emptyMap(),
            completedLessonIds = setOf("lesson_01_open_strings", "lesson_rh_foundations"),
            nowMs = nowMs,
        )
        assertTrue("HARM.CHORD.OPEN" in result.strictlyReadySkillIds)
        assertTrue("HARM.CHORD.OPEN" in result.readySkillIds)
        assertFalse("HARM.CHORD.OPEN" in result.provisionalEligibleSkillIds)
    }

    @Test
    fun evaluatePlacement_selfReportPermitsProvisionalPlacementWithoutChangingMastery() {
        val result = SkillGraph.evaluatePlacement(
            goal = LearnerGoal.FINGERSTYLE_SOLO,
            probeResults = mapOf("INST.TUNE" to true, "READ.POS1" to true),
            completedLessonIds = emptySet(),
            nowMs = nowMs,
        )
        assertTrue("FRET.NAV" in result.provisionalEligibleSkillIds)
        assertTrue("FRET.NAV" in result.readySkillIds)
        assertFalse("FRET.NAV" in result.strictlyReadySkillIds)
        assertTrue(result.rationale.contains("provisional", ignoreCase = true) || result.rationale.contains("self-report", ignoreCase = true))
        val unassessedMap = SkillGraph.buildSkillEvidenceMap(emptySet(), emptyList(), emptyList(), nowMs)
        assertFalse(unassessedMap["INST.TUNE"]?.status == SkillEvidenceStatus.DEMONSTRATED)
        assertFalse(unassessedMap["READ.POS1"]?.status == SkillEvidenceStatus.DEMONSTRATED)
    }

    @Test
    fun evaluatePlacement_failedAssessmentNotOverriddenBySelfReport() {
        val assessed = mapOf(
            "READ.POS1" to SkillEvidence(
                skillId = "READ.POS1",
                status = SkillEvidenceStatus.NEEDS_WORK,
                attempts = 3,
                lastEvidenceEpochMs = nowMs,
                source = "assessed_drill",
            ),
        )
        val result = SkillGraph.evaluatePlacement(
            goal = LearnerGoal.GENERAL_FOUNDATION,
            probeResults = mapOf("INST.TUNE" to true, "READ.POS1" to true),
            completedLessonIds = emptySet(),
            nowMs = nowMs,
            assessedEvidenceBySkill = assessed,
        )
        assertEquals("READ.POS1", result.startingSkillId)
        assertFalse("FRET.NAV" in result.strictlyReadySkillIds)
        assertFalse("FRET.NAV" in result.provisionalEligibleSkillIds)
        assertFalse("FRET.NAV" in result.readySkillIds)
        assertFalse("READ.POS1" in result.skippedBeginnerIds)
    }

    @Test
    fun evaluatePlacement_recursiveResolutionSelectsActionableTuningCompatibleSkill() {
        val assessed = mapOf(
            "INST.TUNE" to SkillEvidence("INST.TUNE", SkillEvidenceStatus.DEMONSTRATED, attempts = 2, lastEvidenceEpochMs = nowMs, source = "assessed"),
            "READ.POS1" to SkillEvidence("READ.POS1", SkillEvidenceStatus.DEMONSTRATED, attempts = 2, lastEvidenceEpochMs = nowMs, source = "assessed"),
            "PERF.REPERTOIRE" to SkillEvidence("PERF.REPERTOIRE", SkillEvidenceStatus.NEEDS_WORK, attempts = 2, lastEvidenceEpochMs = nowMs, source = "assessed"),
        )
        val result = SkillGraph.evaluatePlacement(
            goal = LearnerGoal.FINGERSTYLE_SOLO,
            probeResults = emptyMap(),
            completedLessonIds = emptySet(),
            tuning = GuitarTuning.DROP_D,
            nowMs = nowMs,
            assessedEvidenceBySkill = assessed,
        )
        val chosen = SkillGraph.byId(result.startingSkillId)!!
        assertTrue(GuitarTuning.DROP_D in chosen.supportedTunings)
        assertTrue(result.startingSkillId in result.readySkillIds)
        assertTrue(result.missingPrerequisiteIds.isEmpty())
    }

    @Test
    fun allStarterTasksStayWithinStandardTuningRange() {
        val standardLowEMidi = 40
        TodayPracticePlanner.starterTasks.forEach { task ->
            task.events.forEach { event ->
                event.bassMidi?.let { assertTrue("${task.id} bassMidi $it < E2 (40)", it >= standardLowEMidi) }
                event.guideMidi?.let { assertTrue("${task.id} guideMidi $it < E2 (40)", it >= standardLowEMidi) }
                event.chordMidis.forEach { assertTrue("${task.id} chordMidi $it < E2 (40)", it >= standardLowEMidi) }
            }
        }
    }
}
