package com.muffledcry.guitartrainer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import com.muffledcry.guitartrainer.domain.ChordQuality
import com.muffledcry.guitartrainer.domain.GuitarTuning
import com.muffledcry.guitartrainer.domain.FretNote
import com.muffledcry.guitartrainer.domain.StaffMapper
import com.muffledcry.guitartrainer.domain.KeySignature
import com.muffledcry.guitartrainer.domain.Lesson
import com.muffledcry.guitartrainer.domain.LessonCatalog
import com.muffledcry.guitartrainer.domain.LessonExercises
import com.muffledcry.guitartrainer.domain.asPracticeScore
import com.muffledcry.guitartrainer.domain.LessonFocus
import com.muffledcry.guitartrainer.domain.RightHandStyle
import com.muffledcry.guitartrainer.domain.EarTrainingMode
import com.muffledcry.guitartrainer.domain.LessonTier
import com.muffledcry.guitartrainer.domain.NoteSpelling
import com.muffledcry.guitartrainer.domain.PositionSystem
import com.muffledcry.guitartrainer.domain.PositionZone
import com.muffledcry.guitartrainer.domain.ProgressionCatalog
import com.muffledcry.guitartrainer.domain.ScaleType
import com.muffledcry.guitartrainer.domain.WorkbenchMode
import com.muffledcry.guitartrainer.ui.components.DesktopTooltipIconButton
import com.muffledcry.guitartrainer.ui.components.GuitarIcons
import com.muffledcry.guitartrainer.ui.components.InteractiveFretboard
import com.muffledcry.guitartrainer.ui.components.KeyboardShortcutsDialog
import com.muffledcry.guitartrainer.ui.components.MusicalStaffView
import com.muffledcry.guitartrainer.ui.components.SheetStaffView
import com.muffledcry.guitartrainer.ui.components.VerticalSplitDivider
import com.muffledcry.guitartrainer.viewmodel.AppDestination
import com.muffledcry.guitartrainer.viewmodel.DrillSubTab
import com.muffledcry.guitartrainer.viewmodel.DrillPromptType
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerUiState
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel
import com.muffledcry.guitartrainer.viewmodel.LessonsSubTab
import com.muffledcry.guitartrainer.viewmodel.NoteLabelMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuitarTrainerApp(
    viewModel: GuitarTrainerViewModel,
    foldingFeature: FoldingFeature? = null,
    onPrintPracticeSheet: (title: String, subtitle: String, lines: List<String>) -> Unit = { _, _, _ -> },
    onExportProgress: () -> Unit = {},
    onImportProgress: () -> Unit = {},
    onImportSheetFile: () -> Unit = {},
    onOpenNewWindow: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showShortcutsDialog by rememberSaveable { mutableStateOf(false) }
    var isTextInputFocused by remember { mutableStateOf(false) }
    val rootFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        rootFocusRequester.requestFocus()
    }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    if (showShortcutsDialog) {
        KeyboardShortcutsDialog(onDismiss = { showShortcutsDialog = false })
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .focusRequester(rootFocusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when {
                    event.key == Key.F1 -> {
                        showShortcutsDialog = !showShortcutsDialog
                        true
                    }
                    event.key == Key.Escape -> {
                        if (showShortcutsDialog) {
                            showShortcutsDialog = false
                            true
                        } else if (state.isPlayingProgression || state.isPlayingSheet || state.isPlayingLessonExercise) {
                            viewModel.stopPlayback()
                            true
                        } else {
                            false
                        }
                    }
                    isTextInputFocused -> false
                    event.isCtrlPressed && event.key == Key.R -> {
                        viewModel.randomize()
                        true
                    }
                    event.isCtrlPressed && event.key == Key.P -> {
                        viewModel.playCurrentSelection()
                        true
                    }
                    else -> false
                }
            }
    ) {
        val widthDp = maxWidth
        val heightDp = maxHeight
        val isCompact = widthDp < 600.dp
        val isExpandedStudio = widthDp >= 840.dp && heightDp >= 480.dp
        val isExtraWide = widthDp >= 1360.dp && heightDp >= 520.dp
        val isTabletop = foldingFeature?.state == FoldingFeature.State.HALF_OPENED &&
            foldingFeature.orientation == FoldingFeature.Orientation.HORIZONTAL

        // Fixed 5-item compact primary navigation (no horizontal scrolling or concealed tabs).
        val compactPrimaryDestinations = listOf(
            AppDestination.TODAY,
            AppDestination.EXPLORE,
            AppDestination.LESSONS,
            AppDestination.SHEET,
            AppDestination.DRILL,
        )

        Scaffold(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isCompact) {
                    NavigationBar(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        compactPrimaryDestinations.forEach { dest ->
                            NavigationBarItem(
                                selected = state.destination == dest,
                                onClick = { viewModel.selectDestination(dest) },
                                icon = { Icon(destinationIcon(dest), contentDescription = dest.label) },
                                label = {
                                    Text(
                                        text = dest.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                if (!isCompact) {
                    NavigationRail(
                        modifier = Modifier
                            .widthIn(min = 88.dp)
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AppDestination.entries.forEach { dest ->
                            NavigationRailItem(
                                selected = state.destination == dest,
                                onClick = { viewModel.selectDestination(dest) },
                                icon = { Icon(destinationIcon(dest), contentDescription = dest.label) },
                                label = {
                                    Text(
                                        text = dest.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .pointerHoverIcon(PointerIcon.Hand),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = if (isCompact) 8.dp else 12.dp, vertical = 8.dp)
                ) {
                    TopActionBar(
                        state = state,
                        isCompact = isCompact,
                        onRandomize = viewModel::randomize,
                        onToggleAudio = viewModel::toggleAudioEnabled,
                        onShowShortcuts = { showShortcutsDialog = true },
                        onPrint = {
                            val title = "Guitar Trainer · Key of ${state.activeStaffKeySignature.displayName}"
                            val subtitle = when (state.destination) {
                                AppDestination.TODAY -> "Today Practice Planner"
                                AppDestination.CHORDS -> "${state.activeChordVoicing.symbol(state.keySignature)} (${state.activeChordVoicing.name})"
                                AppDestination.EXPLORE -> if (state.workbenchMode == WorkbenchMode.PROGRESSIONS) {
                                    state.resolvedProgression.template.name
                                } else {
                                    "${state.scaleType.displayName} · ${state.activeScalePosition.name}"
                                }
                                AppDestination.LESSONS -> if (state.lessonsSubTab == LessonsSubTab.STYLE_OF) {
                                    "Style Of ${state.activeStyleProfile.name}"
                                } else {
                                    "Lesson ${state.activeLesson.number}: ${state.activeLesson.title}"
                                }
                                AppDestination.SHEET -> "${state.activeSheetPiece.title} (${state.sheetBpm} BPM)"
                                AppDestination.DRILL -> state.drillSubTab.label
                                AppDestination.TUNER -> "Guitar tuning reference"
                            }
                            val lines = listOf(
                                "Tuning: ${when {
                                    state.destination == AppDestination.SHEET -> state.activeSheetPiece.tuning.displayName
                                    state.destination == AppDestination.DRILL && state.drillSubTab == DrillSubTab.MASTERY -> state.masteryRound?.config?.tuning?.displayName ?: state.tuning.displayName
                                    else -> state.tuning.displayName
                                }}",
                                "Notes: ${state.activeStaffNotes.joinToString(" - ") { it.fullNoteName }}",
                                "Positions on Fretboard: ${state.activeFretboardNotes.size} notes highlighted",
                            )
                            onPrintPracticeSheet(title, subtitle, lines)
                        },
                        onExport = onExportProgress,
                        onImport = onImportProgress,
                        onOpenNewWindow = onOpenNewWindow,
                        onToggleHighContrast = viewModel::toggleHighContrast,
                        onNavigateChords = { viewModel.selectDestination(AppDestination.CHORDS) },
                        onNavigateTuner = { viewModel.selectDestination(AppDestination.TUNER) },
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (state.destination) {
                            AppDestination.TODAY -> TodayScreen(
                                state = state,
                                viewModel = viewModel,
                                isExpanded = isExpandedStudio,
                            )
                            AppDestination.EXPLORE -> ExploreWorkspace(
                                state = state,
                                viewModel = viewModel,
                                isCompact = isCompact,
                                isExtraWide = isExtraWide,
                                isTabletop = isTabletop,
                            )
                            AppDestination.CHORDS -> ChordsWorkspace(
                                state = state,
                                viewModel = viewModel,
                                isCompact = isCompact,
                                isExtraWide = isExtraWide,
                                isTabletop = isTabletop,
                            )
                            AppDestination.LESSONS -> LessonsAndStylesContainer(
                                state = state,
                                viewModel = viewModel,
                                isCompact = isCompact,
                                onTextFocusChanged = { isTextInputFocused = it },
                            )
                            AppDestination.SHEET -> SheetMusicWorkspace(
                                state = state,
                                viewModel = viewModel,
                                isCompact = isCompact,
                                onImportSheetFile = onImportSheetFile,
                                onTextFocusChanged = { isTextInputFocused = it },
                            )
                            AppDestination.DRILL -> DrillAndEarWorkspace(
                                state = state,
                                viewModel = viewModel,
                                isCompact = isCompact,
                            )
                            AppDestination.TUNER -> Column(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("Tuning preset", style = MaterialTheme.typography.titleMedium)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(GuitarTuning.entries) { tuning ->
                                        FilterChip(
                                            selected = state.tuning == tuning,
                                            onClick = { viewModel.selectTuning(tuning) },
                                            label = { Text(tuning.displayName) },
                                            modifier = Modifier.minimumInteractiveComponentSize(),
                                        )
                                    }
                                }
                                GuitarTunerWorkspace(state.tuning, modifier = Modifier.weight(1f).fillMaxWidth())
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun destinationIcon(dest: AppDestination): ImageVector = when (dest) {
    AppDestination.TODAY -> GuitarIcons.Play
    AppDestination.EXPLORE -> GuitarIcons.Explore
    AppDestination.CHORDS -> GuitarIcons.Chords
    AppDestination.LESSONS -> GuitarIcons.Lessons
    AppDestination.SHEET -> GuitarIcons.SheetMusic
    AppDestination.DRILL -> GuitarIcons.EarDrill
    AppDestination.TUNER -> GuitarIcons.Tuner
}

@Composable
private fun TopActionBar(
    state: GuitarTrainerUiState,
    isCompact: Boolean,
    onRandomize: () -> Unit,
    onToggleAudio: () -> Unit,
    onShowShortcuts: () -> Unit,
    onPrint: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onOpenNewWindow: () -> Unit,
    onToggleHighContrast: () -> Unit = {},
    onNavigateChords: () -> Unit = {},
    onNavigateTuner: () -> Unit = {},
) {
    var overflowOpen by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = when (state.destination) {
                AppDestination.TODAY -> "Today"
                AppDestination.EXPLORE -> "Guitar Trainer"
                AppDestination.CHORDS -> "Chord Positions"
                AppDestination.LESSONS -> if (state.lessonsSubTab == LessonsSubTab.STYLE_OF) "Style Of Guitarists" else "Curriculum"
                AppDestination.SHEET -> "Sheet Music Practice"
                AppDestination.DRILL -> state.drillSubTab.label
                AppDestination.TUNER -> "Guitar Tuner"
            },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        if (state.destination != AppDestination.TUNER && state.destination != AppDestination.LESSONS && state.destination != AppDestination.TODAY) Button(
            onClick = onRandomize,
            shape = CircleShape,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .pointerHoverIcon(PointerIcon.Hand),
        ) {
            Icon(GuitarIcons.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Random", maxLines = 1, softWrap = false)
        }

        if (state.destination != AppDestination.TUNER) DesktopTooltipIconButton(
            icon = if (state.audioEnabled) GuitarIcons.VolumeOn else GuitarIcons.VolumeOff,
            tooltip = if (state.audioEnabled) "Mute Audio" else "Enable Audio",
            onClick = onToggleAudio,
        )

        if (!isCompact) {
            DesktopTooltipIconButton(
                icon = GuitarIcons.Print,
                tooltip = "Print Practice Sheet",
                onClick = onPrint,
            )
            DesktopTooltipIconButton(
                icon = GuitarIcons.Keyboard,
                tooltip = "Keyboard Shortcuts (F1)",
                onClick = onShowShortcuts,
            )
        }

        Box {
            DesktopTooltipIconButton(
                icon = Icons.Filled.MoreVert,
                tooltip = "More Options",
                onClick = { overflowOpen = true },
            )
            val menuFocus = remember { FocusRequester() }
            DropdownMenu(
                expanded = overflowOpen,
                onDismissRequest = { overflowOpen = false },
                modifier = Modifier
                    .focusRequester(menuFocus)
                    .focusable()
                    .onPreviewKeyEvent { ev ->
                        if (ev.type == KeyEventType.KeyDown && ev.key == Key.Escape) {
                            overflowOpen = false
                            true
                        } else {
                            false
                        }
                    },
            ) {
                LaunchedEffect(overflowOpen) {
                    if (overflowOpen) menuFocus.requestFocus()
                }
                if (isCompact) {
                    DropdownMenuItem(
                        text = { Text("Tuner") },
                        leadingIcon = { Icon(GuitarIcons.Tuner, contentDescription = null) },
                        onClick = { overflowOpen = false; onNavigateTuner() },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                    DropdownMenuItem(
                        text = { Text("Chords") },
                        leadingIcon = { Icon(GuitarIcons.Chords, contentDescription = null) },
                        onClick = { overflowOpen = false; onNavigateChords() },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                    DropdownMenuItem(
                        text = { Text("Print Practice Sheet") },
                        leadingIcon = { Icon(GuitarIcons.Print, contentDescription = null) },
                        onClick = { overflowOpen = false; onPrint() },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                    DropdownMenuItem(
                        text = { Text("Keyboard Shortcuts") },
                        leadingIcon = { Icon(GuitarIcons.Keyboard, contentDescription = null) },
                        onClick = { overflowOpen = false; onShowShortcuts() },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
                DropdownMenuItem(
                    text = { Text(if (state.highContrastEnabled) "High Contrast: On" else "High Contrast: Off") },
                    onClick = { overflowOpen = false; onToggleHighContrast() },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
                DropdownMenuItem(
                    text = { Text("Open Adjacent Window") },
                    leadingIcon = { Icon(GuitarIcons.OpenWindow, contentDescription = null) },
                    onClick = { overflowOpen = false; onOpenNewWindow() },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
                DropdownMenuItem(
                    text = { Text("Export Progress (JSON)") },
                    leadingIcon = { Icon(GuitarIcons.Export, contentDescription = null) },
                    onClick = { overflowOpen = false; onExport() },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
                DropdownMenuItem(
                    text = { Text("Import Progress (JSON)") },
                    leadingIcon = { Icon(GuitarIcons.Import, contentDescription = null) },
                    onClick = { overflowOpen = false; onImport() },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LessonsAndStylesContainer(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
    isCompact: Boolean,
    onTextFocusChanged: (Boolean) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LessonsSubTab.entries.forEach { tab ->
                FilterChip(
                    selected = state.lessonsSubTab == tab,
                    onClick = { viewModel.selectLessonsSubTab(tab) },
                    label = { Text(tab.label, maxLines = 1, softWrap = false) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .pointerHoverIcon(PointerIcon.Hand),
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (state.lessonsSubTab) {
                LessonsSubTab.CURRICULUM -> LessonsWorkspace(
                    state = state,
                    viewModel = viewModel,
                    isCompact = isCompact,
                    onTextFocusChanged = onTextFocusChanged,
                )
                LessonsSubTab.STYLE_OF -> StyleOfWorkspace(
                    state = state,
                    viewModel = viewModel,
                    isCompact = isCompact,
                    onTextFocusChanged = onTextFocusChanged,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExploreWorkspace(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
    isCompact: Boolean,
    isExtraWide: Boolean,
    isTabletop: Boolean,
) {
    var splitFraction by rememberSaveable { mutableFloatStateOf(0.32f) }
    val density = LocalDensity.current

    if (isCompact) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ExploreControlsPane(state = state, viewModel = viewModel)
            StagePane(state = state, viewModel = viewModel, isTabletop = isTabletop)
            if (state.workbenchMode == WorkbenchMode.PROGRESSIONS) {
                ProgressionStripPane(state = state, viewModel = viewModel)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val totalWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val leftWidthDp = (maxWidth * splitFraction).coerceIn(260.dp, (maxWidth - 420.dp).coerceAtLeast(260.dp))

            Row(modifier = Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier
                        .width(leftWidthDp)
                        .fillMaxHeight(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ExploreControlsPane(state = state, viewModel = viewModel)
                    }
                }

                VerticalSplitDivider(
                    onDragDeltaPx = { deltaPx ->
                        val next = (splitFraction + deltaPx / totalWidthPx).coerceIn(0.24f, 0.45f)
                        splitFraction = next
                    }
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StagePane(state = state, viewModel = viewModel, isTabletop = isTabletop)
                    if (state.workbenchMode == WorkbenchMode.PROGRESSIONS) {
                        ProgressionStripPane(state = state, viewModel = viewModel)
                    } else if (!isExtraWide) {
                        ScalePositionsCard(state = state, viewModel = viewModel)
                    }
                }

                if (isExtraWide && state.workbenchMode == WorkbenchMode.SCALES) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        modifier = Modifier
                            .width(290.dp)
                            .fillMaxHeight(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ScalePositionsCard(state = state, viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExploreControlsPane(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        val modes = listOf(WorkbenchMode.SCALES, WorkbenchMode.PROGRESSIONS)
        modes.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = state.workbenchMode == mode,
                onClick = { viewModel.selectWorkbenchMode(mode) },
                shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Text(mode.displayName, maxLines = 1, softWrap = false)
            }
        }
    }

    // Tuning selector
    Text("Guitar Tuning", style = MaterialTheme.typography.titleMedium)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(GuitarTuning.entries) { tuning ->
            FilterChip(
                selected = state.tuning == tuning,
                onClick = { viewModel.selectTuning(tuning) },
                label = { Text(tuning.name.replace('_', ' '), maxLines = 1, softWrap = false) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Key Signature", style = MaterialTheme.typography.titleMedium)
        DesktopTooltipIconButton(
            icon = if (state.lockKeyOnRandomize) Icons.Filled.Lock else GuitarIcons.LockOpen,
            tooltip = if (state.lockKeyOnRandomize) "Key Locked on Randomize" else "Lock Key on Randomize",
            onClick = viewModel::toggleLockKeyOnRandomize,
        )
    }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(KeySignature.entries) { keySig ->
            FilterChip(
                selected = state.keySignature == keySig,
                onClick = { viewModel.selectKey(keySig) },
                label = { Text(keySig.displayName, maxLines = 1, softWrap = false) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .pointerHoverIcon(PointerIcon.Hand),
            )
        }
    }

    if (state.workbenchMode == WorkbenchMode.SCALES) {
        Text("Scale / Mode", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(ScaleType.entries) { scale ->
                FilterChip(
                    selected = state.scaleType == scale,
                    onClick = { viewModel.selectScaleType(scale) },
                    label = { Text(scale.displayName, maxLines = 1, softWrap = false) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .pointerHoverIcon(PointerIcon.Hand),
                )
            }
        }
        Text(
            text = state.scaleType.characterDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text("Position System", style = MaterialTheme.typography.titleMedium)
        val availableSystems = if (state.scaleType.intervals.size == 7) {
            PositionSystem.entries
        } else {
            listOf(PositionSystem.FULL_NECK, PositionSystem.CAGED)
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(availableSystems) { system ->
                FilterChip(
                    selected = state.positionSystem == system,
                    onClick = { viewModel.selectPositionSystem(system) },
                    label = { Text(system.displayName, maxLines = 1, softWrap = false) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .pointerHoverIcon(PointerIcon.Hand),
                )
            }
        }
    } else {
        Text("Chord Progression", style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ProgressionCatalog.all.forEach { prog ->
                val selected = state.selectedProgressionId == prog.id
                Card(
                    onClick = { viewModel.selectProgression(prog.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 48.dp)
                        .pointerHoverIcon(PointerIcon.Hand),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = prog.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = prog.style,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Text("Neck Position Zone", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(PositionZone.entries) { zone ->
                FilterChip(
                    selected = state.positionZone == zone,
                    onClick = { viewModel.selectPositionZone(zone) },
                    label = { Text(zone.displayName, maxLines = 1, softWrap = false) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .pointerHoverIcon(PointerIcon.Hand),
                )
            }
        }
    }

    Text("Fretboard Labels", style = MaterialTheme.typography.titleMedium)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(NoteLabelMode.entries) { labelMode ->
            FilterChip(
                selected = state.noteLabelMode == labelMode,
                onClick = { viewModel.selectNoteLabelMode(labelMode) },
                label = { Text(labelMode.displayName, maxLines = 1, softWrap = false) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .pointerHoverIcon(PointerIcon.Hand),
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalButton(
            onClick = {
                if (state.isPlayingProgression) viewModel.stopPlayback()
                else viewModel.playCurrentSelection()
            },
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .defaultMinSize(minHeight = 48.dp)
                .pointerHoverIcon(PointerIcon.Hand),
        ) {
            Icon(
                imageVector = if (state.isPlayingProgression) GuitarIcons.Stop else Icons.Filled.PlayArrow,
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (state.isPlayingProgression) "Stop" else "Play Audio",
                maxLines = 1,
                softWrap = false,
            )
        }
        Text(
            text = "${state.bpm} BPM",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    Slider(
        value = state.bpm.toFloat(),
        onValueChange = { viewModel.updateBpm(it.toInt()) },
        valueRange = 50f..160f,
    )
}

@Composable
private fun ScalePositionsCard(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Scale Positions (${state.filteredScalePositions.size})",
                style = MaterialTheme.typography.titleMedium,
            )
            state.filteredScalePositions.forEachIndexed { idx, pos ->
                val selected = idx == state.selectedPositionIndex
                Card(
                    onClick = { viewModel.selectScalePosition(idx) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 48.dp)
                        .pointerHoverIcon(PointerIcon.Hand),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = pos.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${pos.notes.size} notes",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressionStripPane(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
) {
    val resolved = state.resolvedProgression
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "${resolved.template.name} in ${resolved.keySignature.displayName} · ${resolved.positionZone.displayName}",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = resolved.template.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(resolved.chords) { idx, chord ->
                    val isActive = idx == state.activeProgressionStep
                    Card(
                        onClick = { viewModel.selectProgressionStep(idx) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ),
                        border = if (isActive) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .widthIn(min = 104.dp)
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 88.dp, minHeight = 76.dp)
                            .pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = chord.romanNumeral,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = chord.symbol,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = chord.voicing.cagedShape + "-shape · Fr ${chord.voicing.baseFret}",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StagePane(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
    isTabletop: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (isTabletop) 20.dp else 12.dp),
    ) {
        MusicalStaffView(
            keySignature = state.activeStaffKeySignature,
            staffNotes = state.activeStaffNotes,
            isStackedChord = state.isStaffStackedChord,
            selectedMidi = state.selectedMidi,
            onNoteTapped = viewModel::onStaffNoteTapped,
        )

        state.selectedMidi?.let { midi ->
            val unisons = state.tuning.findPositionsForMidi(midi)
            val noteName = NoteSpelling.spellPitchClassWithOctave(midi, state.activeStaffKeySignature)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Selected Pitch: $noteName (MIDI $midi)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Text(
                        text = "Unisons: ${unisons.joinToString(", ") { "Str ${6 - it.stringIndex} Fr ${it.fret}" }}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        InteractiveFretboard(
            tuning = state.tuning,
            notes = state.activeFretboardNotes,
            activeFretWindow = state.activeFretWindow,
            selectedMidi = state.selectedMidi,
            noteLabelMode = state.noteLabelMode,
            onFretTapped = viewModel::onFretTapped,
        )
    }
}

@Composable
private fun ChordsWorkspace(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
    isCompact: Boolean,
    isExtraWide: Boolean,
    isTabletop: Boolean,
) {
    val content: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Root Note", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(KeySignature.entries) { keySig ->
                    FilterChip(
                        selected = state.keySignature == keySig,
                        onClick = { viewModel.selectKey(keySig) },
                        label = { Text(keySig.displayName, maxLines = 1, softWrap = false) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    )
                }
            }

            Text("Chord Quality", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ChordQuality.entries) { quality ->
                    FilterChip(
                        selected = state.chordQuality == quality,
                        onClick = { viewModel.selectChordQuality(quality) },
                        label = { Text(quality.displayName, maxLines = 1, softWrap = false) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = { viewModel.playCurrentSelection(arpeggiate = false) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Strum", maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = { viewModel.playCurrentSelection(arpeggiate = true) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Icon(GuitarIcons.Chords, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Arpeggiate", maxLines = 1, softWrap = false)
                }
            }

            Text(
                text = "All Positions for ${state.activeChordVoicing.symbol(state.keySignature)} (${state.chordQuality.formula})",
                style = MaterialTheme.typography.titleMedium,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.chordVoicings.forEachIndexed { idx, voicing ->
                    val selected = idx == state.selectedVoicingIndex
                    Card(
                        onClick = { viewModel.selectChordVoicing(idx) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minHeight = 48.dp)
                            .pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(voicing.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Frets: ${voicing.frets.joinToString(" ") { it?.toString() ?: "×" }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = "${voicing.cagedShape}-shape",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (isCompact) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StagePane(state = state, viewModel = viewModel, isTabletop = isTabletop)
            content()
        }
    } else {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                modifier = Modifier
                    .width(if (isExtraWide) 380.dp else 320.dp)
                    .fillMaxHeight(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                ) {
                    content()
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
            ) {
                StagePane(state = state, viewModel = viewModel, isTabletop = isTabletop)
            }
        }
    }
}

@Composable
private fun LessonsWorkspace(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
    isCompact: Boolean,
    onTextFocusChanged: (Boolean) -> Unit,
) {
    val listState = rememberLazyListState()
    var compactDetail by rememberSaveable { mutableStateOf(false) }
    val totalLessons = LessonCatalog.allLessons.size
    val completed = state.completedLessonsCount

    val lessonListContent: @Composable (Modifier) -> Unit = { mod ->
        Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Beginner to Mastery", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "$completed / $totalLessons Completed",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            LinearProgressIndicator(
                progress = { completed.toFloat() / totalLessons.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth(),
            )
            state.nextRecommendedLesson?.let { next ->
                FilledTonalButton(
                    onClick = {
                        viewModel.selectLesson(next.id)
                        if (isCompact) compactDetail = true
                    },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                ) {
                    Text("Continue: ${next.number}. ${next.title}", maxLines = 2)
                }
            }

            OutlinedTextField(
                value = state.lessonSearchQuery,
                onValueChange = viewModel::updateLessonSearch,
                placeholder = { Text("Search lessons, scales, CAGED, jazz...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .onFocusChanged { onTextFocusChanged(it.isFocused) }
                    .semantics { testTag = "lesson_search_field" },
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedLessonTier == null,
                        onClick = { viewModel.selectLessonTier(null) },
                        label = { Text("All Tiers", maxLines = 1, softWrap = false) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    )
                }
                items(LessonTier.entries) { tier ->
                    FilterChip(
                        selected = state.selectedLessonTier == tier,
                        onClick = { viewModel.selectLessonTier(tier) },
                        label = { Text(tier.displayName, maxLines = 1, softWrap = false) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    )
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                items(state.filteredLessons, key = { it.id }) { lesson ->
                    val progress = state.lessonProgress[lesson.id]
                    val isSelected = lesson.id == state.selectedLessonId
                    Card(
                        onClick = {
                            viewModel.selectLesson(lesson.id)
                            if (isCompact) compactDetail = true
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minHeight = 64.dp)
                            .pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(36.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = lesson.number.toString(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${lesson.tier.displayName} · ${lesson.focus.displayName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (progress?.completed == true) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (isCompact) {
        if (compactDetail) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { viewModel.stopPlayback(); compactDetail = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) { Text("Back to lessons") }
                Surface(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                ) {
                    LessonDetailPane(lesson = state.activeLesson, state = state, viewModel = viewModel)
                }
            }
        } else {
            lessonListContent(Modifier.fillMaxSize())
        }
    } else {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                modifier = Modifier.width(360.dp).fillMaxHeight(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                lessonListContent(Modifier.fillMaxSize().padding(14.dp))
            }
            Surface(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                LessonDetailPane(lesson = state.activeLesson, state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun LessonDetailPane(
    lesson: Lesson,
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
) {
    val scroll = rememberScrollState()
    LaunchedEffect(lesson.id) { scroll.scrollTo(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("${lesson.tier.displayName} · ${lesson.focus.displayName}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Lesson ${lesson.number}: ${lesson.title}", style = MaterialTheme.typography.headlineSmall)
        Text(lesson.summary, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Lesson tuning: ${lesson.preset.tuning.displayName}", style = MaterialTheme.typography.labelLarge)
        if (state.tuning != lesson.preset.tuning) {
            Text("This lesson uses a different tuning. Retune the guitar with Tuner before playing.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            OutlinedButton(onClick = {
                viewModel.selectTuning(lesson.preset.tuning)
                viewModel.selectDestination(AppDestination.TUNER)
            }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Tune for this lesson") }
        }
        Button(
            onClick = { viewModel.loadLessonIntoWorkbench(lesson) },
            modifier = Modifier
                .widthIn(max = 480.dp)
                .minimumInteractiveComponentSize()
                .defaultMinSize(minHeight = 48.dp)
                .pointerHoverIcon(PointerIcon.Hand),
        ) {
            Icon(GuitarIcons.Explore, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Load on Fretboard & Staff", maxLines = 1, softWrap = false)
        }

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Theory Concept", style = MaterialTheme.typography.titleMedium)
                Text(lesson.theoryContent, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Practice Goal", style = MaterialTheme.typography.titleMedium)
                Text(lesson.practiceGoal, style = MaterialTheme.typography.bodyMedium)
            }
        }

        LessonExercisePanel(lesson, state, viewModel)
        when (lesson.focus) {
            LessonFocus.SIGHT_READING -> FilledTonalButton(
                onClick = { viewModel.startLessonDrill(lesson) },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) { Text("Practice this sight-reading level") }
            LessonFocus.EAR_TRAINING -> FilledTonalButton(
                onClick = { viewModel.startLessonDrill(lesson, lesson.earMode ?: EarTrainingMode.DIRECTION) },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) { Text("Practice this ear-training level") }
            else -> Unit
        }

        Text("Knowledge Check", style = MaterialTheme.typography.titleLarge)
        lesson.quizQuestions.forEachIndexed { qIdx, q ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(q.prompt, style = MaterialTheme.typography.titleMedium)
                    q.options.forEachIndexed { optIdx, opt ->
                        val chosen = state.activeQuizSelections[qIdx] == optIdx
                        val isCorrect = optIdx == q.correctIndex
                        OutlinedButton(
                            onClick = { viewModel.selectQuizOption(qIdx, optIdx) },
                            enabled = !state.quizSubmitted,
                            border = BorderStroke(
                                width = if (chosen) 2.dp else 1.dp,
                                color = when {
                                    state.quizSubmitted && isCorrect -> MaterialTheme.colorScheme.tertiary
                                    chosen -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 480.dp)
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text(opt, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    if (state.quizSubmitted) {
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            }
        }

        FilledTonalButton(
            onClick = viewModel::submitLessonQuiz,
            enabled = !state.quizSubmitted && state.activeQuizSelections.size == lesson.quizQuestions.size,
            modifier = Modifier
                .widthIn(max = 480.dp)
                .minimumInteractiveComponentSize()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Text("Check Answers (80% to complete)", maxLines = 1, softWrap = false)
        }
        if (state.quizSubmitted) {
            val correct = lesson.quizQuestions.indices.count { state.activeQuizSelections[it] == lesson.quizQuestions[it].correctIndex }
            val score = correct * 100 / lesson.quizQuestions.size.coerceAtLeast(1)
            Text(if (score >= 80) "$score% · Lesson complete" else "$score% · Review the explanations and retry.",
                color = if (score >= 80) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = viewModel::resetLessonQuiz, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text("Retry knowledge check")
            }
        }
        val nextLesson = LessonCatalog.allLessons.dropWhile { it.id != lesson.id }.drop(1).firstOrNull()
        if (nextLesson != null) FilledTonalButton(
            onClick = { viewModel.selectLesson(nextLesson.id) },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
        ) { Text("Next lesson: ${nextLesson.number}") }
    }
}

@Composable
private fun LessonExercisePanel(lesson: Lesson, state: GuitarTrainerUiState, viewModel: GuitarTrainerViewModel) {
    val exercise = remember(lesson.id, state.rightHandStyle) { LessonExercises.forLesson(lesson, state.rightHandStyle) }
    if (exercise.steps.isEmpty()) return
    val index = state.lessonExerciseStepIndex.coerceIn(0, exercise.steps.lastIndex)
    val step = exercise.steps[index]
    val score = remember(exercise, lesson.id) { exercise.asPracticeScore(lesson) }
    val practiceBpm = state.lessonPracticeBpm ?: exercise.bpm
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Guided exercise · ${exercise.title}", style = MaterialTheme.typography.titleLarge)
            Text("Right-hand technique", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RightHandStyle.entries.forEach { style ->
                    FilterChip(
                        selected = state.rightHandStyle == style,
                        onClick = { viewModel.selectRightHandStyle(style) },
                        label = { Text(style.displayName) },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    )
                }
            }
            Text(if (state.rightHandStyle == RightHandStyle.PICK)
                "↓ Downstroke   ↑ Upstroke" else "P Thumb · I Index · M Middle · A Ring",
                style = MaterialTheme.typography.labelLarge)
            Text(exercise.instructions, style = MaterialTheme.typography.bodyMedium)
            Text("${exercise.tuning.displayName} · ${exercise.meter} · Target ${exercise.bpm} BPM",
                style = MaterialTheme.typography.labelMedium)
            Text("Practice speed: $practiceBpm BPM", style = MaterialTheme.typography.labelLarge)
            Slider(value = practiceBpm.toFloat(), onValueChange = { viewModel.updateLessonPracticeBpm(it.toInt()) },
                valueRange = 30f..160f)
            SheetStaffView(piece = score, activeIndex = index, onNoteTapped = { midi -> viewModel.previewLessonPitch(midi) })
            Text("Step ${index + 1} of ${exercise.steps.size} · ${step.durationBeats} beat(s)",
                style = MaterialTheme.typography.titleMedium)
            if (step.tones.isEmpty()) {
                Text("Rest — leave the full duration silent.", style = MaterialTheme.typography.bodyLarge)
            } else {
                // Per-tone finger/stroke markings also remain readable when
                // chord pitches overlap on a small device.
                step.tones.forEach { tone ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(tone.rightHand, style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(54.dp))
                        Text("${tone.label} · String ${6 - tone.stringIndex} · Fret ${tone.fret}",
                            style = MaterialTheme.typography.bodyLarge)
                    }
                }
                val markers = step.tones.map { tone ->
                    FretNote(tone.stringIndex, tone.fret, tone.midi, tone.midi % 12,
                        "${tone.label} ${tone.rightHand}", isRoot = true)
                }
                InteractiveFretboard(
                    tuning = exercise.tuning,
                    notes = markers,
                    activeFretWindow = step.tones.minOf { it.fret }..step.tones.maxOf { it.fret },
                    selectedMidi = null,
                    noteLabelMode = NoteLabelMode.NOTE_NAME,
                    onFretTapped = { _, _ -> },
                    interactive = false,
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(exercise.steps) { stepIndex, entry ->
                    val label = if (entry.tones.isEmpty()) "Rest" else entry.tones.joinToString("+") { it.rightHand }
                    FilterChip(
                        selected = index == stepIndex,
                        onClick = { viewModel.selectLessonExerciseStep(stepIndex) },
                        label = { Text("${stepIndex + 1} · $label") },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { viewModel.selectLessonExerciseStep(index - 1) },
                    enabled = index > 0, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                ) { Text("Previous") }
                OutlinedButton(
                    onClick = { viewModel.selectLessonExerciseStep(index + 1) },
                    enabled = index < exercise.steps.lastIndex, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                ) { Text("Next") }
            }
            Button(
                onClick = viewModel::toggleLessonExercisePlayback,
                enabled = state.audioEnabled, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
            ) { Text(if (state.isPlayingLessonExercise) "Stop exercise" else "Listen & play along") }
            Text("Practice on your guitar; the example guides timing and fingering. The app does not grade your physical technique.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DrillAndEarWorkspace(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
    isCompact: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DrillSubTab.entries.forEach { tab ->
                FilterChip(
                    selected = state.drillSubTab == tab,
                    onClick = { viewModel.selectDrillSubTab(tab) },
                    label = { Text(tab.label, maxLines = 1, softWrap = false) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .pointerHoverIcon(PointerIcon.Hand),
                )
            }
        }

        if (state.drillSubTab == DrillSubTab.EAR_TRAINING) {
            EarTrainingPanel(state = state, viewModel = viewModel)
            if (state.earAnsweredOption != null) {
                StagePane(state = state, viewModel = viewModel, isTabletop = false)
            }
        } else if (state.drillSubTab == DrillSubTab.MASTERY) {
            FretboardMasteryPanel(state, viewModel)
        } else if (state.drillSubTab == DrillSubTab.RHYTHM) {
            RhythmDrillPanel(state = state, viewModel = viewModel)
        } else {
            val drill = state.currentDrill
            val accuracy = if (state.drillTotalCount > 0) (state.drillCorrectCount * 100) / state.drillTotalCount else 0
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KpiCard(title = "Streak", value = state.drillStreak.toString(), modifier = Modifier.weight(1f))
                KpiCard(title = "Accuracy", value = "$accuracy%", modifier = Modifier.weight(1f))
                KpiCard(
                    title = "Answered",
                    value = "${state.drillCorrectCount}/${state.drillTotalCount}",
                    modifier = Modifier.weight(1f),
                )
            }

            if (drill != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(drill.promptType.label, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = if (drill.promptType == DrillPromptType.FIND_FRET_NOTE || state.drillAnsweredOption != null) {
                                "String ${6 - drill.targetStringIndex} · Fret ${drill.targetFret} (Key of ${state.keySignature.displayName})"
                            } else "Guitar treble notation sounds an octave lower. Identify the note name.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        drill.options.chunked(2).forEach { rowOptions ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowOptions.forEach { option ->
                                    val isAnswered = state.drillAnsweredOption != null
                                    val isChosen = state.drillAnsweredOption == option
                                    val isCorrect = option == drill.correctNoteName
                                    FilledTonalButton(
                                        onClick = { viewModel.answerDrill(option) },
                                        enabled = !isAnswered,
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                                            .pointerHoverIcon(PointerIcon.Hand),
                                    ) {
                                        Text(
                                            text = when {
                                                isAnswered && isCorrect -> "$option ✓"
                                                isAnswered && isChosen -> "$option ✗"
                                                else -> option
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = viewModel::generateNextDrill,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text("Next Note", maxLines = 1, softWrap = false)
                            }
                            OutlinedButton(
                                onClick = viewModel::hearDrillPitch,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .defaultMinSize(minHeight = 48.dp),
                            ) {
                                Icon(GuitarIcons.VolumeOn, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Hear Pitch", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }

            // Before answering, show *only* the prompt, never the
            // selected-pitch strip, note captions or unison positions.
            if (drill != null) {
                if (state.drillAnsweredOption != null) {
                    StagePane(state = state, viewModel = viewModel, isTabletop = false)
                } else if (drill.promptType == DrillPromptType.FIND_STAFF_NOTE) {
                    MusicalStaffView(
                        keySignature = state.keySignature,
                        staffNotes = listOf(StaffMapper.mapMidiToStaff(drill.targetMidi, state.keySignature)),
                        isStackedChord = false, selectedMidi = null, onNoteTapped = {},
                        showNoteLabels = false, interactive = false,
                    )
                } else {
                    InteractiveFretboard(
                        tuning = state.tuning,
                        notes = listOf(FretNote(drill.targetStringIndex, drill.targetFret, drill.targetMidi,
                            drill.targetMidi % 12, "?", isRoot = true)),
                        activeFretWindow = null, selectedMidi = null, noteLabelMode = NoteLabelMode.NOTE_NAME,
                        onFretTapped = { _, _ -> }, interactive = false,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(if (isCompact) 12.dp else 4.dp))
    }
}

@Composable
internal fun KpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}
