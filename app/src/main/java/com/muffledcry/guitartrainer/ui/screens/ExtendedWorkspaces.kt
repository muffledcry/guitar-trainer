package com.muffledcry.guitartrainer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.muffledcry.guitartrainer.domain.EarTrainingMode
import com.muffledcry.guitartrainer.domain.EarTrainingDifficulty
import com.muffledcry.guitartrainer.domain.RightHandStyle
import com.muffledcry.guitartrainer.domain.SheetRightHandGuide
import com.muffledcry.guitartrainer.domain.GuitaristStyleCatalog
import com.muffledcry.guitartrainer.domain.GuitaristStyleProfile
import com.muffledcry.guitartrainer.domain.KeySignature
import com.muffledcry.guitartrainer.domain.GuitarTuning
import com.muffledcry.guitartrainer.ui.components.GuitarIcons
import com.muffledcry.guitartrainer.ui.components.InteractiveFretboard
import com.muffledcry.guitartrainer.ui.components.MusicalStaffView
import com.muffledcry.guitartrainer.ui.components.SheetStaffView
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerUiState
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel
import kotlinx.coroutines.launch

@Composable
fun StyleOfWorkspace(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
    isCompact: Boolean,
    onTextFocusChanged: (Boolean) -> Unit = {},
) {
    var search by rememberSaveable { mutableStateOf("") }
    val profiles = remember(search) { GuitaristStyleCatalog.filterProfiles(search) }
    val active = state.activeStyleProfile
    val focusManager = LocalFocusManager.current
    // Clear the shared keyboard-shortcut guard when leaving this workspace.
    DisposableEffect(Unit) {
        onDispose { onTextFocusChanged(false) }
    }

    val listPane: @Composable (Modifier) -> Unit = { mod ->
        Column(
            modifier = mod,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth()
                    .onFocusChanged { onTextFocusChanged(it.isFocused) }
                    .semantics { testTag = "styleSearch" },
                label = { Text("Find a guitarist or technique") },
                singleLine = true,
                trailingIcon = if (search.isNotEmpty()) {
                    { TextButton(onClick = { search = "" }) { Text("Clear") } }
                } else null,
            )
            Text(
                "${profiles.size} of ${GuitaristStyleCatalog.allProfiles.size} studies",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (profiles.isEmpty()) {
                Text(
                    "No matching studies. Try a name, genre, or technique such as jazz, slide or fingerstyle.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                ) {
                    items(profiles, key = { it.id }) { profile ->
                        val selected = profile.id == active.id
                        Card(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.selectStyleProfile(profile.id)
                            },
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
                                .defaultMinSize(minHeight = 64.dp)
                                .pointerHoverIcon(PointerIcon.Hand),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = profile.bandOrEra,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val detailPane: @Composable () -> Unit = {
        if (profiles.any { it.id == active.id }) {
            StyleDetailPane(profile = active, onLoadStyle = { viewModel.loadStyleProfileIntoWorkbench(active) })
        } else {
            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Choose a study", style = MaterialTheme.typography.titleLarge)
                Text("Select a matching guitarist to see techniques and load a practice setup.")
            }
        }
    }

    if (isCompact) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listPane(Modifier.weight(0.48f).fillMaxWidth())
            Surface(
                modifier = Modifier.weight(0.52f).fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                detailPane()
            }
        }
    } else {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                modifier = Modifier.width(320.dp).fillMaxHeight(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                listPane(Modifier.fillMaxSize().padding(14.dp))
            }
            Surface(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                detailPane()
            }
        }
    }
}

@Composable
private fun StyleDetailPane(
    profile: GuitaristStyleProfile,
    onLoadStyle: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(profile.bandOrEra, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("In the Style of ${profile.name}", style = MaterialTheme.typography.headlineSmall)
        Text(profile.summary, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            "These are general technique studies with original practice prompts, not transcriptions or replicas of recorded guitar parts. Tunings and presets are suggested starting points.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.Start) {
            Button(
                onClick = onLoadStyle,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .defaultMinSize(minHeight = 48.dp)
                    .pointerHoverIcon(PointerIcon.Hand),
            ) {
                Icon(GuitarIcons.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Load Practice Setup", maxLines = 1, softWrap = false)
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    text = profile.preferredTuning.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        StyleSectionCard("Scales & Modes to Explore", profile.signatureScales)
        StyleSectionCard("Chords & Voicings to Explore", profile.signatureChords)
        StyleSectionCard("Core Techniques", profile.techniques)

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tone & Gear", style = MaterialTheme.typography.titleMedium)
                Text(profile.toneAndGear, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Practice Focus", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(profile.practiceTip, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun StyleSectionCard(title: String, bullets: List<String>) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            bullets.forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetMusicWorkspace(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
    isCompact: Boolean,
    onImportSheetFile: () -> Unit,
    onTextFocusChanged: (Boolean) -> Unit,
) {
    var showPasteAbcDialog by rememberSaveable { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    val importScope = rememberCoroutineScope()
    val piece = state.activeSheetPiece
    val activeEvent = piece.notes.getOrNull(state.sheetNoteIndex)

    if (showPasteAbcDialog) {
        PasteSheetDialog(
            onDismiss = { if (!importing) showPasteAbcDialog = false },
            importing = importing,
            onImport = { text, name ->
                if (!importing) importScope.launch {
                    importing = true
                    try {
                        if (viewModel.importSheetMusicAsync(text, name)) showPasteAbcDialog = false
                    } finally { importing = false }
                }
            },
            onTextFocusChanged = onTextFocusChanged,
        )
    }

    val libraryPane: @Composable (Modifier) -> Unit = { mod ->
        Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Sheet Music Library", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = onImportSheetFile,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 48.dp)
                        .pointerHoverIcon(PointerIcon.Hand),
                ) {
                    Icon(GuitarIcons.Import, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import File", maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = { showPasteAbcDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 48.dp)
                        .pointerHoverIcon(PointerIcon.Hand),
                ) {
                    Text("Paste Score", maxLines = 1, softWrap = false)
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                items(state.sheetPieces, key = { it.id }) { item ->
                    val selected = item.id == piece.id
                    Card(
                        onClick = { viewModel.selectSheetPiece(item.id) },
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
                            .defaultMinSize(minHeight = 64.dp)
                            .pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${item.composer} · ${item.keySignature.displayName} · ${item.timeSignature}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }

    val playerStage: @Composable (Modifier) -> Unit = { mod ->
        Column(
            modifier = mod.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(piece.title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${piece.composer} · ${piece.era}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                text = "Event ${state.sheetNoteIndex + 1}/${piece.notes.size.coerceAtLeast(1)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }

                    // Transport controls + Tempo control
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = viewModel::toggleSheetPlayback,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minHeight = 48.dp)
                                .pointerHoverIcon(PointerIcon.Hand),
                        ) {
                            Icon(
                                imageVector = if (state.isPlayingSheet) GuitarIcons.Stop else Icons.Filled.PlayArrow,
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (state.isPlayingSheet) "Pause" else "Play Along", maxLines = 1, softWrap = false)
                        }

                        OutlinedButton(
                            onClick = { viewModel.stepSheetNote(-1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Text("Prev", maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = { viewModel.stepSheetNote(1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Text("Next", maxLines = 1, softWrap = false)
                        }

                        FilterChip(
                            selected = state.sheetLoopEnabled,
                            onClick = viewModel::toggleSheetLoop,
                            label = { Text("Loop", maxLines = 1, softWrap = false) },
                            leadingIcon = { Icon(GuitarIcons.Repeat, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        )
                    }

                    // Tempo slider & quick speed presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Practice Tempo: ${state.sheetBpm} BPM",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("0.5×" to 0.5f, "0.75×" to 0.75f, "1×" to 1f).forEach { (label, mult) ->
                                val targetBpm = (piece.defaultBpm * mult).toInt().coerceIn(30, 180)
                                FilterChip(
                                    selected = state.sheetBpm == targetBpm,
                                    onClick = { viewModel.updateSheetBpm(targetBpm) },
                                    label = { Text(label, maxLines = 1, softWrap = false) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                                )
                            }
                        }
                    }

                    Slider(
                        value = state.sheetBpm.toFloat(),
                        onValueChange = { viewModel.updateSheetBpm(it.toInt()) },
                        valueRange = 30f..180f,
                    )

                    Text("Sheet tuning · pitches stay unchanged", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GuitarTuning.entries) { tuning ->
                            FilterChip(
                                selected = piece.tuning == tuning,
                                onClick = { viewModel.selectSheetTuning(tuning) },
                                label = { Text(tuning.displayName, maxLines = 1) },
                            )
                        }
                    }

                    Text("Suggested right-hand technique", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(RightHandStyle.entries) { style ->
                            FilterChip(
                                selected = state.rightHandStyle == style,
                                onClick = { viewModel.selectRightHandStyle(style) },
                                label = { Text(style.displayName) },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            )
                        }
                    }
                    if (activeEvent != null) {
                        val kind = when {
                            activeEvent.isRest -> "Rest"
                            activeEvent.attacks.isEmpty() -> "Sustain"
                            activeEvent.isChord -> "Chord"
                            else -> "Note"
                        }
                        val techniques = remember(piece, state.sheetNoteIndex, state.rightHandStyle) {
                            SheetRightHandGuide.forFrame(piece, state.sheetNoteIndex, state.rightHandStyle)
                        }
                        val positions = techniques.marks.joinToString(" · ") { action ->
                            val pitch = action.pitch
                            if (pitch.stringIndex != null && pitch.fret != null) {
                                "${pitch.label}: string ${6 - pitch.stringIndex}, fret ${pitch.fret} · ${action.mark}"
                            } else {
                                "${pitch.label}: no available fret"
                            } + if (!pitch.attack) " (hold)" else ""
                        }
                        val posText = "$kind · ${activeEvent.rhythmLabel} · measure ${activeEvent.measureNumber}" +
                            if (positions.isEmpty()) "" else "\n$positions"
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = posText,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                        Text(techniques.guidance, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (piece.notices.isNotEmpty()) {
                Text(piece.notices.joinToString("\n"), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (activeEvent?.pitches?.any { it.stringIndex == null } == true) {
                Text("This event cannot be fingered completely in the selected guitar range. All score pitches are preserved in playback.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }
            SheetStaffView(
                piece = piece,
                activeIndex = state.sheetNoteIndex,
                onNoteTapped = viewModel::onStaffNoteTapped,
            )

            InteractiveFretboard(
                tuning = state.activeSheetPiece.tuning,
                notes = state.activeFretboardNotes,
                activeFretWindow = null,
                selectedMidi = state.selectedMidi,
                noteLabelMode = state.noteLabelMode,
                onFretTapped = viewModel::onFretTapped,
            )
        }
    }

    if (isCompact) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            libraryPane(Modifier.weight(0.38f).fillMaxWidth())
            playerStage(Modifier.weight(0.62f).fillMaxWidth())
        }
    } else {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                modifier = Modifier.width(320.dp).fillMaxHeight(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                libraryPane(Modifier.fillMaxSize().padding(14.dp))
            }
            playerStage(Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun PasteSheetDialog(
    onDismiss: () -> Unit,
    importing: Boolean,
    onImport: (content: String, name: String) -> Unit,
    onTextFocusChanged: (Boolean) -> Unit,
) {
    var titleText by rememberSaveable { mutableStateOf("My Practice Etude") }
    var abcText by rememberSaveable {
        mutableStateOf("T:My Practice Etude\nM:4/4\nL:1/4\nQ:90\nK:C\n[CEG]2 z D | E3/2 F/2 [CEG]2 |")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) { focusRequester.requestFocus() }

        Surface(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .focusable()
                .onPreviewKeyEvent { ev ->
                    if (ev.type == KeyEventType.KeyDown && ev.key == Key.Escape) {
                        onDismiss()
                        true
                    } else {
                        false
                    }
                },
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Paste ABC Notation or MusicXML", style = MaterialTheme.typography.headlineSmall)
                Text("ABC [CEG] plays a chord. Fractions, rests, dotted values and MusicXML voice timing are preserved. PDF and compressed MXL are not supported.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text("Piece Title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { onTextFocusChanged(it.isFocused) },
                )
                OutlinedTextField(
                    value = abcText,
                    onValueChange = { abcText = it },
                    label = { Text("ABC or MusicXML Content") },
                    minLines = 5,
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { onTextFocusChanged(it.isFocused) }
                        .semantics { testTag = "paste_abc_field" },
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(
                        onClick = onDismiss,
                        enabled = !importing,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onImport(abcText, titleText) },
                        enabled = !importing && abcText.isNotBlank(),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Text(if (importing) "Reading score…" else "Import Sheet")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarTrainingPanel(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
) {
    val q = state.currentEarQuestion
    val accuracy = if (state.earTotalCount > 0) (state.earCorrectCount * 100) / state.earTotalCount else 0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Listening skill", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(EarTrainingMode.entries) { mode ->
                FilterChip(
                    selected = state.earTrainingMode == mode,
                    onClick = { viewModel.selectEarTrainingMode(mode) },
                    label = { Text(mode.label, maxLines = 1, softWrap = false) },
                    modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = 48.dp),
                )
            }
        }
        Text("Difficulty", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(EarTrainingDifficulty.entries) { difficulty ->
                FilterChip(
                    selected = state.earDifficulty == difficulty,
                    onClick = { viewModel.selectEarDifficulty(difficulty) },
                    label = { Text(difficulty.label) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                )
            }
        }

        // Key selector for ear training
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(KeySignature.entries) { keySig ->
                FilterChip(
                    selected = state.keySignature == keySig,
                    onClick = {
                        viewModel.selectKey(keySig)
                        viewModel.generateNextEarQuestion(autoPlay = true)
                    },
                    label = { Text(keySig.displayName, maxLines = 1, softWrap = false) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            EarKpiCard("Ear Streak", state.earStreak.toString(), Modifier.weight(1f))
            EarKpiCard("Accuracy", "$accuracy%", Modifier.weight(1f))
            EarKpiCard("Completed", "${state.earCorrectCount}/${state.earTotalCount}", Modifier.weight(1f))
        }

        if (q != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(q.prompt, style = MaterialTheme.typography.titleLarge)

                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.playEarPrompt(arpeggiateChord = false) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minHeight = 48.dp)
                                .pointerHoverIcon(PointerIcon.Hand),
                        ) {
                            Icon(GuitarIcons.VolumeOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (q.isChord) "Play Chord" else "Play Notes", maxLines = 1, softWrap = false)
                        }
                        if (q.isChord) {
                            OutlinedButton(
                                onClick = { viewModel.playEarPrompt(arpeggiateChord = true) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text("Arpeggiate", maxLines = 1, softWrap = false)
                            }
                        }
                        FilledTonalButton(
                            onClick = { viewModel.generateNextEarQuestion(autoPlay = true) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("Next Challenge", maxLines = 1, softWrap = false)
                        }
                    }

                    // Answer options (2x2 clean grid via two rows)
                    q.options.chunked(2).forEach { rowOpts ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowOpts.forEach { option ->
                                val answered = state.earAnsweredOption != null
                                val chosen = state.earAnsweredOption == option
                                val correct = option == q.correctAnswer
                                OutlinedButton(
                                    onClick = { viewModel.answerEarQuestion(option) },
                                    enabled = !answered,
                                    border = BorderStroke(
                                        width = if (answered && (correct || chosen)) 2.dp else 1.dp,
                                        color = when {
                                            answered && correct -> MaterialTheme.colorScheme.tertiary
                                            answered && chosen -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        },
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .defaultMinSize(minHeight = 52.dp)
                                        .pointerHoverIcon(PointerIcon.Hand),
                                ) {
                                    Text(
                                        text = when {
                                            answered && correct -> "$option ✓"
                                            answered && chosen -> "$option ✗"
                                            else -> option
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    if (state.earAnsweredOption != null) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = q.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EarKpiCard(title: String, value: String, modifier: Modifier = Modifier) {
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
