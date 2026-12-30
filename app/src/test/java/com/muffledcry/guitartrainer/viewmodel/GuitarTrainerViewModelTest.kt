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

}
