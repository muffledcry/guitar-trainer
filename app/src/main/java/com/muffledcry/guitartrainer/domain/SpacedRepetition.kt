package com.muffledcry.guitartrainer.domain

import kotlin.math.roundToInt

/**
 * Pure Kotlin SM-2 style spaced-repetition scheduler for Fretboard Mastery.
 * Scoped by guitar tuning, fret range, and mastery mode so progress stays accurate per neck position.
 */
data class SpacedRepetitionCard(
    val scopeKey: String,
    val midi: Int,
    val attempts: Int = 0,
    val correct: Int = 0,
    val streak: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Float = 2.5f,
    val lastReviewedEpochMs: Long = 0L,
    val nextReviewDueEpochMs: Long = 0L,
) {
    val misses: Int get() = (attempts.toLong() - correct.toLong()).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()

    fun isDue(nowMs: Long): Boolean = attempts == 0 || nextReviewDueEpochMs <= nowMs
}

object SpacedRepetitionScheduler {
    const val DAY_MS: Long = 86_400_000L
    const val MIN_EASE: Float = 1.3f
    const val MAX_EASE: Float = 3.0f
    const val MAX_INTERVAL_DAYS: Int = 180
    const val MAX_REASONABLE_ATTEMPTS: Int = 1_000_000
    const val MAX_REASONABLE_STREAK: Int = 1_000_000

    fun scopeKey(config: MasteryConfig): String =
        "${config.tuning.name}:${config.firstFret}-${config.lastFret}:${config.mode.name}"

    fun isValidScopeKey(scopeKey: String): Boolean {
        val parts = scopeKey.split(':')
        if (parts.size != 3) return false
        val tuningValid = GuitarTuning.entries.any { it.name == parts[0] }
        val modeValid = MasteryMode.entries.any { it.name == parts[2] }
        val rangeParts = parts[1].split('-')
        if (rangeParts.size != 2) return false
        val first = rangeParts[0].toIntOrNull() ?: return false
        val last = rangeParts[1].toIntOrNull() ?: return false
        return tuningValid && modeValid && first in 0..15 && last in first..15
    }

    fun applyReview(
        previous: SpacedRepetitionCard?,
        scopeKey: String,
        midi: Int,
        hit: Boolean,
        nowMs: Long,
    ): SpacedRepetitionCard {
        val base = previous ?: SpacedRepetitionCard(scopeKey = scopeKey, midi = midi)
        val safeAttempts = base.attempts.coerceAtLeast(0).toLong()
        val safeCorrect = base.correct.coerceIn(0, base.attempts.coerceAtLeast(0)).toLong()
        val safeStreak = base.streak.coerceAtLeast(0).toLong()
        val safeInterval = base.intervalDays.coerceIn(0, MAX_INTERVAL_DAYS)
        val safeEase = if (base.easeFactor.isFinite()) base.easeFactor.coerceIn(MIN_EASE, MAX_EASE) else 2.5f
        val attempts = (safeAttempts + 1L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        return if (hit) {
            val nextStreak = (safeStreak + 1L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            val nextCorrect = (safeCorrect + 1L).coerceAtMost(attempts.toLong()).toInt()
            val nextEase = (safeEase + 0.05f).coerceIn(MIN_EASE, MAX_EASE)
            val nextInterval = when (nextStreak) {
                1 -> 1
                2 -> 3
                else -> (maxOf(3, safeInterval).toDouble() * nextEase.toDouble())
                    .roundToInt()
                    .coerceIn(1, MAX_INTERVAL_DAYS)
            }
            base.copy(
                attempts = attempts,
                correct = nextCorrect,
                streak = nextStreak,
                intervalDays = nextInterval,
                easeFactor = nextEase,
                lastReviewedEpochMs = nowMs,
                nextReviewDueEpochMs = nowMs + nextInterval.toLong() * DAY_MS,
            )
        } else {
            val nextEase = (safeEase - 0.2f).coerceIn(MIN_EASE, MAX_EASE)
            base.copy(
                attempts = attempts,
                correct = safeCorrect.toInt(),
                streak = 0,
                intervalDays = 0,
                easeFactor = nextEase,
                lastReviewedEpochMs = nowMs,
                nextReviewDueEpochMs = nowMs,
            )
        }
    }

    /** Higher weight prioritizes unseen, overdue, and frequently missed pitches (overflow-safe, strictly bounded 1..18). */
    fun selectionWeight(card: SpacedRepetitionCard?, nowMs: Long): Int {
        if (card == null || card.attempts <= 0) return 6
        val safeMisses = (card.attempts.toLong() - card.correct.coerceAtLeast(0).toLong()).coerceAtLeast(0L)
        if (card.nextReviewDueEpochMs <= nowMs) {
            return (10L + safeMisses.coerceAtMost(4L) * 2L).coerceIn(1L, 18L).toInt()
        }
        return if (safeMisses > 0L) 2 else 1
    }

    fun dueCount(cards: Map<Int, SpacedRepetitionCard>, poolMidis: Collection<Int>, nowMs: Long): Int =
        poolMidis.distinct().count { midi ->
            val card = cards[midi]
            card == null || card.isDue(nowMs)
        }
}
