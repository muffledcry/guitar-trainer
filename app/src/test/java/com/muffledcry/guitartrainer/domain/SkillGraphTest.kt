package com.muffledcry.guitartrainer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillGraphTest {
    @Test
    fun differentEvidenceProfilesProduceDifferentPriorityWeaknesses() {
        val earWeak = SkillGraph.diagnosePriorityWeakness(
            goal = LearnerGoal.GENERAL_FOUNDATION,
            completedLessonsCount = 3,
            recentAccuracyByMode = mapOf("Ear Training" to 55, "Lesson" to 90),
            dueReviewCount = 0,
        )
        assertEquals("EAR.DEGREE", earWeak.skill.id)
        assertEquals("starter_04_call_response", earWeak.skill.linkedTaskId)

        val rhythmWeak = SkillGraph.diagnosePriorityWeakness(
            goal = LearnerGoal.GENERAL_FOUNDATION,
            completedLessonsCount = 3,
            recentAccuracyByMode = mapOf("Drill" to 60, "Ear Training" to 92),
            dueReviewCount = 0,
        )
        assertEquals("TIME.COMPOUND", rhythmWeak.skill.id)
        assertEquals("starter_05_compound_six_eight", rhythmWeak.skill.linkedTaskId)

        val dueReview = SkillGraph.diagnosePriorityWeakness(
            goal = LearnerGoal.FINGERSTYLE_SOLO,
            completedLessonsCount = 5,
            recentAccuracyByMode = mapOf("Drill" to 95),
            dueReviewCount = 4,
        )
        assertEquals("HARM.CHORD.OPEN", dueReview.skill.id)

        val newLearner = SkillGraph.diagnosePriorityWeakness(
            goal = LearnerGoal.GENERAL_FOUNDATION,
            completedLessonsCount = 0,
            recentAccuracyByMode = emptyMap(),
            dueReviewCount = 0,
        )
        assertEquals("INST.TUNE", newLearner.skill.id)
        assertTrue(newLearner.isPrerequisiteGap)
    }

    @Test
    fun recommendTodayActivityUsesSkillGraphWeakness() {
        val rec = TodayPracticePlanner.recommendTodayActivity(
            goal = LearnerGoal.GENERAL_FOUNDATION,
            totalMinutes = 15,
            dueReviewCount = 0,
            completedLessonsCount = 3,
            recentAccuracyPercent = 72,
            recentAccuracyByMode = mapOf("Ear Training" to 55, "Lesson" to 88),
        )
        assertEquals("starter_04_call_response", rec.taskId)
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
