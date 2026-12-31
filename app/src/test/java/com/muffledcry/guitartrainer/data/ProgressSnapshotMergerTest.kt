package com.muffledcry.guitartrainer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressSnapshotMergerTest {

    @Test
    fun merge_preservesBestLessonScoreAndResolvesDuplicates() {
        val existingLessons = listOf(
            LessonProgressEntity("lesson_01", completed = true, bestScorePercent = 90, updatedAtEpochMs = 1000L),
            LessonProgressEntity("lesson_02", completed = false, bestScorePercent = 40, updatedAtEpochMs = 1000L),
        )
        val incoming = ProgressSnapshot(
            schemaVersion = 2,
            lessons = listOf(
                LessonProgressEntity("lesson_01", completed = false, bestScorePercent = 60, updatedAtEpochMs = 2000L),
                LessonProgressEntity("lesson_02", completed = true, bestScorePercent = 85, updatedAtEpochMs = 1500L),
                LessonProgressEntity("lesson_03", completed = true, bestScorePercent = 100, updatedAtEpochMs = 3000L),
                LessonProgressEntity("lesson_03", completed = true, bestScorePercent = 75, updatedAtEpochMs = 2500L),
            ),
            logs = listOf(
                PracticeLogEntity(1, "Drill", "C Major", 80, 5000L),
                PracticeLogEntity(2, "Drill", "C Major", 80, 5000L), // duplicate inside file
            ),
            spacedRepetition = listOf(
                SpacedRepetitionEntity("STANDARD:0-5:STAFF_TO_FRET", 45, 3, 2, 2, 3, 2.6f, 9000L, 12000L),
            ),
        )
        val existingLogs = listOf(
            PracticeLogEntity(10, "Drill", "C Major", 80, 5000L),
        )
        val existingCards = listOf(
            SpacedRepetitionEntity("STANDARD:0-5:STAFF_TO_FRET", 45, 1, 1, 1, 1, 2.5f, 4000L, 5000L),
        )

        val result = ProgressSnapshotMerger.merge(existingLessons, existingLogs, existingCards, incoming)
        val byId = result.lessonsToUpsert.associateBy { it.lessonId }
        assertEquals(90, byId["lesson_01"]!!.bestScorePercent)
        assertTrue(byId["lesson_01"]!!.completed)
        assertEquals(85, byId["lesson_02"]!!.bestScorePercent)
        assertTrue(byId["lesson_02"]!!.completed)
        assertEquals(100, byId["lesson_03"]!!.bestScorePercent)

        assertTrue(result.logsToInsert.isEmpty())
        assertEquals(2, result.summary.logsSkippedDuplicate)

        assertEquals(1, result.cardsToUpsert.size)
        assertEquals(3, result.cardsToUpsert.first().attempts)
        assertEquals(1, result.summary.lessonsAdded)
        assertEquals(2, result.summary.lessonsUpdated)
        assertTrue(result.summary.conflictsResolved >= 3)
        assertTrue(result.summary.toStatusMessage().contains("duplicate skipped"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun validateRawJson_rejectsOversizePayload() {
        val huge = " ".repeat(ProgressSnapshotMerger.MAX_SNAPSHOT_BYTES + 1)
        ProgressSnapshotMerger.validateRawJson(huge)
    }

    @Test(expected = IllegalArgumentException::class)
    fun validateSnapshot_rejectsUnsupportedSchemaVersion() {
        ProgressSnapshotMerger.validateSnapshot(
            ProgressSnapshot(schemaVersion = 99, lessons = emptyList(), logs = emptyList())
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun validateSnapshot_rejectsOutOfRangeScore() {
        ProgressSnapshotMerger.validateSnapshot(
            ProgressSnapshot(
                schemaVersion = 2,
                lessons = listOf(LessonProgressEntity("lesson_01", true, 120, 100L)),
                logs = emptyList(),
            )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun validateSnapshot_rejectsInvalidSpacedRepetitionCard() {
        ProgressSnapshotMerger.validateSnapshot(
            ProgressSnapshot(
                schemaVersion = 2,
                lessons = emptyList(),
                logs = emptyList(),
                spacedRepetition = listOf(
                    SpacedRepetitionEntity("STANDARD:0-5:NAME_TO_FRET", 200, 1, 1, 1, 1, 2.5f, 100L, 200L)
                ),
            )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun validateSnapshot_rejectsIntMaxAttemptsOverflowAttack() {
        ProgressSnapshotMerger.validateSnapshot(
            ProgressSnapshot(
                schemaVersion = 2,
                lessons = emptyList(),
                logs = emptyList(),
                spacedRepetition = listOf(
                    SpacedRepetitionEntity("STANDARD:0-5:STAFF_TO_FRET", 45, Int.MAX_VALUE, 0, 0, 0, 2.5f, 0L, 0L)
                ),
            )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun validateSnapshot_rejectsExcessiveStreakAndIntervalAndInvalidScope() {
        ProgressSnapshotMerger.validateSnapshot(
            ProgressSnapshot(
                schemaVersion = 2,
                lessons = emptyList(),
                logs = emptyList(),
                spacedRepetition = listOf(
                    SpacedRepetitionEntity("BAD_SCOPE", 45, 2, 1, 5, 999, 2.5f, 100L, 50L)
                ),
            )
        )
    }

    @Test
    fun scheduler_selectionWeightAndApplyReviewStayBoundedAtIntMax() {
        val extreme = com.muffledcry.guitartrainer.domain.SpacedRepetitionCard(
            scopeKey = "STANDARD:0-5:STAFF_TO_FRET",
            midi = 45,
            attempts = Int.MAX_VALUE,
            correct = 0,
            streak = 0,
            intervalDays = 0,
            easeFactor = 2.5f,
            lastReviewedEpochMs = 0L,
            nextReviewDueEpochMs = 0L,
        )
        val weight = com.muffledcry.guitartrainer.domain.SpacedRepetitionScheduler.selectionWeight(extreme, nowMs = 10_000L)
        assertTrue("Expected positive bounded weight, got $weight", weight in 1..18)
        val reviewed = com.muffledcry.guitartrainer.domain.SpacedRepetitionScheduler.applyReview(
            extreme, extreme.scopeKey, extreme.midi, hit = false, nowMs = 10_000L
        )
        assertTrue(reviewed.attempts > 0)
        assertEquals(0, reviewed.streak)
    }

    @Test
    fun validateSnapshot_allowsUngradedSentinelOnlyForUngradedModes() {
        ProgressSnapshotMerger.validateSnapshot(
            ProgressSnapshot(
                schemaVersion = 2,
                lessons = emptyList(),
                logs = listOf(PracticeLogEntity(1, "Today Session", "[s1] 2 done", -1, 1000L)),
            )
        )
        var rejected = false
        try {
            ProgressSnapshotMerger.validateSnapshot(
                ProgressSnapshot(
                    schemaVersion = 2,
                    lessons = emptyList(),
                    logs = listOf(PracticeLogEntity(2, "Drill", "Sight reading", -1, 1000L)),
                )
            )
        } catch (_: IllegalArgumentException) {
            rejected = true
        }
        assertTrue(rejected)
    }
}
