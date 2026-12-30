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

@Database(
    entities = [LessonProgressEntity::class, PracticeLogEntity::class, SpacedRepetitionEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class GuitarTrainerDatabase : RoomDatabase() {
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun practiceLogDao(): PracticeLogDao
    abstract fun spacedRepetitionDao(): SpacedRepetitionDao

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

        @Volatile
        private var instance: GuitarTrainerDatabase? = null

        fun getInstance(context: Context): GuitarTrainerDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GuitarTrainerDatabase::class.java,
                    "guitar_trainer.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
