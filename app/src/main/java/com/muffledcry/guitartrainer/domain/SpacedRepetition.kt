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
    val misses: Int get() = (attempts - correct).coerceAtLeast(0)

    fun isDue(nowMs: Long): Boolean = attempts == 0 || nextReviewDueEpochMs <= nowMs
}

object SpacedRepetitionScheduler {
    const val DAY_MS: Long = 86_400_000L
    const val MIN_EASE: Float = 1.3f
    const val MAX_EASE: Float = 3.0f
    const val MAX_INTERVAL_DAYS: Int = 180

    fun scopeKey(config: MasteryConfig): String =
        "${config.tuning.name}:${config.firstFret}-${config.lastFret}:${config.mode.name}"

    fun applyReview(
        previous: SpacedRepetitionCard?,
        scopeKey: String,
        midi: Int,
        hit: Boolean,
        nowMs: Long,
    ): SpacedRepetitionCard {
        val base = previous ?: SpacedRepetitionCard(scopeKey = scopeKey, midi = midi)
        val attempts = base.attempts + 1
        return if (hit) {
            val nextStreak = base.streak + 1
            val nextEase = (base.easeFactor + 0.05f).coerceIn(MIN_EASE, MAX_EASE)
            val nextInterval = when (nextStreak) {
                1 -> 1
                2 -> 3
                else -> (maxOf(3, base.intervalDays) * nextEase).roundToInt().coerceIn(1, MAX_INTERVAL_DAYS)
            }
            base.copy(
                attempts = attempts,
                correct = base.correct + 1,
                streak = nextStreak,
                intervalDays = nextInterval,
                easeFactor = nextEase,
                lastReviewedEpochMs = nowMs,
                nextReviewDueEpochMs = nowMs + nextInterval * DAY_MS,
            )
        } else {
            val nextEase = (base.easeFactor - 0.2f).coerceIn(MIN_EASE, MAX_EASE)
            base.copy(
                attempts = attempts,
                streak = 0,
                intervalDays = 0,
                easeFactor = nextEase,
                lastReviewedEpochMs = nowMs,
                nextReviewDueEpochMs = nowMs,
            )
        }
    }

    /** Higher weight prioritizes unseen, overdue, and frequently missed pitches. */
    fun selectionWeight(card: SpacedRepetitionCard?, nowMs: Long): Int {
        if (card == null || card.attempts == 0) return 6
        if (card.nextReviewDueEpochMs <= nowMs) {
            return (10 + card.misses * 2).coerceAtMost(18)
        }
        return if (card.misses > 0) 2 else 1
    }

    fun dueCount(cards: Map<Int, SpacedRepetitionCard>, poolMidis: Collection<Int>, nowMs: Long): Int =
        poolMidis.distinct().count { midi ->
            val card = cards[midi]
            card == null || card.isDue(nowMs)
        }
}
