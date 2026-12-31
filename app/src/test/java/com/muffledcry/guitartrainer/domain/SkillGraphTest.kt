package com.muffledcry.guitartrainer.domain

import com.muffledcry.guitartrainer.data.PracticeLogEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillGraphTest {
    private val nowMs = 100L * SpacedRepetitionScheduler.DAY_MS

    @Test
    fun validateGraph_realGraphIsAcyclicAndAllPrerequisitesExist() {
        assertTrue(SkillGraph.validateGraph().isEmpty())
    }

    @Test
    fun validateGraph_detectsMissingPrerequisitesDuplicatesAndCycles() {
        val dummy = SkillNode("A", "A", 1, listOf("B", "MISSING"), setOf(LearnerGoal.GENERAL_FOUNDATION), "s1", "s2", "h")
        val cyclic = SkillNode("B", "B", 1, listOf("A"), setOf(LearnerGoal.GENERAL_FOUNDATION), "s1", "s2", "h")
        val dup1 = SkillNode("C", "C1", 1, emptyList(), setOf(LearnerGoal.GENERAL_FOUNDATION), "s1", "s2", "h")
        val dup2 = SkillNode("C", "C2", 1, emptyList(), setOf(LearnerGoal.GENERAL_FOUNDATION), "s1", "s2", "h")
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
    fun unrelatedLessonCompletion_doesNotSatisfySkillPrerequisites() {
        // Completing lesson_16 (compound rhythm) & lesson_02 (reading) MUST NOT satisfy HARM.CHORD.OPEN or INST.TUNE.
        val evidence = SkillGraph.buildSkillEvidenceMap(
            completedLessonIds = setOf("lesson_02_natural_notes", "lesson_16_rhythm_subdivisions"),
            practiceLogs = emptyList(),
            spacedCards = emptyList(),
            nowMs = nowMs,
        )
        assertEquals(SkillEvidenceStatus.LESSON_ONLY, evidence["READ.POS1"]?.status)
        assertEquals(SkillEvidenceStatus.LESSON_ONLY, evidence["TIME.COMPOUND"]?.status)
        val perfNode = SkillGraph.byId("PERF.STUDY.D")!!
        val missing = SkillGraph.missingPrerequisites(perfNode, evidence, nowMs)
        assertTrue(missing.contains("HARM.CHORD.OPEN"))
    }

    @Test
    fun staleAndUnknownEvidence_neverSatisfyPrerequisites() {
        val staleMs = nowMs - (45L * SpacedRepetitionScheduler.DAY_MS)
        val evidence = mapOf(
            "INST.TUNE" to SkillEvidence("INST.TUNE", SkillEvidenceStatus.STALE, 95, 3, staleMs, "logs:Lesson"),
        )
        val chordNode = SkillGraph.byId("HARM.CHORD.OPEN")!!
        assertTrue(SkillGraph.missingPrerequisites(chordNode, evidence, nowMs).contains("INST.TUNE"))
        assertTrue(SkillGraph.missingPrerequisites(chordNode, emptyMap(), nowMs).contains("INST.TUNE"))
    }

    @Test
    fun overdueSpacedReviews_mapToActualSkillIdentity_notHardcodedOpenChord() {
        val earDueCard = SpacedRepetitionCard(
            scopeKey = "STANDARD:0-5:EAR_TO_FRETBOARD",
            midi = 60,
            attempts = 4,
            correct = 2,
            nextReviewDueEpochMs = nowMs - 1_000L,
            lastReviewedEpochMs = nowMs - 10_000L,
        )
        val evidence = SkillGraph.buildSkillEvidenceMap(
            completedLessonIds = setOf("lesson_01_open_strings"),
            practiceLogs = emptyList(),
            spacedCards = listOf(earDueCard),
            nowMs = nowMs,
        )
        val diagnosis = SkillGraph.diagnosePriorityWeakness(LearnerGoal.GENERAL_FOUNDATION, evidence, nowMs = nowMs)
        assertEquals("EAR.DEGREE", diagnosis.skill.id)
        assertEquals(LearningCycleStage.RETENTION_CHECK, diagnosis.cycleStage)

        val readDueCard = earDueCard.copy(scopeKey = "STANDARD:0-5:STAFF_TO_FRET")
        val readEvidence = SkillGraph.buildSkillEvidenceMap(
            completedLessonIds = setOf("lesson_01_open_strings"),
            practiceLogs = emptyList(),
            spacedCards = listOf(readDueCard),
            nowMs = nowMs,
        )
        val readDiag = SkillGraph.diagnosePriorityWeakness(LearnerGoal.GENERAL_FOUNDATION, readEvidence, nowMs = nowMs)
        assertEquals("READ.POS1", readDiag.skill.id)
    }

    @Test
    fun buildSkillEvidenceMap_distinguishesSpecificWeaknessesWithinSameMode() {
        val logs = listOf(
            PracticeLogEntity(1, "Lesson", "Lesson 3: Open chord Em downbeat", 52, nowMs - 5_000L),
            PracticeLogEntity(2, "Lesson", "Lesson 16: Compound 6/8 rhythm subdivision", 94, nowMs - 4_000L),
        )
        val evidence = SkillGraph.buildSkillEvidenceMap(emptySet(), logs, emptyList(), nowMs)
        assertEquals(SkillEvidenceStatus.NEEDS_WORK, evidence["HARM.CHORD.OPEN"]?.status)
        assertEquals(SkillEvidenceStatus.DEMONSTRATED, evidence["TIME.COMPOUND"]?.status)
    }

    @Test
    fun evaluatePlacement_handlesBeginnerAndExperiencedWithoutFabricatingMastery() {
        val beginner = SkillGraph.evaluatePlacement(
            goal = LearnerGoal.GENERAL_FOUNDATION,
            probeResults = emptyMap(),
            completedLessonIds = emptySet(),
            nowMs = nowMs,
        )
        assertEquals("INST.TUNE", beginner.startingSkillId)
        assertTrue(beginner.skippedBeginnerIds.isEmpty())

        val experienced = SkillGraph.evaluatePlacement(
            goal = LearnerGoal.FINGERSTYLE_SOLO,
            probeResults = mapOf(
                "INST.TUNE" to true,
                "HARM.CHORD.OPEN" to true,
                "TIME.COMPOUND" to true,
                "READ.POS1" to true,
            ),
            completedLessonIds = emptySet(),
            nowMs = nowMs,
        )
        assertTrue("INST.TUNE" in experienced.skippedBeginnerIds)
        assertEquals("PERF.STUDY.D", experienced.startingSkillId)
        assertFalse(experienced.readySkillIds.contains("INST.TUNE"))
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
