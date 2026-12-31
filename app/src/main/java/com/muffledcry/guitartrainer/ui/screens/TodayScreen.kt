package com.muffledcry.guitartrainer.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import com.muffledcry.guitartrainer.domain.LearnerGoal
import com.muffledcry.guitartrainer.domain.PersonalSongCard
import com.muffledcry.guitartrainer.domain.TodayPracticePlanner
import com.muffledcry.guitartrainer.ui.components.InstrumentContextHeader
import com.muffledcry.guitartrainer.ui.components.StudioPrimaryAction
import com.muffledcry.guitartrainer.ui.components.StudioStatusBanner
import com.muffledcry.guitartrainer.ui.components.StudioStatusTone
import com.muffledcry.guitartrainer.ui.components.StudioTaskCard
import com.muffledcry.guitartrainer.ui.theme.StudioSpacing
import com.muffledcry.guitartrainer.viewmodel.AppDestination
import com.muffledcry.guitartrainer.viewmodel.DrillSubTab
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerUiState
import com.muffledcry.guitartrainer.viewmodel.GuitarTrainerViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    state: GuitarTrainerUiState,
    viewModel: GuitarTrainerViewModel,
    isExpanded: Boolean,
) {
    val summary = TodayPracticePlanner.summarizeActiveVsReview(state.todayPlanSteps)
    val selectedTask = TodayPracticePlanner.starterTasks.firstOrNull { it.id == state.todaySelectedStarterTaskId }
        ?: TodayPracticePlanner.starterTasks.first()
    var showSongForm by rememberSaveable { mutableStateOf(false) }
    var songTitle by rememberSaveable { mutableStateOf("") }
    var songArtist by rememberSaveable { mutableStateOf("") }
    var songChords by rememberSaveable { mutableStateOf("") }
    var songNotes by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.md),
    ) {
        InstrumentContextHeader(
            tuningLabel = state.tuning.displayName,
            keyLabel = state.keySignature.displayName,
            bpm = state.todayDeliberateSession.activeBpm,
            onTuneClick = { viewModel.selectDestination(AppDestination.TUNER) },
            onMetronomeClick = {
                viewModel.selectDestination(AppDestination.DRILL)
                viewModel.selectDrillSubTab(DrillSubTab.RHYTHM)
            },
        )

        // Hero: Today goal + next musical win + Learn / Play / Review choices (<=2 interactions to Play)
        StudioTaskCard(
            badge = "PLAY NOW · ${selectedTask.mode.label}",
            title = selectedTask.title,
            subtitle = selectedTask.description,
            durationLabel = "${selectedTask.durationSeconds}s · ${selectedTask.timeSignature.label}",
            highlighted = true,
            footer = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                ) {
                    StudioPrimaryAction(
                        label = "Play now",
                        onClick = { viewModel.launchStarterPlayTask(selectedTask) },
                    )
                    OutlinedButton(
                        onClick = { viewModel.selectDestination(AppDestination.LESSONS) },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                    ) { Text("Learn") }
                    OutlinedButton(
                        onClick = {
                            viewModel.selectDestination(AppDestination.DRILL)
                            viewModel.selectDrillSubTab(DrillSubTab.MASTERY)
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                    ) { Text("Review") }
                }
            },
        )

        // Active vs Review summary (no punitive streaks)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
        ) {
            KpiCard(title = "Active Play", value = "${summary.activeMinutes} min", modifier = Modifier.weight(1f))
            KpiCard(title = "Review", value = "${summary.reviewMinutes} min", modifier = Modifier.weight(1f))
            KpiCard(title = "Done", value = "${summary.completedSteps}/${state.todayPlanSteps.size}", modifier = Modifier.weight(1f))
        }

        // Editable Goal & Session Duration (3 / 5 / 15 / 30 / 45)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(
                modifier = Modifier.padding(StudioSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
            ) {
                Text("Session Setup", style = MaterialTheme.typography.titleLarge)
                Text("Duration (${state.todaySessionMinutes} min)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                ) {
                    TodayPracticePlanner.presetDurationsMinutes.forEach { mins ->
                        FilterChip(
                            selected = state.todaySessionMinutes == mins,
                            onClick = { viewModel.selectTodayDuration(mins) },
                            label = { Text("$mins min", maxLines = 1, softWrap = false) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minWidth = StudioSpacing.minTouchTarget, minHeight = StudioSpacing.minTouchTarget)
                                .pointerHoverIcon(PointerIcon.Hand),
                        )
                    }
                }
                Text("Goal", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                ) {
                    LearnerGoal.entries.forEach { goal ->
                        FilterChip(
                            selected = state.todayGoal == goal,
                            onClick = { viewModel.selectTodayGoal(goal) },
                            label = { Text(goal.label, maxLines = 1, softWrap = false) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minWidth = StudioSpacing.minTouchTarget, minHeight = StudioSpacing.minTouchTarget)
                                .pointerHoverIcon(PointerIcon.Hand),
                        )
                    }
                }
            }
        }

        // Deliberate-practice tempo ladder & adaptive challenge card
        val dp = state.todayDeliberateSession
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(
                modifier = Modifier.padding(StudioSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
            ) {
                Text("Deliberate Practice Ladder", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Active tempo: ${dp.activeBpm} BPM · Clean reps: ${dp.cleanRepsCompleted}/${dp.cleanRepsGoal}",
                    style = MaterialTheme.typography.titleMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                ) {
                    dp.ladderBpms.forEachIndexed { idx, bpm ->
                        FilterChip(
                            selected = idx == dp.currentLadderIndex,
                            onClick = { viewModel.selectTodayLadderIndex(idx) },
                            label = { Text("$bpm BPM", maxLines = 1, softWrap = false) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minWidth = StudioSpacing.minTouchTarget, minHeight = StudioSpacing.minTouchTarget),
                        )
                    }
                }
                StudioStatusBanner(
                    tone = if (dp.isReadyToRejoinPhrase) StudioStatusTone.POSITIVE else StudioStatusTone.NEUTRAL,
                    message = dp.coachingNote,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                ) {
                    Button(
                        onClick = { viewModel.recordTodayRepetitionOutcome(clean = true) },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                    ) { Text("Clean rep") }
                    OutlinedButton(
                        onClick = { viewModel.recordTodayRepetitionOutcome(clean = false) },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                    ) { Text("Missed / slow down") }
                }
            }
        }

        // Editable session plan (reorder, skip, complete)
        Text("Today's Editable Plan", style = MaterialTheme.typography.headlineSmall)
        state.todayPlanSteps.forEachIndexed { index, step ->
            val badgeText = when {
                step.completed -> "✓ DONE · ${step.phase.label}"
                step.skipped -> "SKIPPED · ${step.phase.label}"
                else -> step.phase.label.uppercase()
            }
            StudioTaskCard(
                badge = badgeText,
                title = step.title,
                subtitle = step.prescription,
                durationLabel = "${step.minutes} min",
                footer = {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(StudioSpacing.xs),
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.toggleTodayStepCompleted(step.id) },
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                        ) { Text(if (step.completed) "Undo" else "Done") }
                        OutlinedButton(
                            onClick = { viewModel.skipTodayStep(step.id) },
                            modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                        ) { Text(if (step.skipped) "Resume" else "Skip") }
                        if (index > 0) {
                            OutlinedButton(
                                onClick = { viewModel.moveTodayStep(index, index - 1) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                            ) { Text("↑") }
                        }
                        if (index < state.todayPlanSteps.lastIndex) {
                            OutlinedButton(
                                onClick = { viewModel.moveTodayStep(index, index + 1) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                            ) { Text("↓") }
                        }
                    }
                },
            )
        }

        // 6 Complete Original Starter Play Tasks
        Text("Starter Play Library (6 original tasks)", style = MaterialTheme.typography.headlineSmall)
        val taskColumns = if (isExpanded) TodayPracticePlanner.starterTasks.chunked(2) else TodayPracticePlanner.starterTasks.map { listOf(it) }
        taskColumns.forEach { rowTasks ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
            ) {
                rowTasks.forEach { task ->
                    StudioTaskCard(
                        badge = "${task.mode.label} · ${task.timeSignature.label}",
                        title = task.title,
                        subtitle = task.chordCue?.let { "$it — ${task.description}" } ?: task.description,
                        durationLabel = "${task.defaultBpm} BPM",
                        highlighted = task.id == state.todaySelectedStarterTaskId,
                        modifier = Modifier.weight(1f),
                        footer = {
                            OutlinedButton(
                                onClick = { viewModel.selectStarterPlayTask(task.id) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                            ) { Text(if (task.id == state.todaySelectedStarterTaskId) "Selected" else "Queue task") }
                        },
                    )
                }
                if (isExpanded && rowTasks.size == 1) {
                    SpacerPlaceholder(Modifier.weight(1f))
                }
            }
        }

        // Bring Your Song (local-only personal song card, no copyrighted fetching)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(
                modifier = Modifier.padding(StudioSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Bring Your Song (Local)", style = MaterialTheme.typography.titleLarge)
                    OutlinedButton(
                        onClick = { showSongForm = !showSongForm },
                        modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                    ) { Text(if (showSongForm) "Hide" else "Add card") }
                }
                Text(
                    "Save your own private song notes, sections, and chord symbols locally. No audio/tab is fetched from the network.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (showSongForm) {
                    OutlinedTextField(
                        value = songTitle,
                        onValueChange = { songTitle = it },
                        label = { Text("Song title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = songArtist,
                        onValueChange = { songArtist = it },
                        label = { Text("Artist (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = songChords,
                        onValueChange = { songChords = it },
                        label = { Text("Your section / chord cues") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = songNotes,
                        onValueChange = { songNotes = it },
                        label = { Text("Personal practice note") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    StudioPrimaryAction(
                        label = "Save song card",
                        enabled = songTitle.isNotBlank(),
                        onClick = {
                            viewModel.savePersonalSongCard(
                                PersonalSongCard(
                                    id = "song_${System.currentTimeMillis()}",
                                    title = songTitle.trim(),
                                    artist = songArtist.trim(),
                                    chordNotes = songChords.trim(),
                                    personalNotes = songNotes.trim(),
                                )
                            )
                            songTitle = ""; songArtist = ""; songChords = ""; songNotes = ""
                            showSongForm = false
                        },
                    )
                }
                state.personalSongCards.forEach { card ->
                    StudioTaskCard(
                        badge = "PRIVATE SONG CARD",
                        title = if (card.artist.isNotBlank()) "${card.title} — ${card.artist}" else card.title,
                        subtitle = listOf(card.chordNotes, card.personalNotes).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Manual section practice card" },
                        durationLabel = "${card.targetBpm} BPM",
                        footer = {
                            OutlinedButton(
                                onClick = { viewModel.removePersonalSongCard(card.id) },
                                modifier = Modifier.minimumInteractiveComponentSize().defaultMinSize(minHeight = StudioSpacing.minTouchTarget),
                            ) { Text("Remove") }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SpacerPlaceholder(modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surfaceContainerLow) {}
}
