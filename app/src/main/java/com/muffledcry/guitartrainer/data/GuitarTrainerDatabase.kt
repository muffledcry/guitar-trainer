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
data class ProgressSnapshot(
    val schemaVersion: Int = 1,
    val lessons: List<LessonProgressEntity>,
    val logs: List<PracticeLogEntity>,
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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: PracticeLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<PracticeLogEntity>)
}

@Database(
    entities = [LessonProgressEntity::class, PracticeLogEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class GuitarTrainerDatabase : RoomDatabase() {
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun practiceLogDao(): PracticeLogDao

    companion object {
        @Volatile
        private var instance: GuitarTrainerDatabase? = null

        fun getInstance(context: Context): GuitarTrainerDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GuitarTrainerDatabase::class.java,
                    "guitar_trainer.db",
                ).build().also { instance = it }
            }
        }
    }
}
