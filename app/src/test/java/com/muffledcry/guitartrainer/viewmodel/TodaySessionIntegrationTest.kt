package com.muffledcry.guitartrainer.viewmodel

import com.muffledcry.guitartrainer.audio.NoOpGuitarAudioPlayer
import com.muffledcry.guitartrainer.data.InMemoryGuitarTrainerRepository
import com.muffledcry.guitartrainer.data.TodaySessionEntity
import com.muffledcry.guitartrainer.domain.LearnerGoal
import com.muffledcry.guitartrainer.domain.LearningCycleStage
import com.muffledcry.guitartrainer.domain.RhythmClock
import com.muffledcry.guitartrainer.domain.SessionStatus
import com.muffledcry.guitartrainer.domain.StarterPlaybackMix
import com.muffledcry.guitartrainer.domain.StarterTaskMode
import com.muffledcry.guitartrainer.domain.TodayPracticePlanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class TodaySessionIntegrationTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun taskReplacement_neverTransfersCompletedStatusToDifferentExercise() = runTest {
        val repo = InMemoryGuitarTrainerRepository()
        val vm = GuitarTrainerViewModel(repo, NoOpGuitarAudioPlayer(), Random(1))
        runCurrent()

        val originalPlayStep = vm.uiState.value.todayPlanSteps.first { it.taskKey.startsWith("play:") }
        val originalTaskKey = originalPlayStep.taskKey
        assertEquals("play:${vm.uiState.value.todayRecommendation.taskId}", originalTaskKey)
        vm.toggleTodayStepCompleted(originalPlayStep.id)
        val completedRecord = vm.uiState.value.todayPlanSteps.first { it.id == originalPlayStep.id }
        assertTrue(completedRecord.completed)
        assertNotNull(completedRecord.completedAtEpochMs)

        // Switching to a materially different starter task MUST keep the old completed step immutable
        // and add the new task as a fresh unstarted step.
        vm.selectStarterPlayTask("starter_03_em_am_switch")
        val steps = vm.uiState.value.todayPlanSteps
        val keptOld = steps.first { it.taskKey == originalTaskKey }
        val newPlay = steps.first { it.taskKey == "play:starter_03_em_am_switch" }
        assertTrue(keptOld.completed)
        assertEquals(completedRecord.title, keptOld.title)
        assertEquals(completedRecord.minutes, keptOld.minutes)
        assertFalse("Replacement exercise must start uncompleted", newPlay.completed)
        assertNull(newPlay.completedAtEpochMs)
    }

    @Test
    fun sessionTiming_lifecycleTransitions_idempotentCompletion_andEvidenceSeparation() = runTest {
        var fakeNowNanos = 10_000_000_000L
        val repo = InMemoryGuitarTrainerRepository()
        val vm = GuitarTrainerViewModel(
            repository = repo,
            audioPlayer = NoOpGuitarAudioPlayer(),
            random = Random(2),
            rhythmClock = RhythmClock { fakeNowNanos },
        )
        runCurrent()

        // Start session and advance clock 12s while active (without playing audio).
        vm.startTodaySession()
        assertEquals(SessionStatus.ACTIVE, vm.uiState.value.todaySessionStatus)
        fakeNowNanos += 12_000_000_000L
        advanceTimeBy(5_000L)
        runCurrent()
        assertEquals(12, vm.uiState.value.todayElapsedSeconds)

        // Pause; 60s passing while paused MUST NOT count toward elapsed session time.
        vm.pauseTodaySession()
        assertEquals(SessionStatus.PAUSED, vm.uiState.value.todaySessionStatus)
        fakeNowNanos += 60_000_000_000L
        advanceTimeBy(10_000L)
        runCurrent()
        assertEquals(12, vm.uiState.value.todayElapsedSeconds)

        // Complete twice -> idempotent, exactly 1 log entry with scorePercent == 0 (no fake musical accuracy).
        vm.completeTodaySession()
        vm.completeTodaySession()
        runCurrent()
        assertEquals(SessionStatus.COMPLETED, vm.uiState.value.todaySessionStatus)
        val logs = repo.observePracticeLogs().first()
        assertEquals(1, logs.count { it.mode == "Today Session" })
        assertEquals(
            com.muffledcry.guitartrainer.data.ProgressSnapshotMerger.UNGRADED_SCORE_SENTINEL,
            logs.first { it.mode == "Today Session" }.scorePercent,
        )

        // Cannot reopen a completed session.
        vm.startTodaySession()
        assertEquals(SessionStatus.COMPLETED, vm.uiState.value.todaySessionStatus)

        // Today Session completion log MUST NOT contaminate recentPracticeAccuracy!
        assertNull(vm.uiState.value.recentPracticeAccuracy)

        // Real assessed log DOES feed recentPracticeAccuracy and changes recommendation.
        repo.recordPracticeLog("Fretboard Mastery", "Standard 0-5", scorePercent = 55, nowMs = 9999L)
        runCurrent()
        assertEquals(55, vm.uiState.value.recentPracticeAccuracy)
        assertEquals("starter_02_em_downbeats", vm.uiState.value.todayRecommendation.taskId)
    }

    @Test
    fun persistence_restoresFullStarterConfigWithoutAutoPlayAndHandlesMalformedState() = runTest {
        val repo = InMemoryGuitarTrainerRepository()
        val vm1 = GuitarTrainerViewModel(repo, NoOpGuitarAudioPlayer(), Random(3))
        runCurrent()

        vm1.selectTodayGoal(LearnerGoal.FINGERSTYLE_SOLO)
        vm1.selectStarterPlayTask("starter_05_compound_six_eight")
        vm1.updateStarterPlayBpm(84)
        vm1.selectStarterPlayMode(StarterTaskMode.PERFORMANCE)
        vm1.updateStarterMix { it.copy(backingEnabled = false, loopEnabled = false) }
        vm1.updateTodayReflection("Felt the 3+3 sway cleanly.")
        vm1.startTodaySession()
        runCurrent()
        // Stop vm1's periodic timer before creating vm2 so testScheduler does not loop indefinitely.
        vm1.pauseTodaySession()
        runCurrent()

        // Recreate fresh ViewModel against same repository (simulating process death).
        val vm2 = GuitarTrainerViewModel(repo, NoOpGuitarAudioPlayer(), Random(4))
        runCurrent()
        val restored = vm2.uiState.value
        assertEquals(SessionStatus.PAUSED, restored.todaySessionStatus)
        assertFalse("Must never auto-start audio on recovery", restored.isPlayingStarterTask)
        assertTrue(restored.todayRestoredNotice)
        assertEquals("starter_05_compound_six_eight", restored.todaySelectedStarterTaskId)
        assertEquals(84, restored.starterPlayBpm)
        assertEquals(StarterTaskMode.PERFORMANCE, restored.starterPlayMode)
        assertFalse(restored.starterMix.backingEnabled)
        assertFalse(restored.starterMix.loopEnabled)
        assertEquals("Felt the 3+3 sway cleanly.", restored.todayReflectionNote)

        // Discard clears persisted session cleanly.
        vm2.discardTodaySession()
        runCurrent()
        assertNull(repo.observeTodaySession().first())
        assertEquals(SessionStatus.PROPOSED, vm2.uiState.value.todaySessionStatus)

        // Malformed persisted payload surfaces an error instead of crashing.
        val badRepo = InMemoryGuitarTrainerRepository()
        badRepo.saveTodaySession(
            TodaySessionEntity(
                sessionId = "corrupt",
                status = "ACTIVE",
                goal = "SONGS_AND_STRUM",
                totalMinutes = 15,
                selectedStarterTaskId = "starter_01_open_pulse",
                stepsJson = "{not-valid-json",
                deliberateSessionJson = "{broken",
                elapsedSeconds = 0,
                reflectionNote = "",
                updatedAtEpochMs = 1L,
            )
        )
        val vm3 = GuitarTrainerViewModel(badRepo, NoOpGuitarAudioPlayer(), Random(5))
        runCurrent()
        assertNotNull(vm3.uiState.value.todayPersistenceError)
    }

    @Test
    fun playableStarterTask_schedulesCountInEventsRespectsMixAndStopsCleanly() = runTest {
        var fakeNowNanos = 1_000_000_000L
        val recorder = NoOpGuitarAudioPlayer()
        val vm = GuitarTrainerViewModel(
            repository = InMemoryGuitarTrainerRepository(),
            audioPlayer = recorder,
            random = Random(6),
            rhythmClock = RhythmClock { fakeNowNanos },
        )
        runCurrent()

        vm.selectStarterPlayTask("starter_01_open_pulse") // 4/4, 4-beat count-in, 64 BPM
        vm.updateStarterMix { StarterPlaybackMix(backingEnabled = true, guideEnabled = true, clickEnabled = true, loopEnabled = false) }
        vm.toggleStarterTaskPlayback()
        runCurrent()

        assertTrue(vm.uiState.value.isPlayingStarterTask)
        // First count-in click fired immediately with accent = true
        assertTrue(recorder.playedClicks.isNotEmpty())
        assertEquals(true to true, recorder.playedClicks.first())

        // Advance past 4-beat count-in at 64 BPM (~937 ms/beat -> 4 beats ~3750 ms)
        repeat(5) {
            fakeNowNanos += 940_000_000L
            advanceTimeBy(940L)
            runCurrent()
        }
        assertEquals(0, vm.uiState.value.starterCountInRemaining)
        assertTrue("Expected timed backing/guide pitches to fire", recorder.playedTimedPitches.isNotEmpty())

        val clicksBeforeStop = recorder.playedClicks.size
        vm.stopPlayback()
        vm.pauseTodaySession()
        assertFalse(vm.uiState.value.isPlayingStarterTask)
        fakeNowNanos += 3_000_000_000L
        advanceTimeBy(3_000L)
        runCurrent()
        assertEquals("No audio events after stop", clicksBeforeStop, recorder.playedClicks.size)
    }

    @Test
    fun recommendationAlignment_syncsUnmodifiedProposedButPreservesExplicitOverride() = runTest {
        val repo = InMemoryGuitarTrainerRepository()
        val vm = GuitarTrainerViewModel(repo, NoOpGuitarAudioPlayer(), Random(7))
        runCurrent()

        // Async evidence arrives: 1 completed lesson + 75% assessed -> recommends Em Downbeat Groove.
        repo.recordLessonCompletion("lesson_01_open_strings", 75, nowMs = 1000L)
        repo.recordPracticeLog("Lesson", "Lesson 1", scorePercent = 75, nowMs = 1000L)
        runCurrent()
        assertEquals("starter_02_em_downbeats", vm.uiState.value.todayRecommendation.taskId)
        assertEquals("starter_02_em_downbeats", vm.uiState.value.todaySelectedStarterTaskId)

        // Explicit user override must NOT be overwritten when new evidence arrives.
        vm.selectStarterPlayTask("starter_04_call_response")
        assertTrue(vm.uiState.value.userSelectedStarterTask)
        repo.recordPracticeLog("Fretboard Mastery", "Standard 0-5", scorePercent = 50, nowMs = 2000L)
        runCurrent()
        assertEquals("starter_04_call_response", vm.uiState.value.todaySelectedStarterTaskId)

        // applyRecommendedTask aligns back cleanly.
        vm.applyRecommendedTask()
        assertFalse(vm.uiState.value.userSelectedStarterTask)
        assertEquals(vm.uiState.value.todayRecommendation.taskId, vm.uiState.value.todaySelectedStarterTaskId)
    }

    @Test
    fun persistenceMutex_preventsStaleSaveFromResurrectingDiscardedSession() = runTest {
        val delegate = InMemoryGuitarTrainerRepository()
        val firstSaveStarted = kotlinx.coroutines.CompletableDeferred<Unit>()
        val releaseFirstSave = kotlinx.coroutines.CompletableDeferred<Unit>()
        var saveCalls = 0
        val delayedRepo = object : com.muffledcry.guitartrainer.data.GuitarTrainerRepository by delegate {
            override suspend fun saveTodaySession(session: TodaySessionEntity) {
                saveCalls++
                if (saveCalls == 1) {
                    firstSaveStarted.complete(Unit)
                    releaseFirstSave.await()
                }
                delegate.saveTodaySession(session)
            }
        }

        val vm = GuitarTrainerViewModel(delayedRepo, NoOpGuitarAudioPlayer(), Random(8))
        runCurrent()

        vm.updateTodayReflection("Old note before discard")
        runCurrent()
        firstSaveStarted.await() // First save is suspended inside mutex
        vm.discardTodaySession()   // Queued behind mutex with newer generation
        releaseFirstSave.complete(Unit)
        runCurrent()

        // After mutex drains, discard wins — old session is NOT resurrected!
        assertNull(delegate.observeTodaySession().first())
        assertEquals("", vm.uiState.value.todayReflectionNote)
    }

    @Test
    fun onHostStop_pausesSessionAndExcludesBackgroundTime() = runTest {
        var fakeNowNanos = 10_000_000_000L
        val repo = InMemoryGuitarTrainerRepository()
        val vm = GuitarTrainerViewModel(
            repository = repo,
            audioPlayer = NoOpGuitarAudioPlayer(),
            random = Random(9),
            rhythmClock = RhythmClock { fakeNowNanos },
        )
        runCurrent()

        vm.startTodaySession()
        runCurrent()
        assertEquals(SessionStatus.ACTIVE, vm.uiState.value.todaySessionStatus)

        // Active for 12s
        fakeNowNanos += 12_000_000_000L
        vm.onHostStop()
        runCurrent()
        assertEquals(SessionStatus.PAUSED, vm.uiState.value.todaySessionStatus)
        assertEquals(12, vm.uiState.value.todayElapsedSeconds)

        // Backgrounded for 120s — must NOT count as practice time
        fakeNowNanos += 120_000_000_000L
        advanceTimeBy(120_000L)
        runCurrent()
        assertEquals(SessionStatus.PAUSED, vm.uiState.value.todaySessionStatus)
        assertEquals(12, vm.uiState.value.todayElapsedSeconds)

        // Explicit resume adds only subsequent active time
        vm.startTodaySession()
        runCurrent()
        fakeNowNanos += 8_000_000_000L
        vm.pauseTodaySession()
        runCurrent()
        assertEquals(20, vm.uiState.value.todayElapsedSeconds)
    }

    @Test
    fun completeTodaySession_notSuppressedByImmediateDiscardAndFlushesExactlyOnce() = runTest {
        val delegate = InMemoryGuitarTrainerRepository()
        val completionStarted = kotlinx.coroutines.CompletableDeferred<Unit>()
        val releaseCompletion = kotlinx.coroutines.CompletableDeferred<Unit>()
        val trackingRepo = object : com.muffledcry.guitartrainer.data.GuitarTrainerRepository by delegate {
            override suspend fun completeTodaySessionAtomically(
                session: TodaySessionEntity,
                log: com.muffledcry.guitartrainer.data.PracticeLogEntity,
            ) {
                completionStarted.complete(Unit)
                releaseCompletion.await()
                delegate.completeTodaySessionAtomically(session, log)
            }
        }

        val vm = GuitarTrainerViewModel(trackingRepo, NoOpGuitarAudioPlayer(), Random(10))
        runCurrent()
        vm.startTodaySession()
        runCurrent()

        vm.completeTodaySession()
        runCurrent()
        completionStarted.await()
        // Immediately discard to a new plan while completion transaction is in flight.
        vm.discardTodaySession()
        releaseCompletion.complete(Unit)
        runCurrent()

        val logs = delegate.observePracticeLogs().first()
        assertEquals(1, logs.size)
        assertEquals("Today Session", logs.single().mode)
        assertEquals(com.muffledcry.guitartrainer.data.ProgressSnapshotMerger.UNGRADED_SCORE_SENTINEL, logs.single().scorePercent)
        // New session slot was cleared cleanly after completion flushed.
        assertNull(delegate.observeTodaySession().first())
    }

    @Test
    fun completeTodaySession_failureRetainsRetryPathAndDoesNotClaimSaved() = runTest {
        val delegate = InMemoryGuitarTrainerRepository()
        var failNext = true
        val flakyRepo = object : com.muffledcry.guitartrainer.data.GuitarTrainerRepository by delegate {
            override suspend fun completeTodaySessionAtomically(
                session: TodaySessionEntity,
                log: com.muffledcry.guitartrainer.data.PracticeLogEntity,
            ) {
                if (failNext) throw IllegalStateException("disk full")
                delegate.completeTodaySessionAtomically(session, log)
            }
        }

        val vm = GuitarTrainerViewModel(flakyRepo, NoOpGuitarAudioPlayer(), Random(11))
        runCurrent()
        vm.startTodaySession()
        runCurrent()

        vm.completeTodaySession()
        runCurrent()
        assertTrue(vm.uiState.value.hasPendingCompletionSave)
        assertNotNull(vm.uiState.value.todayPersistenceError)
        assertTrue(vm.uiState.value.statusMessage?.contains("not yet saved") == true)
        assertEquals(0, delegate.observePracticeLogs().first().size)

        // Storage recovers -> retry commits completion exactly once.
        failNext = false
        vm.retryPendingCompletion()
        runCurrent()
        assertFalse(vm.uiState.value.hasPendingCompletionSave)
        assertNull(vm.uiState.value.todayPersistenceError)
        assertTrue(vm.uiState.value.statusMessage?.contains("Saved.") == true)
        assertEquals(1, delegate.observePracticeLogs().first().size)
    }

    @Test
    fun failedCompletion_blocksNewPlanStartAndFinishUntilRetrySucceeds() = runTest {
        val delegate = InMemoryGuitarTrainerRepository()
        var failCompletion = true
        val flakyRepo = object : com.muffledcry.guitartrainer.data.GuitarTrainerRepository by delegate {
            override suspend fun completeTodaySessionAtomically(
                session: TodaySessionEntity,
                log: com.muffledcry.guitartrainer.data.PracticeLogEntity,
            ) {
                if (failCompletion) throw IllegalStateException("storage unavailable")
                delegate.completeTodaySessionAtomically(session, log)
            }
        }

        val vm = GuitarTrainerViewModel(flakyRepo, NoOpGuitarAudioPlayer(), Random(12))
        runCurrent()
        vm.startTodaySession()
        runCurrent()
        val originalId = vm.uiState.value.todaySessionId

        vm.completeTodaySession()
        runCurrent()
        assertTrue(vm.uiState.value.hasPendingCompletionSave)
        assertEquals(originalId, vm.uiState.value.todaySessionId)
        assertEquals(SessionStatus.COMPLETED, vm.uiState.value.todaySessionStatus)
        assertEquals(0, delegate.observePracticeLogs().first().size)

        // New plan while completion is unresolved MUST NOT replace the session ID or clear state.
        vm.discardTodaySession()
        runCurrent()
        assertEquals(originalId, vm.uiState.value.todaySessionId)
        assertEquals(SessionStatus.COMPLETED, vm.uiState.value.todaySessionStatus)
        assertTrue(vm.uiState.value.hasPendingCompletionSave)
        assertEquals(0, delegate.observePracticeLogs().first().size)

        // Start session and repeated Finish MUST NOT start or overwrite the unresolved completion.
        vm.startTodaySession()
        runCurrent()
        assertEquals(originalId, vm.uiState.value.todaySessionId)
        assertEquals(SessionStatus.COMPLETED, vm.uiState.value.todaySessionStatus)
        vm.completeTodaySession()
        runCurrent()
        assertEquals(0, delegate.observePracticeLogs().first().size)

        // Once storage recovers, retry commits exactly once; then New plan succeeds cleanly.
        failCompletion = false
        vm.retryPendingCompletion()
        runCurrent()
        assertFalse(vm.uiState.value.hasPendingCompletionSave)
        assertNull(vm.uiState.value.todayPersistenceError)
        assertEquals(1, delegate.observePracticeLogs().first().size)
        assertTrue(delegate.observePracticeLogs().first().single().summary.contains("[$originalId]"))

        // Repeated Finish remains strictly idempotent.
        vm.completeTodaySession()
        runCurrent()
        assertEquals(1, delegate.observePracticeLogs().first().size)

        // New plan now clears current slot while preserving the committed history log.
        vm.discardTodaySession()
        runCurrent()
        assertEquals(SessionStatus.PROPOSED, vm.uiState.value.todaySessionStatus)
        assertNull(delegate.observeTodaySession().first())
        assertEquals(1, delegate.observePracticeLogs().first().size)
    }

    @Test
    fun processRecreation_beforeAndAfterCommit_restoresLastDurableStateWithoutDuplicates() = runTest {
        val delegate = InMemoryGuitarTrainerRepository()
        var failCompletion = true
        val flakyRepo = object : com.muffledcry.guitartrainer.data.GuitarTrainerRepository by delegate {
            override suspend fun completeTodaySessionAtomically(
                session: TodaySessionEntity,
                log: com.muffledcry.guitartrainer.data.PracticeLogEntity,
            ) {
                if (failCompletion) throw IllegalStateException("I/O error")
                delegate.completeTodaySessionAtomically(session, log)
            }
        }

        // Process 1: start, fail completion write (last durable state remains ACTIVE/restored PAUSED).
        val vm1 = GuitarTrainerViewModel(flakyRepo, NoOpGuitarAudioPlayer(), Random(13))
        runCurrent()
        vm1.startTodaySession()
        runCurrent()
        val sessionId = vm1.uiState.value.todaySessionId
        vm1.completeTodaySession()
        runCurrent()
        assertEquals(0, delegate.observePracticeLogs().first().size)

        // Process 2 (recreated BEFORE durable commit): recovers last durable state as PAUSED.
        failCompletion = false
        val vm2 = GuitarTrainerViewModel(flakyRepo, NoOpGuitarAudioPlayer(), Random(14))
        runCurrent()
        assertEquals(sessionId, vm2.uiState.value.todaySessionId)
        assertEquals(SessionStatus.PAUSED, vm2.uiState.value.todaySessionStatus)
        assertEquals(0, delegate.observePracticeLogs().first().size)

        // Commit now succeeds durably.
        vm2.completeTodaySession()
        runCurrent()
        assertEquals(SessionStatus.COMPLETED, vm2.uiState.value.todaySessionStatus)
        assertEquals(1, delegate.observePracticeLogs().first().size)

        // Process 3 (recreated AFTER durable commit): restores COMPLETED; repeated Finish is a no-op.
        val vm3 = GuitarTrainerViewModel(flakyRepo, NoOpGuitarAudioPlayer(), Random(15))
        runCurrent()
        assertEquals(sessionId, vm3.uiState.value.todaySessionId)
        assertEquals(SessionStatus.COMPLETED, vm3.uiState.value.todaySessionStatus)
        vm3.completeTodaySession()
        runCurrent()
        assertEquals(1, delegate.observePracticeLogs().first().size)
    }

    @Test
    fun repeatedDiscardCalls_coalesceToSingleClearOperation() = runTest {
        val delegate = InMemoryGuitarTrainerRepository()
        val clearStarted = kotlinx.coroutines.CompletableDeferred<Unit>()
        val releaseClear = kotlinx.coroutines.CompletableDeferred<Unit>()
        var clearCalls = 0
        val countingRepo = object : com.muffledcry.guitartrainer.data.GuitarTrainerRepository by delegate {
            override suspend fun clearTodaySession() {
                clearCalls++
                if (clearCalls == 1) {
                    clearStarted.complete(Unit)
                    releaseClear.await()
                }
                delegate.clearTodaySession()
            }
        }

        val vm = GuitarTrainerViewModel(countingRepo, NoOpGuitarAudioPlayer(), Random(16))
        runCurrent()
        vm.startTodaySession()
        runCurrent()

        vm.discardTodaySession()
        runCurrent()
        clearStarted.await()
        // Overlapping repeated New plan taps while discard is in flight must coalesce.
        vm.discardTodaySession()
        vm.discardTodaySession()
        releaseClear.complete(Unit)
        runCurrent()

        assertEquals(1, clearCalls)
        assertEquals(SessionStatus.PROPOSED, vm.uiState.value.todaySessionStatus)
        assertNull(delegate.observeTodaySession().first())
    }

    @Test
    fun transferAndPlacement_executeLearningCycleWithoutCorruptingMasteryEvidence() = runTest {
        val repo = InMemoryGuitarTrainerRepository()
        val vm = GuitarTrainerViewModel(repo, NoOpGuitarAudioPlayer(), Random(17))
        runCurrent()
        vm.selectTodayGoal(LearnerGoal.FINGERSTYLE_SOLO)

        val placement = vm.applySkillPlacement(
            mapOf(
                "INST.TUNE" to true,
                "TECH.FRET.RH" to true,
                "TIME.PULSE" to true,
                "READ.POS1" to true,
                "HARM.CHORD.OPEN" to true,
                "TIME.COMPOUND" to true,
            )
        )
        assertEquals("TECH.FINGERSTYLE", placement.startingSkillId)
        assertEquals("starter_06_full_study", vm.uiState.value.todaySelectedStarterTaskId)
        // Placement must NOT fabricate practice logs or lesson completions.
        assertEquals(0, repo.observePracticeLogs().first().size)
        assertEquals(0, vm.uiState.value.completedLessonsCount)

        // Launching transfer selects the distinct related task in PERFORMANCE mode with hints reduced.
        val expectedTransferId = vm.uiState.value.todayRecommendation.transferTaskId
        vm.launchTransferTask()
        assertEquals(expectedTransferId, vm.uiState.value.todaySelectedStarterTaskId)
        assertEquals(LearningCycleStage.TRANSFER, vm.uiState.value.todayLearningCycleStage)
        assertEquals(StarterTaskMode.PERFORMANCE, vm.uiState.value.starterPlayMode)
        assertTrue(vm.uiState.value.starterMix.hideHints)
    }

    @Test
    fun assessedEarProbe_emitsIndependentWindowScoresAndUpdatesPlacement() = runTest {
        val repo = InMemoryGuitarTrainerRepository()
        val vm = GuitarTrainerViewModel(repo, NoOpGuitarAudioPlayer(), Random(18))
        runCurrent()

        // Window 1: 5/5 correct -> 100%
        repeat(5) {
            vm.generateNextEarQuestion()
            val q = vm.uiState.value.currentEarQuestion!!
            vm.answerEarQuestion(q.correctAnswer)
        }
        // Window 2: 1/5 correct -> independent 20% (NOT cumulative 60%!)
        repeat(5) { idx ->
            vm.generateNextEarQuestion()
            val q = vm.uiState.value.currentEarQuestion!!
            val pick = if (idx == 0) q.correctAnswer else q.options.first { it != q.correctAnswer }
            vm.answerEarQuestion(pick)
        }
        runCurrent()

        val logs = repo.observePracticeLogs().first().filter { it.mode == "Ear Training" }
        assertEquals(2, logs.size)
        assertTrue(logs.all { it.summary.startsWith("[skill:EAR.DEGREE]") })
        val scores = logs.map { it.scorePercent }.sorted()
        assertEquals(listOf(20, 100), scores)

        // Placement now incorporates assessed EAR.DEGREE weakness and does NOT mark unselected READ.POS1=false as failed.
        val placement = vm.applySkillPlacement(mapOf("INST.TUNE" to true, "READ.POS1" to false))
        assertEquals("EAR.DEGREE", placement.startingSkillId)
    }

    @Test
    fun learningCycle_enforcesCleanRepsGate_andPersistsStageAcrossRestore() = runTest {
        val repo = InMemoryGuitarTrainerRepository()
        val vm1 = GuitarTrainerViewModel(repo, NoOpGuitarAudioPlayer(), Random(19))
        runCurrent()

        // Advance DIAGNOSE -> ISOLATE -> CLEAN_REPS.
        vm1.advanceLearningCycleStage(com.muffledcry.guitartrainer.domain.CycleStepOutcome.COMPLETED_ACTION)
        vm1.advanceLearningCycleStage(com.muffledcry.guitartrainer.domain.CycleStepOutcome.COMPLETED_ACTION)
        assertEquals(LearningCycleStage.CLEAN_REPS, vm1.uiState.value.todayLearningCycleStage)

        // COMPLETED_ACTION blocked until 3 consecutive clean reps are achieved!
        vm1.advanceLearningCycleStage(com.muffledcry.guitartrainer.domain.CycleStepOutcome.COMPLETED_ACTION)
        assertEquals(LearningCycleStage.CLEAN_REPS, vm1.uiState.value.todayLearningCycleStage)

        // Select top tempo rung so 2-success rung bump doesn't reset the streak, then log 3 consecutive clean reps.
        vm1.selectTodayLadderIndex(vm1.uiState.value.todayDeliberateSession.ladderBpms.lastIndex)
        repeat(3) { vm1.recordTodayRepetitionOutcome(clean = true) }
        vm1.advanceLearningCycleStage(com.muffledcry.guitartrainer.domain.CycleStepOutcome.COMPLETED_ACTION)
        assertEquals(LearningCycleStage.REJOIN_PHRASE, vm1.uiState.value.todayLearningCycleStage)

        // Launch transfer and verify TRANSFER stage persists across process recreation.
        vm1.launchTransferTask()
        runCurrent()
        assertEquals(LearningCycleStage.TRANSFER, vm1.uiState.value.todayLearningCycleStage)

        val vm2 = GuitarTrainerViewModel(repo, NoOpGuitarAudioPlayer(), Random(20))
        runCurrent()
        assertEquals(LearningCycleStage.TRANSFER, vm2.uiState.value.todayLearningCycleStage)
    }

    @Test
    fun mixedReadingAndFretboardDrill_neverAttributesReadingHitsToFretboard() = runTest {
        val repo = InMemoryGuitarTrainerRepository()
        val vm = GuitarTrainerViewModel(repo, NoOpGuitarAudioPlayer(), Random(21))
        runCurrent()

        // Answer 4 FIND_STAFF_NOTE correctly, and 1 FIND_FRET_NOTE incorrectly LAST!
        var staffDone = 0
        while (staffDone < 4) {
            vm.generateNextDrill()
            val q = vm.uiState.value.currentDrill!!
            if (q.promptType == DrillPromptType.FIND_STAFF_NOTE) {
                vm.answerDrill(q.correctNoteName)
                staffDone++
            }
        }
        var fretMissed = false
        while (!fretMissed) {
            vm.generateNextDrill()
            val q = vm.uiState.value.currentDrill!!
            if (q.promptType == DrillPromptType.FIND_FRET_NOTE) {
                val wrong = q.options.first { it != q.correctNoteName }
                vm.answerDrill(wrong)
                fretMissed = true
            }
        }
        runCurrent()
        // Mixed 4+1 MUST NOT log 80% FRET.NAV!
        assertEquals(0, repo.observePracticeLogs().first().size)

        // Complete 4 more FIND_FRET_NOTE correctly -> FRET.NAV logs exactly 80% (4/5), READ.POS1 still 0 logs.
        var fretMore = 0
        while (fretMore < 4) {
            vm.generateNextDrill()
            val q = vm.uiState.value.currentDrill!!
            if (q.promptType == DrillPromptType.FIND_FRET_NOTE) {
                vm.answerDrill(q.correctNoteName)
                fretMore++
            }
        }
        runCurrent()
        val logs = repo.observePracticeLogs().first()
        assertEquals(1, logs.size)
        assertTrue(logs.single().summary.startsWith("[skill:FRET.NAV]"))
        assertEquals(80, logs.single().scorePercent)
    }

    @Test
    fun asymmetricSevenEightTapWindow_neverClassifiedAsCompound() = runTest {
        var fakeNowNanos = 5_000_000_000L
        val repo = InMemoryGuitarTrainerRepository()
        val vm = GuitarTrainerViewModel(
            repository = repo,
            audioPlayer = NoOpGuitarAudioPlayer(),
            random = Random(22),
            rhythmClock = RhythmClock { fakeNowNanos },
        )
        runCurrent()

        vm.selectRhythmTimeSignature(com.muffledcry.guitartrainer.domain.TimeSignature.SEVEN_EIGHT)
        vm.toggleRhythmPlayback()
        runCurrent()

        // Tap 8 on-beat pulses along the 7/8 timeline.
        val stepMs = 250L // eighth-note at 120 BPM default
        repeat(8) {
            vm.tapRhythmBeat(fakeNowNanos)
            fakeNowNanos += stepMs * 1_000_000L
            advanceTimeBy(stepMs)
            runCurrent()
        }
        vm.stopPlayback()
        runCurrent()

        val logs = repo.observePracticeLogs().first()
        assertEquals(1, logs.size)
        assertTrue(logs.single().summary.startsWith("[skill:TIME.PULSE] Asymmetric"))
    }

    @Test
    fun learningCycle_persistsOutcomesRepeatSkipDefer_andBlocksTransferDuringActiveSession() = runTest {
        val repo = InMemoryGuitarTrainerRepository()
        val vm1 = GuitarTrainerViewModel(repo, NoOpGuitarAudioPlayer(), Random(23))
        runCurrent()

        // REPEAT keeps current stage and records REPEATED.
        vm1.advanceLearningCycleStage(com.muffledcry.guitartrainer.domain.CycleStepOutcome.REPEATED)
        assertEquals(LearningCycleStage.DIAGNOSE, vm1.uiState.value.todayLearningCycleStage)
        assertEquals(
            com.muffledcry.guitartrainer.domain.CycleStepOutcome.REPEATED,
            vm1.uiState.value.todayLearningCycleOutcomes[LearningCycleStage.DIAGNOSE],
        )

        // SKIP / DEFER advance cleanly without fabricating mastery logs.
        vm1.advanceLearningCycleStage(com.muffledcry.guitartrainer.domain.CycleStepOutcome.SKIPPED)
        assertEquals(LearningCycleStage.ISOLATE, vm1.uiState.value.todayLearningCycleStage)
        vm1.advanceLearningCycleStage(com.muffledcry.guitartrainer.domain.CycleStepOutcome.DEFERRED)
        assertEquals(LearningCycleStage.CLEAN_REPS, vm1.uiState.value.todayLearningCycleStage)
        runCurrent()
        assertEquals(0, repo.observePracticeLogs().first().size)

        // Active session MUST block launchTransferTask() from overwriting selected task.
        vm1.startTodaySession()
        runCurrent()
        val activeTaskBefore = vm1.uiState.value.todaySelectedStarterTaskId
        vm1.launchTransferTask()
        assertEquals(activeTaskBefore, vm1.uiState.value.todaySelectedStarterTaskId)
        vm1.pauseTodaySession()
        runCurrent()

        // Process recreation restores stage AND outcomes map.
        val vm2 = GuitarTrainerViewModel(repo, NoOpGuitarAudioPlayer(), Random(24))
        runCurrent()
        assertEquals(LearningCycleStage.CLEAN_REPS, vm2.uiState.value.todayLearningCycleStage)
        assertEquals(
            com.muffledcry.guitartrainer.domain.CycleStepOutcome.SKIPPED,
            vm2.uiState.value.todayLearningCycleOutcomes[LearningCycleStage.DIAGNOSE],
        )
        assertEquals(
            com.muffledcry.guitartrainer.domain.CycleStepOutcome.DEFERRED,
            vm2.uiState.value.todayLearningCycleOutcomes[LearningCycleStage.ISOLATE],
        )
    }
}
