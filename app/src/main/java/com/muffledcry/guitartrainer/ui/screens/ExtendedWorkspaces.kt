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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.muffledcry.guitartrainer.domain.EarTrainingMode
import com.muffledcry.guitartrainer.domain.GuitaristStyleCatalog
import com.muffledcry.guitartrainer.domain.GuitaristStyleProfile
import com.muffledcry.guitartrainer.domain.KeySignature
import com.muffledcry.guitartrainer.ui.components.GuitarIcons
import com.muffledcry.guitartrainer.ui.components.InteractiveFretboard
import com.muffledcry.guitartrainer.ui.components.MusicalStaffView
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerUiState
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel

@Composable
fun StyleOfWorkspace(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
    isCompact: Boolean,
) {
    val profiles = GuitaristStyleCatalog.allProfiles
    val active = state.activeStyleProfile

    val listPane: @Composable (Modifier) -> Unit = { mod ->
        Column(
            modifier = mod.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            profiles.forEach { profile ->
                val selected = profile.id == active.id
                Card(
                    onClick = { viewModel.selectStyleProfile(profile.id) },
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
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (isCompact) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listPane(Modifier.weight(0.42f).fillMaxWidth())
            Surface(
                modifier = Modifier.weight(0.58f).fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                StyleDetailPane(profile = active, onLoadStyle = { viewModel.loadStyleProfileIntoWorkbench(active) })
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
                StyleDetailPane(profile = active, onLoadStyle = { viewModel.loadStyleProfileIntoWorkbench(active) })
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

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onLoadStyle,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .defaultMinSize(minHeight = 48.dp)
                    .pointerHoverIcon(PointerIcon.Hand),
            ) {
                Icon(GuitarIcons.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Load Signature Sound", maxLines = 1, softWrap = false)
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    text = profile.preferredTuning.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    maxLines = 1,
                )
            }
        }

        StyleSectionCard("Signature Scales & Modes", profile.signatureScales)
        StyleSectionCard("Signature Chords & Voicings", profile.signatureChords)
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
    val piece = state.activeSheetPiece
    val activeEvent = piece.notes.getOrNull(state.sheetNoteIndex)

    if (showPasteAbcDialog) {
        PasteSheetDialog(
            onDismiss = { showPasteAbcDialog = false },
            onImport = { text, name ->
                if (viewModel.importSheetMusic(text, name)) {
                    showPasteAbcDialog = false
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
                    Text("Paste ABC", maxLines = 1, softWrap = false)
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
                                text = "Note ${state.sheetNoteIndex + 1}/${piece.notes.size.coerceAtLeast(1)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }

                    // Transport controls + Tempo control
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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

                    if (activeEvent != null) {
                        val posText = if (activeEvent.stringIndex != null && activeEvent.fret != null) {
                            "Play: ${activeEvent.label} on String ${6 - activeEvent.stringIndex}, Fret ${activeEvent.fret}"
                        } else {
                            "Rest (${activeEvent.durationBeats} beats)"
                        }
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
                    }
                }
            }

            MusicalStaffView(
                keySignature = piece.keySignature,
                staffNotes = state.activeStaffNotes,
                isStackedChord = false,
                selectedMidi = state.selectedMidi,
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
    onImport: (content: String, name: String) -> Unit,
    onTextFocusChanged: (Boolean) -> Unit,
) {
    var titleText by rememberSaveable { mutableStateOf("My Practice Etude") }
    var abcText by rememberSaveable {
        mutableStateOf("T:My Practice Etude\nM:4/4\nL:1/4\nQ:90\nK:C\nC D E F | G A B c |")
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
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onImport(abcText, titleText) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Text("Import Sheet")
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
        // Mode switcher: Chord vs Melody
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EarTrainingMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.earTrainingMode == mode,
                    onClick = { viewModel.selectEarTrainingMode(mode) },
                    label = { Text(mode.label, maxLines = 1, softWrap = false) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .pointerHoverIcon(PointerIcon.Hand),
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

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.playEarPrompt(arpeggiateChord = false) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minHeight = 48.dp)
                                .pointerHoverIcon(PointerIcon.Hand),
                        ) {
                            Icon(GuitarIcons.VolumeOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (q.isChord) "Play Chord" else "Play Melody", maxLines = 1, softWrap = false)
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
