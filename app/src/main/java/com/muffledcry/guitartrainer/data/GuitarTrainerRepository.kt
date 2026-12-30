package com.muffledcry.guitartrainer.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

interface GuitarTrainerRepository {
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>
    fun observePracticeLogs(): Flow<List<PracticeLogEntity>>
    suspend fun recordLessonCompletion(lessonId: String, scorePercent: Int, nowMs: Long = System.currentTimeMillis())
    suspend fun recordPracticeLog(mode: String, summary: String, scorePercent: Int, nowMs: Long = System.currentTimeMillis())
    suspend fun exportSnapshotJson(): String
    suspend fun importSnapshotJson(json: String): Int
}

class RoomGuitarTrainerRepository(
    private val lessonDao: LessonProgressDao,
    private val practiceDao: PracticeLogDao,
) : GuitarTrainerRepository {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    override fun observeLessonProgress(): Flow<List<LessonProgressEntity>> = lessonDao.observeAll()

    override fun observePracticeLogs(): Flow<List<PracticeLogEntity>> = practiceDao.observeRecent()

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

    override suspend fun exportSnapshotJson(): String {
        val snapshot = ProgressSnapshot(
            lessons = lessonDao.getAll(),
            logs = practiceDao.getRecent(),
        )
        return json.encodeToString(snapshot)
    }

    override suspend fun importSnapshotJson(json: String): Int {
        val snapshot = this.json.decodeFromString<ProgressSnapshot>(json)
        lessonDao.upsertAll(snapshot.lessons)
        if (snapshot.logs.isNotEmpty()) {
            practiceDao.insertAll(snapshot.logs.map { it.copy(id = 0) })
        }
        return snapshot.lessons.size
    }
}

/** Lightweight in-memory repository for JVM unit tests. */
class InMemoryGuitarTrainerRepository : GuitarTrainerRepository {
    private val lessonsFlow = MutableStateFlow<List<LessonProgressEntity>>(emptyList())
    private val logsFlow = MutableStateFlow<List<PracticeLogEntity>>(emptyList())
    private val json = Json { ignoreUnknownKeys = true }

    override fun observeLessonProgress(): Flow<List<LessonProgressEntity>> = lessonsFlow.asStateFlow()
    override fun observePracticeLogs(): Flow<List<PracticeLogEntity>> = logsFlow.asStateFlow()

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

    override suspend fun exportSnapshotJson(): String {
        return json.encodeToString(ProgressSnapshot(lessons = lessonsFlow.value, logs = logsFlow.value))
    }

    override suspend fun importSnapshotJson(json: String): Int {
        val snapshot = this.json.decodeFromString<ProgressSnapshot>(json)
        lessonsFlow.value = snapshot.lessons
        logsFlow.value = snapshot.logs
        return snapshot.lessons.size
    }
}
