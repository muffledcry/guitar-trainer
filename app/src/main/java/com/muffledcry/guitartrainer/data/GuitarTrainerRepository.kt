package com.muffledcry.guitartrainer.data

import androidx.room.withTransaction
import com.muffledcry.guitartrainer.domain.SpacedRepetitionCard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

interface GuitarTrainerRepository {
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>
    fun observePracticeLogs(): Flow<List<PracticeLogEntity>>
    fun observeSpacedRepetition(): Flow<List<SpacedRepetitionCard>> = emptyFlow()
    suspend fun recordLessonCompletion(lessonId: String, scorePercent: Int, nowMs: Long = System.currentTimeMillis())
    suspend fun recordPracticeLog(mode: String, summary: String, scorePercent: Int, nowMs: Long = System.currentTimeMillis())
    suspend fun upsertSpacedRepetitionCard(card: SpacedRepetitionCard) {}
    suspend fun exportSnapshotJson(): String
    suspend fun importSnapshotJson(json: String): Int
    suspend fun importSnapshotWithSummary(json: String): SnapshotImportSummary {
        val count = importSnapshotJson(json)
        return SnapshotImportSummary(
            lessonsAdded = count,
            lessonsUpdated = 0,
            lessonsUnchanged = 0,
            logsAdded = 0,
            logsSkippedDuplicate = 0,
            cardsMerged = 0,
            conflictsResolved = 0,
        )
    }
}

internal fun SpacedRepetitionEntity.toDomain(): SpacedRepetitionCard = SpacedRepetitionCard(
    scopeKey = scopeKey,
    midi = midi,
    attempts = attempts,
    correct = correct,
    streak = streak,
    intervalDays = intervalDays,
    easeFactor = easeFactor,
    lastReviewedEpochMs = lastReviewedEpochMs,
    nextReviewDueEpochMs = nextReviewDueEpochMs,
)

internal fun SpacedRepetitionCard.toEntity(): SpacedRepetitionEntity = SpacedRepetitionEntity(
    scopeKey = scopeKey,
    midi = midi,
    attempts = attempts,
    correct = correct,
    streak = streak,
    intervalDays = intervalDays,
    easeFactor = easeFactor,
    lastReviewedEpochMs = lastReviewedEpochMs,
    nextReviewDueEpochMs = nextReviewDueEpochMs,
)

class RoomGuitarTrainerRepository(
    private val lessonDao: LessonProgressDao,
    private val practiceDao: PracticeLogDao,
    private val spacedRepetitionDao: SpacedRepetitionDao? = null,
    private val database: GuitarTrainerDatabase? = null,
) : GuitarTrainerRepository {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    override fun observeLessonProgress(): Flow<List<LessonProgressEntity>> = lessonDao.observeAll()

    override fun observePracticeLogs(): Flow<List<PracticeLogEntity>> = practiceDao.observeRecent()

    override fun observeSpacedRepetition(): Flow<List<SpacedRepetitionCard>> =
        spacedRepetitionDao?.observeAll()?.map { list -> list.map { it.toDomain() } } ?: emptyFlow()

    override suspend fun recordLessonCompletion(lessonId: String, scorePercent: Int, nowMs: Long) {
        val existing = lessonDao.getAll().firstOrNull { it.lessonId == lessonId }
        val best = maxOf(existing?.bestScorePercent ?: 0, scorePercent)
        lessonDao.upsert(
            LessonProgressEntity(
                lessonId = lessonId,
                completed = true,
                bestScorePercent = best,
                updatedAtEpochMs = nowMs,
            )
        )
    }

    override suspend fun recordPracticeLog(mode: String, summary: String, scorePercent: Int, nowMs: Long) {
        practiceDao.insert(
            PracticeLogEntity(
                mode = mode,
                summary = summary,
                scorePercent = scorePercent,
                timestampEpochMs = nowMs,
            )
        )
    }

    override suspend fun upsertSpacedRepetitionCard(card: SpacedRepetitionCard) {
        spacedRepetitionDao?.upsert(card.toEntity())
    }

    override suspend fun exportSnapshotJson(): String {
        val snapshot = ProgressSnapshot(
            lessons = lessonDao.getAll(),
            logs = practiceDao.getRecent(),
            spacedRepetition = spacedRepetitionDao?.getAll().orEmpty(),
        )
        return json.encodeToString(snapshot)
    }

    override suspend fun importSnapshotJson(json: String): Int =
        importSnapshotWithSummary(json).totalSnapshotLessons

    override suspend fun importSnapshotWithSummary(json: String): SnapshotImportSummary {
        ProgressSnapshotMerger.validateRawJson(json)
        val snapshot = this.json.decodeFromString<ProgressSnapshot>(json)
        ProgressSnapshotMerger.validateSnapshot(snapshot)

        suspend fun applyMerge(): SnapshotImportSummary {
            val result = ProgressSnapshotMerger.merge(
                existingLessons = lessonDao.getAll(),
                existingLogs = practiceDao.getAll(),
                existingCards = spacedRepetitionDao?.getAll().orEmpty(),
                incoming = snapshot,
            )
            if (result.lessonsToUpsert.isNotEmpty()) {
                lessonDao.upsertAll(result.lessonsToUpsert)
            }
            if (result.logsToInsert.isNotEmpty()) {
                practiceDao.insertAll(result.logsToInsert)
            }
            if (result.cardsToUpsert.isNotEmpty()) {
                spacedRepetitionDao?.upsertAll(result.cardsToUpsert)
            }
            return result.summary
        }

        return if (database != null) {
            database.withTransaction { applyMerge() }
        } else {
            applyMerge()
        }
    }
}

