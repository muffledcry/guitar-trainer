package com.muffledcry.guitartrainer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.muffledcry.guitartrainer.audio.GuitarAudioPlayer
import com.muffledcry.guitartrainer.data.GuitarTrainerRepository
import com.muffledcry.guitartrainer.data.LessonProgressEntity
import com.muffledcry.guitartrainer.data.PracticeLogEntity
import com.muffledcry.guitartrainer.data.TodaySessionEntity
import com.muffledcry.guitartrainer.domain.ChordCatalog
import com.muffledcry.guitartrainer.domain.ChordQuality
import com.muffledcry.guitartrainer.domain.ChordVoicing
import com.muffledcry.guitartrainer.domain.DeliberatePracticeSession
import com.muffledcry.guitartrainer.domain.EarTrainingEngine
import com.muffledcry.guitartrainer.domain.EarTrainingDifficulty
import com.muffledcry.guitartrainer.domain.EarTrainingMode
import com.muffledcry.guitartrainer.domain.EarTrainingQuestion
import com.muffledcry.guitartrainer.domain.FretNote
import com.muffledcry.guitartrainer.domain.FretPosition
import com.muffledcry.guitartrainer.domain.FretboardMastery
import com.muffledcry.guitartrainer.domain.LearnerGoal
import com.muffledcry.guitartrainer.domain.MasteryConfig
import com.muffledcry.guitartrainer.domain.MasteryOutcome
import com.muffledcry.guitartrainer.domain.MasteryRound
import com.muffledcry.guitartrainer.domain.PersonalSongCard
import com.muffledcry.guitartrainer.domain.PersistedStarterConfig
import com.muffledcry.guitartrainer.domain.SessionStatus
import com.muffledcry.guitartrainer.domain.SpacedRepetitionCard
import com.muffledcry.guitartrainer.domain.SpacedRepetitionScheduler
import com.muffledcry.guitartrainer.domain.StarterPlayTask
import com.muffledcry.guitartrainer.domain.StarterPlaybackMix
import com.muffledcry.guitartrainer.domain.StarterTaskMode
import com.muffledcry.guitartrainer.domain.TodayPlanStep
import com.muffledcry.guitartrainer.domain.TodayPracticePlanner
import com.muffledcry.guitartrainer.domain.TodayRecommendation
import kotlinx.serialization.Serializable
import com.muffledcry.guitartrainer.domain.GuitarTuning
import com.muffledcry.guitartrainer.domain.GuitaristStyleCatalog
import com.muffledcry.guitartrainer.domain.GuitaristStyleProfile
import com.muffledcry.guitartrainer.domain.CycleStepOutcome
import com.muffledcry.guitartrainer.domain.KeySignature
import com.muffledcry.guitartrainer.domain.LearningCycleStage
import com.muffledcry.guitartrainer.domain.Lesson
import com.muffledcry.guitartrainer.domain.PlacementResult
import com.muffledcry.guitartrainer.domain.SkillEvidence
import com.muffledcry.guitartrainer.domain.SkillGraph
import com.muffledcry.guitartrainer.domain.SkillWeaknessDiagnosis
import com.muffledcry.guitartrainer.domain.LessonCatalog
import com.muffledcry.guitartrainer.domain.LessonExercises
import com.muffledcry.guitartrainer.domain.LessonExerciseStep
import com.muffledcry.guitartrainer.domain.RightHandStyle
import com.muffledcry.guitartrainer.domain.LessonTier
import com.muffledcry.guitartrainer.domain.NoteSpelling
import com.muffledcry.guitartrainer.domain.PositionSystem
import com.muffledcry.guitartrainer.domain.PositionZone
import com.muffledcry.guitartrainer.domain.ProgressionCatalog
import com.muffledcry.guitartrainer.domain.PublicDomainSheetLibrary
import com.muffledcry.guitartrainer.domain.ResolvedProgression
import com.muffledcry.guitartrainer.domain.RhythmClock
import com.muffledcry.guitartrainer.domain.RhythmSubdivision
import com.muffledcry.guitartrainer.domain.RhythmTrainer
import com.muffledcry.guitartrainer.domain.ScaleCatalog
import com.muffledcry.guitartrainer.domain.ScalePosition
import com.muffledcry.guitartrainer.domain.ScaleType
import com.muffledcry.guitartrainer.domain.SevenEightGrouping
import com.muffledcry.guitartrainer.domain.SheetMusicImporter
import com.muffledcry.guitartrainer.domain.SheetPiece
import com.muffledcry.guitartrainer.domain.StaffMapper
import com.muffledcry.guitartrainer.domain.StaffNote
import com.muffledcry.guitartrainer.domain.TempoUnit
import com.muffledcry.guitartrainer.domain.TimeSignature
import com.muffledcry.guitartrainer.domain.WorkbenchMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random

enum class AppDestination(val label: String) {
    TODAY("Today"),
    EXPLORE("Explore"),
    CHORDS("Chords"),
    LESSONS("Lessons"),
    SHEET("Sheet"),
    DRILL("Drill"),
    TUNER("Tuner"),
}

enum class LessonsSubTab(val label: String) {
    CURRICULUM("Curriculum"),
    STYLE_OF("Style Of"),
}

enum class DrillSubTab(val label: String) {
    SIGHT_READING("Sight-Reading"),
    EAR_TRAINING("Ear Training"),
    MASTERY("Fretboard Mastery"),
    RHYTHM("Rhythm"),
}

@Serializable
private data class TodaySessionPayload(
    val deliberate: DeliberatePracticeSession,
    val starterConfig: PersistedStarterConfig = PersistedStarterConfig(),
    val learningCycleStage: LearningCycleStage = LearningCycleStage.DIAGNOSE,
    val learningCycleOutcomes: Map<LearningCycleStage, CycleStepOutcome> = emptyMap(),
)

enum class NoteLabelMode(val displayName: String) {
    NOTE_NAME("Notes"),
    DEGREE("Degrees"),
    INTERVAL("Intervals"),
    FINGER("Fingers"),
}

data class DrillQuestion(
    val targetMidi: Int,
    val targetStringIndex: Int,
    val targetFret: Int,
    val correctNoteName: String,
    val options: List<String>,
    val promptType: DrillPromptType,
)

enum class DrillPromptType(val label: String) {
    FIND_STAFF_NOTE("Identify the note on the staff"),
    FIND_FRET_NOTE("Tap the matching note name for the highlighted fret"),
}

