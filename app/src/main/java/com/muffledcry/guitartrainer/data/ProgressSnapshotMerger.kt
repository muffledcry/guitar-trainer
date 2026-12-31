package com.muffledcry.guitartrainer.data

import com.muffledcry.guitartrainer.domain.SpacedRepetitionScheduler

data class SnapshotImportSummary(
    val lessonsAdded: Int,
    val lessonsUpdated: Int,
    val lessonsUnchanged: Int,
    val logsAdded: Int,
    val logsSkippedDuplicate: Int,
    val cardsMerged: Int,
    val conflictsResolved: Int,
    val warnings: List<String> = emptyList(),
) {
    val totalSnapshotLessons: Int get() = lessonsAdded + lessonsUpdated + lessonsUnchanged

    fun toStatusMessage(): String = buildString {
        append("Merged ")
        append(totalSnapshotLessons)
        append(" lessons (")
        append(lessonsAdded)
        append(" new, ")
        append(lessonsUpdated)
        append(" updated), ")
        append(logsAdded)
        append(" logs added")
        if (logsSkippedDuplicate > 0) {
            append(" (")
            append(logsSkippedDuplicate)
            append(" duplicate skipped)")
        }
        if (cardsMerged > 0) {
            append(", ")
            append(cardsMerged)
            append(" review cards merged")
        }
        if (conflictsResolved > 0) {
            append(" · ")
            append(conflictsResolved)
            append(" conflict(s) resolved")
        }
    }
}

data class MergedSnapshotResult(
    val lessonsToUpsert: List<LessonProgressEntity>,
    val logsToInsert: List<PracticeLogEntity>,
    val cardsToUpsert: List<SpacedRepetitionEntity>,
    val summary: SnapshotImportSummary,
)

/**
 * Validates and deterministically merges imported JSON progress snapshots with existing local data.
 */
object ProgressSnapshotMerger {
    const val MAX_SNAPSHOT_BYTES: Int = 2 * 1024 * 1024
    const val MAX_SUPPORTED_SCHEMA_VERSION: Int = 2
    const val UNGRADED_SCORE_SENTINEL: Int = -1
    private val UNGRADED_MODES = setOf("Today Session", "Free Explore")

    fun validateRawJson(json: String) {
        require(json.isNotBlank()) { "Backup file is empty." }
        require(json.toByteArray(Charsets.UTF_8).size <= MAX_SNAPSHOT_BYTES) {
            "Backup file exceeds the 2 MiB import limit."
        }
    }

    fun validateSnapshot(snapshot: ProgressSnapshot) {
        require(snapshot.schemaVersion in 1..MAX_SUPPORTED_SCHEMA_VERSION) {
            "Unsupported backup schema version: ${snapshot.schemaVersion}."
        }
        snapshot.lessons.forEach { lesson ->
            require(lesson.lessonId.isNotBlank()) { "Backup contains a lesson entry with an empty ID." }
            require(lesson.bestScorePercent in 0..100) {
                "Invalid score ${lesson.bestScorePercent}% for lesson '${lesson.lessonId}'."
            }
            require(lesson.updatedAtEpochMs >= 0L) {
                "Invalid timestamp for lesson '${lesson.lessonId}'."
            }
        }
        snapshot.logs.forEach { log ->
            require(log.mode.isNotBlank()) { "Backup contains a practice log with an empty mode." }
            val validUngraded = log.scorePercent == UNGRADED_SCORE_SENTINEL && log.mode in UNGRADED_MODES
            require(validUngraded || log.scorePercent in 0..100) {
                "Invalid practice log score ${log.scorePercent}%."
            }
            require(log.timestampEpochMs >= 0L) {
                "Invalid timestamp for practice log '${log.summary}'."
            }
        }
        snapshot.spacedRepetition.forEach { card ->
            require(SpacedRepetitionScheduler.isValidScopeKey(card.scopeKey)) {
                "Invalid review card scope key '${card.scopeKey}'."
            }
            require(card.midi in 0..127) { "Invalid MIDI pitch ${card.midi} in review card." }
            require(card.attempts in 0..SpacedRepetitionScheduler.MAX_REASONABLE_ATTEMPTS) {
                "Invalid attempt count ${card.attempts} for review card '${card.scopeKey}:${card.midi}'."
            }
            require(card.correct in 0..card.attempts) {
                "Invalid correct count ${card.correct} for review card '${card.scopeKey}:${card.midi}'."
            }
            require(card.streak in 0..card.correct && card.streak <= SpacedRepetitionScheduler.MAX_REASONABLE_STREAK) {
                "Invalid streak ${card.streak} for review card '${card.scopeKey}:${card.midi}'."
            }
            require(card.intervalDays in 0..SpacedRepetitionScheduler.MAX_INTERVAL_DAYS) {
                "Invalid interval ${card.intervalDays} days for review card '${card.scopeKey}:${card.midi}'."
            }
            require(
                card.easeFactor.isFinite() &&
                    card.easeFactor in SpacedRepetitionScheduler.MIN_EASE..SpacedRepetitionScheduler.MAX_EASE
            ) {
                "Invalid ease factor ${card.easeFactor} for review card '${card.scopeKey}:${card.midi}'."
            }
            require(card.lastReviewedEpochMs >= 0L && card.nextReviewDueEpochMs >= card.lastReviewedEpochMs) {
                "Invalid review timestamps for review card '${card.scopeKey}:${card.midi}'."
            }
            if (card.attempts == 0) {
                require(card.streak == 0 && card.intervalDays == 0) {
                    "Unreviewed card '${card.scopeKey}:${card.midi}' cannot have streak or interval."
                }
            }
        }
    }

