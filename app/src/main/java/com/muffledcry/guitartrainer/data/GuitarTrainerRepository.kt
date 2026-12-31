package com.muffledcry.guitartrainer.data

import androidx.room.withTransaction
import com.muffledcry.guitartrainer.domain.PersonalSongCard
import com.muffledcry.guitartrainer.domain.SpacedRepetitionCard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

interface GuitarTrainerRepository {
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>
    fun observePracticeLogs(): Flow<List<PracticeLogEntity>>
    fun observeSpacedRepetition(): Flow<List<SpacedRepetitionCard>> = emptyFlow()
    fun observeTodaySession(): Flow<TodaySessionEntity?> = flowOf(null)
    fun observePersonalSongCards(): Flow<List<PersonalSongCard>> = emptyFlow()
    suspend fun recordLessonCompletion(lessonId: String, scorePercent: Int, nowMs: Long = System.currentTimeMillis())
    suspend fun recordPracticeLog(mode: String, summary: String, scorePercent: Int, nowMs: Long = System.currentTimeMillis())
    suspend fun upsertSpacedRepetitionCard(card: SpacedRepetitionCard) {}
    suspend fun saveTodaySession(session: TodaySessionEntity) {}
    suspend fun clearTodaySession() {}
    /** Atomically marks a Today session COMPLETED and inserts its ungraded history log exactly once. */
    suspend fun completeTodaySessionAtomically(session: TodaySessionEntity, log: PracticeLogEntity) {
        saveTodaySession(session)
        recordPracticeLog(log.mode, log.summary, log.scorePercent, log.timestampEpochMs)
    }
    suspend fun upsertPersonalSongCard(card: PersonalSongCard) {}
    suspend fun deletePersonalSongCard(id: String) {}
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

internal fun PersonalSongCardEntity.toDomain(): PersonalSongCard = PersonalSongCard(
    id = id,
    title = title,
    artist = artist,
    sectionName = sectionName,
    chordNotes = chordNotes,
    targetBpm = targetBpm,
    personalNotes = personalNotes,
    updatedAtEpochMs = updatedAtEpochMs,
)

internal fun PersonalSongCard.toEntity(): PersonalSongCardEntity = PersonalSongCardEntity(
    id = id,
    title = title,
    artist = artist,
    sectionName = sectionName,
    chordNotes = chordNotes,
    targetBpm = targetBpm,
    personalNotes = personalNotes,
    updatedAtEpochMs = updatedAtEpochMs,
)

class RoomGuitarTrainerRepository(
    private val lessonDao: LessonProgressDao,
    private val practiceDao: PracticeLogDao,
    private val spacedRepetitionDao: SpacedRepetitionDao? = null,
    private val database: GuitarTrainerDatabase? = null,
    private val todaySessionDao: TodaySessionDao? = null,
    private val personalSongCardDao: PersonalSongCardDao? = null,
) : GuitarTrainerRepository {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    override fun observeLessonProgress(): Flow<List<LessonProgressEntity>> = lessonDao.observeAll()

    override fun observePracticeLogs(): Flow<List<PracticeLogEntity>> = practiceDao.observeRecent()

    override fun observeSpacedRepetition(): Flow<List<SpacedRepetitionCard>> =
        spacedRepetitionDao?.observeAll()?.map { list -> list.map { it.toDomain() } } ?: emptyFlow()

    override fun observeTodaySession(): Flow<TodaySessionEntity?> =
        todaySessionDao?.observeCurrent() ?: flowOf(null)

    override fun observePersonalSongCards(): Flow<List<PersonalSongCard>> =
        personalSongCardDao?.observeAll()?.map { list -> list.map { it.toDomain() } } ?: emptyFlow()

    override suspend fun saveTodaySession(session: TodaySessionEntity) {
        todaySessionDao?.upsert(session)
    }

    override suspend fun clearTodaySession() {
        todaySessionDao?.clearCurrent()
    }

    override suspend fun completeTodaySessionAtomically(session: TodaySessionEntity, log: PracticeLogEntity) {
        suspend fun apply() {
            val existingSession = todaySessionDao?.getCurrent()
            if (existingSession?.sessionId == session.sessionId && existingSession.status == "COMPLETED") {
                return
            }
            val alreadyLogged = practiceDao.getAll().any {
                it.mode == log.mode && it.summary.contains("[${session.sessionId}]")
            }
            todaySessionDao?.upsert(session)
            if (!alreadyLogged) {
                practiceDao.insert(log.copy(id = 0))
            }
        }
        if (database != null) {
            database.withTransaction { apply() }
        } else {
            apply()
        }
    }

    override suspend fun upsertPersonalSongCard(card: PersonalSongCard) {
        personalSongCardDao?.upsert(card.toEntity())
    }

    override suspend fun deletePersonalSongCard(id: String) {
        personalSongCardDao?.deleteById(id)
    }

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
    private val todaySessionFlow = MutableStateFlow<TodaySessionEntity?>(null)
    private val songCardsFlow = MutableStateFlow<List<PersonalSongCard>>(emptyList())
    private val json = Json { ignoreUnknownKeys = true }

    override fun observeLessonProgress(): Flow<List<LessonProgressEntity>> = lessonsFlow.asStateFlow()
    override fun observePracticeLogs(): Flow<List<PracticeLogEntity>> = logsFlow.asStateFlow()
    override fun observeSpacedRepetition(): Flow<List<SpacedRepetitionCard>> = srsFlow.asStateFlow()
    override fun observeTodaySession(): Flow<TodaySessionEntity?> = todaySessionFlow.asStateFlow()
    override fun observePersonalSongCards(): Flow<List<PersonalSongCard>> = songCardsFlow.asStateFlow()

    override suspend fun saveTodaySession(session: TodaySessionEntity) {
        todaySessionFlow.value = session
    }

    override suspend fun clearTodaySession() {
        todaySessionFlow.value = null
    }

    override suspend fun completeTodaySessionAtomically(session: TodaySessionEntity, log: PracticeLogEntity) {
        val existingSession = todaySessionFlow.value
        if (existingSession?.sessionId == session.sessionId && existingSession.status == "COMPLETED") {
            return
        }
        val alreadyLogged = logsFlow.value.any {
            it.mode == log.mode && it.summary.contains("[${session.sessionId}]")
        }
        todaySessionFlow.value = session
        if (!alreadyLogged) {
            recordPracticeLog(log.mode, log.summary, log.scorePercent, log.timestampEpochMs)
        }
    }

    override suspend fun upsertPersonalSongCard(card: PersonalSongCard) {
        val remaining = songCardsFlow.value.filterNot { it.id == card.id }
        songCardsFlow.value = listOf(card) + remaining
    }

    override suspend fun deletePersonalSongCard(id: String) {
        songCardsFlow.value = songCardsFlow.value.filterNot { it.id == id }
    }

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
