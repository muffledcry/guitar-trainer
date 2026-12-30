package com.muffledcry.guitartrainer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.muffledcry.guitartrainer.audio.GuitarAudioPlayer
import com.muffledcry.guitartrainer.data.GuitarTrainerRepository
import com.muffledcry.guitartrainer.data.LessonProgressEntity
import com.muffledcry.guitartrainer.data.PracticeLogEntity
import com.muffledcry.guitartrainer.domain.ChordCatalog
import com.muffledcry.guitartrainer.domain.ChordQuality
import com.muffledcry.guitartrainer.domain.ChordVoicing
import com.muffledcry.guitartrainer.domain.EarTrainingEngine
import com.muffledcry.guitartrainer.domain.EarTrainingMode
import com.muffledcry.guitartrainer.domain.EarTrainingQuestion
import com.muffledcry.guitartrainer.domain.FretNote
import com.muffledcry.guitartrainer.domain.FretPosition
import com.muffledcry.guitartrainer.domain.FretboardMastery
import com.muffledcry.guitartrainer.domain.MasteryConfig
import com.muffledcry.guitartrainer.domain.MasteryRound
import com.muffledcry.guitartrainer.domain.GuitarTuning
import com.muffledcry.guitartrainer.domain.GuitaristStyleCatalog
import com.muffledcry.guitartrainer.domain.GuitaristStyleProfile
import com.muffledcry.guitartrainer.domain.KeySignature
import com.muffledcry.guitartrainer.domain.Lesson
import com.muffledcry.guitartrainer.domain.LessonCatalog
import com.muffledcry.guitartrainer.domain.LessonTier
import com.muffledcry.guitartrainer.domain.NoteSpelling
import com.muffledcry.guitartrainer.domain.PositionSystem
import com.muffledcry.guitartrainer.domain.PositionZone
import com.muffledcry.guitartrainer.domain.ProgressionCatalog
import com.muffledcry.guitartrainer.domain.PublicDomainSheetLibrary
import com.muffledcry.guitartrainer.domain.ResolvedProgression
import com.muffledcry.guitartrainer.domain.ScaleCatalog
import com.muffledcry.guitartrainer.domain.ScalePosition
import com.muffledcry.guitartrainer.domain.ScaleType
import com.muffledcry.guitartrainer.domain.SheetMusicImporter
import com.muffledcry.guitartrainer.domain.SheetPiece
import com.muffledcry.guitartrainer.domain.StaffMapper
import com.muffledcry.guitartrainer.domain.StaffNote
import com.muffledcry.guitartrainer.domain.WorkbenchMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppDestination(val label: String) {
    EXPLORE("Explore"),
    CHORDS("Chords"),
    LESSONS("Lessons"),
    SHEET("Sheet"),
    DRILL("Drill"),
}

enum class LessonsSubTab(val label: String) {
    CURRICULUM("Curriculum"),
    STYLE_OF("Style Of"),
}

