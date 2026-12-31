package com.muffledcry.guitartrainer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayPracticePlannerTest {

    @Test
    fun allocateMinutes_matchesExactResearchLeadPresets() {
        assertEquals(
            mapOf(
                PracticePhase.WARM_UP to 1,
                PracticePhase.TARGETED_REVIEW to 1,
                PracticePhase.EAR_READING to 0,
                PracticePhase.APPLICATION_PLAY to 1,
                PracticePhase.REFLECTION to 0,
            ),
            TodayPracticePlanner.allocateMinutes(3),
        )
        assertEquals(listOf(1, 1, 1, 1, 1), TodayPracticePlanner.allocateMinutes(5).values.toList())
        assertEquals(listOf(2, 4, 3, 5, 1), TodayPracticePlanner.allocateMinutes(15).values.toList())
        assertEquals(listOf(4, 8, 6, 10, 2), TodayPracticePlanner.allocateMinutes(30).values.toList())
        assertEquals(listOf(5, 12, 10, 15, 3), TodayPracticePlanner.allocateMinutes(45).values.toList())
    }

    @Test
    fun allocateMinutes_customDurationsSumExactly() {
        listOf(1, 7, 10, 22, 60, 120).forEach { target ->
            val alloc = TodayPracticePlanner.allocateMinutes(target)
            assertEquals("Expected exact total for $target min", target, alloc.values.sum())
            assertTrue(alloc.values.all { it >= 0 })
        }
    }

    @Test
    fun starterTasks_containsSixOriginalCompleteTasksAcrossAllModes() {
        val tasks = TodayPracticePlanner.starterTasks
        assertEquals(6, tasks.size)
        assertTrue(tasks.all { it.isOriginal })
        assertEquals(StarterTaskMode.entries.toSet(), tasks.map { it.mode }.toSet())
        assertTrue(tasks.any { it.timeSignature == TimeSignature.SIX_EIGHT })
        assertTrue(tasks.any { it.id == "starter_03_em_am_switch" && it.minBpm == 45 && it.maxBpm == 65 })
    }

    @Test
    fun deliberatePractice_tempoLadderAndAdaptiveRubric() {
        val ladder = TodayPracticePlanner.tempoLadder(100)
        assertEquals(listOf(50, 65, 80, 95, 100), ladder)

        var session = DeliberatePracticeSession(targetBpm = 100, currentLadderIndex = 1, cleanRepsGoal = 3)
        assertEquals(65, session.activeBpm)

        // Two consecutive clean reps advance up one rung (65 -> 80).
        session = TodayPracticePlanner.recordRepetition(session, clean = true)
        assertEquals(65, session.activeBpm)
        assertEquals(1, session.cleanRepsCompleted)
        session = TodayPracticePlanner.recordRepetition(session, clean = true)
        assertEquals(80, session.activeBpm)
        assertEquals(2, session.cleanRepsCompleted)

        // Single miss does not back off.
        session = TodayPracticePlanner.recordRepetition(session, clean = false)
        assertEquals(80, session.activeBpm)

        // Second consecutive miss backs off one rung (80 -> 65).
        session = TodayPracticePlanner.recordRepetition(session, clean = false)
        assertEquals(65, session.activeBpm)

        // One more clean rep meets goal (3/3).
        session = TodayPracticePlanner.recordRepetition(session, clean = true)
        assertTrue(session.isReadyToRejoinPhrase)
    }

    @Test
    fun buildPlan_moveStep_andActiveVsReviewSummary() {
        val steps = TodayPracticePlanner.buildPlan(
            goal = LearnerGoal.SONGS_AND_STRUM,
            totalMinutes = 15,
            dueReviewCount = 4,
            nextLessonTitle = "Open Em & Am",
        )
        assertEquals(5, steps.size)
        val reordered = TodayPracticePlanner.moveStep(steps, 0, 2)
        assertEquals(steps[0].id, reordered[2].id)
        assertFalse(reordered[0].id == steps[0].id)

        val summary = TodayPracticePlanner.summarizeActiveVsReview(
            steps.mapIndexed { idx, s -> if (idx == 0) s.copy(completed = true) else if (idx == 4) s.copy(skipped = true) else s }
        )
        assertEquals(8, summary.activeMinutes) // 2 + 5 + 1
        assertEquals(7, summary.reviewMinutes) // 4 + 3
        assertEquals(15, summary.totalMinutes)
        assertEquals(1, summary.completedSteps)
        assertEquals(1, summary.skippedSteps)
        assertEquals(3, summary.remainingSteps)
    }
}
