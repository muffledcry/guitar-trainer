package com.muffledcry.guitartrainer.viewmodel

import com.muffledcry.guitartrainer.audio.KarplusStrongSynthesizer
import com.muffledcry.guitartrainer.audio.NoOpGuitarAudioPlayer
import com.muffledcry.guitartrainer.data.InMemoryGuitarTrainerRepository
import com.muffledcry.guitartrainer.domain.ChordQuality
import com.muffledcry.guitartrainer.domain.FretPosition
import com.muffledcry.guitartrainer.domain.GuitarTuning
import com.muffledcry.guitartrainer.domain.MasteryConfig
import com.muffledcry.guitartrainer.domain.MasteryMode
import com.muffledcry.guitartrainer.domain.MasteryOutcome
import com.muffledcry.guitartrainer.domain.KeySignature
import com.muffledcry.guitartrainer.domain.LessonCatalog
import com.muffledcry.guitartrainer.domain.PositionSystem
import com.muffledcry.guitartrainer.domain.ScaleType
import com.muffledcry.guitartrainer.domain.WorkbenchMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class GuitarTrainerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: InMemoryGuitarTrainerRepository
    private lateinit var audioPlayer: NoOpGuitarAudioPlayer
    private lateinit var viewModel: GuitarTrainerViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = InMemoryGuitarTrainerRepository()
        audioPlayer = NoOpGuitarAudioPlayer()
        viewModel = GuitarTrainerViewModel(repository, audioPlayer, Random(42))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fretboardAndStaffSync_tappingFretOrStaffSelectsPitchAndPlaysAudio() = runTest {
        viewModel.onFretTapped(stringIndex = 0, fret = 5) // A2 = MIDI 45
        assertEquals(45, viewModel.uiState.value.selectedMidi)
        assertTrue(audioPlayer.playedNotes.contains(45))

        viewModel.onStaffNoteTapped(64) // E4 = MIDI 64
        assertEquals(64, viewModel.uiState.value.selectedMidi)
        assertEquals(5, viewModel.uiState.value.selectedStringIndex)
        assertEquals(0, viewModel.uiState.value.selectedFret)
    }

    @Test
    fun randomize_respectsKeyLockAndProducesValidPositions() = runTest {
        viewModel.selectKey(KeySignature.D_MAJOR)
        viewModel.toggleLockKeyOnRandomize()
        viewModel.randomize()
        assertEquals(KeySignature.D_MAJOR, viewModel.uiState.value.keySignature)
        assertTrue(viewModel.uiState.value.activeFretboardNotes.isNotEmpty())
        assertTrue(viewModel.uiState.value.activeStaffNotes.isNotEmpty())
    }

    @Test
    fun chordsAndProgressions_switchModesAndVoicings() = runTest {
        viewModel.selectDestination(AppDestination.CHORDS)
        viewModel.selectKey(KeySignature.G_MAJOR)
        viewModel.selectChordQuality(ChordQuality.MAJOR_7)
        assertTrue(viewModel.uiState.value.chordVoicings.size >= 3)
        viewModel.selectChordVoicing(1)
        assertTrue(audioPlayer.playedChords.isNotEmpty())

        viewModel.selectDestination(AppDestination.EXPLORE)
        viewModel.selectWorkbenchMode(WorkbenchMode.PROGRESSIONS)
        viewModel.selectProgression("jazz_251")
        assertEquals(3, viewModel.uiState.value.resolvedProgression.chords.size)
    }

    @Test
    fun lessonQuiz_submissionPersistsProgressAndExportsJson() = runTest {
        val firstLesson = LessonCatalog.allLessons.first()
        viewModel.selectLesson(firstLesson.id)
        firstLesson.quizQuestions.forEachIndexed { idx, q ->
            viewModel.selectQuizOption(idx, q.correctIndex)
        }
        viewModel.submitLessonQuiz()
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.completedLessonsCount)
        val json = viewModel.exportProgressJson()
        assertTrue(json.contains(firstLesson.id))

        val freshRepo = InMemoryGuitarTrainerRepository()
        val imported = freshRepo.importSnapshotJson(json)
        assertEquals(1, imported)
    }

    @Test
    fun drill_answeringUpdatesAccuracyAndStreak() = runTest {
        viewModel.selectDestination(AppDestination.DRILL)
        val drill = viewModel.uiState.value.currentDrill
        assertNotNull(drill)
        viewModel.answerDrill(drill!!.correctNoteName)
        assertEquals(1, viewModel.uiState.value.drillStreak)
        assertEquals(1, viewModel.uiState.value.drillCorrectCount)
        assertEquals(1, viewModel.uiState.value.drillTotalCount)
    }

    @Test
    fun karplusStrongSynthesizer_generatesAudiblePcmSamples() {
        val noteSamples = KarplusStrongSynthesizer.synthesizeNote(midi = 52, durationMs = 200)
        assertTrue(noteSamples.size > 2000)
        assertTrue(noteSamples.any { it != 0.toShort() })

        val strumSamples = KarplusStrongSynthesizer.synthesizeStrum(listOf(40, 47, 52, 56, 59, 64), durationMs = 250)
        assertTrue(strumSamples.size > 4000)
        assertTrue(strumSamples.any { it != 0.toShort() })
    }

    @Test
    fun scaleSelection_threeNpsFallbackWhenPentatonicSelected() {
        viewModel.selectPositionSystem(PositionSystem.THREE_NPS)
        assertEquals(PositionSystem.THREE_NPS, viewModel.uiState.value.positionSystem)
        viewModel.selectScaleType(ScaleType.MINOR_PENTATONIC)
        assertEquals(PositionSystem.CAGED, viewModel.uiState.value.positionSystem)
    }

    @Test
    fun earTraining_chordAndMelodyModesUpdateStreakAndReveal() = runTest {
        viewModel.selectDestination(AppDestination.DRILL)
        viewModel.selectDrillSubTab(DrillSubTab.EAR_TRAINING)
        viewModel.selectEarTrainingMode(com.muffledcry.guitartrainer.domain.EarTrainingMode.CHORD)
        val q = viewModel.uiState.value.currentEarQuestion!!
        viewModel.playEarPrompt()
        assertTrue(audioPlayer.playedChords.isNotEmpty())
        viewModel.answerEarQuestion(q.correctAnswer)
        assertEquals(1, viewModel.uiState.value.earStreak)
        assertTrue(viewModel.uiState.value.activeFretboardNotes.isNotEmpty())
        assertTrue(viewModel.uiState.value.activeStaffNotes.isNotEmpty())

        viewModel.selectEarTrainingMode(com.muffledcry.guitartrainer.domain.EarTrainingMode.MELODY)
        val mq = viewModel.uiState.value.currentEarQuestion!!
        viewModel.answerEarQuestion(mq.correctAnswer)
        assertEquals(2, viewModel.uiState.value.earStreak)
    }

    @Test
    fun styleOf_loadsGuitaristTuningAndScalePreset() = runTest {
        val ani = com.muffledcry.guitartrainer.domain.GuitaristStyleCatalog.allProfiles.first { it.id == "ani_difranco" }
        viewModel.loadStyleProfileIntoWorkbench(ani)
        assertEquals(com.muffledcry.guitartrainer.domain.GuitarTuning.DADGAD, viewModel.uiState.value.tuning)
        assertEquals(ScaleType.MIXOLYDIAN, viewModel.uiState.value.scaleType)

        val khn = com.muffledcry.guitartrainer.domain.GuitaristStyleCatalog.allProfiles.first { it.id == "khn_de_poitrine" }
        viewModel.loadStyleProfileIntoWorkbench(khn)
        assertEquals(ScaleType.PHRYGIAN_DOMINANT, viewModel.uiState.value.scaleType)
    }

    @Test
    fun sheetMusic_controlsTempoStepsAndImportsCustomAbc() = runTest {
        viewModel.selectDestination(AppDestination.SHEET)
        viewModel.updateSheetBpm(64)
        assertEquals(64, viewModel.uiState.value.sheetBpm)
        viewModel.stepSheetNote(1)
        assertEquals(1, viewModel.uiState.value.sheetNoteIndex)
        viewModel.toggleSheetLoop()
        assertEquals(false, viewModel.uiState.value.sheetLoopEnabled)

        val ok = viewModel.importSheetMusic("T:Custom Riff\nM:4/4\nL:1/4\nQ:110\nK:D\nD E F# G | A B c# d |", "riff.abc")
        assertTrue(ok)
        assertEquals("Custom Riff", viewModel.uiState.value.activeSheetPiece.title)
        assertEquals(110, viewModel.uiState.value.sheetBpm)
    }
    @Test
    fun masteryFreezesSettingsScoresOnceAndPersistsCompletedRoundOnly() = runTest {
        viewModel.selectDestination(AppDestination.DRILL)
        viewModel.selectDrillSubTab(DrillSubTab.MASTERY)
        val config = MasteryConfig(mode = MasteryMode.STAFF_TO_FRET, firstFret = 0, lastFret = 0,
            stringMask = 1, questionCount = 2)
        assertTrue(viewModel.startMastery(config))
        viewModel.selectTuning(GuitarTuning.OPEN_D)
        assertEquals(GuitarTuning.STANDARD, viewModel.uiState.value.masteryRound!!.config.tuning)
        assertTrue(viewModel.uiState.value.activeStaffNotes.isEmpty())
        assertTrue(viewModel.uiState.value.activeFretboardNotes.isEmpty())

        viewModel.answerMasteryPosition(FretPosition(0, 0))
        viewModel.answerMasteryPosition(FretPosition(0, 0))
        assertEquals(1, viewModel.uiState.value.masteryRound!!.answered)
        assertEquals(MasteryOutcome.CORRECT, viewModel.uiState.value.masteryRound!!.feedback!!.outcome)
        assertTrue(viewModel.uiState.value.activeStaffNotes.isNotEmpty())
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.practiceLogs.none { it.mode == "Fretboard Mastery" })

        viewModel.advanceMastery()
        viewModel.revealMastery()
        viewModel.revealMastery()
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.practiceLogs.count { it.mode == "Fretboard Mastery" })
        assertEquals(50, viewModel.uiState.value.practiceLogs.first { it.mode == "Fretboard Mastery" }.scorePercent)
        viewModel.advanceMastery()
        assertTrue(viewModel.uiState.value.masteryRound!!.finished)
        viewModel.advanceMastery()
        assertEquals(1, viewModel.uiState.value.practiceLogs.count { it.mode == "Fretboard Mastery" })
    }

    @Test
    fun legacyDrillDoesNotExposeSelectedNotesBeforeAnswer() = runTest {
        viewModel.selectDestination(AppDestination.DRILL)
        val q = viewModel.uiState.value.currentDrill!!
        org.junit.Assert.assertNull(viewModel.uiState.value.selectedMidi)
        assertTrue(viewModel.uiState.value.activeStaffNotes.isEmpty())
        assertTrue(viewModel.uiState.value.activeFretboardNotes.isEmpty())
        viewModel.hearDrillPitch()
        assertTrue(audioPlayer.playedNotes.contains(q.targetMidi))
        org.junit.Assert.assertNull(viewModel.uiState.value.selectedMidi)
        viewModel.answerDrill("invalid")
        assertEquals(0, viewModel.uiState.value.drillTotalCount)
        viewModel.answerDrill(q.correctNoteName)
        assertEquals(q.targetMidi, viewModel.uiState.value.selectedMidi)
        assertTrue(viewModel.uiState.value.activeStaffNotes.isNotEmpty())
    }

    @Test
    fun incompleteQuizAndDuplicateSubmissionDoNotCreateCompletionLogs() = runTest {
        val lesson = LessonCatalog.allLessons.first()
        viewModel.selectLesson(lesson.id)
        viewModel.submitLessonQuiz()
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.completedLessonsCount)
        assertTrue(viewModel.uiState.value.practiceLogs.isEmpty())
        lesson.quizQuestions.forEachIndexed { index, q -> viewModel.selectQuizOption(index, q.correctIndex) }
        viewModel.submitLessonQuiz()
        viewModel.submitLessonQuiz()
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.completedLessonsCount)
        assertEquals(1, viewModel.uiState.value.practiceLogs.count { it.mode == "Lesson" })
    }

    @Test
    fun sheetFretInputUsesSelectedPiecesTuningNotExploreTuning() {
        viewModel.selectTuning(GuitarTuning.OPEN_D)
        viewModel.selectDestination(AppDestination.SHEET)
        val piece = viewModel.uiState.value.activeSheetPiece
        viewModel.onFretTapped(0, 0)
        assertEquals(piece.tuning.midiAt(0, 0), viewModel.uiState.value.selectedMidi)
    }


    @Test
    fun loadingEveryLessonUsesItsOwnExplicitTuningEvenAfterAnotherTuningWasSelected() = runTest {
        val tunings = GuitarTuning.entries
        LessonCatalog.allLessons.forEach { lesson ->
            tunings.forEach { before ->
                viewModel.selectTuning(before)
                viewModel.onFretTapped(0, 1)
                viewModel.loadLessonIntoWorkbench(lesson)
                val state = viewModel.uiState.value
                assertEquals("Lesson ${lesson.id}", lesson.preset.tuning, state.tuning)
                assertEquals(null, state.selectedMidi)
                assertEquals(null, state.selectedFret)
                assertEquals(null, state.selectedStringIndex)
                assertTrue(state.activeFretboardNotes.all {
                    state.tuning.midiAt(it.stringIndex, it.fret) == it.midi
                })
                lesson.preset.fretRange?.let { range ->
                    assertEquals(range, state.activeFretWindow)
                    assertTrue(state.activeFretboardNotes.all { it.fret in range })
                }
            }
        }
    }

    @Test
    fun lessonTwoRestoresStandardAndShowsExactNaturalNotesFretsZeroThroughFour() {
        viewModel.selectTuning(GuitarTuning.DROP_D)
        val lesson = LessonCatalog.allLessons.first { it.id == "lesson_02_natural_notes" }
        viewModel.loadLessonIntoWorkbench(lesson)
        val state = viewModel.uiState.value
        val expected = GuitarTuning.STANDARD.openStringMidi.indices.flatMap { string ->
            (0..4).map { fret -> Triple(string, fret, GuitarTuning.STANDARD.midiAt(string, fret)) }
                .filter { it.third % 12 in setOf(0, 2, 4, 5, 7, 9, 11) }
        }.toSet()
        assertEquals(GuitarTuning.STANDARD, state.tuning)
        assertEquals(expected, state.activeFretboardNotes.map { Triple(it.stringIndex, it.fret, it.midi) }.toSet())
        assertEquals(expected.map { it.third }.toSet(), state.activeStaffNotes.map { it.midi }.toSet())
        viewModel.selectTuning(GuitarTuning.DADGAD)
        assertEquals(null, viewModel.uiState.value.lessonFretRange)
    }

    @Test
    fun rightHandPreferenceChangesExerciseAndTimedExercisePlaysAllSteps() = runTest {
        val saved = mutableListOf<com.muffledcry.guitartrainer.domain.RightHandStyle>()
        val vm = GuitarTrainerViewModel(repository, audioPlayer, Random(42),
            persistRightHandStyle = { saved += it })
        vm.selectDestination(AppDestination.LESSONS)
        vm.selectRightHandStyle(com.muffledcry.guitartrainer.domain.RightHandStyle.FINGERSTYLE)
        assertEquals(listOf(com.muffledcry.guitartrainer.domain.RightHandStyle.FINGERSTYLE), saved)
        assertTrue(vm.uiState.value.activeLessonExercise.steps.flatMap { it.tones }.any { it.rightHand in listOf("P","I","M","A") })
        vm.toggleLessonExercisePlayback()
        advanceUntilIdle()
        assertTrue(!vm.uiState.value.isPlayingLessonExercise)
        assertTrue(audioPlayer.playedTimedPitches.isNotEmpty())
        assertEquals(vm.uiState.value.activeLessonExercise.steps.lastIndex, vm.uiState.value.lessonExerciseStepIndex)
    }

    @Test
    fun incorrectKnowledgeCheckDoesNotMarkCompleteAndCanBeRetried() = runTest {
        val lesson = LessonCatalog.allLessons.first()
        viewModel.selectLesson(lesson.id)
        lesson.quizQuestions.forEachIndexed { index, question ->
            viewModel.selectQuizOption(index, (question.correctIndex + 1) % question.options.size)
        }
        viewModel.submitLessonQuiz()
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.completedLessonsCount)
        viewModel.resetLessonQuiz()
        assertTrue(!viewModel.uiState.value.quizSubmitted)
        lesson.quizQuestions.forEachIndexed { index, question -> viewModel.selectQuizOption(index, question.correctIndex) }
        viewModel.submitLessonQuiz()
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.completedLessonsCount)
    }

    @Test
    fun sightReadingLessonStartsWithOwnTuningAndBoundedNaturalNotes() {
        val lesson = LessonCatalog.allLessons.first { it.id == "lesson_02_natural_notes" }
        viewModel.selectTuning(GuitarTuning.HALF_STEP_DOWN)
        viewModel.startLessonDrill(lesson)
        repeat(25) {
            val q = viewModel.uiState.value.currentDrill!!
            assertTrue(q.targetFret in 0..4)
            assertTrue(q.targetMidi % 12 in setOf(0,2,4,5,7,9,11))
            assertEquals(GuitarTuning.STANDARD.midiAt(q.targetStringIndex, q.targetFret), q.targetMidi)
            viewModel.generateNextDrill()
        }
    }

    @Test
    fun sheetChordPreviewUsesEveryPitchAndExactDurationsWithoutChangingScoreOnRetune() = runTest {
        viewModel.selectDestination(AppDestination.SHEET)
        assertTrue(viewModel.importSheetMusic("X:1\nT:Synthetic Chord Study\nM:4/4\nL:1/4\nQ:1/4=120\nK:C\n[CEG]2 z C |", "study.abc"))
        val piece = viewModel.uiState.value.activeSheetPiece
        val index = piece.notes.indexOfFirst { it.isChord }
        assertTrue(index >= 0)
        viewModel.updateSheetBpm(120)
        viewModel.stepSheetNote(index)
        val event = piece.notes[index]
        val played = audioPlayer.playedTimedPitches.last()
        assertEquals(event.pitches.map { it.midi }.toSet(), played.map { it.first }.toSet())
        assertEquals(event.pitches.map { piece.attackDurationMs(index, it, 120) }.sorted(), played.map { it.second }.sorted())
        val before = piece.notes.map { it.pitches.map { n -> n.midi } to it.durationBeats }
        viewModel.selectSheetTuning(GuitarTuning.DROP_D)
        val after = viewModel.uiState.value.activeSheetPiece
        assertEquals(GuitarTuning.DROP_D, after.tuning)
        assertEquals(before, after.notes.map { it.pitches.map { n -> n.midi } to it.durationBeats })
        assertTrue(viewModel.uiState.value.activeFretboardNotes.all {
            after.tuning.midiAt(it.stringIndex, it.fret) == it.midi
        })
    }

    @Test
    fun masteryAnswers_persistSpacedRepetitionCardsAcrossRounds() = runTest {
        viewModel.selectDestination(AppDestination.DRILL)
        viewModel.selectDrillSubTab(DrillSubTab.MASTERY)
        val config = MasteryConfig(
            tuning = GuitarTuning.STANDARD,
            mode = MasteryMode.STAFF_TO_FRET,
            firstFret = 0,
            lastFret = 0,
            stringMask = 1, // low E open (MIDI 40) only
            questionCount = 2,
        )
        assertTrue(viewModel.startMastery(config))
        assertEquals(1, viewModel.uiState.value.masteryDueCount)

        // Answer correctly -> interval becomes 1 day, due count drops to 0.
        viewModel.answerMasteryPosition(FretPosition(0, 0))
        advanceUntilIdle()
        val scopeKey = "STANDARD:0-0:STAFF_TO_FRET"
        val afterCorrect = viewModel.uiState.value.spacedRepetitionCards.first { it.scopeKey == scopeKey && it.midi == 40 }
        assertEquals(1, afterCorrect.attempts)
        assertEquals(1, afterCorrect.correct)
        assertEquals(1, afterCorrect.streak)
        assertEquals(1, afterCorrect.intervalDays)
        assertEquals(0, viewModel.uiState.value.masteryDueCount)

        // Reveal on next question counts as a miss and schedules immediately due.
        viewModel.advanceMastery()
        viewModel.revealMastery()
        advanceUntilIdle()
        val afterReveal = viewModel.uiState.value.spacedRepetitionCards.first { it.scopeKey == scopeKey && it.midi == 40 }
        assertEquals(2, afterReveal.attempts)
        assertEquals(1, afterReveal.correct)
        assertEquals(0, afterReveal.streak)
        assertEquals(0, afterReveal.intervalDays)
        assertEquals(1, viewModel.uiState.value.masteryDueCount)

        // Starting a fresh round preserves the persisted card for this scope.
        assertTrue(viewModel.startMastery(config))
        assertEquals(1, viewModel.uiState.value.masteryDueCount)
        assertEquals(2, viewModel.uiState.value.cardsForScope(config)[40]?.attempts)
    }

    @Test
    fun rhythmDrill_configuresTempoTapAndResetsOnStop() = runTest {
        viewModel.selectDestination(AppDestination.DRILL)
        viewModel.selectDrillSubTab(DrillSubTab.RHYTHM)
        assertTrue(viewModel.uiState.value.activeFretboardNotes.isEmpty())
        assertTrue(viewModel.uiState.value.activeStaffNotes.isEmpty())

        // Tapping beat when stopped must NOT award a fake 0 ms score (GT-M3-03)
        viewModel.tapRhythmBeat(nowNanos = 1_000_000_000L)
        assertEquals(0, viewModel.uiState.value.rhythmTapCount)
        assertTrue(viewModel.uiState.value.rhythmTapFeedback!!.contains("Start the metronome first"))

        viewModel.selectRhythmBpm(120)
        viewModel.selectRhythmTimeSignature(com.muffledcry.guitartrainer.domain.TimeSignature.SEVEN_EIGHT)
        viewModel.selectRhythmSevenEightGrouping(com.muffledcry.guitartrainer.domain.SevenEightGrouping.TWO_THREE_TWO)
        viewModel.selectRhythmSubdivision(com.muffledcry.guitartrainer.domain.RhythmSubdivision.TWO)
        assertEquals(120, viewModel.uiState.value.rhythmBpm)
        assertEquals(com.muffledcry.guitartrainer.domain.TimeSignature.SEVEN_EIGHT, viewModel.uiState.value.rhythmTimeSignature)
        assertEquals(com.muffledcry.guitartrainer.domain.SevenEightGrouping.TWO_THREE_TWO, viewModel.uiState.value.rhythmSevenEightGrouping)
        assertEquals(com.muffledcry.guitartrainer.domain.RhythmSubdivision.TWO, viewModel.uiState.value.rhythmSubdivision)

        viewModel.tapRhythmTempo(nowMs = 1000L)
        viewModel.tapRhythmTempo(nowMs = 1600L)
        viewModel.tapRhythmTempo(nowMs = 2200L)
        assertEquals(100, viewModel.uiState.value.rhythmBpm)

        viewModel.toggleRhythmPlayback()
        assertTrue(viewModel.uiState.value.isPlayingRhythm)
        // Advance past the first tick and confirm dedicated click sink is used (not 750ms guitar plucks).
        testScheduler.runCurrent()
        assertTrue(audioPlayer.playedClicks.isNotEmpty())
        assertTrue(audioPlayer.playedNotes.isEmpty())

        // Live meter change resets to downbeat cleanly while keeping playback active.
        viewModel.selectRhythmTimeSignature(com.muffledcry.guitartrainer.domain.TimeSignature.SIX_EIGHT)
        assertEquals(0, viewModel.uiState.value.rhythmCurrentStep)
        assertEquals(0, viewModel.uiState.value.rhythmMeasuresCompleted)
        assertTrue(viewModel.uiState.value.isPlayingRhythm)

        viewModel.stopPlayback()
        assertEquals(false, viewModel.uiState.value.isPlayingRhythm)
        viewModel.resetRhythmDrill()
        assertEquals(0, viewModel.uiState.value.rhythmTapCount)
    }

    @Test
    fun rhythmDrill_fakeClockMultiStepDelay_advancesStepAccentMeasureAndTapAnchorTogether() = runTest {
        var fakeNowNanos = 1_000_000_000L // t = 1.000s
        val fakeAudio = NoOpGuitarAudioPlayer()
        val vm = GuitarTrainerViewModel(
            repository = InMemoryGuitarTrainerRepository(),
            audioPlayer = fakeAudio,
            random = Random(42),
            rhythmClock = com.muffledcry.guitartrainer.domain.RhythmClock { fakeNowNanos },
        )

        vm.selectDestination(AppDestination.DRILL)
        vm.selectDrillSubTab(DrillSubTab.RHYTHM)
        vm.selectRhythmBpm(120) // 4/4 pulse = 500 ms per beat, 2000 ms per measure
        vm.selectRhythmTimeSignature(com.muffledcry.guitartrainer.domain.TimeSignature.FOUR_FOUR)
        vm.selectRhythmSubdivision(com.muffledcry.guitartrainer.domain.RhythmSubdivision.PULSE)

        vm.toggleRhythmPlayback()
        testScheduler.runCurrent()

        // Tick 0 fires at t = 1.000s: measure 0 completed, beat 1 (step 0), accented downbeat.
        assertEquals(0, vm.uiState.value.rhythmCurrentStep)
        assertEquals(0, vm.uiState.value.rhythmMeasuresCompleted)
        assertEquals(listOf(true to true), fakeAudio.playedClicks)

        // Simulate a 5.2-step (2600 ms) scheduler wakeup stall: t jumps from 1.000s to 3.600s.
        // Expected timeline position:
        //   t = 1.000s -> step 0 (M1, beat 1)
        //   t = 1.500s -> step 1 (M1, beat 2) [skipped]
        //   t = 2.000s -> step 2 (M1, beat 3) [skipped]
        //   t = 2.500s -> step 3 (M1, beat 4) [skipped]
        //   t = 3.000s -> step 4 (M2, beat 1) [skipped]
        //   t = 3.500s -> step 5 (M2, beat 2) [skipped]
        //   Next on-time tick: t = 4.000s -> step 6 (M2, beat 3, normalized step 2, non-accented)
        fakeNowNanos = 3_600_000_000L
        testScheduler.advanceTimeBy(500L)
        testScheduler.runCurrent()

        // No stale clicks should have been emitted during the expired-tick skip!
        assertEquals(1, fakeAudio.playedClicks.size)

        // Now advance fake clock to the synchronized next tick (t = 4.000s).
        fakeNowNanos = 4_000_000_000L
        testScheduler.advanceTimeBy(400L)
        testScheduler.runCurrent()

        assertEquals(2, vm.uiState.value.rhythmCurrentStep) // beat 3 (0-based index 2)
        assertEquals(1, vm.uiState.value.rhythmMeasuresCompleted) // crossed into measure 2
        assertEquals(2, fakeAudio.playedClicks.size)
        assertEquals(false to true, fakeAudio.playedClicks.last()) // beat 3 is NOT downbeat accent

        // Tap at t = 4.010s (+10 ms after scheduled beat 3) must score as on pulse against the new anchor.
        vm.tapRhythmBeat(nowNanos = 4_010_000_000L)
        assertEquals(1, vm.uiState.value.rhythmTapCount)
        assertEquals(1, vm.uiState.value.rhythmOnBeatCount)
        assertTrue(vm.uiState.value.rhythmTapFeedback!!.contains("On pulse (+10 ms"))

        // Advance cleanly to beat 4 of Measure 2 (step 7, t = 4.500s) — immediately before Measure 3 downbeat.
        fakeNowNanos = 4_500_000_000L
        testScheduler.advanceTimeBy(500L)
        testScheduler.runCurrent()
        assertEquals(3, vm.uiState.value.rhythmCurrentStep) // beat 4
        assertEquals(1, vm.uiState.value.rhythmMeasuresCompleted) // still Measure 2

        // Stall immediately before Measure 3 downbeat (step 8 at t = 5.000s), jumping past its window to t = 5.550s.
        // Expected: step 8 (M3 downbeat) and expired step 9 are skipped; next live tick is step 10 (M3 beat 3, t = 6.000s).
        fakeNowNanos = 5_550_000_000L
        testScheduler.advanceTimeBy(500L)
        testScheduler.runCurrent()
        assertEquals(3, fakeAudio.playedClicks.size) // no stale downbeat emitted

        fakeNowNanos = 6_000_000_000L
        testScheduler.advanceTimeBy(450L)
        testScheduler.runCurrent()
        assertEquals(2, vm.uiState.value.rhythmCurrentStep) // beat 3 (normalized step 2)
        assertEquals(2, vm.uiState.value.rhythmMeasuresCompleted) // step 10 / 4 == 2 (Measure 3)
        assertEquals(4, fakeAudio.playedClicks.size)
        assertEquals(false to true, fakeAudio.playedClicks.last())

        vm.stopPlayback()
    }
}