data class GuitarTrainerUiState(
    val destination: AppDestination = AppDestination.EXPLORE,
    val workbenchMode: WorkbenchMode = WorkbenchMode.SCALES,
    val keySignature: KeySignature = KeySignature.C_MAJOR,
    val tuning: GuitarTuning = GuitarTuning.STANDARD,
    val noteLabelMode: NoteLabelMode = NoteLabelMode.NOTE_NAME,
    val lockKeyOnRandomize: Boolean = false,
    // Scales
    val scaleType: ScaleType = ScaleType.MAJOR,
    val positionSystem: PositionSystem = PositionSystem.CAGED,
    val selectedPositionIndex: Int = 0,
    // Chords
    val chordQuality: ChordQuality = ChordQuality.MAJOR,
    val selectedVoicingIndex: Int = 0,
    // Progressions
    val selectedProgressionId: String = "pop_axis",
    val positionZone: PositionZone = PositionZone.OPEN,
    val activeProgressionStep: Int = 0,
    val bpm: Int = 88,
    val isPlayingProgression: Boolean = false,
    // Synchronized fretboard <-> staff selection
    val selectedMidi: Int? = null,
    val selectedStringIndex: Int? = null,
    val selectedFret: Int? = null,
    val audioEnabled: Boolean = true,
    // Lessons & Style Of
    val lessonsSubTab: LessonsSubTab = LessonsSubTab.CURRICULUM,
    val selectedStyleId: String = GuitaristStyleCatalog.allProfiles.first().id,
    val lessonSearchQuery: String = "",
    val selectedLessonTier: LessonTier? = null,
    val selectedLessonId: String = LessonCatalog.allLessons.first().id,
    val rightHandStyle: RightHandStyle = RightHandStyle.PICK,
    val lessonExerciseStepIndex: Int = 0,
    val lessonPracticeBpm: Int? = null,
    val isPlayingLessonExercise: Boolean = false,
    /** Set only when a preset explicitly limits its note map. Manual exploration clears it. */
    val lessonFretRange: IntRange? = null,
    val activeQuizSelections: Map<Int, Int> = emptyMap(),
    val quizSubmitted: Boolean = false,
    val lessonProgress: Map<String, LessonProgressEntity> = emptyMap(),
    val practiceLogs: List<PracticeLogEntity> = emptyList(),
    val spacedRepetitionCards: List<SpacedRepetitionCard> = emptyList(),
    // Sheet Music Practice
    val sheetPieces: List<SheetPiece> = PublicDomainSheetLibrary.all,
    val selectedSheetId: String = PublicDomainSheetLibrary.all.first().id,
    val sheetNoteIndex: Int = 0,
    val sheetBpm: Int = PublicDomainSheetLibrary.all.first().defaultBpm,
    val isPlayingSheet: Boolean = false,
    val sheetLoopEnabled: Boolean = true,
    // Drill & Ear Training
    val drillSubTab: DrillSubTab = DrillSubTab.SIGHT_READING,
    val masteryRound: MasteryRound? = null,
    val currentDrill: DrillQuestion? = null,
    val lessonDrillRange: IntRange? = null,
    val lessonDrillPitchClasses: Set<Int>? = null,
    val drillAnsweredOption: String? = null,
    val drillStreak: Int = 0,
    val drillCorrectCount: Int = 0,
    val drillTotalCount: Int = 0,
    val earTrainingMode: EarTrainingMode = EarTrainingMode.CHORD,
    val earDifficulty: EarTrainingDifficulty = EarTrainingDifficulty.ADVANCED,
    val currentEarQuestion: EarTrainingQuestion? = null,
    val earAnsweredOption: String? = null,
    val earStreak: Int = 0,
    val earCorrectCount: Int = 0,
    val earTotalCount: Int = 0,
    // Rhythm & Metronome Drill
    val rhythmBpm: Int = 92,
    val rhythmTempoUnit: TempoUnit = TempoUnit.QUARTER,
    val rhythmTimeSignature: TimeSignature = TimeSignature.FOUR_FOUR,
    val rhythmSevenEightGrouping: SevenEightGrouping = SevenEightGrouping.TWO_TWO_THREE,
    val rhythmSubdivision: RhythmSubdivision = RhythmSubdivision.PULSE,
    val rhythmAccentDownbeat: Boolean = true,
    val isPlayingRhythm: Boolean = false,
    val rhythmCurrentStep: Int = 0,
    val rhythmMeasuresCompleted: Int = 0,
    val rhythmTapFeedback: String? = null,
    val rhythmOnBeatCount: Int = 0,
    val rhythmTapCount: Int = 0,
    // Accessibility preference
    val highContrastEnabled: Boolean = false,
    // Today Practice Planner & Deliberate Practice (issue #23)
    val todaySessionId: String = "session_initial",
    val todaySessionStatus: SessionStatus = SessionStatus.PROPOSED,
    val todayElapsedSeconds: Int = 0,
    val todayReflectionNote: String = "",
    val todayRestoredNotice: Boolean = false,
    val todayPersistenceError: String? = null,
    val hasPendingCompletionSave: Boolean = false,
    val todayLearningCycleStage: LearningCycleStage = LearningCycleStage.DIAGNOSE,
    val todayLearningCycleOutcomes: Map<LearningCycleStage, CycleStepOutcome> = emptyMap(),
    val todayGoal: LearnerGoal = LearnerGoal.GENERAL_FOUNDATION,
    val todaySessionMinutes: Int = 15,
    val todaySelectedStarterTaskId: String = TodayPracticePlanner.starterTasks.first().id,
    val userSelectedStarterTask: Boolean = false,
    val todayPlanSteps: List<TodayPlanStep> = TodayPracticePlanner.buildPlan(
        goal = LearnerGoal.GENERAL_FOUNDATION,
        totalMinutes = 15,
        dueReviewCount = 0,
        nextLessonTitle = LessonCatalog.allLessons.first().title,
        starterTask = TodayPracticePlanner.starterTasks.first(),
    ),
    val todayDeliberateSession: DeliberatePracticeSession = DeliberatePracticeSession(
        targetBpm = TodayPracticePlanner.starterTasks.first().defaultBpm,
    ),
    val personalSongCards: List<PersonalSongCard> = emptyList(),
    // Embedded playable starter task state (Workstream C)
    val isPlayingStarterTask: Boolean = false,
    val starterPlayBpm: Int = TodayPracticePlanner.starterTasks.first().defaultBpm,
    val starterPlayMode: StarterTaskMode = TodayPracticePlanner.starterTasks.first().mode,
    val starterMix: StarterPlaybackMix = StarterPlaybackMix(),
    val starterCountInRemaining: Int = 0,
    val starterCurrentBeat: Float = 0f,
    val starterCurrentCue: String? = null,
    val starterCompletedMessage: String? = null,
    // Status feedback
    val statusMessage: String? = null,
) {
    val allScalePositions: List<ScalePosition>
        get() = ScaleCatalog.generatePositions(keySignature.rootPitchClass, scaleType, tuning)

    val filteredScalePositions: List<ScalePosition>
        get() = allScalePositions.filter { it.system == positionSystem }.ifEmpty { allScalePositions }

    val activeScalePosition: ScalePosition
        get() {
            val list = filteredScalePositions
            return list[selectedPositionIndex.coerceIn(0, list.lastIndex)]
        }

    val chordVoicings: List<ChordVoicing>
        get() = ChordCatalog.generateVoicings(keySignature.rootPitchClass, chordQuality, tuning)

    val activeChordVoicing: ChordVoicing
        get() {
            val list = chordVoicings
            return list[selectedVoicingIndex.coerceIn(0, list.lastIndex)]
        }

    val resolvedProgression: ResolvedProgression
        get() {
            val template = ProgressionCatalog.all.firstOrNull { it.id == selectedProgressionId }
                ?: ProgressionCatalog.all.first()
            return ProgressionCatalog.resolveProgression(template, keySignature, positionZone, tuning)
        }

    val activeSheetPiece: SheetPiece
        get() = sheetPieces.firstOrNull { it.id == selectedSheetId } ?: sheetPieces.first()

    val activeStyleProfile: GuitaristStyleProfile
        get() = GuitaristStyleCatalog.allProfiles.firstOrNull { it.id == selectedStyleId }
            ?: GuitaristStyleCatalog.allProfiles.first()

    val activeFretboardNotes: List<FretNote>
        get() = when {
            destination == AppDestination.CHORDS || (destination == AppDestination.EXPLORE && workbenchMode == WorkbenchMode.CHORDS) -> {
                activeChordVoicing.soundedNotes(tuning, keySignature)
            }
            destination == AppDestination.EXPLORE && workbenchMode == WorkbenchMode.PROGRESSIONS -> {
                val chords = resolvedProgression.chords
                val active = chords[activeProgressionStep.coerceIn(0, chords.lastIndex)]
                active.voicing.soundedNotes(tuning, keySignature)
            }
            destination == AppDestination.SHEET -> {
                val piece = activeSheetPiece
                val ev = piece.notes.getOrNull(sheetNoteIndex)
                ev?.pitches?.mapNotNull { pitch ->
                    val stringIndex = pitch.stringIndex ?: return@mapNotNull null
                    val fret = pitch.fret ?: return@mapNotNull null
                    FretNote(stringIndex, fret, pitch.midi, pitch.midi % 12,
                        NoteSpelling.spellPitchClass(pitch.midi, piece.keySignature),
                        isRoot = true, isChordTone = ev.isChord)
                }.orEmpty()
            }
            destination == AppDestination.DRILL && drillSubTab == DrillSubTab.MASTERY -> {
                val round = masteryRound
                if (round?.feedback != null && round.question != null) {
                    round.config.locations(round.question.midi).map { pos ->
                        FretNote(pos.stringIndex, pos.fret, round.question.midi, round.question.midi % 12,
                            NoteSpelling.spellPitchClass(round.question.midi, round.config.keySignature), isRoot = true)
                    }
                } else emptyList()
            }
            destination == AppDestination.DRILL && drillSubTab == DrillSubTab.EAR_TRAINING -> {
                val q = currentEarQuestion
                if (q != null && earAnsweredOption != null) {
                    if (q.revealChordQuality != null) {
                        ChordCatalog.generateVoicings(q.keySignature.rootPitchClass, q.revealChordQuality, tuning)
                            .first().soundedNotes(tuning, q.keySignature)
                    } else if (q.revealScaleType != null) {
                        ScaleCatalog.generatePositions(q.keySignature.rootPitchClass, q.revealScaleType, tuning)
                            .firstOrNull { it.system == PositionSystem.CAGED }?.notes ?: emptyList()
                    } else {
                        q.midiSequence.distinct().flatMap { midi ->
                            tuning.findPositionsForMidi(midi).map { pos ->
                                FretNote(pos.stringIndex, pos.fret, midi, midi % 12,
                                    NoteSpelling.spellPitchClass(midi, q.keySignature), isRoot = midi == q.midiSequence.first())
                            }
                        }
                    }
                } else {
                    emptyList()
                }
            }
            destination == AppDestination.DRILL && drillSubTab == DrillSubTab.RHYTHM -> emptyList()
            destination == AppDestination.DRILL && currentDrill != null -> {
                val d = currentDrill
                if (drillAnsweredOption == null) emptyList() else listOf(
                    FretNote(
                        stringIndex = d.targetStringIndex,
                        fret = d.targetFret,
                        midi = d.targetMidi,
                        pitchClass = d.targetMidi % 12,
                        noteName = d.correctNoteName,
                        isRoot = true,
                        isChordTone = true,
                    )
                )
            }
            destination == AppDestination.EXPLORE && lessonFretRange != null ->
                activeScalePosition.notes.filter { it.fret in lessonFretRange }
            destination == AppDestination.TUNER -> emptyList()
            else -> activeScalePosition.notes
        }

    val activeFretWindow: IntRange?
        get() = when {
            destination == AppDestination.CHORDS || (destination == AppDestination.EXPLORE && workbenchMode == WorkbenchMode.CHORDS) -> {
                val v = activeChordVoicing
                v.baseFret..maxOf(v.maxFret, v.baseFret + 3)
            }
            destination == AppDestination.EXPLORE && workbenchMode == WorkbenchMode.PROGRESSIONS -> {
                val chords = resolvedProgression.chords
                val v = chords[activeProgressionStep.coerceIn(0, chords.lastIndex)].voicing
                v.baseFret..maxOf(v.maxFret, v.baseFret + 3)
            }
            destination == AppDestination.EXPLORE && lessonFretRange != null -> lessonFretRange
            destination == AppDestination.EXPLORE && positionSystem != PositionSystem.FULL_NECK -> {
                activeScalePosition.startFret..activeScalePosition.endFret
            }
            else -> null
        }

    val activeStaffNotes: List<StaffNote>
        get() = when {
            destination == AppDestination.CHORDS || (destination == AppDestination.EXPLORE && workbenchMode == WorkbenchMode.CHORDS) -> {
                activeChordVoicing.staffNotes(tuning, keySignature)
            }
            destination == AppDestination.EXPLORE && workbenchMode == WorkbenchMode.PROGRESSIONS -> {
                val chords = resolvedProgression.chords
                val active = chords[activeProgressionStep.coerceIn(0, chords.lastIndex)]
                active.voicing.staffNotes(tuning, keySignature)
            }
            destination == AppDestination.SHEET -> {
                val piece = activeSheetPiece
                val windowSize = 12
                val pageStart = (sheetNoteIndex / windowSize) * windowSize
                piece.notes.drop(pageStart).take(windowSize).flatMapIndexed { idx, event ->
                    event.pitches.map { pitch ->
                        StaffMapper.mapMidiToStaff(pitch.midi, piece.keySignature,
                            isRoot = (pageStart + idx) == sheetNoteIndex)
                    }
                }
            }
            destination == AppDestination.DRILL && drillSubTab == DrillSubTab.MASTERY -> {
                val round = masteryRound
                if (round?.feedback != null && round.question != null) {
                    listOf(StaffMapper.mapMidiToStaff(round.question.midi, round.config.keySignature, isRoot = true))
                } else emptyList()
            }
            destination == AppDestination.DRILL && drillSubTab == DrillSubTab.EAR_TRAINING -> {
                val q = currentEarQuestion
                if (q != null && earAnsweredOption != null) {
                    q.midiSequence.mapIndexed { idx, m ->
                        StaffMapper.mapMidiToStaff(m, q.keySignature, isRoot = idx == 0)
                    }
                } else {
                    emptyList()
                }
            }
            destination == AppDestination.DRILL && drillSubTab == DrillSubTab.RHYTHM -> emptyList()
            destination == AppDestination.DRILL && currentDrill != null -> {
                if (drillAnsweredOption == null) emptyList() else listOf(
                    StaffMapper.mapMidiToStaff(
                        soundingMidi = currentDrill.targetMidi,
                        keySignature = keySignature,
                        isRoot = true,
                    )
                )
            }
            destination == AppDestination.EXPLORE && lessonFretRange != null ->
                activeFretboardNotes.distinctBy { it.midi }.sortedBy { it.midi }.map {
                    StaffMapper.mapMidiToStaff(it.midi, keySignature, it.isRoot, it.degreeLabel)
                }
            destination == AppDestination.TUNER -> emptyList()
            else -> ScaleCatalog.staffNotesForScale(keySignature.rootPitchClass, scaleType)
        }

    val activeStaffKeySignature: KeySignature
        get() = when {
            destination == AppDestination.SHEET -> activeSheetPiece.keySignature
            destination == AppDestination.DRILL && drillSubTab == DrillSubTab.MASTERY -> masteryRound?.config?.keySignature ?: keySignature
            else -> keySignature
        }

    val isStaffStackedChord: Boolean
        get() = destination == AppDestination.CHORDS ||
            (destination == AppDestination.EXPLORE && (workbenchMode == WorkbenchMode.CHORDS || workbenchMode == WorkbenchMode.PROGRESSIONS)) ||
            (destination == AppDestination.DRILL && drillSubTab == DrillSubTab.EAR_TRAINING && currentEarQuestion?.isChord == true)

    val filteredLessons: List<Lesson>
        get() = LessonCatalog.allLessons.filter { lesson ->
            val matchesTier = selectedLessonTier == null || lesson.tier == selectedLessonTier
            val q = lessonSearchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                lesson.title.contains(q, ignoreCase = true) ||
                lesson.summary.contains(q, ignoreCase = true) ||
                lesson.theoryContent.contains(q, ignoreCase = true)
            matchesTier && matchesQuery
        }

    val activeLesson: Lesson
        get() = LessonCatalog.allLessons.firstOrNull { it.id == selectedLessonId }
            ?: LessonCatalog.allLessons.first()

    val completedLessonsCount: Int
        get() = LessonCatalog.allLessons.count { lessonProgress[it.id]?.completed == true }

    val nextRecommendedLesson: Lesson?
        get() = LessonCatalog.allLessons.firstOrNull { lessonProgress[it.id]?.completed != true }

    val activeLessonExercise get() = LessonExercises.forLesson(activeLesson, rightHandStyle)

    val activeStarterTask: StarterPlayTask
        get() = TodayPracticePlanner.starterTasks.firstOrNull { it.id == todaySelectedStarterTaskId }
            ?: TodayPracticePlanner.starterTasks.first()

    /** Strictly excludes ungraded sentinel (-1) and plan-completion logs from musical accuracy. */
    val recentPracticeAccuracy: Int?
        get() {
            val assessedModes = setOf("Drill", "Fretboard Mastery", "Ear Training", "Lesson")
            val relevant = practiceLogs.filter { it.mode in assessedModes && it.scorePercent in 0..100 }.take(5)
            return relevant.takeIf { it.isNotEmpty() }?.map { it.scorePercent }?.average()?.toInt()
        }

    val recentAccuracyByMode: Map<String, Int>
        get() {
            val assessedModes = setOf("Drill", "Fretboard Mastery", "Ear Training", "Lesson")
            return practiceLogs
                .filter { it.mode in assessedModes && it.scorePercent in 0..100 }
                .groupBy { it.mode }
                .mapValues { (_, logs) -> logs.take(3).map { it.scorePercent }.average().toInt() }
        }

    val completedLessonIds: Set<String>
        get() = lessonProgress.filterValues { it.completed }.keys

    val skillEvidenceBySkill: Map<String, SkillEvidence>
        get() = SkillGraph.buildSkillEvidenceMap(
            completedLessonIds = completedLessonIds,
            practiceLogs = practiceLogs,
            spacedCards = spacedRepetitionCards,
        )

    val todaySkillDiagnosis: SkillWeaknessDiagnosis
        get() = SkillGraph.diagnosePriorityWeakness(
            goal = todayGoal,
            evidenceBySkill = skillEvidenceBySkill,
            tuning = tuning,
            unmappedDueCount = SkillGraph.countUnmappedDueReviews(spacedRepetitionCards),
        )

    val todayRecommendation: TodayRecommendation
        get() = TodayPracticePlanner.recommendTodayActivity(
            goal = todayGoal,
            totalMinutes = todaySessionMinutes,
            dueReviewCount = masteryDueCount,
            completedLessonsCount = completedLessonsCount,
            recentAccuracyPercent = recentPracticeAccuracy,
            recentAccuracyByMode = recentAccuracyByMode,
            skillDiagnosis = todaySkillDiagnosis,
        )

    fun cardsForScope(config: MasteryConfig): Map<Int, SpacedRepetitionCard> {
        val scope = SpacedRepetitionScheduler.scopeKey(config)
        return spacedRepetitionCards.asSequence()
            .filter { it.scopeKey == scope }
            .associateBy { it.midi }
    }

    val masteryDueCount: Int
        get() {
            val round = masteryRound ?: return 0
            val nowMs = System.currentTimeMillis()
            return SpacedRepetitionScheduler.dueCount(
                cards = cardsForScope(round.config),
                poolMidis = FretboardMastery.poolMidis(round.config),
                nowMs = nowMs,
            )
        }
}