enum class DrillSubTab(val label: String) {
    SIGHT_READING("Sight-Reading"),
    EAR_TRAINING("Ear Training"),
    MASTERY("Fretboard Mastery"),
}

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
    val activeQuizSelections: Map<Int, Int> = emptyMap(),
    val quizSubmitted: Boolean = false,
    val lessonProgress: Map<String, LessonProgressEntity> = emptyMap(),
    val practiceLogs: List<PracticeLogEntity> = emptyList(),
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
    val drillAnsweredOption: String? = null,
    val drillStreak: Int = 0,
    val drillCorrectCount: Int = 0,
    val drillTotalCount: Int = 0,
    val earTrainingMode: EarTrainingMode = EarTrainingMode.CHORD,
    val currentEarQuestion: EarTrainingQuestion? = null,
    val earAnsweredOption: String? = null,
    val earStreak: Int = 0,
    val earCorrectCount: Int = 0,
    val earTotalCount: Int = 0,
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
                if (ev?.midi != null && ev.stringIndex != null && ev.fret != null) {
                    listOf(
                        FretNote(
                            stringIndex = ev.stringIndex,
                            fret = ev.fret,
                            midi = ev.midi,
                            pitchClass = ev.midi % 12,
                            noteName = NoteSpelling.spellPitchClass(ev.midi % 12, piece.keySignature),
                            isRoot = true,
                            isChordTone = true,
                        )
                    )
                } else {
                    emptyList()
                }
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
                        emptyList()
                    }
                } else {
                    emptyList()
                }
            }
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
                val slice = piece.notes.drop(pageStart).take(windowSize)
                slice.mapIndexedNotNull { idx, ev ->
                    ev.midi?.let { m ->
                        StaffMapper.mapMidiToStaff(
                            soundingMidi = m,
                            keySignature = piece.keySignature,
                            isRoot = (pageStart + idx) == sheetNoteIndex,
                        )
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
            destination == AppDestination.DRILL && currentDrill != null -> {
                if (drillAnsweredOption == null) emptyList() else listOf(
                    StaffMapper.mapMidiToStaff(
                        soundingMidi = currentDrill.targetMidi,
                        keySignature = keySignature,
                        isRoot = true,
                    )
                )
            }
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
        get() = lessonProgress.values.count { it.completed }
}

class GuitarTrainerViewModel(
    private val repository: GuitarTrainerRepository,
    private val audioPlayer: GuitarAudioPlayer,
    private val random: Random = Random.Default,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GuitarTrainerUiState())
    val uiState: StateFlow<GuitarTrainerUiState> = _uiState.asStateFlow()

    private var progressionJob: Job? = null
    private var sheetPlaybackJob: Job? = null

    init {
        viewModelScope.launch {
            repository.observeLessonProgress().collect { list ->
                _uiState.update { it.copy(lessonProgress = list.associateBy { p -> p.lessonId }) }
            }
        }
        viewModelScope.launch {
            repository.observePracticeLogs().collect { logs ->
                _uiState.update { it.copy(practiceLogs = logs) }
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
                workbenchMode = when (destination) {
                    AppDestination.CHORDS -> WorkbenchMode.CHORDS
                    AppDestination.EXPLORE -> if (state.workbenchMode == WorkbenchMode.CHORDS) WorkbenchMode.SCALES else state.workbenchMode
                    else -> state.workbenchMode
                },
                selectedMidi = if (destination == AppDestination.SHEET) {
                    state.activeSheetPiece.notes.getOrNull(state.sheetNoteIndex)?.midi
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
            }
        }
    }

    fun selectLessonsSubTab(tab: LessonsSubTab) {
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
        }
    }

    fun selectWorkbenchMode(mode: WorkbenchMode) {
        stopPlayback()
        _uiState.update { it.copy(workbenchMode = mode, selectedMidi = null) }
    }

    fun selectKey(keySignature: KeySignature) {
        stopPlayback()
        _uiState.update {
            it.copy(
                keySignature = keySignature,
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

    fun selectTuning(tuning: GuitarTuning) {
        stopPlayback()
        _uiState.update { it.copy(tuning = tuning, selectedPositionIndex = 0, selectedVoicingIndex = 0,
            selectedMidi = null, selectedStringIndex = null, selectedFret = null) }
        if (_uiState.value.destination == AppDestination.DRILL) {
            when (_uiState.value.drillSubTab) {
                DrillSubTab.SIGHT_READING -> generateNextDrill()
                DrillSubTab.EAR_TRAINING -> generateNextEarQuestion(autoPlay = false)
                DrillSubTab.MASTERY -> Unit // the active round keeps its settings
            }
        }
    }

    fun selectNoteLabelMode(mode: NoteLabelMode) {
        _uiState.update { it.copy(noteLabelMode = mode) }
    }

    fun toggleLockKeyOnRandomize() {
        _uiState.update { it.copy(lockKeyOnRandomize = !it.lockKeyOnRandomize) }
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
            it.copy(scaleType = scaleType, positionSystem = nextSystem, selectedPositionIndex = 0, selectedMidi = null)
        }
    }

    fun selectPositionSystem(system: PositionSystem) {
        _uiState.update { it.copy(positionSystem = system, selectedPositionIndex = 0) }
    }

    fun selectScalePosition(index: Int) {
        _uiState.update {
            val max = (it.filteredScalePositions.size - 1).coerceAtLeast(0)
            it.copy(selectedPositionIndex = index.coerceIn(0, max))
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
            state.destination == AppDestination.SHEET -> toggleSheetPlayback()
            state.destination == AppDestination.DRILL && state.drillSubTab == DrillSubTab.MASTERY -> hearMasteryAnswer()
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
                val notes = state.activeScalePosition.notes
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
                selectedMidi = piece.notes.firstOrNull()?.midi,
            )
        }
    }

    fun updateSheetBpm(bpm: Int) {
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
        _uiState.update { it.copy(sheetNoteIndex = nextIdx, selectedMidi = ev.midi) }
        if (_uiState.value.audioEnabled && ev.midi != null) {
            audioPlayer.pluckNote(ev.midi)
        }
    }

    fun toggleSheetPlayback() {
        if (_uiState.value.isPlayingSheet) {
            stopPlayback()
            return
        }
        stopPlayback()
        _uiState.update { it.copy(isPlayingSheet = true) }
        sheetPlaybackJob = viewModelScope.launch {
            var idx = _uiState.value.sheetNoteIndex
            while (isActive && _uiState.value.isPlayingSheet) {
                val state = _uiState.value
                val notes = state.activeSheetPiece.notes
                if (notes.isEmpty()) break
                if (idx >= notes.size) {
                    if (state.sheetLoopEnabled) {
                        idx = 0
                    } else {
                        _uiState.update { it.copy(isPlayingSheet = false) }
                        break
                    }
                }
                val ev = notes[idx]
                _uiState.update { it.copy(sheetNoteIndex = idx, selectedMidi = ev.midi) }
                if (state.audioEnabled && ev.midi != null) {
                    audioPlayer.pluckNote(ev.midi)
                }
                val quarterMs = 60_000f / state.sheetBpm.coerceIn(30, 180)
                val waitMs = (quarterMs * ev.durationBeats).toLong().coerceIn(140L, 4000L)
                delay(waitMs)
                idx++
            }
        }
    }

    fun importSheetMusic(content: String, fileName: String = "Imported Sheet"): Boolean {
        return try {
            val parsed = SheetMusicImporter.parseAuto(content, fileName)
            if (parsed.notes.isEmpty()) {
                _uiState.update { it.copy(statusMessage = "No playable notes found in sheet music") }
                false
            } else {
                _uiState.update { state ->
                    state.copy(
                        sheetPieces = listOf(parsed) + state.sheetPieces,
                        selectedSheetId = parsed.id,
                        sheetNoteIndex = 0,
                        sheetBpm = parsed.defaultBpm,
                        selectedMidi = parsed.notes.firstOrNull()?.midi,
                        statusMessage = "Imported '${parsed.title}' (${parsed.notes.size} notes)",
                    )
                }
                true
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(statusMessage = "Failed to parse sheet music: ${e.message}") }
            false
        }
    }

    fun stopPlayback() {
        progressionJob?.cancel()
        progressionJob = null
        sheetPlaybackJob?.cancel()
        sheetPlaybackJob = null
        audioPlayer.stopAll()
        _uiState.update { it.copy(isPlayingProgression = false, isPlayingSheet = false) }
    }

    // --- Lessons ---

    fun updateLessonSearch(query: String) {
        _uiState.update { it.copy(lessonSearchQuery = query) }
    }

    fun selectLessonTier(tier: LessonTier?) {
        _uiState.update { it.copy(selectedLessonTier = tier) }
    }

    fun selectLesson(lessonId: String) {
        _uiState.update {
            it.copy(
                selectedLessonId = lessonId,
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
                statusMessage = "Loaded Lesson ${lesson.number}: ${lesson.title}",
            )
        }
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
                statusMessage = "Lesson ${lesson.number} quiz: $correct/$total ($scorePercent%)",
            )
        }
        viewModelScope.launch {
            repository.recordLessonCompletion(lesson.id, scorePercent)
            repository.recordPracticeLog(
                mode = "Lesson",
                summary = "Lesson ${lesson.number}: ${lesson.title}",
                scorePercent = scorePercent,
            )
        }
    }

    // --- Ear Training ---

    fun selectEarTrainingMode(mode: EarTrainingMode) {
        _uiState.update { it.copy(earTrainingMode = mode) }
        generateNextEarQuestion(autoPlay = true)
    }

    fun generateNextEarQuestion(autoPlay: Boolean = true) {
        val state = _uiState.value
        val q = EarTrainingEngine.generateQuestion(
            mode = state.earTrainingMode,
            keySignature = state.keySignature,
            tuning = state.tuning,
            random = random,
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

        _uiState.update {
            it.copy(
                earAnsweredOption = option,
                earTotalCount = nextTotal,
                earCorrectCount = nextCorrect,
                earStreak = nextStreak,
                statusMessage = if (isCorrect) "Correct! ${q.correctAnswer}" else "Answer: ${q.correctAnswer}",
            )
        }

        if (nextTotal % 5 == 0) {
            val pct = (nextCorrect * 100) / nextTotal
            viewModelScope.launch {
                repository.recordPracticeLog(
                    mode = "Ear Training",
                    summary = "${q.mode.label} (${state.keySignature.displayName})",
                    scorePercent = pct,
                )
            }
        }
    }

    // --- Interactive Sight-Reading & Fretboard Drill ---

    fun generateNextDrill() {
        val state = _uiState.value
        val stringIdx = random.nextInt(state.tuning.openStringMidi.size)
        val fret = random.nextInt(13)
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

        if (nextTotal % 5 == 0) {
            val pct = (nextCorrect * 100) / nextTotal
            viewModelScope.launch {
                repository.recordPracticeLog(
                    mode = "Drill",
                    summary = "Sight-reading drill (${state.keySignature.displayName} key)",
                    scorePercent = pct,
                )
            }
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
        val round = try {
            FretboardMastery.start(config, random)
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
        if (!old.complete && next.complete) {
            viewModelScope.launch {
                try {
                    repository.recordPracticeLog(
                        mode = "Fretboard Mastery",
                        summary = "${next.config.mode.label} · ${next.config.tuning.displayName} · frets ${next.config.firstFret}–${next.config.lastFret} · ${next.correct}/${next.answered}",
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
        updateMastery { it.advance(random) }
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

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    suspend fun exportProgressJson(): String = repository.exportSnapshotJson()

    suspend fun importProgressJson(json: String): Int {
        val count = repository.importSnapshotJson(json)
        _uiState.update { it.copy(statusMessage = "Imported progress for $count lessons") }
        return count
    }

    override fun onCleared() {
        stopPlayback()
        audioPlayer.release()
        super.onCleared()
    }

    class Factory(
        private val repository: GuitarTrainerRepository,
        private val audioPlayer: GuitarAudioPlayer,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GuitarTrainerViewModel(repository, audioPlayer) as T
        }
    }
}
