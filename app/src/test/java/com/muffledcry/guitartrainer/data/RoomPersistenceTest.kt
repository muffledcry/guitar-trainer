package com.muffledcry.guitartrainer.data

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class RoomPersistenceTest {

    private lateinit var db: GuitarTrainerDatabase
    private lateinit var repository: RoomGuitarTrainerRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, GuitarTrainerDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomGuitarTrainerRepository(db.lessonProgressDao(), db.practiceLogDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun roomRepository_persistsLessonProgressLogsAndSnapshot() = runTest {
        repository.recordLessonCompletion("lesson_01_open_strings", 100, nowMs = 1000L)
        repository.recordLessonCompletion("lesson_01_open_strings", 50, nowMs = 2000L)
        repository.recordPracticeLog("Drill", "C Major sight reading", 80, nowMs = 3000L)

        val progress = repository.observeLessonProgress().first()
        assertEquals(1, progress.size)
        // Best score should be preserved (100 > 50)
        assertEquals(100, progress.first().bestScorePercent)

        val logs = repository.observePracticeLogs().first()
        assertEquals(1, logs.size)
        assertEquals(80, logs.first().scorePercent)

        val snapshot = repository.exportSnapshotJson()
        assertTrue(snapshot.contains("lesson_01_open_strings"))
        val count = repository.importSnapshotJson(snapshot)
        assertEquals(1, count)
    }
}