    fun merge(
        existingLessons: List<LessonProgressEntity>,
        existingLogs: List<PracticeLogEntity>,
        existingCards: List<SpacedRepetitionEntity>,
        incoming: ProgressSnapshot,
    ): MergedSnapshotResult {
        validateSnapshot(incoming)

        var lessonsAdded = 0
        var lessonsUpdated = 0
        var lessonsUnchanged = 0
        var conflictsResolved = 0
        val warnings = mutableListOf<String>()

        val localLessons = existingLessons.associateBy { it.lessonId }
        val lessonsToUpsert = mutableListOf<LessonProgressEntity>()

        // Merge duplicate lesson entries inside the incoming file first.
        val incomingLessons = linkedMapOf<String, LessonProgressEntity>()
        for (entry in incoming.lessons) {
            val prev = incomingLessons[entry.lessonId]
            incomingLessons[entry.lessonId] = if (prev == null) entry else {
                warnings += "Merged duplicate backup entry for lesson '${entry.lessonId}'."
                conflictsResolved++
                mergeLesson(prev, entry)
            }
        }

        for ((id, candidate) in incomingLessons) {
            val local = localLessons[id]
            if (local == null) {
                lessonsToUpsert += candidate
                lessonsAdded++
            } else {
                val merged = mergeLesson(local, candidate)
                if (merged != local) {
                    lessonsToUpsert += merged
                    lessonsUpdated++
                    if (local.bestScorePercent != candidate.bestScorePercent || local.completed != candidate.completed) {
                        conflictsResolved++
                    }
                } else {
                    lessonsUnchanged++
                }
            }
        }

        // Deduplicate practice logs by canonical content + timestamp key.
        val seenLogKeys = existingLogs.mapTo(mutableSetOf()) { logKey(it) }
        val logsToInsert = mutableListOf<PracticeLogEntity>()
        var logsSkippedDuplicate = 0
        for (log in incoming.logs) {
            val key = logKey(log)
            if (seenLogKeys.add(key)) {
                logsToInsert += log.copy(id = 0)
            } else {
                logsSkippedDuplicate++
            }
        }

        // Merge spaced-repetition cards keeping newer review timestamp (ties broken by higher attempts).
        val localCards = existingCards.associateBy { it.scopeKey to it.midi }
        val incomingCards = linkedMapOf<Pair<String, Int>, SpacedRepetitionEntity>()
        for (card in incoming.spacedRepetition) {
            val key = card.scopeKey to card.midi
            val prev = incomingCards[key]
            incomingCards[key] = if (prev == null) card else {
                conflictsResolved++
                pickPreferredCard(prev, card)
            }
        }

        val cardsToUpsert = mutableListOf<SpacedRepetitionEntity>()
        var cardsMerged = 0
        for ((key, candidate) in incomingCards) {
            val local = localCards[key]
            if (local == null) {
                cardsToUpsert += candidate
                cardsMerged++
            } else {
                val chosen = pickPreferredCard(local, candidate)
                if (chosen != local) {
                    cardsToUpsert += chosen
                    cardsMerged++
                    conflictsResolved++
                }
            }
        }

        return MergedSnapshotResult(
            lessonsToUpsert = lessonsToUpsert,
            logsToInsert = logsToInsert,
            cardsToUpsert = cardsToUpsert,
            summary = SnapshotImportSummary(
                lessonsAdded = lessonsAdded,
                lessonsUpdated = lessonsUpdated,
                lessonsUnchanged = lessonsUnchanged,
                logsAdded = logsToInsert.size,
                logsSkippedDuplicate = logsSkippedDuplicate,
                cardsMerged = cardsMerged,
                conflictsResolved = conflictsResolved,
                warnings = warnings,
            ),
        )
    }

    private fun mergeLesson(a: LessonProgressEntity, b: LessonProgressEntity): LessonProgressEntity =
        LessonProgressEntity(
            lessonId = a.lessonId,
            completed = a.completed || b.completed,
            bestScorePercent = maxOf(a.bestScorePercent, b.bestScorePercent),
            updatedAtEpochMs = maxOf(a.updatedAtEpochMs, b.updatedAtEpochMs),
        )

    private fun pickPreferredCard(a: SpacedRepetitionEntity, b: SpacedRepetitionEntity): SpacedRepetitionEntity =
        when {
            b.lastReviewedEpochMs > a.lastReviewedEpochMs -> b
            b.lastReviewedEpochMs < a.lastReviewedEpochMs -> a
            b.attempts > a.attempts -> b
            b.attempts < a.attempts -> a
            b.correct > a.correct -> b
            else -> a
        }

    private fun logKey(log: PracticeLogEntity): String =
        "${log.mode.trim()}\u0000${log.summary.trim()}\u0000${log.scorePercent}\u0000${log.timestampEpochMs}"
}