class GuitarTrainerViewModel(
    private val repository: GuitarTrainerRepository,
    private val audioPlayer: GuitarAudioPlayer,
    private val random: Random = Random.Default,
    initialRightHandStyle: RightHandStyle = RightHandStyle.PICK,
    private val persistRightHandStyle: (RightHandStyle) -> Unit = {},
    private val rhythmClock: RhythmClock = RhythmClock { System.nanoTime() },
    initialHighContrast: Boolean = false,
    private val persistHighContrast: (Boolean) -> Unit = {},
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GuitarTrainerUiState(
            rightHandStyle = initialRightHandStyle,
            highContrastEnabled = initialHighContrast,
        )
    )
    val uiState: StateFlow<GuitarTrainerUiState> = _uiState.asStateFlow()

    private val sessionJson = Json { ignoreUnknownKeys = true }
    private var hasRestoredTodaySession = false
    private var sessionPersistGeneration = 0L
    private val sessionPersistenceMutex = Mutex()
    private var sessionActiveStartedNanos = -1L
    private var sessionTimerJob: Job? = null
    private data class PendingCompletion(
        val session: TodaySessionEntity,
        val log: PracticeLogEntity,
        val completedSteps: Int,
        val totalSteps: Int,
        val elapsedSeconds: Int,
    )

    private var pendingCompletion: PendingCompletion? = null
    private var discardInFlight = false
    private var sessionOperationId = 0L
    private val completedTodaySessionIds = mutableSetOf<String>()
    private var progressionJob: Job? = null
    private var sheetPlaybackJob: Job? = null
    private var lessonPlaybackJob: Job? = null
    private var rhythmJob: Job? = null
    private var starterPlaybackJob: Job? = null
    private var lessonPlaybackGeneration = 0L
    private val rhythmTapTimesMs = mutableListOf<Long>()
    private var rhythmSessionId = 0L
    private var lastRhythmPulseNanos = -1L
    // Keyed by competency + scope so mixed question types / mode / tuning / key changes never bleed across windows.
    private val earWindows = mutableMapOf<String, Pair<Int, Int>>()
    private val drillWindows = mutableMapOf<String, Pair<Int, Int>>()
    private var rhythmWindowCount = 0
    private var rhythmWindowOnBeat = 0

    init {
        viewModelScope.launch {
            repository.observeLessonProgress().collect { list ->
                _uiState.update { it.copy(lessonProgress = list.associateBy { p -> p.lessonId }) }
                syncRecommendationIfUnmodified()
            }
        }
        viewModelScope.launch {
            repository.observePracticeLogs().collect { logs ->
                _uiState.update { it.copy(practiceLogs = logs) }
                syncRecommendationIfUnmodified()
            }
        }
        viewModelScope.launch {
            repository.observeSpacedRepetition().collect { cards ->
                _uiState.update { it.copy(spacedRepetitionCards = cards) }
                syncRecommendationIfUnmodified()
            }
        }
        viewModelScope.launch {
            repository.observePersonalSongCards().collect { cards ->
                _uiState.update { it.copy(personalSongCards = cards) }
            }
        }
        viewModelScope.launch {
            repository.observeTodaySession().collect { saved ->
                if (!hasRestoredTodaySession && saved != null) {
                    hasRestoredTodaySession = true
                    restoreTodaySession(saved)
                }
            }
        }
        generateNextDrill()
        generateNextEarQuestion(autoPlay = false)
    }

    fun selectDestination(destination: AppDestination) {
        stopPlayback()
        _uiState.update { state ->
            state.copy(
                destination = destination,
                lessonFretRange = null,
                lessonDrillRange = if (destination == AppDestination.DRILL) state.lessonDrillRange else null,
                lessonDrillPitchClasses = if (destination == AppDestination.DRILL) state.lessonDrillPitchClasses else null,
                selectedStringIndex = null,
                selectedFret = null,
                workbenchMode = when (destination) {
                    AppDestination.CHORDS -> WorkbenchMode.CHORDS
                    AppDestination.EXPLORE -> if (state.workbenchMode == WorkbenchMode.CHORDS) WorkbenchMode.SCALES else state.workbenchMode
                    else -> state.workbenchMode
                },
                selectedMidi = if (destination == AppDestination.SHEET) {
                    state.activeSheetPiece.notes.getOrNull(state.sheetNoteIndex)?.pitches?.singleOrNull()?.midi
                } else {
                    null
                },
            )
        }
        if (destination == AppDestination.DRILL) {
            when (_uiState.value.drillSubTab) {
                DrillSubTab.SIGHT_READING -> generateNextDrill()
                DrillSubTab.EAR_TRAINING -> generateNextEarQuestion(autoPlay = false)
                DrillSubTab.MASTERY -> { if (_uiState.value.masteryRound == null) startMastery(defaultMasteryConfig()); Unit }
                DrillSubTab.RHYTHM -> Unit
            }
        }
    }

    fun selectLessonsSubTab(tab: LessonsSubTab) {
        stopPlayback()
        _uiState.update { it.copy(lessonsSubTab = tab) }
    }

    fun selectStyleProfile(styleId: String) {
        _uiState.update { it.copy(selectedStyleId = styleId) }
    }

    fun loadStyleProfileIntoWorkbench(profile: GuitaristStyleProfile) {
        stopPlayback()
        val p = profile.preset
        val targetDest = if (p.mode == WorkbenchMode.CHORDS) AppDestination.CHORDS else AppDestination.EXPLORE
        _uiState.update {
            it.copy(
                destination = targetDest,
                workbenchMode = p.mode,
                tuning = profile.preferredTuning,
                lessonFretRange = null,
                selectedStringIndex = null,
                selectedFret = null,
                positionZone = PositionZone.OPEN,
                activeProgressionStep = 0,
                selectedProgressionId = p.progressionId,
                keySignature = p.keySignature,
                scaleType = p.scaleType,
                positionSystem = when {
                    p.positionIndex == 0 -> PositionSystem.FULL_NECK
                    p.positionIndex >= 6 -> PositionSystem.THREE_NPS
                    else -> PositionSystem.CAGED
                },
                selectedPositionIndex = when {
                    p.positionIndex == 0 -> 0
                    p.positionIndex >= 6 -> (p.positionIndex - 6).coerceAtLeast(0)
                    else -> (p.positionIndex - 1).coerceAtLeast(0)
                },
                chordQuality = p.chordQuality,
                selectedVoicingIndex = 0,
                selectedMidi = null,
                statusMessage = "Loaded Style Of ${profile.name} (${profile.preferredTuning.displayName})",
            )
        }
    }

    fun selectDrillSubTab(tab: DrillSubTab) {
        stopPlayback()
        _uiState.update { it.copy(drillSubTab = tab, selectedMidi = null, selectedStringIndex = null, selectedFret = null) }
        when (tab) {
            DrillSubTab.SIGHT_READING -> generateNextDrill()
            DrillSubTab.EAR_TRAINING -> generateNextEarQuestion(autoPlay = false)
            DrillSubTab.MASTERY -> { if (_uiState.value.masteryRound == null) startMastery(defaultMasteryConfig()); Unit }
            DrillSubTab.RHYTHM -> Unit
        }
    }

    fun selectWorkbenchMode(mode: WorkbenchMode) {
        stopPlayback()
        _uiState.update { it.copy(workbenchMode = mode, selectedMidi = null, selectedStringIndex = null, selectedFret = null, lessonFretRange = null) }
    }

    fun selectKey(keySignature: KeySignature) {
        stopPlayback()
        _uiState.update {
            it.copy(
                keySignature = keySignature,
                lessonFretRange = null,
                selectedStringIndex = null,
                selectedFret = null,
                selectedPositionIndex = 0,
                selectedVoicingIndex = 0,
                activeProgressionStep = 0,
                selectedMidi = null,
            )
        }
        if (_uiState.value.destination == AppDestination.DRILL && _uiState.value.drillSubTab == DrillSubTab.SIGHT_READING) {
            generateNextDrill()
        }
    }

    private fun clearAssessmentWindows() {
        earWindows.clear()
        drillWindows.clear()
        rhythmWindowCount = 0
        rhythmWindowOnBeat = 0
    }

    fun selectTuning(tuning: GuitarTuning) {
        stopPlayback()
        clearAssessmentWindows()
        _uiState.update { it.copy(tuning = tuning, selectedPositionIndex = 0, selectedVoicingIndex = 0, lessonFretRange = null,
            selectedMidi = null, selectedStringIndex = null, selectedFret = null) }
        if (_uiState.value.destination == AppDestination.DRILL) {
            when (_uiState.value.drillSubTab) {
                DrillSubTab.SIGHT_READING -> generateNextDrill()
                DrillSubTab.EAR_TRAINING -> generateNextEarQuestion(autoPlay = false)
                DrillSubTab.MASTERY -> Unit // the active round keeps its settings
                DrillSubTab.RHYTHM -> Unit
            }
        }
    }

    fun selectNoteLabelMode(mode: NoteLabelMode) {
        _uiState.update { it.copy(noteLabelMode = mode) }
    }

    fun toggleLockKeyOnRandomize() {
        _uiState.update { it.copy(lockKeyOnRandomize = !it.lockKeyOnRandomize) }
    }

    fun toggleHighContrast() {
        val next = !_uiState.value.highContrastEnabled
        _uiState.update { it.copy(highContrastEnabled = next) }
        persistHighContrast(next)
    }

    fun toggleAudioEnabled() {
        val next = !_uiState.value.audioEnabled
        if (!next) stopPlayback()
        _uiState.update { it.copy(audioEnabled = next) }
    }

    fun selectScaleType(scaleType: ScaleType) {
        _uiState.update {
            val nextSystem = if (scaleType.intervals.size != 7 && it.positionSystem == PositionSystem.THREE_NPS) {
                PositionSystem.CAGED
            } else {
                it.positionSystem
            }
            it.copy(scaleType = scaleType, positionSystem = nextSystem, selectedPositionIndex = 0, selectedMidi = null, lessonFretRange = null)
        }
    }

    fun selectPositionSystem(system: PositionSystem) {
        _uiState.update { it.copy(positionSystem = system, selectedPositionIndex = 0, lessonFretRange = null) }
    }

    fun selectScalePosition(index: Int) {
        _uiState.update {
            val max = (it.filteredScalePositions.size - 1).coerceAtLeast(0)
            it.copy(selectedPositionIndex = index.coerceIn(0, max), lessonFretRange = null)
        }
    }

    fun selectChordQuality(quality: ChordQuality) {
        _uiState.update { it.copy(chordQuality = quality, selectedVoicingIndex = 0, selectedMidi = null) }
    }

    fun selectChordVoicing(index: Int) {
        _uiState.update {
            val max = (it.chordVoicings.size - 1).coerceAtLeast(0)
            it.copy(selectedVoicingIndex = index.coerceIn(0, max))
        }
        val state = _uiState.value
        if (state.audioEnabled) {
            audioPlayer.playChord(state.activeChordVoicing.soundedNotes(state.tuning, state.keySignature).map { it.midi })
        }
    }

    fun selectProgression(progressionId: String) {
        stopPlayback()
        _uiState.update { it.copy(selectedProgressionId = progressionId, activeProgressionStep = 0) }
    }

    fun selectPositionZone(zone: PositionZone) {
        _uiState.update { it.copy(positionZone = zone) }
    }

    fun selectProgressionStep(stepIndex: Int) {
        _uiState.update { state ->
            val max = (state.resolvedProgression.chords.size - 1).coerceAtLeast(0)
            state.copy(activeProgressionStep = stepIndex.coerceIn(0, max))
        }
        val state = _uiState.value
        if (state.audioEnabled) {
            val chord = state.resolvedProgression.chords[state.activeProgressionStep]
            audioPlayer.playChord(chord.voicing.soundedNotes(state.tuning, state.keySignature).map { it.midi })
        }
    }

    fun updateBpm(bpm: Int) {
        _uiState.update { it.copy(bpm = bpm.coerceIn(45, 180)) }
    }

    fun randomize() {
        stopPlayback()
        val current = _uiState.value
        val nextKey = if (current.lockKeyOnRandomize) {
            current.keySignature
        } else {
            KeySignature.entries[random.nextInt(KeySignature.entries.size)]
        }

        when {
            current.destination == AppDestination.TUNER -> Unit
            current.destination == AppDestination.LESSONS -> Unit
            current.destination == AppDestination.SHEET -> {
                val piece = current.sheetPieces[random.nextInt(current.sheetPieces.size)]
                selectSheetPiece(piece.id)
                _uiState.update { it.copy(statusMessage = "Randomized Sheet: ${piece.title}") }
            }
            current.destination == AppDestination.CHORDS ||
                (current.destination == AppDestination.EXPLORE && current.workbenchMode == WorkbenchMode.CHORDS) -> {
                val nextQuality = ChordQuality.entries[random.nextInt(ChordQuality.entries.size)]
                val voicings = ChordCatalog.generateVoicings(nextKey.rootPitchClass, nextQuality, current.tuning)
                val nextVoicingIdx = if (voicings.isNotEmpty()) random.nextInt(voicings.size) else 0
                _uiState.update {
                    it.copy(
                        keySignature = nextKey,
                        chordQuality = nextQuality,
                        selectedVoicingIndex = nextVoicingIdx,
                        selectedMidi = null,
                        statusMessage = "Randomized: ${nextKey.displayName}${nextQuality.symbolSuffix}",
                    )
                }
            }
            current.destination == AppDestination.EXPLORE && current.workbenchMode == WorkbenchMode.PROGRESSIONS -> {
                val prog = ProgressionCatalog.all[random.nextInt(ProgressionCatalog.all.size)]
                val zone = PositionZone.entries[random.nextInt(PositionZone.entries.size)]
                _uiState.update {
                    it.copy(
                        keySignature = nextKey,
                        selectedProgressionId = prog.id,
                        positionZone = zone,
                        activeProgressionStep = 0,
                        selectedMidi = null,
                        statusMessage = "Randomized: ${prog.name} in ${nextKey.displayName} (${zone.displayName})",
                    )
                }
            }
            current.destination == AppDestination.DRILL -> {
                if (current.drillSubTab == DrillSubTab.MASTERY) {
                    if (current.masteryRound?.feedback != null) advanceMastery()
                    else _uiState.update { it.copy(statusMessage = "Answer or reveal the current mastery question first.") }
                } else {
                    _uiState.update { it.copy(keySignature = nextKey) }
                    if (current.drillSubTab == DrillSubTab.EAR_TRAINING) generateNextEarQuestion(autoPlay = true)
                    else generateNextDrill()
                }
            }
            else -> {
                val nextScale = ScaleType.entries[random.nextInt(ScaleType.entries.size)]
                val system = if (nextScale.intervals.size == 7 && random.nextBoolean()) {
                    PositionSystem.THREE_NPS
                } else {
                    PositionSystem.CAGED
                }
                val positions = ScaleCatalog.generatePositions(nextKey.rootPitchClass, nextScale, current.tuning)
                    .filter { it.system == system }
                val nextPosIdx = if (positions.isNotEmpty()) random.nextInt(positions.size) else 0
                _uiState.update {
                    it.copy(
                        keySignature = nextKey,
                        scaleType = nextScale,
                        lessonFretRange = null,
                        positionSystem = system,
                        selectedPositionIndex = nextPosIdx,
                        selectedMidi = null,
                        statusMessage = "Randomized: ${nextKey.displayName} ${nextScale.displayName}",
                    )
                }
            }
        }
    }

    fun onFretTapped(stringIndex: Int, fret: Int) {
        val state = _uiState.value
        if (state.destination == AppDestination.DRILL && state.drillSubTab == DrillSubTab.MASTERY) {
            answerMasteryPosition(FretPosition(stringIndex, fret))
            return
        }
        if (state.destination == AppDestination.DRILL &&
            ((state.drillSubTab == DrillSubTab.SIGHT_READING && state.drillAnsweredOption == null) ||
                (state.drillSubTab == DrillSubTab.EAR_TRAINING && state.earAnsweredOption == null))) return
        val effectiveTuning = if (state.destination == AppDestination.SHEET) state.activeSheetPiece.tuning else state.tuning
        if (stringIndex !in effectiveTuning.openStringMidi.indices || fret !in 0..15) return
        val midi = effectiveTuning.midiAt(stringIndex, fret)
        _uiState.update {
            it.copy(
                selectedMidi = midi,
                selectedStringIndex = stringIndex,
                selectedFret = fret,
            )
        }
        if (state.audioEnabled) {
            audioPlayer.pluckNote(midi)
        }
    }

    fun onStaffNoteTapped(midi: Int) {
        val state = _uiState.value
        if (state.destination == AppDestination.DRILL &&
            (state.drillSubTab == DrillSubTab.MASTERY ||
                (state.drillSubTab == DrillSubTab.SIGHT_READING && state.drillAnsweredOption == null) ||
                (state.drillSubTab == DrillSubTab.EAR_TRAINING && state.earAnsweredOption == null))) return
        val effectiveTuning = if (state.destination == AppDestination.SHEET) state.activeSheetPiece.tuning else state.tuning
        val positions = effectiveTuning.findPositionsForMidi(midi)
        val first = positions.minByOrNull { it.fret }
        _uiState.update {
            it.copy(
                selectedMidi = midi,
                selectedStringIndex = first?.stringIndex,
                selectedFret = first?.fret,
            )
        }
        if (state.audioEnabled) {
            audioPlayer.pluckNote(midi)
        }
    }

    fun playCurrentSelection(arpeggiate: Boolean = false) {
        val state = _uiState.value
        if (!state.audioEnabled) return
        when {
            state.destination == AppDestination.TODAY -> toggleStarterTaskPlayback()
            state.destination == AppDestination.TUNER -> Unit
            state.destination == AppDestination.LESSONS && state.lessonsSubTab == LessonsSubTab.CURRICULUM -> toggleLessonExercisePlayback()
            state.destination == AppDestination.SHEET -> toggleSheetPlayback()
            state.destination == AppDestination.DRILL && state.drillSubTab == DrillSubTab.MASTERY -> hearMasteryAnswer()
            state.destination == AppDestination.DRILL && state.drillSubTab == DrillSubTab.RHYTHM -> toggleRhythmPlayback()
            state.destination == AppDestination.DRILL && state.drillSubTab == DrillSubTab.SIGHT_READING -> hearDrillPitch()
            state.destination == AppDestination.DRILL && state.drillSubTab == DrillSubTab.EAR_TRAINING -> playEarPrompt()
            state.destination == AppDestination.CHORDS ||
                (state.destination == AppDestination.EXPLORE && state.workbenchMode == WorkbenchMode.CHORDS) -> {
                stopPlayback()
                val notes = state.activeChordVoicing.soundedNotes(state.tuning, state.keySignature).map { it.midi }
                audioPlayer.playChord(notes, arpeggiate = arpeggiate)
            }
            state.destination == AppDestination.EXPLORE && state.workbenchMode == WorkbenchMode.PROGRESSIONS -> {
                toggleProgressionPlayback()
            }
            else -> {
                stopPlayback()
                val notes = state.activeFretboardNotes
                    .sortedBy { it.midi }
                    .map { it.midi }
                    .distinct()
                    .take(14)
                val stepMs = (60_000L / state.bpm / 2).coerceIn(180L, 650L)
                audioPlayer.playSequence(notes, noteDurationMs = stepMs) { activeMidi ->
                    _uiState.update { it.copy(selectedMidi = activeMidi) }
                }
            }
        }
    }

    fun toggleProgressionPlayback() {
        if (_uiState.value.isPlayingProgression) {
            stopPlayback()
            return
        }
        stopPlayback()
        _uiState.update { it.copy(isPlayingProgression = true) }
        progressionJob = viewModelScope.launch {
            var step = _uiState.value.activeProgressionStep
            while (isActive && _uiState.value.isPlayingProgression) {
                val state = _uiState.value
                val chords = state.resolvedProgression.chords
                if (chords.isEmpty()) break
                val idx = step % chords.size
                val chord = chords[idx]
                _uiState.update { it.copy(activeProgressionStep = idx) }
                if (state.audioEnabled) {
                    audioPlayer.playChord(chord.voicing.soundedNotes(state.tuning, state.keySignature).map { it.midi })
                }
                val beatMs = (60_000L / state.bpm).coerceIn(300L, 1500L)
                delay(beatMs * chord.beats)
                step++
            }
        }
    }

    // --- Sheet Music Play-Along & Ingestion ---

    fun selectSheetPiece(pieceId: String) {
        stopPlayback()
        val piece = _uiState.value.sheetPieces.firstOrNull { it.id == pieceId } ?: return
        _uiState.update {
            it.copy(
                selectedSheetId = piece.id,
                sheetNoteIndex = 0,
                sheetBpm = piece.defaultBpm,
                selectedMidi = piece.notes.firstOrNull()?.pitches?.singleOrNull()?.midi,
                selectedStringIndex = null, selectedFret = null,
            )
        }
    }

    fun selectSheetTuning(tuning: GuitarTuning) {
        stopPlayback()
        _uiState.update { state ->
            val changed = state.activeSheetPiece.reFinger(tuning)
            state.copy(sheetPieces = state.sheetPieces.map { if (it.id == changed.id) changed else it },
                selectedStringIndex = null, selectedFret = null)
        }
    }

    fun updateSheetBpm(bpm: Int) {
        if (_uiState.value.isPlayingSheet) stopPlayback()
        _uiState.update { it.copy(sheetBpm = bpm.coerceIn(30, 180)) }
    }

    fun toggleSheetLoop() {
        _uiState.update { it.copy(sheetLoopEnabled = !it.sheetLoopEnabled) }
    }

    fun stepSheetNote(delta: Int) {
        stopPlayback()
        val piece = _uiState.value.activeSheetPiece
        if (piece.notes.isEmpty()) return
        val nextIdx = (_uiState.value.sheetNoteIndex + delta).coerceIn(0, piece.notes.lastIndex)
        val ev = piece.notes[nextIdx]
        _uiState.update { it.copy(sheetNoteIndex = nextIdx, selectedMidi = ev.pitches.singleOrNull()?.midi,
            selectedStringIndex = null, selectedFret = null) }
        if (_uiState.value.audioEnabled && !ev.isRest) {
            audioPlayer.playTimedPitches(ev.pitches.map { pitch ->
                pitch.midi to piece.attackDurationMs(nextIdx, pitch, _uiState.value.sheetBpm)
            })
        }
    }

    fun toggleSheetPlayback() {
        if (_uiState.value.isPlayingSheet) {
            stopPlayback()
            return
        }
        if (_uiState.value.activeSheetPiece.notes.isEmpty()) return
        stopPlayback()
        _uiState.update { it.copy(isPlayingSheet = true) }
        sheetPlaybackJob = viewModelScope.launch {
            var idx = _uiState.value.sheetNoteIndex
            var firstFrame = true
            while (isActive && _uiState.value.isPlayingSheet) {
                val state = _uiState.value
                val piece = state.activeSheetPiece
                val notes = piece.notes
                if (notes.isEmpty()) break
                if (idx >= notes.size) {
                    if (state.sheetLoopEnabled) {
                        idx = 0
                        firstFrame = true
                    } else {
                        _uiState.update { it.copy(isPlayingSheet = false) }
                        break
                    }
                }
                val ev = notes[idx]
                _uiState.update { it.copy(sheetNoteIndex = idx, selectedMidi = ev.pitches.singleOrNull()?.midi,
                    selectedStringIndex = null, selectedFret = null) }
                if (state.audioEnabled) {
                    // Starting in the middle of a held voice must sound its
                    // remaining duration. Subsequent held frames never reattack.
                    val attacks = if (firstFrame) ev.pitches else ev.attacks
                    if (attacks.isNotEmpty()) audioPlayer.playTimedPitches(attacks.map { pitch ->
                        pitch.midi to piece.attackDurationMs(idx, pitch, state.sheetBpm)
                    })
                }
                firstFrame = false
                delay(piece.eventDurationMs(idx, state.sheetBpm))
                idx++
            }
        }
    }

    private fun acceptImportedSheet(parsed: SheetPiece): Boolean {
        if (parsed.notes.none { !it.isRest }) {
            _uiState.update { it.copy(statusMessage = "No playable notes found in sheet music") }
            return false
        }
        stopPlayback()
        _uiState.update { state ->
            state.copy(
                sheetPieces = listOf(parsed) + state.sheetPieces.filterNot { it.id == parsed.id },
                selectedSheetId = parsed.id,
                sheetNoteIndex = 0,
                sheetBpm = parsed.defaultBpm,
                selectedMidi = parsed.notes.firstOrNull()?.pitches?.singleOrNull()?.midi,
                selectedStringIndex = null, selectedFret = null,
                statusMessage = "Imported '${parsed.title}' (${parsed.notes.count { !it.isRest }} sounding events)",
            )
        }
        return true
    }

    // Deterministic synchronous entry for pure/JVM callers and regression tests.
    fun importSheetMusic(content: String, fileName: String = "Imported Sheet"): Boolean = try {
        acceptImportedSheet(SheetMusicImporter.parseAuto(content, fileName))
    } catch (error: Exception) {
        reportSheetImportError(error.message ?: "Invalid score.")
        false
    }

    /** UI entry: parsing, polyphonic assignment and validation stay off the
     * main thread. Publish only a successfully parsed complete piece. */
    suspend fun importSheetMusicAsync(content: String, fileName: String = "Imported Sheet"): Boolean = try {
        val parsed = withContext(Dispatchers.Default) { SheetMusicImporter.parseAuto(content, fileName) }
        acceptImportedSheet(parsed)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        reportSheetImportError(error.message ?: "Invalid score.")
        false
    }

    fun reportSheetImportError(message: String) {
        _uiState.update { it.copy(statusMessage = "Sheet import: $message") }
    }

    fun stopPlayback() {
        lessonPlaybackGeneration++
        rhythmSessionId++
        lastRhythmPulseNanos = -1L
        progressionJob?.cancel()
        progressionJob = null
        sheetPlaybackJob?.cancel()
        sheetPlaybackJob = null
        lessonPlaybackJob?.cancel()
        lessonPlaybackJob = null
        rhythmJob?.cancel()
        rhythmJob = null
        starterPlaybackJob?.cancel()
        starterPlaybackJob = null
        audioPlayer.stopAll()
        _uiState.update {
            it.copy(
                isPlayingProgression = false,
                isPlayingSheet = false,
                isPlayingLessonExercise = false,
                isPlayingRhythm = false,
                isPlayingStarterTask = false,
                starterCountInRemaining = 0,
            )
        }
    }

    // --- Rhythm & Metronome Drill ---

    private fun applyRhythmConfigChange(update: (GuitarTrainerUiState) -> GuitarTrainerUiState) {
        val wasRunning = _uiState.value.isPlayingRhythm
        if (wasRunning) {
            stopPlayback()
        }
        rhythmWindowCount = 0
        rhythmWindowOnBeat = 0
        _uiState.update { state ->
            val updated = update(state)
            updated.copy(rhythmCurrentStep = 0, rhythmMeasuresCompleted = 0)
        }
        if (wasRunning) {
            startRhythmSession()
        }
    }

    fun selectRhythmBpm(bpm: Int) {
        applyRhythmConfigChange { it.copy(rhythmBpm = RhythmTrainer.clampBpm(bpm)) }
    }

    fun selectRhythmTempoUnit(tempoUnit: TempoUnit) {
        applyRhythmConfigChange { state ->
            val allowed = if (state.rhythmTimeSignature.isCompound) tempoUnit else TempoUnit.QUARTER
            state.copy(rhythmTempoUnit = allowed)
        }
    }

    fun selectRhythmTimeSignature(timeSignature: TimeSignature) {
        applyRhythmConfigChange { state ->
            val nextUnit = if (timeSignature.isCompound) state.rhythmTempoUnit else TempoUnit.QUARTER
            state.copy(rhythmTimeSignature = timeSignature, rhythmTempoUnit = nextUnit)
        }
    }

    fun selectRhythmSevenEightGrouping(grouping: SevenEightGrouping) {
        applyRhythmConfigChange { it.copy(rhythmSevenEightGrouping = grouping) }
    }

    fun selectRhythmSubdivision(subdivision: RhythmSubdivision) {
        applyRhythmConfigChange { it.copy(rhythmSubdivision = subdivision) }
    }

    fun toggleRhythmAccentDownbeat() {
        _uiState.update { it.copy(rhythmAccentDownbeat = !it.rhythmAccentDownbeat) }
    }

    fun toggleRhythmPlayback() {
        if (_uiState.value.isPlayingRhythm) {
            stopPlayback()
            return
        }
        stopPlayback()
        startRhythmSession()
    }

    private fun startRhythmSession() {
        val sessionId = ++rhythmSessionId
        lastRhythmPulseNanos = -1L
        val config = _uiState.value
        val timeSignature = config.rhythmTimeSignature
        val subdivision = config.rhythmSubdivision
        val tempoUnit = config.rhythmTempoUnit
        val bpm = config.rhythmBpm
        val grouping = config.rhythmSevenEightGrouping
        val totalSteps = RhythmTrainer.totalStepsPerMeasure(timeSignature, subdivision)
        val stepNanos = RhythmTrainer.stepIntervalNanos(bpm, timeSignature, subdivision, tempoUnit)
        val groupAccents = RhythmTrainer.groupAccentUnits(timeSignature, grouping)

        _uiState.update {
            it.copy(
                isPlayingRhythm = true,
                rhythmCurrentStep = 0,
                rhythmMeasuresCompleted = 0,
            )
        }
        rhythmJob = viewModelScope.launch {
            var step = 0L
            var nextDeadlineNanos = rhythmClock.nowNanos()

            while (isActive && sessionId == rhythmSessionId && _uiState.value.isPlayingRhythm) {
                var nowNanos = rhythmClock.nowNanos()

                // If the scheduled tick already expired (multi-step wakeup delay), skip expired ticks
                // and advance step index, deadline, and tap anchor together without playing stale accents.
                if (nowNanos >= nextDeadlineNanos + stepNanos) {
                    val skipped = RhythmTrainer.advanceSchedule(
                        currentStep = step,
                        currentDeadlineNanos = nextDeadlineNanos,
                        nowNanos = nowNanos,
                        stepIntervalNanos = stepNanos,
                        stepsPerMeasure = totalSteps,
                    )
                    step = skipped.nextStep
                    nextDeadlineNanos = skipped.nextDeadlineNanos
                    val subOffset = step % subdivision.stepsPerUnit
                    lastRhythmPulseNanos = nextDeadlineNanos - (subOffset * stepNanos)
                    val waitMs = ((nextDeadlineNanos - rhythmClock.nowNanos()) / RhythmTrainer.NANOS_PER_MS).coerceAtLeast(1L)
                    delay(waitMs)
                    continue
                }

                val normalized = if (totalSteps > 0) (step % totalSteps).toInt() else 0
                val isDown = RhythmTrainer.isDownbeat(normalized, timeSignature, subdivision)
                val isPulse = RhythmTrainer.isUnitPulse(normalized, subdivision)
                val unitNumber = RhythmTrainer.currentUnitNumber(normalized, timeSignature, subdivision)
                val isGroupAccent = isPulse && unitNumber in groupAccents
                val accentDown = _uiState.value.rhythmAccentDownbeat
                val measuresCompleted = if (totalSteps > 0) step / totalSteps else 0L

                if (isPulse) {
                    lastRhythmPulseNanos = nextDeadlineNanos
                } else if (lastRhythmPulseNanos <= 0L) {
                    val subOffset = step % subdivision.stepsPerUnit
                    lastRhythmPulseNanos = nextDeadlineNanos - (subOffset * stepNanos)
                }

                _uiState.update { current ->
                    current.copy(
                        rhythmCurrentStep = normalized,
                        rhythmMeasuresCompleted = measuresCompleted.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                    )
                }
                if (_uiState.value.audioEnabled) {
                    val accent = (isDown && accentDown) || (isGroupAccent && !isDown && accentDown)
                    audioPlayer.playMetronomeClick(accent = accent, isBeat = isPulse)
                }

                // Advance deadline and musical step index together along the absolute monotonic timeline.
                nowNanos = rhythmClock.nowNanos()
                val advance = RhythmTrainer.advanceSchedule(
                    currentStep = step,
                    currentDeadlineNanos = nextDeadlineNanos,
                    nowNanos = nowNanos,
                    stepIntervalNanos = stepNanos,
                    stepsPerMeasure = totalSteps,
                )
                step = advance.nextStep
                nextDeadlineNanos = advance.nextDeadlineNanos
                if (advance.skippedSteps > 0L) {
                    val subOffset = step % subdivision.stepsPerUnit
                    lastRhythmPulseNanos = nextDeadlineNanos - (subOffset * stepNanos)
                }
                val waitMs = ((nextDeadlineNanos - rhythmClock.nowNanos()) / RhythmTrainer.NANOS_PER_MS).coerceAtLeast(1L)
                delay(waitMs)
            }
        }
    }

    fun tapRhythmTempo(nowMs: Long = System.currentTimeMillis()) {
        if (rhythmTapTimesMs.isNotEmpty() && nowMs - rhythmTapTimesMs.last() > RhythmTrainer.MAX_TAP_GAP_MS) {
            rhythmTapTimesMs.clear()
        }
        rhythmTapTimesMs.add(nowMs)
        if (rhythmTapTimesMs.size > RhythmTrainer.MAX_RETAINED_TAPS) {
            rhythmTapTimesMs.removeAt(0)
        }
        val result = RhythmTrainer.evaluateTapTempo(rhythmTapTimesMs)
        if (result != null) {
            selectRhythmBpm(result.bpm)
            _uiState.update {
                it.copy(
                    rhythmTapFeedback = "Tap tempo set to ${result.bpm} BPM (${result.intervalCount} intervals)",
                )
            }
        } else {
            _uiState.update { it.copy(rhythmTapFeedback = "Keep tapping to calculate tempo…") }
        }
    }

    fun tapRhythmBeat(nowNanos: Long = rhythmClock.nowNanos()) {
        val state = _uiState.value
        if (!state.isPlayingRhythm || lastRhythmPulseNanos <= 0L) {
            _uiState.update {
                it.copy(rhythmTapFeedback = "Start the metronome first to score taps against the scheduled pulse.")
            }
            return
        }
        val pulseNanos = RhythmTrainer.unitIntervalNanos(
            bpm = state.rhythmBpm,
            timeSignature = state.rhythmTimeSignature,
            tempoUnit = state.rhythmTempoUnit,
        )
        val offsetMs = RhythmTrainer.measurePulseTimingOffsetMs(nowNanos, lastRhythmPulseNanos, pulseNanos)
        val onBeat = RhythmTrainer.isOnBeat(offsetMs)
        val label = RhythmTrainer.timingOffsetLabel(offsetMs)
        val tapCountWindow = ++rhythmWindowCount
        if (onBeat) rhythmWindowOnBeat++
        _uiState.update {
            it.copy(
                rhythmTapCount = it.rhythmTapCount + 1,
                rhythmOnBeatCount = if (onBeat) it.rhythmOnBeatCount + 1 else it.rhythmOnBeatCount,
                rhythmTapFeedback = label,
            )
        }
        if (tapCountWindow >= 8) {
            val windowHits = rhythmWindowOnBeat
            rhythmWindowCount = 0
            rhythmWindowOnBeat = 0
            val pct = (windowHits * 100) / 8
            val ts = state.rhythmTimeSignature
            // Only true compound meter (6/8) maps to TIME.COMPOUND; asymmetric 5/4 & 7/8 stay distinct from compound.
            val skillId = if (ts.isCompound) "TIME.COMPOUND" else "TIME.PULSE"
            val meterKind = when {
                ts.isCompound -> "Compound"
                ts.isAsymmetric -> "Asymmetric"
                else -> "Simple"
            }
            viewModelScope.launch {
                repository.recordPracticeLog(
                    mode = "Drill",
                    summary = "[skill:$skillId] $meterKind rhythm tap window (${ts.label} · ${state.rhythmBpm} BPM · $windowHits/8)",
                    scorePercent = pct,
                )
            }
        }
    }

    fun resetRhythmDrill() {
        val wasRunning = _uiState.value.isPlayingRhythm
        stopPlayback()
        rhythmTapTimesMs.clear()
        lastRhythmPulseNanos = -1L
        rhythmWindowCount = 0
        rhythmWindowOnBeat = 0
        _uiState.update {
            it.copy(
                rhythmCurrentStep = 0,
                rhythmMeasuresCompleted = 0,
                rhythmTapFeedback = null,
                rhythmOnBeatCount = 0,
                rhythmTapCount = 0,
            )
        }
        if (wasRunning) {
            startRhythmSession()
        }
    }

    // --- Lessons ---

    fun updateLessonSearch(query: String) {
        _uiState.update { it.copy(lessonSearchQuery = query) }
    }

    fun selectLessonTier(tier: LessonTier?) {
        _uiState.update { it.copy(selectedLessonTier = tier) }
    }

    fun selectLesson(lessonId: String) {
        if (LessonCatalog.allLessons.none { it.id == lessonId }) return
        stopPlayback()
        _uiState.update {
            it.copy(
                selectedLessonId = lessonId,
                lessonExerciseStepIndex = 0,
                lessonPracticeBpm = null,
                activeQuizSelections = emptyMap(),
                quizSubmitted = false,
            )
        }
    }

    fun loadLessonIntoWorkbench(lesson: Lesson) {
        stopPlayback()
        val p = lesson.preset
        val targetDest = when (p.mode) {
            WorkbenchMode.CHORDS -> AppDestination.CHORDS
            else -> AppDestination.EXPLORE
        }
        _uiState.update {
            it.copy(
                destination = targetDest,
                workbenchMode = p.mode,
                tuning = p.tuning,
                lessonFretRange = p.fretRange,
                positionZone = PositionZone.OPEN,
                keySignature = p.keySignature,
                scaleType = p.scaleType,
                positionSystem = if (p.positionIndex == 0) PositionSystem.FULL_NECK
                else if (p.positionIndex >= 6) PositionSystem.THREE_NPS
                else PositionSystem.CAGED,
                selectedPositionIndex = when {
                    p.positionIndex == 0 -> 0
                    p.positionIndex >= 6 -> (p.positionIndex - 6).coerceAtLeast(0)
                    else -> (p.positionIndex - 1).coerceAtLeast(0)
                },
                chordQuality = p.chordQuality,
                selectedVoicingIndex = 0,
                selectedProgressionId = p.progressionId,
                activeProgressionStep = 0,
                selectedMidi = null,
                selectedStringIndex = null,
                selectedFret = null,
                statusMessage = "Loaded Lesson ${lesson.number}: ${lesson.title}",
            )
        }
    }

    fun selectRightHandStyle(style: RightHandStyle) {
        if (_uiState.value.rightHandStyle == style) return
        stopPlayback()
        _uiState.update { it.copy(rightHandStyle = style, lessonExerciseStepIndex = 0) }
        persistRightHandStyle(style)
    }

    fun updateLessonPracticeBpm(bpm: Int) {
        if (_uiState.value.isPlayingLessonExercise) stopPlayback()
        _uiState.update { it.copy(lessonPracticeBpm = bpm.coerceIn(30, 160)) }
    }

    fun previewLessonPitch(midi: Int) {
        val state = _uiState.value
        if (!state.audioEnabled || state.activeLessonExercise.steps.none { step -> step.tones.any { it.midi == midi } }) return
        stopPlayback()
        audioPlayer.pluckNote(midi)
    }

    private fun playLessonStep(step: LessonExerciseStep) {
        if (!_uiState.value.audioEnabled || step.tones.isEmpty()) return
        val state = _uiState.value
        val duration = (60_000.0 / (state.lessonPracticeBpm ?: state.activeLessonExercise.bpm).coerceIn(30, 240) * step.durationBeats).toLong().coerceAtLeast(1)
        audioPlayer.playTimedPitches(step.tones.map { it.midi to duration })
    }

    fun selectLessonExerciseStep(index: Int, play: Boolean = true) {
        stopPlayback()
        val exercise = _uiState.value.activeLessonExercise
        if (exercise.steps.isEmpty()) return
        val chosen = index.coerceIn(0, exercise.steps.lastIndex)
        _uiState.update { it.copy(lessonExerciseStepIndex = chosen) }
        if (play) playLessonStep(exercise.steps[chosen])
    }

    fun toggleLessonExercisePlayback() {
        if (_uiState.value.isPlayingLessonExercise) {
            stopPlayback()
            return
        }
        val exercise = _uiState.value.activeLessonExercise
        if (!_uiState.value.audioEnabled || exercise.steps.isEmpty()) return
        stopPlayback()
        _uiState.update { it.copy(isPlayingLessonExercise = true, lessonExerciseStepIndex = 0) }
        val generation = lessonPlaybackGeneration
        lessonPlaybackJob = viewModelScope.launch {
            try {
                for ((index, step) in exercise.steps.withIndex()) {
                    if (!isActive) break
                    _uiState.update { it.copy(lessonExerciseStepIndex = index) }
                    playLessonStep(step)
                    delay((60_000.0 / (_uiState.value.lessonPracticeBpm ?: exercise.bpm).coerceIn(30, 240) * step.durationBeats).toLong().coerceAtLeast(1))
                }
            } finally {
                if (generation == lessonPlaybackGeneration) _uiState.update { it.copy(isPlayingLessonExercise = false) }
            }
        }
    }

    /** Route a lesson to the corresponding ear or sight-reading practice
     * without inheriting a previously selected tuning or key. */
    fun startLessonDrill(lesson: Lesson, earMode: EarTrainingMode? = null) {
        stopPlayback()
        val beginner = lesson.tier == LessonTier.BEGINNER
        _uiState.update {
            it.copy(
                destination = AppDestination.DRILL,
                tuning = lesson.preset.tuning,
                keySignature = lesson.preset.keySignature,
                drillSubTab = if (earMode == null) DrillSubTab.SIGHT_READING else DrillSubTab.EAR_TRAINING,
                earTrainingMode = earMode ?: it.earTrainingMode,
                earDifficulty = when (lesson.tier) {
                    LessonTier.BEGINNER -> EarTrainingDifficulty.BEGINNER
                    LessonTier.EARLY_INTERMEDIATE, LessonTier.INTERMEDIATE -> EarTrainingDifficulty.INTERMEDIATE
                    else -> EarTrainingDifficulty.ADVANCED
                },
                lessonDrillRange = lesson.preset.fretRange ?: if (beginner) 0..4 else if (lesson.tier == LessonTier.EARLY_INTERMEDIATE) 0..7 else 0..12,
                lessonDrillPitchClasses = if (beginner) lesson.preset.scaleType.intervals.map { (lesson.preset.keySignature.rootPitchClass + it) % 12 }.toSet() else null,
                lessonFretRange = null,
                selectedMidi = null,
                selectedStringIndex = null,
                selectedFret = null,
                statusMessage = "Practice: ${lesson.title}",
            )
        }
        if (earMode == null) generateNextDrill() else generateNextEarQuestion(autoPlay = false)
    }

    fun resetLessonQuiz() {
        _uiState.update { it.copy(activeQuizSelections = emptyMap(), quizSubmitted = false) }
    }

    fun selectQuizOption(questionIndex: Int, optionIndex: Int) {
        val state = _uiState.value
        if (state.quizSubmitted || questionIndex !in state.activeLesson.quizQuestions.indices ||
            optionIndex !in state.activeLesson.quizQuestions[questionIndex].options.indices) return
        _uiState.update {
            it.copy(activeQuizSelections = it.activeQuizSelections + (questionIndex to optionIndex))
        }
    }

    fun submitLessonQuiz() {
        val lesson = _uiState.value.activeLesson
        val selections = _uiState.value.activeQuizSelections
        if (_uiState.value.quizSubmitted) return
        if (lesson.quizQuestions.indices.any { it !in selections }) {
            _uiState.update { it.copy(statusMessage = "Answer every question before submitting.") }
            return
        }
        val total = lesson.quizQuestions.size.coerceAtLeast(1)
        val correct = lesson.quizQuestions.indices.count { i ->
            selections[i] == lesson.quizQuestions[i].correctIndex
        }
        val scorePercent = (correct * 100) / total
        _uiState.update {
            it.copy(
                quizSubmitted = true,
                statusMessage = "Lesson ${lesson.number} quiz: $correct/$total ($scorePercent%)" + if (scorePercent >= 80) " · Complete" else " · Review and retry",
            )
        }
        viewModelScope.launch {
            if (scorePercent >= 80) repository.recordLessonCompletion(lesson.id, scorePercent)
            val skillTag = SkillGraph.skillIdForLesson(lesson.id)?.let { "[skill:$it] " }.orEmpty()
            repository.recordPracticeLog(
                mode = "Lesson",
                summary = "${skillTag}Lesson ${lesson.number}: ${lesson.title}",
                scorePercent = scorePercent,
            )
        }
    }

    // --- Ear Training ---

    fun selectEarTrainingMode(mode: EarTrainingMode) {
        _uiState.update { it.copy(earTrainingMode = mode) }
        generateNextEarQuestion(autoPlay = true)
    }

    fun selectEarDifficulty(difficulty: EarTrainingDifficulty) {
        _uiState.update { it.copy(earDifficulty = difficulty) }
        generateNextEarQuestion(autoPlay = false)
    }

    fun generateNextEarQuestion(autoPlay: Boolean = true) {
        val state = _uiState.value
        val q = EarTrainingEngine.generateQuestion(
            mode = state.earTrainingMode,
            keySignature = state.keySignature,
            tuning = state.tuning,
            random = random,
            difficulty = state.earDifficulty,
        )
        _uiState.update {
            it.copy(
                currentEarQuestion = q,
                earAnsweredOption = null,
                selectedMidi = null,
            )
        }
        if (autoPlay && state.audioEnabled) {
            playEarPrompt()
        }
    }

    fun playEarPrompt(arpeggiateChord: Boolean = false) {
        val state = _uiState.value
        val q = state.currentEarQuestion ?: return
        if (!state.audioEnabled) return
        stopPlayback()
        if (q.isChord) {
            audioPlayer.playChord(q.midiSequence, arpeggiate = arpeggiateChord)
        } else {
            audioPlayer.playSequence(q.midiSequence, noteDurationMs = 360L)
        }
    }

    fun answerEarQuestion(option: String) {
        val state = _uiState.value
        val q = state.currentEarQuestion ?: return
        if (state.earAnsweredOption != null || option !in q.options) return

        val isCorrect = option == q.correctAnswer
        val nextTotal = state.earTotalCount + 1
        val nextCorrect = state.earCorrectCount + if (isCorrect) 1 else 0
        val nextStreak = if (isCorrect) state.earStreak + 1 else 0
        val scopeKey = "${q.mode.name}|${state.earDifficulty.name}|${state.keySignature.name}|${state.tuning.name}"
        val (prevWCount, prevWHits) = earWindows[scopeKey] ?: (0 to 0)
        val wCount = prevWCount + 1
        val wHits = prevWHits + if (isCorrect) 1 else 0

        _uiState.update {
            it.copy(
                earAnsweredOption = option,
                earTotalCount = nextTotal,
                earCorrectCount = nextCorrect,
                earStreak = nextStreak,
                statusMessage = if (isCorrect) "Correct! ${q.correctAnswer}" else "Answer: ${q.correctAnswer}",
            )
        }

        if (wCount >= 5) {
            earWindows.remove(scopeKey)
            val pct = (wHits * 100) / 5
            viewModelScope.launch {
                repository.recordPracticeLog(
                    mode = "Ear Training",
                    summary = "[skill:EAR.DEGREE] ${q.mode.label} (${state.earDifficulty.label} · ${state.keySignature.displayName} · $wHits/5)",
                    scorePercent = pct,
                )
            }
        } else {
            earWindows[scopeKey] = wCount to wHits
        }
    }

    // --- Interactive Sight-Reading & Fretboard Drill ---

    fun generateNextDrill() {
        val state = _uiState.value
        val range = state.lessonDrillRange ?: 0..12
        val pitchClasses = state.lessonDrillPitchClasses
        val candidates = state.tuning.openStringMidi.indices.flatMap { string ->
            range.filter { fret -> pitchClasses == null || state.tuning.midiAt(string, fret) % 12 in pitchClasses }
                .map { fret -> FretPosition(string, fret) }
        }
        val target = candidates.randomOrNull(random) ?: FretPosition(0, range.first)
        val stringIdx = target.stringIndex
        val fret = target.fret
        val midi = state.tuning.midiAt(stringIdx, fret)
        val correctName = NoteSpelling.spellPitchClass(midi % 12, state.keySignature)

        val distractors = mutableSetOf(correctName)
        while (distractors.size < 4) {
            val candidatePc = random.nextInt(12)
            distractors += NoteSpelling.spellPitchClass(candidatePc, state.keySignature)
        }
        val options = distractors.shuffled(random)
        val promptType = if (random.nextBoolean()) {
            DrillPromptType.FIND_STAFF_NOTE
        } else {
            DrillPromptType.FIND_FRET_NOTE
        }

        _uiState.update {
            it.copy(
                currentDrill = DrillQuestion(
                    targetMidi = midi,
                    targetStringIndex = stringIdx,
                    targetFret = fret,
                    correctNoteName = correctName,
                    options = options,
                    promptType = promptType,
                ),
                drillAnsweredOption = null,
                selectedMidi = null,
                selectedStringIndex = null,
                selectedFret = null,
            )
        }
    }

    fun answerDrill(option: String) {
        val state = _uiState.value
        val drill = state.currentDrill ?: return
        if (state.drillAnsweredOption != null || option !in drill.options) return

        val isCorrect = option == drill.correctNoteName
        val nextTotal = state.drillTotalCount + 1
        val nextCorrect = state.drillCorrectCount + if (isCorrect) 1 else 0
        val nextStreak = if (isCorrect) state.drillStreak + 1 else 0
        val skillId = if (drill.promptType == DrillPromptType.FIND_STAFF_NOTE) "READ.POS1" else "FRET.NAV"
        val scopeKey = "$skillId|${state.tuning.name}|${state.keySignature.name}|${state.lessonDrillRange}"
        val (prevWCount, prevWHits) = drillWindows[scopeKey] ?: (0 to 0)
        val wCount = prevWCount + 1
        val wHits = prevWHits + if (isCorrect) 1 else 0

        if (state.audioEnabled) {
            audioPlayer.pluckNote(drill.targetMidi)
        }

        _uiState.update {
            it.copy(
                drillAnsweredOption = option,
                selectedMidi = drill.targetMidi,
                selectedStringIndex = drill.targetStringIndex,
                selectedFret = drill.targetFret,
                drillTotalCount = nextTotal,
                drillCorrectCount = nextCorrect,
                drillStreak = nextStreak,
                statusMessage = if (isCorrect) "Correct! ${drill.correctNoteName}" else "It was ${drill.correctNoteName}",
            )
        }

        if (wCount >= 5) {
            drillWindows.remove(scopeKey)
            val pct = (wHits * 100) / 5
            viewModelScope.launch {
                repository.recordPracticeLog(
                    mode = "Drill",
                    summary = "[skill:$skillId] ${drill.promptType.label} (${state.keySignature.displayName} key · $wHits/5)",
                    scorePercent = pct,
                )
            }
        } else {
            drillWindows[scopeKey] = wCount to wHits
        }
    }

    fun hearDrillPitch() {
        val state = _uiState.value
        val question = state.currentDrill ?: return
        if (state.audioEnabled) {
            stopPlayback()
            audioPlayer.pluckNote(question.targetMidi)
        }
    }

    // --- Exact-pitch fretboard mastery ---

    private fun defaultMasteryConfig(): MasteryConfig = MasteryConfig(
        tuning = _uiState.value.tuning, keySignature = _uiState.value.keySignature,
    )

    fun startMastery(config: MasteryConfig = defaultMasteryConfig()): Boolean {
        val scopeCards = _uiState.value.cardsForScope(config)
        val round = try {
            FretboardMastery.start(config, random, persistentCards = scopeCards, nowMs = System.currentTimeMillis())
        } catch (error: IllegalArgumentException) {
            _uiState.update { it.copy(statusMessage = error.message ?: "Invalid mastery scope.") }
            return false
        }
        stopPlayback()
        _uiState.update { it.copy(masteryRound = round, selectedMidi = null, selectedStringIndex = null, selectedFret = null) }
        return true
    }

    fun answerMasteryPosition(position: FretPosition) = updateMastery { it.answerPosition(position) }

    fun answerMasteryPitch(midi: Int) = updateMastery { it.answerPitch(midi) }

    fun revealMastery() = updateMastery { it.reveal() }

    private fun updateMastery(action: (MasteryRound) -> MasteryRound) {
        val old = _uiState.value.masteryRound ?: return
        val next = action(old)
        if (next === old) return
        _uiState.update { it.copy(masteryRound = next) }
        val question = old.question
        val feedback = next.feedback
        if (next.answered > old.answered && question != null && feedback != null) {
            val scopeKey = SpacedRepetitionScheduler.scopeKey(next.config)
            val previous = _uiState.value.spacedRepetitionCards.firstOrNull {
                it.scopeKey == scopeKey && it.midi == question.midi
            }
            val updatedCard = SpacedRepetitionScheduler.applyReview(
                previous = previous,
                scopeKey = scopeKey,
                midi = question.midi,
                hit = feedback.outcome == MasteryOutcome.CORRECT,
                nowMs = System.currentTimeMillis(),
            )
            _uiState.update { state ->
                val remaining = state.spacedRepetitionCards.filterNot {
                    it.scopeKey == scopeKey && it.midi == question.midi
                }
                state.copy(spacedRepetitionCards = remaining + updatedCard)
            }
            viewModelScope.launch {
                try {
                    repository.upsertSpacedRepetitionCard(updatedCard)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    _uiState.update { it.copy(statusMessage = "Review scheduled locally, but spaced-repetition state could not be saved.") }
                }
            }
        }
        if (!old.complete && next.complete) {
            viewModelScope.launch {
                try {
                    val skillTag = SkillGraph.skillIdForScopeKey(SpacedRepetitionScheduler.scopeKey(next.config))
                        ?.let { "[skill:$it] " }.orEmpty()
                    repository.recordPracticeLog(
                        mode = "Fretboard Mastery",
                        summary = "${skillTag}${next.config.mode.label} · ${next.config.tuning.displayName} · frets ${next.config.firstFret}–${next.config.lastFret} · ${next.correct}/${next.answered}",
                        scorePercent = next.accuracy,
                    )
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    _uiState.update { it.copy(statusMessage = "Round finished, but practice history could not be saved.") }
                }
            }
        }
    }

    fun advanceMastery() {
        stopPlayback()
        val round = _uiState.value.masteryRound ?: return
        val scopeCards = _uiState.value.cardsForScope(round.config)
        val nowMs = System.currentTimeMillis()
        updateMastery { it.advance(random, persistentCards = scopeCards, nowMs = nowMs) }
    }

    fun hearMasteryAnswer() {
        val state = _uiState.value
        val round = state.masteryRound ?: return
        val question = round.question ?: return
        if (state.audioEnabled && round.feedback != null) {
            stopPlayback()
            audioPlayer.pluckNote(question.midi)
        }
    }

    // --- Today Practice Planner & Deliberate Practice (issue #23) ---

    private fun captureActiveElapsedSeconds(): Int {
        val currentElapsed = _uiState.value.todayElapsedSeconds
        if (sessionActiveStartedNanos <= 0L) return currentElapsed
        val nowNanos = rhythmClock.nowNanos()
        val deltaSec = ((nowNanos - sessionActiveStartedNanos) / 1_000_000_000L).toInt().coerceAtLeast(0)
        if (deltaSec > 0) {
            sessionActiveStartedNanos += deltaSec * 1_000_000_000L
            val total = currentElapsed + deltaSec
            _uiState.update { it.copy(todayElapsedSeconds = total) }
            return total
        }
        return currentElapsed
    }

    private fun startSessionTimer() {
        sessionTimerJob?.cancel()
        if (sessionActiveStartedNanos <= 0L) {
            sessionActiveStartedNanos = rhythmClock.nowNanos()
        }
        sessionTimerJob = viewModelScope.launch {
            while (isActive && _uiState.value.todaySessionStatus == SessionStatus.ACTIVE) {
                delay(5_000L)
                if (_uiState.value.todaySessionStatus == SessionStatus.ACTIVE) {
                    captureActiveElapsedSeconds()
                    persistCurrentTodaySession()
                }
            }
        }
    }

    private fun stopSessionTimer() {
        captureActiveElapsedSeconds()
        sessionActiveStartedNanos = -1L
        sessionTimerJob?.cancel()
        sessionTimerJob = null
    }

    private fun restoreTodaySession(entity: TodaySessionEntity) {
        try {
            val goal = LearnerGoal.entries.firstOrNull { it.name == entity.goal } ?: LearnerGoal.GENERAL_FOUNDATION
            val status = SessionStatus.entries.firstOrNull { it.name == entity.status } ?: SessionStatus.PAUSED
            val restoredSteps = sessionJson.decodeFromString<List<TodayPlanStep>>(entity.stepsJson)

            // Backwards-compatible decode: supports TodaySessionPayload envelope OR legacy plain DeliberatePracticeSession.
            val payload = runCatching {
                sessionJson.decodeFromString<TodaySessionPayload>(entity.deliberateSessionJson)
            }.getOrElse {
                val legacyDeliberate = sessionJson.decodeFromString<DeliberatePracticeSession>(entity.deliberateSessionJson)
                TodaySessionPayload(
                    deliberate = legacyDeliberate,
                    starterConfig = PersistedStarterConfig(selectedTaskId = entity.selectedStarterTaskId),
                )
            }
            val taskId = payload.starterConfig.selectedTaskId.ifBlank { entity.selectedStarterTaskId }
            val task = TodayPracticePlanner.starterTasks.firstOrNull { it.id == taskId }
                ?: TodayPracticePlanner.starterTasks.first()
            if (status == SessionStatus.COMPLETED) {
                completedTodaySessionIds += entity.sessionId
            }
            _uiState.update { current ->
                current.copy(
                    todaySessionId = entity.sessionId,
                    // Never auto-start audio or timer on recovery; restore active sessions as PAUSED.
                    todaySessionStatus = if (status == SessionStatus.ACTIVE) SessionStatus.PAUSED else status,
                    todayGoal = goal,
                    todaySessionMinutes = entity.totalMinutes.coerceIn(TodayPracticePlanner.MIN_CUSTOM_MINUTES, TodayPracticePlanner.MAX_CUSTOM_MINUTES),
                    todaySelectedStarterTaskId = task.id,
                    todayPlanSteps = restoredSteps.ifEmpty { current.todayPlanSteps },
                    todayDeliberateSession = payload.deliberate,
                    todayLearningCycleStage = payload.learningCycleStage,
                    todayLearningCycleOutcomes = payload.learningCycleOutcomes,
                    todayElapsedSeconds = entity.elapsedSeconds.coerceAtLeast(0),
                    todayReflectionNote = entity.reflectionNote,
                    todayRestoredNotice = status == SessionStatus.ACTIVE || status == SessionStatus.PAUSED,
                    todayPersistenceError = null,
                    starterPlayBpm = payload.starterConfig.bpm.coerceIn(task.minBpm, task.maxBpm),
                    starterPlayMode = payload.starterConfig.mode,
                    starterMix = payload.starterConfig.mix,
                    isPlayingStarterTask = false,
                )
            }
        } catch (_: Exception) {
            _uiState.update {
                it.copy(todayPersistenceError = "Saved session could not be restored; started with a clean plan.")
            }
        }
    }

    /**
     * Keeps the hero task, tempo, mode, and proposed plan aligned with recommendation evidence
     * ONLY for a fresh, unmodified proposed session (never overrides user selection or restored/active sessions).
     */
    private fun syncRecommendationIfUnmodified() {
        val state = _uiState.value
        if (hasRestoredTodaySession || state.userSelectedStarterTask || state.todaySessionStatus != SessionStatus.PROPOSED) {
            return
        }
        val rec = state.todayRecommendation
        val task = TodayPracticePlanner.starterTasks.firstOrNull { it.id == rec.taskId } ?: return
        if (state.todaySelectedStarterTaskId == task.id && state.starterPlayBpm == rec.suggestedBpm && state.starterPlayMode == rec.suggestedMode) {
            return
        }
        _uiState.update { current ->
            if (current.userSelectedStarterTask || current.todaySessionStatus != SessionStatus.PROPOSED) return@update current
            val proposed = TodayPracticePlanner.buildPlan(
                goal = current.todayGoal,
                totalMinutes = current.todaySessionMinutes,
                dueReviewCount = current.masteryDueCount,
                nextLessonTitle = current.nextRecommendedLesson?.title,
                starterTask = task,
            )
            current.copy(
                todaySelectedStarterTaskId = task.id,
                starterPlayBpm = rec.suggestedBpm,
                starterPlayMode = rec.suggestedMode,
                starterCurrentCue = task.events.firstOrNull()?.cueLabel,
                todayDeliberateSession = DeliberatePracticeSession(targetBpm = rec.suggestedBpm),
                todayPlanSteps = TodayPracticePlanner.reconcilePlanSteps(current.todayPlanSteps, proposed),
            )
        }
    }

    fun applyRecommendedTask() {
        val rec = _uiState.value.todayRecommendation
        val task = TodayPracticePlanner.starterTasks.firstOrNull { it.id == rec.taskId } ?: return
        stopPlayback()
        _uiState.update { current ->
            val proposed = TodayPracticePlanner.buildPlan(
                goal = current.todayGoal,
                totalMinutes = current.todaySessionMinutes,
                dueReviewCount = current.masteryDueCount,
                nextLessonTitle = current.nextRecommendedLesson?.title,
                starterTask = task,
            )
            current.copy(
                userSelectedStarterTask = false,
                todayLearningCycleStage = rec.cycleStage,
                todaySelectedStarterTaskId = task.id,
                starterPlayBpm = rec.suggestedBpm,
                starterPlayMode = rec.suggestedMode,
                starterCurrentBeat = 0f,
                starterCurrentCue = task.events.firstOrNull()?.cueLabel,
                starterCompletedMessage = null,
                todayDeliberateSession = DeliberatePracticeSession(targetBpm = rec.suggestedBpm),
                todayPlanSteps = TodayPracticePlanner.reconcilePlanSteps(current.todayPlanSteps, proposed),
            )
        }
        persistCurrentTodaySession()
    }

    /** Executes the #22/#23 transfer step without overwriting an active session or unresolved completion. */
    fun launchTransferTask() {
        val state = _uiState.value
        if (pendingCompletion != null) {
            _uiState.update {
                it.copy(
                    hasPendingCompletionSave = true,
                    statusMessage = "Save the finished session before starting a transfer check.",
                )
            }
            return
        }
        if (state.todaySessionStatus == SessionStatus.ACTIVE) {
            _uiState.update {
                it.copy(statusMessage = "Pause or finish the active session before switching to a transfer exercise.")
            }
            return
        }
        val transferId = state.todayRecommendation.transferTaskId
        selectStarterPlayTask(transferId)
        selectStarterPlayMode(StarterTaskMode.PERFORMANCE)
        updateStarterMix { it.copy(hideHints = true) }
        _uiState.update {
            it.copy(
                todayLearningCycleStage = LearningCycleStage.TRANSFER,
                statusMessage = "Transfer check: play this related unfamiliar exercise with cues reduced.",
            )
        }
        persistCurrentTodaySession()
    }

    /** Evidence-aware deliberate-practice stage advancement (never fabricates mastery on skip/defer/self-confirm). */
    fun advanceLearningCycleStage(outcome: CycleStepOutcome = CycleStepOutcome.COMPLETED_ACTION) {
        val state = _uiState.value
        val current = state.todayLearningCycleStage
        val isCompletionOutcome = outcome == CycleStepOutcome.COMPLETED_ACTION || outcome == CycleStepOutcome.LEARNER_CONFIRMED
        if (isCompletionOutcome &&
            current == LearningCycleStage.CLEAN_REPS &&
            !state.todayDeliberateSession.isReadyToRejoinPhrase
        ) {
            _uiState.update {
                it.copy(
                    statusMessage = "Complete ${state.todayDeliberateSession.cleanRepsGoal} consecutive clean reps at current tempo first, or repeat/skip/defer.",
                )
            }
            return
        }
        val updatedOutcomes = state.todayLearningCycleOutcomes + (current to outcome)
        if (outcome == CycleStepOutcome.REPEATED) {
            _uiState.update {
                it.copy(
                    todayLearningCycleOutcomes = updatedOutcomes,
                    statusMessage = "Repeating ${current.label} — take your time.",
                )
            }
            persistCurrentTodaySession()
            return
        }
        val stages = LearningCycleStage.entries
        val next = stages[(current.ordinal + 1).coerceAtMost(stages.lastIndex)]
        val msg = when (outcome) {
            CycleStepOutcome.COMPLETED_ACTION -> "Completed ${current.label} — moved to ${next.label}."
            CycleStepOutcome.LEARNER_CONFIRMED -> "Learner-confirmed ${current.label} — moved to ${next.label} (self-assessed, no mic)."
            CycleStepOutcome.SKIPPED -> "Skipped ${current.label} — moved to ${next.label} (no mastery recorded)."
            CycleStepOutcome.DEFERRED -> "Deferred ${current.label} — moved to ${next.label} (no mastery recorded)."
            CycleStepOutcome.REPEATED -> "Repeating ${current.label}."
        }
        _uiState.update {
            it.copy(
                todayLearningCycleStage = next,
                todayLearningCycleOutcomes = updatedOutcomes,
                statusMessage = msg,
            )
        }
        persistCurrentTodaySession()
    }

    /** Applies #22 placement incorporating real assessed evidence + optional self-report without fabricating mastery. */
    fun applySkillPlacement(probeResults: Map<String, Boolean>): PlacementResult {
        val state = _uiState.value
        val result = SkillGraph.evaluatePlacement(
            goal = state.todayGoal,
            probeResults = probeResults,
            completedLessonIds = state.completedLessonIds,
            tuning = state.tuning,
            assessedEvidenceBySkill = state.skillEvidenceBySkill,
        )
        val targetNode = SkillGraph.byId(result.startingSkillId)
        if (targetNode != null) {
            selectStarterPlayTask(targetNode.linkedTaskId)
            _uiState.update {
                it.copy(
                    userSelectedStarterTask = false,
                    todayLearningCycleStage = LearningCycleStage.DIAGNOSE,
                    statusMessage = "Placement: starting at ${targetNode.title}.",
                )
            }
        }
        return result
    }

    private fun buildTodaySessionEntity(state: GuitarTrainerUiState): TodaySessionEntity {
        val payload = TodaySessionPayload(
            deliberate = state.todayDeliberateSession,
            starterConfig = PersistedStarterConfig(
                selectedTaskId = state.todaySelectedStarterTaskId,
                bpm = state.starterPlayBpm,
                mode = state.starterPlayMode,
                mix = state.starterMix,
            ),
            learningCycleStage = state.todayLearningCycleStage,
            learningCycleOutcomes = state.todayLearningCycleOutcomes,
        )
        return TodaySessionEntity(
            id = "current",
            sessionId = state.todaySessionId,
            status = state.todaySessionStatus.name,
            goal = state.todayGoal.name,
            totalMinutes = state.todaySessionMinutes,
            selectedStarterTaskId = state.todaySelectedStarterTaskId,
            stepsJson = sessionJson.encodeToString(state.todayPlanSteps),
            deliberateSessionJson = sessionJson.encodeToString(payload),
            elapsedSeconds = state.todayElapsedSeconds,
            reflectionNote = state.todayReflectionNote,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
    }

    private fun persistCurrentTodaySession() {
        val current = _uiState.value
        if (pendingCompletion != null || current.todaySessionStatus == SessionStatus.COMPLETED) return
        hasRestoredTodaySession = true
        val gen = ++sessionPersistGeneration
        val entity = buildTodaySessionEntity(current)
        viewModelScope.launch {
            sessionPersistenceMutex.withLock {
                // Re-check generation inside the serialized mutex so a stale save can NEVER overwrite
                // a newer save or resurrect a discarded session even after an arbitrary suspend delay.
                if (gen != sessionPersistGeneration) return@withLock
                try {
                    repository.saveTodaySession(entity)
                    if (gen == sessionPersistGeneration && _uiState.value.todayPersistenceError != null) {
                        _uiState.update { it.copy(todayPersistenceError = null) }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    if (gen == sessionPersistGeneration) {
                        _uiState.update {
                            it.copy(todayPersistenceError = "Session could not be saved locally: ${error.message ?: "storage error"}")
                        }
                    }
                }
            }
        }
    }

    fun dismissTodayRestoredNotice() {
        _uiState.update { it.copy(todayRestoredNotice = false) }
    }

    fun startTodaySession() {
        if (pendingCompletion != null) {
            _uiState.update {
                it.copy(
                    hasPendingCompletionSave = true,
                    statusMessage = "Save the finished session before starting a new one.",
                )
            }
            return
        }
        val status = _uiState.value.todaySessionStatus
        if (status == SessionStatus.ACTIVE) return
        if (status == SessionStatus.COMPLETED || status == SessionStatus.DISCARDED) {
            _uiState.update {
                it.copy(statusMessage = "This session is finished. Tap 'New plan' to begin a fresh session.")
            }
            return
        }
        ++sessionOperationId
        _uiState.update {
            it.copy(
                todaySessionStatus = SessionStatus.ACTIVE,
                todayRestoredNotice = false,
                statusMessage = "Practice session active — take your time.",
            )
        }
        startSessionTimer()
        persistCurrentTodaySession()
    }

    fun pauseTodaySession() {
        if (_uiState.value.todaySessionStatus != SessionStatus.ACTIVE) return
        stopPlayback()
        stopSessionTimer()
        _uiState.update { it.copy(todaySessionStatus = SessionStatus.PAUSED) }
        persistCurrentTodaySession()
    }

    private suspend fun flushPendingCompletionLocked(): Boolean {
        val pending = pendingCompletion ?: return true
        return try {
            repository.completeTodaySessionAtomically(pending.session, pending.log)
            pendingCompletion = null
            completedTodaySessionIds += pending.session.sessionId
            _uiState.update { current ->
                if (current.todaySessionId == pending.session.sessionId) {
                    current.copy(
                        todayPersistenceError = null,
                        hasPendingCompletionSave = false,
                        statusMessage = "Session complete: ${pending.completedSteps}/${pending.totalSteps} activities (${pending.elapsedSeconds}s elapsed) · Saved.",
                    )
                } else {
                    current.copy(hasPendingCompletionSave = false)
                }
            }
            true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            _uiState.update {
                it.copy(
                    hasPendingCompletionSave = true,
                    todayPersistenceError = "Session finished locally, but durable save failed: ${error.message ?: "storage error"}",
                    statusMessage = "Session finished locally — not yet saved.",
                )
            }
            false
        }
    }

    fun retryPendingCompletion() {
        if (pendingCompletion == null) return
        _uiState.update { it.copy(statusMessage = "Retrying durable session save…") }
        viewModelScope.launch {
            sessionPersistenceMutex.withLock {
                flushPendingCompletionLocked()
            }
        }
    }

    fun completeTodaySession() {
        val state = _uiState.value
        if (state.todaySessionId in completedTodaySessionIds) return
        val unresolved = pendingCompletion
        if (unresolved != null) {
            if (unresolved.session.sessionId == state.todaySessionId) {
                retryPendingCompletion()
            } else {
                _uiState.update {
                    it.copy(
                        hasPendingCompletionSave = true,
                        statusMessage = "Previous completion is still unsaved. Tap Retry save first.",
                    )
                }
            }
            return
        }
        if (state.todaySessionStatus == SessionStatus.COMPLETED) return
        stopPlayback()
        stopSessionTimer()
        val finalElapsed = _uiState.value.todayElapsedSeconds
        val summary = TodayPracticePlanner.summarizeActiveVsReview(state.todayPlanSteps, finalElapsed)
        val updatedState = _uiState.updateAndGet {
            it.copy(
                todaySessionStatus = SessionStatus.COMPLETED,
                todayRestoredNotice = false,
                todayPersistenceError = null,
                hasPendingCompletionSave = true,
                statusMessage = "Session complete — saving to history…",
            )
        }
        hasRestoredTodaySession = true
        // Invalidate any older ordinary saves or discards queued before completion.
        ++sessionPersistGeneration
        ++sessionOperationId
        val completedEntity = buildTodaySessionEntity(updatedState)
        // Explicit ungraded sentinel (-1) so plan completion never distorts musical accuracy stats.
        val completionLog = PracticeLogEntity(
            mode = "Today Session",
            summary = "[${completedEntity.sessionId}] ${state.todayGoal.label} · ${summary.completedSteps} done · ${summary.skippedSteps} skipped · ${finalElapsed}s",
            scorePercent = com.muffledcry.guitartrainer.data.ProgressSnapshotMerger.UNGRADED_SCORE_SENTINEL,
            timestampEpochMs = System.currentTimeMillis(),
        )
        pendingCompletion = PendingCompletion(
            session = completedEntity,
            log = completionLog,
            completedSteps = summary.completedSteps,
            totalSteps = state.todayPlanSteps.size,
            elapsedSeconds = finalElapsed,
        )
        viewModelScope.launch {
            sessionPersistenceMutex.withLock {
                flushPendingCompletionLocked()
            }
        }
    }

    private fun resetToFreshProposedSession() {
        val starter = _uiState.value.activeStarterTask
        _uiState.update { current ->
            current.copy(
                todaySessionId = "session_${rhythmClock.nowNanos()}",
                todaySessionStatus = SessionStatus.PROPOSED,
                userSelectedStarterTask = false,
                todayElapsedSeconds = 0,
                todayReflectionNote = "",
                todayRestoredNotice = false,
                todayPersistenceError = null,
                hasPendingCompletionSave = false,
                starterCompletedMessage = null,
                todayPlanSteps = TodayPracticePlanner.buildPlan(
                    goal = current.todayGoal,
                    totalMinutes = current.todaySessionMinutes,
                    dueReviewCount = current.masteryDueCount,
                    nextLessonTitle = current.nextRecommendedLesson?.title,
                    starterTask = starter,
                ),
                todayDeliberateSession = DeliberatePracticeSession(targetBpm = starter.defaultBpm),
            )
        }
    }

    fun discardTodaySession() {
        // Coalesce repeated/overlapping New plan requests into a single serialized operation.
        if (discardInFlight) return
        discardInFlight = true
        stopPlayback()
        stopSessionTimer()
        val opId = ++sessionOperationId
        if (pendingCompletion != null) {
            // Do NOT replace the unresolved completion with a new PROPOSED ID before durable flush succeeds.
            _uiState.update {
                it.copy(
                    hasPendingCompletionSave = true,
                    statusMessage = "Saving previous completion before starting a new plan…",
                )
            }
            viewModelScope.launch {
                try {
                    sessionPersistenceMutex.withLock {
                        if (!flushPendingCompletionLocked()) {
                            _uiState.update {
                                it.copy(
                                    hasPendingCompletionSave = true,
                                    todayPersistenceError = it.todayPersistenceError
                                        ?: "Previous completion is not yet saved. Tap Retry save before starting a new plan.",
                                )
                            }
                            return@withLock
                        }
                        if (opId != sessionOperationId) return@withLock
                        val gen = ++sessionPersistGeneration
                        try {
                            repository.clearTodaySession()
                            if (opId == sessionOperationId) {
                                resetToFreshProposedSession()
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (error: Exception) {
                            if (gen == sessionPersistGeneration) {
                                _uiState.update {
                                    it.copy(todayPersistenceError = "Could not clear previous session: ${error.message ?: "storage error"}")
                                }
                            }
                        }
                    }
                } finally {
                    discardInFlight = false
                }
            }
            return
        }
        val gen = ++sessionPersistGeneration
        resetToFreshProposedSession()
        viewModelScope.launch {
            try {
                sessionPersistenceMutex.withLock {
                    if (gen != sessionPersistGeneration || opId != sessionOperationId) return@withLock
                    try {
                        repository.clearTodaySession()
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        if (gen == sessionPersistGeneration) {
                            _uiState.update {
                                it.copy(todayPersistenceError = "Could not clear previous session: ${error.message ?: "storage error"}")
                            }
                        }
                    }
                }
            } finally {
                discardInFlight = false
            }
        }
    }

    fun updateTodayReflection(note: String) {
        if (_uiState.value.todaySessionStatus == SessionStatus.COMPLETED) return
        _uiState.update { it.copy(todayReflectionNote = note) }
        persistCurrentTodaySession()
    }

    fun selectTodayDuration(minutes: Int) {
        if (_uiState.value.todaySessionStatus == SessionStatus.COMPLETED) return
        val clamped = minutes.coerceIn(TodayPracticePlanner.MIN_CUSTOM_MINUTES, TodayPracticePlanner.MAX_CUSTOM_MINUTES)
        _uiState.update { current ->
            val starter = current.activeStarterTask
            val proposed = TodayPracticePlanner.buildPlan(
                goal = current.todayGoal,
                totalMinutes = clamped,
                dueReviewCount = current.masteryDueCount,
                nextLessonTitle = current.nextRecommendedLesson?.title,
                starterTask = starter,
            )
            current.copy(
                todaySessionMinutes = clamped,
                todayPlanSteps = TodayPracticePlanner.reconcilePlanSteps(current.todayPlanSteps, proposed),
            )
        }
        persistCurrentTodaySession()
    }

    fun selectTodayGoal(goal: LearnerGoal) {
        if (_uiState.value.todaySessionStatus == SessionStatus.COMPLETED) return
        _uiState.update { current ->
            val starter = current.activeStarterTask
            val proposed = TodayPracticePlanner.buildPlan(
                goal = goal,
                totalMinutes = current.todaySessionMinutes,
                dueReviewCount = current.masteryDueCount,
                nextLessonTitle = current.nextRecommendedLesson?.title,
                starterTask = starter,
            )
            current.copy(
                todayGoal = goal,
                todayPlanSteps = TodayPracticePlanner.reconcilePlanSteps(current.todayPlanSteps, proposed),
            )
        }
        persistCurrentTodaySession()
    }

    fun selectStarterPlayTask(taskId: String) {
        val task = TodayPracticePlanner.starterTasks.firstOrNull { it.id == taskId } ?: return
        stopPlayback()
        _uiState.update { current ->
            val proposed = TodayPracticePlanner.buildPlan(
                goal = current.todayGoal,
                totalMinutes = current.todaySessionMinutes,
                dueReviewCount = current.masteryDueCount,
                nextLessonTitle = current.nextRecommendedLesson?.title,
                starterTask = task,
            )
            current.copy(
                userSelectedStarterTask = true,
                todaySelectedStarterTaskId = task.id,
                starterPlayBpm = task.defaultBpm,
                starterPlayMode = task.mode,
                starterCurrentBeat = 0f,
                starterCurrentCue = task.events.firstOrNull()?.cueLabel,
                starterCompletedMessage = null,
                todayDeliberateSession = DeliberatePracticeSession(targetBpm = task.defaultBpm),
                todayPlanSteps = TodayPracticePlanner.reconcilePlanSteps(current.todayPlanSteps, proposed),
            )
        }
        persistCurrentTodaySession()
    }

    fun selectStarterPlayMode(mode: StarterTaskMode) {
        _uiState.update { current ->
            val autoHide = if (mode == StarterTaskMode.PERFORMANCE) true else current.starterMix.hideHints
            current.copy(
                starterPlayMode = mode,
                starterMix = current.starterMix.copy(hideHints = autoHide),
            )
        }
        persistCurrentTodaySession()
    }

    fun updateStarterPlayBpm(bpm: Int) {
        val task = _uiState.value.activeStarterTask
        _uiState.update { it.copy(starterPlayBpm = bpm.coerceIn(task.minBpm, task.maxBpm)) }
        persistCurrentTodaySession()
    }

    fun updateStarterMix(transform: (StarterPlaybackMix) -> StarterPlaybackMix) {
        _uiState.update { it.copy(starterMix = transform(it.starterMix)) }
        persistCurrentTodaySession()
    }

    /**
     * Event-accurate monotonic starter-task scheduler supporting fractional beat offsets,
     * independent backing/guide/click channels, count-in, loop boundaries, and stop/cancellation.
     */
    fun toggleStarterTaskPlayback() {
        if (_uiState.value.isPlayingStarterTask) {
            stopPlayback()
            return
        }
        stopPlayback()
        val state = _uiState.value
        val task = state.activeStarterTask
        val bpm = state.starterPlayBpm.coerceIn(task.minBpm, task.maxBpm)
        val beatNanos = ((60_000_000_000.0 / bpm) * (4.0 / task.timeSignature.denominator)).toLong().coerceAtLeast(120_000_000L)
        val sortedEvents = task.events.sortedBy { it.beatOffset }
        val wasProposedOrPaused = state.todaySessionStatus == SessionStatus.PROPOSED || state.todaySessionStatus == SessionStatus.PAUSED
        val countInBeats = task.countInBeats

        _uiState.update {
            it.copy(
                isPlayingStarterTask = true,
                todaySessionStatus = if (wasProposedOrPaused && it.starterPlayMode != StarterTaskMode.FREE_EXPLORE) {
                    SessionStatus.ACTIVE
                } else it.todaySessionStatus,
                starterCompletedMessage = null,
                starterCountInRemaining = countInBeats,
                starterCurrentBeat = 0f,
                starterCurrentCue = "Count-in…",
            )
        }
        if (wasProposedOrPaused && state.starterPlayMode != StarterTaskMode.FREE_EXPLORE) {
            startSessionTimer()
        }
        persistCurrentTodaySession()

        starterPlaybackJob = viewModelScope.launch {
            var nextDeadlineNanos = rhythmClock.nowNanos()

            // 1. Exact monotonic count-in
            for (c in countInBeats downTo 1) {
                if (!isActive || !_uiState.value.isPlayingStarterTask) return@launch
                _uiState.update { it.copy(starterCountInRemaining = c, starterCurrentCue = "Count-in: $c") }
                if (_uiState.value.audioEnabled && _uiState.value.starterMix.clickEnabled) {
                    audioPlayer.playMetronomeClick(accent = c == countInBeats, isBeat = true)
                }
                nextDeadlineNanos += beatNanos
                val waitMs = ((nextDeadlineNanos - rhythmClock.nowNanos()) / RhythmTrainer.NANOS_PER_MS).coerceAtLeast(1L)
                delay(waitMs)
            }
            _uiState.update { it.copy(starterCountInRemaining = 0) }

            // 2. Fractional-beat accurate musical event loop
            do {
                val loopStartNanos = nextDeadlineNanos
                val loopEndOffset = task.totalBeats
                // Build unified sorted schedule of integer click beats + arbitrary fractional musical events.
                val clickOffsets = (0 until loopEndOffset.toInt()).map { it.toFloat() }
                val timelinePoints = (clickOffsets + sortedEvents.map { it.beatOffset })
                    .distinct()
                    .filter { it in 0f..<loopEndOffset }
                    .sorted()

                for (offset in timelinePoints) {
                    if (!isActive || !_uiState.value.isPlayingStarterTask) return@launch
                    val live = _uiState.value
                    val mix = live.starterMix
                    val targetNanos = loopStartNanos + (offset.toDouble() * beatNanos).toLong()
                    val waitMs = ((targetNanos - rhythmClock.nowNanos()) / RhythmTrainer.NANOS_PER_MS).coerceAtLeast(0L)
                    if (waitMs > 0L) delay(waitMs)
                    if (!isActive || !_uiState.value.isPlayingStarterTask) return@launch

                    val activeEvent = sortedEvents.firstOrNull { offset >= it.beatOffset && offset < it.beatOffset + it.durationBeats }
                    val cueText = when {
                        mix.hideHints -> "Playing — hints hidden"
                        activeEvent != null -> activeEvent.cueLabel
                        else -> task.chordCue ?: task.title
                    }
                    _uiState.update { it.copy(starterCurrentBeat = offset, starterCurrentCue = cueText) }

                    if (live.audioEnabled) {
                        val isWholeBeat = kotlin.math.abs(offset - offset.toInt()) < 0.001f
                        if (isWholeBeat && mix.clickEnabled) {
                            val isDown = (offset.toInt() % task.timeSignature.beatsPerMeasure) == 0
                            audioPlayer.playMetronomeClick(accent = isDown, isBeat = true)
                        }
                        sortedEvents.filter { kotlin.math.abs(it.beatOffset - offset) < 0.001f }.forEach { ev ->
                            val durMs = ((ev.durationBeats.toDouble() * beatNanos) / RhythmTrainer.NANOS_PER_MS).toLong().coerceAtLeast(180L)
                            val pitches = mutableListOf<Pair<Int, Long>>()
                            if (mix.backingEnabled) {
                                ev.bassMidi?.let { pitches += it to durMs }
                                ev.chordMidis.forEach { midi -> pitches += midi to durMs }
                            }
                            if (mix.guideEnabled && ev.guideMidi != null) {
                                pitches += ev.guideMidi to (durMs * 9L / 10L).coerceAtLeast(150L)
                            }
                            if (pitches.isNotEmpty()) {
                                audioPlayer.playTimedPitches(pitches)
                            }
                        }
                    }
                }
                nextDeadlineNanos = loopStartNanos + (loopEndOffset.toDouble() * beatNanos).toLong()
                val loopTailMs = ((nextDeadlineNanos - rhythmClock.nowNanos()) / RhythmTrainer.NANOS_PER_MS).coerceAtLeast(0L)
                if (loopTailMs > 0L) delay(loopTailMs)
            } while (isActive && _uiState.value.isPlayingStarterTask && _uiState.value.starterMix.loopEnabled)

            if (isActive && _uiState.value.isPlayingStarterTask) {
                val msg = when (_uiState.value.starterPlayMode) {
                    StarterTaskMode.FREE_EXPLORE -> "You made music — free exploration finished (ungraded)."
                    StarterTaskMode.GUIDED_CHALLENGE -> "You made music — completed '${task.title}'!"
                    StarterTaskMode.PERFORMANCE -> "You made music — full play-through complete!"
                }
                _uiState.update {
                    it.copy(
                        isPlayingStarterTask = false,
                        starterCurrentBeat = 0f,
                        starterCompletedMessage = msg,
                    )
                }
                persistCurrentTodaySession()
            }
        }
    }

    fun launchStarterPlayTask(task: StarterPlayTask) {
        selectStarterPlayTask(task.id)
        _uiState.update { it.copy(destination = AppDestination.TODAY) }
        toggleStarterTaskPlayback()
    }

    fun moveTodayStep(fromIndex: Int, toIndex: Int) {
        if (_uiState.value.todaySessionStatus == SessionStatus.COMPLETED) return
        _uiState.update { current ->
            current.copy(todayPlanSteps = TodayPracticePlanner.moveStep(current.todayPlanSteps, fromIndex, toIndex))
        }
        persistCurrentTodaySession()
    }

    fun toggleTodayStepCompleted(stepId: String) {
        if (_uiState.value.todaySessionStatus == SessionStatus.COMPLETED) return
        val nowMs = System.currentTimeMillis()
        _uiState.update { current ->
            current.copy(
                todayPlanSteps = current.todayPlanSteps.map { step ->
                    if (step.id == stepId) {
                        val nextDone = !step.completed
                        step.copy(
                            completed = nextDone,
                            skipped = false,
                            completedAtEpochMs = if (nextDone) nowMs else null,
                        )
                    } else step
                }
            )
        }
        persistCurrentTodaySession()
    }

    fun skipTodayStep(stepId: String) {
        if (_uiState.value.todaySessionStatus == SessionStatus.COMPLETED) return
        _uiState.update { current ->
            current.copy(
                todayPlanSteps = current.todayPlanSteps.map { step ->
                    if (step.id == stepId) step.copy(skipped = !step.skipped, completed = false, completedAtEpochMs = null) else step
                }
            )
        }
        persistCurrentTodaySession()
    }

    fun selectTodayLadderIndex(index: Int) {
        _uiState.update { current ->
            val updated = TodayPracticePlanner.selectLadderIndex(current.todayDeliberateSession, index)
            current.copy(
                todayDeliberateSession = updated,
                starterPlayBpm = updated.activeBpm.coerceIn(
                    current.activeStarterTask.minBpm,
                    current.activeStarterTask.maxBpm,
                ),
            )
        }
        persistCurrentTodaySession()
    }

    fun recordTodayRepetitionOutcome(clean: Boolean) {
        _uiState.update { current ->
            current.copy(
                todayDeliberateSession = TodayPracticePlanner.recordRepetition(current.todayDeliberateSession, clean)
            )
        }
        persistCurrentTodaySession()
    }

    fun savePersonalSongCard(card: PersonalSongCard) {
        if (card.title.isBlank()) return
        val stamped = card.copy(updatedAtEpochMs = if (card.updatedAtEpochMs > 0L) card.updatedAtEpochMs else System.currentTimeMillis())
        _uiState.update { current ->
            val remaining = current.personalSongCards.filterNot { it.id == stamped.id }
            current.copy(
                personalSongCards = listOf(stamped) + remaining,
                statusMessage = "Saved private song card '${stamped.title}' locally.",
            )
        }
        viewModelScope.launch { repository.upsertPersonalSongCard(stamped) }
    }

    fun removePersonalSongCard(cardId: String) {
        _uiState.update { current ->
            current.copy(personalSongCards = current.personalSongCards.filterNot { it.id == cardId })
        }
        viewModelScope.launch { repository.deletePersonalSongCard(cardId) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    suspend fun exportProgressJson(): String = repository.exportSnapshotJson()

    suspend fun importProgressJson(json: String): Int {
        return try {
            val summary = repository.importSnapshotWithSummary(json)
            _uiState.update { it.copy(statusMessage = summary.toStatusMessage()) }
            summary.totalSnapshotLessons
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            _uiState.update {
                it.copy(statusMessage = "Import failed: ${error.message ?: "Invalid backup JSON."}")
            }
            0
        }
    }

    fun onHostStop() {
        stopPlayback()
        if (_uiState.value.todaySessionStatus == SessionStatus.ACTIVE) {
            stopSessionTimer()
            _uiState.update {
                it.copy(
                    todaySessionStatus = SessionStatus.PAUSED,
                    statusMessage = "Session paused in background. Tap Resume to continue.",
                )
            }
            persistCurrentTodaySession()
        }
    }

    override fun onCleared() {
        stopSessionTimer()
        stopPlayback()
        audioPlayer.release()
        super.onCleared()
    }

    class Factory(
        private val repository: GuitarTrainerRepository,
        private val audioPlayer: GuitarAudioPlayer,
        private val initialRightHandStyle: RightHandStyle = RightHandStyle.PICK,
        private val persistRightHandStyle: (RightHandStyle) -> Unit = {},
        private val initialHighContrast: Boolean = false,
        private val persistHighContrast: (Boolean) -> Unit = {},
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GuitarTrainerViewModel(
                repository = repository,
                audioPlayer = audioPlayer,
                initialRightHandStyle = initialRightHandStyle,
                persistRightHandStyle = persistRightHandStyle,
                initialHighContrast = initialHighContrast,
                persistHighContrast = persistHighContrast,
            ) as T
        }
    }
}
