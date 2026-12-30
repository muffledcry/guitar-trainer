package com.muffledcry.guitartrainer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SpacedRepetitionTest {

    private val day = SpacedRepetitionScheduler.DAY_MS

    @Test
    fun scopeKey_separatesTuningRangeAndMode() {
        val stdLow = SpacedRepetitionScheduler.scopeKey(
            MasteryConfig(GuitarTuning.STANDARD, firstFret = 0, lastFret = 5, mode = MasteryMode.STAFF_TO_FRET)
        )
        val dropD = SpacedRepetitionScheduler.scopeKey(
            MasteryConfig(GuitarTuning.DROP_D, firstFret = 0, lastFret = 5, mode = MasteryMode.STAFF_TO_FRET)
        )
        val stdHigh = SpacedRepetitionScheduler.scopeKey(
            MasteryConfig(GuitarTuning.STANDARD, firstFret = 5, lastFret = 12, mode = MasteryMode.STAFF_TO_FRET)
        )
        val nameMode = SpacedRepetitionScheduler.scopeKey(
            MasteryConfig(GuitarTuning.STANDARD, firstFret = 0, lastFret = 5, mode = MasteryMode.NAME_TO_FRET)
        )
        assertEquals(4, setOf(stdLow, dropD, stdHigh, nameMode).size)
    }

    @Test
    fun applyReview_expandsIntervalsOnHitsAndResetsOnMiss() {
        val t0 = 1_000_000L
        val scope = "STANDARD:0-5:STAFF_TO_FRET"

        val c1 = SpacedRepetitionScheduler.applyReview(null, scope, 48, hit = true, nowMs = t0)
        assertEquals(1, c1.attempts)
        assertEquals(1, c1.correct)
        assertEquals(1, c1.intervalDays)
        assertEquals(t0 + day, c1.nextReviewDueEpochMs)
        assertFalse(c1.isDue(t0 + day - 1))
        assertTrue(c1.isDue(t0 + day))

        val c2 = SpacedRepetitionScheduler.applyReview(c1, scope, 48, hit = true, nowMs = t0 + day)
        assertEquals(2, c2.streak)
        assertEquals(3, c2.intervalDays)

        val c3 = SpacedRepetitionScheduler.applyReview(c2, scope, 48, hit = true, nowMs = t0 + 4 * day)
        assertEquals(3, c3.streak)
        assertTrue(c3.intervalDays > c2.intervalDays)

        val missed = SpacedRepetitionScheduler.applyReview(c3, scope, 48, hit = false, nowMs = t0 + 10 * day)
        assertEquals(0, missed.streak)
        assertEquals(0, missed.intervalDays)
        assertTrue(missed.easeFactor < c3.easeFactor)
        assertTrue(missed.isDue(t0 + 10 * day))
    }

    @Test
    fun selectionWeight_favorsOverdueAndMissedOverScheduled() {
        val now = 10 * day
        val fresh = null
        val scheduled = SpacedRepetitionCard("s", 48, attempts = 3, correct = 3, streak = 3, intervalDays = 7, nextReviewDueEpochMs = now + 5 * day)
        val overdue = SpacedRepetitionCard("s", 50, attempts = 4, correct = 1, streak = 0, intervalDays = 0, nextReviewDueEpochMs = now - day)

        val wFresh = SpacedRepetitionScheduler.selectionWeight(fresh, now)
        val wSched = SpacedRepetitionScheduler.selectionWeight(scheduled, now)
        val wOverdue = SpacedRepetitionScheduler.selectionWeight(overdue, now)

        assertTrue(wOverdue > wFresh)
        assertTrue(wFresh > wSched)
    }

    @Test
    fun fretboardMastery_usesPersistentCardsToPrioritizeDuePitches() {
        val config = MasteryConfig(GuitarTuning.STANDARD, KeySignature.C_MAJOR, MasteryMode.STAFF_TO_FRET, firstFret = 0, lastFret = 3)
        val now = 100 * day
        val scope = SpacedRepetitionScheduler.scopeKey(config)
        val poolMidis = FretboardMastery.poolMidis(config)
        assertTrue(poolMidis.size >= 4)
        val duePitch = poolMidis.first()
        val cards = poolMidis.associateWith { midi ->
            if (midi == duePitch) {
                SpacedRepetitionCard(scope, midi, attempts = 5, correct = 0, nextReviewDueEpochMs = now - day)
            } else {
                SpacedRepetitionCard(scope, midi, attempts = 5, correct = 5, intervalDays = 30, nextReviewDueEpochMs = now + 30 * day)
            }
        }

        assertEquals(1, SpacedRepetitionScheduler.dueCount(cards, poolMidis, now))

        var duePicked = 0
        val rng = Random(42)
        repeat(60) {
            val round = FretboardMastery.start(config, rng, persistentCards = cards, nowMs = now)
            if (round.question?.midi == duePitch) duePicked++
        }
        assertTrue("Expected overdue pitch to dominate selection, got $duePicked/60", duePicked >= 25)
    }
}
