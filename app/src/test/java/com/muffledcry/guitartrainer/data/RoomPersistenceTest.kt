package com.muffledcry.guitartrainer.data

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.muffledcry.guitartrainer.domain.SpacedRepetitionCard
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
        repository = RoomGuitarTrainerRepository(
            db.lessonProgressDao(),
            db.practiceLogDao(),
            db.spacedRepetitionDao(),
            database = db,
            todaySessionDao = db.todaySessionDao(),
            personalSongCardDao = db.personalSongCardDao(),
        )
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

    @Test
    fun roomRepository_persistsSpacedRepetitionCardsAndSnapshot() = runTest {
        val card = SpacedRepetitionCard(
            scopeKey = "STANDARD:0-5:STAFF_TO_FRET",
            midi = 45,
            attempts = 2,
            correct = 1,
            streak = 1,
            intervalDays = 1,
            easeFactor = 2.35f,
            lastReviewedEpochMs = 1_000L,
            nextReviewDueEpochMs = 87_400_000L,
        )
        repository.upsertSpacedRepetitionCard(card)

        val stored = repository.observeSpacedRepetition().first()
        assertEquals(1, stored.size)
        assertEquals(card.scopeKey, stored.first().scopeKey)
        assertEquals(45, stored.first().midi)
        assertEquals(1, stored.first().intervalDays)

        val snapshot = repository.exportSnapshotJson()
        assertTrue(snapshot.contains("STANDARD:0-5:STAFF_TO_FRET"))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val freshDb = Room.inMemoryDatabaseBuilder(context, GuitarTrainerDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val freshRepo = RoomGuitarTrainerRepository(
                freshDb.lessonProgressDao(),
                freshDb.practiceLogDao(),
                freshDb.spacedRepetitionDao(),
            )
            freshRepo.importSnapshotJson(snapshot)
            val imported = freshRepo.observeSpacedRepetition().first()
            assertEquals(1, imported.size)
            assertEquals(45, imported.first().midi)
        } finally {
            freshDb.close()
        }
    }

    @Test
    fun importSnapshot_acceptsLegacyV1SnapshotWithoutSpacedRepetition() = runTest {
        val legacyJson = """
            {"lessons":[{"lessonId":"lesson_01_open_strings","completed":true,"bestScorePercent":90,"updatedAtEpochMs":500}],"logs":[]}
        """.trimIndent()
        val count = repository.importSnapshotJson(legacyJson)
        assertEquals(1, count)
        val progress = repository.observeLessonProgress().first()
        assertEquals(90, progress.first().bestScorePercent)
        assertTrue(repository.observeSpacedRepetition().first().isEmpty())
    }

    @Test
    fun migration1To2_preservesExistingDataAndCreatesSpacedRepetitionTable() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_v1_to_v2.db"
        val dbFile = context.getDatabasePath(dbName)
        if (dbFile.exists()) dbFile.delete()
        dbFile.parentFile?.mkdirs()

        val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        try {
            rawDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `lesson_progress` (`lessonId` TEXT NOT NULL, `completed` INTEGER NOT NULL, `bestScorePercent` INTEGER NOT NULL, `updatedAtEpochMs` INTEGER NOT NULL, PRIMARY KEY(`lessonId`))"
            )
            rawDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `practice_log` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `mode` TEXT NOT NULL, `summary` TEXT NOT NULL, `scorePercent` INTEGER NOT NULL, `timestampEpochMs` INTEGER NOT NULL)"
            )
            rawDb.execSQL(
                "INSERT INTO `lesson_progress` VALUES ('lesson_01_open_strings', 1, 100, 1234)"
            )
            rawDb.execSQL(
                "INSERT INTO `practice_log` (`mode`, `summary`, `scorePercent`, `timestampEpochMs`) VALUES ('Drill', 'Preserved row', 95, 5678)"
            )
            rawDb.version = 1
        } finally {
            rawDb.close()
        }

        val migratedDb = Room.databaseBuilder(context, GuitarTrainerDatabase::class.java, dbName)
            .addMigrations(GuitarTrainerDatabase.MIGRATION_1_2, GuitarTrainerDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()
        try {
            val migratedRepo = RoomGuitarTrainerRepository(
                migratedDb.lessonProgressDao(),
                migratedDb.practiceLogDao(),
                migratedDb.spacedRepetitionDao(),
            )
            val progress = migratedRepo.observeLessonProgress().first()
            assertEquals(1, progress.size)
            assertEquals(100, progress.first().bestScorePercent)

            val logs = migratedRepo.observePracticeLogs().first()
            assertEquals(1, logs.size)
            assertEquals("Preserved row", logs.first().summary)

            migratedRepo.upsertSpacedRepetitionCard(
                SpacedRepetitionCard(
                    scopeKey = "STANDARD:0-5:NAME_TO_FRET",
                    midi = 40,
                    attempts = 1,
                    correct = 1,
                    streak = 1,
                    intervalDays = 1,
                    easeFactor = 2.55f,
                    lastReviewedEpochMs = 1_000L,
                    nextReviewDueEpochMs = 87_400_000L,
                )
            )
            val cards = migratedRepo.observeSpacedRepetition().first()
            assertEquals(1, cards.size)
            assertEquals(40, cards.first().midi)
            assertEquals(1, cards.first().intervalDays)
        } finally {
            migratedDb.close()
            dbFile.delete()
        }
    }

    @Test
    fun transactionalImport_mergesDeduplicatesAndLeavesLocalStateIntactOnError() = runTest {
        repository.recordLessonCompletion("lesson_01_open_strings", 95, nowMs = 1000L)
        repository.recordPracticeLog("Drill", "Existing log", 90, nowMs = 2000L)

        val snapshot = repository.exportSnapshotJson()
        val firstSummary = repository.importSnapshotWithSummary(snapshot)
        assertEquals(0, firstSummary.lessonsAdded)
        assertEquals(0, firstSummary.logsAdded)
        assertEquals(1, firstSummary.logsSkippedDuplicate)
        assertEquals(1, repository.observePracticeLogs().first().size)

        val invalidJson = """
            {"schemaVersion":2,"lessons":[{"lessonId":"lesson_02_new","completed":true,"bestScorePercent":101,"updatedAtEpochMs":500}],"logs":[]}
        """.trimIndent()
        var threw = false
        try {
            repository.importSnapshotWithSummary(invalidJson)
        } catch (_: IllegalArgumentException) {
            threw = true
        }
        assertTrue(threw)
        assertEquals(1, repository.observeLessonProgress().first().size)
        assertEquals(95, repository.observeLessonProgress().first().first().bestScorePercent)
    }

    @Test
    fun migration2To3_preservesExistingDataAndCreatesTodayAndSongCardTables() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_v2_to_v3.db"
        val dbFile = context.getDatabasePath(dbName)
        if (dbFile.exists()) dbFile.delete()
        dbFile.parentFile?.mkdirs()

        val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        try {
            rawDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `lesson_progress` (`lessonId` TEXT NOT NULL, `completed` INTEGER NOT NULL, `bestScorePercent` INTEGER NOT NULL, `updatedAtEpochMs` INTEGER NOT NULL, PRIMARY KEY(`lessonId`))"
            )
            rawDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `practice_log` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `mode` TEXT NOT NULL, `summary` TEXT NOT NULL, `scorePercent` INTEGER NOT NULL, `timestampEpochMs` INTEGER NOT NULL)"
            )
            rawDb.execSQL(
                "CREATE TABLE IF NOT EXISTS `spaced_repetition` (`scopeKey` TEXT NOT NULL, `midi` INTEGER NOT NULL, `attempts` INTEGER NOT NULL, `correct` INTEGER NOT NULL, `streak` INTEGER NOT NULL, `intervalDays` INTEGER NOT NULL, `easeFactor` REAL NOT NULL, `lastReviewedEpochMs` INTEGER NOT NULL, `nextReviewDueEpochMs` INTEGER NOT NULL, PRIMARY KEY(`scopeKey`, `midi`))"
            )
            rawDb.execSQL("INSERT INTO `lesson_progress` VALUES ('lesson_01_open_strings', 1, 95, 1000)")
            rawDb.execSQL("INSERT INTO `spaced_repetition` VALUES ('STANDARD:0-5:STAFF_TO_FRET', 40, 2, 1, 1, 1, 2.55, 1000, 87400000)")
            rawDb.version = 2
        } finally {
            rawDb.close()
        }

        val migratedDb = Room.databaseBuilder(context, GuitarTrainerDatabase::class.java, dbName)
            .addMigrations(GuitarTrainerDatabase.MIGRATION_1_2, GuitarTrainerDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = RoomGuitarTrainerRepository(
                migratedDb.lessonProgressDao(),
                migratedDb.practiceLogDao(),
                migratedDb.spacedRepetitionDao(),
                database = migratedDb,
                todaySessionDao = migratedDb.todaySessionDao(),
                personalSongCardDao = migratedDb.personalSongCardDao(),
            )
            assertEquals(95, repo.observeLessonProgress().first().first().bestScorePercent)
            assertEquals(40, repo.observeSpacedRepetition().first().first().midi)

            repo.saveTodaySession(
                TodaySessionEntity(
                    sessionId = "s_123",
                    status = "ACTIVE",
                    goal = "SONGS_AND_STRUM",
                    totalMinutes = 15,
                    selectedStarterTaskId = "starter_02_em_downbeats",
                    stepsJson = "[]",
                    deliberateSessionJson = """{"targetBpm":60}""",
                    elapsedSeconds = 42,
                    reflectionNote = "Em ring felt clearer",
                    updatedAtEpochMs = 5000L,
                )
            )
            val savedSession = repo.observeTodaySession().first()
            assertEquals("s_123", savedSession!!.sessionId)
            assertEquals("Em ring felt clearer", savedSession.reflectionNote)

            repo.upsertPersonalSongCard(
                com.muffledcry.guitartrainer.domain.PersonalSongCard(
                    id = "card_1",
                    title = "My Private Sketch",
                    chordNotes = "Em - G - D",
                    updatedAtEpochMs = 6000L,
                )
            )
            assertEquals("My Private Sketch", repo.observePersonalSongCards().first().first().title)
            repo.deletePersonalSongCard("card_1")
            assertTrue(repo.observePersonalSongCards().first().isEmpty())
        } finally {
            migratedDb.close()
            dbFile.delete()
        }
    }
}