/** Lightweight in-memory repository for JVM unit tests. */
class InMemoryGuitarTrainerRepository : GuitarTrainerRepository {
    private val lessonsFlow = MutableStateFlow<List<LessonProgressEntity>>(emptyList())
    private val logsFlow = MutableStateFlow<List<PracticeLogEntity>>(emptyList())
    private val srsFlow = MutableStateFlow<List<SpacedRepetitionCard>>(emptyList())
    private val json = Json { ignoreUnknownKeys = true }

    override fun observeLessonProgress(): Flow<List<LessonProgressEntity>> = lessonsFlow.asStateFlow()
    override fun observePracticeLogs(): Flow<List<PracticeLogEntity>> = logsFlow.asStateFlow()
    override fun observeSpacedRepetition(): Flow<List<SpacedRepetitionCard>> = srsFlow.asStateFlow()

    override suspend fun recordLessonCompletion(lessonId: String, scorePercent: Int, nowMs: Long) {
        val current = lessonsFlow.value.associateBy { it.lessonId }.toMutableMap()
        val prev = current[lessonId]
        current[lessonId] = LessonProgressEntity(
            lessonId = lessonId,
            completed = true,
            bestScorePercent = maxOf(prev?.bestScorePercent ?: 0, scorePercent),
            updatedAtEpochMs = nowMs,
        )
        lessonsFlow.value = current.values.toList()
    }

    override suspend fun recordPracticeLog(mode: String, summary: String, scorePercent: Int, nowMs: Long) {
        val nextId = (logsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        logsFlow.value = listOf(
            PracticeLogEntity(nextId, mode, summary, scorePercent, nowMs)
        ) + logsFlow.value
    }

    override suspend fun upsertSpacedRepetitionCard(card: SpacedRepetitionCard) {
        val map = srsFlow.value.associateBy { it.scopeKey to it.midi }.toMutableMap()
        map[card.scopeKey to card.midi] = card
        srsFlow.value = map.values.toList()
    }

    override suspend fun exportSnapshotJson(): String {
        return json.encodeToString(
            ProgressSnapshot(
                lessons = lessonsFlow.value,
                logs = logsFlow.value,
                spacedRepetition = srsFlow.value.map { it.toEntity() },
            )
        )
    }

    override suspend fun importSnapshotJson(json: String): Int =
        importSnapshotWithSummary(json).totalSnapshotLessons

    override suspend fun importSnapshotWithSummary(json: String): SnapshotImportSummary {
        ProgressSnapshotMerger.validateRawJson(json)
        val snapshot = this.json.decodeFromString<ProgressSnapshot>(json)
        val result = ProgressSnapshotMerger.merge(
            existingLessons = lessonsFlow.value,
            existingLogs = logsFlow.value,
            existingCards = srsFlow.value.map { it.toEntity() },
            incoming = snapshot,
        )
        if (result.lessonsToUpsert.isNotEmpty()) {
            val map = lessonsFlow.value.associateBy { it.lessonId }.toMutableMap()
            result.lessonsToUpsert.forEach { map[it.lessonId] = it }
            lessonsFlow.value = map.values.toList()
        }
        if (result.logsToInsert.isNotEmpty()) {
            var nextId = (logsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
            val inserted = result.logsToInsert.map { it.copy(id = nextId++) }
            logsFlow.value = (inserted + logsFlow.value).sortedByDescending { it.timestampEpochMs }
        }
        if (result.cardsToUpsert.isNotEmpty()) {
            val map = srsFlow.value.associateBy { it.scopeKey to it.midi }.toMutableMap()
            result.cardsToUpsert.forEach { map[it.scopeKey to it.midi] = it.toDomain() }
            srsFlow.value = map.values.toList()
        }
        return result.summary
    }
}
