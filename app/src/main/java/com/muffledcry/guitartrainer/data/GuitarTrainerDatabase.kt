package com.muffledcry.guitartrainer.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean,
    val bestScorePercent: Int,
    val updatedAtEpochMs: Long,
)

@Serializable
@Entity(tableName = "practice_log")
data class PracticeLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,
    val summary: String,
    val scorePercent: Int,
    val timestampEpochMs: Long,
)

@Serializable
@Entity(
    tableName = "spaced_repetition",
    primaryKeys = ["scopeKey", "midi"],
)
data class SpacedRepetitionEntity(
    val scopeKey: String,
    val midi: Int,
    val attempts: Int,
    val correct: Int,
    val streak: Int,
    val intervalDays: Int,
    val easeFactor: Float,
    val lastReviewedEpochMs: Long,
    val nextReviewDueEpochMs: Long,
)

@Serializable
@Entity(tableName = "today_session")
data class TodaySessionEntity(
    @PrimaryKey val id: String = "current",
    val sessionId: String,
    val status: String,
    val goal: String,
    val totalMinutes: Int,
    val selectedStarterTaskId: String,
    val stepsJson: String,
    val deliberateSessionJson: String,
    val elapsedSeconds: Int,
    val reflectionNote: String,
    val updatedAtEpochMs: Long,
)

@Serializable
@Entity(tableName = "personal_song_card")
data class PersonalSongCardEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val sectionName: String,
    val chordNotes: String,
    val targetBpm: Int,
    val personalNotes: String,
    val updatedAtEpochMs: Long,
)

@Serializable
data class ProgressSnapshot(
    val schemaVersion: Int = 2,
    val lessons: List<LessonProgressEntity>,
    val logs: List<PracticeLogEntity>,
    val spacedRepetition: List<SpacedRepetitionEntity> = emptyList(),
)

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeAll(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress")
    suspend fun getAll(): List<LessonProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: LessonProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<LessonProgressEntity>)
}

@Dao
interface PracticeLogDao {
    @Query("SELECT * FROM practice_log ORDER BY timestampEpochMs DESC LIMIT 50")
    fun observeRecent(): Flow<List<PracticeLogEntity>>

    @Query("SELECT * FROM practice_log ORDER BY timestampEpochMs DESC LIMIT 50")
    suspend fun getRecent(): List<PracticeLogEntity>

    @Query("SELECT * FROM practice_log ORDER BY timestampEpochMs DESC")
    suspend fun getAll(): List<PracticeLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: PracticeLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<PracticeLogEntity>)
}

@Dao
interface SpacedRepetitionDao {
    @Query("SELECT * FROM spaced_repetition")
    fun observeAll(): Flow<List<SpacedRepetitionEntity>>

    @Query("SELECT * FROM spaced_repetition")
    suspend fun getAll(): List<SpacedRepetitionEntity>

    @Query("SELECT * FROM spaced_repetition WHERE scopeKey = :scopeKey")
    suspend fun getForScope(scopeKey: String): List<SpacedRepetitionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: SpacedRepetitionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(cards: List<SpacedRepetitionEntity>)
}

@Dao
interface TodaySessionDao {
    @Query("SELECT * FROM today_session WHERE id = 'current' LIMIT 1")
    fun observeCurrent(): Flow<TodaySessionEntity?>

    @Query("SELECT * FROM today_session WHERE id = 'current' LIMIT 1")
    suspend fun getCurrent(): TodaySessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: TodaySessionEntity)

    @Query("DELETE FROM today_session WHERE id = 'current'")
    suspend fun clearCurrent()
}

@Dao
interface PersonalSongCardDao {
    @Query("SELECT * FROM personal_song_card ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<PersonalSongCardEntity>>

    @Query("SELECT * FROM personal_song_card ORDER BY updatedAtEpochMs DESC")
    suspend fun getAll(): List<PersonalSongCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: PersonalSongCardEntity)

    @Query("DELETE FROM personal_song_card WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Database(
    entities = [
        LessonProgressEntity::class,
        PracticeLogEntity::class,
        SpacedRepetitionEntity::class,
        TodaySessionEntity::class,
        PersonalSongCardEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class GuitarTrainerDatabase : RoomDatabase() {
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun practiceLogDao(): PracticeLogDao
    abstract fun spacedRepetitionDao(): SpacedRepetitionDao
    abstract fun todaySessionDao(): TodaySessionDao
    abstract fun personalSongCardDao(): PersonalSongCardDao

    companion object {
        /** Non-destructive v1 -> v2 migration adding persistent spaced repetition table. */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `spaced_repetition` (
                        `scopeKey` TEXT NOT NULL,
                        `midi` INTEGER NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `correct` INTEGER NOT NULL,
                        `streak` INTEGER NOT NULL,
                        `intervalDays` INTEGER NOT NULL,
                        `easeFactor` REAL NOT NULL,
                        `lastReviewedEpochMs` INTEGER NOT NULL,
                        `nextReviewDueEpochMs` INTEGER NOT NULL,
                        PRIMARY KEY(`scopeKey`, `midi`)
                    )
                    """.trimIndent()
                )
            }
        }

        /** Non-destructive v2 -> v3 migration adding durable Today sessions and private personal song cards. */
        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `today_session` (
                        `id` TEXT NOT NULL,
                        `sessionId` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `goal` TEXT NOT NULL,
                        `totalMinutes` INTEGER NOT NULL,
                        `selectedStarterTaskId` TEXT NOT NULL,
                        `stepsJson` TEXT NOT NULL,
                        `deliberateSessionJson` TEXT NOT NULL,
                        `elapsedSeconds` INTEGER NOT NULL,
                        `reflectionNote` TEXT NOT NULL,
                        `updatedAtEpochMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_song_card` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `artist` TEXT NOT NULL,
                        `sectionName` TEXT NOT NULL,
                        `chordNotes` TEXT NOT NULL,
                        `targetBpm` INTEGER NOT NULL,
                        `personalNotes` TEXT NOT NULL,
                        `updatedAtEpochMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var instance: GuitarTrainerDatabase? = null

        fun getInstance(context: Context): GuitarTrainerDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GuitarTrainerDatabase::class.java,
                    "guitar_trainer.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
