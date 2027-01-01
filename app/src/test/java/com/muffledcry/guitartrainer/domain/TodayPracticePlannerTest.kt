package com.muffledcry.guitartrainer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayPracticePlannerTest {

    @Test
    fun allocateMinutes_matchesExactPresetsAndShortCustomDurations() {
        assertEquals(listOf(0, 0, 0, 1, 0), TodayPracticePlanner.allocateMinutes(1).values.toList())
        assertEquals(listOf(1, 0, 0, 1, 0), TodayPracticePlanner.allocateMinutes(2).values.toList())
        assertEquals(listOf(1, 1, 0, 1, 0), TodayPracticePlanner.allocateMinutes(3).values.toList())
        assertEquals(listOf(1, 1, 1, 1, 1), TodayPracticePlanner.allocateMinutes(5).values.toList())
        assertEquals(listOf(2, 4, 3, 5, 1), TodayPracticePlanner.allocateMinutes(15).values.toList())
        assertEquals(listOf(4, 8, 6, 10, 2), TodayPracticePlanner.allocateMinutes(30).values.toList())
        assertEquals(listOf(5, 12, 10, 15, 3), TodayPracticePlanner.allocateMinutes(45).values.toList())

        listOf(1, 2, 4, 7, 10, 22, 60, 120).forEach { target ->
            val alloc = TodayPracticePlanner.allocateMinutes(target)
            assertEquals("Expected exact total for $target min", target, alloc.values.sum())
            assertTrue(alloc.values.all { it >= 0 })
        }
    }

    @Test
    fun starterTasks_allSixHaveGenuineExecutableMusicalEvents() {
        val tasks = TodayPracticePlanner.starterTasks
        assertEquals(6, tasks.size)
        assertTrue(tasks.all { it.isOriginal })
        assertEquals(StarterTaskMode.entries.toSet(), tasks.map { it.mode }.toSet())
        tasks.forEach { task ->
            assertTrue("Expected executable events for ${task.id}", task.events.isNotEmpty())
            assertTrue("Expected positive totalBeats for ${task.id}", task.totalBeats > 0f)
            assertTrue("Expected audible pitch content for ${task.id}", task.events.any {
                it.bassMidi != null || it.chordMidis.isNotEmpty() || it.guideMidi != null
            })
        }
    }

    @Test
    fun deliberatePractice_requiresConsecutiveCleanRepsAtConsistentLevel() {
        var session = DeliberatePracticeSession(targetBpm = 100, currentLadderIndex = 1, cleanRepsGoal = 3)
        // clean, clean -> advances rung (65 -> 80) and RESETS consecutiveCleanAtCurrentLevel
        session = TodayPracticePlanner.recordRepetition(session, clean = true)
        session = TodayPracticePlanner.recordRepetition(session, clean = true)
        assertEquals(80, session.activeBpm)
        assertEquals(0, session.consecutiveCleanAtCurrentLevel)
        assertFalse(session.isReadyToRejoinPhrase)

        // miss, miss -> backs off (80 -> 65), streak still 0
        session = TodayPracticePlanner.recordRepetition(session, clean = false)
        session = TodayPracticePlanner.recordRepetition(session, clean = false)
        assertEquals(65, session.activeBpm)
        assertEquals(0, session.consecutiveCleanAtCurrentLevel)
        assertFalse(session.isReadyToRejoinPhrase)

        // Single clean after miss, miss MUST NOT satisfy readiness (fixes A2 defect!)
        session = TodayPracticePlanner.recordRepetition(session, clean = true)
        assertEquals(1, session.consecutiveCleanAtCurrentLevel)
        assertEquals(3, session.cleanRepsCompleted) // cumulative is 3, consecutive is 1!
        assertFalse("Cumulative clean reps must NOT grant readiness", session.isReadyToRejoinPhrase)

        // At top rung, 3 consecutive clean reps at the SAME level DO grant readiness
        val top = TodayPracticePlanner.selectLadderIndex(session, session.ladderBpms.lastIndex)
        assertEquals(0, top.consecutiveCleanAtCurrentLevel)
        val r1 = TodayPracticePlanner.recordRepetition(top, clean = true)
        val r2 = TodayPracticePlanner.recordRepetition(r1, clean = true)
        val r3 = TodayPracticePlanner.recordRepetition(r2, clean = true)
        assertEquals(3, r3.consecutiveCleanAtCurrentLevel)
        assertTrue(r3.isReadyToRejoinPhrase)
    }

    @Test
    fun reconcilePlanSteps_preservesCompletedSkippedAndOrder() {
        val original = TodayPracticePlanner.buildPlan(LearnerGoal.GENERAL_FOUNDATION, 15, 2, "Lesson 1")
        val modified = TodayPracticePlanner.moveStep(
            original.map {
                when (it.id) {
                    "step_warm_up" -> it.copy(completed = true)
                    "step_review" -> it.copy(skipped = true)
                    else -> it
                }
            },
            fromIndex = 0,
            toIndex = 2,
        )
        val proposed = TodayPracticePlanner.buildPlan(LearnerGoal.SONGS_AND_STRUM, 30, 5, "Lesson 2")
        val reconciled = TodayPracticePlanner.reconcilePlanSteps(modified, proposed)

        assertTrue(reconciled.first { it.id == "step_warm_up" }.completed)
        assertTrue(reconciled.first { it.id == "step_review" }.skipped)
        assertEquals(modified.first().id, reconciled.first().id)
    }

    @Test
    fun summarizeActiveVsReview_separatesPhasesAndElapsedTimeHonestly() {
        val steps = TodayPracticePlanner.buildPlan(LearnerGoal.SONGS_AND_STRUM, 15, 4, "Open Em & Am")
        val summary = TodayPracticePlanner.summarizeActiveVsReview(
            steps = steps.mapIndexed { idx, s -> if (idx == 0) s.copy(completed = true) else if (idx == 4) s.copy(skipped = true) else s },
            actualElapsedSeconds = 185,
        )
        assertEquals(2, summary.plannedWarmUpMinutes)
        assertEquals(5, summary.plannedActivePlayMinutes)
        assertEquals(4, summary.plannedReviewMinutes)
        assertEquals(3, summary.plannedEarReadingMinutes)
        assertEquals(1, summary.plannedReflectionMinutes)
        assertEquals(15, summary.plannedTotalMinutes)
        assertEquals(185, summary.actualElapsedSeconds)
        assertEquals(1, summary.completedSteps)
        assertEquals(1, summary.skippedSteps)
        assertEquals(3, summary.remainingSteps)
    }

    @Test
    fun recommendTodayActivity_usesRealEvidenceAndNeverInventsScores() {
        val newUser = TodayPracticePlanner.recommendTodayActivity(
            goal = LearnerGoal.GENERAL_FOUNDATION,
            totalMinutes = 5,
            dueReviewCount = 0,
            completedLessonsCount = 0,
            recentAccuracyPercent = null,
        )
        assertEquals("starter_01_open_pulse", newUser.taskId)
        assertTrue(newUser.evidenceBasis.contains("no prior assessment"))

        val withDue = TodayPracticePlanner.recommendTodayActivity(
            goal = LearnerGoal.SONGS_AND_STRUM,
            totalMinutes = 15,
            dueReviewCount = 6,
            completedLessonsCount = 3,
            recentAccuracyPercent = 82,
        )
        assertTrue(withDue.rationale.contains("6 pitch(es) due"))
        assertTrue(withDue.evidenceBasis.contains("6 due review"))
    }
}
